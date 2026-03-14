/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ChangeMessageConfigProvider.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class ChangeMessageConfigProviderTest : public ::testing::Test {
public:
    ~ChangeMessageConfigProviderTest() override;

    ChangeMessageConfigProvider mChangeMessageConfigProvider;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
ChangeMessageConfigProviderTest::~ChangeMessageConfigProviderTest() {}

TEST_F(ChangeMessageConfigProviderTest, trigger_all_destructors_for_different_memory_types)
{
    auto changeMessageConfigProvider{std::make_unique<ChangeMessageConfigProvider>()};
}

TEST_F(ChangeMessageConfigProviderTest, maxDataSize_must_be_equal_to_a_certain_value)
{
    const int maxDataSize = 247;
    EXPECT_EQ(mChangeMessageConfigProvider.getMaxDataSize(), maxDataSize);
}

TEST_F(ChangeMessageConfigProviderTest, maxParamCount_must_be_equal_to_a_certain_value)
{
    const int maxParamCount = 10;
    EXPECT_EQ(mChangeMessageConfigProvider.getMaxParamCount(), maxParamCount);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
