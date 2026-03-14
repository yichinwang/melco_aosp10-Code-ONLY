/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShiftLeverPositionHolder.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

ShiftLeverPositionHolder::ShiftLeverPositionHolder()
    : mShiftLeverPosition(EShiftLeverPosition::SNA)
{
}

EShiftLeverPosition ShiftLeverPositionHolder::getShiftLeverPosition() const
{
    return mShiftLeverPosition;
}

void ShiftLeverPositionHolder::onShiftLeverPositionNotified(EShiftLeverPosition shiftLeverPosition)
{
    mShiftLeverPosition = shiftLeverPosition;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
