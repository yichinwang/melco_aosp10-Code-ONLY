/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <unistd.h>
#include <sys/un.h>
#include <sys/socket.h>
#include <cutils/sockets.h>

#include "Socket.h"
#include "LogdogExLoggerLog.h"

#define LOG_CLASSNAME "Socket"

namespace mitsubishielectric {
namespace ahu {
namespace logdogexloggerd {

Socket::Socket()
    : m_socketd(INVALID_SOCKET)
{
}

Socket::Socket(int socket)
    : m_socketd(socket)
{
}

Socket::~Socket()
{
    if (valid())
    {
        ::close(m_socketd);
    }
}

bool Socket::connect(const std::string & socketName)
{
    m_socketd = socket_local_client(socketName.c_str(), ANDROID_SOCKET_NAMESPACE_RESERVED, SOCK_STREAM);
    return valid();
}

int Socket::readInt(int32_t* value)
{
    int32_t val = 0;
    int ret = ::recv(m_socketd, &val, sizeof(int32_t), MSG_PEEK);
    if (ret == static_cast<int>(sizeof(int32_t)))
    {
        ret = ::recv(m_socketd, &val, sizeof(int32_t), MSG_DONTWAIT);
        if (ret == static_cast<int>(sizeof(int32_t)))
        {
            *value = val;
        }
    }

    return ret;
}

int Socket::read(uint8_t* data, int size)
{
    return ::recv(m_socketd, data, size, MSG_DONTWAIT);
}

std::vector<uint8_t> Socket::read() const
{
    const uint32_t kMaxBufferLength = 1024;
    uint8_t buffer[kMaxBufferLength] = {0};
    std::vector<uint8_t> data;

    int bytes_read = ::recv(m_socketd, buffer, kMaxBufferLength, 0);
    if (bytes_read == -1)
    {
        LDD_LOGE(LOG_CLASSNAME, "[m_socketd:%d] ::recv() returns -1", m_socketd);
    }
    else
    {
        data.reserve(bytes_read);
        std::copy(buffer, buffer + bytes_read, std::back_inserter(data));

        while(bytes_read == kMaxBufferLength)
        {
            bytes_read = ::recv(m_socketd, buffer, kMaxBufferLength, MSG_DONTWAIT);
            if (bytes_read == -1)
            {
                LDD_LOGE(LOG_CLASSNAME, "[m_socketd:%d] ::recv() returns -1", m_socketd);
            }
            else
            {
                std::copy(buffer, buffer + bytes_read, std::back_inserter(data));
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
    data.reserve(bytes_read);
    std::copy(buffer, buffer + bytes_read, std::back_inserter(data));

    while(bytes_read == kMaxBufferLength)
    {
        bytes_read = ::recv(m_socketd, buffer, kMaxBufferLength, MSG_DONTWAIT);
        std::copy(buffer, buffer + bytes_read, std::back_inserter(data));
    }
    return data;
}

int Socket::write(const std::vector<uint8_t> & data)
{
    return ::send(m_socketd, data.data(), data.size(), MSG_NOSIGNAL);
}

int Socket::write(const uint8_t* data, int size)
{
    return ::send(m_socketd, data, size, MSG_NOSIGNAL);
}

int Socket::getFileDescriptor() const
{
    return m_socketd;
}

bool Socket::valid() const
{
    return m_socketd != INVALID_SOCKET;
}

} // logdogexloggerd
} // ahu
} // mitsubishielectric
