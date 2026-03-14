/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ServiceMoreCamsButtonHandler.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

ServiceMoreCamsButtonHandler::ServiceMoreCamsButtonHandler(
    ICameraDisplayModeNotifier& cameraDisplayModeNotifier,
    IOptionCamTypeProvider& optionCamTypeProvider)

    : mCameraDisplayModeNotifier{cameraDisplayModeNotifier}
    , mCamera{ECameraTarget::NONE}
    , mOptionCamTypeProvider{optionCamTypeProvider}
{
}

bool ServiceMoreCamsButtonHandler::processMoreCamsStatus(bool pressed)
{
    bool status = false;
    // only x-button is required. But true is left for full support if popup button will be tracked
    // too
    if (!pressed) {
        std::lock_guard<std::mutex> lock(mMutex);
        if (isTrailerSVC(mCamera)) {
            MLOGD(
                LogFuncId::NRVC,
                LogId::
                    ServiceMoreCamsButtonHandler_processMoreCamsStatus_sending_trailer_DisplayMode);
            status = mCameraDisplayModeNotifier.notifyCameraDisplayMode(
                {static_cast<uint8_t>(ETgwCameraDispStat::DISP_TRAILER_SURROUND_CAMERA),
                 static_cast<uint8_t>(ECameraDisplaySts::DEFAULT),
                 static_cast<uint8_t>(ETrailerViewReq::DEFAULT)});
        }
        else {
            MLOGD(
                LogFuncId::NRVC,
                LogId::ServiceMoreCamsButtonHandler_processMoreCamsStatus_sending_SVC_DisplayMode);
            status = mCameraDisplayModeNotifier.notifyCameraDisplayMode(
                {static_cast<uint8_t>(ETgwCameraDispStat::DISP_SURROUND_VIEW_CAMERA),
                 static_cast<uint8_t>(ECameraDisplaySts::DEFAULT),
                 static_cast<uint8_t>(ETrailerViewReq::DEFAULT)});
        }
    }
    return status;
}

void ServiceMoreCamsButtonHandler::onCameraImageShown(ECameraTarget camera)
{
    std::lock_guard<std::mutex> lock(mMutex);
    mCamera = camera;
}

bool ServiceMoreCamsButtonHandler::isTrailerSVC(ECameraTarget targetCamera)
{
    bool result{false};
    if (isValidSubCameraValue(targetCamera)) {
        auto index = static_cast<int32_t>(targetCamera) - 1;
        auto orderedCameras = mOptionCamTypeProvider.getOrderedOptionCameras();
        if (index >= 0 &&
            static_cast<uint32_t>(index) < static_cast<uint32_t>(orderedCameras.size())) {
            auto optionType = orderedCameras[index];
            result = optionType == EOptionCamType::OC_TRAILER;
        }
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
