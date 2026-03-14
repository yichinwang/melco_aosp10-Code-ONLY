/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "CameraImageShownSubscription.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using std::lock_guard;
using std::mutex;

CameraImageShownSubscription::CameraImageShownSubscription()
    : mSavedValue{ECameraTarget::NONE}
{
}

void CameraImageShownSubscription::addCameraEventListener(ICameraImageShownEventListener& listener)
{
    lock_guard<mutex> lck(mMutex);
    auto newListener = mInternalListeners.insert(&listener);
    if (newListener.second) {
        (*newListener.first)->onCameraImageShown(mSavedValue);
    }
    else {
        MLOGD(LogFuncId::NRVC,
              LogId::CameraImageShownSubscription_addCameraEventListener_Insertion_failed);
    }
}

void CameraImageShownSubscription::removeCameraEventListener(
    ICameraImageShownEventListener& listener)
{
    lock_guard<mutex> lck(mMutex);

    if (!mInternalListeners.erase(&listener)) {
        MLOGW(LogFuncId::NRVC,
              LogId::CameraImageShownSubscription_removeCameraEventListener_Erase_failed);
    }
}

void CameraImageShownSubscription::onCameraImageShown(const ECameraTarget value)
{
    lock_guard<mutex> lck(mMutex);
    if (mSavedValue != value) {
        mSavedValue = value;
        for (auto item : mInternalListeners) {
            if (item)
                item->onCameraImageShown(mSavedValue);
        }
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
