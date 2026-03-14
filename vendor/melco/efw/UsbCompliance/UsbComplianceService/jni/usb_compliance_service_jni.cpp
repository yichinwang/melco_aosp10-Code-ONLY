/* COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <jni.h>
#include <string>

#include "Error.h"
#include "usb_compliance_service_jni.h"
#include "UsbEventObserver.h"
#include "UEvent.h"

#include "Log.h"
#include "UsbComplianceServiceJniLog.h"

static JavaVM *sJvm = NULL;
static jobject sObj = NULL;
static jclass  sCls = NULL;

using namespace com::mitsubishielectric::ahu::usbcomplianceservice;
namespace common = com::mitsubishielectric::ahu::common;

using common::MLOGD;
using common::MLOGE;
using common::MLOGV;
using common::MLOGW;

std::unique_ptr<UsbEventObserver<WorkerThreadPolicy>> mUsbEventObserver(new UsbEventObserver<WorkerThreadPolicy>(std::make_unique<UEvent>()));

#define USB_COMPLIANCE_PACKAGE_NAME "com/mitsubishielectric/ahu/efw/usbcomplianceservice/UsbComplianceService"

/**
 * JNI
 * @param vm  JAVA VM
 * @param reserved  reserve
 * @return JNI
 */
jint JNI_OnLoad(JavaVM* vm, void* reserved)
{
    sJvm = vm;
    (void)reserved;
    InitializeUsbComplianceJniLogMessages();
    MLOGD(common::FunctionID::usbc_service_jni, LogID::JNI_Started);
    return JNI_VERSION_1_6;
}

void JNICALL JNI_OnUnload(JavaVM* vm, void* reserved) {
    (void)vm;
    (void)reserved;
    MLOGD(common::FunctionID::usbc_service_jni, LogID::JNI_Stopped);
    TerminateUsbComplianceJniLogMessages();
}

/**
 * Class:     com_mitsubishielectric_ahu_efw_usbcomplianceservice_UsbComplianceService
 * Method:    initNativeResource
 * Signature: ()V
 */
JNIEXPORT void JNICALL Java_com_mitsubishielectric_ahu_efw_usbcomplianceservice_UsbComplianceService_initNativeResource(
        JNIEnv *env, jobject obj)
{
    MLOGD(common::FunctionID::usbc_service_jni, LogID::InitNativeResources);
    sObj = env->NewGlobalRef(obj);
    sCls = (jclass) env->NewGlobalRef(env->FindClass(USB_COMPLIANCE_PACKAGE_NAME));
    mUsbEventObserver->setUsbErrorCallback(onErrorEvent);
    mUsbEventObserver->startEventWait();
}

/**
 * Class:     com_mitsubishielectric_ahu_efw_usbcomplianceservice_UsbComplianceService
 * Method:    terminateNativeResource
 * Signature: ()V
 */
JNIEXPORT void JNICALL Java_com_mitsubishielectric_ahu_efw_usbcomplianceservice_UsbComplianceService_terminateNativeResource(
        JNIEnv *env, jobject obj)
{
    MLOGD(common::FunctionID::usbc_service_jni, LogID::TerminateNativeResources);
    (void)env;
    (void)obj;
    env->DeleteGlobalRef(sObj);
    sObj = NULL;
    sJvm->DestroyJavaVM();
}

/**
 * Get JNIEnv pointer and jclass.
 * @param env JNIEnv
 * @param pCls jclass
 * @return common::Error::ERR_SUCCESS/common::Error::ERR_FAILED
 */
int getEnvAndClass(JNIEnv **env, jclass *pCls)
{
    int result = common::Error::ERR_FAILED;
    // double check it's all ok
    int getEnvStat = sJvm->GetEnv((void **)env, JNI_VERSION_1_6);

    if (getEnvStat == JNI_EDETACHED)
    {
        result = sJvm->AttachCurrentThread(env, NULL);
        if (result == common::Error::ERR_SUCCESS)
        {
            *pCls = sCls;
        }
        else
        {
            MLOGF(common::FunctionID::usbc_service_jni, LogID::AttachCurrentThreadFailed, result);
            result = common::Error::ERR_FAILED;
        }
    }
    else if (getEnvStat == JNI_OK)
    {
        *pCls = sCls;
        result = common::Error::ERR_SUCCESS;
    }
    else
    {
        MLOGF(common::FunctionID::usbc_service_jni, LogID::GetEnvFailed, getEnvStat);
        result = common::Error::ERR_FAILED;
    }

    return result;
}

/**
 * @param buffer Receive message buffer
 * @param len Receive message length
 * @return common::Error::ERR_SUCCESS/common::Error::ERR_FAILED
 */
int onErrorEvent(std::string message)
{
    jclass    jcls;
    jmethodID mid;
    JNIEnv    *env;
    int result = common::Error::ERR_FAILED;
    MLOGD(common::FunctionID::usbc_service_jni, LogID::ErrorEventReceived);

    result = getEnvAndClass(&env, &jcls);
    if (result == common::Error::ERR_SUCCESS)
    {
        jbyteArray byteArrayData = env->NewByteArray(message.size());
        env->SetByteArrayRegion(byteArrayData, 0, message.size(), (jbyte*) message.c_str());
        mid = env->GetMethodID(jcls, "onErrorEvent", "([B)V");

        if (mid)
        {
            env->CallVoidMethod(sObj, mid, byteArrayData);
        }
        else
        {
            MLOGF(common::FunctionID::usbc_service_jni, LogID::GetMethodIDFailed);
            result = common::Error::ERR_FAILED;
        }

        env->DeleteLocalRef(byteArrayData);
    }
    else
    {
        MLOGF(common::FunctionID::usbc_service_jni, LogID::GetEnvAndClassFailed);
        result = common::Error::ERR_FAILED;
    }

    return result;
}
