/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>
#include <thread>

#include "Camera/CameraControl/MockICameraActor.h"
#include "ConfigProvider/MockICameraTypeProvider.h"

#include "Camera/EventQueue/EventTypes/InternalCameraEvent.h"
#include "DiagService/SignalStartCheckingHandler.h"

using std::vector;

using ::testing::Return;
using namespace std::chrono_literals;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const vector<uint8_t> CORRECT_PAYLOAD{0x04};
const vector<uint8_t> WRONG_PAYLOAD{0x00};
}  // namespace

class SignalStartCheckingHandlerTest : public ::testing::Test {
protected:
    void SetUp() override { ASSERT_TRUE(mCamera); }
    std::shared_ptr<MockICameraActor> mCamera{new MockICameraActor};
    MockICameraTypeProvider mCameraTypeProvider;

    SignalStartCheckingHandler mSignalStartCheckingHandler{mCamera, mCameraTypeProvider};
};

TEST_F(SignalStartCheckingHandlerTest, get_command_test)
{
    EXPECT_EQ(mSignalStartCheckingHandler.getCommand(), SIGNAL_START_CHECKING_COMMAND);
}

TEST_F(SignalStartCheckingHandlerTest, wrong_camera_type_test)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_NOCAM));

    EXPECT_EQ(mSignalStartCheckingHandler.process({}), CAMERA_SIGNAL_DETECTION_NEGATIVE_RESPONSE);
}

TEST_F(SignalStartCheckingHandlerTest, empty_payload_test)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_ARVC));

    EXPECT_EQ(mSignalStartCheckingHandler.process({}), CAMERA_SIGNAL_DETECTION_NEGATIVE_RESPONSE);
}

TEST_F(SignalStartCheckingHandlerTest, wrong_payload_test)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_ARVC));

    EXPECT_EQ(mSignalStartCheckingHandler.process(WRONG_PAYLOAD),
              CAMERA_SIGNAL_DETECTION_OUT_OF_RANGE_NEGATIVE_RESPONSE);
}

TEST_F(SignalStartCheckingHandlerTest, DISABLED_camera_start_success)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_ARVC));
    EXPECT_CALL(*mCamera, enable()).WillOnce(Return(true));

    std::thread t{[& handler = mSignalStartCheckingHandler] {
        std::this_thread::sleep_for(50ms);
        handler.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));
    }};

    EXPECT_EQ(mSignalStartCheckingHandler.process(CORRECT_PAYLOAD),
              CAMERA_SIGNAL_DETECTION_POSITIVE_RESPONSE_START);

    t.join();
}

TEST_F(SignalStartCheckingHandlerTest, camera_already_started_successful_enable)
{
    mSignalStartCheckingHandler.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));

    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_ARVC));
    EXPECT_CALL(*mCamera, enable()).WillOnce(Return(true));

    EXPECT_EQ(mSignalStartCheckingHandler.process(CORRECT_PAYLOAD),
              CAMERA_SIGNAL_DETECTION_POSITIVE_RESPONSE_START);
}

TEST_F(SignalStartCheckingHandlerTest, camera_start_enable_fails)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_ARVC));
    EXPECT_CALL(*mCamera, enable()).WillOnce(Return(false));

    EXPECT_EQ(mSignalStartCheckingHandler.process(CORRECT_PAYLOAD),
              CAMERA_SIGNAL_DETECTION_NEGATIVE_RESPONSE);
}

TEST_F(SignalStartCheckingHandlerTest, DISABLED_camera_start_no_event)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_ARVC));
    EXPECT_CALL(*mCamera, enable()).WillOnce(Return(true));

    EXPECT_EQ(mSignalStartCheckingHandler.process(CORRECT_PAYLOAD),
              CAMERA_SIGNAL_DETECTION_NEGATIVE_RESPONSE);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
