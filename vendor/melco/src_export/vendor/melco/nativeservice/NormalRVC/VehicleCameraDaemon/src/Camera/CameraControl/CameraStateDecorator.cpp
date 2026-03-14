#include "CameraStateDecorator.h"
#include "Camera/CameraControl/CameraState/CameraState.h"
#include "Log/VehicleCameraDaemonLog.h"

#include <utility>

using namespace com::mitsubishielectric::ahu::normalrvc;

CameraStateDecorator::CameraStateDecorator(std::unique_ptr<ICameraStateProvider> stateProvider)
    : mStateProvider{std::move(stateProvider)}
{
}

ICameraStateBasePtr CameraStateDecorator::provideState(CameraControllerState state)
{
    MLOGD(LogFuncId::NRVC, LogId::CameraStateDecorator_provideState_start,
          static_cast<uint8_t>(state));

    ICameraStateBasePtr requestedState;

    if (mStateProvider) {
        requestedState = mStateProvider->provideState(state);
        if (requestedState) {
            updateTransfers(requestedState, state);
        }
        else {
            requestedState = createState(state);
        }
    }
    else {
        MLOGD(LogFuncId::NRVC, LogId::CameraStateDecorator_provideState_no_state_provider);
    }

    return requestedState;
}
