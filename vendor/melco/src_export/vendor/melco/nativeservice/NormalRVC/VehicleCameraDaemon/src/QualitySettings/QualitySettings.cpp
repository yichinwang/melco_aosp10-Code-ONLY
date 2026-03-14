/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "QualitySettings.h"

#include <cstring>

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

}  // namespace

QualitySettings::QualitySettings(IBrightnessSetting& brightnessSetting,
                                 IDisplayAPIProxy& displayAPIProxy)
    : mIBrightnessSetting{brightnessSetting}
    , mIDispAPIProxy{displayAPIProxy}
    , mIsInitialized{false}
    , mRanges{}
{
}

QualitySettings::~QualitySettings()
{
    if (mIsInitialized) {
        mIDispAPIProxy.deinitialize();
    }
}

bool QualitySettings::initialize() const
{
    if (!mIsInitialized) {
        mIsInitialized = mIDispAPIProxy.initialize(mRanges);
    }
    return mIsInitialized;
}

bool QualitySettings::validateHueRange(int hue)
{
    bool ret = true;
    if (hue < HUE_MIN || hue > HUE_MAX) {
        ret = false;
        MLOGW(LogFuncId::NRVC, LogId::QualitySettings_validateHueRange_hue_isnt_in_range,
              static_cast<int32_t>(hue));
    }

    return ret;
}

bool QualitySettings::convertHueToRange(int input, int& output)
{
    bool ret = false;
    if (convertSettingValue<int, int>(input, output, HUE_MIN, HUE_MAX, mRanges.hue.min_val,
                                      mRanges.hue.max_val)) {
        ret = true;
        MLOGD(LogFuncId::NRVC, LogId::QualitySettings_convertHueToRange_input_value_converted_to,
              static_cast<int32_t>(input), static_cast<int32_t>(output));
    }
    return ret;
}

bool QualitySettings::validateContrastRange(int contrast)
{
    bool ret = true;

    if (contrast < CONTRAST_MIN || contrast > CONTRAST_MAX) {
        ret = false;
        MLOGW(LogFuncId::NRVC, LogId::QualitySettings_validateContrastRange_contrast_isnt_in_range,
              static_cast<int32_t>(contrast));
    }

    return ret;
}

bool QualitySettings::convertContrastToRange(int input, float& output)
{
    bool ret = false;
    if (convertSettingValue<int, float>(input, output, CONTRAST_MIN, CONTRAST_MAX,
                                        mRanges.contrast.min_val, mRanges.contrast.max_val)) {
        ret = true;
        MLOGD(LogFuncId::NRVC,
              LogId::QualitySettings_convertContrastToRange_input_value_converted_to,
              static_cast<int32_t>(input), static_cast<float>(output));
    }

    return ret;
}

bool QualitySettings::validateSaturationRange(float saturation)
{
    bool ret = true;

    if (saturation < SATURATION_MIN || saturation > SATURATION_MAX) {
        ret = false;
        MLOGW(LogFuncId::NRVC,
              LogId::QualitySettings_validateSaturationRange_saturation_isnt_in_range,
              static_cast<float>(saturation));
    }
    return ret;
}

bool QualitySettings::convertSaturationToRange(float input, float& output)
{
    bool ret = false;
    if (convertSettingValue<float, float>(input, output, SATURATION_MIN, SATURATION_MAX,
                                          mRanges.saturation.min_val, mRanges.saturation.max_val)) {
        ret = true;
        MLOGD(LogFuncId::NRVC,
              LogId::QualitySettings_convertSaturationToRange_input_value_converted_to,
              static_cast<float>(input), static_cast<float>(output));
    }
    return ret;
}

bool QualitySettings::getHue(int& hue) const
{
    bool ret = false;
    disp_pa_config config = {};

    if (initialize() && mIDispAPIProxy.getCurrDisplaySettings(config)) {
        if (convertSettingValue<int, int>(config.data.hue, hue, mRanges.hue.min_val,
                                          mRanges.hue.max_val, HUE_MIN, HUE_MAX)) {
            MLOGI(LogFuncId::NRVC, LogId::QualitySettings_getHue, hue);
            ret = true;
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::QualitySettings_failed_to_get_hue);
    }

    return ret;
}

bool QualitySettings::getContrast(int& contrast) const
{
    bool ret = false;
    disp_pa_config config = {};

    if (initialize() && mIDispAPIProxy.getCurrDisplaySettings(config)) {
        if (convertSettingValue<float, int>(config.data.contrast, contrast,
                                            mRanges.contrast.min_val, mRanges.contrast.max_val,
                                            CONTRAST_MIN, CONTRAST_MAX)) {
            MLOGI(LogFuncId::NRVC, LogId::QualitySettings_getContrast, contrast);
            ret = true;
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::QualitySettings_failed_to_get_contrast);
    }

    return ret;
}

bool QualitySettings::getSaturation(float& saturation) const
{
    bool ret = false;
    disp_pa_config config = {};

    if (initialize() && mIDispAPIProxy.getCurrDisplaySettings(config)) {
        if (convertSettingValue<float, float>(
                config.data.saturation, saturation, mRanges.saturation.min_val,
                mRanges.saturation.max_val, SATURATION_MIN, SATURATION_MAX)) {
            MLOGI(LogFuncId::NRVC, LogId::QualitySettings_getSaturation, saturation);
            ret = true;
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::QualitySettings_failed_to_get_saturation);
    }
    return ret;
}

bool QualitySettings::getBrightness(int& brightness) const
{
    bool ret = false;

    uint8_t temp = 0;
    if (mIBrightnessSetting.getBrightness(temp)) {
        MLOGI(LogFuncId::NRVC, LogId::QualitySettings_getBrightness, temp);
        brightness = temp;
        ret = true;
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::QualitySettings_getBrightness_IBrightnessSetting_getBrightness_error);
    }
    return ret;
}

bool QualitySettings::setBrightness(int brightness)
{
    bool ret = false;

    if (brightness > UINT8_MAX)
        brightness = UINT8_MAX;
    else if (brightness < 0)
        brightness = 0;

    if (mIBrightnessSetting.setBrightness(static_cast<uint8_t>(brightness))) {
        MLOGD(LogFuncId::NRVC, LogId::QualitySettings_setBrightness, brightness);
        ret = true;
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::QualitySettings_setBrightness_IBrightnessSetting_setBrightness_error);
    }
    return ret;
}

bool QualitySettings::setDisplayQualitySettings(int contrast, int hue, float saturation)
{
    bool ret = false;
    float apiContrast = 0;
    int apiHue = 0;
    float apiSaturation = 0;

    disp_pa_config config = {};

    if (initialize() && mIDispAPIProxy.getCurrDisplaySettings(config)) {
        do {
            if (!validateContrastRange(contrast) || !validateHueRange(hue) ||
                !validateSaturationRange(saturation))
                break;

            if (!convertContrastToRange(contrast, apiContrast) || !convertHueToRange(hue, apiHue) ||
                !convertSaturationToRange(saturation, apiSaturation))
                break;

            config.data.contrast = apiContrast;
            config.data.hue = apiHue;
            config.data.saturation = apiSaturation;

            if (mIDispAPIProxy.setAllDisplaySettings(config)) {
                ret = true;
            }
        } while (false);
    }
    else {
        MLOGW(
            LogFuncId::NRVC,
            LogId::QualitySettings_setDisplayQualitySettings_failed_to_set_contrast_hue_saturation);
    }

    return ret;
}

bool QualitySettings::getDisplayQualitySettings(int& contrast, int& hue, float& saturation)
{
    bool ret = false;
    disp_pa_config config = {};

    if (initialize() && mIDispAPIProxy.getCurrDisplaySettings(config)) {
        if (convertSettingValue<float, int>(config.data.contrast, contrast,
                                            mRanges.contrast.min_val, mRanges.contrast.max_val,
                                            CONTRAST_MIN, CONTRAST_MAX) &&
            convertSettingValue<int, int>(config.data.hue, hue, mRanges.hue.min_val,
                                          mRanges.hue.max_val, HUE_MIN, HUE_MAX) &&
            convertSettingValue<float, float>(
                config.data.saturation, saturation, mRanges.saturation.min_val,
                mRanges.saturation.max_val, SATURATION_MIN, SATURATION_MAX)) {
            ret = true;
        }
    }

    if (false == ret) {
        MLOGW(
            LogFuncId::NRVC,
            LogId::QualitySettings_getDisplayQualitySettings_failed_to_get_contrast_hue_saturation);
    }

    return ret;
}  // namespace normalrvc

bool QualitySettings::setHue(int hue)
{
    bool ret = false;

    if (validateHueRange(hue) && initialize()) {
        int apiHue = 0;
        if (convertHueToRange(hue, apiHue)) {
            if (mIDispAPIProxy.setDisplaySetting(DisplaySetting::HUE, (float)apiHue)) {
                MLOGD(LogFuncId::NRVC, LogId::QualitySettings_setHue_success);
                ret = true;
            }
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::QualitySettings_failed_to_set_hue);
    }

    return ret;
}

bool QualitySettings::setContrast(int contrast)
{
    bool ret = false;

    if (validateContrastRange(contrast) && initialize()) {
        float apiContrast = 0;

        if (convertContrastToRange(contrast, apiContrast)) {
            if (mIDispAPIProxy.setDisplaySetting(DisplaySetting::CONTRAST, apiContrast)) {
                MLOGD(LogFuncId::NRVC, LogId::QualitySettings_setContrast_success);
                ret = true;
            }
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::QualitySettings_failed_to_set_contrast);
    }
    return ret;
}

bool QualitySettings::setSaturation(float saturation)
{
    bool ret = false;

    if (validateSaturationRange(saturation) && initialize()) {
        float apiSaturation = 0;
        if (convertSaturationToRange(saturation, apiSaturation)) {
            if (mIDispAPIProxy.setDisplaySetting(DisplaySetting::SATURATION, apiSaturation)) {
                MLOGD(LogFuncId::NRVC, LogId::QualitySettings_setSaturation_success);
                ret = true;
            }
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::QualitySettings_failed_to_set_saturation);
    }
    return ret;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
