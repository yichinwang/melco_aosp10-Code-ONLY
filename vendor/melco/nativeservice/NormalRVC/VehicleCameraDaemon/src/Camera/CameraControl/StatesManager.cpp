/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "StatesManager.h"
#include "Log/VehicleCameraDaemonLog.h"

#include <memory>
#include <utility>

using namespace com::mitsubishielectric::ahu::normalrvc;

StatesManager::StatesManager(const ECameraTarget targetCamera,
                             std::unique_ptr<ICameraStateProvider> stateProvider)
    : mTargetCamera{targetCamera}
    , mStateProvider{std::move(stateProvider)}
{
}

ICameraModeControllerPtr StatesManager::obtainState(CameraControllerState state)
{
    MLOGD(LogFuncId::NRVC, LogId::StatesManager_obtainState_entering, static_cast<uint8_t>(state));

    ICameraModeControllerPtr targetState;

    auto it = mStates.find(state);

    if (mStates.end() != it) {
        targetState = it->second;
    }
    else if (mStateProvider) {
        targetState = mStateProvider->provideState(state);
        if (targetState) {
            mStates[state] = targetState;
        }
        else {
            MLOGD(LogFuncId::NRVC, LogId::StatesManager_obtainState_failed_to_obtain_state,
                  static_cast<int8_t>(mTargetCamera));
        }
    }
    else {
        MLOGD(LogFuncId::NRVC, LogId::StatesManager_obtainState_no_provider,
              static_cast<int8_t>(mTargetCamera));
    }

    return targetState;
}  // LCOV_EXCL_LINE
