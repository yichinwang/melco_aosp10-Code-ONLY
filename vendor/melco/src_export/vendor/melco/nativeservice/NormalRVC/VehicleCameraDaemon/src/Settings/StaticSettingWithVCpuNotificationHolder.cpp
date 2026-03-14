/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "StaticSettingWithVCpuNotificationHolder.h"

namespace com::mitsubishielectric::ahu::normalrvc {

StaticSettingWithVCpuNotificationHolder::StaticSettingWithVCpuNotificationHolder(
    ESettingType settingsType,
    EVehicleSettingStatus defaultValue,
    std::shared_ptr<GridlineSender> gridlineSender)
    : mSettingsType{settingsType}
    , mGridLineSender{gridlineSender}
{
    mResValue.set<EVehicleSettingStatus>(std::move(defaultValue));
}

void StaticSettingWithVCpuNotificationHolder::addHandler(ISettingChangeListener&) {}

void StaticSettingWithVCpuNotificationHolder::removeHandler(ISettingChangeListener&) {}

SettingsVariant StaticSettingWithVCpuNotificationHolder::getValue() const { return mResValue; }

bool StaticSettingWithVCpuNotificationHolder::setValue(const SettingsVariant&) { return false; }

void StaticSettingWithVCpuNotificationHolder::setBackupValue(const SettingsVariant&) {}

void StaticSettingWithVCpuNotificationHolder::onPowerStateChanged(bool active)
{
    if (active) {
        mGridLineSender->onSettingChanged(mSettingsType, mResValue);
    }
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
