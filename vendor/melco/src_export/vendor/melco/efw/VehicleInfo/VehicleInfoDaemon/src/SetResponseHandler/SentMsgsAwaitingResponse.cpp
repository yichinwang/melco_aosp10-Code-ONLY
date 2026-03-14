/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SentMsgsAwaitingResponse.h"

#include "ISteadyTimeProvider.h"
#include "ITimerCtrl.h"
#include "TimerId.h"
#include "VehicleInfoDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using std::chrono::nanoseconds;
using std::chrono::seconds;
using std::chrono::steady_clock;
using std::chrono::time_point;

SentMsgsAwaitingResponse::SentMsgsAwaitingResponse(
    ITimerCtrl& timerCtrl,
    ISteadyTimeProvider& timeProvider,
    const std::chrono::nanoseconds& noResponseTimeout)
    : mTimerCtrl{timerCtrl}
    , mTimeProvider{timeProvider}
    , mNoResponseTimeout{noResponseTimeout}
{
}

auto SentMsgsAwaitingResponse::addChangeRequestMsg(
    std::unique_ptr<ChangeRequestMsg> changeRequestMsg) -> void
{
    std::lock_guard<std::mutex> lock{mMutex};

    if (changeRequestMsg != nullptr) {
        const auto wasEmpty{mMessages.empty()};
        const auto sequenceNumber{changeRequestMsg->getSequenceNumber().getValue()};
        if (mMessages.find(sequenceNumber) != mMessages.end()) {
            MLOGW(
                LogFuncId::VID,
                SentMsgsAwaitingResponse_addChangeRequestMsg_Msg_is_already_present_sequence_number,
                static_cast<int32_t>(sequenceNumber));
        }
        else {
            mMessages.insert({sequenceNumber, std::move(changeRequestMsg)});
            if (wasEmpty) {
                setNextNoResponseTimer();
            }
        }
    }
    else {
        MLOGW(LogFuncId::VID, SentMsgsAwaitingResponse_addChangeRequestMsg_Msg_is_nullptr);
    }
}

auto SentMsgsAwaitingResponse::extractChangeRequestMsg(const SequenceNumber& sequenceNumber)
    -> std::unique_ptr<ChangeRequestMsg>
{
    std::lock_guard<std::mutex> lock{mMutex};
    std::unique_ptr<ChangeRequestMsg> msg;

    auto it{mMessages.find(sequenceNumber.getValue())};
    if (it != mMessages.end()) {
        msg = std::move(it->second);
        mMessages.erase(it);
    }
    return msg;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

auto SentMsgsAwaitingResponse::extractExpired() -> std::vector<std::unique_ptr<ChangeRequestMsg>>
{
    std::lock_guard<std::mutex> lock{mMutex};
    std::vector<std::unique_ptr<ChangeRequestMsg>> messages;

    if (!mMessages.empty()) {
        const auto now{mTimeProvider.now()};
        for (auto msg = mMessages.begin(); msg != mMessages.end();) {
            const auto expirationTime{msg->second->getRequestTimepoint() + mNoResponseTimeout};
            if (now > expirationTime) {
                messages.push_back(std::move(msg->second));
                msg = mMessages.erase(msg);
            }
            else {
                ++msg;
            }
        }

        if (!mMessages.empty()) {
            setNextNoResponseTimer();
        }
    }
    return messages;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

auto SentMsgsAwaitingResponse::getNextTimerDuration() const -> nanoseconds
{
    nanoseconds duration{0};

    const auto begin{mMessages.begin()};
    // LCOV_EXCL_START - this check is precaution, imposible to simulate in unit-tests.
    if (begin != mMessages.end()) {
        // LCOV_EXCL_STOP
        auto nextTimePoint{getOldestRequestTimepoint()};
        nextTimePoint += mNoResponseTimeout;

        if (nextTimePoint > mTimeProvider.now()) {
            duration = nextTimePoint - mTimeProvider.now();
        }
    }
    return duration;
}

auto SentMsgsAwaitingResponse::getOldestRequestTimepoint() const -> time_point<steady_clock>
{
    time_point<steady_clock> oldestTimePoint;

    const auto begin{mMessages.begin()};
    // LCOV_EXCL_START - this check is precaution, imposible to simulate in unit-tests.
    if (begin != mMessages.end()) {
        // LCOV_EXCL_STOP
        oldestTimePoint = begin->second->getRequestTimepoint();
        for (const auto& msg : mMessages) {
            if (oldestTimePoint > msg.second->getRequestTimepoint()) {
                oldestTimePoint = msg.second->getRequestTimepoint();
            }
        }
    }
    return oldestTimePoint;
}

auto SentMsgsAwaitingResponse::setNextNoResponseTimer() const -> void
{
    mTimerCtrl.resetTimer(TimerId::WaitForSetRequestResponse, getNextTimerDuration());
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
