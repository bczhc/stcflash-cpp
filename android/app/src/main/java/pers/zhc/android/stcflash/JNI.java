package pers.zhc.android.stcflash;

public class JNI {
    public interface EchoCallback {
        void print(String s);

        void flush();
    }

    public static native void burn(String portPath, String hexFilePath, JNIInterface jniInterface, EchoCallback echoCallback);
}
