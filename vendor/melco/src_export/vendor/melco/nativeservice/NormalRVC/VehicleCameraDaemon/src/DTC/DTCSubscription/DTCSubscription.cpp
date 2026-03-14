/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DTCSubscription.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using namespace std::chrono_literals;

using android::sp;

DTCSubscription::DTCSubscription(std::shared_ptr<IDispatcher> dispatcher,
                                 ICameraTypeProvider& cameraTypeProvider)
    : SubscriptionBase(dispatcher, "DTCSubscription")
    , mCameraTypeProvider{cameraTypeProvider}
{
}

void DTCSubscription::onVideoInputStatusChanged(bool inputMissing)
{
    // This event occurs when some camera is already activated
    // so we don't have to check again this condition
    if (mCameraTypeProvider.getCameraType() != CamType::CT_NOCAM) {
        notifySubscribers([inputMissing](sp<IDTCListener>& listener) {
            int32_t handle = 0;
            if (getSubscriberHandle(listener, handle)) {
                listener->onVideoInputStatusChanged(inputMissing);
                MLOGD(LogFuncId::NRVC, LogId::DTCSubscription_notificationWork,
                      static_cast<int32_t>(handle), static_cast<bool>(inputMissing));
            }
        });
    }
    else {
        MLOGD(LogFuncId::NRVC, LogId::DTCSubscription_onVideoInputStatusChanged_UnavailableCamera);
    }
}

SubscriptionBase<IDTCListener>::NotificationWork DTCSubscription::getRegistrationWork()
{
    return {};
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
