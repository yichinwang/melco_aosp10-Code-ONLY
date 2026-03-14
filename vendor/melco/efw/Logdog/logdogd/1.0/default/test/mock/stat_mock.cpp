/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include <stdio.h>
#include <string.h>

#include "CheckInsertExtDevThread.h"
#include "stat_mock.h"

#include "CheckSanityResetThread.h"
#include "ConfigFileManager.h"

// stat_mock_stat_t stat_mock_stat = nullptr;

/* Provide custom behaviour for function (pass nullptr to revert to default) */
void stat_mock_stat_set(stat_mock_stat_t stat_stat_foo)
{
    // stat_mock_stat = stat_stat_foo;
    __mock_stat = stat_stat_foo;
}

// extern "C" int __real_stat(const char *path, struct stat *buf);
//
// extern "C" int __wrap_stat(const char *path, struct stat *buf)
// {
//   if (stat_mock_stat != nullptr)
//   {
//     return stat_mock_stat(path, buf);
//   }
//   else
//   {
//     return __real_stat(path, buf);
//   }
// }
