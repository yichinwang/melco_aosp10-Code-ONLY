/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include <stdio.h>

#include "poll_mock.h"

static poll_mock_poll_t poll_mock_poll = nullptr;

/* Provide custom behaviour for function (pass nullptr to revert to default) */
void poll_mock_poll_set(poll_mock_poll_t mock_foo)
{
    poll_mock_poll = mock_foo;
}

extern "C" int __real_poll(struct pollfd fds[], nfds_t nfds, int timeout);

extern "C" int __wrap_poll(struct pollfd fds[], nfds_t nfds, int timeout)
{
    if (poll_mock_poll != nullptr)
    {
        return poll_mock_poll(fds, nfds, timeout);
    }
    else
    {
        return __real_poll(fds, nfds, timeout);
    }
}
