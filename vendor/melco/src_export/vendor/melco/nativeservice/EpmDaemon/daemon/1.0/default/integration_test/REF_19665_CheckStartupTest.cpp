/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EpmdIntegrationTest.h"

#include "IntegrationTestUtils.h"

#include "EDeviceResetReason.h"
#include "EErrorCode.h"
#include "Tbon.h"

// all zeroes mean invalid signature
const std::vector<uint8_t> VALID_SIGNATURE_BYTES(SIGNATURE_SIZE, 1);
const std::vector<uint8_t> INVALID_SIGNATURE_BYTES(SIGNATURE_SIZE, 0);

class REF_19665_CheckStartupTest : public EpmdIntegrationTest {
public:
    std::vector<uint8_t> makeGetStatusRequest()
    {
        const std::vector<TbonParameter> GET_STATUS_REQUEST = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0002)},  // Method 0002 - Get request
            {TbonParamType::OBJECT, {}},                       // Empty object
        };
        return prepareSetControlRequestPacket(SYSTEM_DESCRIPTOR_INDEX, sequenceId,
                                              GET_STATUS_REQUEST);
    }

    std::vector<uint8_t> makeGetStatusResultResponse(const std::string& activeExecutable,
                                                     EDeviceResetReason deviceResetReason)
    {
        const std::vector<TbonParameter> GET_STATUS_RESPONSE_PARAMS = {
            {TbonParamType::STRING, tbon_fromString(activeExecutable)},  // activeExecutable
            {TbonParamType::STRING, tbon_fromString("")},                // chipRevision
            {TbonParamType::STRING_ARR, tbon_fromStringArr({})},         // indentifiers
            {TbonParamType::ENUM8,
             tbon_fromEnum8(static_cast<uint8_t>(deviceResetReason))},  // deviceResetReason
            {TbonParamType::UINT64, tbon_fromUint64(0)},                // uptime
            {TbonParamType::UINT32, tbon_fromUint32(0)},                // maxSizeOfSystemLog
            {TbonParamType::UINT32, tbon_fromUint32(0)},                // curSizeOfSystemLog
            {TbonParamType::ENUM8, tbon_fromEnum8(0)},                  // logFileState
        };
        const std::vector<TbonParameter> GET_STATUS_RESPONSE = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0002)},  // Method 0002 - Get request
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
            {TbonParamType::OBJECT, toByteArray(GET_STATUS_RESPONSE_PARAMS)},
        };
        return prepareSetControlResponsePacket(avtpStatusNoError, SYSTEM_DESCRIPTOR_INDEX,
                                               sequenceId, GET_STATUS_RESPONSE);
    }

    std::vector<uint8_t> makeGetStatusErrorResponse()
    {
        const std::vector<TbonParameter> GET_STATUS_RESPONSE_PARAMS = {
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(EErrorCode::PARSE_ERROR))},
        };
        const std::vector<TbonParameter> GET_STATUS_RESPONSE = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0002)},  // Method 0002 - Get request
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
            {TbonParamType::OBJECT, toByteArray(GET_STATUS_RESPONSE_PARAMS)},
        };
        return prepareSetControlResponsePacket(avtpStatusNoError, SYSTEM_DESCRIPTOR_INDEX,
                                               sequenceId, GET_STATUS_RESPONSE);
    }

    std::vector<uint8_t> makeMetaInfoRequest()
    {
        const std::vector<TbonParameter> META_INFO_REQUEST = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0001)},  // Method 0001 - Request meta info
            {TbonParamType::OBJECT, {}},                       // Empty object
        };
        return prepareSetControlRequestPacket(SYSTEM_DESCRIPTOR_INDEX, sequenceId,
                                              META_INFO_REQUEST);
    }

    std::vector<uint8_t> makeMetaInfoResponse(const std::string& activeExecutable,
                                              const std::string& configuration)
    {
        const std::vector<TbonParameter> META_INFO_RESPONSE_PARAMS = {
            {TbonParamType::STRING, tbon_fromString(activeExecutable)},  // activeExecutable
            {TbonParamType::STRING, tbon_fromString("chipRevision")},    // chipRevision
            {TbonParamType::STRING, tbon_fromString("root")},            // root
            {TbonParamType::STRING, tbon_fromString("bootloader")},      // bootloader
            {TbonParamType::STRING, tbon_fromString("main")},            // main
            {TbonParamType::STRING, tbon_fromString(configuration)},     // configuration
        };
        const std::vector<TbonParameter> META_INFO_RESPONSE = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0001)},  // Method 0001 - Request meta info
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
            {TbonParamType::OBJECT, toByteArray(META_INFO_RESPONSE_PARAMS)},
        };
        return prepareSetControlResponsePacket(avtpStatusNoError, SYSTEM_DESCRIPTOR_INDEX,
                                               sequenceId, META_INFO_RESPONSE);
    }

    std::vector<uint8_t> makeOpenRequest()
    {
        const std::vector<TbonParameter> OPEN_REQUEST_PARAMS = {
            {TbonParamType::STRING, tbon_fromString("/bin/firmware.bin")},
        };
        const std::vector<TbonParameter> OPEN_REQUEST = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0000)},  // Method 0000 - Open
            {TbonParamType::OBJECT, toByteArray(OPEN_REQUEST_PARAMS)},
        };
        return prepareSetControlRequestPacket(FILE_ACCESS_DESCRIPTOR_INDEX, sequenceId,
                                              OPEN_REQUEST);
    }

    std::vector<uint8_t> makeOpenResponse(uint16_t handle)
    {
        const std::vector<TbonParameter> OPEN_RESPONSE_PARAMS = {
            {TbonParamType::UINT16, tbon_fromUint16(handle)},
        };
        const std::vector<TbonParameter> OPEN_RESPONSE = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0000)},  // Method 0000 - Open
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
            {TbonParamType::OBJECT, toByteArray(OPEN_RESPONSE_PARAMS)},
        };
        return prepareSetControlResponsePacket(avtpStatusNoError, FILE_ACCESS_DESCRIPTOR_INDEX,
                                               sequenceId, OPEN_RESPONSE);
    }

    std::vector<uint8_t> makeVerifyRequest(uint16_t handle)
    {
        const std::vector<TbonParameter> VERIFY_REQUEST_PARAMS = {
            {TbonParamType::UINT16, tbon_fromUint16(handle)},
        };
        const std::vector<TbonParameter> VERIFY_REQUEST = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0005)},  // Method 0005 - Verify
            {TbonParamType::OBJECT, toByteArray(VERIFY_REQUEST_PARAMS)},
        };
        return prepareSetControlRequestPacket(FILE_ACCESS_DESCRIPTOR_INDEX, sequenceId,
                                              VERIFY_REQUEST);
    }

    std::vector<uint8_t> makeCloseRequest(uint16_t handle)
    {
        const std::vector<TbonParameter> CLOSE_REQUEST_PARAMS = {
            {TbonParamType::UINT16, tbon_fromUint16(handle)},
        };
        const std::vector<TbonParameter> CLOSE_REQUEST = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0001)},  // Method 0001 - Close
            {TbonParamType::OBJECT, toByteArray(CLOSE_REQUEST_PARAMS)},
        };
        return prepareSetControlRequestPacket(FILE_ACCESS_DESCRIPTOR_INDEX, sequenceId,
                                              CLOSE_REQUEST);
    }

    void performCheckStartupSequence()
    {
        service->connect(interfaceName, callbackMock);
        service->checkStartup();
    }
};

TEST_F(REF_19665_CheckStartupTest, getStatus_activeExecutableIsFw)
{
    const auto getStatusRequestPacket = makeGetStatusRequest();
    const auto getStatusResponsePacket =
        makeGetStatusResultResponse("/bin/firmware.bin", EDeviceResetReason::POWER_UP);
    pushResponse(getStatusResponsePacket);

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequestPacket)).Times(1);
        EXPECT_CALL(*callbackMock,
                    onCheckStartupResult(ECheckStartupResult::NO_ERROR_NORMAL_OPERATION, true))
            .Times(1);
    }

    performCheckStartupSequence();
}

TEST_F(REF_19665_CheckStartupTest, getStatus_activeExecutableIsBootloader_resetReasonIsSw)
{
    const auto getStatusRequestPacket = makeGetStatusRequest();
    const auto getStatusResponsePacket =
        makeGetStatusResultResponse("/boot/firmware.bin", EDeviceResetReason::SOFTWARE);
    pushResponse(getStatusResponsePacket);

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequestPacket)).Times(1);
        EXPECT_CALL(*callbackMock,
                    onCheckStartupResult(ECheckStartupResult::NO_ERROR_UNDER_UPDATE, true))
            .Times(1);
    }

    performCheckStartupSequence();
}

TEST_F(REF_19665_CheckStartupTest, getStatus_activeExecutableIsBootloader_resetReasonIsNotSw)
{
    const auto getStatusRequestPacket = makeGetStatusRequest();
    const auto getStatusResponsePacket =
        makeGetStatusResultResponse("/boot/firmware.bin", EDeviceResetReason::POWER_UP);
    pushResponse(getStatusResponsePacket);

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequestPacket)).Times(1);
        EXPECT_CALL(
            *callbackMock,
            onCheckStartupResult(ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED, true))
            .Times(1);
    }

    performCheckStartupSequence();
}

TEST_F(REF_19665_CheckStartupTest, getStatus_activeExecutableInvalid)
{
    const auto getStatusRequestPacket = makeGetStatusRequest();
    const auto getStatusResponsePacket =
        makeGetStatusResultResponse("/boot/boot.bin", EDeviceResetReason::POWER_UP);
    pushResponse(getStatusResponsePacket);

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequestPacket)).Times(1);
        EXPECT_CALL(
            *callbackMock,
            onCheckStartupResult(ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED, true))
            .Times(1);
    }

    performCheckStartupSequence();
}

TEST_F(REF_19665_CheckStartupTest, getStatusTbonError_metaInfoRequestSent_noErrorNormalOperation)
{
    const auto getStatusRequestPacket = makeGetStatusRequest();
    const auto getStatusResponsePacket = makeGetStatusErrorResponse();
    pushResponse(getStatusResponsePacket);

    sequenceId++;

    const auto metaInfoRequestPacket = makeMetaInfoRequest();
    const auto metaInfoResponsePacket = makeMetaInfoResponse("/bin/firmware.bin", "configuration");
    pushResponse(metaInfoResponsePacket);

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequestPacket)).Times(1);
        EXPECT_CALL(avtpSocket, send(metaInfoRequestPacket)).Times(1);
        EXPECT_CALL(*callbackMock,
                    onCheckStartupResult(ECheckStartupResult::NO_ERROR_NORMAL_OPERATION, false))
            .Times(1);
    }

    performCheckStartupSequence();
}

TEST_F(REF_19665_CheckStartupTest,
       getStatusTbonError_metaInfoRequestSent_noErrorUnderUpdate_success)
{
    const auto getStatusRequestPacket = makeGetStatusRequest();
    const auto getStatusResponsePacket = makeGetStatusErrorResponse();
    pushResponse(getStatusResponsePacket);

    sequenceId++;

    const auto metaInfoRequestPacket = makeMetaInfoRequest();
    const auto metaInfoResponsePacket = makeMetaInfoResponse("/boot/firmware.bin", "configuration");
    pushResponse(metaInfoResponsePacket);

    sequenceId++;

    const auto openRequestPacket = makeOpenRequest();
    constexpr uint16_t fwFileHandle = 1;
    const auto openResponsePacket = makeOpenResponse(fwFileHandle);
    pushResponse(openResponsePacket);

    sequenceId++;

    const auto verifyRequestPacket = makeVerifyRequest(fwFileHandle);

    const std::vector<TbonParameter> VERIFY_RESPONSE_PARAMS = {
        {TbonParamType::UINT8_ARR, VALID_SIGNATURE_BYTES},
    };
    const std::vector<TbonParameter> VERIFY_RESPONSE = {
        {TbonParamType::UINT16, tbon_fromUint16(0x0005)},  // Method 0005 - Verify
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
        {TbonParamType::OBJECT, toByteArray(VERIFY_RESPONSE_PARAMS)},
    };
    const auto verifyResponsePacket = prepareSetControlResponsePacket(
        avtpStatusNoError, FILE_ACCESS_DESCRIPTOR_INDEX, sequenceId, VERIFY_RESPONSE);
    responseQueue.pushResponse(verifyResponsePacket);

    sequenceId++;

    const auto closeRequestPacket = makeCloseRequest(fwFileHandle);

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));

        EXPECT_CALL(avtpSocket, send(getStatusRequestPacket)).Times(1);
        EXPECT_CALL(avtpSocket, send(metaInfoRequestPacket)).Times(1);
        EXPECT_CALL(avtpSocket, send(openRequestPacket)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyRequestPacket)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeRequestPacket)).Times(1);

        EXPECT_CALL(*callbackMock,
                    onCheckStartupResult(ECheckStartupResult::NO_ERROR_UNDER_UPDATE, false))
            .Times(1);
    }

    performCheckStartupSequence();
}

TEST_F(REF_19665_CheckStartupTest,
       getStatusTbonError_metaInfoRequestSent_noErrorUnderUpdate_openFailed)
{
    const auto getStatusRequestPacket = makeGetStatusRequest();
    const auto getStatusResponsePacket = makeGetStatusErrorResponse();
    pushResponse(getStatusResponsePacket);

    sequenceId++;

    const auto metaInfoRequestPacket = makeMetaInfoRequest();
    const auto metaInfoResponsePacket = makeMetaInfoResponse("/boot/firmware.bin", "configuration");
    pushResponse(metaInfoResponsePacket);

    sequenceId++;

    const auto openRequestPacket = makeOpenRequest();

    const std::vector<TbonParameter> OPEN_RESPONSE_PARAMS = {
        {TbonParamType::UINT16, tbon_fromUint16(0x0000)},  // 0x0000 - NOT_FOUND
    };
    const std::vector<TbonParameter> OPEN_RESPONSE = {
        {TbonParamType::UINT16, tbon_fromUint16(0x0000)},  // Method 0000 - Open
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
        {TbonParamType::OBJECT, toByteArray(OPEN_RESPONSE_PARAMS)},
    };
    const auto openResponsePacket = prepareSetControlResponsePacket(
        avtpStatusNoError, FILE_ACCESS_DESCRIPTOR_INDEX, sequenceId, OPEN_RESPONSE);
    responseQueue.pushResponse(openResponsePacket);

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));

        EXPECT_CALL(avtpSocket, send(getStatusRequestPacket)).Times(1);
        EXPECT_CALL(avtpSocket, send(metaInfoRequestPacket)).Times(1);
        EXPECT_CALL(avtpSocket, send(openRequestPacket)).Times(1);

        EXPECT_CALL(*callbackMock,
                    onCheckStartupResult(
                        ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED, false))
            .Times(1);
    }

    performCheckStartupSequence();
}

TEST_F(REF_19665_CheckStartupTest,
       getStatusTbonError_metaInfoRequestSent_noErrorUnderUpdate_openTimeout)
{
    const auto getStatusRequestPacket = makeGetStatusRequest();
    const auto getStatusResponsePacket = makeGetStatusErrorResponse();
    pushResponse(getStatusResponsePacket);

    sequenceId++;

    const auto metaInfoRequestPacket = makeMetaInfoRequest();
    const auto metaInfoResponsePacket = makeMetaInfoResponse("/boot/firmware.bin", "configuration");
    pushResponse(metaInfoResponsePacket);

    sequenceId++;

    const auto openRequestPacket = makeOpenRequest();

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));

        EXPECT_CALL(avtpSocket, send(getStatusRequestPacket)).Times(1);
        EXPECT_CALL(avtpSocket, send(metaInfoRequestPacket)).Times(1);
        EXPECT_CALL(avtpSocket, send(openRequestPacket)).Times(1);

        EXPECT_CALL(*callbackMock,
                    onCheckStartupResult(
                        ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED, false))
            .Times(1);
    }
    EXPECT_CALL(aecpTimeoutControl, createTask_rvr(_, AECP_TIMEOUT, _))
        .WillRepeatedly([this](auto sequenceId, auto, auto callback) {
            // we need to trigger timeout for the third send() call, so the sequenceId is 2
            if (sequenceId == 2) {
                submitTimeoutTask(callback);
            }
        });

    performCheckStartupSequence();
}

TEST_F(REF_19665_CheckStartupTest,
       getStatusTbonError_metaInfoRequestSent_noErrorUnderUpdate_invalidSignature)
{
    const auto getStatusRequestPacket = makeGetStatusRequest();
    const auto getStatusResponsePacket = makeGetStatusErrorResponse();
    pushResponse(getStatusResponsePacket);

    sequenceId++;

    const auto metaInfoRequestPacket = makeMetaInfoRequest();
    const auto metaInfoResponsePacket = makeMetaInfoResponse("/boot/firmware.bin", "configuration");
    pushResponse(metaInfoResponsePacket);

    sequenceId++;

    const auto openRequestPacket = makeOpenRequest();
    constexpr uint16_t fwFileHandle = 1;
    const auto openResponsePacket = makeOpenResponse(fwFileHandle);
    pushResponse(openResponsePacket);

    sequenceId++;

    const auto verifyRequestPacket = makeVerifyRequest(fwFileHandle);

    const std::vector<TbonParameter> VERIFY_RESPONSE_PARAMS = {
        {TbonParamType::UINT8_ARR, INVALID_SIGNATURE_BYTES},
    };
    const std::vector<TbonParameter> VERIFY_RESPONSE = {
        {TbonParamType::UINT16, tbon_fromUint16(0x0005)},  // Method 0005 - Verify
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
        {TbonParamType::OBJECT, toByteArray(VERIFY_RESPONSE_PARAMS)},
    };
    const auto verifyResponsePacket = prepareSetControlResponsePacket(
        avtpStatusNoError, FILE_ACCESS_DESCRIPTOR_INDEX, sequenceId, VERIFY_RESPONSE);
    pushResponse(verifyResponsePacket);

    sequenceId++;

    const auto closeRequestPacket = makeCloseRequest(fwFileHandle);

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));

        EXPECT_CALL(avtpSocket, send(getStatusRequestPacket)).Times(1);
        EXPECT_CALL(avtpSocket, send(metaInfoRequestPacket)).Times(1);
        EXPECT_CALL(avtpSocket, send(openRequestPacket)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyRequestPacket)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeRequestPacket)).Times(1);

        EXPECT_CALL(*callbackMock,
                    onCheckStartupResult(
                        ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED, false))
            .Times(1);
    }

    performCheckStartupSequence();
}

TEST_F(REF_19665_CheckStartupTest,
       getStatusTbonError_metaInfoRequestSent_noErrorUnderUpdate_verifyError)
{
    const auto getStatusRequestPacket = makeGetStatusRequest();
    const auto getStatusResponsePacket = makeGetStatusErrorResponse();
    pushResponse(getStatusResponsePacket);

    sequenceId++;

    const auto metaInfoRequestPacket = makeMetaInfoRequest();
    const auto metaInfoResponsePacket = makeMetaInfoResponse("/boot/firmware.bin", "configuration");
    pushResponse(metaInfoResponsePacket);

    sequenceId++;

    const auto openRequestPacket = makeOpenRequest();
    constexpr uint16_t fwFileHandle = 1;
    const auto openResponsePacket = makeOpenResponse(fwFileHandle);
    pushResponse(openResponsePacket);

    sequenceId++;

    const auto verifyRequestPacket = makeVerifyRequest(fwFileHandle);

    const std::vector<TbonParameter> VERIFY_RESPONSE_PARAMS = {
        {TbonParamType::UINT16, tbon_fromUint16(0x0002)},  // 0x0002 - FATAL_ERROR
    };
    const std::vector<TbonParameter> VERIFY_RESPONSE = {
        {TbonParamType::UINT16, tbon_fromUint16(0x0005)},  // Method 0005 - Verify
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
        {TbonParamType::OBJECT, toByteArray(VERIFY_RESPONSE_PARAMS)},
    };
    const auto verifyResponsePacket = prepareSetControlResponsePacket(
        avtpStatusNoError, FILE_ACCESS_DESCRIPTOR_INDEX, sequenceId, VERIFY_RESPONSE);
    pushResponse(verifyResponsePacket);

    sequenceId++;

    const auto closeRequestPacket = makeCloseRequest(fwFileHandle);

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));

        EXPECT_CALL(avtpSocket, send(getStatusRequestPacket)).Times(1);
        EXPECT_CALL(avtpSocket, send(metaInfoRequestPacket)).Times(1);
        EXPECT_CALL(avtpSocket, send(openRequestPacket)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyRequestPacket)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeRequestPacket)).Times(1);

        EXPECT_CALL(*callbackMock,
                    onCheckStartupResult(
                        ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED, false))
            .Times(1);
    }

    performCheckStartupSequence();
}

TEST_F(REF_19665_CheckStartupTest,
       getStatusTbonError_metaInfoRequestSent_noErrorUnderUpdate_verifyTimeout)
{
    const auto getStatusRequestPacket = makeGetStatusRequest();
    const auto getStatusResponsePacket = makeGetStatusErrorResponse();
    pushResponse(getStatusResponsePacket);

    sequenceId++;

    const auto metaInfoRequestPacket = makeMetaInfoRequest();
    const auto metaInfoResponsePacket = makeMetaInfoResponse("/boot/firmware.bin", "configuration");
    pushResponse(metaInfoResponsePacket);

    sequenceId++;

    const auto openRequestPacket = makeOpenRequest();
    constexpr uint16_t fwFileHandle = 1;
    const auto openResponsePacket = makeOpenResponse(fwFileHandle);
    pushResponse(openResponsePacket);

    sequenceId++;

    const auto verifyRequestPacket = makeVerifyRequest(fwFileHandle);

    sequenceId++;

    const auto closeRequestPacket = makeCloseRequest(fwFileHandle);

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));

        EXPECT_CALL(avtpSocket, send(getStatusRequestPacket)).Times(1);
        EXPECT_CALL(avtpSocket, send(metaInfoRequestPacket)).Times(1);
        EXPECT_CALL(avtpSocket, send(openRequestPacket)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyRequestPacket)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeRequestPacket)).Times(1);

        EXPECT_CALL(*callbackMock,
                    onCheckStartupResult(
                        ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED, false))
            .Times(1);
    }
    EXPECT_CALL(aecpTimeoutControl, createTask_rvr(_, AECP_TIMEOUT, _))
        .WillRepeatedly([this](auto sequenceId, auto, auto callback) {
            // we need to trigger timeout for the fourth send() call, so the sequenceId is 3
            if (sequenceId == 3) {
                submitTimeoutTask(callback);
            }
        });

    performCheckStartupSequence();
}

TEST_F(REF_19665_CheckStartupTest, getStatusTbonError_metaInfoRequestSent_fwOrCfgIsCorrupted)
{
    const auto getStatusRequestPacket = makeGetStatusRequest();
    const auto getStatusResponsePacket = makeGetStatusErrorResponse();
    pushResponse(getStatusResponsePacket);

    sequenceId++;

    const auto metaInfoRequestPacket = makeMetaInfoRequest();
    // activeExecutable is bootloader and configuration field is empty
    const auto metaInfoResponsePacket = makeMetaInfoResponse("/boot/firmware.bin", "");
    pushResponse(metaInfoResponsePacket);

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));

        EXPECT_CALL(avtpSocket, send(getStatusRequestPacket)).Times(1);
        EXPECT_CALL(avtpSocket, send(metaInfoRequestPacket)).Times(1);

        EXPECT_CALL(*callbackMock,
                    onCheckStartupResult(
                        ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED, false))
            .Times(1);
    }

    performCheckStartupSequence();
}

TEST_F(REF_19665_CheckStartupTest, getStatusTbonError_metaInfoRequestSent_bootloaderIsCorrupted)
{
    const auto getStatusRequestPacket = makeGetStatusRequest();
    const auto getStatusResponsePacket = makeGetStatusErrorResponse();
    pushResponse(getStatusResponsePacket);

    sequenceId++;

    const auto metaInfoRequestPacket = makeMetaInfoRequest();
    // activeExecutable is neither firmware nor bootloader
    const auto metaInfoResponsePacket = makeMetaInfoResponse("/firmware.bin", "");
    pushResponse(metaInfoResponsePacket);

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));

        EXPECT_CALL(avtpSocket, send(getStatusRequestPacket)).Times(1);
        EXPECT_CALL(avtpSocket, send(metaInfoRequestPacket)).Times(1);

        EXPECT_CALL(*callbackMock,
                    onCheckStartupResult(ECheckStartupResult::BOOTLOADER_IS_CORRUPTED, false))
            .Times(1);
    }

    performCheckStartupSequence();
}

TEST_F(REF_19665_CheckStartupTest, getStatusTbonError_metaInfoRequestSent_error)
{
    const auto getStatusRequestPacket = makeGetStatusRequest();
    const auto getStatusResponsePacket = makeGetStatusErrorResponse();
    pushResponse(getStatusResponsePacket);

    sequenceId++;

    const auto metaInfoRequestPacket = makeMetaInfoRequest();

    const std::vector<TbonParameter> META_INFO_RESPONSE_PARAMS = {
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(EErrorCode::PARSE_ERROR))},
    };
    const std::vector<TbonParameter> META_INFO_RESPONSE = {
        {TbonParamType::UINT16, tbon_fromUint16(0x0001)},  // Method 0001 - Request meta info
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
        {TbonParamType::OBJECT, toByteArray(META_INFO_RESPONSE_PARAMS)},
    };
    const auto metaInfoResponsePacket = prepareSetControlResponsePacket(
        avtpStatusNoError, SYSTEM_DESCRIPTOR_INDEX, sequenceId, META_INFO_RESPONSE);
    pushResponse(metaInfoResponsePacket);

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));

        EXPECT_CALL(avtpSocket, send(getStatusRequestPacket)).Times(1);
        EXPECT_CALL(avtpSocket, send(metaInfoRequestPacket)).Times(1);

        EXPECT_CALL(*callbackMock,
                    onCheckStartupResult(ECheckStartupResult::BOOTLOADER_IS_CORRUPTED, false))
            .Times(1);
    }

    performCheckStartupSequence();
}

TEST_F(REF_19665_CheckStartupTest, getStatusTbonError_metaInfoRequestSent_timeout)
{
    const auto getStatusRequestPacket = makeGetStatusRequest();
    const auto getStatusResponsePacket = makeGetStatusErrorResponse();
    pushResponse(getStatusResponsePacket);

    sequenceId++;

    const auto metaInfoRequestPacket = makeMetaInfoRequest();

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));

        EXPECT_CALL(avtpSocket, send(getStatusRequestPacket)).Times(1);
        EXPECT_CALL(avtpSocket, send(metaInfoRequestPacket)).Times(1);

        EXPECT_CALL(*callbackMock,
                    onCheckStartupResult(ECheckStartupResult::BOOTLOADER_IS_CORRUPTED, false))
            .Times(1);
    }
    EXPECT_CALL(aecpTimeoutControl, createTask_rvr(_, AECP_TIMEOUT, _))
        .Times(2)
        .WillRepeatedly([this](auto sequenceId, auto, auto callback) {
            // we need to trigger timeout for the second send() call, so the sequenceId is 1
            if (sequenceId == 1) {
                submitTimeoutTask(callback);
            }
        });

    performCheckStartupSequence();
}

// the following test just checks if metaInfoRequest is sent in case of getStatusRequest timeout,
// other cases related to metaInfoRequests are covered by the above tests
TEST_F(REF_19665_CheckStartupTest, getStatusTimeout_metaInfoRequestSent)
{
    const auto getStatusRequestPacket = makeGetStatusRequest();

    sequenceId++;

    const auto metaInfoRequestPacket = makeMetaInfoRequest();

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));

        EXPECT_CALL(avtpSocket, send(getStatusRequestPacket)).Times(1);
        EXPECT_CALL(avtpSocket, send(metaInfoRequestPacket)).Times(1);
    }
    EXPECT_CALL(aecpTimeoutControl, createTask_rvr(_, AECP_TIMEOUT, _))
        .Times(2)
        .WillRepeatedly([this](auto sequenceId, auto, auto callback) {
            // we need to trigger timeout for the first send() call, so the sequenceId is 0
            if (sequenceId == 0) {
                submitTimeoutTask(callback);
            }
        });

    performCheckStartupSequence();
}
