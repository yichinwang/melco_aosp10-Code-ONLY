/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
// LCOV_EXCL_START
// This is excluded from a unit test coverage report because this class has system-dependency code
// that cannot be covered by unit-test

#include "SysfsNode.h"

#include <EarlyLog.h>
#include <LogConstants.h>

#include <errno.h>
#include <fcntl.h>
#include <limits>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/types.h>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

SysfsNode::SysfsNode(const std::string path, size_t valueSize)
    : mNodePath{path}
    , mValueSize{valueSize}
    , mFd{-1}
{
}

SysfsNode::~SysfsNode() { close(); }

bool SysfsNode::tryOpen(int flags)
{
    if (-1 == mFd) {
        mFd = open(mNodePath.c_str(), flags);
    }
    if (-1 == mFd) {
        common::EarlyLogW(EARLYMAIN_TAG, "SysfsNode: Cannot open node '%s', errno: %s.",
                          mNodePath.c_str(), std::string{strerror(errno)}.c_str());
    }
    return -1 != mFd;
}

void SysfsNode::write(const std::string& value)
{
    if (!tryOpen(O_WRONLY)) {
        return;
    }

    if (std::numeric_limits<std::size_t>::max() - 1 < value.size()) {
        common::EarlyLogW(EARLYMAIN_TAG, "SysfsNode: Error writing to node '%s', too long value.",
                          mNodePath.c_str());
        return;
    }

    if (-1 == ::write(mFd, value.c_str(), value.size() + 1)) {
        common::EarlyLogW(EARLYMAIN_TAG, "SysfsNode: Error writing to node '%s', errno: %s.",
                          mNodePath.c_str(), std::string{strerror(errno)}.c_str());
    }
}

std::string SysfsNode::read()
{
    if (!tryOpen(O_RDONLY)) {
        return "";
    }

    char buffer[mValueSize + 1];  // reserve extra byte for null terminator
    std::string ret = "";

    lseek(mFd, 0, SEEK_SET);
    memset(buffer, 0, mValueSize + 1);
    if (-1 != ::read(mFd, buffer, mValueSize)) {
        buffer[mValueSize] = 0;
        ret = std::string(buffer);
    }

    return ret;
}

std::string SysfsNode::getPath() const { return mNodePath; }

void SysfsNode::close()
{
    if (-1 != mFd) {
        ::close(mFd);
    }
}

bool SysfsNode::isExist() const { return access(mNodePath.c_str(), F_OK) == 0; }

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
