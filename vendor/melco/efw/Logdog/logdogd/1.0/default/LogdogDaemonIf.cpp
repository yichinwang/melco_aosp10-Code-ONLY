/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "logdogd"

#include "LogdogDaemonIf.h"
#include "externalif/RequestChecker.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogd {
namespace V1_0 {
namespace implementation {

LogdogDaemonIf::LogdogDaemonIf(const sp<ILogdogDaemonCallback>& callback, const wp<LogdogDaemonWrapper>& parent)
    : mCallback(callback), mParent(parent)
{
}

LogdogDaemonIf::~LogdogDaemonIf() {}

// Entity definition
android::wp<LogdogDaemonIf> RequestChecker::mp_logdogDaemonIf = nullptr;
std::deque<requestParamBase*> RequestChecker::m_requestQue;

//////////////////////////////////////////////////////////
// Callback function
//////////////////////////////////////////////////////////

void LogdogDaemonIf::onCallback(logdog_hal_event_t *halEvent)
{
    LDD_DEBUG_LOG("[LogdogDaemonIf::%s] in", __FUNCTION__);
    if (mCallback != 0) {
        switch(halEvent->type) {
        case DAEMON_EVENT_BACKUP_START:
            LDD_INFO_LOG("[LogdogDaemonIf::%s] DAEMON_EVENT_BACKUP_START", __FUNCTION__);
            mCallback->notifyLogStartResult(halEvent->isStarted, halEvent->kindExtraInfo, halEvent->isShowPopup);
            break;
        case DAEMON_EVENT_BACKUP_RESULT:
            LDD_INFO_LOG("[LogdogDaemonIf::%s] DAEMON_EVENT_BACKUP_RESULT", __FUNCTION__);
            mCallback->notifyLogEndResult(halEvent->isStarted, halEvent->isSuccess, halEvent->outputKind, halEvent->kindExtraInfo, halEvent->directoryName, halEvent->isShowPopup, halEvent->isBackupSkipped);
            break;
        case DAEMON_EVENT_REQUEST_SCREENSHOT_RESULT:
            LDD_INFO_LOG("[LogdogDaemonIf::%s] DAEMON_EVENT_REQUEST_SCREENSHOT_RESULT", __FUNCTION__);
            mCallback->notifyScreenCaptureEndResult(halEvent->isSuccess, halEvent->outputKind, halEvent->directoryName, halEvent->isShowPopup);
            break;
        case DAEMON_EVENT_REQUEST_COLLECTINFO:
            LDD_INFO_LOG("[LogdogDaemonIf::%s] DAEMON_EVENT_REQUEST_COLLECTINFO", __FUNCTION__);
            mCallback->daemonReqCollectInfo(halEvent->requestNo, halEvent->needsScreenCapture, halEvent->needsSystemResource, halEvent->isShipment);
            break;
        case DAEMON_EVENT_REQUEST_PIN_RULESET:
            LDD_INFO_LOG("[LogdogDaemonIf::%s] DAEMON_EVENT_REQUEST_PIN_RULESET", __FUNCTION__);
            mCallback->requestPinRuleset(halEvent->open);
            break;
        case DAEMON_EVENT_NOTIFY_EXTLOGING_ENABLED:
            LDD_INFO_LOG("[LogdogDaemonIf::%s] DAEMON_EVENT_NOTIFY_EXTLOGING_ENABLED", __FUNCTION__);
            mCallback->notifyExtLoggingEnabled(halEvent->isEnabled);
            break;
        case DAEMON_EVENT_NOTIFY_PERIODIC_LOGGING_TIMEOUT:
            LDD_INFO_LOG("[LogdogDaemonIf::%s] DAEMON_EVENT_NOTIFY_PERIODIC_LOGGING_TIMEOUT", __FUNCTION__);
            mCallback->notifyPeriodicLoggingTimeout(halEvent->periodicTimeout);
            break;
        default:
            LDD_ERROR_LOG("[LogdogDaemonIf::%s] unknown type[%d]", __FUNCTION__, halEvent->type);
            break;
        }
    }
}

// static
bool LogdogDaemonIf::callback(logdog_hal_event_t *halEvent, android::wp<LogdogDaemonIf> cookie)
{
    LDD_DEBUG_LOG("[LogdogDaemonIf::%s(%d)] in", __FUNCTION__, __LINE__);

    if (cookie != nullptr)
    {
        sp<LogdogDaemonIf> daemonIf = cookie.promote();
        if (daemonIf == 0) {
            LDD_ERROR_LOG("[LogdogDaemonIf::%s] daemonIf == 0", __FUNCTION__);
            return false;
        }
        daemonIf->onCallback(halEvent);
    }
    else
    {
        LDD_INFO_LOG("[LogdogDaemonIf::%s(%d)] LogdogServer is not running.", __FUNCTION__, __LINE__);
    }

    return true;
}

//////////////////////////////////////////////////////////
// Implementation of HAL interfaces
//////////////////////////////////////////////////////////

/**
 * Starts Logdog daemon interface.
 * Must be called immediately after ILogdogDaemonWrapper::createLogdogDaemonInterface.
 *
 * @param isSystemReset [in] true if called on System reset, false otherwise
 */
Return<void> LogdogDaemonIf::startInterface(bool isSystemReset)
{
    LDD_INFO_LOG("[LogdogDaemonIf::%s(%d)] start. isSystemReset=%s", __FUNCTION__, __LINE__, isSystemReset?"true":"false");

    RequestChecker::setRequestStartInterface(this, isSystemReset);

    LDD_DEBUG_LOG("[LogdogDaemonIf::%s(%d)] end.", __FUNCTION__, __LINE__);
    return Void();
}

/**
 * Requests for backup.
 *
 * @param triggerKind [in] Backup trigger type
 * @param outputKind [in] Output media type for backup request
 * @param priority [in] priority in which log acquisition will be processed (PRIORITY_RESET, PRIORITY_HIGH, PRIORITY_LOW)
 * @param isInterrupt [in] true: current log processing will be interrupted with this request (only effective if priority = RESET)
 * @param tagString [in] string to be used as the postfix of the Snapshot Log file name
 */
Return<void> LogdogDaemonIf::requestBackup(int32_t triggerKind, int32_t outputKind, int32_t priority, bool isInterrupt, const hidl_string& tagString)
{
    LDD_INFO_LOG("[LogdogDaemonIf::%s(%d)] start. triggerKind=%d, outputKind=%d, priority=%d, isInterrupt:%d, tagString=%s",
                    __FUNCTION__, __LINE__, triggerKind, outputKind, priority, isInterrupt, tagString.c_str());

    RequestChecker::setRequestSnapshot(triggerKind, outputKind, priority, isInterrupt, tagString);

    LDD_DEBUG_LOG("[LogdogDaemonIf::%s(%d)] end.", __FUNCTION__, __LINE__);
    return Void();
}

/**
 * Request for store EventLog to eMMC
 */
Return<void> LogdogDaemonIf::backupEventLog()
{
    LDD_INFO_LOG("[LogdogDaemonIf::%s(%d)] start.", __FUNCTION__, __LINE__);

    RequestChecker::backupEventLog();

    LDD_DEBUG_LOG("[LogdogDaemonIf::%s(%d)] end.", __FUNCTION__, __LINE__);
    return Void();
}

/**
 * Requests for capturing screenshot.
 *
 * @param outputKind [in] Output media type for backup request
 */
Return<void> LogdogDaemonIf::requestScreenshot(int32_t outputKind)
{
    LDD_INFO_LOG("[LogdogDaemonIf::%s(%d)] start. outputKind=%d", __FUNCTION__, __LINE__, outputKind);

    RequestChecker::setRequestScreenCapture(outputKind);

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
    return Void();
}

/**
 * Notifies collected info directory location to Logdog daemon.
 *
 * @param requestKind [in] request number
 * @param infoDirName [in] system info directory name
 */
Return<void> LogdogDaemonIf::notifyCollectInfo(int32_t requestNo, const hidl_string& infoDirName)
{
    LDD_INFO_LOG("[LogdogDaemonIf::%s(%d)] start. requestNo=%d, infoDirName=%s", __FUNCTION__, __LINE__, requestNo, infoDirName.c_str());

    RequestChecker::setRequestNotifyCollectInfo(requestNo, infoDirName);

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
    return Void();
}

/**
 * Notifies Logdog daemon of time update.
 *
 */
Return<void> LogdogDaemonIf::notifyTimeUpdate()
{
    LDD_INFO_LOG("[LogdogDaemonIf::%s(%d)] start.", __FUNCTION__, __LINE__);

    RequestChecker::setRequestNotifyTimeUpdate();

    LDD_DEBUG_LOG("[LogdogDaemonIf::%s(%d)] end.", __FUNCTION__, __LINE__);

    return Void();
}

/**
 * Notifies the result of the request for opening/closing port.
 *
 * @param open [in] true: open the port, false: close the port
 * @param result [in] Result of opening/closing ruleset true: success, false: failure
 */
Return<void> LogdogDaemonIf::notifyPinRulesetResult(bool open, bool result)
{
    LDD_INFO_LOG("[LogdogDaemonIf::%s(%d)] start. open=%s, result=%s", __FUNCTION__, __LINE__, open?"true":"false", result?"true":"false");

    RequestChecker::setRequestNotifyPinRulesetResult(open, result);

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
    return Void();
}

/**
 * Requests to set External Logging enabled/disabled.
 * Note) result can be get through notifyExtLoggingEnabled.
 *
 * @param enabled [in] External logger enabled true: ON, false: OFF
 */
Return<void> LogdogDaemonIf::setExtLoggingEnabled(bool enabled)
{
    if (isProductEnabled()) {
        return Void();
    }

    LDD_INFO_LOG("[LogdogDaemonIf::%s(%d)] start. enabled=%s", __FUNCTION__, __LINE__, enabled?"true":"false");

    RequestChecker::setRequestSetExtLoggingEnabled(enabled);

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
    return Void();
}

/**
 * Requests to get the value of External Loggeing enabled/disabled.
 * Note) result can be get through notifyExtLoggingEnabled.
 *
 */
Return<void> LogdogDaemonIf::getExtLoggingEnabled()
{
    LDD_INFO_LOG("[LogdogDaemonIf::%s(%d)] start.", __FUNCTION__, __LINE__);

    RequestChecker::setRequestGetExtLoggingEnabled();

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
    return Void();
}

//////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
Return<void> LogdogDaemonIf::requestScreenCapture(int32_t outputKind) {
    (void)outputKind;
    return Void();
}
//////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
//////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////


}  // namespace implementation
}  // namespace V1_0
}  // namespace logdogd
}  // namespace ahu
}  // namespace mitsubishielectric
