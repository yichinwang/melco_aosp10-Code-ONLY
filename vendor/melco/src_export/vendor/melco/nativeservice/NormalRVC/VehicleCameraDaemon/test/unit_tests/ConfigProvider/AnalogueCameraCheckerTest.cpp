/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/AnalogueCameraChecker.h"
#include "ConfigProvider/MockICameraTypeProvider.h"
#include <gtest/gtest.h>

using ::testing::Return;

namespace com::mitsubishielectric::ahu::normalrvc {

class AnalogueCameraCheckerTest : public ::testing::Test {
protected:
    MockICameraTypeProvider mCameraTypeProvider;
};

TEST_F(AnalogueCameraCheckerTest, main_camera_analogue)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_ARVC));

    auto mAnalogueCameraChecker = std::make_unique<AnalogueCameraChecker>(mCameraTypeProvider);

    EXPECT_TRUE(mAnalogueCameraChecker->check(ECameraTarget::MainCam));
}

TEST_F(AnalogueCameraCheckerTest, main_camera_digital)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_DRVC));

    auto mAnalogueCameraChecker = std::make_unique<AnalogueCameraChecker>(mCameraTypeProvider);

    EXPECT_FALSE(mAnalogueCameraChecker->check(ECameraTarget::MainCam));
}

TEST_F(AnalogueCameraCheckerTest, sub1_camera)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_DRVC));

    auto mAnalogueCameraChecker = std::make_unique<AnalogueCameraChecker>(mCameraTypeProvider);

    EXPECT_TRUE(mAnalogueCameraChecker->check(ECameraTarget::OptionCam1));
}

TEST_F(AnalogueCameraCheckerTest, sub2_camera)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_DRVC));

    auto mAnalogueCameraChecker = std::make_unique<AnalogueCameraChecker>(mCameraTypeProvider);

    EXPECT_TRUE(mAnalogueCameraChecker->check(ECameraTarget::OptionCam2));
}

TEST_F(AnalogueCameraCheckerTest, none_camera)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_DRVC));

    auto mAnalogueCameraChecker = std::make_unique<AnalogueCameraChecker>(mCameraTypeProvider);

    EXPECT_FALSE(mAnalogueCameraChecker->check(ECameraTarget::NONE));
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
