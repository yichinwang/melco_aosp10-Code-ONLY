/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RebootResponseHandler.h"

#include "EErrorCode.h"
#include "Tbon.h"
#include "TbonParamType.h"
#include "TbonResponse.h"

#include "MockRebootErrorReceiver.h"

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
using ::testing::An;
using ::testing::StrictMock;
using ::testing::Test;

class RebootResponseHandlerTest : public Test {
protected:
    StrictMock<MockRebootErrorReceiver> mMockRebootErrorReceiver;
    RebootResponseHandler mRebootResponseHandler{mMockRebootErrorReceiver};
};

TEST_F(RebootResponseHandlerTest, On_Response_TbonResponse_Result)
{
    const std::vector<TbonParameter> resultObject;
    const std::vector<TbonParameter> parametersVector{
        {TbonParamType::UINT16, tbon_fromUint16(0x0000)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
        {TbonParamType::OBJECT, toByteArray(resultObject)},
    };
    mRebootResponseHandler.onResponse(parametersVector);
}

TEST_F(RebootResponseHandlerTest, On_Response_TbonResponse_Error_ErrorCode_0)
{
    constexpr uint8_t errorCode = 0;
    const std::vector<TbonParameter> errorObject{
        {TbonParamType::ENUM8, tbon_fromEnum8(errorCode)},
    };
    const std::vector<TbonParameter> parametersVector{
        {TbonParamType::UINT16, tbon_fromUint16(0x0000)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
        {TbonParamType::OBJECT, toByteArray(errorObject)},
    };

    EXPECT_CALL(mMockRebootErrorReceiver, onRebootError(ERebootError::NOT_AVAILABLE));

    mRebootResponseHandler.onResponse(parametersVector);
}

TEST_F(RebootResponseHandlerTest, On_Response_TbonResponse_Error_ErrorCode_Unknown)
{
    constexpr uint8_t errorCode = 1;
    const std::vector<TbonParameter> errorObject{
        {TbonParamType::ENUM8, tbon_fromEnum8(errorCode)},
    };
    const std::vector<TbonParameter> parametersVector{
        {TbonParamType::UINT16, tbon_fromUint16(0x0000)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
        {TbonParamType::OBJECT, toByteArray(errorObject)},
    };

    EXPECT_CALL(mMockRebootErrorReceiver, onRebootError(static_cast<ERebootError>(1)));

    mRebootResponseHandler.onResponse(parametersVector);
}

TEST_F(RebootResponseHandlerTest, On_Response_TbonResponse_Unknown)
{
    const std::vector<TbonParameter> unknownObject;
    const auto unknownResponse = static_cast<uint8_t>(TbonResponse::ERROR) + 1;
    const std::vector<TbonParameter> parametersVector{
        {TbonParamType::UINT16, tbon_fromUint16(0x0000)},
        {TbonParamType::ENUM8, tbon_fromEnum8(unknownResponse)},
        {TbonParamType::OBJECT, toByteArray(unknownObject)},
    };

    mRebootResponseHandler.onResponse(parametersVector);
}

TEST_F(RebootResponseHandlerTest, On_Timeout)
{
    uint16_t sequenceId = 0;

    EXPECT_CALL(mMockRebootErrorReceiver, onRebootError(An<ERebootError>())).Times(0);

    mRebootResponseHandler.onTimeout(sequenceId);
}

TEST_F(RebootResponseHandlerTest, onCommonError)
{
    EXPECT_CALL(mMockRebootErrorReceiver, onRebootError(ERebootError::COMMON_ERROR)).Times(1);

    mRebootResponseHandler.onCommonError(0, EErrorCode::PARSE_ERROR);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
