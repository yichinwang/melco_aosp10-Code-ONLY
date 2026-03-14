/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigCheck.h"
#include "MockConfigValidityChecker.h"
#include "MockIStartupState.h"
#include "MockStartupStateMachine.h"
#include "MockStartupStatesFactory.h"
#include "StartupStateId.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::ByMove;
using ::testing::Eq;
using ::testing::NiceMock;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class ConfigCheckTest : public ::testing::Test {
protected:
    ConfigCheckTest()
        : mMockInitiatingInfoDataReceive{std::make_unique<NiceMock<MockIStartupState>>()}
        , mInitiatingInfoDataReceive{mMockInitiatingInfoDataReceive.get()}
        , mMockInvalidConfig{std::make_unique<NiceMock<MockIStartupState>>()}
        , mInvalidConfig{mMockInvalidConfig.get()}
        , mConfigCheck{mMockStartupStateMachine, mStartupStatesFactory, mMockConfigValidityChecker}
    {
        ON_CALL(mStartupStatesFactory, makeStartupState(StartupStateId::InitiatingInfoDataReceive))
            .WillByDefault(Return(ByMove(std::move(mMockInitiatingInfoDataReceive))));

        ON_CALL(mStartupStatesFactory, makeStartupState(StartupStateId::InvalidConfig))
            .WillByDefault(Return(ByMove(std::move(mMockInvalidConfig))));
    }
    ~ConfigCheckTest() override;

    std::unique_ptr<MockIStartupState> mMockInitiatingInfoDataReceive;
    MockIStartupState* const mInitiatingInfoDataReceive;
    std::unique_ptr<MockIStartupState> mMockInvalidConfig;
    MockIStartupState* const mInvalidConfig;

    NiceMock<MockStartupStateMachine> mMockStartupStateMachine;
    NiceMock<MockStartupStatesFactory> mStartupStatesFactory;

    NiceMock<MockConfigValidityChecker> mMockConfigValidityChecker;

    ConfigCheck mConfigCheck;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
ConfigCheckTest::~ConfigCheckTest() {}

TEST_F(ConfigCheckTest, the_state_must_return_its_state_name)
{
    const std::string expectedStateName{"ConfigCheck"};
    EXPECT_THAT(mConfigCheck.getName(), Eq(expectedStateName));
}

TEST_F(ConfigCheckTest, state_must_be_set_to_InitiatingInfoDataReceive_if_config_is_valid)
{
    ON_CALL(mMockConfigValidityChecker, isValid()).WillByDefault(Return(true));
    EXPECT_CALL(mMockStartupStateMachine, doSetState(Eq(mInitiatingInfoDataReceive))).Times(1);
    mConfigCheck.enter();
}

TEST_F(ConfigCheckTest, state_must_be_set_to_InvalidConfig_if_config_is_invalid)
{
    ON_CALL(mMockConfigValidityChecker, isValid()).WillByDefault(Return(false));
    EXPECT_CALL(mMockStartupStateMachine, doSetState(Eq(mInvalidConfig))).Times(1);
    mConfigCheck.enter();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
