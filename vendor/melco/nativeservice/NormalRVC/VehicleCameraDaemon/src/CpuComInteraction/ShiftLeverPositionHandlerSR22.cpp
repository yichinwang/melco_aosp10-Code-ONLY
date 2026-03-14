/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShiftLeverPositionHandlerSR22.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

bool ShiftLeverPositionHandlerSR22::process(const std::vector<uint8_t>& payload)
{
    bool result{true};

    EShiftLeverPositionSR22 shiftLeverPosition{EShiftLeverPositionSR22::SNA};

    if (SHIFT_LEVER_POSITION_DATA_SIZE != payload.size()) {
        MLOGW(LogFuncId::NRVC, LogId::ShiftLeverPositionHandlerSR22_process_Data_size_is_wrong,
              payload.size());

        result = false;
    }
    else {
        MLOGI(LogFuncId::NRVC, LogId::ShiftLeverPositionHandlerSR22_process,
              payload[GEAR_POSITION_DATA], payload[SHIFT_MODE_DATA]);

        EShiftLeverPositionSR22 readValue =
            static_cast<EShiftLeverPositionSR22>(payload[GEAR_POSITION_DATA]);
        switch (readValue) {
        case EShiftLeverPositionSR22::PARK:
        case EShiftLeverPositionSR22::REVERSE:
        case EShiftLeverPositionSR22::NEUTRAL:
        case EShiftLeverPositionSR22::DRIVE:
        case EShiftLeverPositionSR22::NOT_R:
        case EShiftLeverPositionSR22::SNA:
            shiftLeverPosition = readValue;
            notifyListeners<&IShiftLeverPositionListenerSR22::onShiftLeverPositionNotified>(
                shiftLeverPosition);
            break;
        default:
            MLOGW(LogFuncId::NRVC,
                  LogId::ShiftLeverPositionHandlerSR22_process_Invalid_gear_position,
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
