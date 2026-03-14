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
public class AntitheftBlackScreenDisablerTest {

    @Mock private IBlackScreenHideNotificationListener mHmiBlackScreenControlMock;
    private AntitheftBlackScreenDisabler mBlackScreenDisabler;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mBlackScreenDisabler = new AntitheftBlackScreenDisabler(mHmiBlackScreenControlMock);
    }

    @Test(expected = NullPointerException.class)
    public void listenerIsNull() {
        mBlackScreenDisabler = new AntitheftBlackScreenDisabler(null);
    }

    @Test
    public void antitheftStatusChanged() {
        mBlackScreenDisabler.onAntitheftUserOnStateChanged(true, false);
        verify(mHmiBlackScreenControlMock, times(1)).onBlackScreenHidingConditionChanged();
    }

    @Test
    public void antitheftStatusNotChanged() {
        mBlackScreenDisabler.onAntitheftUserOnStateChanged(false, false);
        verifyZeroInteractions(mHmiBlackScreenControlMock);
    }

    @Test
    public void antitheftOn_BlackScreenDisabled() {
        mBlackScreenDisabler.onAntitheftUserOnStateChanged(true, false);
        assertTrue(mBlackScreenDisabler.isBlackScreenDisabled(true, false, false));
    }

    @Test
    public void antitheftOn_BlackScreenNotDisabled() {
        mBlackScreenDisabler.onAntitheftUserOnStateChanged(true, false);
        assertFalse(mBlackScreenDisabler.isBlackScreenDisabled(true, true, false));
        assertFalse(mBlackScreenDisabler.isBlackScreenDisabled(true, false, true));
    }
}
