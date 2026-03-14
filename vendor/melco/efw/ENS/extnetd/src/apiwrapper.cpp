/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "apiwrapper.h"
#include <algorithm>
#include <Log.h>
#include <constant.h>
#include <android/log.h>
#include <unistd.h>
#include <sys/ioctl.h>
#include <fcntl.h>
#include <string.h>
#include "extnetdlog.h"
#include <errno.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extnetservice {
namespace utils {

void ApiWrapper::print(const std::string& message) noexcept
{
    static const char* PREFIX = "extnetd";
    __android_log_print(ANDROID_LOG_INFO, PREFIX, message.c_str(), NULL);
}

int ApiWrapper::execWrap(const std::vector<std::string> &_message) noexcept
{
    char* c_argv[constant::MAX_CMD_ARGS] = {NULL};
    std::transform(_message.begin(), _message.end(), std::begin(c_argv),
                   [&](const std::string& str) {
        return const_cast<char*>(str.c_str());
    });
    int retval = execv(c_argv[0], (char* const*)c_argv);
    const int errno_cpy = errno;
    const char* error_msg = strerror(errno_cpy);
    MLOGW(GenericShellCmd_ExecBackgroundCmd_ExecVersatile, c_argv[0], errno_cpy, error_msg);
    return retval;
}

int ApiWrapper::forkWrap() noexcept
{
    return fork();
}

int ApiWrapper::ioctlWrap(int fd, unsigned long request, int *result) noexcept
{
    return ioctl(fd, request, static_cast<void *>(result));
}

int ApiWrapper::openWrap(const char *path) noexcept
{
    return open(path, O_RDONLY);
}

int ApiWrapper::closeWrap(int fd) noexcept
{
    return close(fd);
} // LCOV_EXCL_LINE

ApiWrapper::~ApiWrapper() = default;

}  // namespace utils
}  // namespace extnetservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
