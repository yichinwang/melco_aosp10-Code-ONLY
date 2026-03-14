/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EngineCheckerDecorator.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

EngineCheckerDecorator::EngineCheckerDecorator(IChecker<unsigned>& checker)
    : mChecker{checker}
    , mIsEngineOn{false}
{
}

bool EngineCheckerDecorator::check(unsigned value) const
{
    return mChecker.check(value) && mIsEngineOn;
}

void EngineCheckerDecorator::onEngineStatusChanged(bool isActive) { mIsEngineOn = isActive; }

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
