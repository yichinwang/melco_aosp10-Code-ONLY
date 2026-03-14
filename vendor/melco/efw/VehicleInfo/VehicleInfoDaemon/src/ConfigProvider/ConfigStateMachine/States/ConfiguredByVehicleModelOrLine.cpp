/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfiguredByVehicleModelOrLine.h"
#include "ConfigStateId.h"
#include "ProxyConfigId.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

ConfiguredByVehicleModelOrLine::ConfiguredByVehicleModelOrLine(
    IConfigStateMachine& stateMachine,
    ILdtCommunicationRestartHandler& ldtCommunicationRestartHandler)
    : ConfigStateBase{stateMachine}
    , mLdtCommunicationRestartHandler{ldtCommunicationRestartHandler}
{
}

auto ConfiguredByVehicleModelOrLine::enter() -> void
{
    if (mStateMachine.getConfigStateContext().isLdtCommunicationRestartRequired()) {
        mLdtCommunicationRestartHandler.restartCommunicationWithLdt();
        mStateMachine.getConfigStateContext().clearLdtCommunicationRestartRequest();
    }
}

auto ConfiguredByVehicleModelOrLine::getName() const -> std::string
{
    return "ConfiguredByVehicleModelOrLine";
}

auto ConfiguredByVehicleModelOrLine::stateChangeNotification(const std::vector<uint8_t>& cyclicData)
    -> void
{
    ProxyConfigId newProxyConfigId{cyclicData};
    if (newProxyConfigId.isType4()) {
        auto& context = mStateMachine.getConfigStateContext();
        context.setProxyConfigId(newProxyConfigId);
        mStateMachine.setState(ConfigStateId::LoadingByCyclicData);
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
