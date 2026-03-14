/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "PnetVehicleLineConfigPathProvider.h"
#include "MockConfigMsgLoggerWrapper.h"
#include "MockIConfigPathTypeChecker.h"
#include "MockIFileSystem.h"
#include "MockIVehicleLineConfStateChecker.h"
#include "MockIVehicleLineProvider.h"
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

class PnetVehicleLineConfigPathProviderTest : public ::testing::Test {
public:
    ~PnetVehicleLineConfigPathProviderTest() { TerminateVehicleInfoDaemonLogMessages(); }

    PnetVehicleLineConfigPathProviderTest()
        : mConfigsPath{"some/path/"}
        , mEmptyPath{""}
        , mConfigFileName{"ConfigFileName"}
        , mConfigFileNames{mConfigFileName}
        , mPnetVehicleLine{"VehicleLine"}
    {
        InitializeVehicleInfoDaemonLogMessages();

        ON_CALL(mMockIFileSystem, listDirContent(mConfigsPath))
            .WillByDefault(Return(mConfigFileNames));

        ON_CALL(mMockIVehicleLineProvider, getPnetVehicleLine())
            .WillByDefault(Return(mPnetVehicleLine));
    }

protected:
    NiceMock<MockIFileSystem> mMockIFileSystem;
    NiceMock<MockIVehicleLineProvider> mMockIVehicleLineProvider;
    NiceMock<MockIConfigPathTypeChecker> mMockIConfigPathTypeChecker;
    NiceMock<MockIVehicleLineConfStateChecker> mMockIVehicleLineConfStateChecker;
    NiceMock<MockConfigMsgLoggerWrapper> mMockConfigMsgLoggerWrapper;

    const std::string mConfigsPath;
    const std::string mEmptyPath;
    const std::string mConfigFileName;
    const std::vector<std::string> mConfigFileNames;
    const std::string mPnetVehicleLine;
};

TEST_F(PnetVehicleLineConfigPathProviderTest, returns_valid_RX_config_path)
{
    EXPECT_CALL(mMockIVehicleLineConfStateChecker, isValidPnetVehicleLineConfig())
        .WillOnce(Return(true));

    EXPECT_CALL(mMockIConfigPathTypeChecker, isPnetVehicleLineConfigFile(mConfigFileName))
        .WillOnce(Return(true));

    EXPECT_CALL(mMockIConfigPathTypeChecker, isRxConfigFile(mConfigFileName))
        .WillOnce(Return(true));

    EXPECT_CALL(mMockIConfigPathTypeChecker,
                isConfigFileForVehicleModel(mConfigFileName, mPnetVehicleLine))
        .WillOnce(Return(true));

    PnetVehicleLineConfigPathProvider configPathProvider{mMockIFileSystem,
                                                         mConfigsPath,
                                                         mMockIVehicleLineProvider,
                                                         mMockIVehicleLineConfStateChecker,
                                                         mMockIConfigPathTypeChecker,
                                                         mMockConfigMsgLoggerWrapper};

    ASSERT_THAT(configPathProvider.getRxConfigPath(), Eq(mConfigsPath + mConfigFileName));
}

TEST_F(PnetVehicleLineConfigPathProviderTest, returns_valid_TX_config_path)
{
    EXPECT_CALL(mMockIVehicleLineConfStateChecker, isValidPnetVehicleLineConfig())
        .WillOnce(Return(true));

    EXPECT_CALL(mMockIConfigPathTypeChecker, isPnetVehicleLineConfigFile(mConfigFileName))
        .WillOnce(Return(true));

    EXPECT_CALL(mMockIConfigPathTypeChecker, isTxConfigFile(mConfigFileName))
        .WillOnce(Return(true));

    EXPECT_CALL(mMockIConfigPathTypeChecker,
                isConfigFileForVehicleModel(mConfigFileName, mPnetVehicleLine))
        .WillOnce(Return(true));

    PnetVehicleLineConfigPathProvider configPathProvider{mMockIFileSystem,
                                                         mConfigsPath,
                                                         mMockIVehicleLineProvider,
                                                         mMockIVehicleLineConfStateChecker,
                                                         mMockIConfigPathTypeChecker,
                                                         mMockConfigMsgLoggerWrapper};

    ASSERT_THAT(configPathProvider.getTxConfigPath(), Eq(mConfigsPath + mConfigFileName));
}

TEST_F(PnetVehicleLineConfigPathProviderTest,
       returns_empty_RX_path_if_Pnet_Vehicle_Line_Configuration_is_invalid)
{
    EXPECT_CALL(mMockIVehicleLineConfStateChecker, isValidPnetVehicleLineConfig())
        .WillOnce(Return(false));

    PnetVehicleLineConfigPathProvider configPathProvider{mMockIFileSystem,
                                                         mConfigsPath,
                                                         mMockIVehicleLineProvider,
                                                         mMockIVehicleLineConfStateChecker,
                                                         mMockIConfigPathTypeChecker,
                                                         mMockConfigMsgLoggerWrapper};

    ASSERT_THAT(configPathProvider.getRxConfigPath(), Eq(mEmptyPath));
}

TEST_F(PnetVehicleLineConfigPathProviderTest,
       returns_empty_TX_path_if_Pnet_Vehicle_Line_Configuration_is_invalid)
{
    EXPECT_CALL(mMockIVehicleLineConfStateChecker, isValidPnetVehicleLineConfig())
        .WillOnce(Return(false));

    PnetVehicleLineConfigPathProvider configPathProvider{mMockIFileSystem,
                                                         mConfigsPath,
                                                         mMockIVehicleLineProvider,
                                                         mMockIVehicleLineConfStateChecker,
                                                         mMockIConfigPathTypeChecker,
                                                         mMockConfigMsgLoggerWrapper};

    ASSERT_THAT(configPathProvider.getTxConfigPath(), Eq(mEmptyPath));
}

TEST_F(PnetVehicleLineConfigPathProviderTest,
       returns_empty_RX_path_if_config_file_for_required_Pnet_Vehicle_Line_is_not_found)
{
    EXPECT_CALL(mMockIVehicleLineConfStateChecker, isValidPnetVehicleLineConfig())
        .WillOnce(Return(true));

    EXPECT_CALL(mMockIConfigPathTypeChecker, isPnetVehicleLineConfigFile(mConfigFileName))
        .WillOnce(Return(true));

    EXPECT_CALL(mMockIConfigPathTypeChecker, isRxConfigFile(mConfigFileName))
        .WillOnce(Return(true));

    EXPECT_CALL(mMockIConfigPathTypeChecker,
                isConfigFileForVehicleModel(mConfigFileName, mPnetVehicleLine))
        .WillOnce(Return(false));

    PnetVehicleLineConfigPathProvider configPathProvider{mMockIFileSystem,
                                                         mConfigsPath,
                                                         mMockIVehicleLineProvider,
                                                         mMockIVehicleLineConfStateChecker,
                                                         mMockIConfigPathTypeChecker,
                                                         mMockConfigMsgLoggerWrapper};

    ASSERT_THAT(configPathProvider.getRxConfigPath(), Eq(mEmptyPath));
}

TEST_F(PnetVehicleLineConfigPathProviderTest,
       returns_empty_TX_path_if_config_file_for_required_Pnet_Vehicle_Line_is_not_found)
{
    EXPECT_CALL(mMockIVehicleLineConfStateChecker, isValidPnetVehicleLineConfig())
        .WillOnce(Return(true));

    EXPECT_CALL(mMockIConfigPathTypeChecker, isPnetVehicleLineConfigFile(mConfigFileName))
        .WillOnce(Return(true));

    EXPECT_CALL(mMockIConfigPathTypeChecker, isTxConfigFile(mConfigFileName))
        .WillOnce(Return(true));

    EXPECT_CALL(mMockIConfigPathTypeChecker,
                isConfigFileForVehicleModel(mConfigFileName, mPnetVehicleLine))
        .WillOnce(Return(false));

    PnetVehicleLineConfigPathProvider configPathProvider{mMockIFileSystem,
                                                         mConfigsPath,
                                                         mMockIVehicleLineProvider,
                                                         mMockIVehicleLineConfStateChecker,
                                                         mMockIConfigPathTypeChecker,
                                                         mMockConfigMsgLoggerWrapper};

    ASSERT_THAT(configPathProvider.getTxConfigPath(), Eq(mEmptyPath));
}

TEST_F(PnetVehicleLineConfigPathProviderTest,
       returns_empty_RX_path_if_RX_config_file_for_required_Pnet_Vehicle_Line_is_not_found)
{
    EXPECT_CALL(mMockIVehicleLineConfStateChecker, isValidPnetVehicleLineConfig())
        .WillOnce(Return(true));

    EXPECT_CALL(mMockIConfigPathTypeChecker, isPnetVehicleLineConfigFile(mConfigFileName))
        .WillOnce(Return(true));

    EXPECT_CALL(mMockIConfigPathTypeChecker, isRxConfigFile(mConfigFileName))
        .WillOnce(Return(false));

    PnetVehicleLineConfigPathProvider configPathProvider{mMockIFileSystem,
                                                         mConfigsPath,
                                                         mMockIVehicleLineProvider,
                                                         mMockIVehicleLineConfStateChecker,
                                                         mMockIConfigPathTypeChecker,
                                                         mMockConfigMsgLoggerWrapper};

    ASSERT_THAT(configPathProvider.getRxConfigPath(), Eq(mEmptyPath));
}

TEST_F(PnetVehicleLineConfigPathProviderTest,
       returns_empty_TX_path_if_TX_config_file_for_required_Pnet_Vehicle_Line_is_not_found)
{
    EXPECT_CALL(mMockIVehicleLineConfStateChecker, isValidPnetVehicleLineConfig())
        .WillOnce(Return(true));

    EXPECT_CALL(mMockIConfigPathTypeChecker, isPnetVehicleLineConfigFile(mConfigFileName))
        .WillOnce(Return(true));

    EXPECT_CALL(mMockIConfigPathTypeChecker, isTxConfigFile(mConfigFileName))
        .WillOnce(Return(false));

    PnetVehicleLineConfigPathProvider configPathProvider{mMockIFileSystem,
                                                         mConfigsPath,
                                                         mMockIVehicleLineProvider,
                                                         mMockIVehicleLineConfStateChecker,
                                                         mMockIConfigPathTypeChecker,
                                                         mMockConfigMsgLoggerWrapper};

    ASSERT_THAT(configPathProvider.getTxConfigPath(), Eq(mEmptyPath));
}

TEST_F(PnetVehicleLineConfigPathProviderTest,
       returns_empty_RX_path_if_Pnet_Vehicle_Line_config_file_is_not_found)
{
    EXPECT_CALL(mMockIVehicleLineConfStateChecker, isValidPnetVehicleLineConfig())
        .WillOnce(Return(true));

    EXPECT_CALL(mMockIConfigPathTypeChecker, isPnetVehicleLineConfigFile(mConfigFileName))
        .WillOnce(Return(false));

    PnetVehicleLineConfigPathProvider configPathProvider{mMockIFileSystem,
                                                         mConfigsPath,
                                                         mMockIVehicleLineProvider,
                                                         mMockIVehicleLineConfStateChecker,
                                                         mMockIConfigPathTypeChecker,
                                                         mMockConfigMsgLoggerWrapper};

    ASSERT_THAT(configPathProvider.getRxConfigPath(), Eq(mEmptyPath));
}

TEST_F(PnetVehicleLineConfigPathProviderTest,
       returns_empty_TX_path_if_Pnet_Vehicle_Line_config_file_is_not_found)
{
    EXPECT_CALL(mMockIVehicleLineConfStateChecker, isValidPnetVehicleLineConfig())
        .WillOnce(Return(true));

    EXPECT_CALL(mMockIConfigPathTypeChecker, isPnetVehicleLineConfigFile(mConfigFileName))
        .WillOnce(Return(false));

    PnetVehicleLineConfigPathProvider configPathProvider{mMockIFileSystem,
                                                         mConfigsPath,
                                                         mMockIVehicleLineProvider,
                                                         mMockIVehicleLineConfStateChecker,
                                                         mMockIConfigPathTypeChecker,
                                                         mMockConfigMsgLoggerWrapper};

    ASSERT_THAT(configPathProvider.getTxConfigPath(), Eq(mEmptyPath));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
