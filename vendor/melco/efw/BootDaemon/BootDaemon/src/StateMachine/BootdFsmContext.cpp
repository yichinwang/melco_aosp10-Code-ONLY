/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootdFsmContext.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

bool BootdFsmContext::isStartupAnimationDisplayed() const { return mStartupAnimatonDisplayed; }

bool BootdFsmContext::isStartupAnimationRequested() const { return mStartupAnimationRequested; }

bool BootdFsmContext::isSplashDisplayed() const { return mSplashDisplayed; }

bool BootdFsmContext::isDiDisplayed() const { return mDiDisplayed; }

bool BootdFsmContext::isEarlyCameraOn() const { return mEarlyCameraOn; }

bool BootdFsmContext::isRvcOnAndroidPhase() const { return mReverseOnAndroidPhase; }

bool BootdFsmContext::isUserOn() const { return mUserStatusOn; }

bool BootdFsmContext::isVpsReady() const { return mVpsReady; }

bool BootdFsmContext::isCameraReady() const { return mCameraReady; }

bool BootdFsmContext::isEarlyServicesFinished() const { return mEarlyServicesFinished; };

bool BootdFsmContext::isSwitchOnStatusTrue() const { return mSwitchOnStatus; }

bool BootdFsmContext::getFullHmiDisplaying() const { return mFullHmiDisplaying; }

bool BootdFsmContext::isEarlyHmiEndRequested() const { return mEarlyHmiEndRequested; }

bool BootdFsmContext::isHandOffResponsibilitySent() const { return mHandOffResponsibilitySent; };

void BootdFsmContext::setHandOffResponsibilitySent() { mHandOffResponsibilitySent = true; }

bool BootdFsmContext::isForcedCompletionRequested() { return mForcedCompletionRequested; }

void BootdFsmContext::setDiDisplayed() { mDiDisplayed = true; };

void BootdFsmContext::setStartupAnimationDisplayed(bool startupAnimationDisplayed)
{
    mStartupAnimatonDisplayed = startupAnimationDisplayed;
}

void BootdFsmContext::setStartupAnimationRequested(const bool startupAnimationRequested)
{
    mStartupAnimationRequested = startupAnimationRequested;
}

void BootdFsmContext::setRvcOnAndroidPhaseDetected() { mReverseOnAndroidPhase = true; }

bool BootdFsmContext::isEarlyMainWaitingTimeoutOccured() { return mEarlyMainTimeout; }

bool BootdFsmContext::isBlackScreenOrShutdownAnim() { return mIsBlackScreenOrShutdownBranch; }

void BootdFsmContext::setBlackScreenOrShutdownAnim(bool isBlackScreenOrShutdown)
{
    mIsBlackScreenOrShutdownBranch = isBlackScreenOrShutdown;
}

void BootdFsmContext::setEarlyCameraOn(bool earlyCameraOn) { mEarlyCameraOn = earlyCameraOn; }

void BootdFsmContext::setUserStatusOn(bool userStatusOn) { mUserStatusOn = userStatusOn; }

void BootdFsmContext::setSwitchOnStatus(const bool status) { mSwitchOnStatus = status; }

void BootdFsmContext::setSplashDisplayed() { mSplashDisplayed = true; }

void BootdFsmContext::setEarlyServicesFinished() { mEarlyServicesFinished = true; }

void BootdFsmContext::setVpsReady() { mVpsReady = true; }

void BootdFsmContext::setCameraReady() { mCameraReady = true; };

void BootdFsmContext::setFullHmiDisplaying() { mFullHmiDisplaying = true; }

void BootdFsmContext::setEarlyHmiEndRequested() { mEarlyHmiEndRequested = true; }

void BootdFsmContext::setForcedCompletionRequested() { mForcedCompletionRequested = true; }

void BootdFsmContext::setEarlyMainTimeout() { mEarlyMainTimeout = true; }

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
