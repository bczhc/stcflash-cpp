package pers.zhc.android.stcflash

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Build
import android.os.Bundle
import android.widget.CompoundButton
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import com.hoho.android.usbserial.driver.UsbSerialPort
import com.hoho.android.usbserial.driver.UsbSerialProber
import pers.zhc.android.stcflash.databinding.StcFlashActivityBinding
import pers.zhc.android.stcflash.utils.Common
import pers.zhc.android.stcflash.utils.RequestCode
import pers.zhc.android.stcflash.utils.ToastUtils
import java.io.File

class MainActivity : AppCompatActivity() {
    companion object {
        private const val ACTION_USB_PERMISSION = "pers.zhc.tools.USB_PERMISSION"
    }

    private lateinit var programSizeTv: TextView
    private lateinit var serialPool: SerialPool
    private lateinit var connectSwitch: SwitchCompat
    private lateinit var usbManager: UsbManager
    private var port: UsbSerialPort? = null
    private var device: UsbDevice? = null
    private var burning = false
    private lateinit var switchListener: CompoundButton.OnCheckedChangeListener

    @Suppress("DEPRECATION")
    private val usbReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == ACTION_USB_PERMISSION) {
                synchronized(this) {
                    if (intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)) {
                        device = intent.getParcelableExtra(UsbManager.EXTRA_DEVICE)
                        device.apply {
                            val availableDrivers = UsbSerialProber.getDefaultProber().findAllDrivers(usbManager)
                            if (availableDrivers.isEmpty()) {
                                ToastUtils.show(this@MainActivity, getString(R.string.empty_driver))
                                return@apply
                            }
                            val usbSerialDriver = availableDrivers[0]
                            val connection = usbManager.openDevice(usbSerialDriver.device)
                            if (connection == null) {
                                ToastUtils.show(this@MainActivity, getString(R.string.null_connection))
                                return@apply
                            }

                            port = usbSerialDriver.ports[0]
                            if (port == null) {
                                ToastUtils.show(this@MainActivity, getString(R.string.null_port))
                                return@apply
                            }
                            port!!.open(connection)
                            port!!.setParameters(
                                1200,
                                UsbSerialPort.DATABITS_8,
                                UsbSerialPort.STOPBITS_1,
                                UsbSerialPort.PARITY_NONE
                            )
                            serialPool = SerialPool(port!!)

                            connectSwitch.text = getString(R.string.connected_btn_label)
                            setSwitchChecked(true)
                        }
                    } else {
                        setSwitchChecked(false)
                        ToastUtils.show(context, R.string.permission_denied)
                    }
                }
            }
            connectSwitch.isEnabled = true
        }
    }

    /**
     * We access files through SAF. After a file is chosen, copy it to this path first for later access.
     */
    private val internalHexPath = File(Application.filesDir, "a.hex")
    private var hexPath: File? = null

    private val openFileLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val uri = result.data?.data
                if (uri != null) {
                    val stream = contentResolver.openInputStream(uri) ?: return@registerForActivityResult
                    internalHexPath.outputStream().apply {
                        stream.copyTo(this)
                        flush()
                        close()
                    }
                    val hexSize = internalHexPath.readBytes().size
                    programSizeTv.text = getString(R.string.program_size_tv, hexSize)
                    hexPath = internalHexPath
                }
            }
        }

    private fun registerUsbReceiver() {
        val filter = IntentFilter(ACTION_USB_PERMISSION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(usbReceiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            registerReceiver(usbReceiver, filter)
        }
    }

    private fun requestUsbPermission() {
        val values = usbManager.deviceList.values
        if (values.isNotEmpty()) {
            val firstDevice = values.first()

            val pi = run {
                val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
                } else {
                    PendingIntent.FLAG_UPDATE_CURRENT
                }

                PendingIntent.getBroadcast(
                    this, RequestCode.REQUEST_USB_PERMISSION, Intent(ACTION_USB_PERMISSION).apply {
                        putExtra(UsbManager.EXTRA_DEVICE, firstDevice)
                        `package` = this@MainActivity.packageName
                    },
                    flags
                )
            }

            usbManager.requestPermission(firstDevice, pi)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        registerUsbReceiver()
        val bindings = StcFlashActivityBinding.inflate(layoutInflater)
        setContentView(bindings.root)
        connectSwitch = bindings.connectSwitch
        val burnBtn = bindings.burnBtn
        val callbackET = bindings.callbackEt
        val pickFileBtn = bindings.pickFileBtn
        programSizeTv = bindings.programSizeTv

        pickFileBtn.setOnClickListener {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
            }
            openFileLauncher.launch(intent)
        }

        val echoCallback = object : JNI.EchoCallback {
            override fun print(s: String?) {
                runOnUiThread {
                    s!!
                    callbackET.text = "${callbackET.text}$s"
                }
                kotlin.io.print(s)
            }

            override fun flush() {
                System.out.flush()
            }
        }

        switchListener = CompoundButton.OnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                setSwitchChecked(false)
                connectSwitch.isEnabled = false

                usbManager = getSystemService(Context.USB_SERVICE) as UsbManager
                requestUsbPermission()

                val deviceList = usbManager.deviceList
                if (deviceList.size <= 0) {
                    ToastUtils.show(this, R.string.null_device)
                    connectSwitch.isEnabled = true
                    return@OnCheckedChangeListener
                }
            } else {
                try {
                    port?.close()
                } catch (_: Exception) {
                }
                port = null
                connectSwitch.text = getString(R.string.disconnected_btn_label)
            }
        }

        connectSwitch.setOnCheckedChangeListener(switchListener)

        burnBtn.setOnClickListener {
            callbackET.text = ""
            Thread {
                if (port == null) {
                    runOnUiThread {
                        ToastUtils.show(this, getString(R.string.please_connect_first))
                    }
                    return@Thread
                }
                hexPath ?: run {
                    ToastUtils.show(this@MainActivity, R.string.please_select_file_first)
                    return@Thread
                }
                val jniInterface = JNIInterface(port, serialPool)
                try {
                    burning = true
                    JNI.burn(device!!.deviceName, hexPath!!.path, jniInterface, echoCallback)
                    burning = false
                } catch (e: Exception) {
                    Common.showException(e, this)
                }
            }.start()
        }
    }

    fun setSwitchChecked(checked: Boolean) {
        this.connectSwitch.setOnCheckedChangeListener(null)
        this.connectSwitch.isChecked = checked
        this.connectSwitch.setOnCheckedChangeListener(this.switchListener)
    }

    override fun finish() {
        if (burning) {
            ToastUtils.show(this, R.string.please_wait_until_burning_finished)
            return
        }
        if (port != null && port!!.isOpen) {
            serialPool.stop()
        }
        super.finish()
    }
}
