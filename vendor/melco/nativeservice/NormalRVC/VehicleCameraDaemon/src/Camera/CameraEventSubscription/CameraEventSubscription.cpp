/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraEventSubscription.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using std::lock_guard;
using std::mutex;

CameraEventSubscription::CameraEventSubscription()
    : mCameraEvent{ECameraEvent::EDefault}
{
}

void CameraEventSubscription::addCameraEventListener(ICameraEventChangedListener& listener)
{
    lock_guard<mutex> lck(mMutex);
    auto newListener = mInternalListeners.insert(&listener);
    if (newListener.second) {
        (*newListener.first)->onCameraEvent(mCameraEvent);
    }
    else {
        MLOGD(LogFuncId::NRVC,
              LogId::CameraEventSubscription_addCameraEventListener_Insertion_failed);
    }
}

void CameraEventSubscription::removeCameraEventListener(ICameraEventChangedListener& listener)
{
    lock_guard<mutex> lck(mMutex);

    if (!mInternalListeners.erase(&listener)) {
        MLOGW(LogFuncId::NRVC,
              LogId::CameraEventSubscription_removeCameraEventListener_Erase_failed);
    }
}

void CameraEventSubscription::onCameraEvent(ECameraEvent event)
{
    lock_guard<mutex> lck(mMutex);
    mCameraEvent = event;
    for (auto item : mInternalListeners) {
        if (item)
            item->onCameraEvent(mCameraEvent);
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
