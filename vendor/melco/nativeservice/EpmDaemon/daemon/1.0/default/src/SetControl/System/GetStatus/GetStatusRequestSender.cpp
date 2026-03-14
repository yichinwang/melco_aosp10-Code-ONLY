/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetStatusRequestSender.h"
#include "EpmdCommon.h"
#include "EpmdLog.h"
#include "GetStatusResponseReceiver.h"

#include "ISetControlCommandSender.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

const std::vector<TbonParameter> GETSTATUS_REQUEST = {
    {TbonParamType::UINT16, tbon_fromUint16(0x0002)},  // Method 0002 - Request get status
    {TbonParamType::OBJECT, {}},                       // Empty object
};

GetStatusRequestSender::GetStatusRequestSender(
    std::shared_ptr<ISetControlCommandSender> sender,
    std::shared_ptr<IGetStatusResponseSubscription> receiver)
    : mSetControlCommandSender{sender}
    , mGetStatusResponseSubscription{receiver}
{
}

bool GetStatusRequestSender::sendGetStatusRequest(
    std::shared_ptr<IGetStatusResponseListener> listener)
{
    const uint16_t sequenceId = mSetControlCommandSender->prepare(0, GETSTATUS_REQUEST);
    mGetStatusResponseSubscription->registerListener(sequenceId, listener);
    MLOGI(LogId::GetStatusRequestSender_sendGetStatusRequest, sequenceId);
    return mSetControlCommandSender->send(sequenceId);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
