/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine;

/**
 * IsmFsmContext - class-holder of values which are required when sending request to SystemUI but
 * not needed to be handled immediately.
 */
public class IsmFsmContext implements IIsmFsmContext {
    private boolean mDisclaimerShown;
    private boolean mStartupAnimationShown;
    private boolean mSplashScreenDisplayed;
    private boolean mSystemStateIdle;
    private boolean mUserStatus;
    private boolean mAntitheftStatus;
    private boolean mLkFinishProcessed;

    @Override
    public void setDisclaimerShown(boolean disclaimerShown) {
        mDisclaimerShown = disclaimerShown;
    }

    @Override
    public boolean getDisclaimerShown() {
        return mDisclaimerShown;
    }

    @Override
    public void setStartupAnimationShown(boolean animationShown) {
        mStartupAnimationShown = animationShown;
    }

    @Override
    public boolean getStartupAnimationShown() {
        return mStartupAnimationShown;
    }

    @Override
    public void setSplashScreenDisplayEndNotificationReceived(boolean splashScreenDisplayed) {
        mSplashScreenDisplayed = splashScreenDisplayed;
    }

    @Override
    public boolean getSplashScreenDisplayEndNotificationReceived() {
        return mSplashScreenDisplayed;
    }

    @Override
    public void setSystemStateIdle(boolean systemStateIdle) {
        mSystemStateIdle = systemStateIdle;
    }

    @Override
    public boolean getSystemStateIdle() {
        return mSystemStateIdle;
    }

    @Override
    public void setUserStatus(boolean userStatus) {
        mUserStatus = userStatus;
    }

    @Override
    public boolean getUserStatus() {
        return mUserStatus;
    }

    @Override
    public void setAntitheftStatus(boolean antitheftStatus) {
        mAntitheftStatus = antitheftStatus;
    }

    @Override
    public boolean getAntitheftStatus() {
        return mAntitheftStatus;
    }

    @Override
    public void setLkFinishProcessed() {
        mLkFinishProcessed = true;
    }

    @Override
    public boolean getLkFinishProcessed() {
        return mLkFinishProcessed;
    }
}
