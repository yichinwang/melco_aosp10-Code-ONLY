/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IgnitionCameraActorAdapter.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com::mitsubishielectric::ahu::normalrvc {

IgnitionCameraActorAdapter::IgnitionCameraActorAdapter(std::weak_ptr<ICameraActor> ignActor)
    : mIgnitionActor{ignActor}
{
}

void IgnitionCameraActorAdapter::onIgnStatusChanged(bool isIgnActive)
{
    MLOGI(LogFuncId::NRVC, LogId::IgnitionCameraActorAdapter_onIgnStatusChanged_Ign_is_changed,
          isIgnActive);

    auto ignitionActor = mIgnitionActor.lock();
    if (ignitionActor) {
        if (isIgnActive) {
            if (!ignitionActor->enable()) {
                MLOGI(LogFuncId::NRVC,
                      LogId::IgnitionCameraActorAdapter_onIgnStatusChanged_failed_to_enable_ign);
            }
        }
        else {
            if (!ignitionActor->disable()) {
                MLOGI(LogFuncId::NRVC,
                      LogId::IgnitionCameraActorAdapter_onIgnStatusChanged_failed_to_disable_ign);
            }
        }
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::IgnitionCameraActorAdapter_onIgnStatusChanged_ignition_actor_is_null);
    }
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
