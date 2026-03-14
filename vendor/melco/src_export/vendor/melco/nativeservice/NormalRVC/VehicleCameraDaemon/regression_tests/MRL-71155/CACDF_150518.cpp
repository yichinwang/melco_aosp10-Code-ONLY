/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "CameraImageShownHandler.h"
#include "CameraSwitchController.h"
#include "ECameraTarget.h"

#include "MockICameraUnit.h"
#include "MockIChatteringStatusChecker.h"
#include "MockIEventQueuePusher.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

TEST(CACDF_150518, returnToSvc)
{
    using namespace testing;

    auto eventQueuePusherPtr = new MockIEventQueuePusher<ImageShownEvent>{};
    auto eventQueuePusher =
        std::shared_ptr<IEventQueuePusher<ImageShownEvent>>{eventQueuePusherPtr};
    MockIChatteringStatusChecker chatteringStatusChecker;

    CameraSwitchController cameraSwitchController{eventQueuePusher, chatteringStatusChecker};

    auto mainCameraUnitPtr = new MockICameraUnit();
    auto mainCameraUnit = std::unique_ptr<ICameraUnit>(mainCameraUnitPtr);

    auto optionalCameraUnitPtr = new MockICameraUnit();
    auto optionalCameraUnit = std::unique_ptr<ICameraUnit>(optionalCameraUnitPtr);

    EXPECT_CALL(*mainCameraUnitPtr, getCameraType()).WillRepeatedly(Return(CamType::CT_SVC));
    EXPECT_CALL(*optionalCameraUnitPtr, getCameraOptionType())
        .WillRepeatedly(Return(EOptionCamType::OC_TRAILER));

    cameraSwitchController.putCamera(ECameraTarget::MainCam, std::move(mainCameraUnit));
    cameraSwitchController.putCamera(ECameraTarget::OptionCam1, std::move(optionalCameraUnit));

    cameraSwitchController.setTargetCamera(ECameraTarget::MainCam, CameraMode::REVERSE);

    EXPECT_CALL(*mainCameraUnitPtr, showSurface()).WillOnce(Return(true));
    cameraSwitchController.onCameraEvent({ECameraEvent::ECameraImageShown, ECameraTarget::MainCam});

    cameraSwitchController.setTargetCamera(ECameraTarget::OptionCam1, CameraMode::MANUAL);

    EXPECT_CALL(*optionalCameraUnitPtr, showSurface()).WillOnce(Return(true));
    cameraSwitchController.onCameraEvent(
        {ECameraEvent::ECameraUnavailable, ECameraTarget::OptionCam1});

    EXPECT_CALL(*mainCameraUnitPtr, activateCameraUnit());
    cameraSwitchController.stopCurrentCamera();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com