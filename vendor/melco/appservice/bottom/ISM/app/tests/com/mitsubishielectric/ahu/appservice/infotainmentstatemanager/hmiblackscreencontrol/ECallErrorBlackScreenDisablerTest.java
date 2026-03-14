package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallErrorStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class ECallErrorBlackScreenDisablerTest {

    @Mock private IBlackScreenHideNotificationListener mHmiBlackScreenControlMock;
    private ECallErrorBlackScreenDisabler mBlackScreenDisabler;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        mBlackScreenDisabler = new ECallErrorBlackScreenDisabler(mHmiBlackScreenControlMock);
    }

    @Test(expected = NullPointerException.class)
    public void listenerIsNull() {
        mBlackScreenDisabler = new ECallErrorBlackScreenDisabler(null);
    }

    @Test
    public void eCallErrorStatusChanged() {
        mBlackScreenDisabler.onECallErrorStatusChanged(EECallErrorStatus.ON);
        verify(mHmiBlackScreenControlMock, times(1)).onBlackScreenHidingConditionChanged();
    }

    @Test
    public void eCallErrorStatusNotChanged() {
        mBlackScreenDisabler.onECallErrorStatusChanged(EECallErrorStatus.OFF);
        verifyZeroInteractions(mHmiBlackScreenControlMock);
    }

    @Test
    public void eCallErrorOn_SystemStateIdle_BlackScreenIsDisabled() {
        mBlackScreenDisabler.onECallErrorStatusChanged(EECallErrorStatus.ON);
        mBlackScreenDisabler.onStateChanged(ESystemState.IDLE);
        assertTrue(mBlackScreenDisabler.isBlackScreenDisabled(true, false, false));
        assertTrue(mBlackScreenDisabler.isBlackScreenDisabled(false, false, false));
    }

    @Test
    public void eCallErrorOn_SystemStateStandby_BlackScreenIsDisabled() {
        mBlackScreenDisabler.onECallErrorStatusChanged(EECallErrorStatus.ON);
        mBlackScreenDisabler.onStateChanged(ESystemState.STANDBY);
        assertTrue(mBlackScreenDisabler.isBlackScreenDisabled(true, false, false));
        assertTrue(mBlackScreenDisabler.isBlackScreenDisabled(false, false, false));
    }

    @Test
    public void eCallErrorOff_SystemStateStandby_BlackScreenIsDisabled() {
        mBlackScreenDisabler.onStateChanged(ESystemState.STANDBY);
        assertFalse(mBlackScreenDisabler.isBlackScreenDisabled(true, false, false));
        assertFalse(mBlackScreenDisabler.isBlackScreenDisabled(false, false, false));
    }

    @Test
    public void eCallErrorOn_SystemStateIdle_BlackScreenIsNotDisabled() {
        mBlackScreenDisabler.onECallErrorStatusChanged(EECallErrorStatus.ON);
        mBlackScreenDisabler.onStateChanged(ESystemState.IDLE);
        assertFalse(mBlackScreenDisabler.isBlackScreenDisabled(false, true, false));
        assertFalse(mBlackScreenDisabler.isBlackScreenDisabled(false, false, true));
    }
}
