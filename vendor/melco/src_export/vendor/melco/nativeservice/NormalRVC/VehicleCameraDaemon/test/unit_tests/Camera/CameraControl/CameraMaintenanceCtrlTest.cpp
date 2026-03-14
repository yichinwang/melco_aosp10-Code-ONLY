/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "Camera/CameraControl/CameraMaintenanceCtrl.h"
#include "Camera/EventQueue/EventTypes/CameraRequest.h"
#include "Camera/EventQueue/MockIEventQueue.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class CameraMaintenanceCtrlTest : public ::testing::Test {
protected:
    std::shared_ptr<MockIEventQueue<CameraRequest>> mCameraRequestQueue =
        std::make_shared<MockIEventQueue<CameraRequest>>();

    CameraMaintenanceCtrl mCameraMaintenanceCtrl{ECameraTarget::MainCam, mCameraRequestQueue};
};

TEST_F(CameraMaintenanceCtrlTest, startStop_success)
{
    EXPECT_CALL(*mCameraRequestQueue,
                putEvent(CameraRequest(ECameraRequests::ECameraStartStopMaintenance,
                                       ECameraTarget::MainCam)))
        .Times(1);

    mCameraMaintenanceCtrl.startStopMaintenance();
}

TEST_F(CameraMaintenanceCtrlTest, stopStart_success)
{
    EXPECT_CALL(*mCameraRequestQueue,
                putEvent(CameraRequest(ECameraRequests::ECameraStopStartMaintenance,
                                       ECameraTarget::MainCam)))
        .Times(1);

    mCameraMaintenanceCtrl.stopStartMaintenance();
}

TEST_F(CameraMaintenanceCtrlTest, start_success)
{
    EXPECT_CALL(
        *mCameraRequestQueue,
        putEvent(CameraRequest(ECameraRequests::ECameraStartMaintenance, ECameraTarget::MainCam)))
        .Times(1);

    mCameraMaintenanceCtrl.startMaintenance();
}

TEST_F(CameraMaintenanceCtrlTest, stop_success)
{
    EXPECT_CALL(
        *mCameraRequestQueue,
        putEvent(CameraRequest(ECameraRequests::ECameraStopMaintenance, ECameraTarget::MainCam)))
        .Times(1);

    mCameraMaintenanceCtrl.stopMaintenance();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
