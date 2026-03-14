/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CarConfigBuilder.h"

#include <algorithm>

#include "EngineeringMode/EMConfiguration/EMDisplayControl.h"
#include "Log/VehicleCameraDaemonLog.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using namespace std;

CarConfigBuilder::CarConfigBuilder(IEMConfigProvider& configProvider)
{
    getCarData(configProvider);
}

bool CarConfigBuilder::buildConfigData(IConfigRootPtr configRoot, ConfigData& cfgData)
{
    for (auto& camera : configRoot->cameras()) {
        IConfigCarLinePtrVector carLines = camera->carLines();
        auto carLine = find_if(carLines.begin(), carLines.end(),
                               [this](const IConfigCarLinePtr& carLineCfg) -> bool {
                                   return carLineCfg->name() == mCarLine;
                               });

        CameraData cameraData;
        if (carLine != carLines.end()) {
            buildCameraData(camera, cameraData);
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::CarConfigBuilder_buildConfigData_carLine_is_not_found);
        }

        if (camera->defaultCarLine() && camera->defaultCarLine()->display()) {
            std::shared_ptr<IDisplayControl> displayControl = nullptr;
            if (buildDisplayControl(camera->defaultCarLine()->display(), displayControl)) {
                cameraData.mDefaultDisplayControl = displayControl;
            }
        }

        cameraData.mCameraParameters =
            CameraParameters(camera->height(), camera->width(), camera->name());

        cfgData.mCameras.push_back(cameraData);
        MLOGI(LogFuncId::NRVC, LogId::CarConfigBuilder_buildConfigData_cameraData_is,
              camera->height(), camera->width(), camera->name().c_str());
    }

    return true;
}

bool CarConfigBuilder::buildCurrentConfigData(IConfigRootPtr configRoot,
                                              CurrentConfigData& configData)
{
    auto result = false;

    if (configRoot) {
        auto cameraIter = configRoot->cameras().begin();
        if (cameraIter != configRoot->cameras().end()) {
            auto camera = *cameraIter;
            if (camera) {
                auto defaultCarLine = camera->defaultCarLine();
                if (defaultCarLine) {
                    auto display = defaultCarLine->display();
                    if (display) {
                        configData.mCameraParams.mHeight = camera->height();
                        configData.mCameraParams.mWidth = camera->width();
                        configData.mCameraParams.mName = camera->name();

                        MLOGI(LogFuncId::NRVC,
                              LogId::CarConfigBuilder_buildCurrentConfigData_camera_params,
                              camera->height(), camera->width(), camera->name().c_str());

                        result = buildDisplayControl(display, configData.mDisplayControl);
                    }
                    else {
                        MLOGW(
                            LogFuncId::NRVC,
                            LogId::CarConfigBuilder_buildCurrentConfigData_config_display_is_null);
                    }
                }
                else {
                    MLOGW(LogFuncId::NRVC,
                          LogId::CarConfigBuilder_buildCurrentConfigData_default_carline_is_null);
                }
            }
            else {
                MLOGW(LogFuncId::NRVC,
                      LogId::CarConfigBuilder_buildCurrentConfigData_camera_is_null);
            }
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CarConfigBuilder_buildCurrentConfigData_configRoot_is_null);
    }

    return result;
}

bool CarConfigBuilder::isValid() const { return !mCarLine.empty() && !mCarBodyType.empty(); }

const std::string& CarConfigBuilder::getCarLine() const { return mCarLine; }

const std::string& CarConfigBuilder::getCarBodyType() const { return mCarBodyType; }

void CarConfigBuilder::buildCameraData(IConfigCameraPtr configCamera, CameraData& cameraData)
{
    for (auto& carLine : configCamera->carLines()) {
        auto bodyTypes = carLine->bodyTypes();
        auto carBodyType = find_if(bodyTypes.begin(), bodyTypes.end(),
                                   [this](const IConfigCarBodyTypePtr& carBodyType) -> bool {
                                       return carBodyType->name() == mCarBodyType;
                                   });

        if (carBodyType != bodyTypes.end()) {
            CarLineData carLineData;
            if (buildCarLineData(carLine, carLineData)) {
                cameraData.mCarLine = carLineData;
            }
            else {
                MLOGW(LogFuncId::NRVC,
                      LogId::CarConfigBuilder_buildCameraData_false_buildCarLineData,
                      carLine->name().c_str());
            }
        }
        else {
            MLOGW(LogFuncId::NRVC,
                  LogId::CarConfigBuilder_buildCameraData_carBodyType_is_not_found);
        }
    }
}

bool CarConfigBuilder::buildDisplayControl(IConfigDisplayPtr display,
                                           std::shared_ptr<IDisplayControl>& displayControl)
{
    auto result = false;

    if (display) {
        displayControl = make_shared<EMDisplayControl>(static_cast<int>(display->width()),
                                                       static_cast<int>(display->height()));
        displayControl->setAppear(display->appear());
        displayControl->setBrightness(display->brightness());
        displayControl->setContrast(display->contrast());
        displayControl->setDown(display->down());
        displayControl->setHue(display->hue());
        displayControl->setLeft(display->left());
        displayControl->setRight(display->right());
        displayControl->setSaturation(display->saturation());
        displayControl->setScaling(display->scaling());
        displayControl->setStartPositionX(display->startPosX());
        displayControl->setStartPositionY(display->startPosY());
        displayControl->setTop(display->top());

        result = true;
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CarConfigBuilder_buildDisplayControl_display_is_null);
    }

    return result;
}

bool CarConfigBuilder::buildCarLineData(IConfigCarLinePtr configCarLine, CarLineData& carLineData)
{
    auto result = false;

    if (configCarLine) {
        carLineData.mName = configCarLine->name();
        for (auto& carBodyType : configCarLine->bodyTypes()) {
            if (carBodyType->name() == mCarBodyType) {
                CarBodyTypeData carBodyTypeData;
                if (buildCarBodyTypeData(carBodyType, carBodyTypeData)) {
                    carLineData.mCarBodyType = carBodyTypeData;
                    break;
                }
            }
        }

        result = true;
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CarConfigBuilder_buildCarLineData_configCarLine_is_null);
    }

    return result;
}

bool CarConfigBuilder::buildCarBodyTypeData(IConfigCarBodyTypePtr configCarBodyType,
                                            CarBodyTypeData& carBodyTypeData)
{
    auto result = false;

    if (configCarBodyType) {
        carBodyTypeData.mValue = configCarBodyType->value();
        carBodyTypeData.mName = configCarBodyType->name();

        for (auto& display : configCarBodyType->displays()) {
            std::shared_ptr<IDisplayControl> displayControl;
            if (buildDisplayControl(display, displayControl)) {
                carBodyTypeData.mDisplayControls.push_back(displayControl);
            }
        }

        result = true;
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::CarConfigBuilder_buildCarBodyTypeData_configCarBodyType_is_null);
    }

    return result;
}

void CarConfigBuilder::getCarData(IEMConfigProvider& configProvider)
{
    if (configProvider.getCarLine(mCarLine)) {
        mCarLine = "P" + mCarLine;
        if (!configProvider.getCarType(mCarBodyType)) {
            MLOGW(LogFuncId::NRVC, LogId::CarConfigBuilder_getCarData_getCarBodyTypeFailed);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CarConfigBuilder_getCarData_getCarLineFailed);
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
