/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "knob_thinout.h"
#include "dcsd_helpers.h"
#include <algorithm>
#include <cstdint>

using namespace com::mitsubishielectric::ahu::dcsd_daemon;
namespace {
/**
 * Accumulation period in ms
 */
constexpr duration<double> ACCUMULATION_PERIOD_MS = std::chrono::milliseconds(150);
}  // namespace

DcsdKnobThinout::DcsdKnobThinout()
    : bgnPeriod_(high_resolution_clock::time_point::min())
    , lastDirection_(kundefined)
    , vectorCheckNeeded_(false)
    , killCheckerThread_(false)
    , checkerThreadKilled_(false)
    , threadCheckUnsendedKnobs_(std::thread(&DcsdKnobThinout::checkUnsendedKnobs, this))
{
    threadCheckUnsendedKnobs_.detach();
};

DcsdKnobThinout::~DcsdKnobThinout()
{
    checkerThreadKilled_ = false;
    killCheckerThread_ = true;
    checkVector_.notify_one();
    {
        std::unique_lock<std::mutex> lock(waitThreadDeath_);
        checkerThreadDone_.wait(lock, [this]() -> bool { return checkerThreadKilled_; });
    }
}

void DcsdKnobThinout::registerListener(std::weak_ptr<IDcsdKnobListener> listener)
{
    std::lock_guard<std::mutex> lock(mutexForListeners_);
    listeners_.push_back(listener);
}

void DcsdKnobThinout::notifyListeners(uint8_t value, DcsdKnobDirection direction)
{
    std::lock_guard<std::mutex> lock(mutexForListeners_);
    std::vector<std::weak_ptr<IDcsdKnobListener>> clarified;
    std::copy_if(listeners_.begin(), listeners_.end(), std::back_inserter(clarified),
                 [&value, &direction](std::weak_ptr<IDcsdKnobListener> i) {
                     bool ret = false;
                     auto listener = i.lock();
                     if (listener) {
                         listener->notifyKnobStateChanged(value, direction);
                         ret = true;
                     }
                     return ret;
                 });
    listeners_ = clarified;
}

void DcsdKnobThinout::notifyListeners(DcsdKnobChange knob)
{
    if (knob.direction_ != kundefined) {
        notifyListeners(knob.value_, knob.direction_);
    }
}

DcsdKnobChange DcsdKnobThinout::accumulateAndClear(std::queue<DcsdKnobChange>& knobValues,
                                                   bool useLock)
{
    uint8_t acc = 0;
    if (knobValues.empty()) {
        return DcsdKnobChange(acc, kundefined);
    }

    std::queue<DcsdKnobChange>::size_type sz = 0;
    if (useLock) {
        std::unique_lock<std::mutex> lk(lockKnobs_);
        sz = knobValues.size();
    }
    else {
        sz = knobValues.size();
    }

    DcsdKnobDirection dir = knobValues.front().direction_;
    for (; sz > 0; --sz) {
        if (CC_LIKELY(UINT8_MAX - acc < knobValues.front().value_)) {
            acc += knobValues.front().value_;
            knobValues.pop();
        }
        else {
            break;
        }
    }

    return DcsdKnobChange(acc, dir);
}

void DcsdKnobThinout::queueKnobData(uint8_t value, DcsdKnobDirection direction)
{
    vectorCheckNeeded_ = false;
    bool resetBeginTimeMark = false;

    if (bgnPeriod_ == high_resolution_clock::time_point::min()) {
        bgnPeriod_ = high_resolution_clock::now();
    }
    auto curnt = high_resolution_clock::now();
    duration<double> elapsed = duration_cast<duration<double>>(curnt - bgnPeriod_);

    switch (direction) {
    case knoChange: {
        if (!vecKnobChangesQue_.empty()) {
            //                std::unique_lock<std::mutex> lk(lockKnobs_);
            notifyListeners(accumulateAndClear(vecKnobChangesQue_));
        }
        if (direction != lastDirection_) {
            notifyListeners(DcsdKnobChange(value, direction));
        }
        resetBeginTimeMark = true;

    } break;
    case kdecPos:
    case kincPos: {
        if (direction != lastDirection_) {
            if (lastDirection_ != knoChange) {
                notifyListeners(accumulateAndClear(vecKnobChangesQue_));
            }
            resetBeginTimeMark = true;
        }
        vecKnobChangesQue_.push(DcsdKnobChange(value, direction));
    } break;
    default: {
    }
    }
    if (elapsed.count() >= ACCUMULATION_PERIOD_MS.count()) {
        notifyListeners(accumulateAndClear(vecKnobChangesQue_));
        resetBeginTimeMark = true;
    }
    else {
        vectorCheckNeeded_ = true;
        checkVector_.notify_one();
    }

    if (resetBeginTimeMark) {
        bgnPeriod_ = high_resolution_clock::now();
    }
    lastDirection_ = direction;
}

void DcsdKnobThinout::checkUnsendedKnobs()
{
    while (true) {
        std::unique_lock<std::mutex> lk(lockKnobs_);
        checkVector_.wait(lk, [this]() -> bool { return vectorCheckNeeded_ | killCheckerThread_; });

        if (killCheckerThread_) {
            checkerThreadKilled_ = true;
            checkerThreadDone_.notify_one();
            break;
        }

        std::this_thread::sleep_for(ACCUMULATION_PERIOD_MS);

        if (vectorCheckNeeded_) {
            vectorCheckNeeded_ = false;
            notifyListeners(accumulateAndClear(vecKnobChangesQue_, false));
        }

        lk.unlock();
    }
}
