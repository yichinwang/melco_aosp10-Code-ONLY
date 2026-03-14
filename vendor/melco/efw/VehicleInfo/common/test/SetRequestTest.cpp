/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <SetRequest.h>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::vehicleinfo::common;

using namespace ::testing;

TEST(SetRequestTest, serializeDeserialize)
{
    const SetRequest sr{
        .mRequestId = 143324,
        .mKey = "KEY_NAME",
        .mValue = {0xff, 0x11, 0x23, 0x42, 0x13, 0x0f},
        .mType = ParamType::TYPE_INT,
    };

    const auto rawRequest = serialize(sr);

    SetRequest out;
    const auto size = deserialize(rawRequest, out);

    const auto outSize = sizeof(out.mRequestId) + out.mKey.length() + sizeof(out.mType) +
                         sizeof(decltype(out.mValue)::value_type) * out.mValue.size();

    ASSERT_EQ(size, outSize);
    ASSERT_EQ(sr.mRequestId, out.mRequestId);
    ASSERT_EQ(sr.mKey, out.mKey);
    ASSERT_EQ(sr.mType, out.mType);
    ASSERT_THAT(sr.mValue, ContainerEq(out.mValue));
}
