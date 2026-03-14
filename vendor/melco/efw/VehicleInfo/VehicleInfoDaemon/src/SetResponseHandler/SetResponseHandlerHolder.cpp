/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SetResponseHandlerHolder.h"
#include "TimerId.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using std::chrono::milliseconds;
using std::chrono::seconds;

const TimerIdDurationMap timerIdDurationMap{
    {TimerId::WaitForSetRequestResponse, seconds{10}},
    {TimerId::WaitBeforeRepeatSetRequest, milliseconds{30}}};

SetResponseHandlerHolder::SetResponseHandlerHolder(
    ISequenceNumberGenerator& sequenceNumberGenerator,
    IChangeMessageSenderSubscription& changeMessageSenderSubscription,
    IChangeMessageSender& changeMessageSender,
    ISelfRebootRequester& selfRebootRequester,
    ISettingChangeResponseSubscription& settingChangeResponseSubscription)
    : mSetResponseTimeoutProcessor{mTimeoutHandlers}
    , mTimerCtrl{mSetResponseTimeoutProcessor, timerIdDurationMap}
    , mSentMsgsAwaitingResponse{mTimerCtrl, mSteadyTimeProvider,
                                timerIdDurationMap.at(TimerId::WaitForSetRequestResponse)}
    , mSentMsgsAwaitingResponseFiller{mSentMsgsAwaitingResponse}
    , mReceivedMsgsAwaitingSending{mTimerCtrl, mSteadyTimeProvider,
                                   timerIdDurationMap.at(TimerId::WaitBeforeRepeatSetRequest)}
    , mChangeRequestMsgResponseProcessor{mSentMsgsAwaitingResponse, mReceivedMsgsAwaitingSending,
                                         sequenceNumberGenerator, selfRebootRequester}
    , mNoResponseTimeoutHandler{mSentMsgsAwaitingResponse, sequenceNumberGenerator}
    , mRepeatRequestTimeoutHandler{mReceivedMsgsAwaitingSending, changeMessageSender}
    , mSetResponseHandler{changeMessageSenderSubscription, mSentMsgsAwaitingResponseFiller,
                          settingChangeResponseSubscription, mChangeRequestMsgResponseProcessor}
{
    // LCOV_EXCL_START - these lambda functions cannot be called from unit tests.
    mTimeoutHandlers[TimerId::WaitForSetRequestResponse] = mNoResponseTimeoutHandler;
    mTimeoutHandlers[TimerId::WaitBeforeRepeatSetRequest] = mRepeatRequestTimeoutHandler;
    // LCOV_EXCL_STOP
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
