package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol;

import static org.junit.Assert.assertFalse;
import static org.mockito.Mockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EGeolocationPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Arrays;
import java.util.Collection;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;

@RunWith(PowerMockRunner.class)
@PowerMockRunnerDelegate(Parameterized.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({MLog.class})
public class GeolocationPopupBlackScreenDisablerParamsTest {
    private boolean mUserOff;
    private boolean mScreenOff;
    private boolean mAbnormal;

    private IBlackScreenHideNotificationListener mHmiBlackScreenControlMock =
            mock(IBlackScreenHideNotificationListener.class);
    private GeolocationPopupBlackScreenDisabler mBlackScreenDisabler;

    public GeolocationPopupBlackScreenDisablerParamsTest(
            boolean userOff, boolean screenOff, boolean abnormal) {
        mockStatic(MLog.class);

        mUserOff = userOff;
        mScreenOff = screenOff;
        mAbnormal = abnormal;
        mBlackScreenDisabler = new GeolocationPopupBlackScreenDisabler(mHmiBlackScreenControlMock);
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

    @Test
    public void geolocationPopupShow_SystemStateNotIdle_BlackScreenIsNotDisabled() {
        mBlackScreenDisabler.onGeolocationPopupStatusChanged(EGeolocationPopupStatus.SHOW);
        for (ESystemState state : ESystemState.values()) {
            if (state != ESystemState.IDLE) {
                mBlackScreenDisabler.onStateChanged(state);
                assertFalse(
                        mBlackScreenDisabler.isBlackScreenDisabled(
                                mUserOff, mScreenOff, mAbnormal));
            }
        }
    }

    @Test
    public void geolocationPopupHide_SystemStateIdle_BlackScreenIsNotDisabled() {
        mBlackScreenDisabler.onStateChanged(ESystemState.IDLE);
        assertFalse(mBlackScreenDisabler.isBlackScreenDisabled(mUserOff, mScreenOff, mAbnormal));
    }
}
