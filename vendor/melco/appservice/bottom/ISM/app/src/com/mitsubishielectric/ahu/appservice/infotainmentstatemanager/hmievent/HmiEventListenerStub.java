/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmievent;

/**
 * This class represents abstract HmiEventListener Stub. It provides default implementation for all
 * methods from {@link IHmiEventListener}
 */
public class HmiEventListenerStub implements IHmiEventListener {

    @Override
    public void readyToDisplayFullHmi() {}

    @Override
    public void shutdownScreenDisplayEnd() {}

    @Override
    public void splashScreenDisplayEnd() {}

    @Override
    public void startupAnimationDisplayEnd() {}

    @Override
    public void fullHmiIsDisplayed() {}

    @Override
    public void blackScreenIsDisplayed() {}

    @Override
    public void blackScreenDateAndTimeDisplayed() {}

    @Override
    public void disclaimerDisplayed() {}

    @Override
    public void screenOffDisplayed() {}
}
