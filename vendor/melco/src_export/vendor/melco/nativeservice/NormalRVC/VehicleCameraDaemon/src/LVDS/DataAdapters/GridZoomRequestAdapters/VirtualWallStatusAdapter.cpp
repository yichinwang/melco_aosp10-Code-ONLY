/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VirtualWallStatusAdapter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

VirtualWallStatusAdapter::VirtualWallStatusAdapter(ISettingsUnit& settingsUnit)
    : mSettingsUnit{settingsUnit}
{
}

EVirtualWallRQSts VirtualWallStatusAdapter::getWallStatus() const
{
    EVirtualWallRQSts result{EVirtualWallRQSts::Default};

    auto readValue{
        mSettingsUnit.getSettingValue(ESettingType::VIRTUAL_WALL).get<EVehicleSettingStatus>()};
    if (readValue) {
        if (*readValue == EVehicleSettingStatus::OFF) {
            result = EVirtualWallRQSts::OFF;
        }
        else if (*readValue == EVehicleSettingStatus::ON) {
            result = EVirtualWallRQSts::ON;
        }
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
