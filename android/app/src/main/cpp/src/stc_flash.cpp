//
// Created by zhc on 1/31/21.
//

#include "jni_h/jni_header.h"
#include "stc_flash/stc_flash_lib.h"
#include "utils/jni_help.h"
#include "serial_jni.h"

#pragma clang diagnostic push
#pragma clang diagnostic ignored "-Wunknown-pragmas"
#pragma ide diagnostic ignored "LocalValueEscapesScope"

JNIEXPORT void JNICALL Java_pers_zhc_android_stcflash_JNI_burn
        (JNIEnv *env, jclass, jstring portNameJS, jstring hexFilePathS, jobject jniInterface, jobject echoCallback) {
    class CB : public EchoCallback {
    private:
        JNIEnv *&env;
        jobject &echoCallback;

        jclass cls;
        jmethodID printMId, flushMid;
    public:
        CB(JNIEnv *&env, jobject &echoCallback) : env(env), echoCallback(echoCallback) {
            cls = env->GetObjectClass(echoCallback);
            printMId = env->GetMethodID(cls, "print", "(Ljava/lang/String;)V");
            flushMid = env->GetMethodID(cls, "flush", "()V");
        }

        void print(const char *s) override {
            jstring jString = env->NewStringUTF(s);
            env->CallVoidMethod(echoCallback, printMId, jString);
            env->DeleteLocalRef(jString);
        }

        void flush() override {
            env->CallVoidMethod(echoCallback, flushMid);
        }

        ~CB() {
            env->DeleteLocalRef(cls);
        }
    } cb(env, echoCallback);

    auto showException = [](JNIEnv *env, EchoCallback &cb, const char *msg) {
        cb.print(msg), cb.flush();
        jniLog(env, "jni exception", msg);
        jclass exceptionClass = env->FindClass("java/lang/RuntimeException");

        String javaExceptionMsg = "JNI error: ";
        javaExceptionMsg += msg;
        env->ThrowNew(exceptionClass, javaExceptionMsg.getCString());
        env->DeleteLocalRef(exceptionClass);
    };

    try {
        const char *hexFilePath = env->GetStringUTFChars(hexFilePathS, nullptr);
        const char *portNameCS = env->GetStringUTFChars(portNameJS, nullptr);
        String portName = portNameCS;
        serial::SerialJNI serialImpl(env, jniInterface, portName);

        auto hexFilePathCloned = (char *) malloc(strlen(hexFilePath) + 1);
        strcpy(hexFilePathCloned, hexFilePath);
        hexFilePathCloned[strlen(hexFilePath)] = 0;

        Opts opts{};
        opts.aispbaud = 4800;
        opts.lowbaud = 2400;
        opts.image = hexFilePathCloned;
        // it will read serialImpl->getPortName()
        opts.port = nullptr;

        run(opts, &cb, &serialImpl);
        env->ReleaseStringUTFChars(hexFilePathS, hexFilePath);
        env->ReleaseStringUTFChars(portNameJS, portNameCS);
    } catch (const String &e) {
        showException(env, cb, e.getCString());
    } catch (const Exception &e) {
        showException(env, cb, e.what());
    }
}

#pragma clang diagnostic pop
