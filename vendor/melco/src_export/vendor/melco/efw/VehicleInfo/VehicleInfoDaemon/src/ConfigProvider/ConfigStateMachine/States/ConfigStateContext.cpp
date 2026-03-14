/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigStateContext.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

ConfigStateContext::ConfigStateContext()
    : mIsldtCommunicationRestartRequested{false}
    , mIsSelfRebootRequired{false}
{
}

auto ConfigStateContext::getProxyConfigId() -> ProxyConfigId& { return mProxyConfigId; }

auto ConfigStateContext::setProxyConfigId(const ProxyConfigId& proxyConfigId) -> void
{
    mProxyConfigId = proxyConfigId;
}

auto ConfigStateContext::isSelfRebootRequired() const -> bool { return mIsSelfRebootRequired; }

auto ConfigStateContext::setSelfRebootRequired() -> void { mIsSelfRebootRequired = true; }

bool ConfigStateContext::isLdtCommunicationRestartRequired() const
{
    return mIsldtCommunicationRestartRequested;
}

void ConfigStateContext::setLdtCommunicationRestartRequired()
{
    mIsldtCommunicationRestartRequested = true;
}

void ConfigStateContext::clearLdtCommunicationRestartRequest()
{
    mIsldtCommunicationRestartRequested = false;
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
