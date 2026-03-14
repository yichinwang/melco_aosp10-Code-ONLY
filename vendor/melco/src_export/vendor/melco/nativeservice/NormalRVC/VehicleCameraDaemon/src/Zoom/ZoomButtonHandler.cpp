/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ZoomButtonHandler.h"

#include "Base/CameraDaemonConstants.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

ZoomButtonHandler::ZoomButtonHandler(IZoomManagerSubscription& zoomManager,
                                     std::shared_ptr<IChecker<SpeedData>> speedChecker)
    : mZoomButtonStatus{ZoomManager::GRAY_OUT_ZOOM_BUTTON}
    , mZoomManager{zoomManager}
    , mSpeedChecker{speedChecker}
    , mIsSpeedMax{false}
    , mIsCameraShown{false}
    , mZoomViewResp{EZoomViewResp::SNA}
    , mIsSteeringAngleSNA{false}
    , mTrailerReverseAssistStatusStatus{false}
    , mShiftLeverPosition{EShiftLeverPosition::NO_SELECTION_ACTIVE_OR_AVAILABLE}
{
}

void ZoomButtonHandler::onCameraImageShown(const ECameraTarget value)
{
    std::lock_guard<std::mutex> lock(mMutex);
    if (value == ECameraTarget::MainCam) {
        mIsCameraShown = true;
        notifyListeners<&IZoomStateChanger::setZoomState>(EZoomViewReq::NotPressed);
    }
    else {
        mIsCameraShown = false;
        notifyListeners<&IZoomStateChanger::setZoomState>(EZoomViewReq::Default);
    }

    MLOGI(LogFuncId::NRVC, LogId::ZoomButtonHandler_onImageShown,
          static_cast<int32_t>(mIsCameraShown));
}

void ZoomButtonHandler::onSpeed(SpeedData speedData)
{
    std::lock_guard<std::mutex> lock(mMutex);

    if (mSpeedChecker) {
        bool isSpeedMax = mSpeedChecker->check(speedData);
        if (mIsSpeedMax != isSpeedMax) {
            MLOGI(LogFuncId::NRVC, LogId::ZoomButtonHandler_onSpeed_change_is, isSpeedMax);
            mIsSpeedMax = isSpeedMax;
            if (mIsSpeedMax) {
                notifyListeners<&IZoomStateChanger::setZoomState>(EZoomViewReq::NotPressed);
            }
        }
    }
}

void ZoomButtonHandler::onZoomViewResp(EZoomViewResp zoomViewResp)
{
    std::lock_guard<std::mutex> lock(mMutex);
    if (mZoomViewResp != zoomViewResp) {
        mZoomViewResp = zoomViewResp;
        MLOGI(LogFuncId::NRVC, LogId::ZoomButtonHandler_onZoomViewResp_change_is,
              static_cast<int32_t>(mZoomViewResp));
    }
    update();
}

void ZoomButtonHandler::update()
{
    int32_t buttonStatus = ZoomManager::GRAY_OUT_ZOOM_BUTTON;
    if (mIsCameraShown && !mIsSpeedMax && !mIsSteeringAngleSNA) {
        switch (mZoomViewResp) {
        case EZoomViewResp::Zoom1x:
            buttonStatus = ZoomManager::DISPLAY_ZOOM_BUTTON_PLUS;
            break;
        case EZoomViewResp::Zoom4x:
            buttonStatus = ZoomManager::DISPLAY_ZOOM_BUTTON_MINUS;
            break;
        case EZoomViewResp::SNA:
        case EZoomViewResp::TRA:
        default:
            break;
        }
    }
    if (mIsCameraShown) {
        if (buttonStatus != mZoomButtonStatus) {
            mZoomButtonStatus = buttonStatus;
            MLOGI(LogFuncId::NRVC, LogId::ZoomButtonHandler_update_buttonStatus_speed_is,
                  static_cast<int32_t>(mZoomButtonStatus), static_cast<bool>(mIsSpeedMax));

            mZoomManager.onZoomButtonStatusUpdate(mZoomButtonStatus);
        }
    }
}

void ZoomButtonHandler::onSteeringAngleNotified(uint16_t steeringAngleValue)
{
    std::lock_guard<std::mutex> lock(mMutex);
    mIsSteeringAngleSNA = (steeringAngleValue == SNA_STEERING_ANGLE);
    update();
}

void ZoomButtonHandler::onTrailerReverseAssistStatusChanged(bool status)
{
    std::lock_guard<std::mutex> lock(mMutex);

    mTrailerReverseAssistStatusStatus = status;
    if (mShiftLeverPosition == EShiftLeverPosition::REVERSE && mTrailerReverseAssistStatusStatus) {
        notifyListeners<&IZoomStateChanger::setZoomState>(EZoomViewReq::NotPressed);
    }
}

void ZoomButtonHandler::onShiftLeverPositionNotified(EShiftLeverPosition shiftLeverPosition)
{
    std::lock_guard<std::mutex> lock(mMutex);

    mShiftLeverPosition = shiftLeverPosition;
    if (mShiftLeverPosition == EShiftLeverPosition::REVERSE && mTrailerReverseAssistStatusStatus) {
        notifyListeners<&IZoomStateChanger::setZoomState>(EZoomViewReq::NotPressed);
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
