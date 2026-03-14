/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SignFile.h"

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

class SignFileTest : public Test {
public:
    SignFileTest()
        : mSignFile{mMockEpmdStateMachine, mMockEndpointFileService, mMockSignatureFileReader}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    NiceMock<MockSignatureFileReader> mMockSignatureFileReader;
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    NiceMock<MockEndpointFileService> mMockEndpointFileService;
    SignFile mSignFile;
};

TEST_F(SignFileTest, getName) { EXPECT_EQ(mSignFile.getName(), "SignFile"); }

TEST_F(SignFileTest, onEnter_get_Cfg_Fw_Update_no_no)
{
    const uint16_t testHandle = 0x0001;
    ON_CALL(mMockEpmdFsmContext, getCurrentFileHandle()).WillByDefault(Return(testHandle));
    ON_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillByDefault(Return(EFileUpdateState::UP_TO_DATE));
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UP_TO_DATE));

    EXPECT_CALL(mMockSignatureFileReader, readFwSignature()).Times(0);
    EXPECT_CALL(mMockEndpointFileService, sign(testHandle, _)).Times(1);

    mSignFile.onEnter();
}

TEST_F(SignFileTest, onEnter_get_Cfg_Fw_Update_no_yes)
{
    const file_signature testSignature{0};
    const uint16_t testHandle = 0x0001;
    ON_CALL(mMockEpmdFsmContext, getCurrentFileHandle()).WillByDefault(Return(testHandle));
    ON_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillByDefault(Return(EFileUpdateState::UP_TO_DATE));
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));

    EXPECT_CALL(mMockSignatureFileReader, readFwSignature()).WillOnce(Return(testSignature));
    EXPECT_CALL(mMockSignatureFileReader, readCfgSignature()).Times(0);
    EXPECT_CALL(mMockEndpointFileService, sign(testHandle, testSignature)).Times(1);

    mSignFile.onEnter();
}

TEST_F(SignFileTest, onEnter_get_Cfg_Fw_Update_yes_no)
{
    const file_signature testSignature{0};
    const uint16_t testHandle = 0x0001;
    ON_CALL(mMockEpmdFsmContext, getCurrentFileHandle()).WillByDefault(Return(testHandle));
    ON_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UP_TO_DATE));

    EXPECT_CALL(mMockSignatureFileReader, readFwSignature()).Times(0);
    EXPECT_CALL(mMockSignatureFileReader, readCfgSignature()).WillOnce(Return(testSignature));
    EXPECT_CALL(mMockEndpointFileService, sign(testHandle, testSignature)).Times(1);

    mSignFile.onEnter();
}

TEST_F(SignFileTest, onEnter_get_Cfg_Fw_Update_yes_yes)
{
    const file_signature testSignature{0};
    const uint16_t testHandle = 0x0001;
    ON_CALL(mMockEpmdFsmContext, getCurrentFileHandle()).WillByDefault(Return(testHandle));
    ON_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));

    EXPECT_CALL(mMockSignatureFileReader, readFwSignature()).WillOnce(Return(testSignature));
    EXPECT_CALL(mMockSignatureFileReader, readCfgSignature()).Times(0);
    EXPECT_CALL(mMockEndpointFileService, sign(testHandle, testSignature)).Times(1);

    mSignFile.onEnter();
}

TEST_F(SignFileTest, onSign_fileOperationStatus_OK)
{
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::VerifyFile)).Times(1);

    mSignFile.onSign(0, EFileOperationStatus::OK);
}

TEST_F(SignFileTest, onSign_fileOperationStatus_not_OK)
{
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::WriteOperationFailed)).Times(1);

    mSignFile.onSign(0, EFileOperationStatus::FATAL_ERROR);
}

TEST_F(SignFileTest, onTimeout)
{
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::WriteOperationTimeout)).Times(1);

    mSignFile.onTimeout(0);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
