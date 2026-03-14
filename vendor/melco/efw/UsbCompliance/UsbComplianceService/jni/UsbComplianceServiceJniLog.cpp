/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "UsbComplianceServiceJniLog.h"

#include "Log.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace usbcomplianceservice {

void InitializeUsbComplianceJniLogMessages()
{
    const common::LogMessageFormats usbComplianceJniLogMessages =
    {
        {LogID::JNI_Started,                "jni started\n"},
        {LogID::JNI_Stopped,                "jni stopped\n"},
        {LogID::InitNativeResources,        "init native resources\n"},
        {LogID::TerminateNativeResources,   "terminate native resources\n"},
        {LogID::AttachCurrentThreadFailed,  "AttachCurrentThread is failed. Result=%d\n"},
        {LogID::GetEnvFailed,               "GetEnv is failed. Result=%d\n"},
        {LogID::ErrorEventReceived,         "Error event received\n"},
        {LogID::GetMethodIDFailed,          "GetMethodID is failed\n"},
        {LogID::GetEnvAndClassFailed,       "GetEnvAndClass is failed\n"},

        {LogID::UEventInitFailed,           "UEvent init is failed <= 0\n"},
        {LogID::WaitUEvent,                 "Wait for uevent\n"},
        {LogID::WaitUEventFailed,           "Wait for uevent is failed, errno=%d\n"},
        {LogID::ReceivedUEventMessage,      "Received uevent message %s\n"},
        {LogID::UEventMatch,                "UEvent match: %s\n"},
    };

    common::InitializeFunctionID(common::FunctionID::usbc_service_jni, usbComplianceJniLogMessages);
}
void TerminateUsbComplianceJniLogMessages()
{
    common::TerminateFunctionID(common::FunctionID::usbc_service_jni);
}

} // cpucom
} // ahu
} // usbcomplianceservice
} // com