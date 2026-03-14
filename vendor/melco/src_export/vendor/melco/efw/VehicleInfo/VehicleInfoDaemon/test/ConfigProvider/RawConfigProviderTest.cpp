/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RawConfigProvider.h"
#include "CyclicConfigDefaults.h"
#include "MockIConfigPathProvider.h"
#include "MockIFileLoader.h"
#include "MockIVehicleModelProvider.h"

#include <cstdlib>
#include <memory>
#include <streambuf>

using ::testing::_;
using ::testing::Eq;
using ::testing::NiceMock;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

static const std::string kRawCyclicConfig = R"(
{
        "CyclicDataSize" : 8,
            "frames" : [
                {
                    "frame_size": 1,
                    "signals" : [
                        {
                           "size": 1
                        }
                    ]
                }
            ]
})";

static const std::string kRawCanSignalConfig = R"(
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

class RawConfigProviderTest : public ::testing::Test {
public:
    RawConfigProviderTest()
        : mMockIConfigPathProvider{std::make_unique<NiceMock<MockIConfigPathProvider>>()}
        , mMockIConfigPathProviderRawPtr{mMockIConfigPathProvider.get()}
        , mRawConfigProvider{mMockFileLoader}
    {
    }
    ~RawConfigProviderTest() override;

    const std::string mConfigPath{"some/path/"};
    const std::string cyclicModel{"cyclic_model"};
    const std::string canSignalModel{"can_signal_model"};
    const std::string expectedCyclicConfig{"can_config"};
    const std::string expecteCanSignalConfig{"can_config"};

    const std::string emptyVehicleModel{""};
    const std::string emptyPath{""};
    const std::string emptyConfig{""};

    std::unique_ptr<NiceMock<MockIConfigPathProvider>> mMockIConfigPathProvider;
    MockIConfigPathProvider* mMockIConfigPathProviderRawPtr;

    NiceMock<MockIFileLoader> mMockFileLoader;

    RawConfigProvider mRawConfigProvider;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
RawConfigProviderTest::~RawConfigProviderTest() {}

TEST_F(RawConfigProviderTest, trigger_all_destructors_for_different_memory_types)
{
    auto rawConfigProvider{std::make_unique<RawConfigProvider>(mMockFileLoader)};
}

TEST_F(RawConfigProviderTest, load_must_initialize_Cyclic_and_CanSignal_configs)
{
    EXPECT_CALL(mMockFileLoader, getContent(_)).Times(2);
    mRawConfigProvider.load();
}

TEST_F(RawConfigProviderTest, getRawCyclicConfig_must_return_correct_config)
{
    EXPECT_CALL(mMockFileLoader, getContent(_)).WillRepeatedly(Return(expectedCyclicConfig));

    mRawConfigProvider.load();

    EXPECT_EQ(mRawConfigProvider.getRawCyclicConfig(), expectedCyclicConfig);
}

TEST_F(RawConfigProviderTest, getRawCanSignalConfig_must_return_correct_config)
{
    EXPECT_CALL(mMockFileLoader, getContent(_)).WillRepeatedly(Return(expectedCyclicConfig));

    mRawConfigProvider.load();

    EXPECT_EQ(mRawConfigProvider.getRawCanSignalConfig(), expectedCyclicConfig);
}

TEST_F(RawConfigProviderTest, load_must_provide_valid_paths_to_FileLoader)
{
    mRawConfigProvider.setConfigPathProvider(std::move(mMockIConfigPathProvider));
    const std::string configPath{"some/path"};

    EXPECT_CALL(*mMockIConfigPathProviderRawPtr, getRxConfigPath()).WillOnce(Return(configPath));
    EXPECT_CALL(*mMockIConfigPathProviderRawPtr, getTxConfigPath()).WillOnce(Return(configPath));
    EXPECT_CALL(mMockFileLoader, getContent(configPath)).Times(2);

    mRawConfigProvider.load();
}

TEST_F(RawConfigProviderTest, must_return_correct_dummy_RawCyclicConfig)
{
    mRawConfigProvider.loadDummy();

    EXPECT_EQ(mRawConfigProvider.getRawCyclicConfig(), kRawCyclicConfig);
}

TEST_F(RawConfigProviderTest, must_return_correct_dummy_RawCanSignalConfig)
{
    mRawConfigProvider.loadDummy();

    EXPECT_EQ(mRawConfigProvider.getRawCanSignalConfig(), kRawCanSignalConfig);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
