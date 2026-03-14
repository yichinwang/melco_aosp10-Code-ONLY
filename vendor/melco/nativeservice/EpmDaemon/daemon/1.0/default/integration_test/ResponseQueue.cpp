/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ResponseQueue.h"

#include "IAvtpRawListener.h"

#include <IExecutor.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

ResponseQueue::~ResponseQueue() { waitQueueEmpty(); }

void ResponseQueue::waitQueueEmpty()
{
    std::unique_lock<std::mutex> lock{mMutex};
    mCondVar.wait(lock, [this] { return mResponseQueue.empty(); });

    for (const auto& f : mFutures) {
        if (f.valid()) {
            f.wait();
        }
    }
}

void ResponseQueue::setListener(IAvtpRawListener& listener) { mAvtpRawListener = &listener; }

void ResponseQueue::pushResponse(const std::vector<uint8_t>& response)
{
    mResponseQueue.emplace(response);
}

void ResponseQueue::popResponse()
{
    mExecutor.execute([this] {
        std::unique_lock<std::mutex> lock{mMutex};
        if (!mResponseQueue.empty()) {
            mAvtpRawListener->onReceive(mResponseQueue.front());
            mResponseQueue.pop();
        }
        if (mResponseQueue.empty()) {
            mCondVar.notify_one();
        }
    });
}

void ResponseQueue::submitTimeoutTask(std::function<void()> timeoutTask)
{
    mFutures.push_back(mTimeoutExecutor.execute(timeoutTask));
}

std::future<void> ResponseQueue::submitPeriodicTask(std::function<void()> periodicTask)
{
    return mPeriodicExecutor.execute(periodicTask);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
