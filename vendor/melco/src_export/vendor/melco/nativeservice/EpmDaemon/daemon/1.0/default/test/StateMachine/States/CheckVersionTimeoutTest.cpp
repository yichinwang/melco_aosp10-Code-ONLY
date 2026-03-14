/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CheckVersionTimeout.h"

#include "MockEpmdFsmContext.h"
#include "MockEpmdStateMachine.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::ReturnRef;
using ::testing::Test;

class CheckVersionTimeoutTest : public Test {
public:
    CheckVersionTimeoutTest()
        : mCheckVersionTimeout{mMockEpmdStateMachine}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    CheckVersionTimeout mCheckVersionTimeout;
};

TEST_F(CheckVersionTimeoutTest, getName)
{
    EXPECT_EQ(mCheckVersionTimeout.getName(), "CheckVersionTimeout");
}

TEST_F(CheckVersionTimeoutTest, onEnter)
{
    EXPECT_CALL(mMockEpmdFsmContext, setNextState(EpmdStateId::OpenFwFile)).Times(1);
    EXPECT_CALL(mMockEpmdFsmContext, setUpdateResult(EUpdateResult::CHECK_VERSION_FAILED)).Times(1);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::HwResetAndRetry)).Times(1);

    mCheckVersionTimeout.onEnter();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
