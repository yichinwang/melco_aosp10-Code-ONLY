/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include "MockIChangeNotificationSender.h"
#include "MockIClientSubscription.h"
#include "MockIVidDataConvertor.h"
#include <CyclicNotificatorSender.h>
#include <ParamType.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Return;

class CyclicNotificatorSenderTest : public ::testing::Test {
public:
    CyclicNotificatorSenderTest()
        : mCyclicNotificatorSender(mMockIChangeNotificationSender,
                                   mMockIClientSubscription,
                                   mMockIVidDataConvertor)
        , givenKey("qwerty")
        , givenData{1, 1, 1, 1, 1}
        , paramType(common::ParamType::TYPE_RAW)
        , givenSubscribers{{1, paramType}, {2, paramType}, {2, paramType},
                           {3, paramType}, {3, paramType}, {3, paramType}}
        , givenCyclicNotification{givenKey, givenData, paramType}
    {
    }

    MockIChangeNotificationSender mMockIChangeNotificationSender;
    MockIClientSubscription mMockIClientSubscription;
    NiceMock<MockIVidDataConvertor> mMockIVidDataConvertor;
    CyclicNotificatorSender mCyclicNotificatorSender;

    const std::string givenKey;
    const std::vector<uint8_t> givenData;
    const common::ParamType paramType;
    const std::vector<SubscriptionInfo> givenSubscribers;
    const common::CyclicNotification givenCyclicNotification;
};

TEST_F(CyclicNotificatorSenderTest, trigger_all_destructors_for_different_memory_types)
{
    auto cyclicNotificatorSender{std::make_unique<CyclicNotificatorSender>(
        mMockIChangeNotificationSender, mMockIClientSubscription, mMockIVidDataConvertor)};
}

/**
 * Verifies that the function sendChange() calls the function getSubscribersList()
 * of the interface IClientSubscription.
 */
TEST_F(CyclicNotificatorSenderTest, sendChange_calls_getSubscribersList_of_IClientSubscription)
{
    // Expectation
    EXPECT_CALL(mMockIClientSubscription, getSubscribersList(givenKey)).Times(1);

    // Action
    mCyclicNotificatorSender.sendChange(givenKey, givenData);
}

/**
 * Verifies that the function sendChange() calls the function convert()
 * of the interface IVidDataConvertor.
 */
TEST_F(CyclicNotificatorSenderTest, sendChange_calls_convert_of_IVidDataConvertor)
{
    // Arrangements
    ON_CALL(mMockIClientSubscription, getSubscribersList(givenKey))
        .WillByDefault(Return(givenSubscribers));

    // Expectation
    EXPECT_CALL(mMockIVidDataConvertor, convert(_, _, _)).Times(6);

    // Action
    mCyclicNotificatorSender.sendChange(givenKey, givenData);
}

/**
 * Verifies that the function sendChange() calls the function sendNotification()
 * of the interface IChangeNotificationSender for each subscriber
 * from the subscriber list.
 */
TEST_F(CyclicNotificatorSenderTest,
       sendChange_calls_sendNotification_of_IChangeNotificationSender_for_each_subscriber)
{
    // Arrangements
    ON_CALL(mMockIClientSubscription, getSubscribersList(givenKey))
        .WillByDefault(Return(givenSubscribers));
    ON_CALL(mMockIVidDataConvertor, convert(_, _, _)).WillByDefault(Return(givenData));

    // Expectation
    EXPECT_CALL(mMockIChangeNotificationSender, sendNotification(1, givenCyclicNotification))
        .Times(1);
    EXPECT_CALL(mMockIChangeNotificationSender, sendNotification(2, givenCyclicNotification))
        .Times(2);
    EXPECT_CALL(mMockIChangeNotificationSender, sendNotification(3, givenCyclicNotification))
        .Times(3);

    // Action
    mCyclicNotificatorSender.sendChange(givenKey, givenData);
}

/**
 * Verifies that no call happens when subscriber list is empty.
 */
TEST_F(CyclicNotificatorSenderTest, empty_subscriber_list)
{
    // Arrangements
    std::vector<SubscriptionInfo> noSubscribers;
    ON_CALL(mMockIClientSubscription, getSubscribersList(givenKey))
        .WillByDefault(Return(noSubscribers));

    // Expectation
    EXPECT_CALL(mMockIVidDataConvertor, convert(_, _, _)).Times(0);
    EXPECT_CALL(mMockIChangeNotificationSender, sendNotification(_, _)).Times(0);

    // Action
    mCyclicNotificatorSender.sendChange(givenKey, givenData);
}

/**
 * Verifies that no call happens when data is empty after convertation.
 */
TEST_F(CyclicNotificatorSenderTest, no_Data_after_convertation)
{
    // Arrangements
    std::vector<uint8_t> noData;
    ON_CALL(mMockIClientSubscription, getSubscribersList(givenKey))
        .WillByDefault(Return(givenSubscribers));
    ON_CALL(mMockIVidDataConvertor, convert(_, _, _)).WillByDefault(Return(noData));

    // Expectation
    EXPECT_CALL(mMockIChangeNotificationSender, sendNotification(_, _)).Times(0);

    // Action
    mCyclicNotificatorSender.sendChange(givenKey, givenData);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
