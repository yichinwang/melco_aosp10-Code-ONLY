/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "StaticGridStatusAdapter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

StaticGridStatusAdapter::StaticGridStatusAdapter(ISettingsUnit& settingsUnit)
    : mSettingsUnit{settingsUnit}
{
}

EStaticGridRQSts StaticGridStatusAdapter::getGridStatus() const
{
    EStaticGridRQSts result{EStaticGridRQSts::Default};

    auto readValue =
        mSettingsUnit.getSettingValue(ESettingType::STATIC_GUIDELINE).get<EVehicleSettingStatus>();

    if (readValue) {
        if (*readValue == EVehicleSettingStatus::OFF) {
            result = EStaticGridRQSts::OFF;
        }
        else if (*readValue == EVehicleSettingStatus::ON) {
            result = EStaticGridRQSts::ON;
        }
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
