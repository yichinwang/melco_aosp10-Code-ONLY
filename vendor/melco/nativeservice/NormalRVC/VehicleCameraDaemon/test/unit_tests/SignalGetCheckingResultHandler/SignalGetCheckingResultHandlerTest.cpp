/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include <thread>

#include "ConfigProvider/MockICameraTypeProvider.h"
#include "DTC/VideoInputChecker/MockICameraVideoInputChecker.h"

#include "DiagService/SignalGetCheckingResultHandler.h"

using std::array;
using std::thread;
using std::vector;
using std::this_thread::sleep_for;

using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const array<uint8_t, DIAG_COMMAND_SIZE> SIGNAL_GET_CHECKING_COMMAND{{0x31, 0x03, 0x03, 0x12}};

const vector<uint8_t> CAMERA_SIGNAL_DETECTION_POSITIVE_RESPONSE_RESULTS{0x71, 0x03, 0x03, 0x12,
                                                                        0x01, 0x02, 0x02};
const vector<uint8_t> CAMERA_SIGNAL_DETECTION_NEGATIVE_RESPONSE_RESULTS{0x71, 0x03, 0x03, 0x12,
                                                                        0x00, 0x02, 0x02};
}  // namespace

class SignalGetCheckingResultHandlerTest : public ::testing::Test {
protected:
    std::shared_ptr<MockICameraVideoInputChecker> mVideoInputChecker{
        std::make_shared<MockICameraVideoInputChecker>()};
    MockICameraTypeProvider mCameraTypeProvider;

    SignalGetCheckingResultHandler mSignalGetCheckingResultHandler{mVideoInputChecker,
                                                                   mCameraTypeProvider};
};

TEST_F(SignalGetCheckingResultHandlerTest, get_command_test)
{
    EXPECT_EQ(mSignalGetCheckingResultHandler.getCommand(), SIGNAL_GET_CHECKING_COMMAND);
}

TEST_F(SignalGetCheckingResultHandlerTest, wrong_camera_type_test)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).Times(1).WillOnce(Return(CamType::CT_NOCAM));

    EXPECT_EQ(mSignalGetCheckingResultHandler.process({}),
              CAMERA_SIGNAL_DETECTION_NEGATIVE_RESPONSE_RESULTS);
}

TEST_F(SignalGetCheckingResultHandlerTest, video_signal_unavailable_test)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).Times(1).WillOnce(Return(CamType::CT_ARVC));

    EXPECT_CALL(*mVideoInputChecker, getCameraVideoInputStatus(ECameraTarget::MainCam))
        .WillOnce(Return(VideoInputStatus::UNAVAILABLE));

    EXPECT_EQ(mSignalGetCheckingResultHandler.process({}),
              CAMERA_SIGNAL_DETECTION_NEGATIVE_RESPONSE_RESULTS);
}

TEST_F(SignalGetCheckingResultHandlerTest, camera_is_already_started_test)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).Times(1).WillOnce(Return(CamType::CT_ARVC));

    EXPECT_CALL(*mVideoInputChecker, getCameraVideoInputStatus(ECameraTarget::MainCam))
        .WillOnce(Return(VideoInputStatus::AVAILABLE));

    mSignalGetCheckingResultHandler.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraImageShown, ECameraTarget::MainCam));
    EXPECT_EQ(mSignalGetCheckingResultHandler.process({}),
              CAMERA_SIGNAL_DETECTION_POSITIVE_RESPONSE_RESULTS);
}

TEST_F(SignalGetCheckingResultHandlerTest, DISABLED_camera_start_timeout_test)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).Times(1).WillOnce(Return(CamType::CT_ARVC));

    EXPECT_CALL(*mVideoInputChecker, getCameraVideoInputStatus(ECameraTarget::MainCam))
        .WillOnce(Return(VideoInputStatus::AVAILABLE));

    mSignalGetCheckingResultHandler.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraImageHidden, ECameraTarget::MainCam));

    EXPECT_EQ(mSignalGetCheckingResultHandler.process({}),
              CAMERA_SIGNAL_DETECTION_NEGATIVE_RESPONSE_RESULTS);
}

TEST_F(SignalGetCheckingResultHandlerTest, DISABLED_wrong_status_of_camera_startup_test)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).Times(1).WillOnce(Return(CamType::CT_ARVC));

    EXPECT_CALL(*mVideoInputChecker, getCameraVideoInputStatus(ECameraTarget::MainCam))
        .WillOnce(Return(VideoInputStatus::AVAILABLE));

    mSignalGetCheckingResultHandler.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraImageHidden, ECameraTarget::MainCam));

    thread thrd([this]() {
        sleep_for(std::chrono::seconds(2));
        mSignalGetCheckingResultHandler.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraActivated, ECameraTarget::MainCam));
    });

    EXPECT_EQ(mSignalGetCheckingResultHandler.process({}),
              CAMERA_SIGNAL_DETECTION_NEGATIVE_RESPONSE_RESULTS);

    thrd.join();
}

TEST_F(SignalGetCheckingResultHandlerTest, DISABLED_camera_start_test)
{
    EXPECT_CALL(mCameraTypeProvider, getCameraType()).Times(1).WillOnce(Return(CamType::CT_ARVC));

    EXPECT_CALL(*mVideoInputChecker, getCameraVideoInputStatus(ECameraTarget::MainCam))
        .WillOnce(Return(VideoInputStatus::AVAILABLE));

    mSignalGetCheckingResultHandler.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraImageHidden, ECameraTarget::MainCam));

    thread thrd([this]() {
        sleep_for(std::chrono::seconds(2));
        mSignalGetCheckingResultHandler.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraImageShown, ECameraTarget::MainCam));
    });

    EXPECT_EQ(mSignalGetCheckingResultHandler.process({}),
              CAMERA_SIGNAL_DETECTION_POSITIVE_RESPONSE_RESULTS);

    thrd.join();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
