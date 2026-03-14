/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "Base/FileWrapper/MockIFileWrapperFactory.h"
#include "Camera/CameraControl/MockICameraActor.h"
#include "Camera/CameraEventSubscription/MockICameraEventSubscription.h"
#include "Camera/CameraHandler/MockICameraResolution.h"
#include "Camera/EventQueue/EventTypes/InternalCameraEventAdapter.h"
#include "Camera/EventQueue/MockIEventQueue.h"
#include "ConfigProvider/MockIEMConfigProvider.h"
#include "ConfigProvider/MockIVehicleLineIDProvider.h"
#include "ConfigProvider/RadioDisplayTypeProvider.h"
#include "EngineeringMode/DefaultCurrentConfig/MockICameraClippingProvider.h"
#include "EngineeringMode/EMConfiguration/MockICameraInfo.h"
#include "QualitySettings/MockIQualitySettings.h"
#include "Renderer/MockIClippingSettings.h"
#include "Renderer/MockIDisplayInfoProvider.h"
#include "Renderer/MockIScalingSettings.h"
#include <mock/mock_VehicleConfigReader.h>

#include "EngineeringMode/EMFacade.h"

using namespace testing;

namespace com::mitsubishielectric::ahu::normalrvc {

class CACDF_170065 : public Test {
public:
    CACDF_170065() {}

    vehicleconfig::mock_VehicleConfigReader mConfigReader;

    RadioDisplayTypeProvider mRadioDisplayTypeProvider{mConfigReader};
    MockIEMConfigProvider mEMConfigProvider;
    MockIDisplayInfoProvider mDisplayInfoProvider;
    std::shared_ptr<MockIClippingSettings> mClippingSettings{
        std::make_shared<MockIClippingSettings>()};
    MockIQualitySettings mQualitySettings;
    std::shared_ptr<MockIScalingSettings> mScalingSettings{
        std::make_shared<MockIScalingSettings>()};
    std::shared_ptr<MockICameraResolution> mCameraResolution{
        std::make_shared<MockICameraResolution>()};
    std::shared_ptr<MockICameraActor> mCameraActor{std::make_shared<MockICameraActor>()};
    std::shared_ptr<MockIEventQueue<InternalCameraEvent>> mEventQueue =
        std::make_shared<MockIEventQueue<InternalCameraEvent>>();
    std::shared_ptr<InternalCameraEventAdapter> mMainCameraEventAdapter =
        std::make_shared<InternalCameraEventAdapter>(mEventQueue, ECameraTarget::MainCam);
    MockIVehicleLineIDProvider mVehicleLineIDProvider;
    std::shared_ptr<MockICameraEventSubscription> mInternalCameraEventSubscription{
        std::make_shared<MockICameraEventSubscription>()};
    MockICameraClippingProvider mCameraClippingProvider;
    MockIFileWrapperFactory mFileWrapperFactory;

    std::shared_ptr<EMFacade> mEMFacade;
};

TEST_F(CACDF_170065, CarlineIsDTAndCameraTypeIsTrcsRvcm_CreatesConfigWithProperResolution)
{
    const int WIDTH = 1024;
    const int HEIGHT = 768;
    Resolution resolution{WIDTH, HEIGHT};
    MockICameraInfo cameraInfo;

    // General expectations for properly set-up the Facade
    EXPECT_CALL(mDisplayInfoProvider, getDisplayResolution(_))
        .WillRepeatedly(DoAll(SetArgReferee<0>(resolution), Return(true)));
    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).WillRepeatedly(Return(true));
    EXPECT_CALL(mEMConfigProvider, getCarLine(_)).WillRepeatedly(Return(true));
    EXPECT_CALL(mEMConfigProvider, getCarType(_)).WillRepeatedly(Return(true));
    EXPECT_CALL(*mInternalCameraEventSubscription, addCameraEventListener(_));
    EXPECT_CALL(*mInternalCameraEventSubscription, removeCameraEventListener(_));
    EXPECT_CALL(mCameraClippingProvider, getCameraClipping()).Times(2);
    EXPECT_CALL(cameraInfo, getName()).Times(2);
    EXPECT_CALL(*mCameraResolution, isSupportedResolution(testing::_, testing::_)).Times(1);

    // Expecting DT carline and TRSC_RVCM camera type
    // will be used for creating configuration
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillRepeatedly(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_DT)));
    mEMFacade = std::make_shared<EMFacade>(
        CamType::CT_TRSC_RVCM, mRadioDisplayTypeProvider, mEMConfigProvider, mDisplayInfoProvider,
        mClippingSettings, mQualitySettings, mScalingSettings, mCameraResolution, mCameraActor,
        mMainCameraEventAdapter, *mInternalCameraEventSubscription, mCameraClippingProvider,
        mFileWrapperFactory, mVehicleLineIDProvider);

    // Checking if configuration was created properly with correct resolution
    auto configManager = mEMFacade->getEMConfigurationManager();

    EXPECT_CALL(cameraInfo, getCameraResolutionWidth()).Times(1).WillOnce(Return(WIDTH));
    EXPECT_CALL(cameraInfo, getCameraResolutionHeight()).Times(1).WillOnce(Return(HEIGHT));
    ASSERT_TRUE(configManager.onCameraInfoSelected(cameraInfo));

    CameraParameters parameters = configManager.getCurrentConfig()->getCameraParameters();
    EXPECT_EQ(parameters.mHeight, HEIGHT);
    EXPECT_EQ(parameters.mWidth, WIDTH);
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
