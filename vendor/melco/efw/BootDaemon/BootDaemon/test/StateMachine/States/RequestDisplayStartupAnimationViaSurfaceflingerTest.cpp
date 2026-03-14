/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RequestDisplayStartupAnimationViaSurfaceflinger.h"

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

using ::testing::NiceMock;
using ::testing::ReturnRef;
using ::testing::StrEq;

class RequestDisplayStartupAnimationViaSurfaceflingerTest : public ::testing::Test {
public:
    RequestDisplayStartupAnimationViaSurfaceflingerTest()
        : mRequestDisplayStartupAnimationViaSurfaceflinger{
              mMockIBootdStateMachine, mMockIEarlyHmiNotificationSender, mMockIDisplayStatusSender}
    {
        ON_CALL(mMockIBootdStateMachine, context()).WillByDefault(ReturnRef(mBootdFsmContext));
    }
    ~RequestDisplayStartupAnimationViaSurfaceflingerTest() override;

    BootdFsmContext mBootdFsmContext;

    NiceMock<MockIBootdStateMachine> mMockIBootdStateMachine;
    NiceMock<MockIEarlyHmiNotificationSender> mMockIEarlyHmiNotificationSender;
    NiceMock<MockIDispStatusSender> mMockIDisplayStatusSender;

    RequestDisplayStartupAnimationViaSurfaceflinger
        mRequestDisplayStartupAnimationViaSurfaceflinger;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
RequestDisplayStartupAnimationViaSurfaceflingerTest::
    ~RequestDisplayStartupAnimationViaSurfaceflingerTest()
{
}

TEST_F(RequestDisplayStartupAnimationViaSurfaceflingerTest, the_state_must_return_its_state_name)
{
    char expectedStateName[] = "RequestDisplayStartupAnimationViaSurfaceflinger";
    EXPECT_THAT(mRequestDisplayStartupAnimationViaSurfaceflinger.getName(),
                StrEq(expectedStateName));
}

TEST_F(RequestDisplayStartupAnimationViaSurfaceflingerTest,
       must_call_showStartupAnimation_in_onEnter_method)
{
    EXPECT_CALL(mMockIEarlyHmiNotificationSender, showStartupAnimationViaSurfaceflinger()).Times(1);
    mRequestDisplayStartupAnimationViaSurfaceflinger.onEnter();
}

TEST_F(RequestDisplayStartupAnimationViaSurfaceflingerTest,
       must_send_splashScreenDisplay_in_onEnter_method)
{
    EXPECT_CALL(mMockIDisplayStatusSender, sendSplashscreenDisplay()).Times(1);
    mRequestDisplayStartupAnimationViaSurfaceflinger.onEnter();
}

TEST_F(RequestDisplayStartupAnimationViaSurfaceflingerTest,
       must_switch_to_waitStartupAnimationComplete_state_in_onEnter_method)
{
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::WaitStartupAnimationComplete))
        .Times(1);
    mRequestDisplayStartupAnimationViaSurfaceflinger.onEnter();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
