/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VcpuSettingRequest.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

VcpuSettingRequest::VcpuSettingRequest(
    ESettingType settingsType,
    uint8_t index,
    EVehicleSettingStatus defaultValue,
    std::shared_ptr<ISettingChangeListener> vcpuRequesterForChange)
    : VcpuSettingHandler(settingsType, defaultValue, index)
    , mVcpuRequesterForChange{vcpuRequesterForChange}
{
    mResValue.set<EVehicleSettingStatus>(std::move(defaultValue));
}

bool VcpuSettingRequest::setValue(const SettingsVariant& value)
{
    bool result = false;

    if (BaseSettingHandler::setValue(value)) {
        if (mVcpuRequesterForChange) {
            mVcpuRequesterForChange->onSettingChanged(mSettingsType, value);

            result = true;
        }
    }
    return result;
}

void VcpuSettingRequest::onPowerStateChanged(bool active)
{
    if (active) {
        if (mVcpuRequesterForChange) {
            mVcpuRequesterForChange->onSettingChanged(mSettingsType, mResValue);
        }
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
