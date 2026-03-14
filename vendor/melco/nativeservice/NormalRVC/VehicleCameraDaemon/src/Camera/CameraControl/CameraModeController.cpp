#include "CameraModeController.h"
#include "Log/VehicleCameraDaemonLog.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

CameraModeController::CameraModeController(const ECameraTarget targetCamera)
    : mTargetCamera{targetCamera}
    , mStateManager{nullptr}
{
}

void CameraModeController::setStatesManager(const std::shared_ptr<IStatesManager>& stateManager)
{
    if (stateManager) {
        mStateManager = stateManager;
        setState(CameraControllerState::INITIAL);
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CameraModeController_setStatesManager_manager_not_set,
              static_cast<int8_t>(mTargetCamera));
    }
}

bool CameraModeController::enable(CameraMode mode)
{
    std::lock_guard<std::mutex> lock(mMutex);
    bool result{false};
    if (mState) {
        result = mState->enable(mode);
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CameraModeController_enable_state_not_set,
              static_cast<int8_t>(mTargetCamera));
    }

    return result;
}

bool CameraModeController::disable(CameraMode mode)
{
    std::lock_guard<std::mutex> lock(mMutex);
    bool result{false};
    if (mState) {
        result = mState->disable(mode);
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CameraModeController_disable_state_not_set,
              static_cast<int8_t>(mTargetCamera));
    }

    return result;
}

bool CameraModeController::setState(CameraControllerState newState)
{
    bool result{false};

    if (mStateManager) {
        auto state = mStateManager->obtainState(newState);
        if (state) {
            mState = state;
            result = true;
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::CameraModeController_setState_cant_transfer_to_state,
                  static_cast<int8_t>(mTargetCamera));
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CameraModeController_setState_states_manager_not_set,
              static_cast<int8_t>(mTargetCamera));
    }

    return result;
}
