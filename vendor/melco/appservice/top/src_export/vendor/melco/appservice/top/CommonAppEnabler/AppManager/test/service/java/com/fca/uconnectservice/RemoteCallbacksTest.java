/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice;

import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@PrepareForTest({
        ISecondAppStsCallback.class,
        MLog.class,
        RemoteCallbackList.class,
        RemoteCallbacks.class,
        RemoteException.class,
        SecondAppSts.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@RunWith(PowerMockRunner.class)
public class RemoteCallbacksTest {

    private AutoCloseable mOpenedMocks;

    @Mock private RemoteCallbackList<ISecondAppStsCallback> mCallbackListMock;

    @Mock private ISecondAppStsCallback mClientMock;

    @Before
    public void setup() throws Exception {
        mOpenedMocks = MockitoAnnotations.openMocks(mCallbackListMock);
        mockStatic(MLog.class);

        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(RemoteCallbackList.class));

        when(mCallbackListMock.getBroadcastItem(anyInt())).thenReturn(mClientMock);

        Whitebox.setInternalState(RemoteCallbacks.getInstance(), "mStsCallbackList",
                mCallbackListMock, RemoteCallbacks.class);
    }

    @After
    public void cleanUp() throws Exception {
        mOpenedMocks.close();
    }

    @Test
    public void REF_29275_UT_001_sendAppStatuses_one_client() {
        testSendAppStatusesCommon(1);
    }

    @Test
    public void REF_29275_UT_002_sendAppStatuses_several_clients() {
        testSendAppStatusesCommon(3);
    }

    @Test
    public void REF_29275_UT_003_sendAppStatuses_no_clients() {
        testSendAppStatusesCommon(0);
    }

    @Test
    public void REF_29275_UT_004_sendAppStatuses_remoteException() {
        testSendAppStatusesException(new RemoteException());
    }

    @Test
    public void REF_29275_UT_005_sendAppStatuses_securityException() {
        testSendAppStatusesException(new SecurityException());
    }

    @Test
    public void REF_29275_UT_006_registerCallback() {
        RemoteCallbacks.getInstance().registerCallback(mClientMock);

        verify(mCallbackListMock).register(mClientMock);
    }

    @Test
    public void REF_29275_UT_007_unregisterCallback() {
        RemoteCallbacks.getInstance().unregisterCallback(mClientMock);

        verify(mCallbackListMock).unregister(mClientMock);
    }

    private void testSendAppStatusesCommon(int clientsCount) {
        when(mCallbackListMock.beginBroadcast()).thenReturn(clientsCount);

        SecondAppSts[] notificationData = new SecondAppSts[] {mock(SecondAppSts.class)};
        RemoteCallbacks.getInstance().sendAppStatuses(notificationData);

        try {
            verify(mClientMock, times(clientsCount)).onSecondAppStsChange(notificationData);
            verify(mCallbackListMock).finishBroadcast();
        } catch (RemoteException ex) {
            fail(ex.getMessage());
        }
    }

    private void testSendAppStatusesException(Exception e) {
        when(mCallbackListMock.beginBroadcast()).thenReturn(1);
        try {
            doThrow(e.getClass()).when(mClientMock).onSecondAppStsChange(any());
        } catch (RemoteException ex) {
            fail(ex.getMessage());
        }

        RemoteCallbacks.getInstance()
                .sendAppStatuses(new SecondAppSts[] {mock(SecondAppSts.class)});
        verify(mCallbackListMock).finishBroadcast();

        // Verification: if the given exception is propagated here, then verification is failed.
    }

}
