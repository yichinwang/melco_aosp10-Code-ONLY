/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because it is hard to test.

#include "EarlySocket.h"

#include <cutils/sockets.h>
#include <string.h>
#include <sys/socket.h>
#include <sys/un.h>
#include <thread>
#include <unistd.h>

#include <EarlyLog.h>
#include <LogConstants.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace lib {

namespace {
constexpr int kInvalidFileDescriptor = -1;
constexpr std::chrono::milliseconds kRepeatIntervalMs(100);
static const std::string socketDir = "/early_services/dev/socket/";
}  // namespace

EarlySocket::EarlySocket(std::chrono::milliseconds connectRetryTimeout)
    : mIsRunning(true)
    , m_socketd(kInvalidFileDescriptor)
    , mConnectRetryTimeout{connectRetryTimeout}
{
}

EarlySocket::EarlySocket(int socket)
    : mIsRunning(true)
    , m_socketd(socket)
{
}

EarlySocket::~EarlySocket()
{
    stopReconnect();
    if (valid()) {
        ::close(m_socketd);
    }
}

bool EarlySocket::connect(const std::string& socketName)
{
    bool isConnectionCreationTimeout = false;
    struct sockaddr_un addr;

    const auto startTimePoint = std::chrono::steady_clock::now();
    while (!isConnectionCreationTimeout && mIsRunning.load()) {
        m_socketd = socket(AF_UNIX, SOCK_STREAM, 0);

        if (m_socketd > 0) {
            memset(&addr, 0, sizeof(addr));
            addr.sun_family = AF_UNIX;

            const std::string socketPath = socketDir + socketName;
            strncpy(addr.sun_path, socketPath.c_str(), sizeof(addr.sun_path) - 1UL);

            int rc = ::connect(m_socketd, (struct sockaddr*)&addr, sizeof(addr));
            if (rc < 0) {
                common::EarlyLogW(EARLYMAIN_TAG, "EarlySocket: Failed to connect: %s.",
                                  strerror(errno));
                disconnect();
            }
            else {
                break;
            }
        }
        else {
            common::EarlyLogW(EARLYMAIN_TAG, "EarlySocket: Failed to create socket: %s.",
                              strerror(errno));
        }

        std::this_thread::sleep_for(kRepeatIntervalMs);
        isConnectionCreationTimeout =
            (std::chrono::steady_clock::now() - startTimePoint >= mConnectRetryTimeout);
    }

    return valid();
}

void EarlySocket::disconnect()
{
    if (valid()) {
        ::close(m_socketd);
        m_socketd = kInvalidFileDescriptor;
    }
}

std::vector<uint8_t> EarlySocket::read() const
{
    const uint32_t kMaxBufferLength = 1024;
    uint8_t buffer[kMaxBufferLength] = {0};
    std::vector<uint8_t> data;

    int bytes_read = ::recv(m_socketd, buffer, kMaxBufferLength, 0);
    if (bytes_read > 0) {
        data.insert(data.end(), buffer, buffer + bytes_read);
        while (bytes_read == kMaxBufferLength) {
            bytes_read = ::recv(m_socketd, buffer, kMaxBufferLength, MSG_DONTWAIT);
            if (bytes_read > 0) {
                data.insert(data.end(), buffer, buffer + bytes_read);
            }
        }
    }
    return data;
}

std::vector<uint8_t> EarlySocket::readAll() const
{
    const uint32_t kMaxBufferLength = 1024U;
    uint8_t buffer[kMaxBufferLength] = {0};
    std::vector<uint8_t> data;

    int bytes_read = ::recv(m_socketd, buffer, kMaxBufferLength, MSG_DONTWAIT);
    if (bytes_read > 0) {
        data.insert(data.end(), buffer, buffer + bytes_read);
        while (bytes_read == kMaxBufferLength) {
            bytes_read = ::recv(m_socketd, buffer, kMaxBufferLength, MSG_DONTWAIT);
            if (bytes_read > 0) {
                data.insert(data.end(), buffer, buffer + bytes_read);
            }
        }
    }
    return data;
}

int EarlySocket::write(const std::vector<uint8_t>& data)
{
    return ::send(m_socketd, data.data(), data.size(), MSG_NOSIGNAL);
}

int EarlySocket::getFileDescriptor() const { return m_socketd; }

bool EarlySocket::valid() const { return m_socketd != -1; }

void EarlySocket::stopReconnect() { mIsRunning.store(false); }

}  // namespace lib
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
