/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VcpuSettingHandlerWithCommunication.h"
#include "Settings/SettingsConstants.h"

#include "Log/VehicleCameraDaemonLog.h"

#include <chrono>

const std::chrono::duration<double> T_SEND = std::chrono::milliseconds(100);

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

VcpuSettingHandlerWithCommunication::VcpuSettingHandlerWithCommunication(
    ESettingType settingsType,
    IAndroidInit& propertyProvider,
    const std::string& propertyName,
    EVehicleSettingStatus defaultValue,
    uint8_t index,
    std::shared_ptr<ISettingChangeListener> vcpuRequesterForChange)
    : BaseSettingHandler{settingsType}
    , mPropertyProvider{propertyProvider}
    , mPropertyName{propertyName}
    , mSettingDefaultValue{defaultValue}
    , mIndex{index}
    , mVcpuRequesterForChange{vcpuRequesterForChange}
{
    std::string readValue;
    if (mPropertyProvider.propertyGet(mPropertyName, readValue)) {
        mResValue.set<EVehicleSettingStatus>(convertToSettingStatus(readValue));
    }
    else {
        mPropertyProvider.propertySet(mPropertyName, convertToString(defaultValue));
        mResValue.set<EVehicleSettingStatus>(std::move(defaultValue));
    }
}

void VcpuSettingHandlerWithCommunication::onPowerStateChanged(bool active)
{
    MLOGI(LogFuncId::NRVC, LogId::VcpuSettingHandlerWithCommunication_onPowerStateChanged_status,
          active, static_cast<int32_t>(mSettingsType));

    if (active) {
        std::string readValue;
        if (mPropertyProvider.propertyGet(mPropertyName, readValue)) {
            mResValue.set<EVehicleSettingStatus>(convertToSettingStatus(readValue));
        }
        else {
            mResValue.set<EVehicleSettingStatus>(std::move(mSettingDefaultValue));
        }

        Notifier::notifyListeners<&ISettingChangeListener::onSettingChanged>(mSettingsType,
                                                                             mResValue);
        if (mVcpuRequesterForChange) {
            mVcpuRequesterForChange->onSettingChanged(mSettingsType, mResValue);
        }
    }
}

void VcpuSettingHandlerWithCommunication::onData(const std::vector<uint8_t>& payload)
{
    MLOGI(LogFuncId::NRVC, LogId::VcpuSettingHandlerWithCommunication_onData_event,
          static_cast<int32_t>(mSettingsType));
    if (payload.size() > mIndex) {
        EVehicleSettingStatus readStatus{static_cast<EVehicleSettingStatus>(payload[mIndex])};
        MLOGI(LogFuncId::NRVC, LogId::VcpuSettingHandlerWithCommunication_onData_with_payload,
              static_cast<int32_t>(mSettingsType));
        if (readStatus != EVehicleSettingStatus::UNDEFINED) {
            mCv.notify_one();
            if (*mResValue.get<EVehicleSettingStatus>() != readStatus) {
                MLOGI(LogFuncId::NRVC, LogId::VcpuSettingHandlerWithCommunication_onData_status,
                      static_cast<uint8_t>(readStatus));
                mResValue.set<EVehicleSettingStatus>(std::move(readStatus));
                mPropertyProvider.propertySet(
                    mPropertyName, convertToString(*mResValue.get<EVehicleSettingStatus>()));
                Notifier::notifyListeners<&ISettingChangeListener::onSettingChanged>(mSettingsType,
                                                                                     mResValue);
            }
        }
    }
}

bool VcpuSettingHandlerWithCommunication::setValue(const SettingsVariant& value)
{
    MLOGI(LogFuncId::NRVC, LogId::VcpuSettingHandlerWithCommunication_setValue_value_setted,
          static_cast<int32_t>(mSettingsType));

    bool result = false;

    if (mVcpuRequesterForChange) {
        mVcpuRequesterForChange->onSettingChanged(mSettingsType, value);
        MLOGI(LogFuncId::NRVC,
              LogId::VcpuSettingHandlerWithCommunication_setValue_gridlineSender_triggered,
              static_cast<int32_t>(mSettingsType));
    }
    std::unique_lock<std::mutex> lock(mMutex);
    if (mCv.wait_for(lock, T_SEND) == std::cv_status::timeout) {
        mResValue = value;
        mPropertyProvider.propertySet(mPropertyName,
                                      convertToString(*mResValue.get<EVehicleSettingStatus>()));
        Notifier::notifyListeners<&ISettingChangeListener::onSettingChanged>(mSettingsType,
                                                                             mResValue);

        result = true;

        MLOGI(LogFuncId::NRVC, LogId::VcpuSettingHandlerWithCommunication_setValue_timeout_expired,
              static_cast<int32_t>(mSettingsType));
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
