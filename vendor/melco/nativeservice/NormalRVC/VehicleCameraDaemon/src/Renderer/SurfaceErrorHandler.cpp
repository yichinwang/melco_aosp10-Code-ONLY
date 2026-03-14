/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SurfaceErrorHandler.h"
#include "Log/VehicleCameraDaemonLog.h"

#include <chrono>
#include <thread>
using std::chrono_literals::operator""ms;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {
namespace {

const auto RECOVER_TIME{200ms};
const auto INTERVAL_TIME{20ms};
}  // namespace
SurfaceErrorHandler::SurfaceErrorHandler(ISurfaceManager& surfaceManager)
    : mSurfaceManager{surfaceManager}

{
}

void SurfaceErrorHandler::onErrorReceived()
{
    MLOGD(LogFuncId::NRVC, LogId::SurfaceErrorHandler_onErrorReceived_process_surfaceRecovering);
    auto startTime = std::chrono::steady_clock::now();
    auto elapsedTime{0ms};
    do {
        if (mSurfaceManager.recoverSurfaces()) {
            Notifier<void (ISurfaceRecoverStatusListener::*)()>::notifyListeners<
                &ISurfaceRecoverStatusListener::onSurfacesRecovered>();
            break;
        }
        else {
            MLOGW(LogFuncId::NRVC,
                  LogId::SurfaceErrorHandler_onErrorReceived_failed_to_recover_surfaces);
        }

        elapsedTime = std::chrono::duration_cast<std::chrono::milliseconds>(
            std::chrono::steady_clock::now() - startTime);

        std::this_thread::sleep_for(INTERVAL_TIME);
    } while (elapsedTime < RECOVER_TIME);
}

void SurfaceErrorHandler::addSurfaceRecoverStatusListener(ISurfaceRecoverStatusListener& listener)
{
    addListener(listener);
}

void SurfaceErrorHandler::removeSurfaceRecoverStatusListener(
    ISurfaceRecoverStatusListener& listener)
{
    removeListener(listener);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
