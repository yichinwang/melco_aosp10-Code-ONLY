/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CancelShutdownAnimation.h"

#include "MockIAnimationController.h"
#include "MockIBootdStateMachine.h"
#include "MockIEarlyHmiNotificationSender.h"
#include "MockIShutdownAnimationStatusSender.h"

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

class CancelShutdownAnimationTest : public ::testing::Test {
public:
    CancelShutdownAnimationTest()
        : mCancelShutdownAnimation{mMockIBootdStateMachine, mMockIEarlyHmiNotificationSender,
                                   mMockIShutdownAnimationStatusSender, mMockIAnimationController}
    {
        ON_CALL(mMockIBootdStateMachine, context()).WillByDefault(ReturnRef(mContext));
    }
    ~CancelShutdownAnimationTest() override;

    BootdFsmContext mContext;

    NiceMock<MockIBootdStateMachine> mMockIBootdStateMachine;
    NiceMock<MockIEarlyHmiNotificationSender> mMockIEarlyHmiNotificationSender;
    NiceMock<MockIShutdownAnimationStatusSender> mMockIShutdownAnimationStatusSender;
    NiceMock<MockIAnimationController> mMockIAnimationController;

    CancelShutdownAnimation mCancelShutdownAnimation;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
CancelShutdownAnimationTest::~CancelShutdownAnimationTest() {}

TEST_F(CancelShutdownAnimationTest, the_state_must_return_its_state_name)
{
    char expectedStateName[] = "CancelShutdownAnimation";
    EXPECT_THAT(mCancelShutdownAnimation.getName(), StrEq(expectedStateName));
}

TEST_F(CancelShutdownAnimationTest, must_call_cancelShutdownAnimation_in_onEnter_method)
{
    EXPECT_CALL(mMockIEarlyHmiNotificationSender, cancelShutdownAnimation()).Times(1);
    mCancelShutdownAnimation.onEnter();
}

TEST_F(CancelShutdownAnimationTest, must_switch_to_correct_state_in_shutdownScreenDisplayEnd_method)
{
    auto randomExpectedState{BootdStateId::ShowDiViaSurfaceflinger};
    ON_CALL(mMockIAnimationController, getNextDisplayState(_))
        .WillByDefault(Return(randomExpectedState));
    EXPECT_CALL(mMockIBootdStateMachine, setState(randomExpectedState)).Times(1);
    mCancelShutdownAnimation.shutdownScreenDisplayEnd();
}

TEST_F(CancelShutdownAnimationTest, must_call_sendShutdownAnimationHide_in_onExit_method)
{
    EXPECT_CALL(mMockIShutdownAnimationStatusSender, sendShutdownAnimationHide()).Times(1);
    mCancelShutdownAnimation.onExit();
}

TEST_F(CancelShutdownAnimationTest, must_set_blackScreenBranch_false_in_context)
{
    mCancelShutdownAnimation.onExit();

    ASSERT_FALSE(mContext.isBlackScreenOrShutdownAnim());
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
