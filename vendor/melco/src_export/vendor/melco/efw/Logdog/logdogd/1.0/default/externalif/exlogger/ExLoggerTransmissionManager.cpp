/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include "ExLoggerTransmissionManager.h"
#include "LogBackupFileTransferManager.h"
#include "logdogd.h"
#include "LogdogExLoggerDeclaration.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

ExLoggerTransmissionManager* ExLoggerTransmissionManager::m_instance = nullptr;

/**
 * Constructor
 */
ExLoggerTransmissionManager::ExLoggerTransmissionManager()
 : m_exLoggerEnabled(false),
   m_snapshotLogSocketThread(nullptr),
   m_logdogSerialExLoggerClientSocketThread(nullptr)
{
    m_SocketThreadTable.clear();
}

/**
 * Destructor
 */
ExLoggerTransmissionManager::~ExLoggerTransmissionManager()
{
    m_snapshotLogSocketThread->threadAbort();
    delete m_snapshotLogSocketThread;
    m_snapshotLogSocketThread = nullptr;

    m_logdogSerialExLoggerClientSocketThread->threadAbort();
    delete m_logdogSerialExLoggerClientSocketThread;
    m_logdogSerialExLoggerClientSocketThread = nullptr;

    m_SocketThreadTable.clear();
}

/**
 * Getting instance.
 * @return ExLoggerTransmissionManager object
 */
ExLoggerTransmissionManager* ExLoggerTransmissionManager::getInstance()
{
    if(m_instance == nullptr)
    {
        m_instance = new ExLoggerTransmissionManager();
    }

    return m_instance;
}

void ExLoggerTransmissionManager::starting()
{
    LDD_INFO_LOG("[%s] ExLoggerTransmissionManager startup.", __FUNCTION__);

    
    m_snapshotLogSocketThread = new SnapshotLogExLoggerClientSocketThread();
    m_snapshotLogSocketThread->threadStart();
    m_SocketThreadTable.insert(std::make_pair(LDD_SEND_DATA_TYPE_FILE, m_snapshotLogSocketThread));

    
    m_logdogSerialExLoggerClientSocketThread = new LogdogSerialExLoggerClientSocketThread();
    m_logdogSerialExLoggerClientSocketThread->threadStart();
    m_SocketThreadTable.insert(std::make_pair(LDD_SEND_DATA_TYPE_SERIAL, m_logdogSerialExLoggerClientSocketThread));

    m_exLoggerEnabled = true;
}

bool ExLoggerTransmissionManager::sendDataFile(TransferFileInfo* info)
{
    
    if (info->sendType == LDD_SEND_DATA_TYPE_FILE)
    {
        LDD_INFO_LOG("[%s] start transfer External ExLogger daemon. fileName[%s] sendType[%d]", __FUNCTION__, info->fileName.c_str(), info->sendType);
    }

    bool ret = false;
    uint8_t sendResult = LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_NONE;

    if (isExLoggerEnabled())
    {
        sendResult = connectCheckAndSendDataFile(info);

        
        if (sendResult == LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_EPIPE)
        {
            LDD_INFO_LOG("[%s] ExLogger send retry reconnection", __FUNCTION__);
            sendResult = connectCheckAndSendDataFile(info);
        }

        if (sendResult == LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_SUCCESS)
        {
            
            ret = true;
        }
        else
        {
            
            if (info->sendType == LDD_SEND_DATA_TYPE_FILE)
            {
                LDD_INFO_LOG("[%s] External Logger reconnection timeout or sending file failure: sendResult=0x%02x", __FUNCTION__, sendResult);

                
                info->outputKind = LDD_OUTPUT_KIND_UFS;
                ret = LogBackupFileTransferManager::getInstance()->logFileTransfer(info);
            }
        }
    }
    else
    {
        LDD_WARN_LOG("[%s] External Logger not enabled", __FUNCTION__);
        info->extInfo = LDD_MSG_RESULT_ERR_EXTERNALLOGGER_DISABLED;
    }

    return ret;
}


uint8_t ExLoggerTransmissionManager::connectCheckAndSendDataFile(TransferFileInfo* info)
{
    bool ret = false;
    uint8_t sendResult = LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_NONE;

    
    bool connect = m_SocketThreadTable[info->sendType]->isExternalLoggerConnected();

    if (!connect)
    {
        
        connect = m_SocketThreadTable[info->sendType]->externalLoggerWaitingForReconnection();
    }

    if (connect)
    {
        
        ret = m_SocketThreadTable[info->sendType]->sendDataFile(info->filefullPath);

        
        if (ret)
        {
            
            info->outputKind = LDD_OUTPUT_KIND_EXTERNALLOGGER;

            
            sendResult = m_SocketThreadTable[info->sendType]->sendExternalLoggerResultWaiting();

            
            if (sendResult == LOGDOG_EXLOGGER_NOTIFY_MSG_RESULT_SUCCESS)
            {
                int fileNum = static_cast<int>(info->filefullPath.size());
                for (int i = 0 ; i < fileNum ; i++)
                {
                    CommandUtil::deleteFile(info->filefullPath[i]);
                }
            }
        }
        else
        {
            
            LDD_WARN_LOG("[%s] Transfer to External Logger failed.", __FUNCTION__);
            info->extInfo = LDD_MSG_RESULT_ERR_OTHER_REASON;
        }
    }

    return sendResult;
}


}
}
}
