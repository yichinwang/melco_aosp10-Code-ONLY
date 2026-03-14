/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "stdlib_mock.h"

static stdlib_mock_malloc_t stdlib_mock_malloc = nullptr;
/* Provide custom behaviour for function (pass nullptr to revert to default) */
void stdlib_mock_malloc_set(stdlib_mock_malloc_t stdlib_mock_malloc_)
{
    stdlib_mock_malloc = stdlib_mock_malloc_;
}

extern "C" void* __real_malloc(size_t size);
extern "C" void* __wrap_malloc(size_t size)
{
    if (stdlib_mock_malloc != nullptr)
    {
        return stdlib_mock_malloc(size);
    }
    else
    {
        return __real_malloc(size);
    }
}
