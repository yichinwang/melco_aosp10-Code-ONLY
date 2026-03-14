/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "StartupStatesFactory.h"

#include "ConfigCheck.h"
#include "InfoDataRequestDenied.h"
#include "InitialState.h"
#include "InitiatingInfoDataReceive.h"
#include "InvalidConfig.h"
#include "PrepareToRestoreLdtCommunication.h"
#include "RequestingInfoData.h"
#include "Started.h"
#include "StartupStateId.h"
#include "Stopped.h"
#include "Stopping.h"
#include "SubscribingToCpuCom.h"
#include "WaitLdtRecovery.h"

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

StartupStatesFactory::StartupStatesFactory(IStartupStateMachine& stateMachine,
                                           ITimerCtrl& startupTimerCtrl,
                                           IConfigValidityChecker& configValidityChecker,
                                           ICounter& ldtRecoveryCounter,
                                           ICounter& vehicleInfoRecoveryCounter,
                                           IVehicleInfoStateSubscription& infoStateSubscription,
                                           IVehicleInfoResponseListener& infoStateListener,
                                           IVehicleInfoRequest& vehicleInfoRequest,
                                           ILdtControl& ldtControl,
                                           IVpdClient& vpdClient,
                                           ISelfRebootRequester& selfRebootRequester)
    : mStateMachine{stateMachine}
    , mStartupTimerCtrl{startupTimerCtrl}
    , mConfigValidityChecker{configValidityChecker}
    , mLdtRecoveryCounter{ldtRecoveryCounter}
    , mVehicleInfoRecoveryCounter{vehicleInfoRecoveryCounter}
    , mInfoStateSubscription{infoStateSubscription}
    , mInfoStateListener{infoStateListener}
    , mVehicleInfoRequest{vehicleInfoRequest}
    , mLdtControl{ldtControl}
    , mVpdClient{vpdClient}
    , mSelfRebootRequester{selfRebootRequester}
{
}

auto StartupStatesFactory::makeStartupState(const StartupStateId stateId) const
    -> std::unique_ptr<IStartupState>
{
    std::unique_ptr<IStartupState> state = nullptr;

    switch (stateId) {
    case StartupStateId::InitialState:
        state = std::make_unique<InitialState>(mStateMachine, *this);
        break;
    case StartupStateId::SubscribingToCpuCom:
        state = std::make_unique<SubscribingToCpuCom>(mStateMachine, *this, mInfoStateSubscription,
                                                      mInfoStateListener);
        break;
    case StartupStateId::ConfigCheck:
        state = std::make_unique<ConfigCheck>(mStateMachine, *this, mConfigValidityChecker);
        break;
    case StartupStateId::InvalidConfig:
        state = std::make_unique<InvalidConfig>(mStateMachine, mVpdClient);
        break;
    case StartupStateId::InitiatingInfoDataReceive:
        state = std::make_unique<InitiatingInfoDataReceive>(
            mStateMachine, *this, mStartupTimerCtrl, mVehicleInfoRequest,
            mVehicleInfoRecoveryCounter, mSelfRebootRequester);
        break;
    case StartupStateId::RequestingInfoData:
        state = std::make_unique<RequestingInfoData>(mStateMachine, *this, mLdtControl);
        break;
    case StartupStateId::InfoDataRequestDenied:
        state = std::make_unique<InfoDataRequestDenied>(mStateMachine, *this, mStartupTimerCtrl,
                                                        mVehicleInfoRecoveryCounter,
                                                        mSelfRebootRequester);
        break;
    case StartupStateId::Started:
        state =
            std::make_unique<Started>(mStateMachine, *this, mStartupTimerCtrl, mLdtRecoveryCounter);
        break;
    case StartupStateId::Stopping:
        state = std::make_unique<Stopping>(mStateMachine, *this, mLdtControl);
        break;
    case StartupStateId::Stopped:
        state = std::make_unique<Stopped>(mStateMachine, *this, mVpdClient);
        break;
    case StartupStateId::WaitLdtRecovery:
        state = std::make_unique<WaitLdtRecovery>(mStateMachine, *this, mStartupTimerCtrl,
                                                  mLdtRecoveryCounter, mSelfRebootRequester);
        break;
    case StartupStateId::PrepareToRestoreLdtCommunication:
        state = std::make_unique<PrepareToRestoreLdtCommunication>(mStateMachine, *this,
                                                                   mStartupTimerCtrl, mLdtControl);
        break;
    }

    return state;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
