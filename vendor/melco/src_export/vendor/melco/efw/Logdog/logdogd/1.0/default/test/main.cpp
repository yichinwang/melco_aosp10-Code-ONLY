/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#ifdef private
#undef private
#endif
#include "gmock/gmock.h"
#include <gtest/gtest.h>
#define private public

#include <iostream>

#include "stdio_mock.h"

/* ************************* Stdio mock ************************************* */

extern "C" FILE* __real_popen(const char *command, const char *type);
uint8_t stdio_popen_fail = 0;

FILE* mock_stdio_popen(const char *command, const char *type)
{
    if (!stdio_popen_fail)
    {
        return __real_popen(command, type);
    }
    else
    {
        return NULL;
    }
}

extern "C" int __real_pclose(FILE *stream);
uint8_t stdio_pclose_fail = 0;

int mock_stdio_pclose(FILE *stream)
{
    if (!stdio_popen_fail)
    {
        return __real_pclose(stream);
    }
    else
    {
        return 0;
    }
}

/* ************************************************************************** */

extern "C" void __gcov_flush();

int main(int argc, char *argv[])
{
    testing::InitGoogleTest(&argc, argv);

    // Suppress the pipe streams (to avoid "sh: not found" msg)
    stdio_mock_popen_set(&mock_stdio_popen);
    stdio_mock_pclose_set(&mock_stdio_pclose);
    stdio_popen_fail = 1;
    stdio_pclose_fail = 1;

    //::testing::GTEST_FLAG(filter) = "KmsgLogWriteThreadtest.*";
    int ret = RUN_ALL_TESTS();

    // Revert to default behaviour
    stdio_popen_fail = 0;
    stdio_pclose_fail = 0;
    stdio_mock_popen_set(nullptr);
    stdio_mock_pclose_set(nullptr);

    __gcov_flush();

    return ret;
}
