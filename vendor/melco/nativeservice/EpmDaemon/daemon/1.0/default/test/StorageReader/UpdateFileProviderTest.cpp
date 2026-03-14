/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "UpdateFileProvider.h"

#include "MockZipFileReader.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

using ::testing::Return;
using ::testing::StrictMock;
using ::testing::Test;

static const std::string FIRMWARE_UPDATE_FILE = "firmware.bin";
static const std::string CONFIG_UPDATE_FILE = "configuration.tlv";

class UpdateFileProviderTest : public Test {
public:
    UpdateFileProviderTest()
        : mUpdateFileProvider{mMockZipFileReader}
    {
    }

protected:
    StrictMock<MockZipFileReader> mMockZipFileReader;
    UpdateFileProvider mUpdateFileProvider;
};

TEST_F(UpdateFileProviderTest, readFwUpdateFile)
{
    EXPECT_CALL(mMockZipFileReader, readEntryData(FIRMWARE_UPDATE_FILE)).Times(1);

    mUpdateFileProvider.readFwUpdateFile();
}

TEST_F(UpdateFileProviderTest, readCfgUpdateFile)
{
    EXPECT_CALL(mMockZipFileReader, readEntryData(CONFIG_UPDATE_FILE)).Times(1);

    mUpdateFileProvider.readCfgUpdateFile();
}

TEST_F(UpdateFileProviderTest, isFwUpdateFileValid_true)
{
    EXPECT_CALL(mMockZipFileReader, getEntrySize(FIRMWARE_UPDATE_FILE)).WillOnce(Return(1));

    const bool result = mUpdateFileProvider.isFwUpdateFileValid();
    EXPECT_TRUE(result);
}

TEST_F(UpdateFileProviderTest, isFwUpdateFileValid_false)
{
    EXPECT_CALL(mMockZipFileReader, getEntrySize(FIRMWARE_UPDATE_FILE)).WillOnce(Return(-1));

    const bool result = mUpdateFileProvider.isFwUpdateFileValid();
    EXPECT_FALSE(result);
}

TEST_F(UpdateFileProviderTest, isCfgUpdateFileValid_true)
{
    EXPECT_CALL(mMockZipFileReader, getEntrySize(CONFIG_UPDATE_FILE)).WillOnce(Return(1));

    const bool result = mUpdateFileProvider.isCfgUpdateFileValid();
    EXPECT_TRUE(result);
}

TEST_F(UpdateFileProviderTest, isCfgUpdateFileValid_false)
{
    EXPECT_CALL(mMockZipFileReader, getEntrySize(CONFIG_UPDATE_FILE)).WillOnce(Return(-1));

    const bool result = mUpdateFileProvider.isCfgUpdateFileValid();
    EXPECT_FALSE(result);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
