/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "QualitySettings/QualitySettings.h"
#include "QualitySettings/MockIBrightnessSetting.h"
#include "QualitySettings/MockIDisplayAPIProxy.h"

#include "gtest/gtest.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {

const int HUE_MIN{-180};
const int HUE_MAX{180};

const int CONTRAST_MIN{0};
const int CONTRAST_MAX{100};

const float SATURATION_MIN{-1};
const float SATURATION_MAX{1};

const int BRIGHTNESS_MIN{0};
const int BRIGHTNESS_MAX{100};

}  // namespace

class QualitySettingsTest : public ::testing::Test {
protected:
    MockIBrightnessSetting mBrightnessSetting;
    MockIDisplayAPIProxy mApiCaller;
};

// Negative case. Assert that a display setting getter will not proceed if Display API
// initialization fails.
TEST_F(QualitySettingsTest, getDisplaySetting_ApiInitFails)
{
    QualitySettings qualitySettings(mBrightnessSetting, mApiCaller);
    int iValue;
    float fValue;
    EXPECT_CALL(mApiCaller, initialize(testing::_)).Times(3).WillRepeatedly(testing::Return(false));
    EXPECT_CALL(mApiCaller, getCurrDisplaySettings(testing::_)).Times(0);
    EXPECT_CALL(mApiCaller, deinitialize()).Times(0);
    ASSERT_FALSE(qualitySettings.getHue(iValue));
    ASSERT_FALSE(qualitySettings.getContrast(iValue));
    ASSERT_FALSE(qualitySettings.getSaturation(fValue));
}

// Negative case. Assert that, while getting a display setting value from Display API,
// the API initialization succeeds, but the retreiving operation itself fails.
TEST_F(QualitySettingsTest, getDisplaySetting_ApiGetterFails)
{
    QualitySettings qualitySettings(mBrightnessSetting, mApiCaller);
    int iValue;
    float fValue;
    EXPECT_CALL(mApiCaller, initialize(testing::_)).Times(1).WillOnce(testing::Return(true));
    EXPECT_CALL(mApiCaller, getCurrDisplaySettings(testing::_))
        .Times(3)
        .WillRepeatedly(testing::Return(false));
    EXPECT_CALL(mApiCaller, deinitialize()).Times(1);
    ASSERT_FALSE(qualitySettings.getHue(iValue));
    ASSERT_FALSE(qualitySettings.getContrast(iValue));
    ASSERT_FALSE(qualitySettings.getSaturation(fValue));
}

// Positive case.
TEST_F(QualitySettingsTest, getDisplaySetting_ApiGetterSucceeds)
{
    QualitySettings qualitySettings(mBrightnessSetting, mApiCaller);
    int iValue;
    float fValue;
    EXPECT_CALL(mApiCaller, initialize(testing::_)).Times(1).WillOnce(testing::Return(true));
    EXPECT_CALL(mApiCaller, getCurrDisplaySettings(testing::_))
        .Times(3)
        .WillRepeatedly(testing::Return(true));
    EXPECT_CALL(mApiCaller, deinitialize()).Times(1);
    ASSERT_TRUE(qualitySettings.getHue(iValue));
    ASSERT_TRUE(qualitySettings.getContrast(iValue));
    ASSERT_TRUE(qualitySettings.getSaturation(fValue));
}

// Negative case. Assert that a display setting setter will not proceed if its input value is
// out of the setting's range.
TEST_F(QualitySettingsTest, setDisplaySetting_InputValueIsOutOfRange)
{
    QualitySettings qualitySettings(mBrightnessSetting, mApiCaller);
    EXPECT_CALL(mApiCaller, initialize(testing::_)).Times(0);
    EXPECT_CALL(mApiCaller, setDisplaySetting(testing::_, testing::_)).Times(0);
    EXPECT_CALL(mApiCaller, deinitialize()).Times(0);
    ASSERT_FALSE(qualitySettings.setHue(HUE_MIN - 3));
    ASSERT_FALSE(qualitySettings.setContrast(CONTRAST_MIN - 3));
    ASSERT_FALSE(qualitySettings.setSaturation(SATURATION_MIN - 3));
}

// Negative case. Assert that a display setting setter will not proceed if Display API
// initialization fails.
TEST_F(QualitySettingsTest, setDisplaySetting_ApiInitFails)
{
    QualitySettings qualitySettings(mBrightnessSetting, mApiCaller);
    EXPECT_CALL(mApiCaller, initialize(testing::_)).Times(3).WillRepeatedly(testing::Return(false));
    EXPECT_CALL(mApiCaller, setDisplaySetting(testing::_, testing::_)).Times(0);
    EXPECT_CALL(mApiCaller, deinitialize()).Times(0);
    ASSERT_FALSE(qualitySettings.setHue(HUE_MIN));
    ASSERT_FALSE(qualitySettings.setContrast(CONTRAST_MIN));
    ASSERT_FALSE(qualitySettings.setSaturation(SATURATION_MIN));
}

// Negative case. Assert that, while trying to set a display setting value via Display API,
// the API initialization succeeds, but the writing operation itself fails.
TEST_F(QualitySettingsTest, setDisplaySetting_ApiSetterFails)
{
    QualitySettings qualitySettings(mBrightnessSetting, mApiCaller);
    EXPECT_CALL(mApiCaller, initialize(testing::_)).Times(1).WillOnce(testing::Return(true));
    EXPECT_CALL(mApiCaller, setDisplaySetting(testing::_, testing::_))
        .Times(3)
        .WillRepeatedly(testing::Return(false));
    EXPECT_CALL(mApiCaller, deinitialize()).Times(1);
    ASSERT_FALSE(qualitySettings.setHue(HUE_MIN));
    ASSERT_FALSE(qualitySettings.setContrast(CONTRAST_MIN));
    ASSERT_FALSE(qualitySettings.setSaturation(SATURATION_MIN));
}

// Positive case.
TEST_F(QualitySettingsTest, setDisplaySetting_ApiSetterSucceeds)
{
    QualitySettings qualitySettings(mBrightnessSetting, mApiCaller);
    EXPECT_CALL(mApiCaller, initialize(testing::_)).Times(1).WillOnce(testing::Return(true));
    EXPECT_CALL(mApiCaller, setDisplaySetting(testing::_, testing::_))
        .Times(3)
        .WillRepeatedly(testing::Return(true));
    EXPECT_CALL(mApiCaller, deinitialize()).Times(1);
    ASSERT_TRUE(qualitySettings.setHue(HUE_MIN));
    ASSERT_TRUE(qualitySettings.setContrast(CONTRAST_MIN));
    ASSERT_TRUE(qualitySettings.setSaturation(SATURATION_MIN));
}

// Negative case.
TEST_F(QualitySettingsTest, BrightnessHandlerFails)
{
    QualitySettings qualitySettings(mBrightnessSetting, mApiCaller);
    EXPECT_CALL(mBrightnessSetting, getBrightness(testing::_))
        .Times(1)
        .WillOnce(testing::Return(false));
    EXPECT_CALL(mBrightnessSetting, setBrightness(testing::_))
        .Times(1)
        .WillOnce(testing::Return(false));
    int brightness;
    ASSERT_FALSE(qualitySettings.getBrightness(brightness));
    ASSERT_FALSE(qualitySettings.setBrightness(BRIGHTNESS_MIN));
}

// Positive case.
TEST_F(QualitySettingsTest, BrightnessHandlerSucceeds)
{
    QualitySettings qualitySettings(mBrightnessSetting, mApiCaller);
    EXPECT_CALL(mBrightnessSetting, getBrightness(testing::_))
        .Times(1)
        .WillOnce(testing::Return(true));
    EXPECT_CALL(mBrightnessSetting, setBrightness(testing::_))
        .Times(1)
        .WillOnce(testing::Return(true));
    int brightness;
    ASSERT_TRUE(qualitySettings.getBrightness(brightness));
    ASSERT_TRUE(qualitySettings.setBrightness(BRIGHTNESS_MIN));
}

// Test a function which converts a value from one range to a value of another range.
TEST_F(QualitySettingsTest, valuesConversion_int2int)
{
    int output = 0;
    bool convStatus = false;

    // Positive cases.

    convStatus = QualitySettings::convertSettingValue<int, int>(11, output, -180, 180, -180, 180);
    EXPECT_TRUE(convStatus);
    EXPECT_EQ(output, 11);

    convStatus = QualitySettings::convertSettingValue<int, int>(31, output, -500, 469, 0, 180);
    EXPECT_TRUE(convStatus);
    EXPECT_EQ(output, 97);

    // Negative cases.

    convStatus = QualitySettings::convertSettingValue<int, int>(42, output, 1, 10, 500, -700);
    EXPECT_FALSE(convStatus);

    convStatus = QualitySettings::convertSettingValue<int, int>(42, output, 200, -10, 0, 180);
    EXPECT_FALSE(convStatus);

    convStatus = QualitySettings::convertSettingValue<int, int>(42, output, 500, 700, 500, -700);
    EXPECT_FALSE(convStatus);
}

TEST_F(QualitySettingsTest, valuesConversion_int2float)
{
    float output = 0;
    bool convStatus = false;

    // Positive cases.

    convStatus = QualitySettings::convertSettingValue<int, float>(1, output, -1, 1, -1.0, 1.0);
    EXPECT_TRUE(convStatus);
    EXPECT_FLOAT_EQ(output, 1.0);

    convStatus = QualitySettings::convertSettingValue<int, float>(37, output, 0, 100, -1.0, 1.0);
    EXPECT_TRUE(convStatus);
    EXPECT_FLOAT_EQ(output, -0.26);

    convStatus = QualitySettings::convertSettingValue<int, float>(50, output, CONTRAST_MIN,
                                                                  CONTRAST_MAX, 0.f, 100.f);
    EXPECT_TRUE(convStatus);
    EXPECT_FLOAT_EQ(output, 50.f);

    // Negative cases.

    convStatus = QualitySettings::convertSettingValue<int, float>(42, output, 1, 10, 0.0, 180.45);
    EXPECT_FALSE(convStatus);

    convStatus = QualitySettings::convertSettingValue<int, float>(42, output, 10, -50, 0.0, 180.45);
    EXPECT_FALSE(convStatus);

    convStatus = QualitySettings::convertSettingValue<int, float>(42, output, 10, 50, 180.45, 0.0);
    EXPECT_FALSE(convStatus);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
