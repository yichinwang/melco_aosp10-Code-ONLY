/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AutomaticMode/DispatchedVcpuAutomaticEventHandler.h"

#include "AutomaticMode/VcpuAutomaticEventHandler.h"
#include "Log/VehicleCameraDaemonLog.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

DispatchedVcpuAutomaticEventHandler::DispatchedVcpuAutomaticEventHandler(
    CamType camType,
    std::weak_ptr<ICameraActor> reverseActor,
    std::weak_ptr<ICameraActor> chatteringActor,
    ISettingsUnit& settingsUnit,
    std::chrono::microseconds startDelay,
    std::chrono::microseconds stopDelay,
    const IChecker<SpeedData>& speedChecker,
    const IChecker<EShiftLeverPosition>& delayChecker,
    IAutomaticTimerHandler& automaticEnableTimer,
    IAutomaticTimerHandler& automaticDisableTimer,
    std::weak_ptr<IReverseDebDelayEventNotifier> reverseDebDelayEventNotifier,
    std::weak_ptr<IDispatcher> dispatcher)
    : ThreadSafeDecorator<VcpuAutomaticEventHandler>(
          dispatcher,
          std::make_shared<VcpuAutomaticEventHandler>(camType,
                                                      reverseActor,
                                                      chatteringActor,
                                                      settingsUnit,
                                                      startDelay,
                                                      stopDelay,
                                                      speedChecker,
                                                      delayChecker,
                                                      automaticEnableTimer,
                                                      automaticDisableTimer,
                                                      reverseDebDelayEventNotifier))
{
}

void DispatchedVcpuAutomaticEventHandler::onSpeed(SpeedData speedData)
{
    enqueueCall(&VcpuAutomaticEventHandler::onSpeed, speedData);
}

void DispatchedVcpuAutomaticEventHandler::onShiftLeverPositionNotified(
    EShiftLeverPosition shiftLeverPosition)
{
    enqueueCall(&VcpuAutomaticEventHandler::onShiftLeverPositionNotified, shiftLeverPosition);
}

void DispatchedVcpuAutomaticEventHandler::onCameraRoleChanged()
{
    enqueueCall(&VcpuAutomaticEventHandler::onCameraRoleChanged);
}

void DispatchedVcpuAutomaticEventHandler::onRoleChanged()
{
    enqueueCall(&VcpuAutomaticEventHandler::onRoleChanged);
}

void DispatchedVcpuAutomaticEventHandler::onIgnStatusChanged(bool isIgnOn)
{
    enqueueCall(&VcpuAutomaticEventHandler::onIgnStatusChanged, isIgnOn);
}

void DispatchedVcpuAutomaticEventHandler::onFFCViewAWD4LOStatusChanged(EFFC4LO isFFC4LOMode)
{
    enqueueCall(&VcpuAutomaticEventHandler::onFFCViewAWD4LOStatusChanged, isFFC4LOMode);
}
