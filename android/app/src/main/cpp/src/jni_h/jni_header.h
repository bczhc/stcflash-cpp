//
// Created by bczhc on 04/02/26.
//

#ifndef JNI_JNI_H
#define JNI_JNI_H

#include <jni.h>

#ifdef __cplusplus
extern "C" {
#endif
/*
 * Class:     pers_zhc_android_stcflash_JNI
 * Method:    burn
 * Signature: (Ljava/lang/String;Ljava/lang/String;Lpers/zhc/android/stcflash/JNIInterface;Lpers/zhc/android/stcflash/JNI$EchoCallback;)V
 */
JNIEXPORT void JNICALL Java_pers_zhc_android_stcflash_JNI_burn
        (JNIEnv *, jclass, jstring, jstring, jobject, jobject);

#ifdef __cplusplus
}
#endif

#endif //JNI_JNI_H
