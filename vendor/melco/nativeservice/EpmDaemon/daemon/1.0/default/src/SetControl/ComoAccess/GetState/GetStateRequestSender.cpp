/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetStateRequestSender.h"

#include "ComoAccessCommon.h"
#include "IGetStateResponseListener.h"
#include "IGetStateResponseSubscription.h"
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

// Because of hidden branches inside vector, which cannot be covered in this test
// LCOV_EXCL_LINE should be used to improve branch coverage report
// clang-format off
static const std::vector<TbonParameter> FILE_NAME = { // LCOV_EXCL_LINE
    // clang-format on
    {TbonParamType::STRING, tbon_fromString("/avb-interface")},
};

static const std::vector<TbonParameter> GETSTATE_REQUEST = {
    {TbonParamType::UINT16, tbon_fromUint16(0x0004)},  // Method 0004 - Get state request
    {TbonParamType::OBJECT, toByteArray(FILE_NAME)},   // Params - Absolute object name
};

GetStateRequestSender::GetStateRequestSender(
    std::shared_ptr<ISetControlCommandSender> setControlCommandSender,
    std::shared_ptr<IGetStateResponseSubscription> receiver)
    : mSetControlCommandSender{setControlCommandSender}
    , mGetStateResponseSubscription{receiver}
{
}

bool GetStateRequestSender::sendGetStateRequest(std::shared_ptr<IGetStateResponseListener> listener)
{
    const uint16_t sequenceId =
        mSetControlCommandSender->prepare(COMO_ACCESS_DESCRIPTOR_INDEX, GETSTATE_REQUEST);
    mGetStateResponseSubscription->registerListener(sequenceId, listener);
    MLOGI(LogId::GetStateRequestSender_sendGetStateRequest, sequenceId);
    return mSetControlCommandSender->send(sequenceId, DEFAULT_AVDECC_TIMEOUT, true);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
