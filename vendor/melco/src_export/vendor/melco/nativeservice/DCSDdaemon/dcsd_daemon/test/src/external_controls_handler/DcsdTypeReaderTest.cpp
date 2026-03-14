/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DirectoryCheckerMock.h"
#include "dcsd_type_reader.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

using namespace ::testing;

class DcsdTypeReaderTest : public ::testing::Test {
public:
    DcsdTypeReaderTest()
        : mDcsdTypeReader{mDirectoryCheckerMock}
    {
    }

protected:
    NiceMock<DirectoryCheckerMock> mDirectoryCheckerMock;
    DcsdTypeReader mDcsdTypeReader;
};

TEST_F(DcsdTypeReaderTest, GetCurrentCsdEmptyTypeTest)
{
    DisplayType defaultValue;
    EXPECT_CALL(mDirectoryCheckerMock, isDirExists(_))
        .WillOnce(Return(false))
        .WillOnce(Return(false));
    auto testValue = mDcsdTypeReader.GetCurrentCsdType();

    EXPECT_STREQ(testValue.getType().data(), defaultValue.getType().data());
}

TEST_F(DcsdTypeReaderTest, GetCurrentCsdAcsdTypeTest)
{
    DisplayType acsdValue{"acsd", 0, 0, 0};
    EXPECT_CALL(mDirectoryCheckerMock, isDirExists(_)).WillOnce(Return(true));
    auto testValue = mDcsdTypeReader.GetCurrentCsdType();

    EXPECT_STREQ(testValue.getType().data(), acsdValue.getType().data());
}

TEST_F(DcsdTypeReaderTest, GetCurrentCsdDcsdTypeTest)
{
    DisplayType dcsdValue{"dcsd", 0, 0, 0};
    EXPECT_CALL(mDirectoryCheckerMock, isDirExists(_))
        .WillOnce(Return(false))
        .WillOnce(Return(true));
    auto testValue = mDcsdTypeReader.GetCurrentCsdType();

    EXPECT_STREQ(testValue.getType().data(), dcsdValue.getType().data());
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com