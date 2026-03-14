/*
* COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
* ALL RIGHTS RESERVED
*/

#include "Log.h"
#include "VehicleHalLog.h"

#include <cstdlib>
#include <fstream>
#include <iostream>
#include <string>

static const std::string LOGDOG_FORMAT_PATH = "vendor/melco/efw/Config/LogdogFormat";

using namespace vendor::hardware::automotive::vehicle::V1_0;

int main()
{
   const std::string androidBuildTop = std::getenv("ANDROID_BUILD_TOP");
   const std::string logdogFormatFullPath = androidBuildTop + "/" + LOGDOG_FORMAT_PATH;

   const std::string vehiclehalCsvPath = logdogFormatFullPath + "/" + "VEHICLEHAL.csv";

   initLogMessages();

   using ::com::mitsubishielectric::ahu::common::DumpToCsvConfig;

   std::fstream vehiclehalCsvFtream{vehiclehalCsvPath, std::ios_base::out};
   DumpToCsvConfig(VHAL_FUNC_ID, vehiclehalCsvFtream);

   terminateLogMessages();

   return 0;
}
