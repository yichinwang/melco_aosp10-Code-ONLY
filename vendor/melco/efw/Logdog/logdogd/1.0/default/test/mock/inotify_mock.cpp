/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include <stdio.h>
#include <string.h>

#include "inotify_mock.h"

static inotify_mock_init_t inotify_mock_init = nullptr;
static inotify_mock_add_watch_t inotify_mock_add_watch = nullptr;

/* Provide custom behaviour for function (pass nullptr to revert to default) */
void inotify_mock_init_set(inotify_mock_init_t mock_foo)
{
    inotify_mock_init = mock_foo;
}

/* Provide custom behaviour for function (pass nullptr to revert to default) */
void inotify_mock_add_watch_set(inotify_mock_add_watch_t mock_foo)
{
    inotify_mock_add_watch = mock_foo;
}

extern "C" int __real_inotify_init();

extern "C" int __wrap_inotify_init()
{
    if (inotify_mock_init != nullptr)
    {
        return inotify_mock_init();
    }
    else
    {
        return __real_inotify_init();
    }
}

extern "C" int __real_inotify_add_watch();

extern "C" int __wrap_inotify_add_watch()
{
    if (inotify_mock_add_watch != nullptr)
    {
        return inotify_mock_add_watch();
    }
    else
    {
        return __real_inotify_add_watch();
    }
}
