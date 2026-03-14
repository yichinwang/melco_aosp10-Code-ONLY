/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MutexWrapper.h"
#include <chrono>
#include <sys/wait.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

void MutexWrapper::lockUnique(std::unique_lock<std::mutex>& uniqueLock) { uniqueLock.lock(); }

void MutexWrapper::unlockUnique(std::unique_lock<std::mutex>& uniqueLock) { uniqueLock.unlock(); }

void MutexWrapper::lockMutex(std::mutex& mutexForLock) { mutexForLock.lock(); }

void MutexWrapper::unlockMutex(std::mutex& mutexForUnlock) { mutexForUnlock.unlock(); }

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
