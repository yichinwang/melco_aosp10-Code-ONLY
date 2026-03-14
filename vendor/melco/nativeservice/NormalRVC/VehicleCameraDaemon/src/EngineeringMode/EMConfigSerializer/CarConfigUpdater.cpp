/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CarConfigUpdater.h"

#include <algorithm>

#include "EngineeringMode/EMConfigSerializer/Internal/Impl/ConfigCamera.h"
#include "EngineeringMode/EMConfigSerializer/Internal/Impl/ConfigDisplay.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using namespace std;

bool CarConfigUpdater::updateConfig(IConfigRootPtr configRoot, const ConfigData& configData)
{
    auto result = true;

    if (configRoot) {
        for (auto& camera : configRoot->cameras()) {
            auto cameraDataIter =
                find_if(configData.mCameras.begin(), configData.mCameras.end(),
                        [camera](const CameraData& cameraData) -> bool {
                            return camera && cameraData.mCameraParameters.mName == camera->name();
                        });

            if (cameraDataIter != configData.mCameras.end()) {
                result &= updateCamera(camera, *cameraDataIter);
            }
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CarConfigUpdater_updateConfig_configRoot_is_null);
    }

    return result;
}

bool CarConfigUpdater::updateCurrentConfig(IConfigRootPtr configRoot,
                                           const CurrentConfigData& configData)
{
    auto result = false;

    auto cameraIter = configRoot->cameras().begin();
    if (cameraIter != configRoot->cameras().end()) {
        auto camera = static_cast<ConfigCamera*>((*cameraIter).get());
        if (camera && camera->defaultCarLine() && camera->defaultCarLine()->display()) {
            camera->setName(configData.mCameraParams.mName);
            camera->setWidth(configData.mCameraParams.mWidth);
            camera->setHeight(configData.mCameraParams.mHeight);
            auto display = static_cast<ConfigDisplay*>(camera->defaultCarLine()->display().get());
            result = updateDisplay(display, configData.mDisplayControl);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CarConfigUpdater_updateCurrentConfig_cameras_not_found);
    }

    return result;
}

bool CarConfigUpdater::updateCamera(IConfigCameraPtr icamera, const CameraData& cameraData)
{
    auto result = true;

    if (icamera) {
        ConfigCamera* camera = static_cast<ConfigCamera*>(icamera.get());
        camera->setWidth(cameraData.mCameraParameters.mWidth);
        camera->setHeight(cameraData.mCameraParameters.mHeight);

        auto carLines = icamera->carLines();
        auto carLineIter =
            find_if(carLines.begin(), carLines.end(),
                    [cameraData](const IConfigCarLinePtr& carLine) -> bool {
                        return carLine && carLine->name() == cameraData.mCarLine.mName;
                    });

        if (carLineIter != carLines.end()) {
            result = updateCarLine(*carLineIter, cameraData.mCarLine);
        }

        auto defaultCarLine = camera->defaultCarLine();
        if (!defaultCarLine || !defaultCarLine->display() || !cameraData.mDefaultDisplayControl) {
            result = false;
            MLOGW(LogFuncId::NRVC,
                  LogId::CarConfigUpdater_updateCamera_if_one_or_few_params_is_null,
                  (defaultCarLine == nullptr), (cameraData.mDefaultDisplayControl == nullptr));
        }
        else {
            auto display = static_cast<ConfigDisplay*>(defaultCarLine->display().get());
            result &= updateDisplay(display, cameraData.mDefaultDisplayControl);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CarConfigUpdater_updateCamera_if_ConfigCamera_is_null);
    }

    return result;
}

bool CarConfigUpdater::updateCarLine(IConfigCarLinePtr carLine, const CarLineData& carLineData)
{
    auto result = false;
    if (carLine) {
        auto bodyTypes = carLine->bodyTypes();
        auto bodyTypeIter =
            find_if(bodyTypes.begin(), bodyTypes.end(),
                    [carLineData](const IConfigCarBodyTypePtr& bodyType) -> bool {
                        return bodyType && bodyType->name() == carLineData.mCarBodyType.mName;
                    });

        if (bodyTypeIter != bodyTypes.end()) {
            result = updateBodyType(*bodyTypeIter, carLineData.mCarBodyType);
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::CarConfigUpdater_updateCarLine_bodyType_is_not_found);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CarConfigUpdater_updateCarLine_if_carLine_is_null);
    }

    return result;
}

bool CarConfigUpdater::updateBodyType(IConfigCarBodyTypePtr bodyType,
                                      const CarBodyTypeData& bodyTypeData)
{
    auto result = true;

    if (bodyType) {
        if (bodyType->displays().size() == bodyTypeData.mDisplayControls.size()) {
            for (size_t index = 0; index < bodyType->displays().size(); index++) {
                auto display = static_cast<ConfigDisplay*>(bodyType->displays()[index].get());
                auto displayControl = bodyTypeData.mDisplayControls[index];

                if (!display || !displayControl || !updateDisplay(display, displayControl)) {
                    result = false;
                    break;
                }
                else {
                    MLOGW(
                        LogFuncId::NRVC,
                        LogId::CarConfigUpdater_updateBodyType_if_display_or_displayControl_is_null,
                        (display == nullptr), (displayControl == nullptr), index);
                }
            }
        }
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::CarConfigUpdater_updateBodyType_IConfigCarBodyTypePtr_is_null);
    }

    if (!result) {
        MLOGW(LogFuncId::NRVC, LogId::CarConfigUpdater_updateBodyType_return_false);
    }

    return result;
}

bool CarConfigUpdater::updateDisplay(ConfigDisplay* display,
                                     const std::shared_ptr<IDisplayControl> displayControl)
{
    auto result = false;

    if (display && displayControl) {
        int iValue{};
        float fValue{};

        displayControl->getAppear(iValue);
        display->setAppear(iValue);

        displayControl->getBrightness(iValue);
        display->setBrightness(iValue);

        displayControl->getContrast(iValue);
        display->setContrast(iValue);

        displayControl->getDown(iValue);
        display->setDown(iValue);

        displayControl->getHue(iValue);
        display->setHue(iValue);

        displayControl->getLeft(iValue);
        display->setLeft(iValue);

        displayControl->getRight(iValue);
        display->setRight(iValue);

        displayControl->getSaturation(fValue);
        display->setSaturation(fValue);

        displayControl->getScaling(iValue);
        display->setScaling(iValue);

        displayControl->getStartPositionX(iValue);
        display->setStartPosX(iValue);

        displayControl->getStartPositionY(iValue);
        display->setStartPosY(iValue);

        displayControl->getTop(iValue);
        display->setTop(iValue);

        result = true;
    }
    else {
        MLOGW(
            LogFuncId::NRVC,
            LogId::
                CarConfigUpdater_updateDisplay_fail_update_display_display_or_displayControl_is_null,
            (display == nullptr), (displayControl == nullptr));
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
