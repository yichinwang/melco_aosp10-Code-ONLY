/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include <fstream>
#include <iostream>

#include "LogdogExLoggerDeclaration.h"
#include "SnapshotLogExLoggerClientSocketThread.h"
#include "ConfigFileManager.h"
#include "logdogd.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

SnapshotLogExLoggerClientSocketThread::SnapshotLogExLoggerClientSocketThread()
 : ExLoggerClientSocketThreadBase(LOGDOG_EXLOGGER_SOCKETNAME_SNAPSHOTLOG),
   m_reconnectTimeoutThread(nullptr)
{
    m_reconnectionTimeout = ConfigFileManager::getInstance().getLogdogConfig()->getExternalExloggerReconnectionTimeout();
    m_reconnectionTimeout = m_reconnectionTimeout * 1000;
}

SnapshotLogExLoggerClientSocketThread::~SnapshotLogExLoggerClientSocketThread()
{
}

void SnapshotLogExLoggerClientSocketThread::notifyConnectedChange(bool connected)
{
    LDD_INFO_LOG("[%s] isConnected()=%s, isExternalLoggerConnected()=%s", __FUNCTION__, (isConnected() ? "true" : "false"), (isExternalLoggerConnected() ? "true" : "false"));

    if (isConnected() && isExternalLoggerConnected())
    {
        if (m_reconnectTimeoutThread)
        {
            
            LDD_INFO_LOG("[%s] NotifyComplete: connection successful.", __FUNCTION__);
            m_reconnectTimeoutThread->notifyComplete();
        }
    }
}

void SnapshotLogExLoggerClientSocketThread::notifyExternalLoggerConnectedChange(bool connected)
{
    
    notifyConnectedChange(connected);
}

ExLoggerSendData* SnapshotLogExLoggerClientSocketThread::sendDataMaker(const std::string filefullPath)
{
    ExLoggerSendData* pSendData = nullptr;

    
    std::ifstream ifs(filefullPath, std::ifstream::in | std::ifstream::binary);
    if (!ifs.fail())
    {
        
        int path_i = filefullPath.find_last_of("/") + 1;
        std::string filename = filefullPath.substr(path_i, filefullPath.size() - path_i);

        int32_t filenameLen = filename.size();

        ifs.seekg(0, std::ios::end);
        int32_t dataLen = ifs.tellg();
        ifs.seekg(0, std::ios::beg);

        int32_t totalLen = 4 + 4 + filenameLen + 4 + dataLen;

        pSendData = new ExLoggerSendData();
        pSendData->filefullPath = filefullPath;
        pSendData->size = totalLen;
        pSendData->buff = new uint8_t[totalLen];

        uint8_t* p = pSendData->buff;

        memcpy(p, &totalLen, sizeof(totalLen));
        p += sizeof(totalLen);
        memcpy(p, &filenameLen, sizeof(filenameLen));
        p += sizeof(filenameLen);
        memcpy(p, filename.c_str(), filenameLen);
        p += filenameLen;
        memcpy(p, &dataLen, sizeof(dataLen));
        p += sizeof(dataLen);
        ifs.read(reinterpret_cast<char*>(p), dataLen);

        LDD_DEBUG_LOG("[%s] sendData filefullPath[%s]", __FUNCTION__, filefullPath.c_str());
        LDD_DEBUG_LOG("[%s] sendData len[%d]", __FUNCTION__, totalLen);
        LDD_DEBUG_LOG("[%s] sendData str[%s]", __FUNCTION__, pSendData->buff);
    }

    return pSendData;
}

bool SnapshotLogExLoggerClientSocketThread::externalLoggerWaitingForReconnection()
{
    bool ret = true;

    
    if (!isExternalLoggerConnected())
    {
        m_reconnectTimeoutThread = new ExLoggerReconnectTimeoutThread(m_reconnectionTimeout);
        m_reconnectTimeoutThread->threadStart();
        m_reconnectTimeoutThread->threadJoin();

        
        if (m_reconnectTimeoutThread->getExecResult() != LDD_THREAD_EXEC_RESULT_SUCCESS)
        {
            ret = false;
        }

        delete m_reconnectTimeoutThread;
        m_reconnectTimeoutThread = nullptr;
    }

    LDD_DEBUG_LOG("[%s] Finished waiting: ret=%s.", __FUNCTION__, (ret ? "true" : "false"));
    return ret;
}


} 
} 
} 
