/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FFCViewAWDStatusJudge.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

FFCViewAWDStatusJudge::FFCViewAWDStatusJudge()
    : mAWDStatus{EAWDStatus::SH_IPG}
    , mDisplayViewStatus{EDisplayView::OFF}
    , mPrevFFC4LOSts{EFFC4LO::NonFFCnon4LO}
    , mIsSvcStarted{false}
{
}

void FFCViewAWDStatusJudge::onAWDStatusChanged(EAWDStatus awdStatus)
{
    std::lock_guard<std::mutex> lock(mMutex);
    MLOGI(LogFuncId::NRVC, LogId::FFCViewAWDStatusJudge_onAWDStatusChanged,
          static_cast<uint8_t>(awdStatus));
    mAWDStatus = awdStatus;
    process();
}

void FFCViewAWDStatusJudge::onCameraDisplayNotification(
    const CameraDisplayViewData& cameraDisplayData)
{
    std::lock_guard<std::mutex> lock(mMutex);
    MLOGI(LogFuncId::NRVC, LogId::FFCViewAWDStatusJudge_onCameraDisplayNotification,
          static_cast<uint8_t>(cameraDisplayData.CameraDisplayView));
    mDisplayViewStatus = cameraDisplayData.CameraDisplayView;
    process();
}

void FFCViewAWDStatusJudge::onCameraEvent(InternalCameraEvent event)
{
    std::lock_guard<std::mutex> lock(mMutex);

    if (event.getEvent() == ECameraEvent::ECameraStarted) {
        if (event.getCamera() == ECameraTarget::MainCam) {
            mIsSvcStarted = true;
        }
        else {
            mIsSvcStarted = false;
        }
    }
    else if (event.getEvent() == ECameraEvent::ECameraStopped) {
        if (event.getCamera() == ECameraTarget::MainCam) {
            mIsSvcStarted = false;
        }
    }
    process();
}

void FFCViewAWDStatusJudge::process()
{
    EFFC4LO FFC4LOStatus{EFFC4LO::NonFFCnon4LO};

    if (!mIsSvcStarted) {
        // OptionalCamera view is always assumed as nonFFC view.
        if (mAWDStatus == EAWDStatus::LO_4) {
            FFC4LOStatus = EFFC4LO::NonFFC4LO;
        }
        else {
            FFC4LOStatus = EFFC4LO::NonFFCnon4LO;
        }
    }
    else if (mDisplayViewStatus == EDisplayView::VIEW_8) {
        if (mAWDStatus == EAWDStatus::LO_4) {
            FFC4LOStatus = EFFC4LO::FFC4LO;
        }
        else {
            FFC4LOStatus = EFFC4LO::FFCNon4LO;
        }
    }

    if (mPrevFFC4LOSts != FFC4LOStatus) {
        mPrevFFC4LOSts = FFC4LOStatus;
        notifyListeners<&IFFCViewAWD4LOListener::onFFCViewAWD4LOStatusChanged>(FFC4LOStatus);
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
