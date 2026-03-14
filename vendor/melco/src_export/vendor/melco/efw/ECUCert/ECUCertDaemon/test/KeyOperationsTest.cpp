/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>
#include <gmock/gmock.h>

#include <string>
#include <memory>

#include "MockFileOperations.h"
#include "KeyOperations.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace ecucert {

using ::testing::SetArgReferee;
using ::testing::AtLeast;
using ::testing::Return;
using ::testing::DoAll;
using ::testing::_;

class KeyOperationsTest: public ::testing::Test
{
public:
    KeyOperationsTest()
    {
    }

    ~KeyOperationsTest()
    {
    }

    void SetUp()
    {
    }

    void TearDown()
    {
    }
};


TEST_F(KeyOperationsTest, copyKeyCorrectParams)
{
    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);

    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/1000_USRPKEY_ecu", "/data/misc/keystore/user_0/10138_USRPKEY_ecu"))
                .Times(1)
                .WillOnce(Return(true));
    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/.1000_chr_USRPKEY_ecu", "/data/misc/keystore/user_0/.10138_chr_USRPKEY_ecu"))
                .Times(1)
                .WillOnce(Return(true));
    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/1000_USRCERT_ecu", "/data/misc/keystore/user_0/10138_USRCERT_ecu"))
                .Times(1)
                .WillOnce(Return(true));
    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/1000_CACERT_ecu", "/data/misc/keystore/user_0/10138_CACERT_ecu"))
                .Times(1)
                .WillOnce(Return(true));

    KeyOperations keyOperations(std::move(mockFileOperations));
    EXPECT_EQ(true, keyOperations.copyKey(10138, 1000, "ecu"));
}

TEST_F(KeyOperationsTest, copyKeyFileError)
{
    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);

    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/1000_USRPKEY_ecu", "/data/misc/keystore/user_0/10138_USRPKEY_ecu"))
                .WillRepeatedly(Return(false));
    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/.1000_chr_USRPKEY_ecu", "/data/misc/keystore/user_0/.10138_chr_USRPKEY_ecu"))
                .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/1000_USRCERT_ecu", "/data/misc/keystore/user_0/10138_USRCERT_ecu"))
                .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/1000_CACERT_ecu", "/data/misc/keystore/user_0/10138_CACERT_ecu"))
                .WillRepeatedly(Return(true));

    KeyOperations keyOperations(std::move(mockFileOperations));
    EXPECT_EQ(false, keyOperations.copyKey(10138, 1000, "ecu"));
}

TEST_F(KeyOperationsTest, copyKeyHiddenFileError)
{
    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);

    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/1000_USRPKEY_ecu", "/data/misc/keystore/user_0/10138_USRPKEY_ecu"))
                .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/.1000_chr_USRPKEY_ecu", "/data/misc/keystore/user_0/.10138_chr_USRPKEY_ecu"))
                .WillRepeatedly(Return(false));
    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/1000_USRCERT_ecu", "/data/misc/keystore/user_0/10138_USRCERT_ecu"))
                .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/1000_CACERT_ecu", "/data/misc/keystore/user_0/10138_CACERT_ecu"))
                .WillRepeatedly(Return(true));

    KeyOperations keyOperations(std::move(mockFileOperations));
    EXPECT_EQ(false, keyOperations.copyKey(10138, 1000, "ecu"));
}

TEST_F(KeyOperationsTest, copyKeyCertFileError)
{
    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);

    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/1000_USRPKEY_ecu", "/data/misc/keystore/user_0/10138_USRPKEY_ecu"))
                .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/.1000_chr_USRPKEY_ecu", "/data/misc/keystore/user_0/.10138_chr_USRPKEY_ecu"))
                .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/1000_USRCERT_ecu", "/data/misc/keystore/user_0/10138_USRCERT_ecu"))
                .WillRepeatedly(Return(false));
    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/1000_CACERT_ecu", "/data/misc/keystore/user_0/10138_CACERT_ecu"))
                .WillRepeatedly(Return(true));

    KeyOperations keyOperations(std::move(mockFileOperations));
    EXPECT_EQ(false, keyOperations.copyKey(10138, 1000, "ecu"));
}

TEST_F(KeyOperationsTest, storeKeyCorrectParams)
{
    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);

    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/1000_USRPKEY_ecu", "/mnt/product/ecuidentity/assets/0_USRPKEY_ecu"))
                .Times(1)
                .WillOnce(Return(true));
    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/.1000_chr_USRPKEY_ecu", "/mnt/product/ecuidentity/assets/.0_chr_USRPKEY_ecu"))
                .Times(1)
                .WillOnce(Return(true));
    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/1000_USRCERT_ecu", "/mnt/product/ecuidentity/assets/0_USRCERT_ecu"))
                .Times(1)
                .WillOnce(Return(true));
    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/1000_CACERT_ecu", "/mnt/product/ecuidentity/assets/0_CACERT_ecu"))
                .Times(1)
                .WillOnce(Return(true));

    KeyOperations keyOperations(std::move(mockFileOperations));
    EXPECT_EQ(true, keyOperations.storeKey(1000, "ecu"));
}

TEST_F(KeyOperationsTest, storeKeyFileError)
{
    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);

    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/1000_USRPKEY_ecu", "/mnt/product/ecuidentity/assets/0_USRPKEY_ecu"))
                .WillRepeatedly(Return(false));
    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/.1000_chr_USRPKEY_ecu", "/mnt/product/ecuidentity/assets/.0_chr_USRPKEY_ecu"))
                .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/1000_USRCERT_ecu", "/mnt/product/ecuidentity/assets/0_USRCERT_ecu"))
                .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/1000_CACERT_ecu", "/mnt/product/ecuidentity/assets/0_CACERT_ecu"))
                .WillRepeatedly(Return(true));

    KeyOperations keyOperations(std::move(mockFileOperations));
    EXPECT_EQ(false, keyOperations.storeKey(1000, "ecu"));
}

TEST_F(KeyOperationsTest, storeKeyHiddenFileError)
{
    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);

    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/1000_USRPKEY_ecu", "/mnt/product/ecuidentity/assets/0_USRPKEY_ecu"))
                .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/.1000_chr_USRPKEY_ecu", "/mnt/product/ecuidentity/assets/.0_chr_USRPKEY_ecu"))
                .WillRepeatedly(Return(false));
    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/1000_USRCERT_ecu", "/mnt/product/ecuidentity/assets/0_USRCERT_ecu"))
                .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/1000_CACERT_ecu", "/mnt/product/ecuidentity/assets/0_CACERT_ecu"))
                .WillRepeatedly(Return(true));

    KeyOperations keyOperations(std::move(mockFileOperations));
    EXPECT_EQ(false, keyOperations.storeKey(1000, "ecu"));
}

TEST_F(KeyOperationsTest, storeKeyCertFileError)
{
    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);

    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/1000_USRPKEY_ecu", "/mnt/product/ecuidentity/assets/0_USRPKEY_ecu"))
                .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/.1000_chr_USRPKEY_ecu", "/mnt/product/ecuidentity/assets/.0_chr_USRPKEY_ecu"))
                .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/1000_USRCERT_ecu", "/mnt/product/ecuidentity/assets/0_USRCERT_ecu"))
                .WillRepeatedly(Return(false));
    EXPECT_CALL(*mockFileOperations, copyFile("/data/misc/keystore/user_0/1000_CACERT_ecu", "/mnt/product/ecuidentity/assets/0_CACERT_ecu"))
                .WillRepeatedly(Return(true));

    KeyOperations keyOperations(std::move(mockFileOperations));
    EXPECT_EQ(false, keyOperations.storeKey(1000, "ecu"));
}

TEST_F(KeyOperationsTest, restoreKeyCorrectParams)
{
    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);

    EXPECT_CALL(*mockFileOperations, copyFile("/mnt/product/ecuidentity/assets/0_USRPKEY_ecu", "/data/misc/keystore/user_0/1000_USRPKEY_ecu"))
                .Times(1)
                .WillOnce(Return(true));
    EXPECT_CALL(*mockFileOperations, copyFile("/mnt/product/ecuidentity/assets/.0_chr_USRPKEY_ecu", "/data/misc/keystore/user_0/.1000_chr_USRPKEY_ecu"))
                .Times(1)
                .WillOnce(Return(true));
    EXPECT_CALL(*mockFileOperations, copyFile("/mnt/product/ecuidentity/assets/0_USRCERT_ecu", "/data/misc/keystore/user_0/1000_USRCERT_ecu"))
                .Times(1)
                .WillOnce(Return(true));
    EXPECT_CALL(*mockFileOperations, copyFile("/mnt/product/ecuidentity/assets/0_CACERT_ecu", "/data/misc/keystore/user_0/1000_CACERT_ecu"))
                .Times(1)
                .WillOnce(Return(true));

    KeyOperations keyOperations(std::move(mockFileOperations));
    EXPECT_EQ(true, keyOperations.restoreKey(1000, "ecu"));
}

TEST_F(KeyOperationsTest, restoreKeyFileError)
{
    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);

    EXPECT_CALL(*mockFileOperations, copyFile("/mnt/product/ecuidentity/assets/0_USRPKEY_ecu", "/data/misc/keystore/user_0/1000_USRPKEY_ecu"))
                .WillRepeatedly(Return(false));
    EXPECT_CALL(*mockFileOperations, copyFile("/mnt/product/ecuidentity/assets/.0_chr_USRPKEY_ecu", "/data/misc/keystore/user_0/.1000_chr_USRPKEY_ecu"))
                .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockFileOperations, copyFile("/mnt/product/ecuidentity/assets/0_USRCERT_ecu", "/data/misc/keystore/user_0/1000_USRCERT_ecu"))
                .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockFileOperations, copyFile("/mnt/product/ecuidentity/assets/0_CACERT_ecu", "/data/misc/keystore/user_0/1000_CACERT_ecu"))
                .WillRepeatedly(Return(true));

    KeyOperations keyOperations(std::move(mockFileOperations));
    EXPECT_EQ(false, keyOperations.restoreKey(1000, "ecu"));
}

TEST_F(KeyOperationsTest, restoreKeyHiddenFileError)
{
    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);

    EXPECT_CALL(*mockFileOperations, copyFile("/mnt/product/ecuidentity/assets/0_USRPKEY_ecu", "/data/misc/keystore/user_0/1000_USRPKEY_ecu"))
                .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockFileOperations, copyFile("/mnt/product/ecuidentity/assets/.0_chr_USRPKEY_ecu", "/data/misc/keystore/user_0/.1000_chr_USRPKEY_ecu"))
                .WillRepeatedly(Return(false));
    EXPECT_CALL(*mockFileOperations, copyFile("/mnt/product/ecuidentity/assets/0_USRCERT_ecu", "/data/misc/keystore/user_0/1000_USRCERT_ecu"))
                .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockFileOperations, copyFile("/mnt/product/ecuidentity/assets/0_CACERT_ecu", "/data/misc/keystore/user_0/1000_CACERT_ecu"))
                .WillRepeatedly(Return(true));

    KeyOperations keyOperations(std::move(mockFileOperations));
    EXPECT_EQ(false, keyOperations.restoreKey(1000, "ecu"));
}

TEST_F(KeyOperationsTest, restoreKeyCertFileError)
{
    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);

    EXPECT_CALL(*mockFileOperations, copyFile("/mnt/product/ecuidentity/assets/0_USRPKEY_ecu", "/data/misc/keystore/user_0/1000_USRPKEY_ecu"))
                .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockFileOperations, copyFile("/mnt/product/ecuidentity/assets/.0_chr_USRPKEY_ecu", "/data/misc/keystore/user_0/.1000_chr_USRPKEY_ecu"))
                .WillRepeatedly(Return(true));
    EXPECT_CALL(*mockFileOperations, copyFile("/mnt/product/ecuidentity/assets/0_USRCERT_ecu", "/data/misc/keystore/user_0/1000_USRCERT_ecu"))
                .WillRepeatedly(Return(false));
    EXPECT_CALL(*mockFileOperations, copyFile("/mnt/product/ecuidentity/assets/0_CACERT_ecu", "/data/misc/keystore/user_0/1000_CACERT_ecu"))
                .WillRepeatedly(Return(true));

    KeyOperations keyOperations(std::move(mockFileOperations));
    EXPECT_EQ(false, keyOperations.restoreKey(1000, "ecu"));
}

TEST_F(KeyOperationsTest, removeKeyRemoveBackupKey)
{
    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);
    KeyOperations keyOperations(std::move(mockFileOperations));
    keyOperations.removeKey(1000, "ecu", true);
}

TEST_F(KeyOperationsTest, removeKey)
{
    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);
    KeyOperations keyOperations(std::move(mockFileOperations));
    keyOperations.removeKey(1000, "ecu", false);
}

} // ecucert
} // ahu
} // mitsubishielectric
} // com
