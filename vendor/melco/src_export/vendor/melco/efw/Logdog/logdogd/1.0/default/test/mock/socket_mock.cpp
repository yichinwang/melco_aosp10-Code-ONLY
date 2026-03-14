/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "socket_mock.h"
#include <stdio.h>

static socket_mock_socket_t socket_mock_socket = nullptr;
/* Provide custom behaviour for function (pass nullptr to revert to default) */
void socket_mock_socket_set(socket_mock_socket_t mock_foo)
{
    socket_mock_socket = mock_foo;
}

static socket_mock_recv_t socket_mock_recv = nullptr;
/* Provide custom behaviour for function (pass nullptr to revert to default) */
void socket_mock_recv_set(socket_mock_recv_t mock_foo)
{
    socket_mock_recv = mock_foo;
}

static socket_mock_send_t socket_mock_send = nullptr;
/* Provide custom behaviour for function (pass nullptr to revert to default) */
void socket_mock_send_set(socket_mock_send_t mock_foo)
{
    socket_mock_send = mock_foo;
}

extern "C" ssize_t __real_send(int sockfd, const void* buf, size_t len,
    int flags);

extern "C" ssize_t __wrap_send(int sockfd, const void* buf, size_t len,
  int flags)
{
    if (socket_mock_send != nullptr)
    {
        return socket_mock_send(sockfd, buf, len, flags);
    }
    else
    {
        return __real_send(sockfd, buf, len, flags);
    }
}

extern "C" ssize_t __real_recv(int sockfd, void* buf, size_t len, int flags);

extern "C" ssize_t __wrap_recv(int sockfd, void* buf, size_t len, int flags)
{
    if (socket_mock_recv != nullptr)
    {
        return socket_mock_recv(sockfd, buf, len, flags);
    }
    else
    {
        return __real_recv(sockfd, buf, len, flags);
    }
}

extern "C" int __real_socket(int domain, int type, int protocol);

extern "C" int __wrap_socket(int domain, int type, int protocol)
{
    if (socket_mock_socket != nullptr)
    {
        return socket_mock_socket(domain, type, protocol);
    }
    else
    {
        return __real_socket(domain, type, protocol);
    }
}
