/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetStateResponseReceiver.h"

#include "MockGetStateResponseListener.h"
#include "MockTbonResponseValidator.h"

#include "EErrorCode.h"
#include "EGetStateError.h"
#include "ELinkState.h"
#include "Tbon.h"
#include "TbonResponse.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::Test;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

class GetStateResponseReceiverTest : public Test {
public:
    GetStateResponseReceiverTest()
        : mGetStateResponseReceiver{mMockTbonResponseValidator}
        , mMockListener{std::make_shared<NiceMock<MockGetStateResponseListener>>()}
    {
    }

protected:
    NiceMock<MockTbonResponseValidator> mMockTbonResponseValidator;
    GetStateResponseReceiver mGetStateResponseReceiver;
    std::shared_ptr<NiceMock<MockGetStateResponseListener>> mMockListener;
};

constexpr uint16_t TEST_SEQUENCE_ID{1};

TEST_F(GetStateResponseReceiverTest, onResponse_isValid_false)
{
    const std::vector<TbonParameter> TEST_DATA{};
    ON_CALL(mMockTbonResponseValidator, isValid(TEST_DATA)).WillByDefault(Return(false));
    mGetStateResponseReceiver.registerListener(TEST_SEQUENCE_ID, mMockListener);

    EXPECT_CALL(*mMockListener, onGetStateResponse(_, _)).Times(0);
    EXPECT_CALL(*mMockListener, onGetStateTimeout(_)).Times(0);
    EXPECT_CALL(*mMockListener, onGetStateError(_, _)).Times(0);

    mGetStateResponseReceiver.onResponse(TEST_DATA);
}

TEST_F(GetStateResponseReceiverTest, onResponse_isValid_true_no_Listeners)
{
    const std::vector<TbonParameter> TEST_DATA{
        {TbonParamType::UINT16, std::vector<uint8_t>()},
        {TbonParamType::UINT16, std::vector<uint8_t>()},
        {TbonParamType::UINT16, std::vector<uint8_t>()},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQUENCE_ID)},
    };
    ON_CALL(mMockTbonResponseValidator, isValid(TEST_DATA)).WillByDefault(Return(true));

    EXPECT_CALL(*mMockListener, onGetStateResponse(_, _)).Times(0);
    EXPECT_CALL(*mMockListener, onGetStateTimeout(_)).Times(0);
    EXPECT_CALL(*mMockListener, onGetStateError(_, _)).Times(0);

    mGetStateResponseReceiver.onResponse(TEST_DATA);
}

TEST_F(GetStateResponseReceiverTest, onResponse_Result_response)
{
    constexpr ELinkState TEST_LINK_STATE{ELinkState::AVB_SYNC};
    const std::vector<TbonParameter> TEST_REPONSE_OBJECT{
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TEST_LINK_STATE))},
    };
    const std::vector<TbonParameter> TEST_DATA{
        {TbonParamType::UINT16, std::vector<uint8_t>()},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
        {TbonParamType::OBJECT, toByteArray(TEST_REPONSE_OBJECT)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQUENCE_ID)},
    };
    ON_CALL(mMockTbonResponseValidator, isValid(TEST_DATA)).WillByDefault(Return(true));
    mGetStateResponseReceiver.registerListener(TEST_SEQUENCE_ID, mMockListener);

    EXPECT_CALL(*mMockListener, onGetStateResponse(TEST_SEQUENCE_ID, TEST_LINK_STATE)).Times(1);
    EXPECT_CALL(*mMockListener, onGetStateTimeout(_)).Times(0);
    EXPECT_CALL(*mMockListener, onGetStateError(_, _)).Times(0);

    mGetStateResponseReceiver.onResponse(TEST_DATA);
}

TEST_F(GetStateResponseReceiverTest, onResponse_Error_response)
{
    constexpr EGetStateError TEST_GETSTATE_ERROR{EGetStateError::NOT_AVAILABLE};
    const std::vector<TbonParameter> TEST_REPONSE_OBJECT{
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TEST_GETSTATE_ERROR))},
    };
    const std::vector<TbonParameter> TEST_DATA{
        {TbonParamType::UINT16, std::vector<uint8_t>()},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
        {TbonParamType::OBJECT, toByteArray(TEST_REPONSE_OBJECT)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQUENCE_ID)},
    };
    ON_CALL(mMockTbonResponseValidator, isValid(TEST_DATA)).WillByDefault(Return(true));
    mGetStateResponseReceiver.registerListener(TEST_SEQUENCE_ID, mMockListener);

    EXPECT_CALL(*mMockListener, onGetStateResponse(_, _)).Times(0);
    EXPECT_CALL(*mMockListener, onGetStateTimeout(_)).Times(0);
    EXPECT_CALL(*mMockListener, onGetStateError(TEST_SEQUENCE_ID, TEST_GETSTATE_ERROR)).Times(1);

    mGetStateResponseReceiver.onResponse(TEST_DATA);
}

// Test to cover branch if received type of response isn't equal to
// TbonResponse::RESULT or TbonResponse::ERROR
TEST_F(GetStateResponseReceiverTest, onResponse_undefined_response)
{
    constexpr EGetStateError TEST_GETSTATE_ERROR{EGetStateError::NOT_AVAILABLE};
    const std::vector<TbonParameter> TEST_REPONSE_OBJECT{
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TEST_GETSTATE_ERROR))},
    };
    const std::vector<TbonParameter> TEST_DATA{
        {TbonParamType::UINT16, std::vector<uint8_t>()},
        {TbonParamType::ENUM8, tbon_fromEnum8(3)},
        {TbonParamType::OBJECT, toByteArray(TEST_REPONSE_OBJECT)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQUENCE_ID)},
    };
    ON_CALL(mMockTbonResponseValidator, isValid(TEST_DATA)).WillByDefault(Return(true));
    mGetStateResponseReceiver.registerListener(TEST_SEQUENCE_ID, mMockListener);

    EXPECT_CALL(*mMockListener, onGetStateResponse(_, _)).Times(0);
    EXPECT_CALL(*mMockListener, onGetStateTimeout(_)).Times(0);
    EXPECT_CALL(*mMockListener, onGetStateError(_, _)).Times(0);

    mGetStateResponseReceiver.onResponse(TEST_DATA);
}

TEST_F(GetStateResponseReceiverTest, onTimeout_no_listeners)
{
    EXPECT_CALL(*mMockListener, onGetStateTimeout(_)).Times(0);

    mGetStateResponseReceiver.onTimeout(TEST_SEQUENCE_ID);
}

TEST_F(GetStateResponseReceiverTest, onTimeout)
{
    mGetStateResponseReceiver.registerListener(TEST_SEQUENCE_ID, mMockListener);
    EXPECT_CALL(*mMockListener, onGetStateTimeout(TEST_SEQUENCE_ID)).Times(1);

    mGetStateResponseReceiver.onTimeout(TEST_SEQUENCE_ID);
}

TEST_F(GetStateResponseReceiverTest, register_existing_listener)
{
    mGetStateResponseReceiver.registerListener(TEST_SEQUENCE_ID, mMockListener);

    mGetStateResponseReceiver.registerListener(TEST_SEQUENCE_ID, mMockListener);
}

TEST_F(GetStateResponseReceiverTest, onCommonError_no_listeners)
{
    EXPECT_CALL(*mMockListener, onGetStateError(_, _)).Times(0);

    mGetStateResponseReceiver.onCommonError(TEST_SEQUENCE_ID, EErrorCode::PARSE_ERROR);
}

TEST_F(GetStateResponseReceiverTest, onCommonError)
{
    mGetStateResponseReceiver.registerListener(TEST_SEQUENCE_ID, mMockListener);

    EXPECT_CALL(*mMockListener, onGetStateError(TEST_SEQUENCE_ID, EGetStateError::COMMON_ERROR))
        .Times(1);

    mGetStateResponseReceiver.onCommonError(TEST_SEQUENCE_ID, EErrorCode::PARSE_ERROR);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
