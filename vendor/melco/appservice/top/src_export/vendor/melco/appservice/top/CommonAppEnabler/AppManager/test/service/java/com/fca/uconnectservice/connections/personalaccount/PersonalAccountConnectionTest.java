/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.connections.personalaccount;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.ComponentName;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountServiceCallback;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest(fullyQualifiedNames = {
        "com.fca.uconnectservice.connections.personalaccount.PersonalAccountConnection*",
        "com.fca.uconnectservice.connections.personalaccount.PersonalAccountManager",
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountServiceCallback*",
        "android.content.ComponentName"})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
public class PersonalAccountConnectionTest {

    private PersonalAccountConnection mPersonalAccountConnection;

    private PersonalAccountManager mManagerMock;

    private ComponentName mComponentNameMock;

    private IBinder mIBinderMock;

    private IPersonalAccountServiceCallback mServiceMock;

    @Before
    public void createInstance() throws Exception {
        mManagerMock = mock(PersonalAccountManager.class);
        mIBinderMock = mock(IBinder.class);
        mComponentNameMock = mock(ComponentName.class);
        mServiceMock = mock(IPersonalAccountServiceCallback.class);
        mockStatic(MLog.class);
        mockStatic(IPersonalAccountServiceCallback.Stub.class);

        whenNew(PersonalAccountManager.class).withNoArguments().thenReturn(mManagerMock);

        resetInstance();
        mPersonalAccountConnection = PersonalAccountConnection.getInstance();
    }

    @Test
    public void REF_30794_UT_001_getInstance_once() {
        resetInstance();
        assertNotNull(PersonalAccountConnection.getInstance());
    }

    @Test
    public void REF_30794_UT_002_getInstance_twice() {
        resetInstance();
        assertNotNull(PersonalAccountConnection.getInstance());
        assertNotNull(PersonalAccountConnection.getInstance());
    }

    @Test
    public void REF_30794_UT_003_onServiceConnected_name_not_null_service_not_null()
            throws RemoteException {
        when(IPersonalAccountServiceCallback.Stub.asInterface(any())).then(invocation -> {
            assertEquals(mIBinderMock, invocation.getArgument(0));
            return mServiceMock;
        });

        mPersonalAccountConnection.onServiceConnected(mComponentNameMock, mIBinderMock);

        verify(mManagerMock).setService(mServiceMock);
        verify(mManagerMock).registerCallBack();
    }

    @Test
    public void REF_30794_UT_004_onServiceConnected_name_null_service_not_null() throws Exception {
        when(IPersonalAccountServiceCallback.Stub.asInterface(any())).then(invocation -> {
            assertEquals(mIBinderMock, invocation.getArgument(0));
            return mServiceMock;
        });

        mPersonalAccountConnection.onServiceConnected(null, mIBinderMock);

        verify(mManagerMock).setService(mServiceMock);
        verify(mManagerMock).registerCallBack();
    }

    @Test
    public void REF_30794_UT_005_onServiceConnected_name_not_null_service_null() throws Exception {
        when(IPersonalAccountServiceCallback.Stub.asInterface(any())).then(invocation -> {
            assertNull(invocation.getArgument(0));
            return mServiceMock;
        });

        mPersonalAccountConnection.onServiceConnected(mComponentNameMock, null);

        verify(mManagerMock).setService(mServiceMock);
        verify(mManagerMock).registerCallBack();
    }

    @Test
    public void REF_30794_UT_006_onServiceConnected_name_null_service_null() throws Exception {
        when(IPersonalAccountServiceCallback.Stub.asInterface(any())).then(invocation -> {
            assertNull(invocation.getArgument(0));
            return mServiceMock;
        });

        mPersonalAccountConnection.onServiceConnected(null, null);

        verify(mManagerMock).setService(mServiceMock);
        verify(mManagerMock).registerCallBack();
    }

    @Test
    public void REF_30794_UT_007_onServiceConnected_remoteException() throws RemoteException {
        doThrow(RemoteException.class).when(mManagerMock).registerCallBack();

        mPersonalAccountConnection.onServiceConnected(mComponentNameMock, mIBinderMock);
    }

    @Test
    public void REF_30794_UT_008_onServiceDisconnected_name_not_null() throws RemoteException {
        mPersonalAccountConnection.onServiceDisconnected(mComponentNameMock);

        verify(mManagerMock).unregisterCallback();
        verify(mManagerMock).setService(null);
    }

    @Test
    public void REF_30794_UT_009_onServiceDisconnected_name_null() throws RemoteException {
        mPersonalAccountConnection.onServiceDisconnected(null);

        verify(mManagerMock).unregisterCallback();
        verify(mManagerMock).setService(null);
    }

    @Test
    public void REF_30794_UT_010_onServiceDisconnected_remoteException() throws RemoteException {
        doThrow(RemoteException.class).when(mManagerMock).unregisterCallback();

        mPersonalAccountConnection.onServiceDisconnected(mComponentNameMock);
    }

    private void resetInstance() {
        Whitebox.setInternalState(PersonalAccountConnection.class, "sConnection",
                (PersonalAccountConnection) null);
    }

}
