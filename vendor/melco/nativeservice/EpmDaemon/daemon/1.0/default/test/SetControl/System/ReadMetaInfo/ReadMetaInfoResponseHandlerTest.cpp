/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ReadMetaInfoResponseHandler.h"

#include "MockIReadMetaInfoResponseListener.h"
#include "Tbon.h"
#include "TbonParamType.h"
#include "TbonResponse.h"

#include <memory>

#include <com/mitsubishielectric/ahu/appservice/epm/daemon/1.0/types.h>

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
using ::testing::Test;

class ReadMetaInfoResponseHandlerTest : public Test {
public:
    ReadMetaInfoResponseHandlerTest()
        : mTestListener{std::shared_ptr<IReadMetaInfoResponseListenerMock>(
              new IReadMetaInfoResponseListenerMock)}
    {
    }

protected:
    ReadMetaInfoResponseHandler mReadMetaInfoResponseHandler;
    std::shared_ptr<IReadMetaInfoResponseListenerMock> mTestListener;
};

constexpr uint16_t TEST_SEQUENCE_ID = 1;

TEST_F(ReadMetaInfoResponseHandlerTest, register_new_listener)
{
    auto testListener1 =
        std::shared_ptr<IReadMetaInfoResponseListenerMock>(new IReadMetaInfoResponseListenerMock);
    auto testListener2 =
        std::shared_ptr<IReadMetaInfoResponseListenerMock>(new IReadMetaInfoResponseListenerMock);

    mReadMetaInfoResponseHandler.registerListener(1, testListener1);

    mReadMetaInfoResponseHandler.registerListener(2, testListener2);
}

TEST_F(ReadMetaInfoResponseHandlerTest, register_existing_listener)
{
    auto testListener1 =
        std::shared_ptr<IReadMetaInfoResponseListenerMock>(new IReadMetaInfoResponseListenerMock);

    mReadMetaInfoResponseHandler.registerListener(1, testListener1);

    mReadMetaInfoResponseHandler.registerListener(1, testListener1);
}

TEST_F(ReadMetaInfoResponseHandlerTest, On_Response_listener_exists_result_true)
{
    const FwVersion fwVersion{
        .activeExcecutable = "",
        .chipRevision = "",
        .root = "",
        .bootloader = "",
        .main = "",
        .configuration = "",
    };

    const std::vector<TbonParameter> objectVersion{
        {TbonParamType::STRING, tbon_fromString(fwVersion.activeExcecutable)},
        {TbonParamType::STRING, tbon_fromString(fwVersion.chipRevision)},
        {TbonParamType::STRING, tbon_fromString(fwVersion.root)},
        {TbonParamType::STRING, tbon_fromString(fwVersion.bootloader)},
        {TbonParamType::STRING, tbon_fromString(fwVersion.main)},
        {TbonParamType::STRING, tbon_fromString(fwVersion.configuration)},
    };

    const std::vector<TbonParameter> parametersVector{
        {TbonParamType::STRING, tbon_fromString("")},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
        {TbonParamType::OBJECT, toByteArray(objectVersion)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQUENCE_ID)},
    };
    mReadMetaInfoResponseHandler.registerListener(TEST_SEQUENCE_ID, mTestListener);

    EXPECT_CALL(*mTestListener, onReadMetaInfoResponse(TEST_SEQUENCE_ID, fwVersion)).Times(1);

    mReadMetaInfoResponseHandler.onResponse(parametersVector);
}

TEST_F(ReadMetaInfoResponseHandlerTest, On_Response_listener_doesnt_exist_result_true)
{
    const FwVersion fwVersion{
        .activeExcecutable = "",
        .chipRevision = "",
        .root = "",
        .bootloader = "",
        .main = "",
        .configuration = "",
    };

    const std::vector<TbonParameter> objectVersion{
        {TbonParamType::STRING, tbon_fromString(fwVersion.activeExcecutable)},
        {TbonParamType::STRING, tbon_fromString(fwVersion.chipRevision)},
        {TbonParamType::STRING, tbon_fromString(fwVersion.root)},
        {TbonParamType::STRING, tbon_fromString(fwVersion.bootloader)},
        {TbonParamType::STRING, tbon_fromString(fwVersion.main)},
        {TbonParamType::STRING, tbon_fromString(fwVersion.configuration)},
    };

    const std::vector<TbonParameter> parametersVector{
        {TbonParamType::STRING, tbon_fromString("")},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
        {TbonParamType::OBJECT, toByteArray(objectVersion)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQUENCE_ID)},
    };

    EXPECT_CALL(*mTestListener, onReadMetaInfoResponse(_, _)).Times(0);

    mReadMetaInfoResponseHandler.onResponse(parametersVector);
}

TEST_F(ReadMetaInfoResponseHandlerTest, On_Response_result_error)
{
    constexpr EErrorCode errorCode = EErrorCode::PARSE_ERROR;
    const std::vector<TbonParameter> data{
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(errorCode))},
    };
    const std::vector<TbonParameter> parametersVector{
        {TbonParamType::STRING, tbon_fromString("")},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
        {TbonParamType::OBJECT, toByteArray(data)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQUENCE_ID)},
    };

    mReadMetaInfoResponseHandler.registerListener(TEST_SEQUENCE_ID, mTestListener);

    EXPECT_CALL(*mTestListener, onReadMetaInfoError(errorCode, TEST_SEQUENCE_ID)).Times(1);

    mReadMetaInfoResponseHandler.onResponse(parametersVector);
}

TEST_F(ReadMetaInfoResponseHandlerTest, onTimeout_no_handler)
{
    EXPECT_CALL(*mTestListener, onReadMetaInfoTimeout(_)).Times(0);

    mReadMetaInfoResponseHandler.onTimeout(TEST_SEQUENCE_ID);
}

TEST_F(ReadMetaInfoResponseHandlerTest, onTimeout)
{
    mReadMetaInfoResponseHandler.registerListener(TEST_SEQUENCE_ID, mTestListener);

    EXPECT_CALL(*mTestListener, onReadMetaInfoTimeout(TEST_SEQUENCE_ID)).Times(1);

    mReadMetaInfoResponseHandler.onTimeout(TEST_SEQUENCE_ID);
}

TEST_F(ReadMetaInfoResponseHandlerTest, onCommonError_no_handler)
{
    EXPECT_CALL(*mTestListener, onReadMetaInfoError(_, _)).Times(0);

    mReadMetaInfoResponseHandler.onCommonError(TEST_SEQUENCE_ID, EErrorCode::PARSE_ERROR);
}

TEST_F(ReadMetaInfoResponseHandlerTest, onCommonError)
{
    mReadMetaInfoResponseHandler.registerListener(TEST_SEQUENCE_ID, mTestListener);

    EXPECT_CALL(*mTestListener, onReadMetaInfoError(EErrorCode::PARSE_ERROR, TEST_SEQUENCE_ID))
        .Times(1);

    mReadMetaInfoResponseHandler.onCommonError(TEST_SEQUENCE_ID, EErrorCode::PARSE_ERROR);
}

TEST_F(ReadMetaInfoResponseHandlerTest, onResponseWhenTbonResultInvalid)
{
    const uint8_t INVALID_TBON_RESULT = 123;

    const FwVersion fwVersion{
        .activeExcecutable = "",
        .chipRevision = "",
        .root = "",
        .bootloader = "",
        .main = "",
        .configuration = "",
    };

    const std::vector<TbonParameter> objectVersion{
        {TbonParamType::STRING, tbon_fromString(fwVersion.activeExcecutable)},
        {TbonParamType::STRING, tbon_fromString(fwVersion.chipRevision)},
        {TbonParamType::STRING, tbon_fromString(fwVersion.root)},
        {TbonParamType::STRING, tbon_fromString(fwVersion.bootloader)},
        {TbonParamType::STRING, tbon_fromString(fwVersion.main)},
        {TbonParamType::STRING, tbon_fromString(fwVersion.configuration)},
    };

    const std::vector<TbonParameter> parametersVector{
        {TbonParamType::STRING, tbon_fromString("")},
        {TbonParamType::ENUM8, tbon_fromEnum8(INVALID_TBON_RESULT)},
        {TbonParamType::OBJECT, toByteArray(objectVersion)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQUENCE_ID)},
    };
    mReadMetaInfoResponseHandler.registerListener(TEST_SEQUENCE_ID, mTestListener);

    EXPECT_CALL(*mTestListener, onReadMetaInfoResponse(TEST_SEQUENCE_ID, fwVersion)).Times(0);
    EXPECT_CALL(*mTestListener, onReadMetaInfoError(_, TEST_SEQUENCE_ID)).Times(0);

    mReadMetaInfoResponseHandler.onResponse(parametersVector);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
