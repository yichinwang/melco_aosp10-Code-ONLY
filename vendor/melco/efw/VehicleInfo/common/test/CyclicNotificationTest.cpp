/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <CyclicNotification.h>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::vehicleinfo::common;

using namespace ::testing;

TEST(CyclicNotificationTest, serializeDeserialize)
{
    const CyclicNotification cn{.mName = "KEY_NAME",
                                .mData = {0x3f, 0x54, 0x11, 0x54, 0xff},
                                .mType = ParamType::TYPE_FLOAT};

    const auto rawNotification = serialize(cn);

    CyclicNotification out;
    const auto size = deserialize(rawNotification, out);

    const auto outSize = sizeof(decltype(out.mData)::value_type) * out.mData.size() +
                         out.mName.length() + sizeof(out.mType);

    ASSERT_EQ(size, outSize);
    ASSERT_EQ(cn.mName, out.mName);
    ASSERT_EQ(cn.mType, out.mType);
    ASSERT_THAT(cn.mData, ContainerEq(out.mData));
}
