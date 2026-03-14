/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ReadMetaInfoResponseListener.h"
#include "Defs.h"
#include "MockFwSignatureVerifier.h"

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
using ::testing::Test;

class ReadMetaInfoResponseListenerTest : public Test {
protected:
    ReadMetaInfoResponseListenerTest()
        : mReadMetaInfoResponseListener{mFwSignatureVerifierMock}
    {
    }
    ~ReadMetaInfoResponseListenerTest() override;

    NiceMock<MockFwSignatureVerifier> mFwSignatureVerifierMock;

    ReadMetaInfoResponseListener mReadMetaInfoResponseListener;
};

ReadMetaInfoResponseListenerTest::~ReadMetaInfoResponseListenerTest() {}

constexpr uint16_t sequenceId{123};

TEST_F(ReadMetaInfoResponseListenerTest, onReadMetaInfoResponseDefault)
{
    const FwVersion fwVersion{.activeExcecutable = FW_FILE_PATH};

    EXPECT_CALL(mFwSignatureVerifierMock,
                verifySignature(false, ECheckStartupResult::NO_ERROR_NORMAL_OPERATION))
        .Times(1);

    mReadMetaInfoResponseListener.onReadMetaInfoResponse(sequenceId, fwVersion);
}

TEST_F(ReadMetaInfoResponseListenerTest, onReadMetaInfoResponseBootloaderMainEmpty)
{
    constexpr uint16_t sequenceId{123};
    const FwVersion fwVersion{
        .activeExcecutable = BOOTLOADER_FILE_PATH, .main = "", .configuration = "CFG"};

    EXPECT_CALL(mFwSignatureVerifierMock,
                verifySignature(false, ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED))
        .Times(1);

    mReadMetaInfoResponseListener.onReadMetaInfoResponse(sequenceId, fwVersion);
}

TEST_F(ReadMetaInfoResponseListenerTest, onReadMetaInfoResponseBootloaderConfigurationEmpty)
{
    constexpr uint16_t sequenceId{123};
    const FwVersion fwVersion{
        .activeExcecutable = BOOTLOADER_FILE_PATH, .main = "MAIN", .configuration = ""};

    EXPECT_CALL(mFwSignatureVerifierMock,
                verifySignature(false, ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED))
        .Times(1);

    mReadMetaInfoResponseListener.onReadMetaInfoResponse(sequenceId, fwVersion);
}

TEST_F(ReadMetaInfoResponseListenerTest, onReadMetaInfoResponseAdditionalVerificationNeeded)
{
    constexpr uint16_t sequenceId{123};
    const FwVersion fwVersion{
        .activeExcecutable = BOOTLOADER_FILE_PATH, .main = "main", .configuration = "config"};

    EXPECT_CALL(mFwSignatureVerifierMock,
                verifySignature(true, ECheckStartupResult::NO_ERROR_UNDER_UPDATE))
        .Times(1);

    mReadMetaInfoResponseListener.onReadMetaInfoResponse(sequenceId, fwVersion);
}

TEST_F(ReadMetaInfoResponseListenerTest, onReadMetaInfoResponseInvalidActiveExecutable)
{
    constexpr uint16_t sequenceId{123};
    const FwVersion fwVersion{
        .activeExcecutable = "invalid path", .main = "main", .configuration = "config"};

    EXPECT_CALL(mFwSignatureVerifierMock,
                verifySignature(false, ECheckStartupResult::BOOTLOADER_IS_CORRUPTED))
        .Times(1);

    mReadMetaInfoResponseListener.onReadMetaInfoResponse(sequenceId, fwVersion);
}

TEST_F(ReadMetaInfoResponseListenerTest, onReadMetaInfoTimeout)
{
    constexpr uint16_t sequenceId{123};

    EXPECT_CALL(mFwSignatureVerifierMock,
                verifySignature(false, ECheckStartupResult::BOOTLOADER_IS_CORRUPTED))
        .Times(1);

    mReadMetaInfoResponseListener.onReadMetaInfoTimeout(sequenceId);
}

TEST_F(ReadMetaInfoResponseListenerTest, onReadMetaInfoError)
{
    constexpr uint16_t sequenceId{123};
    constexpr EErrorCode errorCode{EErrorCode::PARSE_ERROR};

    EXPECT_CALL(mFwSignatureVerifierMock,
                verifySignature(false, ECheckStartupResult::BOOTLOADER_IS_CORRUPTED))
        .Times(1);

    mReadMetaInfoResponseListener.onReadMetaInfoError(errorCode, sequenceId);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
