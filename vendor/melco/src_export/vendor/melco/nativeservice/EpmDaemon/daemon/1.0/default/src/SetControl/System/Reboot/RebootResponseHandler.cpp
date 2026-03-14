/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RebootResponseHandler.h"

#include "EErrorCode.h"
#include "IRebootErrorReceiver.h"
#include "Tbon.h"
#include "TbonParamType.h"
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

RebootResponseHandler::RebootResponseHandler(IRebootErrorReceiver& errorReceiver)
    : mRebootErrorReceiver{errorReceiver}
{
}

void RebootResponseHandler::onResponse(const std::vector<TbonParameter>& data)
{
    MLOGI(LogId::RebootResponseHandler_onResponse);

    const TbonResponse result = tbon_toEnum8<TbonResponse>(data[1].data);

    if (result == TbonResponse::RESULT) {
        // result object is empty in case of success result
        MLOGI(LogId::RebootResponseHandler_onResponse_success);
    }
    else if (result == TbonResponse::ERROR) {
        const auto errorObject = fromByteArray(data[2].data);
        const auto rebootError = tbon_toEnum8<ERebootError>(errorObject[0].data);
        const auto rebootErrorStr = toString(rebootError);

        MLOGW(LogId::RebootResponseHandler_onResponse_error, rebootErrorStr.c_str());

        mRebootErrorReceiver.onRebootError(rebootError);
    }
}

void RebootResponseHandler::onTimeout(uint16_t sequenceId)
{
    MLOGW(LogId::RebootResponseHandler_onTimeout, sequenceId);
}

void RebootResponseHandler::onCommonError(uint16_t, EErrorCode error)
{
    MLOGW(LogId::RebootResponseHandler_onResponse_error, toString(error).c_str());

    mRebootErrorReceiver.onRebootError(ERebootError::COMMON_ERROR);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
