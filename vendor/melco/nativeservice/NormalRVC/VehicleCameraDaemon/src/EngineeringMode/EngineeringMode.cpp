/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EngineeringMode.h"
#include "Camera/EventQueue/EventTypes/InternalCameraEventAdapter.h"
#include "EMConfigBuilder/ConfigBuilder.h"
#include "EMConfiguration/ICameraConfigList.h"
#include "EMWrapper/EMWrapperConfigFactory.h"
#include <com/mitsubishielectric/ahu/normalrvc/ICameraStatusListener.h>

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using android::sp;
using android::binder::Status;

EngineeringMode::EngineeringMode(IEMConfigBuilder& builder,
                                 IEMConfigurationManager& manager,
                                 std::weak_ptr<ICameraActor> cameraActor,
                                 IEMNormalModeSetting& EMNormalModeSetting,
                                 std::weak_ptr<IEventQueuePusher<ECameraEvent>> eventAdapter)
    : mEventWaiter{ECameraEvent::ECameraStarted, ECameraEvent::ECameraDeactivated,
                   "EngineeringModeWaiter"}
    , mIsEnabled{false}
    , mIsStarted{false}
    , mpConfigBuilder{builder}
    , mConfManager{manager}
    , mCameraActor{cameraActor}
    , mEMNormalModeSetting{EMNormalModeSetting}
    , mCameraEventAdapter{eventAdapter}
{
}

bool EngineeringMode::enable()
{
    std::lock_guard<std::mutex> lock{mMutex};

    MLOGD(LogFuncId::NRVC, LogId::EngineeringMode_enable);

    do {
        if (mIsEnabled) {
            MLOGD(LogFuncId::NRVC, LogId::EngineeringMode_enable_already_enabled);
            break;
        }

        sendActivatedEngModeEvent();

        mIsEnabled = mEventWaiter.execute([& actor = mCameraActor] {
            bool result{false};
            if (auto engActor = actor.lock()) {
                result = engActor->enable();
            }
            else {
                MLOGW(LogFuncId::NRVC, LogId::EngineeringMode_enable_engineeringMode_actor_is_null);
            }
            return result;
        });

        if (!mIsEnabled) {
            MLOGW(LogFuncId::NRVC, LogId::EngineeringMode_enable_Camera_failed_to_start);
            break;
        }

        MLOGD(LogFuncId::NRVC, LogId::EngineeringMode_enable_Camera_activated);

        notifyListeners<&IEngineeringModeStateListener::onEngineeringModeStateChange>(true);

    } while (false);

    return mIsEnabled;
}

bool EngineeringMode::isEnabled() const { return mIsEnabled; }

Status EngineeringMode::exportConfig(bool* _aidl_return)
{
    Status ret = Status::ok();

    MLOGI(LogFuncId::NRVC, LogId::EngineeringMode_exportConfig_startExportConfig);

    do {
        if (!_aidl_return) {
            MLOGW(LogFuncId::NRVC, LogId::EngineeringMode_exportConfig_outParameterNull);
            ret = Status::fromExceptionCode(Status::EX_ILLEGAL_ARGUMENT, "Can't store to nullptr");

            break;
        }

        *_aidl_return = false;

        if (!mIsEnabled) {
            MLOGW(LogFuncId::NRVC, LogId::EngineeringMode_exportConfig_notEnabledYet);
            ret = Status::fromExceptionCode(Status::EX_ILLEGAL_STATE,
                                            "Engineering mode is not enabled");

            break;
        }

        if (!mpConfigBuilder.saveConfig(true)) {
            MLOGW(LogFuncId::NRVC, LogId::EngineeringMode_exportConfig_saveFailed);

            break;
        }

        MLOGI(LogFuncId::NRVC, LogId::EngineeringMode_exportConfig_saveCompleted);

        *_aidl_return = true;
    } while (false);

    return ret;
}

Status EngineeringMode::endConfig(bool saveConfig)
{
    Status ret = Status::ok();

    std::lock_guard<std::mutex> lock{mMutex};

    do {
        if (!mIsEnabled) {
            MLOGW(LogFuncId::NRVC, LogId::EngineeringMode_endConfig_EM_isnt_enabled);
            ret = Status::fromExceptionCode(Status::EX_ILLEGAL_STATE);
            break;
        }
        if (auto engActor = mCameraActor.lock()) {
            if (engActor->disable()) {
                MLOGD(LogFuncId::NRVC, LogId::EngineeringMode_endConfig_Camera_stopped);
            }
            else {
                MLOGD(LogFuncId::NRVC, LogId::EngineeringMode_endConfig_Failed_to_stop_camera);
            }
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::EngineeringMode_endConfig_engineeringMode_actor_is_null);
        }

        if (!mpConfigBuilder.saveConfig(false)) {
            MLOGW(LogFuncId::NRVC, LogId::EngineeringMode_endConfig_failed_to_save_internal_Config);
        }

        if (saveConfig) {
            if (!mpConfigBuilder.saveCurrentConfig(mConfManager.getCurrentConfig())) {
                MLOGW(LogFuncId::NRVC,
                      LogId::EngineeringMode_endConfig_failed_to_save_currentConfig);
            }
        }

        if (mpCameraConfigList != nullptr) {
            MLOGD(LogFuncId::NRVC, LogId::EngineeringMode_endConfig_CameraConfigList_reset);
            mpCameraConfigList->reset();
            mpCameraConfigList.clear();
        }

        mConfigList.reset();
        mIsEnabled = false;

        if (!saveConfig) {
            notifyListeners<&IEngineeringModeStateListener::onEngineeringModeStateChange>(false);
        }

        if (mIsStarted) {
            mEMNormalModeSetting.applyNormalModeSettings();
        }
    } while (false);

    return ret;
}

Status EngineeringMode::getCameraConfigList(bool isExternal, sp<IEMCameraConfigList>* _aidl_return)
{
    Status ret = Status::ok();

    std::lock_guard<std::mutex> lock{mMutex};

    do {
        if (_aidl_return == nullptr) {
            MLOGW(LogFuncId::NRVC, LogId::EngineeringMode_getCameraConfigList_aidl_return_is_null);

            ret = Status::fromExceptionCode(Status::EX_ILLEGAL_ARGUMENT,
                                            "Return value cannot be null");

            break;
        }

        *_aidl_return = nullptr;

        if (!mIsEnabled) {
            MLOGW(LogFuncId::NRVC, LogId::EngineeringMode_getCameraConfigList_EM_isnt_enabled);

            ret = Status::fromExceptionCode(Status::EX_ILLEGAL_STATE,
                                            "Engineering mode is not enabled");

            break;
        }

        auto configType =
            isExternal ? EMConfigType::EMExternalConfig : EMConfigType::EMInternalConfig;

        if (!loadAndApplyConfig(configType)) {
            MLOGW(LogFuncId::NRVC, LogId::EngineeringMode_getCameraConfigList_importConfigFailed,
                  static_cast<uint8_t>(configType));

            break;
        }

        *_aidl_return = mpCameraConfigList;
    } while (false);

    return ret;
}

void EngineeringMode::onCameraEvent(InternalCameraEvent status)
{
    if (status.isMainCamera()) {
        MLOGD(LogFuncId::NRVC, LogId::EngineeringMode_onCameraEvent,
              static_cast<int>(status.getEvent()));

        if (ECameraEvent::ECameraStarted == status.getEvent() ||
            ECameraEvent::ECameraDeactivated == status.getEvent()) {
            mIsStarted = ECameraEvent::ECameraStarted == status.getEvent();
            if (!mIsStarted) {
                mIsEnabled = false;
            }
            mEventWaiter.signal(status.getEvent());
        }
    }
}

bool EngineeringMode::loadAndApplyConfig(EMConfigType configType)
{
    auto result = false;

    do {
        auto cameraConfigList = loadConfig(configType);
        if (!cameraConfigList) {
            MLOGW(LogFuncId::NRVC, LogId::EngineeringMode_loadAndApplyConfig_loadFileFailed);

            break;
        }

        if (!cameraConfigList || cameraConfigList->getSize() == 0) {
            MLOGW(LogFuncId::NRVC, LogId::EngineeringMode_loadAndApplyConfig_configListInvalid);

            break;
        }

        updateConfig(cameraConfigList);

        result = true;
    } while (false);

    return result;
}

ICameraConfigListPtr EngineeringMode::loadConfig(EMConfigType configType)
{
    ICameraConfigListPtr result = nullptr;

    result = mpConfigBuilder.loadConfig(configType);

    return result;
}

void EngineeringMode::updateConfig(ICameraConfigListPtr cameraConfigList)
{
    if (cameraConfigList) {
        if (mpCameraConfigList != nullptr) {
            mpCameraConfigList->reset();
        }

        mConfigList = cameraConfigList;

        EMWrapperConfigFactory factory;
        mpCameraConfigList = factory.createCameraConfigList(mConfigList, mConfManager);
    }
}

void EngineeringMode::sendActivatedEngModeEvent()
{
    auto eventAdapter = mCameraEventAdapter.lock();
    if (eventAdapter)
        eventAdapter->putEvent(ECameraEvent::ECameraActivatedEngMode);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
