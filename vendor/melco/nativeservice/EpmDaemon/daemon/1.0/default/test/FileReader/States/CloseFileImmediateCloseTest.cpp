/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CloseFileImmediateClose.h"

#include "MockFdrStateMachine.h"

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

class CloseFileImmediateCloseTest : public Test {
public:
    CloseFileImmediateCloseTest()
        : mCloseFileImmediateClose{mMockFdrStateMachine}
    {
    }

protected:
    static const uint16_t handle = 0xAA;
    static const EFileOperationStatus status = EFileOperationStatus::OK;

    NiceMock<MockFdrStateMachine> mMockFdrStateMachine;

    CloseFileImmediateClose mCloseFileImmediateClose;
};

TEST_F(CloseFileImmediateCloseTest, getName)
{
    EXPECT_EQ(mCloseFileImmediateClose.getName(), "CloseFileImmediateClose");
}

TEST_F(CloseFileImmediateCloseTest, onClose)
{
    EXPECT_CALL(mMockFdrStateMachine, transitionTo(FdrStateId::NotifyCloseResult)).Times(1);

    mCloseFileImmediateClose.onClose(handle, status);
}

TEST_F(CloseFileImmediateCloseTest, onTimeout)
{
    EXPECT_CALL(mMockFdrStateMachine, transitionTo(FdrStateId::NotifyCloseResult)).Times(1);

    mCloseFileImmediateClose.onTimeout(handle);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
