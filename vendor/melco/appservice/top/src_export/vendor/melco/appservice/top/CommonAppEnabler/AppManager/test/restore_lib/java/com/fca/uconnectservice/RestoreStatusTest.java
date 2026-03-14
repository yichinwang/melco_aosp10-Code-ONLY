/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest({RestoreStatus.class, RestoreStatusNotifier.class})
@SuppressStaticInitializationFor({"com.fca.uconnectservice.RestoreStatusNotifier"})
@RunWith(PowerMockRunner.class)
public class RestoreStatusTest {

    @Mock private RestoreStatusNotifier mRestoreStatusNotifierMock;

    private RestoreStatus mRestoreStatus;

    @Before
    public void setup() throws Exception {
        whenNew(RestoreStatusNotifier.class).withAnyArguments().
                thenReturn(mRestoreStatusNotifierMock);

        mRestoreStatus = new RestoreStatus();
        // reset internal state for static variable sRestoreComplete
        mRestoreStatus.startRestoreProccess();
    }

    @Test
    public void REF_30711_UT_001_startRestoreProccess() {
        mRestoreStatus.startRestoreProccess();

        assertFalse(mRestoreStatus.getRestoreStatus());
        verify(mRestoreStatusNotifierMock, never()).notifyAllSubscribers();
    }

    @Test
    public void REF_30711_UT_002_suspendRestoreProccess() {
        mRestoreStatus.suspendRestoreProccess();

        assertFalse(mRestoreStatus.getRestoreStatus());
        verify(mRestoreStatusNotifierMock).notifyAllSubscribers();
    }

    @Test
    public void REF_30711_UT_003_finishRestoreProccess() {
        mRestoreStatus.finishRestoreProccess();

        assertTrue(mRestoreStatus.getRestoreStatus());
        verify(mRestoreStatusNotifierMock).notifyAllSubscribers();
    }

    @Test
    public void REF_30711_UT_004_getRestoreStatus() {
        assertFalse(mRestoreStatus.getRestoreStatus());

        mRestoreStatus.finishRestoreProccess();
        assertTrue(mRestoreStatus.getRestoreStatus());

        mRestoreStatus.startRestoreProccess();
        assertFalse(mRestoreStatus.getRestoreStatus());

        mRestoreStatus.suspendRestoreProccess();
        assertFalse(mRestoreStatus.getRestoreStatus());
    }
}
