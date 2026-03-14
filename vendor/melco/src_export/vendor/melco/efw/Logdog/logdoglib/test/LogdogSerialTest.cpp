/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "gtest/gtest.h"
#include <cstdarg>
#include "LogdogSerial.h"
#include "logdogcyclic.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdoglib {

TEST(LogdogSerialTest, RACSW54_UT_01) {
    set_Ret(RETURN_TRUE);
    int res = __android_logdog_ext_write(11, 2, "fmt", "text");
    EXPECT_EQ(res, 0);
}

TEST(LogdogSerialTest, RACSW54_UT_02) {
    set_Ret(RETURN_TRUE);
    int res = __android_logdog_ext_write(-1, 2, "fmt", "text");
    EXPECT_EQ(res, -1);
}

TEST(LogdogSerialTest, RACSW54_UT_03) {
    int res = __android_logdog_ext_write(5, 2, "fmt", "text");
    EXPECT_EQ(res, -1);
}

TEST(LogdogSerialTest, RACSW54_UT_04) {
    int res = __android_logdog_ext_write(0, 2, "fmt", "text");
    EXPECT_EQ(res, 0);
}

TEST(LogdogSerialTest, RACSW54_UT_05) {
    set_Ret(RETURN_FALSE_INIT);
    int res = __android_logdog_ext_write(1, 2, "fmt", "text");
    EXPECT_EQ(res, -1);
    set_Ret(RETURN_TRUE);
}

TEST(LogdogSerialTest, RACSW54_UT_06) {
    set_Ret(RETURN_FALSE_WRITE);
    int res = __android_logdog_ext_write(1, 2, "fmt", "text");
    EXPECT_EQ(res, -1);
    set_Ret(RETURN_TRUE);
}

}
}
}
