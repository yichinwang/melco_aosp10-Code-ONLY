/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <algorithm>

#include <gtest/gtest.h>
#include <gmock/gmock.h>

#include <openssl/cipher.h>

#include "MockPartitionManager.h"
#include "MockBlobManager.h"
#include "MockExternalStorageManager.h"
#include "MockFileOperations.h"
#include "MockInstallSequence.h"
#include "MockKeysKeeper.h"

#include "KeysInstaller.h"
#include "KeysInstallerLogDog.h"

using namespace com::mitsubishielectric::ahu::libkeyinstalldaemoncommunication;
using namespace com::mitsubishielectric::ahu::libkeyinstallcommon;
using namespace com::mitsubishielectric::ahu;
using namespace com::mitsubishielectric::ahu::libkeysinstaller;

using ::testing::SetArgReferee;
using ::testing::AtLeast;
using ::testing::Return;
using ::testing::DoAll;
using ::testing::_;

class KeysInstallerDevelopTest: public ::testing::Test
{
public:
    KeysInstallerDevelopTest()
    {
        GuardWrapperInst::getGuard().getLogger()
                ->setType(libkeyinstalllogwrapper::LoggerType::NONE);
    }

    void SetUp()
    {
        mockPartitionMan.reset(new MockPartitionManager);
        mockBlobMasterMan.reset(new MockBlobManager);
        mockKeysKeeper.reset(new MockKeysKeeper);
        mockInstallSequence.reset(new MockInstallSequence);
        mockExternalStorageManager = new MockExternalStorageManager();

        implUnderTest.reset(new KeysInstallerDevelopment(mockPartitionMan.get(), mockBlobMasterMan.get(),
                                                 mockKeysKeeper.get(), mockInstallSequence.get(),
                                                 mockExternalStorageManager));
    }

    std::unique_ptr<MockPartitionManager> mockPartitionMan;
    std::unique_ptr<MockBlobManager> mockBlobMasterMan;
    std::unique_ptr<MockKeysKeeper> mockKeysKeeper;
    std::unique_ptr<MockInstallSequence> mockInstallSequence;
    MockExternalStorageManager *mockExternalStorageManager = new MockExternalStorageManager();

    std::unique_ptr<KeysInstallerDevelopment> implUnderTest{new KeysInstallerDevelopment(
                    mockPartitionMan.get(), mockBlobMasterMan.get(),
                    mockKeysKeeper.get(), mockInstallSequence.get(),
                    mockExternalStorageManager)};
};

namespace {
KeyInfo clientKeyInfo{
    .keyName = "testName",
            .type = KM_KeyType::AES,
            .keySize = 32,
            .packagesNames = {"ready.package"},
            .defaultKeyRequired = false
};

bool testLambdaCallerForEachClient(std::function<bool(const KeyInfo &)> processClient) {
    return processClient(clientKeyInfo);
}

ValidationStatus testLambdaCallerValidateKeyBlob(const std::string &,
                                                 std::function<ValidationStatus(
                                         const KeyInfo &clientKeyInfo)> validateClientKey) {
    return validateClientKey(clientKeyInfo);
}

bool testLambdaCallerForEachClientWithCache(
        std::function<std::optional<std::vector<uint8_t>>(const std::string &keyName)>
        processClient) {
    return processClient(clientKeyInfo.keyName) == std::nullopt ? false : true;
}

bool testLambdaCallerForEachClientWithDefaultCache(
        std::function<std::optional<std::vector<uint8_t>>(const KeyInfo &, std::vector<uint8_t> &)>
        processClient) {
    std::vector<uint8_t> key;
    return processClient(clientKeyInfo, key) == std::nullopt ? false : true;
}

void externalStorageCallBack(std::function<void(std::string)> cb) {
    cb("");
}

}

TEST_F(KeysInstallerDevelopTest, start_IS_State_VERIFICATION_REQUIRED_Success)
{
    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(4).WillRepeatedly(Return(IS_State::VERIFICATION_REQUIRED));

    // The lambda calls part
    // Do it here to have access to the test class members
    EXPECT_CALL(*mockKeysKeeper, validateKeyBlob(_, _))
            .Times(1).WillOnce(Return(ValidationStatus::ALL_KEYS_VALID));

    /* cacheKeys */
    EXPECT_CALL(*mockKeysKeeper, forEachClientWithCache(_))
            .Times(1).WillOnce(Return(true));
    //

    /* startSequence */
    EXPECT_CALL(*mockKeysKeeper, forEachClient(_))
            .WillOnce(::testing::Invoke(testLambdaCallerForEachClient));

    EXPECT_CALL(*mockExternalStorageManager, start(_)).Times(1)
            .WillOnce(::testing::Invoke(externalStorageCallBack));

    EXPECT_CALL(*mockInstallSequence, changeState(IS_State::INSTALLED))
            .Times(1);

    EXPECT_CALL(*mockPartitionMan, saveInstalledKeysStatus(OperationStatus::OK))
            .Times(1);

    implUnderTest->startSequence();

    EXPECT_CALL(*mockExternalStorageManager, stop()).Times(1);
    implUnderTest->stopSequence();
}

TEST_F(KeysInstallerDevelopTest, start_IS_State_INSTALLED_verifyKeysSuccess)
{
    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(3).WillRepeatedly(Return(IS_State::INSTALLED));

    // The lambda calls part
    // Do it here to have access to the test class members
    EXPECT_CALL(*mockPartitionMan, readBlob(clientKeyInfo.keyName, _))
            .Times(1).WillOnce(Return(OperationStatus::OK));

    EXPECT_CALL(*mockBlobMasterMan, verifyKey(_, _))
            .Times(1).WillOnce(Return(true));
    //

    /* verifyKeys */
    EXPECT_CALL(*mockKeysKeeper, forEachClient(_))
            .WillOnce(::testing::Invoke(testLambdaCallerForEachClient));

    /* cacheKeys */
    EXPECT_CALL(*mockKeysKeeper, forEachClientWithCache(_))
            .WillOnce(Return(true));

    EXPECT_CALL(*mockExternalStorageManager, start(_))
            .WillOnce(::testing::Invoke(externalStorageCallBack));

    implUnderTest->startSequence();

    EXPECT_CALL(*mockExternalStorageManager, stop()).Times(1);
    implUnderTest->stopSequence();
}

TEST_F(KeysInstallerDevelopTest, start_IS_State_INSTALLED_verifyKeysReadBlobError)
{
    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(3).WillRepeatedly(Return(IS_State::INSTALLED));

    // The lambda calls part
    // Do it here to have access to the test class members
    EXPECT_CALL(*mockPartitionMan, readBlob(clientKeyInfo.keyName, _))
            .Times(1).WillOnce(Return(OperationStatus::BLOB_READ_ERROR));
    //

    /* verifyKeys */
    EXPECT_CALL(*mockKeysKeeper, forEachClient(_))
            .WillOnce(::testing::Invoke(testLambdaCallerForEachClient));

    /* upgradeAndCacheKeys */
    EXPECT_CALL(*mockKeysKeeper, forEachClientWithCache(_))
            .WillOnce(Return(true));

    EXPECT_CALL(*mockExternalStorageManager, start(_))
            .WillOnce(::testing::Invoke(externalStorageCallBack));

    implUnderTest->startSequence();

    EXPECT_CALL(*mockExternalStorageManager, stop()).Times(1);
    implUnderTest->stopSequence();
}

TEST_F(KeysInstallerDevelopTest, start_IS_State_INSTALLED_verifyKeysVerifyKeyError)
{
    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(3).WillRepeatedly(Return(IS_State::INSTALLED));

    // The lambda calls part
    // Do it here to have access to the test class members
    EXPECT_CALL(*mockPartitionMan, readBlob(clientKeyInfo.keyName, _))
            .Times(1).WillOnce(Return(OperationStatus::OK));

    EXPECT_CALL(*mockBlobMasterMan, verifyKey(_, _))
            .Times(1).WillOnce(Return(false));
    //

    /* verifyKeys */
    EXPECT_CALL(*mockKeysKeeper, forEachClient(_))
            .WillOnce(::testing::Invoke(testLambdaCallerForEachClient));

    /* upgradeAndCacheKeys */
    EXPECT_CALL(*mockKeysKeeper, forEachClientWithCache(_))
            .WillOnce(Return(true));

    EXPECT_CALL(*mockExternalStorageManager, start(_))
            .WillOnce(::testing::Invoke(externalStorageCallBack));

    implUnderTest->startSequence();

    EXPECT_CALL(*mockExternalStorageManager, stop()).Times(1);
    implUnderTest->stopSequence();
}

TEST_F(KeysInstallerDevelopTest, start_IS_State_INSTALLED_cacheKeysSuccess)
{
    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(3).WillRepeatedly(Return(IS_State::INSTALLED));

    /* verifyKeys */
    EXPECT_CALL(*mockKeysKeeper, forEachClient(_))
            .Times(1).WillOnce(Return(true));

    // The lambda calls part
    // Do it here to have access to the test class members
    EXPECT_CALL(*mockPartitionMan, readBlob(clientKeyInfo.keyName, _))
            .Times(1).WillOnce(Return(OperationStatus::OK));
    //

    /* cacheKeys */
    EXPECT_CALL(*mockKeysKeeper, forEachClientWithCache(_))
            .WillOnce(::testing::Invoke(testLambdaCallerForEachClientWithCache));

    EXPECT_CALL(*mockExternalStorageManager, start(_))
            .WillOnce(::testing::Invoke(externalStorageCallBack));

    implUnderTest->startSequence();

    EXPECT_CALL(*mockExternalStorageManager, stop()).Times(1);
    implUnderTest->stopSequence();
}

TEST_F(KeysInstallerDevelopTest, start_IS_State_INSTALLED_cacheKeysReadError)
{
    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(3).WillRepeatedly(Return(IS_State::INSTALLED));

    /* verifyKeys */
    EXPECT_CALL(*mockKeysKeeper, forEachClient(_))
            .Times(1).WillOnce(Return(true));

    // The lambda calls part
    // Do it here to have access to the test class members
    EXPECT_CALL(*mockPartitionMan, readBlob(clientKeyInfo.keyName, _))
            .Times(1).WillOnce(Return(OperationStatus::BLOB_READ_ERROR));
    //

    /* cacheKeys */
    EXPECT_CALL(*mockKeysKeeper, forEachClientWithCache(_))
            .WillOnce(::testing::Invoke(testLambdaCallerForEachClientWithCache));

    EXPECT_CALL(*mockExternalStorageManager, start(_))
            .WillOnce(::testing::Invoke(externalStorageCallBack));

    implUnderTest->startSequence();

    EXPECT_CALL(*mockExternalStorageManager, stop()).Times(1);
    implUnderTest->stopSequence();
}

TEST_F(KeysInstallerDevelopTest, start_IS_State_ERROR_cacheDefaultKeysSuccess)
{
    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(3).WillRepeatedly(Return(IS_State::ERROR));

    // The lambda calls part
    // Do it here to have access to the test class members
    EXPECT_CALL(*mockBlobMasterMan, importKey(_, _, _, _))
            .Times(1).WillOnce(Return(OperationStatus::OK));
    //

    /* cacheDefaultKeys */
    EXPECT_CALL(*mockKeysKeeper, forEachClientWithDefaultCache(_))
            .WillOnce(::testing::Invoke(testLambdaCallerForEachClientWithDefaultCache));

    EXPECT_CALL(*mockExternalStorageManager, start(_))
            .WillOnce(::testing::Invoke(externalStorageCallBack));

    /* installKeys */
    EXPECT_CALL(*mockKeysKeeper, forEachClient(_))
            .Times(1).WillOnce(Return(true));

    EXPECT_CALL(*mockInstallSequence, changeState(IS_State::VERIFICATION_REQUIRED))
            .Times(1);

    EXPECT_CALL(*mockPartitionMan, saveInstalledKeysStatus(OperationStatus::KEYS_VERIFICATION_REQUIRED))
            .Times(1);

    implUnderTest->startSequence();

    EXPECT_CALL(*mockExternalStorageManager, stop()).Times(1);
    implUnderTest->stopSequence();
}

TEST_F(KeysInstallerDevelopTest, start_IS_State_NOT_INSTALLED_cacheDefaultKeysSuccess)
{
    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(3).WillRepeatedly(Return(IS_State::NOT_INSTALLED));

    // The lambda calls part
    // Do it here to have access to the test class members
    EXPECT_CALL(*mockBlobMasterMan, importKey(_, _, _, _))
            .Times(1).WillOnce(Return(OperationStatus::OK));
    //

    /* cacheDefaultKeys */
    EXPECT_CALL(*mockKeysKeeper, forEachClientWithDefaultCache(_))
            .WillOnce(::testing::Invoke(testLambdaCallerForEachClientWithDefaultCache));

    EXPECT_CALL(*mockExternalStorageManager, start(_))
            .WillOnce(::testing::Invoke(externalStorageCallBack));

    /* installKeys */
    EXPECT_CALL(*mockKeysKeeper, forEachClient(_))
            .Times(1).WillOnce(Return(true));

    EXPECT_CALL(*mockInstallSequence, changeState(IS_State::VERIFICATION_REQUIRED))
            .Times(1);

    EXPECT_CALL(*mockPartitionMan, saveInstalledKeysStatus(OperationStatus::KEYS_VERIFICATION_REQUIRED))
            .Times(1);

    implUnderTest->startSequence();

    EXPECT_CALL(*mockExternalStorageManager, stop()).Times(1);
    implUnderTest->stopSequence();
}

TEST_F(KeysInstallerDevelopTest, start_IS_State_NOT_INSTALLED_cacheDefaultKeysImportKeyError)
{
    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(3).WillRepeatedly(Return(IS_State::NOT_INSTALLED));

    // The lambda calls part
    // Do it here to have access to the test class members
    EXPECT_CALL(*mockBlobMasterMan, importKey(_, _, _, _))
            .Times(1).WillOnce(Return(OperationStatus::IMPORT_KEY_ERROR));
    //

    /* cacheDefaultKeys */
    EXPECT_CALL(*mockKeysKeeper, forEachClientWithDefaultCache(_))
            .WillOnce(::testing::Invoke(testLambdaCallerForEachClientWithDefaultCache));

    EXPECT_CALL(*mockExternalStorageManager, start(_))
            .WillOnce(::testing::Invoke(externalStorageCallBack));

    /* installKeys */
    EXPECT_CALL(*mockKeysKeeper, forEachClient(_))
            .Times(1).WillOnce(Return(true));

    EXPECT_CALL(*mockInstallSequence, changeState(IS_State::VERIFICATION_REQUIRED))
            .Times(1);

    EXPECT_CALL(*mockPartitionMan, saveInstalledKeysStatus(OperationStatus::KEYS_VERIFICATION_REQUIRED))
            .Times(1);

    implUnderTest->startSequence();

    EXPECT_CALL(*mockExternalStorageManager, stop()).Times(1);
    implUnderTest->stopSequence();
}

TEST_F(KeysInstallerDevelopTest, start_IS_State_INSTALLED_upgradeAndCacheKeysSuccess)
{
    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(3).WillRepeatedly(Return(IS_State::INSTALLED));

    /* verifyKeys */
    EXPECT_CALL(*mockKeysKeeper, forEachClient(_))
            .Times(1).WillOnce(Return(false));

    // The lambda calls part
    // Do it here to have access to the test class members
    EXPECT_CALL(*mockPartitionMan, readBlob(clientKeyInfo.keyName, _))
            .Times(1).WillOnce(Return(OperationStatus::OK));

    EXPECT_CALL(*mockBlobMasterMan, upgradeKey(_, _))
            .Times(1).WillOnce(Return(true));

    EXPECT_CALL(*mockPartitionMan, saveBlob(clientKeyInfo.keyName, _))
            .Times(1).WillOnce(Return(OperationStatus::OK));
    //

    /* upgradeAndCacheKeys */
    EXPECT_CALL(*mockKeysKeeper, forEachClientWithCache(_))
            .WillOnce(::testing::Invoke(testLambdaCallerForEachClientWithCache));

    EXPECT_CALL(*mockExternalStorageManager, start(_))
            .WillOnce(::testing::Invoke(externalStorageCallBack));

    implUnderTest->startSequence();

    EXPECT_CALL(*mockExternalStorageManager, stop()).Times(1);
    implUnderTest->stopSequence();
}

TEST_F(KeysInstallerDevelopTest, start_IS_State_INSTALLED_upgradeAndCacheKeysReadBlobError)
{
    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(3).WillRepeatedly(Return(IS_State::INSTALLED));

    /* verifyKeys */
    EXPECT_CALL(*mockKeysKeeper, forEachClient(_))
            .Times(1).WillOnce(Return(false));

    // The lambda calls part
    // Do it here to have access to the test class members
    EXPECT_CALL(*mockPartitionMan, readBlob(clientKeyInfo.keyName, _))
            .Times(1).WillOnce(Return(OperationStatus::BLOB_READ_ERROR));
    //

    /* upgradeAndCacheKeys */
    EXPECT_CALL(*mockKeysKeeper, forEachClientWithCache(_))
            .WillOnce(::testing::Invoke(testLambdaCallerForEachClientWithCache));

    EXPECT_CALL(*mockExternalStorageManager, start(_))
            .WillOnce(::testing::Invoke(externalStorageCallBack));

    implUnderTest->startSequence();

    EXPECT_CALL(*mockExternalStorageManager, stop()).Times(1);
    implUnderTest->stopSequence();
}

TEST_F(KeysInstallerDevelopTest, start_IS_State_INSTALLED_upgradeAndCacheKeysUpgradeKeyError)
{
    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(3).WillRepeatedly(Return(IS_State::INSTALLED));

    /* verifyKeys */
    EXPECT_CALL(*mockKeysKeeper, forEachClient(_))
            .Times(1).WillOnce(Return(false));

    // The lambda calls part
    // Do it here to have access to the test class members
    EXPECT_CALL(*mockPartitionMan, readBlob(clientKeyInfo.keyName, _))
            .Times(1).WillOnce(Return(OperationStatus::OK));

    EXPECT_CALL(*mockBlobMasterMan, upgradeKey(_, _))
            .Times(1).WillOnce(Return(false));
    //

    /* upgradeAndCacheKeys */
    EXPECT_CALL(*mockKeysKeeper, forEachClientWithCache(_))
            .WillOnce(::testing::Invoke(testLambdaCallerForEachClientWithCache));

    EXPECT_CALL(*mockExternalStorageManager, start(_))
            .WillOnce(::testing::Invoke(externalStorageCallBack));

    implUnderTest->startSequence();

    EXPECT_CALL(*mockExternalStorageManager, stop()).Times(1);
    implUnderTest->stopSequence();
}

TEST_F(KeysInstallerDevelopTest, start_IS_State_INSTALLED_upgradeAndCacheKeysSaveBlobError)
{
    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(3).WillRepeatedly(Return(IS_State::INSTALLED));

    /* verifyKeys */
    EXPECT_CALL(*mockKeysKeeper, forEachClient(_))
            .Times(1).WillOnce(Return(false));

    // The lambda calls part
    // Do it here to have access to the test class members
    EXPECT_CALL(*mockPartitionMan, readBlob(clientKeyInfo.keyName, _))
            .Times(1).WillOnce(Return(OperationStatus::OK));

    EXPECT_CALL(*mockBlobMasterMan, upgradeKey(_, _))
            .Times(1).WillOnce(Return(true));

    EXPECT_CALL(*mockPartitionMan, saveBlob(clientKeyInfo.keyName, _))
            .Times(1).WillOnce(Return(OperationStatus::BLOB_WRITE_ERROR));
    //

    /* upgradeAndCacheKeys */
    EXPECT_CALL(*mockKeysKeeper, forEachClientWithCache(_))
            .WillOnce(::testing::Invoke(testLambdaCallerForEachClientWithCache));

    EXPECT_CALL(*mockExternalStorageManager, start(_))
            .WillOnce(::testing::Invoke(externalStorageCallBack));

    implUnderTest->startSequence();

    EXPECT_CALL(*mockExternalStorageManager, stop()).Times(1);
    implUnderTest->stopSequence();
}

TEST_F(KeysInstallerDevelopTest, installKeys_SuccessFromNotInstalledState)
{
    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(1).WillOnce(Return(IS_State::NOT_INSTALLED));
    EXPECT_CALL(*mockKeysKeeper, forEachClient(_))
            .WillOnce(Return(true));
    EXPECT_CALL(*mockPartitionMan, saveInstalledKeysStatus(_))
            .Times(1);
    EXPECT_CALL(*mockInstallSequence, changeState(IS_State::VERIFICATION_REQUIRED))
            .Times(1);

    ASSERT_TRUE(implUnderTest->installKeys());
}

TEST_F(KeysInstallerDevelopTest, installKeys_SuccessFromErrorState)
{
    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(1).WillOnce(Return(IS_State::ERROR));
    EXPECT_CALL(*mockKeysKeeper, forEachClient(_))
            .WillOnce(Return(true));
    EXPECT_CALL(*mockPartitionMan, saveInstalledKeysStatus(_))
            .Times(1);
    EXPECT_CALL(*mockInstallSequence, changeState(IS_State::VERIFICATION_REQUIRED))
            .Times(1);

    ASSERT_TRUE(implUnderTest->installKeys());
}

TEST_F(KeysInstallerDevelopTest, installKeys_Failed)
{
    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(1).WillOnce(Return(IS_State::NOT_INSTALLED));
    EXPECT_CALL(*mockKeysKeeper, forEachClient(_))
            .Times(2).WillRepeatedly(Return(false));
    EXPECT_CALL(*mockPartitionMan, saveInstalledKeysStatus(_))
            .Times(1);
    EXPECT_CALL(*mockInstallSequence, changeState(IS_State::ERROR))
            .Times(1);

    ASSERT_FALSE(implUnderTest->installKeys());
}

TEST_F(KeysInstallerDevelopTest, installKeys_IncorrectStateInstalled)
{
    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(1).WillOnce(Return(IS_State::INSTALLED));
    ASSERT_FALSE(implUnderTest->installKeys());
}

TEST_F(KeysInstallerDevelopTest, installKeys_IncorrectStateVerificationRequired)
{
    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(1).WillOnce(Return(IS_State::VERIFICATION_REQUIRED));
    ASSERT_FALSE(implUnderTest->installKeys());
}

TEST_F(KeysInstallerDevelopTest, installKeys_SuccessFullLambdaCheck)
{
    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(1).WillOnce(Return(IS_State::NOT_INSTALLED));

    // The lambda calls part
    // Do it here to have access to the test class members
    EXPECT_CALL(*mockPartitionMan, readRawKey(clientKeyInfo.keyName, _))
            .Times(1).WillOnce(Return(OperationStatus::OK));

    EXPECT_CALL(*mockBlobMasterMan, importKey(_, _, _, _))
            .Times(1).WillOnce(Return(OperationStatus::OK));

    EXPECT_CALL(*mockPartitionMan, saveBlob(clientKeyInfo.keyName, _))
            .Times(1).WillOnce(Return(OperationStatus::OK));
    //

    EXPECT_CALL(*mockKeysKeeper, forEachClient(_))
            .WillOnce(::testing::Invoke(testLambdaCallerForEachClient));

    EXPECT_CALL(*mockPartitionMan, saveInstalledKeysStatus(_))
            .Times(1);
    EXPECT_CALL(*mockInstallSequence, changeState(IS_State::VERIFICATION_REQUIRED))
            .Times(1);

    ASSERT_TRUE(implUnderTest->installKeys());
}

TEST_F(KeysInstallerDevelopTest, installKeys_LambdaCheckErrorReadRawKey)
{
    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(1).WillOnce(Return(IS_State::NOT_INSTALLED));

    // The lambda calls part
    // Do it here to have access to the test class members
    EXPECT_CALL(*mockPartitionMan, readRawKey(clientKeyInfo.keyName, _))
            .Times(1).WillOnce(Return(OperationStatus::BLOB_READ_ERROR));
    //

    EXPECT_CALL(*mockKeysKeeper, forEachClient(_))
            .Times(2).WillRepeatedly(::testing::Invoke(testLambdaCallerForEachClient));

    EXPECT_CALL(*mockPartitionMan, saveInstalledKeysStatus(_))
            .Times(1);
    EXPECT_CALL(*mockPartitionMan, removeBlob(_))
            .Times(1);
    EXPECT_CALL(*mockInstallSequence, changeState(IS_State::ERROR))
            .Times(1);
    EXPECT_CALL(*mockPartitionMan, readBlob(clientKeyInfo.keyName, _))
            .Times(1).WillOnce(Return(OperationStatus::BLOB_READ_ERROR));

    ASSERT_FALSE(implUnderTest->installKeys());
}

TEST_F(KeysInstallerDevelopTest, installKeys_LambdaCheckErrorImportKey)
{
    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(1).WillOnce(Return(IS_State::NOT_INSTALLED));

    // The lambda calls part
    // Do it here to have access to the test class members
    EXPECT_CALL(*mockPartitionMan, readRawKey(clientKeyInfo.keyName, _))
            .Times(1).WillOnce(Return(OperationStatus::OK));

    EXPECT_CALL(*mockBlobMasterMan, importKey(_, _, _, _))
            .Times(1).WillOnce(Return(OperationStatus::IMPORT_KEY_ERROR));
    //

    EXPECT_CALL(*mockKeysKeeper, forEachClient(_))
            .Times(2).WillRepeatedly(::testing::Invoke(testLambdaCallerForEachClient));

    EXPECT_CALL(*mockPartitionMan, saveInstalledKeysStatus(_))
            .Times(1);
    EXPECT_CALL(*mockPartitionMan, removeBlob(_))
            .Times(1);
    EXPECT_CALL(*mockInstallSequence, changeState(IS_State::ERROR))
            .Times(1);
    EXPECT_CALL(*mockBlobMasterMan, deleteKey(_))
            .Times(1).WillOnce(Return(false));
    EXPECT_CALL(*mockPartitionMan, readBlob(clientKeyInfo.keyName, _))
            .Times(1).WillOnce(Return(OperationStatus::BLOB_READ_ERROR));

    ASSERT_FALSE(implUnderTest->installKeys());
}

TEST_F(KeysInstallerDevelopTest, installKeys_LambdaCheckErrorSaveBlob)
{
    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(1).WillOnce(Return(IS_State::NOT_INSTALLED));

    // The lambda calls part
    // Do it here to have access to the test class members
    EXPECT_CALL(*mockPartitionMan, readRawKey(clientKeyInfo.keyName, _))
            .Times(1).WillOnce(Return(OperationStatus::OK));

    EXPECT_CALL(*mockBlobMasterMan, importKey(_, _, _, _))
            .Times(1).WillOnce(Return(OperationStatus::OK));

    EXPECT_CALL(*mockPartitionMan, saveBlob(clientKeyInfo.keyName, _))
            .Times(1).WillOnce(Return(OperationStatus::BLOB_WRITE_ERROR));
    //

    EXPECT_CALL(*mockKeysKeeper, forEachClient(_))
            .Times(2).WillRepeatedly(::testing::Invoke(testLambdaCallerForEachClient));

    EXPECT_CALL(*mockPartitionMan, saveInstalledKeysStatus(_))
            .Times(1);
    EXPECT_CALL(*mockPartitionMan, removeBlob(_))
            .Times(1);
    EXPECT_CALL(*mockInstallSequence, changeState(IS_State::ERROR))
            .Times(1);
    EXPECT_CALL(*mockPartitionMan, readBlob(clientKeyInfo.keyName, _))
            .Times(1).WillOnce(Return(OperationStatus::OK));
    EXPECT_CALL(*mockBlobMasterMan, deleteKey(_))
            .Times(1).WillOnce(Return(true));

    ASSERT_FALSE(implUnderTest->installKeys());
}

TEST_F(KeysInstallerDevelopTest, checkStoredKeyStatus_SuccessAllKeysValid)
{
    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(1).WillOnce(Return(IS_State::VERIFICATION_REQUIRED));

    EXPECT_CALL(*mockKeysKeeper, validateKeyBlob(_, _))
            .Times(1).WillOnce(Return(ValidationStatus::ALL_KEYS_VALID));

    EXPECT_CALL(*mockKeysKeeper, forEachClientWithCache(_))
            .Times(1).WillOnce(Return(true));

    EXPECT_CALL(*mockInstallSequence, changeState(IS_State::INSTALLED))
            .Times(1);

    EXPECT_CALL(*mockPartitionMan, saveInstalledKeysStatus(OperationStatus::OK))
            .Times(1);

    ASSERT_TRUE(implUnderTest->validateKey(clientKeyInfo.keyName, std::vector<uint8_t>()));
}

TEST_F(KeysInstallerDevelopTest, checkStoredKeyStatus_SuccessOneKeyValid)
{
    // The lambda calls part
    // Do it here to have access to the test class members
    EXPECT_CALL(*mockPartitionMan, readBlob(clientKeyInfo.keyName, _))
            .Times(1).WillOnce(Return(OperationStatus::OK));
    EXPECT_CALL(*mockBlobMasterMan, verifyKey(_, _, _))
            .Times(1).WillOnce(Return(true));
    //

    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(1).WillOnce(Return(IS_State::VERIFICATION_REQUIRED));

    EXPECT_CALL(*mockKeysKeeper, validateKeyBlob(_, _))
            .Times(1).WillOnce(::testing::Invoke(testLambdaCallerValidateKeyBlob));

    ASSERT_TRUE(implUnderTest->validateKey(clientKeyInfo.keyName, std::vector<uint8_t>()));
}

TEST_F(KeysInstallerDevelopTest, checkStoredKeyStatus_OneKeyValidCouldNotReadBlob)
{
    // The lambda calls part
    // Do it here to have access to the test class members
    EXPECT_CALL(*mockPartitionMan, readBlob(clientKeyInfo.keyName, _))
            .Times(1).WillOnce(Return(OperationStatus::BLOB_READ_ERROR));
    //

    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(1).WillOnce(Return(IS_State::VERIFICATION_REQUIRED));

    EXPECT_CALL(*mockKeysKeeper, validateKeyBlob(_, _))
            .Times(1).WillOnce(::testing::Invoke(testLambdaCallerValidateKeyBlob));

    ASSERT_FALSE(implUnderTest->validateKey(clientKeyInfo.keyName, std::vector<uint8_t>()));
}

TEST_F(KeysInstallerDevelopTest, checkStoredKeyStatus_SuccessButCouldNotCache)
{
    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(1).WillOnce(Return(IS_State::VERIFICATION_REQUIRED));

    EXPECT_CALL(*mockKeysKeeper, validateKeyBlob(_, _))
            .Times(1).WillOnce(Return(ValidationStatus::ALL_KEYS_VALID));

    EXPECT_CALL(*mockKeysKeeper, forEachClientWithCache(_))
            .Times(1).WillOnce(Return(false));

    EXPECT_CALL(*mockInstallSequence, changeState(IS_State::INSTALLED))
            .Times(1);

    EXPECT_CALL(*mockPartitionMan, saveInstalledKeysStatus(OperationStatus::OK))
            .Times(1);

    ASSERT_TRUE(implUnderTest->validateKey(clientKeyInfo.keyName, std::vector<uint8_t>()));
}

TEST_F(KeysInstallerDevelopTest, checkStoredKeyStatus_ErrorValidationFailed)
{
    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(1).WillOnce(Return(IS_State::VERIFICATION_REQUIRED));

    EXPECT_CALL(*mockKeysKeeper, validateKeyBlob(_, _))
            .Times(1).WillOnce(Return(ValidationStatus::PROVIDED_KEY_INVALID));

    EXPECT_CALL(*mockKeysKeeper, forEachClientWithDefaultCache(_))
            .Times(1).WillOnce(Return(true));

    EXPECT_CALL(*mockInstallSequence, changeState(IS_State::ERROR))
            .Times(1);

    // The lambda calls part
    // Do it here to have access to the test class members
    EXPECT_CALL(*mockPartitionMan, removeBlob(clientKeyInfo.keyName))
            .Times(1).WillOnce(Return(OperationStatus::OK));
    //

    EXPECT_CALL(*mockKeysKeeper, forEachClient(_))
            .WillOnce(::testing::Invoke(testLambdaCallerForEachClient));

    ASSERT_FALSE(implUnderTest->validateKey(clientKeyInfo.keyName, std::vector<uint8_t>()));
}

// TODO: rename to validateKey
TEST_F(KeysInstallerDevelopTest, checkStoredKeyStatus_ErrorValidationFailedRemoveFailed)
{
    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(1).WillOnce(Return(IS_State::VERIFICATION_REQUIRED));

    EXPECT_CALL(*mockKeysKeeper, validateKeyBlob(_, _))
            .Times(1).WillOnce(Return(ValidationStatus::PROVIDED_KEY_INVALID));

    EXPECT_CALL(*mockKeysKeeper, forEachClientWithDefaultCache(_))
            .Times(1).WillOnce(Return(true));

    EXPECT_CALL(*mockInstallSequence, changeState(IS_State::ERROR))
            .Times(1);

    // The lambda calls part
    // Do it here to have access to the test class members
    EXPECT_CALL(*mockPartitionMan, removeBlob(clientKeyInfo.keyName))
            .Times(1).WillOnce(Return(OperationStatus::BLOB_REMOVE_ERROR));
    //

    EXPECT_CALL(*mockKeysKeeper, forEachClient(_))
            .WillOnce(::testing::Invoke(testLambdaCallerForEachClient));

    ASSERT_FALSE(implUnderTest->validateKey(clientKeyInfo.keyName, std::vector<uint8_t>()));
}

TEST_F(KeysInstallerDevelopTest, checkStoredKeyStatus_ErrorValidationFailedCacheFailed)
{
    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(1).WillOnce(Return(IS_State::VERIFICATION_REQUIRED));

    EXPECT_CALL(*mockKeysKeeper, validateKeyBlob(_, _))
            .Times(1).WillOnce(Return(ValidationStatus::PROVIDED_KEY_INVALID));

    EXPECT_CALL(*mockKeysKeeper, forEachClientWithDefaultCache(_))
            .Times(1).WillOnce(Return(false));

    EXPECT_CALL(*mockInstallSequence, changeState(IS_State::ERROR))
            .Times(1);

    EXPECT_CALL(*mockKeysKeeper, forEachClient(_))
            .Times(1).WillOnce(Return(false));

    ASSERT_FALSE(implUnderTest->validateKey(clientKeyInfo.keyName, std::vector<uint8_t>()));
}

TEST_F(KeysInstallerDevelopTest, checkStoredKeyStatus_Error)
{
    EXPECT_CALL(*mockInstallSequence, getState())
            .Times(1).WillOnce(Return(IS_State::ERROR));

    ASSERT_FALSE(implUnderTest->validateKey(clientKeyInfo.keyName, std::vector<uint8_t>()));
}
