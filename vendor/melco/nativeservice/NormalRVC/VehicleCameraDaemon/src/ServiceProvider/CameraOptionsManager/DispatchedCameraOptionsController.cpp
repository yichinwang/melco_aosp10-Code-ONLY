/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ServiceProvider/CameraOptionsManager/DispatchedCameraOptionsController.h"

#include "Log/VehicleCameraDaemonLog.h"
#include "ServiceProvider/CameraOptionsManager/CameraOptionsController.h"

#include <future>

using namespace com::mitsubishielectric::ahu::normalrvc;

DispatchedCameraOptionsController::DispatchedCameraOptionsController(
    std::weak_ptr<ICameraSwitchController> cameraSwitchController,
    IOptionCamTypeProvider& optionCamTypeProvider,
    CameraOptionsStatusSubscription& cameraOptionsStatusSubscription,
    std::weak_ptr<IReverseDebDelayStatusChecker> reverseDebDelayChecker,
    std::weak_ptr<IAutoModeStatusChecker> autoModeStatusChecker,
    std::weak_ptr<IChatteringStatusChecker> chatteringStatusChecker,
    std::weak_ptr<IHighSpeedTimerStatusChecker> highSpeedTimerStatusChecker,
    std::weak_ptr<IDispatcher> dispatcher)
    : ThreadSafeDecorator<CameraOptionsController>(
          dispatcher,
          std::make_shared<CameraOptionsController>(cameraSwitchController,
                                                    optionCamTypeProvider,
                                                    cameraOptionsStatusSubscription,
                                                    reverseDebDelayChecker,
                                                    autoModeStatusChecker,
                                                    chatteringStatusChecker,
                                                    highSpeedTimerStatusChecker))
{
}

bool DispatchedCameraOptionsController::start(ECameraTarget targetCamera, int32_t view)
{
    bool result{false};
    if (auto dispatcher = mDispatcher.lock()) {
        result = enqueueSyncCall(dispatcher, &CameraOptionsController::start, targetCamera, view);
    }
    return result;
}

bool DispatchedCameraOptionsController::stop()
{
    bool result{false};
    if (auto dispatcher = mDispatcher.lock()) {
        result = enqueueSyncCall(dispatcher, &CameraOptionsController::stop);
    }
    return result;
}

void DispatchedCameraOptionsController::setViewSynchronizer(
    std::weak_ptr<IViewSynchronizer> viewSynchronizer)
{
    enqueueCall(&CameraOptionsController::setViewSynchronizer, viewSynchronizer);
}

void DispatchedCameraOptionsController::onIgnStatusChanged(bool isIgnOn)
{
    enqueueCall(&CameraOptionsController::onIgnStatusChanged, isIgnOn);
}
