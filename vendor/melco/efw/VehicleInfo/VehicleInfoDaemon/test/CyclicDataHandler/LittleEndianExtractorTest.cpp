/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LittleEndianExtractor.h"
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

class LittleEndianExtractorTest : public Test {
public:
    ~LittleEndianExtractorTest();

protected:
    MockCyclicParamExtractorCommon mMockCyclicParamExtractorCommon;
    LittleEndianExtractor mLittleEndianExtractor{mMockCyclicParamExtractorCommon};
    std::vector<uint8_t> mTestData;

    const std::string mFrameParamConfigName{"TestConfig"};

    std::vector<uint8_t> getResultForFrame(const int size, const int start)
    {
        FrameParamConfig testConfig(mFrameParamConfigName, size, start, 0.0, 0.0,
                                    ByteOrder::LittleEndian);

        return mLittleEndianExtractor.extract(testConfig, mTestData);
    }
};

LittleEndianExtractorTest::~LittleEndianExtractorTest() {}

TEST_F(LittleEndianExtractorTest, one_bit_extraction)
{
    mTestData = {0xFFu};
    auto result = getResultForFrame(1, 5);

    EXPECT_EQ(1u, result[0]);
}

TEST_F(LittleEndianExtractorTest, one_bit_extraction_random_place)
{
    mTestData = {0x00u, 0x00u, 0x80u};
    auto result = getResultForFrame(1, 23);

    EXPECT_EQ(1u, result[0]);
}

TEST_F(LittleEndianExtractorTest, several_bit_random_place)
{
    mTestData = {0x80u, 0x03u};
    auto result = getResultForFrame(4, 6);

    EXPECT_EQ(0x0Eu, result[0]);
}

TEST_F(LittleEndianExtractorTest, more_than_byte_start_from_beginning)
{
    mTestData = {0x53u, 0xDBu, 0x12u};
    auto result = getResultForFrame(10, 8);

    EXPECT_EQ(0xDBu, result[0]);
    EXPECT_EQ(0x02u, result[1]);
}

TEST_F(LittleEndianExtractorTest, spread_between_three_bytes)
{
    mTestData = {0x53u, 0xDBu, 0x13u};
    auto result = getResultForFrame(13, 4);

    EXPECT_EQ(0xB5u, result[0]);
    EXPECT_EQ(0x1Du, result[1]);
}

TEST_F(LittleEndianExtractorTest,
       test_with_invalid_config_must_return_value_and_put_warn_msg_to_logs)
{
    mTestData = {0x11u};

    ON_CALL(mMockCyclicParamExtractorCommon, getSizeTillEndOfByte(_, _)).WillByDefault(Return(1));

    auto result = getResultForFrame(8, 2);

    EXPECT_EQ(0x04u, result[0]);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
