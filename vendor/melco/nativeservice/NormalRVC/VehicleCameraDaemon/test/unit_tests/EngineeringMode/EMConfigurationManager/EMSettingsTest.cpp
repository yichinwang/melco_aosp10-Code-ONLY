/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EngineeringMode/EMConfigurationManager/EMSettings.h"
#include "EngineeringMode/EMConfiguration/CameraParameters.h"
#include "EngineeringMode/DisplayControl/MockIDisplayControl.h"
#include <gtest/gtest.h>

namespace {
const std::string CAMERA_NAME = "HDCamera";
const int WIDTH = 1280;
const int HEIGHT = 720;
}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using ::testing::_;

class EMSettingsTest : public ::testing::Test {
protected:
    CameraParameters mCamParams{HEIGHT, WIDTH, CAMERA_NAME};
    std::shared_ptr<IDisplayControl> mMockIDisplayControl = std::make_shared<MockIDisplayControl>();

    EMSettings mSettings{mCamParams, mMockIDisplayControl};
};

TEST_F(EMSettingsTest, getCameraParameters)
{
    auto camParams = mSettings.getCameraParameters();

    EXPECT_EQ(camParams.mHeight, HEIGHT);
    EXPECT_EQ(camParams.mWidth, WIDTH);
    EXPECT_EQ(camParams.mName, CAMERA_NAME);
}

TEST_F(EMSettingsTest, getDisplayControl)
{
    EXPECT_EQ(mMockIDisplayControl, mSettings.getDisplayControl());
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
