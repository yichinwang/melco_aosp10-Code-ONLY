/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.connections.tbmfota;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.tbmfotaserviceinterface.ITbmFotaActualUpdateStsCallback;
import com.mitsubishielectric.ahu.lib.tbmfotaserviceinterface.ITbmFotaActualUpdateStsManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest({
    ITbmFotaActualUpdateStsCallback.class,
    ITbmFotaActualUpdateStsManager.class,
    TbmFotaActualUpdateStsCallback.class,
    TbmFotaManager.class})
@SuppressStaticInitializationFor("com.fca.uconnectservice.connections.tbmfota.TbmFotaActualUpdateStsCallback")
@RunWith(PowerMockRunner.class)
public class TbmFotaManagerTest {

    private ITbmFotaActualUpdateStsManager mServiceMock;

    private TbmFotaActualUpdateStsCallback mCallbackProviderMock;

    private ITbmFotaActualUpdateStsCallback mCallbackMock;

    private TbmFotaManager mManager;

    @Before
    public void createInstance() throws Exception {
        mServiceMock = mock(ITbmFotaActualUpdateStsManager.class);
        mCallbackProviderMock = mock(TbmFotaActualUpdateStsCallback.class);
        mCallbackMock = mock(ITbmFotaActualUpdateStsCallback.class);

        whenNew(TbmFotaActualUpdateStsCallback.class).withNoArguments()
                .thenReturn(mCallbackProviderMock);
        when(mCallbackProviderMock.getCallback()).thenReturn(mCallbackMock);

        mManager = new TbmFotaManager();
        mManager.setService(mServiceMock);
    }

    @Test
    public void REF_30802_UT_001_isConnected_true() {
        assertTrue(mManager.isConnected()); // service is set in the method annotated with Before
    }

    @Test
    public void REF_30802_UT_002_isConnected_false() {
        mManager.setService(null);

        assertFalse(mManager.isConnected());
    }

    @Test
    public void REF_30802_UT_003_registerAsyncConnection() throws SecurityException, RemoteException {
        mManager.registerAsyncConnection();

        verify(mServiceMock).registerAsyncConnection(mCallbackMock);
    }

    @Test
    public void REF_30802_UT_004_unRegisterAsyncConnection() throws SecurityException, RemoteException {
        mManager.unRegisterAsyncConnection();

        verify(mServiceMock).unRegisterAsyncConnection(mCallbackMock);
    }

}
