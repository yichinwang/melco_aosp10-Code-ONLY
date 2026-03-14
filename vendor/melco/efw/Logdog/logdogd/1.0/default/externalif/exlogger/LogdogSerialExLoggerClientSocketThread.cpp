/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include <fstream>
#include <iostream>

#include "LogdogExLoggerDeclaration.h"
#include "LogdogSerialExLoggerClientSocketThread.h"
#include "logdogd.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

LogdogSerialExLoggerClientSocketThread::LogdogSerialExLoggerClientSocketThread()
 : ExLoggerClientSocketThreadBase(LOGDOG_EXLOGGER_SOCKETNAME_SERIALLOG),
   m_logdogSerialManagerForExLoggerThread(nullptr)
{
    
    m_logdogSerialManagerForExLoggerThread = new LogdogSerialManagerForExLoggerThread(0); /// TODO: add support multibuffer for logdog serial over ext (now supported only SYS buffer)
    m_logdogSerialManagerForExLoggerThread->threadStart();
}

LogdogSerialExLoggerClientSocketThread::~LogdogSerialExLoggerClientSocketThread()
{
    m_logdogSerialManagerForExLoggerThread->threadAbort();
    delete m_logdogSerialManagerForExLoggerThread;
    m_logdogSerialManagerForExLoggerThread = nullptr;
}

void LogdogSerialExLoggerClientSocketThread::notifyConnectedChange(bool connected)
{
    LDD_INFO_LOG("[%s] isConnected()=%s, isExternalLoggerConnected()=%s", __FUNCTION__, (isConnected() ? "true" : "false"), (isExternalLoggerConnected() ? "true" : "false"));

    if (m_logdogSerialManagerForExLoggerThread)
    {
        bool isTranster = false;
        if (isConnected() && isExternalLoggerConnected())
        {
            isTranster = true;
        }
        m_logdogSerialManagerForExLoggerThread->setTransferEnabled(isTranster);
    }
    else
    {
        LDD_WARN_LOG("[%s] m_logdogSerialManagerForExLoggerThread null", __FUNCTION__);
    }
}

void LogdogSerialExLoggerClientSocketThread::notifyExternalLoggerConnectedChange(bool connected)
{
    
    notifyConnectedChange(connected);
}

ExLoggerSendData* LogdogSerialExLoggerClientSocketThread::sendDataMaker(const std::string filefullPath)
{
    ExLoggerSendData* pSendData = nullptr;

    
    std::ifstream ifs(filefullPath, std::ifstream::in | std::ifstream::binary);
    if (!ifs.fail())
    {

        ifs.seekg(0, std::ios::end);
        int32_t dataLen = ifs.tellg();
        ifs.seekg(0, std::ios::beg);

        int32_t totalLen = dataLen;

        pSendData = new ExLoggerSendData();
        pSendData->filefullPath = filefullPath;
        pSendData->size = totalLen;
        pSendData->buff = new uint8_t[totalLen];

        uint8_t* p = pSendData->buff;
        ifs.read(reinterpret_cast<char*>(p), totalLen);

        LDD_DEBUG_LOG("[%s] sendData filefullPath[%s]", __FUNCTION__, filefullPath.c_str());
        LDD_DEBUG_LOG("[%s] sendData len[%d]", __FUNCTION__, totalLen);
        LDD_DEBUG_LOG("[%s] sendData str[%s]", __FUNCTION__, pSendData->buff);
    }

    return pSendData;
}

} 
} 
} 
