/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Socket.h"

#include <cutils/sockets.h>
#include <sys/socket.h>
#include <sys/un.h>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace common {

namespace {
const int kInvalidFileDescriptor = -1;
}

Socket::Socket()
    : m_socketd(kInvalidFileDescriptor)
{
}

Socket::Socket(int socket)
    : m_socketd(socket)
{
}

Socket::~Socket()
{
    if (valid()) {
        ::close(m_socketd);
    }
}

bool Socket::connect(const std::string& socketName)
{
    m_socketd =
        socket_local_client(socketName.c_str(), ANDROID_SOCKET_NAMESPACE_RESERVED, SOCK_STREAM);
    return valid();
}

void Socket::disconnect()
{
    if (valid()) {
        ::close(m_socketd);
        m_socketd = kInvalidFileDescriptor;
    }
}

std::vector<uint8_t> Socket::read() const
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

std::vector<uint8_t> Socket::readAll() const
{
    const uint32_t kMaxBufferLength = 1024;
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

int Socket::write(const std::vector<uint8_t>& data)
{
    return ::send(m_socketd, data.data(), data.size(), MSG_NOSIGNAL);
}

int Socket::getFileDescriptor() const { return m_socketd; }

bool Socket::valid() const { return m_socketd != -1; }

}  // namespace common
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
