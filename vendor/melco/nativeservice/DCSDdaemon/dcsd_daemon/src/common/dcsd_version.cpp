/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "dcsd_version.h"
#include "debug_logger.h"

#include <stdexcept>
#include <string>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

using namespace log;

DcsdVersion::DcsdVersion(uint8_t* data)
{
    if (data == nullptr) {
        throw std::invalid_argument{"Invalid input data"};
    }
    else if (data[MSG_VD_ERROR_STATUS] != STATUS_NO_ERROR) {
        MLOGE(id, DcsdVersionIncorrectMsg, std::to_string(data[MSG_VD_ERROR_STATUS]).c_str());
    }
    dcsdType_ = static_cast<DcsdType>(data[MSG_VD_DCSD_TYPE]);
    versionMajor_ = data[MSG_VD_VERSION_MAJOR];
    versionMinor_ = data[MSG_VD_VERSION_MINOR];
    versionPatch_ = data[MSG_VD_VERSION_PATCH];
    touchPoints_ = data[MSG_VD_TOUCH_POINTS];
}

DcsdType DcsdVersion::getDcsdType() const noexcept { return dcsdType_; }

uint8_t DcsdVersion::getVersionMajor() const noexcept { return versionMajor_; }

uint8_t DcsdVersion::getVersionMinor() const noexcept { return versionMinor_; }

uint8_t DcsdVersion::getVersionPatch() const noexcept { return versionPatch_; }

uint8_t DcsdVersion::getTouchPoints() const noexcept { return touchPoints_; }

bool DcsdVersion::isPortraitType() const noexcept
{
    bool result;

    switch (dcsdType_) {
    case DCSD_8_4P_MT:
    case DCSD_12_0P_MT:
    case DCSD_10_1P_MT:
    case DCSD_12P_MT:
    case DCSD_10_0P_MT: {
        result = true;
    } break;
    default:
        result = false;
    }

    return result;
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
