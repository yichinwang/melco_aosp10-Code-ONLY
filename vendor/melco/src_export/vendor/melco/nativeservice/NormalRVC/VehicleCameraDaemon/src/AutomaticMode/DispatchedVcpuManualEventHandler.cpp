/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AutomaticMode/DispatchedVcpuManualEventHandler.h"

#include "AutomaticMode/VcpuManualEventHandler.h"
#include "Log/VehicleCameraDaemonLog.h"

using namespace com::mitsubishielectric::ahu::normalrvc;
using namespace std::chrono_literals;

DispatchedVcpuManualEventHandler::DispatchedVcpuManualEventHandler(
    CamType camType,
    std::weak_ptr<ICameraActor> reverseActor,
    std::weak_ptr<ICameraActor> chatteringActor,
    ISettingsUnit& settingsUnit,
    std::chrono::microseconds startDelay,
    std::chrono::microseconds stopDelay,
    const IChecker<SpeedData>& speedAndEngineOnChecker,
    IAutomaticTimerHandler& automaticEnableTimer,
    IAutomaticTimerHandler& automaticDisableTimer,
    std::weak_ptr<IReverseDebDelayEventNotifier> reverseDebDelayEventNotifier,
    std::weak_ptr<IDispatcher> dispatcher)
    : ThreadSafeDecorator<VcpuManualEventHandler>(
          dispatcher,
          std::make_shared<VcpuManualEventHandler>(camType,
                                                   reverseActor,
                                                   chatteringActor,
                                                   settingsUnit,
                                                   startDelay,
                                                   stopDelay,
                                                   speedAndEngineOnChecker,
                                                   automaticEnableTimer,
                                                   automaticDisableTimer,
                                                   reverseDebDelayEventNotifier))
{
}

void DispatchedVcpuManualEventHandler::onSpeed(SpeedData speedData)
{
    enqueueCall(&VcpuManualEventHandler::onSpeed, speedData);
}

void DispatchedVcpuManualEventHandler::onReverseGearStatusNotified(
    EReverseGearStatus reverseGearStatus)
{
    enqueueCall(&VcpuManualEventHandler::onReverseGearStatusNotified, reverseGearStatus);
}

void DispatchedVcpuManualEventHandler::onCameraRoleChanged()
{
    enqueueCall(&VcpuManualEventHandler::onCameraRoleChanged);
}

void DispatchedVcpuManualEventHandler::onRoleChanged()
{
    enqueueCall(&VcpuManualEventHandler::onRoleChanged);
}

void DispatchedVcpuManualEventHandler::onIgnStatusChanged(bool isIgnOn)
{
    enqueueCall(&VcpuManualEventHandler::onIgnStatusChanged, isIgnOn);
}

void DispatchedVcpuManualEventHandler::onFFCViewAWD4LOStatusChanged(EFFC4LO isFFC4LOMode)
{
    enqueueCall(&VcpuManualEventHandler::onFFCViewAWD4LOStatusChanged, isFFC4LOMode);
}
