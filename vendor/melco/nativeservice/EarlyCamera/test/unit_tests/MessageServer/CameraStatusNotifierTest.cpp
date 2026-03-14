/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MessageServer/CameraStatusNotifier.h"
#include "MessageServer/MockIBootDaemonNotificationSender.h"

#include <gtest/gtest.h>

using ::testing::Values;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

class CameraStatusNotifierTest : public ::testing::TestWithParam<EInternalEvent> {
public:
    CameraStatusNotifierTest()
        : mSender{}
        , mCameraStatusNotifier{mSender}
    {
    }

protected:
    MockIBootDaemonNotificationSender mSender;
    CameraStatusNotifier mCameraStatusNotifier;
};

TEST_F(CameraStatusNotifierTest, ScreenOn_event_received)
{
    EXPECT_CALL(mSender, cameraOn());
    mCameraStatusNotifier.onInternalEvent(EInternalEvent::ScreenOn);
}

TEST_F(CameraStatusNotifierTest, ScreenOff_event_received)
{
    EXPECT_CALL(mSender, cameraOff());
    mCameraStatusNotifier.onInternalEvent(EInternalEvent::ScreenOff);
}

TEST_F(CameraStatusNotifierTest, BootDaemonSubscribed_event_received_before_camera_status_changing)
{
    EXPECT_CALL(mSender, cameraOff());
    mCameraStatusNotifier.onInternalEvent(EInternalEvent::BootDaemonSubscribed);
}

TEST_F(CameraStatusNotifierTest, BootDaemonSubscribed_event_received_after_camera_switched_on)
{
    EXPECT_CALL(mSender, cameraOn());
    mCameraStatusNotifier.onInternalEvent(EInternalEvent::ScreenOn);

    EXPECT_CALL(mSender, cameraOn());
    mCameraStatusNotifier.onInternalEvent(EInternalEvent::BootDaemonSubscribed);
}

TEST_F(CameraStatusNotifierTest,
       BootDaemonSubscribed_event_received_after_camera_switched_off_after_on)
{
    EXPECT_CALL(mSender, cameraOn());
    mCameraStatusNotifier.onInternalEvent(EInternalEvent::ScreenOn);

    EXPECT_CALL(mSender, cameraOff());
    mCameraStatusNotifier.onInternalEvent(EInternalEvent::ScreenOff);

    EXPECT_CALL(mSender, cameraOff());
    mCameraStatusNotifier.onInternalEvent(EInternalEvent::BootDaemonSubscribed);
}

TEST_F(CameraStatusNotifierTest, wrong_event_received)
{
    EInternalEvent wrongEvent{42};

    EXPECT_CALL(mSender, cameraOn()).Times(0);
    EXPECT_CALL(mSender, cameraOff()).Times(0);
    mCameraStatusNotifier.onInternalEvent(wrongEvent);
}

INSTANTIATE_TEST_CASE_P(EInternalEventParamsInstantiate,
                        CameraStatusNotifierTest,
                        Values(EInternalEvent::CameraOff,
                               EInternalEvent::CameraOn,
                               EInternalEvent::QCarCamSignalLost,
                               EInternalEvent::QCarCamSignalValid,
                               EInternalEvent::QCarCamStartFailed,
                               EInternalEvent::QCarCamError,
                               EInternalEvent::UndefinedEvent,
                               EInternalEvent::Terminate));

TEST_P(CameraStatusNotifierTest, other_internal_events_received)
{
    EXPECT_CALL(mSender, cameraOn()).Times(0);
    EXPECT_CALL(mSender, cameraOff()).Times(0);
    mCameraStatusNotifier.onInternalEvent(GetParam());
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
