/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CanSignalConfigProvider.h"
#include "MockICanSignalConfigParser.h"
#include "MockIConfigValiditySetter.h"
#include "MockIRawConfigProvider.h"

#include <SignalNameConverter.h>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <algorithm>
#include <list>
#include <string>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::_;
using ::testing::Eq;
using ::testing::Ne;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::ReturnRef;

class CanSignalConfigProviderTest : public ::testing::Test {
public:
    CanSignalConfigProviderTest()
        : mRawCanSignalConfig{"this content doesn't matter in these tests"}
        , mCanSignalConfig1{"XXX_SENSOR_ON",  0x0,           0x1, 0x03, 0x0, 1.f, 0.0, 10.1,
                            "channel_name_1", "frame_name_1"}
        , mCanSignalConfig2{"AAA_STATE",      0x5,           0x3, 0x01, 0x0, 1.f, 0.0, 10.4,
                            "channel_name_2", "frame_name_2"}
        , mCanSignalConfig3{"ZZZ_SENSOR_ON",  0x2,           0x1, 0x03, 0, 1.f, 0.0, 10.3,
                            "channel_name_3", "frame_name_3"}
        , mCanSignalConfigList{mCanSignalConfig1, mCanSignalConfig2, mCanSignalConfig3}
    {
        ON_CALL(mMockIRawConfigProvider, getRawCanSignalConfig())
            .WillByDefault(ReturnRef(mRawCanSignalConfig));

        ON_CALL(mMockICanSignalConfigParser, parseCanSignalConfig(_))
            .WillByDefault(Return(mCanSignalConfigList));
    }

    ~CanSignalConfigProviderTest();

    const std::string mRawCanSignalConfig;

    const CanSignalConfig mCanSignalConfig1;
    const CanSignalConfig mCanSignalConfig2;
    const CanSignalConfig mCanSignalConfig3;
    std::list<CanSignalConfig> mCanSignalConfigList;

    NiceMock<MockIRawConfigProvider> mMockIRawConfigProvider;
    NiceMock<MockICanSignalConfigParser> mMockICanSignalConfigParser;
    NiceMock<MockIConfigValiditySetter> mMockIConfigValiditySetter;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
CanSignalConfigProviderTest::~CanSignalConfigProviderTest() {}

TEST_F(CanSignalConfigProviderTest, trigger_all_destructors_for_different_memory_types)
{
    auto canSignalConfigProvider{std::make_unique<CanSignalConfigProvider>(
        mMockIRawConfigProvider, mMockICanSignalConfigParser, mMockIConfigValiditySetter)};
}

TEST_F(CanSignalConfigProviderTest,
       getCanSignalConfig_method_must_return_all_expected_CAN_signal_configs)
{
    EXPECT_CALL(mMockIConfigValiditySetter, markInvalid()).Times(0);

    CanSignalConfigProvider canSignalConfigProvider{
        mMockIRawConfigProvider, mMockICanSignalConfigParser, mMockIConfigValiditySetter};
    canSignalConfigProvider.load();
    const auto configs{canSignalConfigProvider.getCanSignalConfig()};

    for (const auto& signal : mCanSignalConfigList) {
        const auto key{common::SignalNameConverter::assembleFullName(
            signal.mChannelName, signal.mFrameName, signal.mSignalName)};

        auto config{configs.find(key)};
        ASSERT_THAT(config, Ne(configs.end()));
        EXPECT_THAT(config->second.mSignalName, Eq(signal.mSignalName));
    }
}

TEST_F(CanSignalConfigProviderTest,
       must_set_invalid_config_validity_state_if_parser_returns_empty_config)
{
    EXPECT_CALL(mMockICanSignalConfigParser, parseCanSignalConfig(_))
        .Times(1)
        .WillRepeatedly(Return(std::list<CanSignalConfig>{}));

    EXPECT_CALL(mMockIConfigValiditySetter, markInvalid()).Times(1);

    CanSignalConfigProvider canSignalConfigProvider{
        mMockIRawConfigProvider, mMockICanSignalConfigParser, mMockIConfigValiditySetter};
    canSignalConfigProvider.load();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
