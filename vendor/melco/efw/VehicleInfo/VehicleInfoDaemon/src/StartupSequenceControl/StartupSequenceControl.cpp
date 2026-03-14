/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "StartupSequenceControl.h"

#include "ILdtSubscription.h"
#include "ISelfRebootRequester.h"
#include "IVehicleInfoStateSubscription.h"
#include "StartupStateId.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

const TimerIdDurationMap timerIdDurationMap{
    {TimerId::WaitBeforeRepeatInfoStateDataRequest, std::chrono::milliseconds{100}},
    {TimerId::WaitForLdtRecovery, std::chrono::milliseconds{500}},
    {TimerId::WaitBeforeRestoreLdtCommunication, std::chrono::milliseconds{100}},
    {TimerId::WaitForCyclicDataRecv, std::chrono::seconds{20}},
    {TimerId::WaitBeforeResendReceiveStartRequest, std::chrono::milliseconds{1000}}};

StartupSequenceControl::StartupSequenceControl(IVehicleInfoStateSubscription& infoStateSubscription,
                                               IConfigValidityChecker& configValidityChecker,
                                               ILdtSubscription& ldtSubscription,
                                               IVehicleInfoRequest& vehicleInfoRequest,
                                               ILdtControl& ldtControl,
                                               IVpdClient& vpdClient,
                                               ISelfRebootRequester& selfRebootRequester)
    : mStartupTimerCtrl{mStartupStateMachine, timerIdDurationMap}
    , mFactory{mStartupStateMachine,
               mStartupTimerCtrl,
               configValidityChecker,
               mLdtRecoveryCounter,
               mVehicleInfoRecoveryCounter,
               infoStateSubscription,
               mStartupStateMachine,
               vehicleInfoRequest,
               ldtControl,
               vpdClient,
               selfRebootRequester}
    , mInfoStateSubscription{infoStateSubscription}
    , mLdtSubscription{ldtSubscription}
{
    mStartupStateMachine.setState(mFactory.makeStartupState(StartupStateId::InitialState));
    mLdtSubscription.subscribe(mStartupStateMachine);
}

StartupSequenceControl::~StartupSequenceControl()
{
    mLdtSubscription.unsubscribe(mStartupStateMachine);
    mInfoStateSubscription.unsubscribe(mStartupStateMachine);
}

auto StartupSequenceControl::getVehiclePowerStateListener() -> IVehiclePowerStateListener&
{
    return mStartupStateMachine;
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
