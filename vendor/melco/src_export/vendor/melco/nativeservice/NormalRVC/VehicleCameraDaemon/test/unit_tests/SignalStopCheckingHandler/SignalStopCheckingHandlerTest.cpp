/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>
#include <thread>

#include "Camera/CameraControl/MockICameraActor.h"
#include "ConfigProvider/MockICameraTypeProvider.h"

#include "DiagService/SignalStopCheckingHandler.h"

using ::testing::Return;
using namespace std::chrono_literals;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class SignalStopCheckingHandlerTest : public ::testing::Test {
protected:
    void SetUp() override { ASSERT_TRUE(mCamera); }
    std::shared_ptr<MockICameraActor> mCamera{new MockICameraActor};
    MockICameraTypeProvider mCameraTypeProvider;

    SignalStopCheckingHandler mSignalStopCheckingHandler{mCamera, mCameraTypeProvider};
};

TEST_F(SignalStopCheckingHandlerTest, get_command_test)
{
    EXPECT_EQ(mSignalStopCheckingHandler.getCommand(), SIGNAL_STOP_CHECKING_COMMAND);
}

TEST_F(SignalStopCheckingHandlerTest, wrong_camera_type_test)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_NOCAM));

    EXPECT_EQ(mSignalStopCheckingHandler.process({}), CAMERA_SIGNAL_DETECTION_NEGATIVE_RESPONSE);
}

TEST_F(SignalStopCheckingHandlerTest, DISABLED_camera_is_stopped_successfully)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_ARVC));
    EXPECT_CALL(*mCamera, disable()).WillOnce(Return(true));

    std::thread t{[& handler = mSignalStopCheckingHandler] {
        std::this_thread::sleep_for(50ms);
        handler.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStopped, ECameraTarget::MainCam));
    }};

    EXPECT_EQ(mSignalStopCheckingHandler.process({}),
              CAMERA_SIGNAL_DETECTION_POSITIVE_RESPONSE_STOP);

    t.join();
}

TEST_F(SignalStopCheckingHandlerTest, camera_already_stopped_successful_disable)
{
    mSignalStopCheckingHandler.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStopped, ECameraTarget::MainCam));

    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_ARVC));
    EXPECT_CALL(*mCamera, disable()).WillOnce(Return(true));

    EXPECT_EQ(mSignalStopCheckingHandler.process({}),
              CAMERA_SIGNAL_DETECTION_POSITIVE_RESPONSE_STOP);
}

TEST_F(SignalStopCheckingHandlerTest, camera_stop_disable_fails)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_ARVC));
    EXPECT_CALL(*mCamera, disable()).WillOnce(Return(false));

    EXPECT_EQ(mSignalStopCheckingHandler.process({}), CAMERA_SIGNAL_DETECTION_NEGATIVE_RESPONSE);
}

TEST_F(SignalStopCheckingHandlerTest, DISABLED_camera_stop_no_event)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_ARVC));
    EXPECT_CALL(*mCamera, disable()).WillOnce(Return(true));

    EXPECT_EQ(mSignalStopCheckingHandler.process({}), CAMERA_SIGNAL_DETECTION_NEGATIVE_RESPONSE);
}
}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
