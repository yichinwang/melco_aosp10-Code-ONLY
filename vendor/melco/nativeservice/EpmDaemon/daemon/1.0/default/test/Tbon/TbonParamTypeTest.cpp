/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TbonParamType.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

TEST(TbonParamTypeTest, getSize)
{
    EXPECT_EQ(getSize(TbonParamType::BOOL), sizeof(bool));
    EXPECT_EQ(getSize(TbonParamType::UINT8), sizeof(uint8_t));
    EXPECT_EQ(getSize(TbonParamType::UINT16), sizeof(uint16_t));
    EXPECT_EQ(getSize(TbonParamType::UINT32), sizeof(uint32_t));
    EXPECT_EQ(getSize(TbonParamType::UINT64), sizeof(uint64_t));
    EXPECT_EQ(getSize(TbonParamType::ENUM8), sizeof(uint8_t));
    EXPECT_EQ(getSize(TbonParamType::ENUM16), sizeof(uint16_t));
    EXPECT_EQ(getSize(static_cast<TbonParamType>(0xFF)), static_cast<size_t>(0));
}

TEST(TbonParamTypeTest, tbon_to_from_Bool)
{
    constexpr bool value{false};

    EXPECT_EQ(tbon_toBool(tbon_fromBool(value)), value);
}

TEST(TbonParamTypeTest, tbon_to_from_Uint8)
{
    constexpr uint8_t value = 0xAA;

    EXPECT_EQ(tbon_toUint8(tbon_fromUint8(value)), value);
}

TEST(TbonParamTypeTest, tbon_to_from_Uint16)
{
    constexpr uint16_t value = 0xABCD;

    EXPECT_EQ(tbon_toUint16(tbon_fromUint16(value)), value);
}

TEST(TbonParamTypeTest, tbon_to_from_Uint32)
{
    constexpr uint32_t value = 0xABCDABCD;

    EXPECT_EQ(tbon_toUint32(tbon_fromUint32(value)), value);
}

TEST(TbonParamTypeTest, tbon_to_from_Uint64)
{
    constexpr uint64_t value = 0xABCDABCDABCDABCD;

    EXPECT_EQ(tbon_toUint64(tbon_fromUint64(value)), value);
}

TEST(TbonParamTypeTest, tbon_to_from_String)
{
    const std::string data{"DATA"};

    EXPECT_EQ(tbon_toString(tbon_fromString(data)), data);
}

TEST(TbonParamTypeTest, tbon_to_from_StringArray)
{
    const std::vector<std::string> data{
        "DATA1",
        "DATA2",
    };

    EXPECT_EQ(tbon_toStringArray(tbon_fromStringArr(data)), data);
}

TEST(TbonParamTypeTest, tbon_to_from_Uint32Arr)
{
    const std::vector<uint32_t> data{
        0xAA,
        0xFF,
    };

    EXPECT_EQ(tbon_toUint32Arr(tbon_fromUint32Arr(data)), data);
}

TEST(TbonParamTypeTest, tbon_from_Enum8)
{
    constexpr uint8_t value = 0xAB;

    EXPECT_EQ(tbon_toUint8(tbon_fromEnum8(value)), value);
}

TEST(TbonParamTypeTest, tbon_from_Enum16)
{
    constexpr uint16_t value = 0xABCD;

    EXPECT_EQ(tbon_toUint16(tbon_fromEnum16(value)), value);
}
}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
