/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyMainFsmContext.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

bool EarlyMainFsmContext::isEarlyCameraReady() const { return mEarlyCameraReady; }

bool EarlyMainFsmContext::isEarlyCameraFinished() const { return mEarlyCameraFinished; }

bool EarlyMainFsmContext::isBootDaemonReady() const { return mBootDaemonReady; }

bool EarlyMainFsmContext::isReverseGearOn() const { return mReverserGearOn; }

bool EarlyMainFsmContext::isUserOn() const { return mUserStatusOn; }

bool EarlyMainFsmContext::isStartupAnimationDisplayed() const { return mStatupAnimationDisplayed; }

bool EarlyMainFsmContext::isSplashDisplayed() const { return mSplashDisplayed; }

void EarlyMainFsmContext::setStartupAnimationDisplayed(const bool startupAnimationDisplayed)
{
    mStatupAnimationDisplayed = startupAnimationDisplayed;
}

void EarlyMainFsmContext::setSplashScreenDisplayed(const bool splashScreenDisplayed)
{
    mSplashDisplayed = splashScreenDisplayed;
}

void EarlyMainFsmContext::setReverserGearOn(const bool reverseGear)
{
    mReverserGearOn = reverseGear;
}

void EarlyMainFsmContext::setUserStatusOn(const bool userStatus) { mUserStatusOn = userStatus; }

void EarlyMainFsmContext::setEarlyCameraReady() { mEarlyCameraReady = true; }

void EarlyMainFsmContext::setEarlyCameraFinished() { mEarlyCameraFinished = true; }

void EarlyMainFsmContext::setBootDaemonReady() { mBootDaemonReady = true; }

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
