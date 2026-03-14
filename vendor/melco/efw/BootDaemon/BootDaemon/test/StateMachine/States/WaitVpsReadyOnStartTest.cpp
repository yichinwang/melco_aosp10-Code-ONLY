/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitVpsReadyOnStart.h"

#include "BootdFsmContext.h"
#include "MockIBootdStateMachine.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::ReturnRef;
using ::testing::StrEq;
using ::testing::Test;

class WaitVpsReadyOnStartTest : public Test {
protected:
    WaitVpsReadyOnStartTest()
        : mWaitVpsReadyOnStart{mBootdStateMachineMock}
    {
        ON_CALL(mBootdStateMachineMock, context()).WillByDefault(ReturnRef(mContext));
    }

    BootdFsmContext mContext;
    NiceMock<MockIBootdStateMachine> mBootdStateMachineMock;

    WaitVpsReadyOnStart mWaitVpsReadyOnStart;
};

TEST_F(WaitVpsReadyOnStartTest, the_state_must_return_its_name)
{
    const char expectedStateName[] = "WaitVpsReadyOnStart";

    EXPECT_THAT(mWaitVpsReadyOnStart.getName(), StrEq(expectedStateName));
}

TEST_F(WaitVpsReadyOnStartTest,
       must_switch_to_WaitEarlyServicesTerminated_if_vpsReady_in_onEnter_method)
{
    mContext.setVpsReady();

    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::WaitEarlyServicesTerminated))
        .Times(1);

    mWaitVpsReadyOnStart.onEnter();
}

TEST_F(WaitVpsReadyOnStartTest, must_not_switch_state_in_onEnter_method_if_vps_is_not_ready)
{
    EXPECT_CALL(mBootdStateMachineMock, setState(_)).Times(0);

    mWaitVpsReadyOnStart.onEnter();
}

TEST_F(WaitVpsReadyOnStartTest,
       must_switch_to_WaitEarlyServicesTerminated_in_switchOnStatusChanged_if_switchOn_true)
{
    mContext.setSwitchOnStatus(true);

    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::WaitEarlyServicesTerminated))
        .Times(1);

    mWaitVpsReadyOnStart.switchOnStatusChanged();
}

TEST_F(WaitVpsReadyOnStartTest,
       must_not_switch_state_in_switchOnStatusChanged_method_if_switchOn_false)
{
    mContext.setSwitchOnStatus(false);

    EXPECT_CALL(mBootdStateMachineMock, setState(_)).Times(0);

    mWaitVpsReadyOnStart.switchOnStatusChanged();
}

TEST_F(WaitVpsReadyOnStartTest,
       must_switch_to_WaitShiftPositionNormal_if_earlyCameraStatus_changed_to_On)
{
    mContext.setEarlyCameraOn(true);

    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::WaitShiftPositionNormal));

    mWaitVpsReadyOnStart.earlyCameraStatusChanged();
}

TEST_F(WaitVpsReadyOnStartTest, must_not_switch_state_if_earlyCameraStatus_changed_to_off)
{
    mContext.setEarlyCameraOn(false);

    EXPECT_CALL(mBootdStateMachineMock, setState(_)).Times(0);

    mWaitVpsReadyOnStart.earlyCameraStatusChanged();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
