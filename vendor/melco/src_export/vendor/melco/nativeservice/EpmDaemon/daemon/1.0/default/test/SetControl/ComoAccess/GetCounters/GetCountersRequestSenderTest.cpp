/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetCountersRequestSender.h"

#include "ComoAccessCommon.h"
#include "Defs.h"
#include "Tbon.h"

#include "IGetCountersResponseListener.h"
#include "MockGetCountersResponseSubscription.h"
#include "MockSetControlCommandSender.h"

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

using ::testing::NiceMock;
using ::testing::Return;
using ::testing::Test;

class GetCountersRequestSenderTest : public Test {
public:
    GetCountersRequestSenderTest()
        : mMockSetControlCommandSender{std::make_shared<NiceMock<MockSetControlCommandSender>>()}
        , mMockGetCountersResponseSubscription{std::make_shared<
              NiceMock<MockGetCountersResponseSubscription>>()}
        , mGetCountersRequestSender{mMockSetControlCommandSender,
                                    mMockGetCountersResponseSubscription}
    {
    }

protected:
    std::shared_ptr<NiceMock<MockSetControlCommandSender>> mMockSetControlCommandSender;
    std::shared_ptr<NiceMock<MockGetCountersResponseSubscription>>
        mMockGetCountersResponseSubscription;
    GetCountersRequestSender mGetCountersRequestSender;
};

class StubListener : public IGetCountersResponseListener {
public:
    void onGetCountersResponse(uint16_t, uint16_t, uint16_t, std::vector<uint32_t>) {}

    void onGetCountersError(uint16_t, EGetCountersError) {}

    void onGetCountersTimeout(uint16_t) {}
};

TEST_F(GetCountersRequestSenderTest, sendGetCountersRequest)
{
    constexpr uint16_t TEST_SEQUENCE_ID{1};
    const bool TEST_SEND_RESULT{true};
    auto listener = std::shared_ptr<IGetCountersResponseListener>(new StubListener);
    const std::vector<TbonParameter> REQUEST_PARAMS = {
        {TbonParamType::STRING, tbon_fromString("/mediastream-talker")},  // absolute object name
        {TbonParamType::UINT16, tbon_fromUint16(0x0000)},                 // counter block number
    };
    const std::vector<TbonParameter> GET_COUNTERS_REQUEST = {
        {TbonParamType::UINT16, tbon_fromUint16(0x0007)},      // Method 0007 - Get couters request
        {TbonParamType::OBJECT, toByteArray(REQUEST_PARAMS)},  // Request params
    };
    ON_CALL(*mMockSetControlCommandSender,
            prepare(COMO_ACCESS_DESCRIPTOR_INDEX, GET_COUNTERS_REQUEST))
        .WillByDefault(Return(TEST_SEQUENCE_ID));

    EXPECT_CALL(*mMockSetControlCommandSender,
                prepare(COMO_ACCESS_DESCRIPTOR_INDEX, GET_COUNTERS_REQUEST))
        .WillOnce(Return(TEST_SEQUENCE_ID));
    EXPECT_CALL(*mMockGetCountersResponseSubscription, registerListener(TEST_SEQUENCE_ID, listener))
        .Times(1);
    EXPECT_CALL(*mMockSetControlCommandSender,
                send(TEST_SEQUENCE_ID, DEFAULT_AVDECC_TIMEOUT, false))
        .WillOnce(Return(TEST_SEND_RESULT));

    EXPECT_TRUE(mGetCountersRequestSender.sendGetCountersRequest(listener));
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
