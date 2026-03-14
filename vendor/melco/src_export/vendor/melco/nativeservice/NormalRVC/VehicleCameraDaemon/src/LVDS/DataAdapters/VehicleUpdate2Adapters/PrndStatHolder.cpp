/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "PrndStatHolder.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

PrndStatHolder::PrndStatHolder()
    : mPrndStat(EPrndStat::PARK)
{
}

EPrndStat PrndStatHolder::getPrndStat() const { return mPrndStat; }

void PrndStatHolder::onShiftLeverPositionNotified(EShiftLeverPosition shiftLeverPosition)
{
    EPrndStat res{EPrndStat::NOT_REVERSE};

    if (shiftLeverPosition == EShiftLeverPosition::PARK) {
        res = EPrndStat::PARK;
    }
    else if (shiftLeverPosition == EShiftLeverPosition::NEUTRAL) {
        res = EPrndStat::NEUTRAL;
    }
    else if (shiftLeverPosition == EShiftLeverPosition::REVERSE) {
        res = EPrndStat::REVERSE;
    }
    else if (shiftLeverPosition == EShiftLeverPosition::DRIVE) {
        res = EPrndStat::DRIVE;
    }

    mPrndStat = res;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
