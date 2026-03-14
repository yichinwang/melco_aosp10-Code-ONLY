/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.connections.personalaccount;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.FCAProfile;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountCloudInterface;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountCloudListener;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountServiceCallback;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest({
        MLog.class,
        PersonalAccountCallback.class,
        PersonalAccountManager.class})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.fca.uconnectservice.connections.personalaccount.PersonalAccountCallback"})
@RunWith(PowerMockRunner.class)
public class PersonalAccountManagerTest {

    private static final String PROFILE_ID = "ProfileId";

    private PersonalAccountCallback mCallbackProviderMock;

    private IPersonalAccountCloudListener mCallbackMock;

    private IPersonalAccountServiceCallback mServiceMock;

    private IPersonalAccountCloudInterface mCloudInterfaceMock;

    private FCAProfile mFcaProfileMock;

    private PersonalAccountManager mManager;

    @Before
    public void createInstance() throws Exception {
        mockStatic(PersonalAccountCallback.class);
        mockStatic(MLog.class);

        mCallbackProviderMock = mock(PersonalAccountCallback.class);
        mCallbackMock = mock(IPersonalAccountCloudListener.class);
        mServiceMock = mock(IPersonalAccountServiceCallback.class);
        mCloudInterfaceMock = mock(IPersonalAccountCloudInterface.class);
        mFcaProfileMock = mock(FCAProfile.class);

        whenNew(PersonalAccountCallback.class).withNoArguments().thenReturn(mCallbackProviderMock);
        when(mCallbackProviderMock.getCallback()).thenReturn(mCallbackMock);

        mManager = new PersonalAccountManager();
    }

    @Test
    public void REF_30795_UT_001_setService_nulled_service() throws RemoteException {
        mManager.setService(null);

        verify(mServiceMock, never()).registerCloudInterfaces();
    }

    @Test
    public void REF_30795_UT_002_setService_service_not_null() throws RemoteException {
        mManager.setService(mServiceMock);

        verify(mServiceMock).registerCloudInterfaces();
    }

    @Test
    public void REF_30795_UT_003_setService_registerCloudInterfaces_remoteException() throws RemoteException {
        when(mServiceMock.registerCloudInterfaces()).thenThrow(RemoteException.class);

        mManager.setService(mServiceMock);
    }

    @Test
    public void REF_30795_UT_004_registerCallBack_callback_not_null_interface_not_null() throws RemoteException {
        when(mServiceMock.registerCloudInterfaces()).thenReturn(mCloudInterfaceMock);
        mManager.setService(mServiceMock);

        mManager.registerCallBack();

        verify(mServiceMock).registerProfileManagerCallBack(mCallbackMock);
    }

    @Test
    public void REF_30795_UT_005_registerCallBack_interface_null() throws RemoteException {
        when(mServiceMock.registerCloudInterfaces()).thenReturn(null);
        mManager.setService(mServiceMock);

        mManager.registerCallBack();
    }

    @Test
    public void REF_30795_UT_006_registerCallBack_setService_has_not_been_called() throws RemoteException {
        mManager.registerCallBack();

        // no exception - passed
    }

    @Test
    public void REF_30795_UT_007_registerCallBack_fcaProfile_null() throws RemoteException {
        when(mServiceMock.registerCloudInterfaces()).thenReturn(mCloudInterfaceMock);
        when(mCloudInterfaceMock.getCurrentProfile()).thenReturn(null);
        mManager.setService(mServiceMock);

        mManager.registerCallBack();

        verifyStatic(PersonalAccountCallback.class, never());
        PersonalAccountCallback.determineCurrentValetMode(anyString());
    }

    @Test
    public void REF_30795_UT_008_registerCallBack_fcaProfile_not_null() throws RemoteException {
        when(mServiceMock.registerCloudInterfaces()).thenReturn(mCloudInterfaceMock);
        when(mCloudInterfaceMock.getCurrentProfile()).thenReturn(mFcaProfileMock);
        when(mFcaProfileMock.getProfileId()).thenReturn(PROFILE_ID);
        mManager.setService(mServiceMock);

        mManager.registerCallBack();

        verifyStatic(PersonalAccountCallback.class);
        PersonalAccountCallback.determineCurrentValetMode(PROFILE_ID);
    }

    @Test
    public void REF_30795_UT_009_unregisterCallBack_service_not_null() throws RemoteException {
        when(mCallbackProviderMock.getCallback()).thenReturn(mCallbackMock);
        mManager.setService(mServiceMock);

        mManager.unregisterCallback();

        verify(mServiceMock).unregisterProfileManagerCallBack(mCallbackMock);
    }

    @Test
    public void REF_30795_UT_010_unregisterCallBack_service_null() throws RemoteException {
        mManager.unregisterCallback();

        verify(mServiceMock, never()).unregisterProfileManagerCallBack(any());
    }

}
