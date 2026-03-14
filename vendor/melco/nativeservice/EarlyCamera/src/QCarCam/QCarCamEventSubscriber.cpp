/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "QCarCamEventSubscriber.h"
#include "LogConstants.h"

#include "QCarCamCallback.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

QCarCamEventSubscriber::QCarCamEventSubscriber(IQCarCamWrapper& wrapper)
    : mQCarCamWrapper{wrapper}
{
}

QCarCamEventSubscriber::~QCarCamEventSubscriber() { unsubscribe(); }

void QCarCamEventSubscriber::subscribe()
{
    auto& qcarCamCallback = QCarCamCallback::getInstance();
    qcarCamCallback.setCallBackSubscriber(this);

    if (mQCarCamWrapper.setCallback(&qcarCamCallback)) {
        if (mQCarCamWrapper.setEventMask(static_cast<qcarcam_event_t>(
                QCARCAM_EVENT_FRAME_READY | QCARCAM_EVENT_INPUT_SIGNAL | QCARCAM_EVENT_ERROR))) {
            EarlyLogI("QCarCamEventSubscriber::subscribe: subscribed to qcarcam\n");
        }
        else {
            EarlyLogE("QCarCamEventSubscriber::subscribe: setting events failed\n");
            unsubscribe();
        }
    }
    else {
        EarlyLogE("QCarCamEventSubscriber::subscribe: setting callback failed\n");
    }
}

void QCarCamEventSubscriber::unsubscribe()
{
    auto& qcarCamCallback = QCarCamCallback::getInstance();
    qcarCamCallback.setCallBackSubscriber(nullptr);

    if (!mQCarCamWrapper.setCallback(nullptr)) {
        EarlyLogE("QCarCamEventSubscriber::unsubscribe: setting callback failed\n");
    }
    if (!mQCarCamWrapper.setEventMask(static_cast<qcarcam_event_t>(0))) {
        EarlyLogE("QCarCamEventSubscriber::unsubscribe: setting events failed\n");
    }
}

void QCarCamEventSubscriber::processEvent(const EQCarCamEvent event)
{
    std::lock_guard<std::mutex> lock(mMutex);
    if (event != EQCarCamEvent::EFrameReadyEvent) {
        EarlyLogI("QCarCamEventSubscriber::processCallback: notify qcarcam event %u\n",
                  static_cast<uint8_t>(event));
    }
    notifyListeners<&IQCarCamEventListener::onQCarCamEvent>(event);
}

bool QCarCamEventSubscriber::isEligibleHandle(const qcarcam_hndl_t handle)
{
    return mQCarCamWrapper.isEligibleHandle(handle);
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
