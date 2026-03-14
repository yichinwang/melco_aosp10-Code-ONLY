/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AndroidPropertyBackupHandler.h"

#include "Settings/SettingsConstants.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
EVehicleSettingStatus convertToSettingStatus(const std::string& text)
{
    return text == ON_VALUE ? EVehicleSettingStatus::ON : EVehicleSettingStatus::OFF;
}

const std::string& convertToString(EVehicleSettingStatus status)
{
    return status == EVehicleSettingStatus::ON ? ON_VALUE : OFF_VALUE;
}
}  // namespace

AndroidPropertyBackupHandler::AndroidPropertyBackupHandler(ESettingType settingsType,
                                                           IAndroidInit& propertyProvider,
                                                           const std::string& propertyName,
                                                           EVehicleSettingStatus defaultValue)
    : BaseSettingHandler{settingsType}
    , mPropertyProvider{propertyProvider}
    , mPropertyName{propertyName}
{
    std::string readValue;
    if (mPropertyProvider.propertyGet(mPropertyName, readValue)) {
        mResValue.set<EVehicleSettingStatus>(convertToSettingStatus(readValue));
        MLOGI(LogFuncId::NRVC, LogId::AndroidPropertyBackupHandler_create_propertyGet,
              static_cast<int32_t>(settingsType), readValue.c_str());
    }
    else {
        mPropertyProvider.propertySet(mPropertyName, convertToString(defaultValue));
        MLOGI(LogFuncId::NRVC, LogId::AndroidPropertyBackupHandler_create_propertySet,
              static_cast<int32_t>(settingsType), static_cast<int32_t>(defaultValue));
        mResValue.set<EVehicleSettingStatus>(std::move(defaultValue));
    }
}

bool AndroidPropertyBackupHandler::setValue(const SettingsVariant& value)
{
    bool result = false;

    auto inputValue = value.get<EVehicleSettingStatus>();
    auto storeValue = mResValue.get<EVehicleSettingStatus>();

    MLOGI(LogFuncId::NRVC, LogId::AndroidPropertyBackupHandler_setValue_start,
          static_cast<int32_t>(*inputValue), static_cast<int32_t>(*storeValue));

    if (BaseSettingHandler::setValue(value)) {
        EVehicleSettingStatus settingsValue = *inputValue;

        MLOGI(LogFuncId::NRVC, LogId::AndroidPropertyBackupHandler_setValue_notify,
              static_cast<int32_t>(mSettingsType), static_cast<int32_t>(settingsValue));

        result = true;
    }

    return result;
}

void AndroidPropertyBackupHandler::setBackupValue(const SettingsVariant& value)
{
    auto inputValue = value.get<EVehicleSettingStatus>();
    EVehicleSettingStatus settingsValue = *inputValue;

    mPropertyProvider.propertySet(mPropertyName, convertToString(settingsValue));

    setValue(value);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
