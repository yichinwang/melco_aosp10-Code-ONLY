/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <SubscriptionResponse.h>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::vehicleinfo::common;

using namespace ::testing;

TEST(SubscriptionResponseTest, serializeDeserialize)
{
    const SubscriptionResponse sr{
        .mRequestId = 143324,
        .mStatus = SubscriptionResponseStatus::KEY_NOT_FOUND,
        .mType = ParamType::TYPE_FLOAT,
    };

    const auto rawResponse = serialize(sr);

    SubscriptionResponse out;
    const auto size = deserialize(rawResponse, out);

    const auto outSize = sizeof(out.mRequestId) + sizeof(out.mStatus) + sizeof(out.mType);

    ASSERT_EQ(size, outSize);
    ASSERT_EQ(sr.mRequestId, out.mRequestId);
    ASSERT_EQ(sr.mStatus, out.mStatus);
    ASSERT_EQ(sr.mType, out.mType);
}
