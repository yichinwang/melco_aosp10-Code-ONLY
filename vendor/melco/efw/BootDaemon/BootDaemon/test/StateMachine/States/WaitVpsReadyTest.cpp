/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitVpsReady.h"

#include "MockIBootdStateMachine.h"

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

class WaitVpsReadyTest : public ::testing::Test {
public:
    WaitVpsReadyTest()
        : mWaitVpsReady{mMockIBootdStateMachine}
    {
        ON_CALL(mMockIBootdStateMachine, context()).WillByDefault(ReturnRef(mBootdFsmContext));
    }
    ~WaitVpsReadyTest() override;

    BootdFsmContext mBootdFsmContext;

    NiceMock<MockIBootdStateMachine> mMockIBootdStateMachine;

    WaitVpsReady mWaitVpsReady;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
WaitVpsReadyTest::~WaitVpsReadyTest() {}

TEST_F(WaitVpsReadyTest, the_state_must_return_its_state_name)
{
    char expectedStateName[] = "WaitVpsReady";
    EXPECT_THAT(mWaitVpsReady.getName(), StrEq(expectedStateName));
}

TEST_F(WaitVpsReadyTest, must_switch_to_WaitAcceptButton_state_in_onEnter_method_if_VpsReady)
{
    mBootdFsmContext.setVpsReady();
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::WaitAcceptButton)).Times(1);
    mWaitVpsReady.onEnter();
}

TEST_F(WaitVpsReadyTest, must_not_switch_state_in_onEnter_method_if_VpsReady_false)
{
    EXPECT_CALL(mMockIBootdStateMachine, setState(_)).Times(0);
    mWaitVpsReady.onEnter();
}

TEST_F(WaitVpsReadyTest, must_switch_to_WaitAcceptButton_state_in_vpsReady_method)
{
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::WaitAcceptButton)).Times(1);
    mWaitVpsReady.vpsReady();
}

TEST_F(WaitVpsReadyTest,
       must_switch_to_ShowTransparentScreenViaSurfaceflinger_state_in_rvcDisplayCompleted_method)
{
    EXPECT_CALL(mMockIBootdStateMachine,
                setState(BootdStateId::ShowTransparentScreenViaSurfaceflinger))
        .Times(1);
    mWaitVpsReady.rvcDisplayCompleted();
}

TEST_F(
    WaitVpsReadyTest,
    must_switch_to_ShowBlackScreenViaSurfaceflinger_state_in_userStatusChanged_method_if_UserOn_false)
{
    mBootdFsmContext.setUserStatusOn(false);
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::ShowBlackScreenViaSurfaceflinger))
        .Times(1);
    mWaitVpsReady.userStatusChanged();
}

TEST_F(WaitVpsReadyTest, must_not_switch_state_in_userStatusChanged_method_if_UserOn)
{
    mBootdFsmContext.setUserStatusOn(true);
    EXPECT_CALL(mMockIBootdStateMachine, setState(_)).Times(0);
    mWaitVpsReady.userStatusChanged();
}

TEST_F(WaitVpsReadyTest,
       must_switch_to_ShutdownAnimationRequested_state_in_shutdownAnimationRequest_method)
{
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::ShutdownAnimationRequested))
        .Times(1);
    mWaitVpsReady.shutdownAnimationRequest();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
