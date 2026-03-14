/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraDisplayViewSynchronizer.h"
#include "Log/VehicleCameraDaemonLog.h"
#include "ServiceProvider/DisplayViewSubscription/CameraDisplayViewSubscription/CameraDisplayViewConverter.h"

#include <com/mitsubishielectric/ahu/normalrvc/BnNormalRVCService.h>

using namespace com::mitsubishielectric::ahu::normalrvc;

namespace {

ECameraDisplaySts cameraViewToDisplaySts(int cameraView)
{
    switch (cameraView) {
    case INormalRVCService::CAMERA_VIEW_REAR:
        return ECameraDisplaySts::VIEW_2;
    case INormalRVCService::CAMERA_VIEW_FRONT_FACING:
        return ECameraDisplaySts::VIEW_3;
    case INormalRVCService::CAMERA_VIEW_SURROUND:
        return ECameraDisplaySts::VIEW_1;
    case INormalRVCService::CAMERA_VIEW_CHMSL:
        return ECameraDisplaySts::VIEW_4;
    case INormalRVCService::CAMERA_VIEW_TRG:
        return ECameraDisplaySts::VIEW_5;
    case INormalRVCService::CAMERA_VIEW_LEFT:
        return ECameraDisplaySts::VIEW_6;
    case INormalRVCService::CAMERA_VIEW_RIGHT:
        return ECameraDisplaySts::VIEW_7;
    case INormalRVCService::CAMERA_VIEW_TOP_FRONT:
        return ECameraDisplaySts::VIEW_11;
    case INormalRVCService::CAMERA_VIEW_TOP_REAR:
        return ECameraDisplaySts::VIEW_12;
    case INormalRVCService::CAMERA_VIEW_FRONT_CROSS_PATH:
        return ECameraDisplaySts::VIEW_13;
    case INormalRVCService::CAMERA_VIEW_REAR_CROSS_PATH:
        return ECameraDisplaySts::VIEW_14;
    default:
        return ECameraDisplaySts::DEFAULT;
    }
}

}  // namespace

CameraDisplayViewSynchronizer::CameraDisplayViewSynchronizer(
    std::shared_ptr<ICameraDisplayStatusSynchronizer> displayStatusSynchronizer)
    : mDisplayStatusSynchronizer{displayStatusSynchronizer}
{
}

bool CameraDisplayViewSynchronizer::requestView(int32_t view)
{
    bool result{false};
    ECameraDisplaySts displayStatus = cameraViewToDisplaySts(view);
    CameraDisplayViewData dispViewData;
    std::lock_guard<std::mutex> lock(mMutex);

    do {
        if (displayStatus == ECameraDisplaySts::DEFAULT) {
            MLOGW(LogFuncId::NRVC,
                  LogId::CameraDisplayViewSynchronizer_requestView_wrong_camera_view,
                  static_cast<int8_t>(view));
            break;
        }

        if (!mDisplayStatusSynchronizer) {
            MLOGW(
                LogFuncId::NRVC,
                LogId::
                    CameraDisplayViewSynchronizer_requestView_display_status_synchronizer_is_nullptr);
            break;
        }
        SynchronizerResultStatus synchronizerResultStatus =
            mDisplayStatusSynchronizer->requestCameraDisplayMode(displayStatus, dispViewData);
        result = synchronizerResultStatus == SynchronizerResultStatus::True;
        if (!result) {
            MLOGW(
                LogFuncId::NRVC,
                LogId::
                    CameraDisplayViewSynchronizer_requestView_proceeding_without_receiving_camera_view_from_vcpu);
            if (!CameraDisplayViewConverter::convertDisplayStsToCameraDisplayView(
                    dispViewData.CameraDisplayView, displayStatus)) {
                MLOGW(
                    LogFuncId::NRVC,
                    LogId::
                        CameraDisplayViewSynchronizer_requestView_failed_to_change_display_status);
                break;
            }
        }
        notifyListeners<&ICameraDisplayNotificationListener::onCameraDisplayNotification>(
            dispViewData);
        result = true;
    } while (false);

    return result;
}
