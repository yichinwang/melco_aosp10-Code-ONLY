/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "VcpuEventHandlerUnit.h"
#include "AutomaticModeControllerUnit/AutomaticModeConfig.h"
#include "Log/VehicleCameraDaemonLog.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

VcpuEventHandlerUnit::VcpuEventHandlerUnit(
    CamType camType,
    CarlineType carline,
    std::weak_ptr<ICameraActor> reverseActor,
    std::weak_ptr<ICameraActor> chatteringActor,
    ISettingsUnit& settingsUnit,
    ITransmissionTypeChecker& transmissonTypeChecker,
    IVehicleSpeedHandlerHolder& vehicleSpeedHandlerHolder,
    ListenersContainer<IShiftLeverPositionListener>& shiftPositionSubscription,
    ListenersContainer<IReverseGearStatusListener>& reverseGearSubscription,
    IAutomaticTimerHandler& automaticEnableTimer,
    IAutomaticTimerHandler& automaticDisableTimer,
    std::weak_ptr<IReverseDebDelayEventNotifier> reverseDebDelayEventNotifier,
    std::weak_ptr<IDispatcher> dispatcher)
    : mSpeedChecker{AutomaticModeConfig::getSpeedChecker(carline)}
    , mDelayChecker{AutomaticModeConfig::getDelayAccordanceChecker(carline, transmissonTypeChecker)}
{
    if (mSpeedChecker && mDelayChecker) {
        if (transmissonTypeChecker.isManualTransmission()) {
            mVcpuManualEventHandler = std::make_unique<DispatchedVcpuManualEventHandler>(
                camType, reverseActor, chatteringActor, settingsUnit,
                AutomaticModeConfig::getStartDelay(carline, camType, transmissonTypeChecker),
                AutomaticModeConfig::getStopDelay(), *mSpeedChecker, automaticEnableTimer,
                automaticDisableTimer, reverseDebDelayEventNotifier, dispatcher);

            vehicleSpeedHandlerHolder.registerListener(*mVcpuManualEventHandler);
            mListenersStack.registerListener(reverseGearSubscription, *mVcpuManualEventHandler);
        }
        else {
            mVcpuAutomaticEventHandler = std::make_unique<DispatchedVcpuAutomaticEventHandler>(
                camType, reverseActor, chatteringActor, settingsUnit,
                AutomaticModeConfig::getStartDelay(carline, camType, transmissonTypeChecker),
                AutomaticModeConfig::getStopDelay(), *mSpeedChecker, *mDelayChecker,
                automaticEnableTimer, automaticDisableTimer, reverseDebDelayEventNotifier,
                dispatcher);

            vehicleSpeedHandlerHolder.registerListener(*mVcpuAutomaticEventHandler);
            mListenersStack.registerListener(shiftPositionSubscription,
                                             *mVcpuAutomaticEventHandler);
        }
    }
    else {
        MLOGE(LogFuncId::NRVC, LogId::VcpuEventHandlerUnit_ctor_VcpuEventHandler_creation_failed);
    }
}

// ICameraRoleListener
void VcpuEventHandlerUnit::onCameraRoleChanged()
{
    if (mVcpuAutomaticEventHandler) {
        mVcpuAutomaticEventHandler->onCameraRoleChanged();
    }
    if (mVcpuManualEventHandler) {
        mVcpuManualEventHandler->onCameraRoleChanged();
    }
};

// ITouchControlRoleListener
void VcpuEventHandlerUnit::onRoleChanged()
{
    if (mVcpuAutomaticEventHandler) {
        mVcpuAutomaticEventHandler->onRoleChanged();
    }
    if (mVcpuManualEventHandler) {
        mVcpuManualEventHandler->onRoleChanged();
    }
};

// IIgnChangeListener
void VcpuEventHandlerUnit::onIgnStatusChanged(bool isIgnOn)
{
    if (mVcpuAutomaticEventHandler) {
        mVcpuAutomaticEventHandler->onIgnStatusChanged(isIgnOn);
    }
    if (mVcpuManualEventHandler) {
        mVcpuManualEventHandler->onIgnStatusChanged(isIgnOn);
    }
};
