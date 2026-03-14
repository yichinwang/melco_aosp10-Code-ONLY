/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>
#include <memory>

#include "IRequestIdGeneratorMock.h"
#include "ISubscriptionRequestSenderMock.h"
#include "ISubscriptionResponseMock.h"

#include "SubscriptionHandler.h"

using namespace testing;

namespace {
constexpr size_t MAX_KEY_SIZE = 0xFF;
}  // namespace

using namespace com::mitsubishielectric::ahu::vehicleinfo::lib;
using namespace com::mitsubishielectric::ahu::vehicleinfo::common;

class SubscriptionHandlerTest : public Test {
protected:
    void SetUp() override
    {
        mSubscriptionHandler.reset(new SubscriptionHandler(
            mRequestIdGeneratorMock, mSubscriptionResponseMock, mSubscriptionRequestSenderMock));
    }

    void TearDown() override { mSubscriptionHandler.reset(nullptr); }

    void setUpSubscriptionTest()
    {
        ON_CALL(mRequestIdGeneratorMock, allocateRequestId()).WillByDefault(Return(mRequestId));
        ON_CALL(mSubscriptionResponseMock, getResult(mRequestId))
            .WillByDefault(Return(mPositive_status));

        EXPECT_CALL(mRequestIdGeneratorMock, allocateRequestId()).Times(1);
        EXPECT_CALL(mSubscriptionResponseMock, initResult(mRequestId)).Times(1);
        EXPECT_CALL(mSubscriptionResponseMock, getResult(mRequestId)).Times(1);
    }

    int mRequestId{100};
    const std::string mName{"some name"};
    SubscriptionResponseStatus mPositive_status{SubscriptionResponseStatus::OK};

    IRequestIdGeneratorMock mRequestIdGeneratorMock;
    ISubscriptionResponseMock mSubscriptionResponseMock;
    ISubscriptionRequestSenderMock mSubscriptionRequestSenderMock;

    std::unique_ptr<ISubscriptionManager> mSubscriptionHandler;
};

TEST_F(SubscriptionHandlerTest, subscribe)
{
    setUpSubscriptionTest();

    // Checks
    EXPECT_CALL(mSubscriptionRequestSenderMock,
                sendSubscribe(mRequestId, mName, ParamType::TYPE_RAW))
        .Times(1);

    // Actions
    auto result_RAW = mSubscriptionHandler->subscribe(mName);
    ASSERT_EQ(result_RAW, mPositive_status);
}

TEST_F(SubscriptionHandlerTest, subscribeInt)
{
    setUpSubscriptionTest();

    EXPECT_CALL(mSubscriptionRequestSenderMock,
                sendSubscribe(mRequestId, mName, ParamType::TYPE_INT))
        .Times(1);

    // Actions
    auto result_INT = mSubscriptionHandler->subscribeInt(mName);
    ASSERT_EQ(result_INT, mPositive_status);
}

TEST_F(SubscriptionHandlerTest, subscribeInt64)
{
    setUpSubscriptionTest();

    EXPECT_CALL(mSubscriptionRequestSenderMock,
                sendSubscribe(mRequestId, mName, ParamType::TYPE_INT64))
        .Times(1);

    // Actions
    auto result_INT64 = mSubscriptionHandler->subscribeInt64(mName);
    ASSERT_EQ(result_INT64, mPositive_status);
}

TEST_F(SubscriptionHandlerTest, subscribeFloat)
{
    setUpSubscriptionTest();

    EXPECT_CALL(mSubscriptionRequestSenderMock,
                sendSubscribe(mRequestId, mName, ParamType::TYPE_FLOAT))
        .Times(1);

    // Actions
    auto result_FLOAT = mSubscriptionHandler->subscribeFloat(mName);
    ASSERT_EQ(result_FLOAT, mPositive_status);
}

TEST_F(SubscriptionHandlerTest, subscribeWithKeySizeEmpty)
{
    // SetUp
    const std::string name;
    constexpr auto invalid_status = SubscriptionResponseStatus::INVALID_KEY_SIZE;

    // Checks
    EXPECT_CALL(mRequestIdGeneratorMock, allocateRequestId()).Times(0);
    EXPECT_CALL(mSubscriptionResponseMock, initResult(_)).Times(0);
    EXPECT_CALL(mSubscriptionRequestSenderMock, sendSubscribe(_, _, _)).Times(0);
    EXPECT_CALL(mSubscriptionResponseMock, getResult(_)).Times(0);

    // Actions
    auto result_RAW = mSubscriptionHandler->subscribe(name);
    auto result_INT = mSubscriptionHandler->subscribeInt(name);
    auto result_FLOAT = mSubscriptionHandler->subscribeFloat(name);
    ASSERT_EQ(result_RAW, invalid_status);
    ASSERT_EQ(result_INT, invalid_status);
    ASSERT_EQ(result_FLOAT, invalid_status);
}

TEST_F(SubscriptionHandlerTest, subscribeWithKeySizeOverflow)
{
    // SetUp
    std::string name;
    for (size_t i = 0; i < MAX_KEY_SIZE + 1; ++i) {
        name.push_back(' ');
    }

    constexpr auto invalid_status = SubscriptionResponseStatus::INVALID_KEY_SIZE;

    // Checks
    EXPECT_CALL(mRequestIdGeneratorMock, allocateRequestId()).Times(0);
    EXPECT_CALL(mSubscriptionResponseMock, initResult(_)).Times(0);
    EXPECT_CALL(mSubscriptionRequestSenderMock, sendSubscribe(_, _, _)).Times(0);
    EXPECT_CALL(mSubscriptionResponseMock, getResult(_)).Times(0);

    // Actions
    auto result_RAW = mSubscriptionHandler->subscribe(name);
    auto result_INT = mSubscriptionHandler->subscribeInt(name);
    auto result_FLOAT = mSubscriptionHandler->subscribeFloat(name);
    ASSERT_EQ(result_RAW, invalid_status);
    ASSERT_EQ(result_INT, invalid_status);
    ASSERT_EQ(result_FLOAT, invalid_status);
}

TEST_F(SubscriptionHandlerTest, unsubscribe)
{
    setUpSubscriptionTest();

    EXPECT_CALL(mSubscriptionRequestSenderMock,
                sendUnsubscribe(mRequestId, mName, ParamType::TYPE_RAW))
        .Times(1);

    // Actions
    auto result_RAW = mSubscriptionHandler->unsubscribe(mName);
    ASSERT_EQ(result_RAW, mPositive_status);
}

TEST_F(SubscriptionHandlerTest, unsubscribeInt)
{
    setUpSubscriptionTest();

    EXPECT_CALL(mSubscriptionRequestSenderMock,
                sendUnsubscribe(mRequestId, mName, ParamType::TYPE_INT))
        .Times(1);

    // Actions
    auto result_INT = mSubscriptionHandler->unsubscribeInt(mName);
    ASSERT_EQ(result_INT, mPositive_status);
}

TEST_F(SubscriptionHandlerTest, unsubscribeInt64)
{
    setUpSubscriptionTest();

    EXPECT_CALL(mSubscriptionRequestSenderMock,
                sendUnsubscribe(mRequestId, mName, ParamType::TYPE_INT64))
        .Times(1);

    // Actions
    auto result_INT64 = mSubscriptionHandler->unsubscribeInt64(mName);
    ASSERT_EQ(result_INT64, mPositive_status);
}

TEST_F(SubscriptionHandlerTest, unsubscribeFloat)
{
    setUpSubscriptionTest();

    EXPECT_CALL(mSubscriptionRequestSenderMock,
                sendUnsubscribe(mRequestId, mName, ParamType::TYPE_FLOAT))
        .Times(1);

    // Actions
    auto result_FLOAT = mSubscriptionHandler->unsubscribeFloat(mName);
    ASSERT_EQ(result_FLOAT, mPositive_status);
}

TEST_F(SubscriptionHandlerTest, unsubscribeWithKeySizeEmpty)
{
    // SetUp
    const std::string name;
    constexpr auto invalid_status = SubscriptionResponseStatus::INVALID_KEY_SIZE;

    // Checks
    EXPECT_CALL(mRequestIdGeneratorMock, allocateRequestId()).Times(0);
    EXPECT_CALL(mSubscriptionResponseMock, initResult(_)).Times(0);
    EXPECT_CALL(mSubscriptionRequestSenderMock, sendSubscribe(_, _, _)).Times(0);
    EXPECT_CALL(mSubscriptionResponseMock, getResult(_)).Times(0);

    // Actions
    auto result_RAW = mSubscriptionHandler->unsubscribe(name);
    auto result_INT = mSubscriptionHandler->unsubscribeInt(name);
    auto result_FLOAT = mSubscriptionHandler->unsubscribeFloat(name);
    ASSERT_EQ(result_RAW, invalid_status);
    ASSERT_EQ(result_INT, invalid_status);
    ASSERT_EQ(result_FLOAT, invalid_status);
}

TEST_F(SubscriptionHandlerTest, unsubscribeWithKeySizeOverflow)
{
    // SetUp
    std::string name;
    for (size_t i = 0; i < MAX_KEY_SIZE + 1; ++i) {
        name.push_back(' ');
    }

    constexpr auto invalid_status = SubscriptionResponseStatus::INVALID_KEY_SIZE;

    // Checks
    EXPECT_CALL(mRequestIdGeneratorMock, allocateRequestId()).Times(0);
    EXPECT_CALL(mSubscriptionResponseMock, initResult(_)).Times(0);
    EXPECT_CALL(mSubscriptionRequestSenderMock, sendSubscribe(_, _, _)).Times(0);
    EXPECT_CALL(mSubscriptionResponseMock, getResult(_)).Times(0);

    // Actions
    auto result_RAW = mSubscriptionHandler->unsubscribe(name);
    auto result_INT = mSubscriptionHandler->unsubscribeInt(name);
    auto result_FLOAT = mSubscriptionHandler->unsubscribeFloat(name);
    ASSERT_EQ(result_RAW, invalid_status);
    ASSERT_EQ(result_INT, invalid_status);
    ASSERT_EQ(result_FLOAT, invalid_status);
}
