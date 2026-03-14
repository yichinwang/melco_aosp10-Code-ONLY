/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Executors.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace common {

SingleThreadExecutor::SingleThreadExecutor()
    : m_threadPool(1)
{
}

std::future<void> SingleThreadExecutor::execute(std::function<void()> task)
{
    return m_threadPool.push(std::move(task));
}

}  // namespace common
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
