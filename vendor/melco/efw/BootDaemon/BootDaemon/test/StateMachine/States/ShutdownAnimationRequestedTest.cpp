/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShutdownAnimationRequested.h"

#include "MockIBootdStateMachine.h"
#include "MockIEarlyHmiNotificationSender.h"
#include "MockIShutdownAnimationStatusSender.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::NiceMock;
using ::testing::ReturnRef;
using ::testing::StrEq;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

class ShutdownAnimationRequestedTest : public ::testing::Test {
public:
    ShutdownAnimationRequestedTest()
        : mShutdownAnimationRequested{mMockIBootdStateMachine, mMockIEarlyHmiNotificationSender,
                                      mMockIShutdownAnimationStatusSender}
    {
        ON_CALL(mMockIBootdStateMachine, context()).WillByDefault(ReturnRef(mContext));
    }
    ~ShutdownAnimationRequestedTest() override;

    BootdFsmContext mContext;
    NiceMock<MockIBootdStateMachine> mMockIBootdStateMachine;
    NiceMock<MockIEarlyHmiNotificationSender> mMockIEarlyHmiNotificationSender;
    NiceMock<MockIShutdownAnimationStatusSender> mMockIShutdownAnimationStatusSender;

    ShutdownAnimationRequested mShutdownAnimationRequested;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
ShutdownAnimationRequestedTest::~ShutdownAnimationRequestedTest() {}

TEST_F(ShutdownAnimationRequestedTest, the_state_must_return_its_state_name)
{
    char expectedStateName[] = "ShutdownAnimationRequested";
    EXPECT_THAT(mShutdownAnimationRequested.getName(), StrEq(expectedStateName));
}

TEST_F(ShutdownAnimationRequestedTest,
       must_call_showShutdownAnimationViaSurfaceflinger_in_onEnter_method)
{
    EXPECT_CALL(mMockIEarlyHmiNotificationSender, showShutdownAnimationViaSurfaceflinger())
        .Times(1);
    mShutdownAnimationRequested.onEnter();
}

TEST_F(ShutdownAnimationRequestedTest, must_call_sendShutdownAnimationShow_in_onEnter_method)
{
    EXPECT_CALL(mMockIShutdownAnimationStatusSender, sendShutdownAnimationShow()).Times(1);
    mShutdownAnimationRequested.onEnter();
}

TEST_F(ShutdownAnimationRequestedTest,
       must_switch_to_ShowBlackScreenViaSurfaceflinger_state_in_shutdownScreenDisplayEnd_method)
{
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::ShowBlackScreenViaSurfaceflinger))
        .Times(1);
    mShutdownAnimationRequested.shutdownScreenDisplayEnd();
}

TEST_F(ShutdownAnimationRequestedTest,
       must_switch_to_CancelShutdownAnimation_state_in_shutdownAnimationRequestCancel_method)
{
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::CancelShutdownAnimation)).Times(1);
    mShutdownAnimationRequested.shutdownAnimationRequestCancel();
}

TEST_F(ShutdownAnimationRequestedTest,
       must_call_sendShutdownAnimationHide_in_shutdownScreenDisplayEnd_method)
{
    EXPECT_CALL(mMockIShutdownAnimationStatusSender, sendShutdownAnimationHide()).Times(1);
    mShutdownAnimationRequested.shutdownScreenDisplayEnd();
}

TEST_F(ShutdownAnimationRequestedTest, must_set_blackScreenBranch_to_true_in_context)
{
    mShutdownAnimationRequested.shutdownAnimationRequestCancel();
    ASSERT_TRUE(mContext.isBlackScreenOrShutdownAnim());
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
