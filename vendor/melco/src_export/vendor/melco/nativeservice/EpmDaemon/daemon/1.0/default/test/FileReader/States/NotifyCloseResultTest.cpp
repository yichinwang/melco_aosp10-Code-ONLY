/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "NotifyCloseResult.h"

#include "MockFdrStateMachine.h"
#include "MockFileCloseListener.h"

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

class NotifyCloseResultTest : public Test {
public:
    NotifyCloseResultTest()
        : mNotifyCloseResult{mMockFdrStateMachine, mMockFileCloseListener}
    {
    }

protected:
    NiceMock<MockFdrStateMachine> mMockFdrStateMachine;
    NiceMock<MockFileCloseListener> mMockFileCloseListener;

    NotifyCloseResult mNotifyCloseResult;
};

TEST_F(NotifyCloseResultTest, getName)
{
    EXPECT_EQ(mNotifyCloseResult.getName(), "NotifyCloseResult");
}

TEST_F(NotifyCloseResultTest, onEnter)
{
    EXPECT_CALL(mMockFileCloseListener, onFileClosed()).Times(1);
    EXPECT_CALL(mMockFdrStateMachine, transitionTo(FdrStateId::NormalOperation)).Times(1);

    mNotifyCloseResult.onEnter();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
