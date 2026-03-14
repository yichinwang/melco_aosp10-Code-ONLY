/**
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "DebugAuthSocketListener.h"
#include "nativehelper/JNIHelp.h"
#include <vector>
#include <mutex>

using namespace com::mitsubishielectric::ahu::dauthlib;

static JNIEnv* jEnv;
static JavaVM* sJvm;

static jobject sObj;
static jmethodID method_onNotify = nullptr;
static IDebugAuthClient* dauth_client = nullptr;
std::mutex dac_mutex;

static const char* DAUTH = "com/mitsubishielectric/ahu/efw/lib/dauth/SecurityNotificationReceiver";


void notify_java(bool enabled, uint32_t seqId)
{
    if (sJvm == nullptr || jEnv == nullptr)
    {
        goto err_case;
    }

    if (sJvm->AttachCurrentThread(&jEnv, nullptr))
    {
        goto err_case;
    }

    jEnv->CallVoidMethod(sObj, method_onNotify, enabled, seqId);
    sJvm->DetachCurrentThread();

err_case:
    return;
}

static void createNative(JNIEnv* env, jobject object)
{
    std::lock_guard<std::mutex> guard(dac_mutex);

    if (dauth_client == nullptr)
    {
        IDebugAuthClient* da = DebugAuthSocketBuilder::createDebugAuthClient(notify_java);
        if (da != nullptr && env != nullptr)
        {
            jEnv = env;
            sObj = jEnv->NewGlobalRef(object);
            dauth_client = da;
        }
        else
        {
            delete da;
            da = nullptr;
        }
    }
}

static void startNative([[maybe_unused]]JNIEnv* env, [[maybe_unused]]jobject object)
{
    if (dauth_client != nullptr)
    {
        dauth_client->start();
    }
}

static void stopNative(JNIEnv* env, jobject)
{
    std::lock_guard<std::mutex> guard(dac_mutex);

    if (dauth_client != nullptr)
    {
        dauth_client->stop();
        delete dauth_client;
        dauth_client = nullptr;
    }

    if (env != nullptr && sObj != nullptr)
    {
        env->DeleteGlobalRef(sObj);
    }
}

static void onNotifyInitNative(JNIEnv* env, jclass clazz)
{
    std::lock_guard<std::mutex> guard(dac_mutex);

    if (method_onNotify == nullptr)
    {
        method_onNotify = env->GetMethodID(clazz, "onNotify", "(ZJ)V");
    }
}

static JNINativeMethod sMethods[] =
{
    {"createNative", "()V", (void*)createNative},
    {"onNotifyInitNative", "()V", (void*)onNotifyInitNative},
    {"stopNative", "()V", (void*)stopNative},
    {"startNative", "()V", (void*)startNative},
};

jint JNI_OnLoad(JavaVM* vm, void*)
{
    JNIEnv* e;
    sJvm = vm;

    if (vm->GetEnv((void**)&e, JNI_VERSION_1_6))
    {
        return JNI_ERR;
    }

    if (jniRegisterNativeMethods(e, DAUTH, sMethods, NELEM(sMethods)) < 0)
    {
        return JNI_ERR;
    }

    return JNI_VERSION_1_6;
}
