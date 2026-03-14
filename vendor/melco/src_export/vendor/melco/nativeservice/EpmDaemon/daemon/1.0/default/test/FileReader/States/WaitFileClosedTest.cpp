/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitFileClosed.h"

#include "FdrFsmContext.h"
#include "MockEndpointFileService.h"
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
using ::testing::ReturnRef;
using ::testing::Test;

class WaitFileClosedTest : public Test {
public:
    WaitFileClosedTest()
        : mWaitFileClosed{mMockFdrStateMachine}
    {
    }

protected:
    NiceMock<MockEndpointFileService> mMockEndpointFileService;
    NiceMock<MockFdrStateMachine> mMockFdrStateMachine;
    FdrFsmContext mFdrFsmContext;

    WaitFileClosed mWaitFileClosed;
};

TEST_F(WaitFileClosedTest, getName) { EXPECT_EQ(mWaitFileClosed.getName(), "WaitFileClosed"); }

TEST_F(WaitFileClosedTest, onClose)
{
    EXPECT_CALL(mMockFdrStateMachine, transitionTo(FdrStateId::NormalOperation)).Times(1);

    mWaitFileClosed.onClose(0xAA, EFileOperationStatus::OK);
}

TEST_F(WaitFileClosedTest, onTimeout)
{
    EXPECT_CALL(mMockFdrStateMachine, transitionTo(FdrStateId::NormalOperation)).Times(1);

    mWaitFileClosed.onTimeout(0xAA);
}

TEST_F(WaitFileClosedTest, stopReading)
{
    EXPECT_CALL(mMockFdrStateMachine, transitionTo(FdrStateId::CloseFileImmediateClose)).Times(1);

    mWaitFileClosed.stopReading();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
