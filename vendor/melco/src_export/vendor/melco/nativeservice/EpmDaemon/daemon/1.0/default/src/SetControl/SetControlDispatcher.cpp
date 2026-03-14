/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SetControlDispatcher.h"

#include "EErrorCode.h"
#include "EpmdLog.h"
#include "TbonParamType.h"

#include <algorithm>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

SetControlDispatcher::SetControlDispatcher(ISetControlCommandSender& commandSender)
    : mSetControlCommandSender{commandSender}
{
}

void SetControlDispatcher::onResponse(const std::vector<TbonParameter>& data)
{
    const auto methodId = getMethodId(data);

    std::lock_guard<std::recursive_mutex> lock{mMutex};
    if (mHandlers.count(methodId)) {
        mHandlers.at(methodId)->onResponse(data);
        auto& v = mSequenceIds.at(methodId);
        const auto it = std::find(std::cbegin(v), std::cend(v), getSequenceId(data));
        if (it != std::cend(v)) {
            v.erase(it);
        }
    }
    else {
        MLOGW(LogId::SetControlDispatcher_noHandler, methodId);
    }
}

void SetControlDispatcher::onTimeout(uint16_t sequenceId)
{
    MLOGI(LogId::SetControlDispatcher_onTimeout, sequenceId);

    std::lock_guard<std::recursive_mutex> lock{mMutex};
    for (auto& ids : mSequenceIds) {
        auto it = std::find(std::begin(ids.second), std::end(ids.second), sequenceId);
        if (it != std::end(ids.second)) {
            mHandlers.at(ids.first)->onTimeout(sequenceId);
            ids.second.erase(it);
            break;
        }
    }
}

void SetControlDispatcher::onCommonError(uint16_t sequenceId, EErrorCode error)
{
    std::lock_guard<std::recursive_mutex> lock{mMutex};
    for (auto& ids : mSequenceIds) {
        auto it = std::find(std::begin(ids.second), std::end(ids.second), sequenceId);
        if (it != std::end(ids.second)) {
            mHandlers.at(ids.first)->onCommonError(sequenceId, error);
            ids.second.erase(it);
            break;
        }
    }
}

void SetControlDispatcher::subscribe(uint16_t methodId,
                                     std::shared_ptr<ISetControlResponseHandler> handler)
{
    if (mHandlers.count(methodId) == 0) {
        mHandlers[methodId] = handler;
        mSequenceIds[methodId];
    }
    else {
        MLOGW(LogId::SetControlDispatcher_alreadySubscribed, methodId);
    }
}

bool SetControlDispatcher::send(uint16_t descriptorIndex,
                                const std::vector<TbonParameter>& params,
                                const std::chrono::milliseconds timeout,
                                bool logResponse)
{
    const uint16_t sequenceId = prepare(descriptorIndex, params);
    return mSetControlCommandSender.send(sequenceId, timeout, logResponse);
}

bool SetControlDispatcher::send(uint16_t sequenceId,
                                const std::chrono::milliseconds timeout,
                                bool logResponse)
{
    return mSetControlCommandSender.send(sequenceId, timeout, logResponse);
}

uint16_t SetControlDispatcher::prepare(uint16_t descriptorIndex,
                                       const std::vector<TbonParameter>& params)
{
    const auto methodId = getMethodId(params);
    const auto sequenceId = mSetControlCommandSender.prepare(descriptorIndex, params);
    linkSequenceId(methodId, sequenceId);
    return sequenceId;
}

void SetControlDispatcher::linkSequenceId(uint16_t methodId, uint16_t sequenceId)
{
    std::lock_guard<std::recursive_mutex> lock{mMutex};
    if (mSequenceIds.count(methodId)) {
        auto& ids = mSequenceIds.at(methodId);
        if (std::find(std::begin(ids), std::end(ids), sequenceId) == std::end(ids)) {
            mSequenceIds.at(methodId).emplace_back(sequenceId);
        }
        else {
            MLOGW(LogId::SetControlDispatcher_linkSequenceId_id_exist, sequenceId, methodId);
        }
    }
    else {
        MLOGW(LogId::SetControlDispatcher_linkSequenceId_no_handler, methodId);
    }
}

uint16_t SetControlDispatcher::getMethodId(const std::vector<TbonParameter>& data)
{
    // TODO: Add param check here.
    return tbon_toUint16(data[0].data);
}
uint16_t SetControlDispatcher::getSequenceId(const std::vector<TbonParameter>& data)
{
    // TODO: Add param check here.
    return tbon_toUint16(data[3].data);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
