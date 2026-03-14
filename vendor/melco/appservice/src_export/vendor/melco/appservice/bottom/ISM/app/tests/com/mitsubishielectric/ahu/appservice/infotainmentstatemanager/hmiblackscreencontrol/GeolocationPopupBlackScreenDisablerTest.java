package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EGeolocationPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class GeolocationPopupBlackScreenDisablerTest {

    private IBlackScreenHideNotificationListener mHmiBlackScreenControlMock =
            mock(IBlackScreenHideNotificationListener.class);
    private GeolocationPopupBlackScreenDisabler mBlackScreenDisabler;

    public GeolocationPopupBlackScreenDisablerTest() {
        mockStatic(MLog.class);
        mBlackScreenDisabler = new GeolocationPopupBlackScreenDisabler(mHmiBlackScreenControlMock);
    }

    @Test(expected = NullPointerException.class)
    public void listenerIsNull() {
        mBlackScreenDisabler = new GeolocationPopupBlackScreenDisabler(null);
    }

    @Test
    public void geolocationPopupStatusChanged() {
        mBlackScreenDisabler.onGeolocationPopupStatusChanged(EGeolocationPopupStatus.SHOW);
        verify(mHmiBlackScreenControlMock, times(1)).onBlackScreenHidingConditionChanged();
    }

    @Test
    public void geolocationPopupStatusNotChanged() {
        mBlackScreenDisabler.onGeolocationPopupStatusChanged(EGeolocationPopupStatus.HIDE);
        verifyZeroInteractions(mHmiBlackScreenControlMock);
    }

    @Test
    public void geolocationPopupShow_SystemStateIdle_BlackScreenIsDisabled() {
        mBlackScreenDisabler.onGeolocationPopupStatusChanged(EGeolocationPopupStatus.SHOW);
        mBlackScreenDisabler.onStateChanged(ESystemState.IDLE);
        assertTrue(mBlackScreenDisabler.isBlackScreenDisabled(true, false, false));
        assertTrue(mBlackScreenDisabler.isBlackScreenDisabled(false, false, false));
    }

    @Test
    public void geolocationPopupShow_SystemStateIdle_BlackScreenIsNotDisabled() {
        mBlackScreenDisabler.onGeolocationPopupStatusChanged(EGeolocationPopupStatus.SHOW);
        mBlackScreenDisabler.onStateChanged(ESystemState.IDLE);
        assertFalse(mBlackScreenDisabler.isBlackScreenDisabled(false, true, false));
        assertFalse(mBlackScreenDisabler.isBlackScreenDisabled(false, false, true));
    }

    @Test
    public void systemStateChangedFromIdleToStandbyGeolocationPopupOn() {
        mBlackScreenDisabler.onGeolocationPopupStatusChanged(EGeolocationPopupStatus.SHOW);
        verify(mHmiBlackScreenControlMock, times(1)).onBlackScreenHidingConditionChanged();
        mBlackScreenDisabler.onStateChanged(ESystemState.IDLE);
        verify(mHmiBlackScreenControlMock, times(2)).onBlackScreenHidingConditionChanged();
        mBlackScreenDisabler.onStateChanged(ESystemState.STANDBY);
        verify(mHmiBlackScreenControlMock, times(3)).onBlackScreenHidingConditionChanged();
    }

    @Test
    public void systemStateChangedFromIdleToFullGeolocationPopupOn() {
        mBlackScreenDisabler.onGeolocationPopupStatusChanged(EGeolocationPopupStatus.SHOW);
        verify(mHmiBlackScreenControlMock, times(1)).onBlackScreenHidingConditionChanged();
        mBlackScreenDisabler.onStateChanged(ESystemState.IDLE);
        verify(mHmiBlackScreenControlMock, times(2)).onBlackScreenHidingConditionChanged();
        mBlackScreenDisabler.onStateChanged(ESystemState.FULL);
        verifyNoMoreInteractions(mHmiBlackScreenControlMock);
    }

    @Test
    public void systemStateChangedGeolocationPopupOff() {
        mBlackScreenDisabler.onGeolocationPopupStatusChanged(EGeolocationPopupStatus.HIDE);
        for (ESystemState systemState : ESystemState.values()) {
            mBlackScreenDisabler.onStateChanged(systemState);
            verifyZeroInteractions(mHmiBlackScreenControlMock);
        }
    }
}
