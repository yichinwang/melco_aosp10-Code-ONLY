/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MessageServer/SubscriptionManager.h"

#include <gtest/gtest.h>

using ::testing::Values;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

class SubscriptionManagerTest : public ::testing::TestWithParam<EInternalEvent> {
public:
    SubscriptionManagerTest() {}

protected:
    SubscriptionManager mSubscriptionManager;
};

TEST_F(SubscriptionManagerTest, get_clientId_before_subscribe)
{
    int wrongId{-1};
    EXPECT_EQ(mSubscriptionManager.getClientId(ClientType::BootDaemon), wrongId);
}

TEST_F(SubscriptionManagerTest, get_clientId_after_subscribe)
{
    int clientId{42};

    mSubscriptionManager.onSubscribe(clientId, EInternalEvent::BootDaemonSubscribed);
    EXPECT_EQ(mSubscriptionManager.getClientId(ClientType::BootDaemon), clientId);
}

INSTANTIATE_TEST_CASE_P(EInternalEventParamsInstantiate,
                        SubscriptionManagerTest,
                        Values(EInternalEvent::CameraOff,
                               EInternalEvent::CameraOn,
                               EInternalEvent::QCarCamSignalLost,
                               EInternalEvent::QCarCamSignalValid,
                               EInternalEvent::QCarCamStartFailed,
                               EInternalEvent::QCarCamError,
                               EInternalEvent::ScreenOn,
                               EInternalEvent::ScreenOff,
                               EInternalEvent::UndefinedEvent,
                               EInternalEvent::Terminate));

TEST_P(SubscriptionManagerTest, get_clientId_after_subscribe_to_wrong_event_and_disconnect)
{
    int clientId{42};
    int wrongId{-1};
    EInternalEvent event = GetParam();

    mSubscriptionManager.onSubscribe(clientId, event);
    EXPECT_EQ(mSubscriptionManager.getClientId(ClientType::BootDaemon), wrongId);

    mSubscriptionManager.onDisconnect(clientId);
    EXPECT_EQ(mSubscriptionManager.getClientId(ClientType::BootDaemon), wrongId);
}

TEST_F(SubscriptionManagerTest, get_clientId_after_subscribe_and_disconnect)
{
    int clientId{42};
    int wrongId{-1};

    mSubscriptionManager.onSubscribe(clientId, EInternalEvent::BootDaemonSubscribed);
    EXPECT_EQ(mSubscriptionManager.getClientId(ClientType::BootDaemon), clientId);

    mSubscriptionManager.onDisconnect(clientId);
    EXPECT_EQ(mSubscriptionManager.getClientId(ClientType::BootDaemon), wrongId);
}

TEST_F(SubscriptionManagerTest, get_clientType_before_subscribe)
{
    int clientId{1};
    EXPECT_EQ(mSubscriptionManager.getClientType(clientId), ClientType::UnknownType);
}

TEST_F(SubscriptionManagerTest, get_clientType_after_subscribe)
{
    int clientId{42};

    mSubscriptionManager.onSubscribe(clientId, EInternalEvent::BootDaemonSubscribed);
    EXPECT_EQ(mSubscriptionManager.getClientType(clientId), ClientType::BootDaemon);
}

TEST_F(SubscriptionManagerTest, get_clientType_after_subscribe_and_disconnect)
{
    int clientId{42};

    mSubscriptionManager.onSubscribe(clientId, EInternalEvent::BootDaemonSubscribed);
    EXPECT_EQ(mSubscriptionManager.getClientType(clientId), ClientType::BootDaemon);

    mSubscriptionManager.onDisconnect(clientId);
    EXPECT_EQ(mSubscriptionManager.getClientType(clientId), ClientType::UnknownType);
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
