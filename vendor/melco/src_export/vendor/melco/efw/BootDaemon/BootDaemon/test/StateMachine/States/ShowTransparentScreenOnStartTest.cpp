/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShowTransparentScreenOnStart.h"

#include "BootdFsmContext.h"
#include "MockIAnimationController.h"
#include "MockIBootdStateMachine.h"
#include "MockIEarlyHmiNotificationSender.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using ::testing::_;
using ::testing::Eq;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::ReturnRef;
using ::testing::StrEq;
using ::testing::Test;

class ShowTransparentScreenOnStartTest : public Test {
protected:
    ShowTransparentScreenOnStartTest()
        : mShowTransparentScreenOnStart{mBootdStateMachineMock, mEarlyHmiNotificationSenderMock,
                                        mAnimationControllerMock}
    {
        ON_CALL(mBootdStateMachineMock, context()).WillByDefault(ReturnRef(mContext));
    }

    BootdFsmContext mContext;
    NiceMock<MockIBootdStateMachine> mBootdStateMachineMock;
    NiceMock<MockIEarlyHmiNotificationSender> mEarlyHmiNotificationSenderMock;
    NiceMock<MockIAnimationController> mAnimationControllerMock;

    ShowTransparentScreenOnStart mShowTransparentScreenOnStart;
};

TEST_F(ShowTransparentScreenOnStartTest, the_state_must_return_its_name)
{
    char expectedStateName[] = "ShowTransparentScreenOnStart";
    EXPECT_THAT(mShowTransparentScreenOnStart.getName(), StrEq(expectedStateName));
}

TEST_F(ShowTransparentScreenOnStartTest, must_call_displayTouchViaSurfaceflinger_in_onEnter_method)
{
    EXPECT_CALL(mEarlyHmiNotificationSenderMock, displayTouchViaSurfaceflinger()).Times(1);
    mShowTransparentScreenOnStart.onEnter();
}

TEST_F(ShowTransparentScreenOnStartTest,
       must_set_rvcOnAndrodPhase_value_in_context_in_vpsReady_method)
{
    mShowTransparentScreenOnStart.vpsReady();
    EXPECT_THAT(mContext.isRvcOnAndroidPhase(), Eq(true));
}

TEST_F(ShowTransparentScreenOnStartTest, must_switch_to_correct_state_in_rvcCancelation_method)
{
    auto expectedRandomState{BootdStateId::RequestDisplayStartupAnimationViaSurfaceflinger};
    EXPECT_CALL(mAnimationControllerMock, getNextDisplayState(_))
        .WillOnce(Return(expectedRandomState));

    EXPECT_CALL(mBootdStateMachineMock, setState(expectedRandomState)).Times(1);
    mShowTransparentScreenOnStart.rvcCancelation();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
