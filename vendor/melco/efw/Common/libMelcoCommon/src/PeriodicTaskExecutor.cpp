/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "PeriodicTaskExecutor.h"

#include "IExecutor.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace common {

PeriodicTaskExecutor::PeriodicTaskExecutor(IExecutor& executor)
    : m_executor{executor}
{
}

PeriodicTaskExecutor::~PeriodicTaskExecutor() { stop(); }

std::future<void> PeriodicTaskExecutor::submit(std::function<void()> task,
                                               std::function<bool()> predicate)
{
    return m_executor.execute([task, predicate] {
        while (predicate()) {
            task();
        }
    });
}

std::future<void> PeriodicTaskExecutor::submitAtFixedRate(std::function<void()> task,
                                                          std::function<bool()> predicate,
                                                          const std::chrono::nanoseconds& delay)
{
    auto executorFuture = m_executor.execute([this, task, predicate, delay] {
        while (predicate()) {
            const auto t = std::chrono::steady_clock::now();
            task();
            const auto execution_time = std::chrono::steady_clock::now() - t;
            std::unique_lock<std::mutex> lock{m_mutex};
            // subtract execution time of task from specified delay in order to keep fixed rate of
            // the task execution
            m_condVar.wait_for(lock, delay - execution_time);
        }
    });
    return executorFuture;
}

std::future<void> PeriodicTaskExecutor::submitWithFixedDelay(std::function<void()> task,
                                                             std::function<bool()> predicate,
                                                             const std::chrono::nanoseconds& delay)
{
    auto executorFuture = m_executor.execute([this, task, predicate, delay] {
        while (predicate()) {
            task();
            std::unique_lock<std::mutex> lock{m_mutex};
            m_condVar.wait_for(lock, delay);
        }
    });
    return executorFuture;
}

void PeriodicTaskExecutor::stop() { m_condVar.notify_all(); }

}  // namespace common
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
