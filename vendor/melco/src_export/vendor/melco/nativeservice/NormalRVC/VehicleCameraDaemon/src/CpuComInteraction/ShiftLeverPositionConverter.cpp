/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShiftLeverPositionConverter.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

void ShiftLeverPositionConverter::onShiftLeverPositionNotified(
    EShiftLeverPositionSR22 shiftLeverPositionSR22)
{
    EShiftLeverPosition shiftLeverPosition{EShiftLeverPosition::SNA};

    bool result{true};

    switch (shiftLeverPositionSR22) {
    case EShiftLeverPositionSR22::PARK:
        shiftLeverPosition = EShiftLeverPosition::PARK;
        break;
    case EShiftLeverPositionSR22::REVERSE:
        shiftLeverPosition = EShiftLeverPosition::REVERSE;
        break;
    case EShiftLeverPositionSR22::NEUTRAL:
        shiftLeverPosition = EShiftLeverPosition::NEUTRAL;
        break;
    case EShiftLeverPositionSR22::NOT_R:
    case EShiftLeverPositionSR22::DRIVE:
        shiftLeverPosition = EShiftLeverPosition::DRIVE;
        break;
    case EShiftLeverPositionSR22::SNA:
        shiftLeverPosition = EShiftLeverPosition::SNA;
        break;
    default:
        result = false;
        MLOGW(
            LogFuncId::NRVC,
            LogId::
                ShiftLeverPositionConverter_onShiftLeverPositionNotified_shift_position_is_unknown,
            static_cast<uint8_t>(shiftLeverPosition));
        break;
    }

    if (result) {
        MLOGI(LogFuncId::NRVC,
              LogId::ShiftLeverPositionConverter_onShiftLeverPositionNotified_converted_to,
              static_cast<uint8_t>(shiftLeverPosition));

        notifyListeners<&IShiftLeverPositionListener::onShiftLeverPositionNotified>(
            shiftLeverPosition);
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
