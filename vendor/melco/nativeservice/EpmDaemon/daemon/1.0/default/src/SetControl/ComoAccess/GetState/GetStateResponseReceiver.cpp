/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetStateResponseReceiver.h"

#include "EErrorCode.h"
#include "EGetStateError.h"
#include "ELinkState.h"
#include "IGetStateResponseListener.h"
#include "ITbonResponseValidator.h"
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

GetStateResponseReceiver::GetStateResponseReceiver(const ITbonResponseValidator& validator)
    : mValidator{validator}
{
}

void GetStateResponseReceiver::onResponse(const std::vector<TbonParameter>& data)
{
    static constexpr uint8_t IDX_RESPONSE_BODY_STATE{0};
    static constexpr uint8_t IDX_RESPONSE_TYPE{1};
    static constexpr uint8_t IDX_RESPONSE_BODY{2};
    static constexpr uint8_t IDX_SEQUENCE_ID{3};

    if (mValidator.isValid(data)) {
        const uint16_t sequenceId = tbon_toUint16(data[IDX_SEQUENCE_ID].data);
        MLOGI(LogId::GetStateResponseReceiver_onResponse, sequenceId);
        if (mListeners.count(sequenceId)) {
            const TbonResponse responseType =
                tbon_toEnum8<TbonResponse>(data[IDX_RESPONSE_TYPE].data);
            const std::vector<TbonParameter> paramsObject =
                fromByteArray(data[IDX_RESPONSE_BODY].data);

            if (responseType == TbonResponse::RESULT) {
                mListeners[sequenceId]->onGetStateResponse(
                    sequenceId,
                    tbon_toEnum8<ELinkState>(paramsObject[IDX_RESPONSE_BODY_STATE].data));
            }
            else if (responseType == TbonResponse::ERROR) {
                mListeners[sequenceId]->onGetStateError(
                    sequenceId,
                    tbon_toEnum8<EGetStateError>(paramsObject[IDX_RESPONSE_BODY_STATE].data));
            }

            mListeners.erase(sequenceId);
        }
        else {
            MLOGW(LogId::GetStateResponseReceiver_no_listener, sequenceId);
        }
    }
    else {
        MLOGW(LogId::GetStateResponseReceiver_Invalid_Response_Received);
    }
}

void GetStateResponseReceiver::registerListener(
    uint16_t sequenceId,
    std::shared_ptr<IGetStateResponseListener> newListener)
{
    if (mListeners.count(sequenceId) == 0) {
        mListeners[sequenceId] = newListener;
    }
    else {
        MLOGW(LogId::GetStateResponseReceiver_listener_already_subscribed, sequenceId);
    }
}

void GetStateResponseReceiver::onTimeout(uint16_t sequenceId)
{
    MLOGI(LogId::GetStateResponseReceiver_onTimeout, sequenceId);
    if (mListeners.count(sequenceId)) {
        mListeners[sequenceId]->onGetStateTimeout(sequenceId);
    }
    else {
        MLOGW(LogId::GetStateResponseReceiver_no_listener, sequenceId);
    }
}

void GetStateResponseReceiver::onCommonError(uint16_t sequenceId, EErrorCode)
{
    if (mListeners.count(sequenceId)) {
        mListeners[sequenceId]->onGetStateError(sequenceId, EGetStateError::COMMON_ERROR);
        mListeners.erase(sequenceId);
    }
    else {
        MLOGW(LogId::GetStateResponseReceiver_onCommonError_No_Listener, sequenceId);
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
