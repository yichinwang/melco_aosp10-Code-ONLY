/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <SubscriberRegistry.h>

#include <gtest/gtest.h>
#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace ::testing;
using namespace std;

static void ASSERT_SUBSCR_INFO_EQ(const SubscriptionInfo& lhs, const SubscriptionInfo& rhs)
{
    ASSERT_EQ(lhs.mClientId, rhs.mClientId);
    ASSERT_EQ(lhs.mParamType, rhs.mParamType);
}

class SubscriberRegistryTest : public Test {
public:
    SubscriberRegistryTest()
    {
        mTestKeys.push_back("some_test_key_5");
        mTestKeys.push_back("some_test_key_4");
        mTestKeys.push_back("some_test_key_3");
        mTestKeys.push_back("some_test_key_2");
        mTestKeys.push_back("some_test_key_1");

        mTestParams.push_back(common::ParamType::TYPE_INT);
        mTestParams.push_back(common::ParamType::TYPE_FLOAT);
        mTestParams.push_back(common::ParamType::TYPE_RAW);
        mTestParams.push_back(common::ParamType::TYPE_INT);
        mTestParams.push_back(common::ParamType::TYPE_FLOAT);
    }

    const int mTestId = 1;
    const std::string mTestKey = "some_test_key_1";
    const std::string mOtherTestKey = "some_test_key_2";
    const common::ParamType mTestParamType = common::ParamType::TYPE_INT;
    const SubscriptionInfo mTestInfo{mTestId, mTestParamType};

    vector<const char*> mTestKeys;
    vector<common::ParamType> mTestParams;

    SubscriberRegistry mSubscriberRegistry;
};

TEST_F(SubscriberRegistryTest, trigger_all_destructors_for_different_memory_types)
{
    auto subscriberRegistry{std::make_unique<SubscriberRegistry>()};
}

TEST_F(SubscriberRegistryTest, must_do_nothing_when_receive_the_same_info_on_subscribe)
{
    mSubscriberRegistry.subscribe(mTestId, mTestKey, mTestParamType);
    mSubscriberRegistry.subscribe(mTestId, mTestKey, mTestParamType);

    auto resultVector = mSubscriberRegistry.getSubscribersList(mTestKey);
    constexpr size_t expectedVectorSize = 1;
    ASSERT_EQ(resultVector.size(), expectedVectorSize);
}

TEST_F(SubscriberRegistryTest, getSubscribersListEmpty)
{
    const char* key = "some_test_key";
    const auto vec = mSubscriberRegistry.getSubscribersList(key);

    ASSERT_TRUE(vec.empty());
}

TEST_F(SubscriberRegistryTest, getSubscribersListNotEmpty)
{
    for (int i = 0; i <= static_cast<int>(mTestKeys.size()); ++i) {
        for (int j = 0; j < i; ++j) {
            mSubscriberRegistry.subscribe(j * 5, mTestKeys[i - 1], mTestParams[i - 1]);
        }
    }

    for (int i = 0; i < static_cast<int>(mTestKeys.size()); ++i) {
        auto vec = mSubscriberRegistry.getSubscribersList(mTestKeys[i]);
        ASSERT_EQ(vec.size(), static_cast<unsigned long>(i + 1));
        for (int k = 0; k < static_cast<int>(vec.size()); ++k) {
            ASSERT_EQ(vec.at(k).mClientId / 5, k);
        }
    }
}

TEST_F(SubscriberRegistryTest, cleanAllSubscription)
{
    for (int i = 0; i <= static_cast<int>(mTestKeys.size()); ++i) {
        for (int j = 0; j < i; ++j) {
            mSubscriberRegistry.subscribe(j * 5, mTestKeys[i - 1], mTestParams[i - 1]);
        }
    }
    mSubscriberRegistry.cleanAllSubscription(5);
    for (int i = 0; i < static_cast<int>(mTestKeys.size()); ++i) {
        auto vec = mSubscriberRegistry.getSubscribersList(mTestKeys[i]);
        for (int k = 0; k < static_cast<int>(vec.size()); ++k) {
            ASSERT_NE(vec.at(k).mClientId, 5);
        }
    }
}

TEST_F(SubscriberRegistryTest, unsubscribe)
{
    for (int i = 0; i <= static_cast<int>(mTestKeys.size()); ++i) {
        for (int j = 0; j < i; ++j) {
            mSubscriberRegistry.subscribe(j * 5, mTestKeys[i - 1], mTestParams[i - 1]);
        }
    }
    mSubscriberRegistry.unsubscribe(0, "some_test_key_3", common::ParamType::TYPE_RAW);
    for (int i = 0; i < static_cast<int>(mTestKeys.size()); ++i) {
        auto vec = mSubscriberRegistry.getSubscribersList(mTestKeys[i]);
        for (int k = 0; k < static_cast<int>(vec.size()); ++k) {
            if (strcmp(mTestKeys[i], "some_test_key_3") == 0) {
                ASSERT_NE(vec.at(k).mClientId, 0);
            }
            else {
                ASSERT_EQ(vec.at(k).mClientId / 5, k);
            }
        }
    }
}

TEST_F(SubscriberRegistryTest, must_do_nothing_on_unsubscribe_method_if_there_are_no_subscription)
{
    mSubscriberRegistry.unsubscribe(mTestId, mTestKey, mTestParamType);

    const auto vec = mSubscriberRegistry.getSubscribersList(mTestKey);
    ASSERT_TRUE(vec.empty());
}

TEST_F(SubscriberRegistryTest, must_do_nothing_on_unsubscribe_method_if_key_does_not_exist)
{
    mSubscriberRegistry.subscribe(mTestId, mTestKey, mTestParamType);
    mSubscriberRegistry.unsubscribe(mTestId, mOtherTestKey, mTestParamType);

    auto vec = mSubscriberRegistry.getSubscribersList(mTestKey);
    const size_t expectedSize = 1;
    ASSERT_EQ(vec.size(), expectedSize);
    ASSERT_SUBSCR_INFO_EQ(vec.at(0), mTestInfo);

    const auto otherVec = mSubscriberRegistry.getSubscribersList(mOtherTestKey);
    ASSERT_TRUE(otherVec.empty());
}

TEST_F(SubscriberRegistryTest, must_do_nut_unsubscribe_if_received_other_subsctiption_info)
{
    const int otherId = 2;
    const common::ParamType otherParamType = common::ParamType::TYPE_FLOAT;
    const SubscriptionInfo otherTestInfo{otherId, otherParamType};

    mSubscriberRegistry.subscribe(mTestId, mTestKey, mTestParamType);
    mSubscriberRegistry.unsubscribe(otherId, mTestKey, otherParamType);

    auto vec = mSubscriberRegistry.getSubscribersList(mTestKey);
    const size_t expectedSize = 1;
    ASSERT_EQ(vec.size(), expectedSize);
    ASSERT_SUBSCR_INFO_EQ(vec.at(0), mTestInfo);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
