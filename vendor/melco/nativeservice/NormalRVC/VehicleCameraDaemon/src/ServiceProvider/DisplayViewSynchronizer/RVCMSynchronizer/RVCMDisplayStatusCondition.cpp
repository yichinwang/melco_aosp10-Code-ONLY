/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RVCMDisplayStatusCondition.h"
#include "LVDS/Data/VehicleUpdate2/EZoomViewReq.h"
#include "Log/VehicleCameraDaemonLog.h"
#include "ServiceProvider/DisplayViewSubscription/CameraDisplayViewSubscription/CameraDisplayViewConverter.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

namespace {
std::chrono::milliseconds ANSWER_EXPIRATION_TIMEOUT(1000);
}

RVCMDisplayStatusCondition::RVCMDisplayStatusCondition(
    ICameraDisplayModeNotifier& cameraDisplayModeNotifier)
    : mCameraDisplayModeNotifier{cameraDisplayModeNotifier}
    , mTrailerReverseAssistStatusStatus{false}
    , mZoomStatus{EZoomViewResp::NOT_RECEIVED}
{
}

// ICondition<...>
bool RVCMDisplayStatusCondition::precondition(ECameraDisplaySts requestedStatus)
{
    bool result = false;
    if (requestedStatus == ECameraDisplaySts::VIEW_2) {
        result = mCameraDisplayModeNotifier.notifyCameraDisplayMode(
            {static_cast<uint8_t>(ETgwCameraDispStat::DISP_NON_CAMERA),
             static_cast<uint8_t>(requestedStatus),
             static_cast<uint8_t>(ETrailerViewReq::DEFAULT)});
    }
    return result;
}

EConditionResultStatus RVCMDisplayStatusCondition::waitConditionResult()
{
    std::unique_lock<std::mutex> uLock{mMutex};
    auto conditionResultStatus = EConditionResultStatus::Timeout;

    // SYAD3-IF-CAM-D0413
    mConditionVariable.wait_for(uLock, ANSWER_EXPIRATION_TIMEOUT, ([this]() {
                                    bool res = false;
                                    // SYAD3-IF-CAM-D0422
                                    if (mZoomStatus != EZoomViewResp::TRA &&
                                        mTrailerReverseAssistStatusStatus) {
                                        res = true;
                                    }
                                    return res;
                                }));

    mCameraDisplayViewData.CameraDisplayView = EDisplayView::VIEW_2;
    conditionResultStatus = EConditionResultStatus::Success;
    return conditionResultStatus;
}

void RVCMDisplayStatusCondition::onTimeout() {}

void RVCMDisplayStatusCondition::onSuccess() {}

void RVCMDisplayStatusCondition::onFail() {}

CameraDisplayViewData RVCMDisplayStatusCondition::getConditionResult()
{
    std::lock_guard<std::mutex> lock(mMutex);
    return mCameraDisplayViewData;
}

// ITRSCStatusListener
void RVCMDisplayStatusCondition::onTrailerReverseAssistStatusChanged(bool status)
{
    std::lock_guard<std::mutex> lock(mMutex);
    mTrailerReverseAssistStatusStatus = status;
    mConditionVariable.notify_one();

    MLOGD(LogFuncId::NRVC,
          LogId::RVCMDisplayStatusCondition_onTrailerReverseAssistStatusChanged_processed,
          static_cast<uint8_t>(mTrailerReverseAssistStatusStatus),
          static_cast<uint8_t>(mZoomStatus));
}

// IZoomStatusListener
void RVCMDisplayStatusCondition::onZoomViewResp(EZoomViewResp zoomStatus)
{
    std::lock_guard<std::mutex> lock(mMutex);
    mZoomStatus = zoomStatus;
    mConditionVariable.notify_one();
}
