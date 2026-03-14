/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "MockFileOperations.h"
#include "PartitionManager.h"
#include "OemKeyManagerOperationStatus.h"
#include "KeyInstallCommonLogDog.h"

using namespace com::mitsubishielectric::ahu::libkeyinstallcommon;
using com::mitsubishielectric::ahu::libkeyinstalllogwrapper::LoggerType;

using ::testing::SetArgReferee;
using ::testing::AtLeast;
using ::testing::Return;
using ::testing::DoAll;
using ::testing::_;

auto keyName = std::string{"TrueClient"};
auto usbName = std::string{"TheFlesh"};
auto usbPath = "/storage/" + usbName;
auto usbPath1 = std::string{"/storage/"} + "anotherOne";
auto usbPathRawKeys = usbPath + "/rawkeys/";
auto usbPathRawKeys1 = usbPath1 + "/rawkeys/";

class PartitionManagerTest: public ::testing::Test
{
public:
    PartitionManagerTest()
    {
        GuardWrapperCommon::getGuard().getLogger()
                ->setType(LoggerType::NONE);
    }

    ~PartitionManagerTest()
    {
    }

    void SetUp()
    {
    }

    void TearDown()
    {
    }
};

TEST_F(PartitionManagerTest, readBlob_normal_flow_test1)
{
    std::vector<uint8_t> outBlob;
    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);
    EXPECT_CALL(*mockFileOperations, getFileContent("/mnt/vendor/oemkeys/blobs/" + keyName + "/blob", outBlob))
        .WillOnce(Return(IOErrorCodes::OK));

    PartitionManager oemKeysPartitionManager(std::move(mockFileOperations));
    EXPECT_EQ(OperationStatus::OK, oemKeysPartitionManager.readBlob(keyName, outBlob));
}

TEST_F(PartitionManagerTest, readBlob_negative_flow_test1)
{
    std::vector<uint8_t> outBlob;

    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);
    EXPECT_CALL(*mockFileOperations, getFileContent("/mnt/vendor/oemkeys/blobs/" + keyName + "/blob", outBlob))
        .WillOnce(Return(IOErrorCodes::OPEN_FAILED));

    PartitionManager oemKeysPartitionManager(std::move(mockFileOperations));
    EXPECT_EQ(OperationStatus::BLOB_READ_ERROR, oemKeysPartitionManager.readBlob(keyName, outBlob));
}

TEST_F(PartitionManagerTest, readRawKey_normal_flow_test1)
{
    std::vector<uint8_t> outBlob;

    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);
    EXPECT_CALL(*mockFileOperations, getSubFolders("/storage/"))
            .WillOnce(Return(std::vector({usbPath})));
    EXPECT_CALL(*mockFileOperations, access(usbPathRawKeys, _))
            .WillOnce(Return(IOErrorCodes::OK));
    EXPECT_CALL(*mockFileOperations, getFileContent(usbPathRawKeys + keyName + "/rawkey.p8",
                                                    outBlob))
        .WillOnce(Return(IOErrorCodes::OK));

    PartitionManager oemKeysPartitionManager(std::move(mockFileOperations));
    EXPECT_EQ(OperationStatus::OK, oemKeysPartitionManager.readRawKey(keyName, outBlob));
}

TEST_F(PartitionManagerTest, readRawKey_GoodWeatherSeveralUsbsFirstWithKeys)
{
    std::vector<uint8_t> outBlob;

    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);
    EXPECT_CALL(*mockFileOperations, getSubFolders("/storage/"))
            .WillOnce(Return(std::vector({usbPath, usbPath1})));
    EXPECT_CALL(*mockFileOperations, access(usbPathRawKeys, _))
            .WillOnce(Return(IOErrorCodes::OK));
    EXPECT_CALL(*mockFileOperations, getFileContent(usbPathRawKeys + keyName + "/rawkey.p8",
                                                    outBlob))
        .WillOnce(Return(IOErrorCodes::OK));

    PartitionManager oemKeysPartitionManager(std::move(mockFileOperations));
    EXPECT_EQ(OperationStatus::OK, oemKeysPartitionManager.readRawKey(keyName, outBlob));
}

TEST_F(PartitionManagerTest, readRawKey_GoodWeatherSeveralUsbsSecondWithKeys)
{
    std::vector<uint8_t> outBlob;

    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);
    EXPECT_CALL(*mockFileOperations, getSubFolders("/storage/"))
            .WillOnce(Return(std::vector({usbPath, usbPath1})));
    EXPECT_CALL(*mockFileOperations, access(usbPathRawKeys, _))
            .WillOnce(Return(IOErrorCodes::NO_ACCESS));
    EXPECT_CALL(*mockFileOperations, access(usbPathRawKeys1, _))
            .WillOnce(Return(IOErrorCodes::OK));
    EXPECT_CALL(*mockFileOperations, getFileContent(usbPathRawKeys1 + keyName + "/rawkey.p8",
                                                    outBlob))
        .WillOnce(Return(IOErrorCodes::OK));

    PartitionManager oemKeysPartitionManager(std::move(mockFileOperations));
    EXPECT_EQ(OperationStatus::OK, oemKeysPartitionManager.readRawKey(keyName, outBlob));
}

TEST_F(PartitionManagerTest, readRawKey_negative_flow_test1)
{
    std::vector<uint8_t> outBlob;

    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);
    EXPECT_CALL(*mockFileOperations, getSubFolders("/storage/"))
            .WillOnce(Return(std::vector({usbPath})));
    EXPECT_CALL(*mockFileOperations, access(usbPathRawKeys, _))
            .WillOnce(Return(IOErrorCodes::OK));
    EXPECT_CALL(*mockFileOperations, getFileContent(usbPathRawKeys + keyName + "/rawkey.p8",
                                                    outBlob))
        .WillOnce(Return(IOErrorCodes::OPEN_FAILED));

    PartitionManager oemKeysPartitionManager(std::move(mockFileOperations));
    EXPECT_EQ(OperationStatus::RAWKEY_READ_ERROR,
              oemKeysPartitionManager.readRawKey(keyName, outBlob));
}

TEST_F(PartitionManagerTest, readRawKey_StorageEmpty)
{
    std::vector<uint8_t> outBlob;

    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);
    EXPECT_CALL(*mockFileOperations, getSubFolders("/storage/"))
            .WillOnce(Return(std::vector<std::string>{}));

    PartitionManager oemKeysPartitionManager(std::move(mockFileOperations));
    EXPECT_EQ(OperationStatus::EXTERNAL_STORAGE_MISSING,
              oemKeysPartitionManager.readRawKey(keyName, outBlob));
}

TEST_F(PartitionManagerTest, readRawKey_StoragePresentWithNoKeys)
{
    std::vector<uint8_t> outBlob;

    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);
    EXPECT_CALL(*mockFileOperations, getSubFolders("/storage/"))
            .WillOnce(Return(std::vector({usbPath})));
    EXPECT_CALL(*mockFileOperations, access(usbPathRawKeys, _))
            .WillOnce(Return(IOErrorCodes::NO_ACCESS));

    PartitionManager oemKeysPartitionManager(std::move(mockFileOperations));
    EXPECT_EQ(OperationStatus::EXTERNAL_STORAGE_MISSING,
              oemKeysPartitionManager.readRawKey(keyName, outBlob));
}

TEST_F(PartitionManagerTest, readRawKey_StoragesPresentWithNoKeys)
{
    std::vector<uint8_t> outBlob;

    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);
    EXPECT_CALL(*mockFileOperations, getSubFolders("/storage/"))
            .WillOnce(Return(std::vector({usbPath, usbPath1})));
    EXPECT_CALL(*mockFileOperations, access(usbPathRawKeys, _))
            .WillOnce(Return(IOErrorCodes::NO_ACCESS));
    EXPECT_CALL(*mockFileOperations, access(usbPathRawKeys1, _))
            .WillOnce(Return(IOErrorCodes::NO_ACCESS));

    PartitionManager oemKeysPartitionManager(std::move(mockFileOperations));
    EXPECT_EQ(OperationStatus::EXTERNAL_STORAGE_MISSING, oemKeysPartitionManager
              .readRawKey(keyName, outBlob));
}

TEST_F(PartitionManagerTest, readInstalledKeysStatus_normal_flow_test1)
{
    std::vector<uint8_t> can_status;
    can_status.resize(8);
    can_status[0] = static_cast<uint8_t>(OperationStatus::BLOB_READ_ERROR);
    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);

    EXPECT_CALL(*mockFileOperations, getFileContent("/mnt/vendor/oemkeys/status/keyinstall", _))
        .WillOnce(DoAll(SetArgReferee<1>(can_status), Return(IOErrorCodes::OK)));

    PartitionManager oemKeysPartitionManager(std::move(mockFileOperations));
    EXPECT_NE(OperationStatus::KEY_INST_STATUS_READ_ERROR, oemKeysPartitionManager
              .readInstalledKeysStatus().errcode);
}

TEST_F(PartitionManagerTest, readInstalledKeysStatus_negative_flow_test1)
{
    std::vector<uint8_t> can_status;
    can_status.resize(7);

    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);
    EXPECT_CALL(*mockFileOperations, getFileContent("/mnt/vendor/oemkeys/status/keyinstall", _))
        .WillOnce(DoAll(SetArgReferee<1>(can_status), Return(IOErrorCodes::OK)));

    PartitionManager oemKeysPartitionManager(std::move(mockFileOperations));
    EXPECT_EQ(OperationStatus::KEY_INST_STATUS_READ_ERROR, oemKeysPartitionManager
              .readInstalledKeysStatus().errcode);
}

TEST_F(PartitionManagerTest, readInstalledKeysStatus_negative_flow_test2)
{
    std::vector<uint8_t> can_status;

    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);
    EXPECT_CALL(*mockFileOperations, getFileContent("/mnt/vendor/oemkeys/status/keyinstall", _))
        .WillOnce(Return(IOErrorCodes::OPEN_FAILED));

    PartitionManager oemKeysPartitionManager(std::move(mockFileOperations));
    EXPECT_EQ(OperationStatus::KEY_INST_STATUS_READ_ERROR, oemKeysPartitionManager
              .readInstalledKeysStatus().errcode);
}

TEST_F(PartitionManagerTest, saveBlob_normal_flow_test1)
{
    std::vector<uint8_t> blob;

    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);
    EXPECT_CALL(*mockFileOperations, putFileContent("/mnt/vendor/oemkeys/blobs/" + keyName + "/blob", blob, _))
        .WillOnce(Return(IOErrorCodes::OK));

    PartitionManager oemKeysPartitionManager(std::move(mockFileOperations));
    EXPECT_EQ(OperationStatus::OK, oemKeysPartitionManager.saveBlob(keyName,   blob));
}

TEST_F(PartitionManagerTest, saveBlob_negative_flow_test1)
{
    std::vector<uint8_t> blob;

    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);
    EXPECT_CALL(*mockFileOperations, putFileContent("/mnt/vendor/oemkeys/blobs/" + keyName + "/blob", blob, _))
        .WillOnce(Return(IOErrorCodes::OPEN_FAILED));

    PartitionManager oemKeysPartitionManager(std::move(mockFileOperations));
    EXPECT_EQ(OperationStatus::BLOB_WRITE_ERROR, oemKeysPartitionManager.saveBlob(keyName, blob));
}

TEST_F(PartitionManagerTest, saveInstalledKeysStatus_normal_flow_test1)
{
    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);
    EXPECT_CALL(*mockFileOperations, putFileContent("/mnt/vendor/oemkeys/status/keyinstall", _, _))
        .WillOnce(Return(IOErrorCodes::OK));

    PartitionManager oemKeysPartitionManager(std::move(mockFileOperations));
    EXPECT_EQ(OperationStatus::OK,
              oemKeysPartitionManager.saveInstalledKeysStatus(OperationStatus::BLOB_READ_ERROR));
}

TEST_F(PartitionManagerTest, saveInstalledKeysStatus_negative_flow_test1)
{
    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);
    EXPECT_CALL(*mockFileOperations, putFileContent("/mnt/vendor/oemkeys/status/keyinstall", _, _))
        .WillOnce(Return(IOErrorCodes::OPEN_FAILED));

    PartitionManager oemKeysPartitionManager(std::move(mockFileOperations));
    EXPECT_EQ(OperationStatus::KEY_INST_STATUS_WRITE_ERROR,
              oemKeysPartitionManager.saveInstalledKeysStatus(OperationStatus::BLOB_READ_ERROR));
}

TEST_F(PartitionManagerTest, removeBlob_GoodWeather)
{
    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);
    EXPECT_CALL(*mockFileOperations, removeFile("/mnt/vendor/oemkeys/blobs/" + keyName + "/blob"))
        .WillOnce(Return(IOErrorCodes::OK));

    PartitionManager oemKeysPartitionManager(std::move(mockFileOperations));
    EXPECT_EQ(OperationStatus::OK, oemKeysPartitionManager.removeBlob(keyName));
}

TEST_F(PartitionManagerTest, removeBlob_RemoveError)
{
    std::unique_ptr<MockFileOperations> mockFileOperations(new MockFileOperations);
    EXPECT_CALL(*mockFileOperations, removeFile("/mnt/vendor/oemkeys/blobs/" + keyName + "/blob"))
        .WillOnce(Return(IOErrorCodes::REMOVE_ERROR));

    PartitionManager oemKeysPartitionManager(std::move(mockFileOperations));
    EXPECT_EQ(OperationStatus::BLOB_REMOVE_ERROR, oemKeysPartitionManager.removeBlob(keyName));
}

