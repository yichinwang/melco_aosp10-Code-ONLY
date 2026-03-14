/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/CameraHandler/VideoInputTypeProvider.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class VideoInputTypeProviderTest : public testing::Test {
public:
};

TEST_F(VideoInputTypeProviderTest, testNOCAM)
{
    VideoInputTypeProvider videoInputTypeProvider{CamType::CT_NOCAM};
    EXPECT_EQ(videoInputTypeProvider.getVideoInputType(ECameraTarget::MainCam),
              QCARCAM_INPUT_TYPE_EXT_REAR);
}

TEST_F(VideoInputTypeProviderTest, testARVC)
{
    VideoInputTypeProvider videoInputTypeProvider{CamType::CT_ARVC};
    EXPECT_EQ(videoInputTypeProvider.getVideoInputType(ECameraTarget::MainCam),
              QCARCAM_INPUT_TYPE_ANALOG_MEDIA);
}

TEST_F(VideoInputTypeProviderTest, testDRVC)
{
    VideoInputTypeProvider videoInputTypeProvider{CamType::CT_DRVC};
    EXPECT_EQ(videoInputTypeProvider.getVideoInputType(ECameraTarget::MainCam),
              QCARCAM_INPUT_TYPE_EXT_REAR);
}

TEST_F(VideoInputTypeProviderTest, testSVC)
{
    VideoInputTypeProvider videoInputTypeProvider{CamType::CT_SVC};
    EXPECT_EQ(videoInputTypeProvider.getVideoInputType(ECameraTarget::MainCam),
              QCARCAM_INPUT_TYPE_EXT_REAR);
}

TEST_F(VideoInputTypeProviderTest, testFFC)
{
    VideoInputTypeProvider videoInputTypeProvider{CamType::CT_FFC};
    EXPECT_EQ(videoInputTypeProvider.getVideoInputType(ECameraTarget::MainCam),
              QCARCAM_INPUT_TYPE_EXT_REAR);
}

TEST_F(VideoInputTypeProviderTest, testTRSC_RVCM)
{
    VideoInputTypeProvider videoInputTypeProvider{CamType::CT_TRSC_RVCM};
    EXPECT_EQ(videoInputTypeProvider.getVideoInputType(ECameraTarget::MainCam),
              QCARCAM_INPUT_TYPE_EXT_REAR);
}

TEST_F(VideoInputTypeProviderTest, testTRSC_CVPM)
{
    VideoInputTypeProvider videoInputTypeProvider{CamType::CT_TRSC_CVPM};
    EXPECT_EQ(videoInputTypeProvider.getVideoInputType(ECameraTarget::MainCam),
              QCARCAM_INPUT_TYPE_EXT_REAR);
}

TEST_F(VideoInputTypeProviderTest, testCHMSL)
{
    VideoInputTypeProvider videoInputTypeProvider{CamType::CT_CHMSL};
    EXPECT_EQ(videoInputTypeProvider.getVideoInputType(ECameraTarget::MainCam),
              QCARCAM_INPUT_TYPE_DIGITAL_MEDIA);
}

TEST_F(VideoInputTypeProviderTest, testOptions)
{
    VideoInputTypeProvider videoInputTypeProvider{CamType::CT_DRVC};
    EXPECT_EQ(videoInputTypeProvider.getVideoInputType(ECameraTarget::OptionCam1),
              QCARCAM_INPUT_TYPE_ANALOG_MEDIA);
    EXPECT_EQ(videoInputTypeProvider.getVideoInputType(ECameraTarget::OptionCam2),
              QCARCAM_INPUT_TYPE_DIGITAL_MEDIA);
    EXPECT_EQ(videoInputTypeProvider.getVideoInputType(ECameraTarget::MAX_CAMERAS),
              QCARCAM_INPUT_MAX);
}

TEST_F(VideoInputTypeProviderTest, dynamicObject)
{
    std::unique_ptr<VideoInputTypeProvider> videoInputTypeProvider =
        std::make_unique<VideoInputTypeProvider>(CamType::CT_NOCAM);
    EXPECT_EQ(videoInputTypeProvider->getVideoInputType(ECameraTarget::MainCam),
              QCARCAM_INPUT_TYPE_EXT_REAR);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
