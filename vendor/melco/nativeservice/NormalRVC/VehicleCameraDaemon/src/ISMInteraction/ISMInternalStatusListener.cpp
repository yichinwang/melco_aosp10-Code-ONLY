/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ISMInternalStatusListener.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using android::sp;

void ISMInternalStatusListener::setIRVCStatusListener(const sp<IRVCStatusListener>& listener)
{
    MLOGD(LogFuncId::NRVC, LogId::ISMInternalStatusListener_setIRVCStatusListener);
    std::lock_guard<std::mutex> lck(mMutex);
    mListener = listener;

    if (listener != nullptr) {
        mListener->onRVCStatus(mIsCameraActivated);
    }
    else {
        MLOGW(LogFuncId::NRVC, ISMInternalStatusListener_setIRVCStatusListener_listener_is_null);
    }
}

void ISMInternalStatusListener::onCameraEvent(InternalCameraEvent event)
{
    std::lock_guard<std::mutex> lck(mMutex);

    MLOGD(LogFuncId::NRVC, LogId::ISMInternalStatusListener_onCameraEvent,
          static_cast<int>(event.getEvent()));

    if (isNotificationNeeded(event)) {
        notifyRvcStatus();
    }
}

void ISMInternalStatusListener::onCameraImageShown(ECameraTarget shownCamera)
{
    do {
        if (!isValidCameraValue(shownCamera)) {
            break;
        }

        std::lock_guard<std::mutex> lck(mMutex);

        MLOGD(LogFuncId::NRVC, LogId::ISMInternalStatusListener_onCameraImageShown,
              static_cast<int8_t>(shownCamera));

        if (!mActivatedCameras.count(shownCamera)) {
            MLOGW(LogFuncId::NRVC,
                  LogId::ISMInternalStatusListener_onCameraImageShown_camera_isnot_activated,
                  static_cast<int8_t>(shownCamera));
            break;
        }

        mActivatedCameras[shownCamera] = true;

        notifyRvcStatus();

    } while (false);
}

bool ISMInternalStatusListener::isNotificationNeeded(InternalCameraEvent event)
{
    ECameraEvent currentEvent = event.getEvent();
    ECameraTarget targetCamera = event.getCamera();
    bool result{false};

    if (currentEvent == ECameraEvent::ECameraActivated ||
        currentEvent == ECameraEvent::ECameraActivatedManually ||
        currentEvent == ECameraEvent::ECameraActivatedEngMode ||
        currentEvent == ECameraEvent::ECameraUpdatedTarget ||
        currentEvent == ECameraEvent::ECameraStopStartMaintenanceIsSuccessful) {
        if (!mActivatedCameras.count(targetCamera)) {
            mActivatedCameras.emplace(targetCamera, false);
        }
    }
    else if (currentEvent == ECameraEvent::ECameraDeactivated) {
        auto toErase = mActivatedCameras.find(targetCamera);
        if (toErase != mActivatedCameras.end()) {
            if (mActivatedCameras[targetCamera]) {
                result = true;
            }
            mActivatedCameras.erase(toErase);
        }
    }
    mIsCameraActivated = !mActivatedCameras.empty();

    return result;
}

void ISMInternalStatusListener::notifyRvcStatus()
{
    using namespace std::chrono_literals;
    if (mListener != nullptr) {
        mDispatcher.RunAsync(0ms, [isActivated = mIsCameraActivated, this]() {
            MLOGD(LogFuncId::NRVC,
                  LogId::ISMInternalStatusListener_notifyRvcStatus_call_onRVCStatus_with_param,
                  isActivated);

            mListener->onRVCStatus(isActivated);

            MLOGD(LogFuncId::NRVC,
                  LogId::ISMInternalStatusListener_notifyRvcStatus_end_call_onRVCStatus);
        });
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
