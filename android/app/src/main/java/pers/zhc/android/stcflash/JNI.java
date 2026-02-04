package pers.zhc.android.stcflash;

public class JNI {
    public interface EchoCallback {
        void print(String s);

        void flush();
    }

    static {
        System.loadLibrary("stc_flash_jni");
    }

    public static native void burn(String portPath, String hexFilePath, JNIInterface jniInterface, EchoCallback echoCallback);
}
