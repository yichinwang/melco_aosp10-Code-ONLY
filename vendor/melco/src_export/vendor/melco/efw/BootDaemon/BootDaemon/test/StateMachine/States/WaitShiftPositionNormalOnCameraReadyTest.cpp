/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitShiftPositionNormalOnCameraReady.h"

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

using ::testing::_;
using ::testing::NiceMock;
using ::testing::ReturnRef;
using ::testing::Test;

class WaitShiftPositionNormalOnCameraReadyTest : public Test {
protected:
    WaitShiftPositionNormalOnCameraReadyTest()
        : mWaitShifPositionNormalOnCameraReady{mBootdStateMachineMock, mEarlyHmiNotificationSender}
    {
        ON_CALL(mBootdStateMachineMock, context()).WillByDefault(ReturnRef(mContext));
    }

    BootdFsmContext mContext;
    NiceMock<MockIBootdStateMachine> mBootdStateMachineMock;
    NiceMock<MockIEarlyHmiNotificationSender> mEarlyHmiNotificationSender;

    WaitShiftPositionNormalOnCameraReady mWaitShifPositionNormalOnCameraReady;
};

TEST_F(WaitShiftPositionNormalOnCameraReadyTest, trigger_destructors_for_all_memory_types)
{
    auto waitShiftPositionNormalOnCameraReady{
        std::make_unique<WaitShiftPositionNormalOnCameraReady>(mBootdStateMachineMock,
                                                               mEarlyHmiNotificationSender)};
}

TEST_F(WaitShiftPositionNormalOnCameraReadyTest, must_return_corerct_state_name)
{
    auto expectedName{"WaitShiftPositionNormalOnCameraReady"};
    EXPECT_EQ(mWaitShifPositionNormalOnCameraReady.getName(), expectedName);
}

TEST_F(WaitShiftPositionNormalOnCameraReadyTest, must_call_hideTouchScreen_in_onExit_method)
{
    EXPECT_CALL(mEarlyHmiNotificationSender, hideTouchScreen());

    mWaitShifPositionNormalOnCameraReady.onExit();
}

TEST_F(WaitShiftPositionNormalOnCameraReadyTest,
       must_switch_to_WaitCameraReady_if_earlyCameraStatus_changed_to_Off)
{
    mContext.setEarlyCameraOn(false);

    EXPECT_CALL(mBootdStateMachineMock, setState(BootdStateId::WaitCameraReady));

    mWaitShifPositionNormalOnCameraReady.earlyCameraStatusChanged();
}

TEST_F(WaitShiftPositionNormalOnCameraReadyTest,
       must_not_switch_state_if_earlyCameraReady_changed_to_on)
{
    mContext.setEarlyCameraOn(true);

    EXPECT_CALL(mBootdStateMachineMock, setState(_)).Times(0);

    mWaitShifPositionNormalOnCameraReady.earlyCameraStatusChanged();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
