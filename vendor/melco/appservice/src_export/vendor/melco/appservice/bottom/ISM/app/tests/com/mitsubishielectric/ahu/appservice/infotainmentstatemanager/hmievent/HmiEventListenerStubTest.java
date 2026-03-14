package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmievent;

import org.junit.Before;
import org.junit.Test;

public class HmiEventListenerStubTest {
    private HmiEventListenerStub mHmiEventListenerStub;

    @Before
    public void setUp() {
        mHmiEventListenerStub = new HmiEventListenerStub();
    }

    @Test
    public void readyToDisplayFullHmi() {
        mHmiEventListenerStub.readyToDisplayFullHmi();
    }

    @Test
    public void shutdownScreenDisplayEnd() {
        mHmiEventListenerStub.shutdownScreenDisplayEnd();
    }

    @Test
    public void splashScreenDisplayEnd() {
        mHmiEventListenerStub.splashScreenDisplayEnd();
    }

    @Test
    public void startupAnimationDisplayEnd() {
        mHmiEventListenerStub.startupAnimationDisplayEnd();
    }

    @Test
    public void fullHmiIsDisplayed() {
        mHmiEventListenerStub.fullHmiIsDisplayed();
    }

    @Test
    public void blackScreenIsDisplayed() {
        mHmiEventListenerStub.blackScreenIsDisplayed();
    }

    @Test
    public void blackScreenDateAndTimeDisplayed() {
        mHmiEventListenerStub.blackScreenDateAndTimeDisplayed();
    }

    @Test
    public void disclaimerDisplayed() {
        mHmiEventListenerStub.disclaimerDisplayed();
    }
}
