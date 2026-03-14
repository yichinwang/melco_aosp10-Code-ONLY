/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DynamicGridStatusAdapter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

DynamicGridStatusAdapter::DynamicGridStatusAdapter(ISettingsUnit& settingsUnit)
    : mSettingsUnit{settingsUnit}
{
}

EDynamicGridRQSts DynamicGridStatusAdapter::getGridStatus() const
{
    EDynamicGridRQSts result{EDynamicGridRQSts::Default};

    auto readValue =
        mSettingsUnit.getSettingValue(ESettingType::DYNAMIC_GUIDELINE).get<EVehicleSettingStatus>();

    if (readValue) {
        if (*readValue == EVehicleSettingStatus::OFF) {
            result = EDynamicGridRQSts::OFF;
        }
        else if (*readValue == EVehicleSettingStatus::ON) {
            result = EDynamicGridRQSts::ON;
        }
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
