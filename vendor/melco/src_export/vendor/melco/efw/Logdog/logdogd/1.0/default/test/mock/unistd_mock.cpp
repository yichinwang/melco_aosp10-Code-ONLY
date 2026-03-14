/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "unistd_mock.h"

#include <iostream>
#include <stdio.h>
#include <string.h>

static unistd_mock_read_t unistd_mock_read = nullptr;

/* Provide custom behaviour for function (pass nullptr to revert to default) */
void unistd_mock_read_set(unistd_mock_read_t unistd_mock_read_)
{
    unistd_mock_read = unistd_mock_read_;
}

extern "C" int __real_read(int fildes, void* buf, size_t nbyte);

extern "C" int __wrap_read(int fildes, void* buf, size_t nbyte)
{
    if (unistd_mock_read != nullptr)
    {
        return unistd_mock_read(fildes, buf, nbyte);
    }
    else
    {
        return __real_read(fildes, buf, nbyte);
    }
}
