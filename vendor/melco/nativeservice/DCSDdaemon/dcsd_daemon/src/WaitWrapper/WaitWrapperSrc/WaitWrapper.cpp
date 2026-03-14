/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitWrapper.h"
#include <chrono>
#include <sys/wait.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

void WaitWrapper::wait(std::condition_variable& conditionVariable,
                       std::unique_lock<std::mutex>& uniqueLock,
                       std::function<int()> predicate)
{
    conditionVariable.wait(uniqueLock, predicate);
}

void WaitWrapper::waitMs(uint32_t waitTime)
{
    std::mutex mutex;
    std::unique_lock<std::mutex> uniqueLock{mutex};
    std::condition_variable conditionalVariable;
    std::chrono::milliseconds waitingTimeMs{waitTime};
    conditionalVariable.wait_for(uniqueLock, waitingTimeMs);
}

void WaitWrapper::sleepForMs(uint32_t sleepingTime)
{
    std::chrono::milliseconds milliseconds{sleepingTime};
    std::this_thread::sleep_for(milliseconds);
}

void WaitWrapper::sleep(uint32_t seconds) { ::sleep(seconds); }

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
