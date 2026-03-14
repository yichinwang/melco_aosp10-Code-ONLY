/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ChangeRequestStorage.h"

#include <algorithm>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

ChangeRequestStorage::ChangeRequestStorage(IExternalNotification& externalNotification)
    : mExternalNotification{externalNotification}
{
}

auto ChangeRequestStorage::add(const ChangeRequestData& changeRequestData) -> void
{
    std::lock_guard<std::mutex> lock{mMutex};

    checkCriterias(changeRequestData);

    if (mChunksToSend.empty()) {
        mChunksToSend.push(std::vector<ChangeRequestData>{});
    }

    mChunksToSend.back().emplace_back(changeRequestData);
}

auto ChangeRequestStorage::getChangeMessageData() -> std::vector<ChangeRequestData>
{
    std::vector<ChangeRequestData> chunkToSend;
    std::lock_guard<std::mutex> lock{mMutex};
    if (!mChunksToSend.empty()) {
        if (mChunksToSend.size() == 1) {
            clearCriterias();
        }
        chunkToSend = mChunksToSend.front();
        mChunksToSend.pop();
    }
    return chunkToSend;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

auto ChangeRequestStorage::addSendingCriteria(std::shared_ptr<ISendingCriteria> sendingCriteria)
    -> void
{
    mSendCriterias.emplace_back(sendingCriteria);
}

auto ChangeRequestStorage::checkCriterias(const ChangeRequestData& changeRequestData) -> void
{
    for (const auto& sendingCriteria : mSendCriterias) {
        sendingCriteria->updateState(changeRequestData);
        if (sendingCriteria->isSendingEligible()) {
            mChunksToSend.push(std::vector<ChangeRequestData>{});
            mExternalNotification.notify();
            resetCriterias(changeRequestData);
            break;
        }
    }
}

auto ChangeRequestStorage::clearCriterias() -> void
{
    std::for_each(std::cbegin(mSendCriterias), std::cend(mSendCriterias),
                  [](const auto& c) { c->clearState(); });
}

auto ChangeRequestStorage::resetCriterias(const ChangeRequestData& changeRequestData) -> void
{
    std::for_each(std::cbegin(mSendCriterias), std::cend(mSendCriterias),
                  [&changeRequestData](const auto& c) { c->resetState(changeRequestData); });
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
