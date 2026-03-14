/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "tpapploggerd"

#include <cstring>
#include <cstdio>

#include "tpapplogger.h"
#include "common/CommonUtil.h"
#include "common/CyclicLogWrite.h"

namespace mitsubishielectric {
namespace ahu {
namespace tpapploggerd {

/**
 * Create directory
 *
 * @param[in] dirPath - directory path
 * @param[in] mode - access mode
 * @return void
 */
void CommonUtil::createDirectory(const std::string dirPath, const mode_t mode)
{
    TLD_DEBUG_LOG("[%s] start. dirPath[%s]", __FUNCTION__, dirPath.c_str());

    char cmd[TLD_UTILS_COMMAND_LEN];
    memset(cmd, 0, sizeof(cmd));
    const int res = snprintf(cmd, sizeof(cmd), "%smkdir -pm %o %s",
        TLD_UTILS_COMMAND_BIN_PATH.c_str(), mode, dirPath.c_str());
    if ((res > 0) && (res < TLD_UTILS_COMMAND_LEN)) {
        ExecCommand(cmd);
    } else {
        TLD_WARN_LOG("[%s] command construction failed", __FUNCTION__);
    }
}

/**
 * Delete directory/file
 *
 * @param[in] filePath - directory/file path
 * @return void
 */
void CommonUtil::deleteFile(const std::string filePath)
{
    TLD_DEBUG_LOG("[%s] start. filePath[%s]", __FUNCTION__, filePath.c_str());

    char cmd[TLD_UTILS_COMMAND_LEN];
    memset(cmd, 0, sizeof(cmd));
    const int res = snprintf(cmd, sizeof(cmd), "%srm -rf %s", TLD_UTILS_COMMAND_BIN_PATH.c_str(),
        filePath.c_str());
    if ((res > 0) && (res < TLD_UTILS_COMMAND_LEN)) {
        ExecCommand(cmd);
    } else {
        TLD_WARN_LOG("[%s] command construction failed", __FUNCTION__);
    }
}

/**
 * Getting current tick value (long)
 *
 * @return current tick value (long)
 */
long CommonUtil::getCurrentTickLong()
{
    struct timespec ts = getCurrentTick();
    return ts.tv_sec * 1000 + ts.tv_nsec / 1000000;
}

/**
 * Getting current tick value
 *
 * @return current tick value
 */
struct timespec CommonUtil::getCurrentTick()
{
    struct timespec ts;
    clock_gettime(CLOCK_MONOTONIC_RAW, &ts);

    return ts;
}

/**
 * Execute command
 *
 * @param[in] command - execute command
 * @return void
 */
void CommonUtil::ExecCommand(const char* command)
{
    TLD_DEBUG_LOG("[%s] start. command[%s]", __FUNCTION__, command);

    FILE* fp = pipeExecuteStart(command);

    if (fp != nullptr)
    {
        pipeExecuteEnd(fp);
    }
}

/**
 * Execute command (output result)
 *
 * @param[in] command - execute command
 * @param[out] outputList - output result
 * @return void
 */
void CommonUtil::ExecCommand(const char* command, std::vector<std::string>& outputList)
{
    TLD_DEBUG_LOG("[%s] start. command[%s]", __FUNCTION__, command);

    FILE* fp = pipeExecuteStart(command);

    if (fp != nullptr)
    {
        char line[TLD_UTILS_BUFFER_LEN];
        while (fgets(line, sizeof(line), fp))
        {
            outputList.push_back(std::string(line));
        }

        pipeExecuteEnd(fp);
    }
}

/**
 * Start command
 *
 * @param[in] command - execute command
 * @return file pointer of execution command
 */
FILE* CommonUtil::pipeExecuteStart(const char* command)
{
    FILE* fp = popen(command, "r");
    if (!fp)
    {
        TLD_WARN_LOG("[%s] popen error. [command:%s]", __FUNCTION__, command);
        CyclicLogWrite::LogOutW(LOGID_COMMON_COMMAND_POPEN_ERROR, {command}, {256});
        return nullptr;
    }

    return fp;
}

/**
 * End command
 *
 * @param[in] file pointer of execution command
 * @return void
 */
void CommonUtil::pipeExecuteEnd(FILE* fp)
{
    int result = pclose(fp);

    if (result == -1)
    {
        TLD_WARN_LOG("[%s] pclose error! [errno:%d(%s)]", __FUNCTION__, errno, strerror(errno));
        CyclicLogWrite::LogOutW(LOGID_COMMON_COMMAND_PCLOSE_ERROR, {errno});
    }
}

} // namespace tpapploggerd
} // namespace ahu
} // namespace mitsubishielectric
