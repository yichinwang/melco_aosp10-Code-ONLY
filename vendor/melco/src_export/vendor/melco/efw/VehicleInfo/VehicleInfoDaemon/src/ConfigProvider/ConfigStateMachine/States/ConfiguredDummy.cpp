/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfiguredDummy.h"
#include "ITimerCtrl.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

ConfiguredDummy::ConfiguredDummy(IConfigStateMachine& sm,
                                 ILdtCommunicationRestartHandler& ldtCommunicationRestartHandler,
                                 ITimerCtrl& timerCtrl)
    : ConfigStateBase{sm}
    , mLdtCommunicationRestartHandler{ldtCommunicationRestartHandler}
    , mTimerCtrl{timerCtrl}
{
}

void ConfiguredDummy::enter()
{
    if (mStateMachine.getConfigStateContext().isLdtCommunicationRestartRequired()) {
        mLdtCommunicationRestartHandler.restartCommunicationWithLdt();
        mStateMachine.getConfigStateContext().clearLdtCommunicationRestartRequest();
    }
    mTimerCtrl.startTimer(TimerId::WaitForValidDataFromLdt);
}

std::string ConfiguredDummy::getName() const { return "ConfiguredDummy"; }

void ConfiguredDummy::stateChangeNotification(const std::vector<uint8_t>& cyclicData)
{
    const ProxyConfigId newProxyConfigId{cyclicData};
    if (newProxyConfigId.isValid()) {
        mTimerCtrl.stopTimerRequest(TimerId::WaitForValidDataFromLdt);
        auto& context = mStateMachine.getConfigStateContext();
        auto& currentProxyConfigId = context.getProxyConfigId();

        if (newProxyConfigId != currentProxyConfigId) {
            context.setProxyConfigId(newProxyConfigId);
            mStateMachine.setState(ConfigStateId::LoadingByCyclicData);
        }
    }
}

auto ConfiguredDummy::onTimeout(TimerId timerId) -> void
{
    if (timerId == TimerId::WaitForValidDataFromLdt) {
        mStateMachine.setState(ConfigStateId::LoadingBySavedFnum);
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
