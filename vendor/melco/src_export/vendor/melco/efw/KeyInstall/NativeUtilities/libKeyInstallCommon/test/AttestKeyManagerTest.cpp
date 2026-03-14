/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>
#include <unistd.h>

#include "AttestKeyManager.h"
#include "MockFileOperations.h"
#include "MockBlobManager.h"
#include "KeyInstallCommonLogDog.h"


using namespace com::mitsubishielectric::ahu::libkeyinstallcommon;
using com::mitsubishielectric::ahu::libkeyinstalllogwrapper::LoggerType;

using ::testing::AtLeast;
using ::testing::Return;
using ::testing::_;

auto keyboxesFilePath = std::string{"/mnt/vendor/oemkeys/attest_keys/test_keyboxes.xml"};

class AttestKeyManagerTest: public ::testing::Test
{
public:
    AttestKeyManagerTest()
    {
        GuardWrapperCommon::getGuard().getLogger()
                ->setType(LoggerType::NONE);
    }

    ~AttestKeyManagerTest()
    {
    }

    void SetUp()
    {
    }

    void TearDown()
    {
    }
};

TEST_F(AttestKeyManagerTest, isAttestKeyArtifactExists_NF)
{
    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);
    std::unique_ptr<MockBlobManager> mockBlobManager(new MockBlobManager);
    EXPECT_CALL(*mockFileOperations, access(keyboxesFilePath, F_OK))
            .WillOnce(Return(IOErrorCodes::OK));

    AttestKeyManager attestKeyManager(std::move(mockFileOperations), std::move(mockBlobManager));
    EXPECT_EQ(true, attestKeyManager.isAttestKeyArtifactExists());
}

TEST_F(AttestKeyManagerTest, isAttestKeyArtifactExists_EF)
{
    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);
    std::unique_ptr<MockBlobManager> mockBlobManager(new MockBlobManager);
    EXPECT_CALL(*mockFileOperations, access(keyboxesFilePath, F_OK))
            .WillOnce(Return(IOErrorCodes::NO_ACCESS));

    AttestKeyManager attestKeyManager(std::move(mockFileOperations), std::move(mockBlobManager));
    EXPECT_EQ(false, attestKeyManager.isAttestKeyArtifactExists());
}

TEST_F(AttestKeyManagerTest, deleteAttestKeyArtifact_NF)
{
    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);
    std::unique_ptr<MockBlobManager> mockBlobManager(new MockBlobManager);
    EXPECT_CALL(*mockFileOperations, unlink(keyboxesFilePath))
            .WillOnce(Return(IOErrorCodes::OK));

    AttestKeyManager attestKeyManager(std::move(mockFileOperations), std::move(mockBlobManager));
    EXPECT_EQ(true, attestKeyManager.deleteAttestKeyArtifact());
}

TEST_F(AttestKeyManagerTest, deleteAttestKeyArtifact_EF)
{
    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);
    std::unique_ptr<MockBlobManager> mockBlobManager(new MockBlobManager);
    EXPECT_CALL(*mockFileOperations, unlink(_))
            .WillOnce(Return(IOErrorCodes::REMOVE_ERROR));

    AttestKeyManager attestKeyManager(std::move(mockFileOperations), std::move(mockBlobManager));
    EXPECT_EQ(false, attestKeyManager.deleteAttestKeyArtifact());
}

TEST_F(AttestKeyManagerTest, isAttestKeyInstalled_NF)
{
    std::vector<uint8_t> keyBlob;
    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);
    std::unique_ptr<MockBlobManager> mockBlobManager(new MockBlobManager);
    EXPECT_CALL(*mockBlobManager, generateKey(keyBlob))
            .WillOnce(Return(true));
    EXPECT_CALL(*mockBlobManager, attestKey(keyBlob))
            .WillOnce(Return(true));
    EXPECT_CALL(*mockBlobManager, deleteKey(keyBlob))
            .Times(AtLeast(1))
            .WillOnce(Return(true))
            .WillOnce(Return(false));

    AttestKeyManager attestKeyManager(std::move(mockFileOperations), std::move(mockBlobManager));
    EXPECT_EQ(true, attestKeyManager.isAttestKeyInstalled());
}

TEST_F(AttestKeyManagerTest, isAttestKeyInstalled_EF)
{
    std::vector<uint8_t> keyBlob;
    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);
    std::unique_ptr<MockBlobManager> mockBlobManager(new MockBlobManager);
    EXPECT_CALL(*mockBlobManager, generateKey(keyBlob))
            .WillOnce(Return(false));
    EXPECT_CALL(*mockBlobManager, attestKey(keyBlob))
            .Times(0);
    EXPECT_CALL(*mockBlobManager, deleteKey(keyBlob))
            .Times(0);

    AttestKeyManager attestKeyManager(std::move(mockFileOperations), std::move(mockBlobManager));
    EXPECT_EQ(false, attestKeyManager.isAttestKeyInstalled());
}

TEST_F(AttestKeyManagerTest, setSysProperty_DUMMY)
{
    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);
    std::unique_ptr<MockBlobManager> mockBlobManager(new MockBlobManager);

    AttestKeyManager attestKeyManager(std::move(mockFileOperations), std::move(mockBlobManager));
    attestKeyManager.setSysProperty("Name","Value");
}