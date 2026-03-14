/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include <limits.h>
#include <string>
#include <sys/epoll.h>
#include <unistd.h>
#include <sys/prctl.h>

#include "common/CommandUtil.h"
#include "common/StringUtil.h"
#include "LogdogSerialManagerThread.h"
#include "SerialLogDefTable.h"
#include "logdogd.h"
#include "BufferIDConfig.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

#define TIME3S              3000000
#define TIME30MS              30000
LogdogSerialManagerThread* LogdogSerialManagerThread::m_instance = nullptr;

/**
 * Constructor
 */
LogdogSerialManagerThread::LogdogSerialManagerThread()
: ThreadBase("serialmanager")
{
    LDD_DEBUG_LOG("[%s] Set Sleep Time[%d].", __FUNCTION__, LDD_LOGDOGSERIAL_SLEEP_TIME);
    setSleepTime(LDD_LOGDOGSERIAL_SLEEP_TIME); 
}

/**
 * Destructor
 */
LogdogSerialManagerThread::~LogdogSerialManagerThread()
{
    unlink(LDD_LDSC_DCMD.c_str());
}

LogdogSerialManagerThread& LogdogSerialManagerThread::getInstance()
{
    if(m_instance == nullptr)
    {
        m_instance = new LogdogSerialManagerThread();
    }

    return *m_instance;
}

void LogdogSerialManagerThread::initialize()
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    mode_t old_mask = umask(0);
    int ret = CommandUtil::makeFIFO(LDD_LDSC_DCMD, 0620);
    if (ret != 0)
    {
        LDD_FATAL_LOG("[%s] mkfifo error.", __FUNCTION__);
    }
    umask(old_mask);
    ret = chown(LDD_LDSC_DCMD.c_str(), getuid(), 2000); 
    if (ret != 0)
    {
        LDD_FATAL_LOG("[%s] chown error.", __FUNCTION__);
    }

    auto logDefTable = ConfigFileManager::getInstance().getSerialLogDefTable();
    const int count = logDefTable->getRecordSize();
    for (int i = 0; i < count; ++i)
    {
        int fid = 0;
        int result = logDefTable->getFuncID(i, &fid);

        if (result != 0)
        {
            LDD_ERROR_LOG("[%s] failed to get functionID", __FUNCTION__);
            continue;
        }

        int buffId = logDefTable->getBuffId(fid);
        auto &ctx = m_ctx[buffId];

        std::string buffName(MLD_FILE_PATH + logDefTable->getName(fid));

        for (int j = 0; j < TIME3S; j += TIME30MS) {
            ctx.driverFd = open(buffName.c_str(), O_RDONLY);
            if (ctx.driverFd >= 0) {
                break;
            }
            usleep(TIME30MS);
        }

        const int epollfd = epoll_create(1);
        if (epollfd == -1)
        {
            LDD_FATAL_LOG("[%s] epoll_create error.", __FUNCTION__, errno);
        }
        ctx.epollFd = epollfd;

        struct epoll_event ev;
        memset(&ev, 0, sizeof ev);
        ev.events = EPOLLIN;
        ev.data.fd = ctx.driverFd;

        if (epoll_ctl(ctx.epollFd, EPOLL_CTL_ADD, ctx.driverFd, &ev) == -1)
        {
            LDD_FATAL_LOG("[%s] epoll_ctl error. (driverFd=%d)", __FUNCTION__, ctx.driverFd);
        }
    }

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);
}

int LogdogSerialManagerThread::backupLogdogSerialLog(const std::string dirPath, const int buffId, bool isOutputExLogger, bool isFirst)
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    int ret = 0;
    if (buffId == -1)
    {
        for (auto it = m_ctx.begin(); it != m_ctx.end(); ++it)
        {
            ret |= backupLogdogSerialLogInt(dirPath, it->first, isOutputExLogger, isFirst);
        }
    } else
    if (!m_ctx.count(buffId))
    {
        LDD_DEBUG_LOG("[%s] invalid buffId", __FUNCTION__);
        ret = -1;
    } else
    {
        ret = backupLogdogSerialLogInt(dirPath, buffId, isOutputExLogger, isFirst);
    }

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);
    return ret;
}

int LogdogSerialManagerThread::backupLogdogSerialLogInt(const std::string dirPath, const int buffId, bool isOutputExLogger, bool isFirst)
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    auto& ctx = m_ctx[buffId];

    int fid = buffIdToFuncId(buffId);

    std::string path = dirPath + "/";
    auto logDefTable = ConfigFileManager::getInstance().getSerialLogDefTable();
    path += logDefTable->getFileName(fid);
    path += ".";
    path += logDefTable->getExtention(fid);

    int result = -1;
    unsigned char* readData = nullptr;
    int readSize = 0;
    bool isReadAll = true;
    bool isMakeFile = true;
    bool isOtherThreadRunning = ctx.isOtherThreadRunning;

    
    if (isOutputExLogger)
    {
        if (isFirst)
        {
            isReadAll = true;
            ctx.isOutputExLogger = true;
            LDD_INFO_LOG("[%s] first read flg ON.", __FUNCTION__);
        }
        else
        {
            isReadAll = false;
            LDD_DEBUG_LOG("[%s] first read flg OFF.", __FUNCTION__);
        }
    }

    if (ctx.isOutputExLogger)
    {
        isOtherThreadRunning = !isOutputExLogger;
    }

    
    int ret = logdogSerialRead(&readData, &readSize, buffId, isReadAll, isOtherThreadRunning);
    if (ret == LDD_LOGDOGSERIAL_READ_RESULT_MEMORY_ERROR)
    {
        LDD_ERROR_LOG("[%s] Could not reserve buffer.", __FUNCTION__);
    }
    else
    {
        if (ret == LDD_LOGDOGSERIAL_READ_RESULT_READ_ERROR)
        {
            readSize = 0;
            LDD_ERROR_LOG("[%s] logdogSerialRead error.", __FUNCTION__);
        }

        
        if (isOutputExLogger && readSize == 0)
        {
            isMakeFile = false;
            result = 1;
        }

        if (isMakeFile)
        {
            FILE* fp = CommandUtil::openFile(path, "wb");
            if (fp != nullptr)
            {
                int recodeSize = 0;
                size_t pos = 0;
                int writeResult = 0;

                if (buffId == 0) {
                    setAccOnLogStr(fp);
                }

                while (pos < readSize)
                {
                    memcpy(&recodeSize, &readData[pos], sizeof(unsigned int));
                    LDD_DEBUG_LOG("[%s] recodeSize[%d]", __FUNCTION__, recodeSize);

                    if (readSize < (unsigned int)recodeSize + pos)
                    {
                        LDD_ERROR_LOG("[%s] readSize over error.", __FUNCTION__);
                        break;
                    }

                    if ((recodeSize <= 0) || (recodeSize > INT_MAX))
                    {
                        LDD_ERROR_LOG("[%s] wrong recodeSize error.", __FUNCTION__);
                        break;
                    }

                    mld_logdog_serial_header* buff = reinterpret_cast<mld_logdog_serial_header*>(
                        new (std::nothrow) unsigned char[recodeSize]);
                    if (buff == nullptr) {
                        break;
                    }
                    memcpy(buff, &readData[(pos + sizeof(recodeSize))], (recodeSize - sizeof(unsigned int)));

                    const char *msg = buff->message;
                    while (*msg)
                    {
                        const char *ch = strchrnul(msg, '\n');
                        LDD_DEBUG_LOG("[%s] strlen: msg=%zu  ch=%zu",  __FUNCTION__, strlen(msg), strlen(ch));

                        int writeSerialHeaderTempRes = writeSerialHeader(fp, *buff);
                        if((writeSerialHeaderTempRes > 0) && (writeResult < (INT_MAX - writeSerialHeaderTempRes)))
                        {
                            writeResult += writeSerialHeaderTempRes;
                            LDD_DEBUG_LOG("[%s] writeResult[%d]", __FUNCTION__, writeResult);
                        }
                        else
                        {
                            writeResult = 0;
                            LDD_ERROR_LOG("[%s] writeResult overflow of addition operation error", __FUNCTION__);
                            break;
                        }
                        int writeSerialRes = writeSerial(fp,
                            (reinterpret_cast<uintptr_t>(ch) - reinterpret_cast<uintptr_t>(msg)), msg);
                        if ((INT_MAX - writeSerialRes) >= writeResult)
                        {
                            writeResult += writeSerialRes;
                        }
                        else
                        {
                            LDD_ERROR_LOG("[%s] writeResult overflow of writeSerial operation error", __FUNCTION__);
                        }
                        LDD_DEBUG_LOG("[%s] writeResult[%d]", __FUNCTION__, writeResult);

                        if (*ch == '\0') {
                            break;
                        }
                        msg = ch + 1;
                    }

                    pos += recodeSize;

                    delete[] reinterpret_cast<unsigned char*>(buff);
                    buff = nullptr;
                }

                if ((writeResult != 0) || (readSize == 0))
                {
                    result = 0;
                }

                
                int retClose = CommandUtil::closeFile(fp);
                if (retClose != 0)
                {
                    result = -1;
                    LDD_ERROR_LOG("[%s] closeFile error.", __FUNCTION__);
                }
            }
            else
            {
                LDD_ERROR_LOG("[%s] open error.[%s]", __FUNCTION__, path.c_str());
            }
        }
    }

    delete[] readData;
    readData = nullptr;

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);

    return result;
}

void LogdogSerialManagerThread::commandRead(FILE *fp,char* cmdBuff)
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    int ret = 0;
    bool loop = true;
    while ((ret < LDD_LOGDOGSERIAL_CMDBUFF_MAXSIZE) && (loop == true))
    {
        ret = CommandUtil::readFile(&cmdBuff[0],LDD_LOGDOGSERIAL_CMDBUFF_MAXSIZE,fp);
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

int LogdogSerialManagerThread::commandParse(std::string cmd, char& target, int& pid, int& buffId)
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    int result = -1;
    int c = sscanf(cmd.c_str(), "%c%d.%d", &target, &pid, &buffId);
    if (c >= 2 && ((target == 'N') || (target == 'B')))
    {
        result = 0;
    }

    LDD_DEBUG_LOG("[%s] commandParse result.[%d]", __FUNCTION__, result);
    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);

    return result;
}

void LogdogSerialManagerThread::threadProc()
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    char cmdBuff[LDD_LOGDOGSERIAL_CMDBUFF_MAXSIZE + 1] = { 0 };
    
    FILE* fp_r = CommandUtil::openFile(LDD_LDSC_DCMD, "rb");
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

    cmdBuff[LDD_LOGDOGSERIAL_CMDBUFF_MAXSIZE] = '\0';
    std::string strCmd(cmdBuff);
    StringUtil::deleteSpecifiedString(strCmd, "\n");
    LDD_INFO_LOG("[%s] logdog command[%s]", __FUNCTION__,strCmd.c_str());

    char target = '\0';
    int pid = 0;
    int buffId = 0; // default SYS buffer
    int ret = commandParse(strCmd, target, pid, buffId);
    if (ret == 0 && m_ctx.count(buffId))
    {
        if (target == 'N')
        {
            std::thread threadOutputLogdogSerial = std::thread([this, strCmd, buffId]() {
                    prctl(PR_SET_NAME, "outlogserial", nullptr, nullptr, nullptr);
                    this->execOutputLogdogSerial(strCmd, buffId);
                });
            threadOutputLogdogSerial.detach();
        }
        else
        {
            std::thread threadOutputLogdogSerialContinuous = std::thread([this, strCmd, buffId]() {
                    prctl(PR_SET_NAME, "outlogserialcon", nullptr, nullptr, nullptr);
                    this->execOutputLogdogSerialContinuous(strCmd, buffId);
                });
            threadOutputLogdogSerialContinuous.detach();
        }
    }
    else
    {
        LDD_ERROR_LOG("[%s] command error.[%s]", __FUNCTION__, strCmd.c_str());
    }

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);
}


void LogdogSerialManagerThread::execOutputLogdogSerial(const std::string cmd, const int buffId)
{
    LDD_INFO_LOG("[%s] Exec LogdogSerial Output Check.", __FUNCTION__);
    LDD_DEBUG_LOG("[%s] cmd[%s].", __FUNCTION__, cmd.c_str());

    auto& ctx = m_ctx[buffId];
    
    int adbEnabled = ConfigFileManager::getInstance().getLogdogConfig()->getSerialAdbOutputEnabled();
    LDD_INFO_LOG("[%s] LogdogSerialADBEnabled[%d].", __FUNCTION__, adbEnabled);

    if (ctx.isOutputExLogger)
    {
        adbEnabled = 0;
        LDD_INFO_LOG("[%s] ExLogger Transferring[%d].", __FUNCTION__, adbEnabled);
    }

    outputLogdogSerialALL(cmd, adbEnabled, buffId, ctx.isOtherThreadRunning);

    LDD_DEBUG_LOG("[%s] End LogdogSerial Output Check.", __FUNCTION__);
}


void LogdogSerialManagerThread::execOutputLogdogSerialContinuous(const std::string cmd, const int buffId)
{
    auto& ctx = m_ctx[buffId];
    LDD_INFO_LOG("[%s] Exec LogdogSerial OutputContinuous Check.", __FUNCTION__);
    LDD_DEBUG_LOG("[%s] cmd[%s].", __FUNCTION__, cmd.c_str());

    
    int adbEnabled = ConfigFileManager::getInstance().getLogdogConfig()->getSerialAdbOutputEnabled();
    LDD_INFO_LOG("[%s] LogdogSerialADBEnabled[%d].", __FUNCTION__, adbEnabled);

    
    if (ctx.isOutputExLogger)
    {
        adbEnabled = 0;
        LDD_INFO_LOG("[%s] ExLogger Transferring[%d].", __FUNCTION__, adbEnabled);
    }

    LDD_DEBUG_LOG("[%s] ctx.outputContinuousMtx start.", __FUNCTION__);
    std::lock_guard<std::mutex> lock(ctx.outputContinuousMtx);
    LDD_DEBUG_LOG("[%s] ctx.outputContinuousMtx end.", __FUNCTION__);

    ctx.isOtherThreadRunning = true;

    outputLogdogSerialALL(cmd, adbEnabled, buffId);

    outputLogdogSerialContinuous(cmd, adbEnabled, buffId);

    ctx.isOtherThreadRunning = ctx.isOutputExLogger;

    LDD_DEBUG_LOG("[%s] End LogdogSerial OutputContinuous Check.", __FUNCTION__);
}


void LogdogSerialManagerThread::outputLogdogSerialALL(const std::string cmd, const int adbEnabled, const int buffId, const bool isOtherThreadRunning)
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    std::string path = LDD_LDSC_DATA_PATH + "/" + cmd;
    unsigned char* readData = nullptr;
    int readSize = 0;
    int ret = LDD_LOGDOGSERIAL_READ_RESULT_SUCCESS;
    if (adbEnabled != 0)
    {
        ret = logdogSerialRead(&readData, &readSize, buffId, true, isOtherThreadRunning);
    }
    if (ret == LDD_LOGDOGSERIAL_READ_RESULT_MEMORY_ERROR)
    {
        readSize = 0;
        LDD_ERROR_LOG("[%s] Could not reserve buffer.", __FUNCTION__);
    }
    else if (ret == LDD_LOGDOGSERIAL_READ_RESULT_READ_ERROR)
    {
        readSize = 0;
        LDD_ERROR_LOG("[%s] logdogSerialRead error.", __FUNCTION__);
    }

    
    int fd_w = CommandUtil::openFile(path, O_WRONLY);
    if (fd_w != -1)
    {
        FILE* fp_w = CommandUtil::openFd(fd_w, "wb");
        if (fp_w != nullptr)
        {
            
            int writeSize = CommandUtil::writeFile(fp_w, readData, readSize);
            LDD_DEBUG_LOG("[%s] writeSize[%d].", __FUNCTION__, writeSize);
            if (writeSize != readSize)
            {
                LDD_ERROR_LOG("[%s] writeFile size mismatch. writeSize[%d] readSize[%d].", __FUNCTION__, writeSize, readSize);
            }

            
            int retClose = CommandUtil::closeFile(fp_w);
            if (retClose != 0)
            {
                LDD_ERROR_LOG("[%s] closeFile error.", __FUNCTION__);
            }
        }
        else
        {
            LDD_ERROR_LOG("[%s] fdopen error.", __FUNCTION__);

            int retClose = CommandUtil::closeFile(fd_w);
            if (retClose != 0)
            {
                LDD_ERROR_LOG("[%s] close error.", __FUNCTION__);
            }
        }
    }
    else
    {
        LDD_ERROR_LOG("[%s] open error.", __FUNCTION__);
    }

    delete[] readData;
    readData = nullptr;

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);
}


void LogdogSerialManagerThread::outputLogdogSerialContinuous(const std::string cmd, const int adbEnabled, const int buffId)
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);
    auto& ctx = m_ctx[buffId];

    std::string path = LDD_LDSC_DATA_PATH + "/" + cmd;
    bool loop = true;
    while ((loop) && (adbEnabled != 0))
    {
        
        LDD_DEBUG_LOG("[%s] epoll_wait start.", __FUNCTION__);
        struct epoll_event ev;
        memset(&ev, 0, sizeof ev);
        int eventNum = epoll_wait(ctx.epollFd, &ev, 1, LDD_LOGDOGSERIAL_EPOLL_TIMEOUT);
        LDD_DEBUG_LOG("[%s] epoll_wait end.", __FUNCTION__);
        if (eventNum == -1)
        {
            LDD_FATAL_LOG("[%s] epoll_wait error.", __FUNCTION__);
            break;
        }

        unsigned char* readData = nullptr;
        int readSize = 0;
        int ret = logdogSerialRead(&readData, &readSize, buffId);
        if (ret == LDD_LOGDOGSERIAL_READ_RESULT_SUCCESS)
        {
            
            int fd_w = CommandUtil::openFile(path, O_WRONLY);
            if (fd_w != -1)
            {
                FILE* fp_w = CommandUtil::openFd(fd_w, "wb");
                if (fp_w != nullptr)
                {
                    
                    int writeSize = CommandUtil::writeFile(fp_w, readData, readSize);
                    LDD_DEBUG_LOG("[%s] writeSize[%d].", __FUNCTION__, writeSize);
                    if (writeSize != readSize)
                    {
                        LDD_ERROR_LOG("[%s] writeFile size mismatch. writeSize[%d] readSize[%d].", __FUNCTION__, writeSize, readSize);
                    }

                    
                    ret = CommandUtil::closeFile(fp_w);
                    if (ret != 0)
                    {
                        LDD_ERROR_LOG("[%s] closeFile error.", __FUNCTION__);
                        loop = false;
                    }
                }
                else
                {
                    LDD_ERROR_LOG("[%s] fdopen error.", __FUNCTION__);

                    ret = CommandUtil::closeFile(fd_w);
                    if (ret != 0)
                    {
                        LDD_ERROR_LOG("[%s] close error.", __FUNCTION__);
                    }
                    loop = false;
                }
            }
            else
            {
                LDD_ERROR_LOG("[%s] open error.", __FUNCTION__);
                loop = false;
            }
        }
        else if (ret == LDD_LOGDOGSERIAL_READ_RESULT_MEMORY_ERROR)
        {
            LDD_ERROR_LOG("[%s] Could not reserve buffer.", __FUNCTION__);
            loop = false;
        }
        else
        {
            LDD_ERROR_LOG("[%s] logdogSerialRead error.", __FUNCTION__);
            loop = false;
        }

        delete[] readData;
        readData = nullptr;
        usleep(100 * 1000);
    }

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);
}


int LogdogSerialManagerThread::logdogSerialRead(unsigned char** readData, int* readSize, const int buffId, const bool isReadAll, const bool isOtherThreadRunning)
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    if ((readData == nullptr) || (readSize == nullptr))
    {
        LDD_ERROR_LOG("[%s] argument illegal.", __FUNCTION__);
        return LDD_LOGDOGSERIAL_READ_RESULT_READ_ERROR;
    }

    auto& ctx = m_ctx[buffId];

    LDD_DEBUG_LOG("[%s] ctx.driverMtx start.", __FUNCTION__);
    std::lock_guard<std::mutex> lock(ctx.driverMtx);
    LDD_DEBUG_LOG("[%s] ctx.driverMtx end.", __FUNCTION__);

    LDD_DEBUG_LOG("[%s] isReadAll[%d].", __FUNCTION__, isReadAll);
    LDD_DEBUG_LOG("[%s] isOtherThreadRunning[%d].", __FUNCTION__, isOtherThreadRunning);
    if (isReadAll == true)
    {
        int readflag = 0;
        if (isOtherThreadRunning == true)
        {
            readflag = ioctl(ctx.driverFd, MLD_SET_READ_AGAIN);
            if ((readflag < 0))
            {
                LDD_INFO_LOG("[%s] ioctl MLD_SET_READ_AGAIN ret[%d].", __FUNCTION__, readflag);
                return 0;
            }
        }
        else
        {
            readflag = ioctl(ctx.driverFd, MLD_SET_READ_ALL);
            if (readflag < 0)
            {
                LDD_INFO_LOG("[%s] ioctl MLD_SET_READ_ALL ret[%d].", __FUNCTION__, readflag);
                return 0;
            }
        }
    }

    int ret = LDD_LOGDOGSERIAL_READ_RESULT_SUCCESS;
    *readSize = ioctl(ctx.driverFd, MLD_GET_READ_SIZE);
    LDD_DEBUG_LOG("[%s] readSize.[%d]", __FUNCTION__, *readSize);
    if (*readSize > 0)
    {
        *readData = new(std::nothrow) unsigned char[*readSize];
        
        if (*readData == nullptr)
        {
            ret = LDD_LOGDOGSERIAL_READ_RESULT_MEMORY_ERROR;
            LDD_ERROR_LOG("[%s] Could not reserve buffer.", __FUNCTION__);
        }
        else
        {
            int result = read(ctx.driverFd, *readData, *readSize);
            if (*readSize == result)
            {
                LDD_DEBUG_LOG("[%s] read result[%d].", __FUNCTION__, result);
            }
            else if ((result > 0) && (*readSize != result))
            {
                LDD_WARN_LOG("[%s] read size mismatch. read result:[%d] *readSize:[%d]", __FUNCTION__, result, *readSize);
                *readSize = result;
            }
            else
            {
                ret = LDD_LOGDOGSERIAL_READ_RESULT_READ_ERROR;
                LDD_ERROR_LOG("[%s] read error[%d].", __FUNCTION__, result);
            }
        }
    }
    else
    {
        LDD_DEBUG_LOG("[%s] ioctl MLD_GET_READ_SIZE ret[%d].", __FUNCTION__, *readSize);
    }

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);

    return ret;
}

char LogdogSerialManagerThread::filterPriToChar(const int pri) {
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    char str = 0;
    switch (pri) {
        case ANDROID_LOG_VERBOSE:
            str = 'V';
            break;
        case ANDROID_LOG_DEBUG:
            str = 'D';
            break;
        case ANDROID_LOG_INFO:
            str = 'I';
            break;
        case ANDROID_LOG_WARN:
            str = 'W';
            break;
        case ANDROID_LOG_ERROR:
            str = 'E';
            break;
        case ANDROID_LOG_FATAL:
            str = 'F';
            break;
        case ANDROID_LOG_SILENT:
            str = 'S';
            break;
        default:
            str = '?';
            break;
    }

    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);

    return str;
}

int LogdogSerialManagerThread::writeSerialHeader(FILE* fp, const mld_logdog_serial_header& slog) {
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    struct timespec ts {
        slog.sec, slog.nsec
    };
    LDD_DEBUG_LOG("[%s] tv_sec=%ld  tv_nsec=%ld", __FUNCTION__, ts.tv_sec, ts.tv_nsec);

    struct tm tm;
    localtime_r(&ts.tv_sec, &tm);

    char header[LDD_LOGDOGSERIAL_HEADER_MAXSIZE];
    snprintf(header, sizeof(header),
        "%02d-%02d-%02d %02d:%02d:%02d.%03ld" " %5d %5d %c %s: ",
        ((INT_MAX-1900) > tm.tm_year) ? tm.tm_year + 1900 : static_cast<unsigned int>(tm.tm_year) + 1900,
        tm.tm_mon + 1,
        tm.tm_mday,
        tm.tm_hour,
        tm.tm_min,
        tm.tm_sec,
        ts.tv_nsec / 1000 / 1000,
        slog.pid,
        slog.tid,
        filterPriToChar(slog.priority),
        slog.tag
        );
    std::string serialHeader(header);

    int writeSize = CommandUtil::writeFile(fp, serialHeader.c_str(), serialHeader.size());

    LDD_DEBUG_LOG("[%s] writeFile writeSize[%d]", __FUNCTION__, writeSize);
    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);

    return writeSize;
}

int LogdogSerialManagerThread::writeSerial(FILE* fp, const int size, const char* msg) {
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    LDD_DEBUG_LOG("[%s] size:%d", __FUNCTION__, size);

    int strSize = size + 1 + 1;
    char serialStr[strSize];
    snprintf(serialStr, strSize, "%.*s\n", size, msg);
    std::string serial(serialStr);

    int writeSize = CommandUtil::writeFile(fp, serial.c_str(), serial.size());

    LDD_DEBUG_LOG("[%s] writeFile writeSize[%d]", __FUNCTION__, writeSize);
    LDD_DEBUG_LOG("[%s] end.", __FUNCTION__);

    return writeSize;
}

void LogdogSerialManagerThread::setAccOnLogStr(FILE* fp) {

    struct timespec tp;
    clock_gettime(CLOCK_MONOTONIC_RAW, &tp);
    long usec = tp.tv_nsec / 1000;

    struct timespec ts;
    clock_gettime(CLOCK_REALTIME, &ts);

    struct tm time;
    localtime_r(&ts.tv_sec, &time);
    long msec = ts.tv_nsec / 1000000;

    (void)fprintf(fp, "[%5ld.%06ld] %s %04d-%02d-%02d %02d:%02d:%02d.%03ld\n",
        tp.tv_sec, usec, LDD_STR_ACC_ON.c_str(),
        ((INT_MAX-1900) > time.tm_year) ? time.tm_year + 1900 : static_cast<unsigned int>(time.tm_year) + 1900,
        ((INT_MAX-1) > time.tm_mon) ? time.tm_mon + 1 : static_cast<unsigned int>(time.tm_mon) + 1,
        time.tm_mday,
        time.tm_hour,
        time.tm_min,
        time.tm_sec,
        msec
        );
}

}
}
}
