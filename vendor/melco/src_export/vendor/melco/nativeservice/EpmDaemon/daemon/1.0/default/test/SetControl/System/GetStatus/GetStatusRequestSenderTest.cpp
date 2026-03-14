/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetStatusRequestSender.h"
#include "Defs.h"

#include "IGetStatusResponseListener.h"

#include "MockGetStatusResponseSubscription.h"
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

static const std::vector<TbonParameter> GETSTATUS_REQUEST = {
    {TbonParamType::UINT16, tbon_fromUint16(0x0002)},  // Method 0002 - Request get status
    {TbonParamType::OBJECT, {}},                       // Empty object
};

class GetStatusRequestSenderTest : public Test {
public:
    GetStatusRequestSenderTest()
        : mMockSetControlCommandSender{std::make_shared<NiceMock<MockSetControlCommandSender>>()}
        , mMockGetStatusResponseSubscription{std::make_shared<
              NiceMock<MockGetStatusResponseSubscription>>()}
        , mGetStatusRequestSender{mMockSetControlCommandSender, mMockGetStatusResponseSubscription}
    {
    }

protected:
    std::shared_ptr<NiceMock<MockSetControlCommandSender>> mMockSetControlCommandSender;
    std::shared_ptr<NiceMock<MockGetStatusResponseSubscription>> mMockGetStatusResponseSubscription;
    GetStatusRequestSender mGetStatusRequestSender;
};

class StubListener : public IGetStatusResponseListener {
public:
    void onGetStatusResponse(uint16_t, const GetStatusResponse&) {}
    void onGetStatusTimeout(uint16_t) {}
    void onGetStatusError(uint16_t, EErrorCode) {}
};

TEST_F(GetStatusRequestSenderTest, sendGetStatusRequest)
{
    static constexpr uint16_t TEST_SEQUENCE_ID{0};
    auto testListener = std::shared_ptr<IGetStatusResponseListener>(new StubListener);
    ON_CALL(*mMockSetControlCommandSender, prepare(0, GETSTATUS_REQUEST))
        .WillByDefault(Return(TEST_SEQUENCE_ID));

    EXPECT_CALL(*mMockSetControlCommandSender, prepare(0, GETSTATUS_REQUEST))
        .WillOnce(Return(TEST_SEQUENCE_ID));
    EXPECT_CALL(*mMockGetStatusResponseSubscription,
                registerListener(TEST_SEQUENCE_ID, testListener))
        .Times(1);
    EXPECT_CALL(*mMockSetControlCommandSender,
                send(TEST_SEQUENCE_ID, DEFAULT_AVDECC_TIMEOUT, false))
        .Times(1);

    mGetStatusRequestSender.sendGetStatusRequest(testListener);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
