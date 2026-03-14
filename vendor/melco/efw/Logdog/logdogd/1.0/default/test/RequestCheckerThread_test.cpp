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

#include "RequestCheckerThread.h"

#include "stdio_mock.h"

namespace
{

using mitsubishielectric::ahu::logdogd::V1_0::implementation::RequestChecker;
using mitsubishielectric::ahu::logdogdaemon::RequestCheckerThread;

/* ************************* Stdio mock ************************************* */

uint8_t stdio_fwrite_fail = 1;

size_t mock_stdio_fwrite(const void* ptr, size_t size, size_t count, FILE* stream)
{
    if (!stdio_fwrite_fail)
    {
        return 1;
    }
    else
    {
        return 0;
    }
}

uint8_t stdio_fopen_fail = 1;
FILE stdio_file_obj;

FILE* mock_stdio_fopen(const char* filename, const char* mode)
{
    if (!stdio_fopen_fail)
    {
        return &stdio_file_obj;
    }
    else
    {
        return NULL;
    }
}

uint8_t stdio_fclose_fail = 1;

int mock_stdio_fclose(FILE* stream)
{
    if (!stdio_fclose_fail)
    {
        return 0;
    }
    else
    {
        return std::char_traits<char>::eof();
    }
}

/* ************************************************************************** */

RequestCheckerThread* obj = nullptr;

class RequestCheckerThreadTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
        // set custom logic for system functions
        stdio_mock_fopen_set(&mock_stdio_fopen);
        stdio_mock_fwrite_set(&mock_stdio_fwrite);
        stdio_mock_fclose_set(&mock_stdio_fclose);
    }

    void TearDown() override
    {
        // revert system functions to default
        stdio_mock_fopen_set(nullptr);
        stdio_mock_fwrite_set(nullptr);
        stdio_mock_fclose_set(nullptr);
    }
};

TEST_F(RequestCheckerThreadTest, initializeAndStartThread)
{
    std::cerr << "RequestCheckerThreadTest_0" << std::endl;
    obj = new RequestCheckerThread();
    obj->threadStart();
    sleep(1);
}

TEST_F(RequestCheckerThreadTest, test)
{
    RequestChecker::setRequestScreenCaptureAdb(0);
    obj->threadRestart();
    sleep(1);

    RequestChecker::setRequestSnapshot(0, 0, 0, false, "str");
    obj->threadRestart();
    sleep(1);
}

TEST_F(RequestCheckerThreadTest, stopAndDeleteThread)
{
    obj->threadAbort();
    obj->threadJoin();
    delete obj;
    std::cerr << "RequestCheckerThreadTest_1" << std::endl;
}

} // namespace
