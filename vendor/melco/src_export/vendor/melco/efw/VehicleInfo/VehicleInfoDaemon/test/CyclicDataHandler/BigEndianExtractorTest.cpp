/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BigEndianExtractor.h"
#include "MockCyclicParamExtractorCommon.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::_;
using ::testing::Return;
using ::testing::Test;

class BigEndianExtractorTest : public Test {
public:
    ~BigEndianExtractorTest();

protected:
    MockCyclicParamExtractorCommon mMockCyclicParamExtractorCommon;
    BigEndianExtractor mBigEndianExtractor{mMockCyclicParamExtractorCommon};
    std::vector<uint8_t> mTestData;

    const std::string mFrameParamConfigName{"TestConfig"};

    std::vector<uint8_t> getResultForFrame(const int size, const int start)
    {
        FrameParamConfig testConfig(mFrameParamConfigName, size, start, 0.0, 0.0,
                                    ByteOrder::BigEndian);

        return mBigEndianExtractor.extract(testConfig, mTestData);
    }
};

BigEndianExtractorTest::~BigEndianExtractorTest() {}

TEST_F(BigEndianExtractorTest, one_bit_extraction)
{
    mTestData = {0xFFu};
    auto result = getResultForFrame(1, 5);

    EXPECT_EQ(1u, result[0]);
}

TEST_F(BigEndianExtractorTest, one_bit_extraction_random_place)
{
    mTestData = {0x00u, 0x00u, 0x80u};
    auto result = getResultForFrame(1, 23);

    EXPECT_EQ(1u, result[0]);
}

TEST_F(BigEndianExtractorTest, several_bit_random_place)
{
    mTestData = {0x00u, 0x07u, 0x00u};
    auto result = getResultForFrame(3, 8);

    EXPECT_EQ(7u, result[0]);
}

TEST_F(BigEndianExtractorTest, more_than_byte_start_from_beginning)
{
    mTestData = {0x00u, 0xFFu, 0x03u};
    auto result = getResultForFrame(10, 8);

    EXPECT_EQ(0xFFu, result[0]);
    EXPECT_EQ(0x00u, result[1]);
}

TEST_F(BigEndianExtractorTest, more_than_byte_start_from_beginning_filled_with_ones)
{
    mTestData = {0xFFu, 0xFFu, 0xFFu};
    auto result = getResultForFrame(10, 8);

    EXPECT_EQ(0xFFu, result[0]);
    EXPECT_EQ(0x03u, result[1]);
}

TEST_F(BigEndianExtractorTest, three_bits_spread_between_different_bytes)
{
    mTestData = {0x80u, 0x03u, 0x00u};
    auto result = getResultForFrame(5, 22);

    EXPECT_EQ(0xCu, result[0]);
}

TEST_F(BigEndianExtractorTest, three_bits_spread_all_ones)
{
    mTestData = {0xFFu, 0xFFu, 0xFFu};
    auto result = getResultForFrame(3, 8);

    EXPECT_EQ(7u, result[0]);
}

TEST_F(BigEndianExtractorTest, spread_between_three_bytes)
{
    mTestData = {0x80u, 0xFFu, 0x07u};
    auto result = getResultForFrame(12, 23);

    EXPECT_EQ(0xFEu, result[0]);
    EXPECT_EQ(0x1u, result[1]);
}

TEST_F(BigEndianExtractorTest, spread_between_three_bytes_all_ones)
{
    mTestData = {0xFFu, 0xFFu, 0xFFu};
    auto result = getResultForFrame(12, 21);

    EXPECT_EQ(255u, result[0]);
    EXPECT_EQ(15u, result[1]);
}

TEST_F(BigEndianExtractorTest, four_bytes_different_values)
{
    mTestData = {0x11u, 0x22u, 0x33u, 0x44u, 0x00u, 0x00u, 0x00u, 0x00u};
    auto result = getResultForFrame(32, 32);

    EXPECT_EQ(0x00u, result[0]);
    EXPECT_EQ(0x44u, result[1]);
    EXPECT_EQ(0x33u, result[2]);
    EXPECT_EQ(0x22u, result[3]);
}

TEST_F(BigEndianExtractorTest, test_with_invalid_config_must_return_value_and_put_warn_msg_to_logs)
{
    mTestData = {0x11u};

    ON_CALL(mMockCyclicParamExtractorCommon, getSizeTillEndOfByte(_, _)).WillByDefault(Return(1));

    auto result = getResultForFrame(3, 7);

    EXPECT_EQ(0x00u, result[0]);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
