/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/CameraUnit/CameraUnitFactory.h"
#include "Camera/CameraControl/MockICameraModeContext.h"
#include "Camera/CameraHandler/MockIVideoInputTypeProvider.h"
#include "Camera/EventQueue/MockIEventQueue.h"
#include "ConfigProvider/MockICameraTypeProvider.h"
#include "Renderer/MockIDisplayInfoProvider.h"
#include "Renderer/MockISurfaceErrorHandler.h"
#include "Renderer/MockISurfaceManager.h"

#include <gtest/gtest.h>

using ::testing::_;
using ::testing::Mock;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class CameraUnitFactoryTest : public ::testing::Test {
protected:
    CarlineType mCarline{CarlineType::CL_DP};
    MockICameraTypeProvider mCameraTypeProvider;
    std::shared_ptr<IEventQueue<InternalCameraEvent>> mEventQueue =
        std::make_shared<MockIEventQueue<InternalCameraEvent>>();
    MockIDisplayInfoProvider mDisplayInfoProvider;
    MockISurfaceManager mSurfaceManager;
    MockISurfaceErrorHandler mSurfaceErrorHandler;
    MockIVideoInputTypeProvider mVideoInputTypeProvider;
    std::shared_ptr<IEventQueue<CameraRequest>> mCameraRequestQueuePusher =
        std::make_shared<MockIEventQueue<CameraRequest>>();
    std::shared_ptr<MockICameraModeContext> mCameraModeContext =
        std::make_shared<MockICameraModeContext>();
    CameraUnitFactory mCameraUnitFactory{mCarline,
                                         mCameraTypeProvider,
                                         mEventQueue,
                                         mDisplayInfoProvider,
                                         mSurfaceManager,
                                         mSurfaceErrorHandler,
                                         mVideoInputTypeProvider,
                                         mCameraRequestQueuePusher,
                                         mCameraModeContext,
                                         mCameraModeContext};
    ECameraTarget mCameraTarget{ECameraTarget::MainCam};
    EOptionCamType mOptionsCamType{EOptionCamType::OC_AUX1};
};

TEST_F(CameraUnitFactoryTest, createCameraUnitFalse_test)
{
    EXPECT_CALL(mVideoInputTypeProvider, getVideoInputType(_))
        .WillRepeatedly(Return(qcarcam_input_desc_t::QCARCAM_INPUT_MAX));
    EXPECT_EQ(mCameraUnitFactory.createCameraUnit(ECameraTarget::MAX_CAMERAS, mOptionsCamType),
              nullptr);
}

TEST_F(CameraUnitFactoryTest, createCameraUnitSccessfull_test)
{
    EXPECT_CALL(mVideoInputTypeProvider, getVideoInputType(_))
        .WillRepeatedly(Return(qcarcam_input_desc_t::QCARCAM_INPUT_TYPE_EXT_REAR));
    EXPECT_NE(mCameraUnitFactory.createCameraUnit(mCameraTarget, mOptionsCamType), nullptr);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
