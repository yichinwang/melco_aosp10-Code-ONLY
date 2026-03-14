/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Log.h"
#include "TmdLog.h"

#include <cstdlib>
#include <fstream>
#include <iostream>
#include <string>

static const std::string LOGDOG_FORMAT_PATH = "vendor/melco/efw/Config/LogdogFormat";

using namespace com::mitsubishielectric::ahu::touchmonitordaemon;

int main()
{
    const std::string androidBuildTop = std::getenv("ANDROID_BUILD_TOP");
    const std::string logdogFormatFullPath = androidBuildTop + "/" + LOGDOG_FORMAT_PATH;

    const std::string tmdCsvPath = logdogFormatFullPath + "/" + "TOUCHMONITOR.csv";
    const std::string motionEventCsvPath = logdogFormatFullPath + "/" + "MOTION_EVENT.csv";

    initLogMessages();

    using ::com::mitsubishielectric::ahu::common::DumpToCsvConfig;

    std::fstream tmdCsvFtream{tmdCsvPath, std::ios_base::out};
    DumpToCsvConfig(FuncId::TMD_ID, tmdCsvFtream);

    std::fstream motionEventCsvFtream{motionEventCsvPath, std::ios_base::out};
    DumpToCsvConfig(FuncId::MOTION_EVENT_ID, motionEventCsvFtream);

    terminateLogMessages();

    return 0;
}
