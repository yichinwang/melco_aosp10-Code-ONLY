/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "SubscriptionManager.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

class SubscriptionManagerTest : public ::testing::Test {
protected:
    SubscriptionManagerTest()
        : mEvent{common::InBootdEvent::earlyHmiSubscribed}
        , mClientType{ClientType::EarlyHmi}
    {
    }

    ~SubscriptionManagerTest() override;

    const ClientId mClientId;
    const common::InBootdEvent mEvent;
    const ClientType mClientType;

    SubscriptionManager mSubscriptionManager;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
SubscriptionManagerTest::~SubscriptionManagerTest() {}

TEST_F(SubscriptionManagerTest, trigger_all_destructors)
{
    auto subscriptionManager{std::make_unique<SubscriptionManager>()};
}

/**
 * This test verifies that onSubscribe() method adds received clientId and found ClientType
 * into the mClientIds-map if such event present in the mEventToClientType-map
 */
TEST_F(SubscriptionManagerTest, onSubscribe_method_should_add_clientId_to_clienIds_map)
{
    mSubscriptionManager.onSubscribe(mClientId, mEvent);
    ASSERT_EQ(mClientId, mSubscriptionManager.getClientId(mClientType));
}

/**
 * This test verifies that onSubscribe() method adds clientType by received ClientId
 * into the mClientType-map if such event present in the mEventToClientType-map
 */
TEST_F(SubscriptionManagerTest, onSubscribe_method_should_add_clientType_to_clientTypes_map)
{
    mSubscriptionManager.onSubscribe(mClientId, mEvent);
    ASSERT_EQ(mClientType, mSubscriptionManager.getClientType(mClientId));
}

/**
 * This test verifies that onSubscribe() method won't do anything if such event absent in the
 * mEventToClientType-map
 */
TEST_F(SubscriptionManagerTest, onSubscribe_metod_should_do_nothing_if_event_does_not_exist)
{
    const auto testEvent =
        common::InBootdEvent::userStatus_on;  // random event, which is not in the event map
    const auto expectedErrClientType = ClientType::UnknownType;

    mSubscriptionManager.onSubscribe(mClientId, testEvent);

    const auto expectedClientId = mSubscriptionManager.getClientId(mClientType);

    ASSERT_TRUE(expectedClientId.isNull());
    ASSERT_EQ(expectedErrClientType, mSubscriptionManager.getClientType(mClientId));
}

/**
 * This test verifies that onDisconnect() method removes the clientId from ClientIds map
 */
TEST_F(SubscriptionManagerTest, onDisconnect_method_should_remove_clientId_from_clientId_map)
{
    const auto expectedErrClientType = ClientType::UnknownType;

    mSubscriptionManager.onSubscribe(mClientId, mEvent);
    mSubscriptionManager.onDisconnect(mClientId);

    const auto expectedClientId = mSubscriptionManager.getClientId(mClientType);
    ASSERT_TRUE(expectedClientId.isNull());
    ASSERT_EQ(expectedErrClientType, mSubscriptionManager.getClientType(mClientId));
}

/**
 * This test emulate case when onDisconnect() get missed clientId.
 */
TEST_F(SubscriptionManagerTest, onDisconnect_method_should_do_nothing_if_clientId_is_absent_in_map)
{
    ClientId newClientId;

    mSubscriptionManager.onSubscribe(mClientId, mEvent);
    mSubscriptionManager.onDisconnect(newClientId);

    // ensure that previous subscrition is still there
    ASSERT_EQ(mClientType, mSubscriptionManager.getClientType(mClientId));
}

/**
 * This test verifies that getClientId() method returns error value if received clientType absent
 */
TEST_F(SubscriptionManagerTest, getClientId_method_should_return_error_value_if_clientType_absent)
{
    ASSERT_TRUE(mSubscriptionManager.getClientId(ClientType::EarlyHmi).isNull());
    ASSERT_TRUE(mSubscriptionManager.getClientId(ClientType::CameraDaemon).isNull());
    ASSERT_TRUE(mSubscriptionManager.getClientId(ClientType::UnknownType).isNull());
}

/**
 * This test verifies that getClientType() method returns error value if received clientId absent
 */
TEST_F(SubscriptionManagerTest, getClientType_method_should_return_error_value_if_clientId_absent)
{
    ClientType expectedErrClientType = ClientType::UnknownType;
    ASSERT_EQ(expectedErrClientType, mSubscriptionManager.getClientType(mClientId));
}

/**
 * This test verifies that getClientType() method returns error value if received clientId absent
 * even if some subscription is already present.
 */
TEST_F(SubscriptionManagerTest, getClientType_method_should_return_error_value_if_another_client_id)
{
    mSubscriptionManager.onSubscribe(mClientId, mEvent);

    ClientId newClientId;
    ClientType expectedErrClientType = ClientType::UnknownType;

    ASSERT_EQ(expectedErrClientType, mSubscriptionManager.getClientType(newClientId));
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
