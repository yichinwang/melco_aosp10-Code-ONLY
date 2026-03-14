/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#ifndef com_mitsubishielectric_ahu_normalrvc_CACDF_151995_H_
#define com_mitsubishielectric_ahu_normalrvc_CACDF_151995_H_

#include "Camera/CameraControl/MockICameraModeContext.h"
#include "Camera/CameraUnit/MockICameraUnit.h"
#include "Camera/EventQueue/MockIEventQueuePusher.h"
#include "Camera/SwitchController/CameraSwitchController.h"
#include "Renderer/MockISurfaceRecoverStatusSubscriber.h"
#include <gtest/gtest.h>
using namespace ::testing;

namespace com::mitsubishielectric::ahu::normalrvc {

class CACDF_151995 {
public:
    CACDF_151995()
        : mMockIEventQueuePusher{new MockIEventQueuePusher<ImageShownEvent>}
        , mMockICameraUnit{new MockICameraUnit}
        , mMockICameraUnitPtr{mMockICameraUnit.get()}
        , mCameraSwitchController{mMockIEventQueuePusher, mCameraModeContext,
                                  mSurfaceRecoverStatusSubscriber}
    {
    }

    void setUpSequence()
    {
        ASSERT_NE(mMockIEventQueuePusher, nullptr);
        ASSERT_NE(mMockICameraUnit, nullptr);
        ASSERT_NE(mMockICameraUnitPtr, nullptr);

        mCameraSwitchController.putCamera(ECameraTarget::MainCam, std::move(mMockICameraUnit));

        mCameraSwitchController.resetState();
    }

    std::shared_ptr<MockIEventQueuePusher<ImageShownEvent>> mMockIEventQueuePusher;
    std::shared_ptr<MockICameraModeContext> mCameraModeContext{
        std::make_shared<MockICameraModeContext>()};
    MockISurfaceRecoverStatusSubscriber mSurfaceRecoverStatusSubscriber;
    std::unique_ptr<MockICameraUnit> mMockICameraUnit;
    MockICameraUnit* mMockICameraUnitPtr;

    CameraSwitchController mCameraSwitchController;
};

TEST(CACDF_151995, test)
{
    CACDF_151995 testSuite;

    testSuite.setUpSequence();
}

}  // namespace com::mitsubishielectric::ahu::normalrvc

#endif  // com_mitsubishielectric_ahu_normalrvc_CACDF_CACDF_151995_H_
