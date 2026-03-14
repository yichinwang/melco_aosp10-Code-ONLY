/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ManualModeControllerSmart.h"
#include "CameraDaemonConstants.h"
#include "MockICameraActor.h"
#include "MockIEventQueue.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const uint16_t MAX_SPEED{128};                      // 12.8 km/h
const uint16_t MAX_SPEED_SIG{MAX_SPEED * 16 / 10};  // 12.8 km/h
}  // namespace

using testing::Return;

class ManualModeControllerSmartTest : public testing::Test {
protected:
    MockICameraActor mManualControl;
    MockICameraActor mShiftActor;

    ManualModeControllerSmart mManualModeController{mManualControl, mShiftActor, MAX_SPEED};
};

TEST_F(ManualModeControllerSmartTest, StartSuccess)
{
    EXPECT_CALL(mManualControl, enable()).WillOnce(Return(true));

    mManualModeController.onSpeed({MAX_SPEED - 1, MAX_SPEED_SIG - 1});
    EXPECT_TRUE(mManualModeController.enable());
}
TEST_F(ManualModeControllerSmartTest, StartSuccessWithHighSpeed)  // according to CACDF-98589
{
    EXPECT_CALL(mManualControl, enable()).WillOnce(Return(true));

    mManualModeController.onSpeed({MAX_SPEED + 1, MAX_SPEED_SIG + 1});
    EXPECT_TRUE(mManualModeController.enable());
}

TEST_F(ManualModeControllerSmartTest, StopByImageDefeatPressed)
{
    EXPECT_CALL(mManualControl, disable()).WillOnce(Return(true));

    mManualModeController.onImageDefeat(EImageDefeat::PRESSED);
}

TEST_F(ManualModeControllerSmartTest, DoNotStopByImageDefeatNotPressed)
{
    EXPECT_CALL(mManualControl, disable()).Times(0);

    mManualModeController.onImageDefeat(EImageDefeat::NOT_PRESSED);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
