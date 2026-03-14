/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ReceivedMsgsAwaitingSending.h"
#include "ISteadyTimeProvider.h"
#include "ITimerCtrl.h"
#include "VehicleInfoDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using std::chrono::milliseconds;
using std::chrono::nanoseconds;
using std::chrono::steady_clock;
using std::chrono::time_point;

ReceivedMsgsAwaitingSending::ReceivedMsgsAwaitingSending(
    ITimerCtrl& timerCtrl,
    ISteadyTimeProvider& timeProvider,
    const std::chrono::nanoseconds& waitRepeatTimeout)
    : mTimerCtrl{timerCtrl}
    , mTimeProvider{timeProvider}
    , mWaitRepeatTimeout{waitRepeatTimeout}
{
}

auto ReceivedMsgsAwaitingSending::addChangeRequestMsg(
    std::unique_ptr<ChangeRequestMsg> changeRequestMsg) -> void
{
    std::unique_lock<std::mutex> lock{mLock};

    if (changeRequestMsg != nullptr) {
        auto sequenceNumber{changeRequestMsg->getSequenceNumber().getValue()};
        if (mStorage.find(sequenceNumber) == mStorage.end()) {
            mStorage[sequenceNumber] = std::move(changeRequestMsg);
        }
        else {
            MLOGW(
                LogFuncId::VID,
                ReceivedMsgsAwaitingSending_addChangeRequestMsg_Msg_is_already_present_sequence_number,
                static_cast<int>(sequenceNumber));
        }
    }
    else {
        MLOGW(LogFuncId::VID,
              LogId::ReceivedMsgsAwaitingSending_addChangeRequestMsg_Msg_is_nullptr);
    }

    if (isOneMsgInStorage()) {
        setNextSendingTimer();
    }
}

auto ReceivedMsgsAwaitingSending::extractMsgsToSend()
    -> std::vector<std::unique_ptr<ChangeRequestMsg>>
{
    std::unique_lock<std::mutex> lock{mLock};

    std::vector<std::unique_ptr<ChangeRequestMsg>> expiredMsgs;

    auto it{mStorage.begin()};
    while (it != mStorage.end()) {
        if (isMsgTimeExpired(it->second)) {
            expiredMsgs.push_back(std::move(it->second));
            it = mStorage.erase(it);
        }
        else {
            ++it;
        }
    }

    if (isStorageNotEmpty()) {
        setNextSendingTimer();
    }

    return expiredMsgs;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

auto ReceivedMsgsAwaitingSending::isMsgTimeExpired(
    const std::unique_ptr<ChangeRequestMsg>& msg) const -> bool
{
    auto timeWhenMsgShouldBeSent{msg->getResponseTimepoint() + mWaitRepeatTimeout};
    return mTimeProvider.now() > timeWhenMsgShouldBeSent;
}

auto ReceivedMsgsAwaitingSending::isOneMsgInStorage() const -> bool { return mStorage.size() == 1; }

auto ReceivedMsgsAwaitingSending::isStorageNotEmpty() const -> bool { return !mStorage.empty(); }

auto ReceivedMsgsAwaitingSending::getOldestRequestTimepoint() const -> time_point<steady_clock>
{
    time_point<steady_clock> oldestTime;  // default c-tor sets time_since_epoch() to zero.
    // LCOV_EXCL_START - this check is imposible to simulate in unit-tests with current impl.
    if (isStorageNotEmpty()) {
        oldestTime = time_point<steady_clock>::max();
    }
    // LCOV_EXCL_STOP

    for (const auto& msg : mStorage) {
        if (msg.second->getResponseTimepoint() < oldestTime) {
            oldestTime = msg.second->getResponseTimepoint();
        }
    }

    return oldestTime;
}

auto ReceivedMsgsAwaitingSending::getNextTimerDuration() const -> nanoseconds
{
    nanoseconds duration{0};
    auto nextTimePoint{getOldestRequestTimepoint() + mWaitRepeatTimeout};

    if (nextTimePoint > mTimeProvider.now()) {
        duration = nextTimePoint - mTimeProvider.now();
    }

    return duration;
}

auto ReceivedMsgsAwaitingSending::setNextSendingTimer() const -> void
{
    mTimerCtrl.resetTimer(TimerId::WaitBeforeRepeatSetRequest, getNextTimerDuration());
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
