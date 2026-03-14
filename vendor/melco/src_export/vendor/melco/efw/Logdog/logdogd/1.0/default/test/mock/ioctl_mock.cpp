/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include <stdio.h>

#include "ioctl_mock.h"

static ioctl_mock_ioctl_t ioctl_mock_ioctl = nullptr;

/* Provide custom behaviour for function (pass nullptr to revert to default) */
void ioctl_mock_ioctl_set(ioctl_mock_ioctl_t mock_foo)
{
    ioctl_mock_ioctl = mock_foo;
}

extern "C" int __real_ioctl(int fd, unsigned long request);

extern "C" int __wrap_ioctl(int fd, unsigned long request)
{
    if (ioctl_mock_ioctl != nullptr)
    {
        return ioctl_mock_ioctl(fd, request);
    }
    else
    {
        return __real_ioctl(fd, request);
    }
}
