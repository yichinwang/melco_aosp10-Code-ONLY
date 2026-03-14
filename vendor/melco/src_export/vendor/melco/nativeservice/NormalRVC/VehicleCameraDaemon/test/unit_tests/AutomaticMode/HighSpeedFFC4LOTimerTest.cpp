/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AutomaticMode/HighSpeedFFC4LOTimer.h"
#include "AutomaticMode/EFFC4LO.h"
#include "AutomaticMode/MockIHighSpeedTimerListener.h"
#include "Base/CameraDaemonConstants.h"
#include "Base/Dispatcher/MockIDispatcher.h"
#include "Base/Dispatcher/MockIDispatcherFactory.h"
#include "Base/MockIChecker.h"
#include "Camera/CameraControl/MockICameraModeContext.h"

#include <gtest/gtest.h>
#include <thread>

using std::chrono::duration_cast;
using testing::AnyNumber;
using testing::ByMove;
using testing::Return;
using std::chrono_literals::operator""s;
using std::chrono_literals::operator""us;

namespace {
const unsigned STOP_CAMERA_SPEED{128};                              // 12.8 km/h
const unsigned STOP_CAMERA_SPEED_SIG{STOP_CAMERA_SPEED * 16 / 10};  // 12.8 km/h
const std::chrono::microseconds STOP_CAMERA_DELAY{10s};

const unsigned EXCEEDING_SPEED{200};                            // 20 km/h
const unsigned EXCEEDING_SPEED_SIG{EXCEEDING_SPEED * 16 / 10};  // 20 km/h
const unsigned WORKING_SPEED{50};                               // 5 km/h
const unsigned WORKING_SPEED_SIG{WORKING_SPEED * 16 / 10};      // 5 km/h
}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HighSpeedFFC4LOTimerTest : public testing::Test {
protected:
    void SetUp() override
    {
        initializeDispatcher();

        initializeHighSpeedFFC4LOTimer();
        EXPECT_CALL(*mDispatcher, RunAsync(STOP_CAMERA_DELAY, _)).Times(AnyNumber());
        EXPECT_CALL(*mDispatcher, RemoveAsyncTask(_)).Times(AnyNumber());
    }

    void initializeDispatcher()
    {
        mDispatcher = std::make_shared<MockIDispatcher>();
        mDispatcher->delegateCalls();
    }

    void initializeHighSpeedFFC4LOTimer()
    {
        mHighSpeedFFC4LOTimer = std::make_unique<HighSpeedFFC4LOTimer>(
            mDispatcher, mSpeedChecker, STOP_CAMERA_DELAY, mCameraModeContext);
    }

    std::shared_ptr<MockIDispatcher> mDispatcher;
    std::shared_ptr<MockICameraModeContext> mCameraModeContext{
        std::make_shared<MockICameraModeContext>()};
    MockIHighSpeedTimerListener mListener;
    std::shared_ptr<MockIChecker<SpeedData>> mSpeedChecker{
        std::make_shared<MockIChecker<SpeedData>>()};

    std::unique_ptr<HighSpeedFFC4LOTimer> mHighSpeedFFC4LOTimer;
};

TEST_F(HighSpeedFFC4LOTimerTest, StopBySpeedExceeding)
{
    EXPECT_CALL(mListener, onTimerExpired());

    mHighSpeedFFC4LOTimer->addListener(mListener);
    mHighSpeedFFC4LOTimer->onCameraImageShown(ECameraTarget::MainCam);

    EXPECT_CALL(*mSpeedChecker, compare(SpeedData{EXCEEDING_SPEED, EXCEEDING_SPEED_SIG}))
        .WillOnce(Return(true));

    mHighSpeedFFC4LOTimer->onSpeed({EXCEEDING_SPEED, EXCEEDING_SPEED_SIG});
    mDispatcher->run();
}

TEST_F(HighSpeedFFC4LOTimerTest, DontStopBySpeedExceedingWhenFFC4LO)
{
    EXPECT_CALL(mListener, onTimerExpired()).Times(0);

    mHighSpeedFFC4LOTimer->addListener(mListener);
    mHighSpeedFFC4LOTimer->onCameraImageShown(ECameraTarget::MainCam);
    mHighSpeedFFC4LOTimer->onFFCViewAWD4LOStatusChanged(EFFC4LO::FFC4LO);

    EXPECT_CALL(*mSpeedChecker, compare(_)).Times(0);

    mHighSpeedFFC4LOTimer->onSpeed({EXCEEDING_SPEED, EXCEEDING_SPEED_SIG});
    mDispatcher->run();
}

TEST_F(HighSpeedFFC4LOTimerTest, StopTimerWhenFFC4LO)
{
    EXPECT_CALL(mListener, onTimerExpired()).Times(0);

    mHighSpeedFFC4LOTimer->addListener(mListener);
    mHighSpeedFFC4LOTimer->onCameraImageShown(ECameraTarget::MainCam);

    EXPECT_CALL(*mSpeedChecker, compare(SpeedData{EXCEEDING_SPEED, EXCEEDING_SPEED_SIG}))
        .WillOnce(Return(true));

    mHighSpeedFFC4LOTimer->onSpeed({EXCEEDING_SPEED, EXCEEDING_SPEED_SIG});
    mHighSpeedFFC4LOTimer->onFFCViewAWD4LOStatusChanged(EFFC4LO::FFC4LO);
    mDispatcher->run();
}

TEST_F(HighSpeedFFC4LOTimerTest, RestartTimerAfterFFC4LOandHighSpeed)
{
    EXPECT_CALL(mListener, onTimerExpired());

    mHighSpeedFFC4LOTimer->addListener(mListener);
    mHighSpeedFFC4LOTimer->onCameraImageShown(ECameraTarget::MainCam);

    EXPECT_CALL(*mSpeedChecker, compare(SpeedData{EXCEEDING_SPEED, EXCEEDING_SPEED_SIG}))
        .Times(2)
        .WillRepeatedly(Return(true));

    mHighSpeedFFC4LOTimer->onSpeed({EXCEEDING_SPEED, EXCEEDING_SPEED_SIG});
    mHighSpeedFFC4LOTimer->onFFCViewAWD4LOStatusChanged(EFFC4LO::FFC4LO);
    mHighSpeedFFC4LOTimer->onFFCViewAWD4LOStatusChanged(EFFC4LO::FFCNon4LO);
    mDispatcher->run();
}

TEST_F(HighSpeedFFC4LOTimerTest, DontRestartTimerAfterFFC4LOandLowSpeed)
{
    EXPECT_CALL(mListener, onTimerExpired()).Times(0);

    mHighSpeedFFC4LOTimer->addListener(mListener);
    mHighSpeedFFC4LOTimer->onCameraImageShown(ECameraTarget::MainCam);

    EXPECT_CALL(*mSpeedChecker, compare(SpeedData{EXCEEDING_SPEED, EXCEEDING_SPEED_SIG}))
        .WillOnce(Return(true));

    mHighSpeedFFC4LOTimer->onSpeed({EXCEEDING_SPEED, EXCEEDING_SPEED_SIG});
    mHighSpeedFFC4LOTimer->onFFCViewAWD4LOStatusChanged(EFFC4LO::FFC4LO);

    EXPECT_CALL(*mSpeedChecker, compare(SpeedData{WORKING_SPEED, WORKING_SPEED_SIG}))
        .WillOnce(Return(false));

    mHighSpeedFFC4LOTimer->onSpeed({WORKING_SPEED, WORKING_SPEED_SIG});
    mHighSpeedFFC4LOTimer->onFFCViewAWD4LOStatusChanged(EFFC4LO::FFCNon4LO);
    mDispatcher->run();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
