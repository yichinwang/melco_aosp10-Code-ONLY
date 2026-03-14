/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VcpuReverseGearEventUnit.h"

#include "AutomaticModeControllerUnit/AutomaticModeConfig.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

VcpuReverseGearEventUnit::VcpuReverseGearEventUnit(
    CarlineType carLine,
    CamType camera,
    ITransmissionTypeChecker& transmissonTypeChecker,

    std::weak_ptr<ICameraActor> reverseActor,
    std::weak_ptr<ICameraActor> chatteringActor,
    ISettingsUnit& settingsUnit,

    IVehicleSpeedHandlerHolder& vehicleSpeedHandlerHolder,
    ListenersContainer<IReverseGearStatusListener>& reverseGearSubscription,
    IAutomaticTimerHandler& automaticEnableTimer,
    IAutomaticTimerHandler& automaticDisableTimer,
    std::weak_ptr<IReverseDebDelayEventNotifier> reverseDebDelayEventNotifier,
    std::weak_ptr<IDispatcher> dispatcher)

    : VcpuEventBaseUnit(carLine, transmissonTypeChecker)
{
    MLOGD(LogFuncId::NRVC, LogId::VcpuReverseGearEventUnit_ctor_entering);

    if (mSpeedChecker) {
        auto startDelay =
            AutomaticModeConfig::getStartDelay(carLine, camera, transmissonTypeChecker);
        auto stopDelay = AutomaticModeConfig::getStopDelay();

        mVcpuEventHandler = std::make_unique<DispatchedVcpuManualEventHandler>(
            camera, reverseActor, chatteringActor, settingsUnit, startDelay, stopDelay,
            *mSpeedChecker, automaticEnableTimer, automaticDisableTimer,
            reverseDebDelayEventNotifier, dispatcher);

        vehicleSpeedHandlerHolder.registerListener(*mVcpuEventHandler);
        mListenersStack.registerListener(reverseGearSubscription, *mVcpuEventHandler);
    }
}

// ICameraRoleListener
void VcpuReverseGearEventUnit::onCameraRoleChanged()
{
    if (mVcpuEventHandler) {
        mVcpuEventHandler->onCameraRoleChanged();
    }
};

// ITouchControlRoleListener
void VcpuReverseGearEventUnit::onRoleChanged()
{
    if (mVcpuEventHandler) {
        mVcpuEventHandler->onRoleChanged();
    }
};

// IIgnChangeListener
void VcpuReverseGearEventUnit::onIgnStatusChanged(bool isIgnOn)
{
    if (mVcpuEventHandler) {
        mVcpuEventHandler->onIgnStatusChanged(isIgnOn);
    }
};
// IFFCViewAWD4LOListener
void VcpuReverseGearEventUnit::onFFCViewAWD4LOStatusChanged(EFFC4LO FFCView4LO)
{
    if (mVcpuEventHandler) {
        mVcpuEventHandler->onFFCViewAWD4LOStatusChanged(FFCView4LO);
    }
}
