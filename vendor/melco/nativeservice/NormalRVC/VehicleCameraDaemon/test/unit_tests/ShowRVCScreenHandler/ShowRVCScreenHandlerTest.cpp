/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>
#include <thread>

#include "Camera/CameraControl/MockICameraActor.h"
#include "ConfigProvider/MockICameraTypeProvider.h"

#include "DiagService/ShowRVCScreenHandler.h"

using ::testing::Return;
using namespace std::chrono_literals;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const std::vector<uint8_t> CORRECT_PAYLOAD{0x01};
const std::vector<uint8_t> WRONG_PAYLOAD{0x00};
}  // namespace

class ShowRVCScreenHandlerTest : public ::testing::Test {
protected:
    void SetUp() override { ASSERT_TRUE(mCamera); }
    std::shared_ptr<MockICameraActor> mCamera{new MockICameraActor};
    MockICameraTypeProvider mCameraTypeProvider;

    ShowRVCScreenHandler mShowRVCScreenHandler{mCamera, mCameraTypeProvider};
};

TEST_F(ShowRVCScreenHandlerTest, get_command_test)
{
    EXPECT_EQ(mShowRVCScreenHandler.getCommand(), SHOW_RVC_SCREEN_COMMAND);
}

TEST_F(ShowRVCScreenHandlerTest, wrong_camera_type_test)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_NOCAM));

    EXPECT_EQ(mShowRVCScreenHandler.process({}), INPUT_VIDEO_SETTINGS_NEGATIVE_RESPONSE);
}

TEST_F(ShowRVCScreenHandlerTest, empty_payload_test)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_ARVC));

    EXPECT_EQ(mShowRVCScreenHandler.process({}), INPUT_VIDEO_SETTINGS_NEGATIVE_RESPONSE);
}

TEST_F(ShowRVCScreenHandlerTest, wrong_payload_test)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_ARVC));

    EXPECT_EQ(mShowRVCScreenHandler.process(WRONG_PAYLOAD), INPUT_VIDEO_SETTINGS_NEGATIVE_RESPONSE);
}

TEST_F(ShowRVCScreenHandlerTest, DISABLED_camera_start_success)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_ARVC));
    EXPECT_CALL(*mCamera, enable()).WillOnce(Return(true));

    std::thread t{[& handler = mShowRVCScreenHandler] {
        std::this_thread::sleep_for(50ms);
        handler.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));
    }};

    EXPECT_EQ(mShowRVCScreenHandler.process(CORRECT_PAYLOAD),
              INPUT_VIDEO_SETTINGS_POSITIVE_RESPONSE_SHOW);

    t.join();
}

TEST_F(ShowRVCScreenHandlerTest, camera_already_started_successful_enable)
{
    mShowRVCScreenHandler.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));

    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_ARVC));
    EXPECT_CALL(*mCamera, enable()).WillOnce(Return(true));

    EXPECT_EQ(mShowRVCScreenHandler.process(CORRECT_PAYLOAD),
              INPUT_VIDEO_SETTINGS_POSITIVE_RESPONSE_SHOW);
}

TEST_F(ShowRVCScreenHandlerTest, camera_start_enable_fails)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_ARVC));
    EXPECT_CALL(*mCamera, enable()).WillOnce(Return(false));

    EXPECT_EQ(mShowRVCScreenHandler.process(CORRECT_PAYLOAD),
              INPUT_VIDEO_SETTINGS_NEGATIVE_RESPONSE);
}

TEST_F(ShowRVCScreenHandlerTest, DISABLED_camera_start_no_event)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_ARVC));
    EXPECT_CALL(*mCamera, enable()).WillOnce(Return(true));

    EXPECT_EQ(mShowRVCScreenHandler.process(CORRECT_PAYLOAD),
              INPUT_VIDEO_SETTINGS_NEGATIVE_RESPONSE);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
