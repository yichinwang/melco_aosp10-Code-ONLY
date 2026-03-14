/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FwSignatureVerifier.h"

#include "Defs.h"
#include "MockEndpointFileService.h"
#include "MockEpmdInternalEventListener.h"
#include "MockResultNotifier.h"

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

class FwSignatureVerifierTest : public Test {
protected:
    FwSignatureVerifierTest()
        : mFwSignatureVerifier{mMockEndpointFileService, mMockResultNotifier,
                               mMockEpmdInternalEventListener}
    {
    }

    NiceMock<MockEndpointFileService> mMockEndpointFileService;
    NiceMock<MockResultNotifier> mMockResultNotifier;
    NiceMock<MockEpmdInternalEventListener> mMockEpmdInternalEventListener;

    FwSignatureVerifier mFwSignatureVerifier;
};

constexpr uint16_t HANDLE{0xAA};

TEST_F(FwSignatureVerifierTest, isVerificationNeeded_true)
{
    const ECheckStartupResult startupResult{ECheckStartupResult::NO_ERROR_NORMAL_OPERATION};

    EXPECT_CALL(mMockEndpointFileService, open(FW_FILE_PATH)).Times(1);

    mFwSignatureVerifier.verifySignature(true, startupResult);
}

TEST_F(FwSignatureVerifierTest, isVerificationNeeded_false)
{
    const ECheckStartupResult startupResult{ECheckStartupResult::NO_ERROR_NORMAL_OPERATION};

    EXPECT_CALL(mMockEndpointFileService, open(_)).Times(0);
    EXPECT_CALL(mMockResultNotifier, onCheckStartupResult(startupResult, false)).Times(1);
    EXPECT_CALL(mMockEpmdInternalEventListener, onStartupResult(startupResult)).Times(1);

    mFwSignatureVerifier.verifySignature(false, startupResult);
}

TEST_F(FwSignatureVerifierTest, onOpen_open_wasnt_sent)
{
    EXPECT_CALL(mMockResultNotifier, onCheckStartupResult(_, _)).Times(0);
    EXPECT_CALL(mMockEpmdInternalEventListener, onStartupResult(_)).Times(0);

    mFwSignatureVerifier.onOpen(FW_FILE_PATH, EFileOperationStatus::OK, HANDLE);
}

TEST_F(FwSignatureVerifierTest, onOpen_open_invalid_path)
{
    mFwSignatureVerifier.verifySignature(true, ECheckStartupResult::NO_ERROR_UNDER_UPDATE);

    EXPECT_CALL(mMockResultNotifier, onCheckStartupResult(_, _)).Times(0);
    EXPECT_CALL(mMockEpmdInternalEventListener, onStartupResult(_)).Times(0);

    mFwSignatureVerifier.onOpen("INVALID PATH", EFileOperationStatus::OK, HANDLE);
}

TEST_F(FwSignatureVerifierTest, onOpen_open_OK)
{
    mFwSignatureVerifier.verifySignature(true, ECheckStartupResult::NO_ERROR_UNDER_UPDATE);

    EXPECT_CALL(mMockResultNotifier, onCheckStartupResult(_, _)).Times(0);
    EXPECT_CALL(mMockEpmdInternalEventListener, onStartupResult(_)).Times(0);
    EXPECT_CALL(mMockEndpointFileService, verify(HANDLE)).Times(1);

    mFwSignatureVerifier.onOpen(FW_FILE_PATH, EFileOperationStatus::OK, HANDLE);
}

TEST_F(FwSignatureVerifierTest, onOpen_open_not_OK_invalid_handle)
{
    mFwSignatureVerifier.verifySignature(true, ECheckStartupResult::NO_ERROR_UNDER_UPDATE);

    EXPECT_CALL(mMockEndpointFileService, close(_)).Times(0);
    EXPECT_CALL(
        mMockResultNotifier,
        onCheckStartupResult(ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED, false))
        .Times(1);
    EXPECT_CALL(mMockEpmdInternalEventListener,
                onStartupResult(ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED))
        .Times(1);

    mFwSignatureVerifier.onOpen(FW_FILE_PATH, EFileOperationStatus::NOT_FOUND, INVALID_HANDLE);
}

TEST_F(FwSignatureVerifierTest, onOpen_open_not_OK_valid_handle)
{
    mFwSignatureVerifier.verifySignature(true, ECheckStartupResult::NO_ERROR_UNDER_UPDATE);

    EXPECT_CALL(mMockEndpointFileService, close(HANDLE)).Times(1);
    EXPECT_CALL(
        mMockResultNotifier,
        onCheckStartupResult(ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED, false))
        .Times(1);
    EXPECT_CALL(mMockEpmdInternalEventListener,
                onStartupResult(ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED))
        .Times(1);

    mFwSignatureVerifier.onOpen(FW_FILE_PATH, EFileOperationStatus::NOT_FOUND, HANDLE);
}

TEST_F(FwSignatureVerifierTest, onVerify_invalid_handle)
{
    mFwSignatureVerifier.verifySignature(true, ECheckStartupResult::NO_ERROR_UNDER_UPDATE);
    mFwSignatureVerifier.onOpen(FW_FILE_PATH, EFileOperationStatus::OK, HANDLE);

    EXPECT_CALL(mMockEndpointFileService, close(_)).Times(0);
    EXPECT_CALL(mMockResultNotifier, onCheckStartupResult(_, _)).Times(0);
    EXPECT_CALL(mMockEpmdInternalEventListener, onStartupResult(_)).Times(0);

    mFwSignatureVerifier.onVerify(INVALID_HANDLE, EFileOperationStatus::OK, file_signature{});
}

TEST_F(FwSignatureVerifierTest, onVerify_no_request_in_progress)
{
    EXPECT_CALL(mMockEndpointFileService, close(_)).Times(0);
    EXPECT_CALL(mMockResultNotifier, onCheckStartupResult(_, _)).Times(0);
    EXPECT_CALL(mMockEpmdInternalEventListener, onStartupResult(_)).Times(0);

    mFwSignatureVerifier.onVerify(INVALID_HANDLE, EFileOperationStatus::OK, file_signature{});
}

TEST_F(FwSignatureVerifierTest, onVerify_status_OK_signature_valid)
{
    mFwSignatureVerifier.verifySignature(true, ECheckStartupResult::NO_ERROR_UNDER_UPDATE);
    mFwSignatureVerifier.onOpen(FW_FILE_PATH, EFileOperationStatus::OK, HANDLE);

    EXPECT_CALL(mMockEndpointFileService, close(HANDLE)).Times(1);
    EXPECT_CALL(mMockResultNotifier,
                onCheckStartupResult(ECheckStartupResult::NO_ERROR_UNDER_UPDATE, false))
        .Times(1);
    EXPECT_CALL(mMockEpmdInternalEventListener,
                onStartupResult(ECheckStartupResult::NO_ERROR_UNDER_UPDATE))
        .Times(1);

    mFwSignatureVerifier.onVerify(HANDLE, EFileOperationStatus::OK, file_signature{0xFF});
}

TEST_F(FwSignatureVerifierTest, onVerify_status_not_OK_signature_valid)
{
    mFwSignatureVerifier.verifySignature(true, ECheckStartupResult::NO_ERROR_UNDER_UPDATE);
    mFwSignatureVerifier.onOpen(FW_FILE_PATH, EFileOperationStatus::OK, HANDLE);

    EXPECT_CALL(mMockEndpointFileService, close(HANDLE)).Times(1);
    EXPECT_CALL(
        mMockResultNotifier,
        onCheckStartupResult(ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED, false))
        .Times(1);
    EXPECT_CALL(mMockEpmdInternalEventListener,
                onStartupResult(ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED))
        .Times(1);

    mFwSignatureVerifier.onVerify(HANDLE, EFileOperationStatus::FATAL_ERROR, file_signature{0xFF});
}

TEST_F(FwSignatureVerifierTest, onVerify_status_OK_signature_not_valid)
{
    mFwSignatureVerifier.verifySignature(true, ECheckStartupResult::NO_ERROR_UNDER_UPDATE);
    mFwSignatureVerifier.onOpen(FW_FILE_PATH, EFileOperationStatus::OK, HANDLE);

    EXPECT_CALL(mMockEndpointFileService, close(HANDLE)).Times(1);
    EXPECT_CALL(
        mMockResultNotifier,
        onCheckStartupResult(ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED, false))
        .Times(1);
    EXPECT_CALL(mMockEpmdInternalEventListener,
                onStartupResult(ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED))
        .Times(1);

    mFwSignatureVerifier.onVerify(HANDLE, EFileOperationStatus::OK, INVALID_SIGNATURE);
}

TEST_F(FwSignatureVerifierTest, onTimeout_no_requests)
{
    EXPECT_CALL(mMockResultNotifier, onCheckStartupResult(_, _)).Times(0);
    EXPECT_CALL(mMockEpmdInternalEventListener, onStartupResult(_)).Times(0);

    mFwSignatureVerifier.onTimeout(INVALID_HANDLE);
}

TEST_F(FwSignatureVerifierTest, onTimeout_invalid_handle)
{
    EXPECT_CALL(mMockResultNotifier, onCheckStartupResult(_, _)).Times(0);
    EXPECT_CALL(mMockEpmdInternalEventListener, onStartupResult(_)).Times(0);

    mFwSignatureVerifier.onTimeout(HANDLE);
}

TEST_F(FwSignatureVerifierTest, onTimeout_send_request_verify)
{
    mFwSignatureVerifier.verifySignature(true, ECheckStartupResult::NO_ERROR_UNDER_UPDATE);
    mFwSignatureVerifier.onOpen(FW_FILE_PATH, EFileOperationStatus::OK, HANDLE);

    EXPECT_CALL(
        mMockResultNotifier,
        onCheckStartupResult(ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED, false))
        .Times(1);
    EXPECT_CALL(mMockEpmdInternalEventListener,
                onStartupResult(ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED))
        .Times(1);

    mFwSignatureVerifier.onTimeout(HANDLE);
}

TEST_F(FwSignatureVerifierTest, onTimeout_send_request_close)
{
    mFwSignatureVerifier.verifySignature(true, ECheckStartupResult::NO_ERROR_UNDER_UPDATE);
    mFwSignatureVerifier.onOpen(FW_FILE_PATH, EFileOperationStatus::OK, HANDLE);
    mFwSignatureVerifier.onVerify(HANDLE, EFileOperationStatus::FATAL_ERROR, file_signature{0xff});

    EXPECT_CALL(mMockResultNotifier, onCheckStartupResult(_, _)).Times(0);
    EXPECT_CALL(mMockEpmdInternalEventListener, onStartupResult(_)).Times(0);

    mFwSignatureVerifier.onTimeout(HANDLE);
}

TEST_F(FwSignatureVerifierTest, onTimeout_send_request_default)
{
    mFwSignatureVerifier.verifySignature(true, ECheckStartupResult::NO_ERROR_UNDER_UPDATE);

    EXPECT_CALL(mMockResultNotifier, onCheckStartupResult(_, _)).Times(0);
    EXPECT_CALL(mMockEpmdInternalEventListener, onStartupResult(_)).Times(0);

    mFwSignatureVerifier.onTimeout(INVALID_HANDLE);
}

TEST_F(FwSignatureVerifierTest, onOpenTimeout)
{
    mFwSignatureVerifier.onOpenTimeout("INVALID_PATH");

    mFwSignatureVerifier.onOpenTimeout(FW_FILE_PATH);

    mFwSignatureVerifier.verifySignature(true, ECheckStartupResult::NO_ERROR_UNDER_UPDATE);
    mFwSignatureVerifier.onOpenTimeout(FW_FILE_PATH);
}

TEST_F(FwSignatureVerifierTest, onClose)
{
    mFwSignatureVerifier.onClose(HANDLE, EFileOperationStatus::OK);
    mFwSignatureVerifier.onClose(INVALID_HANDLE, EFileOperationStatus::OK);

    mFwSignatureVerifier.verifySignature(true, ECheckStartupResult::NO_ERROR_UNDER_UPDATE);
    mFwSignatureVerifier.onOpen(FW_FILE_PATH, EFileOperationStatus::OK, HANDLE);
    mFwSignatureVerifier.onVerify(HANDLE, EFileOperationStatus::OK, file_signature{0xFF});

    mFwSignatureVerifier.onClose(HANDLE, EFileOperationStatus::OK);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
