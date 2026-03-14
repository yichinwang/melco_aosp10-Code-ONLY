/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetCountersResponseReceiver.h"

#include "EErrorCode.h"
#include "EGetCountersError.h"
#include "IGetCountersResponseListener.h"
#include "Tbon.h"
#include "TbonResponse.h"

#include "EpmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

void GetCountersResponseReceiver::onResponse(const std::vector<TbonParameter>& data)
{
    const uint16_t sequenceId = tbon_toUint16(data[3].data);
    MLOGI(LogId::GetCountersResponseReceiver_onResponse, sequenceId);

    if (mListeners.count(sequenceId)) {
        const auto responseType = tbon_toEnum8<TbonResponse>(data[1].data);
        const auto paramsObject = fromByteArray(data[2].data);

        if (responseType == TbonResponse::RESULT) {
            const auto maxCounterBlocks = tbon_toUint16(paramsObject[0].data);
            const auto arrOfCounters = tbon_toUint16(paramsObject[1].data);
            const auto counters = tbon_toUint32Arr(paramsObject[2].data);
            mListeners[sequenceId]->onGetCountersResponse(sequenceId, maxCounterBlocks,
                                                          arrOfCounters, counters);
        }
        else if (responseType == TbonResponse::ERROR) {
            mListeners[sequenceId]->onGetCountersError(
                sequenceId, tbon_toEnum8<EGetCountersError>(paramsObject[0].data));
        }

        mListeners.erase(sequenceId);
    }
    else {
        MLOGW(LogId::GetCountersResponseReceiver_no_listener, sequenceId);
    }
}

void GetCountersResponseReceiver::registerListener(
    uint16_t sequenceId,
    std::shared_ptr<IGetCountersResponseListener> newListener)
{
    if (mListeners.count(sequenceId) == 0) {
        mListeners[sequenceId] = newListener;
    }
    else {
        MLOGW(LogId::GetCountersResponseReceiver_listener_already_subscribed, sequenceId);
    }
}

void GetCountersResponseReceiver::onTimeout(uint16_t sequenceId)
{
    MLOGI(LogId::GetCountersResponseReceiver_onTimeout, sequenceId);
    if (mListeners.count(sequenceId)) {
        mListeners[sequenceId]->onGetCountersTimeout(sequenceId);
    }
    else {
        MLOGW(LogId::GetCountersResponseReceiver_no_listener, sequenceId);
    }
}

void GetCountersResponseReceiver::onCommonError(uint16_t sequenceId, EErrorCode)
{
    if (mListeners.count(sequenceId)) {
        mListeners[sequenceId]->onGetCountersError(sequenceId, EGetCountersError::COMMON_ERROR);
        mListeners.erase(sequenceId);
    }
    else {
        MLOGW(LogId::GetCountersResponseReceiver_onCommonError_No_Listener, sequenceId);
    }
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
