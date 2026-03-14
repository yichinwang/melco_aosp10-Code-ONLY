/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/EventHandler/CameraEventHandler.h"
#include "Camera/CameraEventSubscription/MockIInternalCameraEventChangedListener.h"
#include "Camera/EventQueue/EventQueue.h"

using std::chrono_literals::operator""ms;
using ::testing::_;
using ::testing::Mock;
using ::testing::Return;

using namespace com::mitsubishielectric::ahu::normalrvc;

class CameraEventHandlerTest : public ::testing::Test {
protected:
    MockIInternalCameraEventChangedListener mInternalCameraEventListener;
    std::shared_ptr<EventQueue<InternalCameraEvent>> mEventQueue =
        std::make_shared<EventQueue<InternalCameraEvent>>();
    InternalCameraEvent mInternalCameraEvents[18]{
        {ECameraEvent::ECameraActivated, ECameraTarget::MainCam},
        {ECameraEvent::ECameraActivatedManually, ECameraTarget::MainCam},
        {ECameraEvent::ECameraActivatedEngMode, ECameraTarget::MainCam},
        {ECameraEvent::ECameraStarted, ECameraTarget::MainCam},
        {ECameraEvent::ECameraDeactivated, ECameraTarget::MainCam},
        {ECameraEvent::ECameraStopped, ECameraTarget::MainCam},
        {ECameraEvent::ECameraUnavailable, ECameraTarget::MainCam},
        {ECameraEvent::ECameraStopChatteringActivated, ECameraTarget::MainCam},
        {ECameraEvent::ECameraBedExtenderAvailable, ECameraTarget::MainCam},
        {ECameraEvent::ECameraOpened, ECameraTarget::MainCam},
        {ECameraEvent::ECameraClosed, ECameraTarget::MainCam},
        {ECameraEvent::ECameraImageShown, ECameraTarget::MainCam},
        {ECameraEvent::ECameraImageHidden, ECameraTarget::MainCam},
        {ECameraEvent::ECameraFailed, ECameraTarget::MainCam},
        {ECameraEvent::ECameraStopStartMaintenanceIsSuccessful, ECameraTarget::MainCam},
        {ECameraEvent::ECameraUpdatedTarget, ECameraTarget::MainCam},
        {ECameraEvent::ECameraStopStartMaintenanceIsUnsuccessful, ECameraTarget::MainCam},
        {ECameraEvent::EDefault, ECameraTarget::MainCam}};
    void SetUp() override
    {
        for (auto event : mInternalCameraEvents)
            mEventQueue->putEvent(event);
    }
};

TEST_F(CameraEventHandlerTest, process_test)
{
    EXPECT_CALL(mInternalCameraEventListener, onCameraEvent(_)).Times(18);

    CameraEventHandler mCameraEventHandler{mEventQueue, mInternalCameraEventListener};
    std::this_thread::sleep_for(100ms);
}
