/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SysfsNodeValueChecker.h"
#include "SysfsNode.h"

#include "BootDaemonLog.h"

#include <unistd.h>

#include <algorithm>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

namespace {
using namespace std::chrono_literals;
static const auto CHECK_INTERVAL = 100ms;
}  // namespace

SysfsNodeValueChecker::~SysfsNodeValueChecker()
{
    if (mThread.joinable()) {
        mThread.join();
    }
}

void SysfsNodeValueChecker::subscribe(std::shared_ptr<ISysfsNode> node,
                                      INodeValueChangeListener& valueChangeListener)
{
    if (node->isExist()) {
        std::lock_guard<std::mutex> lock{mMutex};
        mSubscribers.emplace_back(node, &valueChangeListener);
    }
    else {
        MLOGW(LogFuncId::BOOTD, LogId::SysfsNodeValueChecker_node_doesnt_exist,
              node->getPath().c_str());
    }
}

void SysfsNodeValueChecker::unsubscribe(const INodeValueChangeListener& listener)
{
    std::lock_guard<std::mutex> lock{mMutex};
    mSubscribers.erase(std::remove_if(std::begin(mSubscribers), std::end(mSubscribers),
                                      [&listener](const auto& nodeSubscriber) {
                                          return nodeSubscriber.getListener() == &listener;
                                      }),
                       std::end(mSubscribers));
}

void SysfsNodeValueChecker::start()
{
    mRunning = true;
    mThread = std::thread{&SysfsNodeValueChecker::mainloop, this};
}

void SysfsNodeValueChecker::stop() { mRunning = false; }

void SysfsNodeValueChecker::mainloop()
{
    while (mRunning.load()) {
        std::unique_lock<std::mutex> lock{mMutex};
        for (auto& subscriber : mSubscribers) {
            subscriber.checkNodeValue();
        }
        lock.unlock();
        std::this_thread::sleep_for(CHECK_INTERVAL);
    }
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
