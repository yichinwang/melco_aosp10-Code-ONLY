/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CheckCfgAfterReboot.h"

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

class CheckCfgAfterRebootTest : public Test {
public:
    CheckCfgAfterRebootTest()
        : mCheckCfgAfterReboot{mMockEpmdStateMachine, mMockEndpointFileService,
                               mMockSignatureFileReader}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    NiceMock<MockEndpointFileService> mMockEndpointFileService;
    NiceMock<MockSignatureFileReader> mMockSignatureFileReader;
    CheckCfgAfterReboot mCheckCfgAfterReboot;
};

TEST_F(CheckCfgAfterRebootTest, getName)
{
    EXPECT_EQ(mCheckCfgAfterReboot.getName(), "CheckCfgAfterReboot");
}

TEST_F(CheckCfgAfterRebootTest, onEnter_Test)
{
    constexpr uint16_t testFileHandle = 0x00FF;
    ON_CALL(mMockEpmdFsmContext, getCurrentFileHandle()).WillByDefault(Return(testFileHandle));

    EXPECT_CALL(mMockEndpointFileService, verify(testFileHandle)).Times(1);

    mCheckCfgAfterReboot.onEnter();
}

TEST_F(CheckCfgAfterRebootTest, onVerify_FileOperationStatus_Not_OK)
{
    EXPECT_CALL(mMockSignatureFileReader, readCfgSignature()).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckVersionAfterRebootError))
        .Times(1);

    mCheckCfgAfterReboot.onVerify(0, EFileOperationStatus::FATAL_ERROR, file_signature{});
}

TEST_F(CheckCfgAfterRebootTest, onVerify_FileOperationStatus_OK_signatures_not_equal)
{
    const file_signature testFileSignature{0xFF};

    EXPECT_CALL(mMockSignatureFileReader, readCfgSignature()).WillOnce(Return(file_signature{0}));
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckVersionAfterRebootError))
        .Times(1);

    mCheckCfgAfterReboot.onVerify(0, EFileOperationStatus::OK, testFileSignature);
}

TEST_F(CheckCfgAfterRebootTest, onVerify_FileOperationStatus_OK_signatures_equal)
{
    const file_signature testFileSignature{0xFF};

    EXPECT_CALL(mMockSignatureFileReader, readCfgSignature()).WillOnce(Return(testFileSignature));
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CloseCfgAfterReboot)).Times(1);

    mCheckCfgAfterReboot.onVerify(0, EFileOperationStatus::OK, testFileSignature);
}

TEST_F(CheckCfgAfterRebootTest, onTimeout)
{
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckVersionAfterRebootTimeout))
        .Times(1);

    mCheckCfgAfterReboot.onTimeout(0);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
