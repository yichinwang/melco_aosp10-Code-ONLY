/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

public class IsmFsmContextTest {
    private IsmFsmContext mIsmFsmContext;

    @Before
    public void setUp() {
        mIsmFsmContext = new IsmFsmContext();
    }

    @Test
    public void setDisclaimerShown() {
        mIsmFsmContext.setDisclaimerShown(true);

        assertTrue(mIsmFsmContext.getDisclaimerShown());
    }

    @Test
    public void getDisclaimerShownDefault() {
        assertFalse(mIsmFsmContext.getDisclaimerShown());
    }

    @Test
    public void setStartupAnimationShown() {
        mIsmFsmContext.setStartupAnimationShown(true);

        assertTrue(mIsmFsmContext.getStartupAnimationShown());
    }

    @Test
    public void getStartupAnimationShownDefault() {
        assertFalse(mIsmFsmContext.getStartupAnimationShown());
    }

    @Test
    public void setSplashScreenDisplayEndNotificationReceived() {
        mIsmFsmContext.setSplashScreenDisplayEndNotificationReceived(true);

        assertTrue(mIsmFsmContext.getSplashScreenDisplayEndNotificationReceived());
    }

    @Test
    public void getSplashScreenDisplayEndNotificationReceivedDefault() {
        assertFalse(mIsmFsmContext.getSplashScreenDisplayEndNotificationReceived());
    }

    @Test
    public void setSystemStateIdle() {
        mIsmFsmContext.setSystemStateIdle(true);
        assertTrue(mIsmFsmContext.getSystemStateIdle());
    }

    @Test
    public void getSystemStateIdleDefault() {
        assertFalse(mIsmFsmContext.getSystemStateIdle());
    }

    @Test
    public void setUserStatus() {
        mIsmFsmContext.setUserStatus(true);
        assertTrue(mIsmFsmContext.getUserStatus());
    }

    @Test
    public void getUserStatusDefault() {
        assertFalse(mIsmFsmContext.getUserStatus());
    }

    @Test
    public void setAntitheftStatus() {
        mIsmFsmContext.setAntitheftStatus(true);
        assertTrue(mIsmFsmContext.getAntitheftStatus());
    }

    @Test
    public void getAntitheftStatusDefault() {
        assertFalse(mIsmFsmContext.getAntitheftStatus());
    }

    @Test
    public void setLkFinishProcessed() {
        mIsmFsmContext.setLkFinishProcessed();
        assertTrue(mIsmFsmContext.getLkFinishProcessed());
    }

    @Test
    public void getLkFinishProcessedDefault() {
        assertFalse(mIsmFsmContext.getLkFinishProcessed());
    }
}
