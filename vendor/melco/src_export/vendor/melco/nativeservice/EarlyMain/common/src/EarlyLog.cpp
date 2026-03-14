/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "EarlyLog.h"
#include <cutils/android_get_control_file.h>
#include <fcntl.h>
#include <sys/uio.h>
#include <unistd.h>

#define LOG_BUF_MAX 512

#if defined(HOST)
int android_get_control_file(const char*) { return 0; }
#endif

namespace {

int openKmsgDevice()
{
    const std::string KMSG_DEVICE_PATH = "/dev/kmsg";
    const int ret = android_get_control_file(KMSG_DEVICE_PATH.c_str());
    if (ret >= 0)
        return ret;
    return TEMP_FAILURE_RETRY(open(KMSG_DEVICE_PATH.c_str(), O_WRONLY | O_CLOEXEC));
}

int closeKmsgDevice(int fd) { return close(fd); }

void writeToDevice(int fd, const struct iovec* iov) { TEMP_FAILURE_RETRY(writev(fd, iov, 1)); }

}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace common {
namespace logger {

std::string createTag(int level, const char* tag, const char* msg)
{
    std::ostringstream tagStream;
    tagStream << "<" << level << ">" << tag << ": " << msg << '\n';

    return tagStream.str();
}

void logMessageToSerialConsole(int level, const char* fmt, ...)
{
    if (level > KLOG_INFO_LEVEL)
        return;

    int klogFd = openKmsgDevice();
    if (klogFd == -1)
        return;

    char buf[LOG_BUF_MAX] = {0};
    va_list ap;
    va_start(ap, fmt);
    if (vsnprintf(buf, sizeof(buf), fmt, ap) >= 0) {
        va_end(ap);

        struct iovec iov[1];
        iov[0].iov_base = buf;
        iov[0].iov_len = strlen(buf);

        writeToDevice(klogFd, iov);
        closeKmsgDevice(klogFd);
    }
}

}  // namespace logger
}  // namespace common
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com