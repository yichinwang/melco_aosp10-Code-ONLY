/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "commands/ioctl.h"
#include "extnetdlog.h"

static const int SET_SIZE = 3;
static const int GET_SIZE = 2;

static const int PATH_POS = 0;
static const int IOCTL_POS = 1;
static const int MASK_POS = 2;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extnetservice {

int IoctlCommand::execute() const noexcept
{
    using namespace constant;
    auto argv = tokenize(getArgs(), " ");
    return execIoctlCmd(argv);
}

int IoctlCommand::execIoctlCmd(const std::vector<std::string>& argv) const noexcept
{
    int result = -1;

    if (argv.size() == SET_SIZE) {
        result = setIoctl(argv);
    } else if (argv.size() == GET_SIZE) {
        result = getIoctl(argv);
    } else {
        MLOGW(IoctlCmd_ExecIoctlCmd_WrongParamsAmount);
    }

    return result;
}

int IoctlCommand::setIoctl(const std::vector<std::string>& argv) const noexcept
{
    int result = -1;
    try {
        unsigned long ioctl = std::stoul(argv[IOCTL_POS]);
        int mask = std::stoi(argv[MASK_POS]);
        result = fileIoctl(argv[PATH_POS], ioctl, mask);
    } catch (const std::exception& ex) {
        MLOGW(IoctlCmd_SetIoctl_ExceptionCaught, ex.what());
    }

    return result;
}

int IoctlCommand::getIoctl(const std::vector<std::string>& argv) const noexcept
{
    int result = -1;
    try {
        unsigned long ioctl = std::stoul(argv[IOCTL_POS]);
        int ioctlResult = fileIoctl(argv[PATH_POS], ioctl, result);
        if (ioctlResult) {
            result = -1;
        }
    } catch (const std::exception& ex) {
        MLOGW(IoctlCmd_GetIoctl_ExceptionCaught, ex.what());
    }
    return result;
}

int IoctlCommand::fileIoctl(const std::string& path, unsigned long ioctl, int& payload) const
{
    int localResult = -1;
    int fd = getApiWrapper().openWrap(path.c_str());
    if (fd >= 0) {
        localResult = getApiWrapper().ioctlWrap(fd, ioctl, &payload);
        getApiWrapper().closeWrap(fd);
    }
    return localResult;
}

}  // namespace extnetservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
