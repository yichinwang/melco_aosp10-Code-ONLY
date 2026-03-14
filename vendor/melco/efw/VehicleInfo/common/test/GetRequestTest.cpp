/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <GetRequest.h>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::vehicleinfo::common;

using namespace ::testing;

TEST(GetRequestTest, serializeDeserialize)
{
    const GetRequest gr{
        .mRequestId = 143324,
        .mKey = "KEY_NAME",
        .mType = ParamType::TYPE_INT,
    };

    const auto rawRequest = serialize(gr);

    GetRequest out;
    const auto size = deserialize(rawRequest, out);

    const auto outSize = sizeof(out.mRequestId) + out.mKey.length() + sizeof(out.mType);

    ASSERT_EQ(size, outSize);
    ASSERT_EQ(gr.mRequestId, out.mRequestId);
    ASSERT_EQ(gr.mKey, out.mKey);
    ASSERT_EQ(gr.mType, out.mType);
}
