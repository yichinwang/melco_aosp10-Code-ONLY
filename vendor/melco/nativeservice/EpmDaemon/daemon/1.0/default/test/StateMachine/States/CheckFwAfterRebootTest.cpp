/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CheckFwAfterReboot.h"

#include "MockEndpointFileService.h"
#include "MockEpmdFsmContext.h"
#include "MockEpmdStateMachine.h"
#include "MockSignatureFileReader.h"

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

class CheckFwAfterRebootTest : public Test {
public:
    CheckFwAfterRebootTest()
        : mCheckFwAfterReboot{mMockEpmdStateMachine, mMockEndpointFileService,
                              mMockSignatureFileReader}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    NiceMock<MockEndpointFileService> mMockEndpointFileService;
    NiceMock<MockSignatureFileReader> mMockSignatureFileReader;
    CheckFwAfterReboot mCheckFwAfterReboot;
};

TEST_F(CheckFwAfterRebootTest, getName)
{
    EXPECT_EQ(mCheckFwAfterReboot.getName(), "CheckFwAfterReboot");
}

TEST_F(CheckFwAfterRebootTest, onEnter_Test)
{
    constexpr uint16_t testFileHandle = 0x00FF;
    ON_CALL(mMockEpmdFsmContext, getCurrentFileHandle()).WillByDefault(Return(testFileHandle));

    EXPECT_CALL(mMockEndpointFileService, verify(testFileHandle)).Times(1);

    mCheckFwAfterReboot.onEnter();
}

TEST_F(CheckFwAfterRebootTest, onVerify_FileOperationStatus_Not_OK)
{
    EXPECT_CALL(mMockSignatureFileReader, readFwSignature()).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckVersionAfterRebootError))
        .Times(1);

    mCheckFwAfterReboot.onVerify(0, EFileOperationStatus::FATAL_ERROR, file_signature{});
}

TEST_F(CheckFwAfterRebootTest, onVerify_FileOperationStatus_OK_signatures_not_equal)
{
    const file_signature testFileSignature{0xFF};

    EXPECT_CALL(mMockSignatureFileReader, readFwSignature()).WillOnce(Return(file_signature{0}));
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckVersionAfterRebootError))
        .Times(1);

    mCheckFwAfterReboot.onVerify(0, EFileOperationStatus::OK, testFileSignature);
}

TEST_F(CheckFwAfterRebootTest, onVerify_FileOperationStatus_OK_signatures_equal)
{
    const std::string testPath{"PATH"};
    const file_signature testFileSignature{0xFF};

    EXPECT_CALL(mMockSignatureFileReader, readFwSignature()).WillOnce(Return(testFileSignature));
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CloseFwAfterReboot)).Times(1);

    mCheckFwAfterReboot.onVerify(0, EFileOperationStatus::OK, testFileSignature);
}

TEST_F(CheckFwAfterRebootTest, onTimeout)
{
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckVersionAfterRebootTimeout))
        .Times(1);

    mCheckFwAfterReboot.onTimeout(0);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
