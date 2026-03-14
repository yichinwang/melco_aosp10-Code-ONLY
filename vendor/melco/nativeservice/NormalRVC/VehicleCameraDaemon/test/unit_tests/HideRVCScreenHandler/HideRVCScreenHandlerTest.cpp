/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>
#include <thread>

#include "Camera/CameraControl/MockICameraActor.h"
#include "ConfigProvider/MockICameraTypeProvider.h"

#include "DiagService/HideRVCScreenHandler.h"

using ::testing::Return;
using namespace std::chrono_literals;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HideRVCScreenHandlerTest : public ::testing::Test {
protected:
    void SetUp() override { ASSERT_TRUE(mCamera); }
    std::shared_ptr<MockICameraActor> mCamera{new MockICameraActor};
    MockICameraTypeProvider mCameraTypeProvider;

    HideRVCScreenHandler mHideRVCScreenHandler{mCamera, mCameraTypeProvider};
};

TEST_F(HideRVCScreenHandlerTest, get_command_test)
{
    EXPECT_EQ(mHideRVCScreenHandler.getCommand(), HIDE_RVC_SCREEN_COMMAND);
}

TEST_F(HideRVCScreenHandlerTest, wrong_camera_type_test)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_NOCAM));

    EXPECT_EQ(mHideRVCScreenHandler.process({}), INPUT_VIDEO_SETTINGS_NEGATIVE_RESPONSE);
}

TEST_F(HideRVCScreenHandlerTest, DISABLED_camera_is_stopped_successfully)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_ARVC));
    EXPECT_CALL(*mCamera, disable()).WillOnce(Return(true));

    std::thread t{[& handler = mHideRVCScreenHandler] {
        std::this_thread::sleep_for(50ms);
        handler.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStopped, ECameraTarget::MainCam));
    }};

    EXPECT_EQ(mHideRVCScreenHandler.process({}), INPUT_VIDEO_SETTINGS_POSITIVE_RESPONSE_HIDE);

    t.join();
}

TEST_F(HideRVCScreenHandlerTest, camera_already_stopped_successful_disable)
{
    mHideRVCScreenHandler.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStopped, ECameraTarget::MainCam));

    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_ARVC));
    EXPECT_CALL(*mCamera, disable()).WillOnce(Return(true));

    EXPECT_EQ(mHideRVCScreenHandler.process({}), INPUT_VIDEO_SETTINGS_POSITIVE_RESPONSE_HIDE);
}

TEST_F(HideRVCScreenHandlerTest, camera_stop_disable_fails)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_ARVC));
    EXPECT_CALL(*mCamera, disable()).WillOnce(Return(false));

    EXPECT_EQ(mHideRVCScreenHandler.process({}), INPUT_VIDEO_SETTINGS_NEGATIVE_RESPONSE);
}

TEST_F(HideRVCScreenHandlerTest, DISABLED_camera_stop_no_event)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_ARVC));
    EXPECT_CALL(*mCamera, disable()).WillOnce(Return(true));

    EXPECT_EQ(mHideRVCScreenHandler.process({}), INPUT_VIDEO_SETTINGS_NEGATIVE_RESPONSE);
}
}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
