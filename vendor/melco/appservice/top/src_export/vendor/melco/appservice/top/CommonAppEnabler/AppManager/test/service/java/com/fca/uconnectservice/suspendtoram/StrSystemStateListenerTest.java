/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.suspendtoram;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.Binder;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest({SuspendToRamController.class, Binder.class})
@SuppressStaticInitializationFor({"com.fca.uconnectservice.suspendtoram.SuspendToRamController"})
@RunWith(PowerMockRunner.class)
public class StrSystemStateListenerTest {

    @Mock private SuspendToRamController mSuspendToRamControllerMock;

    @Before
    public void setup() {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        mockStatic(SuspendToRamController.class);
        when(SuspendToRamController.getInstance()).thenReturn(mSuspendToRamControllerMock);
    }

    @Test
    public void REF_19151_UT_001_onSystemStateChange_allSystemStates() {
        StrSystemStateListener listener = new StrSystemStateListener();

        for (ESystemState state : ESystemState.values()) {
            listener.onSystemStateChange(state);

            verify(mSuspendToRamControllerMock).updateCurrentSystemState(state);
        }
    }

    @Test
    public void REF_19151_UT_002_onSystemStateChange_nullSystemState() {
        new StrSystemStateListener().onSystemStateChange(null);

        verify(mSuspendToRamControllerMock).updateCurrentSystemState(null);
    }
}
