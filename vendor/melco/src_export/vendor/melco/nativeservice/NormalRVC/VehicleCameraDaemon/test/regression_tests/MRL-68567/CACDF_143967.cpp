/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#ifndef com_mitsubishielectric_ahu_normalrvc_CACDF_143967_H_
#define com_mitsubishielectric_ahu_normalrvc_CACDF_143967_H_

#include "Camera/CameraControl/MockICameraMaintenanceCtrl.h"
#include "Camera/CameraHandler/ErrorProcessing/CameraErrorHandler.h"

#include <gtest/gtest.h>
#include <qcarcam_types.h>

#include <chrono>
#include <memory>
#include <thread>

using namespace ::testing;
using namespace std::chrono_literals;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class CACDF_143967 {
public:
    void setUpSequence()
    {
        ASSERT_NE(mMaintenanceCtrl, nullptr);
        mCameraErrorHandler.onCameraEvent(ECameraEvent::ECameraStarted);

        EXPECT_CALL(*mMaintenanceCtrl, stopMaintenance());

        mCameraErrorHandler.onQCarCamEvent(QCARCAM_EVENT_ERROR, 0u);

        EXPECT_CALL(*mMaintenanceCtrl, startMaintenance());
        std::this_thread::sleep_for(120ms);

        mCameraErrorHandler.onCameraEvent(ECameraEvent::ECameraStopped);
    }

private:
    std::shared_ptr<MockICameraMaintenanceCtrl> mMaintenanceCtrl{new MockICameraMaintenanceCtrl()};

    CameraErrorHandler mCameraErrorHandler{ECameraTarget::MainCam, mMaintenanceCtrl};
};

TEST(CACDF_143967, test)
{
    CACDF_143967 testSuite;

    testSuite.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

#endif  // com_mitsubishielectric_ahu_normalrvc_CACDF_143967_H_
