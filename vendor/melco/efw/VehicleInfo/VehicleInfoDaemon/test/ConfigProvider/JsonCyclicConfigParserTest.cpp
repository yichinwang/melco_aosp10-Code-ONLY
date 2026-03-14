/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "gtest/gtest.h"

#include "JsonCyclicConfigParser.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace testing;

static void ASSERT_FRAMEPARAMCONFIG_EQ(FrameParamConfig const& lhs, FrameParamConfig const& rhs)
{
    ASSERT_EQ(lhs.mName, rhs.mName);
    ASSERT_EQ(lhs.mSize, rhs.mSize);
    ASSERT_EQ(lhs.mStart, rhs.mStart);
    ASSERT_FLOAT_EQ(lhs.mFactor, rhs.mFactor);
    ASSERT_EQ(lhs.mOffset, rhs.mOffset);
    ASSERT_EQ(lhs.mByteOrder, rhs.mByteOrder);
}

static void ASSERT_CYCLICDATAFRAME_EQ(CyclicDataFrame const& lhs, CyclicDataFrame const& rhs)
{
    ASSERT_EQ(lhs.mName, rhs.mName);
    // No mParameters (FrameParamConfig) testing
    ASSERT_EQ(lhs.mSize, rhs.mSize);
    ASSERT_EQ(lhs.mFrameOffset, rhs.mFrameOffset);
}

static void ASSERT_CYCLICDATACONFIG_EQ(CyclicDataConfig const& lhs, CyclicDataConfig const& rhs)
{
    ASSERT_EQ(lhs.mCyclicDataSize, rhs.mCyclicDataSize);
    // No mFrames (CyclicDataFrame) testing
    ASSERT_EQ(lhs.mCyclicPeriod, rhs.mCyclicPeriod);
}

static std::string createTestStringA()
{
    std::string testStringA = R"(
{
        "CyclicDataSize" : 200,
            "frames" : [
                {
                    "name" : "ABC_A1",
                    "frame_size" : 9,
                    "offset" : 0,
                    "signals" : [
                        {
                            "name" : "VEHICLE_SPEED",
                            "size" : 32,
                            "start" : 64,
                            "factor" : 0.5,
                            "offset" : 2
                        },
                        {
                            "name" : "RPM",
                            "size" : 32,
                            "start" : 32,
                            "factor" : 1.4,
                            "offset" : 8,
                            "byte_order" : 2
                        }
                    ]
                },
                {
                    "name" : "BCD_C1",
                    "frame_size" : 17,
                    "offset" : 9,
                    "signals" : [
                        {
                            "name" : "Odo value",
                            "size" : 64,
                            "start" : 0,
                            "byte_order" : 0
                        },
                        {
                            "name" : "Tach value",
                            "size" : 32,
                            "start" : 64,
                            "byte_order" : 1
                        }
                    ]

                }
            ]
})";
    return testStringA;
}

static std::string createTestStringB()
{
    std::string testStringB = R"(
{
    "CyclicDataSize" : 200,
    "frames" : [
        {
            "name" : "ABC_A1",
            "frame_size" : 9,
            "offset" " 0,
            "signals" : [
                {
                    "name" : "VEHICLE_SPEED",
                    "start" : 64,
                    "size" : 32
                },
                {
                    "name" : "RPM",
                    "start" : 32,
                    "size" : 32
                }
            ]
        },
        {
            "name" : "BCD_C1",
            "frame_size" : 17,
            "offset" : 9,
            "signals" : [
                {
                    "name" : "Odo value",
                    "start" : 0,
                    "size" : 64
                },
                {
                    "name" : "Tach value",
                    "start" : 64,
                    "size" : 32
                }
            ]

        }
    ]
// there's no closing brace
)";
    return testStringB;
}

constexpr int BITS_IN_BYTE = 8;
constexpr int DEFAULT_CYCLIC_PERIOD = 100;
constexpr float DEFAULT_VALUE_FACTOR = 1.0;

class JsonCyclicConfigParserTest : public Test {
public:
    JsonCyclicConfigParserTest()
        : mConfig(JsonCyclicConfigParser().parse(createTestStringA()))
    {
    }

protected:
    const std::shared_ptr<CyclicDataConfig> mConfig;

    const int mFrameOffset1 = 0;
    const int mFrameOffset2 = 9;

    const std::vector<std::vector<FrameParamConfig>> mGivenFrameConfigVec{
        {{"VEHICLE_SPEED", 32, 64 + BITS_IN_BYTE + mFrameOffset1* BITS_IN_BYTE, 0.5, 2,
          ByteOrder::BigEndian},
         {"RPM", 32, 32 + BITS_IN_BYTE + mFrameOffset1* BITS_IN_BYTE, 1.4f, 8,
          ByteOrder::LittleEndian}},
        {{"Odo value", 64, 0 + BITS_IN_BYTE + mFrameOffset2* BITS_IN_BYTE, DEFAULT_VALUE_FACTOR,
          0.0, ByteOrder::Unknown},
         {"Tach value", 32, 64 + BITS_IN_BYTE + mFrameOffset2* BITS_IN_BYTE, DEFAULT_VALUE_FACTOR,
          0.0, ByteOrder::BigEndian}}};

    const std::vector<CyclicDataFrame> mGivenCyclicDataFrameVec{
        {"ABC_A1", {mGivenFrameConfigVec[0][0], mGivenFrameConfigVec[0][1]}, 9, mFrameOffset1, ""},
        {"BCD_C1",
         {mGivenFrameConfigVec[1][0], mGivenFrameConfigVec[1][1]},
         17,
         mFrameOffset2,
         ""}};

    const CyclicDataConfig mGivenCyclicDataConfig{
        200,
        {mGivenCyclicDataFrameVec[0], mGivenCyclicDataFrameVec[1]},
        DEFAULT_CYCLIC_PERIOD};
};

TEST_F(JsonCyclicConfigParserTest, trigger_all_destructors_for_different_memory_types)
{
    auto jsonCyclicConfigParser{std::make_unique<JsonCyclicConfigParser>()};
}

TEST_F(JsonCyclicConfigParserTest, compare_parsed_CyclicDataConfig_structure_with_available)
{
    ASSERT_CYCLICDATACONFIG_EQ(mGivenCyclicDataConfig, *mConfig);
}

TEST_F(JsonCyclicConfigParserTest,
       compare_parsed_size_CyclicDataConfig_mFrames_field_with_available)
{
    ASSERT_EQ(mGivenCyclicDataFrameVec.size(), mConfig->mFrames.size());
}

TEST_F(JsonCyclicConfigParserTest, compare_all_parsed_CyclicDataFrame_structures_with_available)
{
    int i = 0;
    for (const auto& frame : mConfig->mFrames) {
        ASSERT_CYCLICDATAFRAME_EQ(mGivenCyclicDataFrameVec[i], frame);
        ++i;
    }
}

TEST_F(JsonCyclicConfigParserTest, compare_parsed_size_CyclicDataFrame_mFrames_field_with_available)
{
    auto paramSize = 0;
    auto givenParamSize = 0;

    int i = 0;
    for (const auto& frame : mConfig->mFrames) {
        paramSize += frame.mParameters.size();
        givenParamSize += mGivenFrameConfigVec[i].size();
        ++i;
    }

    ASSERT_EQ(givenParamSize, paramSize);
}

TEST_F(JsonCyclicConfigParserTest, compare_all_parsed_FrameParamConfig_structures_with_available)
{
    int i = 0;
    for (const auto& frame : mConfig->mFrames) {
        int j = 0;
        for (const auto& param : frame.mParameters) {
            ASSERT_FRAMEPARAMCONFIG_EQ(mGivenFrameConfigVec[i][j], param);
            ++j;
        }
        ++i;
    }
}

TEST_F(JsonCyclicConfigParserTest, assert_null_result_for_invalid_json_string)
{
    JsonCyclicConfigParser uut;
    EXPECT_EQ(nullptr, uut.parse(createTestStringB()));
}

TEST_F(JsonCyclicConfigParserTest, must_return_nullptr_config_if_there_is_no_frames)
{
    const std::string noFrameConfig = R"(
                                  {
                                      "here_should_be_frames" : []
                                  })";

    JsonCyclicConfigParser parser;
    EXPECT_EQ(nullptr, parser.parse(noFrameConfig));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
