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

#include "LogdogDaemonIf.h"

namespace
{

using ::android::sp;
using ::android::wp;
using ::android::hardware::hidl_string;
using mitsubishielectric::ahu::logdogd::V1_0::implementation::
    logdog_hal_event_t;
using mitsubishielectric::ahu::logdogd::V1_0::implementation::LogdogDaemonIf;
using mitsubishielectric::ahu::logdogd::V1_0::implementation::
    LogdogDaemonWrapper;

using mitsubishielectric::ahu::logdogd::V1_0::implementation::
    DAEMON_EVENT_BACKUP_RESULT;
using mitsubishielectric::ahu::logdogd::V1_0::implementation::
    DAEMON_EVENT_BACKUP_START;
using mitsubishielectric::ahu::logdogd::V1_0::implementation::
    DAEMON_EVENT_NOTIFY_EXTLOGING_ENABLED;
using mitsubishielectric::ahu::logdogd::V1_0::implementation::
    DAEMON_EVENT_REQUEST_COLLECTINFO;
using mitsubishielectric::ahu::logdogd::V1_0::implementation::
    DAEMON_EVENT_REQUEST_PIN_RULESET;
using mitsubishielectric::ahu::logdogd::V1_0::implementation::
    DAEMON_EVENT_REQUEST_SCREENSHOT_RESULT;

LogdogDaemonIf* obj = nullptr;
logdog_hal_event_t ev;
sp<mitsubishielectric::ahu::logdogd::V1_0::ILogdogDaemonCallback> mCallback;
wp<LogdogDaemonWrapper> mParent;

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

TEST(LogdogDaemonIfTest, createAndInitializeObject)
{
    std::cerr << "LogdogDaemonIfTest_0" << std::endl;
    mCallback = new LogdogDaemonCallback();
    obj = new LogdogDaemonIf(mCallback, mParent);
}

TEST(LogdogDaemonIfTest, onCallback)
{
    ev.type = DAEMON_EVENT_BACKUP_START;
    obj->onCallback(&ev);
    ev.type = DAEMON_EVENT_BACKUP_RESULT;
    obj->onCallback(&ev);
    ev.type = DAEMON_EVENT_REQUEST_SCREENSHOT_RESULT;
    obj->onCallback(&ev);
    ev.type = DAEMON_EVENT_REQUEST_COLLECTINFO;
    obj->onCallback(&ev);
    ev.type = DAEMON_EVENT_REQUEST_PIN_RULESET;
    obj->onCallback(&ev);
    ev.type = DAEMON_EVENT_NOTIFY_EXTLOGING_ENABLED;
    obj->onCallback(&ev);
    ev.type = 6;
    obj->onCallback(&ev);
}

TEST(LogdogDaemonIfTest, callback)
{
    wp<LogdogDaemonIf> cookie;
    ev.type = DAEMON_EVENT_BACKUP_START;

    LogdogDaemonIf::callback(&ev, cookie);

    cookie = obj;
    LogdogDaemonIf::callback(&ev, cookie);
}

TEST(LogdogDaemonIfTest, startInterface)
{
    obj->startInterface(false);
    obj->startInterface(true);
}

TEST(LogdogDaemonIfTest, requestBackup)
{
    hidl_string str;
    obj->requestBackup(0, 0, 0, false, str);
}

TEST(LogdogDaemonIfTest, requestScreenshot) { obj->requestScreenshot(0); }

TEST(LogdogDaemonIfTest, notifyCollectInfo)
{
    hidl_string str;
    obj->notifyCollectInfo(0, str);
}

TEST(LogdogDaemonIfTest, notifyTimeUpdate) { obj->notifyTimeUpdate(); }

TEST(LogdogDaemonIfTest, setExtLoggingEnabled)
{
    obj->setExtLoggingEnabled(true);
    obj->setExtLoggingEnabled(false);
}

TEST(LogdogDaemonIfTest, getExtLoggingEnabled)
{
    obj->getExtLoggingEnabled();
}

TEST(LogdogDaemonIfTest, requestScreenCapture)
{
    obj->requestScreenCapture(0);
}

TEST(LogdogDaemonIfTest, notifyPinRulesetResult)
{
    obj->notifyPinRulesetResult(true, true);
    obj->notifyPinRulesetResult(false, false);
    obj->notifyPinRulesetResult(true, false);
    obj->notifyPinRulesetResult(false, true);
}

TEST(LogdogDaemonIfTest, deleteObject)
{
    std::cerr << "LogdogDaemonIfTest_1" << std::endl;
    // private
    // delete obj;
}

} // namespace
