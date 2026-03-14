/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.splashscreencontrol;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SPSCP_SPLASH_SCREEN_STATE_CHANGED;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESplashscreenState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmievent.HmiEventListenerStub;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.IVehiclePowerServiceStateListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * This class manages Splash state activation/deactivation depending on notifications from VPS and
 * SystemUI
 */
public final class SplashscreenControlProcessor extends HmiEventListenerStub
        implements IVehiclePowerServiceStateListener {
    private final ISplashscreenControlListener mListener;

    public SplashscreenControlProcessor(ISplashscreenControlListener listener) {
        mListener =
                Objects.requireNonNull(
                        listener, "ISM. SplashscreenControlProcessor: listener is null");
    }

    @Override
    public synchronized void fullHmiIsDisplayed() {
        processSplashState(ESplashscreenState.SPLASH_SCREEN_NOT_DISPLAYED);
    }

    @Override
    public synchronized void onAppStart() {
        processSplashState(ESplashscreenState.SPLASH_SCREEN_DISPLAYED);
    }

    @Override
    public synchronized void onAppRestart() {
        processSplashState(ESplashscreenState.SPLASH_SCREEN_DISPLAYED);
    }

    @Override
    public void onAppStop() {}

    @Override
    public synchronized void onAppResume() {
        processSplashState(ESplashscreenState.SPLASH_SCREEN_DISPLAYED);
    }

    private void processSplashState(ESplashscreenState state) {
        MLog.i(ISM_FUNCTION_ID, SPSCP_SPLASH_SCREEN_STATE_CHANGED, state.toString());
        mListener.onSplashscreenStateChanged(state);
    }
}
