/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CloseFile.h"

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

class CloseFileTest : public Test {
public:
    CloseFileTest()
        : mCloseFile{mMockEpmdStateMachine, mMockEndpointFileService}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    NiceMock<MockEndpointFileService> mMockEndpointFileService;
    CloseFile mCloseFile;
};

TEST_F(CloseFileTest, getName) { EXPECT_EQ(mCloseFile.getName(), "CloseFile"); }

TEST_F(CloseFileTest, onEnter)
{
    constexpr uint16_t testFileHandle = 0xFF;
    ON_CALL(mMockEpmdFsmContext, getCurrentFileHandle()).WillByDefault(Return(testFileHandle));

    EXPECT_CALL(mMockEndpointFileService, close(testFileHandle)).Times(1);

    mCloseFile.onEnter();
}

TEST_F(CloseFileTest, onClose_fileOperationStatus_OK)
{
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckAllFilesUpdated));

    mCloseFile.onClose(0, EFileOperationStatus::OK);
}

TEST_F(CloseFileTest, onClose_fileOperationStatus_not_OK)
{
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::WriteOperationFailed)).Times(1);

    mCloseFile.onClose(0, EFileOperationStatus::FATAL_ERROR);
}

TEST_F(CloseFileTest, onTimeout)
{
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::WriteOperationTimeout)).Times(1);

    mCloseFile.onTimeout(0);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
