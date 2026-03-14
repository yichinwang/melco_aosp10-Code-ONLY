/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogxptlib"

#include <sys/stat.h>
#include <dirent.h>

#include "CommandUtil.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogxptlib {

std::string m_dirPath;

void CommandUtil::createDirectory(std::string dirPath, mode_t mode)
{
    char cmd[LDX_UTILS_COMMAND_LEN];
    memset(cmd, 0, sizeof(cmd));
    snprintf(cmd, sizeof(cmd), "%smkdir -pm %o %s", LDX_UTILS_COMMAND_BIN_PATH.c_str(), mode, dirPath.c_str());
    ExecCommand(cmd);
}

void CommandUtil::deleteFile(std::string filePath)
{
    char cmd[LDX_UTILS_COMMAND_LEN];
    memset(cmd, 0, sizeof(cmd));
    snprintf(cmd, sizeof(cmd), "%srm -rf %s", LDX_UTILS_COMMAND_BIN_PATH.c_str(), filePath.c_str());
    ExecCommand(cmd);
}

void CommandUtil::moveFile(std::string srcFilePath, std::string dstFilePath)
{
    char cmd[LDX_UTILS_COMMAND_LEN];
    memset(cmd, 0, sizeof(cmd));
    snprintf(cmd, sizeof(cmd), "%smv -f %s %s", LDX_UTILS_COMMAND_BIN_PATH.c_str(), srcFilePath.c_str(), dstFilePath.c_str());
    ExecCommand(cmd);
}

void CommandUtil::copyFile(std::string srcFilePath, std::string dstFilePath)
{
    char cmd[LDX_UTILS_COMMAND_LEN];
    memset(cmd, 0, sizeof(cmd));
    snprintf(cmd, sizeof(cmd), "%scp -prf %s %s", LDX_UTILS_COMMAND_BIN_PATH.c_str(), srcFilePath.c_str(), dstFilePath.c_str());
    ExecCommand(cmd);
}

void CommandUtil::getFileList(std::string dirPath, std::vector<std::string>& dirList, bool isDate)
 {
    int i, dirElements;
    struct dirent **namelist;

    if (isDate == true)
    {
        m_dirPath = dirPath;
        dirElements = scandir(dirPath.c_str(), &namelist, selectDot, timeSort);
    }
    else
    {
        dirElements = scandir(dirPath.c_str(), &namelist, selectDot, alphasort);
    }

    if (dirElements == -1)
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
    char fileName[LDX_UTILS_COMMAND_LEN];

    memset(fileName, 0, sizeof(fileName));
    snprintf(fileName, sizeof(fileName), "%s/%s", m_dirPath.c_str(), (*v1)->d_name);
    stat(fileName, &s1);

    memset(fileName, 0, sizeof(fileName));
    snprintf(fileName, sizeof(fileName), "%s/%s", m_dirPath.c_str(), (*v2)->d_name);
    stat(fileName, &s2);

//    return (int)(s1.st_mtime - s2.st_mtime) ;   // old sort
    return (int)(s2.st_mtime - s1.st_mtime) ;   // new sort
}

std::string CommandUtil::getCurrentTimeString()
{
    char cTimeString[LDX_UTILS_COMMAND_TIME_LEN];

    struct timespec ts = getCurrentTime();
    struct tm time;
    localtime_r(&ts.tv_sec, &time);

    snprintf(cTimeString, LDX_UTILS_COMMAND_TIME_LEN, "%04d%02d%02d%02d%02d%02d%09ld",
    time.tm_year + 1900, time.tm_mon + 1, time.tm_mday, time.tm_hour, time.tm_min, time.tm_sec, ts.tv_nsec);
    return  std::string(cTimeString);
}

struct timespec CommandUtil::getCurrentTime()
{
    struct timespec ts;
    clock_gettime(CLOCK_REALTIME, &ts);

    return ts;
}

void CommandUtil::ExecCommand(const char* command)
{
    FILE* fp = pipeExecuteStart(command);

    if (fp != nullptr)
    {
        pipeExecuteEnd(fp);
    }
}

FILE* CommandUtil::pipeExecuteStart(const char* command)
{
    FILE* fp = popen(command, "r");
    if (!fp) {
        return nullptr;
    }

    return fp;
}

void CommandUtil::pipeExecuteEnd(FILE* fp)
{
    pclose(fp);
}

}
}
}
