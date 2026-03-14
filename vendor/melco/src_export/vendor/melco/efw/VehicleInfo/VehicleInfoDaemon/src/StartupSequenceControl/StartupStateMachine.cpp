/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "StartupStateMachine.h"

#include "DummyStartupState.h"
#include "VehicleInfoDaemonLog.h"

#include <cstdint>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

StartupStateMachine::StartupStateMachine()
    : mState{std::make_unique<DummyStartupState>(*this)}
{
}

auto StartupStateMachine::setState(std::unique_ptr<IStartupState> newState)
    -> std::unique_ptr<IStartupState>
{
    if (newState == nullptr) {
        MLOGE(LogFuncId::VID_ERROR, LogId::StartupStateMachine_setState_Invalid_new_state);
        MLOGE(LogFuncId::VID, LogId::StartupStateMachine_setState_Invalid_new_state);

        return nullptr;
    }

    MLOGI(LogFuncId::VID, LogId::StartupStateMachine_setState_Exit_state,
          mState->getName().c_str());
    mState->exit();

    auto oldState = std::move(mState);
    mState = std::move(newState);

    MLOGI(LogFuncId::VID, LogId::StartupStateMachine_setState_Enter_state,
          mState->getName().c_str());
    mState->enter();

    return oldState;
}

auto StartupStateMachine::onAppRestart() -> void
{
    const std::lock_guard<std::mutex> lock{mMutex};
    MLOGI(LogFuncId::VID, LogId::StartupStateMachine_onAppRestart_current_state,
          mState->getName().c_str());

    mState->onAppRestart();
}

auto StartupStateMachine::onAppResume() -> void
{
    const std::lock_guard<std::mutex> lock{mMutex};
    MLOGI(LogFuncId::VID, LogId::StartupStateMachine_onAppResume_current_state,
          mState->getName().c_str());

    mState->onAppResume();
}

auto StartupStateMachine::onAppStartColdboot() -> void
{
    const std::lock_guard<std::mutex> lock{mMutex};
    MLOGI(LogFuncId::VID, LogId::StartupStateMachine_onAppStartColdboot_current_state,
          mState->getName().c_str());

    mState->onAppStartColdboot();
}

auto StartupStateMachine::onAppStartNa() -> void
{
    const std::lock_guard<std::mutex> lock{mMutex};
    MLOGI(LogFuncId::VID, LogId::StartupStateMachine_onAppStartNa_current_state,
          mState->getName().c_str());

    mState->onAppStartNa();
}

auto StartupStateMachine::onAppStop() -> void
{
    const std::lock_guard<std::mutex> lock{mMutex};
    MLOGI(LogFuncId::VID, LogId::StartupStateMachine_onAppStop_current_state,
          mState->getName().c_str());

    mState->onAppStop();
}

auto StartupStateMachine::onCancelEvent() -> void
{
    const std::lock_guard<std::mutex> lock{mMutex};
    MLOGI(LogFuncId::VID, LogId::StartupStateMachine_onCancelEvent_current_state,
          mState->getName().c_str());

    mState->onCancelEvent();
}

auto StartupStateMachine::onCyclicDataReceive() -> void
{
    const std::lock_guard<std::mutex> lock{mMutex};
    mState->onCyclicDataReceive();
}

auto StartupStateMachine::onFailEvent() -> void
{
    const std::lock_guard<std::mutex> lock{mMutex};
    MLOGI(LogFuncId::VID, LogId::StartupStateMachine_onFailEvent_current_state,
          mState->getName().c_str());

    mState->onFailEvent();
}

auto StartupStateMachine::vehicleInfoStateDataResponse(const bool requestResult) -> void
{
    const std::lock_guard<std::mutex> lock{mMutex};
    MLOGI(LogFuncId::VID,
          LogId::StartupStateMachine_vehicleInfoStateDataResponse_requestResult_current_state,
          static_cast<uint8_t>(requestResult), mState->getName().c_str());

    mState->vehicleInfoStateDataResponse(requestResult);
}

auto StartupStateMachine::onTimeout(const TimerId timerId) -> void
{
    const std::lock_guard<std::mutex> lock{mMutex};
    MLOGI(LogFuncId::VID, LogId::StartupStateMachine_onTimeout_current_state,
          static_cast<uint32_t>(timerId), mState->getName().c_str());

    mState->onTimeout(timerId);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
