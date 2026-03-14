/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RvcZoomPresentProvider.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const std::string PROXI_RVC_ZOOM_PRESENT{"PNET_PROXI_RVC_ZOOM_PRESENT"};
const uint8_t PRESENT_VALUE{1};
}  // namespace

RvcZoomPresentProvider::RvcZoomPresentProvider(const vehicleconfig::IVehicleConfigReader& reader)
    : BaseConfigProvider(PROXI_RVC_ZOOM_PRESENT, reader)
{
}

bool RvcZoomPresentProvider::convertToEnum(uint8_t byte) const { return byte == PRESENT_VALUE; }

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com