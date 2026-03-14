/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "OpenCfgAfterReboot.h"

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

class OpenCfgAfterRebootTest : public Test {
public:
    OpenCfgAfterRebootTest()
        : mOpenCfgAfterReboot{mMockEpmdStateMachine, mMockEndpointFileService}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    NiceMock<MockEndpointFileService> mMockEndpointFileService;
    OpenCfgAfterReboot mOpenCfgAfterReboot;
};

TEST_F(OpenCfgAfterRebootTest, getName)
{
    EXPECT_EQ(mOpenCfgAfterReboot.getName(), "OpenCfgAfterReboot");
}

TEST_F(OpenCfgAfterRebootTest, onEnter)
{
    EXPECT_CALL(mMockEndpointFileService, open(CFG_FILE_PATH)).Times(1);

    mOpenCfgAfterReboot.onEnter();
}

TEST_F(OpenCfgAfterRebootTest, onOpen_fileOperationStatus_OK_correctPath)
{
    const uint16_t testHandle = 0x0001;
    const std::string cfgFilePath = "/bin/configuration.tlv";

    EXPECT_CALL(mMockEpmdFsmContext, setCurrentFileHandle(testHandle));
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckCfgAfterReboot)).Times(1);

    mOpenCfgAfterReboot.onOpen(cfgFilePath, EFileOperationStatus::OK, testHandle);
}

TEST_F(OpenCfgAfterRebootTest, onOpen_fileOperationStatus_not_OK_correctPath)
{
    const std::string cfgFilePath = "/bin/configuration.tlv";

    EXPECT_CALL(mMockEpmdFsmContext, setCurrentFileHandle(_)).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckVersionAfterRebootError))
        .Times(1);

    mOpenCfgAfterReboot.onOpen(cfgFilePath, EFileOperationStatus::FATAL_ERROR, 0x0001);
}

TEST_F(OpenCfgAfterRebootTest, onOpen_fileOperationStatus_wrongPath)
{
    const uint16_t testHandle = 0x0001;
    const std::string cfgFilePath = "/bin/wrongPath.tlv";

    EXPECT_CALL(mMockEpmdFsmContext, setCurrentFileHandle(_)).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(_)).Times(0);

    mOpenCfgAfterReboot.onOpen(cfgFilePath, EFileOperationStatus::OK, testHandle);
}

TEST_F(OpenCfgAfterRebootTest, onOpenTimeout)
{
    const std::string cfgFilePath = "/bin/configuration.tlv";

    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckVersionAfterRebootTimeout))
        .Times(1);

    mOpenCfgAfterReboot.onOpenTimeout(cfgFilePath);
}

TEST_F(OpenCfgAfterRebootTest, onOpenTimeout_wrongPath)
{
    const std::string cfgFilePath = "/bin/wrongPath.tlv";

    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(_)).Times(0);

    mOpenCfgAfterReboot.onOpenTimeout(cfgFilePath);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
