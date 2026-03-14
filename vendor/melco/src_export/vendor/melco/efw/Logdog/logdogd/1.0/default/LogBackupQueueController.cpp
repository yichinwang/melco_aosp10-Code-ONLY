/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include "LogBackupQueueController.h"
#include "GetsslogManagerThread.h"
#include "logdogd.h"
#include "common/LogdogSerialLogWrite.h"


#include "LogBackupManager.h"


namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

LogBackupQueueController* LogBackupQueueController::m_instance = nullptr;

/**
 * Constructor
 */
LogBackupQueueController::LogBackupQueueController()
{
}

/**
 * Destructor
 */
LogBackupQueueController::~LogBackupQueueController()
{
}

/**
 * Getting instance.
 * @return LogBackupQueueController object
 */
LogBackupQueueController& LogBackupQueueController::getInstance()
{
    if(m_instance == nullptr)
    {
        m_instance = new LogBackupQueueController();
    }

    return *m_instance;
}

bool LogBackupQueueController::isQueue()
{
    return (m_logBackupQue.empty()) ? false : true;
}

int LogBackupQueueController::addQueue(struct SnapshotLogBackupInfo logBackupInfo, int* result)
{
    int ret = LDD_QUEUE_RESULT_NG;

    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);
    LDD_INFO_LOG("[%s(%d)] Snapshot Info[outputKind:%d, backupKind:%d, triggerType:%d, priority:%d, tagString:%s, extDevPath:%s]",
        __FUNCTION__, __LINE__,
        logBackupInfo.outputKind,
        logBackupInfo.backupKind,
        logBackupInfo.triggerType,
        logBackupInfo.priority,
        logBackupInfo.tagString.c_str(),
        logBackupInfo.extDevPath.c_str());

    std::lock_guard<std::mutex> lock(que_mtx);
    LDD_DEBUG_LOG("[%s(%d)] mutex start.", __FUNCTION__, __LINE__);

    LDD_INFO_LOG("[%s(%d)] Log backup queuing data size[%d].", __FUNCTION__, __LINE__, (int)m_logBackupQue.size());

    if (isQueue())
    {
        
        ret = execQueue(logBackupInfo, result);
    }
    else
    {
        
        m_logBackupQue.push_back(logBackupInfo);
        LDD_INFO_LOG("[%s(%d)] Log backup queuing new add!", __FUNCTION__, __LINE__);

        ret = LDD_QUEUE_RESULT_OK;
    }

    LDD_INFO_LOG("[%s(%d)] Log backup queuing data size[%d].", __FUNCTION__, __LINE__, (int)m_logBackupQue.size());
    LDD_DEBUG_LOG("[%s(%d)] mutex end.", __FUNCTION__, __LINE__);
    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);

    return ret;
}

struct SnapshotLogBackupInfo LogBackupQueueController::getQueue()
{
    SnapshotLogBackupInfo logBackupQue;

    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    std::lock_guard<std::mutex> lock(que_mtx);

    if (isQueue())
    {
        logBackupQue = m_logBackupQue.front();
    }
    else
    {
        LDD_WARN_LOG("[%s(%d)] No data in queue!!", __FUNCTION__, __LINE__);
        logBackupQue.backupKind = LDD_EXT_KIND_NONE;
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);

    
    return logBackupQue;
}

void LogBackupQueueController::deleteExecQueue()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    std::lock_guard<std::mutex> lock(que_mtx);
    LDD_DEBUG_LOG("[%s(%d)] mutex start.", __FUNCTION__, __LINE__);

    if (isQueue())
    {
        
        m_logBackupQue.pop_front();
    }
    else
    {
        LDD_WARN_LOG("[%s(%d)] Abnormal call!!", __FUNCTION__, __LINE__);
    }

    LDD_DEBUG_LOG("[%s(%d)] mutex end.", __FUNCTION__, __LINE__);
    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

void LogBackupQueueController::deleteQueuingQueue()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    std::lock_guard<std::mutex> lock(que_mtx);
    LDD_DEBUG_LOG("[%s(%d)] mutex start.", __FUNCTION__, __LINE__);

    if (isQueue())
    {
        deleteQueuingQueueInternal();
    }
    else
    {
        LDD_WARN_LOG("[%s(%d)] No data in queue!!", __FUNCTION__, __LINE__);
    }

    LDD_DEBUG_LOG("[%s(%d)] mutex end.", __FUNCTION__, __LINE__);
    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

void LogBackupQueueController::clearQueue()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    std::lock_guard<std::mutex> lock(que_mtx);
    LDD_DEBUG_LOG("[%s(%d)] mutex start.", __FUNCTION__, __LINE__);

    if (isQueue())
    {
        clearQueueInternal();
    }
    else
    {
        LDD_WARN_LOG("[%s(%d)] No data in queue!!", __FUNCTION__, __LINE__);
    }

    LDD_DEBUG_LOG("[%s(%d)] mutex end.", __FUNCTION__, __LINE__);
    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

void LogBackupQueueController::deleteQueuingQueueInternal()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    
    struct SnapshotLogBackupInfo backupInfo = m_logBackupQue.front();   
    m_logBackupQue.pop_front();                                         

    
    for (auto itr = m_logBackupQue.begin(); itr != m_logBackupQue.end(); ++itr)
    {
        
        if (itr->triggerType == LDD_TRIGGER_TYPE_GETSSLOG_COMMAND)
        {
            
            GetsslogManagerThread::getInstance().setResultToCommand(LDD_GETSSLOG_CANCEL);

            LDD_WARN_LOG("[%s(%d)] getsslog command cancel(delete queue).", __FUNCTION__, __LINE__);
            break;
        }

        
        
        if (itr->triggerType == LDD_TRIGGER_TYPE_DIAG)
        {
            
            LogBackupManager::getInstance()->notifyBackupStart(false,
                                                               LDD_MSG_RESULT_ERR_OTHER_REASON,
                                                               itr->outputKind,
                                                               itr->backupKind,
                                                               itr->triggerType,
                                                               itr->tagString);

            LDD_WARN_LOG("[%s(%d)] Diag trigger cancel(delete queue).", __FUNCTION__, __LINE__);
            break;
        }
        
    }

    clearLogBackupQue();                                    
    m_logBackupQue.push_back(backupInfo);                   

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

void LogBackupQueueController::clearQueueInternal()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    
    for (auto itr = m_logBackupQue.begin(); itr != m_logBackupQue.end(); ++itr)
    {
        LDD_INFO_LOG("[%s(%d)] Snapshot Info[outputKind:%d, backupKind:%d, triggerType:%d, priority:%d, tagString:%s, extDevPath:%s]",
            __FUNCTION__, __LINE__,
            itr->outputKind, itr->backupKind, itr->triggerType,
            itr->priority, itr->tagString.c_str(), itr->extDevPath.c_str());

        
        if (itr->triggerType == LDD_TRIGGER_TYPE_GETSSLOG_COMMAND)
        {
            
            GetsslogManagerThread::getInstance().setResultToCommand(LDD_GETSSLOG_CANCEL);

            LDD_WARN_LOG("[%s(%d)] getsslog command cancel(clear queue).", __FUNCTION__, __LINE__);
            break;
        }

        
        
        if (itr->triggerType == LDD_TRIGGER_TYPE_DIAG)
        {
            
            LogBackupManager::getInstance()->notifyBackupStart(false,
                                                               LDD_MSG_RESULT_ERR_OTHER_REASON,
                                                               itr->outputKind,
                                                               itr->backupKind,
                                                               itr->triggerType,
                                                               itr->tagString);

            LDD_WARN_LOG("[%s(%d)] Diag trigger cancel(delete queue).", __FUNCTION__, __LINE__);
            break;
        }
        
    }

    clearLogBackupQue();                                    

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

int LogBackupQueueController::execQueue(struct SnapshotLogBackupInfo logBackupInfo, int* result)
{
    int ret = LDD_QUEUE_RESULT_NG;

    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);
    LDD_DEBUG_LOG("[%s(%d)] Snapshot Info[outputKind:%d, backupKind:%d, triggerType:%d, priority:%d, tagString:%s, extDevPath:%s]",
        __FUNCTION__, __LINE__,
        logBackupInfo.outputKind,
        logBackupInfo.backupKind,
        logBackupInfo.triggerType,
        logBackupInfo.priority,
        logBackupInfo.tagString.c_str(),
        logBackupInfo.extDevPath.c_str());

    
    for (auto itr = m_logBackupQue.begin(); itr != m_logBackupQue.end(); ++itr)
    {
        if (itr->priority == LDD_PRIORITY_INTERNAL_SPECIAL_HIGH)
        {
            LDD_WARN_LOG("[%s(%d)] Log backup queuing reject(special high execute)", __FUNCTION__, __LINE__);
            *result = LDD_MSG_RESULT_ERR_BUSY;
            return LDD_QUEUE_RESULT_NG;
        }
    }

    
    if ((logBackupInfo.triggerType == LDD_TRIGGER_TYPE_EXTDEV) ||
        (logBackupInfo.triggerType == LDD_TRIGGER_TYPE_DIAG) ||
        (logBackupInfo.triggerType == LDD_TRIGGER_TYPE_GETSSLOG_COMMAND))
    {
        for (auto itr = m_logBackupQue.begin(); itr != m_logBackupQue.end(); ++itr)
        {
            if (itr->triggerType == logBackupInfo.triggerType)
            {
                LDD_WARN_LOG("[%s(%d)] Log backup queuing conflict[triggerType:%d]", __FUNCTION__, __LINE__, logBackupInfo.triggerType);
                *result = LDD_MSG_RESULT_ERR_BUSY;
                return LDD_QUEUE_RESULT_NG;
            }

            
            
            if (((itr->triggerType == LDD_TRIGGER_TYPE_EXTDEV) && (logBackupInfo.triggerType == LDD_TRIGGER_TYPE_DIAG)) ||
                ((itr->triggerType == LDD_TRIGGER_TYPE_DIAG) && (logBackupInfo.triggerType == LDD_TRIGGER_TYPE_EXTDEV)))
            {
                LDD_WARN_LOG("[%s(%d)] Log backup queuing conflict[triggerType que:%d in:%d]", __FUNCTION__, __LINE__, itr->triggerType, logBackupInfo.triggerType);
                *result = LDD_MSG_RESULT_ERR_BUSY;
                return LDD_QUEUE_RESULT_NG;
            }
            
        }
    }

    if (logBackupInfo.priority == LDD_PRIORITY_INTERNAL_SPECIAL_HIGH)
    {
        
        deleteQueuingQueueInternal();

        
        m_logBackupQue.push_back(logBackupInfo);

        LDD_INFO_LOG("[%s(%d)] Log backup queuing interrupt!", __FUNCTION__, __LINE__);
        *result = LDD_MSG_RESULT_SUCCESS;
        return LDD_QUEUE_RESULT_CANCEL;
    }

    
    
    if ((m_logBackupQue.size() > 1) && (logBackupInfo.triggerType == LDD_TRIGGER_TYPE_DIAG))
    {
        LDD_WARN_LOG("[%s(%d)] Log backup queuing over(Diag trigger).", __FUNCTION__, __LINE__);

        *result = LDD_MSG_RESULT_ERR_BUSY;
        return LDD_QUEUE_RESULT_NG;
    }
    

    if (m_logBackupQue.size() == 1)
    {
        
        m_logBackupQue.push_back(logBackupInfo);

        LDD_INFO_LOG("[%s(%d)] Log backup queuing data add!", __FUNCTION__, __LINE__);
        *result = LDD_MSG_RESULT_SUCCESS;
        ret = LDD_QUEUE_RESULT_QUEUING;
    }
    else
    {
        
        struct SnapshotLogBackupInfo queInfo = m_logBackupQue.back();

        
        if (queInfo.priority > logBackupInfo.priority)
        {
            
            
            if ((queInfo.triggerType != LDD_TRIGGER_TYPE_DIAG) &&
                ((queInfo.backupKind == LDD_EXT_KIND_LOGGET) || (queInfo.backupKind == LDD_EXT_KIND_SNAPSHOTANDLOGGET)))
            {
                logBackupInfo.backupKind = LDD_EXT_KIND_SNAPSHOTANDLOGGET;
                logBackupInfo.extDevPath = queInfo.extDevPath;
                LDD_INFO_LOG("[%s(%d)] Take over USB Move(%s)", __FUNCTION__, __LINE__, logBackupInfo.extDevPath.c_str());
            }

            LDD_INFO_LOG("[%s(%d)] Log Backup queuing data replace(higher priority)", __FUNCTION__, __LINE__);

            
            deleteQueuingQueueInternal();
            m_logBackupQue.push_back(logBackupInfo);

            *result = LDD_MSG_RESULT_SUCCESS;
            ret = LDD_QUEUE_RESULT_QUEUING;
        }
        else
        {
            
            
            if ((logBackupInfo.backupKind == LDD_EXT_KIND_LOGGET) || (logBackupInfo.backupKind == LDD_EXT_KIND_SNAPSHOTANDLOGGET))
            {
                queInfo.backupKind = LDD_EXT_KIND_SNAPSHOTANDLOGGET;
                queInfo.extDevPath = logBackupInfo.extDevPath;
                LDD_INFO_LOG("[%s(%d)] Log backup queuing data update(Take over USB Move)", __FUNCTION__, __LINE__);

                
                m_logBackupQue.pop_back();
                m_logBackupQue.push_back(queInfo);

                
                
                *result = LDD_MSG_RESULT_SUCCESS;
                ret = LDD_QUEUE_RESULT_NG;
            }
            else if ((logBackupInfo.backupKind == LDD_EXT_KIND_SNAPSHOT) && (queInfo.backupKind == LDD_EXT_KIND_LOGGET))
            {
                logBackupInfo.backupKind = LDD_EXT_KIND_SNAPSHOTANDLOGGET;
                logBackupInfo.extDevPath = queInfo.extDevPath;
                LDD_INFO_LOG("[%s(%d)] Log backup queuing data update(Continue USB movement)", __FUNCTION__, __LINE__);

                
                deleteQueuingQueueInternal();
                m_logBackupQue.push_back(logBackupInfo);

                
                *result = LDD_MSG_RESULT_SUCCESS;
                ret = LDD_QUEUE_RESULT_QUEUING;
            }
            else
            {
                LDD_WARN_LOG("[%s(%d)] Log backup queuing over.", __FUNCTION__, __LINE__);

                *result = LDD_MSG_RESULT_ERR_BUSY;
                ret = LDD_QUEUE_RESULT_NG;
            }
        }
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);

    return ret;
}

void LogBackupQueueController::clearLogBackupQue()
{
    SerialOutputInfo serialOutput;
    serialOutput.outputSerialKind = LDD_LOGDOGSERIALWRITE_KIND_DELETE;
    for (auto itr: m_logBackupQue)
    {
        serialOutput.triggerType = itr.triggerType;
        LogdogSerialLogWrite::outputLogBackup(serialOutput);
    }

    m_logBackupQue.clear();                                 
}

}
}
}
