/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "StaticGridStatusProvider.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

EStaticGridRQSts StaticGridStatusProvider::getGridStatus() const
{
    EStaticGridRQSts result{mStatus};

    if (mCount != 0) {
        --mCount;
        if (mCount == 0) {
            mStatus = EStaticGridRQSts::Default;
        }
    }

    return result;
}

void StaticGridStatusProvider::onSettingChanged(ESettingType setting, const SettingsVariant& value)
{
    auto gridStatus = value.get<EVehicleSettingStatus>();

    if (gridStatus && setting == ESettingType::STATIC_GUIDELINE) {
        mStatus = (*gridStatus == EVehicleSettingStatus::ON) ? EStaticGridRQSts::ON
                                                             : EStaticGridRQSts::OFF;

        mCount = 2;
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
