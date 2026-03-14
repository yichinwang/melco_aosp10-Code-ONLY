/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

ConfigProvider::ConfigProvider(vehicleconfig::IVehicleConfigReader& reader)
    : mLibVehicleConfigReader{reader}
{
}

auto ConfigProvider::getLongPressDetectionTime() -> std::chrono::milliseconds
{
    int32_t value = 0;
    mLibVehicleConfigReader.getInt("LONG_PRESS_DETECTION_TIME", value);

    return std::chrono::milliseconds(value);
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
