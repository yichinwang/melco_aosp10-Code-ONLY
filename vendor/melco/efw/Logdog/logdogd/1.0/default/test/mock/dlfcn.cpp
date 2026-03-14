/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include <stdio.h>
#include <stdlib.h>

#include "dlfcn_mock.h"

static dlfcn_mock_dlopen_t dlfcn_mock_dlopen = nullptr;
/* Provide custom behaviour for function (pass nullptr to revert to default) */
void dlfcn_mock_dlopen_set(dlfcn_mock_dlopen_t mock_foo)
{
    dlfcn_mock_dlopen = mock_foo;
}

static dlfcn_mock_dlerror_t dlfcn_mock_dlerror = nullptr;
/* Provide custom behaviour for function (pass nullptr to revert to default) */
void dlfcn_mock_dlerror_set(dlfcn_mock_dlerror_t mock_foo)
{
    dlfcn_mock_dlerror = mock_foo;
}

static dlfcn_mock_dlsym_t dlfcn_mock_dlsym = nullptr;
/* Provide custom behaviour for function (pass nullptr to revert to default) */
void dlfcn_mock_dlsym_set(dlfcn_mock_dlsym_t mock_foo)
{
    dlfcn_mock_dlsym = mock_foo;
}

static dlfcn_mock_dlclose_t dlfcn_mock_dlclose = nullptr;
/* Provide custom behaviour for function (pass nullptr to revert to default) */
void dlfcn_mock_dlclose_set(dlfcn_mock_dlclose_t mock_foo)
{
    dlfcn_mock_dlclose = mock_foo;
}

extern "C" void* dlopen(const char* file, int mode)
{
    if (dlfcn_mock_dlopen != nullptr)
    {
        return dlfcn_mock_dlopen(file, mode);
    }

    return NULL;
}

extern "C" char* dlerror(void)
{
    if (dlfcn_mock_dlerror != nullptr)
    {
        return dlfcn_mock_dlerror();
    }

    return NULL;
}

extern "C" void* dlsym(void* handle, const char* name)
{
    if (dlfcn_mock_dlsym != nullptr)
    {
        return dlfcn_mock_dlsym(handle, name);
    }

    return NULL;
}

extern "C" int dlclose(void* handle)
{
    if (dlfcn_mock_dlclose != nullptr)
    {
        return dlfcn_mock_dlclose(handle);
    }

    return 0;
}
