/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RequestingInfoData.h"

#include "ILdtControl.h"
#include "IStartupStateMachine.h"
#include "IStartupStatesFactory.h"
#include "IVehicleInfoRequest.h"
#include "StartupStateId.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

RequestingInfoData::RequestingInfoData(IStartupStateMachine& stateMachine,
                                       const IStartupStatesFactory& factory,
                                       ILdtControl& ldtControl)
    : StartupBaseState{stateMachine}
    , mFactory{factory}
    , mLdtControl{ldtControl}
{
}

auto RequestingInfoData::enter() -> void
{
    using largedatatrans::RequestResult;

    auto requestResult = mLdtControl.cyclicDataReceiveRequest();
    if (requestResult == RequestResult::Failed || requestResult == RequestResult::Busy) {
        mStateMachine.setState(mFactory.makeStartupState(StartupStateId::WaitLdtRecovery));
    }
    else {
        mStateMachine.setState(mFactory.makeStartupState(StartupStateId::Started));
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
