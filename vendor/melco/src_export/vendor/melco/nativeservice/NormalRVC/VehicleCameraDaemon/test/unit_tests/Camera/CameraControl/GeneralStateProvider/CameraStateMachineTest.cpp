/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraStateMachineTest.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

CameraStateMachineTest::CameraStateMachineTest()
    : mCameraModeController{ECameraTarget::MainCam}
    , mDiagActor{mCameraModeController, CameraMode::DIAG}
    , mEngActor{mCameraModeController, CameraMode::ENG}
    , mReverseActor{mCameraModeController, CameraMode::REVERSE}
    , mManualActor{mCameraModeController, CameraMode::MANUAL}
    , mChatteringActor{mCameraModeController, CameraMode::CHATTERING}
    , mCamIgnActor{mCameraModeController, CameraMode::CAM_IGN}
    , mCamSysActor{mCameraModeController, CameraMode::CAM_SYS}
    , mBedExtActor{mCameraModeController, CameraMode::BED_EXT}
    , mSuspendActor{mCameraModeController, CameraMode::SUSPEND}
    , mShiftActor{mCameraModeController, CameraMode::SHIFT}
{
}

void CameraStateMachineTest::SetUp()
{
    auto statesProvider = std::make_unique<GeneralCameraStateProvider>(
        ECameraTarget::MainCam, GetParam(), mMockCameraControl, mCameraModeController,
        mMockEventQueuePusher, mMockCameraModeContext, mMockCameraModeContext);
    auto statesManager =
        std::make_shared<StatesManager>(ECameraTarget::MainCam, std::move(statesProvider));
    mCameraModeController.setStatesManager(statesManager);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
