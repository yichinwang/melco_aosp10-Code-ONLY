/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DynamicGridStatusProvider.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

EDynamicGridRQSts DynamicGridStatusProvider::getGridStatus() const
{
    EDynamicGridRQSts result{mStatus};

    if (mCount != 0) {
        --mCount;
        if (mCount == 0) {
            mStatus = EDynamicGridRQSts::Default;
        }
    }

    return result;
}

void DynamicGridStatusProvider::onSettingChanged(ESettingType setting, const SettingsVariant& value)
{
    auto gridStatus = value.get<EVehicleSettingStatus>();

    if (gridStatus && setting == ESettingType::DYNAMIC_GUIDELINE) {
        mStatus = (*gridStatus == EVehicleSettingStatus::ON) ? EDynamicGridRQSts::ON
                                                             : EDynamicGridRQSts::OFF;

        mCount = 2;
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
