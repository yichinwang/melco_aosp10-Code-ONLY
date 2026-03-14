/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ManualMode/ManualModeController.h"
#include "Base/StateMachine/MockIActor.h"
#include "Camera/CameraControl/MockICameraActor.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using testing::Return;

class ManualModeControllerTest : public testing::Test {
protected:
    void SetUp() override { ASSERT_TRUE(mManualControl); }
    std::shared_ptr<MockICameraActor> mManualControl{new MockICameraActor};
    std::shared_ptr<MockICameraActor> mShiftActor{new MockICameraActor};

    MockIActor mActorDisableListener;

    ManualModeController mManualModeController{mManualControl, mShiftActor};
};

TEST_F(ManualModeControllerTest, StopSuccess)
{
    EXPECT_CALL(*mManualControl, disable()).WillOnce(Return(true));
    EXPECT_CALL(mActorDisableListener, disable()).Times(1);

    mManualModeController.addListener(mActorDisableListener);
    EXPECT_TRUE(mManualModeController.disable());
}

TEST_F(ManualModeControllerTest, StopFail)
{
    EXPECT_CALL(*mManualControl, disable()).WillOnce(Return(false));
    EXPECT_CALL(mActorDisableListener, disable()).Times(1);

    mManualModeController.addListener(mActorDisableListener);
    EXPECT_FALSE(mManualModeController.disable());
}

TEST_F(ManualModeControllerTest, StopByParking)
{
    EXPECT_CALL(*mShiftActor, disable()).WillOnce(Return(true));

    mManualModeController.onShiftLeverPositionNotified(EShiftLeverPosition::PARK);
}

TEST_F(ManualModeControllerTest, CheckDoubleParking)
{
    EXPECT_CALL(*mShiftActor, disable()).WillOnce(Return(true));

    mManualModeController.onShiftLeverPositionNotified(EShiftLeverPosition::PARK);
    mManualModeController.onShiftLeverPositionNotified(EShiftLeverPosition::PARK);
}

TEST_F(ManualModeControllerTest, StopBySpeedExceeding)
{
    EXPECT_CALL(*mManualControl, disable()).WillOnce(Return(true));
    EXPECT_CALL(mActorDisableListener, disable()).Times(1);

    mManualModeController.addListener(mActorDisableListener);
    mManualModeController.onTimerExpired();
}

TEST_F(ManualModeControllerTest, EnableActor)
{
    EXPECT_CALL(*mManualControl, enable()).WillOnce(Return(true));

    EXPECT_TRUE(mManualModeController.enable());
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
