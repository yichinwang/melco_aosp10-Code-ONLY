/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>
#include <gmock/gmock.h>

#include "ConfigReaderImpl.h"
#include "MockFileOperationWrapper.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace mcp {

using ::testing::SetArgReferee;
using ::testing::AtLeast;
using ::testing::Return;
using ::testing::ByMove;
using ::testing::DoAll;
using ::testing::_;

class ConfigReaderImplTest: public ::testing::Test
{
public:
    ConfigReaderImplTest()
    {
    }

    ~ConfigReaderImplTest()
    {
    }

    void SetUp()
    {
    }

    void TearDown()
    {
    }
};

TEST_F(ConfigReaderImplTest, initNormalFlowTest)
{
    std::unique_ptr<MockFileOperationWrapper> mockFileOperationWrapper =
            std::make_unique<MockFileOperationWrapper>();

    EXPECT_CALL(*mockFileOperationWrapper, open(_)) .WillRepeatedly(
                Return(true));

    EXPECT_CALL(*mockFileOperationWrapper, readLine())
            .WillOnce(Return("test")) .WillOnce(Return("test"));

    EXPECT_CALL(*mockFileOperationWrapper, close());

    ConfigReaderImpl cfgReader(std::move(mockFileOperationWrapper));
    cfgReader.getIssuerName();
    cfgReader.getSubjectName();
    EXPECT_EQ(true, cfgReader.init(""));
}

TEST_F(ConfigReaderImplTest, openCfgFailedTest)
{
    std::unique_ptr<MockFileOperationWrapper> mockFileOperationWrapper =
            std::make_unique<MockFileOperationWrapper>();

    EXPECT_CALL(*mockFileOperationWrapper, open(_)) .WillRepeatedly(
                Return(false));


    EXPECT_CALL(*mockFileOperationWrapper, close());

    ConfigReaderImpl cfgReader(std::move(mockFileOperationWrapper));
    EXPECT_EQ(false, cfgReader.init(""));
}

TEST_F(ConfigReaderImplTest, readSubjectFailedTest)
{
    std::unique_ptr<MockFileOperationWrapper> mockFileOperationWrapper =
            std::make_unique<MockFileOperationWrapper>();

    EXPECT_CALL(*mockFileOperationWrapper, open(_)) .WillRepeatedly(
                Return(true));

    EXPECT_CALL(*mockFileOperationWrapper, readLine())
            .WillOnce(Return("")) .WillOnce(Return("test"));

    EXPECT_CALL(*mockFileOperationWrapper, close());

    ConfigReaderImpl cfgReader(std::move(mockFileOperationWrapper));
    EXPECT_EQ(false, cfgReader.init(""));
}

TEST_F(ConfigReaderImplTest, readIssuerFailedTest)
{
    std::unique_ptr<MockFileOperationWrapper> mockFileOperationWrapper =
            std::make_unique<MockFileOperationWrapper>();

    EXPECT_CALL(*mockFileOperationWrapper, open(_)) .WillRepeatedly(
                Return(true));

    EXPECT_CALL(*mockFileOperationWrapper, readLine())
            .WillOnce(Return("test")) .WillOnce(Return(""));

    EXPECT_CALL(*mockFileOperationWrapper, close());

    ConfigReaderImpl cfgReader(std::move(mockFileOperationWrapper));
    EXPECT_EQ(false, cfgReader.init(""));
}

}
}
}
}
