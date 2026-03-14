/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include <string>

#include "common/CommandUtil.h"
#include "GetsslogBackupThread.h"
#include "GetsslogManagerThread.h"
#include "logdogd.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

/**
 * Constructor
 */
GetsslogBackupThread::GetsslogBackupThread()
 : ThreadBase("getsslogbackup"),
   m_commandPid(""),
   m_resultToCommand("")
{
    LDD_DEBUG_LOG("[%s] set sleep time[%d].", __FUNCTION__, LDD_GETSSLOG_WAIT_SLEEP_TIME);
    setSleepTime(LDD_GETSSLOG_WAIT_SLEEP_TIME);
}

/**
 * Destructor
 */
GetsslogBackupThread::~GetsslogBackupThread()
{
}

void GetsslogBackupThread::threadProc()
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    
    if (!m_commandPid.empty())
    {
        
        if (!m_resultToCommand.empty())
        {
            
            returnResultToCommand(m_commandPid, m_resultToCommand);
            LDD_INFO_LOG("[%s] getsslog return result to command[%s].", __FUNCTION__, m_resultToCommand.c_str());
            m_commandPid = "";
            m_resultToCommand = "";
            setSleepTime(LDD_GETSSLOG_WAIT_SLEEP_TIME);
            LDD_INFO_LOG("[%s] set wait sleep time[%d].", __FUNCTION__, sleepTime);
        }
        else
        {
            if (sleepTime != LDD_GETSSLOG_RETRY_WAIT_SLEEP_TIME)
            {
                setSleepTime(LDD_GETSSLOG_RETRY_WAIT_SLEEP_TIME);
                LDD_INFO_LOG("[%s] set retry sleep time[%d].", __FUNCTION__, sleepTime);
            }
            LDD_DEBUG_LOG("[%s] retry check[%d].", __FUNCTION__, sleepTime);
        }
    }

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);
}


void GetsslogBackupThread::setCommandPid(const std::string commandPid)
{
    LDD_INFO_LOG("[%s] getsslog command pid[%s].", __FUNCTION__, commandPid.c_str());

    m_commandPid = commandPid;
}


void GetsslogBackupThread::setResultToCommand(const std::string resultToCommand)
{
    LDD_INFO_LOG("[%s] getsslog result to command[%s].", __FUNCTION__, resultToCommand.c_str());

    m_resultToCommand = resultToCommand;
}


void GetsslogBackupThread::returnResultToCommand(const std::string commandPid, const std::string resultToCommand)
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    std::string path = LDD_GETSSLOG_DATA_PATH + "/" + commandPid;

    
    int fd_w = CommandUtil::openFile(path, O_WRONLY);
    if (fd_w != -1)
    {
        FILE* fp_w = CommandUtil::openFd(fd_w, "wb");
        if (fp_w != nullptr)
        {
            
            int writeSize = CommandUtil::writeFile(fp_w, resultToCommand.c_str(), resultToCommand.length());
            LDD_DEBUG_LOG("[%s] writeSize[%d].", __FUNCTION__, writeSize);
            if (writeSize == 0)
            {
                LDD_ERROR_LOG("[%s] writePath empty.", __FUNCTION__);
            }

            
            int ret = CommandUtil::closeFile(fp_w);
            if (ret != 0)
            {
                LDD_ERROR_LOG("[%s] closeFile error.", __FUNCTION__);
            }
        }
        else
        {
            LDD_ERROR_LOG("[%s] fdopen error.", __FUNCTION__);

            int ret = CommandUtil::closeFile(fd_w);
            if (ret != 0)
            {
                LDD_ERROR_LOG("[%s] close error.", __FUNCTION__);
            }
        }
    }
    else
    {
        LDD_ERROR_LOG("[%s] open error.", __FUNCTION__);
    }

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);
}


}
}
}
