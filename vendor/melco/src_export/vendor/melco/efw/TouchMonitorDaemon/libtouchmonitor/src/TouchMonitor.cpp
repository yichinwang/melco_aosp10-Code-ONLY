/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TouchMonitor.h"

#include "LibTouchMonitorLog.h"

#include "Const.h"

#include <Executors.h>
#include <Socket.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace touchmonitordaemon {

std::unique_ptr<ITouchMonitor> ITouchMonitor::create()
{
    auto messenger = std::make_unique<common::Messenger<ETmdEvent>>(
        TMD_SOCKET_NAME, std::make_unique<common::Socket>(),
        std::make_unique<common::PausableSingleThreadExecutor>(),
        std::make_unique<common::SingleThreadExecutor>(), true);
    return std::make_unique<TouchMonitor>(std::move(messenger));
}

TouchMonitor::TouchMonitor(std::unique_ptr<common::Messenger<ETmdEvent>> messenger)
    : mMessenger{std::move(messenger)}
{
    initLogMessages();

    mMessenger->setMessageHandler(ETmdEvent::TouchEvent, &TouchMonitor::onTouchEvent, this);

    if (mMessenger->initialize({}, {})) {
        if (mMessenger->connect()) {
            MLOGI(FuncId::LIBTM_ID, LogId::TouchMonitor_clientConnected, getpid());
        }
        else {
            MLOGW(FuncId::LIBTM_ID, LogId::TouchMonitor_cannotConnect, getpid());
        }
    }
}

TouchMonitor::~TouchMonitor()
{
    mMessenger->disconnect();
    terminateLogMessages();
}

void TouchMonitor::onTouchEvent(std::vector<input_event> inputEvents)
{
    std::lock_guard<std::mutex> lock{mMutex};

    if (auto sp = mListener.lock()) {
        sp->onTouchEvent(inputEvents);
    }
}

void TouchMonitor::subscribe(std::weak_ptr<ITouchEventListener> listener)
{
    MLOGI(FuncId::LIBTM_ID, LogId::TouchMonitor_subscribeListener, getpid());
    std::lock_guard<std::mutex> lock{mMutex};
    mListener = listener;
}

void TouchMonitor::unsubscribe()
{
    MLOGI(FuncId::LIBTM_ID, LogId::TouchMonitor_unsubscribeListener, getpid());
    std::lock_guard<std::mutex> lock{mMutex};
    mListener.reset();
}

void TouchMonitor::start() {}

void TouchMonitor::stop() {}

}  // namespace touchmonitordaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
