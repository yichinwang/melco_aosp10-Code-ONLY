/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ignition.IIgnitionCounter;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.EScreenProgress;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class IgnitionControlVpsListenerTest {

    private IgnitionControlVpsListener mIgnitionControlVpsListener;

    @Mock IIgnitionCounter mIIgnitionCounterMock;

    @Before
    public void createTestObject() {
        mockStatic(MLog.class);

        mIgnitionControlVpsListener = new IgnitionControlVpsListener(mIIgnitionCounterMock);
    }

    @Test(expected = NullPointerException.class)
    public void ignitionCounterIsNull() {
        mIgnitionControlVpsListener = new IgnitionControlVpsListener(null);
    }

    /** Verifies that onIgnition() method is called in APP_STOP */
    @Test
    public void onAppStopTest() {
        // Action
        mIgnitionControlVpsListener.onAppStop();

        // Verification
        verify(mIIgnitionCounterMock, times(1)).onIgnition();
    }

    /** Verifies that getIgnitionNumber() method is called in APP_START */
    @Test
    public void onAppStartTest() {
        // Action
        mIgnitionControlVpsListener.onAppStart();

        // Verification
        verify(mIIgnitionCounterMock, times(1)).getIgnitionNumber();
    }

    /** Verifies that getIgnitionNumber() method is called in APP_RESUME */
    @Test
    public void onAppResumeTest() {
        // Action
        mIgnitionControlVpsListener.onAppResume();

        // Verification
        verify(mIIgnitionCounterMock, times(1)).getIgnitionNumber();
    }

    /** Verifies that getIgnitionNumber() method is called in APP_RESTART */
    @Test
    public void onAppRestartTest() {
        // Action
        mIgnitionControlVpsListener.onAppRestart();

        // Verification
        verify(mIIgnitionCounterMock, times(1)).getIgnitionNumber();
    }

    /**
     * Verifies that clearIgnitionCounter() method is called if Disclaimer was displayed in early
     * boot phase
     */
    @Test
    public void onBootDaemonFinishedDiDisplayedTest() {
        // Action
        mIgnitionControlVpsListener.bootDaemonFinished(EScreenProgress.DISCLAIMER);

        // Verification
        verify(mIIgnitionCounterMock, times(1)).clearIgnitionCounter();
    }

    /**
     * Verifies that clearIgnitionCounter() method is not called if Disclaimer was not displayed in
     * early boot phase
     */
    @Test
    public void onBootDaemonDiNotDisplayedTest() {
        // Action
        mIgnitionControlVpsListener.bootDaemonFinished(EScreenProgress.BLACK_SCREEN);

        // Verification
        verifyZeroInteractions(mIIgnitionCounterMock);
    }
}
