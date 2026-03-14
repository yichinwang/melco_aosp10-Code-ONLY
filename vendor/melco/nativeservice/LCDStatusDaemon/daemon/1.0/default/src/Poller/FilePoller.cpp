/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FilePoller.h"

#include "ILcdStatusNotificator.h"
#include "ISysfsNode.h"
#include "LcdStatusDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace lcdstatus {
namespace daemon {
namespace V1_0 {
namespace implementation {

static constexpr const char* LCD_STATUS_ERROR = "1";

FilePoller::FilePoller(ILcdStatusNotificator& notificator, ISysfsNode& sysfsNode)
    : mNotificator(notificator)
    , mSysfsNode(sysfsNode)
{
}

FilePoller::~FilePoller()
{
    if (mThread.joinable()) {
        mThread.join();
    }
}

void FilePoller::onStatusChanged(ELcdStatus status)
{
    MLOGI(LogId::Poller_onStatusChanged, status == ELcdStatus::OK ? "OK" : "ERROR");
    mNotificator.notifyStatusChanged(status);
}

void FilePoller::start()
{
    mRunning = true;

    mSysfsNode.epollCreate();
    mSysfsNode.epollAdd();

    mThread = std::thread{&FilePoller::mainLoop, this};
}

void FilePoller::stop()
{
    mRunning = false;

    mSysfsNode.epollClose();
}

void FilePoller::mainLoop()
{
    while (mRunning.load()) {
        std::unique_lock<std::mutex> lock{mMutex};

        if (mSysfsNode.epollWait()) {
            processStatus();
        }

        lock.unlock();
    }
}

void FilePoller::processStatus()
{
    const std::string value = mSysfsNode.read();

    if (value == LCD_STATUS_ERROR) {
        MLOGE(LogId::Poller_processReadErrorValue, value.c_str());
        onStatusChanged(ELcdStatus::ERROR);
    }
    else {
        MLOGI(LogId::Poller_processReadDefaultValue, value.c_str());
        onStatusChanged(ELcdStatus::OK);
    }
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace lcdstatus
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com