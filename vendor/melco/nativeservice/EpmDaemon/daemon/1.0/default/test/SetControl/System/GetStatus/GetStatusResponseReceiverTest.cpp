/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetStatusResponseReceiver.h"

#include "EDeviceResetReason.h"
#include "ELogFileState.h"
#include "GetStatusResponse.h"
#include "MockIGetStatusResponseListener.h"
#include "MockLoggingConfig.h"
#include "MockTbonResponseValidator.h"
#include "Tbon.h"
#include "TbonResponse.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <memory>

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

class GetStatusResponseReceiverTest : public Test {
public:
    GetStatusResponseReceiverTest()
        : mMockGetStatusResponseListener{std::make_shared<
              NiceMock<IGetStatusResponseListenerMock>>()}
        , mGetStatusResponseReceiver{mMockTbonResponseValidator, mMockLoggingConfig}
    {
    }

protected:
    NiceMock<MockTbonResponseValidator> mMockTbonResponseValidator;
    std::shared_ptr<NiceMock<IGetStatusResponseListenerMock>> mMockGetStatusResponseListener;
    NiceMock<MockLoggingConfig> mMockLoggingConfig;
    GetStatusResponseReceiver mGetStatusResponseReceiver;
};

static constexpr uint16_t TEST_SEQUENCE_ID{0xFF};

TEST_F(GetStatusResponseReceiverTest, onResponse_isValid_false)
{
    static constexpr EErrorCode TEST_ERROR_CODE{EErrorCode::INVALID_REQUEST};
    static const std::vector<TbonParameter> TEST_ERROR_OBJECT = {
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TEST_ERROR_CODE))},
    };
    static const std::vector<TbonParameter> TEST_DATA = {
        {TbonParamType::UINT16, tbon_fromUint16(0x00)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
        {TbonParamType::OBJECT, toByteArray(TEST_ERROR_OBJECT)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQUENCE_ID)},
    };
    ON_CALL(mMockTbonResponseValidator, isValid(TEST_DATA)).WillByDefault(Return(false));
    mGetStatusResponseReceiver.registerListener(TEST_SEQUENCE_ID, mMockGetStatusResponseListener);

    EXPECT_CALL(*mMockGetStatusResponseListener, onGetStatusResponse(_, _)).Times(0);
    EXPECT_CALL(*mMockGetStatusResponseListener, onGetStatusTimeout(_)).Times(0);
    EXPECT_CALL(*mMockGetStatusResponseListener, onGetStatusError(_, _)).Times(0);

    mGetStatusResponseReceiver.onResponse(TEST_DATA);
}

TEST_F(GetStatusResponseReceiverTest, onResponse_isValid_true_no_Listeners)
{
    static constexpr EErrorCode TEST_ERROR_CODE{EErrorCode::INVALID_REQUEST};
    static const std::vector<TbonParameter> TEST_ERROR_OBJECT = {
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TEST_ERROR_CODE))},
    };
    static const std::vector<TbonParameter> TEST_DATA = {
        {TbonParamType::UINT16, tbon_fromUint16(0x00)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
        {TbonParamType::OBJECT, toByteArray(TEST_ERROR_OBJECT)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQUENCE_ID)},
    };
    ON_CALL(mMockTbonResponseValidator, isValid(TEST_DATA)).WillByDefault(Return(true));

    EXPECT_CALL(*mMockGetStatusResponseListener, onGetStatusResponse(_, _)).Times(0);
    EXPECT_CALL(*mMockGetStatusResponseListener, onGetStatusTimeout(_)).Times(0);
    EXPECT_CALL(*mMockGetStatusResponseListener, onGetStatusError(_, _)).Times(0);

    mGetStatusResponseReceiver.onResponse(TEST_DATA);
}

TEST_F(GetStatusResponseReceiverTest, onResponse_Handle_Result_Response)
{
    static const GetStatusResponse TEST_GET_STATUS_REPONSE = {
        .activeExcecutable = "TEST",
        .chipRevision = "TEST",
        .identifiers = std::vector<std::string>{"TEST", "TEST"},
        .deviceResetReason = EDeviceResetReason::HARD_FAULT,
        .uptime = 0x0001,
        .maxSizeOfSystemLog = 0x0001,
        .curSizeOfSystemLog = 0x0001,
        .logFileState = ELogFileState::OVERFLOW,
    };
    static const std::vector<TbonParameter> TEST_RESULT_OBJECT = {
        {TbonParamType::STRING, tbon_fromString(TEST_GET_STATUS_REPONSE.activeExcecutable)},
        {TbonParamType::STRING, tbon_fromString(TEST_GET_STATUS_REPONSE.chipRevision)},
        {TbonParamType::STRING_ARR, tbon_fromStringArr(TEST_GET_STATUS_REPONSE.identifiers)},
        {TbonParamType::ENUM8,
         tbon_fromEnum8(static_cast<uint8_t>(TEST_GET_STATUS_REPONSE.deviceResetReason))},
        {TbonParamType::UINT64, tbon_fromUint64(TEST_GET_STATUS_REPONSE.uptime)},
        {TbonParamType::UINT32, tbon_fromUint32(TEST_GET_STATUS_REPONSE.maxSizeOfSystemLog)},
        {TbonParamType::UINT32, tbon_fromUint32(TEST_GET_STATUS_REPONSE.curSizeOfSystemLog)},
        {TbonParamType::ENUM8,
         tbon_fromEnum8(static_cast<uint8_t>(TEST_GET_STATUS_REPONSE.logFileState))},
    };
    static const std::vector<TbonParameter> TEST_DATA = {
        {TbonParamType::UINT16, tbon_fromUint16(0x00)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
        {TbonParamType::OBJECT, toByteArray(TEST_RESULT_OBJECT)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQUENCE_ID)},
    };
    ON_CALL(mMockTbonResponseValidator, isValid(TEST_DATA)).WillByDefault(Return(true));
    mGetStatusResponseReceiver.registerListener(TEST_SEQUENCE_ID, mMockGetStatusResponseListener);

    EXPECT_CALL(*mMockGetStatusResponseListener,
                onGetStatusResponse(TEST_SEQUENCE_ID, TEST_GET_STATUS_REPONSE))
        .Times(1);

    mGetStatusResponseReceiver.onResponse(TEST_DATA);
}

TEST_F(GetStatusResponseReceiverTest, onResponse_Handle_Error_Response)
{
    static constexpr EErrorCode TEST_ERROR_CODE{EErrorCode::INVALID_REQUEST};
    static const std::vector<TbonParameter> TEST_ERROR_OBJECT = {
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TEST_ERROR_CODE))},
    };
    static const std::vector<TbonParameter> TEST_DATA = {
        {TbonParamType::UINT16, tbon_fromUint16(0x00)},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
        {TbonParamType::OBJECT, toByteArray(TEST_ERROR_OBJECT)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQUENCE_ID)},
    };
    ON_CALL(mMockTbonResponseValidator, isValid(TEST_DATA)).WillByDefault(Return(true));
    mGetStatusResponseReceiver.registerListener(TEST_SEQUENCE_ID, mMockGetStatusResponseListener);

    EXPECT_CALL(*mMockGetStatusResponseListener,
                onGetStatusError(TEST_SEQUENCE_ID, TEST_ERROR_CODE))
        .Times(1);

    mGetStatusResponseReceiver.onResponse(TEST_DATA);
}

TEST_F(GetStatusResponseReceiverTest, onTimeout_No_Listeners)
{
    EXPECT_CALL(*mMockGetStatusResponseListener, onGetStatusTimeout(_)).Times(0);

    mGetStatusResponseReceiver.onTimeout(TEST_SEQUENCE_ID);
}

TEST_F(GetStatusResponseReceiverTest, onTimeout)
{
    mGetStatusResponseReceiver.registerListener(TEST_SEQUENCE_ID, mMockGetStatusResponseListener);

    EXPECT_CALL(*mMockGetStatusResponseListener, onGetStatusTimeout(TEST_SEQUENCE_ID)).Times(1);

    mGetStatusResponseReceiver.onTimeout(TEST_SEQUENCE_ID);
}

TEST_F(GetStatusResponseReceiverTest, onCommonError_No_Listeners)
{
    EXPECT_CALL(*mMockGetStatusResponseListener, onGetStatusError(_, _)).Times(0);

    mGetStatusResponseReceiver.onCommonError(TEST_SEQUENCE_ID, EErrorCode::PARSE_ERROR);
}

TEST_F(GetStatusResponseReceiverTest, onCommonError)
{
    mGetStatusResponseReceiver.registerListener(TEST_SEQUENCE_ID, mMockGetStatusResponseListener);

    EXPECT_CALL(*mMockGetStatusResponseListener,
                onGetStatusError(TEST_SEQUENCE_ID, EErrorCode::PARSE_ERROR))
        .Times(1);

    mGetStatusResponseReceiver.onCommonError(TEST_SEQUENCE_ID, EErrorCode::PARSE_ERROR);
}

TEST_F(GetStatusResponseReceiverTest, onResponseCheckNothingCalledWhenInvalidTbonResultEnum)
{
    const uint8_t INVALID_TBON_RESULT = 228;
    static constexpr EErrorCode TEST_ERROR_CODE{EErrorCode::INVALID_REQUEST};

    static const std::vector<TbonParameter> TEST_ERROR_OBJECT = {
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TEST_ERROR_CODE))},
    };
    static const std::vector<TbonParameter> TEST_DATA = {
        {TbonParamType::UINT16, tbon_fromUint16(0x00)},
        {TbonParamType::ENUM8, tbon_fromEnum8(INVALID_TBON_RESULT)},
        {TbonParamType::OBJECT, toByteArray(TEST_ERROR_OBJECT)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQUENCE_ID)},
    };

    ON_CALL(mMockTbonResponseValidator, isValid(TEST_DATA)).WillByDefault(Return(true));
    mGetStatusResponseReceiver.registerListener(TEST_SEQUENCE_ID, mMockGetStatusResponseListener);

    EXPECT_CALL(*mMockGetStatusResponseListener, onGetStatusResponse(_, _)).Times(0);
    EXPECT_CALL(*mMockGetStatusResponseListener, onGetStatusTimeout(_)).Times(0);
    EXPECT_CALL(*mMockGetStatusResponseListener, onGetStatusError(_, _)).Times(0);

    mGetStatusResponseReceiver.onResponse(TEST_DATA);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
