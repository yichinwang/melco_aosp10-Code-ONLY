/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "OpenFwFile.h"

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

class OpenFwFileTest : public Test {
public:
    OpenFwFileTest()
        : mOpenFwFile{mMockEpmdStateMachine, mMockEndpointFileService}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    NiceMock<MockEndpointFileService> mMockEndpointFileService;
    OpenFwFile mOpenFwFile;
};

TEST_F(OpenFwFileTest, getName) { EXPECT_EQ(mOpenFwFile.getName(), "OpenFwFile"); }

TEST_F(OpenFwFileTest, onEnter)
{
    EXPECT_CALL(mMockEndpointFileService, open(FW_FILE_PATH)).Times(1);

    mOpenFwFile.onEnter();
}

TEST_F(OpenFwFileTest, onOpen_fileOperationStatus_OK_correctPath)
{
    constexpr uint16_t testHandle = 0x0001;
    const std::string fwFilePath = "/bin/firmware.bin";

    EXPECT_CALL(mMockEpmdFsmContext, setCurrentFileHandle(testHandle));
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckFwVersion)).Times(1);

    mOpenFwFile.onOpen(fwFilePath, EFileOperationStatus::OK, testHandle);
}

TEST_F(OpenFwFileTest, onOpen_fileOperationStatus_not_OK_correctPath)
{
    const std::string fwFilePath = "/bin/firmware.bin";

    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckVersionError)).Times(1);

    mOpenFwFile.onOpen(fwFilePath, EFileOperationStatus::FATAL_ERROR, 0x0001);
}

TEST_F(OpenFwFileTest, onOpen_fileOperationStatus_wrongPath)
{
    const std::string fwFilePath = "/bin/wrongPath.bin";

    EXPECT_CALL(mMockEpmdFsmContext, setCurrentFileHandle(_)).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(_)).Times(0);

    mOpenFwFile.onOpen(fwFilePath, EFileOperationStatus::OK, 0x0001);
}

TEST_F(OpenFwFileTest, onOpen_onOpenTimeout_correctPath)
{
    const std::string fwFilePath = "/bin/firmware.bin";

    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckVersionTimeout)).Times(1);

    mOpenFwFile.onOpenTimeout(fwFilePath);
}

TEST_F(OpenFwFileTest, onOpen_onOpenTimeout_wrongPath)
{
    const std::string fwFilePath = "/bin/wrongPath.bin";

    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(_)).Times(0);

    mOpenFwFile.onOpenTimeout(fwFilePath);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
