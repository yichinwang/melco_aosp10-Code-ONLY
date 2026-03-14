/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include <ForcedCompletionEarlyServices.h>

#include "BootdFsmContext.h"

#include "MockIBootdStateMachine.h"
#include "MockICameraDaemonNotificationSender.h"
#include "MockIEarlyHmiNotificationSender.h"
#include "MockIEarlyServicesController.h"
#include "MockIEarlyServicesNotificationSender.h"
#include "MockIEarlyStartCompleteSender.h"
#include "MockIHwComposerSwitcher.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::ReturnRef;
using ::testing::StrEq;
using ::testing::StrictMock;

class ForcedCompletionEarlyServicesTest : public ::testing::Test {
public:
    ForcedCompletionEarlyServicesTest()
        : mForcedCompletionEarlyServices{
              mBootDaemonStateMachineMock,   mEarlyServicesNotificationMock,
              mEarlyServicesControllerMock,  mCameraDaemonNotificationSenderMock,
              mEarlyStartCompleteSenderMock, mEarlyHmiNotificationSenderMock,
              mMockIHwComposerSwitcher}
    {
        ON_CALL(mBootDaemonStateMachineMock, context()).WillByDefault(ReturnRef(mContext));
    }

    BootdFsmContext mContext;

    NiceMock<MockIBootdStateMachine> mBootDaemonStateMachineMock;
    NiceMock<MockIEarlyServicesNotificationSender> mEarlyServicesNotificationMock;
    NiceMock<MockIEarlyServicesController> mEarlyServicesControllerMock;
    NiceMock<MockICameraDaemonNotificationSender> mCameraDaemonNotificationSenderMock;
    NiceMock<MockIEarlyStartCompleteSender> mEarlyStartCompleteSenderMock;
    StrictMock<MockIEarlyHmiNotificationSender> mEarlyHmiNotificationSenderMock;
    StrictMock<MockIHwComposerSwitcher> mMockIHwComposerSwitcher;

    ForcedCompletionEarlyServices mForcedCompletionEarlyServices;
};

TEST_F(ForcedCompletionEarlyServicesTest, must_return_correct_state_name)
{
    char expectedStateName[] = "ForcedCompletionEarlyServices";
    EXPECT_THAT(mForcedCompletionEarlyServices.getName(), StrEq(expectedStateName));
}

TEST_F(ForcedCompletionEarlyServicesTest,
       must_switch_to_ShowBlackScreenViaSurfaceflinger_in_onEnter_method_if_EarlyServicesFinished)
{
    mContext.setEarlyServicesFinished();
    EXPECT_CALL(mBootDaemonStateMachineMock,
                setState(BootdStateId::ShowBlackScreenViaSurfaceflinger))
        .Times(1);
    mForcedCompletionEarlyServices.onEnter();
}

TEST_F(
    ForcedCompletionEarlyServicesTest,
    must_switch_to_RequestEndScreen_in_onEnter_method_if_EarlyServices_finished_and_handOffResponsibility_sent)
{
    mContext.setEarlyServicesFinished();
    mContext.setHandOffResponsibilitySent();
    EXPECT_CALL(mBootDaemonStateMachineMock, setState(BootdStateId::RequestEndScreen)).Times(1);
    mForcedCompletionEarlyServices.onEnter();
}

TEST_F(ForcedCompletionEarlyServicesTest,
       must_not_switch_state_in_onEnter_method_if_EarlyServices_not_finished)
{
    EXPECT_CALL(mBootDaemonStateMachineMock, setState(_)).Times(0);
    mForcedCompletionEarlyServices.onEnter();
}

TEST_F(ForcedCompletionEarlyServicesTest,
       must_call_earlyServicesTerminationRequest_in_onEnter_if_EarlyServices_not_finished_yet)
{
    EXPECT_CALL(mEarlyServicesNotificationMock, terminationRequest()).Times(1);
    mForcedCompletionEarlyServices.onEnter();
}

TEST_F(ForcedCompletionEarlyServicesTest, must_switch_cameraRole_in_earlyServicesFinished_method)
{
    EXPECT_CALL(mCameraDaemonNotificationSenderMock, switchCameraRole()).Times(1);
    mForcedCompletionEarlyServices.earlyServicesFinished();
}

TEST_F(ForcedCompletionEarlyServicesTest, must_send_EarlyStartConmplete)
{
    EXPECT_CALL(mEarlyStartCompleteSenderMock, sendEarlyStartComplete()).Times(1);
    mForcedCompletionEarlyServices.earlyServicesFinished();
}

TEST_F(ForcedCompletionEarlyServicesTest,
       must_stop_observingEarlyServicesStatuses_in_earlyServicesFinished_method)
{
    EXPECT_CALL(mEarlyServicesControllerMock, stopObservingEarlyServicesStatuses()).Times(1);
    mForcedCompletionEarlyServices.earlyServicesFinished();
}

TEST_F(ForcedCompletionEarlyServicesTest,
       must_switch_to_ShowBlackScreenViaSurfaceflinger_in_earlyServicesFinished_method)
{
    EXPECT_CALL(mBootDaemonStateMachineMock,
                setState(BootdStateId::ShowBlackScreenViaSurfaceflinger))
        .Times(1);
    mForcedCompletionEarlyServices.earlyServicesFinished();
}

TEST_F(ForcedCompletionEarlyServicesTest,
       must_send_hideTouchScreen_if_earlyCameraStatus_changed_to_off)
{
    mContext.setEarlyCameraOn(false);
    EXPECT_CALL(mEarlyHmiNotificationSenderMock, hideTouchScreen()).Times(1);
    mForcedCompletionEarlyServices.earlyCameraStatusChanged();
}

TEST_F(ForcedCompletionEarlyServicesTest,
       must_do_not_send_anything_to_earlyHmi_if_earlyCameraStatus_changed_to_On)
{
    mContext.setEarlyCameraOn(true);
    mForcedCompletionEarlyServices.earlyCameraStatusChanged();
}

TEST_F(ForcedCompletionEarlyServicesTest, must_call_enableDisplaying_in_onExit)
{
    EXPECT_CALL(mMockIHwComposerSwitcher, enableDisplaying()).Times(1);
    mForcedCompletionEarlyServices.onExit();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
