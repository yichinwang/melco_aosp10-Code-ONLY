/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "EngineeringMode/EMConfigurationManager/EMConfigurationManager.h"
#include "Camera/CameraHandler/MockICameraResolution.h"
#include "CpuComInteraction/MockICpuComClient.h"
#include "EngineeringMode/DisplayControl/MockIDisplayControlHolder.h"
#include "EngineeringMode/EMConfiguration/MockICameraInfo.h"
#include "EngineeringMode/EMConfiguration/MockIDisplayConfig.h"
#include "EngineeringMode/EMConfigurationManager/MockIEMDisplayControl.h"
#include "QualitySettings/MockIQualitySettings.h"
#include "QualitySettings/MockIQualitySettingsEM.h"
#include "Renderer/MockIDisplayInfoProvider.h"

namespace {
const std::string CAMERA_NAME = "HDCamera";
const int WIDTH = 1280;
const int HEIGHT = 720;
}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using ::testing::_;
using ::testing::DefaultValue;
using ::testing::Return;

class EMConfigurationManagerTest : public ::testing::Test {
protected:
    BackupSettings mBackupSettings;
    ::android::sp<IEMDisplayControl> mIEmDisplayControl{new MockIEMDisplayControl{}};
    MockIDisplayControlHolder mDisplayControlHolder;
    MockIQualitySettings mQuality;
    MockIDisplayInfoProvider mMockIDisplayInfoProvider;
    std::shared_ptr<MockICameraResolution> mMockICameraResolution{
        std::make_shared<MockICameraResolution>()};
};

TEST_F(EMConfigurationManagerTest, onCameraInfoSelected_resolution_no_supported_return_true)
{
    MockICameraInfo cameraInfo;

    EMConfigurationManager manager{mDisplayControlHolder, mMockIDisplayInfoProvider,
                                   mMockICameraResolution, mIEmDisplayControl, mQuality};
    ON_CALL(*mMockICameraResolution, isSupportedResolution(testing::_, testing::_))
        .WillByDefault(Return(false));
    EXPECT_CALL(*mMockICameraResolution, isSupportedResolution(testing::_, testing::_)).Times(1);
    EXPECT_CALL(cameraInfo, getCameraResolutionWidth()).Times(1);
    EXPECT_CALL(cameraInfo, getCameraResolutionHeight()).Times(1);
    ASSERT_TRUE(manager.onCameraInfoSelected(cameraInfo));
}

TEST_F(EMConfigurationManagerTest, onCameraInfoSelected_success)
{
    const int CAMERA_WIDTH = 1280, CAMERA_HEIGHT = 720;
    const std::string CAMERA_NAME = "CAMERA_NAME";
    MockICameraInfo cameraInfo;

    EMConfigurationManager manager{mDisplayControlHolder, mMockIDisplayInfoProvider,
                                   mMockICameraResolution, mIEmDisplayControl, mQuality};

    EXPECT_CALL(*mMockICameraResolution, isSupportedResolution(testing::_, testing::_))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_CALL(cameraInfo, getCameraResolutionWidth()).Times(1).WillOnce(Return(CAMERA_WIDTH));
    EXPECT_CALL(cameraInfo, getCameraResolutionHeight()).Times(1).WillOnce(Return(CAMERA_HEIGHT));
    EXPECT_CALL(cameraInfo, getName()).Times(2).WillRepeatedly(Return(CAMERA_NAME));

    EXPECT_TRUE(manager.onCameraInfoSelected(cameraInfo));
    EXPECT_CALL(mDisplayControlHolder, cloneDisplayControl());
    auto settings = manager.getCurrentConfig();
    ASSERT_TRUE(settings);

    auto camParams = settings->getCameraParameters();
    EXPECT_EQ(camParams.mHeight, HEIGHT);
    EXPECT_EQ(camParams.mWidth, WIDTH);
    EXPECT_EQ(camParams.mName, CAMERA_NAME);
}

TEST_F(EMConfigurationManagerTest, onDisplayConfigSelected_set_display_ctrl_fail)
{
    EMConfigurationManager manager{mDisplayControlHolder, mMockIDisplayInfoProvider,
                                   mMockICameraResolution, mIEmDisplayControl, mQuality};

    ON_CALL(mMockIDisplayInfoProvider, getDisplayResolution(testing::_))
        .WillByDefault(Return(true));
    ON_CALL(mDisplayControlHolder, setDisplayControl(_)).WillByDefault(Return(false));
    auto displayControl = std::make_shared<MockIDisplayControl>();
    MockIDisplayConfig displayConfig;
    EXPECT_CALL(mDisplayControlHolder, setDisplayControl(_)).Times(1);
    EXPECT_CALL(displayConfig, getDisplayResolutionWidth()).Times(1);
    EXPECT_CALL(displayConfig, getDisplayResolutionHeight()).Times(1);
    EXPECT_CALL(displayConfig, getDisplayControl())
        .WillOnce(Return(std::shared_ptr<MockIDisplayControl>(displayControl)));
    EXPECT_CALL(mMockIDisplayInfoProvider, getDisplayResolution(testing::_)).Times(1);
    EXPECT_EQ(manager.onDisplayConfigSelected(displayConfig).get(), nullptr);
}

TEST_F(EMConfigurationManagerTest, onDisplayConfigSelected_success)
{
    DefaultValue<bool>::Set(true);
    EMConfigurationManager manager{mDisplayControlHolder, mMockIDisplayInfoProvider,
                                   mMockICameraResolution, mIEmDisplayControl, mQuality};

    auto displayControl = std::make_shared<MockIDisplayControl>();
    MockIDisplayConfig displayConfig;
    EXPECT_CALL(mDisplayControlHolder, setDisplayControl(_)).Times(1);
    EXPECT_CALL(displayConfig, getDisplayResolutionWidth()).Times(1);
    EXPECT_CALL(displayConfig, getDisplayResolutionHeight()).Times(1);
    EXPECT_CALL(displayConfig, getDisplayControl())
        .WillOnce(Return(std::shared_ptr<MockIDisplayControl>(displayControl)));
    EXPECT_CALL(mMockIDisplayInfoProvider, getDisplayResolution(testing::_)).Times(1);
    EXPECT_NE(manager.onDisplayConfigSelected(displayConfig).get(), nullptr);

    DefaultValue<bool>::Clear();
}

TEST_F(EMConfigurationManagerTest, restoreSettings_collectSettings)
{
    const int startHue{5}, startContrast{5};
    const float startSaturation{5.f};
    MockIQualitySettingsEM quality(startHue, startContrast, startSaturation);
    EMConfigurationManager manager{mDisplayControlHolder, mMockIDisplayInfoProvider,
                                   mMockICameraResolution, mIEmDisplayControl, quality};

    EXPECT_TRUE(manager.collectSettings());

    const int newHue{0}, newContrast{0};
    const float newSaturation{0.f};

    EXPECT_TRUE(quality.setHue(newHue));
    EXPECT_TRUE(quality.setContrast(newContrast));
    EXPECT_TRUE(quality.setSaturation(newSaturation));

    EXPECT_TRUE(manager.restoreSettings());

    int h{0}, c{0};
    float s{0.f};
    EXPECT_TRUE(quality.getHue(h));
    EXPECT_TRUE(quality.getContrast(c));
    EXPECT_TRUE(quality.getSaturation(s));
    EXPECT_EQ(h, startHue);
    EXPECT_EQ(c, startContrast);
    EXPECT_EQ(s, startSaturation);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
