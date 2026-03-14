/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FinishEarlyHmi.h"

#include "MockIBootdStateMachine.h"
#include "MockICameraDaemonNotificationSender.h"
#include "MockIEarlyHmiNotificationSender.h"
#include "MockIEarlyServicesController.h"
#include "MockIHwComposerSwitcher.h"
#include "MockIVpdNotificationSenderWrapper.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::Eq;
using ::testing::NiceMock;
using ::testing::Ref;
using ::testing::ReturnRef;
using ::testing::StrEq;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

class FinishEarlyHmiTest : public ::testing::Test {
public:
    FinishEarlyHmiTest()
        : mFinishEarlyHmi{mMockIBootdStateMachine,
                          mMockIEarlyHmiNotificationSender,
                          mMockICameraDaemonNotificationSender,
                          mMockIVpdNotificationWrapper,
                          mMockIEarlyServicesController,
                          mMockIHwComposerSwitcher}
    {
        ON_CALL(mMockIBootdStateMachine, context()).WillByDefault(ReturnRef(mBootdFsmContext));
    }
    ~FinishEarlyHmiTest() override;

    BootdFsmContext mBootdFsmContext;

    NiceMock<MockIBootdStateMachine> mMockIBootdStateMachine;
    NiceMock<MockIEarlyHmiNotificationSender> mMockIEarlyHmiNotificationSender;
    NiceMock<MockICameraDaemonNotificationSender> mMockICameraDaemonNotificationSender;
    NiceMock<MockIVpdNotificationSenderWrapper> mMockIVpdNotificationWrapper;
    NiceMock<MockIEarlyServicesController> mMockIEarlyServicesController;
    NiceMock<MockIHwComposerSwitcher> mMockIHwComposerSwitcher;

    FinishEarlyHmi mFinishEarlyHmi;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
FinishEarlyHmiTest::~FinishEarlyHmiTest() {}

TEST_F(FinishEarlyHmiTest, the_state_must_return_its_state_name)
{
    char expectedStateName[] = "FinishEarlyHmi";
    EXPECT_THAT(mFinishEarlyHmi.getName(), StrEq(expectedStateName));
}

TEST_F(FinishEarlyHmiTest, must_call_finishRole_in_onEnter_method)
{
    EXPECT_CALL(mMockIEarlyHmiNotificationSender, finishRole()).Times(1);
    mFinishEarlyHmi.onEnter();
}

TEST_F(FinishEarlyHmiTest, must_call_switchRoleOfTouchControl_in_onEnter_method)
{
    EXPECT_CALL(mMockICameraDaemonNotificationSender, switchRoleOfTouchControl()).Times(1);
    mFinishEarlyHmi.onEnter();
}

TEST_F(FinishEarlyHmiTest, must_sendHandOffResponsibility_in_onEnter_method)
{
    EXPECT_CALL(mMockIVpdNotificationWrapper, sendHandOffResponsibility(Ref(mBootdFsmContext)))
        .Times(1);
    mFinishEarlyHmi.onEnter();
}

TEST_F(FinishEarlyHmiTest, must_set_value_handOffResponsibilitySent_in_onEnter_method)
{
    mFinishEarlyHmi.onEnter();
    EXPECT_THAT(mBootdFsmContext.isHandOffResponsibilitySent(), Eq(true));
}

TEST_F(FinishEarlyHmiTest, must_call_stopObservingUserStatus_in_onEnter_method)
{
    EXPECT_CALL(mMockIEarlyServicesController, stopObservingUserStatus()).Times(1);
    mFinishEarlyHmi.onEnter();
}

TEST_F(FinishEarlyHmiTest,
       must_switch_to_RequestEndScreen_in_onEnter_method_if_isEarlyHmiEndRequested)
{
    mBootdFsmContext.setEarlyHmiEndRequested();
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::RequestEndScreen)).Times(1);
    mFinishEarlyHmi.onEnter();
}

TEST_F(FinishEarlyHmiTest,
       must_switch_to_RequestEndScreen_in_onEnter_method_if_isForcedCompletionRequested)
{
    mBootdFsmContext.setForcedCompletionRequested();
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::RequestEndScreen)).Times(1);
    mFinishEarlyHmi.onEnter();
}

TEST_F(FinishEarlyHmiTest, must_switch_to_RequestEndScreen_in_endEarlyHmi_method)
{
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::RequestEndScreen)).Times(1);
    mFinishEarlyHmi.endEarlyHmi();
}

TEST_F(FinishEarlyHmiTest, must_call_enableDisplaying_in_onEnter_method)
{
    EXPECT_CALL(mMockIHwComposerSwitcher, enableDisplaying()).Times(1);
    mFinishEarlyHmi.onEnter();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
