/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "StorageDeviceBase.h"
#include "LogConstants.h"
#include <EarlyLog.h>

#include <chrono>
#include <cstring>
#include <errno.h>
#include <fcntl.h>
#include <thread>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

// LCOV_EXCL_START - this is external dependency and it's hard to simulate/test

StorageDeviceBase::StorageDeviceBase(const std::string& emmcPath, const std::string& ufsPath)
    : mEmmcPath{emmcPath}
    , mUfsPath{ufsPath}
    , mFd{FD_CLOSED}
{
}

bool StorageDeviceBase::open()
{
    while (mFd <= 0) {
        mFd = ::open(mEmmcPath.c_str(), O_RDONLY);

        if (mFd <= 0) {
            mFd = ::open(mUfsPath.c_str(), O_RDONLY);

            if (mFd <= 0) {
                const auto error{strerror(errno)};
                common::EarlyLogW(
                    EARLYMAIN_TAG,
                    "StorageDeviceBase::open: Could not open devices %s, %s: %s. Retrying...",
                    mEmmcPath.c_str(), mUfsPath.c_str(), error);

                std::this_thread::sleep_for(std::chrono::milliseconds(DEVICE_QUERY_TIMEOUT_MS));
            }
        }
    }

    return true;
}

bool StorageDeviceBase::read(void* buffer, uint32_t requiredBytesRead)
{
    bool readSuccess{false};

    if (mFd > 0) {
        const auto bytesRead = static_cast<uint32_t>(::read(mFd, buffer, requiredBytesRead));
        readSuccess = (bytesRead == requiredBytesRead);

        if (!readSuccess) {
            common::EarlyLogE(
                EARLYMAIN_TAG,
                "StorageDeviceBase::read: Expected bytes read: %lu, actual bytes read: %ld",
                requiredBytesRead, bytesRead);
        }
    }

    return readSuccess;
}

bool StorageDeviceBase::setPosition(long pos)
{
    bool seekSuccess{false};

    if (mFd > 0) {
        seekSuccess = (::lseek(mFd, pos, SEEK_SET) == pos);
    }

    return seekSuccess;
}

bool StorageDeviceBase::seekForward(long offsetFromCurrPos)
{
    bool seekSuccess{false};

    if (mFd > 0) {
        seekSuccess = (::lseek(mFd, offsetFromCurrPos, SEEK_CUR) != -1);
    }

    return seekSuccess;
}

void StorageDeviceBase::close()
{
    if (mFd > 0) {
        ::close(mFd);
        mFd = FD_CLOSED;
    }
}

StorageDeviceBase::~StorageDeviceBase() { close(); }

// LCOV_EXCL_STOP

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
