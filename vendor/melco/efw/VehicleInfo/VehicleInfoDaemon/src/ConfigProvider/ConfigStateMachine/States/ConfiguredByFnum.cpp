/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfiguredByFnum.h"
#include "ConfigStateId.h"

#include <algorithm>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

ConfiguredByFnum::ConfiguredByFnum(IConfigStateMachine& stateMachine,
                                   ILdtCommunicationRestartHandler& ldtCommunicationRestartHandler)
    : ConfigStateBase{stateMachine}
    , mLdtCommunicationRestartHandler{ldtCommunicationRestartHandler}
{
}

auto ConfiguredByFnum::enter() -> void
{
    if (mStateMachine.getConfigStateContext().isLdtCommunicationRestartRequired()) {
        mLdtCommunicationRestartHandler.restartCommunicationWithLdt();
        mStateMachine.getConfigStateContext().clearLdtCommunicationRestartRequest();
    }
}

auto ConfiguredByFnum::getName() const -> std::string { return "ConfiguredByFnum"; }

auto ConfiguredByFnum::stateChangeNotification(const std::vector<uint8_t>& cyclicData) -> void
{
    ProxyConfigId newProxyConfigId{cyclicData};
    if (newProxyConfigId.isValid()) {
        auto& context = mStateMachine.getConfigStateContext();
        auto& currentProxyConfigId = context.getProxyConfigId();

        if (newProxyConfigId != currentProxyConfigId) {
            context.setProxyConfigId(newProxyConfigId);
            mStateMachine.setState(ConfigStateId::LoadingByCyclicData);
        }
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
