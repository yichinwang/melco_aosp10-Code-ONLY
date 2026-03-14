/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EngineeringMode/EMConfigSerializer/CarConfigUpdater.h"
#include "EngineeringMode/DisplayControl/MockIDisplayControl.h"
#include "EngineeringMode/EMConfigSerializer/Internal/MockIConfigCamera.h"
#include "EngineeringMode/EMConfigSerializer/Internal/MockIConfigCarBodyType.h"
#include "EngineeringMode/EMConfigSerializer/Internal/MockIConfigCarLine.h"
#include "EngineeringMode/EMConfigSerializer/Internal/MockIConfigDefaultCarLine.h"
#include "EngineeringMode/EMConfigSerializer/Internal/MockIConfigDisplay.h"
#include "EngineeringMode/EMConfigSerializer/Internal/MockIConfigRoot.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using testing::_;
using testing::Return;
using testing::ReturnRef;

class CarConfigUpdaterTest : public ::testing::Test {
protected:
    CarConfigUpdater mCarConfigUpdater;
};

TEST_F(CarConfigUpdaterTest, updateConfig_fail)
{
    IConfigRootPtr configRoot = std::make_shared<MockIConfigRoot>();
    IConfigCameraPtr configCamera = std::make_shared<MockIConfigCamera>();
    IConfigCameraPtrVector configCameraVector;
    configCameraVector.emplace_back(configCamera);
    ConfigData configData;
    CameraData cameraData;
    std::string cameraName("testNameCamera1");
    cameraData.mCameraParameters.mName = cameraName;
    configData.mCameras.emplace_back(cameraData);

    EXPECT_CALL(*static_cast<MockIConfigRoot*>(configRoot.get()), cameras())
        .WillRepeatedly(ReturnRef(configCameraVector));
    EXPECT_CALL(*static_cast<MockIConfigCamera*>(configCamera.get()), name())
        .WillRepeatedly(ReturnRef(cameraName));
    EXPECT_CALL(*static_cast<MockIConfigCamera*>(configCamera.get()), carLines());
    EXPECT_CALL(*static_cast<MockIConfigCamera*>(configCamera.get()), defaultCarLine());

    EXPECT_FALSE(mCarConfigUpdater.updateConfig(configRoot, configData));
}

TEST_F(CarConfigUpdaterTest, updateConfig_updateCamera_updateCarLine_updateBodyType)
{
    std::string cameraName("testNameCamera");
    std::string carLineName("testNameCarLine");
    std::string bodyTypeName("testNameBodyType");

    IConfigRootPtr configRoot = std::make_shared<MockIConfigRoot>();
    IConfigCameraPtr configCamera = std::make_shared<MockIConfigCamera>();
    std::shared_ptr<IDisplayControl> displayControl = std::make_shared<MockIDisplayControl>();
    IConfigDisplayPtr displayConfig = std::make_shared<MockIConfigDisplay>();
    IConfigCameraPtrVector configCameraVector;
    IConfigDisplayPtrVector configDisplayVector;

    ConfigData configData;
    CameraData cameraData;
    CarLineData carLineData;
    CurrentConfigData currentConfigData;
    CarBodyTypeData carBodyTypeData;

    cameraData.mCameraParameters.mName = cameraName;
    carLineData.mCarBodyType = carBodyTypeData;
    carLineData.mCarBodyType.mName = bodyTypeName;
    carLineData.mName = carLineName;
    carLineData.mCarBodyType.mDisplayControls.emplace_back(displayControl);
    cameraData.mCarLine = carLineData;
    cameraData.mDefaultDisplayControl = displayControl;

    configCameraVector.emplace_back(configCamera);
    carBodyTypeData.mDisplayControls.emplace_back(displayControl);
    configData.mCameras.emplace_back(cameraData);
    configDisplayVector.emplace_back(displayConfig);

    IConfigDefaultCarLinePtr configDefaultCarLine = std::make_shared<MockIConfigDefaultCarLine>();
    IConfigDisplayPtr configDisplay = std::make_shared<MockIConfigDisplay>();

    EXPECT_CALL(*static_cast<MockIConfigRoot*>(configRoot.get()), cameras())
        .WillRepeatedly(ReturnRef(configCameraVector));
    EXPECT_CALL(*static_cast<MockIConfigCamera*>(configCamera.get()), name())
        .WillRepeatedly(ReturnRef(cameraName));

    IConfigCarLinePtr configCarLine = std::make_shared<MockIConfigCarLine>();
    IConfigCarLinePtrVector configCarLineVector;
    configCarLineVector.emplace_back(configCarLine);
    IConfigCarBodyTypePtr configCarBodyType = std::make_shared<MockIConfigCarBodyType>();
    IConfigCarBodyTypePtrVector configCarBodyTypeVector;
    configCarBodyTypeVector.emplace_back(configCarBodyType);

    EXPECT_CALL(*static_cast<MockIConfigCamera*>(configCamera.get()), defaultCarLine());
    EXPECT_CALL(*static_cast<MockIConfigCamera*>(configCamera.get()), carLines())
        .WillRepeatedly(Return(configCarLineVector));
    EXPECT_CALL(*static_cast<MockIConfigCarLine*>(configCarLine.get()), name())
        .WillRepeatedly(ReturnRef(carLineName));
    EXPECT_CALL(*static_cast<MockIConfigCarLine*>(configCarLine.get()), bodyTypes())
        .WillRepeatedly(Return(configCarBodyTypeVector));
    EXPECT_CALL(*static_cast<MockIConfigCarBodyType*>(configCarBodyType.get()), name())
        .WillRepeatedly(ReturnRef(bodyTypeName));
    EXPECT_CALL(*static_cast<MockIConfigCarBodyType*>(configCarBodyType.get()), displays())
        .WillRepeatedly(Return(configDisplayVector));

    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getAppear(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getBrightness(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getContrast(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getDown(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getHue(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getLeft(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getRight(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getSaturation(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getScaling(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getStartPositionX(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getStartPositionY(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getTop(_));

    EXPECT_FALSE(mCarConfigUpdater.updateConfig(configRoot, configData));
}

TEST_F(CarConfigUpdaterTest, updateConfig_defaultCarLine_success)
{
    IConfigRootPtr configRoot = std::make_shared<MockIConfigRoot>();
    IConfigCameraPtr configCamera = std::make_shared<MockIConfigCamera>();
    IConfigCameraPtrVector configCameraVector;
    configCameraVector.emplace_back(configCamera);
    ConfigData configData;
    CameraData cameraData;
    std::string cameraName("testNameCamera");
    std::string carLineName("testNameCarLine");
    cameraData.mCameraParameters.mName = cameraName;
    cameraData.mCarLine.mName = carLineName;
    std::shared_ptr<IDisplayControl> displayControl = std::make_shared<MockIDisplayControl>();
    cameraData.mDefaultDisplayControl = displayControl;
    configData.mCameras.emplace_back(cameraData);

    CurrentConfigData currentConfigData;

    currentConfigData.mDisplayControl = displayControl;
    IConfigDefaultCarLinePtr configDefaultCarLine = std::make_shared<MockIConfigDefaultCarLine>();
    IConfigDisplayPtr configDisplay = std::make_shared<MockIConfigDisplay>();

    EXPECT_CALL(*static_cast<MockIConfigRoot*>(configRoot.get()), cameras())
        .WillRepeatedly(ReturnRef(configCameraVector));
    EXPECT_CALL(*static_cast<MockIConfigCamera*>(configCamera.get()), name())
        .WillRepeatedly(ReturnRef(cameraName));

    EXPECT_CALL(*static_cast<MockIConfigCamera*>(configCamera.get()), carLines());
    EXPECT_CALL(*static_cast<MockIConfigCamera*>(configCamera.get()), defaultCarLine())
        .WillRepeatedly(Return(configDefaultCarLine));
    EXPECT_CALL(*static_cast<MockIConfigRoot*>(configRoot.get()), cameras())
        .WillRepeatedly(ReturnRef(configCameraVector));
    EXPECT_CALL(*static_cast<MockIConfigCamera*>(configCamera.get()), defaultCarLine())
        .WillRepeatedly(Return(configDefaultCarLine));
    EXPECT_CALL(*static_cast<MockIConfigDefaultCarLine*>(configDefaultCarLine.get()), display())
        .WillRepeatedly(Return(configDisplay));

    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getAppear(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getBrightness(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getContrast(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getDown(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getHue(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getLeft(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getRight(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getSaturation(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getScaling(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getStartPositionX(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getStartPositionY(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getTop(_));

    EXPECT_TRUE(mCarConfigUpdater.updateConfig(configRoot, configData));
}

TEST_F(CarConfigUpdaterTest, updateCurrentConfig_fail)
{
    IConfigRootPtr configRoot = std::make_shared<MockIConfigRoot>();
    IConfigCameraPtr configCamera = std::make_shared<MockIConfigCamera>();
    IConfigCameraPtrVector configCameraVector;
    CurrentConfigData currentConfigData;
    std::shared_ptr<IDisplayControl> displayControl = std::make_shared<MockIDisplayControl>();
    currentConfigData.mDisplayControl = displayControl;

    EXPECT_CALL(*static_cast<MockIConfigRoot*>(configRoot.get()), cameras())
        .WillRepeatedly(ReturnRef(configCameraVector));

    EXPECT_FALSE(mCarConfigUpdater.updateCurrentConfig(configRoot, currentConfigData));
}

TEST_F(CarConfigUpdaterTest, updateCurrentConfig_success)
{
    IConfigRootPtr configRoot = std::make_shared<MockIConfigRoot>();
    IConfigCameraPtr configCamera = std::make_shared<MockIConfigCamera>();
    IConfigCameraPtrVector configCameraVector;
    configCameraVector.emplace_back(configCamera);
    CurrentConfigData currentConfigData;
    std::shared_ptr<IDisplayControl> displayControl = std::make_shared<MockIDisplayControl>();
    currentConfigData.mDisplayControl = displayControl;
    IConfigDefaultCarLinePtr configDefaultCarLine = std::make_shared<MockIConfigDefaultCarLine>();
    IConfigDisplayPtr configDisplay = std::make_shared<MockIConfigDisplay>();

    EXPECT_CALL(*static_cast<MockIConfigRoot*>(configRoot.get()), cameras())
        .WillRepeatedly(ReturnRef(configCameraVector));
    EXPECT_CALL(*static_cast<MockIConfigCamera*>(configCamera.get()), defaultCarLine())
        .WillRepeatedly(Return(configDefaultCarLine));
    EXPECT_CALL(*static_cast<MockIConfigDefaultCarLine*>(configDefaultCarLine.get()), display())
        .WillRepeatedly(Return(configDisplay));

    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getAppear(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getBrightness(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getContrast(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getDown(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getHue(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getLeft(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getRight(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getSaturation(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getScaling(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getStartPositionX(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getStartPositionY(_));
    EXPECT_CALL(*static_cast<MockIDisplayControl*>(displayControl.get()), getTop(_));

    EXPECT_TRUE(mCarConfigUpdater.updateCurrentConfig(configRoot, currentConfigData));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
