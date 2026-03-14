/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EMModelCurrentConfigFactory.h"

#include "EMCameraConfig.h"
#include "EMCameraConfigList.h"
#include "EMDisplayConfig.h"
#include "EMDisplayConfigList.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

std::unique_ptr<ICameraConfigList> EMModelCurrentConfigFactory::createCurrentCameraConfigList(
    const CurrentConfigData& currentConfigData)
{
    std::unique_ptr<EMCameraConfigList> cameraConfigList;
    if (auto cameraConfig = createCurrentCameraConfig(currentConfigData)) {
        cameraConfigList = std::make_unique<EMCameraConfigList>();
        cameraConfigList->addItem(std::move(cameraConfig));
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::EMModelCurrentConfigFactory_createCurrentCameraConfigList_CameraConfigIsNull);
    }
    return cameraConfigList;
}

std::unique_ptr<ICameraConfig> EMModelCurrentConfigFactory::createCurrentCameraConfig(
    const CurrentConfigData& currentConfigData)
{
    std::unique_ptr<EMCameraConfig> cameraConfig;
    if (auto configList = createCurrentDisplayConfigList(currentConfigData)) {
        cameraConfig = std::make_unique<EMCameraConfig>();
        cameraConfig->setName(currentConfigData.mCameraParams.mName);
        cameraConfig->setCameraResolution(currentConfigData.mCameraParams.mWidth,
                                          currentConfigData.mCameraParams.mHeight);
        cameraConfig->setDisplayInfoList(std::move(configList));
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::EMModelCurrentConfigFactory_createCurrentCameraConfig_DisplayConfigListIsNull);
    }

    return cameraConfig;
}

std::unique_ptr<IDisplayInfoList> EMModelCurrentConfigFactory::createCurrentDisplayConfigList(
    const CurrentConfigData& currentConfigData)
{
    std::unique_ptr<EMDisplayConfigList> displayConfigList;
    if (auto config = createCurrentDisplayConfig(currentConfigData.mDisplayControl)) {
        displayConfigList = std::make_unique<EMDisplayConfigList>();
        displayConfigList->addItem(std::move(config));
    }
    else {
        MLOGW(
            LogFuncId::NRVC,
            LogId::EMModelCurrentConfigFactory_createCurrentDisplayConfigList_DisplayConfigIsNull);
    }
    return displayConfigList;
}

std::unique_ptr<IDisplayConfig> EMModelCurrentConfigFactory::createCurrentDisplayConfig(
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
              LogId::EMModelCurrentConfigFactory_createCurrentDisplayConfig_InvalidDisplayControl);
    }

    return displayConfig;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
