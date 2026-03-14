/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EngineeringMode/EMWrapper/EMWrapperConfigFactory.h"
#include "EngineeringMode/EMConfiguration/MockICameraConfig.h"
#include "EngineeringMode/EMConfiguration/MockICameraConfigList.h"
#include "EngineeringMode/EMConfiguration/MockIDisplayConfig.h"
#include "EngineeringMode/EMConfiguration/MockIDisplayInfoList.h"
#include "EngineeringMode/EMConfigurationManager/MockIEMConfigSelectedListener.h"
#include <gtest/gtest.h>
#include <utils/StrongPointer.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class EMWrapperConfigFactoryTest : public ::testing::Test {
protected:
    EMWrapperConfigFactory mEMWrapperConfigFactory;
};

TEST_F(EMWrapperConfigFactoryTest, createDisplayConfig)
{
    std::shared_ptr<MockIDisplayConfig> config = std::make_shared<MockIDisplayConfig>();
    MockIEMConfigSelectedListener listener;
    EXPECT_NE(mEMWrapperConfigFactory.createDisplayConfig(config, listener), nullptr);
}

TEST_F(EMWrapperConfigFactoryTest, createDisplayConfigList)
{
    std::shared_ptr<MockIDisplayInfoList> list = std::make_shared<MockIDisplayInfoList>();
    MockIEMConfigSelectedListener listener;
    EXPECT_CALL(*list, getSize()).Times(1);
    EXPECT_NE(mEMWrapperConfigFactory.createDisplayConfigList(list, listener), nullptr);
}

TEST_F(EMWrapperConfigFactoryTest, createCameraConfig)
{
    std::shared_ptr<MockICameraConfig> config = std::make_shared<MockICameraConfig>();
    MockIEMConfigSelectedListener listener;
    EXPECT_CALL(*config, getDisplayInfoList()).Times(1);
    EXPECT_NE(mEMWrapperConfigFactory.createCameraConfig(config, listener), nullptr);
}

TEST_F(EMWrapperConfigFactoryTest, createCameraConfigList)
{
    std::shared_ptr<MockICameraConfigList> list = std::make_shared<MockICameraConfigList>();
    MockIEMConfigSelectedListener listener;
    EXPECT_CALL(*list, getSize()).Times(1);
    EXPECT_NE(mEMWrapperConfigFactory.createCameraConfigList(list, listener), nullptr);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
