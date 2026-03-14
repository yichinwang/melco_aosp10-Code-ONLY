/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SubscriptionManager.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using ::testing::Test;

class SubscriptionManagerTest : public Test {
protected:
    SubscriptionManagerTest()
        : mClientId{111}
        , mEvent{common::InEarlyMainEvent::bootDaemonSubscribed}
        , mClientType{ClientType::BootDaemon}
    {
    }

    const int mClientId;
    const common::InEarlyMainEvent mEvent;
    const ClientType mClientType;

    SubscriptionManager mSubscriptionManager;
};

TEST_F(SubscriptionManagerTest, trigger_all_destructors)
{
    auto subscriptionManager{std::make_unique<SubscriptionManager>()};
}

TEST_F(SubscriptionManagerTest, onSubscribe_method_must_add_clientId_to_clienIds_map)
{
    mSubscriptionManager.onSubscribe(mClientId, mEvent);
    EXPECT_EQ(mClientId, mSubscriptionManager.getClientId(mClientType));
}

TEST_F(SubscriptionManagerTest, onSubscribe_method_must_add_clientType_to_clientTypes_map)
{
    mSubscriptionManager.onSubscribe(mClientId, mEvent);
    EXPECT_EQ(mClientType, mSubscriptionManager.getClientType(mClientId));
}

TEST_F(SubscriptionManagerTest, onSubscribe_metod_must_do_nothing_if_event_does_not_exist)
{
    const auto testEvent =
        common::InEarlyMainEvent::splashTimeout;  // random event, which is not in the event map
    const int expectedErrValue = -1;
    const auto expectedErrClientType = ClientType::UnknownType;

    mSubscriptionManager.onSubscribe(mClientId, testEvent);

    EXPECT_EQ(expectedErrValue, mSubscriptionManager.getClientId(mClientType));
    EXPECT_EQ(expectedErrClientType, mSubscriptionManager.getClientType(mClientId));
}

TEST_F(SubscriptionManagerTest, onDisconnect_method_must_remove_clientId_from_clientId_map)
{
    const int expectedErrValue = -1;
    const auto expectedErrClientType = ClientType::UnknownType;

    mSubscriptionManager.onSubscribe(mClientId, mEvent);
    mSubscriptionManager.onDisconnect(mClientId);

    EXPECT_EQ(expectedErrValue, mSubscriptionManager.getClientId(mClientType));
    EXPECT_EQ(expectedErrClientType, mSubscriptionManager.getClientType(mClientId));
}

TEST_F(SubscriptionManagerTest, onDisconnect_method_must_do_nothing_if_clientId_is_absent_in_map)
{
    const int expectedErrValue = -1;
    const auto expectedErrClientType = ClientType::UnknownType;

    mSubscriptionManager.onDisconnect(mClientId);

    EXPECT_EQ(expectedErrValue, mSubscriptionManager.getClientId(mClientType));
    EXPECT_EQ(expectedErrClientType, mSubscriptionManager.getClientType(mClientId));
}

TEST_F(SubscriptionManagerTest, getClientId_method_must_return_error_value_if_clientType_absent)
{
    const int expectedErrValue = -1;
    EXPECT_EQ(expectedErrValue, mSubscriptionManager.getClientId(ClientType::BootDaemon));
    EXPECT_EQ(expectedErrValue, mSubscriptionManager.getClientId(ClientType::EarlyCamera));
    EXPECT_EQ(expectedErrValue, mSubscriptionManager.getClientId(ClientType::UnknownType));
}

TEST_F(SubscriptionManagerTest, getClientType_method_must_return_error_value_if_clientId_absent)
{
    ClientType expectedErrClientType = ClientType::UnknownType;
    EXPECT_EQ(expectedErrClientType, mSubscriptionManager.getClientType(mClientId));
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
