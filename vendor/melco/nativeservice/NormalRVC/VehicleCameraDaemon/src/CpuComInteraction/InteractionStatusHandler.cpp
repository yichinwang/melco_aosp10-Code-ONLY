/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InteractionStatusHandler.h"
#include "CpuComInteraction/CpuComInteractionConstants.h"
#include "EInteractionIgnition.h"
#include "Log/VehicleCameraDaemonLog.h"

using std::vector;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

bool uint8ToEnum(uint8_t untypedValue, EInteractionIgnition& enumValue)
{
    bool result{true};
    switch (static_cast<EInteractionIgnition>(untypedValue)) {
    case EInteractionIgnition::INITIALIZATION:
    case EInteractionIgnition::OFF:
    case EInteractionIgnition::ON:
    case EInteractionIgnition::PRE_START:
    case EInteractionIgnition::START:
    case EInteractionIgnition::CRANKING:
    case EInteractionIgnition::ON_ENGINE_ON:
    case EInteractionIgnition::PRE_OFF:
    case EInteractionIgnition::SNA:
        enumValue = static_cast<EInteractionIgnition>(untypedValue);
        break;

    default:
        result = false;
    }
    return result;
}

const common::CpuCommand& InteractionStatusHandler::getCommand() const
{
    return INTERACTION_STATUS_NOTIFICATION;
}

const common::CpuCommand& InteractionStatusHandler::getRequestCommand() const
{
    return INTERACTION_STATUS_REQUEST;
}

bool InteractionStatusHandler::process(const vector<uint8_t>& payload)
{
    bool result{false};

    if (payload.size() > INTERACTION_IGNITION_STATUS) {
        EInteractionIgnition currIgn;
        bool conversionSuccessful = uint8ToEnum(payload[INTERACTION_IGNITION_STATUS], currIgn);
        if (conversionSuccessful) {
            MLOGI(LogFuncId::NRVC, LogId::InteractionStatusHandler_process, toString(currIgn));
            notifyListeners<&IIgnitionListener<EInteractionIgnition>::onIgnitionChanged>(currIgn);
            result = true;
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::InteractionStatusHandler_process_Wrong_payload,
                  payload[INTERACTION_IGNITION_STATUS]);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::InteractionStatusHandler_process_Data_size_is_wrong,
              static_cast<uint32_t>(payload.size()));
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
