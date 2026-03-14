/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Keys.h"

#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {

const std::vector<EKey> OnlyMonitorKeys{
    POWER, MUTE, VOLUME, STEERING_WHEEL_VOLUME_UP, STEERING_WHEEL_VOLUME_DOWN, STEERING_WHEEL_MUTE,
    UP,    DOWN,
};

bool isKeyMonitoredOnly(EKey key)
{
    auto it = std::find(OnlyMonitorKeys.begin(), OnlyMonitorKeys.end(), key);
    return !(it == OnlyMonitorKeys.end());
};

}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
