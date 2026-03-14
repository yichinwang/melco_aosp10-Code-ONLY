/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "NotifyUpdateResult.h"

#include "MockEpmdFsmContext.h"
#include "MockEpmdStateMachine.h"
#include "MockResultNotifier.h"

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

using ::testing::NiceMock;
using ::testing::Test;

class NotifyUpdateResultTest : public Test {
public:
    NotifyUpdateResultTest()
        : mNotifyUpdateResult{mMockEpmdStateMachine, mMockResultNotifier}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    NiceMock<MockResultNotifier> mMockResultNotifier;
    NotifyUpdateResult mNotifyUpdateResult;
};

TEST_F(NotifyUpdateResultTest, getName)
{
    EXPECT_EQ(mNotifyUpdateResult.getName(), "NotifyUpdateResult");
}

TEST_F(NotifyUpdateResultTest, onEnter)
{
    EXPECT_CALL(mMockResultNotifier, onUpdateResult(EUpdateResult::NO_ERROR)).Times(1);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::NormalOperation)).Times(1);

    mNotifyUpdateResult.onEnter();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
