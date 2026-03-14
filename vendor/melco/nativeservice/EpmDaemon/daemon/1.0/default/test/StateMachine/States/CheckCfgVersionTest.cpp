/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CheckCfgVersion.h"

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

class CheckCfgVersionTest : public Test {
public:
    CheckCfgVersionTest()
        : mCheckCfgVersion{mMockEpmdStateMachine, mMockEndpointFileService,
                           mMockSignatureFileReader}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    NiceMock<MockEndpointFileService> mMockEndpointFileService;
    NiceMock<MockSignatureFileReader> mMockSignatureFileReader;
    CheckCfgVersion mCheckCfgVersion;
};

TEST_F(CheckCfgVersionTest, getName) { EXPECT_EQ(mCheckCfgVersion.getName(), "CheckCfgVersion"); }

TEST_F(CheckCfgVersionTest, onEnter_Test)
{
    constexpr uint16_t testFileHandle = 0x00FF;
    ON_CALL(mMockEpmdFsmContext, getCurrentFileHandle()).WillByDefault(Return(testFileHandle));

    EXPECT_CALL(mMockEndpointFileService, verify(testFileHandle)).Times(1);

    mCheckCfgVersion.onEnter();
}

TEST_F(CheckCfgVersionTest, onVerify_FileOperationStatus_Not_OK)
{
    EXPECT_CALL(mMockSignatureFileReader, readCfgSignature()).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckVersionError)).Times(1);

    mCheckCfgVersion.onVerify(0, EFileOperationStatus::FATAL_ERROR, file_signature{});
}

TEST_F(CheckCfgVersionTest, onVerify_FileOperationStatus_OK_signatures_not_equal)
{
    const file_signature testFileSignature{0xFF};
    ON_CALL(mMockSignatureFileReader, readCfgSignature()).WillByDefault(Return(file_signature{0}));

    EXPECT_CALL(mMockSignatureFileReader, readCfgSignature());
    EXPECT_CALL(mMockEpmdFsmContext, setCfgUpdateState(EFileUpdateState::UPDATE_REQUIRED)).Times(1);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CloseCfgFile)).Times(1);

    mCheckCfgVersion.onVerify(0, EFileOperationStatus::OK, testFileSignature);
}

TEST_F(CheckCfgVersionTest, onVerify_FileOperationStatus_OK_signatures_equal)
{
    const file_signature testFileSignature{0xFF};
    ON_CALL(mMockSignatureFileReader, readCfgSignature()).WillByDefault(Return(testFileSignature));

    EXPECT_CALL(mMockSignatureFileReader, readCfgSignature()).WillOnce(Return(testFileSignature));
    EXPECT_CALL(mMockEpmdFsmContext, setCfgUpdateState(EFileUpdateState::UPDATE_REQUIRED)).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CloseCfgFile)).Times(1);

    mCheckCfgVersion.onVerify(0, EFileOperationStatus::OK, testFileSignature);
}

TEST_F(CheckCfgVersionTest, onTimeout)
{
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckVersionTimeout)).Times(1);

    mCheckCfgVersion.onTimeout(0);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
