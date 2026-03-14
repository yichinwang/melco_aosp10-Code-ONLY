/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EMNormalModeSetting.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

EMNormalModeSetting::EMNormalModeSetting(IEMConfigBuilder& builder,
                                         IEMConfigurationManager& manager)
    : mConfigBuilder{builder}
    , mConfigManager{manager}
{
}

void EMNormalModeSetting::applyNormalModeSettings()
{
    MLOGD(LogFuncId::NRVC,
          LogId::EMNormalModeSetting_applyNormalModeSettings_start_applyNormalModeSettings);
    do {
        auto currentConfig = mConfigBuilder.loadConfig(EMConfigType::EMCurrentConfig);
        if (!currentConfig) {
            MLOGW(LogFuncId::NRVC,
                  LogId::EMNormalModeSetting_applyNormalModeSettings_CameraConfigListIsNull);
            break;
        }

        auto cameraConfig = currentConfig->getItem(0).lock();
        if (!cameraConfig) {
            MLOGW(LogFuncId::NRVC,
                  LogId::EMNormalModeSetting_applyNormalModeSettings_CameraConfigIsNull);
            break;
        }

        if (!mConfigManager.onCameraInfoSelected(*cameraConfig)) {
            MLOGW(LogFuncId::NRVC,
                  LogId::EMNormalModeSetting_applyNormalModeSettings_failedToSelectCameraInfo);
            break;
        }

        auto displayConfigList = cameraConfig->getDisplayInfoList().lock();

        if (!displayConfigList) {
            MLOGW(LogFuncId::NRVC,
                  LogId::EMNormalModeSetting_applyNormalModeSettings_DisplayConfListIsNull);
            break;
        }

        auto displayConfig = displayConfigList->getItem(0).lock();

        if (!displayConfig) {
            MLOGW(LogFuncId::NRVC,
                  LogId::EMNormalModeSetting_applyNormalModeSettings_DisplayConfigIsNull);
            break;
        }

        auto control = mConfigManager.onDisplayConfigSelected(*displayConfig);
        if (!control.get()) {
            MLOGW(LogFuncId::NRVC,
                  LogId::EMNormalModeSetting_applyNormalModeSettings_failedToSelectDisplayConfig);
            break;
        }
    } while (false);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
