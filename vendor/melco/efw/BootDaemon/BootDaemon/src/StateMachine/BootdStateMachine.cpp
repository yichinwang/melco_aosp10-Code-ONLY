/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootdStateMachine.h"

#include <BootDaemonLog.h>

#include <string>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

BootdStateMachine::BootdStateMachine(IBootdStateFactory& stateFactory)
    : mStateFactory{stateFactory}
{
}

void BootdStateMachine::setState(BootdStateId stateId)
{
    std::string oldStateName = "null";

    if (mState) {
        oldStateName = mState->getName();
        mState->onExit();
    }

    mState = mStateFactory.getState(stateId, *this);

    MLOGI(LogFuncId::BOOTD, LogId::BootdStateMachine_setState,
          (oldStateName + " to " + mState->getName()).c_str());

    mState->onEnter();
}

IBootdFsmContext& BootdStateMachine::context() { return mContext; }

void BootdStateMachine::earlyHmiReady()
{
    MLOGI(LogFuncId::BOOTD, LogId::BootdStateMachine_receivedEventInState,
          std::string{__func__} + " in state " + mState->getName());
    mState->earlyHmiReady();
}
void BootdStateMachine::disclaimerIsReadyToEnd()
{
    MLOGI(LogFuncId::BOOTD, LogId::BootdStateMachine_receivedEventInState,
          std::string{__func__} + " in state " + mState->getName());
    mState->disclaimerIsReadyToEnd();
}
void BootdStateMachine::splashscreenDisplayEnd()
{
    MLOGI(LogFuncId::BOOTD, LogId::BootdStateMachine_receivedEventInState,
          std::string{__func__} + " in state " + mState->getName());
    mContext.setSplashDisplayed();
    mContext.setStartupAnimationDisplayed(true);
    mState->splashscreenDisplayEnd();
}
void BootdStateMachine::shutdownScreenDisplayEnd()
{
    MLOGI(LogFuncId::BOOTD, LogId::BootdStateMachine_receivedEventInState,
          std::string{__func__} + " in state " + mState->getName());
    mState->shutdownScreenDisplayEnd();
}

void BootdStateMachine::vpsReady()
{
    MLOGI(LogFuncId::BOOTD, LogId::BootdStateMachine_receivedEventInState,
          std::string{__func__} + " in state " + mState->getName());
    mContext.setVpsReady();
    mState->vpsReady();
}

void BootdStateMachine::endEarlyHmi()
{
    MLOGI(LogFuncId::BOOTD, LogId::BootdStateMachine_receivedEventInState,
          std::string{__func__} + " in state " + mState->getName());
    mContext.setEarlyHmiEndRequested();
    mState->endEarlyHmi();
}

void BootdStateMachine::forcedCompletionEarlyServices()
{
    MLOGI(LogFuncId::BOOTD, LogId::BootdStateMachine_receivedEventInState,
          std::string{__func__} + " in state " + mState->getName());
    mContext.setForcedCompletionRequested();
    mState->forcedCompletionEarlyServices();
}

void BootdStateMachine::cameraDaemonSubscribed() {}

void BootdStateMachine::cameraReady()
{
    MLOGI(LogFuncId::BOOTD, LogId::BootdStateMachine_receivedEventInState,
          std::string{__func__} + " in state " + mState->getName());
    mContext.setCameraReady();
    mState->cameraReady();
}

void BootdStateMachine::rvcDisplayCompleted()
{
    MLOGI(LogFuncId::BOOTD, LogId::BootdStateMachine_receivedEventInState,
          std::string{__func__} + " in state " + mState->getName());
    mState->rvcDisplayCompleted();
}

void BootdStateMachine::rvcCancelation()
{
    MLOGI(LogFuncId::BOOTD, LogId::BootdStateMachine_receivedEventInState,
          std::string{__func__} + " in state " + mState->getName());
    mState->rvcCancelation();
}

void BootdStateMachine::shutdownAnimationRequest()
{
    MLOGI(LogFuncId::BOOTD, LogId::BootdStateMachine_receivedEventInState,
          std::string{__func__} + " in state " + mState->getName());
    mState->shutdownAnimationRequest();
}
void BootdStateMachine::shutdownAnimationRequestCancel()
{
    MLOGI(LogFuncId::BOOTD, LogId::BootdStateMachine_receivedEventInState,
          std::string{__func__} + " in state " + mState->getName());
    mState->shutdownAnimationRequestCancel();
}

void BootdStateMachine::switchOnStatusTrue()
{
    MLOGI(LogFuncId::BOOTD, LogId::BootdStateMachine_receivedEventInState,
          std::string{__func__} + " in state " + mState->getName());
    mContext.setSwitchOnStatus(true);
    mState->switchOnStatusChanged();
}

void BootdStateMachine::switchOnStatusFalse()
{
    MLOGI(LogFuncId::BOOTD, LogId::BootdStateMachine_receivedEventInState,
          std::string{__func__} + " in state " + mState->getName());
    mContext.setSwitchOnStatus(false);
    mState->switchOnStatusChanged();
}

void BootdStateMachine::userStatusOn()
{
    MLOGI(LogFuncId::BOOTD, LogId::BootdStateMachine_receivedEventInState,
          std::string{__func__} + " in state " + mState->getName());
    mContext.setUserStatusOn(true);
    mState->userStatusChanged();
}
void BootdStateMachine::userStatusOff()
{
    MLOGI(LogFuncId::BOOTD, LogId::BootdStateMachine_receivedEventInState,
          std::string{__func__} + " in state " + mState->getName());
    mContext.setUserStatusOn(false);
    mState->userStatusChanged();
}

void BootdStateMachine::earlyServicesFinished()
{
    MLOGI(LogFuncId::BOOTD, LogId::BootdStateMachine_receivedEventInState,
          std::string{__func__} + " in state " + mState->getName());
    mContext.setEarlyServicesFinished();
    mContext.setEarlyCameraOn(false);
    mState->earlyServicesFinished();
}

void BootdStateMachine::earlyServicesFinishedStartupAndSplash()
{
    MLOGI(LogFuncId::BOOTD, LogId::BootdStateMachine_receivedEventInState,
          std::string{__func__} + " in state " + mState->getName());
    mContext.setEarlyServicesFinished();
    mContext.setStartupAnimationDisplayed(true);
    mContext.setSplashDisplayed();
    mState->earlyServicesFinished();
}

void BootdStateMachine::earlyServicesFinishedStartupAnimDisplayed()
{
    MLOGI(LogFuncId::BOOTD, LogId::BootdStateMachine_receivedEventInState,
          std::string{__func__} + " in state " + mState->getName());
    mContext.setEarlyServicesFinished();
    mContext.setStartupAnimationDisplayed(true);
    mState->earlyServicesFinished();
}

void BootdStateMachine::earlyCameraOn()
{
    MLOGI(LogFuncId::BOOTD, LogId::BootdStateMachine_receivedEventInState,
          std::string{__func__} + " in state " + mState->getName());
    mContext.setEarlyCameraOn(true);
    mState->earlyCameraStatusChanged();
}

void BootdStateMachine::earlyCameraOff()
{
    MLOGI(LogFuncId::BOOTD, LogId::BootdStateMachine_receivedEventInState,
          std::string{__func__} + " in state " + mState->getName());
    mContext.setEarlyCameraOn(false);
    mState->earlyCameraStatusChanged();
}

void BootdStateMachine::surfaceflingerAvailable()
{
    MLOGI(LogFuncId::BOOTD, LogId::BootdStateMachine_receivedEventInState,
          std::string{__func__} + " in state " + mState->getName());
    mState->surfaceflingerAvailable();
}

void BootdStateMachine::earlyMainWaitingTimeout()
{
    MLOGI(LogFuncId::BOOTD, LogId::BootdStateMachine_receivedEventInState,
          std::string{__func__} + " in state " + mState->getName());
    if (mContext.isUserOn()) {
        mContext.setStartupAnimationDisplayed(true);
        mContext.setSplashDisplayed();
    }
    mContext.setEarlyMainTimeout();

    mState->earlyServicesFinished();
}

void BootdStateMachine::commonTermination()
{
    MLOGI(LogFuncId::BOOTD, LogId::BootdStateMachine_receivedEventInState,
          std::string{__func__} + " in state " + mState->getName());
    mState->commonTermination();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
