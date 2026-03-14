/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyMainStateMachine.h"

#include <EarlyLog.h>
#include <LogConstants.h>

#include <string>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

EarlyMainStateMachine::EarlyMainStateMachine(IEarlyMainStateFactory& factory)
    : mStateFactory{factory}
{
}

void EarlyMainStateMachine::setState(EarlyMainStateId stateId)
{
    std::string oldStateName = "null";

    if (mState) {
        oldStateName = mState->getName();
        mState->onExit();
    }

    mState = mStateFactory.getState(stateId, *this);

    common::EarlyLogI(EARLYMAIN_TAG, "EarlyMStateMachine: State changed from %s to %s",
                      oldStateName.c_str(), mState->getName().c_str());

    mState->onEnter();
}

IEarlyMainFsmContext& EarlyMainStateMachine::context() { return mContext; }

void EarlyMainStateMachine::bootDaemonSubscribed()
{
    common::EarlyLogI(EARLYMAIN_TAG, "EarlyMStateMachine: Received event %s in state %s",
                      std::string{__func__}.c_str(), mState->getName().c_str());
    mState->bootDaemonSubscribed();
}

void EarlyMainStateMachine::bootDaemonReady()
{
    common::EarlyLogI(EARLYMAIN_TAG, "EarlyMStateMachine: Received event %s in state %s",
                      std::string{__func__}.c_str(), mState->getName().c_str());
    mContext.setBootDaemonReady();
    mState->bootDaemonReady();
}

void EarlyMainStateMachine::terminationRequest()
{
    common::EarlyLogI(EARLYMAIN_TAG, "EarlyMStateMachine: Received event %s in state %s",
                      std::string{__func__}.c_str(), mState->getName().c_str());
    mState->terminationRequest();
}

void EarlyMainStateMachine::earlyCameraSubscribed()
{
    common::EarlyLogI(EARLYMAIN_TAG, "EarlyMStateMachine: Received event %s in state %s",
                      std::string{__func__}.c_str(), mState->getName().c_str());
    mState->earlyCameraSubscribed();
}

void EarlyMainStateMachine::earlyCameraReady()
{
    common::EarlyLogI(EARLYMAIN_TAG, "EarlyMStateMachine: Received event %s in state %s",
                      std::string{__func__}.c_str(), mState->getName().c_str());
    mContext.setEarlyCameraReady();
    mState->earlyCameraReady();
}

void EarlyMainStateMachine::earlyCameraFinished()
{
    common::EarlyLogI(EARLYMAIN_TAG, "EarlyMStateMachine: Received event %s in state %s",
                      std::string{__func__}.c_str(), mState->getName().c_str());
    mContext.setEarlyCameraFinished();
    mState->earlyCameraFinished();
}

void EarlyMainStateMachine::userStatusOn()
{
    common::EarlyLogI(EARLYMAIN_TAG, "EarlyMStateMachine: Received event %s in state %s",
                      std::string{__func__}.c_str(), mState->getName().c_str());
    mContext.setUserStatusOn(true);
    mState->userStatusChanged();
}

void EarlyMainStateMachine::userStatusOff()
{
    common::EarlyLogI(EARLYMAIN_TAG, "EarlyMStateMachine: Received event %s in state %s",
                      std::string{__func__}.c_str(), mState->getName().c_str());
    mContext.setUserStatusOn(false);
    mState->userStatusChanged();
}

void EarlyMainStateMachine::reverseGearOn()
{
    common::EarlyLogI(EARLYMAIN_TAG, "EarlyMStateMachine: Received event %s in state %s",
                      std::string{__func__}.c_str(), mState->getName().c_str());
    mContext.setReverserGearOn(true);
    mState->reverseGearChanged();
}

void EarlyMainStateMachine::reverseGearOff()
{
    common::EarlyLogI(EARLYMAIN_TAG, "EarlyMStateMachine: Received event %s in state %s",
                      std::string{__func__}.c_str(), mState->getName().c_str());
    mContext.setReverserGearOn(false);
    mState->reverseGearChanged();
}

void EarlyMainStateMachine::blackScreenDisplayed()
{
    common::EarlyLogI(EARLYMAIN_TAG, "EarlyMStateMachine: Received event %s in state %s",
                      std::string{__func__}.c_str(), mState->getName().c_str());
}

void EarlyMainStateMachine::splashTimeout()
{
    common::EarlyLogI(EARLYMAIN_TAG, "EarlyMStateMachine: Received event %s in state %s",
                      std::string{__func__}.c_str(), mState->getName().c_str());
    mContext.setSplashScreenDisplayed(true);
    mState->splashTimeout();
}

void EarlyMainStateMachine::startupAnimationDisplayed()
{
    common::EarlyLogI(EARLYMAIN_TAG, "EarlyMStateMachine: Received event %s in state %s",
                      std::string{__func__}.c_str(), mState->getName().c_str());
    mState->startupAnimationDisplayed();
}

void EarlyMainStateMachine::timeout()
{
    common::EarlyLogI(EARLYMAIN_TAG, "EarlyMStateMachine: Received event %s in state %s",
                      std::string{__func__}.c_str(), mState->getName().c_str());
    mContext.setEarlyCameraFinished();
    mState->timeout();
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
