
/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include <sys/stat.h>
#include <sys/types.h>
#include <dirent.h>
#include <grp.h>
#include <unistd.h>

#include "common/CommandUtil.h"
#include "logdogd.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {



std::mutex dateSort_mtx;
std::string m_dirPath;
enum LDD_UTILS_DATA_SORT m_sortKind;

/**
 */
void CommandUtil::createDirectory(std::string dirPath, mode_t mode)
{
    LDD_DEBUG_LOG("[%s] start. dirPath[%s]", __FUNCTION__, dirPath.c_str());

    char cmd[LDD_UTILS_COMMAND_LEN];
    memset(cmd, 0, sizeof(cmd));
    snprintf(cmd, sizeof(cmd), "%smkdir -pm %o %s", LDD_UTILS_COMMAND_BIN_PATH.c_str(), mode, dirPath.c_str());
    ExecCommand(cmd);
}

/**
 */
void CommandUtil::createDirectory(std::string dirPath, std::string grName, mode_t mode)
{
    createDirectory(dirPath, mode);

    struct group *grp = getgrnam(grName.c_str());
    if(grp == NULL) {
        LDD_INFO_LOG("[%s(%d)] getgrnam error", __FUNCTION__, __LINE__);
    }
    else {
        if (chown(dirPath.c_str(), -1, grp->gr_gid) == -1) {
             LDD_INFO_LOG("[%s(%d)] chown error", __FUNCTION__, __LINE__);
         }
    }
}

/**
 */
void CommandUtil::deleteFile(std::string filePath)
{
    LDD_DEBUG_LOG("[%s] start. filePath[%s]", __FUNCTION__, filePath.c_str());

    char cmd[LDD_UTILS_COMMAND_LEN];
    memset(cmd, 0, sizeof(cmd));
    snprintf(cmd, sizeof(cmd), "%srm -rf %s", LDD_UTILS_COMMAND_BIN_PATH.c_str(), filePath.c_str());
    ExecCommand(cmd);
}

/**
 */
void CommandUtil::moveFile(std::string srcFilePath, std::string dstFilePath)
{
    LDD_DEBUG_LOG("[%s] start. srcFilePath[%s] dstFilePath[%s]", __FUNCTION__, srcFilePath.c_str(), dstFilePath.c_str());

    
    
    char cmd[LDD_UTILS_COMMAND_LEN];
    memset(cmd, 0, sizeof(cmd));
    snprintf(cmd, sizeof(cmd), "%smv -f %s %s", LDD_UTILS_COMMAND_BIN_PATH.c_str(), srcFilePath.c_str(), dstFilePath.c_str());
    ExecCommand(cmd);
}

/**
 */
void CommandUtil::copyFile(std::string srcFilePath, std::string dstFilePath)
{
    LDD_DEBUG_LOG("[%s] start. srcFilePath[%s] dstFilePath[%s]", __FUNCTION__, srcFilePath.c_str(), dstFilePath.c_str());

    char cmd[LDD_UTILS_COMMAND_LEN];
    memset(cmd, 0, sizeof(cmd));
    snprintf(cmd, sizeof(cmd), "%scp -prf %s %s", LDD_UTILS_COMMAND_BIN_PATH.c_str(), srcFilePath.c_str(), dstFilePath.c_str());
    ExecCommand(cmd);
}


int CommandUtil::openFile(std::string filePath, int flags)
{
    LDD_DEBUG_LOG("[%s] start. filePath[%s] flags[%d]", __FUNCTION__, filePath.c_str(), flags);

    return open(filePath.c_str(), flags);
}


FILE* CommandUtil::openFd(int fd, std::string mode)
{
    LDD_DEBUG_LOG("[%s] start. fd[%d] mode[%s]", __FUNCTION__, fd, mode.c_str());

    return fdopen(fd, mode.c_str());
}

/**
 */
FILE* CommandUtil::openFile(std::string filePath, std::string mode)
{
    LDD_DEBUG_LOG("[%s] start. filePath[%s] mode[%s]", __FUNCTION__, filePath.c_str(), mode.c_str());

    return fopen(filePath.c_str(), mode.c_str());
}


int CommandUtil::closeFile(int fd)
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    return close(fd);
}

/**
 */
int CommandUtil::closeFile(FILE* fp)
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    int ret = 0;

    if (fp != nullptr)
    {
        ret = fclose(fp);
    }

    return ret;
}

/**
 */
unsigned int CommandUtil::writeFile(FILE* fp, const void* data, const unsigned int dataSize)
{
    LDD_DEBUG_LOG("[%s] start. dataSize[%u]", __FUNCTION__, dataSize);
    LDD_DEBUG_LOG("[%s] data[%s].", __FUNCTION__, data);

    return fwrite(data, sizeof(char), dataSize, fp);
}

/**
 */
bool CommandUtil::writeFileAppendOnly(std::string filePath, void* data, unsigned int dataSize)
{
    LDD_DEBUG_LOG("[%s] start. filePath[%s] dataSize[%u]", __FUNCTION__, filePath.c_str(), dataSize);


    unsigned int size = 0;

    FILE* fp = openFile(filePath, "ab");
    if (fp != nullptr)
    {
        size = writeFile(fp, (void*)data, dataSize);
        closeFile(fp);
    }

    return (size == dataSize); 
}

/**
 */
unsigned int CommandUtil::readFile(void* buff, unsigned int buffSize, FILE* fp)
{
    return fread(buff, buffSize, 1, fp);
}

/**
 */
unsigned int CommandUtil::seekFile(FILE* fp, long offset, int origin)
{
    return fseek(fp, offset, origin);
}

/**
 */
unsigned long CommandUtil::getFileSize(std::string fileName)
{
    LDD_DEBUG_LOG("[%s] start. fileName[%s]", __FUNCTION__, fileName.c_str());

    off_t fsize = 0;
    FILE *fp = fopen(fileName.c_str(), "rb");
    if (fp)
    {
        fseek(fp, 0, SEEK_END);
        const off_t offset = ftello(fp);
        if (offset != -1) {
            fsize = offset;
        }
        fclose(fp);
    }

    LDD_DEBUG_LOG("[%s] return filesize[%ld].", __FUNCTION__, fsize);

    return (unsigned long) fsize;
}



void CommandUtil::getFileList(std::string dirPath, std::vector<std::string>& dirList, enum LDD_UTILS_DATA_SORT dateSortKind)
 {
    int i, dirElements;
    struct dirent **namelist = nullptr;

    std::lock_guard<std::mutex> lock(dateSort_mtx);

    if (dateSortKind != LDD_UTILS_DATE_SORT_NONE)
    {
        m_dirPath = dirPath;
        m_sortKind = dateSortKind;
        dirElements = scandir(dirPath.c_str(), &namelist, selectDot, timeSort);
    }
    else
    {
        dirElements = scandir(dirPath.c_str(), &namelist, selectDot, alphasort);
    }

    if (dirElements == -1 || dirElements == 0)
    {
        return;
    }

    for (i = 0 ; i < dirElements ; i++)
    {
        dirList.push_back(std::string(namelist[i]->d_name));
        free(namelist[i]);
    }
    free(namelist);
}


int CommandUtil::selectDot(const struct dirent *dir)
{
    if(dir->d_name[0] == '.')
    {
        return (0);
    }
    return (1);
}

int CommandUtil::timeSort(const struct dirent **v1, const struct dirent **v2)
{
    struct stat s1, s2 ;
    char fileName[LDD_UTILS_COMMAND_LEN];

    memset(fileName, 0, sizeof(fileName));
    snprintf(fileName, sizeof(fileName), "%s/%s", m_dirPath.c_str(), (*v1)->d_name);
    stat(fileName, &s1);

    memset(fileName, 0, sizeof(fileName));
    snprintf(fileName, sizeof(fileName), "%s/%s", m_dirPath.c_str(), (*v2)->d_name);
    stat(fileName, &s2);

    if (m_sortKind == LDD_UTILS_DATE_SORT_ASC)
    {
        return (int)(s1.st_mtime - s2.st_mtime) ;   
    }
    else
    {
        return (int)(s2.st_mtime - s1.st_mtime) ;   
    }
}


void CommandUtil::getDmesgLog(std::vector<std::string>& outputList)
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    char cmd[LDD_UTILS_COMMAND_LEN];
    memset(cmd, 0, sizeof(cmd));
    snprintf(cmd, sizeof(cmd), "%sdmesg", LDD_UTILS_COMMAND_BIN_PATH.c_str());
    ExecCommand(cmd, outputList);
}


void CommandUtil::getCpuStatus(std::vector<std::string>& outputList)
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    char cmd[LDD_UTILS_COMMAND_LEN];
    memset(cmd, 0, sizeof(cmd));
    snprintf(cmd, sizeof(cmd), "%stop -b -n 1", LDD_UTILS_COMMAND_BIN_PATH.c_str());
    ExecCommand(cmd, outputList);
}


void CommandUtil::getMemoryStatus(std::vector<std::string>& outputList)
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);

    char cmd[LDD_UTILS_COMMAND_LEN];
    memset(cmd, 0, sizeof(cmd));
    snprintf(cmd, sizeof(cmd), "/system/bin/dumpsys meminfo");
    ExecCommand(cmd, outputList);
}




/**
 * Getting process list.
 * @param[out] outputList - process list
 * @return void
 */
void CommandUtil::getProcessList(std::vector<std::string>& outputList)
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);
    char cmd[LDD_UTILS_COMMAND_LEN];
    memset(cmd, 0, sizeof(cmd));
    std::string param = "%MEM";
#ifdef LDD_PS_TID_ON
 
    snprintf(cmd, sizeof(cmd), "%sps -A -T -w -o PID,TID,UID,USER,GID,GROUP,STIME,PCPU,NAME,CMD,LABEL", LDD_UTILS_COMMAND_BIN_PATH.c_str());
#else
    snprintf(cmd, sizeof(cmd), "%sps -A -w -o PID,TID,PPID,UID,USER,GID,GROUP,STIME,PCPU,%s,NAME,CMD,LABEL", LDD_UTILS_COMMAND_BIN_PATH.c_str(), param.c_str());
#endif
    ExecCommand(cmd, outputList);
}

/**
 * Getting pid.
 * @param[out] processName - process name
 * @param[out] pid - pid
 * @return void
 */
void CommandUtil::getPid(const std::string& processName, std::vector<std::string>& outputList)
{
    LDD_DEBUG_LOG("[%s] start.", __FUNCTION__);
    char cmd[LDD_UTILS_COMMAND_LEN];
    memset(cmd, 0, sizeof(cmd));
    const int res = snprintf(
        cmd, sizeof(cmd), "%spgrep %s", LDD_UTILS_COMMAND_BIN_PATH.c_str(), processName.c_str());
    if (res > 0) {
        ExecCommand(cmd, outputList);
    } else {
        LDD_WARN_LOG("[%s] execution issue.", __FUNCTION__);
    }
}

/**
 */
void CommandUtil::compressDirectory(std::string dirPath, std::string dirName)
{
    LDD_DEBUG_LOG("[%s] start. dirPath[%s], dirName[%s]", __FUNCTION__, dirPath.c_str(), dirName.c_str());

    char cmd[LDD_UTILS_COMMAND_LEN];
    memset(cmd, 0, sizeof(cmd));
    snprintf(cmd, sizeof(cmd), "%star -czf %s/%s.tar.gz -C %s %s",
                            LDD_UTILS_COMMAND_BIN_PATH.c_str(),
                            dirPath.c_str(),
                            dirName.c_str(),
                            dirPath.c_str(),
                            dirName.c_str());
    ExecCommand(cmd);
}


int CommandUtil::makeFIFO(std::string filePath, mode_t mode)
{
    LDD_DEBUG_LOG("[%s] start. filePath[%s] mode[%o]", __FUNCTION__, filePath.c_str(), mode);

    return mkfifo(filePath.c_str(), mode);
}

long CommandUtil::getCurrentTickLong()
{
    struct timespec ts = getCurrentTick();
    return ts.tv_sec * 1000 + ts.tv_nsec / 1000000;
}

std::string CommandUtil::getCurrentTimeString()
{
    char cTimeString[LDD_UTILS_COMMAND_TIME_LEN];

    
    struct timespec ts = getCurrentTime();
    struct tm time;
    localtime_r(&ts.tv_sec, &time);

    
    snprintf(cTimeString, LDD_UTILS_COMMAND_TIME_LEN, "%04d%02d%02d_%02d%02d%02d",
    time.tm_year + 1900, time.tm_mon + 1, time.tm_mday, time.tm_hour, time.tm_min, time.tm_sec);
    return  std::string(cTimeString);
}

struct timespec CommandUtil::getCurrentTick()
{
    struct timespec ts = {};
    clock_gettime(CLOCK_MONOTONIC_RAW, &ts);

    return ts;
}

struct timespec CommandUtil::getCurrentTime()
{
    struct timespec ts = {};
    clock_gettime(CLOCK_REALTIME, &ts);

    return ts;
}


void CommandUtil::ExecCommand(const char* command)
{
    LDD_DEBUG_LOG("[%s] start. command[%s]", __FUNCTION__, command);

    FILE* fp = pipeExecuteStart(command);

    if (fp != nullptr)
    {
        pipeExecuteEnd(fp);
    }
}


void CommandUtil::ExecCommand(const char* command, std::vector<std::string>& outputList)
{
    LDD_DEBUG_LOG("[%s] start. command[%s]", __FUNCTION__, command);

    FILE* fp = pipeExecuteStart(command);

    if (fp != nullptr)
    {
        char line[1024];
        while (fgets(line, sizeof(line), fp))
        {
            outputList.push_back(std::string(line));
        }

        pipeExecuteEnd(fp);
    }
}

FILE* CommandUtil::pipeExecuteStart(const char* command)
{


    FILE* fp = popen(command, "r");
    if (!fp) {
        LDD_FATAL_LOG("[%s] popen error. [command:%s]", __FUNCTION__, command);
        return nullptr;
    }

    return fp;
}

void CommandUtil::pipeExecuteEnd(FILE* fp)
{
    int result = pclose(fp);

    if (result == -1)
    {
        LDD_FATAL_LOG("[%s] pclose error! [errno:%d(%s)]", __FUNCTION__, errno, strerror(errno));
    }
}

time_t CommandUtil::i32_2time(const int32_t time)
{
    return static_cast<uint32_t>(time);
}

long CommandUtil::i32_2long(const int32_t time)
{
    return time;
}

}
}
}
