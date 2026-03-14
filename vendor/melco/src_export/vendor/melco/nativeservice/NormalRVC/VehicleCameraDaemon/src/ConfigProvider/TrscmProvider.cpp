/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TrscmProvider.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const std::string PNET_PROXI_TRSCM{"PNET_PROXI_TRSCM"};
const uint8_t ENABLE_VALUE{1};
}  // namespace

TrscmProvider::TrscmProvider(const vehicleconfig::IVehicleConfigReader& configReader)
    : BaseConfigProvider(PNET_PROXI_TRSCM, configReader)
{
}

bool TrscmProvider::convertToEnum(uint8_t value) const { return value == ENABLE_VALUE; }

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
