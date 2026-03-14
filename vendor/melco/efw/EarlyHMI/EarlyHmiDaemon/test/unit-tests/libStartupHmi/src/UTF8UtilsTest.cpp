#include "UTF8Utils.h"
#include <cutils/properties.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace test {

TEST(libStartupHMI, testToUnichar)
{
    const char arr_1[] = {(char)0x80, 'a', 'b', 'c'};
    const char arr_2[] = {(char)0xF6, 'a', 'b', 'c'};
    const char arr_3[] = {(char)0xF4, 'a', 'b', 'c'};
    const char arr_4[] = {'a', 'b', 'c', 'd'};

    EXPECT_EQ((int)UTF8Utils::ToUnichar(arr_1), -1);
    EXPECT_EQ((int)UTF8Utils::ToUnichar(arr_2), -1);
    EXPECT_EQ((int)UTF8Utils::ToUnichar(arr_3), 0x1218A3);
    EXPECT_EQ((int)UTF8Utils::ToUnichar(arr_4), 0x61);
}

TEST(libStartupHMI, testNextUnichar_2_overloading)
{
    const char arr_1[] = {(char)0x80, 'a', 'b', 'c'};
    const char arr_2[] = {(char)0xF6, 'a', 'b', 'c'};
    const char arr_3[] = {(char)0xF4, 'a', 'b', 'c'};

    const char* ptr_1 = arr_1;
    const char* ptr_2 = arr_2;
    const char* ptr_3 = arr_3;
    const char* ptr_4 = "abcd";

    EXPECT_EQ((int)UTF8Utils::NextUnichar(&ptr_1), -1);
    EXPECT_EQ((int)UTF8Utils::NextUnichar(&ptr_2), -1);
    EXPECT_EQ((int)UTF8Utils::NextUnichar(&ptr_3), 0x1218A3);
    EXPECT_EQ((int)UTF8Utils::NextUnichar(&ptr_4), 0x61);
}

}  // namespace test
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
