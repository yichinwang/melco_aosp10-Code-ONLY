/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.os.RemoteException;
import android.os.RemoteCallbackList;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@PrepareForTest({RestoreStatusNotifier.class})
@RunWith(PowerMockRunner.class)
public class RestoreStatusNotifierTest {

    private static final int NUM_OF_LISTENERS = 1;

    @Mock private RemoteCallbackList mRemoteCallbackListMock;
    @Mock private IRestoreStatusCallback mIRestoreStatusCallbackMock;
    @Mock private RestoreStatus mRestoreStatusMock;

    @Before
    public void setup() throws Exception {
        whenNew(RemoteCallbackList.class).withAnyArguments().thenReturn(null);

        Whitebox.setInternalState(RestoreStatusNotifier.class, "sCallbackList",
                mRemoteCallbackListMock);
    }

    @Test
    public void REF_30710_UT_001_notifyAllSubscribers_true() throws Exception {
        setupRestoreStatusGetting(true);
        setupBroadcasting();

        new RestoreStatusNotifier().notifyAllSubscribers();

        verifyBroadcasting(true);
    }

    @Test
    public void REF_30710_UT_002_notifyAllSubscribers_false() throws Exception {
        setupRestoreStatusGetting(false);
        setupBroadcasting();

        new RestoreStatusNotifier().notifyAllSubscribers();

        verifyBroadcasting(false);
    }

    @Test
    public void REF_30710_UT_003_notifyAllSubscribers_throwException() throws Exception {
        setupRestoreStatusGetting(true);
        setupBroadcasting();

        doThrow(RemoteException.class).when(mIRestoreStatusCallbackMock).restoreComplete(true);

        new RestoreStatusNotifier().notifyAllSubscribers();

        verify(mRemoteCallbackListMock).finishBroadcast();
    }

    @Test
    public void REF_30710_UT_004_registerCallback() throws Exception {
        new RestoreStatusNotifier().registerCallback(mIRestoreStatusCallbackMock);

        verify(mRemoteCallbackListMock).register(mIRestoreStatusCallbackMock);
    }

    @Test
    public void REF_30710_UT_005_registerCallback_null() throws Exception {
        new RestoreStatusNotifier().registerCallback(null);

        verify(mRemoteCallbackListMock, never()).register(any());
    }

    @Test
    public void REF_30710_UT_006_unregisterCallback() throws Exception {
        new RestoreStatusNotifier().unregisterCallback(mIRestoreStatusCallbackMock);

        verify(mRemoteCallbackListMock).unregister(mIRestoreStatusCallbackMock);
    }

    @Test
    public void REF_30710_UT_007_unregisterCallback_null() throws Exception {
        new RestoreStatusNotifier().unregisterCallback(null);

        verify(mRemoteCallbackListMock, never()).unregister(any());
    }

    private void setupRestoreStatusGetting(boolean status) throws Exception {
        whenNew(RestoreStatus.class).withAnyArguments().thenReturn(mRestoreStatusMock);

        when(mRestoreStatusMock.getRestoreStatus()).thenReturn(status);
    }

    private void setupBroadcasting() {
        when(mRemoteCallbackListMock.beginBroadcast()).thenReturn(NUM_OF_LISTENERS);
        when(mRemoteCallbackListMock.getBroadcastItem(anyInt())).
                thenReturn(mIRestoreStatusCallbackMock);
    }

    private void verifyBroadcasting(boolean status) throws Exception {
        verify(mIRestoreStatusCallbackMock).restoreComplete(status);
        verify(mRemoteCallbackListMock).finishBroadcast();
    }
}
