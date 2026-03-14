/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FileAccessService.h"
#include "Defs.h"

#include "MockEndpointFileServiceResponseListener.h"
#include "MockSetControlCommandSender.h"

#include "EErrorCode.h"
#include "EFileOperationStatus.h"
#include "Tbon.h"
#include "TbonParamType.h"

#include <algorithm>
#include <vector>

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
using ::testing::Eq;
using ::testing::Matcher;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::StrictMock;
using ::testing::Test;

static constexpr uint16_t FILE_ACCESS_DESCRIPTOR_INDEX = 0x0001;

static constexpr uint16_t OPEN_METHOD_ID = 0x0000;
static constexpr uint16_t CLOSE_METHOD_ID = 0x0001;
static constexpr uint16_t READ_METHOD_ID = 0x0002;
static constexpr uint16_t WRITE_METHOD_ID = 0x0003;
static constexpr uint16_t ERASE_METHOD_ID = 0x0004;
static constexpr uint16_t VERIFY_METHOD_ID = 0x0005;
static constexpr uint16_t SIGN_METHOD_ID = 0x0006;

static constexpr uint16_t TEST_SEQ_ID = 0xFFFF;
static constexpr uint16_t TEST_HANDLE = 0xFFEE;

class FileAccessServiceTest : public Test {
public:
    FileAccessServiceTest()
        : mFileAccessService{mSetControlCommandSender, mEndpointFileServiceResponseListener}
    {
        ON_CALL(mSetControlCommandSender, prepare(_, _)).WillByDefault(Return(TEST_SEQ_ID));

        ON_CALL(mSetControlCommandSender, send(_, _, _)).WillByDefault(Return(true));
    }

protected:
    NiceMock<MockSetControlCommandSender> mSetControlCommandSender;
    StrictMock<MockEndpointFileServiceResponseListener> mEndpointFileServiceResponseListener;
    FileAccessService mFileAccessService;
};

TEST_F(FileAccessServiceTest, Open_Success)
{
    const std::string testString = "";

    const std::vector<TbonParameter> OPEN_PARAM_OBJECT = {
        {TbonParamType::STRING, tbon_fromString(testString)},
    };

    const std::vector<TbonParameter> OPEN_REQUEST = {
        {TbonParamType::UINT16, tbon_fromUint16(OPEN_METHOD_ID)},
        {TbonParamType::OBJECT, toByteArray(OPEN_PARAM_OBJECT)},
    };

    EXPECT_CALL(mSetControlCommandSender, prepare(FILE_ACCESS_DESCRIPTOR_INDEX, OPEN_REQUEST))
        .Times(1)
        .WillOnce(Return(TEST_SEQ_ID));
    EXPECT_CALL(mSetControlCommandSender, send(TEST_SEQ_ID, DEFAULT_AVDECC_TIMEOUT, true))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_CALL(mEndpointFileServiceResponseListener, onOpen(_, _, _)).Times(0);

    mFileAccessService.open(testString);
}

TEST_F(FileAccessServiceTest, Open_Failure)
{
    const std::string testString = "";

    const std::vector<TbonParameter> OPEN_PARAM_OBJECT = {
        {TbonParamType::STRING, tbon_fromString(testString)},
    };

    const std::vector<TbonParameter> OPEN_REQUEST = {
        {TbonParamType::UINT16, tbon_fromUint16(OPEN_METHOD_ID)},
        {TbonParamType::OBJECT, toByteArray(OPEN_PARAM_OBJECT)},
    };

    EXPECT_CALL(mSetControlCommandSender, prepare(FILE_ACCESS_DESCRIPTOR_INDEX, OPEN_REQUEST))
        .Times(1)
        .WillOnce(Return(TEST_SEQ_ID));
    EXPECT_CALL(mSetControlCommandSender, send(TEST_SEQ_ID, DEFAULT_AVDECC_TIMEOUT, true))
        .Times(1)
        .WillOnce(Return(false));
    EXPECT_CALL(mEndpointFileServiceResponseListener,
                onOpen(testString, EFileOperationStatus::SOCKET_ERROR, 0))
        .Times(1);

    mFileAccessService.open(testString);
}

TEST_F(FileAccessServiceTest, Close)
{
    const std::vector<TbonParameter> CLOSE_PARAM_OBJECT = {
        {TbonParamType::UINT16, tbon_fromUint16(TEST_HANDLE)},
    };

    const std::vector<TbonParameter> CLOSE_REQUEST = {
        {TbonParamType::UINT16, tbon_fromUint16(CLOSE_METHOD_ID)},
        {TbonParamType::OBJECT, toByteArray(CLOSE_PARAM_OBJECT)},
    };

    EXPECT_CALL(mSetControlCommandSender, prepare(FILE_ACCESS_DESCRIPTOR_INDEX, CLOSE_REQUEST))
        .Times(1)
        .WillOnce(Return(TEST_SEQ_ID));
    EXPECT_CALL(mSetControlCommandSender, send(TEST_SEQ_ID, DEFAULT_AVDECC_TIMEOUT, true))
        .Times(1)
        .WillOnce(Return(true));

    mFileAccessService.close(TEST_HANDLE);
}

TEST_F(FileAccessServiceTest, Read)
{
    constexpr uint32_t testOffset = 0x0001;
    constexpr uint16_t testCount = 0x0002;

    const std::vector<TbonParameter> READ_PARAM_OBJECT = {
        {TbonParamType::UINT16, tbon_fromUint16(TEST_HANDLE)},
        {TbonParamType::UINT32, tbon_fromUint32(testOffset)},
        {TbonParamType::UINT16, tbon_fromUint16(testCount)},
    };

    const std::vector<TbonParameter> READ_REQUEST = {
        {TbonParamType::UINT16, tbon_fromUint16(READ_METHOD_ID)},
        {TbonParamType::OBJECT, toByteArray(READ_PARAM_OBJECT)},
    };

    EXPECT_CALL(mSetControlCommandSender, prepare(FILE_ACCESS_DESCRIPTOR_INDEX, READ_REQUEST))
        .Times(1)
        .WillOnce(Return(TEST_SEQ_ID));
    EXPECT_CALL(mSetControlCommandSender, send(TEST_SEQ_ID, DEFAULT_AVDECC_TIMEOUT, false))
        .Times(1)
        .WillOnce(Return(true));

    mFileAccessService.read(TEST_HANDLE, testOffset, testCount);
}

TEST_F(FileAccessServiceTest, Write)
{
    const uint16_t testOffset = 0x0002;
    const std::vector<uint8_t> testData;
    const bool logResponse = true;

    const std::vector<TbonParameter> WRITE_PARAM_OBJECT = {
        {TbonParamType::UINT16, tbon_fromUint16(TEST_HANDLE)},
        {TbonParamType::UINT32, tbon_fromUint32(testOffset)},
        {TbonParamType::UINT8_ARR, testData},
    };

    const std::vector<TbonParameter> WRITE_REQUEST = {
        {TbonParamType::UINT16, tbon_fromUint16(WRITE_METHOD_ID)},
        {TbonParamType::OBJECT, toByteArray(WRITE_PARAM_OBJECT)},
    };

    EXPECT_CALL(mSetControlCommandSender, prepare(FILE_ACCESS_DESCRIPTOR_INDEX, WRITE_REQUEST))
        .Times(1)
        .WillOnce(Return(TEST_SEQ_ID));
    EXPECT_CALL(mSetControlCommandSender, send(TEST_SEQ_ID, DEFAULT_AVDECC_TIMEOUT, logResponse))
        .Times(1)
        .WillOnce(Return(true));

    mFileAccessService.write(TEST_HANDLE, testOffset, testData, logResponse);
}

TEST_F(FileAccessServiceTest, Erase)
{
    constexpr std::chrono::milliseconds EXPECTED_ERASE_RESPONSE_TIMEOUT{10000};

    const std::vector<TbonParameter> ERASE_PARAM_OBJECT = {
        {TbonParamType::UINT16, tbon_fromUint16(TEST_HANDLE)},
    };

    const std::vector<TbonParameter> ERASE_REQUEST = {
        {TbonParamType::UINT16, tbon_fromUint16(ERASE_METHOD_ID)},
        {TbonParamType::OBJECT, toByteArray(ERASE_PARAM_OBJECT)},
    };

    EXPECT_CALL(mSetControlCommandSender, prepare(FILE_ACCESS_DESCRIPTOR_INDEX, ERASE_REQUEST))
        .Times(1)
        .WillOnce(Return(TEST_SEQ_ID));
    EXPECT_CALL(mSetControlCommandSender, send(TEST_SEQ_ID, EXPECTED_ERASE_RESPONSE_TIMEOUT, true))
        .Times(1)
        .WillOnce(Return(true));

    mFileAccessService.erase(TEST_HANDLE);
}

TEST_F(FileAccessServiceTest, Verify)
{
    const std::vector<TbonParameter> VERIFY_PARAM_OBJECT = {
        {TbonParamType::UINT16, tbon_fromUint16(TEST_HANDLE)},
    };

    const std::vector<TbonParameter> VERIFY_REQUEST = {
        {TbonParamType::UINT16, tbon_fromUint16(VERIFY_METHOD_ID)},
        {TbonParamType::OBJECT, toByteArray(VERIFY_PARAM_OBJECT)},
    };

    EXPECT_CALL(mSetControlCommandSender, prepare(FILE_ACCESS_DESCRIPTOR_INDEX, VERIFY_REQUEST))
        .Times(1)
        .WillOnce(Return(TEST_SEQ_ID));
    EXPECT_CALL(mSetControlCommandSender, send(TEST_SEQ_ID, DEFAULT_AVDECC_TIMEOUT, true))
        .Times(1)
        .WillOnce(Return(true));

    mFileAccessService.verify(TEST_HANDLE);
}

TEST_F(FileAccessServiceTest, Sign)
{
    const file_signature testFileSignature{};
    const auto expectedData =
        std::vector<uint8_t>(std::cbegin(testFileSignature), std::cend(testFileSignature));

    const std::vector<TbonParameter> SIGN_PARAM_OBJECT = {
        {TbonParamType::UINT16, tbon_fromUint16(TEST_HANDLE)},
        {TbonParamType::UINT8_ARR, expectedData},
    };

    const std::vector<TbonParameter> SIGN_REQUEST = {
        {TbonParamType::UINT16, tbon_fromUint16(SIGN_METHOD_ID)},
        {TbonParamType::OBJECT, toByteArray(SIGN_PARAM_OBJECT)},
    };

    EXPECT_CALL(mSetControlCommandSender, prepare(FILE_ACCESS_DESCRIPTOR_INDEX, SIGN_REQUEST))
        .Times(1)
        .WillOnce(Return(TEST_SEQ_ID));
    EXPECT_CALL(mSetControlCommandSender, send(TEST_SEQ_ID, DEFAULT_AVDECC_TIMEOUT, true))
        .Times(1)
        .WillOnce(Return(true));

    mFileAccessService.sign(TEST_HANDLE, testFileSignature);
}

TEST_F(FileAccessServiceTest, onResponse_OpenResponse_TbonResponse_noSeqId)
{
    const std::vector<TbonParameter> testResponseObject = {
        {TbonParamType::UINT16, tbon_fromUint16(TEST_HANDLE)}};
    const std::vector<TbonParameter> testParamsVector = {
        {TbonParamType::UINT8, tbon_fromUint8(OPEN_METHOD_ID)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
        {TbonParamType::OBJECT, toByteArray(testResponseObject)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_HANDLE)},
    };

    EXPECT_CALL(mEndpointFileServiceResponseListener, onOpen(_, _, _)).Times(0);

    mFileAccessService.onResponse(testParamsVector);
}

TEST_F(FileAccessServiceTest, onResponse_OpenResponse_TbonResponse_Result)
{
    const std::string testPath = "/bin/firmware.bin";

    const std::vector<TbonParameter> testResponseObject = {
        {TbonParamType::UINT16, tbon_fromUint16(TEST_HANDLE)}};
    const std::vector<TbonParameter> testParamsVector = {
        {TbonParamType::UINT8, tbon_fromUint8(OPEN_METHOD_ID)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
        {TbonParamType::OBJECT, toByteArray(testResponseObject)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQ_ID)},
    };

    EXPECT_CALL(mEndpointFileServiceResponseListener,
                onOpen(testPath, EFileOperationStatus::OK, TEST_HANDLE))
        .Times(1);

    // Make open request in order to put sequence ID to FileAccessService map
    mFileAccessService.open(testPath);

    mFileAccessService.onResponse(testParamsVector);
}

TEST_F(FileAccessServiceTest, onResponse_OpenResponse_TbonResponse_Error)
{
    auto helper_call = [this](uint16_t errorCode, EFileOperationStatus fileOperationStatus,
                              uint16_t expectedHandle) {
        const std::string testPath = "/bin/firmware.bin";

        const std::vector<TbonParameter> testResponseObject = {
            {TbonParamType::UINT16, tbon_fromUint16(errorCode)},
            {TbonParamType::UINT16, tbon_fromUint16(TEST_HANDLE)},
        };
        const std::vector<TbonParameter> testParamsVector = {
            {TbonParamType::UINT8, tbon_fromUint8(OPEN_METHOD_ID)},
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
            {TbonParamType::OBJECT, toByteArray(testResponseObject)},
            {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQ_ID)},
        };

        EXPECT_CALL(mEndpointFileServiceResponseListener,
                    onOpen(testPath, fileOperationStatus, expectedHandle))
            .Times(1);

        // Make open request in order to put sequence ID to FileAccessService map
        mFileAccessService.open(testPath);

        mFileAccessService.onResponse(testParamsVector);
    };

    helper_call(0x0000, EFileOperationStatus::NOT_FOUND, INVALID_HANDLE);
    helper_call(0x0001, EFileOperationStatus::ALREADY_OPEN, TEST_HANDLE);
    helper_call(0x0002, EFileOperationStatus::MODE_NOT_SUPPORTED, INVALID_HANDLE);
    helper_call(0x000A, EFileOperationStatus::UNKNOWN_ERROR, INVALID_HANDLE);
}

TEST_F(FileAccessServiceTest, onResponse_CloseResponse_TbonResponse_noSeqId)
{
    const std::vector<TbonParameter> testResponseObject = {};
    const std::vector<TbonParameter> testParamsVector = {
        {TbonParamType::UINT8, tbon_fromUint8(CLOSE_METHOD_ID)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
        {TbonParamType::OBJECT, toByteArray(testResponseObject)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_HANDLE)},
    };

    EXPECT_CALL(mEndpointFileServiceResponseListener, onClose(_, _)).Times(0);

    mFileAccessService.onResponse(testParamsVector);
}

TEST_F(FileAccessServiceTest, onResponse_CloseResponse_TbonResponse_Result)
{
    const std::vector<TbonParameter> testResponseObject = {};
    const std::vector<TbonParameter> testParamsVector = {
        {TbonParamType::UINT8, tbon_fromUint8(CLOSE_METHOD_ID)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
        {TbonParamType::OBJECT, toByteArray(testResponseObject)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQ_ID)},
    };

    EXPECT_CALL(mEndpointFileServiceResponseListener,
                onClose(TEST_HANDLE, EFileOperationStatus::OK))
        .Times(1);

    // Make close request in order to put sequence ID to FileAccessService map
    mFileAccessService.close(TEST_HANDLE);

    mFileAccessService.onResponse(testParamsVector);
}

TEST_F(FileAccessServiceTest, onResponse_CloseResponse_TbonResponse_Error)
{
    auto helper_call = [this](uint16_t errorCode, EFileOperationStatus expectedOperationStatus) {
        const std::vector<TbonParameter> testResponseObject = {
            {TbonParamType::UINT16, tbon_fromUint16(errorCode)},
        };
        const std::vector<TbonParameter> testParamsVector = {
            {TbonParamType::UINT8, tbon_fromUint8(CLOSE_METHOD_ID)},
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
            {TbonParamType::OBJECT, toByteArray(testResponseObject)},
            {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQ_ID)},
        };

        EXPECT_CALL(mEndpointFileServiceResponseListener,
                    onClose(TEST_HANDLE, expectedOperationStatus))
            .Times(1);

        // Make close request in order to put sequence ID to FileAccessService map
        mFileAccessService.close(TEST_HANDLE);

        mFileAccessService.onResponse(testParamsVector);
    };

    helper_call(0x0000, EFileOperationStatus::NOT_FOUND);
    helper_call(0x000A, EFileOperationStatus::UNKNOWN_ERROR);
}

TEST_F(FileAccessServiceTest, onResponse_ReadResponse_TbonResponse_noSeqId)
{
    const std::vector<TbonParameter> testResponseObject = {};
    const std::vector<TbonParameter> testParamsVector = {
        {TbonParamType::UINT8, tbon_fromUint8(READ_METHOD_ID)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
        {TbonParamType::OBJECT, toByteArray(testResponseObject)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_HANDLE)},
    };

    EXPECT_CALL(mEndpointFileServiceResponseListener, onRead(_, _, _)).Times(0);

    mFileAccessService.onResponse(testParamsVector);
}

TEST_F(FileAccessServiceTest, onResponse_ReadResponse_TbonResponse_Result)
{
    const auto testData = std::vector<uint8_t>{1, 2, 3};

    const std::vector<TbonParameter> testResponseObject = {
        {TbonParamType::UINT8_ARR, testData},
    };
    const std::vector<TbonParameter> testParamsVector = {
        {TbonParamType::UINT8, tbon_fromUint8(READ_METHOD_ID)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
        {TbonParamType::OBJECT, toByteArray(testResponseObject)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQ_ID)},
    };

    EXPECT_CALL(mEndpointFileServiceResponseListener,
                onRead(TEST_HANDLE, EFileOperationStatus::OK, testData))
        .Times(1);

    // Make read request in order to put sequence ID to FileAccessService map
    mFileAccessService.read(TEST_HANDLE, 0, 0);

    mFileAccessService.onResponse(testParamsVector);
}

TEST_F(FileAccessServiceTest, onResponse_ReadResponse_TbonResponse_Error)
{
    auto helper_call = [this](uint16_t errorCode, EFileOperationStatus expectedOperationStatus) {
        const std::vector<TbonParameter> testResponseObject = {
            {TbonParamType::UINT16, tbon_fromUint16(errorCode)},
        };
        const std::vector<TbonParameter> testParamsVector = {
            {TbonParamType::UINT8, tbon_fromUint8(READ_METHOD_ID)},
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
            {TbonParamType::OBJECT, toByteArray(testResponseObject)},
            {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQ_ID)},
        };

        EXPECT_CALL(mEndpointFileServiceResponseListener,
                    onRead(TEST_HANDLE, expectedOperationStatus, std::vector<uint8_t>{}))
            .Times(1);

        // Make read request in order to put sequence ID to FileAccessService map
        mFileAccessService.read(TEST_HANDLE, 0, 0);

        mFileAccessService.onResponse(testParamsVector);
    };

    helper_call(0x0000, EFileOperationStatus::INVALID_HANDLE);
    helper_call(0x0001, EFileOperationStatus::READ_NOT_PERMITTED);
    helper_call(0x0002, EFileOperationStatus::OFFSET_OUT_OF_RANGE);
    helper_call(0x000A, EFileOperationStatus::UNKNOWN_ERROR);
}

TEST_F(FileAccessServiceTest, onResponse_WriteResponse_TbonResponse_noSeqId)
{
    const std::vector<TbonParameter> testResponseObject = {};
    const std::vector<TbonParameter> testParamsVector = {
        {TbonParamType::UINT8, tbon_fromUint8(WRITE_METHOD_ID)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
        {TbonParamType::OBJECT, toByteArray(testResponseObject)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQ_ID)},
    };

    EXPECT_CALL(mEndpointFileServiceResponseListener, onWrite(_, _)).Times(0);

    mFileAccessService.onResponse(testParamsVector);
}

TEST_F(FileAccessServiceTest, onResponse_WriteResponse_TbonResponse_Result)
{
    const std::vector<TbonParameter> testResponseObject = {};
    const std::vector<TbonParameter> testParamsVector = {
        {TbonParamType::UINT8, tbon_fromUint8(WRITE_METHOD_ID)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
        {TbonParamType::OBJECT, toByteArray(testResponseObject)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQ_ID)},
    };

    EXPECT_CALL(mEndpointFileServiceResponseListener,
                onWrite(TEST_HANDLE, EFileOperationStatus::OK))
        .Times(1);

    // Make write request in order to put sequence ID to FileAccessService map
    mFileAccessService.write(TEST_HANDLE, 0, {});

    mFileAccessService.onResponse(testParamsVector);
}

TEST_F(FileAccessServiceTest, onResponse_WriteResponse_TbonResponse_Error)
{
    auto helper_call = [this](uint16_t errorCode, EFileOperationStatus expectedOperationStatus) {
        const std::vector<TbonParameter> testResponseObject = {
            {TbonParamType::UINT16, tbon_fromUint16(errorCode)},
        };
        const std::vector<TbonParameter> testParamsVector = {
            {TbonParamType::UINT8, tbon_fromUint8(WRITE_METHOD_ID)},
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
            {TbonParamType::OBJECT, toByteArray(testResponseObject)},
            {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQ_ID)},
        };

        EXPECT_CALL(mEndpointFileServiceResponseListener,
                    onWrite(TEST_HANDLE, expectedOperationStatus))
            .Times(1);

        // Make write request in order to put sequence ID to FileAccessService map
        mFileAccessService.write(TEST_HANDLE, 0, {});

        mFileAccessService.onResponse(testParamsVector);
    };

    helper_call(0x0000, EFileOperationStatus::INVALID_HANDLE);
    helper_call(0x0001, EFileOperationStatus::WRITE_NOT_PERMITTED);
    helper_call(0x0002, EFileOperationStatus::OFFSET_OUT_OF_RANGE);
    helper_call(0x0003, EFileOperationStatus::OUT_OF_MEMORY);
    helper_call(0x000A, EFileOperationStatus::UNKNOWN_ERROR);
}

TEST_F(FileAccessServiceTest, onResponse_EraseResponse_TbonResponse_noSeqId)
{
    const std::vector<TbonParameter> testResponseObject = {};
    const std::vector<TbonParameter> testParamsVector = {
        {TbonParamType::UINT8, tbon_fromUint8(ERASE_METHOD_ID)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
        {TbonParamType::OBJECT, toByteArray(testResponseObject)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQ_ID)},
    };

    EXPECT_CALL(mEndpointFileServiceResponseListener, onErase(_, _)).Times(0);

    mFileAccessService.onResponse(testParamsVector);
}

TEST_F(FileAccessServiceTest, onResponse_EraseResponse_TbonResponse_Result)
{
    const std::vector<TbonParameter> testResponseObject = {};
    const std::vector<TbonParameter> testParamsVector = {
        {TbonParamType::UINT8, tbon_fromUint8(ERASE_METHOD_ID)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
        {TbonParamType::OBJECT, toByteArray(testResponseObject)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQ_ID)},
    };

    EXPECT_CALL(mEndpointFileServiceResponseListener,
                onErase(TEST_HANDLE, EFileOperationStatus::OK))
        .Times(1);

    // Make erase request in order to put sequence ID to FileAccessService map
    mFileAccessService.erase(TEST_HANDLE);

    mFileAccessService.onResponse(testParamsVector);
}

TEST_F(FileAccessServiceTest, onResponse_EraseResponse_TbonResponse_Error)
{
    auto helper_call = [this](uint16_t errorCode, EFileOperationStatus expectedOperationStatus) {
        const std::vector<TbonParameter> testResponseObject = {
            {TbonParamType::UINT16, tbon_fromUint16(errorCode)},
        };
        const std::vector<TbonParameter> testParamsVector = {
            {TbonParamType::UINT8, tbon_fromUint8(ERASE_METHOD_ID)},
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
            {TbonParamType::OBJECT, toByteArray(testResponseObject)},
            {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQ_ID)},
        };

        EXPECT_CALL(mEndpointFileServiceResponseListener,
                    onErase(TEST_HANDLE, expectedOperationStatus))
            .Times(1);

        // Make erase request in order to put sequence ID to FileAccessService map
        mFileAccessService.erase(TEST_HANDLE);

        mFileAccessService.onResponse(testParamsVector);
    };

    helper_call(0x0000, EFileOperationStatus::INVALID_HANDLE);
    helper_call(0x0001, EFileOperationStatus::ERASE_NOT_PERMITTED);
    helper_call(0x0002, EFileOperationStatus::ERASE_NOT_PERMITTED);
    helper_call(0x000A, EFileOperationStatus::UNKNOWN_ERROR);
}

TEST_F(FileAccessServiceTest, onResponse_VerifyResponse_TbonResponse_noSeqId)
{
    const std::vector<TbonParameter> testResponseObject = {
        {TbonParamType::UINT8_ARR, std::vector<uint8_t>(64, 0)},
    };
    const std::vector<TbonParameter> testParamsVector = {
        {TbonParamType::UINT8, tbon_fromUint8(VERIFY_METHOD_ID)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
        {TbonParamType::OBJECT, toByteArray(testResponseObject)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQ_ID)},
    };

    EXPECT_CALL(mEndpointFileServiceResponseListener, onVerify(_, _, _)).Times(0);

    mFileAccessService.onResponse(testParamsVector);
}

TEST_F(FileAccessServiceTest, onResponse_VerifyResponse_TbonResponse_Result)
{
    const std::vector<TbonParameter> testResponseObject = {
        {TbonParamType::UINT8_ARR, std::vector<uint8_t>(64, 0)},
    };
    const std::vector<TbonParameter> testParamsVector = {
        {TbonParamType::UINT8, tbon_fromUint8(VERIFY_METHOD_ID)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
        {TbonParamType::OBJECT, toByteArray(testResponseObject)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQ_ID)},
    };

    file_signature testSignature;
    std::move(std::cbegin(testResponseObject[0].data), std::cend(testResponseObject[0].data),
              std::begin(testSignature));

    EXPECT_CALL(mEndpointFileServiceResponseListener,
                onVerify(TEST_HANDLE, EFileOperationStatus::OK, testSignature))
        .Times(1);

    // Make verify request in order to put sequence ID to FileAccessService map
    mFileAccessService.verify(TEST_HANDLE);

    mFileAccessService.onResponse(testParamsVector);
}

TEST_F(FileAccessServiceTest, onResponse_VerifyResponse_TbonResponse_Error)
{
    auto helper_call = [this](uint16_t errorCode, EFileOperationStatus expectedOperationStatus) {
        const std::vector<TbonParameter> testResponseObject = {
            {TbonParamType::UINT16, tbon_fromUint16(errorCode)},
        };
        const std::vector<TbonParameter> testParamsVector = {
            {TbonParamType::UINT8, tbon_fromUint8(VERIFY_METHOD_ID)},
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
            {TbonParamType::OBJECT, toByteArray(testResponseObject)},
            {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQ_ID)},
        };

        EXPECT_CALL(mEndpointFileServiceResponseListener,
                    onVerify(TEST_HANDLE, expectedOperationStatus, file_signature{}))
            .Times(1);

        // Make verify request in order to put sequence ID to FileAccessService map
        mFileAccessService.verify(TEST_HANDLE);

        mFileAccessService.onResponse(testParamsVector);
    };

    helper_call(0x0000, EFileOperationStatus::INVALID_HANDLE);
    helper_call(0x0001, EFileOperationStatus::VERIFY_NOT_PERMITTED);
    helper_call(0x0002, EFileOperationStatus::FATAL_ERROR);
    helper_call(0x000A, EFileOperationStatus::UNKNOWN_ERROR);
}

TEST_F(FileAccessServiceTest, onResponse_SignResponse_TbonResponse_noSeqId)
{
    const std::vector<TbonParameter> testResponseObject = {
        {TbonParamType::UINT8_ARR, {0x01, 0x02, 0x03}},
    };
    const std::vector<TbonParameter> testParamsVector = {
        {TbonParamType::UINT8, tbon_fromUint8(SIGN_METHOD_ID)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
        {TbonParamType::OBJECT, toByteArray(testResponseObject)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQ_ID)},
    };

    EXPECT_CALL(mEndpointFileServiceResponseListener, onSign(_, _)).Times(0);

    mFileAccessService.onResponse(testParamsVector);
}

TEST_F(FileAccessServiceTest, onResponse_SignResponse_TbonResponse_Result)
{
    const std::vector<TbonParameter> testResponseObject = {
        {TbonParamType::UINT8_ARR, {0x01, 0x02, 0x03}},
    };
    const std::vector<TbonParameter> testParamsVector = {
        {TbonParamType::UINT8, tbon_fromUint8(SIGN_METHOD_ID)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
        {TbonParamType::OBJECT, toByteArray(testResponseObject)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQ_ID)},
    };

    EXPECT_CALL(mEndpointFileServiceResponseListener, onSign(TEST_HANDLE, EFileOperationStatus::OK))
        .Times(1);

    // Make sign request in order to put sequence ID to FileAccessService map
    mFileAccessService.sign(TEST_HANDLE, {});

    mFileAccessService.onResponse(testParamsVector);
}

TEST_F(FileAccessServiceTest, onResponse_SignResponse_TbonResponse_Result_emptySignature)
{
    const std::vector<TbonParameter> testResponseObject = {
        {TbonParamType::UINT8_ARR, {}},
    };
    const std::vector<TbonParameter> testParamsVector = {
        {TbonParamType::UINT8, tbon_fromUint8(SIGN_METHOD_ID)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
        {TbonParamType::OBJECT, toByteArray(testResponseObject)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQ_ID)},
    };

    EXPECT_CALL(mEndpointFileServiceResponseListener,
                onSign(TEST_HANDLE, EFileOperationStatus::INVALID_FILE))
        .Times(1);
    mFileAccessService.sign(TEST_HANDLE, {});

    mFileAccessService.onResponse(testParamsVector);
}

TEST_F(FileAccessServiceTest, onResponse_SignResponse_TbonResponse_Error)
{
    auto helper_call = [this](uint16_t errorCode, EFileOperationStatus expectedOperationStatus) {
        const std::vector<TbonParameter> testResponseObject = {
            {TbonParamType::UINT16, tbon_fromUint16(errorCode)},
        };
        const std::vector<TbonParameter> testParamsVector = {
            {TbonParamType::UINT8, tbon_fromUint8(SIGN_METHOD_ID)},
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
            {TbonParamType::OBJECT, toByteArray(testResponseObject)},
            {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQ_ID)},
        };

        EXPECT_CALL(mEndpointFileServiceResponseListener,
                    onSign(TEST_HANDLE, expectedOperationStatus))
            .Times(1);

        // Make sign request in order to put sequence ID to FileAccessService map
        mFileAccessService.sign(TEST_HANDLE, {});

        mFileAccessService.onResponse(testParamsVector);
    };

    helper_call(0x0000, EFileOperationStatus::INVALID_HANDLE);
    helper_call(0x0001, EFileOperationStatus::SIGN_NOT_PERMITTED);
    helper_call(0x0002, EFileOperationStatus::FATAL_ERROR);
    helper_call(0x000A, EFileOperationStatus::UNKNOWN_ERROR);
}

TEST_F(FileAccessServiceTest, onResponse_Undefined_MethodID)
{
    const std::vector<TbonParameter> testResponseObject = {};
    const std::vector<TbonParameter> testParamsVector = {
        {TbonParamType::UINT8, tbon_fromUint8(0xFF)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
        {TbonParamType::OBJECT, toByteArray(testResponseObject)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQ_ID)},
    };

    EXPECT_CALL(mEndpointFileServiceResponseListener, onOpen(_, _, _)).Times(0);
    EXPECT_CALL(mEndpointFileServiceResponseListener, onClose(_, _)).Times(0);
    EXPECT_CALL(mEndpointFileServiceResponseListener, onWrite(_, _)).Times(0);
    EXPECT_CALL(mEndpointFileServiceResponseListener, onErase(_, _)).Times(0);
    EXPECT_CALL(mEndpointFileServiceResponseListener, onVerify(_, _, _)).Times(0);
    EXPECT_CALL(mEndpointFileServiceResponseListener, onSign(_, _)).Times(0);

    mFileAccessService.onResponse(testParamsVector);
}

TEST_F(FileAccessServiceTest, onTimeout_noSeqId)
{
    EXPECT_CALL(mEndpointFileServiceResponseListener, onTimeout(_)).Times(0);

    mFileAccessService.onTimeout(0);
}

TEST_F(FileAccessServiceTest, onTimeout)
{
    EXPECT_CALL(mEndpointFileServiceResponseListener, onTimeout(TEST_HANDLE)).Times(1);

    // Make some call in order to put sequence ID to the map
    mFileAccessService.verify(TEST_HANDLE);

    mFileAccessService.onTimeout(TEST_SEQ_ID);
}

TEST_F(FileAccessServiceTest, onOpen_onCommonError_no_SeqIdToPath)
{
    EXPECT_CALL(mEndpointFileServiceResponseListener, onOpen(_, _, _)).Times(0);

    mFileAccessService.onCommonError(TEST_SEQ_ID, EErrorCode::PARSE_ERROR);
}

TEST_F(FileAccessServiceTest, onOpen_onCommonError)
{
    const std::string PATH{"path"};
    mFileAccessService.open(PATH);

    EXPECT_CALL(mEndpointFileServiceResponseListener,
                onOpen(PATH, EFileOperationStatus::COMMON_ERROR, INVALID_HANDLE))
        .Times(1);

    mFileAccessService.onCommonError(TEST_SEQ_ID, EErrorCode::PARSE_ERROR);
}

TEST_F(FileAccessServiceTest, onClose_onCommonError)
{
    mFileAccessService.close(TEST_HANDLE);

    EXPECT_CALL(mEndpointFileServiceResponseListener,
                onClose(TEST_HANDLE, EFileOperationStatus::COMMON_ERROR))
        .Times(1);

    mFileAccessService.onCommonError(TEST_SEQ_ID, EErrorCode::PARSE_ERROR);
}

TEST_F(FileAccessServiceTest, onRead_onCommonError)
{
    mFileAccessService.read(TEST_HANDLE, 1, 1);

    EXPECT_CALL(mEndpointFileServiceResponseListener,
                onRead(TEST_HANDLE, EFileOperationStatus::COMMON_ERROR, std::vector<uint8_t>()));

    mFileAccessService.onCommonError(TEST_SEQ_ID, EErrorCode::PARSE_ERROR);
}

TEST_F(FileAccessServiceTest, onWrite_onCommonError)
{
    mFileAccessService.write(TEST_HANDLE, 0, std::vector<uint8_t>(1, 1));

    EXPECT_CALL(mEndpointFileServiceResponseListener,
                onWrite(TEST_HANDLE, EFileOperationStatus::COMMON_ERROR));

    mFileAccessService.onCommonError(TEST_SEQ_ID, EErrorCode::PARSE_ERROR);
}

TEST_F(FileAccessServiceTest, onErase_onCommonError)
{
    mFileAccessService.erase(TEST_HANDLE);

    EXPECT_CALL(mEndpointFileServiceResponseListener,
                onErase(TEST_HANDLE, EFileOperationStatus::COMMON_ERROR));

    mFileAccessService.onCommonError(TEST_SEQ_ID, EErrorCode::PARSE_ERROR);
}

TEST_F(FileAccessServiceTest, onVerify_onCommonError)
{
    mFileAccessService.verify(TEST_HANDLE);

    EXPECT_CALL(
        mEndpointFileServiceResponseListener,
        onVerify(TEST_HANDLE, EFileOperationStatus::COMMON_ERROR, std::array<uint8_t, 64>()));

    mFileAccessService.onCommonError(TEST_SEQ_ID, EErrorCode::PARSE_ERROR);
}

TEST_F(FileAccessServiceTest, onSign_onCommonError)
{
    mFileAccessService.sign(TEST_HANDLE, std::array<uint8_t, 64>());

    EXPECT_CALL(mEndpointFileServiceResponseListener,
                onSign(TEST_HANDLE, EFileOperationStatus::COMMON_ERROR));

    mFileAccessService.onCommonError(TEST_SEQ_ID, EErrorCode::PARSE_ERROR);
}

TEST_F(FileAccessServiceTest, onTimeout_onOpenTimeout)
{
    const std::string PATH{"PATH"};
    mFileAccessService.open(PATH);

    EXPECT_CALL(mEndpointFileServiceResponseListener, onOpenTimeout(PATH)).Times(1);

    mFileAccessService.onTimeout(TEST_SEQ_ID);
}

TEST_F(FileAccessServiceTest, onOpenResponse_defaultCase)
{
    const std::string testPath = "/bin/firmware.bin";

    const std::vector<TbonParameter> testResponseObject = {
        {TbonParamType::UINT16, tbon_fromUint16(TEST_HANDLE)}};
    const std::vector<TbonParameter> testParamsVector = {
        {TbonParamType::UINT8, tbon_fromUint8(OPEN_METHOD_ID)},
        {TbonParamType::ENUM8, tbon_fromEnum8(254)},
        {TbonParamType::OBJECT, toByteArray(testResponseObject)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQ_ID)},
    };

    // Make open request in order to put sequence ID to FileAccessService map
    mFileAccessService.open(testPath);

    mFileAccessService.onResponse(testParamsVector);
}

TEST_F(FileAccessServiceTest, onCloseResponse_defaultCase)
{
    const std::vector<TbonParameter> testResponseObject = {
        {TbonParamType::UINT16, tbon_fromUint16(TEST_HANDLE)}};
    const std::vector<TbonParameter> testParamsVector = {
        {TbonParamType::UINT8, tbon_fromUint8(CLOSE_METHOD_ID)},
        {TbonParamType::ENUM8, tbon_fromEnum8(254)},
        {TbonParamType::OBJECT, toByteArray(testResponseObject)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQ_ID)},
    };

    mFileAccessService.close(TEST_HANDLE);

    mFileAccessService.onResponse(testParamsVector);
}

TEST_F(FileAccessServiceTest, onReadResponse_defaultCase)
{
    const std::vector<TbonParameter> testResponseObject = {
        {TbonParamType::UINT16, tbon_fromUint16(TEST_HANDLE)}};
    const std::vector<TbonParameter> testParamsVector = {
        {TbonParamType::UINT8, tbon_fromUint8(READ_METHOD_ID)},
        {TbonParamType::ENUM8, tbon_fromEnum8(254)},
        {TbonParamType::OBJECT, toByteArray(testResponseObject)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQ_ID)},
    };

    constexpr uint32_t testOffset = 0x0001;
    constexpr uint16_t testCount = 0x0002;

    mFileAccessService.read(TEST_HANDLE, testOffset, testCount);

    mFileAccessService.onResponse(testParamsVector);
}

TEST_F(FileAccessServiceTest, onWriteResponse_defaultCase)
{
    const std::vector<TbonParameter> testResponseObject = {
        {TbonParamType::UINT16, tbon_fromUint16(TEST_HANDLE)}};
    const std::vector<TbonParameter> testParamsVector = {
        {TbonParamType::UINT8, tbon_fromUint8(WRITE_METHOD_ID)},
        {TbonParamType::ENUM8, tbon_fromEnum8(254)},
        {TbonParamType::OBJECT, toByteArray(testResponseObject)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQ_ID)},
    };

    const uint16_t testOffset = 0x0002;
    const std::vector<uint8_t> testData;
    mFileAccessService.write(TEST_HANDLE, testOffset, testData);

    mFileAccessService.onResponse(testParamsVector);
}

TEST_F(FileAccessServiceTest, onEraseResponse_defaultCase)
{
    const std::vector<TbonParameter> testResponseObject = {
        {TbonParamType::UINT16, tbon_fromUint16(TEST_HANDLE)}};
    const std::vector<TbonParameter> testParamsVector = {
        {TbonParamType::UINT8, tbon_fromUint8(ERASE_METHOD_ID)},
        {TbonParamType::ENUM8, tbon_fromEnum8(254)},
        {TbonParamType::OBJECT, toByteArray(testResponseObject)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQ_ID)},
    };

    mFileAccessService.erase(TEST_HANDLE);

    mFileAccessService.onResponse(testParamsVector);
}

TEST_F(FileAccessServiceTest, onVerifyResponse_defaultCase)
{
    const std::vector<TbonParameter> testResponseObject = {
        {TbonParamType::UINT16, tbon_fromUint16(TEST_HANDLE)}};
    const std::vector<TbonParameter> testParamsVector = {
        {TbonParamType::UINT8, tbon_fromUint8(VERIFY_METHOD_ID)},
        {TbonParamType::ENUM8, tbon_fromEnum8(254)},
        {TbonParamType::OBJECT, toByteArray(testResponseObject)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQ_ID)},
    };

    mFileAccessService.verify(TEST_HANDLE);

    mFileAccessService.onResponse(testParamsVector);
}

TEST_F(FileAccessServiceTest, onSignResponse_defaultCase)
{
    const std::vector<TbonParameter> testResponseObject = {
        {TbonParamType::UINT16, tbon_fromUint16(TEST_HANDLE)}};
    const std::vector<TbonParameter> testParamsVector = {
        {TbonParamType::UINT8, tbon_fromUint8(SIGN_METHOD_ID)},
        {TbonParamType::ENUM8, tbon_fromEnum8(254)},
        {TbonParamType::OBJECT, toByteArray(testResponseObject)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQ_ID)},
    };
    const file_signature testFileSignature{};

    mFileAccessService.sign(TEST_HANDLE, testFileSignature);

    mFileAccessService.onResponse(testParamsVector);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
