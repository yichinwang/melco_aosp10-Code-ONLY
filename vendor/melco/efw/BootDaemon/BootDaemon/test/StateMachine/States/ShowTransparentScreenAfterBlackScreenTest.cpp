/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShowTransparentScreenAfterBlackScreen.h"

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
using ::testing::StrEq;

class ShowTransparentScreenAfterBlackScreenTest : public ::testing::Test {
protected:
    ShowTransparentScreenAfterBlackScreenTest()
        : mShowTransparentScreenAfterBlackScreen{mBootdStateMachineMock,
                                                 mEarlyHmiNotificationSenderMock}
    {
    }

    NiceMock<MockIBootdStateMachine> mBootdStateMachineMock;
    NiceMock<MockIEarlyHmiNotificationSender> mEarlyHmiNotificationSenderMock;

    ShowTransparentScreenAfterBlackScreen mShowTransparentScreenAfterBlackScreen;
};

TEST_F(ShowTransparentScreenAfterBlackScreenTest, the_state_must_return_its_state_name)
{
    char expectedStateName[] = "ShowTransparentScreenAfterBlackScreen";
    EXPECT_THAT(mShowTransparentScreenAfterBlackScreen.getName(), StrEq(expectedStateName));
}

TEST_F(ShowTransparentScreenAfterBlackScreenTest,
       must_call_displayTouchViaSurfaceflinger_in_onEnter_method)
{
    EXPECT_CALL(mEarlyHmiNotificationSenderMock, displayTouchViaSurfaceflinger()).Times(1);

    mShowTransparentScreenAfterBlackScreen.onEnter();
}

TEST_F(ShowTransparentScreenAfterBlackScreenTest,
       must_switch_to_ShowBlackScreenViaSurfaceflinger_in_rvcCancelation_method)
{
    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::ShowBlackScreenViaSurfaceflinger))
        .Times(1);

    mShowTransparentScreenAfterBlackScreen.rvcCancelation();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
