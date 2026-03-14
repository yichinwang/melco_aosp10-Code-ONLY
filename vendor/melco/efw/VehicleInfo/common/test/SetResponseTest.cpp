/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <SetResponse.h>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::vehicleinfo::common;

using namespace ::testing;

TEST(SetResponseTest, serializeDeserialize)
{
    const SetResponse sr{
        .mRequest = 143324,
        .mStatus = SetResponseStatus::KEY_NOT_FOUND,
        .mType = ParamType::TYPE_INT,
    };

    const auto rawResponse = serialize(sr);

    SetResponse out;
    const auto size = deserialize(rawResponse, out);

    const auto outSize = sizeof(out.mRequest) + sizeof(out.mStatus) + sizeof(out.mType);

    ASSERT_EQ(size, outSize);
    ASSERT_EQ(sr.mRequest, out.mRequest);
    ASSERT_EQ(sr.mStatus, out.mStatus);
    ASSERT_EQ(sr.mType, out.mType);
}
