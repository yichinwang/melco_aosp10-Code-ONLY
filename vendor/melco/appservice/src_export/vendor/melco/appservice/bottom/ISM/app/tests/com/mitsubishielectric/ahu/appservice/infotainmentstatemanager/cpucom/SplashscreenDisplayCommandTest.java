package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.*;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESplashscreenState;
import org.junit.Test;

public class SplashscreenDisplayCommandTest {
    @Test
    public void createCommand() {
        SplashscreenDisplayCommand command =
                new SplashscreenDisplayCommand(ESplashscreenState.SPLASH_SCREEN_NOT_DISPLAYED);
        assertEquals(command.cmd, 0x85);
        assertEquals(command.subCmd, 0x8F);
        assertEquals(command.data[0], 7);
        assertEquals(command.data[1], 0);
    }

    @Test
    public void checkRebootNotNeeded() {
        SplashscreenDisplayCommand command =
                new SplashscreenDisplayCommand(ESplashscreenState.SPLASH_SCREEN_NOT_DISPLAYED);
        assertEquals(command.data[2], 2);
    }

    @Test
    public void checkRebootNeeded() {
        SplashscreenDisplayCommand command =
                new SplashscreenDisplayCommand(ESplashscreenState.SPLASH_SCREEN_DISPLAYED);
        assertEquals(command.data[2], 9);
    }

    @Test(expected = IllegalArgumentException.class)
    public void checkIllegal() {
        SplashscreenDisplayCommand command =
                new SplashscreenDisplayCommand(ESplashscreenState.UNKNOWN);
    }
}
