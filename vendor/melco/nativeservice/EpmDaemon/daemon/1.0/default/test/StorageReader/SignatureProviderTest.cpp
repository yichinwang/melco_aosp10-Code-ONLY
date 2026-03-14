/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SignatureProvider.h"

#include "MockZipFileReader.h"

#include "Defs.h"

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

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::Test;

static const std::string FIRMWARE_SIGNATURE_FILE = "firmware_signature.bin";
static const std::string CONFIG_SIGNATURE_FILE = "configuration_signature.bin";

class SignatureProviderTest : public Test {
public:
    SignatureProviderTest()
        : mSignatureProvider{mMockZipFileReader}
    {
    }

protected:
    NiceMock<MockZipFileReader> mMockZipFileReader;
    SignatureProvider mSignatureProvider;
};

// As SignatureProvider::readSignature is a private method, it will
// be tested using public method SignatureProvider::readFwSignature
TEST_F(SignatureProviderTest, readSignature_invalid_fileSize)
{
    ON_CALL(mMockZipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE)).WillByDefault(Return(0));

    EXPECT_CALL(mMockZipFileReader, readEntryData(_)).Times(0);

    mSignatureProvider.readFwSignature();
}

TEST_F(SignatureProviderTest, readFwSignature)
{
    const std::vector<uint8_t> TEST_ENTRY_DATA(SIGNATURE_SIZE, 1);
    file_signature TEST_RESULT_DATA;
    std::fill(std::begin(TEST_RESULT_DATA), std::end(TEST_RESULT_DATA), 1);
    ON_CALL(mMockZipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
        .WillByDefault(Return(SIGNATURE_SIZE));
    ON_CALL(mMockZipFileReader, readEntryData(FIRMWARE_SIGNATURE_FILE))
        .WillByDefault(Return(TEST_ENTRY_DATA));
    mSignatureProvider.readFwSignature();

    EXPECT_CALL(mMockZipFileReader, readEntryData(FIRMWARE_SIGNATURE_FILE)).Times(1);
    EXPECT_EQ(mSignatureProvider.readFwSignature(), TEST_RESULT_DATA);
}

TEST_F(SignatureProviderTest, readCfgSignature)
{
    const std::vector<uint8_t> TEST_ENTRY_DATA(SIGNATURE_SIZE, 1);
    file_signature TEST_RESULT_DATA;
    std::fill(std::begin(TEST_RESULT_DATA), std::end(TEST_RESULT_DATA), 1);
    ON_CALL(mMockZipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
        .WillByDefault(Return(SIGNATURE_SIZE));
    ON_CALL(mMockZipFileReader, readEntryData(CONFIG_SIGNATURE_FILE))
        .WillByDefault(Return(TEST_ENTRY_DATA));
    mSignatureProvider.readCfgSignature();

    EXPECT_CALL(mMockZipFileReader, readEntryData(CONFIG_SIGNATURE_FILE)).Times(1);
    EXPECT_EQ(mSignatureProvider.readCfgSignature(), TEST_RESULT_DATA);
}

TEST_F(SignatureProviderTest, isFwSignatureValid_true)
{
    ON_CALL(mMockZipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
        .WillByDefault(Return(SIGNATURE_SIZE));

    EXPECT_TRUE(mSignatureProvider.isFwSignatureValid());
}

TEST_F(SignatureProviderTest, isFwSignatureValid_false)
{
    ON_CALL(mMockZipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE)).WillByDefault(Return(0));

    EXPECT_FALSE(mSignatureProvider.isFwSignatureValid());
}

TEST_F(SignatureProviderTest, isCfgSignatureValid_true)
{
    ON_CALL(mMockZipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
        .WillByDefault(Return(SIGNATURE_SIZE));

    EXPECT_TRUE(mSignatureProvider.isCfgSignatureValid());
}

TEST_F(SignatureProviderTest, isCfgSignatureValid_false)
{
    ON_CALL(mMockZipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE)).WillByDefault(Return(0));

    EXPECT_FALSE(mSignatureProvider.isCfgSignatureValid());
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
