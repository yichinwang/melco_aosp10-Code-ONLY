/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "Camera/CameraControl/CameraControl.h"
#include "Camera/ECameraTarget.h"
#include "Camera/EventQueue/EventTypes/CameraRequest.h"
#include "Camera/EventQueue/MockIEventQueue.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using ::testing::Return;

class CameraControlTest : public ::testing::Test {
protected:
    std::shared_ptr<MockIEventQueue<CameraRequest>> mCameraRequestQueue =
        std::make_shared<MockIEventQueue<CameraRequest>>();

    CameraControl mControl{ECameraTarget::MainCam, mCameraRequestQueue};

    ECameraTarget mCameraAny{ECameraTarget::MainCam};
};

TEST_F(CameraControlTest, start_success)
{
    EXPECT_CALL(*mCameraRequestQueue,
                putEvent(CameraRequest(ECameraRequests::ECameraStart, mCameraAny)));

    mControl.start();
}

TEST_F(CameraControlTest, stop_success)
{
    EXPECT_CALL(*mCameraRequestQueue,
                putEvent(CameraRequest(ECameraRequests::ECameraStop, mCameraAny)));

    mControl.stop();
}

TEST_F(CameraControlTest, close_success)
{
    EXPECT_CALL(*mCameraRequestQueue,
                putEvent(CameraRequest(ECameraRequests::ECameraClose, mCameraAny)));

    mControl.close();
}

TEST_F(CameraControlTest, pauseFrame_success)
{
    EXPECT_CALL(*mCameraRequestQueue,
                putEvent(CameraRequest(ECameraRequests::ECameraPauseFrame, mCameraAny)));

    mControl.pauseFrame();
}
TEST_F(CameraControlTest, resumeFrame_success)
{
    EXPECT_CALL(*mCameraRequestQueue,
                putEvent(CameraRequest(ECameraRequests::ECameraResumeFrame, mCameraAny)));

    mControl.resumeFrame();
}

TEST_F(CameraControlTest, forseStartedEvent_success)
{
    EXPECT_CALL(*mCameraRequestQueue,
                putEvent(CameraRequest(ECameraRequests::ECameraForceStartedEvent, mCameraAny)));

    mControl.forceEvent(ECameraRequests::ECameraForceStartedEvent);
}

TEST_F(CameraControlTest, forceDeactivatedAndStoppedEvents_success)
{
    EXPECT_CALL(*mCameraRequestQueue,
                putEvent(CameraRequest(ECameraRequests::ECameraForceDeactivatedAndStoppedEvents,
                                       mCameraAny)));

    mControl.forceEvent(ECameraRequests::ECameraForceDeactivatedAndStoppedEvents);
}

TEST_F(CameraControlTest, update_success)
{
    EXPECT_CALL(*mCameraRequestQueue,
                putEvent(CameraRequest(ECameraRequests::ECameraUpdate, mCameraAny)));

    mControl.forceEvent(ECameraRequests::ECameraUpdate);
}

TEST_F(CameraControlTest, activate_success)
{
    EXPECT_CALL(*mCameraRequestQueue,
                putEvent(CameraRequest(ECameraRequests::ECameraStartStopMaintenance, mCameraAny)));

    mControl.activate();
}

TEST_F(CameraControlTest, open_success)
{
    EXPECT_CALL(*mCameraRequestQueue,
                putEvent(CameraRequest(ECameraRequests::ECameraOpen, mCameraAny)));

    mControl.open();
}

TEST_F(CameraControlTest, isTargetCameraStopped_returnsTrueByDefault)
{
    EXPECT_EQ(mControl.isTargetCameraStopped(), true);
}

TEST_F(CameraControlTest, isTargetCameraStopped_stopWasPerformed_returnsTrue)
{
    mControl.stop();
    EXPECT_EQ(mControl.isTargetCameraStopped(), true);
}

TEST_F(CameraControlTest, isTargetCameraStopped_startWasPerformed_returnsFalse)
{
    mControl.start();
    EXPECT_EQ(mControl.isTargetCameraStopped(), false);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
