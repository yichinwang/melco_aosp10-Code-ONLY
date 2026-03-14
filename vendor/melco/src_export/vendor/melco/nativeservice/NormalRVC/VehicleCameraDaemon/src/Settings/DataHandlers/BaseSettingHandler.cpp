/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BaseSettingHandler.h"
#include "CpuComInteraction/EVehicleSettingStatus.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

BaseSettingHandler::BaseSettingHandler(ESettingType settingsType)
    : mSettingsType{settingsType}
{
}

void BaseSettingHandler::addHandler(ISettingChangeListener& listener) { addListener(listener); }

void BaseSettingHandler::removeHandler(ISettingChangeListener& listener)
{
    removeListener(listener);
}

SettingsVariant BaseSettingHandler::getValue() const { return mResValue; }

bool BaseSettingHandler::setValue(const SettingsVariant& value)
{
    bool result = false;
    auto inputValue = value.get<EVehicleSettingStatus>();
    auto storeValue = mResValue.get<EVehicleSettingStatus>();

    if (inputValue && *inputValue != EVehicleSettingStatus::UNDEFINED && storeValue &&
        *inputValue != *storeValue) {
        EVehicleSettingStatus settingsValue = *inputValue;

        mResValue.set<EVehicleSettingStatus>(std::move(settingsValue));

        notifyListeners<&ISettingChangeListener::onSettingChanged>(mSettingsType, value);
        result = true;
    }

    return result;
}

void BaseSettingHandler::setBackupValue(const SettingsVariant&) {}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
