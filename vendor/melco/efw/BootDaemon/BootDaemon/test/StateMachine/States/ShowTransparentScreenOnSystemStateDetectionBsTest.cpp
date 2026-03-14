/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShowTransparentScreenOnSystemStateDetectionBs.h"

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

using ::testing::NiceMock;
using ::testing::ReturnRef;
using ::testing::Test;

class ShowTransparentScreenOnSystemStateDetectionBsTest : public Test {
protected:
    ShowTransparentScreenOnSystemStateDetectionBsTest()
        : mShowTransparentScreenOnSystemStateBs{mBootdStateMachineMock,
                                                mEarlyHmiNotificationSenderMock}
    {
        ON_CALL(mBootdStateMachineMock, context()).WillByDefault(ReturnRef(mContext));
    }

    BootdFsmContext mContext;
    NiceMock<MockIBootdStateMachine> mBootdStateMachineMock;
    NiceMock<MockIEarlyHmiNotificationSender> mEarlyHmiNotificationSenderMock;

    ShowTransparentScreenOnSystemStateDetectionBs mShowTransparentScreenOnSystemStateBs;
};

TEST_F(ShowTransparentScreenOnSystemStateDetectionBsTest, trigger_destructors_for_all_destructors)
{
    auto showTransparentScreenOnSystemStateDetection{
        std::make_unique<ShowTransparentScreenOnSystemStateDetectionBs>(
            mBootdStateMachineMock, mEarlyHmiNotificationSenderMock)};
}

TEST_F(ShowTransparentScreenOnSystemStateDetectionBsTest, must_return_correct_state_name)
{
    auto expectedName{"ShowTransparentScreenOnSystemStateDetectionBs"};

    EXPECT_EQ(mShowTransparentScreenOnSystemStateBs.getName(), expectedName);
}

TEST_F(ShowTransparentScreenOnSystemStateDetectionBsTest, must_call_displayTouch_in_onEnter_method)
{
    EXPECT_CALL(mEarlyHmiNotificationSenderMock, displayTouchViaSurfaceflinger());

    mShowTransparentScreenOnSystemStateBs.onEnter();
}

TEST_F(ShowTransparentScreenOnSystemStateDetectionBsTest,
       must_switch_state_to_SystemStateDetectionOnBlackScreen_in_rvcCancelation)
{
    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::SystemStateDetectionOnBlackScreen));

    mShowTransparentScreenOnSystemStateBs.rvcCancelation();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
