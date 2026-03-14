package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public final class ResumeSplashBlackScreenDisablerTest {
    private final IBlackScreenHideNotificationListener mNotificationListenerMock;
    private final ResumeSplashBlackScreenDisabler mBlackScreenDisabler;

    public ResumeSplashBlackScreenDisablerTest() {
        mockStatic(MLog.class);
        mNotificationListenerMock = mock(IBlackScreenHideNotificationListener.class);
        mBlackScreenDisabler = new ResumeSplashBlackScreenDisabler(mNotificationListenerMock);
    }

    @Test(expected = NullPointerException.class)
    public void createInstanceWithNullListener() {
        new ResumeSplashBlackScreenDisabler(null);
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
    public void isBlackScreenDisabled() {
        mBlackScreenDisabler.splashScreenStatusChanged(true);
        assertTrue(mBlackScreenDisabler.isBlackScreenDisabled(true, false, false));
        assertTrue(mBlackScreenDisabler.isBlackScreenDisabled(false, false, false));
    }

    @Test
    public void isBlackScreenNotDisabled() {
        mBlackScreenDisabler.splashScreenStatusChanged(true);
        assertFalse(mBlackScreenDisabler.isBlackScreenDisabled(false, true, false));
        assertFalse(mBlackScreenDisabler.isBlackScreenDisabled(false, false, true));
    }
}
