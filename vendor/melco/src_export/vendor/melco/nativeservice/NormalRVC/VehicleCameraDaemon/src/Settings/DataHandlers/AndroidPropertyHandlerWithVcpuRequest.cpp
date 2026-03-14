/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AndroidPropertyHandlerWithVcpuRequest.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

AndroidPropertyHandlerWithVcpuRequest::AndroidPropertyHandlerWithVcpuRequest(
    ESettingType settingsType,
    IAndroidInit& propertyProvider,
    const std::string& propertyName,
    EVehicleSettingStatus defaultValue,
    std::shared_ptr<ISettingChangeListener> vcpuRequesterForChange)
    : AndroidPropertyHandler{settingsType, propertyProvider, propertyName, defaultValue}
    , mVcpuRequesterForChange{vcpuRequesterForChange}
{
    MLOGI(LogFuncId::NRVC, LogId::AndroidPropertyHandlerWithVcpuRequest_create);
}

void AndroidPropertyHandlerWithVcpuRequest::onPowerStateChanged(bool active)
{
    MLOGI(LogFuncId::NRVC, LogId::AndroidPropertyHandlerWithVcpuRequest_onPowerStateChanged_start,
          active, static_cast<int32_t>(mSettingsType),
          static_cast<int32_t>(*mResValue.get<EVehicleSettingStatus>()));
    if (active) {
        MLOGI(LogFuncId::NRVC,
              LogId::AndroidPropertyHandlerWithVcpuRequest_onPowerStateChanged_notify);
        Notifier::notifyListeners<&ISettingChangeListener::onSettingChanged>(mSettingsType,
                                                                             mResValue);
        if (mVcpuRequesterForChange) {
            MLOGI(LogFuncId::NRVC,
                  LogId::AndroidPropertyHandlerWithVcpuRequest_onPowerStateChanged_gridlineSender);
            mVcpuRequesterForChange->onSettingChanged(mSettingsType, mResValue);
        }
        else {
            MLOGI(
                LogFuncId::NRVC,
                LogId::
                    AndroidPropertyHandlerWithVcpuRequest_onPowerStateChanged_gridlineSender_nullptr);
        }
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
