/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include <string>

#include "common/CommandUtil.h"
#include "common/StringUtil.h"
#include "GetScreenCaptureThread.h"
#include "LogBackupManager.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

GetScreenCaptureThread* GetScreenCaptureThread::m_instance = nullptr;

/**
 * Constructor
 */
GetScreenCaptureThread::GetScreenCaptureThread()
: ThreadBase("getscreencaptur")
{
    LDD_DEBUG_LOG("[%s] set sleep time[%d].", __FUNCTION__, LDD_GETSCREENCAPTURE_SLEEP_TIME);
    setSleepTime(LDD_GETSCREENCAPTURE_SLEEP_TIME);
}

/**
 * Destructor
 */
GetScreenCaptureThread::~GetScreenCaptureThread()
{
    unlink(LDD_GETSCREENCAPTURE_DCMD.c_str());
}

GetScreenCaptureThread& GetScreenCaptureThread::getInstance()
{
    if(m_instance == nullptr)
    {
        m_instance = new GetScreenCaptureThread();
    }

    return *m_instance;
}

void GetScreenCaptureThread::initialize()
{
    LDD_DEBUG_LOG("ScreenCapture init");

    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    mode_t old_mask = umask(0);
    int ret = CommandUtil::makeFIFO(LDD_GETSCREENCAPTURE_DCMD, 0620);
    if (ret != 0)
    {
        LDD_FATAL_LOG("[%s] mkfifo error.", __FUNCTION__);
    }
    umask(old_mask);
    ret = chown(LDD_GETSCREENCAPTURE_DCMD.c_str(), getuid(), 2000);
    if (ret != 0)
    {
        LDD_FATAL_LOG("[%s] chown error.", __FUNCTION__);
    }
    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);
}

void GetScreenCaptureThread::commandRead(FILE *fp,char* cmdBuff)
{
    LDD_DEBUG_LOG("ScreenCapture start (command read");
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    int ret = 0;
    bool loop = true;
    while ((ret < LDD_GETSCREENCAPTURE_CMDBUFF_MAXSIZE) && (loop == true))
    {
        ret = CommandUtil::readFile(&cmdBuff[0],LDD_GETSCREENCAPTURE_CMDBUFF_MAXSIZE,fp);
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

int GetScreenCaptureThread::commandCheck(std::string cmd)
{
    LDD_DEBUG_LOG("ScreenCapture commandCheck");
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

void GetScreenCaptureThread::threadProc()
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    char cmdBuff[LDD_GETSCREENCAPTURE_CMDBUFF_MAXSIZE + 1] = { 0 };


    FILE* fp_r = CommandUtil::openFile(LDD_GETSCREENCAPTURE_DCMD, "rb");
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
    }

    cmdBuff[LDD_GETSCREENCAPTURE_CMDBUFF_MAXSIZE] = '\0';
    std::string strCmd(cmdBuff);
    StringUtil::deleteSpecifiedString(strCmd, "\n");
    LDD_INFO_LOG("[%s] logdog command[%s]", __FUNCTION__,strCmd.c_str());

    int ret = commandCheck(strCmd);
    if (ret == 0)
    {
        LogBackupManager::getInstance()->requestScreenCapture(LDD_OUTPUT_KIND_UFS);
        returnResult(strCmd);
    }
}

void GetScreenCaptureThread::setResultToCommand(const std::string command)
{
    LDD_DEBUG_LOG("GetScreenCaptureThread [%s] start. Command = %s", __FUNCTION__, command.c_str());
    resultToCommand = command;
    m_ret_cv.notify_all();
}

void GetScreenCaptureThread::returnResult(const std::string commandPid )
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    std::string path = LDD_GETSCREENCAPTURE_DATA_PATH + "/" + commandPid;

    LDD_DEBUG_LOG("openFile path = %s", path.c_str());

    auto sec = std::chrono::seconds(1);
    std::unique_lock<std::mutex> lk(m_ret_mutex);
    if(m_ret_cv.wait_for(lk, 10*sec) == std::cv_status::timeout) {
        LDD_DEBUG_LOG("[%s] Timeout of file waiting (%s)", __FUNCTION__, path.c_str());
    }

    int fd_w = CommandUtil::openFile(path, O_WRONLY);
    if (fd_w != -1)
    {
        LDD_DEBUG_LOG("%s opened", path.c_str());
        FILE* fp_w = CommandUtil::openFd(fd_w, "wb");
        if (fp_w != nullptr)
        {
            LDD_DEBUG_LOG("%s fd opened", path.c_str());
            LDD_DEBUG_LOG("fd write: %s", resultToCommand.c_str());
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
