/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include <iostream>
#include <mutex>
#include <stdio.h>
#include <stdarg.h>

#include "fcntl_mock.h"

static fcntl_mock_open_t fcntl_mock_open = nullptr;

/* Provide custom behaviour for function (pass nullptr to revert to default) */
void fcntl_mock_open_set(fcntl_mock_open_t fcntl_mock_open_)
{
    fcntl_mock_open = fcntl_mock_open_;
}

extern "C" int __real_open(const char* pathname, int flags, ...);

extern "C" int __wrap_open(const char *pathname, int flags, ...)
{
    mode_t mode = 0;

    if ((flags & O_CREAT))
    {
        va_list ap;
        va_start(ap, flags);
        mode = va_arg(ap, mode_t);
        va_end(ap);
    }

    if (fcntl_mock_open != nullptr)
    {
        return fcntl_mock_open(pathname, flags, mode);
    }
    else
    {
        return __real_open(pathname, flags, mode);
    }
}
