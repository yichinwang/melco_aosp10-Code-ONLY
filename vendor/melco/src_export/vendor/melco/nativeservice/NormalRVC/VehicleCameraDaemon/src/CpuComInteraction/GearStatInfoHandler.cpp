/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GearStatInfoHandler.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

void GearStatInfoHandler::onShiftLeverPositionNotified(EShiftLeverPosition shiftLeverPosition)
{
    EShiftLeverPosition result{EShiftLeverPosition::SNA};

    switch (shiftLeverPosition) {
    case EShiftLeverPosition::NO_SELECTION_ACTIVE_OR_AVAILABLE:
    case EShiftLeverPosition::PARK:
    case EShiftLeverPosition::REVERSE:
    case EShiftLeverPosition::NEUTRAL:
    case EShiftLeverPosition::SNA:
        result = shiftLeverPosition;
        break;
    case EShiftLeverPosition::DRIVE:
    case EShiftLeverPosition::LOW:
    case EShiftLeverPosition::TIP_AUTOSTICK:
    case EShiftLeverPosition::PLUS:
    case EShiftLeverPosition::MINUS:
    case EShiftLeverPosition::SPORT:
        result = EShiftLeverPosition::DRIVE;
        break;
    }

    MLOGI(LogFuncId::NRVC, LogId::GearStatInfoHandler_onShiftLeverPositionNotified_gear_position,
          static_cast<uint8_t>(result));

    notifyListeners<&IShiftLeverPositionListener::onShiftLeverPositionNotified>(result);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
