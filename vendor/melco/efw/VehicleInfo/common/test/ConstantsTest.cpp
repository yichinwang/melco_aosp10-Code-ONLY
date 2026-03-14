/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <VimConstants.h>

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace common {

using namespace testing;

class ConstantsTest : public Test {
protected:
    void SetUp() override {}
    void TearDown() override {}
};

TEST_F(ConstantsTest, TestSocketFileName) { ASSERT_EQ(VIM_SOCKET_FILE, "vehicleinfo"); }

}  // namespace common
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
