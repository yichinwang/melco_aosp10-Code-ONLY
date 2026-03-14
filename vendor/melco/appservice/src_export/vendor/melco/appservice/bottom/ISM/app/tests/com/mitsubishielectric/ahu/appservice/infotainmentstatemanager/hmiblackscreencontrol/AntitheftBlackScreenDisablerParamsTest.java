package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol;

import static org.junit.Assert.assertFalse;
import static org.mockito.Mockito.mock;

import java.util.Arrays;
import java.util.Collection;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

@RunWith(Parameterized.class)
public class AntitheftBlackScreenDisablerParamsTest {
    private boolean mUserOff;
    private boolean mScreenOff;
    private boolean mAbnormal;

    private IBlackScreenHideNotificationListener mHmiBlackScreenControlMock =
            mock(IBlackScreenHideNotificationListener.class);
    private AntitheftBlackScreenDisabler mBlackScreenDisabler;

    public AntitheftBlackScreenDisablerParamsTest(
            boolean userOff, boolean screenOff, boolean abnormal) {
        mUserOff = userOff;
        mScreenOff = screenOff;
        mAbnormal = abnormal;
        mBlackScreenDisabler = new AntitheftBlackScreenDisabler(mHmiBlackScreenControlMock);
    }

    @Parameterized.Parameters
    public static Collection dataSetForDefaultTesting() {
        return Arrays.asList(
                new Object[][] {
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
