/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.connections.esm;

import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.fca.uconnectservice.connections.AppManagerLoader;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.CertProviderServiceManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        AppManagerLoader.class,
        VehicleConfigManagerAdapter.class,
        Const.class,
        MLog.class,
        ExtSrvManager.class,
        CertProviderServiceManager.class,
        VehicleConfigManager.class,
        ComponentName.class,
        ServiceConnection.class,
        IBinder.class,
        EsmConnection.class})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter"})
public class EsmConnectionTest {

    private VehicleConfigManagerAdapter mVcmAdapterMock = null;

    private VehicleConfigManager mVcManagerMock;

    private ExtSrvManager mExtSrvManagerMock = null;

    private EsmConnection mEsmConnection = null;

    private ComponentName mNameMock = null;

    private IBinder mIBinderMock;

    private AppManagerLoader mLoaderMock;

    private void resetInstance() {
        Whitebox.setInternalState(mEsmConnection, "sConnection", (EsmConnection) null,
                EsmConnection.class);
    }

    @Before
    public void createInstance() throws Exception {
        mVcmAdapterMock = mock(VehicleConfigManagerAdapter.class);
        mVcManagerMock = mock(VehicleConfigManager.class);
        mExtSrvManagerMock = mock(ExtSrvManager.class);
        mNameMock = mock(ComponentName.class);
        mIBinderMock = mock(IBinder.class);
        mLoaderMock = mock(AppManagerLoader.class);
        mockStatic(VehicleConfigManager.class);
        mockStatic(ExtSrvManager.class);
        mockStatic(MLog.class);
        mockStatic(CertProviderServiceManager.class);
        mockStatic(AppManagerLoader.class);
        mockStatic(VehicleConfigManagerAdapter.class);

        when(VehicleConfigManager.getInstance()).thenReturn(mVcManagerMock);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManagerMock);
        when(AppManagerLoader.getInstance()).thenReturn(mLoaderMock);
        when(VehicleConfigManagerAdapter.getInstance()).thenReturn(mVcmAdapterMock);

        mEsmConnection = EsmConnection.getInstance();
        resetInstance();
    }

    @Test
    public void REF_30789_UT_001_getInstance_first_call() {
        // drop static field holding instance to simulate the first call
        // and neglect the effect of the instance creation in the @Before annotated method
        resetInstance();
        assertNotNull(EsmConnection.getInstance());
    }

    @Test
    public void REF_30789_UT_002_getInstance_while_instance_already_created() {
        // drop static field holding instance to simulate the first call
        // and neglect the effect of the instance creation in the @Before annotated method
        resetInstance();
        assertNotNull(EsmConnection.getInstance());
        assertNotNull(EsmConnection.getInstance());
    }

    @Test
    public void REF_30789_UT_003_getInstance_onServiceConnected() {
        mEsmConnection.onServiceConnected(mNameMock, mIBinderMock);

        verifyStatic(ExtSrvManager.class);
        ExtSrvManager.setBinder(mIBinderMock);
        verify(mExtSrvManagerMock).getService(Const.CERTPROVIDER_SERVICE);
        verify(mExtSrvManagerMock).getService(Const.VEHICLE_CONFIG_READER_SERVICE);
    }

    @Test
    public void REF_30789_UT_004_getInstance_onServiceConnected_nulled_name_nulled_service() {
        // the expected result is an absence of NPE in scope of the EsmConnection class
        mEsmConnection.onServiceConnected(null, null);
    }

    @Test
    public void REF_30789_UT_005_getInstance_onServiceConnected_nulled_name() {
        // the expected result is an absence of NPE in scope of the EsmConnection class
        mEsmConnection.onServiceConnected(null, mIBinderMock);
    }

    @Test
    public void REF_30789_UT_006_getInstance_onServiceConnected_nulled_service() {
        // the expected result is an absence of NPE in scope of the EsmConnection class
        mEsmConnection.onServiceConnected(mNameMock, null);
    }

    @Test
    public void REF_30789_UT_007_getInstance_onServiceConnected_nulled_cert_provider() {
        when(mExtSrvManagerMock.getService(Const.CERTPROVIDER_SERVICE)).thenReturn(null);

        mEsmConnection.onServiceConnected(mNameMock, mIBinderMock);

        verifyStatic(CertProviderServiceManager.class, never());
        CertProviderServiceManager.setBinder(any());
    }

    @Test
    public void REF_30789_UT_008_getInstance_onServiceConnected_cert_provider_not_null() {
        IBinder certProviderBinderMock = mock(IBinder.class);
        when(mExtSrvManagerMock.getService(Const.CERTPROVIDER_SERVICE))
                .thenReturn(certProviderBinderMock);

        mEsmConnection.onServiceConnected(mNameMock, mIBinderMock);

        verifyStatic(CertProviderServiceManager.class);
        CertProviderServiceManager.setBinder(certProviderBinderMock);
    }

    @Test
    public void REF_30789_UT_009_getInstance_onServiceConnected_nulled_vehicleConfigReader() {
        when(mExtSrvManagerMock.getService(Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(null);

        mEsmConnection.onServiceConnected(mNameMock, mIBinderMock);

        verifyStatic(VehicleConfigManager.class, never());
        VehicleConfigManager.setReaderBinder(any());
        verify(mVcmAdapterMock, never()).initializeConnection(mVcManagerMock);
        verify(mLoaderMock, never()).launch();
    }

    @Test
    public void REF_30789_UT_010_getInstance_onServiceConnected_vehicleConfigReader_not_null() {
        IBinder vcReaderBinderMock = mock(IBinder.class);
        when(mExtSrvManagerMock.getService(Const.VEHICLE_CONFIG_READER_SERVICE))
                .thenReturn(vcReaderBinderMock);

        mEsmConnection.onServiceConnected(mNameMock, mIBinderMock);

        verifyStatic(VehicleConfigManager.class);
        VehicleConfigManager.setReaderBinder(vcReaderBinderMock);
        verify(mVcmAdapterMock).initializeConnection(mVcManagerMock);
        verify(mLoaderMock).launch();
    }

    @Test
    public void REF_30789_UT_011_onServiceDisconnected() {
        mEsmConnection.onServiceDisconnected(mNameMock);
    }

    @Test
    public void REF_30789_UT_012_onServiceDisconnected_nulled_name() {
        mEsmConnection.onServiceDisconnected(null);
    }
}
