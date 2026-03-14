/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include <string>
#include <thread>

#include "UEvent.h"
#include "UEventObserver.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace fw {
namespace cms {
namespace cmsd {

UEventObserver& UEventObserver::getInstance(std::shared_ptr<ILogger> logger, std::shared_ptr<IServerSocketController> controller)
{
    static UEventObserver mInstance(logger, std::move(controller));
    return mInstance;
}

void UEventObserver::startEventWait()
{
    mDoTerminate = false;
    if (!observerUtility.initEvent()) {
        logger_->w(ILogger::kUeventObserver, "Init failure");
    }
    else {
        std::thread t(&UEventObserver::onEvent, this);
        t.detach();
        logger_->i(ILogger::kUeventObserver, "Thread started");
    }
}

void UEventObserver::stop()
{
    logger_->i(ILogger::kUeventObserver, "Request thread termination");
    mDoTerminate = true;
}

UEventObserver::UEventObserver(std::shared_ptr<ILogger> logger, std::shared_ptr<IServerSocketController> controller)
    : LoggableBase(logger)
    , controller_(std::move(controller))
    , observerUtility(logger)
    , mDoTerminate(false)
{
}

void UEventObserver::onEvent()
{
    logger_->i(ILogger::kUeventObserver, "Event listener start");
    while (!mDoTerminate) {
        observerUtility.onEventUtility(*controller_.get());
    }
    logger_->i(ILogger::kUeventObserver, "Event listener stop");
}

} //cmsd
} //cms
} //fw
} //ahu
} //mitsubishielectic
} //com

