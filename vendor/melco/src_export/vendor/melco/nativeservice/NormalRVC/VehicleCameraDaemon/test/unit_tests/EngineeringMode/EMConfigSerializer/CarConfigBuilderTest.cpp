/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EngineeringMode/EMConfigSerializer/CarConfigBuilder.h"
#include "ConfigProvider/MockIEMConfigProvider.h"
#include "EngineeringMode/DisplayControl/MockIDisplayControl.h"
#include "EngineeringMode/EMConfigSerializer/Internal/MockIConfigCamera.h"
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
using testing::SetArgReferee;

class CarConfigBuilderTest : public ::testing::Test {
protected:
};

TEST_F(CarConfigBuilderTest, buildConfigData)
{
    MockIEMConfigProvider mockIEMConfigProvider;
    EXPECT_CALL(mockIEMConfigProvider, getCarLine(_));
    CarConfigBuilder carConfigBuilder{mockIEMConfigProvider};

    IConfigRootPtr configRoot = std::make_shared<MockIConfigRoot>();
    ConfigData configData;
    IConfigCameraPtr configCamera = std::make_shared<MockIConfigCamera>();
    IConfigCameraPtrVector configCameraVector;
    configCameraVector.emplace_back(configCamera);
    IConfigCarLinePtr configCarLine = std::make_shared<MockIConfigCarLine>();
    IConfigCarLinePtrVector configCarLineVector;
    configCarLineVector.emplace_back(configCarLine);
    IConfigDefaultCarLinePtr configDefaultCarLine = std::make_shared<MockIConfigDefaultCarLine>();
    IConfigDisplayPtr configDisplay = std::make_shared<MockIConfigDisplay>();

    std::string carLineName("testNameCarLine");
    std::string cameraName("testNameCamera");
    int height{480}, width{720};

    EXPECT_CALL(*static_cast<MockIConfigRoot*>(configRoot.get()), cameras())
        .WillRepeatedly(ReturnRef(configCameraVector));
    EXPECT_CALL(*static_cast<MockIConfigCamera*>(configCamera.get()), carLines())
        .WillRepeatedly(Return(configCarLineVector));
    EXPECT_CALL(*static_cast<MockIConfigCarLine*>(configCarLine.get()), name())
        .WillRepeatedly(ReturnRef(carLineName));
    EXPECT_CALL(*static_cast<MockIConfigCamera*>(configCamera.get()), name())
        .WillRepeatedly(ReturnRef(cameraName));
    EXPECT_CALL(*static_cast<MockIConfigCamera*>(configCamera.get()), height())
        .WillRepeatedly(Return(height));
    EXPECT_CALL(*static_cast<MockIConfigCamera*>(configCamera.get()), width())
        .WillRepeatedly(Return(width));
    EXPECT_CALL(*static_cast<MockIConfigCamera*>(configCamera.get()), defaultCarLine())
        .WillRepeatedly(Return(configDefaultCarLine));
    EXPECT_CALL(*static_cast<MockIConfigDefaultCarLine*>(configDefaultCarLine.get()), display())
        .WillRepeatedly(Return(configDisplay));

    EXPECT_CALL(*static_cast<MockIConfigDisplay*>(configDisplay.get()), height())
        .WillRepeatedly(Return(height));
    EXPECT_CALL(*static_cast<MockIConfigDisplay*>(configDisplay.get()), width())
        .WillRepeatedly(Return(width));
    EXPECT_CALL(*static_cast<MockIConfigDisplay*>(configDisplay.get()), appear());
    EXPECT_CALL(*static_cast<MockIConfigDisplay*>(configDisplay.get()), scaling());
    EXPECT_CALL(*static_cast<MockIConfigDisplay*>(configDisplay.get()), startPosX());
    EXPECT_CALL(*static_cast<MockIConfigDisplay*>(configDisplay.get()), startPosY());
    EXPECT_CALL(*static_cast<MockIConfigDisplay*>(configDisplay.get()), brightness());
    EXPECT_CALL(*static_cast<MockIConfigDisplay*>(configDisplay.get()), hue());
    EXPECT_CALL(*static_cast<MockIConfigDisplay*>(configDisplay.get()), contrast());
    EXPECT_CALL(*static_cast<MockIConfigDisplay*>(configDisplay.get()), saturation());
    EXPECT_CALL(*static_cast<MockIConfigDisplay*>(configDisplay.get()), top());
    EXPECT_CALL(*static_cast<MockIConfigDisplay*>(configDisplay.get()), down());
    EXPECT_CALL(*static_cast<MockIConfigDisplay*>(configDisplay.get()), right());
    EXPECT_CALL(*static_cast<MockIConfigDisplay*>(configDisplay.get()), left());

    carConfigBuilder.buildConfigData(configRoot, configData);
}

TEST_F(CarConfigBuilderTest, buildCurrentConfigData)
{
    MockIEMConfigProvider mockIEMConfigProvider;
    EXPECT_CALL(mockIEMConfigProvider, getCarLine(_));
    CarConfigBuilder carConfigBuilder{mockIEMConfigProvider};

    IConfigRootPtr configRoot = std::make_shared<MockIConfigRoot>();
    CurrentConfigData currentConfigData;
    IConfigCameraPtr configCamera = std::make_shared<MockIConfigCamera>();
    IConfigCameraPtrVector configCameraVector;
    configCameraVector.emplace_back(configCamera);
    IConfigDefaultCarLinePtr configDefaultCarLine = std::make_shared<MockIConfigDefaultCarLine>();
    IConfigDisplayPtr configDisplay = std::make_shared<MockIConfigDisplay>();

    std::string cameraName("testNameCamera");
    int height{480}, width{720};

    EXPECT_CALL(*static_cast<MockIConfigRoot*>(configRoot.get()), cameras())
        .WillRepeatedly(ReturnRef(configCameraVector));
    EXPECT_CALL(*static_cast<MockIConfigCamera*>(configCamera.get()), defaultCarLine())
        .WillRepeatedly(Return(configDefaultCarLine));
    EXPECT_CALL(*static_cast<MockIConfigDefaultCarLine*>(configDefaultCarLine.get()), display())
        .WillRepeatedly(Return(configDisplay));
    EXPECT_CALL(*static_cast<MockIConfigCamera*>(configCamera.get()), name())
        .WillRepeatedly(ReturnRef(cameraName));
    EXPECT_CALL(*static_cast<MockIConfigCamera*>(configCamera.get()), height())
        .WillRepeatedly(Return(height));
    EXPECT_CALL(*static_cast<MockIConfigCamera*>(configCamera.get()), width())
        .WillRepeatedly(Return(width));
    EXPECT_CALL(*static_cast<MockIConfigDisplay*>(configDisplay.get()), appear());
    EXPECT_CALL(*static_cast<MockIConfigDisplay*>(configDisplay.get()), scaling());
    EXPECT_CALL(*static_cast<MockIConfigDisplay*>(configDisplay.get()), startPosX());
    EXPECT_CALL(*static_cast<MockIConfigDisplay*>(configDisplay.get()), startPosY());
    EXPECT_CALL(*static_cast<MockIConfigDisplay*>(configDisplay.get()), brightness());
    EXPECT_CALL(*static_cast<MockIConfigDisplay*>(configDisplay.get()), hue());
    EXPECT_CALL(*static_cast<MockIConfigDisplay*>(configDisplay.get()), contrast());
    EXPECT_CALL(*static_cast<MockIConfigDisplay*>(configDisplay.get()), saturation());
    EXPECT_CALL(*static_cast<MockIConfigDisplay*>(configDisplay.get()), top());
    EXPECT_CALL(*static_cast<MockIConfigDisplay*>(configDisplay.get()), down());
    EXPECT_CALL(*static_cast<MockIConfigDisplay*>(configDisplay.get()), right());
    EXPECT_CALL(*static_cast<MockIConfigDisplay*>(configDisplay.get()), left());
    EXPECT_CALL(*static_cast<MockIConfigDisplay*>(configDisplay.get()), height());
    EXPECT_CALL(*static_cast<MockIConfigDisplay*>(configDisplay.get()), width());

    carConfigBuilder.buildCurrentConfigData(configRoot, currentConfigData);
}

TEST_F(CarConfigBuilderTest, isValid_getCarLine_getCarBodyType)
{
    std::string carLine{"car_line"};
    std::string carBodtType{"car_body_type"};
    MockIEMConfigProvider mockIEMConfigProvider;
    EXPECT_CALL(mockIEMConfigProvider, getCarLine(_))
        .WillOnce(DoAll(SetArgReferee<0>(carLine), Return(true)));
    EXPECT_CALL(mockIEMConfigProvider, getCarType(_))
        .WillOnce(DoAll(SetArgReferee<0>(carBodtType), Return(true)));
    CarConfigBuilder carConfigBuilder{mockIEMConfigProvider};
    EXPECT_TRUE(carConfigBuilder.isValid());
    EXPECT_EQ(carConfigBuilder.getCarLine(), "P" + carLine);
    EXPECT_EQ(carConfigBuilder.getCarBodyType(), carBodtType);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
