/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ELogFileState.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

std::string toString(ELogFileState e)
{
    std::string result{"UNKNOWN"};

    switch (e) {
    case ELogFileState::UNAVAILABLE:
        result = "UNAVAILABLE";
        break;
    case ELogFileState::READY:
        result = "READY";
        break;
    case ELogFileState::OVERFLOW:
        result = "OVERFLOW";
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
