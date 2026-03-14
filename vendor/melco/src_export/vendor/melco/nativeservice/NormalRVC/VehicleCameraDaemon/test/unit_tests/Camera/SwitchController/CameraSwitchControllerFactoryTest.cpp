/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/SwitchController/CameraSwitchControllerFactory.h"
#include "Camera/EventQueue/EventTypes/InternalCameraEvent.h"

#include "Camera/CameraControl/MockICameraModeContext.h"
#include "Camera/CameraHandler/MockCameraRequestsQueueHandler.h"
#include "Camera/CameraUnit/MockICameraUnit.h"
#include "Camera/CameraUnit/MockICameraUnitFactory.h"
#include "Camera/EventQueue/MockIEventQueue.h"
#include "Camera/EventQueue/MockIEventQueuePusher.h"
#include "ConfigProvider/MockICameraTypeProvider.h"
#include "ConfigProvider/MockIOptionCamTypeProvider.h"
#include "Renderer/MockISurfaceRecoverStatusSubscriber.h"

#include <gtest/gtest.h>

using namespace testing;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class CameraSwitchControllerFactoryTest : public Test {
public:
    CameraSwitchControllerFactoryTest()
        : mImageShownEventQueue{std::make_shared<MockIEventQueuePusher<ImageShownEvent>>()}
        , mCameraSwitchControllerFactory{mCameraUnitFactory,
                                         mCameraTypeProvider,
                                         mCameraOptionProvider,
                                         mImageShownEventQueue,
                                         mCameraRequestsQueueHandler,
                                         mCameraModeContext,
                                         mSurfaceRecoverStatusSubscriber}
    {
    }

    void SetUp() override {}

protected:
    MockICameraUnitFactory mCameraUnitFactory;
    MockICameraTypeProvider mCameraTypeProvider;
    MockIOptionCamTypeProvider mCameraOptionProvider;
    MockCameraRequestsQueueHandler mCameraRequestsQueueHandler;
    std::shared_ptr<MockIEventQueuePusher<ECameraTarget>> mImageShownEventQueue;
    std::shared_ptr<MockICameraModeContext> mCameraModeContext{
        std::make_shared<MockICameraModeContext>()};
    MockISurfaceRecoverStatusSubscriber mSurfaceRecoverStatusSubscriber;
    CameraSwitchControllerFactory mCameraSwitchControllerFactory;
};

// Sequence of Camera Detection
TEST_F(CameraSwitchControllerFactoryTest, CreateCameras)
{
    MockICameraUnit* mainCameraUnit = new MockICameraUnit();
    MockICameraUnit* sub2CameraUnit = new MockICameraUnit();

    std::vector<EOptionCamType> mOrderedOptionCameras{2, EOptionCamType::OC_NONE};
    mOrderedOptionCameras[1] = EOptionCamType::OC_AUX2;

    EXPECT_CALL(mCameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_ARVC));
    EXPECT_CALL(mCameraUnitFactory, createCameraUnitProxy(ECameraTarget::MainCam, _))
        .WillOnce(Return(mainCameraUnit));

    EXPECT_CALL(mCameraOptionProvider, getOrderedOptionCameras())
        .WillOnce(Return(mOrderedOptionCameras));

    EXPECT_CALL(mCameraUnitFactory, createCameraUnitProxy(ECameraTarget::OptionCam2, _))
        .WillOnce(Return(sub2CameraUnit));

    std::shared_ptr<ICameraSwitchController> cameraSwitchController =
        mCameraSwitchControllerFactory.createCameraSwitchController();

    // test presence of main camera using reference to getMainCamera
    std::shared_ptr<ICameraUnit> main = cameraSwitchController->getMainCamera();
    EXPECT_TRUE(main);

    // test sub2 camera presence using camera opened status detection
    cameraSwitchController->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraOpened, ECameraTarget::OptionCam2));

    ECameraStatus sub2status =
        cameraSwitchController->getCameraOpenStatus(ECameraTarget::OptionCam2);

    EXPECT_EQ(sub2status, ECameraStatus::Opened);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
