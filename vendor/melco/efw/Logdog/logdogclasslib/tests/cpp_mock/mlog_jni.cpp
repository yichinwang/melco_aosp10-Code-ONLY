/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "mlog_jni.h"

static bool flag_isNativeMessageStartCalled;
static bool flag_isNativeMessageEndCalled;
static int flag_nativeMessageEndLogLevel;

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_efw_lib_logdogcommonclasslib_MLogTest_setIsNativeMessageStartCalled(JNIEnv* env,
                                                                     jobject object,
                                                                     jboolean value)
{
    flag_isNativeMessageStartCalled = value;
}

JNIEXPORT jboolean JNICALL
Java_com_mitsubishielectric_ahu_efw_lib_logdogcommonclasslib_MLogTest_getIsNativeMessageStartCalled(JNIEnv* env,
                                                                     jobject object)
{
    return flag_isNativeMessageStartCalled;
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_efw_lib_logdogcommonclasslib_MLogTest_setIsNativeMessageEndCalled(JNIEnv* env,
                                                                     jobject object,
                                                                     jboolean value)
{
    flag_isNativeMessageEndCalled = value;
}

JNIEXPORT jboolean JNICALL
Java_com_mitsubishielectric_ahu_efw_lib_logdogcommonclasslib_MLogTest_getIsNativeMessageEndCalled(JNIEnv* env,
                                                                     jobject object)
{
    return flag_isNativeMessageEndCalled;
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_efw_lib_logdogcommonclasslib_MLogTest_getNativeMessageEndLogLevel(JNIEnv* env,
                                                                     jobject object)
{
    return flag_nativeMessageEndLogLevel;
}

jint JNI_OnLoad(JavaVM* jvm, void*)
{
    return JNI_VERSION_1_6;
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_efw_lib_logdogcommonclasslib_MLog_nativeInitialize(JNIEnv* env,
                                                                     jobject object,
                                                                     jint functionID)
{
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_efw_lib_logdogcommonclasslib_MLog_nativeTerminate(JNIEnv* env,
                                                                    jobject object,
                                                                    jint functionID)
{
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_efw_lib_logdogcommonclasslib_MLog_nativeDumpToCsv(JNIEnv* env,
                                                                    jobject,
                                                                    jint functionID,
                                                                    jstring filePath)
{
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_efw_lib_logdogcommonclasslib_MLog_nativeAddLogMessageFormat__IILjava_lang_String_2(
    JNIEnv* env,
    jobject object,
    jint functionID,
    jint logID,
    jstring logMessageFormat)
{
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_efw_lib_logdogcommonclasslib_MLog_nativeAddLogMessageFormat__IILjava_lang_String_2_3Lcom_mitsubishielectric_ahu_efw_lib_logdogcommonclasslib_MLog_00024DisplayType_2(
    JNIEnv* env,
    jobject object,
    jint functionID,
    jint logID,
    jstring logMessageFormat,
    jobjectArray logParams)
{
}

JNIEXPORT jlong JNICALL
Java_com_mitsubishielectric_ahu_efw_lib_logdogcommonclasslib_MLog_nativeMessageStart(JNIEnv* env,
                                                                       jobject object,
                                                                       jint functionID,
                                                                       jint logID)
{
    flag_isNativeMessageStartCalled = true;
    return 0;
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_efw_lib_logdogcommonclasslib_MLog_nativeMessageEnd(JNIEnv* env,
                                                                     jobject object,
                                                                     jlong p,
                                                                     jint logLevel)
{
    flag_isNativeMessageEndCalled = true;
    flag_nativeMessageEndLogLevel = logLevel;
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_efw_lib_logdogcommonclasslib_MLog_nativeMessageIntArg(JNIEnv* env,
                                                                        jobject object,
                                                                        jlong p,
                                                                        jint value)
{
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_efw_lib_logdogcommonclasslib_MLog_nativeMessageFloatArg(JNIEnv* env,
                                                                          jobject object,
                                                                          jlong p,
                                                                          jfloat value)
{
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_efw_lib_logdogcommonclasslib_MLog_nativeMessageStringArg(JNIEnv* env,
                                                                           jobject object,
                                                                           jlong p,
                                                                           jstring value)
{
}
