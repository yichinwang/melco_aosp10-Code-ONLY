/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/MockICameraTypeProvider.h"
#include "ConfigProvider/MockIOptionCamTypeProvider.h"
#include "Renderer/MockIDisplayInfoProvider.h"
#include "Renderer/MockISurfaceHolder.h"
#include "Renderer/MockISurfaceHolderFactory.h"

#include "Renderer/SurfaceManager.h"
#include <gtest/gtest.h>
#include <ui/PixelFormat.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using ::testing::_;
using ::testing::DoAll;
using ::testing::Return;
using ::testing::SetArgReferee;

class SurfaceManagerTest : public testing::Test {
protected:
    MockICameraTypeProvider mCamTypeProvider;
    MockIOptionCamTypeProvider mOptionCamType;
    MockIDisplayInfoProvider mDisplayInfoProvider;
    MockISurfaceHolderFactory mSurfaceHolderFactory;

    std::shared_ptr<MockISurfaceHolder> mHMISurfaceHolder{new MockISurfaceHolder};
    std::shared_ptr<MockISurfaceHolder> mMainCameraSurfaceHolder{new MockISurfaceHolder};
    std::shared_ptr<MockISurfaceHolder> mSubCam1SurfaceHolder{new MockISurfaceHolder};
    std::shared_ptr<MockISurfaceHolder> mSubCam2SurfaceHolder{new MockISurfaceHolder};

    android::sp<android::SurfaceComposerClient> mSession{new android::SurfaceComposerClient()};

    Resolution mResolution{1024, 767};

    void SetUp() override
    {
        ASSERT_TRUE(mHMISurfaceHolder);
        ASSERT_TRUE(mMainCameraSurfaceHolder);
        ASSERT_TRUE(mSubCam1SurfaceHolder);
        ASSERT_TRUE(mSubCam2SurfaceHolder);
        ASSERT_TRUE(mSession);

        EXPECT_CALL(mSurfaceHolderFactory,
                    createSurfaceHolder(ESurfaceType::HMISurface, HMI_SURFACE_NAME,
                                        CAMERA_HMI_SURFACE_LAYER, android::PIXEL_FORMAT_TRANSPARENT,
                                        _))
            .WillOnce(Return(mHMISurfaceHolder));
        EXPECT_CALL(mSurfaceHolderFactory,
                    createSurfaceHolder(ESurfaceType::MainCamSurface, MAIN_CAMERA_SURFACE_NAME,
                                        CAMERA_SURFACE_LAYER, HAL_PIXEL_FORMAT_CbYCrY_422_I, _))
            .WillOnce(Return(mMainCameraSurfaceHolder));
        EXPECT_CALL(mSurfaceHolderFactory,
                    createSurfaceHolder(ESurfaceType::Sub1CamSurface, SUB1_CAMERA_SURFACE_NAME,
                                        CAMERA_SURFACE_LAYER, HAL_PIXEL_FORMAT_CbYCrY_422_I, _))
            .WillOnce(Return(mSubCam1SurfaceHolder));
        EXPECT_CALL(mSurfaceHolderFactory,
                    createSurfaceHolder(ESurfaceType::Sub2CamSurface, SUB2_CAMERA_SURFACE_NAME,
                                        CAMERA_SURFACE_LAYER, HAL_PIXEL_FORMAT_CbYCrY_422_I, _))
            .WillOnce(Return(mSubCam2SurfaceHolder));

        EXPECT_CALL(mDisplayInfoProvider, getDisplayResolution(_))
            .WillOnce(DoAll(SetArgReferee<0>(mResolution), Return(true)));
    }

    void setUpSurface(std::shared_ptr<MockISurfaceHolder> surfaceHolder)
    {
        EXPECT_CALL(*surfaceHolder, createSurface()).WillOnce(Return(true));

        EXPECT_CALL(*surfaceHolder, setDisplayInfo(mResolution.width, mResolution.height)).Times(1);
    }

    void setUpCameraOptions(EOptionCamType option1, EOptionCamType option2)
    {
        std::vector<EOptionCamType> orderedOptions{option1, option2};
        EXPECT_CALL(mOptionCamType, getOrderedOptionCameras()).WillOnce(Return(orderedOptions));
    }
};

TEST_F(SurfaceManagerTest, initilaize_surface_None_Camera_None_SubCameras)
{
    SurfaceManager mSurfaceManager{mCamTypeProvider, mOptionCamType, mDisplayInfoProvider,
                                   mSurfaceHolderFactory};
    EXPECT_CALL(mCamTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_NOCAM));
    EXPECT_FALSE(mSurfaceManager.init());
}

TEST_F(SurfaceManagerTest, initilaize_surface_wrong_count_of_option_cameras)
{
    SurfaceManager mSurfaceManager{mCamTypeProvider, mOptionCamType, mDisplayInfoProvider,
                                   mSurfaceHolderFactory};
    EXPECT_CALL(mCamTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_ARVC));
    std::vector<EOptionCamType> orderedOptions{EOptionCamType::OC_AUX1};

    EXPECT_CALL(mOptionCamType, getOrderedOptionCameras()).WillOnce(Return(orderedOptions));

    setUpSurface(mHMISurfaceHolder);
    setUpSurface(mMainCameraSurfaceHolder);

    EXPECT_TRUE(mSurfaceManager.init());
}

TEST_F(SurfaceManagerTest, initilaize_surface_Drvc_Camera_None_SubCameras)
{
    SurfaceManager mSurfaceManager{mCamTypeProvider, mOptionCamType, mDisplayInfoProvider,
                                   mSurfaceHolderFactory};
    EXPECT_CALL(mCamTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_DRVC));
    setUpCameraOptions(EOptionCamType::OC_NONE, EOptionCamType::OC_NONE);

    setUpSurface(mHMISurfaceHolder);
    setUpSurface(mMainCameraSurfaceHolder);

    EXPECT_TRUE(mSurfaceManager.init());
}

TEST_F(SurfaceManagerTest, initilaize_surface_Arvc_Camera_None_SubCameras)
{
    SurfaceManager mSurfaceManager{mCamTypeProvider, mOptionCamType, mDisplayInfoProvider,
                                   mSurfaceHolderFactory};
    EXPECT_CALL(mCamTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_ARVC));
    setUpCameraOptions(EOptionCamType::OC_NONE, EOptionCamType::OC_NONE);

    setUpSurface(mHMISurfaceHolder);
    setUpSurface(mMainCameraSurfaceHolder);

    EXPECT_TRUE(mSurfaceManager.init());
}

TEST_F(SurfaceManagerTest, initilaize_surface_SVC_Camera_None_SubCameras)
{
    SurfaceManager mSurfaceManager{mCamTypeProvider, mOptionCamType, mDisplayInfoProvider,
                                   mSurfaceHolderFactory};
    EXPECT_CALL(mCamTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_SVC));
    setUpCameraOptions(EOptionCamType::OC_NONE, EOptionCamType::OC_NONE);

    setUpSurface(mHMISurfaceHolder);
    setUpSurface(mMainCameraSurfaceHolder);

    EXPECT_TRUE(mSurfaceManager.init());
}

TEST_F(SurfaceManagerTest, initilaize_surface_TRSC_CVPM_Camera_None_SubCameras)
{
    SurfaceManager mSurfaceManager{mCamTypeProvider, mOptionCamType, mDisplayInfoProvider,
                                   mSurfaceHolderFactory};
    EXPECT_CALL(mCamTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_TRSC_CVPM));
    setUpCameraOptions(EOptionCamType::OC_NONE, EOptionCamType::OC_NONE);

    setUpSurface(mHMISurfaceHolder);
    setUpSurface(mMainCameraSurfaceHolder);

    EXPECT_TRUE(mSurfaceManager.init());
}

TEST_F(SurfaceManagerTest, initilaize_surface_CT_TRSC_RVCM_Camera_None_SubCameras)
{
    SurfaceManager mSurfaceManager{mCamTypeProvider, mOptionCamType, mDisplayInfoProvider,
                                   mSurfaceHolderFactory};
    EXPECT_CALL(mCamTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_TRSC_RVCM));
    setUpCameraOptions(EOptionCamType::OC_NONE, EOptionCamType::OC_NONE);

    setUpSurface(mHMISurfaceHolder);
    setUpSurface(mMainCameraSurfaceHolder);

    EXPECT_TRUE(mSurfaceManager.init());
}

TEST_F(SurfaceManagerTest, initilaize_surface_Arvc_Camera_None_SubCamera1_CHMSL_SubCamera2)
{
    SurfaceManager mSurfaceManager{mCamTypeProvider, mOptionCamType, mDisplayInfoProvider,
                                   mSurfaceHolderFactory};
    EXPECT_CALL(mCamTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_ARVC));
    setUpCameraOptions(EOptionCamType::OC_NONE, EOptionCamType::OC_CHMSL);

    setUpSurface(mHMISurfaceHolder);
    setUpSurface(mMainCameraSurfaceHolder);
    setUpSurface(mSubCam2SurfaceHolder);

    EXPECT_TRUE(mSurfaceManager.init());
}

TEST_F(SurfaceManagerTest, initilaize_surface_Arvc_Camera_None_SubCamera1_AUX_SubCamera2)
{
    SurfaceManager mSurfaceManager{mCamTypeProvider, mOptionCamType, mDisplayInfoProvider,
                                   mSurfaceHolderFactory};
    EXPECT_CALL(mCamTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_ARVC));
    setUpCameraOptions(EOptionCamType::OC_NONE, EOptionCamType::OC_AUX2);

    setUpSurface(mHMISurfaceHolder);
    setUpSurface(mMainCameraSurfaceHolder);
    setUpSurface(mSubCam2SurfaceHolder);

    EXPECT_TRUE(mSurfaceManager.init());
}

TEST_F(SurfaceManagerTest, initilaize_surface_Drvc_Camera_AUX_SubCamera1_AUX_SubCamera2)
{
    SurfaceManager mSurfaceManager{mCamTypeProvider, mOptionCamType, mDisplayInfoProvider,
                                   mSurfaceHolderFactory};
    EXPECT_CALL(mCamTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_DRVC));
    setUpCameraOptions(EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2);

    setUpSurface(mHMISurfaceHolder);
    setUpSurface(mMainCameraSurfaceHolder);
    setUpSurface(mSubCam1SurfaceHolder);
    setUpSurface(mSubCam2SurfaceHolder);

    EXPECT_TRUE(mSurfaceManager.init());
}

TEST_F(SurfaceManagerTest, initilaize_surface_Drvc_Camera_CHMSL_SubCamera1_AUX_SubCamera2)
{
    SurfaceManager mSurfaceManager{mCamTypeProvider, mOptionCamType, mDisplayInfoProvider,
                                   mSurfaceHolderFactory};
    EXPECT_CALL(mCamTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_DRVC));
    setUpCameraOptions(EOptionCamType::OC_CHMSL, EOptionCamType::OC_AUX2);

    setUpSurface(mHMISurfaceHolder);
    setUpSurface(mMainCameraSurfaceHolder);
    setUpSurface(mSubCam1SurfaceHolder);
    setUpSurface(mSubCam2SurfaceHolder);

    EXPECT_TRUE(mSurfaceManager.init());
}

TEST_F(SurfaceManagerTest, initilaize_surface_Drvc_Camera_CHMSL_SubCamera1_None_SubCamera2)
{
    SurfaceManager mSurfaceManager{mCamTypeProvider, mOptionCamType, mDisplayInfoProvider,
                                   mSurfaceHolderFactory};
    EXPECT_CALL(mCamTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_DRVC));
    setUpCameraOptions(EOptionCamType::OC_CHMSL, EOptionCamType::OC_NONE);

    setUpSurface(mHMISurfaceHolder);
    setUpSurface(mMainCameraSurfaceHolder);
    setUpSurface(mSubCam1SurfaceHolder);

    EXPECT_TRUE(mSurfaceManager.init());
}

TEST_F(SurfaceManagerTest, initilaize_surface_SVC_Camera_AUX_SubCamera1_AUX_SubCamera2)
{
    SurfaceManager mSurfaceManager{mCamTypeProvider, mOptionCamType, mDisplayInfoProvider,
                                   mSurfaceHolderFactory};
    EXPECT_CALL(mCamTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_SVC));
    setUpCameraOptions(EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2);

    setUpSurface(mHMISurfaceHolder);
    setUpSurface(mMainCameraSurfaceHolder);
    setUpSurface(mSubCam1SurfaceHolder);
    setUpSurface(mSubCam2SurfaceHolder);

    EXPECT_TRUE(mSurfaceManager.init());
}

TEST_F(SurfaceManagerTest, initilaize_surface_SVC_Camera_Trailer_SubCamera1_AUX_SubCamera2)
{
    SurfaceManager mSurfaceManager{mCamTypeProvider, mOptionCamType, mDisplayInfoProvider,
                                   mSurfaceHolderFactory};
    EXPECT_CALL(mCamTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_SVC));
    setUpCameraOptions(EOptionCamType::OC_TRAILER, EOptionCamType::OC_AUX2);

    setUpSurface(mHMISurfaceHolder);
    setUpSurface(mMainCameraSurfaceHolder);
    setUpSurface(mSubCam1SurfaceHolder);
    setUpSurface(mSubCam2SurfaceHolder);

    EXPECT_TRUE(mSurfaceManager.init());
}

TEST_F(SurfaceManagerTest, initilaize_surface_SVC_Camera_Trailer_SubCamera1_None_SubCamera2)
{
    SurfaceManager mSurfaceManager{mCamTypeProvider, mOptionCamType, mDisplayInfoProvider,
                                   mSurfaceHolderFactory};
    EXPECT_CALL(mCamTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_SVC));
    setUpCameraOptions(EOptionCamType::OC_TRAILER, EOptionCamType::OC_NONE);

    setUpSurface(mHMISurfaceHolder);
    setUpSurface(mMainCameraSurfaceHolder);
    setUpSurface(mSubCam1SurfaceHolder);

    EXPECT_TRUE(mSurfaceManager.init());
}

TEST_F(SurfaceManagerTest,
       initilaize_surface_CT_TRSC_CVPM_Camera_Trailer_SubCamera1_None_SubCamera2)
{
    SurfaceManager mSurfaceManager{mCamTypeProvider, mOptionCamType, mDisplayInfoProvider,
                                   mSurfaceHolderFactory};
    EXPECT_CALL(mCamTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_TRSC_CVPM));
    setUpCameraOptions(EOptionCamType::OC_TRAILER, EOptionCamType::OC_NONE);

    setUpSurface(mHMISurfaceHolder);
    setUpSurface(mMainCameraSurfaceHolder);
    setUpSurface(mSubCam1SurfaceHolder);

    EXPECT_TRUE(mSurfaceManager.init());
}

TEST_F(SurfaceManagerTest,
       initilaize_surface_CT_TRSC_RVCM_Camera_Trailer_SubCamera1_None_SubCamera2)
{
    SurfaceManager mSurfaceManager{mCamTypeProvider, mOptionCamType, mDisplayInfoProvider,
                                   mSurfaceHolderFactory};
    EXPECT_CALL(mCamTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_TRSC_RVCM));
    setUpCameraOptions(EOptionCamType::OC_TRAILER, EOptionCamType::OC_NONE);

    setUpSurface(mHMISurfaceHolder);
    setUpSurface(mMainCameraSurfaceHolder);
    setUpSurface(mSubCam1SurfaceHolder);

    EXPECT_TRUE(mSurfaceManager.init());
}

TEST_F(SurfaceManagerTest, getSurfaceHolder_right_surface_types)
{
    SurfaceManager mSurfaceManager{mCamTypeProvider, mOptionCamType, mDisplayInfoProvider,
                                   mSurfaceHolderFactory};
    std::vector<ESurfaceType> expectSurfaces{ESurfaceType::HMISurface, ESurfaceType::MainCamSurface,
                                             ESurfaceType::Sub1CamSurface,
                                             ESurfaceType::Sub2CamSurface};

    for (auto surfaceType : expectSurfaces) {
        EXPECT_TRUE(mSurfaceManager.getSurfaceHolder(surfaceType));
    }
}

TEST_F(SurfaceManagerTest, getSurfaceHolder_wrong_surface_type)
{
    SurfaceManager mSurfaceManager{mCamTypeProvider, mOptionCamType, mDisplayInfoProvider,
                                   mSurfaceHolderFactory};
    EXPECT_FALSE(mSurfaceManager.getSurfaceHolder(ESurfaceType::UndefinedSurface));
}

TEST_F(SurfaceManagerTest, getCameraSurfaceHolder_successfully)
{
    SurfaceManager mSurfaceManager{mCamTypeProvider, mOptionCamType, mDisplayInfoProvider,
                                   mSurfaceHolderFactory};

    EXPECT_EQ(mMainCameraSurfaceHolder,
              mSurfaceManager.getCameraSurfaceHolder(ECameraTarget::MainCam));
    EXPECT_EQ(mSubCam1SurfaceHolder,
              mSurfaceManager.getCameraSurfaceHolder(ECameraTarget::OptionCam1));
    EXPECT_EQ(mSubCam2SurfaceHolder,
              mSurfaceManager.getCameraSurfaceHolder(ECameraTarget::OptionCam2));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
