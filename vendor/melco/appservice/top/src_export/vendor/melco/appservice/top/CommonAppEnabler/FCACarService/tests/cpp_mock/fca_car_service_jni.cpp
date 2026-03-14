/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

/*
 * Created by Pavlo Samko on 25-JUL-2019
 */

#include <jni.h>
#include <string>

#ifdef __cplusplus
extern "C" {
#endif

jint JNI_OnLoad(JavaVM* jvm, void*) { return JNI_VERSION_1_6; }

void JNI_OnUnload(JavaVM* jvm, void*) {}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_create(JNIEnv*, jobject obj)
{
    return -1;
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_destroy(JNIEnv*, jobject obj)
{
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_setInt(JNIEnv* env,
                                                                              jobject obj,
                                                                              jint lid,
                                                                              jint value,
                                                                              jobject errNo)
{
    jclass cls = env->GetObjectClass(obj);
    jmethodID false_method = env->GetMethodID(cls, "onSetFailed", "(I)V");
    jmethodID true_method = env->GetMethodID(cls, "onIntChange", "(IIZ)V");
    jclass errNoCls = env->GetObjectClass(errNo);
    jfieldID errNoCodeField = env->GetFieldID(errNoCls, "code", "I");
    int eno = env->GetIntField(errNo, errNoCodeField);

    if (lid == 0) {
        env->CallVoidMethod(obj, false_method, lid);
    }
    else {
        env->CallVoidMethod(obj, true_method, lid, value, (jboolean)(eno == 0));
    }
}


JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_setLong(JNIEnv* env,
                                                                              jobject obj,
                                                                              jint lid,
                                                                              jlong value,
                                                                              jobject errNo)
{
    jclass cls = env->GetObjectClass(obj);
    jmethodID false_method = env->GetMethodID(cls, "onSetFailed", "(I)V");
    jmethodID true_method = env->GetMethodID(cls, "onLongChange", "(IJZ)V");
    jclass errNoCls = env->GetObjectClass(errNo);
    jfieldID errNoCodeField = env->GetFieldID(errNoCls, "code", "I");
    int eno = env->GetIntField(errNo, errNoCodeField);

    if (lid == 0) {
        env->CallVoidMethod(obj, false_method, lid);
    }
    else {
        env->CallVoidMethod(obj, true_method, lid, value, (jboolean)(eno == 0));
    }
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_setFloat(JNIEnv* env,
                                                                                jobject obj,
                                                                                jint lid,
                                                                                jfloat value,
                                                                                jobject errNo)
{
    jclass cls = env->GetObjectClass(obj);
    jmethodID false_method = env->GetMethodID(cls, "onSetFailed", "(I)V");
    jmethodID true_method = env->GetMethodID(cls, "onFloatChange", "(IFZ)V");
    jclass errNoCls = env->GetObjectClass(errNo);
    jfieldID errNoCodeField = env->GetFieldID(errNoCls, "code", "I");
    int eno = env->GetIntField(errNo, errNoCodeField);

    if (lid == 0) {
        env->CallVoidMethod(obj, false_method, lid);
    }
    else {
        env->CallVoidMethod(obj, true_method, lid, value, (jboolean)(jboolean)(eno == 0));
    }
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getInt(JNIEnv* env,
                                                                              jobject obj,
                                                                              jint lid,
                                                                              jobject errNo)
{
    return 0;
}


JNIEXPORT jlong JNICALL
Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getLong(JNIEnv* env,
                                                                              jobject obj,
                                                                              jint lid,
                                                                              jobject errNo)
{
    return 0;
}


JNIEXPORT jfloat JNICALL
Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getFloat(JNIEnv* env,
                                                                                jobject obj,
                                                                                jint lid,
                                                                                jobject errNo)
{
    return 0.0f;
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_checkLid(JNIEnv* env,
                                                                                jobject obj,
                                                                                jint lid,
                                                                                jobject errNo)
{
    jclass cls = env->GetObjectClass(obj);
    jclass errNoCls = env->GetObjectClass(errNo);
    jfieldID code = env->GetFieldID(errNoCls, "code", "I");

    if (lid == 0) {
        env->SetIntField(errNo, code, /*ErrNo::ERR_NOSUPPORT*/ 1);
    }
}

JNIEXPORT jobject JNICALL
Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarServiceAppManagerService_get(JNIEnv* env,
                                                                                jobject,
                                                                                jstring _lidName)
{
    jclass lidValueCls = env->FindClass("com/mitsubishielectric/ahu/appservice/fcacarserviceinterface/LidValue");
    jmethodID lidValueNotSupportedMethodS = env->GetStaticMethodID(lidValueCls,
            "CreateErrNotSupported",
            "(Ljava/lang/String;)Lcom/mitsubishielectric/ahu/appservice/fcacarserviceinterface/LidValue;");
    jmethodID lidValueGenericMethodS = env->GetStaticMethodID(lidValueCls,
            "CreateErrGeneric",
            "(Ljava/lang/String;)Lcom/mitsubishielectric/ahu/appservice/fcacarserviceinterface/LidValue;");
    jmethodID lidValieCtorIntValue = env->GetMethodID(lidValueCls, "<init>", "(Ljava/lang/String;I)V");
    jmethodID lidValieCtorFloatValue = env->GetMethodID(lidValueCls, "<init>", "(Ljava/lang/String;F)V");

    const char* utf = env->GetStringUTFChars(_lidName, nullptr);
    if (!utf) {
        return env->CallStaticObjectMethod(lidValueCls, lidValueGenericMethodS, _lidName); // BAD ARG
    }
    std::string libName(utf, env->GetStringUTFLength(_lidName)); /// INFO: Used backward compatible with 7-bit ASCII
    env->ReleaseStringUTFChars(_lidName, utf);

    static int i = 0;
    switch (i++)
    {
    case 0: return env->CallStaticObjectMethod(lidValueCls, lidValueNotSupportedMethodS, _lidName); // NOSUPPORT
    case 1: return env->NewObject(lidValueCls, lidValieCtorIntValue, _lidName, (int)0);
    case 2: return env->NewObject(lidValueCls, lidValieCtorFloatValue, _lidName, (float)0.0f);
    }
    
    i = 0;
    return env->CallStaticObjectMethod(lidValueCls, lidValueGenericMethodS, _lidName); // GENERIC
}


JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getLidType(JNIEnv* env,
                                                                              jobject,
                                                                              jint lid,
                                                                              jobject errNo)
{
    static int i = 0;
    if (++i == 4) {
        i = 0;
    }

    return i;
}


#ifdef __cplusplus
}
#endif