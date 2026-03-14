/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VerifyFile.h"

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

class VerifyFileTest : public Test {
public:
    VerifyFileTest()
        : mVerifyFile{mMockEpmdStateMachine, mMockEndpointFileService, mMockSignatureFileReader}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    NiceMock<MockSignatureFileReader> mMockSignatureFileReader;
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    NiceMock<MockEndpointFileService> mMockEndpointFileService;
    VerifyFile mVerifyFile;
};

TEST_F(VerifyFileTest, getName) { EXPECT_EQ(mVerifyFile.getName(), "VerifyFile"); }

TEST_F(VerifyFileTest, onEnter)
{
    const uint16_t testHandle = 0x0001;
    ON_CALL(mMockEpmdFsmContext, getCurrentFileHandle()).WillByDefault(Return(testHandle));

    EXPECT_CALL(mMockEndpointFileService, verify(testHandle)).Times(1);

    mVerifyFile.onEnter();
}

TEST_F(VerifyFileTest, onVerify_OK_get_Fw_Cfg_Update_no_no)
{
    file_signature testSignature;
    const uint16_t testHandle = 0x0001;

    ON_CALL(mMockEpmdFsmContext, getCurrentFileHandle()).WillByDefault(Return(testHandle));
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UP_TO_DATE));
    ON_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillByDefault(Return(EFileUpdateState::UP_TO_DATE));

    EXPECT_CALL(mMockSignatureFileReader, readFwSignature()).Times(0);
    EXPECT_CALL(mMockSignatureFileReader, readCfgSignature()).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(_)).Times(0);

    mVerifyFile.onVerify(testHandle, EFileOperationStatus::OK, testSignature);
}

TEST_F(VerifyFileTest, onVerify_OK_get_Fw_Cfg_Update_yes_no_signatureMatch)
{
    const file_signature testSignature = {1};
    const uint16_t testHandle = 0x0001;

    ON_CALL(mMockEpmdFsmContext, getCurrentFileHandle()).WillByDefault(Return(testHandle));
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));
    ON_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillByDefault(Return(EFileUpdateState::UP_TO_DATE));

    EXPECT_CALL(mMockSignatureFileReader, readFwSignature()).WillOnce(Return(testSignature));
    EXPECT_CALL(mMockSignatureFileReader, readCfgSignature()).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CloseFile)).Times(1);

    mVerifyFile.onVerify(testHandle, EFileOperationStatus::OK, testSignature);
}

TEST_F(VerifyFileTest, onVerify_OK_get_Fw_Cfg_Update_no_yes_signatureMatch)
{
    const file_signature testSignature = {1};
    const uint16_t testHandle = 0x0001;

    ON_CALL(mMockEpmdFsmContext, getCurrentFileHandle()).WillByDefault(Return(testHandle));
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UP_TO_DATE));
    ON_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));

    EXPECT_CALL(mMockSignatureFileReader, readFwSignature()).Times(0);
    EXPECT_CALL(mMockSignatureFileReader, readCfgSignature()).WillOnce(Return(testSignature));
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CloseFile)).Times(1);

    mVerifyFile.onVerify(testHandle, EFileOperationStatus::OK, testSignature);
}

TEST_F(VerifyFileTest, onVerify_OK_get_Fw_Cfg_Update_yes_yes_signatureMatch)
{
    const file_signature testSignature = {1};
    const uint16_t testHandle = 0x0001;

    ON_CALL(mMockEpmdFsmContext, getCurrentFileHandle()).WillByDefault(Return(testHandle));
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));
    ON_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));

    EXPECT_CALL(mMockSignatureFileReader, readFwSignature()).WillOnce(Return(testSignature));
    EXPECT_CALL(mMockSignatureFileReader, readCfgSignature()).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CloseFile)).Times(1);

    mVerifyFile.onVerify(testHandle, EFileOperationStatus::OK, testSignature);
}

TEST_F(VerifyFileTest, onVerify_OK_get_Fw_Cfg_Update_yes_no_signatureNotMatch)
{
    const file_signature expectedSignature = {1};
    const file_signature wrongSignature = {2};
    const uint16_t testHandle = 0x0001;

    ON_CALL(mMockEpmdFsmContext, getCurrentFileHandle()).WillByDefault(Return(testHandle));
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));
    ON_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillByDefault(Return(EFileUpdateState::UP_TO_DATE));

    EXPECT_CALL(mMockSignatureFileReader, readFwSignature()).WillOnce(Return(expectedSignature));
    EXPECT_CALL(mMockSignatureFileReader, readCfgSignature()).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::WriteOperationFailed)).Times(1);

    mVerifyFile.onVerify(testHandle, EFileOperationStatus::OK, wrongSignature);
}

TEST_F(VerifyFileTest, onVerify_OK_get_Fw_Cfg_Update_no_yes_signatureNotMatch)
{
    const file_signature expectedSignature = {1};
    const file_signature wrongSignature = {2};
    const uint16_t testHandle = 0x0001;

    ON_CALL(mMockEpmdFsmContext, getCurrentFileHandle()).WillByDefault(Return(testHandle));
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UP_TO_DATE));
    ON_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));

    EXPECT_CALL(mMockSignatureFileReader, readFwSignature()).Times(0);
    EXPECT_CALL(mMockSignatureFileReader, readCfgSignature()).WillOnce(Return(expectedSignature));
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::WriteOperationFailed)).Times(1);

    mVerifyFile.onVerify(testHandle, EFileOperationStatus::OK, wrongSignature);
}

TEST_F(VerifyFileTest, onVerify_OK_get_Fw_Cfg_Update_yes_yes_signatureNotMatch)
{
    const file_signature expectedSignature = {1};
    const file_signature wrongSignature = {2};
    const uint16_t testHandle = 0x0001;

    ON_CALL(mMockEpmdFsmContext, getCurrentFileHandle()).WillByDefault(Return(testHandle));
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));
    ON_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));

    EXPECT_CALL(mMockSignatureFileReader, readFwSignature()).WillOnce(Return(expectedSignature));
    EXPECT_CALL(mMockSignatureFileReader, readCfgSignature()).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::WriteOperationFailed)).Times(1);

    mVerifyFile.onVerify(testHandle, EFileOperationStatus::OK, wrongSignature);
}

TEST_F(VerifyFileTest, onVerify_fileOperationStatus_not_OK)
{
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::WriteOperationFailed)).Times(1);

    mVerifyFile.onVerify(0, EFileOperationStatus::FATAL_ERROR, {});
}

TEST_F(VerifyFileTest, onTimeout)
{
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::WriteOperationTimeout)).Times(1);

    mVerifyFile.onTimeout(0);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
