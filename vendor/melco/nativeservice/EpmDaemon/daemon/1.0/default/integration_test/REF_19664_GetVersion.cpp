/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EpmdIntegrationTest.h"

#include "IntegrationTestUtils.h"

#include "EErrorCode.h"
#include "Tbon.h"

static const std::string ACTIVE_EXECUTABLE = "activeExecutable";
static const std::string CHIP_REVISION = "chipRevision";
static const std::string ROOT = "root";
static const std::string BOOTLOADER = "bootloader";
static const std::string MAIN = "main";
static const std::string CONFIGURATION = "configuration";

class REF_19664_GetVersionTest : public EpmdIntegrationTest {
public:
    bool testFinished = false;

    std::vector<uint8_t> makeMetaInfoRequest()
    {
        const std::vector<TbonParameter> META_INFO_REQUEST = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0001)},  // Method 0001 - Request meta info
            {TbonParamType::OBJECT, {}},                       // Empty object
        };
        return prepareSetControlRequestPacket(SYSTEM_DESCRIPTOR_INDEX, sequenceId,
                                              META_INFO_REQUEST);
    }

    std::vector<uint8_t> makeMetaInfoResultResponse(const std::string& activeExecutable,
                                                    const std::string& chipRevision,
                                                    const std::string& root,
                                                    const std::string& bootloader,
                                                    const std::string& main,
                                                    const std::string& configuration)
    {
        const std::vector<TbonParameter> META_INFO_RESPONSE_PARAMS = {
            {TbonParamType::STRING, tbon_fromString(activeExecutable)},  // activeExecutable
            {TbonParamType::STRING, tbon_fromString(chipRevision)},      // chipRevision
            {TbonParamType::STRING, tbon_fromString(root)},              // root
            {TbonParamType::STRING, tbon_fromString(bootloader)},        // bootloader
            {TbonParamType::STRING, tbon_fromString(main)},              // main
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

    std::vector<uint8_t> makeMetaInfoErrorResponse(EErrorCode errorCode)
    {
        const std::vector<TbonParameter> META_INFO_RESPONSE_PARAMS = {
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(errorCode))},  // errorCode
        };
        const std::vector<TbonParameter> META_INFO_RESPONSE = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0001)},  // Method 0001 - Request meta info
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
            {TbonParamType::OBJECT, toByteArray(META_INFO_RESPONSE_PARAMS)},
        };
        return prepareSetControlResponsePacket(avtpStatusNoError, SYSTEM_DESCRIPTOR_INDEX,
                                               sequenceId, META_INFO_RESPONSE);
    }

    void peformGetVersionSequence()
    {
        service->connect(interfaceName, callbackMock);
        service->requestVersion();
    }
};

TEST_F(REF_19664_GetVersionTest, requestVersion_result)
{
    const FwVersion expectedFwVersion = {
        .activeExcecutable = ACTIVE_EXECUTABLE,
        .chipRevision = CHIP_REVISION,
        .root = ROOT,
        .bootloader = BOOTLOADER,
        .main = MAIN,
        .configuration = CONFIGURATION,
    };

    const auto metaInfoRequestPacket = makeMetaInfoRequest();
    const auto metaInfoResponsePacket = makeMetaInfoResultResponse(
        ACTIVE_EXECUTABLE, CHIP_REVISION, ROOT, BOOTLOADER, MAIN, CONFIGURATION);

    EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
    EXPECT_CALL(avtpSocket, send(metaInfoRequestPacket)).Times(1);
    pushResponse(metaInfoResponsePacket);

    EXPECT_CALL(*callbackMock, onVersionRequestResult(expectedFwVersion)).Times(1);

    peformGetVersionSequence();
}

// EpmDaemon has no special logic to check with test for the following two cases,
// but the correct hanling of these cases can be observed in the logs
TEST_F(REF_19664_GetVersionTest, requestVersion_commonError)
{
    const FwVersion expectedFwVersion;
    const auto metaInfoRequestPacket = makeMetaInfoRequest();
    const auto metaInfoResponsePacket = makeMetaInfoErrorResponse(EErrorCode::PARSE_ERROR);

    EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
    EXPECT_CALL(avtpSocket, send(metaInfoRequestPacket)).Times(1);
    pushResponse(metaInfoResponsePacket);

    EXPECT_CALL(*callbackMock, onVersionRequestResult(expectedFwVersion)).Times(1);

    peformGetVersionSequence();
}

TEST_F(REF_19664_GetVersionTest, requestVersion_timeout)
{
    const FwVersion expectedFwVersion;
    const auto metaInfoRequestPacket = makeMetaInfoRequest();

    EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
    EXPECT_CALL(avtpSocket, send(metaInfoRequestPacket)).Times(1);

    EXPECT_CALL(aecpTimeoutControl, createTask_rvr(0, AECP_TIMEOUT, _))
        .WillOnce(testing::Invoke([this](auto, auto, auto task) { submitTimeoutTask(task); }));

    EXPECT_CALL(*callbackMock, onVersionRequestResult(expectedFwVersion)).Times(1);

    peformGetVersionSequence();
}
