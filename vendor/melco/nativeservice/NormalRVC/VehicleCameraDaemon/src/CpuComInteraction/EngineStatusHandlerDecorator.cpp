/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/EngineStatusHandlerDecorator.h"
#include "CpuComInteraction/CpuComInteractionConstants.h"
#include "EInteractionIgnition.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

EngineStatusHandlerDecorator::EngineStatusHandlerDecorator(
    ICpuComHandler& handler,
    IEngineStatusChangeListener& engineStatusChangeListener)
    : mHandler{handler}
    , mEngineStatusChangeListener{engineStatusChangeListener}
    , mIsEngineActive{false}
{
}

bool EngineStatusHandlerDecorator::process(const std::vector<uint8_t>& payload)
{
    bool result = mHandler.process(payload);

    if (result) {
        if (INTERACTION_IGNITION_STATUS >= payload.size()) {
            MLOGW(LogFuncId::NRVC, LogId::EngineStatusHandlerDecorator_process_Data_size_is_wrong,
                  payload.size());

            result = false;
        }
        else {
            MLOGI(LogFuncId::NRVC, LogId::EngineStatusHandlerDecorator_process,
                  payload[INTERACTION_IGNITION_STATUS]);

            auto isActive =
                static_cast<EInteractionIgnition>(payload[INTERACTION_IGNITION_STATUS]) ==
                EInteractionIgnition::ON_ENGINE_ON;

            if (isActive != mIsEngineActive) {
                mIsEngineActive = isActive;
                mEngineStatusChangeListener.onEngineStatusChanged(mIsEngineActive);
            }
        }
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::EngineStatusHandlerDecorator_process_Decorated_handle_process_failed);
    }

    return result;
}

const common::CpuCommand& EngineStatusHandlerDecorator::getCommand() const
{
    return mHandler.getCommand();
}

const common::CpuCommand& EngineStatusHandlerDecorator::getRequestCommand() const
{
    return mHandler.getRequestCommand();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
