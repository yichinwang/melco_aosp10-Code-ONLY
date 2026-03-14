package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol;

import static org.junit.Assert.assertFalse;
import static org.mockito.Mockito.mock;

import java.util.Arrays;
import java.util.Collection;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

@RunWith(Parameterized.class)
public final class ResumeSplashBlackScreenDisablerParamsTest {
    private final boolean mUserOff;
    private final boolean mScreenOff;
    private final boolean mAbnormal;

    private final ResumeSplashBlackScreenDisabler mBlackScreenDisabler;

    public ResumeSplashBlackScreenDisablerParamsTest(
            boolean userOff, boolean screenOff, boolean abnormal) {
        mUserOff = userOff;
        mScreenOff = screenOff;
        mAbnormal = abnormal;
        mBlackScreenDisabler =
                new ResumeSplashBlackScreenDisabler(
                        mock(IBlackScreenHideNotificationListener.class));
    }

    @Parameterized.Parameters
    public static Collection<Boolean[]> dataSetForDefaultTesting() {
        return Arrays.asList(
                new Boolean[][] {
                    {false, false, false},
                    {true, false, false},
                    {false, true, false},
                    {false, false, true},
                    {true, true, false},
                    {true, false, true},
                    {false, true, true},
                    {true, true, true}
                });
    }

    @Test
    public void blackScreenIsNotDisabledByDefault() {
        assertFalse(mBlackScreenDisabler.isBlackScreenDisabled(mUserOff, mScreenOff, mAbnormal));
    }
}
