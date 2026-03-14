/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Executors.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace common {

ThreadPoolExecutor::ThreadPoolExecutor(size_t threadCount)
    : m_threadPool(threadCount)
{
}

std::future<void> ThreadPoolExecutor::execute(std::function<void()> task)
{
    return m_threadPool.push(std::move(task));
}

SingleThreadExecutor::SingleThreadExecutor()
    : m_threadPool(1)
{
}

std::future<void> SingleThreadExecutor::execute(std::function<void()> task)
{
    return m_threadPool.push(std::move(task));
}

std::future<void> SameThreadExecutor::execute(std::function<void()> task)
{
    std::packaged_task<void()> callable(task);
    callable();
    return callable.get_future();
}

PausableSingleThreadExecutor::PausableSingleThreadExecutor()
    : m_executor()
    , m_resume(nullptr)
{
}

std::future<void> PausableSingleThreadExecutor::execute(std::function<void()> task)
{
    return m_executor.execute(std::move(task));
}

void PausableSingleThreadExecutor::pause(std::function<void()> onPause,
                                         std::function<void()> onResume)
{
    std::lock_guard<std::mutex> lock(m_resumeMutex);
    m_resume = std::make_unique<std::promise<void>>();
    auto f = std::make_shared<std::future<void>>(m_resume->get_future());
    m_resumeMutex.unlock();
    auto callable = [f, onPause, onResume]() {
        onPause();
        f->wait();
        onResume();
    };
    m_executor.execute(std::move(callable));
}

bool PausableSingleThreadExecutor::isPaused() const
{
    std::lock_guard<std::mutex> lock(m_resumeMutex);
    return m_resume != nullptr;
}

void PausableSingleThreadExecutor::resume()
{
    std::lock_guard<std::mutex> lock(m_resumeMutex);
    if (m_resume) {
        m_resume->set_value();
        m_resume.reset();
    }
}

PausableSameThreadExecutor::PausableSameThreadExecutor()
    : m_isPaused{false}
    , m_onResume{}
{
}

std::future<void> PausableSameThreadExecutor::execute(std::function<void()> task)
{
    return m_executor.execute(task);
}

void PausableSameThreadExecutor::pause(std::function<void()> onPause,
                                       std::function<void()> onResume)
{
    std::lock_guard<std::mutex> lock(m_mutex);
    m_isPaused = true;
    m_onResume = std::move(onResume);
    m_mutex.unlock();
    m_executor.execute(onPause);
}

bool PausableSameThreadExecutor::isPaused() const
{
    std::lock_guard<std::mutex> lock(m_mutex);
    return m_isPaused;
}

void PausableSameThreadExecutor::resume()
{
    std::lock_guard<std::mutex> lock(m_mutex);
    if (m_isPaused) {
        m_isPaused = false;
        if (m_onResume) {
            m_executor.execute(m_onResume);
        }
    }
}

}  // namespace common
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
