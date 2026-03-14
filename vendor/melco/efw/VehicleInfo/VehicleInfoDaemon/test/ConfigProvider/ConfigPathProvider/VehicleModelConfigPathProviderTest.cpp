/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleModelConfigPathProvider.h"
#include "MockConfigMsgLoggerWrapper.h"
#include "MockIConfigPathTypeChecker.h"
#include "MockIFileSystem.h"
#include "MockIVehicleModelProvider.h"
#include "VehicleInfoDaemonLog.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::_;
using ::testing::Eq;
using ::testing::NiceMock;
using ::testing::Return;

class VehicleModelConfigPathProviderTest : public ::testing::Test {
public:
    ~VehicleModelConfigPathProviderTest() { TerminateVehicleInfoDaemonLogMessages(); }

    VehicleModelConfigPathProviderTest()
        : mConfigsPath{"some/path/"}
        , mEmptyPath{""}
        , mConfigFileName{"ConfigFileName"}
        , mConfigFileNames{mConfigFileName}
        , mVehicleModel{"VehicleModel"}
        , mVehicleModelWithSlash{"Vehicle/Model"}
        , mVehicleModelWithUnderscore{"Vehicle_Model"}
    {
        InitializeVehicleInfoDaemonLogMessages();

        ON_CALL(mMockIFileSystem, listDirContent(mConfigsPath))
            .WillByDefault(Return(mConfigFileNames));

        ON_CALL(mMockIVehicleModelProvider, getVehicleModel()).WillByDefault(Return(mVehicleModel));
    }

protected:
    NiceMock<MockIFileSystem> mMockIFileSystem;
    NiceMock<MockIVehicleModelProvider> mMockIVehicleModelProvider;
    NiceMock<MockIConfigPathTypeChecker> mMockIConfigPathTypeChecker;
    NiceMock<MockConfigMsgLoggerWrapper> mMockConfigMsgLoggerWrapper;

    const std::string mConfigsPath;
    const std::string mEmptyPath;
    const std::string mConfigFileName;
    const std::vector<std::string> mConfigFileNames;
    const std::string mVehicleModel;
    const std::string mVehicleModelWithSlash;
    const std::string mVehicleModelWithUnderscore;
};

TEST_F(VehicleModelConfigPathProviderTest, returns_valid_RX_config_path)
{
    EXPECT_CALL(mMockIConfigPathTypeChecker, isRxConfigFile(mConfigFileName))
        .WillOnce(Return(true));

    EXPECT_CALL(mMockIConfigPathTypeChecker,
                isConfigFileForVehicleModel(mConfigFileName, mVehicleModel))
        .WillOnce(Return(true));

    VehicleModelConfigPathProvider configPathProvider{
        mMockIFileSystem, mConfigsPath, mMockIVehicleModelProvider, mMockIConfigPathTypeChecker,
        mMockConfigMsgLoggerWrapper};

    ASSERT_THAT(configPathProvider.getRxConfigPath(), Eq(mConfigsPath + mConfigFileName));
}

TEST_F(VehicleModelConfigPathProviderTest, returns_valid_TX_config_path)
{
    EXPECT_CALL(mMockIConfigPathTypeChecker, isTxConfigFile(mConfigFileName))
        .WillOnce(Return(true));

    EXPECT_CALL(mMockIConfigPathTypeChecker,
                isConfigFileForVehicleModel(mConfigFileName, mVehicleModel))
        .WillOnce(Return(true));

    VehicleModelConfigPathProvider configPathProvider{
        mMockIFileSystem, mConfigsPath, mMockIVehicleModelProvider, mMockIConfigPathTypeChecker,
        mMockConfigMsgLoggerWrapper};

    ASSERT_THAT(configPathProvider.getTxConfigPath(), Eq(mConfigsPath + mConfigFileName));
}

TEST_F(VehicleModelConfigPathProviderTest, returns_empty_RX_path_if_Vehicle_Model_is_empty)
{
    EXPECT_CALL(mMockIVehicleModelProvider, getVehicleModel()).WillOnce(Return(mEmptyPath));

    VehicleModelConfigPathProvider configPathProvider{
        mMockIFileSystem, mConfigsPath, mMockIVehicleModelProvider, mMockIConfigPathTypeChecker,
        mMockConfigMsgLoggerWrapper};

    ASSERT_THAT(configPathProvider.getRxConfigPath(), Eq(mEmptyPath));
}

TEST_F(VehicleModelConfigPathProviderTest, returns_empty_TX_path_if_Vehicle_Model_is_empty)
{
    EXPECT_CALL(mMockIVehicleModelProvider, getVehicleModel()).WillOnce(Return(mEmptyPath));

    VehicleModelConfigPathProvider configPathProvider{
        mMockIFileSystem, mConfigsPath, mMockIVehicleModelProvider, mMockIConfigPathTypeChecker,
        mMockConfigMsgLoggerWrapper};

    ASSERT_THAT(configPathProvider.getTxConfigPath(), Eq(mEmptyPath));
}

TEST_F(VehicleModelConfigPathProviderTest,
       returns_empty_RX_path_if_config_file_for_required_Vehicle_Model_is_not_found)
{
    EXPECT_CALL(mMockIConfigPathTypeChecker, isRxConfigFile(mConfigFileName))
        .WillOnce(Return(true));

    EXPECT_CALL(mMockIConfigPathTypeChecker,
                isConfigFileForVehicleModel(mConfigFileName, mVehicleModel))
        .WillOnce(Return(false));

    VehicleModelConfigPathProvider configPathProvider{
        mMockIFileSystem, mConfigsPath, mMockIVehicleModelProvider, mMockIConfigPathTypeChecker,
        mMockConfigMsgLoggerWrapper};

    ASSERT_THAT(configPathProvider.getRxConfigPath(), Eq(mEmptyPath));
}

TEST_F(VehicleModelConfigPathProviderTest,
       returns_empty_TX_path_if_config_file_for_required_Vehicle_Model_is_not_found)
{
    EXPECT_CALL(mMockIConfigPathTypeChecker, isTxConfigFile(mConfigFileName))
        .WillOnce(Return(true));

    EXPECT_CALL(mMockIConfigPathTypeChecker,
                isConfigFileForVehicleModel(mConfigFileName, mVehicleModel))
        .WillOnce(Return(false));

    VehicleModelConfigPathProvider configPathProvider{
        mMockIFileSystem, mConfigsPath, mMockIVehicleModelProvider, mMockIConfigPathTypeChecker,
        mMockConfigMsgLoggerWrapper};

    ASSERT_THAT(configPathProvider.getTxConfigPath(), Eq(mEmptyPath));
}

TEST_F(VehicleModelConfigPathProviderTest,
       returns_empty_RX_path_if_RX_config_file_for_required_Vehicle_Model_is_not_found)
{
    EXPECT_CALL(mMockIConfigPathTypeChecker, isRxConfigFile(mConfigFileName))
        .WillOnce(Return(false));

    VehicleModelConfigPathProvider configPathProvider{
        mMockIFileSystem, mConfigsPath, mMockIVehicleModelProvider, mMockIConfigPathTypeChecker,
        mMockConfigMsgLoggerWrapper};

    ASSERT_THAT(configPathProvider.getRxConfigPath(), Eq(mEmptyPath));
}

TEST_F(VehicleModelConfigPathProviderTest,
       returns_empty_TX_path_if_TX_config_file_for_required_Vehicle_Model_is_not_found)
{
    EXPECT_CALL(mMockIConfigPathTypeChecker, isTxConfigFile(mConfigFileName))
        .WillOnce(Return(false));

    VehicleModelConfigPathProvider configPathProvider{
        mMockIFileSystem, mConfigsPath, mMockIVehicleModelProvider, mMockIConfigPathTypeChecker,
        mMockConfigMsgLoggerWrapper};

    ASSERT_THAT(configPathProvider.getTxConfigPath(), Eq(mEmptyPath));
}

TEST_F(VehicleModelConfigPathProviderTest,
       for_RX_config_path_replaces_Slashes_with_Underscores_in_Vehicle_Model)
{
    EXPECT_CALL(mMockIVehicleModelProvider, getVehicleModel())
        .WillOnce(Return(mVehicleModelWithSlash));

    EXPECT_CALL(mMockIConfigPathTypeChecker, isRxConfigFile(mConfigFileName))
        .WillOnce(Return(true));

    EXPECT_CALL(mMockIConfigPathTypeChecker,
                isConfigFileForVehicleModel(_, mVehicleModelWithUnderscore))
        .WillOnce(Return(true));

    VehicleModelConfigPathProvider configPathProvider{
        mMockIFileSystem, mConfigsPath, mMockIVehicleModelProvider, mMockIConfigPathTypeChecker,
        mMockConfigMsgLoggerWrapper};

    ASSERT_THAT(configPathProvider.getRxConfigPath(), Eq(mConfigsPath + mConfigFileName));
}

TEST_F(VehicleModelConfigPathProviderTest,
       for_TX_config_path_replaces_Slashes_with_Underscores_in_Vehicle_Model)
{
    EXPECT_CALL(mMockIVehicleModelProvider, getVehicleModel())
        .WillOnce(Return(mVehicleModelWithSlash));

    EXPECT_CALL(mMockIConfigPathTypeChecker, isTxConfigFile(mConfigFileName))
        .WillOnce(Return(true));

    EXPECT_CALL(mMockIConfigPathTypeChecker,
                isConfigFileForVehicleModel(_, mVehicleModelWithUnderscore))
        .WillOnce(Return(true));

    VehicleModelConfigPathProvider configPathProvider{
        mMockIFileSystem, mConfigsPath, mMockIVehicleModelProvider, mMockIConfigPathTypeChecker,
        mMockConfigMsgLoggerWrapper};

    ASSERT_THAT(configPathProvider.getTxConfigPath(), Eq(mConfigsPath + mConfigFileName));
}

TEST_F(VehicleModelConfigPathProviderTest,
       returns_empty_RX_path_if_config_file_defines_Vehicle_Line)
{
    EXPECT_CALL(mMockIVehicleModelProvider, getVehicleModel()).WillOnce(Return(mVehicleModel));

    EXPECT_CALL(mMockIConfigPathTypeChecker, isVehicleLineConfigFile(mConfigFileName))
        .WillOnce(Return(true));

    VehicleModelConfigPathProvider configPathProvider{
        mMockIFileSystem, mConfigsPath, mMockIVehicleModelProvider, mMockIConfigPathTypeChecker,
        mMockConfigMsgLoggerWrapper};

    ASSERT_THAT(configPathProvider.getRxConfigPath(), Eq(mEmptyPath));
}

TEST_F(VehicleModelConfigPathProviderTest,
       returns_empty_TX_path_if_config_file_defines_Vehicle_Line)
{
    EXPECT_CALL(mMockIVehicleModelProvider, getVehicleModel()).WillOnce(Return(mVehicleModel));

    EXPECT_CALL(mMockIConfigPathTypeChecker, isVehicleLineConfigFile(mConfigFileName))
        .WillOnce(Return(true));

    VehicleModelConfigPathProvider configPathProvider{
        mMockIFileSystem, mConfigsPath, mMockIVehicleModelProvider, mMockIConfigPathTypeChecker,
        mMockConfigMsgLoggerWrapper};

    ASSERT_THAT(configPathProvider.getTxConfigPath(), Eq(mEmptyPath));
}

TEST_F(VehicleModelConfigPathProviderTest,
       returns_empty_RX_path_if_config_file_defines_Pnet_Vehicle_Line)
{
    EXPECT_CALL(mMockIVehicleModelProvider, getVehicleModel()).WillOnce(Return(mVehicleModel));

    EXPECT_CALL(mMockIConfigPathTypeChecker, isPnetVehicleLineConfigFile(mConfigFileName))
        .WillOnce(Return(true));

    VehicleModelConfigPathProvider configPathProvider{
        mMockIFileSystem, mConfigsPath, mMockIVehicleModelProvider, mMockIConfigPathTypeChecker,
        mMockConfigMsgLoggerWrapper};

    ASSERT_THAT(configPathProvider.getRxConfigPath(), Eq(mEmptyPath));
}

TEST_F(VehicleModelConfigPathProviderTest,
       returns_empty_TX_path_if_config_file_defines_Pnet_Vehicle_Line)
{
    EXPECT_CALL(mMockIVehicleModelProvider, getVehicleModel()).WillOnce(Return(mVehicleModel));

    EXPECT_CALL(mMockIConfigPathTypeChecker, isPnetVehicleLineConfigFile(mConfigFileName))
        .WillOnce(Return(true));

    VehicleModelConfigPathProvider configPathProvider{
        mMockIFileSystem, mConfigsPath, mMockIVehicleModelProvider, mMockIConfigPathTypeChecker,
        mMockConfigMsgLoggerWrapper};

    ASSERT_THAT(configPathProvider.getTxConfigPath(), Eq(mEmptyPath));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
