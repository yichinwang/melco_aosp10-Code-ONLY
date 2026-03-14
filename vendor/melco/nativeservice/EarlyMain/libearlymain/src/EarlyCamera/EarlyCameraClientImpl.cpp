/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyCameraClientImpl.h"

#include <IEarlyCameraListener.h>
#include <IIpcSender.h>

#include <functional>

#include <EarlyLog.h>
#include <LogConstants.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace lib {

using common::InEarlyMainEvent;
using common::OutEarlyMainEvent;

EarlyCameraClientImpl::EarlyCameraClientImpl(const std::weak_ptr<IEarlyCameraListener> listener,
                                             IIpcSender& sender)
    : mListener{listener}
    , mSender{sender}
{
    auto bindEvent = [this](OutEarlyMainEvent event, void (IEarlyCameraListener::*handler)()) {
        mEventHandlers[event] = handler;
    };

    bindEvent(OutEarlyMainEvent::rvcOn, &IEarlyCameraListener::rvcOn);
    bindEvent(OutEarlyMainEvent::rvcOff, &IEarlyCameraListener::rvcOff);
    bindEvent(OutEarlyMainEvent::terminateEarlyCamera, &IEarlyCameraListener::terminateEarlyCamera);
}

void EarlyCameraClientImpl::earlyCameraReady() { mSender.send(InEarlyMainEvent::earlyCameraReady); }

void EarlyCameraClientImpl::earlyCameraFinished()
{
    mSender.send(InEarlyMainEvent::earlyCameraFinished);
}

void EarlyCameraClientImpl::onEventReceived(const common::OutEarlyMainEvent event)
{
    using common::OutEarlyMainEvent;

    if (mEventHandlers.count(event) == 1U) {
        if (auto sp = mListener.lock()) {
            common::EarlyLogI(EARLYMAIN_TAG, "EarlyCameraClientImpl: Received known event '%s'",
                              outEarlyMainEventToStr(event));
            const auto functionToCall = mEventHandlers[event];
            std::bind(functionToCall, sp)();
        }
        else {
            common::EarlyLogW(
                EARLYMAIN_TAG,
                "EarlyCameraClientImpl: Pointer to listener is invalid, event - ''%s'",
                outEarlyMainEventToStr(event));
        }
    }
    else {
        common::EarlyLogW(
            EARLYMAIN_TAG,
            "EarlyCameraClientImpl: Received unrecognized event with code '%d', name - '%s'",
            static_cast<int>(event), outEarlyMainEventToStr(event));
    }
}

}  // namespace lib
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
