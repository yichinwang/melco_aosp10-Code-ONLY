/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleSettingStatusHandler.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

VehicleSettingStatusHandler::VehicleSettingStatusHandler(uint8_t index)
    : mItemIndex{index}
{
}

void VehicleSettingStatusHandler::onData(const std::vector<uint8_t>& payload)
{
    EVehicleSettingStatus settingStatus = EVehicleSettingStatus::UNDEFINED;
    if (payload.size() > mItemIndex) {
        EVehicleSettingStatus readStatus = static_cast<EVehicleSettingStatus>(payload[mItemIndex]);

        switch (readStatus) {
        case EVehicleSettingStatus::OFF:
        case EVehicleSettingStatus::ON:
            settingStatus = readStatus;
            break;
        default:
            settingStatus = EVehicleSettingStatus::UNDEFINED;
            break;
        }

        MLOGD(LogFuncId::NRVC, LogId::VehicleSettingStatusHandler_onData_settingIndex_settingStatus,
              mItemIndex, static_cast<uint8_t>(settingStatus));
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::VehicleSettingStatusHandler_onData_payload_too_small,
              payload.size(), mItemIndex);
    }

    notifyListeners<&ISettingStatusSetter::setSettingStatus>(settingStatus);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
