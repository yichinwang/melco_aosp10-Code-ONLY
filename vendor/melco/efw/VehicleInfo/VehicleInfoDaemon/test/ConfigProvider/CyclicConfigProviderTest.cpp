/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CyclicConfigProvider.h"
#include "CyclicDataConfig.h"
#include "MockIConfigValiditySetter.h"
#include "MockICyclicConfigParser.h"
#include "MockIRawConfigProvider.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>
#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::NiceMock;
using ::testing::Return;
using ::testing::ReturnRef;

class CyclicConfigProviderTest : public ::testing::Test {
public:
    CyclicConfigProviderTest()
        : mTestConfig{getTestConfig()}
    {
        ON_CALL(mMockRawConfigProvider, getRawCyclicConfig())
            .WillByDefault(ReturnRef(mEmptyString));
    }

    NiceMock<MockIRawConfigProvider> mMockRawConfigProvider;
    NiceMock<MockICyclicConfigParser> mMockConfigParser;
    NiceMock<MockIConfigValiditySetter> mMockConfigValiditySetter;

    std::shared_ptr<CyclicDataConfig> mTestConfig;
    const std::string mEmptyString;

private:
    auto getTestConfig() const -> std::shared_ptr<CyclicDataConfig>
    {
        const std::list<FrameParamConfig> testParams1{
            {"VEHICLE_SPEED", 32, 64, 0.0, 0.0, ByteOrder::BigEndian},
            {"RPM", 32, 32, 0.0, 0.0, ByteOrder::BigEndian}};
        const std::list<FrameParamConfig> testParams2{
            {"Odo value", 64, 0, 0.0, 0.0, ByteOrder::BigEndian},
            {"Tach value", 32, 64, 0.0, 0.0, ByteOrder::BigEndian}};

        const std::list<CyclicDataFrame> testFrames{{"ABC_A1", testParams1, 8, 0, ""},
                                                    {"BCD_C1", testParams2, 16, 8, ""}};

        return std::make_shared<CyclicDataConfig>(200, testFrames, 100);
    }
};

TEST_F(CyclicConfigProviderTest, trigger_all_destructors_for_different_memory_types)
{
    auto cyclicConfigProvider{std::make_unique<CyclicConfigProvider>(
        mMockRawConfigProvider, mMockConfigParser, mMockConfigValiditySetter)};
}

TEST_F(CyclicConfigProviderTest, general_flow_test)
{
    EXPECT_CALL(mMockRawConfigProvider, getRawCyclicConfig()).Times(1);

    EXPECT_CALL(mMockConfigParser, parse(mEmptyString))
        .Times(1)
        .WillRepeatedly(Return(mTestConfig));

    EXPECT_CALL(mMockConfigValiditySetter, markInvalid()).Times(0);

    CyclicConfigProvider uut(mMockRawConfigProvider, mMockConfigParser, mMockConfigValiditySetter);

    uut.load();
    auto config = uut.getCyclicConfig();

    EXPECT_EQ(200, config.mCyclicDataSize);
    auto frameIt = config.mFrames.begin();
    EXPECT_EQ("ABC_A1", (*frameIt).mName);
    frameIt++;
    EXPECT_EQ("BCD_C1", (*frameIt).mName);
}

TEST_F(CyclicConfigProviderTest, must_set_invalid_config_validity_state_if_parser_return_nullptr)
{
    EXPECT_CALL(mMockConfigParser, parse(mEmptyString))
        .Times(1)
        .WillRepeatedly(Return(nullptr));

    EXPECT_CALL(mMockConfigValiditySetter, markInvalid()).Times(1);

    CyclicConfigProvider cyclicConfigProvider{mMockRawConfigProvider, mMockConfigParser,
                                              mMockConfigValiditySetter};
    cyclicConfigProvider.load();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
