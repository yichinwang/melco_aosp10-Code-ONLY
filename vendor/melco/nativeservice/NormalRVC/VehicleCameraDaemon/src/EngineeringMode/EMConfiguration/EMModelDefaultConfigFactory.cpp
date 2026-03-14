/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EMModelDefaultConfigFactory.h"

#include "EMCameraConfig.h"
#include "EMCameraConfigList.h"
#include "EMDisplayConfig.h"
#include "EMDisplayConfigList.h"
#include "EMDisplayControl.h"

#include "EngineeringMode/EMConfigSerializer/CurrentConfigData.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const Resolution RVCM_RESOLUTION{720, 507};
}  // namespace

EMModelDefaultConfigFactory::EMModelDefaultConfigFactory(IDisplayInfoProvider& displayInfoProvider)
    : mDisplayInfoProvider{displayInfoProvider}
{
}

std::unique_ptr<ICameraConfigList> EMModelDefaultConfigFactory::createDefaultCameraConfigList()
{
    std::unique_ptr<EMCameraConfigList> cameraConfigList;
    if (std::unique_ptr<ICameraConfig> config = createDefaultCameraConfig()) {
        cameraConfigList = std::make_unique<EMCameraConfigList>();
        cameraConfigList->addItem(std::move(config));
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::EMModelDefaultConfigFactory_createDefaultCameraConfigList_CameraConfigIsNull);
    }

    return cameraConfigList;
}

std::unique_ptr<ICameraConfig> EMModelDefaultConfigFactory::createDefaultCameraConfig()
{
    std::unique_ptr<EMCameraConfig> cameraConfig;
    if (std::unique_ptr<IDisplayInfoList> list = createDefaultDisplayConfigList()) {
        cameraConfig = std::make_unique<EMCameraConfig>(RVCM_RESOLUTION.height,
                                                        RVCM_RESOLUTION.width, "camera1");
        cameraConfig->setDisplayInfoList(std::move(list));
    }
    else {
        MLOGW(LogFuncId::NRVC,
              EMModelDefaultConfigFactory_createDefaultCameraConfig_DisplayConfigListIsNull);
    }

    return cameraConfig;
}

std::unique_ptr<IDisplayInfoList> EMModelDefaultConfigFactory::createDefaultDisplayConfigList()
{
    std::unique_ptr<EMDisplayConfigList> displayConfigList;
    if (std::unique_ptr<IDisplayConfig> displayConfig = createDefaultDisplayConfig()) {
        displayConfigList = std::make_unique<EMDisplayConfigList>();
        displayConfigList->addItem(std::move(displayConfig));
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::EMModelDefaultConfigFactory_createDefaultDisplayConfigList_DConfIsNull);
    }

    return displayConfigList;
}

std::unique_ptr<IDisplayConfig> EMModelDefaultConfigFactory::createDefaultDisplayConfig()
{
    std::unique_ptr<EMDisplayConfig> displayConfig;
    auto displayControl = createDefaultDisplayControl();
    int width = 0;
    int height = 0;
    if (displayControl && displayControl->getWidth(width) && displayControl->getHeight(height)) {
        displayConfig = std::make_unique<EMDisplayConfig>();
        displayConfig->setDisplayResolution(width, height);
        displayConfig->setDisplayControl(displayControl);
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::EMModelDefaultConfigFactory_createDefaultDisplayConfig_InvalidDisplayControl);
    }

    return displayConfig;
}

std::shared_ptr<IDisplayControl> EMModelDefaultConfigFactory::createDefaultDisplayControl()
{
    std::shared_ptr<EMDisplayControl> displayControl;

    Resolution resolution;
    if (mDisplayInfoProvider.getDisplayResolution(resolution)) {
        displayControl = std::make_shared<EMDisplayControl>(resolution.width, resolution.height);
    }
    else {
        MLOGW(LogFuncId::NRVC,
              EMModelDefaultConfigFactory_createDefaultDisplayControl_UnableToGetDpRes);
    }

    return displayControl;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
