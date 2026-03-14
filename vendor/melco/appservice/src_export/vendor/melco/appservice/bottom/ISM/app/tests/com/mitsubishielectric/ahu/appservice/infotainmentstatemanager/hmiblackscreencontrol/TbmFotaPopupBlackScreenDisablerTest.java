package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaPopupStatus;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class TbmFotaPopupBlackScreenDisablerTest {

    @Mock private IBlackScreenHideNotificationListener mHmiBlackScreenControlMock;
    private TbmFotaPopupBlackScreenDisabler mBlackScreenDisabler;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mBlackScreenDisabler = new TbmFotaPopupBlackScreenDisabler(mHmiBlackScreenControlMock);
    }

    @Test(expected = NullPointerException.class)
    public void listenerIsNull() {
        mBlackScreenDisabler = new TbmFotaPopupBlackScreenDisabler(null);
    }

    @Test
    public void tbmFotaPopupStatusChanged() {
        mBlackScreenDisabler.onTbmFotaPopupStatusNotification(ETbmFotaPopupStatus.SHOW);
        verify(mHmiBlackScreenControlMock, times(1)).onBlackScreenHidingConditionChanged();
    }

    @Test
    public void tbmFotaPopupStatusNotChanged() {
        mBlackScreenDisabler.onTbmFotaPopupStatusNotification(ETbmFotaPopupStatus.HIDE);
        verifyZeroInteractions(mHmiBlackScreenControlMock);
    }

    @Test
    public void tbmFotaPopupOn_SystemStateIdle_BlackScreenIsDisabled() {
        mBlackScreenDisabler.onTbmFotaPopupStatusNotification(ETbmFotaPopupStatus.SHOW);
        mBlackScreenDisabler.onStateChanged(ESystemState.IDLE);
        assertTrue(mBlackScreenDisabler.isBlackScreenDisabled(true, false, false));
        assertTrue(mBlackScreenDisabler.isBlackScreenDisabled(false, false, false));
    }

    @Test
    public void tbmFotaPopupOn_SystemStateIdle_BlackScreenIsNotDisabled() {
        mBlackScreenDisabler.onTbmFotaPopupStatusNotification(ETbmFotaPopupStatus.SHOW);
        mBlackScreenDisabler.onStateChanged(ESystemState.IDLE);
        assertFalse(mBlackScreenDisabler.isBlackScreenDisabled(false, true, false));
        assertFalse(mBlackScreenDisabler.isBlackScreenDisabled(false, false, true));
    }
}
