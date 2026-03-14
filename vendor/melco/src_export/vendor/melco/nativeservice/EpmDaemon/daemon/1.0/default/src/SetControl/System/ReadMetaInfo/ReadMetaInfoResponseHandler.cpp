/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ReadMetaInfoResponseHandler.h"

#include "IReadMetaInfoResponseListener.h"
#include "Tbon.h"
#include "TbonParamType.h"
#include "TbonResponse.h"

#include "EpmdLog.h"

#include <com/mitsubishielectric/ahu/appservice/epm/daemon/1.0/types.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

void ReadMetaInfoResponseHandler::onResponse(const std::vector<TbonParameter>& data)
{
    // TODO: Check malformed data.
    const TbonResponse result = tbon_toEnum8<TbonResponse>(data[1].data);
    const auto sequenceId = tbon_toUint16(data[3].data);
    MLOGI(LogId::ReadMetaInfoResponseHandler_onResponse, sequenceId);
    const auto versionObject = fromByteArray(data[2].data);
    if (mListeners.count(sequenceId)) {
        if (result == TbonResponse::RESULT) {
            const FwVersion fwVersion{
                .activeExcecutable = tbon_toString(versionObject[0].data),
                .chipRevision = tbon_toString(versionObject[1].data),
                .root = tbon_toString(versionObject[2].data),
                .bootloader = tbon_toString(versionObject[3].data),
                .main = tbon_toString(versionObject[4].data),
                .configuration = tbon_toString(versionObject[5].data),
            };

            mListeners[sequenceId]->onReadMetaInfoResponse(sequenceId, fwVersion);
            mListeners.erase(sequenceId);
        }
        else if (result == TbonResponse::ERROR) {
            constexpr uint8_t IDX_ERROR_CODE{0};
            auto errorCode = tbon_toEnum8<EErrorCode>(versionObject[IDX_ERROR_CODE].data);
            mListeners[sequenceId]->onReadMetaInfoError(errorCode, sequenceId);
            mListeners.erase(sequenceId);
        }
    }
    else {
        MLOGW(LogId::ReadMetaInfoResponseHandler_onResponse_noListener, sequenceId);
    }
}

void ReadMetaInfoResponseHandler::onTimeout(uint16_t sequenceId)
{
    if (mListeners.count(sequenceId)) {
        mListeners[sequenceId]->onReadMetaInfoTimeout(sequenceId);
        mListeners.erase(sequenceId);
        MLOGW(LogId::ReadMetaInfoResponseHandler_onTimeout, sequenceId);
    }
    else {
        MLOGW(LogId::ReadMetaInfoResponseHandler_onTimeout_noListener, sequenceId);
    }
}

void ReadMetaInfoResponseHandler::onCommonError(uint16_t sequenceId, EErrorCode error)
{
    if (mListeners.count(sequenceId)) {
        mListeners[sequenceId]->onReadMetaInfoError(error, sequenceId);
        mListeners.erase(sequenceId);
    }
    else {
        MLOGW(LogId::ReadMetaInfoResponseHandler_onCommonError_noListener, sequenceId);
    }
}

void ReadMetaInfoResponseHandler::registerListener(
    uint16_t sequenceId,
    std::shared_ptr<IReadMetaInfoResponseListener> listener)
{
    if (mListeners.count(sequenceId) == 0) {
        mListeners[sequenceId] = listener;
    }
    else {
        MLOGW(LogId::ReadMetaInfoResponseHandler_listener_already_subscribed, sequenceId);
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
