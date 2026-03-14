/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RequestSplashScreen.h"

#include "MockIBootdStateMachine.h"
#include "MockIDispStatusSender.h"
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
using ::testing::ReturnRef;
using ::testing::StrEq;

class RequestSplashScreenTest : public ::testing::Test {
protected:
    RequestSplashScreenTest()
        : mRequestSplashScreen{mMockIBootDaemonStateMachine, mMockIEarlyHmiNotificationSender,
                               mMockIDisplayStatusSender}
    {
        ON_CALL(mMockIBootDaemonStateMachine, context()).WillByDefault(ReturnRef(mContext));
    }

    ~RequestSplashScreenTest() override;

    BootdFsmContext mContext;

    NiceMock<MockIBootdStateMachine> mMockIBootDaemonStateMachine;
    NiceMock<MockIEarlyHmiNotificationSender> mMockIEarlyHmiNotificationSender;
    NiceMock<MockIDispStatusSender> mMockIDisplayStatusSender;

    RequestSplashScreen mRequestSplashScreen;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
RequestSplashScreenTest::~RequestSplashScreenTest() {}

TEST_F(RequestSplashScreenTest, the_state_must_return_its_state_name)
{
    char expectedStateName[] = "RequestSplashScreen";
    EXPECT_THAT(mRequestSplashScreen.getName(), StrEq(expectedStateName));
}

TEST_F(RequestSplashScreenTest, must_call_displaySplashScreenViaSurfaceflinger_in_onEnter_method)
{
    EXPECT_CALL(mMockIEarlyHmiNotificationSender, displaySplashScreenViaSurfaceflinger()).Times(1);
    mRequestSplashScreen.onEnter();
}

TEST_F(RequestSplashScreenTest, must_call_sendSplashscreenDisplay_in_onEnter_method)
{
    EXPECT_CALL(mMockIDisplayStatusSender, sendSplashscreenDisplay()).Times(1);
    mRequestSplashScreen.onEnter();
}

TEST_F(RequestSplashScreenTest, must_set_startupAnimRequested_argument_to_true_in_onExit_method)
{
    mRequestSplashScreen.onExit();
    EXPECT_THAT(mContext.isStartupAnimationRequested(), Eq(true));
}

TEST_F(RequestSplashScreenTest, must_switch_to_WaitVpsReadyOnIdle_in_splashScreenDisplayEnd_method)
{
    EXPECT_CALL(mMockIBootDaemonStateMachine, setState(BootdStateId::WaitVpsReadyOnIdle)).Times(1);
    mRequestSplashScreen.splashscreenDisplayEnd();
}

TEST_F(RequestSplashScreenTest,
       must_switch_to_ShowTransparentScreenOnIdle_in_rvcDisplayCompleted_method)
{
    EXPECT_CALL(mMockIBootDaemonStateMachine, setState(BootdStateId::ShowTransparentScreenOnIdle))
        .Times(1);
    mRequestSplashScreen.rvcDisplayCompleted();
}

TEST_F(RequestSplashScreenTest,
       must_switch_to_ShowBlackScreenViaSurfaceflinger_in_userStatusChanged_method_if_userOff)
{
    mContext.setUserStatusOn(false);
    EXPECT_CALL(mMockIBootDaemonStateMachine,
                setState(BootdStateId::ShowBlackScreenViaSurfaceflinger))
        .Times(1);
    mRequestSplashScreen.userStatusChanged();
}

TEST_F(RequestSplashScreenTest, must_not_switch_state_in_userStatusChanged_method_if_userOn)
{
    mContext.setUserStatusOn(true);
    EXPECT_CALL(mMockIBootDaemonStateMachine, setState(_)).Times(0);
    mRequestSplashScreen.userStatusChanged();
}

TEST_F(RequestSplashScreenTest, must_switch_to_ShutdownAnimationRequested)
{
    EXPECT_CALL(mMockIBootDaemonStateMachine, setState(BootdStateId::ShutdownAnimationRequested));
    mRequestSplashScreen.shutdownAnimationRequest();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
