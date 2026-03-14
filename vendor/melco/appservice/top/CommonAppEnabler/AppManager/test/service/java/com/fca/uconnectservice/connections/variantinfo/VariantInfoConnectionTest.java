/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.connections.variantinfo;

import static com.fca.uconnect.managers.IVariantInfo.VALUE_STATE_OFF;
import static com.fca.uconnect.managers.IVariantInfo.VALUE_STATE_ON;
import static com.fca.uconnect.managers.IVariantInfo.VALUE_STATE_SNA;
import static com.fca.uconnectservice.connections.AppManagerLoader.PROPERTY_NOT_SUPPORTED_VALUE;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;

import com.fca.ahu.lib.variantinfolib.VariantInfo;
import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.connections.AppManagerLoader;
import com.mitsubishielectric.ahu.appservice.fcavariantinfoserviceinterface.IFcaVariantInfoService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.connections.IServiceConnectionHandler;
import com.mitsubishielectric.ahu.lib.utillib.connections.ServiceConnector;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Objects;

@RunWith(PowerMockRunner.class)
@PrepareForTest( fullyQualifiedNames = {
        "com.fca.uconnectservice.connections.variantinfo.VariantInfoConnection*",
        "com.fca.uconnectservice.connections.variantinfo.VarianInfoManager",
        "com.mitsubishielectric.ahu.appservice.fcavariantinfoserviceinterface.IFcaVariantInfoService*",
        "com.fca.uconnectservice.connections.variantinfo.VariantInfoConnectionEstablisher",
        "com.fca.uconnect.managers.IVariantInfo",
        "com.fca.ahu.lib.variantinfolib.VariantInfo",
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.fca.uconnectservice.connections.AppManagerLoader",
        "android.content.ComponentName",
        "android.content.Context",
        "com.mitsubishielectric.ahu.lib.utillib.ServiceConnector"})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.fca.uconnectservice.connections.variantinfo.VarianInfoManager"})
public class VariantInfoConnectionTest {

    private static final String PKG_VARIANT_INFO_SERVICE =
        "com.mitsubishielectric.ahu.appservice.fcacarserviceconnected";

    private static final String CLS_VARIANT_INFO_SERVICE =
        "com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.FcaVariantInfoService";

    private static final String LOG_TAG = AppManagerService.class.getSimpleName();

    private static final int[] AVAILABLE_VALUES = new int[] {
        VALUE_STATE_ON, VALUE_STATE_OFF, -384, Integer.MIN_VALUE, Integer.MAX_VALUE, 7845
    };

    private VariantInfoConnection mConnection;

    private IServiceConnectionHandler mConnectionHandler;

    private VarianInfoManager mManagerMock;

    private VariantInfo mVariantInfoMock;

    private AppManagerLoader mLoaderMock;

    private ComponentName mNameMock;

    private IBinder mIBinderMock;

    private VariantInfoConnectionEstablisher mEstablisherMock;

    private IFcaVariantInfoService mServiceMock;

    private Context mContextMock;

    private ServiceConnector mServiceConnectorMock;

    @Before
    public void createInstance() throws Exception {
        mManagerMock = mock(VarianInfoManager.class);
        mVariantInfoMock = mock(VariantInfo.class);
        mIBinderMock = mock(IBinder.class);
        mNameMock = mock(ComponentName.class);
        mEstablisherMock = mock(VariantInfoConnectionEstablisher.class);
        mServiceMock = mock(IFcaVariantInfoService.class);
        mLoaderMock = mock(AppManagerLoader.class);
        mContextMock = mock(Context.class);
        mServiceConnectorMock = mock(ServiceConnector.class);

        mockStatic(MLog.class);
        mockStatic(AppManagerLoader.class);
        mockStatic(IFcaVariantInfoService.Stub.class);
        mockStatic(VarianInfoManager.class);

        when(VarianInfoManager.getInstance()).thenReturn(mManagerMock);
        when(AppManagerLoader.getInstance()).thenReturn(mLoaderMock);
        when(IFcaVariantInfoService.Stub.asInterface(mIBinderMock)).thenReturn(mServiceMock);

        whenNew(VariantInfoConnectionEstablisher.class).withNoArguments()
                .thenReturn(mEstablisherMock);
        whenNew(VariantInfo.class).withArguments(mServiceMock).thenReturn(mVariantInfoMock);
        whenNew(ComponentName.class)
                .withArguments(PKG_VARIANT_INFO_SERVICE, CLS_VARIANT_INFO_SERVICE)
                .thenReturn(mNameMock);
        // Get private anonymous impl of IServiceConnectionHandler and
        // insert mocked ServiceConnector.
        whenNew(ServiceConnector.class).withAnyArguments()
                .then(inv -> {
                    Object[] args = inv.getArguments();
                    if (args.length == 4) {
                        if (Objects.equals(mContextMock, args[0])) {
                            if (Objects.equals(LOG_TAG, args[1])) {
                                if (Objects.equals(mNameMock, args[3])) {
                                    mConnectionHandler = (IServiceConnectionHandler) args[2];
                                    return mServiceConnectorMock;
                                }
                            }
                        }
                    }
                    return null;
                });

        mConnection = new VariantInfoConnection(mContextMock);
    }

    @Test
    public void REF_30807_UT_001_connect() {
        mConnection.connect();

        verify(mServiceConnectorMock).connectToService();
    }

    @Test
    public void REF_30807_UT_002_disconnect() {
        mConnection.disconnect();

        verify(mServiceConnectorMock).disconnectFromService();
    }

    @Test
    public void REF_30807_UT_003_initManager_tbm_presence_is_available() throws Exception {
        for (int presenceVal : AVAILABLE_VALUES) {
            when(mManagerMock.getTBMPresentAvoidingCache()).thenReturn(presenceVal);

            assertTrue(mConnectionHandler.initManager(mNameMock, mIBinderMock));

            verifyInitForAvailableCase(presenceVal);

            // reset the test environment
            createInstance();
        }
    }

    @Test
    public void REF_30807_UT_004_initManager_tbm_presence_is_not_available() {
        when(mManagerMock.getTBMPresentAvoidingCache()).thenReturn(VALUE_STATE_SNA);

        assertTrue(mConnectionHandler.initManager(mNameMock, mIBinderMock));

        verifyInitForNotAvailableCase();
    }

    @Test
    public void REF_30807_UT_005_initManager_nulled_binder() {
        assertFalse(mConnectionHandler.initManager(mNameMock, null));

        verify(mManagerMock, never()).setVariantInfo(any());
        verify(mManagerMock, never()).getTBMPresent();
        verify(mManagerMock, never()).getTBMPresentAvoidingCache();
        verify(mManagerMock, never()).setCachedTBMPresent(anyInt());
        verify(mLoaderMock, never()).launch();
        verify(mEstablisherMock, never()).start();
    }

    @Test
    public void REF_30807_UT_006_initManager_tbm_presence_is_available_nulled_component_name()
            throws Exception {
        for (int presenceVal : AVAILABLE_VALUES) {
            when(mManagerMock.getTBMPresentAvoidingCache()).thenReturn(presenceVal);

            assertTrue(mConnectionHandler.initManager(null, mIBinderMock));

            verifyInitForAvailableCase(presenceVal);

            // reset the test environment
            createInstance();
        }
    }

    @Test
    public void REF_30807_UT_007_initManager_tbm_presence_is_not_available_nulled_component_name() {
        when(mManagerMock.getTBMPresentAvoidingCache()).thenReturn(VALUE_STATE_SNA);

        assertTrue(mConnectionHandler.initManager(null, mIBinderMock));

        verifyInitForNotAvailableCase();
    }

    @Test
    public void REF_30807_UT_008_uninitManager() {
        assertTrue(mConnectionHandler.uninitManager(mNameMock));

        verifyUninitForNotRunningEstablisher();
    }

    @Test
    public void REF_30807_UT_009_uninitManager_nulled_component_name() {
        assertTrue(mConnectionHandler.uninitManager(null));

        verifyUninitForNotRunningEstablisher();
    }

    @Test
    public void REF_30807_UT_010_uninitManager_nulled_component_name_establisher_is_running() {
        when(mManagerMock.getTBMPresentAvoidingCache()).thenReturn(VALUE_STATE_SNA);
        mConnectionHandler.initManager(mNameMock, mIBinderMock);

        assertTrue(mConnectionHandler.uninitManager(null));

        verifyUninitForRunningEstablisher();
    }

    @Test
    public void REF_30807_UT_011_uninitManager_establisher_is_running() {
        when(mManagerMock.getTBMPresentAvoidingCache()).thenReturn(VALUE_STATE_SNA);
        mConnectionHandler.initManager(mNameMock, mIBinderMock);

        assertTrue(mConnectionHandler.uninitManager(mNameMock));

        verifyUninitForRunningEstablisher();
    }

    private void verifyInitForAvailableCase(int presenceVal) {
        verify(mManagerMock).setVariantInfo(mVariantInfoMock);
        verify(mLoaderMock).launch();
    }

    private void verifyInitForNotAvailableCase() {
        verify(mManagerMock).setVariantInfo(mVariantInfoMock);
        verify(mManagerMock).setCachedTBMPresent(PROPERTY_NOT_SUPPORTED_VALUE);
        verify(mLoaderMock, never()).launch();
        verify(mEstablisherMock).start();
    }

    private void verifyUninitCommon() {
        verify(mManagerMock).setVariantInfo(null);
    }

    private void verifyUninitForRunningEstablisher() {
        verifyUninitCommon();
        verify(mEstablisherMock).stop();
    }

    private void verifyUninitForNotRunningEstablisher() {
        verifyUninitCommon();
        verify(mEstablisherMock, never()).stop();
    }

}
