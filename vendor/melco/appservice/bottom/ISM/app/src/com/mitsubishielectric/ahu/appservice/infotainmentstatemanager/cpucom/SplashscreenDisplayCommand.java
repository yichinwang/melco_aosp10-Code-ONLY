package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESplashscreenState;

/** This is a concrete class to create splashscreen display status changed CpuCommand */
public class SplashscreenDisplayCommand extends MainStatusNotificationCommand {
    private static final byte SPALSHSCREEN_ON = 9;
    private static final byte SPALSHSCREEN_OFF = 2;
    private static final byte TYPE = 7;

    public SplashscreenDisplayCommand(ESplashscreenState splashScreenDisplayState) {
        data = new byte[3];
        data[0] = TYPE;
        data[1] = 0;
        switch (splashScreenDisplayState) {
            case SPLASH_SCREEN_DISPLAYED:
                data[2] = SPALSHSCREEN_ON;
                break;
            case SPLASH_SCREEN_NOT_DISPLAYED:
                data[2] = SPALSHSCREEN_OFF;
                break;
            default:
                throw new IllegalArgumentException(
                        "Illegal splashscreen display state: " + splashScreenDisplayState);
        }
    }
}
