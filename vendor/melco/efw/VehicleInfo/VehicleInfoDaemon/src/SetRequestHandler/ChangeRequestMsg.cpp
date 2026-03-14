/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ChangeRequestMsg.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

ChangeRequestMsg::ChangeRequestMsg(SequenceNumber sequenceNumber,
                                   std::vector<ChangeRequestData> data,
                                   int sentRequestsCounter)
    : mSequenceNumber{sequenceNumber}
    , mChangeRequests{data}
    , mSentRequestsCounter{sentRequestsCounter}
{
}

auto ChangeRequestMsg::getSequenceNumber() const -> SequenceNumber { return mSequenceNumber; }

auto ChangeRequestMsg::isChangeRequestPresentBySignalId(const int signalId) const -> bool
{
    bool found = false;

    for (const auto& item : mChangeRequests) {
        if (item.mSignalId == signalId) {
            found = true;
            break;
        }
    }

    return found;
}

auto ChangeRequestMsg::getChangeRequestBySignalId(const int signalId) const -> ChangeRequestData
{
    ChangeRequestData changeRequestData = {};

    for (const auto& item : mChangeRequests) {
        if (item.mSignalId == signalId) {
            changeRequestData = item;
            break;
        }
    }

    return changeRequestData;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

auto ChangeRequestMsg::getSentRequestsCounter() const -> int { return mSentRequestsCounter; }

auto ChangeRequestMsg::incrementSentRequestsCounterByOne() -> void { ++mSentRequestsCounter; }

auto ChangeRequestMsg::getRequestTimepoint() const
    -> std::chrono::time_point<std::chrono::steady_clock>
{
    return mRequestTimepoint;
}

auto ChangeRequestMsg::setRequestTimepoint(
    std::chrono::time_point<std::chrono::steady_clock> timepoint) -> void
{
    mRequestTimepoint = timepoint;
}

auto ChangeRequestMsg::getResponseTimepoint() const
    -> std::chrono::time_point<std::chrono::steady_clock>
{
    return mResponseTimepoint;
}

auto ChangeRequestMsg::setResponseTimepoint(
    std::chrono::time_point<std::chrono::steady_clock> timepoint) -> void
{
    mResponseTimepoint = timepoint;
}

auto ChangeRequestMsg::getRawMsg() const -> std::vector<uint8_t>
{
    std::vector<uint8_t> message;

    if (mChangeRequests.size()) {
        // 2 bytes are used for sequence number and size of vector of requests.
        size_t vectorSize = 2;

        for (const auto& request : mChangeRequests) {
            vectorSize += request.mData.size();
        }

        message = std::vector<uint8_t>{mSequenceNumber.getValue(),
                                       static_cast<uint8_t>(mChangeRequests.size())};
        message.reserve(vectorSize);

        for (const auto& request : mChangeRequests) {
            message.insert(std::end(message), std::cbegin(request.mData), std::cend(request.mData));
        }
    }

    return message;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
