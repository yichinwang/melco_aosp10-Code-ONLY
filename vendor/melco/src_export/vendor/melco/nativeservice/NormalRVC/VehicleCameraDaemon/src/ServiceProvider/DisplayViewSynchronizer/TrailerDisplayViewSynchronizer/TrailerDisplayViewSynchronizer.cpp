/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TrailerDisplayViewSynchronizer.h"
#include "Log/VehicleCameraDaemonLog.h"
#include "ServiceProvider/DisplayViewSubscription/TrailerDisplayViewSubscription/TrailerDisplayViewConverter.h"

#include <com/mitsubishielectric/ahu/normalrvc/BnCameraOptionsManager.h>

using namespace com::mitsubishielectric::ahu::normalrvc;

namespace {

ETrailerViewReq cameraTrailerDisplayViewToTrailerViewReq(int cameraView)
{
    switch (cameraView) {
    case ICameraOptionsManager::TRAILER_VIEW_SURROUND:
        return ETrailerViewReq::VIEW_1;
    case ICameraOptionsManager::TRAILER_VIEW_REAR:
        return ETrailerViewReq::VIEW_2;
    case ICameraOptionsManager::TRAILER_VIEW_FRONT:
        return ETrailerViewReq::VIEW_3;
    case ICameraOptionsManager::TRAILER_VIEW_LEFT:
        return ETrailerViewReq::VIEW_4;
    case ICameraOptionsManager::TRAILER_VIEW_RIGHT:
        return ETrailerViewReq::VIEW_5;
    default:
        return ETrailerViewReq::DEFAULT;
    }
}

}  // namespace

TrailerDisplayViewSynchronizer::TrailerDisplayViewSynchronizer(
    std::shared_ptr<ITrailerDisplayStatusSynchronizer> displayStatusSynchronizer)
    : mDisplayStatusSynchronizer{displayStatusSynchronizer}

{
}

bool TrailerDisplayViewSynchronizer::requestView(int32_t view)
{
    bool result{false};
    ETrailerViewReq displayStatus = cameraTrailerDisplayViewToTrailerViewReq(view);
    TrailerDisplayViewData dispViewData;
    std::lock_guard<std::mutex> lock(mMutex);

    do {
        if (displayStatus == ETrailerViewReq::DEFAULT) {
            MLOGW(LogFuncId::NRVC,
                  LogId::TrailerDisplayViewSynchronizer_requestView_wrong_camera_view,
                  static_cast<int8_t>(view));
            break;
        }

        if (!mDisplayStatusSynchronizer) {
            MLOGW(
                LogFuncId::NRVC,
                LogId::
                    TrailerDisplayViewSynchronizer_requestView_display_status_synchronizer_is_nullptr);
            break;
        }
        SynchronizerResultStatus synchronizerResultStatus =
            mDisplayStatusSynchronizer->requestCameraDisplayMode(displayStatus, dispViewData);
        result = synchronizerResultStatus == SynchronizerResultStatus::True;
        if (!result) {
            MLOGW(
                LogFuncId::NRVC,
                LogId::TrailerDisplayViewSynchronizer_requestView_display_view_notification_failed,
                static_cast<uint8_t>(synchronizerResultStatus));

            if (!TrailerDisplayViewConverter::convertTrailerViewReqToTrailerDisplayView(
                    dispViewData.TrailerDisplayView, displayStatus)) {
                MLOGW(
                    LogFuncId::NRVC,
                    LogId::
                        TrailerDisplayViewSynchronizer_requestView_failed_to_change_display_status);
                break;
            }
        }

        result = true;

    } while (false);

    return result;
}
