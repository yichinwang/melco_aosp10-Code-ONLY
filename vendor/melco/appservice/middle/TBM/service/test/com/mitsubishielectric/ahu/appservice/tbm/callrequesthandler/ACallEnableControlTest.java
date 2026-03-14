/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.ITBMConfigurationProvider;
import com.mitsubishielectric.ahu.appservice.tbm.isminteraction.ISystemStateProcessorListener;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState.FULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState.IDLE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState.SLEEP;
import static com.mitsubishielectric.ahu.appservice.tbm.configprovider.EACallButtonConfig.ABSENT;
import static com.mitsubishielectric.ahu.appservice.tbm.configprovider.EACallButtonConfig.HARD_WIRED_TBM_DIRECT;
import static com.mitsubishielectric.ahu.appservice.tbm.configprovider.EACallButtonConfig.REMOTE_TBM_DIRECT;
import static junit.framework.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public final class ACallEnableControlTest {
    @Mock
    private ITBMConfigurationProvider mConfigProviderMock;

    private IACallEnableControl mACallEnableControl;

    @Before
    public void setUp() {
        mACallEnableControl = new ACallEnableControl(mConfigProviderMock);
    }

    @Test(expected = NullPointerException.class)
    public void testConfigProviderIsNull() {
        mACallEnableControl = new ACallEnableControl(null);
    }

    @Test
    public void testACallEnabled() {
        when(mConfigProviderMock.isTBMPresent()).thenReturn(true);
        when(mConfigProviderMock.getACallButtonConfig()).thenReturn(HARD_WIRED_TBM_DIRECT);
        ((ISystemStateProcessorListener)mACallEnableControl).onSystemStateChanged(IDLE);
        assertTrue(mACallEnableControl.isACallEnabled());

        when(mConfigProviderMock.getACallButtonConfig()).thenReturn(REMOTE_TBM_DIRECT);
        ((ISystemStateProcessorListener)mACallEnableControl).onSystemStateChanged(FULL);
        assertTrue(mACallEnableControl.isACallEnabled());
    }

    @Test
    public void testACallDisabled() {
        /**
         * Testcase when isACallButtonPresent == false (unknown system state)
         */
        when(mConfigProviderMock.isTBMPresent()).thenReturn(true);
        when(mConfigProviderMock.getACallButtonConfig()).thenReturn(HARD_WIRED_TBM_DIRECT);
        assertFalse(mACallEnableControl.isACallEnabled());

        /**
         * Testcase when isACallButtonPresent == false (wrong system state)
         */
        when(mConfigProviderMock.getACallButtonConfig()).thenReturn(REMOTE_TBM_DIRECT);
        ((ISystemStateProcessorListener)mACallEnableControl).onSystemStateChanged(SLEEP);
        assertFalse(mACallEnableControl.isACallEnabled());

        /**
         * Testcase when isACallButtonEnabled == false (EACallButtonConfig is wrong)
         */
        when(mConfigProviderMock.getACallButtonConfig()).thenReturn(ABSENT);
        ((ISystemStateProcessorListener)mACallEnableControl).onSystemStateChanged(FULL);
        assertFalse(mACallEnableControl.isACallEnabled());

        /**
         * Testcase when isTBMPresent == false
         */
        when(mConfigProviderMock.isTBMPresent()).thenReturn(false);
        assertFalse(mACallEnableControl.isACallEnabled());
    }
}
