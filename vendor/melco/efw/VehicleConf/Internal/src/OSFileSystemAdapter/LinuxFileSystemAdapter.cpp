/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START

#include "include/OSFileSystemAdapter/LinuxFileSystemAdapter.h"

#include <cerrno>
#include <sys/stat.h>

using com::mitsubishielectric::ahu::vehicleconfig::impl::LinuxFileSystemAdapter;

int LinuxFileSystemAdapter::makeDirectory(const std::string& path, mode_t mode) const
{
    const bool result = mkdir(path.c_str(), mode);
    return result ? ioerror::SUCCESS : errno;
}
// LCOV_EXCL_STOP