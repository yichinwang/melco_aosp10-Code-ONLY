/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Error.h"
#include "IVehicleConfigReader.h"
#include "Log.h"

#include "libMelcoCommon.h"
#include "libVehicleConfig.h"

#include <unistd.h>

using namespace com::mitsubishielectric::ahu;

namespace {
const char* const kTestKey = "HU_MANUFACTURE";
}

int main()
{
    common::InitializeCommonLogMessages();
    vehicleconfig::InitializeLibVehicleConfigLogMessages();

    common::MLOGD_SERIAL("VehicleConfigEarlyClient", "started");

    auto reader = vehicleconfig::IVehicleConfigReader::create();
    std::string value;
    int result = reader->getString(kTestKey, value);
    if (result == common::Error::ERR_SUCCESS) {
        common::MLOGD_SERIAL("VehicleConfigEarlyClient",
                             "getString() succeeded: key = %s, result = %d, value = %s", kTestKey,
                             result, value.c_str());
    }
    else {
        common::MLOGE_SERIAL("VehicleConfigEarlyClient",
                             "getString() failed: key = %s, result = %d", kTestKey, result);
    }

    common::MLOGD_SERIAL("VehicleConfigEarlyClient", "hanging forever...");
    while (true) {
        pause();
    }

    vehicleconfig::TerminateLibVehicleConfigLogMessages();
    common::TerminateCommonLogMessages();
    return 0;
}
