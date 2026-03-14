/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "GetStateRequestSender.h"

#include "IGetStateResponseListener.h"
#include "MockGetStateResponseSubscription.h"
#include "MockSetControlCommandSender.h"

#include "ComoAccessCommon.h"
#include "Tbon.h"
#include "TbonParamType.h"

#include "Defs.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <memory>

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

static const std::vector<TbonParameter> FILE_NAME = {
    {TbonParamType::STRING, tbon_fromString("/avb-interface")},
};

static const std::vector<TbonParameter> GETSTATE_REQUEST = {
    {TbonParamType::UINT16, tbon_fromUint16(0x0004)},  // Method 0004 - Get state request
    {TbonParamType::OBJECT, toByteArray(FILE_NAME)},   // Params - Absolute object name
};

class GetStateRequestSenderTest : public Test {
public:
    GetStateRequestSenderTest()
        : mMockSetControlCommandSender{std::make_shared<NiceMock<MockSetControlCommandSender>>()}
        , mMockGetStateResponseSubscription{std::make_shared<MockGetStateResponseSubscription>()}
        , mGetStateRequestSender{mMockSetControlCommandSender, mMockGetStateResponseSubscription}
    {
    }

protected:
    std::shared_ptr<NiceMock<MockSetControlCommandSender>> mMockSetControlCommandSender;
    std::shared_ptr<MockGetStateResponseSubscription> mMockGetStateResponseSubscription;
    GetStateRequestSender mGetStateRequestSender;
};

class StubListener final : public IGetStateResponseListener {
public:
    void onGetStateResponse(uint16_t, ELinkState) {}
    void onGetStateTimeout(uint16_t) {}
    void onGetStateError(uint16_t, EGetStateError) {}
};

TEST_F(GetStateRequestSenderTest, sendGetStateRequest)
{
    constexpr uint16_t TEST_SEQUENCE_ID{1};
    auto TEST_LISTENER = std::shared_ptr<IGetStateResponseListener>(new StubListener);
    ON_CALL(*mMockSetControlCommandSender, prepare(COMO_ACCESS_DESCRIPTOR_INDEX, GETSTATE_REQUEST))
        .WillByDefault(Return(TEST_SEQUENCE_ID));
    ON_CALL(*mMockSetControlCommandSender, send(TEST_SEQUENCE_ID, DEFAULT_AVDECC_TIMEOUT, true))
        .WillByDefault(Return(true));

    EXPECT_CALL(*mMockSetControlCommandSender,
                prepare(COMO_ACCESS_DESCRIPTOR_INDEX, GETSTATE_REQUEST))
        .WillOnce(Return(TEST_SEQUENCE_ID));
    EXPECT_CALL(*mMockGetStateResponseSubscription,
                registerListener(TEST_SEQUENCE_ID, TEST_LISTENER))
        .Times(1);

    EXPECT_TRUE(mGetStateRequestSender.sendGetStateRequest(TEST_LISTENER));
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
