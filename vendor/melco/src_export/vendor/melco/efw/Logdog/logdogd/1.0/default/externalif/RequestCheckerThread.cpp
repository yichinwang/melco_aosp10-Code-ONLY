/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include "logdogd.h"
#include "RequestCheckerThread.h"
#include "LogBackupManager.h"
#include "ConfigFileManager.h"
#include "MainFunction.h"
#include "CollectInfoManagerThread.h"
#include "LogdogParamFileManager.h"

using mitsubishielectric::ahu::logdogd::V1_0::implementation::RequestChecker;

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

RequestCheckerThread::RequestCheckerThread()
 : ThreadBase("requestchecker"),
   m_logdogServiceInitialized(false)
{
    
    
    setSleepTime(10);
}

void RequestCheckerThread::threadProc()
{
    checkRequestLogdogDaemonIf();
    checkRequestLogdogDaemonVpdIf();
}

void RequestCheckerThread::checkRequestLogdogDaemonIf()
{
    while (RequestChecker::isQueue())
    {
        requestParamBase* param = RequestChecker::getQueue();
        switch (param->reqType)
        {
            case mitsubishielectric::ahu::logdogd::V1_0::implementation::LDD_SERVICE_REQ_TYPE_START_IF:
                execStartInterface((requestParamStartInterface*)param);
                break;
            case mitsubishielectric::ahu::logdogd::V1_0::implementation::LDD_SERVICE_REQ_TYPE_REQ_SNAPSHOT:
                execSnapshot((requestParamSnapshot*)param);
                break;
            case mitsubishielectric::ahu::logdogd::V1_0::implementation::LDD_SERVICE_REQ_TYPE_REQ_SCREENCAPTURE:
            case mitsubishielectric::ahu::logdogd::V1_0::implementation::LDD_SERVICE_REQ_TYPE_REQ_SCREENCAPTURE_ADB:
                execScreenCapture((requestParamScreenCapture*)param);
                break;
            case mitsubishielectric::ahu::logdogd::V1_0::implementation::LDD_SERVICE_REQ_TYPE_NOTIFY_COLLECTINFO:
                execNotifyCollectInfo((requestParamNotifyCollectInfo*)param);
                break;
            case mitsubishielectric::ahu::logdogd::V1_0::implementation::LDD_SERVICE_REQ_TYPE_NOTIFY_TIMEUPDATE:
                execNotifyTimeUpdate((requestParamTimeUpdate*)param);
                break;
            case mitsubishielectric::ahu::logdogd::V1_0::implementation::LDD_SERVICE_REQ_TYPE_NOTIFY_PIN_RULESET_RESULT:
                execNotifyPinRulesetResult((requestParamNotifyPinRulesetResult*)param);
                break;
            case mitsubishielectric::ahu::logdogd::V1_0::implementation::LDD_SERVICE_REQ_TYPE_SET_EXTLOGGING_ENABLED:
                execSetExtLoggingEnabled((requestParamSetExtLoggingEnabled*)param);
                break;
            case mitsubishielectric::ahu::logdogd::V1_0::implementation::LDD_SERVICE_REQ_TYPE_GET_EXTLOGGING_ENABLED:
                execGetExtLoggingEnabled((requestParamGetExtLoggingEnabled*)param);
                break;
            case mitsubishielectric::ahu::logdogd::V1_0::implementation::LDD_SERVICE_REQ_TYPE_BACKUP_EVENT_LOG:
                execBackupEventLog((requestParamBackupEventLog*)param);
                break;
            default:
                LDD_WARN_LOG("[%s] Unknown reqType[%d]", __FUNCTION__, param->reqType);
                break;
        }
        delete param;
    }
}

void RequestCheckerThread::execStartInterface(requestParamStartInterface* param)
{
    LDD_INFO_LOG("[%s] Request StartInterface", __FUNCTION__);

    RequestChecker::setLogdogDaemonIf(param->logdogDaemonIf);

    if (!m_logdogServiceInitialized)
    {
        LDD_INFO_LOG("[%s] First logdog service initialized", __FUNCTION__);
        m_logdogServiceInitialized = true;

        
        execExLoggerStartup();
    }
    else
    {
        if (param->isSystemReset)
        {
            
            LDD_INFO_LOG("[%s] Multiple times logdog service initialized", __FUNCTION__);
        }
    }
}

void RequestCheckerThread::execExLoggerStartup()
{
    std::string param = LogdogParamFileManager::getInstance().getParamFileValue(LDD_PARAM_FILE_LOGDOG_OUTPUT_STORAGE_KEY);
    LDD_INFO_LOG("[%s] Param File value[%s]", __FUNCTION__, param.c_str());

    bool portOpen = false;

    



    if(param == LDD_PARAM_FILE_OUTPUT_STORAGE_EXTERNAL_ON)
    {
        
        LDD_INFO_LOG("[%s] Start External Logger daemon", __FUNCTION__);
        portOpen = true;
    }
    else if(param == LDD_PARAM_FILE_DEFAULT_PARAM)
    {
        LDD_INFO_LOG("[%s] Param File UNREAD [%s]", __FUNCTION__, LDD_PARAM_FILE_LOGDOG_OUTPUT_STORAGE_KEY.c_str());
        
        LogdogParamFileManager::getInstance().setParamFileValue(LDD_PARAM_FILE_LOGDOG_OUTPUT_STORAGE_KEY, LDD_PARAM_FILE_OUTPUT_STORAGE_DEFAULT, true);
    }
    else
    {
        LDD_INFO_LOG("[%s] External Logger Function OFF [%s]", __FUNCTION__, LDD_PARAM_FILE_LOGDOG_OUTPUT_STORAGE_KEY.c_str());
    }

    if (isProductEnabled()) {
        return;
    }

#ifdef LDD_PCSIM_ON
    if (portOpen)
    {
        
        requestParamNotifyPinRulesetResult param;
        param.result = true;
        param.open = true;
        execNotifyPinRulesetResult(&param);
    }
#else
    
    
    logdogd::V1_0::implementation::logdog_hal_event_t ev;
    ev.type = logdogd::V1_0::implementation::DAEMON_EVENT_REQUEST_PIN_RULESET;
    ev.open = portOpen;
    logdogd::V1_0::implementation::LogdogDaemonIf::callback(&ev, RequestChecker::getLogdogDaemonIf());
#endif
}

void RequestCheckerThread::execSnapshot(requestParamSnapshot* param)
{
    LDD_INFO_LOG("[%s] Request Snapshot", __FUNCTION__);

    if (ConfigFileManager::getInstance().getLogdogConfig()->getBackupTriggerEnabled(LDD_BACKUP_TYPE_EXTERNAL_TRIGGER))
    {
        int internalPriority;
        if (param->priority == logdogd::V1_0::implementation::PRIORITY_RESET)
        {
            if (param->isInterrupt == true)
            {
                internalPriority = LDD_PRIORITY_INTERNAL_SPECIAL_HIGH;
            }
            else
            {
                internalPriority = LDD_PRIORITY_INTERNAL_SPECIAL_MID;
            }
        }
        else if (param->priority == logdogd::V1_0::implementation::PRIORITY_HIGH)
        {
            internalPriority = LDD_PRIORITY_INTERNAL_HIGH;
        }
        else
        {
            internalPriority = LDD_PRIORITY_INTERNAL_LOW;
        }

        int result = LogBackupManager::getInstance()->requestLogBackup(param->outputKind, LDD_EXT_KIND_SNAPSHOT, param->triggerKind, internalPriority, param->tagString);
        if ((result == LDD_MSG_RESULT_SUCCESS) ||
            (result == LDD_MSG_RESULT_ERR_SCREENSHOT_FAILED))
        {
            LDD_INFO_LOG("[%s] LogdogDaemon started to Log Backup. result:%d", __FUNCTION__, result);
        }
        else
        {
            LDD_ERROR_LOG("[%s] LogdogDaemon failed to Log Backup. result:%d", __FUNCTION__, result);
        }
    }
    else
    {
        LDD_WARN_LOG("[%s] SnapshotLog trigger not enabled(external backup)", __FUNCTION__);
        
        logdogd::V1_0::implementation::logdog_hal_event_t ev;
        ev.type = logdogd::V1_0::implementation::DAEMON_EVENT_BACKUP_START;
        ev.isStarted = false;
        ev.enabledExtraInfo = logdogd::V1_0::implementation::ENABLE_INFO_OTHER;
        ev.outputKind = param->outputKind;
        ev.kindExtraInfo = logdogd::V1_0::implementation::EXT_KIND_SNAPSHOT;
        ev.triggerKind = param->triggerKind;
        ev.isShowPopup = true;
        logdogd::V1_0::implementation::LogdogDaemonIf::callback(&ev, RequestChecker::getLogdogDaemonIf());
    }
}

void RequestCheckerThread::execBackupEventLog(requestParamBackupEventLog* param)
{
    LDD_INFO_LOG("[%s] Request BackupEventLog", __FUNCTION__);

    MainFunction::getInstance()->backupEventLog();
}

void RequestCheckerThread::execScreenCapture(requestParamScreenCapture* param)
{
    LDD_INFO_LOG("[%s] Request ScreenCapture", __FUNCTION__);

    LDD_COLLECTINFO_REQUEST_KIND requestKind = LDD_COLLECTINFO_REQUEST_KIND_SCREENCAPTURE_DIAG;
    if (param->reqType == logdogd::V1_0::implementation::LDD_SERVICE_REQ_TYPE_REQ_SCREENCAPTURE_ADB) {
        requestKind = LDD_COLLECTINFO_REQUEST_KIND_SCREENCAPTURE_INTERNAL;
    }
    int requestNo = CollectInfoManagerThread::getInstance()->setAcquireRequest(param->outputKind, requestKind);
    if (requestNo == -1)
    {
        
        CollectInfoManagerThread::getInstance()->notifyRequestScreenCaptureResult(false, LDD_MSG_RESULT_ERR_BUSY, param->outputKind, "");
    }
}

void RequestCheckerThread::execNotifyCollectInfo(requestParamNotifyCollectInfo* param)
{
    LDD_INFO_LOG("[%s] Request NotifyCollectInfo", __FUNCTION__);

    
    CollectInfoManagerThread::getInstance()->setAcquireComplete(param->requestNo, param->imageDirName);
}



void RequestCheckerThread::execNotifyTimeUpdate(requestParamTimeUpdate* param)
{
    LDD_INFO_LOG("[%s] Request NotifyTimeUpdate", __FUNCTION__);

    MainFunction::getInstance()->timeUpdate();
}

void RequestCheckerThread::execNotifyPinRulesetResult(requestParamNotifyPinRulesetResult* param)
{
    LDD_INFO_LOG("[%s] NotifyPinRulesetResult", __FUNCTION__);




    if (param->result)
    {
        if (param->open)
        {
            
            logdogdaemon::MainFunction::getInstance()->execExternalLoggerConnectStartup();
        }
        else
        {
            
            LDD_INFO_LOG("[%s] port close success.", __FUNCTION__);
        }
    }
    else
    {
        
        LDD_ERROR_LOG("[%s] port coltrol failed result[%d] open[%d]", __FUNCTION__, param->result, param->open);
    }
}

void RequestCheckerThread::execSetExtLoggingEnabled(requestParamSetExtLoggingEnabled* param)
{
    LDD_INFO_LOG("[%s] SetExtLoggingEnabled", __FUNCTION__);

    
    std::string strEnabled = LDD_PARAM_FILE_OUTPUT_STORAGE_DEFAULT;
    if (param->enabled)
    {
        strEnabled = LDD_PARAM_FILE_OUTPUT_STORAGE_EXTERNAL_ON;
    }
    LogdogParamFileManager::getInstance().setParamFileValue(LDD_PARAM_FILE_LOGDOG_OUTPUT_STORAGE_KEY, strEnabled, true);

    
    logdogd::V1_0::implementation::logdog_hal_event_t ev;
    ev.type = logdogd::V1_0::implementation::DAEMON_EVENT_NOTIFY_EXTLOGING_ENABLED;
    ev.isEnabled = param->enabled;
    logdogd::V1_0::implementation::LogdogDaemonIf::callback(&ev, RequestChecker::getLogdogDaemonIf());
}

void RequestCheckerThread::execGetExtLoggingEnabled(requestParamGetExtLoggingEnabled* param)
{
    LDD_INFO_LOG("[%s] GetExtLoggingEnabled", __FUNCTION__);

    bool enabled = false;
    std::string strEnabled = LogdogParamFileManager::getInstance().getParamFileValue(LDD_PARAM_FILE_LOGDOG_OUTPUT_STORAGE_KEY);
    if (strEnabled == LDD_PARAM_FILE_OUTPUT_STORAGE_EXTERNAL_ON )
    {
        enabled = true;
    }

    
    logdogd::V1_0::implementation::logdog_hal_event_t ev;
    ev.type = logdogd::V1_0::implementation::DAEMON_EVENT_NOTIFY_EXTLOGING_ENABLED;
    ev.isEnabled = enabled;
    logdogd::V1_0::implementation::LogdogDaemonIf::callback(&ev, RequestChecker::getLogdogDaemonIf());
}

void RequestCheckerThread::checkRequestLogdogDaemonVpdIf()
{
    
    checkGetLogSavingState();
}

void RequestCheckerThread::checkGetLogSavingState()
{
    
    if (RequestChecker::isGetLogSavingState())
    {
        LDD_INFO_LOG("[%s] GetLogSavingState", __FUNCTION__);

        RequestChecker::setIsLogSavingStateValue(LogBackupManager::getInstance()->isLogSavingState());

        
        RequestChecker::setGetLogSavingState(false);
    }
}

}
}
}
