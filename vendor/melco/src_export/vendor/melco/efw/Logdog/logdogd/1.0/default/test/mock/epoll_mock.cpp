/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include <stdio.h>
#include <string.h>

#include "epoll_mock.h"

static epoll_mock_create_t epoll_mock_create = nullptr;
/* Provide custom behaviour for function (pass nullptr to revert to default) */
void epoll_mock_create_set(epoll_mock_create_t epoll_create_foo)
{
    epoll_mock_create = epoll_create_foo;
}

static epoll_mock_ctl_t epoll_mock_ctl = nullptr;
/* Provide custom behaviour for function (pass nullptr to revert to default) */
void epoll_mock_ctl_set(epoll_mock_ctl_t epoll_ctl_foo)
{
    epoll_mock_ctl = epoll_ctl_foo;
}

static epoll_mock_wait_t epoll_mock_wait = nullptr;
/* Provide custom behaviour for function (pass nullptr to revert to default) */
void epoll_mock_wait_set(epoll_mock_wait_t epoll_wait_foo)
{
    epoll_mock_wait = epoll_wait_foo;
}

extern "C" int __real_epoll_create(int size);

extern "C" int __wrap_epoll_create(int size)
{
    if (epoll_mock_create != nullptr)
    {
        return epoll_mock_create(size);
    }
    else
    {
        return __real_epoll_create(size);
    }
}

extern "C" int __real_epoll_ctl(int epfd, int op, int fd,
    struct epoll_event* event);

extern "C" int __wrap_epoll_ctl(int epfd, int op, int fd,
  struct epoll_event* event)
{
    if (epoll_mock_ctl != nullptr)
    {
        return epoll_mock_ctl(epfd, op, fd, event);
    }
    else
    {
        return __real_epoll_ctl(epfd, op, fd, event);
    }
}

extern "C" int __real_epoll_wait(int epfd, struct epoll_event* events,
    int maxevents, int timeout);

extern "C" int __wrap_epoll_wait(int epfd, struct epoll_event* events,
  int maxevents,
    int timeout)
{
    if (epoll_mock_wait != nullptr)
    {
        return epoll_mock_wait(epfd, events, maxevents, timeout);
    }
    else
    {
        return __real_epoll_wait(epfd, events, maxevents, timeout);
    }
}
