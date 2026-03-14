/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockISubscriberRegistry.h"
#include "MockISubscriptionListener.h"
#include "MockISubscriptionResponseSender.h"
#include <SubscriptionManager.h>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace ::testing;
using ::testing::_;
using ::testing::NiceMock;
using ::testing::SaveArg;

using ::com::mitsubishielectric::ahu::vehicleinfo::common::SubscriptionRequest;
using ::com::mitsubishielectric::ahu::vehicleinfo::common::SubscriptionResponse;
using ::com::mitsubishielectric::ahu::vehicleinfo::common::SubscriptionResponseStatus;

class SubscriptionHandlerTest : public Test {
public:
    SubscriptionHandlerTest()
        : mSubscriptionHandlerTest{mMockISubscriptionResponseSender, mMockISubscriberRegistry}
    {
        mSubscriptionHandlerTest.registerSubscriptionListener(mMockISubscriptionListener);
    }
    ~SubscriptionHandlerTest() override;

    NiceMock<MockISubscriberRegistry> mMockISubscriberRegistry;
    NiceMock<MockISubscriptionListener> mMockISubscriptionListener;
    NiceMock<MockISubscriptionResponseSender> mMockISubscriptionResponseSender;
    SubscriptionHandler mSubscriptionHandlerTest;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
SubscriptionHandlerTest::~SubscriptionHandlerTest() {}

TEST_F(SubscriptionHandlerTest, trigger_all_destructors_for_different_memory_types)
{
    auto subscriptionHandler{std::make_unique<SubscriptionHandler>(mMockISubscriptionResponseSender,
                                                                   mMockISubscriberRegistry)};
}

TEST_F(SubscriptionHandlerTest, onDisconnect)
{
    const int testId = 42;
    EXPECT_CALL(mMockISubscriberRegistry, cleanAllSubscription(testId)).Times(1);
    mSubscriptionHandlerTest.onDisconnect(testId);
}

TEST_F(SubscriptionHandlerTest, subscribeKeyExists)
{
    const int testId = 42;
    const int testRequestId = 1234;
    common::SubscriptionResponse* testResponsePtr = new common::SubscriptionResponse;
    common::SubscriptionRequest testRequest;
    testRequest.mKey = "some_test_key";
    testRequest.mRequestId = testRequestId;
    mSubscriptionHandlerTest.registerSubscriptionListener(mMockISubscriptionListener);
    ON_CALL(mMockISubscriptionListener, isKeyExist(_)).WillByDefault(Return(true));
    EXPECT_CALL(mMockISubscriptionResponseSender, sendSubscribeResponse(testId, _))
        .WillOnce(SaveArg<1>(testResponsePtr));
    EXPECT_CALL(mMockISubscriberRegistry,
                subscribe(testId, testRequest.mKey, common::ParamType::TYPE_RAW))
        .Times(1);
    EXPECT_CALL(mMockISubscriptionListener,
                sendInitialNotification(testId, testRequest.mKey, common::ParamType::TYPE_RAW))
        .Times(1);
    mSubscriptionHandlerTest.subscribe(testId, testRequest);
    ASSERT_EQ(testResponsePtr->mRequestId, testRequest.mRequestId);
    ASSERT_EQ(testResponsePtr->mStatus, common::SubscriptionResponseStatus::OK);
}

TEST_F(SubscriptionHandlerTest, subscribeKeyNotExists)
{
    const int testId = 42;
    const int testRequestId = 1234;
    common::SubscriptionResponse* testResponsePtr = new common::SubscriptionResponse;
    common::SubscriptionRequest testRequest;
    testRequest.mKey = "some_test_key";
    testRequest.mRequestId = testRequestId;
    mSubscriptionHandlerTest.registerSubscriptionListener(mMockISubscriptionListener);
    ON_CALL(mMockISubscriptionListener, isKeyExist(_)).WillByDefault(Return(false));
    EXPECT_CALL(mMockISubscriptionResponseSender, sendSubscribeResponse(testId, _))
        .WillOnce(SaveArg<1>(testResponsePtr));
    mSubscriptionHandlerTest.subscribe(testId, testRequest);
    ASSERT_EQ(testResponsePtr->mRequestId, testRequest.mRequestId);
    ASSERT_EQ(testResponsePtr->mStatus, common::SubscriptionResponseStatus::KEY_NOT_FOUND);
}

TEST_F(SubscriptionHandlerTest, unsubscribeKey)
{
    // Setup
    constexpr int testId = 42;
    constexpr int testRequestId = 1234;

    auto testResponsePtr = std::make_unique<SubscriptionResponse>();
    SubscriptionRequest testRequest{testRequestId, "some_test_key", common::ParamType::TYPE_RAW};

    // isKeyExist(_) should return true. In other case sendKeyNotFoundResponse(_, _) will be invoked
    EXPECT_CALL(mMockISubscriptionListener, isKeyExist(_)).WillOnce(Return(true));

    // Expects
    EXPECT_CALL(mMockISubscriptionResponseSender, sendUnsubscribeResponse(testId, _))
        .WillOnce(SaveArg<1>(testResponsePtr.get()));
    EXPECT_CALL(mMockISubscriberRegistry,
                unsubscribe(testId, testRequest.mKey, common::ParamType::TYPE_RAW))
        .Times(1);

    // Actions
    mSubscriptionHandlerTest.unsubscribe(testId, testRequest);

    // Checks
    ASSERT_EQ(testResponsePtr->mRequestId, testRequest.mRequestId);
    ASSERT_EQ(testResponsePtr->mStatus, SubscriptionResponseStatus::OK);
}

TEST_F(SubscriptionHandlerTest, must_send_keyNotFoundRespose_if_key_does_not_exist)
{
    // Setup
    constexpr int testId = 42;
    constexpr int testRequestId = 1234;
    const std::string testKey{"some_test_key"};

    auto testResponsePtr = std::make_unique<SubscriptionResponse>();
    SubscriptionRequest testRequest{testRequestId, testKey, common::ParamType::TYPE_RAW};

    ON_CALL(mMockISubscriptionListener, isKeyExist(testKey)).WillByDefault(Return(false));

    // Expects
    EXPECT_CALL(mMockISubscriptionListener, isKeyExist(testKey)).Times(1);
    EXPECT_CALL(mMockISubscriptionResponseSender, sendUnsubscribeResponse(_, _)).Times(0);
    EXPECT_CALL(mMockISubscriberRegistry, unsubscribe(_, _, _)).Times(0);

    EXPECT_CALL(mMockISubscriptionResponseSender, sendSubscribeResponse(testId, _)).Times(1);

    // Actions
    mSubscriptionHandlerTest.unsubscribe(testId, testRequest);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
