/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockICyclicConfigProvider.h"

#include <LdtConfigProvider.h>

#include <gtest/gtest.h>

namespace {
constexpr int CYCLIC_DATA_SIZE = 1234;
constexpr int CYCLIC_PERIOD = 4567;
}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace testing;

ACTION(LoadConfig)
{
    return CyclicDataConfig(CYCLIC_DATA_SIZE, std::list<CyclicDataFrame>(), CYCLIC_PERIOD);
}

class LdtConfigProviderTest : public Test {
protected:
    void SetUp() override
    {
        ON_CALL(mMockCyclicConfigProvider, getCyclicConfig()).WillByDefault(LoadConfig());
        mLdtConfigProvider = std::make_unique<LdtConfigProvider>(mMockCyclicConfigProvider);
    }
    void TearDown() override {}

    NiceMock<MockICyclicConfigProvider> mMockCyclicConfigProvider;
    std::unique_ptr<LdtConfigProvider> mLdtConfigProvider;
};

/**
 * Check that LdtConfigProvider reads correct CyclicDataSize from config file
 */
TEST_F(LdtConfigProviderTest, getCyclicDataSize_must_return_correct_dataSize)
{
    mLdtConfigProvider->load();
    ASSERT_EQ(CYCLIC_DATA_SIZE, mLdtConfigProvider->getCyclicDataSize());
}

/**
 * Check that LdtConfigProvider reads correct CyclicPeriod from config file
 */
TEST_F(LdtConfigProviderTest, getCyclicPeriod_must_return_correct_cyclicPeriod)
{
    mLdtConfigProvider->load();
    ASSERT_EQ(CYCLIC_PERIOD, mLdtConfigProvider->getCyclicPeriod());
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
