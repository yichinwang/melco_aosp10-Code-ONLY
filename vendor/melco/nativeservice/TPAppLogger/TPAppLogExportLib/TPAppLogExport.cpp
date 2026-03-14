/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "tpapplogexportlib"

#include <sys/types.h>
#include <sys/stat.h>
#include <unistd.h>

#include "CommonUtil.h"
#include "CyclicLogWrite.h"
#include "LogcatManager.h"
#include "TPAppLogExport.h"

namespace mitsubishielectric {
namespace ahu {
namespace tpapplogexportlib {

/**
 * Execute export log
 *
 * @param[in] dstPath - output destination path
 * @return true: success, false: failure
 */
bool TPAppLogExport::executeExportLog(const std::string dstPath)
{
    bool ret = false;
    struct stat s_dstPath;
    int ret_stat_dstPath;

    TLX_INFO_LOG("[TPAppLogExport::%s(%d)] Export Lib start. [%s]", __FUNCTION__, __LINE__, dstPath.c_str());
    CyclicLogWrite::LogOutI(LOGID_EXPORTLIB_START, {dstPath}, {128});

    // existence check of output destination path
    ret_stat_dstPath = stat(dstPath.c_str(), &s_dstPath);
    if (ret_stat_dstPath == 0)
    {
        // collect logcat log
        collectLogcat(dstPath);

        // execute sync
        TLX_INFO_LOG("[TPAppLogExport::%s(%d)] Sync Start!", __FUNCTION__, __LINE__);
        CyclicLogWrite::LogOutI(LOGID_EXPORTLIB_START_SYNC);
        sync();
        TLX_INFO_LOG("[TPAppLogExport::%s(%d)] Sync End!", __FUNCTION__, __LINE__);
        CyclicLogWrite::LogOutI(LOGID_EXPORTLIB_END_SYNC);

        ret = true;
    }

    TLX_INFO_LOG("[TPAppLogExport::%s(%d)] Export Lib end. [%d]", __FUNCTION__, __LINE__, ret);
    CyclicLogWrite::LogOutI(LOGID_EXPORTLIB_END, {ret});

    return ret;
}

/**
 * Collect logcat log
 *
 * @param[in] dstPath - output destination path
 * @return void
 */
void TPAppLogExport::collectLogcat(const std::string dirPath)
{
    TLX_DEBUG_LOG("[TPAppLogExport::%s(%d)] start.", __FUNCTION__, __LINE__);

    // Create file path. (file name : logcat_YYYYMMDD_hhmmss.txt)
    std::string timeString = CommonUtil::getCurrentTimeString();
    std::string fileName = "logcat_" + timeString + ".txt";
    std::string filePath = dirPath + "/" + fileName;

    TLX_INFO_LOG("[TPAppLogExport::%s(%d)] Output Logcat START[file name:%s].", __FUNCTION__, __LINE__, fileName.c_str());
    CyclicLogWrite::LogOutI(LOGID_EXPORTLIB_START_OUTPUT, {fileName}, {32});

    // output logcat log file
    LogcatManager::getInstance().collectFile(filePath);

    struct stat s;
    int output_size = -1;
    int ret_stat = stat(filePath.c_str(), &s);
    if (ret_stat == 0)
    {
        output_size = static_cast<int>(s.st_size);
    }

    TLX_INFO_LOG("[%s(%d)] Output Logcat END[size:%d].", __FUNCTION__, __LINE__, output_size);
    CyclicLogWrite::LogOutI(LOGID_EXPORTLIB_END_OUTPUT, {output_size});

    TLX_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

extern "C" {
    bool executeExportLog(const std::string dstPath)
    {
        return TPAppLogExport::executeExportLog(dstPath);
    }
}

} // namespace tpapplogexportlib
} // namespace ahu
} // namespace mitsubishielectric
