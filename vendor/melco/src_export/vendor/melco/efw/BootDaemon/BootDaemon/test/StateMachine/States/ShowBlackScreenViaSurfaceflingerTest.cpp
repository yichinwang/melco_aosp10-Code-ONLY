/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShowBlackScreenViaSurfaceflinger.h"

#include "MockIBootdStateMachine.h"
#include "MockIDispStatusSender.h"
#include "MockIEarlyHmiNotificationSender.h"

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

class ShowBlackScreenViaSurfaceflingerTest : public ::testing::Test {
public:
    ShowBlackScreenViaSurfaceflingerTest()
        : mShowBlackScreenViaSurfaceflinger{
              mMockIBootdStateMachine, mMockIEarlyHmiNotificationSender, mMockIDisplayStatusSender}
    {
        ON_CALL(mMockIBootdStateMachine, context()).WillByDefault(ReturnRef(mBootdFsmContext));
    }
    ~ShowBlackScreenViaSurfaceflingerTest() override;

    BootdFsmContext mBootdFsmContext;

    NiceMock<MockIBootdStateMachine> mMockIBootdStateMachine;
    NiceMock<MockIEarlyHmiNotificationSender> mMockIEarlyHmiNotificationSender;
    NiceMock<MockIDispStatusSender> mMockIDisplayStatusSender;

    ShowBlackScreenViaSurfaceflinger mShowBlackScreenViaSurfaceflinger;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
ShowBlackScreenViaSurfaceflingerTest::~ShowBlackScreenViaSurfaceflingerTest() {}

TEST_F(ShowBlackScreenViaSurfaceflingerTest, the_state_must_return_its_state_name)
{
    char expectedStateName[] = "ShowBlackScreenViaSurfaceflinger";
    EXPECT_THAT(mShowBlackScreenViaSurfaceflinger.getName(), StrEq(expectedStateName));
}

TEST_F(ShowBlackScreenViaSurfaceflingerTest,
       must_call_showBlackScreenViaSurfaceflinger_in_onEnter_method)
{
    EXPECT_CALL(mMockIEarlyHmiNotificationSender, showBlackScreenViaSurfaceflinger()).Times(1);
    mShowBlackScreenViaSurfaceflinger.onEnter();
}

TEST_F(ShowBlackScreenViaSurfaceflingerTest, must_call_sendDisplayOff_in_onEnter_method)
{
    EXPECT_CALL(mMockIDisplayStatusSender, sendDisplayOff()).Times(1);
    mShowBlackScreenViaSurfaceflinger.onEnter();
}

TEST_F(ShowBlackScreenViaSurfaceflingerTest,
       must_switch_to_FinishEarlyHmi_state_in_onEnter_method_if_Vps_is_ready)
{
    mBootdFsmContext.setVpsReady();
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::FinishEarlyHmi)).Times(1);
    mShowBlackScreenViaSurfaceflinger.onEnter();
}

TEST_F(ShowBlackScreenViaSurfaceflingerTest,
       must_switch_to_WaitFullHmiBlackScreen_state_in_vpsReady_method)
{
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::FinishEarlyHmi)).Times(1);
    mShowBlackScreenViaSurfaceflinger.vpsReady();
}

TEST_F(ShowBlackScreenViaSurfaceflingerTest,
       must_switch_to_SystemStateDetectionOnBlackScreen_state_in_userStatusChanged_method_if_UserOn)
{
    mBootdFsmContext.setUserStatusOn(true);
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::SystemStateDetectionOnBlackScreen))
        .Times(1);
    mShowBlackScreenViaSurfaceflinger.userStatusChanged();
}

TEST_F(
    ShowBlackScreenViaSurfaceflingerTest,
    must_not_switch_to_SystemStateDetectionOnBlackScreen_state_in_userStatusChanged_method_if_UserOn_false)
{
    mBootdFsmContext.setUserStatusOn(false);
    EXPECT_CALL(mMockIBootdStateMachine, setState(_)).Times(0);
    mShowBlackScreenViaSurfaceflinger.userStatusChanged();
}

TEST_F(ShowBlackScreenViaSurfaceflingerTest,
       must_switch_to_ShowTransparentScreenAfterBlackScreen_state_rvcDisplayCompleted_method)
{
    EXPECT_CALL(mMockIBootdStateMachine,
                setState(BootdStateId::ShowTransparentScreenAfterBlackScreen))
        .Times(1);
    mShowBlackScreenViaSurfaceflinger.rvcDisplayCompleted();
}

TEST_F(ShowBlackScreenViaSurfaceflingerTest, must_set_blackScreenBranch_true_in_context)
{
    mBootdFsmContext.setUserStatusOn(false);
    mShowBlackScreenViaSurfaceflinger.userStatusChanged();

    ASSERT_FALSE(mBootdFsmContext.isBlackScreenOrShutdownAnim());
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
