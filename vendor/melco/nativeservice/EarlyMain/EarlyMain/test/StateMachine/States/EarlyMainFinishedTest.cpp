/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyMainFinished.h"

#include "EarlyMainFsmContext.h"

#include "IBootDaemonNotificationSenderMock.h"
#include "IDisplayResourceReleaserMock.h"
#include "IEarlyMainStateMachineMock.h"
#include "IVcpuInfoControllerMock.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using ::testing::NiceMock;
using ::testing::ReturnRef;
using ::testing::Test;

class EarlyMainFinishedTest : public Test {
protected:
    EarlyMainFinishedTest()
        : mEarlyMainFinished{mEarlyMainStateMachineMock, mBootDaemonNotificationSenderMock,
                             mVcpuInfoControllerMock, mDisplayResourceReleaserMock}
    {
        ON_CALL(mEarlyMainStateMachineMock, context()).WillByDefault(ReturnRef(mContext));
    }

    EarlyMainFsmContext mContext;

    NiceMock<IEarlyMainStateMachineMock> mEarlyMainStateMachineMock;
    NiceMock<IBootDaemonNotificationSenderMock> mBootDaemonNotificationSenderMock;
    NiceMock<IVcpuInfoControllerMock> mVcpuInfoControllerMock;
    NiceMock<IDisplayResourceReleaserMock> mDisplayResourceReleaserMock;

    EarlyMainFinished mEarlyMainFinished;
};

TEST_F(EarlyMainFinishedTest, must_return_correct_state_name)
{
    const auto expectedName{"EarlyMainFinished"};

    EXPECT_EQ(mEarlyMainFinished.getName(), expectedName);
}

TEST_F(
    EarlyMainFinishedTest,
    must_call_earlyServicesFinishedStartupAndSplash_in_onEnter_method_if_anim_and_splash_have_been_displayed)
{
    mContext.setSplashScreenDisplayed(true);
    mContext.setStartupAnimationDisplayed(true);

    EXPECT_CALL(mBootDaemonNotificationSenderMock, earlyServicesFinishedStartupAndSplash());

    mEarlyMainFinished.onEnter();
}

TEST_F(
    EarlyMainFinishedTest,
    must_call_earlyServicesFinishedStartupAnimDisplayed_in_onEnter_method_if_only_anim_was_displayed)
{
    mContext.setSplashScreenDisplayed(false);
    mContext.setStartupAnimationDisplayed(true);

    EXPECT_CALL(mBootDaemonNotificationSenderMock, earlyServicesFinishedStartupAnimDisplayed());

    mEarlyMainFinished.onEnter();
}

TEST_F(EarlyMainFinishedTest,
       must_call_earlyServicesFinished_if_neither_anim_not_splash_were_displayed)
{
    mContext.setSplashScreenDisplayed(false);
    mContext.setStartupAnimationDisplayed(false);

    EXPECT_CALL(mBootDaemonNotificationSenderMock, earlyServicesFinished());

    mEarlyMainFinished.onEnter();
}

TEST_F(EarlyMainFinishedTest, must_stopPollingVcpuNodes_in_onEnter_method)
{
    EXPECT_CALL(mVcpuInfoControllerMock, stopPollingVcpuNodes());

    mEarlyMainFinished.onEnter();
}

TEST_F(EarlyMainFinishedTest, must_switch_to_WaitSuspend_state)
{
    EXPECT_CALL(mEarlyMainStateMachineMock, setState(EarlyMainStateId::WaitSuspend));

    mEarlyMainFinished.onEnter();
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
