/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "DTCGeneralEnableHandler.h"
#include "CpuComInteraction/CpuComInteractionConstants.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

const uint8_t GENERAL_ENABLE_CONDITION_ON = 0u;
const uint8_t GENERAL_ENABLE_CONDITION_OFF = 1u;

const uint8_t GENERAL_ENABLE_NOTIFICATION_PAYLOAD_DATA = 0u;

DTCGeneralEnableHandler::DTCGeneralEnableHandler()
    : CpuComHandlerBase(NA_REQUEST,
                        DTC_GENERAL_ENABLE_NOTIFICATION,
                        GENERAL_ENABLE_NOTIFICATION_PAYLOAD_DATA_MIN_SIZE)
{
}

void DTCGeneralEnableHandler::processPayload(const std::vector<uint8_t>& payload)
{
    uint8_t generalEnableCondition{payload[GENERAL_ENABLE_NOTIFICATION_PAYLOAD_DATA]};

    MLOGI(LogFuncId::NRVC, LogId::DTCGeneralEnableHandler_processNotification,
          generalEnableCondition);
    switch (generalEnableCondition) {
    case GENERAL_ENABLE_CONDITION_ON:
        notifyListeners<&IDTCGeneralEnableStatusListener::onDTCGeneralEnableStatusUpdate>(true);
        break;
    case GENERAL_ENABLE_CONDITION_OFF:
        notifyListeners<&IDTCGeneralEnableStatusListener::onDTCGeneralEnableStatusUpdate>(false);
        break;
    default:
        break;
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
