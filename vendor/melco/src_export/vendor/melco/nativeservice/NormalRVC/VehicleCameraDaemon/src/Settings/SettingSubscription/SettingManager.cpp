/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SettingManager.h"
#include "Log/VehicleCameraDaemonLog.h"

#include "Settings/SettingsConstants.h"
#include <utils/String8.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

// Messages to be used as part of exceptions for Java clients:
namespace err_msg {
const char* AIDL_RETURN_IS_NOT_INITIALIZED = "Returned value is not initialized";
const char* WRONG_SETTING_VALUE = "Wrong setting value specified";
const int32_t WRONG_SETTING = -1;
const std::unordered_map<int32_t, const char*> SETTING_NAMES{
    {err_msg::WRONG_SETTING, "Wrong"},
    {ISettingManager::DELAY_SETTING, "Delay"},
    {ISettingManager::GUIDELINE_SETTING, "Guideline"},
    {ISettingManager::SVC_DELAY_SETTING, "SVCDelay"},
    {ISettingManager::SVC_GUIDELINE_SETTING, "SVCGuideline"},
    {ISettingManager::FRONT_GUIDELINE_SETTING, "FrontGuideline"},
    {ISettingManager::CHMSL_GUIDELINE, "CHMSLGuideline"},
    {ISettingManager::DYNAMIC_CHMSL_CENTERLINE, "DynamicCHMSLCenterline"},
    {ISettingManager::VIRTUAL_WALL_SETTING, "VirtualWall"},
    {ISettingManager::SWING_DOORS_SETTING, "SwingDoors"},
    {ISettingManager::STATIC_GUIDELINE_SETTING, "StaticGuideline"},
    {ISettingManager::PARK_SENSE_SETTING, "ParkSense"}};
}  // namespace err_msg

using android::binder::Status;

SettingManager::SettingManager(std::shared_ptr<SettingsHolder> settingsHolder,
                               ISettingSubscription& settingSubscription,
                               IAuxBtnSubscription& auxSubscription)
    : mSettingsHolder{settingsHolder}
    , mSettingSubscription{settingSubscription}
    , mAuxSubscription{auxSubscription}
{
}

Status SettingManager::getSVCDelaySetting(bool* _aidl_return)
{
    return getSetting(SVC_DELAY_SETTING, _aidl_return);
}

Status SettingManager::setSVCDelaySetting(bool enable)
{
    return setSetting(SVC_DELAY_SETTING, enable);
}

Status SettingManager::getSVCGuidelineSetting(bool* _aidl_return)
{
    return getSetting(SVC_GUIDELINE_SETTING, _aidl_return);
}

Status SettingManager::setSVCGuidelineSetting(bool enable)
{
    return setSetting(SVC_GUIDELINE_SETTING, enable);
}

Status SettingManager::getVirtualWallSetting(bool* _aidl_return)
{
    return getSetting(VIRTUAL_WALL_SETTING, _aidl_return);
}

Status SettingManager::setVirtualWallSetting(bool enable)
{
    return setSetting(VIRTUAL_WALL_SETTING, enable);
}

Status SettingManager::getCHMSLGuidelineSetting(bool* _aidl_return)
{
    return getSetting(CHMSL_GUIDELINE, _aidl_return);
}

Status SettingManager::setCHMSLGuidelineSetting(bool enable)
{
    return setSetting(CHMSL_GUIDELINE, enable);
}

Status SettingManager::getDynamicCHMSLCenterlineSetting(bool* _aidl_return)
{
    return getSetting(DYNAMIC_CHMSL_CENTERLINE, _aidl_return);
}

Status SettingManager::setDynamicCHMSLCenterlineSetting(bool enable)
{
    return setSetting(DYNAMIC_CHMSL_CENTERLINE, enable);
}

Status SettingManager::getFrontGuidelineSetting(bool* _aidl_return)
{
    return getSetting(FRONT_GUIDELINE_SETTING, _aidl_return);
}

Status SettingManager::setFrontGuidelineSetting(bool enable)
{
    return setSetting(FRONT_GUIDELINE_SETTING, enable);
}

Status SettingManager::getSetting(int32_t setting, bool* _aidl_return)
{
    int32_t settingId = setting;
    auto result = Status::ok();

    if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC, LogId::SettingManager_getSetting_type_aidl_return_is_null);
        result = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                                  err_msg::AIDL_RETURN_IS_NOT_INITIALIZED);
    }
    else if (mSettingsHolder) {
        auto value = mSettingsHolder->getSetting(static_cast<ESettingType>(settingId))
                         .template get<EVehicleSettingStatus>();

        if (value) {
            *_aidl_return = (*value == EVehicleSettingStatus::ON);
        }
        else {
            result = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                                      err_msg::WRONG_SETTING_VALUE);
            settingId = err_msg::WRONG_SETTING;
        }
        MLOGI(LogFuncId::NRVC, LogId::SettingManager_getSetting_value, *_aidl_return,
              err_msg::SETTING_NAMES.at(settingId), setting);
    }

    return result;
}

Status SettingManager::setSetting(int32_t setting, bool enable)
{
    int32_t settingId = setting;

    auto result = Status::ok();

    if (mSettingsHolder) {
        SettingsVariant variant;
        variant.set<EVehicleSettingStatus>(enable ? EVehicleSettingStatus::ON
                                                  : EVehicleSettingStatus::OFF);

        if (!mSettingsHolder->setSetting(static_cast<ESettingType>(settingId),
                                         std::move(variant))) {
            MLOGW(LogFuncId::NRVC, LogId::SettingManager_setSetting_wrong_setting_value,
                  static_cast<int32_t>(setting), static_cast<uint32_t>(DELAY_SETTING),
                  static_cast<uint32_t>(DYNAMIC_CHMSL_CENTERLINE));
            result = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                                      err_msg::WRONG_SETTING_VALUE);
            settingId = err_msg::WRONG_SETTING;
        }
    }

    MLOGI(LogFuncId::NRVC, LogId::SettingManager_setSetting_value, enable,
          err_msg::SETTING_NAMES.at(settingId), setting);
    return result;
}

Status SettingManager::addSettingsListener(const android::sp<ISettingsListener>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::SettingManager_addSettingsListener);
    mSettingSubscription.addSubscriber(listener);
    return Status::ok();
}

Status SettingManager::removeSettingsListener(const android::sp<ISettingsListener>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::SettingManager_removeSettingsListener);
    mSettingSubscription.removeSubscriber(listener);
    return Status::ok();
}

Status SettingManager::getAllSettings(int32_t* _aidl_return)
{
    auto result = Status::ok();
    if (nullptr == _aidl_return) {
        result = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                                  err_msg::AIDL_RETURN_IS_NOT_INITIALIZED);
    }
    else if (mSettingsHolder) {
        int32_t setting_mask = 0;

        std::vector<uint> settingTypes = {DELAY_SETTING,
                                          GUIDELINE_SETTING,
                                          SVC_DELAY_SETTING,
                                          SVC_GUIDELINE_SETTING,
                                          FRONT_GUIDELINE_SETTING,
                                          CHMSL_GUIDELINE,
                                          DYNAMIC_CHMSL_CENTERLINE,
                                          VIRTUAL_WALL_SETTING,
                                          SWING_DOORS_SETTING,
                                          STATIC_GUIDELINE_SETTING};

        for (const auto& item : settingTypes) {
            auto settingValue = mSettingsHolder->getSetting(static_cast<ESettingType>(item))
                                    .template get<EVehicleSettingStatus>();
            if (settingValue) {
                processMask(setting_mask, item, *settingValue);
            }
        }

        *_aidl_return = setting_mask;
    }
    return result;
}

void SettingManager::processMask(int32_t& mask, const int setting, EVehicleSettingStatus value)
{
    if (setting < 0) {
        MLOGE(LogFuncId::NRVC, LogId::SettingManager_processMask_maskOverflowError);
    }
    else {
        int32_t shiftedValue = (1 << static_cast<uint32_t>(setting));
        value == EVehicleSettingStatus::ON ? mask |= shiftedValue : mask &= ~shiftedValue;
    }
}

Status SettingManager::setAllSettings(int32_t settings_mask)
{
    for (size_t setting = 0; setting < sizeof(settings_mask) * 8; setting++) {
        if (settings_mask & (1 << setting)) {
            setSetting(setting, true);
        }
    }

    return Status::ok();
}

android::binder::Status SettingManager::setAuxButtonName(int32_t auxCam,
                                                         const ::android::String16& buttonName)
{
    Status result{Status::ok()};

    SettingsVariant value;
    value.set<std::string>(std::string(::android::String8(buttonName).string()));

    if (auxCam == ISettingManager::AUX_BTN_1_SETTING) {
        mSettingsHolder->setSetting(ESettingType::AUX_1_BUTTON_NAME, std::move(value));
    }
    else if (auxCam == ISettingManager::AUX_BTN_2_SETTING) {
        mSettingsHolder->setSetting(ESettingType::AUX_2_BUTTON_NAME, std::move(value));
    }

    return result;
}
android::binder::Status SettingManager::getAuxButtonName(int32_t auxCam,
                                                         ::android::String16* _aidl_return)
{
    auto result = Status::ok();

    if (nullptr == _aidl_return) {
        result = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                                  err_msg::AIDL_RETURN_IS_NOT_INITIALIZED);
    }
    else {
        std::shared_ptr<std::string> btnName{nullptr};

        if (auxCam == ISettingManager::AUX_BTN_1_SETTING) {
            btnName =
                mSettingsHolder->getSetting(ESettingType::AUX_1_BUTTON_NAME).get<std::string>();
        }
        else if (auxCam == ISettingManager::AUX_BTN_2_SETTING) {
            btnName =
                mSettingsHolder->getSetting(ESettingType::AUX_2_BUTTON_NAME).get<std::string>();
        }

        if (btnName) {
            *_aidl_return = ::android::String16((*btnName).c_str());
        }
    }

    return result;
}
android::binder::Status SettingManager::resetAuxButtonName(int32_t auxCam)
{
    auto result = Status::ok();

    SettingsVariant value;

    if (auxCam == ISettingManager::AUX_BTN_1_SETTING) {
        value.set<std::string>(AUX1_BTN_DEFAULT_NAME);
        mSettingsHolder->setSetting(ESettingType::AUX_1_BUTTON_NAME, std::move(value));
    }
    else if (auxCam == ISettingManager::AUX_BTN_2_SETTING) {
        value.set<std::string>(AUX2_BTN_DEFAULT_NAME);
        mSettingsHolder->setSetting(ESettingType::AUX_2_BUTTON_NAME, std::move(value));
    }

    return result;
}
android::binder::Status SettingManager::addAuxButtonNameListener(
    const android::sp<IAuxButtonNameListener>& listener)
{
    mAuxSubscription.addSubscriber(listener);
    return Status::ok();
}
android::binder::Status SettingManager::removeAuxButtonNameListener(
    const android::sp<IAuxButtonNameListener>& listener)
{
    mAuxSubscription.removeSubscriber(listener);
    return Status::ok();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
