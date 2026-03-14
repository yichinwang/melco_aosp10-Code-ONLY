/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaappeventservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Service;
import android.content.Intent;
import android.content.ComponentName;
import android.os.Binder;

import com.mitsubishielectric.ahu.appservice.fcaappeventservice.EventsActivationBroadcastReceiver;
import com.mitsubishielectric.ahu.appservice.fcaappeventservice.FcaAppEventService;
import com.mitsubishielectric.ahu.appservice.fcaappeventservice.FcaAppEventServiceLog;
import com.mitsubishielectric.ahu.appservice.fcaappeventservice.adapters.InfotainmentStateServiceAdapter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.utillib.connections.ServiceConnector;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.junit.Before;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.reflect.Whitebox;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class, ServiceConnector.class, ISystemSettingServiceInterface.class,
        ComponentName.class, InfotainmentStateServiceAdapter.class,
        IInfotainmentStateManagerService.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.appservice.fcaappeventservice.adapters.InfotainmentStateServiceAdapter"})
public class FcaAppEventServiceTest {

    private FcaAppEventService mFcaAppEventService;

    @Mock private ServiceConnector mServiceConnectorMock;
    @Mock private ComponentName mComponentNameMock;
    @Mock private ISystemSettingServiceInterface mISystemSettingServiceInterfaceMock;
    @Mock private IInfotainmentStateManagerService mIInfotainmentStateManagerServiceMock;
    @Mock private InfotainmentStateServiceAdapter mInfotainmentStateServiceAdapterMock;
    @Mock private EventsActivationBroadcastReceiver mEventsActivationBroadcastReceiverMock;

    @Mock private Binder mBinderMock;

    @Before
    public void setup() throws Exception {
        mockStatic(MLog.class);
        mockStatic(ISystemSettingServiceInterface.class);
        mockStatic(InfotainmentStateServiceAdapter.class);
        mockStatic(IInfotainmentStateManagerService.class);

        when(InfotainmentStateServiceAdapter.getInstance()).thenReturn(
                mInfotainmentStateServiceAdapterMock);
        when(ISystemSettingServiceInterface.Stub.asInterface(mBinderMock)).thenReturn(
                mISystemSettingServiceInterfaceMock);
        when(IInfotainmentStateManagerService.Stub.asInterface(mBinderMock)).thenReturn(
                mIInfotainmentStateManagerServiceMock);

        mFcaAppEventService = new FcaAppEventService();

        Whitebox.setInternalState(mFcaAppEventService, "mEventsActivationReceiver",
                mEventsActivationBroadcastReceiverMock);
        Whitebox.setInternalState(mFcaAppEventService, "mIsmSrvConnector", mServiceConnectorMock);
    }

    @Test
    public void REF_13958_UT_001_onBindTest() {
        assertEquals(mFcaAppEventService.onBind(new Intent()), null);
        verifyStatic(MLog.class);
        MLog.i(FcaAppEventServiceLog.FUNC_ID, FcaAppEventServiceLog.LOG_ID_ON_BIND);
    }

    @Test
    public void REF_13958_UT_002_onStartCommandTest() {
        assertEquals(mFcaAppEventService.onStartCommand(new Intent(), 1, 1), Service.START_STICKY);
        verifyStatic(MLog.class);
        MLog.i(FcaAppEventServiceLog.FUNC_ID, FcaAppEventServiceLog.LOG_ID_ON_START_COMMAND, 1);
    }

    @Test
    public void REF_13958_UT_003_onCreateTest() {
        mFcaAppEventService.onCreate();
        verifyStatic(MLog.class);
        MLog.i(FcaAppEventServiceLog.FUNC_ID, FcaAppEventServiceLog.LOG_ID_ON_CREATE);
    }

    @Test
    public void REF_13958_UT_004_onDestroyTest() {
        mFcaAppEventService.onDestroy();
        verifyStatic(MLog.class);
        MLog.i(FcaAppEventServiceLog.FUNC_ID, FcaAppEventServiceLog.LOG_ID_ON_DESTROY);
    }

    @Test
    public void REF_13958_UT_005_initManagerISMServiceTest() {
        when(mComponentNameMock.getClassName()).thenReturn(Const.ISM_SERVICE);
        when(mInfotainmentStateServiceAdapterMock.initializeConnection(any())).thenReturn(true);

        assertTrue(mFcaAppEventService.initManager(mComponentNameMock, mBinderMock));

        verifyStatic(MLog.class);
        MLog.i(FcaAppEventServiceLog.FUNC_ID, FcaAppEventServiceLog.LOG_ID_INIT_MANAGER,
                Const.ISM_SERVICE);

        verify(mInfotainmentStateServiceAdapterMock, times(1)).initializeConnection(any());
    }

    @Test
    public void REF_13958_UT_006_uninitManagerISMServiceTest() {
        when(mComponentNameMock.getClassName()).thenReturn(Const.ISM_SERVICE);
        when(mInfotainmentStateServiceAdapterMock.terminateConnection()).thenReturn(true);

        assertTrue(mFcaAppEventService.uninitManager(mComponentNameMock));

        verifyStatic(MLog.class);
        MLog.i(FcaAppEventServiceLog.FUNC_ID, FcaAppEventServiceLog.LOG_ID_UNINIT_MANAGER,
                Const.ISM_SERVICE);

        verify(mInfotainmentStateServiceAdapterMock, times(1)).terminateConnection();
    }

    @Test
    public void REF_13958_UT_007_initManagerNotValidServiceTest() {
        when(mComponentNameMock.getClassName()).thenReturn("anything");
        when(mInfotainmentStateServiceAdapterMock.initializeConnection(any())).thenReturn(true);

        assertFalse(mFcaAppEventService.initManager(mComponentNameMock, mBinderMock));

        verifyStatic(MLog.class);
        MLog.i(FcaAppEventServiceLog.FUNC_ID, FcaAppEventServiceLog.LOG_ID_INIT_MANAGER,
                "anything");

        verify(mInfotainmentStateServiceAdapterMock, never()).initializeConnection(any());
        verify(mInfotainmentStateServiceAdapterMock, never()).terminateConnection();
    }
}
