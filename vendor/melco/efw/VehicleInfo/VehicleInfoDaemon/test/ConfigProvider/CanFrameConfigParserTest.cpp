#include "CanFrameConfigParser.h"
#include "CanFrameConfig.h"
#include "gmock/gmock.h"
#include "gtest/gtest.h"
#include <fstream>
#include <iostream>
#include <list>
#include <streambuf>
#include <string>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::Eq;

static std::string createTestStringC()
{
    std::string testStringC = R"(
                              {
                                  "frames" : [
                                      {
                                          "name" : "ABC_A1",
                                          "signals" : [
                                              {
                                                  "name" : "XXX_SENSOR_ON",
                                                  "signal_id" : 0,
                                                  "size_bits" : 1,
                                                  "offset" : 1,
                                                  "factor" : 1.1,
                                                  "max" : 10.0,
                                                  "min" : 1.1

                                              },
                                              {
                                                  "name" : "YYY_SENSOR_ON",
                                                  "signal_id" : 1,
                                                  "size_bits" : 1,
                                                  "offset" : 2,
                                                  "factor" : 1.2,
                                                  "max" : 11.0,
                                                  "min" : 2.2
                                              },
                                              {
                                                  "name" : "ZZZ_SENSOR_ON",
                                                  "signal_id" : 2,
                                                  "size_bits" : 1,
                                                  "offset" : 3,
                                                  "factor" : 1.3,
                                                  "max" : 12.0,
                                                  "min" : 3.3
                                              }
                                          ]
                                      },
                                      {
                                          "name" : "BCD_C1",
                                          "signals" : [
                                              {
                                                  "name" : "AAA_STATE",
                                                  "signal_id" : 5,
                                                  "size_bits" : 3,
                                                  "offset" : 1,
                                                  "factor" : 1.1,
                                                  "max" : 15.1,
                                                  "min" : 5.0
                                              },
                                              {
                                                  "name" : "BBB_STATE",
                                                  "signal_id" : 6,
                                                  "size_bits" : 2,
                                                  "offset" : 2,
                                                  "factor" : 1.2,
                                                  "max" : 16.2,
                                                  "min" : 6.0
                                              },
                                              {
                                                  "name" : "CCC_STATE",
                                                  "signal_id" : 7,
                                                  "size_bits" : 1,
                                                  "offset" : 3,
                                                  "factor" : 1.3,
                                                  "max" : 17.3,
                                                  "min" : 7.0
                                              }
                                          ]
                                      }
                                  ]
                              })";
    return testStringC;
}

static std::string createTestStringD()
{
    std::string testStringD = R"(
                              {
                                  "frames" : [
                                      {
                                          "name" : "ABC_A1",
                                          "signals" : [
                                              {
                                                  "signal_id" : 0,
                                                  "size_bits" : 1,
                                                  "factor" : 1.1,
                                                  "max" : 10.0,
                                                  "min" : 1.1
                                              },
                                              {
                                                  "name" : "YYY_SENSOR_ON",
                                                  "size_bits" : 1,
                                                  "max" : 11.0,
                                                  "min" : 2.2
                                              },
                                              {
                                                  "name" : "ZZZ_SENSOR_ON",
                                                  "signal_id" : 2,
                                                  "offset" : 3,
                                                  "factor" : 1.3,
                                                  "max" : 12.1
                                              }
                                          ]
                                      },
                                      {
                                          "signals" : [
                                              {
                                                  "name" : "AAA_STATE",
                                                  "signal_id" : 5,
                                                  "size_bits" : 3,
                                                  "offset" : 1,
                                                  "min" : 5.0
                                              },
                                              {
                                                  "name" : "BBB_STATE",
                                                  "signal_id" : 6,
                                                  "size_bits" : 2,
                                                  "factor" : 1.2,
                                                  "max" : 16.1,
                                                  "min" : 6.1
                                              },
                                              {
                                                  "name" : "CCC_STATE",
                                                  "signal_id" : 7,
                                                  "size_bits" : 1,
                                                  "max" : 17.2,
                                                  "min" : 7.2
                                              }
                                          ]
                                      }
                                  ]
                              })";
    return testStringD;
}

TEST(CanFrameConfigParserTest, trigger_all_destructors_for_different_memory_types)
{
    auto canFrameConfigParser{std::make_unique<CanFrameConfigParser>()};
}

/**
 * This test verifies that praseCanSignalConfig() method returns correct list with correct
 * CanSignaConfigs if gets correct rawConfig where all fields and signals aren't empty
 */
TEST(CanFrameConfigParserTest, parseCanSignalConfig_should_return_correct_list_from_correct_config)
{
    constexpr size_t testSets{6};
    const std::string strings[]{"XXX_SENSOR_ON", "YYY_SENSOR_ON", "ZZZ_SENSOR_ON",
                                "AAA_STATE",     "BBB_STATE",     "CCC_STATE"};
    constexpr int signals[]{0, 1, 2, 5, 6, 7};
    constexpr int sizes[]{1, 1, 1, 3, 2, 1};
    constexpr int offsets[]{1, 2, 3, 1, 2, 3};
    constexpr float factors[]{1.1f, 1.2f, 1.3f, 1.1f, 1.2f, 1.3f};
    constexpr double maxValues[]{10.0, 11.0, 12.0, 15.1, 16.2, 17.3};
    constexpr double minValues[]{1.1, 2.2, 3.3, 5.0, 6.0, 7.0};

    CanFrameConfigParser uut;
    const std::list<CanSignalConfig> testResult{uut.parseCanSignalConfig(createTestStringC())};
    auto testResultIt{testResult.begin()};

    EXPECT_EQ(testSets, testResult.size());

    for (size_t i = 0; i < testSets; i++, testResultIt++) {
        EXPECT_EQ(strings[i], (*testResultIt).mSignalName);
        EXPECT_EQ(signals[i], (*testResultIt).mSignalId);
        EXPECT_EQ(sizes[i], (*testResultIt).mSize);
        EXPECT_EQ(offsets[i], (*testResultIt).mOffset);
        EXPECT_FLOAT_EQ(factors[i], (*testResultIt).mFactor);
        EXPECT_EQ(maxValues[i], (*testResultIt).mMaxValidValue);
        EXPECT_EQ(minValues[i], (*testResultIt).mMinValidValue);
    }
}

/**
 * This test verifies that parseCanSignalConfig() method returns correct list with CanSignalConfigs,
 * wich contains default values instead of missed parameters
 */
TEST(CanFrameConfigParserTest,
     parseCanSignalConfig_should_return_correct_list_from_config_with_missed_fields)
{
    constexpr int defaultInt{0};
    constexpr float defaultFloat{0.0};
    constexpr size_t testSets{6};
    const std::string strings[]{"",          "YYY_SENSOR_ON", "ZZZ_SENSOR_ON",
                                "AAA_STATE", "BBB_STATE",     "CCC_STATE"};
    constexpr int signals[]{0, INT32_MIN, 2, 5, 6, 7};
    constexpr int sizes[]{1, 1, INT32_MIN, 3, 2, 1};
    constexpr int offsets[]{defaultInt, defaultInt, 3, 1, defaultInt, defaultInt};
    constexpr float factors[]{1.1f, defaultFloat, 1.3f, defaultFloat, 1.2f, defaultFloat};
    constexpr double maxValues[]{10.0, 11.0, 12.1, INT32_MAX, 16.1, 17.2};
    constexpr double minValues[]{1.1, 2.2, INT32_MIN, 5.0, 6.1, 7.2};

    CanFrameConfigParser uut;
    const std::list<CanSignalConfig> testResult{uut.parseCanSignalConfig(createTestStringD())};

    EXPECT_EQ(testSets, testResult.size());
    auto testResultIt{testResult.begin()};

    for (size_t i = 0; i < testSets; i++, testResultIt++) {
        EXPECT_EQ(strings[i], (*testResultIt).mSignalName);
        EXPECT_EQ(signals[i], (*testResultIt).mSignalId);
        EXPECT_EQ(sizes[i], (*testResultIt).mSize);
        EXPECT_EQ(offsets[i], (*testResultIt).mOffset);
        EXPECT_FLOAT_EQ(factors[i], (*testResultIt).mFactor);
        EXPECT_EQ(maxValues[i], (*testResultIt).mMaxValidValue);
        EXPECT_EQ(minValues[i], (*testResultIt).mMinValidValue);
    }
}

/**
 * This test verifies that parseCanSignalConfig return empty result if config is empty
 */
TEST(CanFrameConfigParserTest, parseCanSignalConfig_get_empty_rawConfig)
{
    const std::string rawConfig;
    CanFrameConfigParser mCanFrameConfigParser;

    ASSERT_TRUE(mCanFrameConfigParser.parseCanSignalConfig(rawConfig).empty());
}

/**
 * This test verifies that parseCanSignalConfig returns empty result if config doesn't have
 * "frames" field
 */
TEST(CanFrameConfigParserTest, parseCanSignalConfig_get_rawConfig_without_frames_field)
{
    const std::string rawConfig = R"(
                                  {
                                      "here_should_be_frames" : []
                                  })";
    CanFrameConfigParser mCanFrameConfigParser;

    ASSERT_TRUE(mCanFrameConfigParser.parseCanSignalConfig(rawConfig).empty());
}

/**
 * This test verifies that parseCanSignalConfig returns config with all default values if "signals"
 * is empty
 */
TEST(CanFrameConfigParserTest, parseCanSignalConfig_get_rawConfig_without_signals)
{
    const std::string rawConfig = R"(
                                  {
                                      "frames" : [
                                          {
                                              "frame_id" : 2,
                                              "signals" : [
                                                  {
                                                  }
                                              ]
                                          }
                                      ]
                                  })";

    CanFrameConfigParser mCanFrameConfigParser;
    const std::list<CanSignalConfig> testResult{
        mCanFrameConfigParser.parseCanSignalConfig(rawConfig)};

    auto testResultIt{testResult.begin()};

    EXPECT_EQ("", (*testResultIt).mSignalName);       // default string value
    EXPECT_EQ(INT32_MIN, (*testResultIt).mSignalId);  // default signalId
    EXPECT_EQ(INT32_MIN, (*testResultIt).mSize);
    EXPECT_EQ(0, (*testResultIt).mOffset);
    EXPECT_FLOAT_EQ(0.0f, (*testResultIt).mFactor);
    EXPECT_EQ(INT32_MAX, (*testResultIt).mMaxValidValue);
    EXPECT_EQ(INT32_MIN, (*testResultIt).mMinValidValue);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
