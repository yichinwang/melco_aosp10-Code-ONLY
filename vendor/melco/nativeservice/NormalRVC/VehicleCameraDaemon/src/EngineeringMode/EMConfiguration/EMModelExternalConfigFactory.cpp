/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EMModelExternalConfigFactory.h"

#include "EMCameraConfig.h"
#include "EMCameraConfigList.h"
#include "EMDisplayConfig.h"
#include "EMDisplayConfigList.h"
#include "EMDisplayControl.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

std::unique_ptr<ICameraConfigList> EMModelExternalConfigFactory ::createExternalCameraConfigList(
    const ConfigData& configData)
{
    std::unique_ptr<EMCameraConfigList> cameraConfigList;
    if (!configData.mCameras.empty()) {
        cameraConfigList = std::make_unique<EMCameraConfigList>();
    }
    for (auto&& camera : configData.mCameras) {
        if (auto cameraConfig = createExternalCameraConfig(camera)) {
            cameraConfigList->addItem(std::move(cameraConfig));
        }
        else {
            cameraConfigList.reset();
            MLOGW(
                LogFuncId::NRVC,
                LogId::
                    EMModelExternalConfigFactory_createExternalCameraConfigList_CameraConfigIsNull);
            break;
        }
    }
    return cameraConfigList;
}

std::unique_ptr<ICameraConfig> EMModelExternalConfigFactory ::createExternalCameraConfig(
    const CameraData& cameraData)
{
    std::unique_ptr<EMCameraConfig> cameraConfig;
    if (auto configList = createExternalDisplayConfigList(cameraData.mCarLine.mCarBodyType)) {
        cameraConfig = std::make_unique<EMCameraConfig>();
        cameraConfig->setName(cameraData.mCameraParameters.mName);
        cameraConfig->setCameraResolution(cameraData.mCameraParameters.mWidth,
                                          cameraData.mCameraParameters.mHeight);
        cameraConfig->setDisplayInfoList(std::move(configList));
    }
    else {
        MLOGW(
            LogFuncId::NRVC,
            LogId::EMModelExternalConfigFactory_createExternalCameraConfig_DisplayConfigListIsNull);
    }
    return cameraConfig;
}

std::unique_ptr<IDisplayInfoList> EMModelExternalConfigFactory::createExternalDisplayConfigList(
    const CarBodyTypeData& carBodyTypeData)
{
    std::unique_ptr<EMDisplayConfigList> displayConfigList;
    if (!carBodyTypeData.mDisplayControls.empty()) {
        displayConfigList = std::make_unique<EMDisplayConfigList>();
    }
    for (auto&& displayControl : carBodyTypeData.mDisplayControls) {
        if (auto config = createExternalDisplayConfig(displayControl)) {
            displayConfigList->addItem(std::move(config));
        }
        else {
            displayConfigList.reset();
            MLOGW(
                LogFuncId::NRVC,
                LogId::
                    EMModelExternalConfigFactory_createExternalDisplayConfigList_DisplayConfigIsNull);
            break;
        }
    }
    return displayConfigList;
}

std::unique_ptr<IDisplayConfig> EMModelExternalConfigFactory::createExternalDisplayConfig(
    std::shared_ptr<IDisplayControl> displayControl)
{
    std::unique_ptr<EMDisplayConfig> displayConfig;
    int width = 0;
    int height = 0;
    if (displayControl && displayControl->getWidth(width) && displayControl->getHeight(height)) {
        displayConfig = std::make_unique<EMDisplayConfig>();
        displayConfig->setDisplayResolution(width, height);
        displayConfig->setDisplayControl(displayControl);
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::EMModelExternalConfigFactory_createDisplayConfig_failedToGetDisplayResolution);
    }
    return displayConfig;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
