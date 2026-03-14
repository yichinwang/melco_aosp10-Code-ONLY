/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ManualMode/ManualModeControllerSmart.h"
#include "Camera/CameraControl/MockICameraActor.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using testing::Return;

class ManualModeControllerSmartTest : public testing::Test {
protected:
    void SetUp() override { ASSERT_TRUE(mManualControl); }
    std::shared_ptr<MockICameraActor> mManualControl{new MockICameraActor};
    std::shared_ptr<MockICameraActor> mShiftControl{new MockICameraActor};

    ManualModeControllerSmart mManualModeController{mManualControl, mShiftControl};
};

TEST_F(ManualModeControllerSmartTest, StopByImageDefeatPressed)
{
    EXPECT_CALL(*mManualControl, disable()).WillOnce(Return(true));
    CameraDisplayViewData data;
    data.CameraImageDefeatSts = EImageDefeat::PRESSED;

    mManualModeController.onCameraDisplayNotification(data);
}

TEST_F(ManualModeControllerSmartTest, DoNotStopByImageDefeatNotPressed)
{
    EXPECT_CALL(*mManualControl, disable()).Times(0);

    CameraDisplayViewData data;
    data.CameraImageDefeatSts = EImageDefeat::NOT_PRESSED;

    mManualModeController.onCameraDisplayNotification(data);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
