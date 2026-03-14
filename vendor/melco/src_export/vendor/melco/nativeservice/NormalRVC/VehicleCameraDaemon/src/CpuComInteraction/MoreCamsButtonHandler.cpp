/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MoreCamsButtonHandler.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

MoreCamsButtonHandler::MoreCamsButtonHandler(ICameraDisplayModeNotifier& cameraDisplayModeNotifier)
    : mCameraDisplayModeNotifier{cameraDisplayModeNotifier}

{
}

void MoreCamsButtonHandler::onTrailerDisplayNotification(
    const TrailerDisplayViewData& trailerDisplayData)
{
    if (trailerDisplayData.TrailerImageMoreCamsSts == ETrailerMoreCamsSts::PRESSED) {
        sendNotification();
    }
}

void MoreCamsButtonHandler::onCameraDisplayNotification(
    const CameraDisplayViewData& cameraDisplayData)
{
    if (cameraDisplayData.CameraImageMoreCamsSts != EImageMoreCamsSts::NOT_PRESSED) {
        sendNotification();
    }
}

void MoreCamsButtonHandler::sendNotification()
{
    MLOGI(LogFuncId::NRVC,
          LogId::MoreCamsButtonHandler_sendNotification_sendPOPUPCameraDisplayStatus);

    mCameraDisplayModeNotifier.notifyCameraDisplayMode(
        {static_cast<uint8_t>(ETgwCameraDispStat::DISP_SVS_MORECAMS_CAMERA_POPUP),
         static_cast<uint8_t>(ECameraDisplaySts::DEFAULT),
         static_cast<uint8_t>(ETrailerViewReq::DEFAULT)});
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
