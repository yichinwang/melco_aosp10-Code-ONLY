/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#ifndef com_mitsubishielectric_ahu_normalrvc_CACDF_139189_H_
#define com_mitsubishielectric_ahu_normalrvc_CACDF_139189_H_

#include "Camera/CameraEventSubscription/MockICameraEventSubscription.h"
#include "Camera/CameraHandler/MockICameraEventController.h"
#include "Camera/CameraHandler/MockIQCarCamVideoInputStatusProvider.h"
#include "Camera/CameraHandler/MockIQCarCamWrapper.h"
#include "Camera/CameraHandler/MockIVideoInputTypeProvider.h"
#include "Camera/SwitchController/MockICameraSwitchController.h"

#include "DTC/VideoInputChecker/VideoInputChecker.h"

using namespace ::testing;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class CACDF_139189 {
public:
    void setUpSequence()
    {
        ASSERT_NE(mMockIQCarCamVideoInputStatusProvider, nullptr);
        ASSERT_NE(mCameraSwitchController, nullptr);
        ASSERT_NE(mMockICameraEventController, nullptr);

        VideoInputChecker mVideoCheckerCam1(ECameraTarget::OptionCam1,
                                            mMockIQCarCamVideoInputStatusProvider,
                                            mMockICameraEventController);

        VideoInputChecker mVideoCheckerCam2(ECameraTarget::OptionCam2,
                                            mMockIQCarCamVideoInputStatusProvider,
                                            mMockICameraEventController);

        EXPECT_CALL(*mMockIQCarCamVideoInputStatusProvider, getVideoInputStatus())
            .Times(2)
            .WillRepeatedly(Return(VideoInputStatus::AVAILABLE));

        EXPECT_CALL(*mMockICameraEventController,
                    forceEventInternal(ECameraEvent::ECameraInputAvailable))
            .Times(2);

        mVideoCheckerCam1.onCameraEvent(ECameraEvent::ECameraStarted);
        mVideoCheckerCam1.onCameraEvent(ECameraEvent::ECameraStopped);
        mVideoCheckerCam2.onCameraEvent(ECameraEvent::ECameraStarted);

        mVideoCheckerCam1.onCameraEvent(ECameraEvent::ECameraActivatedManually);

        mVideoCheckerCam2.onCameraEvent(ECameraEvent::ECameraStopped);
    }

    std::shared_ptr<MockIQCarCamVideoInputStatusProvider> mMockIQCarCamVideoInputStatusProvider{
        std::make_shared<MockIQCarCamVideoInputStatusProvider>()};

    std::shared_ptr<MockICameraEventController> mMockICameraEventController{
        std::make_shared<MockICameraEventController>()};

    std::shared_ptr<MockICameraSwitchController> mCameraSwitchController{
        std::make_shared<MockICameraSwitchController>()};

    std::shared_ptr<MockIVideoInputTypeProvider> mVideoInputTypeProvider{
        std::make_shared<MockIVideoInputTypeProvider>()};
};

TEST(CACDF_139189, test)
{
    CACDF_139189 testSuite;

    testSuite.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

#endif  // com_mitsubishielectric_ahu_normalrvc_CACDF_139189_H_
