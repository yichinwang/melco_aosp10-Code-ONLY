/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Timer.h"

#include <IExecutor.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

using common::IExecutor;

Timer::Timer(IExecutor& executor)
    : mExecutor{executor}
{
}

void Timer::start(std::chrono::milliseconds timeout)
{
    std::unique_lock<std::mutex> lock{mMutex};
    mStopRequested = false;
    lock.unlock();

    mExecutor.execute([this, timeout]() {
        std::unique_lock<std::mutex> lock{mMutex};
        mCondVar.wait_for(lock, timeout, [this] { return mStopRequested; });

        if (!mStopRequested) {
            mTimeoutFunc();
        }
    });
}

void Timer::stop()
{
    std::unique_lock<std::mutex> lock{mMutex};
    mStopRequested = true;
    mCondVar.notify_one();
}

void Timer::initialize(std::function<void(void)>&& timeoutFunc)
{
    mTimeoutFunc = std::move(timeoutFunc);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
