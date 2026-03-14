/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CloseCfgFile.h"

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

class CloseCfgFileTest : public Test {
public:
    CloseCfgFileTest()
        : mCloseCfgFile{mMockEpmdStateMachine, mMockEndpointFileService}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    NiceMock<MockEndpointFileService> mMockEndpointFileService;
    CloseCfgFile mCloseCfgFile;
};

TEST_F(CloseCfgFileTest, getName) { EXPECT_EQ(mCloseCfgFile.getName(), "CloseCfgFile"); }

TEST_F(CloseCfgFileTest, onEnter)
{
    constexpr uint16_t testFileHandle = 0xFF;
    ON_CALL(mMockEpmdFsmContext, getCurrentFileHandle()).WillByDefault(Return(testFileHandle));

    EXPECT_CALL(mMockEndpointFileService, close(testFileHandle)).Times(1);

    mCloseCfgFile.onEnter();
}

TEST_F(CloseCfgFileTest, onClose_fileOperationStatus_OK)
{
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckUpdateRequired)).Times(1);

    mCloseCfgFile.onClose(0, EFileOperationStatus::OK);
}

TEST_F(CloseCfgFileTest, onClose_fileOperationStatus_not_OK)
{
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckVersionError)).Times(1);

    mCloseCfgFile.onClose(0, EFileOperationStatus::FATAL_ERROR);
}

TEST_F(CloseCfgFileTest, onTimeout)
{
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckVersionTimeout)).Times(1);

    mCloseCfgFile.onTimeout(0);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
