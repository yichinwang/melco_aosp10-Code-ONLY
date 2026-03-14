/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.selfreboot.ISelfRebootProcessor;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class SelfRebootProcessorVpsListenerTest {

    private SelfRebootProcessorVpsListener mSelfRebootProcessorVpsListener;

    @Mock ISelfRebootProcessor mISelfRebootProcessorMock;

    @Before
    public void createTestObject() {
        mSelfRebootProcessorVpsListener =
                new SelfRebootProcessorVpsListener(mISelfRebootProcessorMock);
    }

    /**
     * Verifies that the functions enableCounting() and checkSelfReboot() can be called from
     * interface ISelfRebootProcessor.
     */
    @Test
    public void onAppResumeTest() {
        // Action
        mSelfRebootProcessorVpsListener.onAppResume();

        // Verification
        verify(mISelfRebootProcessorMock, times(1)).checkSelfReboot();
    }

    @Test
    public void onAppStart() {
        mSelfRebootProcessorVpsListener.onAppStart();
        verifyZeroInteractions(mISelfRebootProcessorMock);
    }

    @Test
    public void onAppRestart() {
        mSelfRebootProcessorVpsListener.onAppRestart();
        verifyZeroInteractions(mISelfRebootProcessorMock);
    }

    @Test
    public void onAppStop() {
        // Action
        mSelfRebootProcessorVpsListener.onAppStop();

        // Verification
        verify(mISelfRebootProcessorMock, times(1)).checkSelfReboot();
    }
}
