/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ISMInteraction/ISMInternalStatusListener.h"
#include "AidlRelated/Mocks/MockIRVCStatusListener.h"
#include "Base/Dispatcher/MockIDispatcher.h"
#include <gtest/gtest.h>
#include <utils/StrongPointer.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using ::testing::_;
using ::testing::NiceMock;
using namespace std::chrono_literals;

class ISMInternalStatusListenerTest : public ::testing::Test {
protected:
    ISMInternalStatusListenerTest()
        : mRVCStatusListener{new NiceMock<MockIRVCStatusListener>()}
    {
    }

    MockIDispatcher dispatcher;

    ISMInternalStatusListener mISMInternalStatusListener{dispatcher};
    android::sp<MockIRVCStatusListener> mRVCStatusListener;
};

TEST_F(ISMInternalStatusListenerTest, setIRVCStatusListener_pass_valid)
{
    dispatcher.delegateCalls();
    mISMInternalStatusListener.setIRVCStatusListener(mRVCStatusListener);

    EXPECT_CALL(dispatcher, RunAsync(_, _));
    EXPECT_CALL(*mRVCStatusListener, onRVCStatus(_));

    mISMInternalStatusListener.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivated, ECameraTarget::MainCam));

    mISMInternalStatusListener.onCameraImageShown(ECameraTarget::MainCam);
    dispatcher.run();
}

TEST_F(ISMInternalStatusListenerTest, setIRVCStatusListener_pass_nullptr)
{
    // no exceptions are expected
    mISMInternalStatusListener.setIRVCStatusListener(nullptr);
}

TEST_F(ISMInternalStatusListenerTest, setIRVCStatusListener_test_default_event_state)
{
    EXPECT_CALL(*mRVCStatusListener, onRVCStatus(false));
    mISMInternalStatusListener.setIRVCStatusListener(mRVCStatusListener);
}

TEST_F(ISMInternalStatusListenerTest, onCameraEvent_pass_CameraImageShown_before_setListener)
{
    mISMInternalStatusListener.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivated, ECameraTarget::MainCam));
    mISMInternalStatusListener.onCameraImageShown(ECameraTarget::MainCam);

    EXPECT_CALL(*mRVCStatusListener, onRVCStatus(true));
    mISMInternalStatusListener.setIRVCStatusListener(mRVCStatusListener);
}

TEST_F(ISMInternalStatusListenerTest, onCameraEvent_pass_CameraImageShown)
{
    dispatcher.delegateCalls();
    mISMInternalStatusListener.setIRVCStatusListener(mRVCStatusListener);

    EXPECT_CALL(dispatcher, RunAsync(_, _));
    EXPECT_CALL(*mRVCStatusListener, onRVCStatus(true));

    mISMInternalStatusListener.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivated, ECameraTarget::MainCam));
    mISMInternalStatusListener.onCameraImageShown(ECameraTarget::MainCam);
    dispatcher.run();
}

TEST_F(ISMInternalStatusListenerTest,
       onCameraEvent_pass_CameraImageShown_Do_not_notify_if_no_other_events)
{
    dispatcher.delegateCalls();
    mISMInternalStatusListener.setIRVCStatusListener(mRVCStatusListener);

    EXPECT_CALL(dispatcher, RunAsync(_, _)).Times(0);
    EXPECT_CALL(*mRVCStatusListener, onRVCStatus(true)).Times(0);

    mISMInternalStatusListener.onCameraImageShown(ECameraTarget::MainCam);
    dispatcher.run();
}

TEST_F(ISMInternalStatusListenerTest, onCameraEvent_pass_CameraDeactivated_ImageNotShown)
{
    dispatcher.delegateCalls();
    mISMInternalStatusListener.setIRVCStatusListener(mRVCStatusListener);

    mISMInternalStatusListener.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivated, ECameraTarget::MainCam));

    EXPECT_CALL(dispatcher, RunAsync(_, _)).Times(0);
    EXPECT_CALL(*mRVCStatusListener, onRVCStatus(_)).Times(0);
    mISMInternalStatusListener.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraDeactivated, ECameraTarget::MainCam));
    dispatcher.run();
}

TEST_F(ISMInternalStatusListenerTest, onCameraEvent_pass_CameraDeactivated_Stopped_ImageShown)
{
    dispatcher.delegateCalls();
    mISMInternalStatusListener.setIRVCStatusListener(mRVCStatusListener);

    mISMInternalStatusListener.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivated, ECameraTarget::MainCam));

    EXPECT_CALL(dispatcher, RunAsync(_, _));
    EXPECT_CALL(*mRVCStatusListener, onRVCStatus(true));
    mISMInternalStatusListener.onCameraImageShown(ECameraTarget::MainCam);
    dispatcher.run();

    EXPECT_CALL(dispatcher, RunAsync(_, _));
    EXPECT_CALL(*mRVCStatusListener, onRVCStatus(false));
    mISMInternalStatusListener.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraDeactivated, ECameraTarget::MainCam));
    dispatcher.run();
}

TEST_F(ISMInternalStatusListenerTest,
       onCameraEvent_pass_CameraStopped_Do_not_notify_if_no_other_events)
{
    dispatcher.delegateCalls();
    mISMInternalStatusListener.setIRVCStatusListener(mRVCStatusListener);

    EXPECT_CALL(dispatcher, RunAsync(_, _)).Times(0);
    EXPECT_CALL(*mRVCStatusListener, onRVCStatus(_)).Times(0);

    mISMInternalStatusListener.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraDeactivated, ECameraTarget::MainCam));
    dispatcher.run();
}

TEST_F(ISMInternalStatusListenerTest, onCameraEvent_pass_ignore_states)
{
    mISMInternalStatusListener.setIRVCStatusListener(mRVCStatusListener);

    EXPECT_CALL(dispatcher, RunAsync(_, _)).Times(0);
    EXPECT_CALL(*mRVCStatusListener, onRVCStatus(_)).Times(0);

    mISMInternalStatusListener.onCameraEvent(
        InternalCameraEvent(ECameraEvent::EDefault, ECameraTarget::MainCam));
    mISMInternalStatusListener.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivated, ECameraTarget::MainCam));
    mISMInternalStatusListener.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivatedManually, ECameraTarget::MainCam));
    mISMInternalStatusListener.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStopChatteringActivated, ECameraTarget::MainCam));
    mISMInternalStatusListener.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraOpened, ECameraTarget::MainCam));
    mISMInternalStatusListener.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStopped, ECameraTarget::MainCam));
    mISMInternalStatusListener.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraClosed, ECameraTarget::MainCam));
    mISMInternalStatusListener.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivatedEngMode, ECameraTarget::MainCam));
    mISMInternalStatusListener.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraUpdatedTarget, ECameraTarget::MainCam));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
