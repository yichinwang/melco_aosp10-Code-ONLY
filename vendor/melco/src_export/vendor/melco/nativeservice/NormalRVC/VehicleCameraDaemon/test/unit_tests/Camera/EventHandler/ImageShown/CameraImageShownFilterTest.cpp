/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/EventHandler/ImageShown/CameraImageShownFilter.h"
#include "Camera/CameraEventSubscription/ImageShown/MockICameraImageShownEventListener.h"
#include "ConfigProvider/MockICameraTypeProvider.h"
#include "ConfigProvider/MockIOptionCamTypeProvider.h"

using ::testing::_;
using ::testing::Mock;
using ::testing::Return;

using namespace com::mitsubishielectric::ahu::normalrvc;

class CameraImageShownFilterTest : public ::testing::Test {
protected:
    CameraImageShownFilterTest()
        : mCameraImageShownFilter{mCameraTypeProvider,
                                  mOptionCamTypeProvider,
                                  {CamType::CT_SVC, CamType::CT_TRSC_CVPM},
                                  {EOptionCamType::OC_TRAILER}}
    {
    }

    void SetUp() override
    {
        mCameraImageShownFilter.addCameraEventListener(mClientShownEventListener);
    }

    MockICameraImageShownEventListener mClientShownEventListener;
    MockICameraTypeProvider mCameraTypeProvider;
    MockIOptionCamTypeProvider mOptionCamTypeProvider;
    CameraImageShownFilter mCameraImageShownFilter;
};

TEST_F(CameraImageShownFilterTest, PassMainCameraEvent)
{
    EXPECT_CALL(mClientShownEventListener, onCameraImageShown(ECameraTarget::MainCam));
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_SVC));
    mCameraImageShownFilter.onCameraImageShown(ECameraTarget::MainCam);
}

TEST_F(CameraImageShownFilterTest, PassSubCameraEvent)
{
    EXPECT_CALL(mClientShownEventListener, onCameraImageShown(ECameraTarget::OptionCam2));
    EXPECT_CALL(mOptionCamTypeProvider, getOrderedOptionCameras())
        .WillOnce(Return(
            std::vector<EOptionCamType>({EOptionCamType::OC_NONE, EOptionCamType::OC_TRAILER})));
    mCameraImageShownFilter.onCameraImageShown(ECameraTarget::OptionCam2);
}

TEST_F(CameraImageShownFilterTest, FilterOutMainCameraEvent)
{
    EXPECT_CALL(mClientShownEventListener, onCameraImageShown(_)).Times(0);
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_DRVC));
    mCameraImageShownFilter.onCameraImageShown(ECameraTarget::MainCam);
}

TEST_F(CameraImageShownFilterTest, FilterOutSubCameraEvent)
{
    EXPECT_CALL(mClientShownEventListener, onCameraImageShown(_)).Times(0);
    EXPECT_CALL(mOptionCamTypeProvider, getOrderedOptionCameras())
        .WillOnce(Return(
            std::vector<EOptionCamType>({EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2})));
    mCameraImageShownFilter.onCameraImageShown(ECameraTarget::OptionCam2);
}

TEST_F(CameraImageShownFilterTest, PassNoneCase)
{
    EXPECT_CALL(mClientShownEventListener, onCameraImageShown(ECameraTarget::NONE));
    mCameraImageShownFilter.onCameraImageShown(ECameraTarget::NONE);
}

TEST_F(CameraImageShownFilterTest, PassMaxCamerasCase)
{
    EXPECT_CALL(mClientShownEventListener, onCameraImageShown(ECameraTarget::MAX_CAMERAS)).Times(0);
    mCameraImageShownFilter.onCameraImageShown(ECameraTarget::MAX_CAMERAS);
}

TEST_F(CameraImageShownFilterTest, RemoveCameraEventListener)
{
    mCameraImageShownFilter.removeCameraEventListener(mClientShownEventListener);
    mCameraImageShownFilter.removeCameraEventListener(mClientShownEventListener);
}