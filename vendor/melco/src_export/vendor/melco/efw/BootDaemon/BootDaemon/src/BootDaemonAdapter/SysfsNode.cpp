/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
// LCOV_EXCL_START
// This is excluded from a unit test coverage report because this class has system-dependency code
// that cannot be covered by unit-test

#include "SysfsNode.h"

#include <errno.h>
#include <fcntl.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/types.h>
#include <unistd.h>

#include <BootDaemonLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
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
        MLOGW(LogFuncId::BOOTD, LogId::SysfsNode_Cannot_open_node, errno,
              (std::string{strerror(errno)} + "' for node '" + mNodePath).c_str());
    }
    return -1 != mFd;
}

void SysfsNode::write(const std::string& value)
{
    if (!tryOpen(O_WRONLY)) {
        return;
    }

    if (std::numeric_limits<std::size_t>::max() - 1 < value.size()) {
        MLOGW(LogFuncId::BOOTD, LogId::SysfsNode_Error_writing_to_node_type_overflow,
              mNodePath.c_str());
        return;
    }
    if (-1 == ::write(mFd, value.c_str(), value.size() + 1)) {
        MLOGW(LogFuncId::BOOTD, LogId::SysfsNode_Error_writing_to_node, errno,
              (std::string{strerror(errno)} + "' from node '" + mNodePath).c_str());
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
        ret = std::string(buffer);
    }

    return ret;
}

std::string SysfsNode::getPath() { return mNodePath; }

void SysfsNode::close()
{
    if (-1 != mFd) {
        ::close(mFd);
    }
}

bool SysfsNode::isExist() const { return access(mNodePath.c_str(), F_OK) == 0; }

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
   // LCOV_EXCL_STOP
