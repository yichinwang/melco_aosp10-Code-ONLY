/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include <string>

#include "common/CommandUtil.h"
#include "common/StringUtil.h"
#include "GetsslogManagerThread.h"
#include "LogBackupManager.h"
#include "logdogd.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

GetsslogManagerThread* GetsslogManagerThread::m_instance = nullptr;

/**
 * Constructor
 */
GetsslogManagerThread::GetsslogManagerThread()
 : ThreadBase("getsslogmanager"),
   m_getsslogBackupThread(nullptr)
{
    LDD_DEBUG_LOG("[%s] set sleep time[%d].", __FUNCTION__, LDD_GETSSLOG_SLEEP_TIME);
    setSleepTime(LDD_GETSSLOG_SLEEP_TIME);
}

/**
 * Destructor
 */
GetsslogManagerThread::~GetsslogManagerThread()
{
    unlink(LDD_GETSSLOG_DCMD.c_str());
}

GetsslogManagerThread& GetsslogManagerThread::getInstance()
{
    if(m_instance == nullptr)
    {
        m_instance = new GetsslogManagerThread();
    }

    return *m_instance;
}

void GetsslogManagerThread::initialize()
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    std::string path = LDD_GETSSLOG_COMMAND_SAVE_PATH + "/*";
    CommandUtil::deleteFile(path);

    
    mode_t old_mask = umask(0);
    int ret = CommandUtil::makeFIFO(LDD_GETSSLOG_DCMD, 0620);
    if (ret != 0)
    {
        LDD_FATAL_LOG("[%s] mkfifo error.", __FUNCTION__);
    }
    umask(old_mask);
    ret = chown(LDD_GETSSLOG_DCMD.c_str(), getuid(), 2000); 
    if (ret != 0)
    {
        LDD_FATAL_LOG("[%s] chown error.", __FUNCTION__);
    }

    m_getsslogBackupThread = new GetsslogBackupThread();
    m_getsslogBackupThread->threadStart();

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);
}

void GetsslogManagerThread::commandRead(FILE *fp,char* cmdBuff)
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    int ret = 0;
    bool loop = true;
    while ((ret < LDD_GETSSLOG_CMDBUFF_MAXSIZE) && (loop == true))
    {
        ret = CommandUtil::readFile(&cmdBuff[0],LDD_GETSSLOG_CMDBUFF_MAXSIZE,fp);
        LDD_DEBUG_LOG("[%s] readFile ret[%d]", __FUNCTION__,ret);
        int eof = feof(fp);
        int error = ferror(fp);
        if (eof != 0)
        {
            
            LDD_DEBUG_LOG("[%s] command read end.[%s]", __FUNCTION__,cmdBuff);
            loop = false;
        }
        else if (error != 0)
        {
            
            LDD_ERROR_LOG("[%s] command read error.[%s]", __FUNCTION__,cmdBuff);
            loop = false;
        }
        else
        {
            LDD_DEBUG_LOG("[%s] continue.", __FUNCTION__);
        }
    }

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);
}

int GetsslogManagerThread::commandCheck(std::string cmd)
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    int result = -1;
    size_t size = cmd.size();
    if ((size >= 1) && (size <= 6))
    {
        int value = 0;
        int ret = StringUtil::convertValueFromString(cmd, &value);
        if (ret == 0)
        {
            result = 0;
        }
    }

    LDD_DEBUG_LOG("[%s] commandCheck result.[%d]", __FUNCTION__, result);
    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);

    return result;
}

void GetsslogManagerThread::threadProc()
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    char cmdBuff[LDD_GETSSLOG_CMDBUFF_MAXSIZE + 1] = { 0 };

    
    FILE* fp_r = CommandUtil::openFile(LDD_GETSSLOG_DCMD, "rb");
    if (fp_r != nullptr)
    {
        
        commandRead(fp_r, cmdBuff);
        
        int ret = CommandUtil::closeFile(fp_r);
        if (ret != 0)
        {
            LDD_ERROR_LOG("[%s] close error.", __FUNCTION__);
        }
    }
    else
    {
        LDD_ERROR_LOG("[%s] open error.", __FUNCTION__);
        usleep(100);
        return;
    }

    cmdBuff[LDD_GETSSLOG_CMDBUFF_MAXSIZE] = '\0';
    std::string strCmd(cmdBuff);
    StringUtil::deleteSpecifiedString(strCmd, "\n");
    LDD_INFO_LOG("[%s] logdog command[%s]", __FUNCTION__,strCmd.c_str());

    int ret = commandCheck(strCmd);
    if (ret == 0)
    {
        
        int result = LogBackupManager::getInstance()->requestLogBackup(LDD_OUTPUT_KIND_UFS, LDD_EXT_KIND_SNAPSHOT, LDD_TRIGGER_TYPE_GETSSLOG_COMMAND, LDD_PRIORITY_INTERNAL_SPECIAL_LOW);
        LDD_INFO_LOG("[%s] requestLogBackup result:[%d]", __FUNCTION__, result);

        if ((result == LDD_MSG_RESULT_SUCCESS) || (result == LDD_MSG_RESULT_ERR_SCREENSHOT_FAILED))
        {
            if (m_getsslogBackupThread != nullptr)
            {
                m_getsslogBackupThread->setCommandPid(strCmd);
                m_getsslogBackupThread->setNotify(true);
            }
        }
        else if (result == LDD_MSG_RESULT_ERR_BUSY)
        {
            if (m_getsslogBackupThread != nullptr)
            {
                m_getsslogBackupThread->returnResultToCommand(strCmd, LDD_GETSSLOG_CONFLICT);
            }
            LDD_WARN_LOG("[%s] getsslog: command conflict. commandPid[%s]", __FUNCTION__, strCmd.c_str());
        }
        else
        {
            if (m_getsslogBackupThread != nullptr)
            {
                m_getsslogBackupThread->returnResultToCommand(strCmd, LDD_GETSSLOG_EXECUTE_ERROR);
            }
            LDD_WARN_LOG("[%s] getsslog: command execute error. commandPid[%s]", __FUNCTION__, strCmd.c_str());
        }
    }
    else
    {
        if (m_getsslogBackupThread != nullptr)
        {
            m_getsslogBackupThread->returnResultToCommand(strCmd, LDD_GETSSLOG_INVALID_COMMAND);
        }
        LDD_ERROR_LOG("[%s] getsslog: invalid command. commandPid[%s]", __FUNCTION__, strCmd.c_str());
    }

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);
}


void GetsslogManagerThread::setResultToCommand(const std::string resultToCommand)
{
    if (m_getsslogBackupThread != nullptr)
    {
        m_getsslogBackupThread->setResultToCommand(resultToCommand);
    }
}


}
}
}
