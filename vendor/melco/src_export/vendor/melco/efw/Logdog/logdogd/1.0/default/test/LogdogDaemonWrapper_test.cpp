/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#ifdef private
#undef private
#endif
#include "gmock/gmock.h"
#include <gtest/gtest.h>
#define private public

#include "LogdogDaemonWrapper.h"
#include <mitsubishielectric/ahu/logdogd/1.0/ILogdogDaemonWrapper.h>

using android::sp;

namespace
{

using mitsubishielectric::ahu::logdogd::V1_0::ILogdogDaemonWrapper;
using mitsubishielectric::ahu::logdogd::V1_0::implementation::
    LogdogDaemonWrapper;
// using
// mitsubishielectric::ahu::logdogd::V1_0::ILogdogDaemonWrapper::createLogdogDaemonInterface_cb;

void _hidl_cb_foo(int32_t result, const sp<mitsubishielectric::ahu::logdogd::V1_0::ILogdogDaemonIf>& daemonif)
{
    return;
}

ILogdogDaemonWrapper* obj = nullptr;

namespace  {
struct LogdogDaemonCallback: public mitsubishielectric::ahu::logdogd::V1_0::ILogdogDaemonCallback {
    virtual bool isRemote() const override { return false; }

    virtual ::android::hardware::Return<void> notifyBackupStart(bool isStarted,
                                                                int32_t enabledExtraInfo,
                                                                int32_t outputKind,
                                                                int32_t kindExtraInfo,
                                                                int32_t triggerKind,
                                                                bool isShowPopup) { return ::android::hardware::Void(); };

    virtual ::android::hardware::Return<void> notifyBackupResult(
        bool isSuccess,
        int32_t enabledExtraInfo,
        int32_t outputKind,
        int32_t kindExtraInfo,
        int32_t triggerKind,
        const ::android::hardware::hidl_string& directoryName,
        bool isShowPopup) { return ::android::hardware::Void(); };

    virtual ::android::hardware::Return<void> notifyRequestScreenshotResult(
        bool isSuccess,
        int32_t enabledExtraInfo,
        int32_t outputKind,
        const ::android::hardware::hidl_string& directoryName,
        bool isShowPopup) { return ::android::hardware::Void(); };

    virtual ::android::hardware::Return<void> daemonReqCollectInfo(int32_t requestNo,
                                                                   bool needsScreenCapture,
                                                                   bool needsSystemResource,
                                                                   bool isShipment) { return ::android::hardware::Void(); };

    virtual ::android::hardware::Return<void> requestPinRuleset(bool open) { return ::android::hardware::Void(); };

    virtual ::android::hardware::Return<void> notifyExtLoggingEnabled(bool enabled) { return ::android::hardware::Void(); };

    virtual ::android::hardware::Return<void> notifyLogStartResult(bool result,
                                                                   int32_t kindExtraInfo,
                                                                   bool isShowPopup) { return ::android::hardware::Void(); };

    virtual ::android::hardware::Return<void> notifyLogEndResult(
        bool logResult,
        bool moveResult,
        int32_t outputKind,
        int32_t kindExtraInfo,
        const ::android::hardware::hidl_string& fileName,
        bool isShowPopup,
        bool isBackupSkipped) { return ::android::hardware::Void(); };

    virtual ::android::hardware::Return<void> notifyScreenCaptureEndResult(
        bool result,
        int32_t outputKind,
        const ::android::hardware::hidl_string& fileName,
        bool isShowPopup) { return ::android::hardware::Void(); };

    virtual ::android::hardware::Return<void> notifyPeriodicLoggingTimeout(
            int32_t periodicTimeout) { return ::android::hardware::Void(); };
};
}

TEST(LogdogDaemonWrapperTest, createLogdogDaemonInterface)
{
    std::cerr << "LogdogDaemonWrapperTest_0" << std::endl;
    obj = LogdogDaemonWrapper::getInstance();

    sp<mitsubishielectric::ahu::logdogd::V1_0::ILogdogDaemonCallback> sp_obj;
    sp_obj = new LogdogDaemonCallback();
    mitsubishielectric::ahu::logdogd::V1_0::ILogdogDaemonWrapper::
        createLogdogDaemonInterface_cb _hidl_cb;
    _hidl_cb = _hidl_cb_foo;
    obj->createLogdogDaemonInterface(sp_obj, _hidl_cb);
    std::cerr << "LogdogDaemonWrapperTest_1" << std::endl;
}

TEST(LogdogDaemonWrapperTest, struct_LogdogDaemonWrapper)
{
    LogdogDaemonWrapper* obj2 = new LogdogDaemonWrapper;
    delete obj2;
}

} // namespace
