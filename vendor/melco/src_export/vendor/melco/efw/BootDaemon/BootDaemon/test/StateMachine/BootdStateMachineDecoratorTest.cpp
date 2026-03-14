/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootdStateMachineDecorator.h"

#include "BootdFsmContext.h"
#include "IBootdEventListenerMock.h"
#include "MockICameraDaemonNotificationSender.h"
#include "MockIEarlyCameraNotificationSender.h"
#include "MockIEarlyServicesNotificationSender.h"
#include "MockITimer.h"
#include "MockIVpdNotificationSender.h"

#include <gtest/gtest.h>
#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using ::testing::NiceMock;
using ::testing::StrictMock;

class BootdStateMachineDecoratorTest : public ::testing::Test {
protected:
    BootdStateMachineDecoratorTest()
        : mBootdStateMachineDecorator{mBootdEventListenerMock,
                                      mICameraDaemonNotificationSender,
                                      mMockIEarlyServicesNotificationSender,
                                      mMockIEarlyCameraNotificationSender,
                                      mIVpdNotificationSenderMock,
                                      mEarlyMainWaitingTimerMock,
                                      mBootdFsmContext}
    {
    }
    ~BootdStateMachineDecoratorTest() override;

    BootdFsmContext mBootdFsmContext;

    StrictMock<IBootdEventListenerMock> mBootdEventListenerMock;
    StrictMock<MockICameraDaemonNotificationSender> mICameraDaemonNotificationSender;
    StrictMock<MockIEarlyServicesNotificationSender> mMockIEarlyServicesNotificationSender;
    StrictMock<MockIEarlyCameraNotificationSender> mMockIEarlyCameraNotificationSender;
    StrictMock<MockIVpdNotificationSender> mIVpdNotificationSenderMock;
    StrictMock<MockITimer> mEarlyMainWaitingTimerMock;

    BootdStateMachineDecorator mBootdStateMachineDecorator;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
BootdStateMachineDecoratorTest::~BootdStateMachineDecoratorTest() {}

TEST_F(BootdStateMachineDecoratorTest, trigger_all_destructors)
{
    auto bootdStateMachineDecorator{std::make_unique<BootdStateMachineDecorator>(
        mBootdEventListenerMock, mICameraDaemonNotificationSender,
        mMockIEarlyServicesNotificationSender, mMockIEarlyCameraNotificationSender,
        mIVpdNotificationSenderMock, mEarlyMainWaitingTimerMock, mBootdFsmContext)};
}

TEST_F(BootdStateMachineDecoratorTest, should_call_earlyHmiReady)
{
    EXPECT_CALL(mBootdEventListenerMock, earlyHmiReady()).Times(1);
    mBootdStateMachineDecorator.earlyHmiReady();
}

TEST_F(BootdStateMachineDecoratorTest, should_call_disclaimerIsReadyToEnd)
{
    EXPECT_CALL(mBootdEventListenerMock, disclaimerIsReadyToEnd()).Times(1);
    mBootdStateMachineDecorator.disclaimerIsReadyToEnd();
}

TEST_F(BootdStateMachineDecoratorTest, should_call_splashscreenDisplayEnd)
{
    EXPECT_CALL(mBootdEventListenerMock, splashscreenDisplayEnd()).Times(1);
    mBootdStateMachineDecorator.splashscreenDisplayEnd();
}

TEST_F(BootdStateMachineDecoratorTest, should_call_shutdownScreenDisplayEnd)
{
    EXPECT_CALL(mBootdEventListenerMock, shutdownScreenDisplayEnd()).Times(1);
    mBootdStateMachineDecorator.shutdownScreenDisplayEnd();
}

TEST_F(BootdStateMachineDecoratorTest, should_correctly_handle_vpsReady_if_ehmiEnd_requested)
{
    mBootdFsmContext.setEarlyHmiEndRequested();
    EXPECT_CALL(mBootdEventListenerMock, vpsReady()).Times(1);
    EXPECT_CALL(mIVpdNotificationSenderMock, handOffResponsibilityStartupAnimationAndDiDisplayed())
        .Times(1);

    mBootdStateMachineDecorator.vpsReady();
}

TEST_F(BootdStateMachineDecoratorTest, should_correctly_handle_vpsReady_if_ehmiEnd_not_requested)
{
    EXPECT_CALL(mBootdEventListenerMock, vpsReady()).Times(1);
    EXPECT_CALL(mIVpdNotificationSenderMock, handOffResponsibilityStartupAnimationAndDiDisplayed())
        .Times(0);

    mBootdStateMachineDecorator.vpsReady();
}

TEST_F(BootdStateMachineDecoratorTest, should_call_endEarlyHmi)
{
    EXPECT_CALL(mBootdEventListenerMock, endEarlyHmi()).Times(1);
    mBootdStateMachineDecorator.endEarlyHmi();
}

TEST_F(BootdStateMachineDecoratorTest, should_call_forcedCompletionEarlyServices)
{
    EXPECT_CALL(mBootdEventListenerMock, forcedCompletionEarlyServices()).Times(1);
    mBootdStateMachineDecorator.forcedCompletionEarlyServices();
}

TEST_F(BootdStateMachineDecoratorTest,
       should_send_switchCameraRole_in_cameraDaemonSubscribed_method_if_earlyServices_finished)
{
    mBootdFsmContext.setEarlyServicesFinished();
    EXPECT_CALL(mICameraDaemonNotificationSender, switchCameraRole()).Times(1);
    mBootdStateMachineDecorator.cameraDaemonSubscribed();
}

TEST_F(
    BootdStateMachineDecoratorTest,
    should_not_send_switchCameraRole_in_cameraDaemonSubscribed_method_if_earlyServices_not_finished)
{
    EXPECT_CALL(mICameraDaemonNotificationSender, switchCameraRole()).Times(0);
    mBootdStateMachineDecorator.cameraDaemonSubscribed();
}

TEST_F(BootdStateMachineDecoratorTest, should_call_shutdownAnimationRequest)
{
    EXPECT_CALL(mBootdEventListenerMock, shutdownAnimationRequest()).Times(1);
    mBootdStateMachineDecorator.shutdownAnimationRequest();
}

TEST_F(BootdStateMachineDecoratorTest, should_call_shutdownAnimationRequestCancel)
{
    EXPECT_CALL(mBootdEventListenerMock, shutdownAnimationRequestCancel()).Times(1);
    mBootdStateMachineDecorator.shutdownAnimationRequestCancel();
}

TEST_F(BootdStateMachineDecoratorTest, should_call_switchOnStatusTrue)
{
    EXPECT_CALL(mBootdEventListenerMock, switchOnStatusTrue()).Times(1);
    mBootdStateMachineDecorator.switchOnStatusTrue();
}

TEST_F(BootdStateMachineDecoratorTest, should_call_switchOnStatusFalse)
{
    EXPECT_CALL(mBootdEventListenerMock, switchOnStatusFalse()).Times(1);
    mBootdStateMachineDecorator.switchOnStatusFalse();
}

TEST_F(BootdStateMachineDecoratorTest, should_call_userStatusOn)
{
    EXPECT_CALL(mBootdEventListenerMock, userStatusOn()).Times(1);
    mBootdStateMachineDecorator.userStatusOn();
}

TEST_F(BootdStateMachineDecoratorTest, should_call_userStatusOff)
{
    EXPECT_CALL(mBootdEventListenerMock, userStatusOff()).Times(1);
    mBootdStateMachineDecorator.userStatusOff();
}

TEST_F(BootdStateMachineDecoratorTest, should_correctly_handle_earlyServicesFinished)
{
    EXPECT_CALL(mBootdEventListenerMock, earlyServicesFinished()).Times(1);
    EXPECT_CALL(mMockIEarlyCameraNotificationSender, disconnect()).Times(1);
    EXPECT_CALL(mMockIEarlyServicesNotificationSender, disconnect()).Times(1);
    EXPECT_CALL(mEarlyMainWaitingTimerMock, stop()).Times(1);

    mBootdStateMachineDecorator.earlyServicesFinished();
}

TEST_F(BootdStateMachineDecoratorTest,
       should_correctly_handle_earlyServicesFinishedStartupAndSplash)
{
    EXPECT_CALL(mBootdEventListenerMock, earlyServicesFinishedStartupAndSplash()).Times(1);
    EXPECT_CALL(mMockIEarlyCameraNotificationSender, disconnect()).Times(1);
    EXPECT_CALL(mMockIEarlyServicesNotificationSender, disconnect()).Times(1);
    EXPECT_CALL(mEarlyMainWaitingTimerMock, stop()).Times(1);

    mBootdStateMachineDecorator.earlyServicesFinishedStartupAndSplash();
}

TEST_F(BootdStateMachineDecoratorTest,
       should_correctly_handle_earlyServicesFinishedStartupAnimDisplayed)
{
    EXPECT_CALL(mBootdEventListenerMock, earlyServicesFinishedStartupAnimDisplayed()).Times(1);
    EXPECT_CALL(mMockIEarlyCameraNotificationSender, disconnect()).Times(1);
    EXPECT_CALL(mMockIEarlyServicesNotificationSender, disconnect()).Times(1);
    EXPECT_CALL(mEarlyMainWaitingTimerMock, stop()).Times(1);

    mBootdStateMachineDecorator.earlyServicesFinishedStartupAnimDisplayed();
}

TEST_F(BootdStateMachineDecoratorTest, should_call_surfaceflingerAvailable)
{
    EXPECT_CALL(mBootdEventListenerMock, surfaceflingerAvailable()).Times(1);
    mBootdStateMachineDecorator.surfaceflingerAvailable();
}

TEST_F(BootdStateMachineDecoratorTest, should_call_cameraReady)
{
    EXPECT_CALL(mBootdEventListenerMock, cameraReady()).Times(1);
    mBootdStateMachineDecorator.cameraReady();
}

TEST_F(BootdStateMachineDecoratorTest, should_call_rvcDisplayCompleted)
{
    EXPECT_CALL(mBootdEventListenerMock, rvcDisplayCompleted()).Times(1);
    mBootdStateMachineDecorator.rvcDisplayCompleted();
}

TEST_F(BootdStateMachineDecoratorTest, should_call_rvcCancelation)
{
    EXPECT_CALL(mBootdEventListenerMock, rvcCancelation()).Times(1);
    mBootdStateMachineDecorator.rvcCancelation();
}

TEST_F(BootdStateMachineDecoratorTest, should_call_earlyCameraOn)
{
    EXPECT_CALL(mBootdEventListenerMock, earlyCameraOn()).Times(1);
    mBootdStateMachineDecorator.earlyCameraOn();
}

TEST_F(BootdStateMachineDecoratorTest, should_call_earlyCameraOff)
{
    EXPECT_CALL(mBootdEventListenerMock, earlyCameraOff()).Times(1);
    mBootdStateMachineDecorator.earlyCameraOff();
}

TEST_F(BootdStateMachineDecoratorTest, should_correctly_handle_earlyMainWaitingTimeout)
{
    EXPECT_CALL(mBootdEventListenerMock, earlyMainWaitingTimeout()).Times(1);
    EXPECT_CALL(mMockIEarlyCameraNotificationSender, disconnect()).Times(1);
    EXPECT_CALL(mMockIEarlyServicesNotificationSender, disconnect()).Times(1);
    mBootdStateMachineDecorator.earlyMainWaitingTimeout();
}

TEST_F(BootdStateMachineDecoratorTest, should_call_commonTermination)
{
    EXPECT_CALL(mBootdEventListenerMock, commonTermination()).Times(1);
    mBootdStateMachineDecorator.commonTermination();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
