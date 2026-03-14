/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/EventHandler/CameraRequestHandler.h"
#include "Camera/CameraHandler/MockICameraEventController.h"
#include "Camera/EventHandler/MockICameraMaintenanceEventController.h"

#include <thread>

using std::chrono_literals::operator""ms;
using ::testing::_;
using ::testing::Mock;

using namespace com::mitsubishielectric::ahu::normalrvc;

class CameraRequestHandlerTest : public ::testing::Test {
protected:
    MockICameraMaintenanceEventController mCameraMaintenanceController;
    MockICameraEventController mCameraEventController;
};

TEST_F(CameraRequestHandlerTest, PositiveTest)
{
    CameraRequestHandler mCameraRequestHandler{ECameraTarget::MainCam, mCameraEventController,
                                               mCameraMaintenanceController};
    std::this_thread::sleep_for(100ms);
}
