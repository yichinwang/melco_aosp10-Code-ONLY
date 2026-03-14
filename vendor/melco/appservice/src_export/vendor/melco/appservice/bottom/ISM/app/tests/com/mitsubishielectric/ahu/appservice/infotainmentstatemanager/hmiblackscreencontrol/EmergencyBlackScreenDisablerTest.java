package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class EmergencyBlackScreenDisablerTest {

    @Mock private IBlackScreenHideNotificationListener mHmiBlackScreenControlMock;
    private EmergencyBlackScreenDisabler mBlackScreenDisabler;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mBlackScreenDisabler = new EmergencyBlackScreenDisabler(mHmiBlackScreenControlMock);
    }

    @Test(expected = NullPointerException.class)
    public void listenerIsNull() {
        mBlackScreenDisabler = new EmergencyBlackScreenDisabler(null);
    }

    @Test
    public void emergencyStateChanged() {
        mBlackScreenDisabler.onEmergencyStateChanged(true);
        verify(mHmiBlackScreenControlMock, times(1)).onBlackScreenHidingConditionChanged();
    }

    @Test
    public void emergencyStateNotChanged() {
        mBlackScreenDisabler.onEmergencyStateChanged(false);
        verifyZeroInteractions(mHmiBlackScreenControlMock);
    }

    @Test
    public void emergencyOn_BlackScreenDisabled() {
        mBlackScreenDisabler.onEmergencyStateChanged(true);
        assertTrue(mBlackScreenDisabler.isBlackScreenDisabled(true, false, false));
        assertTrue(mBlackScreenDisabler.isBlackScreenDisabled(false, true, false));
    }

    @Test
    public void emergencyOn_BlackScreenNotDisabled() {
        mBlackScreenDisabler.onEmergencyStateChanged(true);
        assertFalse(mBlackScreenDisabler.isBlackScreenDisabled(false, false, true));
    }
}
