/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BaseDefaultConfigGenerator.h"

#include <algorithm>

#include "ConfigProvider/Config.h"
#include "EngineeringMode/EMConfigSerializer/XmlSerializerStrings.h"
#include "Log/VehicleCameraDaemonLog.h"

#include <com/mitsubishielectric/ahu/normalrvc/IEMDisplayControl.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const std::string Default = "default";
const std::string FullScreen = "fullscreen";
const std::string DownScaling = "downscaling";
const std::string UpScaling = "upscaling";
}  // namespace

BaseDefaultConfigGenerator::BaseDefaultConfigGenerator(IEMConfigProvider& configProvider,
                                                       NCDRect cameraClipping,
                                                       Resolution displayResolution,
                                                       Resolution imageResolution)
    : mAppear{0}
    , mScaling{0}
    , mCameraClipping{cameraClipping}
    , mDisplayResolution{displayResolution}
    , mRvcmImageResolution{imageResolution}
    , mDefaultConfig{DefaultCurrentCameraXmlConfig}
    , mCameraEMConfig{CameraEMConfigTemplate}
    , mIsGeneratedConfig{false}
    , mIsGeneratedCameraEMConfig{false}
{
    obtainCarInfo(configProvider);
}

bool BaseDefaultConfigGenerator::getDefaultConfig(std::string& defaultConfig)
{
    bool status{mDisplayResolution.height && mDisplayResolution.width &&
                mRvcmImageResolution.width && mRvcmImageResolution.height};

    if (status) {
        if (!mIsGeneratedConfig) {
            adjustSize();
            writeDefaultConfig();
            mIsGeneratedConfig = true;
        }
        defaultConfig = mDefaultConfig;
    }
    return true;
}

bool BaseDefaultConfigGenerator::getCameraEMConfig(std::string& cameraEMConfig)
{
    bool status{mDisplayResolution.height && mDisplayResolution.width &&
                mRvcmImageResolution.width && mRvcmImageResolution.height};

    if (status) {
        if (!mIsGeneratedCameraEMConfig) {
            adjustSize();
            writeCameraEMConfig();
            mIsGeneratedCameraEMConfig = true;
        }
        cameraEMConfig = mCameraEMConfig;
    }
    return true;
}

void BaseDefaultConfigGenerator::adjustSize()
{
    if (mRvcmImageResolution.width > mDisplayResolution.width ||
        mRvcmImageResolution.height > mDisplayResolution.height) {
        mAppear = IEMDisplayControl::APPEAR_DEFAULT;
        mScaling = IEMDisplayControl::SCALING_DOWNSCALING;
    }
    else if (mRvcmImageResolution.width < mDisplayResolution.width &&
             mRvcmImageResolution.height < mDisplayResolution.height) {
        mAppear = IEMDisplayControl::APPEAR_DEFAULT;
        mScaling = IEMDisplayControl::SCALING_UPSCALING;
    }
    else if (mDisplayResolution == mDisplayResolution) {
        mAppear = IEMDisplayControl::APPEAR_FULLSCREEN;
        mScaling = IEMDisplayControl::SCALING_UPSCALING;
    }
    else {
        mAppear = IEMDisplayControl::APPEAR_DEFAULT;
        mScaling = IEMDisplayControl::SCALING_DEFAULT;
    }
}

void BaseDefaultConfigGenerator::writeDefaultConfig()
{
    setDisplayAppear(mAppear);
    setDisplayScaling(mScaling);

    setPlaceHolder(DisplayWidthValuePlaceholder, std::to_string(mDisplayResolution.width));
    setPlaceHolder(DisplayHeightValuePlaceholder, std::to_string(mDisplayResolution.height));
    setPlaceHolder(CameraWidthValuePlaceholder, std::to_string(mRvcmImageResolution.width));
    setPlaceHolder(CameraHeightValuePlaceholder, std::to_string(mRvcmImageResolution.height));

    setPlaceHolder(DisplayTopPlaceholder, std::to_string(mCameraClipping.top));
    setPlaceHolder(DisplayDownPlaceholder, std::to_string(mCameraClipping.bottom));
    setPlaceHolder(DisplayLeftPlaceholder, std::to_string(mCameraClipping.left));
    setPlaceHolder(DisplayRightPlaceholder, std::to_string(mCameraClipping.right));
}

void BaseDefaultConfigGenerator::writeCameraEMConfig()
{
    setDisplayAppearCameraEM(mAppear);
    setDisplayScalingCameraEM(mScaling);

    setPlaceHolderCameraEM(DisplayWidthValuePlaceholder, std::to_string(mDisplayResolution.width));
    setPlaceHolderCameraEM(DisplayHeightValuePlaceholder,
                           std::to_string(mDisplayResolution.height));
    setPlaceHolderCameraEM(CameraWidthValuePlaceholder, std::to_string(mRvcmImageResolution.width));
    setPlaceHolderCameraEM(CameraHeightValuePlaceholder,
                           std::to_string(mRvcmImageResolution.height));

    setPlaceHolderCameraEM(CarLinePlaceholder, mCarLine);
    setPlaceHolderCameraEM(CarBodyTypePlaceholder, mCarBodyType);
    setPlaceHolderCameraEM(CarBodyTypeValuePlaceholder, mCarBodyTypeId);

    setPlaceHolderCameraEM(DisplayTopPlaceholder, std::to_string(mCameraClipping.top));
    setPlaceHolderCameraEM(DisplayDownPlaceholder, std::to_string(mCameraClipping.bottom));
    setPlaceHolderCameraEM(DisplayLeftPlaceholder, std::to_string(mCameraClipping.left));
    setPlaceHolderCameraEM(DisplayRightPlaceholder, std::to_string(mCameraClipping.right));
}

void BaseDefaultConfigGenerator::setPlaceHolder(const std::string& placeHolder,
                                                const std::string& value)
{
    auto index = mDefaultConfig.find(placeHolder);
    while (index != std::string::npos) {
        mDefaultConfig.replace(index, placeHolder.size(), value);
        if (std::numeric_limits<decltype(index)>::max() - value.length() < index) {
            MLOGW(LogFuncId::NRVC, LogId::BaseDefaultConfigGenerator_setPlaceHolder_indexOverflow);
        }
        else {
            index = mDefaultConfig.find(placeHolder, index + value.length());
        }
    }
}

void BaseDefaultConfigGenerator::setPlaceHolderCameraEM(const std::string& placeHolder,
                                                        const std::string& value)
{
    auto index = mCameraEMConfig.find(placeHolder);
    while (index != std::string::npos) {
        mCameraEMConfig.replace(index, placeHolder.size(), value);
        if (std::numeric_limits<decltype(index)>::max() - value.length() < index) {
            MLOGW(LogFuncId::NRVC,
                  LogId::BaseDefaultConfigGenerator_setPlaceHolderCameraEM_indexOverflow);
        }
        else {
            index = mCameraEMConfig.find(placeHolder, index + value.length());
        }
    }
}

void BaseDefaultConfigGenerator::setDisplayAppear(int value)
{
    std::string result{Default};

    if (value == IEMDisplayControl::APPEAR_FULLSCREEN) {
        result = FullScreen;
    }

    setPlaceHolder(DisplayAppearValuePlaceholder, result);
}

void BaseDefaultConfigGenerator::setDisplayScaling(int value)
{
    std::string result{Default};

    if (value == IEMDisplayControl::SCALING_DOWNSCALING) {
        result = DownScaling;
    }
    else if (value == IEMDisplayControl::SCALING_UPSCALING) {
        result = UpScaling;
    }

    setPlaceHolder(DisplayScalingValuePlaceholder, result);
}

void BaseDefaultConfigGenerator::setDisplayAppearCameraEM(int value)
{
    std::string result{Default};

    if (value == IEMDisplayControl::APPEAR_FULLSCREEN) {
        result = FullScreen;
    }

    setPlaceHolderCameraEM(DisplayAppearValuePlaceholder, result);
}

void BaseDefaultConfigGenerator::setDisplayScalingCameraEM(int value)
{
    std::string result{Default};

    if (value == IEMDisplayControl::SCALING_DOWNSCALING) {
        result = DownScaling;
    }
    else if (value == IEMDisplayControl::SCALING_UPSCALING) {
        result = UpScaling;
    }

    setPlaceHolderCameraEM(DisplayScalingValuePlaceholder, result);
}

void BaseDefaultConfigGenerator::obtainCarInfo(IEMConfigProvider& configProvider)
{
    do {
        if (!configProvider.getCarLine(mCarLine)) {
            MLOGW(LogFuncId::NRVC,
                  LogId::BaseDefaultConfigGenerator_obtainCarInfo_getCarLineFailed);

            break;
        }

        if (!configProvider.getCarType(mCarBodyType)) {
            MLOGW(LogFuncId::NRVC,
                  LogId::BaseDefaultConfigGenerator_obtainCarInfo_getCarBodyTypeFailed);

            break;
        }

        mCarLine = "P" + mCarLine;

        if (mCarLine.empty()) {
            MLOGW(LogFuncId::NRVC, LogId::BaseDefaultConfigGenerator_obtainCarInfo_carLineEmpty);

            break;
        }

        if (mCarBodyType.empty()) {
            MLOGW(LogFuncId::NRVC,
                  LogId::BaseDefaultConfigGenerator_obtainCarInfo_carBodyTypeEmpty);

            break;
        }

        auto vehicleShapesIter = std::find_if(
            VehicleShapes.begin(), VehicleShapes.end(),
            [& carBodyType = mCarBodyType](const std::pair<VehicleShapeID, std::string>& item) {
                return item.second == carBodyType;
            });

        if (vehicleShapesIter == VehicleShapes.end()) {
            MLOGW(LogFuncId::NRVC,
                  LogId::BaseDefaultConfigGenerator_obtainCarInfo_unableFindCarBodyTypeID,
                  mCarBodyType.c_str());

            break;
        }

        auto carBodyTypeId = std::to_string(static_cast<uint8_t>(vehicleShapesIter->first));
    } while (false);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
