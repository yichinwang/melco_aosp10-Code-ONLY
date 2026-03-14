/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfiguredSelfReboot.h"
#include "MockConfigStateMachine.h"
#include "MockISelfRebootRequester.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::NiceMock;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class ConfiguredSelfRebootTest : public ::testing::Test {
public:
    ConfiguredSelfRebootTest()
        : mConfiguredSelfReboot{mMockConfigStateMachine, mMockISelfRebootRequester}
    {
    }

    NiceMock<MockConfigStateMachine> mMockConfigStateMachine;
    NiceMock<MockISelfRebootRequester> mMockISelfRebootRequester;

    ConfiguredSelfReboot mConfiguredSelfReboot;
};

TEST_F(ConfiguredSelfRebootTest, requestSelfReboot_test)
{
    EXPECT_CALL(mMockISelfRebootRequester, requestSelfReboot()).Times(1);
    mConfiguredSelfReboot.enter();
}

TEST_F(ConfiguredSelfRebootTest, getName_test)
{
    EXPECT_EQ(mConfiguredSelfReboot.getName(), std::string("ConfiguredSelfReboot"));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
