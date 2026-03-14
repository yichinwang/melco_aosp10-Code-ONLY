/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EDeviceResetReason.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

std::string toString(EDeviceResetReason e)
{
    std::string result{"UNKNOWN"};

    switch (e) {
    case EDeviceResetReason::POWER_UP:
        result = "POWER_UP";
        break;
    case EDeviceResetReason::RESERVED:
        result = "RESERVED";
        break;
    case EDeviceResetReason::WATCHDOG:
        result = "WATCHDOG";
        break;
    case EDeviceResetReason::SOFTWARE:
        result = "SOFTWARE";
        break;
    case EDeviceResetReason::USER:
        result = "USER";
        break;
    case EDeviceResetReason::HARD_FAULT:
        result = "HARD_FAULT";
        break;
    };

    return result;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
