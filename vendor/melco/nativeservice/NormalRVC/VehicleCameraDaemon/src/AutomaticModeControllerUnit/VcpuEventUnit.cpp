/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VcpuEventUnit.h"

#include "AutomaticModeControllerUnit/AutomaticModeConfig.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

VcpuEventUnit::VcpuEventUnit(
    CarlineType carLine,
    CamType camera,
    ITransmissionTypeChecker& transmissonTypeChecker,

    std::weak_ptr<ICameraActor> reverseActor,
    std::weak_ptr<ICameraActor> chatteringActor,
    ISettingsUnit& settingsUnit,

    IVehicleSpeedHandlerHolder& vehicleSpeedHandlerHolder,
    ListenersContainer<IShiftLeverPositionListener>& shiftPositionSubscription,
    IAutomaticTimerHandler& automaticEnableTimer,
    IAutomaticTimerHandler& automaticDisableTimer,
    std::weak_ptr<IReverseDebDelayEventNotifier> reverseDebDelayEventNotifier,
    std::weak_ptr<IDispatcher> dispatcher)
    : VcpuEventBaseUnit(carLine, transmissonTypeChecker)
{
    if (mSpeedChecker && mDelayShiftPosChecker) {
        auto startDelay =
            AutomaticModeConfig::getStartDelay(carLine, camera, transmissonTypeChecker);
        auto stopDelay = AutomaticModeConfig::getStopDelay();

        mVcpuEventHandler = std::make_unique<DispatchedVcpuAutomaticEventHandler>(
            camera, reverseActor, chatteringActor, settingsUnit, startDelay, stopDelay,
            *mSpeedChecker, *mDelayShiftPosChecker, automaticEnableTimer, automaticDisableTimer,
            reverseDebDelayEventNotifier, dispatcher);

        vehicleSpeedHandlerHolder.registerListener(*mVcpuEventHandler);
        mListenersStack.registerListener(shiftPositionSubscription, *mVcpuEventHandler);
    }
}

// ICameraRoleListener
void VcpuEventUnit::onCameraRoleChanged()
{
    if (mVcpuEventHandler) {
        mVcpuEventHandler->onCameraRoleChanged();
    }
};

// ITouchControlRoleListener
void VcpuEventUnit::onRoleChanged()
{
    if (mVcpuEventHandler) {
        mVcpuEventHandler->onRoleChanged();
    }
};

// IIgnChangeListener
void VcpuEventUnit::onIgnStatusChanged(bool isIgnOn)
{
    if (mVcpuEventHandler) {
        mVcpuEventHandler->onIgnStatusChanged(isIgnOn);
    }
};
// IFFCViewAWD4LOListener
void VcpuEventUnit::onFFCViewAWD4LOStatusChanged(EFFC4LO FFCView4LO)
{
    if (mVcpuEventHandler) {
        mVcpuEventHandler->onFFCViewAWD4LOStatusChanged(FFCView4LO);
    }
}
