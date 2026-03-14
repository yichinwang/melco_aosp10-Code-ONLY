/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "PowerManagerAdapter.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using com::mitsubishielectric::ahu::vehiclepwrmgr::common::EVpdState;
using com::mitsubishielectric::ahu::vehiclepwrmgr::lib::INativeClient;

using namespace std::chrono_literals;
namespace {
const auto TIMEOUT = 8s;
}

PowerManagerAdapter::PowerManagerAdapter(std::unique_ptr<INativeClient> iNativeClient)
    : mNativeClient{move(iNativeClient)}
    , mIsCameraClosed{true}
{
}

void PowerManagerAdapter::init()
{
    if (mNativeClient) {
        mNativeClient->subscribe(this);
        MLOGD(LogFuncId::NRVC, LogId::PowerManagerAdapter_on_successful_subscription);
    }
    else {
        MLOGD(LogFuncId::NRVC, LogId::PowerManagerAdapter_init_NativeClient_is_null);
    }
}

PowerManagerAdapter::~PowerManagerAdapter()
{
    if (mNativeClient) {
        mNativeClient->unsubscribe();
    }
}

void PowerManagerAdapter::onSystemStateChange(EVpdState newState)
{
    bool cameraClosed = false;
    MLOGD(LogFuncId::NRVC, LogId::PowerManagerAdapter_onSystemStateChange,
          static_cast<int>(newState));

    switch (newState) {
    case EVpdState::APP_START_COLDBOOT:
        unlink(DefaultCurrentCfgFileName.c_str());
        unlink(InternalEMCfgFileName.c_str());
        [[fallthrough]];
    case EVpdState::APP_RESUME:
    case EVpdState::APP_RESTART:
        notifyListeners<&IPowerStateChangedListener::onPowerStateChanged>(true);
        break;
    case EVpdState::APP_STOP:
        notifyListeners<&IPowerStateChangedListener::onPowerStateChanged>(false);

        {
            std::unique_lock<std::mutex> lock{mWaitMutex};
            cameraClosed = mCondVar.wait_for(lock, TIMEOUT, [this] { return mIsCameraClosed; });
        }

        if (cameraClosed) {
            MLOGD(LogFuncId::NRVC, LogId::PowerManagerAdapter_onSystemStateChange_app_stopped);

            if (mNativeClient) {
                MLOGD(LogFuncId::NRVC,
                      LogId::PowerManagerAdapter_onSystemStateChange_stopProcessingComplete);
                mNativeClient->stopProcessingComplete();
            }
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::PowerManagerAdapter_onSystemStateChange_app_stop_timeout);
        }

        break;
    default:
        MLOGD(LogFuncId::NRVC,
              LogId::PowerManagerAdapter_onSystemStateChange_State_changed_undefined_state);
    }
}

void PowerManagerAdapter::onCameraEvent(InternalCameraEvent event)
{
    if (event.isMainCamera()) {
        auto cameraEvent = event.getEvent();

        if (cameraEvent == ECameraEvent::ECameraClosed ||
            cameraEvent == ECameraEvent::ECameraOpened) {
            MLOGD(LogFuncId::NRVC, LogId::PowerManagerAdapter_onCameraEvent,
                  static_cast<uint8_t>(cameraEvent));

            {
                std::lock_guard<std::mutex> lock{mWaitMutex};
                mIsCameraClosed = (cameraEvent == ECameraEvent::ECameraClosed);
            }

            if (mIsCameraClosed) {
                mCondVar.notify_one();
            }
        }
    }
}
}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
