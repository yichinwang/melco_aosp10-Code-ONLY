/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
// LCOV_EXCL_START
// This is excluded from a unit test coverage report because this class has
// multithreading logic that cannot be checked by unit-test.

#include "SurfaceflingerDetector.h"

#include <BootDaemonLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

SurfaceflingerDetector::SurfaceflingerDetector(IEventReceiver& eventReceiver,
                                               IAndroidPropertyGetter& androidPropertyGetter)
    : mEventReceiver{eventReceiver}
    , mAndroidPropertyGetter{androidPropertyGetter}
    , mRunning{false}
{
}

SurfaceflingerDetector::~SurfaceflingerDetector()
{
    stop();
    if (mThread.joinable()) {
        mThread.join();
    }
}

void SurfaceflingerDetector::start()
{
    if (!mRunning) {
        mRunning = true;
        mThread = std::thread{&SurfaceflingerDetector::mainloop, this};
    }
}

void SurfaceflingerDetector::stop() { mRunning = false; }

void SurfaceflingerDetector::mainloop()
{
    using namespace std::chrono_literals;

    const auto PROPERTY_WAIT_SLEEP = 100ms;
    const std::string PROPERTY_NAME{"init.svc.surfaceflinger"};
    const std::string RUNNING_VALUE{"running"};

    std::string propValue;

    while (mRunning) {
        const auto result = mAndroidPropertyGetter.propertyGet(PROPERTY_NAME, propValue);
        if ((result != 0) && (propValue == RUNNING_VALUE)) {
            MLOGI(LogFuncId::BOOTD, LogId::SurfaceflingerDetector_surfaceflingerAvaiable);
            mEventReceiver.onEventReceived(common::InBootdEvent::surfaceflingerAvaliable);
            stop();
            break;
        }
        std::this_thread::sleep_for(PROPERTY_WAIT_SLEEP);
    }
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
