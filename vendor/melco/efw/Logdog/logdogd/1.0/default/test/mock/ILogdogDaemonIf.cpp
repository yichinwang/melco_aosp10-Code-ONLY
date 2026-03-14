/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <mitsubishielectric/ahu/logdogd/1.0/ILogdogDaemonIf.h>

namespace mitsubishielectric {
namespace ahu {
namespace logdogd {
namespace V1_0 {

::android::hardware::Return<void> ILogdogDaemonIf::startInterface(bool isSystemReset)
{
    return ::android::hardware::Return<void>();
}

::android::hardware::Return<void> ILogdogDaemonIf::requestBackup(
    int32_t triggerKind,
    int32_t outputKind,
    int32_t priority,
    bool isInterrupt,
    const ::android::hardware::hidl_string& tagString)
{
    return ::android::hardware::Return<void>();
}

::android::hardware::Return<void> ILogdogDaemonIf::requestScreenshot(int32_t outputKind)
{
    return ::android::hardware::Return<void>();
}

::android::hardware::Return<void> ILogdogDaemonIf::notifyTimeUpdate()
{
    return ::android::hardware::Return<void>();
}

::android::hardware::Return<void> ILogdogDaemonIf::notifyCollectInfo(
    int32_t requestNo,
    const ::android::hardware::hidl_string& infoDirName)
{
    return ::android::hardware::Return<void>();
}

::android::hardware::Return<void> ILogdogDaemonIf::notifyPinRulesetResult(bool open, bool result)
{
    return ::android::hardware::Return<void>();
}

::android::hardware::Return<void> ILogdogDaemonIf::setExtLoggingEnabled(bool enabled)
{
    return ::android::hardware::Return<void>();
}

::android::hardware::Return<void> ILogdogDaemonIf::getExtLoggingEnabled()
{
    return ::android::hardware::Return<void>();
}

::android::hardware::Return<void> ILogdogDaemonIf::requestScreenCapture(int32_t outputKind)
{
    return ::android::hardware::Return<void>();
}

}  // namespace V1_0
}  // namespace logdogd
}  // namespace ahu
}  // namespace mitsubishielectric
