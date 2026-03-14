/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import android.os.Handler;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.verify;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Handler.class, FOTAStateMachine.class})
public class TBMUpdateAvailableListenerProxyTest {
    @Mock private FOTAStateMachine mockFotaStateMachine;
    private TBMUpdateAvailableListenerProxy mTBMUpdateAvailableListenerProxy;

    @Before
    public void setUp() {
        mTBMUpdateAvailableListenerProxy = new TBMUpdateAvailableListenerProxy(mockFotaStateMachine);
    }

    @Test
    public void onUpdateAvailable() {
        mTBMUpdateAvailableListenerProxy.onUpdateAvailable();
        verify(mockFotaStateMachine).sendSMMessage(SMMessage.SM_MESSAGE_SERVER_INITIATED_UPDATE);
    }
}
