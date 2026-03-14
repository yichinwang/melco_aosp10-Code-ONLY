/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SavedDeviceInfo.h"
#include <cstring>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

SavedDeviceInfo::SavedDeviceInfo(uint32_t connId)
{
    constexpr auto ZERO_VALUE_INIT = 0;
    memset(this, ZERO_VALUE_INIT, sizeof(SavedDeviceInfo));
    connectorId = connId;
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
