#include "CameraEventWaiter.h"
#include "Log/VehicleCameraDaemonLog.h"

#include <cstdint>

using namespace std::chrono_literals;

namespace {
const auto TIMEOUT = 5s;
}

using namespace com::mitsubishielectric::ahu::normalrvc;

CameraEventWaiter::CameraEventWaiter(ECameraEvent targetEvent,
                                     ECameraEvent resetEvent,
                                     std::string logContext)
    : mTargetEvent{targetEvent}
    , mResetEvent{resetEvent}
    , mTargetEventTriggered{false}
    , mLogContext{std::move(logContext)}
{
}

bool CameraEventWaiter::execute(std::function<bool()> func)
{
    std::unique_lock<std::mutex> lock{mMutex};
    bool result{false};

    if (func && func()) {
        if (mCondition.wait_for(lock, TIMEOUT, [this] { return mTargetEventTriggered; })) {
            result = true;
            MLOGD(LogFuncId::NRVC, LogId::CameraEventWaiter_execute_event_signalled_Context,
                  static_cast<uint8_t>(mTargetEvent), mLogContext.c_str());
        }
        else {
            MLOGD(LogFuncId::NRVC, LogId::CameraEventWaiter_execute_timeout_Context,
                  mLogContext.c_str());
        }
    }
    else {
        MLOGD(LogFuncId::NRVC, CameraEventWaiter_execute_failed_to_trigger_event_Context,
              mLogContext.c_str());
    }

    return result;
}

void CameraEventWaiter::signal(ECameraEvent event)
{
    std::lock_guard<std::mutex> lock{mMutex};

    if (event == mTargetEvent || event == mResetEvent) {
        MLOGD(LogFuncId::NRVC, CameraEventWaiter_signal_event_Context, static_cast<uint8_t>(event),
              mLogContext.c_str());
        mTargetEventTriggered = event == mTargetEvent;

        if (mTargetEventTriggered) {
            mCondition.notify_one();
        }
    }
}
