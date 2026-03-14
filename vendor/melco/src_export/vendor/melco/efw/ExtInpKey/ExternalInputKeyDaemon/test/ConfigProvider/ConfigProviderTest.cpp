/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider.h"
#include "MockIVehicleConfigReader.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;
using ::testing::StrEq;

class ConfigProviderTest : public ::testing::Test {
protected:
    ConfigProviderTest()
        : mConfigProvider(std::make_unique<ConfigProvider>(mVehicleConfigReader))
    {
    }

    MockIVehicleConfigReader mVehicleConfigReader;
    std::unique_ptr<ConfigProvider> mConfigProvider;
};

TEST_F(ConfigProviderTest, GetLongPressDetectionTime)
{
    const int longPressDetectionTime = 1;

    EXPECT_CALL(mVehicleConfigReader, getInt(StrEq("LONG_PRESS_DETECTION_TIME"), _))
        .WillOnce(DoAll(SetArgReferee<1>(longPressDetectionTime), Return(0)));

    EXPECT_EQ(mConfigProvider->getLongPressDetectionTime(),
              std::chrono::milliseconds(longPressDetectionTime));
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
