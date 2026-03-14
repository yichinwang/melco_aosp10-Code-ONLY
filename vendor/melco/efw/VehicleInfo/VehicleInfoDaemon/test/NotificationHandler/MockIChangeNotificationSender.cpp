/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <CyclicNotification.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace common {

bool operator==(const CyclicNotification left, const CyclicNotification right)
{
    return (left.mName == right.mName && left.mData == right.mData);
}

}  // namespace common
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
