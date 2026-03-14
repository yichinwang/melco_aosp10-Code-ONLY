/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "UsbMountDetector.h"
#include "Log/VehicleCameraDaemonLog.h"

#include <algorithm>
#include <errno.h>
#include <poll.h>
#include <stdio.h>
#include <string.h>
#include <sys/inotify.h>
#include <unistd.h>

#define STORAGE_ROOT_PATH "/storage/"
#define NOTIFY_FLAGS IN_ONLYDIR | IN_DELETE | IN_CREATE
#define INOTIFY_BUFFER_SIZE 4096
#define POLL_WAIT_TIMEOUT 100  // 100 ms

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using namespace std;

UsbMountDetector::UsbMountDetector()
    : mIsNeedStop(false)
{
    mThread = thread(&UsbMountDetector::threadFunc, this);
}

UsbMountDetector::~UsbMountDetector()
{
    mIsNeedStop = true;

    if (mThread.joinable()) {
        mThread.join();
    }
}

list<string> UsbMountDetector::getUsbMounts() const
{
    lock_guard<mutex> lock(mMutex);

    return mUsbMounts;
}

void UsbMountDetector::threadFunc()
{
    auto notifyFD = inotify_init1(IN_NONBLOCK);
    if (notifyFD != -1) {
        auto folderFD = inotify_add_watch(notifyFD, STORAGE_ROOT_PATH, NOTIFY_FLAGS);
        if (folderFD != -1) {
            pollfd pollFileDescs[1];
            pollFileDescs[0].events = POLLIN;
            pollFileDescs[0].fd = notifyFD;

            while (!mIsNeedStop) {
                auto fdCounts = poll(pollFileDescs, 1 /*fd count*/, POLL_WAIT_TIMEOUT);
                if (fdCounts == -1) {
                    auto errMsg = strerror(errno);
                    MLOGW(LogFuncId::NRVC, LogId::UsbMountDetector_start_notifyPollFailed, errno,
                          errMsg);

                    continue;
                }

                if (fdCounts == 1 && (pollFileDescs[0].revents & POLLIN)) {
                    char buffer[INOTIFY_BUFFER_SIZE] = {0};
                    auto readLen = read(notifyFD, buffer, sizeof(buffer));
                    if (readLen == -1) {
                        auto errMsg = strerror(errno);
                        MLOGW(LogFuncId::NRVC, LogId::UsbMountDetector_start_readEventFailed, errno,
                              errMsg);

                        continue;
                    }

                    readNotifyEvents(buffer, readLen);
                }
            }

            close(folderFD);
        }
        else {
            auto errMsg = strerror(errno);
            MLOGW(LogFuncId::NRVC, LogId::UsbMountDetector_start_addWatchFailed, errno, errMsg);
        }

        close(notifyFD);
    }
    else {
        auto errMsg = strerror(errno);
        MLOGW(LogFuncId::NRVC, LogId::UsbMountDetector_start_initNotifyFailed, errno, errMsg);
    }
}

void UsbMountDetector::readNotifyEvents(char* buffer, size_t bufferSize)
{
    if (bufferSize > 0) {
        char* iter = buffer;

        lock_guard<mutex> lock(mMutex);
        while (iter + sizeof(inotify_event) <= buffer + bufferSize) {
            auto event = reinterpret_cast<const inotify_event*>(iter);

            // Check the name by pattern XXXX-XXXX
            if (strlen(event->name) == 9 && event->name[4] == '-') {
                auto fullName = string(STORAGE_ROOT_PATH).append(event->name);
                if (event->mask & IN_CREATE) {
                    mUsbMounts.push_back(fullName);
                    MLOGI(LogFuncId::NRVC, LogId::UsbMountDetector_start_usbMountCreated,
                          fullName.c_str());
                }
                else if (event->mask & IN_DELETE) {
                    const auto listIter = find(mUsbMounts.cbegin(), mUsbMounts.cend(), fullName);
                    if (listIter != mUsbMounts.cend()) {
                        mUsbMounts.erase(listIter);
                        MLOGI(LogFuncId::NRVC, LogId::UsbMountDetector_start_usbMountRemoved,
                              fullName.c_str());
                    }
                }
            }

            iter += sizeof(inotify_event) + event->len;
        }
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
