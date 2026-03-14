/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "OpenFwAfterReboot.h"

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

class OpenFwAfterRebootTest : public Test {
public:
    OpenFwAfterRebootTest()
        : mOpenFwAfterReboot{mMockEpmdStateMachine, mMockEndpointFileService}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    NiceMock<MockEndpointFileService> mMockEndpointFileService;
    OpenFwAfterReboot mOpenFwAfterReboot;
};

TEST_F(OpenFwAfterRebootTest, getName)
{
    EXPECT_EQ(mOpenFwAfterReboot.getName(), "OpenFwAfterReboot");
}

TEST_F(OpenFwAfterRebootTest, onEnter)
{
    EXPECT_CALL(mMockEndpointFileService, open(FW_FILE_PATH)).Times(1);

    mOpenFwAfterReboot.onEnter();
}

TEST_F(OpenFwAfterRebootTest, onOpen_fileOperationStatus_OK_correctPath)
{
    const uint16_t testHandle = 0x0001;
    const std::string fwFilePath = "/bin/firmware.bin";

    EXPECT_CALL(mMockEpmdFsmContext, setCurrentFileHandle(testHandle));
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckFwAfterReboot)).Times(1);

    mOpenFwAfterReboot.onOpen(fwFilePath, EFileOperationStatus::OK, testHandle);
}

TEST_F(OpenFwAfterRebootTest, onOpen_fileOperationStatus_not_OK_correctPath)
{
    const std::string fwFilePath = "/bin/firmware.bin";

    EXPECT_CALL(mMockEpmdFsmContext, setCurrentFileHandle(_)).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckVersionAfterRebootError))
        .Times(1);

    mOpenFwAfterReboot.onOpen(fwFilePath, EFileOperationStatus::FATAL_ERROR, 0x0001);
}

TEST_F(OpenFwAfterRebootTest, onOpen_fileOperationStatus_wrongPath)
{
    const std::string fwFilePath = "/bin/wrongPath.bin";

    EXPECT_CALL(mMockEpmdFsmContext, setCurrentFileHandle(_)).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(_)).Times(0);

    mOpenFwAfterReboot.onOpen(fwFilePath, EFileOperationStatus::OK, 0x0001);
}

TEST_F(OpenFwAfterRebootTest, onOpenTimeout)
{
    const std::string fwFilePath = "/bin/firmware.bin";

    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckVersionAfterRebootTimeout))
        .Times(1);

    mOpenFwAfterReboot.onOpenTimeout(fwFilePath);
}
TEST_F(OpenFwAfterRebootTest, onOpenTimeout_wrongPath)
{
    const std::string fwFilePath = "/bin/wrongPath.bin";

    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(_)).Times(0);

    mOpenFwAfterReboot.onOpenTimeout(fwFilePath);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
