/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LVDS/DataAdapters/VehicleUpdate1Adapters/VcTransEquippedAdapter.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

VcTransEquippedAdapter::VcTransEquippedAdapter(ITransmissionTypeChecker& transmissonTypeChecker)
    : mTransEquipped{readTransEquipped(transmissonTypeChecker)}
{
}

ETransmissionEquipped VcTransEquippedAdapter::getTransmissionEquipped() { return mTransEquipped; }

ETransmissionEquipped VcTransEquippedAdapter::readTransEquipped(
    ITransmissionTypeChecker& transmissonTypeChecker)
{
    ETransmissionEquipped result{ETransmissionEquipped::AUTOMATIC};

    if (transmissonTypeChecker.isManualTransmission()) {
        result = ETransmissionEquipped::MANUAL;
    }

    MLOGD(LogFuncId::NRVC, LogId::VcTransEquippedAdapter_readTransEquipped_resultValue,
          static_cast<uint8_t>(result));

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
