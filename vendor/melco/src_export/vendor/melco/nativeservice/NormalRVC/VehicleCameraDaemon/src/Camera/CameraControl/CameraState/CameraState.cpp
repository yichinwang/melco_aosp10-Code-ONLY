/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "Camera/CameraControl/CameraState/CameraState.h"
#include "Log/VehicleCameraDaemonLog.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

CameraState::CameraState(const ECameraTarget targetCamera,
                         const CameraControllerState state,
                         IStateSelector& stateSelector,
                         const std::map<CameraMode, Transfer>& enableTransfers,
                         const std::map<CameraMode, Transfer>& disableTransfers)
    : mTargetCamera{targetCamera}
    , mState{state}
    , mStateSelector{stateSelector}
    , mEnableTransfers{enableTransfers}
    , mDisableTransfers{disableTransfers}
{
}

bool CameraState::enable(CameraMode mode)
{
    MLOGD(LogFuncId::NRVC, LogId::CameraState_enable_in_mode_current_state,
          static_cast<uint8_t>(mode), static_cast<uint8_t>(mState),
          static_cast<int8_t>(mTargetCamera));

    bool result = transfer(mode, mEnableTransfers);
    if (!result) {
        MLOGW(LogFuncId::NRVC, LogId::CameraState_enable_failed_to_transfer_current_state,
              static_cast<uint8_t>(mState), static_cast<int8_t>(mTargetCamera));
    }

    return result;
}

bool CameraState::disable(CameraMode mode)
{
    MLOGD(LogFuncId::NRVC, LogId::CameraState_disable_in_mode_current_state,
          static_cast<uint8_t>(mode), static_cast<uint8_t>(mState),
          static_cast<int8_t>(mTargetCamera));

    bool result = transfer(mode, mDisableTransfers);

    if (!result) {
        MLOGW(LogFuncId::NRVC, LogId::CameraState_disable_failed_to_transfer_current_state,
              static_cast<uint8_t>(mState), static_cast<int8_t>(mTargetCamera));
    }

    return result;
}

bool CameraState::transfer(CameraMode mode, const std::map<CameraMode, Transfer>& transfers)
{
    bool result{false};

    do {
        auto it = transfers.find(mode);
        if (it == transfers.end()) {
            MLOGW(LogFuncId::NRVC, LogId::CameraState_transfer_no_transfer_mode_current_state,
                  static_cast<uint8_t>(mode), static_cast<uint8_t>(mState),
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        auto onTransferFunc = it->second.first;
        auto targetState = it->second.second;

        MLOGD(LogFuncId::NRVC, LogId::CameraState_transfer_mode_current_state_target_state,
              static_cast<uint8_t>(mode), static_cast<uint8_t>(mState),
              static_cast<uint8_t>(targetState), static_cast<int8_t>(mTargetCamera));

        if (onTransferFunc) {
            onTransferFunc();
        }

        if (mState == targetState) {
            result = true;
            break;
        }

        if (!mStateSelector.setState(targetState)) {
            MLOGW(LogFuncId::NRVC, LogId::CameraState_transfer_failed_mode_state,
                  static_cast<uint8_t>(mode), static_cast<uint8_t>(mState),
                  static_cast<int8_t>(mTargetCamera));
            break;
        }

        result = true;

    } while (false);

    return result;
}
void CameraState::addTransfers(const std::map<CameraMode, Transfer>& enableTransfers,
                               const std::map<CameraMode, Transfer>& disableTransfers)
{
    for (auto& curPair : enableTransfers) {
        auto result = mEnableTransfers.insert(curPair);
        if (!result.second) {
            MLOGW(LogFuncId::NRVC, LogId::CameraState_addTransfers_state_mode_has_enable_transition,
                  static_cast<uint8_t>(mState), static_cast<uint8_t>(result.first->first),
                  static_cast<int8_t>(mTargetCamera));
        }
    }

    for (auto& curPair : disableTransfers) {
        auto result = mDisableTransfers.insert(curPair);
        if (!result.second) {
            MLOGW(LogFuncId::NRVC,
                  LogId::CameraState_addTransfers_state_mode_has_disable_transition,
                  static_cast<uint8_t>(mState), static_cast<uint8_t>(result.first->first),
                  static_cast<int8_t>(mTargetCamera));
        }
    }
}
