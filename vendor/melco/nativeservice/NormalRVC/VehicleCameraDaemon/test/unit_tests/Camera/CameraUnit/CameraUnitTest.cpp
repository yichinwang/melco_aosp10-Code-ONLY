/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/CameraUnit/CameraUnit.h"
#include "Camera/CameraControl/MockICameraModeContext.h"
#include "Camera/CameraHandler/MockIVideoInputTypeProvider.h"
#include "Camera/EventQueue/MockIEventQueue.h"
#include "Camera/EventQueue/MockIEventQueuePusher.h"
#include "ConfigProvider/MockICameraTypeProvider.h"
#include "Renderer/MockIDisplayInfoProvider.h"
#include "Renderer/MockISurfaceErrorHandler.h"
#include "Renderer/MockISurfaceHolder.h"
#include "Renderer/MockISurfaceManager.h"

#include <gtest/gtest.h>

using ::testing::_;
using ::testing::Mock;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class CameraUnitTest : public ::testing::Test {
protected:
    MockICameraTypeProvider mCameraTypeProvider;
    std::shared_ptr<MockIEventQueuePusher<ECameraEvent>> mCameraEventQueuePusher =
        std::make_shared<MockIEventQueuePusher<ECameraEvent>>();
    MockIDisplayInfoProvider mDisplayInfoProvider;
    MockISurfaceManager mSurfaceManager;
    MockISurfaceErrorHandler mSurfaceErrorHandler;
    std::shared_ptr<IEventQueue<CameraRequest>> mCameraRequestQueue =
        std::make_shared<MockIEventQueue<CameraRequest>>();
    std::shared_ptr<MockISurfaceHolder> mSurfaceHolder = std::make_shared<MockISurfaceHolder>();
    std::shared_ptr<MockICameraModeContext> mCameraModeContext =
        std::make_shared<MockICameraModeContext>();
};

TEST_F(CameraUnitTest, PositiveCase)
{
    EXPECT_CALL(mSurfaceManager, getCameraSurfaceHolder(_)).WillOnce(Return(mSurfaceHolder));
    EXPECT_CALL(*mSurfaceHolder, showSurface()).WillOnce(Return(true));
    EXPECT_CALL(*mSurfaceHolder, hideSurface()).WillOnce(Return(true));
    EXPECT_CALL(*mSurfaceHolder, isSurfaceVisible()).WillOnce(Return(false)).WillOnce(Return(true));

    std::unique_ptr<CameraUnit> mCameraUnit = std::make_unique<CameraUnit>(
        CarlineType::CL_DT25, ECameraTarget::MainCam, EOptionCamType::OC_NONE, mCameraTypeProvider,
        mCameraEventQueuePusher, mCameraRequestQueue, mDisplayInfoProvider, mSurfaceManager,
        mSurfaceErrorHandler, mCameraModeContext, mCameraModeContext,
        qcarcam_input_desc_t::QCARCAM_INPUT_MAX);
    mCameraUnit->open();

    EXPECT_TRUE(mCameraUnit->showSurface());
    EXPECT_TRUE(mCameraUnit->hideSurface());

    EXPECT_TRUE(mCameraUnit->getCameraResolution());
    EXPECT_TRUE(mCameraUnit->getScallingSettings());
    EXPECT_TRUE(mCameraUnit->getClippingSettings());
    EXPECT_TRUE(mCameraUnit->getMaintenanceControl());
    EXPECT_TRUE(mCameraUnit->getQCarCamWrapper());
    EXPECT_TRUE(mCameraUnit->getICameraRequestsHandler());
    EXPECT_TRUE(mCameraUnit->getICameraStateListener());
    EXPECT_TRUE(mCameraUnit->getCameraActor(CameraMode::CAM_IGN));
    EXPECT_TRUE(mCameraUnit->getCameraActor(CameraMode::CAM_SYS));
    EXPECT_TRUE(mCameraUnit->getCameraActor(CameraMode::CHATTERING));
    EXPECT_TRUE(mCameraUnit->getCameraActor(CameraMode::DIAG));
    EXPECT_TRUE(mCameraUnit->getCameraActor(CameraMode::ENG));
    EXPECT_TRUE(mCameraUnit->getCameraActor(CameraMode::MANUAL));
    EXPECT_TRUE(mCameraUnit->getCameraActor(CameraMode::REVERSE));
    EXPECT_TRUE(mCameraUnit->getCameraActor(CameraMode::SUSPEND));
    EXPECT_EQ(mCameraUnit->getCameraType(), CamType::CT_NOCAM);
    EXPECT_NE(mCameraUnit->getCameraType(), CamType::CT_ARVC);
    EXPECT_EQ(mCameraUnit->getCameraOptionType(), EOptionCamType::OC_NONE);
    EXPECT_EQ(mCameraUnit->isUnitStopped(), true);
    mCameraUnit->close();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
