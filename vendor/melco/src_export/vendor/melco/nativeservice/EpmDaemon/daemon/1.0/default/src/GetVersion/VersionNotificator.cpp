/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VersionNotificator.h"
#include "EpmdLog.h"
#include "IResultNotifier.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

VersionNotificator::VersionNotificator(IResultNotifier& resultNotifier)
    : mResultNotifier{resultNotifier}
{
}

void VersionNotificator::onReadMetaInfoResponse(uint16_t sequenceId, const FwVersion& fwVersion)
{
    MLOGI(LogId::VersionNotificator_onReadMetaInfoResponse, sequenceId);
    mResultNotifier.onVersionRequestResult(fwVersion);
}

void VersionNotificator::onReadMetaInfoTimeout(uint16_t sequenceId)
{
    MLOGW(LogId::VersionNotificator_onReadMetaInfoTimeout, sequenceId);
    mResultNotifier.onVersionRequestResult({});
}

void VersionNotificator::onReadMetaInfoError(EErrorCode code, uint16_t sequenceId)
{
    MLOGW(LogId::VersionNotificator_onReadMetaInfoError, static_cast<uint8_t>(code), sequenceId);
    mResultNotifier.onVersionRequestResult({});
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
