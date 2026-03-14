package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public final class SplashBlackScreenDisablerTest {
    private final IBlackScreenHideNotificationListener mNotificationListenerMock;
    private final SplashBlackScreenDisabler mBlackScreenDisabler;

    public SplashBlackScreenDisablerTest() {
        mockStatic(MLog.class);

        mNotificationListenerMock = mock(IBlackScreenHideNotificationListener.class);
        mBlackScreenDisabler = new SplashBlackScreenDisabler(mNotificationListenerMock);
    }

    @Test(expected = NullPointerException.class)
    public void createInstanceWithNullListener() {
        new SplashBlackScreenDisabler(null);
    }

    @Test
    public void splashScreenStatusChanged() {
        mBlackScreenDisabler.splashScreenStatusChanged(true);
        verify(mNotificationListenerMock, times(1)).onBlackScreenHidingConditionChanged();
    }

    @Test
    public void splashScreenStatusNotChanged() {
        mBlackScreenDisabler.splashScreenStatusChanged(false);
        verifyZeroInteractions(mNotificationListenerMock);
    }

    @Test
    public void onStateChangedFromIdleToStandbySplashOn() {
        mBlackScreenDisabler.splashScreenStatusChanged(true);
        verify(mNotificationListenerMock, times(1)).onBlackScreenHidingConditionChanged();
        mBlackScreenDisabler.onStateChanged(ESystemState.IDLE);
        verify(mNotificationListenerMock, times(2)).onBlackScreenHidingConditionChanged();
        mBlackScreenDisabler.onStateChanged(ESystemState.STANDBY);
        verify(mNotificationListenerMock, times(3)).onBlackScreenHidingConditionChanged();
    }

    @Test
    public void onStateChangedFromIdleToFullSplashOn() {
        mBlackScreenDisabler.splashScreenStatusChanged(true);
        verify(mNotificationListenerMock, times(1)).onBlackScreenHidingConditionChanged();
        mBlackScreenDisabler.onStateChanged(ESystemState.IDLE);
        verify(mNotificationListenerMock, times(2)).onBlackScreenHidingConditionChanged();
        mBlackScreenDisabler.onStateChanged(ESystemState.FULL);
        verifyNoMoreInteractions(mNotificationListenerMock);
    }

    @Test
    public void onStateChangedSplashOff() {
        mBlackScreenDisabler.splashScreenStatusChanged(false);

        for (final ESystemState systemState : ESystemState.values()) {
            mBlackScreenDisabler.onStateChanged(systemState);
            verifyZeroInteractions(mNotificationListenerMock);
        }
    }

    @Test
    public void isBlackScreenDisabled() {
        mBlackScreenDisabler.splashScreenStatusChanged(true);
        mBlackScreenDisabler.onStateChanged(ESystemState.IDLE);
        assertTrue(mBlackScreenDisabler.isBlackScreenDisabled(true, false, false));
        assertTrue(mBlackScreenDisabler.isBlackScreenDisabled(false, false, false));
    }

    @Test
    public void isBlackScreenNotDisabled() {
        mBlackScreenDisabler.splashScreenStatusChanged(true);
        mBlackScreenDisabler.onStateChanged(ESystemState.IDLE);
        assertFalse(mBlackScreenDisabler.isBlackScreenDisabled(false, true, false));
        assertFalse(mBlackScreenDisabler.isBlackScreenDisabled(false, false, true));
    }
}
