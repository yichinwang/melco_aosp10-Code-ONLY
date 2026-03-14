/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigValidityState.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

ConfigValidityState::ConfigValidityState()
    : mIsValid{true}
{
}

auto ConfigValidityState::isValid() const -> bool { return mIsValid; }

auto ConfigValidityState::markInvalid() -> void { mIsValid = false; }

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
