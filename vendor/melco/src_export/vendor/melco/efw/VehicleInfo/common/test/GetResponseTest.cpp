/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <GetResponse.h>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::vehicleinfo::common;

using namespace ::testing;

TEST(GetResponseTest, serializeDeserialize)
{
    const GetResponse gr{
        .mRequest = 143324,
        .mStatus = GetResponseStatus::KEY_NOT_FOUND,
        .mData = {0x3f, 0x54, 0x11, 0x54, 0xff},
        .mType = ParamType::TYPE_FLOAT,
    };

    const auto rawNotification = serialize(gr);

    GetResponse out;
    const auto size = deserialize(rawNotification, out);

    const auto outSize = sizeof(out.mRequest) +
                         sizeof(decltype(out.mData)::value_type) * out.mData.size() +
                         sizeof(out.mStatus) + sizeof(out.mType);

    ASSERT_EQ(size, outSize);
    ASSERT_EQ(gr.mStatus, out.mStatus);
    ASSERT_EQ(gr.mRequest, out.mRequest);
    ASSERT_EQ(gr.mType, out.mType);
    ASSERT_THAT(gr.mData, ContainerEq(out.mData));
}
