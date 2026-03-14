/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AvnuCountersHandler.h"
#include "EpmdLog.h"
#include "IAvnuCountersReceiver.h"
#include "IGetAvnuCountersSender.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

AvnuCountersHandler::AvnuCountersHandler(IGetAvnuCountersSender& countersSender)
    : mGetAvnuCountersSender{countersSender}
{
}

void AvnuCountersHandler::requestCounters(std::shared_ptr<IAvnuCountersReceiver> receiver)
{
    std::lock_guard<std::mutex> lock{mMutex};
    if (isRequestInProgress) {
        MLOGW(LogId::AvnuCountersHandler_prematureRequestCounters);
        return;
    }
    mAvnuCountersReceiver = receiver;
    isRequestInProgress = true;
    resetCountersStatus();
    requestNextCountersGroup();
}

void AvnuCountersHandler::onError(ECounterGroup group)
{
    std::lock_guard<std::mutex> lock{mMutex};
    // A possible case when group is recevied as UNKNOWN, in a such case
    // we can determine a group which caused error manually, as at a one time
    // the only group can be requested.
    if (ECounterGroup::UNKNOWN == group) {
        group = getRequestedGroup();
    }
    MLOGW(LogId::AvnuCountersHandler_onError, toString(group));
    if (!mAvnuCountersReceiver) {
        isRequestInProgress = false;
        MLOGW(LogId::AvnuCountersHandler_onReceive_Empty_Receiver);
        return;
    }
    mCountersGroupStatusMap.insert_or_assign(group, CountersGroupRequestStatus::RESPONSE_RECEIVED);
    if (!requestNextCountersGroup()) {
        mAvnuCountersReceiver->onReceive(mCountersMap);
        isRequestInProgress = false;
    }
}

void AvnuCountersHandler::onReceive(ECounterGroup group, const AvnuCounters& counters)
{
    std::lock_guard<std::mutex> lock{mMutex};
    if (!mAvnuCountersReceiver) {
        isRequestInProgress = false;
        MLOGW(LogId::AvnuCountersHandler_onReceive_Empty_Receiver);
        return;
    }
    mCountersMap.insert_or_assign(group, counters);
    mCountersGroupStatusMap.insert_or_assign(group, CountersGroupRequestStatus::RESPONSE_RECEIVED);
    if (!requestNextCountersGroup()) {
        mAvnuCountersReceiver->onReceive(mCountersMap);
        isRequestInProgress = false;
    }
}

void AvnuCountersHandler::onTimeout()
{
    std::lock_guard<std::mutex> lock{mMutex};
    const auto group = getRequestedGroup();
    MLOGI(LogId::AvnuCountersHandler_onTimeout, toString(group));
    if (!mAvnuCountersReceiver) {
        isRequestInProgress = false;
        MLOGW(LogId::AvnuCountersHandler_onReceive_Empty_Receiver);
        return;
    }
    mCountersGroupStatusMap.insert_or_assign(group, CountersGroupRequestStatus::RESPONSE_RECEIVED);
    if (!requestNextCountersGroup()) {
        mAvnuCountersReceiver->onReceive(mCountersMap);
        isRequestInProgress = false;
    }
}

void AvnuCountersHandler::resetCountersStatus()
{
    mCountersGroupStatusMap.clear();
    mCountersGroupStatusMap.emplace(ECounterGroup::AVB_INTERFACE,
                                    CountersGroupRequestStatus::WAIT_FOR);
    mCountersGroupStatusMap.emplace(ECounterGroup::CLOCK_DOMAIN,
                                    CountersGroupRequestStatus::WAIT_FOR);
    mCountersGroupStatusMap.emplace(ECounterGroup::STREAM_INPUT,
                                    CountersGroupRequestStatus::WAIT_FOR);
}

bool AvnuCountersHandler::requestNextCountersGroup()
{
    for (auto& it : mCountersGroupStatusMap) {
        if (it.second == CountersGroupRequestStatus::WAIT_FOR) {
            mGetAvnuCountersSender.sendGetCountersRequest(it.first);
            it.second = CountersGroupRequestStatus::REQUEST_SENT;
            return true;
        }
    }
    return false;
}

ECounterGroup AvnuCountersHandler::getRequestedGroup() const
{
    auto result = ECounterGroup::UNKNOWN;
    for (const auto& it : mCountersGroupStatusMap) {
        if (it.second == CountersGroupRequestStatus::REQUEST_SENT) {
            result = it.first;
            break;
        }
    }
    return result;
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
