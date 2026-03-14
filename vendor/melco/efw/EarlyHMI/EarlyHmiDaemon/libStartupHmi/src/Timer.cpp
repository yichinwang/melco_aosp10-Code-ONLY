/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Timer.h"

#include "EarlyHMIDaemonLog.h"
#include <condition_variable>
#include <thread>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

Timer::Timer(long timeValue, std::function<void()> listener, bool iterate /* = true */)
    : m_Msec(timeValue)
    , m_Iterate(iterate)
    , m_TimeOutListener(listener)
    , m_Running(false)
    , m_ExitPending(false)
{
    m_Thread = std::thread(&Timer::run, this);
    while (!m_Running.load(std::memory_order_relaxed)) {
        std::this_thread::sleep_for(std::chrono::microseconds(10));
        std::this_thread::yield();
    }
}

// LCOV_EXCL_START
Timer::~Timer()
{
    if (m_Thread.joinable())
        this->stop();
}
// LCOV_EXCL_STOP

std::shared_ptr<Timer> Timer::startInternal(int32_t timerValue,
                                            std::function<void()> listener,
                                            bool iterate /* = true */)
{
    if (timerValue < 0) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::Timer_startinternal_error, timerValue);
        return nullptr;
    }

    return Timer::create(timerValue, listener, iterate);
}

void Timer::run()
{
    m_Running.store(true);

    if (m_Iterate) {
        std::unique_lock<std::mutex> lk(m_mutex);
        while (!m_condWait.wait_for(lk, std::chrono::milliseconds(m_Msec),
                                    [this]() { return m_ExitPending; })) {
            action();
            std::this_thread::yield();
        }
        return;
    }
    else {
        std::unique_lock<std::mutex> lk(m_mutex);
        // waiting for m_Msec or notify or some interrupt
        if (!m_condWait.wait_for(lk, std::chrono::milliseconds(m_Msec),
                                 [this]() { return m_ExitPending; })) {
            action();
        }
    }
}

void Timer::action() { m_TimeOutListener(); }

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
