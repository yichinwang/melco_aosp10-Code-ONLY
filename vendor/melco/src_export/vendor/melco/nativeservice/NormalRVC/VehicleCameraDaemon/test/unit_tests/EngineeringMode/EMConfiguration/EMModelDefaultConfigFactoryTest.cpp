/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "EngineeringMode/EMConfiguration/EMModelDefaultConfigFactory.h"
#include "Renderer/MockIDisplayInfoProvider.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using testing::_;
using testing::Return;

class EMModelDefaultConfigFactoryTest : public testing::Test {
protected:
    MockIDisplayInfoProvider mDisplayInfoProvider;
    EMModelDefaultConfigFactory mConfigFactory{mDisplayInfoProvider};
};

TEST_F(EMModelDefaultConfigFactoryTest, CreateCameraConfigListP)
{
    EXPECT_CALL(mDisplayInfoProvider, getDisplayResolution(_)).Times(1).WillOnce(Return(true));

    auto configList = mConfigFactory.createDefaultCameraConfigList();

    ASSERT_EQ(configList->getSize(), 1);
    ASSERT_EQ(configList->getItem(0).lock()->getName(), "camera1");
    ASSERT_EQ(configList->getItem(0).lock()->getCameraResolutionWidth(), 720);
    ASSERT_EQ(configList->getItem(0).lock()->getCameraResolutionHeight(), 507);
    ASSERT_EQ(configList->getItem(0).lock()->getDisplayInfoList().lock()->getSize(), 1);
}

TEST_F(EMModelDefaultConfigFactoryTest, CreateCameraConfigListN)
{
    EXPECT_CALL(mDisplayInfoProvider, getDisplayResolution(_)).Times(1).WillOnce(Return(false));

    auto configList = mConfigFactory.createDefaultCameraConfigList();

    ASSERT_EQ(configList, nullptr);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
