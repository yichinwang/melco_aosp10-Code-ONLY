/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetCountersRequestSender.h"

#include "ComoAccessCommon.h"
#include "IGetCountersResponseListener.h"
#include "IGetCountersResponseSubscription.h"
#include "ISetControlCommandSender.h"
#include "Tbon.h"
#include "TbonParameter.h"

#include "EpmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

static const std::vector<TbonParameter> REQUEST_PARAMS = {
    {TbonParamType::STRING, tbon_fromString("/mediastream-talker")},  // absolute object name
    {TbonParamType::UINT16, tbon_fromUint16(0x0000)},                 // counter block number
};

static const std::vector<TbonParameter> GET_COUNTERS_REQUEST = {
    {TbonParamType::UINT16, tbon_fromUint16(0x0007)},      // Method 0007 - Get couters request
    {TbonParamType::OBJECT, toByteArray(REQUEST_PARAMS)},  // Request params
};

GetCountersRequestSender::GetCountersRequestSender(
    std::shared_ptr<ISetControlCommandSender> setControlCommandSender,
    std::shared_ptr<IGetCountersResponseSubscription> subscription)
    : mSetControlCommandSender{setControlCommandSender}
    , mGetCountersResponseSubscription{subscription}
{
}

bool GetCountersRequestSender::sendGetCountersRequest(
    std::shared_ptr<IGetCountersResponseListener> listener)
{
    const uint16_t sequenceId =
        mSetControlCommandSender->prepare(COMO_ACCESS_DESCRIPTOR_INDEX, GET_COUNTERS_REQUEST);
    mGetCountersResponseSubscription->registerListener(sequenceId, listener);
    MLOGI(LogId::GetCountersRequestSender_sendRequest, sequenceId);
    return mSetControlCommandSender->send(sequenceId, DEFAULT_AVDECC_TIMEOUT);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
