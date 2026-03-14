/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InternalCameraEventSubscription.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using std::lock_guard;
using std::mutex;

InternalCameraEventSubscription::InternalCameraEventSubscription(
    IInternalCameraEventListener& cameraStatusSubscription,
    std::shared_ptr<IInternalCameraEventListener> cameraOptionsStatusSubscription)
    : mCameraEvent{ECameraEvent::EDefault, ECameraTarget::MainCam}
    , mCameraStatusSubscription{cameraStatusSubscription}
    , mCameraOptionsStatusSubscription{cameraOptionsStatusSubscription}
{
}

void InternalCameraEventSubscription::addCameraEventListener(IInternalCameraEventListener& listener)
{
    lock_guard<mutex> lck(mMutex);
    auto newListener = mInternalListeners.insert(&listener);
    if (newListener.second) {
        (*newListener.first)->onCameraEvent(mCameraEvent);
    }
    else {
        MLOGD(LogFuncId::NRVC,
              LogId::InternalCameraEventSubscription_addCameraEventListener_Insertion_failed);
    }
}

void InternalCameraEventSubscription::removeCameraEventListener(
    IInternalCameraEventListener& listener)
{
    lock_guard<mutex> lck(mMutex);
    if (!mInternalListeners.erase(&listener)) {
        MLOGW(LogFuncId::NRVC,
              LogId::InternalCameraEventSubscription_removeCameraEventListener_Erase_failed);
    }
}

void InternalCameraEventSubscription::onCameraEvent(InternalCameraEvent event)
{
    lock_guard<mutex> lck(mMutex);
    mCameraEvent = event;
    mCameraStatusSubscription.onCameraEvent(mCameraEvent);
    if (mCameraOptionsStatusSubscription)
        mCameraOptionsStatusSubscription->onCameraEvent(mCameraEvent);
    for (auto item : mInternalListeners) {
        if (item)
            item->onCameraEvent(mCameraEvent);
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
