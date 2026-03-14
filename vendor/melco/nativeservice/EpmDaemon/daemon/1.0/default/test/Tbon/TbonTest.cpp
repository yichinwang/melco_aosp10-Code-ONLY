/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Tbon.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

static constexpr uint16_t CRC_SEED = 0xABBA;

static uint16_t calculateCcitt16(std::vector<uint8_t>::const_iterator begin,
                                 std::vector<uint8_t>::const_iterator end)
{
    uint16_t calculatedCrcValue = CRC_SEED;

    for (auto it = begin; it != end; it++) {
        uint8_t highByte = (uint8_t)(calculatedCrcValue >> 8);
        uint8_t lowByte = (uint8_t)(calculatedCrcValue & 0x00FF);

        uint8_t value = *it;
        value = (value ^ lowByte) & 0xFF;
        value = (value ^ ((value << 4) & 0xF0)) & 0xFF;
        lowByte = (highByte ^ ((value << 3) & 0xFC) ^ ((value >> 4) & 0xF)) & 0xFF;
        highByte = (value ^ ((value >> 5) & 0x7)) & 0xFF;
        calculatedCrcValue = ((highByte << 8) & 0xFF00) | (lowByte & 0xFF);
    }

    return calculatedCrcValue;
}

TEST(TbonTest, fromRootObject_empty_vector_passed)
{
    const std::vector<uint8_t> data{};

    EXPECT_EQ(fromRootObject(data).size(), static_cast<size_t>(0));
}

TEST(TbonTest, fromRootObject_expected_and_actual_size_differ)
{
    const std::vector<uint8_t> data{
        0x01,
        0x00,  // [0] and [1] reserved for Format field
        0xFF,
        0xFF,  // [2] and [3] contain 2-byte value of expected size
        0xAA, 0xAA,
        0xAA,  // [4], [5], [6] - data
        0xEE,
        0xEE,  // last 2 bytes reserved for checksum
    };

    EXPECT_EQ(fromRootObject(data).size(), static_cast<size_t>(0));
}

TEST(TbonTest, fromRootObject_format_tlv_not_secured)
{
    const std::vector<uint8_t> data{
        0x00,
        0x00,  // [0] and [1] reserved for Format field.
        0x05,
        0x00,  // [2] and [3] contain 2-byte value of expected size
        0xAA, 0xAA,
        0xAA,  // [4], [5], [6] - data
        0xEE,
        0xEE,  // last 2 bytes reserved for checksum
    };

    // Should be empty response not secured TLV format is treated as invalid
    EXPECT_EQ(fromRootObject(data).size(), static_cast<size_t>(0));
}

TEST(TbonTest, fromRootObject_format_tlv_invalid)
{
    const std::vector<uint8_t> data{
        0xFF,
        0xFF,  // [0] and [1] reserved for Format field.
        0x05,
        0x00,  // [2] and [3] contain 2-byte value of expected size
        0xAA, 0xAA,
        0xAA,  // [4], [5], [6] - data
        0xEE,
        0xEE,  // last 2 bytes reserved for checksum
    };

    EXPECT_EQ(fromRootObject(data).size(), static_cast<size_t>(0));
}

TEST(TbonTest, fromRootObject_checksum_mismatch)
{
    const std::vector<uint8_t> data{
        0x01,
        0x00,  // [0] and [1] reserved for Format field.
        0x05,
        0x00,  // [2] and [3] contain 2-byte value of expected size
        0xAA, 0xAA,
        0xAA,  // [4], [5], [6] - data
        0xEE,
        0xEE,  // last 2 bytes reserved for checksum
    };

    EXPECT_EQ(fromRootObject(data).size(), static_cast<size_t>(0));
}

TEST(TbonTest, fromRootObject_valid_object_received)
{
    std::vector<uint8_t> data{
        0x01,
        0x00,  // [0] and [1] reserved for Format field.
        0x05,
        0x00,  // [2] and [3] contain 2-byte value of expected size
        0xAA, 0xAA,
        0xAA,  // [4], [5], [6] - data
    };
    const auto checksum = calculateCcitt16(std::cbegin(data), std::cend(data));
    const auto checksumPtr = reinterpret_cast<const uint8_t*>(&checksum);
    data.insert(std::cend(data), checksumPtr, checksumPtr + 2);

    EXPECT_EQ(fromRootObject(data),
              std::vector<uint8_t>(std::cbegin(data) + 4, std::cend(data) - 2));
}

TEST(TbonTest, fromRootObjects_invalid_object_size)
{
    const std::vector<uint8_t> data{};

    EXPECT_EQ(fromRootObjects(std::begin(data), std::end(data)).size(), static_cast<size_t>(0));
}

TEST(TbonTest, fromRootObjects_invalid_expectedDistance)
{
    const std::vector<uint8_t> data{
        0x01,
        0x00,  // [0] and [1] reserved for Format field.
        0xFF,
        0x00,  // [2] and [3] contain 2-byte value of expected size
        0xAA, 0xAA,
        0xAA,  // [4], [5], [6] - data
        0xEE,
        0xEE,  // last 2 bytes reserved for checksum
    };

    EXPECT_EQ(fromRootObjects(std::begin(data), std::end(data)).size(), static_cast<size_t>(0));
}

TEST(TbonTest, fromRootObjects_valid_data)
{
    std::vector<uint8_t> data{
        0x01,
        0x00,  // [0] and [1] reserved for Format field.
        0x05,
        0x00,  // [2] and [3] contain 2-byte value of expected size
        0xAA, 0xAA,
        0xAA,  // [4], [5], [6] - data
    };
    const auto checksum = calculateCcitt16(std::cbegin(data), std::cend(data));
    const auto checksumPtr = reinterpret_cast<const uint8_t*>(&checksum);
    data.insert(std::cend(data), checksumPtr, checksumPtr + 2);
    const std::vector<std::vector<uint8_t>> result{
        fromRootObject(data),
        fromRootObject(data),
    };
    // Duplicate existing valid object
    data.insert(std::cend(data), std::cbegin(data), std::cend(data));

    EXPECT_EQ(fromRootObjects(std::cbegin(data), std::cend(data)), result);
}

TEST(TbonTest, toRootObject)
{
    const std::vector<uint8_t> data{
        0xFF,
        0xAA,
        0xAB,
        0xC1,
    };

    EXPECT_EQ(fromRootObject(toRootObject(data)), data);
}

TEST(TbonTest, fromByteArray_dataExceedsEndOfArray)
{
    const std::vector<uint8_t> data{
        0xFF,
    };

    EXPECT_EQ(fromByteArray(data).size(), static_cast<size_t>(0));
}

TEST(TbonTest, fromByteArray_expected_size_actual_size_differ)
{
    const std::vector<uint8_t> data{
        0x00,
        0x01,  // [0] and [1] reserved for TbonParamType
        0x01,
        0x00,  // [2] and [3] reserved for expected data size
        0x01,  // data
        // Second object begins
        0x00,
        0x01,  // [0] and [1] reserved for TbonParamType
        0x01,
        0x00,  // [2] and [3] reserved for expected data size
        0x00,  // data
    };

    const std::vector<TbonParameter> expectedData{
        {TbonParamType::BOOL, {0x01}},
        {TbonParamType::BOOL, {0x00}},
    };

    EXPECT_EQ(fromByteArray(data), expectedData);
}

TEST(TbonTest, toByteArray)
{
    const std::vector<TbonParameter> data{
        {TbonParamType::UINT16, {0x01, 0x02}},
        {TbonParamType::UINT8, {0x01}},
    };

    EXPECT_EQ(fromByteArray(toByteArray(data)), data);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
