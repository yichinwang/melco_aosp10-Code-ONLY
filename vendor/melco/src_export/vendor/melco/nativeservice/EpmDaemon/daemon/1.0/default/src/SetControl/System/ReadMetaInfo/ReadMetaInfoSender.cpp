/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ReadMetaInfoSender.h"

#include "IReadMetaInfoResponseSubscription.h"
#include "ISetControlCommandSender.h"

#include "EpmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

const std::vector<TbonParameter> METAINFO_REQUEST = {
    {TbonParamType::UINT16, tbon_fromUint16(0x0001)},  // Method 0001 - Read metadata info
    {TbonParamType::OBJECT, {}},                       // Empty object
};

constexpr uint16_t SYSTEM_DESCRIPTOR_INDEX = 0x0000;

ReadMetaInfoSender::ReadMetaInfoSender(
    std::shared_ptr<ISetControlCommandSender> commandSender,
    std::shared_ptr<IReadMetaInfoResponseSubscription> responseHandler)
    : mSetControlCommandSender{commandSender}
    , mReadMetaInfoResponseSubscription{responseHandler}
{
}

void ReadMetaInfoSender::requestMetaInfo(std::shared_ptr<IReadMetaInfoResponseListener> listener)
{
    const uint16_t sequenceId =
        mSetControlCommandSender->prepare(SYSTEM_DESCRIPTOR_INDEX, METAINFO_REQUEST);
    mReadMetaInfoResponseSubscription->registerListener(sequenceId, listener);
    MLOGI(LogId::ReadMetaInfoSender_requestMetaInfo, sequenceId);
    mSetControlCommandSender->send(sequenceId);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
