/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/CameraHandler/ErrorProcessing/CameraErrorHandler.h"
#include "Camera/CameraControl/MockICameraMaintenanceCtrl.h"

#include <gtest/gtest.h>
#include <qcarcam_types.h>

#include <chrono>
#include <memory>
#include <thread>

using namespace com::mitsubishielectric::ahu::normalrvc;
using std::chrono_literals::operator""ms;
using namespace ::testing;

class CameraErrorHandlerTest : public Test {
protected:
    CameraErrorHandlerTest() {}

    void SetUp() override { ASSERT_NE(mMaintenanceCtrl, nullptr); }

    std::shared_ptr<MockICameraMaintenanceCtrl> mMaintenanceCtrl{new MockICameraMaintenanceCtrl()};

    CameraErrorHandler mCameraErrorHandler{ECameraTarget::MainCam, mMaintenanceCtrl};
};

TEST_F(CameraErrorHandlerTest, error_received_once)
{
    mCameraErrorHandler.onCameraEvent(ECameraEvent::ECameraStarted);

    EXPECT_CALL(*mMaintenanceCtrl, stopMaintenance());

    mCameraErrorHandler.onQCarCamEvent(QCARCAM_EVENT_ERROR, 0u);

    EXPECT_CALL(*mMaintenanceCtrl, startMaintenance());
    std::this_thread::sleep_for(120ms);

    mCameraErrorHandler.onCameraEvent(ECameraEvent::ECameraStopped);
}

TEST_F(CameraErrorHandlerTest, error_received_few_times_within_100ms)
{
    mCameraErrorHandler.onCameraEvent(ECameraEvent::ECameraStarted);

    EXPECT_CALL(*mMaintenanceCtrl, stopMaintenance());

    mCameraErrorHandler.onQCarCamEvent(QCARCAM_EVENT_ERROR, 0u);
    mCameraErrorHandler.onQCarCamEvent(QCARCAM_EVENT_ERROR, 0u);
    mCameraErrorHandler.onQCarCamEvent(QCARCAM_EVENT_ERROR, 0u);

    EXPECT_CALL(*mMaintenanceCtrl, startMaintenance());
    std::this_thread::sleep_for(105ms);

    mCameraErrorHandler.onCameraEvent(ECameraEvent::ECameraStopped);
}

TEST_F(CameraErrorHandlerTest, error_received_few_times_after_100ms)
{
    mCameraErrorHandler.onCameraEvent(ECameraEvent::ECameraStarted);

    EXPECT_CALL(*mMaintenanceCtrl, stopMaintenance());

    mCameraErrorHandler.onQCarCamEvent(QCARCAM_EVENT_ERROR, 0u);
    EXPECT_CALL(*mMaintenanceCtrl, startMaintenance());
    std::this_thread::sleep_for(105ms);
    EXPECT_CALL(*mMaintenanceCtrl, stopMaintenance());
    mCameraErrorHandler.onQCarCamEvent(QCARCAM_EVENT_ERROR, 0u);
    EXPECT_CALL(*mMaintenanceCtrl, startMaintenance());
    std::this_thread::sleep_for(105ms);

    mCameraErrorHandler.onCameraEvent(ECameraEvent::ECameraStopped);
}
