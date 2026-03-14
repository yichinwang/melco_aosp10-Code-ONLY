/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "EngineeringMode/EMConfigBuilder/ConfigBuilder.h"
#include "EngineeringMode/EMConfigSerializer/ConfigData.h"
#include "EngineeringMode/EMConfiguration/EMCameraConfigList.h"
#include "EngineeringMode/EMConfigurationManager/EMSettings.h"

#include "EngineeringMode/EMConfigSerializer/MockICarConfigSerializer.h"
#include "EngineeringMode/EMConfiguration/MockIEMModelCurrentConfigFactory.h"
#include "EngineeringMode/EMConfiguration/MockIEMModelDefaultConfigFactory.h"
#include "EngineeringMode/EMConfiguration/MockIEMModelExternalConfigFactory.h"
#include "EngineeringMode/EMConfigurationManager/MockIEMSettings.h"

using namespace testing;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class ConfigBuilderTest : public Test {
protected:
    void SetUp() override
    {
        mEMSettings = std::make_unique<MockIEMSettings>();
        mConfigBuilder =
            std::make_unique<ConfigBuilder>(mConfigSerializer, mDefaultConfigFactory,
                                            mCurrentConfigFactory, mExternalConfigFactory);
    }

    MockICarConfigSerializer mConfigSerializer;
    MockIEMModelDefaultConfigFactory mDefaultConfigFactory;
    MockIEMModelCurrentConfigFactory mCurrentConfigFactory;
    MockIEMModelExternalConfigFactory mExternalConfigFactory;
    std::unique_ptr<const MockIEMSettings> mEMSettings;

    std::unique_ptr<ConfigBuilder> mConfigBuilder;
};

TEST_F(ConfigBuilderTest, LoadConfig_DefaultConfig)
{
    EXPECT_CALL(mDefaultConfigFactory, createDefaultCameraConfigList())
        .Times(1)
        .WillOnce(Return(ByMove(std::make_unique<EMCameraConfigList>())));

    auto config = mConfigBuilder->loadConfig(EMConfigType::EMDefaultConfig);
    EXPECT_NE(config.get(), nullptr);
}

TEST_F(ConfigBuilderTest, LoadConfig_CurrentConfig_ImportSuccess)
{
    EXPECT_CALL(mConfigSerializer, importCurrentConfig(_)).Times(1).WillOnce(Return(true));
    EXPECT_CALL(mDefaultConfigFactory, createDefaultCameraConfigList()).Times(0);
    EXPECT_CALL(mCurrentConfigFactory, createCurrentCameraConfigList(_))
        .Times(1)
        .WillOnce(Return(ByMove(std::make_unique<EMCameraConfigList>())));

    auto config = mConfigBuilder->loadConfig(EMConfigType::EMCurrentConfig);
    EXPECT_NE(config.get(), nullptr);
}

TEST_F(ConfigBuilderTest, LoadConfig_CurrentConfig_ImportFailed)
{
    EXPECT_CALL(mConfigSerializer, importCurrentConfig(_)).Times(1).WillOnce(Return(false));
    EXPECT_CALL(mDefaultConfigFactory, createDefaultCameraConfigList())
        .Times(1)
        .WillOnce(Return(ByMove(std::make_unique<EMCameraConfigList>())));
    EXPECT_CALL(mCurrentConfigFactory, createCurrentCameraConfigList(_)).Times(0);

    auto config = mConfigBuilder->loadConfig(EMConfigType::EMCurrentConfig);
    EXPECT_NE(config.get(), nullptr);
}

TEST_F(ConfigBuilderTest, LoadConfig_ExternalConfig_ImportSuccess)
{
    EXPECT_CALL(mConfigSerializer, importConfig(_, _)).Times(1).WillOnce(Return(true));
    EXPECT_CALL(mExternalConfigFactory, createExternalCameraConfigList(_))
        .Times(1)
        .WillOnce(Return(ByMove(std::make_unique<EMCameraConfigList>())));

    auto config = mConfigBuilder->loadConfig(EMConfigType::EMExternalConfig);
    EXPECT_NE(config.get(), nullptr);
}

TEST_F(ConfigBuilderTest, LoadConfig_ExternalConfig_ImportFailed)
{
    EXPECT_CALL(mConfigSerializer, importConfig(_, _)).Times(1).WillOnce(Return(false));
    EXPECT_CALL(mExternalConfigFactory, createExternalCameraConfigList(_)).Times(0);

    auto config = mConfigBuilder->loadConfig(EMConfigType::EMExternalConfig);
    EXPECT_EQ(config.get(), nullptr);
}

TEST_F(ConfigBuilderTest, LoadConfig_ImpossibleConfig)
{
    auto config = mConfigBuilder->loadConfig(static_cast<EMConfigType>(42));
    EXPECT_EQ(config.get(), nullptr);
}

TEST_F(ConfigBuilderTest, SaveConfig_Success)
{
    EXPECT_CALL(mConfigSerializer, exportConfig(_, _)).Times(1).WillOnce(Return(true));

    EXPECT_EQ(mConfigBuilder->saveConfig(false), true);
}

TEST_F(ConfigBuilderTest, SaveConfig_Failed)
{
    EXPECT_CALL(mConfigSerializer, exportConfig(_, _)).Times(1).WillOnce(Return(false));

    EXPECT_EQ(mConfigBuilder->saveConfig(false), false);
}

TEST_F(ConfigBuilderTest, SaveCurrentConfig_Success)
{
    EXPECT_CALL(mConfigSerializer, exportCurrentConfig(_)).Times(1).WillOnce(Return(true));

    CameraParameters params;
    EXPECT_CALL(*mEMSettings, getCameraParameters()).WillOnce(ReturnRef(params));
    EXPECT_CALL(*mEMSettings, getDisplayControl());

    bool res = mConfigBuilder->saveCurrentConfig(std::move(mEMSettings));
    EXPECT_EQ(res, true);
}

TEST_F(ConfigBuilderTest, SaveCurrentConfig_ExportFailed)
{
    EXPECT_CALL(mConfigSerializer, exportCurrentConfig(_)).Times(1).WillOnce(Return(false));

    CameraParameters params;
    EXPECT_CALL(*mEMSettings, getCameraParameters()).WillOnce(ReturnRef(params));
    EXPECT_CALL(*mEMSettings, getDisplayControl());

    bool res = mConfigBuilder->saveCurrentConfig(std::move(mEMSettings));
    EXPECT_EQ(res, false);
}

TEST_F(ConfigBuilderTest, SaveCurrentConfig_EmptySettings)
{
    EXPECT_CALL(mConfigSerializer, exportCurrentConfig(_)).Times(0);

    bool res = mConfigBuilder->saveCurrentConfig({});
    EXPECT_EQ(res, false);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
