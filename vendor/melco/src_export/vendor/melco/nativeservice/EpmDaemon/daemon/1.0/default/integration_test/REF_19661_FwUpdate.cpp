/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EpmdIntegrationTest.h"

#include "Defs.h"
#include "EDeviceResetReason.h"
#include "EErrorCode.h"
#include "ELinkState.h"
#include "ERebootError.h"
#include "Tbon.h"

#include "IntegrationTestUtils.h"

static constexpr uint16_t OPEN_METHOD_ID = 0x0000;
static constexpr uint16_t CLOSE_METHOD_ID = 0x0001;
static constexpr uint16_t WRITE_METHOD_ID = 0x0003;
static constexpr uint16_t ERASE_METHOD_ID = 0x0004;
static constexpr uint16_t VERIFY_METHOD_ID = 0x0005;
static constexpr uint16_t SIGN_METHOD_ID = 0x0006;

static const std::string FIRMWARE_SIGNATURE_FILE = "firmware_signature.bin";
static const std::string CONFIG_SIGNATURE_FILE = "configuration_signature.bin";
static const std::string FIRMWARE_UPDATE_FILE = "firmware.bin";
static const std::string CONFIG_UPDATE_FILE = "configuration.tlv";

static const std::string UPDATE_FILE_NAME = "/etc/epmd_fw.zip";

static constexpr uint16_t FILE_HANDLE = 1;

static constexpr uint16_t GET_COUNTERS_COMMAND = 0x0029;
static constexpr uint16_t COUNTERS_DESCRIPTOR_INDEX = 0x0000;

static constexpr size_t AVNU_COUNTERS_DATA_SIZE_INTS = 33;
static constexpr size_t AVNU_COUNTERS_DATA_SIZE_BYTES = AVNU_COUNTERS_DATA_SIZE_INTS * 4;

static const std::string SYSTEM_LOG_FILE = "/log/system.log";

class REF_19661_FwUpdate : public EpmdIntegrationTest {
public:
    std::promise<void> p;
    std::promise<void> p1;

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
            {TbonParamType::UINT32, tbon_fromUint32(500)},              // curSizeOfSystemLog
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

    std::vector<uint8_t> makeMetaInfoErrorResponse()
    {
        const std::vector<TbonParameter> META_INFO_RESPONSE_PARAMS = {
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(EErrorCode::PARSE_ERROR))},
        };
        const std::vector<TbonParameter> META_INFO_RESPONSE = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0001)},  // Method 0001 - Request meta info
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
            {TbonParamType::OBJECT, toByteArray(META_INFO_RESPONSE_PARAMS)},
        };
        return prepareSetControlResponsePacket(avtpStatusNoError, SYSTEM_DESCRIPTOR_INDEX,
                                               sequenceId, META_INFO_RESPONSE);
    }

    std::vector<uint8_t> makeOpenRequest(const std::string& path)
    {
        const std::vector<TbonParameter> OPEN_REQUEST_PARAMS = {
            {TbonParamType::STRING, tbon_fromString(path)},
        };
        const std::vector<TbonParameter> OPEN_REQUEST = {
            {TbonParamType::UINT16, tbon_fromUint16(OPEN_METHOD_ID)},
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
            {TbonParamType::UINT16, tbon_fromUint16(OPEN_METHOD_ID)},
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
            {TbonParamType::OBJECT, toByteArray(OPEN_RESPONSE_PARAMS)},
        };
        return prepareSetControlResponsePacket(avtpStatusNoError, FILE_ACCESS_DESCRIPTOR_INDEX,
                                               sequenceId, OPEN_RESPONSE);
    }

    std::vector<uint8_t> makeOpenErrorResponse()
    {
        const std::vector<TbonParameter> OPEN_RESPONSE_PARAMS = {
            // 0x00 status is NOT_FOUND
            {TbonParamType::ENUM8, tbon_fromEnum8(0x00)},
        };
        const std::vector<TbonParameter> OPEN_RESPONSE = {
            {TbonParamType::UINT16, tbon_fromUint16(OPEN_METHOD_ID)},
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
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
            {TbonParamType::UINT16, tbon_fromUint16(VERIFY_METHOD_ID)},
            {TbonParamType::OBJECT, toByteArray(VERIFY_REQUEST_PARAMS)},
        };
        return prepareSetControlRequestPacket(FILE_ACCESS_DESCRIPTOR_INDEX, sequenceId,
                                              VERIFY_REQUEST);
    }

    std::vector<uint8_t> makeVerifyResponse(const std::vector<uint8_t>& signature)
    {
        const std::vector<TbonParameter> VERIFY_RESPONSE_PARAMS = {
            {TbonParamType::UINT8_ARR, signature},
        };
        const std::vector<TbonParameter> VERIFY_RESPONSE = {
            {TbonParamType::UINT16, tbon_fromUint16(VERIFY_METHOD_ID)},
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
            {TbonParamType::OBJECT, toByteArray(VERIFY_RESPONSE_PARAMS)},
        };
        return prepareSetControlResponsePacket(avtpStatusNoError, FILE_ACCESS_DESCRIPTOR_INDEX,
                                               sequenceId, VERIFY_RESPONSE);
    }

    std::vector<uint8_t> makeVerifyErrorResponse()
    {
        const std::vector<TbonParameter> VERIFY_RESPONSE_PARAMS = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0002)},  // 0x0002 - FATAL_ERROR
        };
        const std::vector<TbonParameter> VERIFY_RESPONSE = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0005)},  // Method 0005 - Verify
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
            {TbonParamType::OBJECT, toByteArray(VERIFY_RESPONSE_PARAMS)},
        };
        return prepareSetControlResponsePacket(avtpStatusNoError, FILE_ACCESS_DESCRIPTOR_INDEX,
                                               sequenceId, VERIFY_RESPONSE);
    }

    std::vector<uint8_t> makeCloseRequest(uint16_t handle)
    {
        const std::vector<TbonParameter> CLOSE_REQUEST_PARAMS = {
            {TbonParamType::UINT16, tbon_fromUint16(handle)},
        };
        const std::vector<TbonParameter> CLOSE_REQUEST = {
            {TbonParamType::UINT16, tbon_fromUint16(CLOSE_METHOD_ID)},
            {TbonParamType::OBJECT, toByteArray(CLOSE_REQUEST_PARAMS)},
        };
        return prepareSetControlRequestPacket(FILE_ACCESS_DESCRIPTOR_INDEX, sequenceId,
                                              CLOSE_REQUEST);
    }

    std::vector<uint8_t> makeCloseResponse()
    {
        const std::vector<TbonParameter> CLOSE_RESPONSE_PARAMS = {
            // for close response, responseObject is empty
        };
        const std::vector<TbonParameter> CLOSE_RESPONSE = {
            {TbonParamType::UINT16, tbon_fromUint16(CLOSE_METHOD_ID)},
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
            {TbonParamType::OBJECT, toByteArray(CLOSE_RESPONSE_PARAMS)},
        };
        return prepareSetControlResponsePacket(avtpStatusNoError, FILE_ACCESS_DESCRIPTOR_INDEX,
                                               sequenceId, CLOSE_RESPONSE);
    }

    std::vector<uint8_t> makeCloseErrorResponse()
    {
        const std::vector<TbonParameter> CLOSE_RESPONSE_PARAMS = {
            {TbonParamType::UINT8, tbon_fromEnum8(0x0000)},  // 0x0000 - INVALID_HANDLE
        };
        const std::vector<TbonParameter> CLOSE_RESPONSE = {
            {TbonParamType::UINT16, tbon_fromUint16(CLOSE_METHOD_ID)},
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
            {TbonParamType::OBJECT, toByteArray(CLOSE_RESPONSE_PARAMS)},
        };
        return prepareSetControlResponsePacket(avtpStatusNoError, FILE_ACCESS_DESCRIPTOR_INDEX,
                                               sequenceId, CLOSE_RESPONSE);
    }

    std::vector<uint8_t> makeRebootRequest(const std::string& target)
    {
        const std::vector<TbonParameter> REBOOT_REQUEST_PARAMS = {
            {TbonParamType::STRING, tbon_fromString(target)},
        };
        const std::vector<TbonParameter> REBOOT_REQUEST = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0000)},  // Method ID 0x0000 - Reboot request
            {TbonParamType::OBJECT, toByteArray(REBOOT_REQUEST_PARAMS)},
        };
        return prepareSetControlRequestPacket(SYSTEM_DESCRIPTOR_INDEX, sequenceId, REBOOT_REQUEST);
    }

    std::vector<uint8_t> makeRebootErrorResponse()
    {
        const std::vector<TbonParameter> REBOOT_RESPONSE_PARAMS = {
            {TbonParamType::ENUM8,
             tbon_fromEnum8(static_cast<uint8_t>(ERebootError::NOT_AVAILABLE))},
        };
        const std::vector<TbonParameter> REBOOT_RESPONSE = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0000)},  // Method ID 0x0000 - Reboot request
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
            {TbonParamType::OBJECT, toByteArray(REBOOT_RESPONSE_PARAMS)},
        };
        return prepareSetControlResponsePacket(avtpStatusNoError, SYSTEM_DESCRIPTOR_INDEX,
                                               sequenceId, REBOOT_RESPONSE);
    }

    std::vector<uint8_t> makeEraseRequest(uint16_t handle)
    {
        const std::vector<TbonParameter> ERASE_REQUEST_PARAMS = {
            {TbonParamType::UINT16, tbon_fromUint16(handle)},
        };
        const std::vector<TbonParameter> ERASE_REQUEST = {
            {TbonParamType::UINT16, tbon_fromUint16(ERASE_METHOD_ID)},
            {TbonParamType::OBJECT, toByteArray(ERASE_REQUEST_PARAMS)},
        };
        return prepareSetControlRequestPacket(FILE_ACCESS_DESCRIPTOR_INDEX, sequenceId,
                                              ERASE_REQUEST);
    }

    std::vector<uint8_t> makeEraseResponse()
    {
        const std::vector<TbonParameter> ERASE_RESPONSE_PARAMS = {
            // If response type for ERASE is RESULT, responseObject is empty
        };
        const std::vector<TbonParameter> ERASE_RESPONSE = {
            {TbonParamType::UINT16, tbon_fromUint16(ERASE_METHOD_ID)},
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
            {TbonParamType::OBJECT, toByteArray(ERASE_RESPONSE_PARAMS)},
        };
        return prepareSetControlResponsePacket(avtpStatusNoError, FILE_ACCESS_DESCRIPTOR_INDEX,
                                               sequenceId, ERASE_RESPONSE);
    }

    std::vector<uint8_t> makeWriteRequest(uint16_t handle,
                                          uint32_t offset,
                                          const std::vector<uint8_t>& data)
    {
        const std::vector<TbonParameter> WRITE_REQUEST_PARAMS = {
            {TbonParamType::UINT16, tbon_fromUint16(handle)},
            {TbonParamType::UINT32, tbon_fromUint32(offset)},
            {TbonParamType::UINT8_ARR, data},
        };
        const std::vector<TbonParameter> WRITE_REQUEST = {
            {TbonParamType::UINT16, tbon_fromUint16(WRITE_METHOD_ID)},
            {TbonParamType::OBJECT, toByteArray(WRITE_REQUEST_PARAMS)},
        };
        return prepareSetControlRequestPacket(FILE_ACCESS_DESCRIPTOR_INDEX, sequenceId,
                                              WRITE_REQUEST);
    }

    std::vector<uint8_t> makeWriteResponse()
    {
        const std::vector<TbonParameter> WRITE_RESPONSE_PARAMS = {
            // If response type for WRITE is RESULT, responseObject is empty
        };
        const std::vector<TbonParameter> WRITE_RESPONSE = {
            {TbonParamType::UINT16, tbon_fromUint16(WRITE_METHOD_ID)},
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
            {TbonParamType::OBJECT, toByteArray(WRITE_RESPONSE_PARAMS)},
        };
        return prepareSetControlResponsePacket(avtpStatusNoError, FILE_ACCESS_DESCRIPTOR_INDEX,
                                               sequenceId, WRITE_RESPONSE);
    }

    std::vector<uint8_t> makeSignRequest(uint16_t handle, const std::vector<uint8_t>& signature)
    {
        const std::vector<TbonParameter> SIGN_REQUEST_PARAMS = {
            {TbonParamType::UINT16, tbon_fromUint16(handle)},
            {TbonParamType::UINT8_ARR, signature},
        };
        const std::vector<TbonParameter> SIGN_REQUEST = {
            {TbonParamType::UINT16, tbon_fromUint16(SIGN_METHOD_ID)},
            {TbonParamType::OBJECT, toByteArray(SIGN_REQUEST_PARAMS)},
        };
        return prepareSetControlRequestPacket(FILE_ACCESS_DESCRIPTOR_INDEX, sequenceId,
                                              SIGN_REQUEST);
    }

    std::vector<uint8_t> makeSignResponse(const std::vector<uint8_t>& signature)
    {
        const std::vector<TbonParameter> SIGN_RESPONSE_PARAMS = {
            // For SIGN request, RESULT response object is the signature from request
            {TbonParamType::UINT8_ARR, signature},
        };
        const std::vector<TbonParameter> SIGN_RESPONSE = {
            {TbonParamType::UINT16, tbon_fromUint16(SIGN_METHOD_ID)},
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
            {TbonParamType::OBJECT, toByteArray(SIGN_RESPONSE_PARAMS)},
        };
        return prepareSetControlResponsePacket(avtpStatusNoError, FILE_ACCESS_DESCRIPTOR_INDEX,
                                               sequenceId, SIGN_RESPONSE);
    }

    std::vector<uint8_t> makeGetStateRequest()
    {
        const std::vector<TbonParameter> GET_STATE_REQUEST_PARAMS = {
            {TbonParamType::STRING, tbon_fromString("/avb-interface")},  // interface name
        };
        const std::vector<TbonParameter> GET_STATE_REQUEST = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0004)},  // Method 0004 - Get state request
            {TbonParamType::OBJECT, toByteArray(GET_STATE_REQUEST_PARAMS)},  // Empty object
        };
        return prepareSetControlRequestPacket(COMO_ACCESS_DESCRIPTOR_INDEX, sequenceId,
                                              GET_STATE_REQUEST);
    }

    std::vector<uint8_t> makeGetStateResultResponse(ELinkState linkState)
    {
        const std::vector<TbonParameter> GET_STATE_RESPONSE_PARAMS = {
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(linkState))},  // link state
        };
        const std::vector<TbonParameter> GET_STATE_RESPONSE = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0004)},  // Method 0004 - Get state request
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
            {TbonParamType::OBJECT, toByteArray(GET_STATE_RESPONSE_PARAMS)},  // Empty object
        };
        return prepareSetControlResponsePacket(avtpStatusNoError, COMO_ACCESS_DESCRIPTOR_INDEX,
                                               sequenceId, GET_STATE_RESPONSE);
    }

    std::pair<std::vector<uint8_t>, std::vector<uint8_t>> makeCountersRequestResponse(
        ECounterGroup counterGroup,
        const std::vector<uint8_t>& counters,
        uint16_t avtpStatus = avtpStatusNoError)
    {
        const AecpHeader aecpHeader{
            .flagCommand = GET_COUNTERS_COMMAND,
            .descriptorIndex = COUNTERS_DESCRIPTOR_INDEX,
            .descriptorType = static_cast<uint16_t>(counterGroup),
            .sequenceId = sequenceId,
        };
        const auto request = prepareRequestPacket(aecpHeader);
        const auto response = prepareResponsePacket(avtpStatus, aecpHeader, counters);

        return {request, response};
    }

    std::vector<uint8_t> makeGetComoCountersRequest()
    {
        const std::vector<TbonParameter> GET_COUNTERS_REQUEST_PARAMS = {
            {TbonParamType::STRING,
             tbon_fromString("/mediastream-talker")},          // absolute object name
            {TbonParamType::UINT16, tbon_fromUint16(0x0000)},  // counter block number
        };

        const std::vector<TbonParameter> GET_COUNTERS_REQUEST = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0007)},  // Method 0007 - Get couters request
            {TbonParamType::OBJECT, toByteArray(GET_COUNTERS_REQUEST_PARAMS)},  // Request params
        };

        return prepareSetControlRequestPacket(COMO_ACCESS_DESCRIPTOR_INDEX, sequenceId,
                                              GET_COUNTERS_REQUEST);
    }

    std::vector<uint8_t> makeGetComoCountersResponse(const std::vector<uint32_t>& counters)
    {
        // maxCountersBlock and arrOfCounters are always 0, because EpmDaemon never use these values
        const std::vector<TbonParameter> GET_COUNTERS_RESPONSE_PARAMS = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0000)},           // maxCountersBlock
            {TbonParamType::UINT16, tbon_fromUint16(0x0000)},           // arrOfCounters
            {TbonParamType::UINT32_ARR, tbon_fromUint32Arr(counters)},  // arrOfCounters
        };
        const std::vector<TbonParameter> GET_COUNTERS_RESPONSE = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0007)},  // Method 0007 - Get counters
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
            {TbonParamType::OBJECT, toByteArray(GET_COUNTERS_RESPONSE_PARAMS)},
        };

        return prepareSetControlResponsePacket(avtpStatusNoError, COMO_ACCESS_DESCRIPTOR_INDEX,
                                               sequenceId, GET_COUNTERS_RESPONSE);
    }

    void EXPECT_HW_RESET()
    {
        EXPECT_CALL(hwResetGpio, get()).WillOnce(testing::Return(1));
        EXPECT_CALL(hwResetGpio, set(0)).Times(1);

        EXPECT_CALL(hwResetGpio, get()).WillOnce(testing::Return(0));
        EXPECT_CALL(hwResetGpio, set(1)).Times(1);
    }
};

TEST_F(REF_19661_FwUpdate, fwUpdate_fullSequence)
{
    const std::vector<uint8_t> OLD_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 1);
    const std::vector<uint8_t> OLD_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> NEW_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 3);
    const std::vector<uint8_t> NEW_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 4);

    const std::vector<uint8_t> FW_DATA = {1, 2, 3};
    const std::vector<uint8_t> CFG_DATA = {3, 4, 5};

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto openFwToVerifyRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToVerifyResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwResponse = makeVerifyResponse(OLD_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyCfgRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgResponse = makeVerifyResponse(OLD_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgResponse = makeCloseResponse();

    sequenceId++;

    const auto rebootBootloaderRequest = makeRebootRequest(BOOTLOADER_FILE_PATH);

    sequenceId++;

    const auto getStatusBootloaderRequest = makeGetStatusRequest();
    const auto getStatusBootloaderResponse =
        makeGetStatusResultResponse(BOOTLOADER_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwToWriteRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToWriteResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto eraseFwRequest = makeEraseRequest(FILE_HANDLE);
    const auto eraseFwResponse = makeEraseResponse();

    sequenceId++;

    const auto writeFwRequest = makeWriteRequest(FILE_HANDLE, 0, FW_DATA);
    const auto writeFwResponse = makeWriteResponse();

    sequenceId++;

    const auto writeFwEofRequest = makeWriteRequest(FILE_HANDLE, FW_DATA.size(), {});
    const auto writeFwEofResponse = makeWriteResponse();

    sequenceId++;

    const auto signFwRequest = makeSignRequest(FILE_HANDLE, NEW_FW_SIGNATURE_BYTES);
    const auto signFwResponse = makeSignResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto verifyFwAfterWriteRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwAfterWriteResponse = makeVerifyResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwAfterWriteRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwAfterWriteResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgToWriteRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgToWriteResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto eraseCfgRequest = makeEraseRequest(FILE_HANDLE);
    const auto eraseCfgResponse = makeEraseResponse();

    sequenceId++;

    const auto writeCfgRequest = makeWriteRequest(FILE_HANDLE, 0, CFG_DATA);
    const auto writeCfgResponse = makeWriteResponse();

    sequenceId++;

    const auto writeCfgEofRequest = makeWriteRequest(FILE_HANDLE, CFG_DATA.size(), {});
    const auto writeCfgEofResponse = makeWriteResponse();

    sequenceId++;

    const auto signCfgRequest = makeSignRequest(FILE_HANDLE, NEW_CFG_SIGNATURE_BYTES);
    const auto signCfgResponse = makeSignResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto verifyCfgAfterWriteRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgAfterWriteResponse = makeVerifyResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgAfterWriteRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgAfterWriteResponse = makeCloseResponse();

    sequenceId++;

    const auto rebootFwRequest = makeRebootRequest(FW_FILE_PATH);

    sequenceId++;

    const auto getStatusFwRequest = makeGetStatusRequest();
    const auto getStatusFwResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwAfterRebootRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwAfterRebootResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwAfterRebootRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwAfterRebootResponse = makeVerifyResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwAfterRebootRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwAfterRebootResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgAfterRebootRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgAfterRebootResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyCfgAfterRebootRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgAfterRebootResponse = makeVerifyResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgAfterRebootRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgAfterRebootResponse = makeCloseResponse();

    sequenceId++;

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);

        EXPECT_CALL(zipFileReader, openArchive(UPDATE_FILE_NAME)).WillOnce(testing::Return(true));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA.size()));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA.size()));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_FW_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_CFG_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA));

        EXPECT_CALL(avtpSocket, send(openFwToVerifyRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwToWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(eraseFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeFwEofRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(signFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwAfterWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwAfterWriteRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgToWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(eraseCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeCfgEofRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(signCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgAfterWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgAfterWriteRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootFwRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwAfterRebootRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgAfterRebootRequest)).Times(1);

        EXPECT_CALL(*callbackMock, onUpdateResult(EUpdateResult::NO_ERROR)).Times(1);
    }

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToVerifyResponse);
    pushResponse(verifyFwResponse);
    pushResponse(closeFwResponse);

    pushResponse(openCfgResponse);
    pushResponse(verifyCfgResponse);
    pushResponse(closeCfgResponse);

    service->startUpdate(UPDATE_FILE_NAME);

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusBootloaderResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToWriteResponse);
    pushResponse(eraseFwResponse);
    pushResponse(writeFwResponse);
    pushResponse(writeFwEofResponse);
    pushResponse(signFwResponse);
    pushResponse(verifyFwAfterWriteResponse);
    pushResponse(closeFwAfterWriteResponse);

    pushResponse(openCfgToWriteResponse);
    pushResponse(eraseCfgResponse);
    pushResponse(writeCfgResponse);
    pushResponse(writeCfgEofResponse);
    pushResponse(signCfgResponse);
    pushResponse(verifyCfgAfterWriteResponse);
    pushResponse(closeCfgAfterWriteResponse);

    service->continueUpdate();

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusFwResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwAfterRebootResponse);
    pushResponse(verifyFwAfterRebootResponse);
    pushResponse(closeFwAfterRebootResponse);

    pushResponse(openCfgAfterRebootResponse);
    pushResponse(verifyCfgAfterRebootResponse);
    pushResponse(closeCfgAfterRebootResponse);

    service->continueUpdate();
}

TEST_F(REF_19661_FwUpdate, fwUpdate_onlyFwUpdate)
{
    // OLD and NEW CFG signatures are the same
    const std::vector<uint8_t> OLD_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 1);
    const std::vector<uint8_t> OLD_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> NEW_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 3);
    const std::vector<uint8_t> NEW_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> FW_DATA = {1, 2, 3};
    const std::vector<uint8_t> CFG_DATA = {3, 4, 5};

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto openFwToVerifyRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToVerifyResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwResponse = makeVerifyResponse(OLD_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyCfgRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgResponse = makeVerifyResponse(OLD_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgResponse = makeCloseResponse();

    sequenceId++;

    const auto rebootBootloaderRequest = makeRebootRequest(BOOTLOADER_FILE_PATH);

    sequenceId++;

    const auto getStatusBootloaderRequest = makeGetStatusRequest();
    const auto getStatusBootloaderResponse =
        makeGetStatusResultResponse(BOOTLOADER_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwToWriteRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToWriteResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto eraseFwRequest = makeEraseRequest(FILE_HANDLE);
    const auto eraseFwResponse = makeEraseResponse();

    sequenceId++;

    const auto writeFwRequest = makeWriteRequest(FILE_HANDLE, 0, FW_DATA);
    const auto writeFwResponse = makeWriteResponse();

    sequenceId++;

    const auto writeFwEofRequest = makeWriteRequest(FILE_HANDLE, FW_DATA.size(), {});
    const auto writeFwEofResponse = makeWriteResponse();

    sequenceId++;

    const auto signFwRequest = makeSignRequest(FILE_HANDLE, NEW_FW_SIGNATURE_BYTES);
    const auto signFwResponse = makeSignResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto verifyFwAfterWriteRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwAfterWriteResponse = makeVerifyResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwAfterWriteRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwAfterWriteResponse = makeCloseResponse();

    sequenceId++;

    const auto rebootFwRequest = makeRebootRequest(FW_FILE_PATH);

    sequenceId++;

    const auto getStatusFwRequest = makeGetStatusRequest();
    const auto getStatusFwResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwAfterRebootRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwAfterRebootResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwAfterRebootRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwAfterRebootResponse = makeVerifyResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwAfterRebootRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwAfterRebootResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgAfterRebootRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgAfterRebootResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyCfgAfterRebootRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgAfterRebootResponse = makeVerifyResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgAfterRebootRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgAfterRebootResponse = makeCloseResponse();

    sequenceId++;

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);

        EXPECT_CALL(zipFileReader, openArchive(UPDATE_FILE_NAME)).WillOnce(testing::Return(true));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA.size()));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA.size()));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_FW_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_CFG_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA));

        EXPECT_CALL(avtpSocket, send(openFwToVerifyRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwToWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(eraseFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeFwEofRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(signFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwAfterWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwAfterWriteRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootFwRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwAfterRebootRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgAfterRebootRequest)).Times(1);

        EXPECT_CALL(*callbackMock, onUpdateResult(EUpdateResult::NO_ERROR)).Times(1);
    }

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToVerifyResponse);
    pushResponse(verifyFwResponse);
    pushResponse(closeFwResponse);

    pushResponse(openCfgResponse);
    pushResponse(verifyCfgResponse);
    pushResponse(closeCfgResponse);

    service->startUpdate(UPDATE_FILE_NAME);

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusBootloaderResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToWriteResponse);
    pushResponse(eraseFwResponse);
    pushResponse(writeFwResponse);
    pushResponse(writeFwEofResponse);
    pushResponse(signFwResponse);
    pushResponse(verifyFwAfterWriteResponse);
    pushResponse(closeFwAfterWriteResponse);

    service->continueUpdate();

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusFwResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwAfterRebootResponse);
    pushResponse(verifyFwAfterRebootResponse);
    pushResponse(closeFwAfterRebootResponse);

    pushResponse(openCfgAfterRebootResponse);
    pushResponse(verifyCfgAfterRebootResponse);
    pushResponse(closeCfgAfterRebootResponse);

    service->continueUpdate();
}

TEST_F(REF_19661_FwUpdate, fwUpdate_onlyCfgUpdate)
{
    // OLD and NEW FW signatures are the same
    const std::vector<uint8_t> OLD_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 1);
    const std::vector<uint8_t> OLD_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> NEW_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 1);
    const std::vector<uint8_t> NEW_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 4);

    const std::vector<uint8_t> FW_DATA = {1, 2, 3};
    const std::vector<uint8_t> CFG_DATA = {3, 4, 5};

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto openFwToVerifyRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToVerifyResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwResponse = makeVerifyResponse(OLD_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyCfgRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgResponse = makeVerifyResponse(OLD_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgResponse = makeCloseResponse();

    sequenceId++;

    const auto rebootBootloaderRequest = makeRebootRequest(BOOTLOADER_FILE_PATH);

    sequenceId++;

    const auto getStatusBootloaderRequest = makeGetStatusRequest();
    const auto getStatusBootloaderResponse =
        makeGetStatusResultResponse(BOOTLOADER_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openCfgToWriteRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgToWriteResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto eraseCfgRequest = makeEraseRequest(FILE_HANDLE);
    const auto eraseCfgResponse = makeEraseResponse();

    sequenceId++;

    const auto writeCfgRequest = makeWriteRequest(FILE_HANDLE, 0, CFG_DATA);
    const auto writeCfgResponse = makeWriteResponse();

    sequenceId++;

    const auto writeCfgEofRequest = makeWriteRequest(FILE_HANDLE, CFG_DATA.size(), {});
    const auto writeCfgEofResponse = makeWriteResponse();

    sequenceId++;

    const auto signCfgRequest = makeSignRequest(FILE_HANDLE, NEW_CFG_SIGNATURE_BYTES);
    const auto signCfgResponse = makeSignResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto verifyCfgAfterWriteRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgAfterWriteResponse = makeVerifyResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgAfterWriteRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgAfterWriteResponse = makeCloseResponse();

    sequenceId++;

    const auto rebootFwRequest = makeRebootRequest(FW_FILE_PATH);

    sequenceId++;

    const auto getStatusFwRequest = makeGetStatusRequest();
    const auto getStatusFwResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwAfterRebootRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwAfterRebootResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwAfterRebootRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwAfterRebootResponse = makeVerifyResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwAfterRebootRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwAfterRebootResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgAfterRebootRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgAfterRebootResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyCfgAfterRebootRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgAfterRebootResponse = makeVerifyResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgAfterRebootRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgAfterRebootResponse = makeCloseResponse();

    sequenceId++;

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);

        EXPECT_CALL(zipFileReader, openArchive(UPDATE_FILE_NAME)).WillOnce(testing::Return(true));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA.size()));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA.size()));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_FW_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_CFG_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA));

        EXPECT_CALL(avtpSocket, send(openFwToVerifyRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgToWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(eraseCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeCfgEofRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(signCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgAfterWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgAfterWriteRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootFwRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwAfterRebootRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgAfterRebootRequest)).Times(1);

        EXPECT_CALL(*callbackMock, onUpdateResult(EUpdateResult::NO_ERROR)).Times(1);
    }

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToVerifyResponse);
    pushResponse(verifyFwResponse);
    pushResponse(closeFwResponse);

    pushResponse(openCfgResponse);
    pushResponse(verifyCfgResponse);
    pushResponse(closeCfgResponse);

    service->startUpdate(UPDATE_FILE_NAME);

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusBootloaderResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openCfgToWriteResponse);
    pushResponse(eraseCfgResponse);
    pushResponse(writeCfgResponse);
    pushResponse(writeCfgEofResponse);
    pushResponse(signCfgResponse);
    pushResponse(verifyCfgAfterWriteResponse);
    pushResponse(closeCfgAfterWriteResponse);

    service->continueUpdate();

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusFwResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwAfterRebootResponse);
    pushResponse(verifyFwAfterRebootResponse);
    pushResponse(closeFwAfterRebootResponse);

    pushResponse(openCfgAfterRebootResponse);
    pushResponse(verifyCfgAfterRebootResponse);
    pushResponse(closeCfgAfterRebootResponse);

    service->continueUpdate();
}

TEST_F(REF_19661_FwUpdate, fwUpdate_loadUpdateFiles_failed)
{
    // OLD and NEW signatures are the same
    const std::vector<uint8_t> OLD_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 1);
    const std::vector<uint8_t> OLD_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> NEW_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 1);
    const std::vector<uint8_t> NEW_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> FW_DATA = {1, 2, 3};
    const std::vector<uint8_t> CFG_DATA = {3, 4, 5};

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::POWER_UP);

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);

        EXPECT_CALL(zipFileReader, openArchive(UPDATE_FILE_NAME)).WillOnce(testing::Return(false));

        EXPECT_CALL(*callbackMock, onUpdateResult(EUpdateResult::OTHER_ERROR)).Times(1);
    }

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    service->startUpdate(UPDATE_FILE_NAME);
}

TEST_F(REF_19661_FwUpdate, fwUpdate_bootloaderIsCorrupted)
{
    // OLD and NEW signatures are the same
    const std::vector<uint8_t> OLD_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 1);
    const std::vector<uint8_t> OLD_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> NEW_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 1);
    const std::vector<uint8_t> NEW_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> FW_DATA = {1, 2, 3};
    const std::vector<uint8_t> CFG_DATA = {3, 4, 5};

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto getStatusErrorRequest = makeGetStatusRequest();
    const auto getStatusErrorResponse = makeGetStatusErrorResponse();

    sequenceId++;

    const auto metaInfoRequest = makeMetaInfoRequest();
    const auto metaInfoResponse = makeMetaInfoErrorResponse();

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));

        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(getStatusErrorRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(metaInfoRequest)).Times(1);

        EXPECT_CALL(zipFileReader, openArchive(UPDATE_FILE_NAME)).WillOnce(testing::Return(true));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA.size()));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA.size()));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_FW_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_CFG_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA));

        EXPECT_CALL(*callbackMock, onUpdateResult(EUpdateResult::OTHER_ERROR)).Times(1);
    }

    // it is possible that check starutup will be called multiple times,
    // for example when the endpoint restarted for some reason or while
    // FW update
    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);

    service->checkStartup();
    responseQueue.waitQueueEmpty();

    pushResponse(getStatusErrorResponse);
    pushResponse(metaInfoResponse);

    service->checkStartup();
    responseQueue.waitQueueEmpty();

    service->startUpdate(UPDATE_FILE_NAME);
}

TEST_F(REF_19661_FwUpdate, fwUpdate_fwOrCfgCorrupted)
{
    const std::vector<uint8_t> NEW_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 3);
    const std::vector<uint8_t> NEW_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 4);

    const std::vector<uint8_t> FW_DATA = {1, 2, 3};
    const std::vector<uint8_t> CFG_DATA = {3, 4, 5};

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse(BOOTLOADER_FILE_PATH, EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto openFwToWriteRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToWriteResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto eraseFwRequest = makeEraseRequest(FILE_HANDLE);
    const auto eraseFwResponse = makeEraseResponse();

    sequenceId++;

    const auto writeFwRequest = makeWriteRequest(FILE_HANDLE, 0, FW_DATA);
    const auto writeFwResponse = makeWriteResponse();

    sequenceId++;

    const auto writeFwEofRequest = makeWriteRequest(FILE_HANDLE, FW_DATA.size(), {});
    const auto writeFwEofResponse = makeWriteResponse();

    sequenceId++;

    const auto signFwRequest = makeSignRequest(FILE_HANDLE, NEW_FW_SIGNATURE_BYTES);
    const auto signFwResponse = makeSignResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto verifyFwAfterWriteRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwAfterWriteResponse = makeVerifyResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwAfterWriteRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwAfterWriteResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgToWriteRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgToWriteResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto eraseCfgRequest = makeEraseRequest(FILE_HANDLE);
    const auto eraseCfgResponse = makeEraseResponse();

    sequenceId++;

    const auto writeCfgRequest = makeWriteRequest(FILE_HANDLE, 0, CFG_DATA);
    const auto writeCfgResponse = makeWriteResponse();

    sequenceId++;

    const auto writeCfgEofRequest = makeWriteRequest(FILE_HANDLE, CFG_DATA.size(), {});
    const auto writeCfgEofResponse = makeWriteResponse();

    sequenceId++;

    const auto signCfgRequest = makeSignRequest(FILE_HANDLE, NEW_CFG_SIGNATURE_BYTES);
    const auto signCfgResponse = makeSignResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto verifyCfgAfterWriteRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgAfterWriteResponse = makeVerifyResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgAfterWriteRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgAfterWriteResponse = makeCloseResponse();

    sequenceId++;

    const auto rebootFwRequest = makeRebootRequest(FW_FILE_PATH);

    sequenceId++;

    const auto getStatusFwRequest = makeGetStatusRequest();
    const auto getStatusFwResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwAfterRebootRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwAfterRebootResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwAfterRebootRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwAfterRebootResponse = makeVerifyResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwAfterRebootRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwAfterRebootResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgAfterRebootRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgAfterRebootResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyCfgAfterRebootRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgAfterRebootResponse = makeVerifyResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgAfterRebootRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgAfterRebootResponse = makeCloseResponse();

    sequenceId++;

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);

        EXPECT_CALL(zipFileReader, openArchive(UPDATE_FILE_NAME)).WillOnce(testing::Return(true));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA.size()));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA.size()));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_FW_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_CFG_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA));

        EXPECT_CALL(avtpSocket, send(openFwToWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(eraseFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeFwEofRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(signFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwAfterWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwAfterWriteRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgToWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(eraseCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeCfgEofRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(signCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgAfterWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgAfterWriteRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootFwRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwAfterRebootRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgAfterRebootRequest)).Times(1);

        EXPECT_CALL(*callbackMock, onUpdateResult(EUpdateResult::NO_ERROR)).Times(1);
    }

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToWriteResponse);
    pushResponse(eraseFwResponse);
    pushResponse(writeFwResponse);
    pushResponse(writeFwEofResponse);
    pushResponse(signFwResponse);
    pushResponse(verifyFwAfterWriteResponse);
    pushResponse(closeFwAfterWriteResponse);

    pushResponse(openCfgToWriteResponse);
    pushResponse(eraseCfgResponse);
    pushResponse(writeCfgResponse);
    pushResponse(writeCfgEofResponse);
    pushResponse(signCfgResponse);
    pushResponse(verifyCfgAfterWriteResponse);
    pushResponse(closeCfgAfterWriteResponse);

    service->startUpdate(UPDATE_FILE_NAME);

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusFwResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwAfterRebootResponse);
    pushResponse(verifyFwAfterRebootResponse);
    pushResponse(closeFwAfterRebootResponse);

    pushResponse(openCfgAfterRebootResponse);
    pushResponse(verifyCfgAfterRebootResponse);
    pushResponse(closeCfgAfterRebootResponse);

    service->continueUpdate();
}

TEST_F(REF_19661_FwUpdate, fwUpdate_stopDiagReadTimeout)
{
    const std::vector<uint8_t> NEW_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 3);
    const std::vector<uint8_t> NEW_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 4);

    const std::vector<uint8_t> FW_DATA = {1, 2, 3};
    const std::vector<uint8_t> CFG_DATA = {3, 4, 5};

    const std::vector<uint8_t> counters(AVNU_COUNTERS_DATA_SIZE_BYTES, 1);
    const std::vector<uint32_t> comoCounters{1};

    const auto getStatusCheckStartupRequest = makeGetStatusRequest();
    const auto getStatusCheckStartupResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto getStatusHealthCheckRequest = makeGetStatusRequest();
    const auto getStatusHealthCheckResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto getStateRequest = makeGetStateRequest();
    const auto getStateResponse = makeGetStateResultResponse(ELinkState::ETHERNET_READY);

    sequenceId++;

    const auto [streamInputRequest, streamInputResponse] =
        makeCountersRequestResponse(ECounterGroup::STREAM_INPUT, counters);

    sequenceId++;

    const auto [avbInterfaceRequest, avbInterfaceResponse] =
        makeCountersRequestResponse(ECounterGroup::AVB_INTERFACE, counters);

    sequenceId++;

    const auto [clockDomainRequest, clockDomainResponse] =
        makeCountersRequestResponse(ECounterGroup::CLOCK_DOMAIN, counters);

    sequenceId++;

    const auto getCountersRequest = makeGetComoCountersRequest();
    const auto getCountersResponse = makeGetComoCountersResponse(comoCounters);

    sequenceId++;

    const auto systemLogOpenRequest = makeOpenRequest(SYSTEM_LOG_FILE);

    sequenceId++;

    const auto rebootBootloaderRequest = makeRebootRequest(BOOTLOADER_FILE_PATH);

    sequenceId++;

    const auto getStatusBootloaderRequest = makeGetStatusRequest();
    const auto getStatusBootloaderResponse =
        makeGetStatusResultResponse(BOOTLOADER_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwToWriteRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToWriteResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto eraseFwRequest = makeEraseRequest(FILE_HANDLE);
    const auto eraseFwResponse = makeEraseResponse();

    sequenceId++;

    const auto writeFwRequest = makeWriteRequest(FILE_HANDLE, 0, FW_DATA);
    const auto writeFwResponse = makeWriteResponse();

    sequenceId++;

    const auto writeFwEofRequest = makeWriteRequest(FILE_HANDLE, FW_DATA.size(), {});
    const auto writeFwEofResponse = makeWriteResponse();

    sequenceId++;

    const auto signFwRequest = makeSignRequest(FILE_HANDLE, NEW_FW_SIGNATURE_BYTES);
    const auto signFwResponse = makeSignResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto verifyFwAfterWriteRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwAfterWriteResponse = makeVerifyResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwAfterWriteRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwAfterWriteResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgToWriteRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgToWriteResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto eraseCfgRequest = makeEraseRequest(FILE_HANDLE);
    const auto eraseCfgResponse = makeEraseResponse();

    sequenceId++;

    const auto writeCfgRequest = makeWriteRequest(FILE_HANDLE, 0, CFG_DATA);
    const auto writeCfgResponse = makeWriteResponse();

    sequenceId++;

    const auto writeCfgEofRequest = makeWriteRequest(FILE_HANDLE, CFG_DATA.size(), {});
    const auto writeCfgEofResponse = makeWriteResponse();

    sequenceId++;

    const auto signCfgRequest = makeSignRequest(FILE_HANDLE, NEW_CFG_SIGNATURE_BYTES);
    const auto signCfgResponse = makeSignResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto verifyCfgAfterWriteRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgAfterWriteResponse = makeVerifyResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgAfterWriteRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgAfterWriteResponse = makeCloseResponse();

    sequenceId++;

    const auto rebootFwRequest = makeRebootRequest(FW_FILE_PATH);

    sequenceId++;

    const auto getStatusFwRequest = makeGetStatusRequest();
    const auto getStatusFwResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwAfterRebootRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwAfterRebootResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwAfterRebootRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwAfterRebootResponse = makeVerifyResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwAfterRebootRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwAfterRebootResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgAfterRebootRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgAfterRebootResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyCfgAfterRebootRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgAfterRebootResponse = makeVerifyResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgAfterRebootRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgAfterRebootResponse = makeCloseResponse();

    sequenceId++;

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));

        // check startup
        EXPECT_CALL(avtpSocket, send(getStatusCheckStartupRequest)).Times(1);

        EXPECT_CALL(healthCheckPeriodicExecutor, submitWithFixedDelay(_, _, _))
            .WillOnce(testing::Invoke([this](auto periodicTask, auto, auto) {
                submitPeriodicTask(periodicTask).wait();
                return p1.get_future();
            }));

        // health check
        EXPECT_CALL(avtpSocket, send(getStatusHealthCheckRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(getStateRequest)).Times(1);

        EXPECT_CALL(diagPeriodicExecutor, submitWithFixedDelay(_, _, _))
            .WillOnce(testing::Invoke([this](auto periodicTask, auto, auto) {
                submitPeriodicTask(periodicTask).wait();
                return p.get_future();
            }));

        // read diag
        EXPECT_CALL(avtpSocket, send(streamInputRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(avbInterfaceRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(clockDomainRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(getCountersRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(systemLogOpenRequest)).Times(1);

        EXPECT_CALL(zipFileReader, openArchive(UPDATE_FILE_NAME)).WillOnce(testing::Return(true));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA.size()));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA.size()));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_FW_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_CFG_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA));

        EXPECT_CALL(stopDiagReadTimer, start(_)).WillOnce([this](auto) {
            submitTimeoutTask(stopDiagReadTimerCallback);
        });

        EXPECT_CALL(avtpSocket, send(rebootBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwToWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(eraseFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeFwEofRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(signFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwAfterWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwAfterWriteRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgToWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(eraseCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeCfgEofRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(signCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgAfterWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgAfterWriteRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootFwRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwAfterRebootRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgAfterRebootRequest)).Times(1);

        EXPECT_CALL(*callbackMock, onUpdateResult(EUpdateResult::NO_ERROR)).Times(1);
    }

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusCheckStartupResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(getStatusHealthCheckResponse);
    pushResponse(getStateResponse);

    service->startHealthCheck();
    responseQueue.waitQueueEmpty();
    service->stopHealthCheck();

    pushResponse(streamInputResponse);
    pushResponse(avbInterfaceResponse);
    pushResponse(clockDomainResponse);
    pushResponse(getCountersResponse);

    service->startDiagRead();
    responseQueue.waitQueueEmpty();

    service->startUpdate(UPDATE_FILE_NAME);

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusBootloaderResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToWriteResponse);
    pushResponse(eraseFwResponse);
    pushResponse(writeFwResponse);
    pushResponse(writeFwEofResponse);
    pushResponse(signFwResponse);
    pushResponse(verifyFwAfterWriteResponse);
    pushResponse(closeFwAfterWriteResponse);

    pushResponse(openCfgToWriteResponse);
    pushResponse(eraseCfgResponse);
    pushResponse(writeCfgResponse);
    pushResponse(writeCfgEofResponse);
    pushResponse(signCfgResponse);
    pushResponse(verifyCfgAfterWriteResponse);
    pushResponse(closeCfgAfterWriteResponse);

    service->continueUpdate();

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusFwResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwAfterRebootResponse);
    pushResponse(verifyFwAfterRebootResponse);
    pushResponse(closeFwAfterRebootResponse);

    pushResponse(openCfgAfterRebootResponse);
    pushResponse(verifyCfgAfterRebootResponse);
    pushResponse(closeCfgAfterRebootResponse);

    service->continueUpdate();
}

TEST_F(REF_19661_FwUpdate, fwUpdate_OpenFwFile_error)
{
    const std::vector<uint8_t> NEW_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 3);
    const std::vector<uint8_t> NEW_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 4);

    const std::vector<uint8_t> FW_DATA = {1, 2, 3};
    const std::vector<uint8_t> CFG_DATA = {3, 4, 5};

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto openFwToVerifyRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToVerifyErrorResponse = makeOpenErrorResponse();

    sequenceId++;

    const auto rebootBootloaderRequest = makeRebootRequest(BOOTLOADER_FILE_PATH);

    sequenceId++;

    const auto getStatusBootloaderRequest = makeGetStatusRequest();
    const auto getStatusBootloaderResponse =
        makeGetStatusResultResponse(BOOTLOADER_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwToWriteRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToWriteResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto eraseFwRequest = makeEraseRequest(FILE_HANDLE);
    const auto eraseFwResponse = makeEraseResponse();

    sequenceId++;

    const auto writeFwRequest = makeWriteRequest(FILE_HANDLE, 0, FW_DATA);
    const auto writeFwResponse = makeWriteResponse();

    sequenceId++;

    const auto writeFwEofRequest = makeWriteRequest(FILE_HANDLE, FW_DATA.size(), {});
    const auto writeFwEofResponse = makeWriteResponse();

    sequenceId++;

    const auto signFwRequest = makeSignRequest(FILE_HANDLE, NEW_FW_SIGNATURE_BYTES);
    const auto signFwResponse = makeSignResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto verifyFwAfterWriteRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwAfterWriteResponse = makeVerifyResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwAfterWriteRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwAfterWriteResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgToWriteRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgToWriteResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto eraseCfgRequest = makeEraseRequest(FILE_HANDLE);
    const auto eraseCfgResponse = makeEraseResponse();

    sequenceId++;

    const auto writeCfgRequest = makeWriteRequest(FILE_HANDLE, 0, CFG_DATA);
    const auto writeCfgResponse = makeWriteResponse();

    sequenceId++;

    const auto writeCfgEofRequest = makeWriteRequest(FILE_HANDLE, CFG_DATA.size(), {});
    const auto writeCfgEofResponse = makeWriteResponse();

    sequenceId++;

    const auto signCfgRequest = makeSignRequest(FILE_HANDLE, NEW_CFG_SIGNATURE_BYTES);
    const auto signCfgResponse = makeSignResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto verifyCfgAfterWriteRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgAfterWriteResponse = makeVerifyResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgAfterWriteRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgAfterWriteResponse = makeCloseResponse();

    sequenceId++;

    const auto rebootFwRequest = makeRebootRequest(FW_FILE_PATH);

    sequenceId++;

    const auto getStatusFwRequest = makeGetStatusRequest();
    const auto getStatusFwResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwAfterRebootRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwAfterRebootResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwAfterRebootRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwAfterRebootResponse = makeVerifyResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwAfterRebootRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwAfterRebootResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgAfterRebootRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgAfterRebootResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyCfgAfterRebootRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgAfterRebootResponse = makeVerifyResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgAfterRebootRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgAfterRebootResponse = makeCloseResponse();

    sequenceId++;
    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);

        EXPECT_CALL(zipFileReader, openArchive(UPDATE_FILE_NAME)).WillOnce(testing::Return(true));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA.size()));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA.size()));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_FW_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_CFG_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA));

        EXPECT_CALL(avtpSocket, send(openFwToVerifyRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwToWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(eraseFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeFwEofRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(signFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwAfterWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwAfterWriteRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgToWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(eraseCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeCfgEofRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(signCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgAfterWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgAfterWriteRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootFwRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwAfterRebootRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgAfterRebootRequest)).Times(1);

        EXPECT_CALL(*callbackMock, onUpdateResult(EUpdateResult::NO_ERROR)).Times(1);
    }

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToVerifyErrorResponse);

    service->startUpdate(UPDATE_FILE_NAME);

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusBootloaderResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToWriteResponse);
    pushResponse(eraseFwResponse);
    pushResponse(writeFwResponse);
    pushResponse(writeFwEofResponse);
    pushResponse(signFwResponse);
    pushResponse(verifyFwAfterWriteResponse);
    pushResponse(closeFwAfterWriteResponse);

    pushResponse(openCfgToWriteResponse);
    pushResponse(eraseCfgResponse);
    pushResponse(writeCfgResponse);
    pushResponse(writeCfgEofResponse);
    pushResponse(signCfgResponse);
    pushResponse(verifyCfgAfterWriteResponse);
    pushResponse(closeCfgAfterWriteResponse);

    service->continueUpdate();

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusFwResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwAfterRebootResponse);
    pushResponse(verifyFwAfterRebootResponse);
    pushResponse(closeFwAfterRebootResponse);

    pushResponse(openCfgAfterRebootResponse);
    pushResponse(verifyCfgAfterRebootResponse);
    pushResponse(closeCfgAfterRebootResponse);

    service->continueUpdate();
}

TEST_F(REF_19661_FwUpdate, fwUpdate_OpenFwFile_timeout)
{
    const std::vector<uint8_t> NEW_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 3);
    const std::vector<uint8_t> NEW_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 4);

    const std::vector<uint8_t> FW_DATA = {1, 2, 3};
    const std::vector<uint8_t> CFG_DATA = {3, 4, 5};

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto openFwToVerifyRequest = makeOpenRequest(FW_FILE_PATH);

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);

        EXPECT_CALL(zipFileReader, openArchive(UPDATE_FILE_NAME)).WillOnce(testing::Return(true));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA.size()));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA.size()));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_FW_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_CFG_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA));

        EXPECT_CALL(avtpSocket, send(openFwToVerifyRequest)).Times(1);

        EXPECT_HW_RESET();

        EXPECT_CALL(*callbackMock, onUpdateResult(_)).Times(0);
    }

    EXPECT_CALL(aecpTimeoutControl, createTask_rvr(_, AECP_TIMEOUT, _))
        .WillOnce(testing::Return())
        .WillOnce([this](auto, auto, auto timeoutTask) { submitTimeoutTask(timeoutTask); });

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    service->startUpdate(UPDATE_FILE_NAME);

    responseQueue.waitQueueEmpty();
}

TEST_F(REF_19661_FwUpdate, fwUpdate_CheckFwVersion_error)
{
    const std::vector<uint8_t> OLD_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 1);
    const std::vector<uint8_t> OLD_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> NEW_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 3);
    const std::vector<uint8_t> NEW_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 4);

    const std::vector<uint8_t> FW_DATA = {1, 2, 3};
    const std::vector<uint8_t> CFG_DATA = {3, 4, 5};

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto openFwToVerifyRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToVerifyResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwErrorResponse = makeVerifyErrorResponse();

    sequenceId++;

    const auto rebootBootloaderRequest = makeRebootRequest(BOOTLOADER_FILE_PATH);

    sequenceId++;

    const auto getStatusBootloaderRequest = makeGetStatusRequest();
    const auto getStatusBootloaderResponse =
        makeGetStatusResultResponse(BOOTLOADER_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwToWriteRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToWriteResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto eraseFwRequest = makeEraseRequest(FILE_HANDLE);
    const auto eraseFwResponse = makeEraseResponse();

    sequenceId++;

    const auto writeFwRequest = makeWriteRequest(FILE_HANDLE, 0, FW_DATA);
    const auto writeFwResponse = makeWriteResponse();

    sequenceId++;

    const auto writeFwEofRequest = makeWriteRequest(FILE_HANDLE, FW_DATA.size(), {});
    const auto writeFwEofResponse = makeWriteResponse();

    sequenceId++;

    const auto signFwRequest = makeSignRequest(FILE_HANDLE, NEW_FW_SIGNATURE_BYTES);
    const auto signFwResponse = makeSignResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto verifyFwAfterWriteRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwAfterWriteResponse = makeVerifyResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwAfterWriteRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwAfterWriteResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgToWriteRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgToWriteResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto eraseCfgRequest = makeEraseRequest(FILE_HANDLE);
    const auto eraseCfgResponse = makeEraseResponse();

    sequenceId++;

    const auto writeCfgRequest = makeWriteRequest(FILE_HANDLE, 0, CFG_DATA);
    const auto writeCfgResponse = makeWriteResponse();

    sequenceId++;

    const auto writeCfgEofRequest = makeWriteRequest(FILE_HANDLE, CFG_DATA.size(), {});
    const auto writeCfgEofResponse = makeWriteResponse();

    sequenceId++;

    const auto signCfgRequest = makeSignRequest(FILE_HANDLE, NEW_CFG_SIGNATURE_BYTES);
    const auto signCfgResponse = makeSignResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto verifyCfgAfterWriteRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgAfterWriteResponse = makeVerifyResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgAfterWriteRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgAfterWriteResponse = makeCloseResponse();

    sequenceId++;

    const auto rebootFwRequest = makeRebootRequest(FW_FILE_PATH);

    sequenceId++;

    const auto getStatusFwRequest = makeGetStatusRequest();
    const auto getStatusFwResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwAfterRebootRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwAfterRebootResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwAfterRebootRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwAfterRebootResponse = makeVerifyResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwAfterRebootRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwAfterRebootResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgAfterRebootRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgAfterRebootResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyCfgAfterRebootRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgAfterRebootResponse = makeVerifyResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgAfterRebootRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgAfterRebootResponse = makeCloseResponse();

    sequenceId++;

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);

        EXPECT_CALL(zipFileReader, openArchive(UPDATE_FILE_NAME)).WillOnce(testing::Return(true));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA.size()));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA.size()));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_FW_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_CFG_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA));

        EXPECT_CALL(avtpSocket, send(openFwToVerifyRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwToWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(eraseFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeFwEofRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(signFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwAfterWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwAfterWriteRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgToWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(eraseCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeCfgEofRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(signCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgAfterWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgAfterWriteRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootFwRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwAfterRebootRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgAfterRebootRequest)).Times(1);

        EXPECT_CALL(*callbackMock, onUpdateResult(EUpdateResult::NO_ERROR)).Times(1);
    }

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToVerifyResponse);
    pushResponse(verifyFwErrorResponse);

    service->startUpdate(UPDATE_FILE_NAME);

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusBootloaderResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToWriteResponse);
    pushResponse(eraseFwResponse);
    pushResponse(writeFwResponse);
    pushResponse(writeFwEofResponse);
    pushResponse(signFwResponse);
    pushResponse(verifyFwAfterWriteResponse);
    pushResponse(closeFwAfterWriteResponse);

    pushResponse(openCfgToWriteResponse);
    pushResponse(eraseCfgResponse);
    pushResponse(writeCfgResponse);
    pushResponse(writeCfgEofResponse);
    pushResponse(signCfgResponse);
    pushResponse(verifyCfgAfterWriteResponse);
    pushResponse(closeCfgAfterWriteResponse);

    service->continueUpdate();

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusFwResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwAfterRebootResponse);
    pushResponse(verifyFwAfterRebootResponse);
    pushResponse(closeFwAfterRebootResponse);

    pushResponse(openCfgAfterRebootResponse);
    pushResponse(verifyCfgAfterRebootResponse);
    pushResponse(closeCfgAfterRebootResponse);

    service->continueUpdate();
}

TEST_F(REF_19661_FwUpdate, fwUpdate_CloseFwFile_error)
{
    const std::vector<uint8_t> OLD_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 1);
    const std::vector<uint8_t> OLD_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> NEW_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 3);
    const std::vector<uint8_t> NEW_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 4);

    const std::vector<uint8_t> FW_DATA = {1, 2, 3};
    const std::vector<uint8_t> CFG_DATA = {3, 4, 5};

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto openFwToVerifyRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToVerifyResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwResponse = makeVerifyResponse(OLD_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwErrorResponse = makeCloseErrorResponse();

    sequenceId++;

    const auto rebootBootloaderRequest = makeRebootRequest(BOOTLOADER_FILE_PATH);

    sequenceId++;

    const auto getStatusBootloaderRequest = makeGetStatusRequest();
    const auto getStatusBootloaderResponse =
        makeGetStatusResultResponse(BOOTLOADER_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwToWriteRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToWriteResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto eraseFwRequest = makeEraseRequest(FILE_HANDLE);
    const auto eraseFwResponse = makeEraseResponse();

    sequenceId++;

    const auto writeFwRequest = makeWriteRequest(FILE_HANDLE, 0, FW_DATA);
    const auto writeFwResponse = makeWriteResponse();

    sequenceId++;

    const auto writeFwEofRequest = makeWriteRequest(FILE_HANDLE, FW_DATA.size(), {});
    const auto writeFwEofResponse = makeWriteResponse();

    sequenceId++;

    const auto signFwRequest = makeSignRequest(FILE_HANDLE, NEW_FW_SIGNATURE_BYTES);
    const auto signFwResponse = makeSignResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto verifyFwAfterWriteRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwAfterWriteResponse = makeVerifyResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwAfterWriteRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwAfterWriteResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgToWriteRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgToWriteResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto eraseCfgRequest = makeEraseRequest(FILE_HANDLE);
    const auto eraseCfgResponse = makeEraseResponse();

    sequenceId++;

    const auto writeCfgRequest = makeWriteRequest(FILE_HANDLE, 0, CFG_DATA);
    const auto writeCfgResponse = makeWriteResponse();

    sequenceId++;

    const auto writeCfgEofRequest = makeWriteRequest(FILE_HANDLE, CFG_DATA.size(), {});
    const auto writeCfgEofResponse = makeWriteResponse();

    sequenceId++;

    const auto signCfgRequest = makeSignRequest(FILE_HANDLE, NEW_CFG_SIGNATURE_BYTES);
    const auto signCfgResponse = makeSignResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto verifyCfgAfterWriteRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgAfterWriteResponse = makeVerifyResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgAfterWriteRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgAfterWriteResponse = makeCloseResponse();

    sequenceId++;

    const auto rebootFwRequest = makeRebootRequest(FW_FILE_PATH);

    sequenceId++;

    const auto getStatusFwRequest = makeGetStatusRequest();
    const auto getStatusFwResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwAfterRebootRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwAfterRebootResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwAfterRebootRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwAfterRebootResponse = makeVerifyResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwAfterRebootRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwAfterRebootResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgAfterRebootRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgAfterRebootResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyCfgAfterRebootRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgAfterRebootResponse = makeVerifyResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgAfterRebootRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgAfterRebootResponse = makeCloseResponse();

    sequenceId++;

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);

        EXPECT_CALL(zipFileReader, openArchive(UPDATE_FILE_NAME)).WillOnce(testing::Return(true));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA.size()));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA.size()));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_FW_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_CFG_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA));

        EXPECT_CALL(avtpSocket, send(openFwToVerifyRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwToWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(eraseFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeFwEofRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(signFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwAfterWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwAfterWriteRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgToWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(eraseCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeCfgEofRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(signCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgAfterWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgAfterWriteRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootFwRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwAfterRebootRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgAfterRebootRequest)).Times(1);

        EXPECT_CALL(*callbackMock, onUpdateResult(EUpdateResult::NO_ERROR)).Times(1);
    }

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToVerifyResponse);
    pushResponse(verifyFwResponse);
    pushResponse(closeFwErrorResponse);

    service->startUpdate(UPDATE_FILE_NAME);

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusBootloaderResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToWriteResponse);
    pushResponse(eraseFwResponse);
    pushResponse(writeFwResponse);
    pushResponse(writeFwEofResponse);
    pushResponse(signFwResponse);
    pushResponse(verifyFwAfterWriteResponse);
    pushResponse(closeFwAfterWriteResponse);

    pushResponse(openCfgToWriteResponse);
    pushResponse(eraseCfgResponse);
    pushResponse(writeCfgResponse);
    pushResponse(writeCfgEofResponse);
    pushResponse(signCfgResponse);
    pushResponse(verifyCfgAfterWriteResponse);
    pushResponse(closeCfgAfterWriteResponse);

    service->continueUpdate();

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusFwResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwAfterRebootResponse);
    pushResponse(verifyFwAfterRebootResponse);
    pushResponse(closeFwAfterRebootResponse);

    pushResponse(openCfgAfterRebootResponse);
    pushResponse(verifyCfgAfterRebootResponse);
    pushResponse(closeCfgAfterRebootResponse);

    service->continueUpdate();
}

TEST_F(REF_19661_FwUpdate, fwUpdate_OpenCfgFile_error)
{
    const std::vector<uint8_t> OLD_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 1);
    const std::vector<uint8_t> OLD_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> NEW_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 3);
    const std::vector<uint8_t> NEW_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 4);

    const std::vector<uint8_t> FW_DATA = {1, 2, 3};
    const std::vector<uint8_t> CFG_DATA = {3, 4, 5};

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto openFwToVerifyRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToVerifyResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwResponse = makeVerifyResponse(OLD_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgErrorResponse = makeOpenErrorResponse();

    sequenceId++;

    const auto rebootBootloaderRequest = makeRebootRequest(BOOTLOADER_FILE_PATH);

    // sequenceId++;

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);

        EXPECT_CALL(zipFileReader, openArchive(UPDATE_FILE_NAME)).WillOnce(testing::Return(true));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA.size()));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA.size()));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_FW_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_CFG_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA));

        EXPECT_CALL(avtpSocket, send(openFwToVerifyRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(rebootBootloaderRequest)).Times(1);
    }

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToVerifyResponse);
    pushResponse(verifyFwResponse);
    pushResponse(closeFwResponse);

    pushResponse(openCfgErrorResponse);

    service->startUpdate(UPDATE_FILE_NAME);

    responseQueue.waitQueueEmpty();
}

TEST_F(REF_19661_FwUpdate, fwUpdate_OpenCfgFile_timeout)
{
    const std::vector<uint8_t> OLD_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 1);
    const std::vector<uint8_t> OLD_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> NEW_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 3);
    const std::vector<uint8_t> NEW_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 4);

    const std::vector<uint8_t> FW_DATA = {1, 2, 3};
    const std::vector<uint8_t> CFG_DATA = {3, 4, 5};

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto openFwToVerifyRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToVerifyResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwResponse = makeVerifyResponse(OLD_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgRequest = makeOpenRequest(CFG_FILE_PATH);

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);

        EXPECT_CALL(zipFileReader, openArchive(UPDATE_FILE_NAME)).WillOnce(testing::Return(true));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA.size()));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA.size()));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_FW_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_CFG_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA));

        EXPECT_CALL(avtpSocket, send(openFwToVerifyRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(_)).Times(0);

        EXPECT_CALL(*callbackMock, onUpdateResult(_)).Times(0);
    }

    EXPECT_CALL(aecpTimeoutControl, createTask_rvr(_, AECP_TIMEOUT, _))
        .WillOnce(testing::Return())
        .WillOnce(testing::Return())
        .WillOnce(testing::Return())
        .WillOnce(testing::Return())
        .WillOnce([this](auto, auto, auto timeoutTask) { submitTimeoutTask(timeoutTask); });

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToVerifyResponse);
    pushResponse(verifyFwResponse);
    pushResponse(closeFwResponse);

    service->startUpdate(UPDATE_FILE_NAME);

    responseQueue.waitQueueEmpty();
}

TEST_F(REF_19661_FwUpdate, fwUpdate_CheckCfgVersion_error)
{
    const std::vector<uint8_t> OLD_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 1);
    const std::vector<uint8_t> OLD_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> NEW_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 3);
    const std::vector<uint8_t> NEW_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 4);

    const std::vector<uint8_t> FW_DATA = {1, 2, 3};
    const std::vector<uint8_t> CFG_DATA = {3, 4, 5};

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto openFwToVerifyRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToVerifyResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwResponse = makeVerifyResponse(OLD_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyCfgRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgErrorResponse = makeVerifyErrorResponse();

    sequenceId++;

    const auto rebootBootloaderRequest = makeRebootRequest(BOOTLOADER_FILE_PATH);

    sequenceId++;

    const auto getStatusBootloaderRequest = makeGetStatusRequest();
    const auto getStatusBootloaderResponse =
        makeGetStatusResultResponse(BOOTLOADER_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwToWriteRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToWriteResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto eraseFwRequest = makeEraseRequest(FILE_HANDLE);
    const auto eraseFwResponse = makeEraseResponse();

    sequenceId++;

    const auto writeFwRequest = makeWriteRequest(FILE_HANDLE, 0, FW_DATA);
    const auto writeFwResponse = makeWriteResponse();

    sequenceId++;

    const auto writeFwEofRequest = makeWriteRequest(FILE_HANDLE, FW_DATA.size(), {});
    const auto writeFwEofResponse = makeWriteResponse();

    sequenceId++;

    const auto signFwRequest = makeSignRequest(FILE_HANDLE, NEW_FW_SIGNATURE_BYTES);
    const auto signFwResponse = makeSignResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto verifyFwAfterWriteRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwAfterWriteResponse = makeVerifyResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwAfterWriteRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwAfterWriteResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgToWriteRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgToWriteResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto eraseCfgRequest = makeEraseRequest(FILE_HANDLE);
    const auto eraseCfgResponse = makeEraseResponse();

    sequenceId++;

    const auto writeCfgRequest = makeWriteRequest(FILE_HANDLE, 0, CFG_DATA);
    const auto writeCfgResponse = makeWriteResponse();

    sequenceId++;

    const auto writeCfgEofRequest = makeWriteRequest(FILE_HANDLE, CFG_DATA.size(), {});
    const auto writeCfgEofResponse = makeWriteResponse();

    sequenceId++;

    const auto signCfgRequest = makeSignRequest(FILE_HANDLE, NEW_CFG_SIGNATURE_BYTES);
    const auto signCfgResponse = makeSignResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto verifyCfgAfterWriteRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgAfterWriteResponse = makeVerifyResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgAfterWriteRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgAfterWriteResponse = makeCloseResponse();

    sequenceId++;

    const auto rebootFwRequest = makeRebootRequest(FW_FILE_PATH);

    sequenceId++;

    const auto getStatusFwRequest = makeGetStatusRequest();
    const auto getStatusFwResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwAfterRebootRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwAfterRebootResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwAfterRebootRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwAfterRebootResponse = makeVerifyResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwAfterRebootRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwAfterRebootResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgAfterRebootRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgAfterRebootResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyCfgAfterRebootRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgAfterRebootResponse = makeVerifyResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgAfterRebootRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgAfterRebootResponse = makeCloseResponse();

    sequenceId++;

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);

        EXPECT_CALL(zipFileReader, openArchive(UPDATE_FILE_NAME)).WillOnce(testing::Return(true));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA.size()));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA.size()));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_FW_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_CFG_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA));

        EXPECT_CALL(avtpSocket, send(openFwToVerifyRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwToWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(eraseFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeFwEofRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(signFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwAfterWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwAfterWriteRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgToWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(eraseCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeCfgEofRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(signCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgAfterWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgAfterWriteRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootFwRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwAfterRebootRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgAfterRebootRequest)).Times(1);

        EXPECT_CALL(*callbackMock, onUpdateResult(EUpdateResult::NO_ERROR)).Times(1);
    }

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToVerifyResponse);
    pushResponse(verifyFwResponse);
    pushResponse(closeFwResponse);

    pushResponse(openCfgResponse);
    pushResponse(verifyCfgErrorResponse);

    service->startUpdate(UPDATE_FILE_NAME);

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusBootloaderResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToWriteResponse);
    pushResponse(eraseFwResponse);
    pushResponse(writeFwResponse);
    pushResponse(writeFwEofResponse);
    pushResponse(signFwResponse);
    pushResponse(verifyFwAfterWriteResponse);
    pushResponse(closeFwAfterWriteResponse);

    pushResponse(openCfgToWriteResponse);
    pushResponse(eraseCfgResponse);
    pushResponse(writeCfgResponse);
    pushResponse(writeCfgEofResponse);
    pushResponse(signCfgResponse);
    pushResponse(verifyCfgAfterWriteResponse);
    pushResponse(closeCfgAfterWriteResponse);

    service->continueUpdate();

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusFwResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwAfterRebootResponse);
    pushResponse(verifyFwAfterRebootResponse);
    pushResponse(closeFwAfterRebootResponse);

    pushResponse(openCfgAfterRebootResponse);
    pushResponse(verifyCfgAfterRebootResponse);
    pushResponse(closeCfgAfterRebootResponse);

    service->continueUpdate();
}

TEST_F(REF_19661_FwUpdate, fwUpdate_CloseCfgFile_error)
{
    const std::vector<uint8_t> OLD_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 1);
    const std::vector<uint8_t> OLD_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> NEW_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 3);
    const std::vector<uint8_t> NEW_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 4);

    const std::vector<uint8_t> FW_DATA = {1, 2, 3};
    const std::vector<uint8_t> CFG_DATA = {3, 4, 5};

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto openFwToVerifyRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToVerifyResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwResponse = makeVerifyResponse(OLD_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyCfgRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgResponse = makeVerifyResponse(OLD_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgErrorResponse = makeCloseErrorResponse();

    sequenceId++;

    const auto rebootBootloaderRequest = makeRebootRequest(BOOTLOADER_FILE_PATH);

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);

        EXPECT_CALL(zipFileReader, openArchive(UPDATE_FILE_NAME)).WillOnce(testing::Return(true));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA.size()));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA.size()));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_FW_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_CFG_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA));

        EXPECT_CALL(avtpSocket, send(openFwToVerifyRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootBootloaderRequest)).Times(1);
    }

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToVerifyResponse);
    pushResponse(verifyFwResponse);
    pushResponse(closeFwResponse);

    pushResponse(openCfgResponse);
    pushResponse(verifyCfgResponse);
    pushResponse(closeCfgErrorResponse);

    service->startUpdate(UPDATE_FILE_NAME);

    responseQueue.waitQueueEmpty();
}

TEST_F(REF_19661_FwUpdate, fwUpdate_rebootError)
{
    const std::vector<uint8_t> OLD_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 1);
    const std::vector<uint8_t> OLD_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> NEW_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 3);
    const std::vector<uint8_t> NEW_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 4);

    const std::vector<uint8_t> FW_DATA = {1, 2, 3};
    const std::vector<uint8_t> CFG_DATA = {3, 4, 5};

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto openFwToVerifyRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToVerifyResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwResponse = makeVerifyResponse(OLD_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyCfgRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgResponse = makeVerifyResponse(OLD_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgResponse = makeCloseResponse();

    sequenceId++;

    const auto rebootBootloaderErrorRequest = makeRebootRequest(BOOTLOADER_FILE_PATH);
    const auto rebootErrorResponse = makeRebootErrorResponse();

    sequenceId++;

    const auto rebootBootloaderRequest = makeRebootRequest(BOOTLOADER_FILE_PATH);

    sequenceId++;

    const auto getStatusBootloaderRequest = makeGetStatusRequest();
    const auto getStatusBootloaderResponse =
        makeGetStatusResultResponse(BOOTLOADER_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwToWriteRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToWriteResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto eraseFwRequest = makeEraseRequest(FILE_HANDLE);
    const auto eraseFwResponse = makeEraseResponse();

    sequenceId++;

    const auto writeFwRequest = makeWriteRequest(FILE_HANDLE, 0, FW_DATA);
    const auto writeFwResponse = makeWriteResponse();

    sequenceId++;

    const auto writeFwEofRequest = makeWriteRequest(FILE_HANDLE, FW_DATA.size(), {});
    const auto writeFwEofResponse = makeWriteResponse();

    sequenceId++;

    const auto signFwRequest = makeSignRequest(FILE_HANDLE, NEW_FW_SIGNATURE_BYTES);
    const auto signFwResponse = makeSignResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto verifyFwAfterWriteRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwAfterWriteResponse = makeVerifyResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwAfterWriteRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwAfterWriteResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgToWriteRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgToWriteResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto eraseCfgRequest = makeEraseRequest(FILE_HANDLE);
    const auto eraseCfgResponse = makeEraseResponse();

    sequenceId++;

    const auto writeCfgRequest = makeWriteRequest(FILE_HANDLE, 0, CFG_DATA);
    const auto writeCfgResponse = makeWriteResponse();

    sequenceId++;

    const auto writeCfgEofRequest = makeWriteRequest(FILE_HANDLE, CFG_DATA.size(), {});
    const auto writeCfgEofResponse = makeWriteResponse();

    sequenceId++;

    const auto signCfgRequest = makeSignRequest(FILE_HANDLE, NEW_CFG_SIGNATURE_BYTES);
    const auto signCfgResponse = makeSignResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto verifyCfgAfterWriteRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgAfterWriteResponse = makeVerifyResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgAfterWriteRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgAfterWriteResponse = makeCloseResponse();

    sequenceId++;

    const auto rebootFwRequest = makeRebootRequest(FW_FILE_PATH);

    sequenceId++;

    const auto getStatusFwRequest = makeGetStatusRequest();
    const auto getStatusFwResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwAfterRebootRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwAfterRebootResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwAfterRebootRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwAfterRebootResponse = makeVerifyResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwAfterRebootRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwAfterRebootResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgAfterRebootRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgAfterRebootResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyCfgAfterRebootRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgAfterRebootResponse = makeVerifyResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgAfterRebootRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgAfterRebootResponse = makeCloseResponse();

    sequenceId++;

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);

        EXPECT_CALL(zipFileReader, openArchive(UPDATE_FILE_NAME)).WillOnce(testing::Return(true));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA.size()));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA.size()));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_FW_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_CFG_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA));

        EXPECT_CALL(avtpSocket, send(openFwToVerifyRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootBootloaderErrorRequest)).Times(1);

        EXPECT_HW_RESET();

        EXPECT_CALL(avtpSocket, send(rebootBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwToWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(eraseFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeFwEofRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(signFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwAfterWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwAfterWriteRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgToWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(eraseCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeCfgEofRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(signCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgAfterWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgAfterWriteRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootFwRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwAfterRebootRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgAfterRebootRequest)).Times(1);

        EXPECT_CALL(*callbackMock, onUpdateResult(EUpdateResult::NO_ERROR)).Times(1);
    }

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToVerifyResponse);
    pushResponse(verifyFwResponse);
    pushResponse(closeFwResponse);

    pushResponse(openCfgResponse);
    pushResponse(verifyCfgResponse);
    pushResponse(closeCfgResponse);

    pushResponse(rebootErrorResponse);

    service->startUpdate(UPDATE_FILE_NAME);

    responseQueue.waitQueueEmpty();

    service->continueUpdate();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusBootloaderResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToWriteResponse);
    pushResponse(eraseFwResponse);
    pushResponse(writeFwResponse);
    pushResponse(writeFwEofResponse);
    pushResponse(signFwResponse);
    pushResponse(verifyFwAfterWriteResponse);
    pushResponse(closeFwAfterWriteResponse);

    pushResponse(openCfgToWriteResponse);
    pushResponse(eraseCfgResponse);
    pushResponse(writeCfgResponse);
    pushResponse(writeCfgEofResponse);
    pushResponse(signCfgResponse);
    pushResponse(verifyCfgAfterWriteResponse);
    pushResponse(closeCfgAfterWriteResponse);

    service->continueUpdate();

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusFwResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwAfterRebootResponse);
    pushResponse(verifyFwAfterRebootResponse);
    pushResponse(closeFwAfterRebootResponse);

    pushResponse(openCfgAfterRebootResponse);
    pushResponse(verifyCfgAfterRebootResponse);
    pushResponse(closeCfgAfterRebootResponse);

    service->continueUpdate();
}

TEST_F(REF_19661_FwUpdate, fwUpdate_rebootError_retryFailed)
{
    const std::vector<uint8_t> OLD_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 1);
    const std::vector<uint8_t> OLD_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> NEW_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 3);
    const std::vector<uint8_t> NEW_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 4);

    const std::vector<uint8_t> FW_DATA = {1, 2, 3};
    const std::vector<uint8_t> CFG_DATA = {3, 4, 5};

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto openFwToVerifyRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToVerifyResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwResponse = makeVerifyResponse(OLD_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyCfgRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgResponse = makeVerifyResponse(OLD_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgResponse = makeCloseResponse();

    sequenceId++;

    const auto rebootBootloaderErrorRequest = makeRebootRequest(BOOTLOADER_FILE_PATH);
    const auto rebootErrorResponse = makeRebootErrorResponse();

    sequenceId++;

    const auto rebootBootloaderErrorRequest1 = makeRebootRequest(BOOTLOADER_FILE_PATH);
    const auto rebootErrorResponse1 = makeRebootErrorResponse();

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);

        EXPECT_CALL(zipFileReader, openArchive(UPDATE_FILE_NAME)).WillOnce(testing::Return(true));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA.size()));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA.size()));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_FW_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_CFG_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA));

        EXPECT_CALL(avtpSocket, send(openFwToVerifyRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootBootloaderErrorRequest)).Times(1);

        EXPECT_HW_RESET();

        EXPECT_CALL(avtpSocket, send(rebootBootloaderErrorRequest1)).Times(1);

        EXPECT_CALL(*callbackMock, onUpdateResult(EUpdateResult::ENDPOINT_REBOOT_FAILED)).Times(1);
    }

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToVerifyResponse);
    pushResponse(verifyFwResponse);
    pushResponse(closeFwResponse);

    pushResponse(openCfgResponse);
    pushResponse(verifyCfgResponse);
    pushResponse(closeCfgResponse);

    pushResponse(rebootErrorResponse);

    service->startUpdate(UPDATE_FILE_NAME);

    responseQueue.waitQueueEmpty();

    pushResponse(rebootErrorResponse1);

    service->continueUpdate();

    responseQueue.waitQueueEmpty();
}

TEST_F(REF_19661_FwUpdate, fwUpdate_PrepareUpdate_openTimeout)
{
    const std::vector<uint8_t> OLD_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 1);
    const std::vector<uint8_t> OLD_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> NEW_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 3);
    const std::vector<uint8_t> NEW_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 4);

    const std::vector<uint8_t> FW_DATA = {1, 2, 3};
    const std::vector<uint8_t> CFG_DATA = {3, 4, 5};

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto openFwToVerifyRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToVerifyResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwResponse = makeVerifyResponse(OLD_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyCfgRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgResponse = makeVerifyResponse(OLD_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgResponse = makeCloseResponse();

    sequenceId++;

    const auto rebootBootloaderRequest = makeRebootRequest(BOOTLOADER_FILE_PATH);

    sequenceId++;

    const auto getStatusBootloaderRequest = makeGetStatusRequest();
    const auto getStatusBootloaderResponse =
        makeGetStatusResultResponse(BOOTLOADER_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwToWriteRequest = makeOpenRequest(FW_FILE_PATH);
    const auto timeoutSeqId = sequenceId;

    sequenceId++;

    const auto getStatusBootloaderRequest1 = makeGetStatusRequest();
    const auto getStatusBootloaderResponse1 =
        makeGetStatusResultResponse(BOOTLOADER_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto rebootBootloaderRequest1 = makeRebootRequest(BOOTLOADER_FILE_PATH);

    sequenceId++;

    const auto getStatusBootloaderRequest2 = makeGetStatusRequest();
    const auto getStatusBootloaderResponse2 =
        makeGetStatusResultResponse(BOOTLOADER_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwToWriteRequest1 = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToWriteResponse1 = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto eraseFwRequest = makeEraseRequest(FILE_HANDLE);
    const auto eraseFwResponse = makeEraseResponse();

    sequenceId++;

    const auto writeFwRequest = makeWriteRequest(FILE_HANDLE, 0, FW_DATA);
    const auto writeFwResponse = makeWriteResponse();

    sequenceId++;

    const auto writeFwEofRequest = makeWriteRequest(FILE_HANDLE, FW_DATA.size(), {});
    const auto writeFwEofResponse = makeWriteResponse();

    sequenceId++;

    const auto signFwRequest = makeSignRequest(FILE_HANDLE, NEW_FW_SIGNATURE_BYTES);
    const auto signFwResponse = makeSignResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto verifyFwAfterWriteRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwAfterWriteResponse = makeVerifyResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwAfterWriteRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwAfterWriteResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgToWriteRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgToWriteResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto eraseCfgRequest = makeEraseRequest(FILE_HANDLE);
    const auto eraseCfgResponse = makeEraseResponse();

    sequenceId++;

    const auto writeCfgRequest = makeWriteRequest(FILE_HANDLE, 0, CFG_DATA);
    const auto writeCfgResponse = makeWriteResponse();

    sequenceId++;

    const auto writeCfgEofRequest = makeWriteRequest(FILE_HANDLE, CFG_DATA.size(), {});
    const auto writeCfgEofResponse = makeWriteResponse();

    sequenceId++;

    const auto signCfgRequest = makeSignRequest(FILE_HANDLE, NEW_CFG_SIGNATURE_BYTES);
    const auto signCfgResponse = makeSignResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto verifyCfgAfterWriteRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgAfterWriteResponse = makeVerifyResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgAfterWriteRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgAfterWriteResponse = makeCloseResponse();

    sequenceId++;

    const auto rebootFwRequest = makeRebootRequest(FW_FILE_PATH);

    sequenceId++;

    const auto getStatusFwRequest = makeGetStatusRequest();
    const auto getStatusFwResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwAfterRebootRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwAfterRebootResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwAfterRebootRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwAfterRebootResponse = makeVerifyResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwAfterRebootRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwAfterRebootResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgAfterRebootRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgAfterRebootResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyCfgAfterRebootRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgAfterRebootResponse = makeVerifyResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgAfterRebootRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgAfterRebootResponse = makeCloseResponse();

    sequenceId++;

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);

        EXPECT_CALL(zipFileReader, openArchive(UPDATE_FILE_NAME)).WillOnce(testing::Return(true));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA.size()));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA.size()));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_FW_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_CFG_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA));

        EXPECT_CALL(avtpSocket, send(openFwToVerifyRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwToWriteRequest)).Times(1);

        EXPECT_HW_RESET();

        EXPECT_CALL(*callbackMock, onHwResetRequested).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusBootloaderRequest1)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootBootloaderRequest1)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusBootloaderRequest2)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwToWriteRequest1)).Times(1);
        EXPECT_CALL(avtpSocket, send(eraseFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeFwEofRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(signFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwAfterWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwAfterWriteRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgToWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(eraseCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeCfgEofRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(signCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgAfterWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgAfterWriteRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootFwRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwAfterRebootRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgAfterRebootRequest)).Times(1);

        EXPECT_CALL(*callbackMock, onUpdateResult(EUpdateResult::NO_ERROR)).Times(1);
    }

    EXPECT_CALL(aecpTimeoutControl, createTask_rvr(_, _, _))
        .WillRepeatedly([this, timeoutSeqId](auto seqId, auto, auto timeoutTask) {
            if (timeoutSeqId == seqId) {
                submitTimeoutTask(timeoutTask);
            }
        });

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToVerifyResponse);
    pushResponse(verifyFwResponse);
    pushResponse(closeFwResponse);

    pushResponse(openCfgResponse);
    pushResponse(verifyCfgResponse);
    pushResponse(closeCfgResponse);

    service->startUpdate(UPDATE_FILE_NAME);

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusBootloaderResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    service->continueUpdate();

    responseQueue.waitQueueEmpty();

    // HW reset was triggered here
    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusBootloaderResponse1);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    service->continueUpdate();

    responseQueue.waitQueueEmpty();

    // Reboot to bootloader after successfull HW reset
    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusBootloaderResponse2);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToWriteResponse1);
    pushResponse(eraseFwResponse);
    pushResponse(writeFwResponse);
    pushResponse(writeFwEofResponse);
    pushResponse(signFwResponse);
    pushResponse(verifyFwAfterWriteResponse);
    pushResponse(closeFwAfterWriteResponse);

    pushResponse(openCfgToWriteResponse);
    pushResponse(eraseCfgResponse);
    pushResponse(writeCfgResponse);
    pushResponse(writeCfgEofResponse);
    pushResponse(signCfgResponse);
    pushResponse(verifyCfgAfterWriteResponse);
    pushResponse(closeCfgAfterWriteResponse);

    service->continueUpdate();

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusFwResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwAfterRebootResponse);
    pushResponse(verifyFwAfterRebootResponse);
    pushResponse(closeFwAfterRebootResponse);

    pushResponse(openCfgAfterRebootResponse);
    pushResponse(verifyCfgAfterRebootResponse);
    pushResponse(closeCfgAfterRebootResponse);

    service->continueUpdate();
}

TEST_F(REF_19661_FwUpdate, fwUpdate_PrepareUpdate_timeout_retryFailed)
{
    const std::vector<uint8_t> OLD_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 1);
    const std::vector<uint8_t> OLD_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> NEW_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 3);
    const std::vector<uint8_t> NEW_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 4);

    const std::vector<uint8_t> FW_DATA = {1, 2, 3};
    const std::vector<uint8_t> CFG_DATA = {3, 4, 5};

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto openFwToVerifyRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToVerifyResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwResponse = makeVerifyResponse(OLD_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyCfgRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgResponse = makeVerifyResponse(OLD_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgResponse = makeCloseResponse();

    sequenceId++;

    const auto rebootBootloaderRequest = makeRebootRequest(BOOTLOADER_FILE_PATH);

    sequenceId++;

    const auto getStatusBootloaderRequest = makeGetStatusRequest();
    const auto getStatusBootloaderResponse =
        makeGetStatusResultResponse(BOOTLOADER_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwToWriteRequest = makeOpenRequest(FW_FILE_PATH);
    const auto timeoutSeqId = sequenceId;

    sequenceId++;

    const auto getStatusBootloaderRequest1 = makeGetStatusRequest();
    const auto getStatusBootloaderResponse1 =
        makeGetStatusResultResponse(BOOTLOADER_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwToWriteRequest1 = makeOpenRequest(FW_FILE_PATH);

    const auto timeoutSeqId1 = sequenceId;

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);

        EXPECT_CALL(zipFileReader, openArchive(UPDATE_FILE_NAME)).WillOnce(testing::Return(true));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA.size()));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA.size()));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_FW_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_CFG_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA));

        EXPECT_CALL(avtpSocket, send(openFwToVerifyRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwToWriteRequest)).Times(1);

        EXPECT_HW_RESET();

        EXPECT_CALL(*callbackMock, onUpdateResult(EUpdateResult::WRITE_FW_FAILED)).Times(1);
    }

    EXPECT_CALL(aecpTimeoutControl, createTask_rvr(_, _, _))
        .WillRepeatedly([this, timeoutSeqId, timeoutSeqId1](auto seqId, auto, auto timeoutTask) {
            if (timeoutSeqId == seqId || timeoutSeqId1 == seqId) {
                submitTimeoutTask(timeoutTask);
            }
        });

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToVerifyResponse);
    pushResponse(verifyFwResponse);
    pushResponse(closeFwResponse);

    pushResponse(openCfgResponse);
    pushResponse(verifyCfgResponse);
    pushResponse(closeCfgResponse);

    service->startUpdate(UPDATE_FILE_NAME);

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusBootloaderResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    service->continueUpdate();

    responseQueue.waitQueueEmpty();

    // HW reset was triggered here
    service->usbConnectionTimeout();
}

TEST_F(REF_19661_FwUpdate, fwUpdate_PrepareUpdate_openError)
{
    const std::vector<uint8_t> OLD_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 1);
    const std::vector<uint8_t> OLD_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> NEW_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 3);
    const std::vector<uint8_t> NEW_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 4);

    const std::vector<uint8_t> FW_DATA = {1, 2, 3};
    const std::vector<uint8_t> CFG_DATA = {3, 4, 5};

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto openFwToVerifyRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToVerifyResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwResponse = makeVerifyResponse(OLD_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyCfgRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgResponse = makeVerifyResponse(OLD_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgResponse = makeCloseResponse();

    sequenceId++;

    const auto rebootBootloaderRequest = makeRebootRequest(BOOTLOADER_FILE_PATH);

    sequenceId++;

    const auto getStatusBootloaderRequest = makeGetStatusRequest();
    const auto getStatusBootloaderResponse =
        makeGetStatusResultResponse(BOOTLOADER_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwToWriteRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToWriteErrorResponse = makeOpenErrorResponse();

    sequenceId++;

    const auto rebootBootloaderRequest1 = makeRebootRequest(BOOTLOADER_FILE_PATH);

    sequenceId++;

    const auto getStatusBootloaderRequest1 = makeGetStatusRequest();
    const auto getStatusBootloaderResponse1 =
        makeGetStatusResultResponse(BOOTLOADER_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto rebootBootloaderRequest2 = makeRebootRequest(BOOTLOADER_FILE_PATH);

    sequenceId++;

    const auto getStatusBootloaderRequest2 = makeGetStatusRequest();
    const auto getStatusBootloaderResponse2 =
        makeGetStatusResultResponse(BOOTLOADER_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwToWriteRequest1 = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToWriteResponse1 = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto eraseFwRequest = makeEraseRequest(FILE_HANDLE);
    const auto eraseFwResponse = makeEraseResponse();

    sequenceId++;

    const auto writeFwRequest = makeWriteRequest(FILE_HANDLE, 0, FW_DATA);
    const auto writeFwResponse = makeWriteResponse();

    sequenceId++;

    const auto writeFwEofRequest = makeWriteRequest(FILE_HANDLE, FW_DATA.size(), {});
    const auto writeFwEofResponse = makeWriteResponse();

    sequenceId++;

    const auto signFwRequest = makeSignRequest(FILE_HANDLE, NEW_FW_SIGNATURE_BYTES);
    const auto signFwResponse = makeSignResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto verifyFwAfterWriteRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwAfterWriteResponse = makeVerifyResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwAfterWriteRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwAfterWriteResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgToWriteRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgToWriteResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto eraseCfgRequest = makeEraseRequest(FILE_HANDLE);
    const auto eraseCfgResponse = makeEraseResponse();

    sequenceId++;

    const auto writeCfgRequest = makeWriteRequest(FILE_HANDLE, 0, CFG_DATA);
    const auto writeCfgResponse = makeWriteResponse();

    sequenceId++;

    const auto writeCfgEofRequest = makeWriteRequest(FILE_HANDLE, CFG_DATA.size(), {});
    const auto writeCfgEofResponse = makeWriteResponse();

    sequenceId++;

    const auto signCfgRequest = makeSignRequest(FILE_HANDLE, NEW_CFG_SIGNATURE_BYTES);
    const auto signCfgResponse = makeSignResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto verifyCfgAfterWriteRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgAfterWriteResponse = makeVerifyResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgAfterWriteRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgAfterWriteResponse = makeCloseResponse();

    sequenceId++;

    const auto rebootFwRequest = makeRebootRequest(FW_FILE_PATH);

    sequenceId++;

    const auto getStatusFwRequest = makeGetStatusRequest();
    const auto getStatusFwResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwAfterRebootRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwAfterRebootResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwAfterRebootRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwAfterRebootResponse = makeVerifyResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwAfterRebootRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwAfterRebootResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgAfterRebootRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgAfterRebootResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyCfgAfterRebootRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgAfterRebootResponse = makeVerifyResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgAfterRebootRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgAfterRebootResponse = makeCloseResponse();

    sequenceId++;

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);

        EXPECT_CALL(zipFileReader, openArchive(UPDATE_FILE_NAME)).WillOnce(testing::Return(true));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA.size()));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA.size()));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_FW_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_CFG_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA));

        EXPECT_CALL(avtpSocket, send(openFwToVerifyRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwToWriteRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootBootloaderRequest1)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusBootloaderRequest1)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootBootloaderRequest2)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusBootloaderRequest2)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwToWriteRequest1)).Times(1);
        EXPECT_CALL(avtpSocket, send(eraseFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeFwEofRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(signFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwAfterWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwAfterWriteRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgToWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(eraseCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeCfgEofRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(signCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgAfterWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgAfterWriteRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootFwRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwAfterRebootRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgAfterRebootRequest)).Times(1);

        EXPECT_CALL(*callbackMock, onUpdateResult(EUpdateResult::NO_ERROR)).Times(1);
    }

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToVerifyResponse);
    pushResponse(verifyFwResponse);
    pushResponse(closeFwResponse);

    pushResponse(openCfgResponse);
    pushResponse(verifyCfgResponse);
    pushResponse(closeCfgResponse);

    service->startUpdate(UPDATE_FILE_NAME);

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusBootloaderResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToWriteErrorResponse);

    service->continueUpdate();

    responseQueue.waitQueueEmpty();

    // SW reset was triggered here
    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusBootloaderResponse1);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    service->continueUpdate();

    // SW reset was triggered here
    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusBootloaderResponse2);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToWriteResponse1);
    pushResponse(eraseFwResponse);
    pushResponse(writeFwResponse);
    pushResponse(writeFwEofResponse);
    pushResponse(signFwResponse);
    pushResponse(verifyFwAfterWriteResponse);
    pushResponse(closeFwAfterWriteResponse);

    pushResponse(openCfgToWriteResponse);
    pushResponse(eraseCfgResponse);
    pushResponse(writeCfgResponse);
    pushResponse(writeCfgEofResponse);
    pushResponse(signCfgResponse);
    pushResponse(verifyCfgAfterWriteResponse);
    pushResponse(closeCfgAfterWriteResponse);

    service->continueUpdate();

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusFwResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwAfterRebootResponse);
    pushResponse(verifyFwAfterRebootResponse);
    pushResponse(closeFwAfterRebootResponse);

    pushResponse(openCfgAfterRebootResponse);
    pushResponse(verifyCfgAfterRebootResponse);
    pushResponse(closeCfgAfterRebootResponse);

    service->continueUpdate();
}

TEST_F(REF_19661_FwUpdate, fwUpdate_PrepareUpdate_openError_retryFailed)
{
    const std::vector<uint8_t> OLD_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 1);
    const std::vector<uint8_t> OLD_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> NEW_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 3);
    const std::vector<uint8_t> NEW_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 4);

    const std::vector<uint8_t> FW_DATA = {1, 2, 3};
    const std::vector<uint8_t> CFG_DATA = {3, 4, 5};

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto openFwToVerifyRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToVerifyResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwResponse = makeVerifyResponse(OLD_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyCfgRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgResponse = makeVerifyResponse(OLD_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgResponse = makeCloseResponse();

    sequenceId++;

    const auto rebootBootloaderRequest = makeRebootRequest(BOOTLOADER_FILE_PATH);

    sequenceId++;

    const auto getStatusBootloaderRequest = makeGetStatusRequest();
    const auto getStatusBootloaderResponse =
        makeGetStatusResultResponse(BOOTLOADER_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwToWriteRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToWriteErrorResponse = makeOpenErrorResponse();

    sequenceId++;

    const auto rebootBootloaderRequest1 = makeRebootRequest(BOOTLOADER_FILE_PATH);

    sequenceId++;

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);

        EXPECT_CALL(zipFileReader, openArchive(UPDATE_FILE_NAME)).WillOnce(testing::Return(true));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA.size()));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA.size()));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_FW_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_CFG_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA));

        EXPECT_CALL(avtpSocket, send(openFwToVerifyRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwToWriteRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootBootloaderRequest1)).Times(1);

        EXPECT_HW_RESET();
    }

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToVerifyResponse);
    pushResponse(verifyFwResponse);
    pushResponse(closeFwResponse);

    pushResponse(openCfgResponse);
    pushResponse(verifyCfgResponse);
    pushResponse(closeCfgResponse);

    service->startUpdate(UPDATE_FILE_NAME);

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusBootloaderResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToWriteErrorResponse);

    service->continueUpdate();

    responseQueue.waitQueueEmpty();

    service->usbConnectionTimeout();
    // HW reset was triggered here
}

TEST_F(REF_19661_FwUpdate, fwUpdate_checkVersionFailed)
{
    const std::vector<uint8_t> OLD_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 1);
    const std::vector<uint8_t> OLD_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> NEW_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 3);
    const std::vector<uint8_t> NEW_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 4);

    const std::vector<uint8_t> FW_DATA = {1, 2, 3};
    const std::vector<uint8_t> CFG_DATA = {3, 4, 5};

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto openFwToVerifyRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToVerifyResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwRequest = makeVerifyRequest(FILE_HANDLE);

    sequenceId++;

    const auto openFwToVerifyRequest1 = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToVerifyResponse1 = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwRequest1 = makeVerifyRequest(FILE_HANDLE);

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);

        EXPECT_CALL(zipFileReader, openArchive(UPDATE_FILE_NAME)).WillOnce(testing::Return(true));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA.size()));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA.size()));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_FW_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_CFG_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA));

        EXPECT_CALL(avtpSocket, send(openFwToVerifyRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwRequest)).WillOnce(testing::Return(true));

        EXPECT_HW_RESET();

        EXPECT_CALL(*callbackMock, onUpdateResult(EUpdateResult::CHECK_VERSION_FAILED)).Times(1);
    }

    EXPECT_CALL(aecpTimeoutControl, createTask_rvr(_, AECP_TIMEOUT, _))
        .WillOnce(testing::Return())
        .WillOnce(testing::Return())
        .WillOnce([this](auto, auto, auto timeoutTask) { submitTimeoutTask(timeoutTask); });

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToVerifyResponse);

    service->startUpdate(UPDATE_FILE_NAME);

    responseQueue.waitQueueEmpty();

    service->usbConnectionTimeout();
}

TEST_F(REF_19661_FwUpdate, fwUpdate_CheckFwAfterReboot_versionMismatch)
{
    // OLD and NEW CFG signatures are the same
    const std::vector<uint8_t> OLD_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 1);
    const std::vector<uint8_t> OLD_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> NEW_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 3);
    const std::vector<uint8_t> NEW_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> FW_DATA = {1, 2, 3};
    const std::vector<uint8_t> CFG_DATA = {3, 4, 5};

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto openFwToVerifyRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToVerifyResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwResponse = makeVerifyResponse(OLD_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyCfgRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgResponse = makeVerifyResponse(OLD_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgResponse = makeCloseResponse();

    sequenceId++;

    const auto rebootBootloaderRequest = makeRebootRequest(BOOTLOADER_FILE_PATH);

    sequenceId++;

    const auto getStatusBootloaderRequest = makeGetStatusRequest();
    const auto getStatusBootloaderResponse =
        makeGetStatusResultResponse(BOOTLOADER_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwToWriteRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToWriteResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto eraseFwRequest = makeEraseRequest(FILE_HANDLE);
    const auto eraseFwResponse = makeEraseResponse();

    sequenceId++;

    const auto writeFwRequest = makeWriteRequest(FILE_HANDLE, 0, FW_DATA);
    const auto writeFwResponse = makeWriteResponse();

    sequenceId++;

    const auto writeFwEofRequest = makeWriteRequest(FILE_HANDLE, FW_DATA.size(), {});
    const auto writeFwEofResponse = makeWriteResponse();

    sequenceId++;

    const auto signFwRequest = makeSignRequest(FILE_HANDLE, NEW_FW_SIGNATURE_BYTES);
    const auto signFwResponse = makeSignResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto verifyFwAfterWriteRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwAfterWriteResponse = makeVerifyResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwAfterWriteRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwAfterWriteResponse = makeCloseResponse();

    sequenceId++;

    const auto rebootFwRequest = makeRebootRequest(FW_FILE_PATH);

    sequenceId++;

    const auto getStatusFwRequest = makeGetStatusRequest();
    const auto getStatusFwResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwAfterRebootRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwAfterRebootResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwAfterRebootRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwAfterRebootErrorResponse = makeVerifyErrorResponse();

    sequenceId++;

    const auto rebootBootloaderRequest1 = makeRebootRequest(BOOTLOADER_FILE_PATH);

    sequenceId++;

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);

        EXPECT_CALL(zipFileReader, openArchive(UPDATE_FILE_NAME)).WillOnce(testing::Return(true));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA.size()));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA.size()));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_FW_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_CFG_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA));

        EXPECT_CALL(avtpSocket, send(openFwToVerifyRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwToWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(eraseFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeFwEofRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(signFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwAfterWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwAfterWriteRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootFwRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwAfterRebootRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwAfterRebootRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootBootloaderRequest1)).Times(1);

        EXPECT_HW_RESET();

        EXPECT_CALL(*callbackMock, onUpdateResult(EUpdateResult::VERSION_IS_NOT_MATCH)).Times(1);
    }

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToVerifyResponse);
    pushResponse(verifyFwResponse);
    pushResponse(closeFwResponse);

    pushResponse(openCfgResponse);
    pushResponse(verifyCfgResponse);
    pushResponse(closeCfgResponse);

    service->startUpdate(UPDATE_FILE_NAME);

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusBootloaderResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToWriteResponse);
    pushResponse(eraseFwResponse);
    pushResponse(writeFwResponse);
    pushResponse(writeFwEofResponse);
    pushResponse(signFwResponse);
    pushResponse(verifyFwAfterWriteResponse);
    pushResponse(closeFwAfterWriteResponse);

    service->continueUpdate();

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusFwResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwAfterRebootResponse);
    pushResponse(verifyFwAfterRebootErrorResponse);

    service->continueUpdate();

    responseQueue.waitQueueEmpty();

    service->usbConnectionTimeout();

    responseQueue.waitQueueEmpty();

    service->usbConnectionTimeout();
}

TEST_F(REF_19661_FwUpdate, fwUpdate_reboot_bootloader_usbConnectionTimeout)
{
    // OLD and NEW CFG signatures are the same
    const std::vector<uint8_t> OLD_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 1);
    const std::vector<uint8_t> OLD_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> NEW_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 3);
    const std::vector<uint8_t> NEW_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> FW_DATA = {1, 2, 3};
    const std::vector<uint8_t> CFG_DATA = {3, 4, 5};

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto openFwToVerifyRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToVerifyResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwResponse = makeVerifyResponse(OLD_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyCfgRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgResponse = makeVerifyResponse(OLD_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgResponse = makeCloseResponse();

    sequenceId++;

    const auto rebootBootloaderRequest = makeRebootRequest(BOOTLOADER_FILE_PATH);

    sequenceId++;

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);

        EXPECT_CALL(zipFileReader, openArchive(UPDATE_FILE_NAME)).WillOnce(testing::Return(true));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA.size()));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA.size()));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_FW_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_CFG_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA));

        EXPECT_CALL(avtpSocket, send(openFwToVerifyRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootBootloaderRequest)).Times(1);

        EXPECT_HW_RESET();
    }

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToVerifyResponse);
    pushResponse(verifyFwResponse);
    pushResponse(closeFwResponse);

    pushResponse(openCfgResponse);
    pushResponse(verifyCfgResponse);
    pushResponse(closeCfgResponse);

    service->startUpdate(UPDATE_FILE_NAME);

    responseQueue.waitQueueEmpty();

    service->usbConnectionTimeout();
}

TEST_F(REF_19661_FwUpdate, fwUpdate_WriteFw_usbConnectionTimeout)
{
    const std::vector<uint8_t> OLD_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 1);
    const std::vector<uint8_t> OLD_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> NEW_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 3);
    const std::vector<uint8_t> NEW_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> FW_DATA = {1, 2, 3};
    const std::vector<uint8_t> CFG_DATA = {3, 4, 5};

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto openFwToVerifyRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToVerifyResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwResponse = makeVerifyResponse(OLD_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyCfgRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgResponse = makeVerifyResponse(OLD_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgResponse = makeCloseResponse();

    sequenceId++;

    const auto rebootBootloaderRequest = makeRebootRequest(BOOTLOADER_FILE_PATH);

    sequenceId++;

    const auto getStatusBootloaderRequest = makeGetStatusRequest();
    const auto getStatusBootloaderResponse =
        makeGetStatusResultResponse(BOOTLOADER_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwToWriteRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToWriteResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto eraseFwRequest = makeEraseRequest(FILE_HANDLE);
    const auto eraseFwResponse = makeEraseResponse();

    sequenceId++;

    const auto writeFwRequest = makeWriteRequest(FILE_HANDLE, 0, FW_DATA);
    const auto timeoutSeqId = sequenceId;

    sequenceId++;

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);

        EXPECT_CALL(zipFileReader, openArchive(UPDATE_FILE_NAME)).WillOnce(testing::Return(true));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA.size()));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA.size()));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_FW_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_CFG_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA));

        EXPECT_CALL(avtpSocket, send(openFwToVerifyRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwToWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(eraseFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeFwRequest)).Times(1);

        EXPECT_HW_RESET();

        EXPECT_CALL(*callbackMock, onUpdateResult(EUpdateResult::WRITE_FW_FAILED)).Times(1);
    }

    EXPECT_CALL(aecpTimeoutControl, createTask_rvr(_, _, _))
        .WillRepeatedly([this, timeoutSeqId](auto seqId, auto, auto timeoutTask) {
            if (timeoutSeqId == seqId) {
                submitTimeoutTask(timeoutTask);
            }
        });

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToVerifyResponse);
    pushResponse(verifyFwResponse);
    pushResponse(closeFwResponse);

    pushResponse(openCfgResponse);
    pushResponse(verifyCfgResponse);
    pushResponse(closeCfgResponse);

    service->startUpdate(UPDATE_FILE_NAME);

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusBootloaderResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToWriteResponse);
    pushResponse(eraseFwResponse);

    service->continueUpdate();

    responseQueue.waitQueueEmpty();

    service->usbConnectionTimeout();
}

TEST_F(REF_19661_FwUpdate, fwUpdate_WriteCfg_usbConnectionTimeout)
{
    // OLD and NEW FW signatures are the same
    const std::vector<uint8_t> OLD_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 1);
    const std::vector<uint8_t> OLD_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> NEW_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 1);
    const std::vector<uint8_t> NEW_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 4);

    const std::vector<uint8_t> FW_DATA = {1, 2, 3};
    const std::vector<uint8_t> CFG_DATA = {3, 4, 5};

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto openFwToVerifyRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToVerifyResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwResponse = makeVerifyResponse(OLD_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyCfgRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgResponse = makeVerifyResponse(OLD_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgResponse = makeCloseResponse();

    sequenceId++;

    const auto rebootBootloaderRequest = makeRebootRequest(BOOTLOADER_FILE_PATH);

    sequenceId++;

    const auto getStatusBootloaderRequest = makeGetStatusRequest();
    const auto getStatusBootloaderResponse =
        makeGetStatusResultResponse(BOOTLOADER_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openCfgToWriteRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgToWriteResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto eraseCfgRequest = makeEraseRequest(FILE_HANDLE);
    const auto eraseCfgResponse = makeEraseResponse();

    sequenceId++;

    const auto writeCfgRequest = makeWriteRequest(FILE_HANDLE, 0, CFG_DATA);
    const auto timeoutSeqId = sequenceId;

    sequenceId++;

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);

        EXPECT_CALL(zipFileReader, openArchive(UPDATE_FILE_NAME)).WillOnce(testing::Return(true));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA.size()));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA.size()));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_FW_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_CFG_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA));

        EXPECT_CALL(avtpSocket, send(openFwToVerifyRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgToWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(eraseCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeCfgRequest)).Times(1);

        EXPECT_HW_RESET();

        EXPECT_CALL(*callbackMock, onUpdateResult(EUpdateResult::WRITE_CFG_FAILED)).Times(1);
    }

    EXPECT_CALL(aecpTimeoutControl, createTask_rvr(_, _, _))
        .WillRepeatedly([this, timeoutSeqId](auto seqId, auto, auto timeoutTask) {
            if (timeoutSeqId == seqId) {
                submitTimeoutTask(timeoutTask);
            }
        });

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToVerifyResponse);
    pushResponse(verifyFwResponse);
    pushResponse(closeFwResponse);

    pushResponse(openCfgResponse);
    pushResponse(verifyCfgResponse);
    pushResponse(closeCfgResponse);

    service->startUpdate(UPDATE_FILE_NAME);

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusBootloaderResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openCfgToWriteResponse);
    pushResponse(eraseCfgResponse);

    service->continueUpdate();

    responseQueue.waitQueueEmpty();

    service->usbConnectionTimeout();
}

TEST_F(REF_19661_FwUpdate, fwUpdate_rebootFw_usbTimeout)
{
    const std::vector<uint8_t> OLD_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 1);
    const std::vector<uint8_t> OLD_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 2);

    const std::vector<uint8_t> NEW_FW_SIGNATURE_BYTES(SIGNATURE_SIZE, 3);
    const std::vector<uint8_t> NEW_CFG_SIGNATURE_BYTES(SIGNATURE_SIZE, 4);

    const std::vector<uint8_t> FW_DATA = {1, 2, 3};
    const std::vector<uint8_t> CFG_DATA = {3, 4, 5};

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse(FW_FILE_PATH, EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto openFwToVerifyRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToVerifyResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyFwRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwResponse = makeVerifyResponse(OLD_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto verifyCfgRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgResponse = makeVerifyResponse(OLD_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgResponse = makeCloseResponse();

    sequenceId++;

    const auto rebootBootloaderRequest = makeRebootRequest(BOOTLOADER_FILE_PATH);

    sequenceId++;

    const auto getStatusBootloaderRequest = makeGetStatusRequest();
    const auto getStatusBootloaderResponse =
        makeGetStatusResultResponse(BOOTLOADER_FILE_PATH, EDeviceResetReason::SOFTWARE);

    sequenceId++;

    const auto openFwToWriteRequest = makeOpenRequest(FW_FILE_PATH);
    const auto openFwToWriteResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto eraseFwRequest = makeEraseRequest(FILE_HANDLE);
    const auto eraseFwResponse = makeEraseResponse();

    sequenceId++;

    const auto writeFwRequest = makeWriteRequest(FILE_HANDLE, 0, FW_DATA);
    const auto writeFwResponse = makeWriteResponse();

    sequenceId++;

    const auto writeFwEofRequest = makeWriteRequest(FILE_HANDLE, FW_DATA.size(), {});
    const auto writeFwEofResponse = makeWriteResponse();

    sequenceId++;

    const auto signFwRequest = makeSignRequest(FILE_HANDLE, NEW_FW_SIGNATURE_BYTES);
    const auto signFwResponse = makeSignResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto verifyFwAfterWriteRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyFwAfterWriteResponse = makeVerifyResponse(NEW_FW_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeFwAfterWriteRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeFwAfterWriteResponse = makeCloseResponse();

    sequenceId++;

    const auto openCfgToWriteRequest = makeOpenRequest(CFG_FILE_PATH);
    const auto openCfgToWriteResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto eraseCfgRequest = makeEraseRequest(FILE_HANDLE);
    const auto eraseCfgResponse = makeEraseResponse();

    sequenceId++;

    const auto writeCfgRequest = makeWriteRequest(FILE_HANDLE, 0, CFG_DATA);
    const auto writeCfgResponse = makeWriteResponse();

    sequenceId++;

    const auto writeCfgEofRequest = makeWriteRequest(FILE_HANDLE, CFG_DATA.size(), {});
    const auto writeCfgEofResponse = makeWriteResponse();

    sequenceId++;

    const auto signCfgRequest = makeSignRequest(FILE_HANDLE, NEW_CFG_SIGNATURE_BYTES);
    const auto signCfgResponse = makeSignResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto verifyCfgAfterWriteRequest = makeVerifyRequest(FILE_HANDLE);
    const auto verifyCfgAfterWriteResponse = makeVerifyResponse(NEW_CFG_SIGNATURE_BYTES);

    sequenceId++;

    const auto closeCfgAfterWriteRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeCfgAfterWriteResponse = makeCloseResponse();

    sequenceId++;

    const auto rebootFwRequest = makeRebootRequest(FW_FILE_PATH);

    sequenceId++;

    {
        InSequence seq;

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);

        EXPECT_CALL(zipFileReader, openArchive(UPDATE_FILE_NAME)).WillOnce(testing::Return(true));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA.size()));
        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA.size()));

        EXPECT_CALL(zipFileReader, getEntrySize(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_FW_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, getEntrySize(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(SIGNATURE_SIZE));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_SIGNATURE_FILE))
            .WillOnce(testing::Return(NEW_CFG_SIGNATURE_BYTES));

        EXPECT_CALL(zipFileReader, readEntryData(FIRMWARE_UPDATE_FILE))
            .WillOnce(testing::Return(FW_DATA));
        EXPECT_CALL(zipFileReader, readEntryData(CONFIG_UPDATE_FILE))
            .WillOnce(testing::Return(CFG_DATA));

        EXPECT_CALL(avtpSocket, send(openFwToVerifyRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(avtpSocket, send(getStatusBootloaderRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openFwToWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(eraseFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeFwEofRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(signFwRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyFwAfterWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeFwAfterWriteRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(openCfgToWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(eraseCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(writeCfgEofRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(signCfgRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(verifyCfgAfterWriteRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(closeCfgAfterWriteRequest)).Times(1);

        EXPECT_CALL(avtpSocket, send(rebootFwRequest)).Times(1);

        EXPECT_HW_RESET();

        EXPECT_CALL(*callbackMock, onUpdateResult(EUpdateResult::ENDPOINT_REBOOT_FAILED)).Times(1);
    }

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToVerifyResponse);
    pushResponse(verifyFwResponse);
    pushResponse(closeFwResponse);

    pushResponse(openCfgResponse);
    pushResponse(verifyCfgResponse);
    pushResponse(closeCfgResponse);

    service->startUpdate(UPDATE_FILE_NAME);

    responseQueue.waitQueueEmpty();

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusBootloaderResponse);
    service->checkStartup();

    responseQueue.waitQueueEmpty();

    pushResponse(openFwToWriteResponse);
    pushResponse(eraseFwResponse);
    pushResponse(writeFwResponse);
    pushResponse(writeFwEofResponse);
    pushResponse(signFwResponse);
    pushResponse(verifyFwAfterWriteResponse);
    pushResponse(closeFwAfterWriteResponse);

    pushResponse(openCfgToWriteResponse);
    pushResponse(eraseCfgResponse);
    pushResponse(writeCfgResponse);
    pushResponse(writeCfgEofResponse);
    pushResponse(signCfgResponse);
    pushResponse(verifyCfgAfterWriteResponse);
    pushResponse(closeCfgAfterWriteResponse);

    service->continueUpdate();

    responseQueue.waitQueueEmpty();

    service->usbConnectionTimeout();

    responseQueue.waitQueueEmpty();

    service->usbConnectionTimeout();
}
