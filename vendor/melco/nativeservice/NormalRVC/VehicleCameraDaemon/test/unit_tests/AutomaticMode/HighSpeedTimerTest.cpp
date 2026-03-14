/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AutomaticMode/HighSpeedTimer.h"
#include "AutomaticMode/MockIHighSpeedTimerListener.h"
#include "Base/CameraDaemonConstants.h"
#include "Base/Dispatcher/MockIDispatcher.h"
#include "Base/Dispatcher/MockIDispatcherFactory.h"
#include "Base/MockIChecker.h"
#include "Camera/CameraControl/MockICameraModeContext.h"

#include <gtest/gtest.h>
#include <thread>

using std::chrono::duration_cast;
using testing::_;
using testing::ByMove;
using testing::Return;
using std::chrono_literals::operator""s;
using std::chrono_literals::operator""us;

namespace {
const std::chrono::microseconds STOP_CAMERA_DELAY{10s};

const unsigned EXCEEDING_SPEED{200};  // 20 km/h
const unsigned WORKING_SPEED{50};     // 5 km/h
}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HighSpeedTimerTest : public testing::Test {
protected:
    void initializeDispatcher()
    {
        mDispatcher = std::make_shared<MockIDispatcher>();
        mDispatcher->delegateCalls();
    }

    void initializeValidHighSpeedTimer()
    {
        initializeDispatcher();
        mHighSpeedTimer = std::make_unique<HighSpeedTimer>(mDispatcher, mSpeedChecker,
                                                           STOP_CAMERA_DELAY, mCameraModeContext);
    }

    void initializeInvalidHighSpeedTimer()
    {
        mHighSpeedTimer = std::make_unique<HighSpeedTimer>(mDispatcher, mSpeedChecker,
                                                           STOP_CAMERA_DELAY, mCameraModeContext);
    }

    std::shared_ptr<MockIDispatcher> mDispatcher;
    std::shared_ptr<MockICameraModeContext> mCameraModeContext{
        std::make_shared<MockICameraModeContext>()};
    MockIHighSpeedTimerListener mListener;
    std::shared_ptr<MockIChecker<SpeedData>> mSpeedChecker{
        std::make_shared<MockIChecker<SpeedData>>()};

    std::unique_ptr<HighSpeedTimer> mHighSpeedTimer;
};

TEST_F(HighSpeedTimerTest, StopBySpeedExceeding)
{
    initializeValidHighSpeedTimer();
    EXPECT_CALL(*mDispatcher, RunAsync(STOP_CAMERA_DELAY, _));
    EXPECT_CALL(mListener, onTimerExpired());

    mHighSpeedTimer->addListener(mListener);
    mHighSpeedTimer->onCameraImageShown(ECameraTarget::MainCam);

    EXPECT_CALL(*mSpeedChecker, compare(SpeedData{EXCEEDING_SPEED, VEHICLE_SPEED_VSO_SNA_VALUE}))
        .WillOnce(Return(true));

    mHighSpeedTimer->onSpeed({EXCEEDING_SPEED, VEHICLE_SPEED_VSO_SNA_VALUE});
    mDispatcher->run();
}

TEST_F(HighSpeedTimerTest, CheckDoubleStopBySpeedExceeding)
{
    initializeValidHighSpeedTimer();
    EXPECT_CALL(*mDispatcher, RunAsync(STOP_CAMERA_DELAY, _));
    EXPECT_CALL(mListener, onTimerExpired());

    mHighSpeedTimer->addListener(mListener);
    mHighSpeedTimer->onCameraImageShown(ECameraTarget::MainCam);

    EXPECT_CALL(*mSpeedChecker, compare(SpeedData{EXCEEDING_SPEED, VEHICLE_SPEED_VSO_SNA_VALUE}))
        .WillOnce(Return(true));

    mHighSpeedTimer->onSpeed({EXCEEDING_SPEED, VEHICLE_SPEED_VSO_SNA_VALUE});

    EXPECT_CALL(*mSpeedChecker,
                compare(SpeedData{EXCEEDING_SPEED + 1, VEHICLE_SPEED_VSO_SNA_VALUE}))
        .WillOnce(Return(true));

    mHighSpeedTimer->onSpeed({EXCEEDING_SPEED + 1, VEHICLE_SPEED_VSO_SNA_VALUE});

    mDispatcher->run();
}

TEST_F(HighSpeedTimerTest, InterruptStopBySpeedExceeding)
{
    initializeValidHighSpeedTimer();
    EXPECT_CALL(*mDispatcher, RunAsync(STOP_CAMERA_DELAY, _));
    EXPECT_CALL(*mDispatcher, RemoveAsyncTask(_));
    EXPECT_CALL(mListener, onTimerExpired()).Times(0);

    mHighSpeedTimer->addListener(mListener);
    mHighSpeedTimer->onCameraImageShown(ECameraTarget::MainCam);

    EXPECT_CALL(*mSpeedChecker, compare(SpeedData{EXCEEDING_SPEED, VEHICLE_SPEED_VSO_SNA_VALUE}))
        .WillOnce(Return(true));

    mHighSpeedTimer->onSpeed({EXCEEDING_SPEED, VEHICLE_SPEED_VSO_SNA_VALUE});

    EXPECT_CALL(*mSpeedChecker, compare(SpeedData{WORKING_SPEED, VEHICLE_SPEED_VSO_SNA_VALUE}))
        .WillOnce(Return(false));

    mHighSpeedTimer->onSpeed({WORKING_SPEED, VEHICLE_SPEED_VSO_SNA_VALUE});

    mDispatcher->run();
}

TEST_F(HighSpeedTimerTest, InterruptStopWithNoImageShown)
{
    initializeValidHighSpeedTimer();
    EXPECT_CALL(*mDispatcher, RunAsync(STOP_CAMERA_DELAY, _));
    EXPECT_CALL(*mDispatcher, RemoveAsyncTask(_));
    EXPECT_CALL(mListener, onTimerExpired()).Times(0);

    mHighSpeedTimer->addListener(mListener);
    mHighSpeedTimer->onCameraImageShown(ECameraTarget::MainCam);

    EXPECT_CALL(*mSpeedChecker, compare(SpeedData{EXCEEDING_SPEED, VEHICLE_SPEED_VSO_SNA_VALUE}))
        .Times(2)
        .WillRepeatedly(Return(true));

    mHighSpeedTimer->onSpeed({EXCEEDING_SPEED, VEHICLE_SPEED_VSO_SNA_VALUE});
    mHighSpeedTimer->onCameraImageShown(ECameraTarget::NONE);
    mDispatcher->run();
}

TEST_F(HighSpeedTimerTest, StopFailedDisptacherIsNull)
{
    initializeInvalidHighSpeedTimer();
    EXPECT_CALL(mListener, onTimerExpired()).Times(0);

    mHighSpeedTimer->addListener(mListener);
    mHighSpeedTimer->onCameraImageShown(ECameraTarget::MainCam);

    EXPECT_CALL(*mSpeedChecker, compare(SpeedData{EXCEEDING_SPEED, VEHICLE_SPEED_VSO_SNA_VALUE}))
        .WillOnce(Return(true));

    mHighSpeedTimer->onSpeed({EXCEEDING_SPEED, VEHICLE_SPEED_VSO_SNA_VALUE});
}

TEST_F(HighSpeedTimerTest, StopFailedUnknownSpeed)
{
    initializeValidHighSpeedTimer();
    EXPECT_CALL(mListener, onTimerExpired()).Times(0);

    mHighSpeedTimer->addListener(mListener);
    mHighSpeedTimer->onCameraImageShown(ECameraTarget::MainCam);

    EXPECT_CALL(*mSpeedChecker,
                compare(SpeedData{VEHICLE_SPEED_UNKNOWN, VEHICLE_SPEED_VSO_SNA_VALUE}))
        .WillOnce(Return(false));

    mHighSpeedTimer->onSpeed({VEHICLE_SPEED_UNKNOWN, VEHICLE_SPEED_VSO_SNA_VALUE});
}

TEST_F(HighSpeedTimerTest, StopBySpeedExceedingDobleStopSameSpeed)
{
    initializeValidHighSpeedTimer();
    EXPECT_CALL(*mDispatcher, RunAsync(STOP_CAMERA_DELAY, _));
    EXPECT_CALL(mListener, onTimerExpired());

    mHighSpeedTimer->addListener(mListener);
    mHighSpeedTimer->onCameraImageShown(ECameraTarget::MainCam);

    EXPECT_CALL(*mSpeedChecker, compare(SpeedData{EXCEEDING_SPEED, VEHICLE_SPEED_VSO_SNA_VALUE}))
        .WillOnce(Return(true));

    mHighSpeedTimer->onSpeed({EXCEEDING_SPEED, VEHICLE_SPEED_VSO_SNA_VALUE});
    mDispatcher->run();
    mHighSpeedTimer->onSpeed({EXCEEDING_SPEED, VEHICLE_SPEED_VSO_SNA_VALUE});
    mDispatcher->run();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
