/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <LogdogDaemonCallback.h>

LogdogDaemonCallback::LogdogDaemonCallback(
    ::android::sp<mitsubishielectric::ahu::logdogd::V1_0::ILogdogDaemonIf>& _logdogDaemonIf)
    : logdogDaemonIf(_logdogDaemonIf)
    , count_notifyBackupStartSucc(0)
    , count_notifyBackupStartFail(0)
    , count_notifyBackupResultSucc(0)
    , count_notifyBackupResultFail(0)
    , count_notifyLogStartResultSucc(0)
    , count_notifyLogStartResultFail(0)
    , count_notifyLogEndResultSucc(0)
    , count_notifyLogEndResultFail(0)
    , count_notifyLogEndResultMoveSucc(0)
    , count_notifyLogEndResultMoveFail(0)
    , periodicLoggingTimeout(0)
{
};

::android::hardware::Return<void> LogdogDaemonCallback::notifyBackupStart(bool isStarted,
    int32_t enabledExtraInfo,
    int32_t outputKind,
    int32_t kindExtraInfo,
    int32_t triggerKind,
    bool isShowPopup)
{
    printf("LogdogDaemonCallback::notifyBackupStart\n");
    if (isStarted) {
        ++count_notifyBackupStartSucc;
    }
    else {
        ++count_notifyBackupStartFail;
    }
    return ::android::hardware::Return<void>();
}

::android::hardware::Return<void> LogdogDaemonCallback::notifyBackupResult(
    bool isSuccess,
    int32_t enabledExtraInfo,
    int32_t outputKind,
    int32_t kindExtraInfo,
    int32_t triggerKind,
    const ::android::hardware::hidl_string& directoryName,
    bool isShowPopup)
{
    printf("LogdogDaemonCallback::notifyBackupResult\n");
    if (isSuccess) {
        ++count_notifyBackupResultSucc;
    }
    else {
        ++count_notifyBackupResultFail;
    }
    return ::android::hardware::Return<void>();
}

::android::hardware::Return<void> LogdogDaemonCallback::notifyRequestScreenshotResult(
    bool isSuccess,
    int32_t enabledExtraInfo,
    int32_t outputKind,
    const ::android::hardware::hidl_string& directoryName,
    bool isShowPopup)
{
    printf("LogdogDaemonCallback::notifyRequestScreenshotResult\n");
    return ::android::hardware::Return<void>();
}

::android::hardware::Return<void> LogdogDaemonCallback::daemonReqCollectInfo(
    int32_t requestNo,
    bool needsScreenCapture,
    bool needsSystemResource,
    bool isShowPopup)
{
    printf("LogdogDaemonCallback::daemonReqCollectInfo\n");
    if (logdogDaemonIf != nullptr) {
        logdogDaemonIf->notifyCollectInfo(requestNo,
                                          ::android::hardware::hidl_string("snapshot_001"));
    }
    return ::android::hardware::Return<void>();
}

::android::hardware::Return<void> LogdogDaemonCallback::requestPinRuleset(bool open)
{
    printf("LogdogDaemonCallback::requestPinRuleset\n");
    return ::android::hardware::Return<void>();
}

::android::hardware::Return<void> LogdogDaemonCallback::notifyExtLoggingEnabled(bool enabled)
{
    printf("LogdogDaemonCallback::notifyExtLoggingEnabled\n");
    return ::android::hardware::Return<void>();
}

::android::hardware::Return<void> LogdogDaemonCallback::notifyLogStartResult(
    bool result,
    int32_t kindExtraInfo,
    bool isShowPopup)
{
    printf("LogdogDaemonCallback::notifyLogStartResult(%s)\n", result ? "true" : "false");
    if (result) {
        ++count_notifyLogStartResultSucc;
    }
    else {
        ++count_notifyLogStartResultFail;
    }
    return ::android::hardware::Return<void>();
}

::android::hardware::Return<void> LogdogDaemonCallback::notifyLogEndResult(
    bool logResult,
    bool moveResult,
    int32_t outputKind,
    int32_t kindExtraInfo,
    const ::android::hardware::hidl_string& fileName,
    bool isShowPopup,
    bool isBackupSkipped)
{
    printf("LogdogDaemonCallback::notifyLogEndResult(%s, %s)\n",
           logResult ? "true" : "false", moveResult ? "true" : "false");
    if (logResult) {
        ++count_notifyLogEndResultSucc;
    }
    else {
        ++count_notifyLogEndResultFail;
    }
    if (moveResult) {
        ++count_notifyLogEndResultMoveSucc;
    }
    else {
        ++count_notifyLogEndResultMoveFail;
    }
    return ::android::hardware::Return<void>();
}

::android::hardware::Return<void> LogdogDaemonCallback::notifyScreenCaptureEndResult(
    bool result,
    int32_t outputKind,
    const ::android::hardware::hidl_string& fileName,
    bool isShowPopup)
{
    printf("LogdogDaemonCallback::notifyScreenCaptureEndResult\n");
    return ::android::hardware::Return<void>();
}

::android::hardware::Return<void> LogdogDaemonCallback::notifyPeriodicLoggingTimeout(
    int32_t periodicTimeout)
{
    printf("LogdogDaemonCallback::periodicLoggingTimeout(%d)\n", periodicTimeout);
    periodicLoggingTimeout = periodicTimeout;
    return ::android::hardware::Return<void>();
}
