/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleInfoDaemonLog.h"

#include <fstream>
#include <iostream>

using namespace com::mitsubishielectric::ahu;

bool dumpLogdogCvsFormat(const char* logdogCsvFormatPath, common::FunctionID funcId)
{
    std::ofstream logdogCsvFormat{logdogCsvFormatPath, std::ios_base::trunc};
    bool result{false};

    if (logdogCsvFormat.is_open()) {
        common::DumpToCsvConfig(funcId, logdogCsvFormat);
        logdogCsvFormat.close();
        result = true;
    }
    else {
        std::cout << "ERROR: Could not open logdog csv format file: " << logdogCsvFormatPath
                  << std::endl;
    }

    return result;
}

int main(int argc, char** argv)
{
    if (argc < 3) {
        std::cout << "ERROR: Specify output paths to logdog csv format files corresponding VID and "
                     "VID_ERROR LogFuncIds respectively"
                  << std::endl;
        return -1;
    }

    vehicleinfo::impl::InitializeVehicleInfoDaemonLogMessages();

    const char* vidLogdogCsvFormatPath = argv[1];
    const bool vidDumped =
        dumpLogdogCvsFormat(vidLogdogCsvFormatPath, vehicleinfo::impl::LogFuncId::VID);

    const char* vidErrorLogdogCsvFormatPath = argv[2];
    const bool vidErrorDumped =
        dumpLogdogCvsFormat(vidErrorLogdogCsvFormatPath, vehicleinfo::impl::LogFuncId::VID_ERROR);

    vehicleinfo::impl::TerminateVehicleInfoDaemonLogMessages();

    return (vidDumped && vidErrorDumped) ? 0 : -2;
}
