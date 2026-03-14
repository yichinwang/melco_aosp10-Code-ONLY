/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.palsadapter;

import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class PersonalAccountListenerServiceConnectorTest {

    @Mock
    private Context mContext;

    @Mock
    private PersonalAccountListener mListener;

    private MockContext mMockContext;
    private IPersonalAccountListenerService mService;
    private IBinder mBinder;
    private PersonalAccountListenerServiceConnector mConnector;

    @Before
    public void setUp() {
        mBinder = Mockito.mock(IBinder.class);
        mService = Mockito.mock(IPersonalAccountListenerService.class);
        Mockito.when(mBinder.queryLocalInterface(Mockito.anyString()))
                .thenReturn(mService);
        mMockContext = Mockito.spy(new MockContext(mContext));
        mConnector = new PersonalAccountListenerServiceConnector(mMockContext, mListener);
    }

    @Test
    public void testBindSuccessfully() throws RemoteException {
        mMockContext.invokeServiceConnected(mBinder);
        Mockito.verify(mService).registerCallBack(mListener);
        Mockito.verify(mMockContext, Mockito.times(1)).bindService(
                Mockito.any(), Mockito.any(), Mockito.anyInt());
    }

    @Test
    public void testBindFssSuccessfullyWithReconnection() throws RemoteException {
        mMockContext.invokeServiceConnected(mBinder);
        Mockito.verify(mService).registerCallBack(mListener);
        Mockito.verify(mMockContext, Mockito.times(1)).bindService(
                Mockito.any(), Mockito.any(), Mockito.anyInt());

        mMockContext.invokeServiceDisconnected();
        Mockito.verify(mService).unregisterCallback(mListener);

        mMockContext.invokeServiceConnected(mBinder);
        Mockito.verify(mService, Mockito.times(2)).registerCallBack(mListener);
    }

    @Test
    public void testBindNullBinderReceived() {
        mMockContext.invokeServiceConnected(null);
        Mockito.verifyZeroInteractions(mService);
    }

    @Test
    public void testBindServiceNotFound() {
        Mockito.when(mMockContext.bindService(Mockito.any(), Mockito.any(), Mockito.anyInt()))
                .thenReturn(false);
        mConnector = new PersonalAccountListenerServiceConnector(mMockContext, mListener);
        Mockito.verifyZeroInteractions(mService);
    }

    private static class MockContext extends ContextWrapper {

        private final ComponentName mComponentName = new ComponentName(
                PersonalAccountListenerConstants.PROFILE_SERVICE_PACKAGE_NAME,
                PersonalAccountListenerConstants.PROFILE_SERVICE_PACKAGE_NAME
                        + PersonalAccountListenerConstants.PROFILE_SERVICE_CLASS_NAME);

        private ServiceConnection mServiceConnection;

        public MockContext(Context base) {
            super(base);
        }

        @Override
        public boolean bindService(Intent service, ServiceConnection conn, int flags) {
            mServiceConnection = conn;
            return true;
        }

        public void invokeServiceConnected(IBinder binder) {
            mServiceConnection.onServiceConnected(mComponentName, binder);
        }

        public void invokeServiceDisconnected() {
            mServiceConnection.onServiceDisconnected(mComponentName);
        }
    }
}
