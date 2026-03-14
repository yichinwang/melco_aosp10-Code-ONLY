/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "Pack.h"
#include "OemKeyManagerImpl.h"

#include "mock/mock_Socket.h"
#include "MockPartitionManager.h"
#include "MockBlobManager.h"
#include "MockInstallSequence.h"
#include "MockKeysKeeper.h"
#include "MockKeysInstaller.h"
#include "MockAttestKeyManager.h"
#include "MockRpmbProvision.h"
#include "OemKeyManagerLogDog.h"

using namespace com::mitsubishielectric::ahu::oemkeymanager;
using namespace com::mitsubishielectric::ahu::oemkeymanager::impl;
using namespace com::mitsubishielectric::ahu::libkeyinstallcommon;
using namespace com::mitsubishielectric::ahu;
using namespace com::mitsubishielectric::ahu::common;
using namespace com::mitsubishielectric::ahu::libkeysinstaller;
using namespace com::mitsubishielectric::ahu::libkeyinstalldaemoncommunication;
using com::mitsubishielectric::ahu::libkeyinstalllogwrapper::LoggerType;

using ::testing::SetArgReferee;
using ::testing::AtLeast;
using ::testing::Return;
using ::testing::DoAll;
using ::testing::_;

using ImplUnderTest = std::unique_ptr<OemKeyManagerImpl<SendSameThreadPolicy, ReceiveSameThreadPolicy>>;

KeyInfo clientKeyInfo{
    .keyName = "testName",
            .type = KM_KeyType::AES,
            .keySize = 32,
            .packagesNames = {"ready.package"},
            .defaultKeyRequired = false
};

std::string validationKeyName{clientKeyInfo.keyName};

class OemKeyManagerImplTest : public ::testing::Test
{
public:

    OemKeyManagerImplTest()
    {
        GuardWrapper::getGuard().getLogger()->setType(LoggerType::NONE);
    }

    ~OemKeyManagerImplTest()
    {
    }

    void SetUp()
    {
        mockPartitionMan.reset(new MockPartitionManager);
        mockBlobMasterMan.reset(new MockBlobManager);
        ServerSocket.reset(new common::ServerSocket("oemkeymanager"));
        mockKeysKeeper.reset(new MockKeysKeeper);
        mockInstallSequence.reset(new MockInstallSequence);
        mockKI.reset(new MockKeysInstaller);
        mockAttestKeyMan.reset(new MockAttestKeyManager);
        mockRpmbProvision.reset(new MockRpmbProvision);
    }

    void TearDown()
    {
    }

    // Cannot do it in setup, as unique_ptr's are moved here, so this is done
    // to allow setting the expectations in the test cases, then creating instance
    void createImpleUnderTest()
    {
        okm.reset(new OemKeyManagerImpl<SendSameThreadPolicy, ReceiveSameThreadPolicy>(
                      std::move(ServerSocket), std::move(mockPartitionMan), std::move(mockBlobMasterMan),
                      std::move(mockKeysKeeper), std::move(mockInstallSequence), std::move(mockKI),
                      std::move(mockAttestKeyMan), std::move(mockRpmbProvision)));
    }

    ImplUnderTest okm;
    std::unique_ptr<MockPartitionManager> mockPartitionMan;
    std::unique_ptr<MockBlobManager> mockBlobMasterMan;
    std::unique_ptr<common::ServerSocket> ServerSocket;
    std::unique_ptr<MockKeysKeeper> mockKeysKeeper;
    std::unique_ptr<MockInstallSequence> mockInstallSequence;
    std::unique_ptr<MockKeysInstaller> mockKI;
    std::unique_ptr<MockAttestKeyManager> mockAttestKeyMan;
    std::unique_ptr<MockRpmbProvision> mockRpmbProvision;
};

TEST_F(OemKeyManagerImplTest, SendInvalidMessageID)
{
    std::shared_ptr<common::mock_Socket> mockSocket(new common::mock_Socket());
    OemKeyManagerRequestMessage invalidId(OemKeyManagerRequest::Count, common::pack(42));

    EXPECT_CALL(*mockSocket, getFileDescriptor())
            .Times(AtLeast(1))
            .WillRepeatedly(Return(1));
    EXPECT_CALL(*mockSocket, readAll())
            .Times(1)
            .WillOnce(Return(invalidId.serialize()));

    EXPECT_CALL(*mockSocket, write(_))
            .Times(0);

    createImpleUnderTest();
    okm->onClientConnected(mockSocket);
    okm->onDataReceived(mockSocket);
    okm->onClientDisconnected(mockSocket);
}

TEST_F(OemKeyManagerImplTest, GetKeyBlob)
{
    std::shared_ptr<common::mock_Socket> mockSocket(new common::mock_Socket());

    OemKeyManagerRequestMessage getKeyblob(OemKeyManagerRequest::getKeyBlob,
                                           common::pack(std::string("u:r:ssh:s0")));

    EXPECT_CALL(*mockSocket, getFileDescriptor())
            .Times(AtLeast(1))
            .WillRepeatedly(Return(2));
    EXPECT_CALL(*mockSocket, readAll())
            .Times(1)
            .WillOnce(Return(getKeyblob.serialize()));

    std::vector<uint8_t> kb;
    OemKeyManagerReplyMessage replyMsg(OemKeyManagerReply::getKeyBlob, common::pack(kb));

    EXPECT_CALL(*mockSocket, write(replyMsg.serialize()))
            .Times(1)
            .WillOnce(Return(0));

    EXPECT_CALL(*mockInstallSequence, getState()).WillOnce(Return(IS_State::INSTALLED));
    EXPECT_CALL(*mockKeysKeeper, getClientBlob("u:r:ssh:s0")).WillOnce(Return(std::make_optional(kb)));

    createImpleUnderTest();
    okm->onClientConnected(mockSocket);
    okm->onDataReceived(mockSocket);
    okm->onClientDisconnected(mockSocket);
}

TEST_F(OemKeyManagerImplTest, GetKeyBlob_UnpackError)
{
    std::shared_ptr<common::mock_Socket> mockSocket(new common::mock_Socket());

    OemKeyManagerRequestMessage getKeyblob(OemKeyManagerRequest::getKeyBlob,
                                           common::pack(std::string("u:r:ssh:s0"),
                                                        std::string("u:r:ssh:s0")));

    EXPECT_CALL(*mockSocket, getFileDescriptor())
            .Times(AtLeast(1))
            .WillRepeatedly(Return(2));
    EXPECT_CALL(*mockSocket, readAll())
            .Times(1)
            .WillOnce(Return(getKeyblob.serialize()));

    createImpleUnderTest();
    okm->onClientConnected(mockSocket);
    okm->onDataReceived(mockSocket);
    okm->onClientDisconnected(mockSocket);
}

TEST_F(OemKeyManagerImplTest, GetDefaultKeyBlob_OnNotInstalled)
{
    std::shared_ptr<common::mock_Socket> mockSocket(new common::mock_Socket());

    OemKeyManagerRequestMessage getKeyblob(OemKeyManagerRequest::getKeyBlob,
                                           common::pack(std::string("u:r:logdogd:s0")));

    EXPECT_CALL(*mockSocket, getFileDescriptor())
            .Times(AtLeast(1))
            .WillRepeatedly(Return(6));
    EXPECT_CALL(*mockSocket, readAll())
            .Times(1)
            .WillOnce(Return(getKeyblob.serialize()));

    std::vector<uint8_t> kb;
    OemKeyManagerReplyMessage replyMsg(OemKeyManagerReply::getKeyBlob, common::pack(kb));

    EXPECT_CALL(*mockSocket, write(replyMsg.serialize()))
            .Times(1)
            .WillOnce(Return(0));

    EXPECT_CALL(*mockInstallSequence, getState()).WillOnce(Return(IS_State::NOT_INSTALLED));
    EXPECT_CALL(*mockKeysKeeper, getDefaultClientBlob("u:r:logdogd:s0"))
            .WillOnce(Return(std::make_optional(kb)));

    createImpleUnderTest();
    okm->onClientConnected(mockSocket);
    okm->onDataReceived(mockSocket);
    okm->onClientDisconnected(mockSocket);
}

TEST_F(OemKeyManagerImplTest, GetDefaultKeyBlob_OnError)
{
    std::shared_ptr<common::mock_Socket> mockSocket(new common::mock_Socket());

    OemKeyManagerRequestMessage getKeyblob(OemKeyManagerRequest::getKeyBlob,
                                           common::pack(std::string("u:r:logdogd:s0")));

    EXPECT_CALL(*mockSocket, getFileDescriptor())
            .Times(AtLeast(1))
            .WillRepeatedly(Return(6));
    EXPECT_CALL(*mockSocket, readAll())
            .Times(1)
            .WillOnce(Return(getKeyblob.serialize()));

    std::vector<uint8_t> kb;
    OemKeyManagerReplyMessage replyMsg(OemKeyManagerReply::getKeyBlob, common::pack(kb));

    EXPECT_CALL(*mockSocket, write(replyMsg.serialize()))
            .Times(1)
            .WillOnce(Return(0));

    EXPECT_CALL(*mockInstallSequence, getState()).WillOnce(Return(IS_State::ERROR));
    EXPECT_CALL(*mockKeysKeeper, getDefaultClientBlob("u:r:logdogd:s0"))
            .WillOnce(Return(std::make_optional(kb)));

    createImpleUnderTest();
    okm->onClientConnected(mockSocket);
    okm->onDataReceived(mockSocket);
    okm->onClientDisconnected(mockSocket);
}

TEST_F(OemKeyManagerImplTest, GetDefaultKeyBlobNotAllowed)
{
    std::shared_ptr<common::mock_Socket> mockSocket(new common::mock_Socket());

    OemKeyManagerRequestMessage getKeyblob(OemKeyManagerRequest::getKeyBlob,
                                           common::pack(std::string("u:r:logdogd:s0")));

    EXPECT_CALL(*mockSocket, getFileDescriptor())
            .Times(AtLeast(1))
            .WillRepeatedly(Return(6));
    EXPECT_CALL(*mockSocket, readAll())
            .Times(1)
            .WillOnce(Return(getKeyblob.serialize()));

    EXPECT_CALL(*mockInstallSequence, getState()).WillOnce(Return(IS_State::VERIFICATION_REQUIRED));

    createImpleUnderTest();
    okm->onClientConnected(mockSocket);
    okm->onDataReceived(mockSocket);
    okm->onClientDisconnected(mockSocket);
}

TEST_F(OemKeyManagerImplTest, GetInstalledKeysStatus_Success)
{
    std::shared_ptr<common::mock_Socket> mockSocket(new common::mock_Socket());

    OemKeyManagerRequestMessage reqMsg(OemKeyManagerRequest::getInstalledKeysStatus);

    EXPECT_CALL(*mockSocket, getFileDescriptor())
            .Times(AtLeast(1))
            .WillRepeatedly(Return(7));
    EXPECT_CALL(*mockSocket, readAll())
            .Times(1)
            .WillOnce(Return(reqMsg.serialize()));

    CANStatus rstatus = {.errcode = OperationStatus::OK};
    OemKeyManagerReplyMessage replyMsg(OemKeyManagerReply::getInstalledKeysStatus, common::pack(rstatus));

    EXPECT_CALL(*mockSocket, write(replyMsg.serialize()))
            .Times(1)
            .WillOnce(Return(0));

    EXPECT_CALL(*mockPartitionMan, readInstalledKeysStatus())
            .Times(1)
            .WillOnce(Return(rstatus));

    createImpleUnderTest();
    okm->onClientConnected(mockSocket);
    okm->onDataReceived(mockSocket);
    okm->onClientDisconnected(mockSocket);
}

TEST_F(OemKeyManagerImplTest, GetInstalledKeysStatus_Failure)
{
    std::shared_ptr<common::mock_Socket> mockSocket(new common::mock_Socket());

    OemKeyManagerRequestMessage reqMsg(OemKeyManagerRequest::getInstalledKeysStatus);

    EXPECT_CALL(*mockSocket, getFileDescriptor())
            .Times(AtLeast(1))
            .WillRepeatedly(Return(7));
    EXPECT_CALL(*mockSocket, readAll())
            .Times(1)
            .WillOnce(Return(reqMsg.serialize()));

    CANStatus rstatus = {.errcode = OperationStatus::Placeholder};
    OemKeyManagerReplyMessage replyMsg(OemKeyManagerReply::getInstalledKeysStatus, common::pack(rstatus));

    EXPECT_CALL(*mockSocket, write(replyMsg.serialize()))
            .Times(1)
            .WillOnce(Return(0));

    EXPECT_CALL(*mockPartitionMan, readInstalledKeysStatus())
            .Times(1)
            .WillOnce(Return(rstatus));

    createImpleUnderTest();
    okm->onClientConnected(mockSocket);
    okm->onDataReceived(mockSocket);
    okm->onClientDisconnected(mockSocket);
}

TEST_F(OemKeyManagerImplTest, startStop_Success)
{
    EXPECT_CALL(*mockAttestKeyMan, isAttestKeyArtifactExists()).Times(1);
    EXPECT_CALL(*mockKI, startSequence()).Times(1);
    EXPECT_CALL(*mockKI, stopSequence()).Times(1);

    createImpleUnderTest();
    okm->start();
    okm->stop();
}

TEST_F(OemKeyManagerImplTest, startStop_EmptySocket)
{
    EXPECT_CALL(*mockAttestKeyMan, isAttestKeyArtifactExists()).Times(1);
    EXPECT_CALL(*mockKI, startSequence()).Times(1);
    EXPECT_CALL(*mockKI, stopSequence()).Times(1);

    okm.reset(new OemKeyManagerImpl<SendSameThreadPolicy, ReceiveSameThreadPolicy>(
                  std::move(nullptr), std::move(mockPartitionMan), std::move(mockBlobMasterMan),
                  std::move(mockKeysKeeper), std::move(mockInstallSequence),
                  std::move(mockKI), std::move(mockAttestKeyMan), std::move(mockRpmbProvision)));

    okm->start();
    okm->stop();
}

TEST_F(OemKeyManagerImplTest, start_AttestKeyArtifact_Exists_KeyInstalled)
{
    EXPECT_CALL(*mockAttestKeyMan, isAttestKeyArtifactExists())
    .WillOnce(Return(true));
    EXPECT_CALL(*mockAttestKeyMan, isAttestKeyInstalled())
    .WillOnce(Return(true));
    EXPECT_CALL(*mockRpmbProvision, initialize())
    .WillOnce(Return(0));
    EXPECT_CALL(*mockRpmbProvision, initStorDevice())
    .WillOnce(Return(0));
    EXPECT_CALL(*mockRpmbProvision, getSecurityState(_))
    .WillOnce(Return(0));
    EXPECT_CALL(*mockAttestKeyMan, deleteAttestKeyArtifact()).Times(1);
    EXPECT_CALL(*mockAttestKeyMan, setSysProperty(_, _))
    .Times(0);
    EXPECT_CALL(*mockKI, startSequence()).Times(1);

    createImpleUnderTest();
    okm->start();
}

TEST_F(OemKeyManagerImplTest, start_AttestKeyArtifact_Exists_KeyNotInstalled)
{
    EXPECT_CALL(*mockAttestKeyMan, isAttestKeyArtifactExists())
    .WillOnce(Return(true));
    EXPECT_CALL(*mockAttestKeyMan, isAttestKeyInstalled())
    .WillOnce(Return(false));
    EXPECT_CALL(*mockRpmbProvision, initialize())
    .Times(0);
    EXPECT_CALL(*mockAttestKeyMan, setSysProperty(_, _))
    .WillOnce(Return());
    EXPECT_CALL(*mockKI, startSequence()).Times(1);

    createImpleUnderTest();
    okm->start();
}


TEST_F(OemKeyManagerImplTest, start_AttestKeyArtifact_NotExist)
{
    EXPECT_CALL(*mockAttestKeyMan, isAttestKeyArtifactExists())
    .WillOnce(Return(false));
    EXPECT_CALL(*mockAttestKeyMan, isAttestKeyInstalled())
    .Times(0);
    EXPECT_CALL(*mockRpmbProvision, initialize())
    .Times(0);
    EXPECT_CALL(*mockAttestKeyMan, deleteAttestKeyArtifact())
    .Times(0);
    EXPECT_CALL(*mockAttestKeyMan, setSysProperty(_, _))
    .Times(0);
    EXPECT_CALL(*mockKI, startSequence()).Times(1);

    createImpleUnderTest();
    okm->start();
}

TEST_F(OemKeyManagerImplTest, start_AttestKeyArtifact_RpmbProvision_NotInitialize)
{
    EXPECT_CALL(*mockAttestKeyMan, isAttestKeyArtifactExists())
    .WillOnce(Return(true));
    EXPECT_CALL(*mockAttestKeyMan, isAttestKeyInstalled())
    .WillOnce(Return(true));
    EXPECT_CALL(*mockRpmbProvision, initialize())
    .WillOnce(Return(1));
    EXPECT_CALL(*mockAttestKeyMan, deleteAttestKeyArtifact()).Times(1);
    EXPECT_CALL(*mockAttestKeyMan, setSysProperty(_, _))
    .Times(0);
    EXPECT_CALL(*mockKI, startSequence()).Times(1);
    
    createImpleUnderTest();
    okm->start();
}

TEST_F(OemKeyManagerImplTest, start_AttestKeyArtifact_RpmbProvision_initStorDevice_EF)
{
    EXPECT_CALL(*mockAttestKeyMan, isAttestKeyArtifactExists())
    .WillOnce(Return(true));
    EXPECT_CALL(*mockAttestKeyMan, isAttestKeyInstalled())
    .WillOnce(Return(true));
    EXPECT_CALL(*mockRpmbProvision, initialize())
    .WillOnce(Return(0));
    EXPECT_CALL(*mockRpmbProvision, initStorDevice())
    .WillOnce(Return(1));
    EXPECT_CALL(*mockRpmbProvision, getSecurityState(_))
    .WillOnce(Return(1));
    EXPECT_CALL(*mockAttestKeyMan, deleteAttestKeyArtifact()).Times(1);
    EXPECT_CALL(*mockAttestKeyMan, setSysProperty(_, _))
    .Times(0);
    EXPECT_CALL(*mockKI, startSequence()).Times(1);
    
    createImpleUnderTest();
    okm->start();
}

