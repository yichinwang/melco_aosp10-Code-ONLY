/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "OpenCfgFile.h"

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

class OpenCfgFileTest : public Test {
public:
    OpenCfgFileTest()
        : mOpenCfgFile{mMockEpmdStateMachine, mMockEndpointFileService}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    NiceMock<MockEndpointFileService> mMockEndpointFileService;
    OpenCfgFile mOpenCfgFile;
};

TEST_F(OpenCfgFileTest, getName) { EXPECT_EQ(mOpenCfgFile.getName(), "OpenCfgFile"); }

TEST_F(OpenCfgFileTest, onEnter)
{
    EXPECT_CALL(mMockEndpointFileService, open(CFG_FILE_PATH)).Times(1);

    mOpenCfgFile.onEnter();
}

TEST_F(OpenCfgFileTest, onOpen_fileOperationStatus_OK_correctPath)
{
    const uint16_t testHandle = 0x0001;
    const std::string cfgFilePath = "/bin/configuration.tlv";

    EXPECT_CALL(mMockEpmdFsmContext, setCurrentFileHandle(testHandle));
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckCfgVersion)).Times(1);

    mOpenCfgFile.onOpen(cfgFilePath, EFileOperationStatus::OK, testHandle);
}

TEST_F(OpenCfgFileTest, onOpen_fileOperationStatus_not_OK_correctPath)
{
    const std::string cfgFilePath = "/bin/configuration.tlv";

    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckVersionError)).Times(1);

    mOpenCfgFile.onOpen(cfgFilePath, EFileOperationStatus::FATAL_ERROR, 0x0001);
}

TEST_F(OpenCfgFileTest, onOpen_fileOperationStatus_wrongPath)
{
    const std::string cfgFilePath = "/bin/wrongPath.tlv";

    EXPECT_CALL(mMockEpmdFsmContext, setCurrentFileHandle(_)).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(_)).Times(0);

    mOpenCfgFile.onOpen(cfgFilePath, EFileOperationStatus::OK, 0x0001);
}

TEST_F(OpenCfgFileTest, onOpenTimeout)
{
    const std::string cfgFilePath = "/bin/configuration.tlv";

    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckVersionTimeout)).Times(1);

    mOpenCfgFile.onOpenTimeout(cfgFilePath);
}

TEST_F(OpenCfgFileTest, onOpenTimeout_wrongPath)
{
    const std::string cfgFilePath = "/bin/wrongPath.tlv";

    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(_)).Times(0);

    mOpenCfgFile.onOpenTimeout(cfgFilePath);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
