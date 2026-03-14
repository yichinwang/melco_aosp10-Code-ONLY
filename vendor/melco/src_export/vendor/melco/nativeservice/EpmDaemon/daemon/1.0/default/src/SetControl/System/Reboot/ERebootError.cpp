/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ERebootError.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

std::string toString(ERebootError error)
{
    std::string errorStr = "UNKNOWN_ERROR";

    switch (error) {
    case ERebootError::NOT_AVAILABLE:
        errorStr = "NOT_AVAILABLE";
        break;
    case ERebootError::COMMON_ERROR:
        errorStr = "COMMON_ERROR";
        break;
    default:
        // errorStr is already set to "UNKNOWN_ERROR"
        break;
    }

    return errorStr;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
