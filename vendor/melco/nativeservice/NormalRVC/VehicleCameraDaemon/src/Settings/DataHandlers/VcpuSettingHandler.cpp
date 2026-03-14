/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VcpuSettingHandler.h"

#include "CpuComInteraction/EVehicleSettingStatus.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

VcpuSettingHandler::VcpuSettingHandler(ESettingType settingsType,
                                       EVehicleSettingStatus defaultValue,
                                       uint8_t index)
    : BaseSettingHandler{settingsType}
    , mIndex{index}
{
    mResValue.set<EVehicleSettingStatus>(std::move(defaultValue));
}

void VcpuSettingHandler::onData(const std::vector<uint8_t>& payload)
{
    if (payload.size() > mIndex) {
        EVehicleSettingStatus readStatus{static_cast<EVehicleSettingStatus>(payload[mIndex])};

        if (readStatus != EVehicleSettingStatus::UNDEFINED) {
            auto currentSettingsValue{mResValue.get<EVehicleSettingStatus>()};
            if (currentSettingsValue && readStatus != *currentSettingsValue) {
                mResValue.set<EVehicleSettingStatus>(std::move(readStatus));
                Notifier::notifyListeners<&ISettingChangeListener::onSettingChanged>(mSettingsType,
                                                                                     mResValue);
            }
        }
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
