/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InvalidConfig.h"
#include "MockStartupStateMachine.h"
#include "MockVpdClient.h"
#include "StartupStatesFactory.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::Eq;
using ::testing::NiceMock;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class InvalidConfigTest : public ::testing::Test {
protected:
    InvalidConfigTest()
        : mInvalidConfig{mMockStartupStateMachine, mVpdClient}
    {
    }
    ~InvalidConfigTest() override;

    NiceMock<MockStartupStateMachine> mMockStartupStateMachine;
    NiceMock<MockVpdClient> mVpdClient;

    InvalidConfig mInvalidConfig;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
InvalidConfigTest::~InvalidConfigTest() {}

TEST_F(InvalidConfigTest, the_state_must_return_its_state_name)
{
    const std::string expectedStateName{"InvalidConfig"};
    EXPECT_THAT(mInvalidConfig.getName(), Eq(expectedStateName));
}

TEST_F(InvalidConfigTest,
       must_notify_VPD_that_Info_Daemon_is_ready_to_be_stopped_in_onAppStop_method)
{
    EXPECT_CALL(mVpdClient, stopProcessingComplete()).Times(1);
    mInvalidConfig.onAppStop();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
