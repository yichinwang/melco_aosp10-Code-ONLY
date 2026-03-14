/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigStateMachine.h"
#include "ConfigMsgLoggerWrapper.h"
#include "VehicleInfoDaemonLog.h"

#include <cstdint>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

ConfigStateMachine::ConfigStateMachine(IConfigStatesFactory& statesFactory,
                                       ConfigMsgLoggerWrapper& configMsgLoggerWrapper,
                                       IExecutor& executor)
    : mStatesFactory{statesFactory}
    , mConfigMsgLoggerWrapper{configMsgLoggerWrapper}
    , mExecutor{executor}
{
}

auto ConfigStateMachine::setState(ConfigStateId stateId) -> void
{
    auto newState{mStatesFactory.makeConfigState(*this, stateId)};

    if (newState != nullptr) {
        if (mState != nullptr) {
            mConfigMsgLoggerWrapper.logMsgI(ConfigStateMachine_exit, mState->getName().c_str());
            mState->exit();
        }

        mState = std::move(newState);
        mConfigMsgLoggerWrapper.logMsgI(ConfigStateMachine_enter, mState->getName().c_str());

        mState->enter();
    }
}

auto ConfigStateMachine::stateChangeNotification(const std::vector<uint8_t>& data) -> void
{
    mExecutor.execute([this, data]() {
        if (mState != nullptr) {
            mState->stateChangeNotification(data);
        }
    });
}

auto ConfigStateMachine::getConfigStateContext() -> ConfigStateContext& { return mContext; }

auto ConfigStateMachine::onTimeout(TimerId timerId) -> void
{
    mExecutor.execute([this, timerId]() {
        mConfigMsgLoggerWrapper.logMsgI(ConfigStateMachine_timeout, mState->getName().c_str());
        mState->onTimeout(timerId);
    });
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
