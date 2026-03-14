/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShowTransparentScreenOnEarlyPhase.h"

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

class ShowTransparentScreenOnEarlyPhaseTest : public Test {
protected:
    ShowTransparentScreenOnEarlyPhaseTest()
        : mShowTransparentScreenOnEarlyPhase{mBootdStateMachineMock,
                                             mEarlyHmiNotificationSenderMock}
    {
        ON_CALL(mBootdStateMachineMock, context()).WillByDefault(ReturnRef(mContext));
    }

    BootdFsmContext mContext;
    NiceMock<MockIEarlyHmiNotificationSender> mEarlyHmiNotificationSenderMock;
    NiceMock<MockIBootdStateMachine> mBootdStateMachineMock;

    ShowTransparentScreenOnEarlyPhase mShowTransparentScreenOnEarlyPhase;
};

TEST_F(ShowTransparentScreenOnEarlyPhaseTest, trigger_destructros_for_different_memory_types)
{
    auto showTransparentScreenOnEarlyPhase{std::make_unique<ShowTransparentScreenOnEarlyPhase>(
        mBootdStateMachineMock, mEarlyHmiNotificationSenderMock)};
}

TEST_F(ShowTransparentScreenOnEarlyPhaseTest, must_return_correct_state_name)
{
    const auto expectedName{"ShowTransparentScreenOnEarlyPhase"};

    EXPECT_EQ(mShowTransparentScreenOnEarlyPhase.getName(), expectedName);
}

TEST_F(ShowTransparentScreenOnEarlyPhaseTest, must_call_displayTouch_in_onEnter_method)
{
    EXPECT_CALL(mEarlyHmiNotificationSenderMock, displayTouchViaSurfaceflinger());

    mShowTransparentScreenOnEarlyPhase.onEnter();
}

TEST_F(ShowTransparentScreenOnEarlyPhaseTest,
       must_swith_to_SystemStateDetectionOnEarlyRvc_in_rvcCancelation_method)
{
    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::SystemStateDetectionOnEarlyRvc));

    mShowTransparentScreenOnEarlyPhase.rvcCancelation();
}

TEST_F(ShowTransparentScreenOnEarlyPhaseTest, must_set_rvcOnAndroid_in_vpsReady_method)
{
    mShowTransparentScreenOnEarlyPhase.vpsReady();

    ASSERT_TRUE(mContext.isRvcOnAndroidPhase());
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
