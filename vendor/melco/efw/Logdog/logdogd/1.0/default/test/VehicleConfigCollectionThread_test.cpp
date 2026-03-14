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

#include "VehicleConfigCollectionThread.h"

#include "cutils/properties.h"

#include "stdio_mock.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::VehicleConfigCollectionThread;

/* ************************* Stdio mock ************************************* */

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

/* ************************************************************************** */

VehicleConfigCollectionThread* obj = nullptr;

TEST(VehicleConfigCollectionThreadTest, execVehicleConfigCollection)
{
    std::cerr << "VehicleConfigCollectionThreadTest_0" << std::endl;
    stdio_mock_fopen_set(&mock_stdio_fopen);
    stdio_mock_fwrite_set(&mock_stdio_fwrite);
    stdio_mock_fclose_set(&mock_stdio_fclose);

    obj = new VehicleConfigCollectionThread("dirPath", 100);
    property_set("vendor.vcd", "running");
    obj->threadStart();
    sleep(1);

    obj->threadAbort();
    obj->threadJoin();
    // delete obj;

    stdio_mock_fopen_set(nullptr);
    stdio_mock_fwrite_set(nullptr);
    stdio_mock_fclose_set(nullptr);
    std::cerr << "VehicleConfigCollectionThreadTest_1" << std::endl;
}

} // namespace
