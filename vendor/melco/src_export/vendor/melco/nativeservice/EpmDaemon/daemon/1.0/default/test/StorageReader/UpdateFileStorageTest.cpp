/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "UpdateFileStorage.h"

#include "MockSignatureFileReader.h"
#include "MockSignatureFileValidator.h"
#include "MockUpdateFileReader.h"
#include "MockUpdateFileValidator.h"
#include "MockZipFileReader.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <algorithm>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

using ::testing::NiceMock;
using ::testing::Return;
using ::testing::Test;

class UpdateFileStorageTest : public Test {
public:
    UpdateFileStorageTest()
        : mUpdateFileStorage{mMockZipFileReader, mMockUpdateFileValidator, mMockUpdateFileReader,
                             mMockSignatureFileValidator, mMockSignatureFileReader}
    {
    }

protected:
    NiceMock<MockZipFileReader> mMockZipFileReader;
    NiceMock<MockUpdateFileValidator> mMockUpdateFileValidator;
    NiceMock<MockUpdateFileReader> mMockUpdateFileReader;
    NiceMock<MockSignatureFileValidator> mMockSignatureFileValidator;
    NiceMock<MockSignatureFileReader> mMockSignatureFileReader;
    UpdateFileStorage mUpdateFileStorage;
};

static const std::string PATH{"path"};

TEST_F(UpdateFileStorageTest, loadUpdateFiles_openArchive_failed)
{
    EXPECT_CALL(mMockZipFileReader, openArchive(PATH)).WillOnce(Return(false));
    EXPECT_CALL(mMockZipFileReader, closeArchive()).Times(1);

    mUpdateFileStorage.loadUpdateFiles(PATH);
}

TEST_F(UpdateFileStorageTest, loadUpdateFiles)
{
    EXPECT_CALL(mMockZipFileReader, openArchive(PATH)).WillOnce(Return(true));
    EXPECT_CALL(mMockSignatureFileValidator, isFwSignatureValid()).WillOnce(Return(true));
    EXPECT_CALL(mMockSignatureFileValidator, isCfgSignatureValid()).WillOnce(Return(true));
    EXPECT_CALL(mMockUpdateFileValidator, isFwUpdateFileValid()).WillOnce(Return(true));
    EXPECT_CALL(mMockUpdateFileValidator, isCfgUpdateFileValid()).WillOnce(Return(true));
    EXPECT_CALL(mMockSignatureFileReader, readFwSignature()).Times(1);
    EXPECT_CALL(mMockSignatureFileReader, readCfgSignature()).Times(1);
    EXPECT_CALL(mMockUpdateFileReader, readFwUpdateFile()).Times(1);
    EXPECT_CALL(mMockUpdateFileReader, readCfgUpdateFile()).Times(1);
    EXPECT_CALL(mMockZipFileReader, closeArchive()).Times(1);

    mUpdateFileStorage.loadUpdateFiles(PATH);
}

TEST_F(UpdateFileStorageTest, loadUpdateFiles_fwSignature_invalid)
{
    EXPECT_CALL(mMockZipFileReader, openArchive(PATH)).WillOnce(Return(true));
    EXPECT_CALL(mMockSignatureFileValidator, isFwSignatureValid()).WillOnce(Return(false));
    EXPECT_CALL(mMockSignatureFileValidator, isCfgSignatureValid()).WillOnce(Return(true));
    EXPECT_CALL(mMockUpdateFileValidator, isFwUpdateFileValid()).WillOnce(Return(true));
    EXPECT_CALL(mMockUpdateFileValidator, isCfgUpdateFileValid()).WillOnce(Return(true));
    EXPECT_CALL(mMockZipFileReader, closeArchive()).Times(1);

    mUpdateFileStorage.loadUpdateFiles(PATH);
}

TEST_F(UpdateFileStorageTest, loadUpdateFiles_cfgSignature_invalid)
{
    EXPECT_CALL(mMockZipFileReader, openArchive(PATH)).WillOnce(Return(true));
    EXPECT_CALL(mMockSignatureFileValidator, isFwSignatureValid()).WillOnce(Return(true));
    EXPECT_CALL(mMockSignatureFileValidator, isCfgSignatureValid()).WillOnce(Return(false));
    EXPECT_CALL(mMockUpdateFileValidator, isFwUpdateFileValid()).WillOnce(Return(true));
    EXPECT_CALL(mMockUpdateFileValidator, isCfgUpdateFileValid()).WillOnce(Return(true));
    EXPECT_CALL(mMockZipFileReader, closeArchive()).Times(1);

    mUpdateFileStorage.loadUpdateFiles(PATH);
}

TEST_F(UpdateFileStorageTest, loadUpdateFiles_fwUpdateFile_invalid)
{
    EXPECT_CALL(mMockZipFileReader, openArchive(PATH)).WillOnce(Return(true));
    EXPECT_CALL(mMockSignatureFileValidator, isFwSignatureValid()).WillOnce(Return(true));
    EXPECT_CALL(mMockSignatureFileValidator, isCfgSignatureValid()).WillOnce(Return(true));
    EXPECT_CALL(mMockUpdateFileValidator, isFwUpdateFileValid()).WillOnce(Return(false));
    EXPECT_CALL(mMockUpdateFileValidator, isCfgUpdateFileValid()).WillOnce(Return(true));
    EXPECT_CALL(mMockZipFileReader, closeArchive()).Times(1);

    mUpdateFileStorage.loadUpdateFiles(PATH);
}

TEST_F(UpdateFileStorageTest, loadUpdateFiles_cfgUpdateFile_invalid)
{
    EXPECT_CALL(mMockZipFileReader, openArchive(PATH)).WillOnce(Return(true));
    EXPECT_CALL(mMockSignatureFileValidator, isFwSignatureValid()).WillOnce(Return(true));
    EXPECT_CALL(mMockSignatureFileValidator, isCfgSignatureValid()).WillOnce(Return(true));
    EXPECT_CALL(mMockUpdateFileValidator, isFwUpdateFileValid()).WillOnce(Return(true));
    EXPECT_CALL(mMockUpdateFileValidator, isCfgUpdateFileValid()).WillOnce(Return(false));
    EXPECT_CALL(mMockZipFileReader, closeArchive()).Times(1);

    mUpdateFileStorage.loadUpdateFiles(PATH);
}

TEST_F(UpdateFileStorageTest, deleteCachedFiles)
{
    file_signature DATA_SIGNATURE;
    std::fill(DATA_SIGNATURE.begin(), DATA_SIGNATURE.end(), 0xFF);
    std::vector<uint8_t> DATA_UPDATE_FILE(5, 0xFF);

    ON_CALL(mMockZipFileReader, openArchive(PATH)).WillByDefault(Return(true));
    ON_CALL(mMockSignatureFileValidator, isFwSignatureValid()).WillByDefault(Return(true));
    ON_CALL(mMockSignatureFileValidator, isCfgSignatureValid()).WillByDefault(Return(true));
    ON_CALL(mMockUpdateFileValidator, isFwUpdateFileValid()).WillByDefault(Return(true));
    ON_CALL(mMockUpdateFileValidator, isCfgUpdateFileValid()).WillByDefault(Return(true));
    ON_CALL(mMockSignatureFileReader, readFwSignature()).WillByDefault(Return(DATA_SIGNATURE));
    ON_CALL(mMockSignatureFileReader, readCfgSignature()).WillByDefault(Return(DATA_SIGNATURE));
    ON_CALL(mMockUpdateFileReader, readFwUpdateFile()).WillByDefault(Return(DATA_UPDATE_FILE));
    ON_CALL(mMockUpdateFileReader, readCfgUpdateFile()).WillByDefault(Return(DATA_UPDATE_FILE));

    mUpdateFileStorage.loadUpdateFiles(PATH);

    EXPECT_EQ(DATA_SIGNATURE, mUpdateFileStorage.readFwSignature());
    EXPECT_EQ(DATA_SIGNATURE, mUpdateFileStorage.readCfgSignature());
    EXPECT_EQ(DATA_UPDATE_FILE, mUpdateFileStorage.readFwUpdateFile());
    EXPECT_EQ(DATA_UPDATE_FILE, mUpdateFileStorage.readCfgUpdateFile());

    DATA_UPDATE_FILE.clear();
    mUpdateFileStorage.deleteCachedFiles();

    EXPECT_EQ(INVALID_SIGNATURE, mUpdateFileStorage.readFwSignature());
    EXPECT_EQ(INVALID_SIGNATURE, mUpdateFileStorage.readCfgSignature());
    EXPECT_EQ(DATA_UPDATE_FILE, mUpdateFileStorage.readFwUpdateFile());
    EXPECT_EQ(DATA_UPDATE_FILE, mUpdateFileStorage.readCfgUpdateFile());
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
