/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include <algorithm>

#include "DcsdLog.h"
#include "debug_logger.h"
#include "touches_watch_dog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

namespace {
constexpr auto minDelay_ = high_resolution_clock::time_point::min();
}

using namespace log;

TouchesWatchDog::TouchesWatchDog(IPeriodicTaskExecutor& periodicTaskExecutor,
                                 IWaitWrapper& waitWrapper,
                                 const DcsdVersion& version,
                                 int delay_sec)
    : periodicTaskExecutor_{periodicTaskExecutor}
    , waitWrapper_{waitWrapper}
    , touchStateDown_(false)
    , maxPoints_(version.getTouchPoints())
    , maxCriticalDellaySeconds_(seconds(delay_sec))
    , exitWatchDog_(false)
    , watchDogDone_(false)
    , watchDogBarked_(false)
    , bgnPeriod_(minDelay_)
{
    periodicTaskExecutor_.submit(std::bind(&TouchesWatchDog::watchDogProcessor, this),
                                 std::bind(&TouchesWatchDog::shouldFinishWatchDog, this));
}

TouchesWatchDog::~TouchesWatchDog()
{
    watchDogDone_ = false;
    exitWatchDog_ = true;
    {
        std::unique_lock<std::mutex> lock(confirmWatchDogDeathMutex_);
        try {
            waitWrapper_.wait(confirmWatchDogDeath_, lock, [this]() { return watchDogDone_; });
        }
        catch (const std::length_error& ex) {
        }
    }
}

void TouchesWatchDog::processTouch(const MultiTouchData& mtd)
{
    bool down = false;
    for (size_t i{}; i < maxPoints_; i++) {
        if (mtd.tp[i]) {
            down = true;
            break;
        }
    }

    touchStateDown_ = down;

    if (bgnPeriod_ == minDelay_ && touchStateDown_) {
        bgnPeriod_ = high_resolution_clock::now();
    }
    else if (!touchStateDown_) {
        bgnPeriod_ = minDelay_;
        endPeriod_ = minDelay_;
        notifyScreenReleased();
    }
}

void TouchesWatchDog::registerWatchDogListener(std::weak_ptr<IWatchDogListener> listener)
{
    std::lock_guard<std::mutex> lock(registerListenerMutex_);
    listeners_.push_back(listener);
}

void TouchesWatchDog::watchDogProcessor()
{
    std::unique_lock<std::mutex> lock(checkWatchDogMutex_);
    waitWrapper_.sleepForMs(333);
    if (bgnPeriod_ != minDelay_) {
        endPeriod_ = high_resolution_clock::now();
        duration<double> delta = endPeriod_ - bgnPeriod_;
        if (delta >= maxCriticalDellaySeconds_) {
            bgnPeriod_ = minDelay_;
            notifyCriticalDelayReached();
        }
    }
}

bool TouchesWatchDog::shouldFinishWatchDog()
{
    auto notifyThread = [this]() {
        watchDogDone_ = true;
        return true;
    };
    return exitWatchDog_ && notifyThread();
}

void TouchesWatchDog::notifyCriticalDelayReached()
{
    if (!watchDogBarked_) {
        std::lock_guard<std::mutex> lock(registerListenerMutex_);
        std::vector<std::weak_ptr<IWatchDogListener>> clarified;
        std::copy_if(listeners_.begin(), listeners_.end(), std::back_inserter(clarified),
                     [](std::weak_ptr<IWatchDogListener> i) {
                         bool result = false;
                         auto listener = i.lock();
                         if (listener) {
                             listener->onWatchDogBark();
                             result = true;
                         }
                         if (result) {
                             MLOGI(id, TouchesWatchDogScreenLockRequested);
                             LOGI("TouchesWatchDogScreenLockRequested");
                         }
                         return result;
                     });
        listeners_ = clarified;
        watchDogBarked_ = true;
    }
}

void TouchesWatchDog::notifyScreenReleased()
{
    if (watchDogBarked_) {
        std::lock_guard<std::mutex> lock(registerListenerMutex_);
        std::vector<std::weak_ptr<IWatchDogListener>> clarified;
        std::copy_if(listeners_.begin(), listeners_.end(), std::back_inserter(clarified),
                     [](std::weak_ptr<IWatchDogListener> i) {
                         bool result = false;
                         auto listener = i.lock();
                         if (listener) {
                             listener->onTouchRelease();
                             result = true;
                         }
                         if (result) {
                             MLOGW(id, TouchesWatchDogScreenReleaseNotified);
                             LOGI("TouchesWatchDogScreenReleaseNotified");
                         }
                         return result;
                     });
        listeners_ = clarified;
        watchDogBarked_ = false;
    }
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
