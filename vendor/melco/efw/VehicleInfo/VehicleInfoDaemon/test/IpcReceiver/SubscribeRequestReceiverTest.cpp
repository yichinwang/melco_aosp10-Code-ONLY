/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <MessageType.h>
#include <MockISubscriptionControl.h>
#include <SubscribeRequestReceiver.h>
#include <SubscriptionRequest.h>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace ::testing;

using common::MessageType;

MATCHER_P(SubscriptionRequestEqual, sr, "")
{
    return arg.mRequestId == sr.mRequestId && arg.mKey == sr.mKey;
}

class SubscribeRequestReceiverTest : public Test {
public:
    SubscribeRequestReceiverTest()
        : subscribeRequestReceiver{mMockISubscriptionControl}
    {
    }

    MockISubscriptionConstrol mMockISubscriptionControl;
    SubscribeRequestReceiver subscribeRequestReceiver;
};

TEST_F(SubscribeRequestReceiverTest, trigger_all_destructors_for_different_memory_types)
{
    auto subscribeRequestReceiver{
        std::make_unique<SubscribeRequestReceiver>(mMockISubscriptionControl)};
}

TEST_F(SubscribeRequestReceiverTest, subscribeTest)
{
    const int clientId = 42;
    const std::string key = "KEY_NAME";

    const common::SubscriptionRequest sr{
        .mRequestId = 235443,
        .mKey = key,
    };

    const auto rawRequest = serialize(sr);

    EXPECT_CALL(mMockISubscriptionControl, subscribe(clientId, SubscriptionRequestEqual(sr)))
        .Times(1);

    subscribeRequestReceiver.onReceive(clientId, common::MessageType::SUBSCRIBE_REQUEST,
                                       rawRequest);
}

TEST_F(SubscribeRequestReceiverTest, unsubscribeTest)
{
    const int clientId = 42;
    const std::string key = "KEY_NAME";

    const common::SubscriptionRequest sr{
        .mRequestId = 235443,
        .mKey = key,
    };

    const auto rawRequest = serialize(sr);

    EXPECT_CALL(mMockISubscriptionControl, unsubscribe(clientId, SubscriptionRequestEqual(sr)))
        .Times(1);

    subscribeRequestReceiver.onReceive(clientId, common::MessageType::UNSUBSCRIBE_REQUEST,
                                       rawRequest);
}

TEST_F(SubscribeRequestReceiverTest, wrongMessageType)
{
    const int clientId = 42;
    const std::string key = "KEY_NAME";

    const common::SubscriptionRequest sr{
        .mRequestId = 235443,
        .mKey = key,
    };

    const auto rawRequest = serialize(sr);

    EXPECT_CALL(mMockISubscriptionControl, subscribe(_, _)).Times(0);
    EXPECT_CALL(mMockISubscriptionControl, unsubscribe(_, _)).Times(0);

    subscribeRequestReceiver.onReceive(clientId, common::MessageType::GET_REQUEST, rawRequest);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
