/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TrailerSettingsManager.h"
#include "CpuComInteraction/TrailerSettingsHandlers/TrailerSettingsData.h"

using namespace android;
using namespace android::binder;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

// Messages to be used as part of exceptions for Java clients:
namespace trailer_settings_manager_err_msg {
const char* TRAILER_SETTINGS_LISTENER_IS_NULL = "Trailer settings listener is null";
const char* TRAILER_SETTINGS_STATUS_LISTENER_IS_NULL = "Trailer settings status listener is null";
const char* TRAILER_SETTINGS_DATA_NOTIFICATION_FILED = "Trailer settings data notification filed";
const char* AIDL_RETURN_IS_NOT_INITIALIZED = "Returned value is not initialized";
}  // namespace trailer_settings_manager_err_msg

TrailerSettingsManager::TrailerSettingsManager(
    TrailerSettingsManager::ITrailerSettingsSubscription& trailerSettingsSubscription,
    TrailerSettingsManager::ITrailerSettingsStatusSubscription& trailerSettingStatusSubscription,
    ITrailerSettingsVcpuNotifier& trailerSurroundSettingNotifier,
    ITrailerConnectedStatusProvider& trailerConnectedStatusProvider)
    : mTrailerSettingsSubscription{trailerSettingsSubscription}
    , mTrailerSettingStatusSubscription{trailerSettingStatusSubscription}
    , mTrailerSurroundSettingNotifier{trailerSurroundSettingNotifier}
    , mTrailerConnctedStatusProvider{trailerConnectedStatusProvider}
{
}

android::binder::Status TrailerSettingsManager::addTrailerSettingsListener(
    const ::android::sp<ITrailerSettingsListener>& listener)
{
    Status status{Status::ok()};
    MLOGI(LogFuncId::NRVC, LogId::TrailerSettingsManager_addTrailerSettingsListener);
    if (listener.get()) {
        mTrailerSettingsSubscription.addSubscriber(listener);
    }
    else {
        status = Status::fromServiceSpecificError(
            Status::EX_SERVICE_SPECIFIC,
            trailer_settings_manager_err_msg::TRAILER_SETTINGS_LISTENER_IS_NULL);
        MLOGW(
            LogFuncId::NRVC,
            LogId::
                TrailerSettingsManager_addTrailerSettingsListener_trailer_settings_listener_is_nullptr);
    }

    return status;
}

android::binder::Status TrailerSettingsManager::removeTrailerSettingsListener(
    const ::android::sp<ITrailerSettingsListener>& listener)
{
    Status status{Status::ok()};
    MLOGI(LogFuncId::NRVC, LogId::TrailerSettingsManager_removeTrailerSettingsListener);
    if (listener.get()) {
        mTrailerSettingsSubscription.removeSubscriber(listener);
    }
    else {
        status = Status::fromServiceSpecificError(
            Status::EX_SERVICE_SPECIFIC,
            trailer_settings_manager_err_msg::TRAILER_SETTINGS_LISTENER_IS_NULL);
        MLOGW(
            LogFuncId::NRVC,
            LogId::
                TrailerSettingsManager_removeTrailerSettingsListener_trailer_settings_listener_is_nullptr);
    }
    return status;
}

android::binder::Status TrailerSettingsManager::addTrailerSettingsStatusListener(
    const ::android::sp<ITrailerSettingsStatusListener>& listener)
{
    Status status{Status::ok()};
    MLOGI(LogFuncId::NRVC, LogId::TrailerSettingsManager_addTrailerSettingsStatusListener);
    if (listener.get()) {
        mTrailerSettingStatusSubscription.addSubscriber(listener);
    }
    else {
        status = Status::fromServiceSpecificError(
            Status::EX_SERVICE_SPECIFIC,
            trailer_settings_manager_err_msg::TRAILER_SETTINGS_STATUS_LISTENER_IS_NULL);
        MLOGW(
            LogFuncId::NRVC,
            LogId::
                TrailerSettingsManager_addTrailerSettingsStatusListener_trailer_status_settings_listener_is_nullptr);
    }

    return status;
}

android::binder::Status TrailerSettingsManager::removeTrailerSettingsStatusListener(
    const ::android::sp<ITrailerSettingsStatusListener>& listener)
{
    Status status{Status::ok()};
    MLOGI(LogFuncId::NRVC, LogId::TrailerSettingsManager_removeTrailerSettingsStatusListener);
    if (listener.get()) {
        mTrailerSettingStatusSubscription.removeSubscriber(listener);
    }
    else {
        status = Status::fromServiceSpecificError(
            Status::EX_SERVICE_SPECIFIC,
            trailer_settings_manager_err_msg::TRAILER_SETTINGS_STATUS_LISTENER_IS_NULL);
        MLOGW(
            LogFuncId::NRVC,
            LogId::
                TrailerSettingsManager_removeTrailerSettingsStatusListener_trailer_status_settings_listener_is_nullptr);
    }
    return status;
}

Status TrailerSettingsManager::setTrailerSettings(const TrailerSettings& trailerSettings)
{
    Status status{Status::ok()};
    do {
        TrailerSettingsData data{static_cast<uint16_t>(trailerSettings.getHeight()),
                                 static_cast<uint16_t>(trailerSettings.getLength()),
                                 static_cast<ETrailerType>(trailerSettings.getType()),
                                 static_cast<uint16_t>(trailerSettings.getWidth())};

        MLOGD(LogFuncId::NRVC, LogId::TrailerSettingsManager_setTrailerSettings,
              static_cast<uint16_t>(data.height), static_cast<uint16_t>(data.width),
              static_cast<uint16_t>(data.length), static_cast<uint8_t>(data.type));

        if (!mTrailerSurroundSettingNotifier.notifyTrailerSettings(data)) {
            status = Status::fromServiceSpecificError(
                Status::EX_SERVICE_SPECIFIC,
                trailer_settings_manager_err_msg::TRAILER_SETTINGS_DATA_NOTIFICATION_FILED);

            MLOGW(LogFuncId::NRVC,
                  LogId::TrailerSettingsManager_setTrailerSettings_notification_filed);

            break;
        }

    } while (false);

    return status;
}

Status TrailerSettingsManager::getTrailerConnectedStatus(int32_t* _aidl_return)
{
    Status ret = Status::ok();
    MLOGD(LogFuncId::NRVC, LogId::TrailerSettingsManager_getConnectedStatus);

    if (nullptr == _aidl_return) {
        MLOGW(
            LogFuncId::NRVC,
            LogId::
                TrailerSettingsManager_getConnectedStatus_Cant_return_connected_status_aidl_return_is_null);
        ret = Status::fromServiceSpecificError(
            Status::EX_SERVICE_SPECIFIC,
            trailer_settings_manager_err_msg::AIDL_RETURN_IS_NOT_INITIALIZED);
    }
    else {
        int32_t connetionStatus{
            static_cast<int32_t>(mTrailerConnctedStatusProvider.getTrailerConnectedStatus())};
        *_aidl_return = connetionStatus;
        MLOGI(LogFuncId::NRVC,
              LogId::TrailerSettingsManager_getConnectedStatus_Returning_connected_status,
              static_cast<uint32_t>(connetionStatus));
    }

    return ret;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
