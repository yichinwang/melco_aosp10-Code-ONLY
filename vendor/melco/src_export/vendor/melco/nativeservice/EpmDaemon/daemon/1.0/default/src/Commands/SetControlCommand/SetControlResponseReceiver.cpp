/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SetControlResponseReceiver.h"

#include "Defs.h"
#include "EErrorCode.h"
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

// there is no need to check status from AECP header, because
// it is always OK for SetControlCommand
void SetControlResponseReceiver::onReceive(uint8_t status,
                                           AecpHeader aecpHeader,
                                           const std::vector<uint8_t>& tlvData)
{
    const auto descriptorIndex = aecpHeader.descriptorIndex;

    if (status == AVDECC_RESPONSE_STATUS_SUCCESS) {
        if (mHandlers.count(descriptorIndex)) {
            const auto objectBytes = fromRootObject(tlvData);
            const auto objectData = fromByteArray(objectBytes);
            if (objectData.empty()) {
                // If resulted object with data is empty, that notifies
                // about some kind of wrond tlvData received ( wrong size,
                // wrong format or checksum mismatch)
                // In such case we should ignore the response.
                onTimeout(aecpHeader);
            }
            else {
                parseResponse(descriptorIndex, aecpHeader.sequenceId, objectData);
            }
        }
        else {
            MLOGW(LogId::SetControlResponseReceiver_noHandler, descriptorIndex);
        }
    }
    else {
        MLOGW(LogId::SetControlResponseReceiver_status_not_success, status);
    }
}

void SetControlResponseReceiver::onTimeout(AecpHeader header)
{
    const auto descriptorIndex = header.descriptorIndex;
    const auto sequenceId = header.sequenceId;
    MLOGI(LogId::SetControlResponseReceiver_onTimeout, descriptorIndex, sequenceId);

    if (mHandlers.count(descriptorIndex)) {
        mHandlers[descriptorIndex]->onTimeout(sequenceId);
    }
    else {
        MLOGW(LogId::SetControlResponseReceiver_onTimeout_noHandler, descriptorIndex);
    }
}

void SetControlResponseReceiver::subscribe(uint16_t descriptorIndex,
                                           std::shared_ptr<ISetControlResponseHandler> handler)
{
    if (mHandlers.count(descriptorIndex) == 0) {
        mHandlers[descriptorIndex] = handler;
    }
    else {
        MLOGW(LogId::SetControlResponseReceiver_alreadySubscribed, descriptorIndex);
    }
}

void SetControlResponseReceiver::parseResponse(uint16_t descriptorIndex,
                                               uint16_t sequenceId,
                                               const std::vector<TbonParameter>& response)
{
    const auto responseType = tbon_toEnum8<TbonResponse>(response[1].data);
    const auto responseObject = fromByteArray(response[2].data);
    uint8_t errorCode = 0;
    if (TbonResponse::ERROR == responseType) {
        errorCode = tbon_toUint8(responseObject[0].data);
    }
    // If ErrorCode >= 100, it means that Common Error was received
    if (errorCode >= 100) {
        const auto err = static_cast<EErrorCode>(errorCode);
        MLOGI(LogId::SetControlResponseReceiver_onReceive_onCommonError, sequenceId,
              toString(err).c_str());
        mHandlers[descriptorIndex]->onCommonError(sequenceId, err);
    }
    else {
        mHandlers[descriptorIndex]->onResponse(response);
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
