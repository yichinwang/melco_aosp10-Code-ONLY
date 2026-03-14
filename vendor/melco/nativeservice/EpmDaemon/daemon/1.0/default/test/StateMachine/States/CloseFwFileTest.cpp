/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CloseFwFile.h"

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

class CloseFwFileTest : public Test {
public:
    CloseFwFileTest()
        : mCloseFwFile{mMockEpmdStateMachine, mMockEndpointFileService}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    NiceMock<MockEndpointFileService> mMockEndpointFileService;
    CloseFwFile mCloseFwFile;
};

TEST_F(CloseFwFileTest, getName) { EXPECT_EQ(mCloseFwFile.getName(), "CloseFwFile"); }

TEST_F(CloseFwFileTest, onEnter)
{
    constexpr uint16_t testFileHandle = 0xFF;
    ON_CALL(mMockEpmdFsmContext, getCurrentFileHandle()).WillByDefault(Return(testFileHandle));

    EXPECT_CALL(mMockEndpointFileService, close(testFileHandle)).Times(1);

    mCloseFwFile.onEnter();
}

TEST_F(CloseFwFileTest, onClose_fileOperationStatus_OK)
{
    EXPECT_CALL(mMockEpmdFsmContext, setCurrentFileHandle(INVALID_HANDLE));
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::OpenCfgFile)).Times(1);

    mCloseFwFile.onClose(0, EFileOperationStatus::OK);
}

TEST_F(CloseFwFileTest, onClose_fileOperationStatus_not_OK)
{
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckVersionError)).Times(1);

    mCloseFwFile.onClose(0, EFileOperationStatus::FATAL_ERROR);
}

TEST_F(CloseFwFileTest, onTimeout)
{
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckVersionTimeout)).Times(1);

    mCloseFwFile.onTimeout(0);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
