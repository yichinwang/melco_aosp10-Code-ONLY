/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootdClientImpl.h"

#include <IBootdListener.h>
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

BootdClientImpl::BootdClientImpl(const std::weak_ptr<IBootdListener> listener, IIpcSender& sender)
    : mListener{listener}
    , mSender{sender}
{
    auto bindEvent = [this](OutEarlyMainEvent event, void (IBootdListener::*handler)()) {
        mEventHandlers[event] = handler;
    };

    bindEvent(OutEarlyMainEvent::earlyServicesFinished, &IBootdListener::earlyServicesFinished);
    bindEvent(OutEarlyMainEvent::earlyServicesFinishedStartupAnimDisplayed,
              &IBootdListener::earlyServicesFinishedStartupAnimDisplayed);
    bindEvent(OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash,
              &IBootdListener::earlyServicesFinishedStartupAndSplash);
}

void BootdClientImpl::bootDaemonReady() { mSender.send(InEarlyMainEvent::bootDaemonReady); }

void BootdClientImpl::terminationRequest() { mSender.send(InEarlyMainEvent::terminationRequest); }

// LCOV_EXCL_START
void BootdClientImpl::disconnect() {}
// LCOV_EXCL_STOP

void BootdClientImpl::onEventReceived(const common::OutEarlyMainEvent event)
{
    using common::OutEarlyMainEvent;

    if (mEventHandlers.count(event) == 1U) {
        if (auto sp = mListener.lock()) {
            common::EarlyLogI(EARLYMAIN_TAG, "BootdClientImpl: Received known event '%s'",
                              outEarlyMainEventToStr(event));
            const auto functionToCall = mEventHandlers[event];
            std::bind(functionToCall, sp)();
        }
        else {
            common::EarlyLogW(EARLYMAIN_TAG,
                              "BootdClientImpl: Pointer to listener is invalid, event - ''%s'",
                              outEarlyMainEventToStr(event));
        }
    }
    else {
        common::EarlyLogW(
            EARLYMAIN_TAG,
            "BootdClientImpl: Received unrecognized event with code '%d', name - '%s'",
            static_cast<int>(event), outEarlyMainEventToStr(event));
    }
}

}  // namespace lib
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
