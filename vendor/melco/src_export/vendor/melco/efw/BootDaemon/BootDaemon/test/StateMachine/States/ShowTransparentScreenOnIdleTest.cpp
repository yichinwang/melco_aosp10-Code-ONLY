/*
 * COPYRIGHT (C) 2012 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShowTransparentScreenOnIdle.h"

#include "BootdFsmContext.h"
#include "MockIBootdStateMachine.h"
#include "MockIEarlyHmiNotificationSender.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using ::testing::Eq;
using ::testing::NiceMock;
using ::testing::ReturnRef;
using ::testing::StrEq;

class ShowTransparentScreenOnIdleTest : public ::testing::Test {
protected:
    ShowTransparentScreenOnIdleTest()
        : mShowTransparentScreenOnIdle{mBootdStateMachineMock, mEarlyHmiNotificationSenderMock}
    {
        ON_CALL(mBootdStateMachineMock, context()).WillByDefault(ReturnRef(mContext));
    }

    BootdFsmContext mContext;
    NiceMock<MockIBootdStateMachine> mBootdStateMachineMock;
    NiceMock<MockIEarlyHmiNotificationSender> mEarlyHmiNotificationSenderMock;

    ShowTransparentScreenOnIdle mShowTransparentScreenOnIdle;
};

TEST_F(ShowTransparentScreenOnIdleTest, the_state_must_return_its_name)
{
    const char expectedStateName[] = "ShowTransparentScreenOnIdle";
    EXPECT_THAT(mShowTransparentScreenOnIdle.getName(), StrEq(expectedStateName));
    mShowTransparentScreenOnIdle.getName();
}

TEST_F(ShowTransparentScreenOnIdleTest, must_call_displayTouchViaSurfaceflinger_in_onEnter_method)
{
    EXPECT_CALL(mEarlyHmiNotificationSenderMock, displayTouchViaSurfaceflinger()).Times(1);
    mShowTransparentScreenOnIdle.onEnter();
}

TEST_F(ShowTransparentScreenOnIdleTest,
       must_set_rvcOnAndtroidPhase_value_in_Context_in_VpsReady_method)
{
    mShowTransparentScreenOnIdle.vpsReady();
    EXPECT_THAT(mContext.isRvcOnAndroidPhase(), Eq(true));
}

TEST_F(ShowTransparentScreenOnIdleTest, must_switch_to_RequestSplashScreen_in_rvcCancelation_method)
{
    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::RequestSplashScreen)).Times(1);
    mShowTransparentScreenOnIdle.rvcCancelation();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
