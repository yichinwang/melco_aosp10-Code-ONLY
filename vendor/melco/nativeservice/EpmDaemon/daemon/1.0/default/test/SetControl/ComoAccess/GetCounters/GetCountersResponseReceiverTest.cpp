/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetCountersResponseReceiver.h"

#include "MockGetCountersResponseListener.h"

#include "EErrorCode.h"
#include "EGetCountersError.h"
#include "Tbon.h"
#include "TbonResponse.h"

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
using ::testing::Return;
using ::testing::Test;

class GetCountersResponseReceiverTest : public Test {
public:
    GetCountersResponseReceiverTest()
        : mMockGetCountersResponseListener(
              std::make_shared<NiceMock<MockGetCountersResponseListener>>())
    {
    }

protected:
    std::shared_ptr<NiceMock<MockGetCountersResponseListener>> mMockGetCountersResponseListener;
    GetCountersResponseReceiver mGetCountersResponseReceiver;
};

constexpr uint16_t TEST_SEQUENCE_ID{1};

TEST_F(GetCountersResponseReceiverTest, onReceive_no_registered_listeners)
{
    const std::vector<TbonParameter> TEST_DATA{
        {TbonParamType::UINT16, std::vector<uint8_t>()},
        {TbonParamType::ENUM8, std::vector<uint8_t>()},
        {TbonParamType::OBJECT, std::vector<uint8_t>()},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQUENCE_ID)},
    };

    EXPECT_CALL(*mMockGetCountersResponseListener, onGetCountersResponse(_, _, _, _)).Times(0);
    EXPECT_CALL(*mMockGetCountersResponseListener, onGetCountersError(_, _)).Times(0);
    EXPECT_CALL(*mMockGetCountersResponseListener, onGetCountersTimeout(_)).Times(0);

    mGetCountersResponseReceiver.onResponse(TEST_DATA);
}

TEST_F(GetCountersResponseReceiverTest, onResposne_Result_resposne)
{
    constexpr uint16_t TEST_MAX_COUNTER_BLOCKS{0};
    constexpr uint16_t TEST_ARR_OF_COUNTERS{1};
    const std::vector<uint32_t> TEST_COUNTERS{0, 1, 2};
    const std::vector<TbonParameter> TEST_OBJECT{
        {TbonParamType::UINT16, tbon_fromUint16(TEST_MAX_COUNTER_BLOCKS)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_ARR_OF_COUNTERS)},
        {TbonParamType::UINT32_ARR, tbon_fromUint32Arr(TEST_COUNTERS)},
    };
    const std::vector<TbonParameter> TEST_DATA{
        {TbonParamType::UINT16, std::vector<uint8_t>()},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
        {TbonParamType::OBJECT, toByteArray(TEST_OBJECT)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQUENCE_ID)},
    };
    mGetCountersResponseReceiver.registerListener(TEST_SEQUENCE_ID,
                                                  mMockGetCountersResponseListener);

    EXPECT_CALL(*mMockGetCountersResponseListener,
                onGetCountersResponse(TEST_SEQUENCE_ID, TEST_MAX_COUNTER_BLOCKS,
                                      TEST_ARR_OF_COUNTERS, TEST_COUNTERS))
        .Times(1);

    mGetCountersResponseReceiver.onResponse(TEST_DATA);
}

TEST_F(GetCountersResponseReceiverTest, onResposne_Error_resposne)
{
    constexpr EGetCountersError TEST_ERROR{EGetCountersError::NOT_FOUND};
    const std::vector<TbonParameter> TEST_OBJECT{
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TEST_ERROR))},
    };
    const std::vector<TbonParameter> TEST_DATA{
        {TbonParamType::UINT16, std::vector<uint8_t>()},
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
        {TbonParamType::OBJECT, toByteArray(TEST_OBJECT)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQUENCE_ID)},
    };
    mGetCountersResponseReceiver.registerListener(TEST_SEQUENCE_ID,
                                                  mMockGetCountersResponseListener);

    EXPECT_CALL(*mMockGetCountersResponseListener, onGetCountersError(TEST_SEQUENCE_ID, TEST_ERROR))
        .Times(1);

    mGetCountersResponseReceiver.onResponse(TEST_DATA);
}

TEST_F(GetCountersResponseReceiverTest, onResposne_Undefined_resposne)
{
    const std::vector<TbonParameter> TEST_OBJECT{
        {TbonParamType::ENUM8, std::vector<uint8_t>()},
    };
    const std::vector<TbonParameter> TEST_DATA{
        {TbonParamType::UINT16, std::vector<uint8_t>()},
        {TbonParamType::ENUM8, tbon_fromEnum8(3)},
        {TbonParamType::OBJECT, toByteArray(TEST_OBJECT)},
        {TbonParamType::UINT16, tbon_fromUint16(TEST_SEQUENCE_ID)},
    };
    mGetCountersResponseReceiver.registerListener(TEST_SEQUENCE_ID,
                                                  mMockGetCountersResponseListener);

    EXPECT_CALL(*mMockGetCountersResponseListener, onGetCountersResponse(_, _, _, _)).Times(0);
    EXPECT_CALL(*mMockGetCountersResponseListener, onGetCountersError(_, _)).Times(0);
    EXPECT_CALL(*mMockGetCountersResponseListener, onGetCountersTimeout(_)).Times(0);

    mGetCountersResponseReceiver.onResponse(TEST_DATA);
}

TEST_F(GetCountersResponseReceiverTest, onTimeout_no_registered_listeners)
{
    EXPECT_CALL(*mMockGetCountersResponseListener, onGetCountersTimeout(_)).Times(0);

    mGetCountersResponseReceiver.onTimeout(TEST_SEQUENCE_ID);
}

TEST_F(GetCountersResponseReceiverTest, onTimeout)
{
    mGetCountersResponseReceiver.registerListener(TEST_SEQUENCE_ID,
                                                  mMockGetCountersResponseListener);

    EXPECT_CALL(*mMockGetCountersResponseListener, onGetCountersTimeout(TEST_SEQUENCE_ID)).Times(1);

    mGetCountersResponseReceiver.onTimeout(TEST_SEQUENCE_ID);
}

TEST_F(GetCountersResponseReceiverTest, register_existing_listener)
{
    mGetCountersResponseReceiver.registerListener(TEST_SEQUENCE_ID,
                                                  mMockGetCountersResponseListener);

    mGetCountersResponseReceiver.registerListener(TEST_SEQUENCE_ID,
                                                  mMockGetCountersResponseListener);
}

TEST_F(GetCountersResponseReceiverTest, onCommonError_no_registered_listeners)
{
    EXPECT_CALL(*mMockGetCountersResponseListener, onGetCountersError(_, _)).Times(0);

    mGetCountersResponseReceiver.onCommonError(TEST_SEQUENCE_ID, EErrorCode::PARSE_ERROR);
}

TEST_F(GetCountersResponseReceiverTest, onCommonError)
{
    mGetCountersResponseReceiver.registerListener(TEST_SEQUENCE_ID,
                                                  mMockGetCountersResponseListener);

    EXPECT_CALL(*mMockGetCountersResponseListener,
                onGetCountersError(TEST_SEQUENCE_ID, EGetCountersError::COMMON_ERROR))
        .Times(1);

    mGetCountersResponseReceiver.onCommonError(TEST_SEQUENCE_ID, EErrorCode::PARSE_ERROR);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
