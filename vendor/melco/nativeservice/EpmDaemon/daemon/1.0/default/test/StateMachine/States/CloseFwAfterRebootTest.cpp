/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CloseFwAfterReboot.h"

#include "MockEndpointFileService.h"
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

class CloseFwAfterRebootTest : public Test {
public:
    CloseFwAfterRebootTest()
        : mCloseFwAfterReboot{mMockEpmdStateMachine, mMockEndpointFileService}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    NiceMock<MockEndpointFileService> mMockEndpointFileService;
    CloseFwAfterReboot mCloseFwAfterReboot;
};

TEST_F(CloseFwAfterRebootTest, getName)
{
    EXPECT_EQ(mCloseFwAfterReboot.getName(), "CloseFwAfterReboot");
}

TEST_F(CloseFwAfterRebootTest, onEnter)
{
    constexpr uint16_t testFileHandle = 0xFF;
    ON_CALL(mMockEpmdFsmContext, getCurrentFileHandle()).WillByDefault(Return(testFileHandle));

    EXPECT_CALL(mMockEndpointFileService, close(testFileHandle)).Times(1);

    mCloseFwAfterReboot.onEnter();
}

TEST_F(CloseFwAfterRebootTest, onClose_fileOperationStatus_OK)
{
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::OpenCfgAfterReboot));

    mCloseFwAfterReboot.onClose(0, EFileOperationStatus::OK);
}

TEST_F(CloseFwAfterRebootTest, onClose_fileOperationStatus_not_OK)
{
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckVersionAfterRebootError))
        .Times(1);

    mCloseFwAfterReboot.onClose(0, EFileOperationStatus::FATAL_ERROR);
}

TEST_F(CloseFwAfterRebootTest, onTimeout)
{
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckVersionAfterRebootTimeout))
        .Times(1);

    mCloseFwAfterReboot.onTimeout(0);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
