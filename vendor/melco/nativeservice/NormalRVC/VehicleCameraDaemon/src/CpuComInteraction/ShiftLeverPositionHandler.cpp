/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShiftLeverPositionHandler.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

bool ShiftLeverPositionHandler::process(const std::vector<uint8_t>& payload)
{
    bool result{true};

    EShiftLeverPosition shiftLeverPosition{EShiftLeverPosition::SNA};

    if (SHIFT_LEVER_POSITION_DATA_SIZE != payload.size()) {
        MLOGW(LogFuncId::NRVC, LogId::ShiftLeverPositionHandler_process_Data_size_is_wrong,
              payload.size());

        result = false;
    }
    else {
        MLOGI(LogFuncId::NRVC, LogId::ShiftLeverPositionHandler_process,
              payload[GEAR_POSITION_DATA], payload[SHIFT_MODE_DATA]);

        EShiftLeverPosition readValue =
            static_cast<EShiftLeverPosition>(payload[GEAR_POSITION_DATA]);
        switch (readValue) {
        case EShiftLeverPosition::NO_SELECTION_ACTIVE_OR_AVAILABLE:
        case EShiftLeverPosition::PARK:
        case EShiftLeverPosition::REVERSE:
        case EShiftLeverPosition::NEUTRAL:
        case EShiftLeverPosition::DRIVE:
        case EShiftLeverPosition::LOW:
        case EShiftLeverPosition::TIP_AUTOSTICK:
        case EShiftLeverPosition::PLUS:
        case EShiftLeverPosition::MINUS:
        case EShiftLeverPosition::SPORT:
        case EShiftLeverPosition::SNA:
            shiftLeverPosition = readValue;
            notifyListeners<&IShiftLeverPositionListener::onShiftLeverPositionNotified>(
                shiftLeverPosition);
            break;
        default:
            MLOGW(LogFuncId::NRVC, LogId::ShiftLeverPositionHandler_process_Invalid_gear_position,
                  static_cast<uint8_t>(readValue));

            result = false;
            break;
        }
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
