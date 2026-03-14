/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Task.h"
#include <EarlyLog.h>
#include <LogConstants.h>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

Task::Task(IExecutor& executor,
           IEventReceiver& eventReceiver,
           IDisplayController& displayController,
           common::InEarlyMainEvent earlyMainEvent,
           const IAnimation& animation,
           int frameUpdateTime)
    : mThreadExecutor{executor}
    , mEventReceiver{eventReceiver}
    , mDisplayController{displayController}
    , mEarlyMainEvent{earlyMainEvent}
    , mAnimation{std::move(animation)}
    , mFrameUpdateTime{frameUpdateTime}
{
}

void Task::start()
{
    mStopFlag = false;
    auto work = std::bind(&Task::runDisplayState, this);
    mThreadFuture = mThreadExecutor.execute(work);
}

void Task::stop()
{
    common::EarlyLogI(EARLYMAIN_TAG, "Task::stop");
    mStopFlag = true;
    if (mThreadFuture.valid()) {
        mConditionalVar.notify_one();
        mThreadFuture.wait();
    }
}

void Task::runDisplayState()
{
    constexpr auto FIRST_FRAME_INDX = 0U;
    mDisplayController.prepareFrame(mAnimation, FIRST_FRAME_INDX);
    const auto& header = mAnimation.getHeader();
    for (uint32_t iFrame = 0U; iFrame < header.numOfFrames && !mStopFlag; ++iFrame) {
        const auto startTimePoint = std::chrono::steady_clock::now();
        mDisplayController.showBackBuffer();
        mDisplayController.prepareFrame(mAnimation, iFrame + 1U);
        auto updateTime = getRemainingUpdateTime(startTimePoint);

        waitForTheNextScreenUpdate(updateTime);

        if (iFrame == (header.numOfFrames - 1) && !mStopFlag) {
            mEventReceiver.onEventReceived(mEarlyMainEvent);
        }
    }
}

std::chrono::milliseconds Task::getRemainingUpdateTime(
    std::chrono::steady_clock::time_point startTimePoint)
{
    const auto passedTimePoint = std::chrono::steady_clock::now();
    const auto updateTime =
        std::chrono::milliseconds(mFrameUpdateTime) -
        std::chrono::duration_cast<std::chrono::milliseconds>(passedTimePoint - startTimePoint);
    return updateTime;
}

void Task::waitForTheNextScreenUpdate(std::chrono::milliseconds updateTime)
{
    if (updateTime > std::chrono::milliseconds(0)) {
        std::unique_lock<std::mutex> uniqueLock(mMutex);
        mConditionalVar.wait_for(uniqueLock, updateTime, [this]() { return mStopFlag == true; });
    }
    else {
        common::EarlyLogW(EARLYMAIN_TAG,
                          "Task::runDisplayState() not enought time for render. Update time %d ms",
                          updateTime.count());
    }
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
