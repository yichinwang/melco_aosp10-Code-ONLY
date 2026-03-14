/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because it is hard to test.

#include "EarlyCamSocket.h"

#include <cutils/sockets.h>
#include <sys/socket.h>
#include <sys/un.h>
#include <thread>
#include <unistd.h>

#include "LogConstants.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {
namespace lib {

namespace {
const int kInvalidFileDescriptor = -1;
const std::chrono::milliseconds kRepeatInterval(100);
const std::chrono::seconds kConnectRetryTimeout(1);
}  // namespace

EarlyCamSocket::EarlyCamSocket()
    : mSocketDescriptor(kInvalidFileDescriptor)
{
}

EarlyCamSocket::EarlyCamSocket(int socket)
    : mSocketDescriptor(socket)
{
}

EarlyCamSocket::~EarlyCamSocket()
{
    if (valid()) {
        ::close(mSocketDescriptor);
    }
}

bool EarlyCamSocket::connect(const std::string& socketName)
{
    bool isConnectionCreationTimeout = false;
    struct sockaddr_un addr;

    const auto startTimePoint = std::chrono::steady_clock::now();
    while (!isConnectionCreationTimeout) {
        mSocketDescriptor = socket(AF_UNIX, SOCK_STREAM, 0);

        if (mSocketDescriptor > 0) {
            memset(&addr, 0, sizeof(addr));
            addr.sun_family = AF_UNIX;

            std::string path{"/early_services/dev/socket/" + socketName};
            if (path.size() > sizeof(addr.sun_path) - 1) {
                EarlyLogW("EarlyCamSocket: Failed to create socket socket name is too long.",
                          errno);
                break;
            }
            std::copy(path.begin(), path.end(), addr.sun_path);

            int rc = ::connect(mSocketDescriptor, (struct sockaddr*)&addr, sizeof(addr));
            if (rc < 0) {
                EarlyLogW("EarlyCamSocket: Failed to connect: %d", errno);
                disconnect();
            }
            else {
                break;
            }
        }
        else {
            EarlyLogW("EarlyCamSocket: Failed to create socket: %d", errno);
        }

        std::this_thread::sleep_for(kRepeatInterval);
        isConnectionCreationTimeout =
            (std::chrono::steady_clock::now() - startTimePoint >= kConnectRetryTimeout);
    }

    return valid();
}

void EarlyCamSocket::disconnect()
{
    if (valid()) {
        ::close(mSocketDescriptor);
        mSocketDescriptor = kInvalidFileDescriptor;
    }
}

std::vector<uint8_t> EarlyCamSocket::read() const
{
    const uint32_t kMaxBufferLength = 1024;
    uint8_t buffer[kMaxBufferLength] = {0};
    std::vector<uint8_t> data;

    int bytesRead = ::recv(mSocketDescriptor, buffer, kMaxBufferLength, 0);
    if (bytesRead > 0) {
        data.insert(data.end(), buffer, buffer + bytesRead);
        while (bytesRead == kMaxBufferLength) {
            bytesRead = ::recv(mSocketDescriptor, buffer, kMaxBufferLength, MSG_DONTWAIT);
            if (bytesRead > 0) {
                data.insert(data.end(), buffer, buffer + bytesRead);
            }
        }
    }
    return data;
}

std::vector<uint8_t> EarlyCamSocket::readAll() const
{
    const uint32_t kMaxBufferLength = 1024;
    uint8_t buffer[kMaxBufferLength] = {0};
    std::vector<uint8_t> data;

    int bytesRead = ::recv(mSocketDescriptor, buffer, kMaxBufferLength, MSG_DONTWAIT);
    if (bytesRead > 0) {
        data.insert(data.end(), buffer, buffer + bytesRead);
        while (bytesRead == kMaxBufferLength) {
            bytesRead = ::recv(mSocketDescriptor, buffer, kMaxBufferLength, MSG_DONTWAIT);
            if (bytesRead > 0) {
                data.insert(data.end(), buffer, buffer + bytesRead);
            }
        }
    }
    return data;
}

int EarlyCamSocket::write(const std::vector<uint8_t>& data)
{
    return ::send(mSocketDescriptor, data.data(), data.size(), MSG_NOSIGNAL);
}

int EarlyCamSocket::getFileDescriptor() const { return mSocketDescriptor; }

bool EarlyCamSocket::valid() const { return mSocketDescriptor != -1; }

}  // namespace lib
}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
