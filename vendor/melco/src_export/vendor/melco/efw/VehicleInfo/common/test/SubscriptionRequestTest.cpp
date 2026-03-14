/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <SubscriptionRequest.h>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::vehicleinfo::common;

using namespace ::testing;

TEST(SubscriptionRequestTest, serializeDeserialize)
{
    const SubscriptionRequest sr{
        .mRequestId = 143324,
        .mKey = "KEY_NAME",
        .mType = ParamType::TYPE_RAW,
    };

    const auto rawRequest = serialize(sr);

    SubscriptionRequest out;
    const auto size = deserialize(rawRequest, out);

    const auto outSize = sizeof(out.mRequestId) + out.mKey.length() + sizeof(out.mType);

    ASSERT_EQ(size, outSize);
    ASSERT_EQ(sr.mRequestId, out.mRequestId);
    ASSERT_EQ(sr.mKey, out.mKey);
    ASSERT_EQ(sr.mType, out.mType);
}
