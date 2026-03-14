/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "CameraIconManager/CameraIconHandler.h"
#include "CameraIconManager/MockICameraIconSubscription.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class CameraIconHandlerTest : public testing::Test {
protected:
    void SetUp() override { mCameraIconHandler.addListener(mCameraIconSubscription); }

    MockICameraIconSubscription mCameraIconSubscription;
    CameraIconHandler mCameraIconHandler{};
};

TEST_F(CameraIconHandlerTest, iconIsEnabledOnIgnition)
{
    EXPECT_CALL(mCameraIconSubscription,
                onCameraIconStatusChange(BnCameraIconManager::ENABLE_CAMERA_ICON))
        .Times(1);
    mCameraIconHandler.onIgnStatusChanged(true);
}

TEST_F(CameraIconHandlerTest, putIgnitionOff)
{
    EXPECT_CALL(mCameraIconSubscription,
                onCameraIconStatusChange(BnCameraIconManager::DEACTIVATE_CAMERA_ICON))
        .Times(1);
    mCameraIconHandler.onIgnStatusChanged(false);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
