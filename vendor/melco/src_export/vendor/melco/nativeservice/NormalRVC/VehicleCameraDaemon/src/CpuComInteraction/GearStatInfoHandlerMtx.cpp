/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GearStatInfoHandlerMtx.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

void GearStatInfoHandlerMtx::onReverseGearStatusNotified(EReverseGearStatus reverseGearStatus)
{
    MLOGI(LogFuncId::NRVC, LogId::GearStatInfoHandlerMTX_onReverseGearStatusNotified_Update,
          static_cast<uint8_t>(reverseGearStatus));

    mReverseGearStatus = reverseGearStatus;

    judgeShiftPosition();
}

void GearStatInfoHandlerMtx::onNeutralStatusNotified(ENeutralStatus neutralStatus)
{
    MLOGI(LogFuncId::NRVC, LogId::GearStatInfoHandlerMTX_onNeutralGearPosition_Update,
          static_cast<uint8_t>(neutralStatus));

    mNeutralStatus = neutralStatus;

    judgeShiftPosition();
}

void GearStatInfoHandlerMtx::judgeShiftPosition()
{
    if (mReverseGearStatus != EReverseGearStatus::NOT_USED &&
        mNeutralStatus != ENeutralStatus::NOT_USED) {
        EShiftLeverPosition shiftLeverPosition{
            EShiftLeverPosition::NO_SELECTION_ACTIVE_OR_AVAILABLE};

        switch (mReverseGearStatus) {
        case EReverseGearStatus::NOT_INSERTED:
            switch (mNeutralStatus) {
            case ENeutralStatus::NOT_NEUTRAL:
                shiftLeverPosition = EShiftLeverPosition::DRIVE;
                break;
            case ENeutralStatus::NEUTRAL:
                shiftLeverPosition = EShiftLeverPosition::NEUTRAL;
                break;
            default:
                shiftLeverPosition = EShiftLeverPosition::SNA;
            }
            break;
        case EReverseGearStatus::INSERTED:
            shiftLeverPosition = EShiftLeverPosition::REVERSE;
            break;
        default:
            if (mNeutralStatus == ENeutralStatus::NEUTRAL) {
                shiftLeverPosition = EShiftLeverPosition::NEUTRAL;
            }
            else {
                shiftLeverPosition = EShiftLeverPosition::SNA;
            }
        }

        MLOGI(LogFuncId::NRVC, LogId::GearStatInfoHandlerMTX_onShiftLeverPositionNotified,
              static_cast<uint8_t>(shiftLeverPosition));

        notifyListeners<&IShiftLeverPositionListener::onShiftLeverPositionNotified>(
            shiftLeverPosition);
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
