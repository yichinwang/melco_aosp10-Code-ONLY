/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HighSpeedFFC4LOTimer.h"
#include "Log/VehicleCameraDaemonLog.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

HighSpeedFFC4LOTimer::HighSpeedFFC4LOTimer(
    std::weak_ptr<IDispatcher> dispatcher,
    std::shared_ptr<IChecker<SpeedData>> speedChecker,
    std::chrono::microseconds timeout,
    std::weak_ptr<IHighSpeedTimerEventNotifier> highSpeedTimerEventNotifier)
    : HighSpeedTimer(dispatcher, speedChecker, timeout, highSpeedTimerEventNotifier)
    , mIsFFC4LOMode{EFFC4LO::NonFFCnon4LO}
{
}

HighSpeedFFC4LOTimer::~HighSpeedFFC4LOTimer() {}

void HighSpeedFFC4LOTimer::onFFCViewAWD4LOStatusChanged(EFFC4LO isFFC4LOMode)
{
    std::lock_guard<std::mutex> lock(mMutex);
    mIsFFC4LOMode = isFFC4LOMode;
    if (mIsFFC4LOMode == EFFC4LO::FFC4LO) {
        rejectTimer();
    }
    process();
}

void HighSpeedFFC4LOTimer::process()
{
    if (mIsFFC4LOMode != EFFC4LO::FFC4LO) {
        HighSpeedTimer::process();
    }
}
