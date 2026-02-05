package pers.zhc.android.stcflash

import java.io.File

class Application: android.app.Application() {
    companion object {
        lateinit var filesDir: File
    }

    override fun onCreate() {
        super.onCreate()
        Application.filesDir = this.filesDir
    }
}
