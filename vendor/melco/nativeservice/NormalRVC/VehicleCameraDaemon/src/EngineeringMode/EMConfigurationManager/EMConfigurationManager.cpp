/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EMConfigurationManager.h"
#include "EMSettings.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

EMConfigurationManager::EMConfigurationManager(IDisplayControlHolder& displayControlHolder,
                                               IDisplayInfoProvider& displayInfoProvider,
                                               std::weak_ptr<ICameraResolution> cameraResolution,
                                               ::android::sp<IEMDisplayControl> displayControl,
                                               IQualitySettings& qualitySettings)
    : mIDisplayControlHolder{displayControlHolder}
    , mIDisplayInfoProvider{displayInfoProvider}
    , mICameraResolution{cameraResolution}
    , mpDisplayControl{displayControl}
    , mIQualitySettings{qualitySettings}
{
}

bool EMConfigurationManager::onCameraInfoSelected(ICameraInfo& cameraInfo)
{
    MLOGV(LogFuncId::NRVC, LogId::EMConfigurationManager_onCameraInfoSelected);
    bool res{false};

    int width = cameraInfo.getCameraResolutionWidth();
    int height = cameraInfo.getCameraResolutionHeight();

    auto cameraResolution = mICameraResolution.lock();
    if (cameraResolution) {
        if (!cameraResolution->isSupportedResolution(width, height)) {
            MLOGW(LogFuncId::NRVC,
                  LogId::EMConfigurationManager_onCameraInfoSelected_resolution_not_supported,
                  width, height);
        }
    }
    // Even if camera resolution is not matched, CameraParameters should be applied.
    // This change was introduced in scope of CACDF-170065
    mCameraParameters = CameraParameters(height, width, cameraInfo.getName());
    MLOGW(LogFuncId::NRVC, LogId::EMConfigurationManager_onCameraInfoSelected_selected_camera,
          width, height, cameraInfo.getName().c_str());
    res = true;

    return res;
}

::android::sp<IEMDisplayControl> EMConfigurationManager::onDisplayConfigSelected(
    IDisplayConfig& config)
{
    MLOGD(LogFuncId::NRVC, LogId::EMConfigurationManager_onDisplayConfigSelected);
    ::android::sp<IEMDisplayControl> resDisplayControl{nullptr};

    Resolution resolution;

    if (mIDisplayInfoProvider.getDisplayResolution(resolution)) {
        int configWidth = config.getDisplayResolutionWidth();
        int configHeight = config.getDisplayResolutionHeight();

        if (configWidth == resolution.width && configHeight == resolution.height) {
            auto control = config.getDisplayControl().lock();

            if (control && mIDisplayControlHolder.setDisplayControl(control)) {
                resDisplayControl = mpDisplayControl;
            }
            else {
                MLOGW(
                    LogFuncId::NRVC,
                    LogId::EMConfigurationManager_onDisplayConfigSelected_setDisplayControl_failed);
            }
        }
        else {
            MLOGW(LogFuncId::NRVC,
                  LogId::EMConfigurationManager_onDisplayConfigSelected_resolution_not_supported,
                  static_cast<int32_t>(resolution.width), static_cast<int32_t>(resolution.height),
                  static_cast<int32_t>(configWidth), static_cast<int32_t>(configHeight));
        }
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::EMConfigurationManager_onDisplayConfigSelected_failed_to_get_displayInfo);
    }

    return resDisplayControl;
}

std::unique_ptr<const IEMSettings> EMConfigurationManager::getCurrentConfig()
{
    return std::make_unique<const EMSettings>(mCameraParameters,
                                              mIDisplayControlHolder.cloneDisplayControl());
}

bool EMConfigurationManager::restoreSettings()
{
    bool res{true};

    if (!mIQualitySettings.setContrast(mBackupSettings.contrast)) {
        res = false;
        MLOGW(LogFuncId::NRVC, LogId::EMConfigurationManager_restoreSettings_Failed_to_setContrast);
    }

    if (!mIQualitySettings.setHue(mBackupSettings.hue)) {
        res = false;
        MLOGW(LogFuncId::NRVC, LogId::EMConfigurationManager_restoreSettings_Failed_to_setHue);
    }

    if (!mIQualitySettings.setSaturation(mBackupSettings.saturation)) {
        res = false;
        MLOGW(LogFuncId::NRVC,
              LogId::EMConfigurationManager_restoreSettings_Failed_to_setSaturation);
    }

    return res;
}

bool EMConfigurationManager::collectSettings()
{
    bool res{true};

    if (!mIQualitySettings.getDisplayQualitySettings(mBackupSettings.contrast, mBackupSettings.hue,
                                                     mBackupSettings.saturation)) {
        res = false;
        MLOGW(LogFuncId::NRVC,
              LogId::EMConfigurationManager_collectSettings_Failed_to_getContrast_Hue_Saturation);
    }

    return res;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
