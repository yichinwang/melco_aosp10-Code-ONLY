/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DTVController.h"
#include "Log/VehicleCameraDaemonLog.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

namespace {
const EDisplayView EXPECTED_VIEW = EDisplayView::VIEW_4;
}

DTVController::DTVController(std::weak_ptr<ICameraActor> cameraControlActor,
                             ISynchronizer<CameraDisplayViewData>& synchronizer)
    : mCameraControlActor{cameraControlActor}
    , mSynchronizer{synchronizer}
    , mLaunchButtonStatus{ELaunchButtonStatus::NOT_PRESSED}
{
}

void DTVController::onCameraLaunchButton(ELaunchButtonStatus status)
{
    if (status != mLaunchButtonStatus) {
        mLaunchButtonStatus = status;

        if (waitDisplayView()) {
            start();
        }
        else {
            MLOGW(LogFuncId::NRVC,
                  LogId::DTVController_onCameraLaunchButton_Display_view_did_not_arrived_on_time);
        }
    }
}

void DTVController::onCameraDisplayNotification(const CameraDisplayViewData& cameraDisplayData)
{
    if (mLaunchButtonStatus == ELaunchButtonStatus::PRESSED) {
        if (!mSynchronizer.notifyResult(cameraDisplayData)) {
            MLOGD(LogFuncId::NRVC, LogId::DTVController_onCameraDisplayNotification_Notify_failed);
        }
    }
}

bool DTVController::waitDisplayView()
{
    return mSynchronizer.runTask(
        [status = mLaunchButtonStatus] { return status == ELaunchButtonStatus::PRESSED; },
        [](const CameraDisplayViewData& view) { return view.CameraDisplayView == EXPECTED_VIEW; });
}

void DTVController::start()
{
    CameraDisplayViewData data;
    data.CameraDisplayView = EXPECTED_VIEW;
    notifyListeners<&ICameraDisplayNotificationListener::onCameraDisplayNotification>(data);
    if (auto manualActor = mCameraControlActor.lock()) {
        if (!manualActor->enable()) {
            MLOGW(LogFuncId::NRVC, LogId::DTVController_start_Unable_to_show_DTV_image);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::DTVController_start_Manual_actor_is_null);
    }
}
