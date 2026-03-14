/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VcpuSettingHandlerDS.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

VcpuSettingHandlerDS::VcpuSettingHandlerDS(
    ESettingType settingsType,
    EVehicleSettingStatus defaultValue,
    uint8_t index,
    std::shared_ptr<ISettingChangeListener> vcpuRequesterForChange)
    : VcpuSettingHandler(settingsType, defaultValue, index)
    , mVcpuRequesterForChange{vcpuRequesterForChange}
{
}

bool VcpuSettingHandlerDS::setValue(const SettingsVariant& value)
{
    bool result = false;
    if (mVcpuRequesterForChange) {
        mVcpuRequesterForChange->onSettingChanged(mSettingsType, value);
        result = true;
    }
    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
