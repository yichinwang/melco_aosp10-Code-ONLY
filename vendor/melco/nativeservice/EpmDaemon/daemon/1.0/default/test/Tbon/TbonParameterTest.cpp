/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TbonParameter.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

TEST(TbonParameterTest, equalityOperatorCheckEqual)
{
    std::vector<uint8_t> data = {0x00, 0x00};

    TbonParameter t1(TbonParamType::BOOL, data);
    TbonParameter t2(TbonParamType::BOOL, data);

    EXPECT_TRUE(t1 == t2);
}

TEST(TbonParameterTest, equalityOperatorCheckNotEqual)
{
    std::vector<uint8_t> data = {0x00, 0x00};

    TbonParameter t1(TbonParamType::UINT8, data);
    TbonParameter t2(TbonParamType::BOOL, data);

    EXPECT_FALSE(t1 == t2);
}

TEST(TbonParameterTest, equalityOperatorCheckNotEqualDiffersData)
{
    std::vector<uint8_t> data1 = {0x00};
    std::vector<uint8_t> data2 = {0x01};

    TbonParameter t1(TbonParamType::UINT8, data1);
    TbonParameter t2(TbonParamType::UINT8, data2);

    EXPECT_FALSE(t1 == t2);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com