/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Counter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

Counter::Counter()
    : mCounter{0}
{
}

auto Counter::getCount() const -> int { return mCounter; }

auto Counter::resetCount() -> void { mCounter = 0; }

auto Counter::operator++() -> ICounter&
{
    ++mCounter;
    return *this;
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
