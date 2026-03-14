/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitAcceptButton.h"

#include "MockIBootdStateMachine.h"
#include "MockIEarlyHmiNotificationSender.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::ReturnRef;
using ::testing::StrEq;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

class WaitAcceptButtonTest : public ::testing::Test {
public:
    WaitAcceptButtonTest()
        : mWaitAcceptButton{mMockIBootdStateMachine, mMockIEarlyHmiNotificationSender}
    {
        ON_CALL(mMockIBootdStateMachine, context()).WillByDefault(ReturnRef(mBootdFsmContext));
    }
    ~WaitAcceptButtonTest() override;

    BootdFsmContext mBootdFsmContext;

    NiceMock<MockIBootdStateMachine> mMockIBootdStateMachine;
    NiceMock<MockIEarlyHmiNotificationSender> mMockIEarlyHmiNotificationSender;

    WaitAcceptButton mWaitAcceptButton;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
WaitAcceptButtonTest::~WaitAcceptButtonTest() {}

TEST_F(WaitAcceptButtonTest, the_state_must_return_its_state_name)
{
    char expectedStateName[] = "WaitAcceptButton";
    EXPECT_THAT(mWaitAcceptButton.getName(), StrEq(expectedStateName));
}

TEST_F(WaitAcceptButtonTest, must_call_showAcceptButton_in_onEnter_method)
{
    EXPECT_CALL(mMockIEarlyHmiNotificationSender, showAcceptButton()).Times(1);
    mWaitAcceptButton.onEnter();
}

TEST_F(WaitAcceptButtonTest, must_switch_to_FinishEarlyHmi_state_in_disclaimerIsReadyToEnd_method)
{
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::FinishEarlyHmi)).Times(1);
    mWaitAcceptButton.disclaimerIsReadyToEnd();
}

TEST_F(WaitAcceptButtonTest,
       must_switch_to_ShowTransparentScreenViaSurfaceflinger_state_in_rvcDisplayCompleted)
{
    EXPECT_CALL(mMockIBootdStateMachine,
                setState(BootdStateId::ShowTransparentScreenViaSurfaceflinger))
        .Times(1);
    mWaitAcceptButton.rvcDisplayCompleted();
}

TEST_F(
    WaitAcceptButtonTest,
    must_switch_to_ShowBlackScreenViaSurfaceflinger_state_in_userStatusChanged_method_if_UserOn_false)
{
    mBootdFsmContext.setUserStatusOn(false);
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::ShowBlackScreenViaSurfaceflinger))
        .Times(1);
    mWaitAcceptButton.userStatusChanged();
}

TEST_F(WaitAcceptButtonTest, must_not_switch_state_in_userStatusChanged_method_if_UserOn)
{
    mBootdFsmContext.setUserStatusOn(true);
    EXPECT_CALL(mMockIBootdStateMachine, setState(_)).Times(0);
    mWaitAcceptButton.userStatusChanged();
}

TEST_F(WaitAcceptButtonTest,
       must_switch_to_ShutdownAnimationRequested_state_in_shutdownAnimationRequest_method)
{
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::ShutdownAnimationRequested))
        .Times(1);
    mWaitAcceptButton.shutdownAnimationRequest();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
