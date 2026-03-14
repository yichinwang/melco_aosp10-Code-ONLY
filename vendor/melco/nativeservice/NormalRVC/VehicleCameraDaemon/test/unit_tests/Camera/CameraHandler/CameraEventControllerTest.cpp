/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "Camera/CameraEventSubscription/MockICameraEventChangedListener.h"
#include "Camera/CameraHandler/CameraEventController.h"
#include "Camera/CameraHandler/ErrorProcessing/MockICameraErrorHandler.h"
#include "Camera/CameraHandler/MockICameraHandler.h"
#include "Camera/CameraHandler/MockIVideoInputTypeProvider.h"
#include "Camera/EventQueue/MockIEventQueuePusher.h"
#include <memory>

using testing::_;
using testing::InSequence;
using testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class CameraEventControllerTest : public testing::Test {
protected:
    std::shared_ptr<MockIEventQueuePusher<ECameraEvent>> mEventQueuePusher =
        std::make_shared<MockIEventQueuePusher<ECameraEvent>>();
    MockICameraEventChangedListener mICameraEventChangedListener;

    std::shared_ptr<MockICameraHandler> mCameraHandler = std::make_shared<MockICameraHandler>();
    MockICameraErrorHandler mICameraErrorHandler;
    CameraEventController mCameraEventController{ECameraTarget::MainCam, mEventQueuePusher,
                                                 mICameraEventChangedListener, mCameraHandler,
                                                 mICameraErrorHandler};
};

TEST_F(CameraEventControllerTest, CameraEventController_openStartShowStopCloseSequenceSuccess)
{
    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraOpened));
    EXPECT_CALL(*mCameraHandler, open()).WillOnce(Return(true));
    mCameraEventController.open();

    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraStarted));
    EXPECT_CALL(*mCameraHandler, start()).WillOnce(Return(true));
    mCameraEventController.start();

    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraImageShown));
    EXPECT_CALL(*mCameraHandler, processFrame()).WillOnce(Return(true));
    mCameraEventController.processFrame();

    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraDeactivated));
    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraImageHidden));
    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraStopped));
    EXPECT_CALL(*mCameraHandler, stop()).WillOnce(Return(true));
    mCameraEventController.stop();

    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraClosed));
    EXPECT_CALL(*mCameraHandler, close()).WillOnce(Return(true));
    mCameraEventController.close();
}

TEST_F(CameraEventControllerTest, CameraEventController_openFailed)
{
    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraOpened)).Times(0);
    EXPECT_CALL(*mCameraHandler, open()).WillOnce(Return(false));
    mCameraEventController.open();
}

TEST_F(CameraEventControllerTest, CameraEventController_openStartFailed)
{
    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraOpened));
    EXPECT_CALL(*mCameraHandler, open()).WillOnce(Return(true));
    mCameraEventController.open();

    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraUnavailable));
    EXPECT_CALL(*mCameraHandler, start()).WillOnce(Return(false));
    mCameraEventController.start();

    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraDeactivated));
    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraStopped));
    mCameraEventController.stop();
}

TEST_F(CameraEventControllerTest, CameraEventController_openStartStopFailed)
{
    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraOpened));
    EXPECT_CALL(*mCameraHandler, open()).WillOnce(Return(true));
    mCameraEventController.open();

    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraStarted));
    EXPECT_CALL(*mCameraHandler, start()).WillOnce(Return(true));
    mCameraEventController.start();

    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraDeactivated));
    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraStopped)).Times(0);
    EXPECT_CALL(*mCameraHandler, stop()).WillOnce(Return(false));
    mCameraEventController.stop();
}

TEST_F(CameraEventControllerTest, CameraEventController_openStartStopCloseFailed)
{
    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraOpened));
    EXPECT_CALL(*mCameraHandler, open()).WillOnce(Return(true));
    mCameraEventController.open();
    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraStarted));
    EXPECT_CALL(*mCameraHandler, start()).WillOnce(Return(true));
    mCameraEventController.start();

    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraDeactivated));
    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraStopped));
    EXPECT_CALL(*mCameraHandler, stop()).WillOnce(Return(true));
    mCameraEventController.stop();

    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraClosed)).Times(0);
    EXPECT_CALL(*mCameraHandler, close()).WillOnce(Return(false));
    mCameraEventController.close();
}

TEST_F(CameraEventControllerTest, CameraEventController_startStopMaintenance)
{
    {
        InSequence s;
        EXPECT_CALL(*mEventQueuePusher, putEvent(_)).Times(0);
        EXPECT_CALL(*mCameraHandler, isOpened()).WillOnce(Return(true));
        EXPECT_CALL(*mCameraHandler, isStarted()).WillOnce(Return(false));
        EXPECT_CALL(*mCameraHandler, isOpened()).WillOnce(Return(true));
        EXPECT_CALL(*mCameraHandler, isStarted()).WillOnce(Return(false));
        EXPECT_CALL(*mCameraHandler, start()).WillOnce(Return(true));
        EXPECT_CALL(*mCameraHandler, isStarted()).WillOnce(Return(true));
        EXPECT_CALL(*mCameraHandler, stop()).WillOnce(Return(true));

        mCameraEventController.startStopMaintenance();
    }
}

TEST_F(CameraEventControllerTest, CameraEventController_stopStartMaintenanceSucessfull)
{
    {
        InSequence s;
        EXPECT_CALL(*mCameraHandler, isOpened()).WillOnce(Return(true));
        EXPECT_CALL(*mCameraHandler, isStarted()).WillOnce(Return(true));
        EXPECT_CALL(*mCameraHandler, isOpened()).WillOnce(Return(true));
        EXPECT_CALL(*mCameraHandler, isStarted()).WillOnce(Return(true));
        EXPECT_CALL(*mCameraHandler, stop()).WillOnce(Return(true));

        EXPECT_CALL(*mCameraHandler, isStarted()).WillOnce(Return(false));
        EXPECT_CALL(*mCameraHandler, start()).WillOnce(Return(true));
        EXPECT_CALL(*mCameraHandler, isStarted()).WillOnce(Return(true));
        EXPECT_CALL(*mEventQueuePusher,
                    putEvent(ECameraEvent::ECameraStopStartMaintenanceIsSuccessful));
    }

    mCameraEventController.stopStartMaintenance();
}

TEST_F(CameraEventControllerTest, CameraEventController_stopStartMaintenanceUnsucessfull)
{
    {
        InSequence s;
        EXPECT_CALL(*mCameraHandler, isOpened()).WillOnce(Return(true));
        EXPECT_CALL(*mCameraHandler, isStarted()).WillOnce(Return(true));
        EXPECT_CALL(*mCameraHandler, isOpened()).WillOnce(Return(true));
        EXPECT_CALL(*mCameraHandler, isStarted()).WillOnce(Return(true));
        EXPECT_CALL(*mCameraHandler, stop()).WillOnce(Return(true));
        EXPECT_CALL(*mCameraHandler, isStarted()).WillOnce(Return(false));
        EXPECT_CALL(*mCameraHandler, start()).WillOnce(Return(false));
        EXPECT_CALL(*mCameraHandler, isStarted()).WillOnce(Return(false));
        EXPECT_CALL(*mEventQueuePusher,
                    putEvent(ECameraEvent::ECameraStopStartMaintenanceIsUnsuccessful));
    }

    mCameraEventController.stopStartMaintenance();
}

TEST_F(CameraEventControllerTest, CameraEventController_openStartShowSuspendResumeSequenceSuccess)
{
    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraOpened));
    EXPECT_CALL(*mCameraHandler, open()).WillOnce(Return(true));
    mCameraEventController.open();

    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraStarted));
    EXPECT_CALL(*mCameraHandler, start()).WillOnce(Return(true));
    mCameraEventController.start();

    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraImageShown));
    EXPECT_CALL(*mCameraHandler, processFrame()).WillOnce(Return(true));
    mCameraEventController.processFrame();

    EXPECT_CALL(*mCameraHandler, pauseFrame(true));
    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraDeactivated));
    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraStopped));

    mCameraEventController.pauseFrame(true);
    mCameraEventController.forceEvent(ECameraEvent::ECameraDeactivated);
    mCameraEventController.forceEvent(ECameraEvent::ECameraStopped);

    EXPECT_CALL(*mCameraHandler, pauseFrame(false));
    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraActivatedManually));
    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraStarted)).RetiresOnSaturation();

    EXPECT_CALL(*mCameraHandler, processFrame()).WillOnce(Return(true)).RetiresOnSaturation();
    EXPECT_CALL(*mEventQueuePusher, putEvent(ECameraEvent::ECameraImageShown))
        .RetiresOnSaturation();

    mCameraEventController.forceEvent(ECameraEvent::ECameraActivatedManually);
    mCameraEventController.forceEvent(ECameraEvent::ECameraStarted);
    mCameraEventController.pauseFrame(false);
    mCameraEventController.processFrame();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
