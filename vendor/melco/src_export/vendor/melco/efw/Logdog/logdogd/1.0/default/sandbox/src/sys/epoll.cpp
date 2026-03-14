/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <stdio.h>
#include <string.h>
#include <string>
#include <sys/epoll.h>
#include <flags.h>

extern "C" int __real_epoll_wait(int epfd, struct epoll_event *events, int maxevents, int timeout);

extern "C" int __wrap_epoll_wait(int epfd, struct epoll_event *events, int maxevents, int timeout)
{
    if (epfd == Flags::epollFdStorage)
    {
        //printf("__wrap_epoll_wait epfd = %d\n", epfd);
        if (Flags::shouldWakeUp)
        {
            events[0].events = EPOLLIN;
            Flags::shouldWakeUp = false;
            //printf("Waking up Fd [%d]\n", Flags::epollFdStorage);
            return 1;
        }
    }
    return __real_epoll_wait(epfd, events, maxevents, timeout);
}

extern "C" int __real_epoll_ctl(int epfd, int op, int fd, struct epoll_event *event);

extern "C" int __wrap_epoll_ctl(int epfd, int op, int fd, struct epoll_event *event)
{
    if (fd == Flags::fdStorage)
    {
        Flags::epollFdStorage = epfd;
        //printf("__wrap_epoll_ctl epfd = %d  fd = %d  epollFdStorage = %d\n", epfd, fd, Flags::epollFdStorage);
    }
    return __real_epoll_ctl(epfd, op, fd, event);
}
