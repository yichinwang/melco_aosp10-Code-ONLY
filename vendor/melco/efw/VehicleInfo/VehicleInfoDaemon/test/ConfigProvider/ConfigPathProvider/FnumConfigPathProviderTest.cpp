/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FnumConfigPathProvider.h"
#include "MockConfigMsgLoggerWrapper.h"
#include "MockIConfigPathTypeChecker.h"
#include "MockIFileSystem.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::Eq;
using ::testing::NiceMock;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class FnumConfigPathProviderTest : public ::testing::Test {
public:
    FnumConfigPathProviderTest()
        : mFnum{"some fnum value"}
        , mConfigsPath{"some/path/"}
        , mEmptyPath{""}
        , mConfigFileName{"ConfigFileName"}
        , mConfigFileNames{mConfigFileName}
    {
        ON_CALL(mMockIFileSystem, listDirContent(mConfigsPath))
            .WillByDefault(Return(mConfigFileNames));
    }

protected:
    NiceMock<MockIFileSystem> mMockIFileSystem;
    NiceMock<MockIConfigPathTypeChecker> mMockIConfigPathTypeChecker;
    NiceMock<MockConfigMsgLoggerWrapper> mMockConfigMsgLoggerWrapper;

    const std::string mFnum;
    const std::string mConfigsPath;
    const std::string mEmptyPath;
    const std::string mConfigFileName;
    const std::vector<std::string> mConfigFileNames;
};

TEST_F(FnumConfigPathProviderTest, returns_valid_RX_config_path)
{
    EXPECT_CALL(mMockIConfigPathTypeChecker, isConfigFileForFnum(mConfigFileName, mFnum))
        .WillOnce(Return(true));

    EXPECT_CALL(mMockIConfigPathTypeChecker, isRxConfigFile(mConfigFileName))
        .WillOnce(Return(true));

    FnumConfigPathProvider configPathProvider{
        mMockIFileSystem, mConfigsPath, mMockIConfigPathTypeChecker, mMockConfigMsgLoggerWrapper};
    configPathProvider.setFnum(mFnum);

    ASSERT_THAT(configPathProvider.getRxConfigPath(), Eq(mConfigsPath + mConfigFileName));
}

TEST_F(FnumConfigPathProviderTest, returns_valid_TX_config_path)
{
    EXPECT_CALL(mMockIConfigPathTypeChecker, isConfigFileForFnum(mConfigFileName, mFnum))
        .WillOnce(Return(true));

    EXPECT_CALL(mMockIConfigPathTypeChecker, isTxConfigFile(mConfigFileName))
        .WillOnce(Return(true));

    FnumConfigPathProvider configPathProvider{
        mMockIFileSystem, mConfigsPath, mMockIConfigPathTypeChecker, mMockConfigMsgLoggerWrapper};
    configPathProvider.setFnum(mFnum);

    ASSERT_THAT(configPathProvider.getTxConfigPath(), Eq(mConfigsPath + mConfigFileName));
}

TEST_F(FnumConfigPathProviderTest, returns_empty_RX_path_if_Fnum_is_empty)
{
    FnumConfigPathProvider configPathProvider{
        mMockIFileSystem, mConfigsPath, mMockIConfigPathTypeChecker, mMockConfigMsgLoggerWrapper};

    ASSERT_THAT(configPathProvider.getRxConfigPath(), Eq(mEmptyPath));
}

TEST_F(FnumConfigPathProviderTest, returns_empty_TX_path_if_Fnum_is_empty)
{
    FnumConfigPathProvider configPathProvider{
        mMockIFileSystem, mConfigsPath, mMockIConfigPathTypeChecker, mMockConfigMsgLoggerWrapper};

    ASSERT_THAT(configPathProvider.getTxConfigPath(), Eq(mEmptyPath));
}

TEST_F(FnumConfigPathProviderTest,
       returns_empty_RX_path_if_config_file_for_required_Fnum_is_not_found)
{
    EXPECT_CALL(mMockIConfigPathTypeChecker, isConfigFileForFnum(mConfigFileName, mFnum))
        .WillOnce(Return(false));

    EXPECT_CALL(mMockIConfigPathTypeChecker, isRxConfigFile(mConfigFileName))
        .WillOnce(Return(true));

    FnumConfigPathProvider configPathProvider{
        mMockIFileSystem, mConfigsPath, mMockIConfigPathTypeChecker, mMockConfigMsgLoggerWrapper};
    configPathProvider.setFnum(mFnum);

    ASSERT_THAT(configPathProvider.getRxConfigPath(), Eq(mEmptyPath));
}

TEST_F(FnumConfigPathProviderTest,
       returns_empty_TX_path_if_config_file_for_required_Fnum_is_not_found)
{
    EXPECT_CALL(mMockIConfigPathTypeChecker, isConfigFileForFnum(mConfigFileName, mFnum))
        .WillOnce(Return(false));

    EXPECT_CALL(mMockIConfigPathTypeChecker, isTxConfigFile(mConfigFileName))
        .WillOnce(Return(true));

    FnumConfigPathProvider configPathProvider{
        mMockIFileSystem, mConfigsPath, mMockIConfigPathTypeChecker, mMockConfigMsgLoggerWrapper};
    configPathProvider.setFnum(mFnum);

    ASSERT_THAT(configPathProvider.getTxConfigPath(), Eq(mEmptyPath));
}

TEST_F(FnumConfigPathProviderTest, returns_empty_RX_path_if_RX_config_files_not_found)
{
    EXPECT_CALL(mMockIConfigPathTypeChecker, isRxConfigFile(mConfigFileName))
        .WillOnce(Return(false));

    FnumConfigPathProvider configPathProvider{
        mMockIFileSystem, mConfigsPath, mMockIConfigPathTypeChecker, mMockConfigMsgLoggerWrapper};
    configPathProvider.setFnum(mFnum);

    ASSERT_THAT(configPathProvider.getRxConfigPath(), Eq(mEmptyPath));
}

TEST_F(FnumConfigPathProviderTest, returns_empty_TX_path_if_TX_config_files_not_found)
{
    EXPECT_CALL(mMockIConfigPathTypeChecker, isTxConfigFile(mConfigFileName))
        .WillOnce(Return(false));

    FnumConfigPathProvider configPathProvider{
        mMockIFileSystem, mConfigsPath, mMockIConfigPathTypeChecker, mMockConfigMsgLoggerWrapper};
    configPathProvider.setFnum(mFnum);

    ASSERT_THAT(configPathProvider.getTxConfigPath(), Eq(mEmptyPath));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
