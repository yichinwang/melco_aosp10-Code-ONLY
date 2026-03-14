package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESplashscreenState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.processor.IInfotainmentStateControl;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.splashscreencontrol.ISplashscreenControlListener;
import java.util.Objects;

public class SplashScreenInfotainmentStateProcessor implements ISplashscreenControlListener {
    private final IInfotainmentStateControl mInfotainmentStateControler;

    public SplashScreenInfotainmentStateProcessor(
            IInfotainmentStateControl infotainmentStateControler) {
        mInfotainmentStateControler =
                Objects.requireNonNull(
                        infotainmentStateControler, "IInfotainmentStateControl parameter is null");
    }

    @Override
    public void onSplashscreenStateChanged(ESplashscreenState state) {
        if (state == ESplashscreenState.SPLASH_SCREEN_DISPLAYED) {
            mInfotainmentStateControler.addState(EISState.Splash);
        } else {
            mInfotainmentStateControler.removeState(EISState.Splash);
        }
    }
}
