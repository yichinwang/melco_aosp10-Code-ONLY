/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CheckVersionAfterRebootError.h"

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

class CheckVersionAfterRebootErrorTest : public Test {
public:
    CheckVersionAfterRebootErrorTest()
        : mCheckVersionAfterRebootError{mMockEpmdStateMachine}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    CheckVersionAfterRebootError mCheckVersionAfterRebootError;
};

TEST_F(CheckVersionAfterRebootErrorTest, getName)
{
    EXPECT_EQ(mCheckVersionAfterRebootError.getName(), "CheckVersionAfterRebootError");
}

TEST_F(CheckVersionAfterRebootErrorTest, onEnter)
{
    EXPECT_CALL(mMockEpmdFsmContext, setNextState(EpmdStateId::CheckUpdateRequired)).Times(1);
    EXPECT_CALL(mMockEpmdFsmContext, setUpdateResult(EUpdateResult::VERSION_IS_NOT_MATCH)).Times(1);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::SwRebootAndRetry)).Times(1);

    mCheckVersionAfterRebootError.onEnter();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
