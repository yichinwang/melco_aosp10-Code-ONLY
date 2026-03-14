/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
// LCOV_EXCL_START
// This is excluded from a unit test coverage report because this class just output strings so that
// cannot be checked by unit-test.

#include "RawCyclicDataLoggerLogdogSerial.h"
#include <Formater.h>
#include <VehicleInfoDaemonLog.h>

#include <iomanip>
#include <limits>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

void RawCyclicDataLoggerLogdogSerial::logData(const std::vector<uint8_t>& data)
{
    MLOGD_SERIAL("1120: VID", "RawCyclicData:: Start dump");
    const decltype(data.size()) lineWidth{32};
    decltype(data.size()) lineNumber{1};
    for (decltype(data.size()) i = 0; (i * lineWidth) < data.size(); i++) {
        std::stringstream ss;
        ss << "[" << std::setw(3) << lineNumber << "][" << std::setw(4) << (i * lineWidth) << "]";

        auto blockStart{data.begin() + (i * lineWidth)};
        auto blockEnd{(blockStart + lineWidth) > data.end() ? data.end() : blockStart + lineWidth};

        std::string logLine{ss.str() + " " +
                            common::formatCollection<uint8_t>({blockStart, blockEnd}, true)};

        MLOGD_SERIAL("1120: VID", "RawCyclicData:: %s", logLine.c_str());
        if (lineNumber == std::numeric_limits<size_t>::max()) {
            MLOGD_SERIAL("1120: VID", "RawCyclicData:: can not process next lines.");
            break;
        }
        else {
            ++lineNumber;
        }
    }
    MLOGD_SERIAL("1120: VID", "RawCyclicData:: End dump");
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
