/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.CPU_COM_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.EXTERNAL_INPUT_KEY_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.POPUP_SERVICE;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.content.ContextWrapper;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Binder;
import android.os.Bundle;
import android.os.RemoteException;
import android.util.ArrayMap;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.CpuCommSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.esmadapter.ExtendedServiceManagerAdapter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.notifiers.AllServicesStartedNotifier;
import com.mitsubishielectric.ahu.appservice.lcdstatus.daemon.V1_0.ILcdStatusDaemon;
import com.mitsubishielectric.ahu.appservice.lcdstatus.daemon.V1_0.ILcdStatusListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.IExtSrvMngService;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogLogRequestManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
    "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InfotainmentStateService"
})
@PrepareForTest({
    IInfotainmentStateManagerService.Stub.class,
    IExtSrvMngService.Stub.class,
    MLog.class,
    ArrayMap.class,
    AllServicesStartedNotifier.class,
    Bundle.class,
    ExtSrvManager.class,
    PopupManager.class,
    ExternalInputKeyManager.class,
    AsyncTask.class,
    LogdogLogRequestManager.class,
    VehiclePowerServiceManager.class,
    ContextWrapper.class,
    ILcdStatusDaemon.class
})
public class InfotainmentStateServiceTest {
    private Builder mBuilderMock;

    private CpuCommSubscription mCpuCommSubscriptionMock;

    private InfotainmentStateServiceImpl mISMServiceImplMock;

    private ExtendedServiceManagerAdapter mExtendedServiceManagerAdapterMock;

    private VehiclePowerServiceManager mVehiclePowerServiceManagerMock;

    private ExtSrvManager mExtSrvManagerMock;

    private Intent mIntentMock;

    private Bundle mBundleMock;

    private Binder mBinderMock;

    private ILcdStatusDaemon mLcdStatusDaemonMock;

    private final InfotainmentStateService mInfotainmentStateService;

    public InfotainmentStateServiceTest() {
        mockStatic(MLog.class);

        PowerMockito.suppress(
                MemberMatcher.everythingDeclaredIn(IInfotainmentStateManagerService.Stub.class));
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(IExtSrvMngService.Stub.class));
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(MLog.class));
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(ArrayMap.class));
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(AsyncTask.class));

        PowerMockito.suppress(MemberMatcher.methods(ContextWrapper.class, "bindService"));

        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(PopupManager.class);
        PowerMockito.mockStatic(ExternalInputKeyManager.class);
        PowerMockito.mockStatic(LogdogLogRequestManager.class);
        PowerMockito.mockStatic(VehiclePowerServiceManager.class);

        mBuilderMock = mock(Builder.class);
        mCpuCommSubscriptionMock = mock(CpuCommSubscription.class);
        mISMServiceImplMock = mock(InfotainmentStateServiceImpl.class);
        mExtendedServiceManagerAdapterMock = mock(ExtendedServiceManagerAdapter.class);
        mExtSrvManagerMock = mock(ExtSrvManager.class);
        mVehiclePowerServiceManagerMock = mock(VehiclePowerServiceManager.class);
        AllServicesStartedNotifier mAllServicesStartedNotifierMock =
                mock(AllServicesStartedNotifier.class);

        mIntentMock = mock(Intent.class);
        mBundleMock = mock(Bundle.class);
        mBinderMock = mock(Binder.class);
        mLcdStatusDaemonMock = mock(ILcdStatusDaemon.class);

        mInfotainmentStateService = new InfotainmentStateService();

        Whitebox.setInternalState(mInfotainmentStateService, "mBuilder", mBuilderMock);
        Whitebox.setInternalState(
                mInfotainmentStateService, "mISMServiceImpl", mISMServiceImplMock);
        Whitebox.setInternalState(
                mInfotainmentStateService,
                "mAllServicesStartedNotifier",
                mAllServicesStartedNotifierMock);
        Whitebox.setInternalState(
                mInfotainmentStateService,
                "mExtendedServiceManagerAdapter",
                mExtendedServiceManagerAdapterMock);
    }

    @Test
    public void onStartCommand() {
        when(mIntentMock.getExtras()).thenReturn(mBundleMock);
        when(mBundleMock.getBinder(ESM_SERVICE)).thenReturn(mBinderMock);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManagerMock);
        when(mExtSrvManagerMock.getService(CPU_COM_SERVICE)).thenReturn(mBinderMock);
        when(mExtSrvManagerMock.getService(EXTERNAL_INPUT_KEY_SERVICE)).thenReturn(mBinderMock);
        when(mExtSrvManagerMock.getService(POPUP_SERVICE)).thenReturn(mBinderMock);
        when(VehiclePowerServiceManager.getInstance()).thenReturn(mVehiclePowerServiceManagerMock);
        when(mExtendedServiceManagerAdapterMock.getVehiclePowerServiceManager())
                .thenReturn(mVehiclePowerServiceManagerMock);

        mInfotainmentStateService.onStartCommand(mIntentMock, 1, 1);
        verify(mIntentMock).getExtras();
        verify(mBundleMock).getBinder(ESM_SERVICE);
        verify(mBuilderMock).setExtendedServiceManagerAdapter(any());
    }

    @Test
    public void onStartCommandEsmBinderIsNull() {
        when(mIntentMock.getExtras()).thenReturn(mBundleMock);
        when(mBundleMock.getBinder(ESM_SERVICE)).thenReturn(null);

        mInfotainmentStateService.onStartCommand(mIntentMock, 1, 1);
        verify(mIntentMock).getExtras();
        verify(mBundleMock).getBinder(ESM_SERVICE);
        verify(mBuilderMock, times(0)).setExtendedServiceManagerAdapter(any());
    }

    @Test
    public void onStartCommandStartIntentIsNull() {
        mInfotainmentStateService.onStartCommand(null, 1, 1);
        verify(mIntentMock, times(0)).getExtras();
        verify(mBundleMock, times(0)).getBinder(ESM_SERVICE);
        verify(mBuilderMock, times(0)).setExtendedServiceManagerAdapter(any());
    }

    @Test
    public void onCreate() {
        mInfotainmentStateService.onCreate();
    }

    @Test
    public void onDestroyCpuCommSubscriptionUnregistered() {
        when(mBuilderMock.getCpuCommSubscription()).thenReturn(mCpuCommSubscriptionMock);
        mInfotainmentStateService.onDestroy();
        verify(mCpuCommSubscriptionMock).unregisterCpuCommandCallbacks();
        verify(mCpuCommSubscriptionMock).unregisterErrorListener();
    }

    @Test
    public void onDestroyCpuCommSubscriptionNotUnregistered() {
        when(mBuilderMock.getCpuCommSubscription()).thenReturn(null);
        mInfotainmentStateService.onDestroy();
        verifyZeroInteractions(mCpuCommSubscriptionMock);
    }

    @Test
    public void onBind() {
        when(mISMServiceImplMock.asBinder()).thenReturn(mBinderMock);
        assertEquals(mBinderMock, mInfotainmentStateService.onBind(mIntentMock));
    }

    @Test
    public void connectLcdErrorDaemonSuccess() throws Exception {
        PowerMockito.mockStatic(ILcdStatusDaemon.class);
        when(ILcdStatusDaemon.getService()).thenReturn(mLcdStatusDaemonMock);
        Whitebox.invokeMethod(mInfotainmentStateService, "connectToLcdStatusDaemon");

        ILcdStatusDaemon daemon =
                Whitebox.getInternalState(mInfotainmentStateService, "mLcdStatusDaemon");
        assertNotNull(daemon);
    }

    @Test
    public void connectLcdErrorDaemonFail() throws Exception {
        PowerMockito.mockStatic(ILcdStatusDaemon.class);
        when(ILcdStatusDaemon.getService()).thenThrow(new RemoteException());
        Whitebox.invokeMethod(mInfotainmentStateService, "connectToLcdStatusDaemon");

        ILcdStatusDaemon daemon =
                Whitebox.getInternalState(mInfotainmentStateService, "mLcdStatusDaemon");
        assertNull(daemon);
    }

    @Test
    public void subscribeToLcdStatusUpdateDaemonIsNull() throws Exception {
        ILcdStatusListener lcdStatusListenerMock = mock(ILcdStatusListener.class);
        Whitebox.setInternalState(mInfotainmentStateService, "mLcdStatusDaemon", (Object[]) null);
        Whitebox.invokeMethod(
                mInfotainmentStateService, "subscribeToLcdStatusUpdate", lcdStatusListenerMock);
        verify(mLcdStatusDaemonMock, times(0)).subscribeLcdStatusListener(lcdStatusListenerMock);
    }

    @Test
    public void subscribeToLcdStatusUpdateSuccess() throws Exception {
        ILcdStatusListener lcdStatusListenerMock = mock(ILcdStatusListener.class);
        Whitebox.setInternalState(
                mInfotainmentStateService, "mLcdStatusDaemon", mLcdStatusDaemonMock);
        Whitebox.invokeMethod(
                mInfotainmentStateService, "subscribeToLcdStatusUpdate", lcdStatusListenerMock);
        verify(mLcdStatusDaemonMock).subscribeLcdStatusListener(lcdStatusListenerMock);
    }

    @Test
    public void subscribeToLcdStatusUpdateFail() throws Exception {
        ILcdStatusListener lcdStatusListenerMock = mock(ILcdStatusListener.class);

        doThrow(new RemoteException())
                .when(mLcdStatusDaemonMock)
                .subscribeLcdStatusListener(lcdStatusListenerMock);

        Whitebox.setInternalState(
                mInfotainmentStateService, "mLcdStatusDaemon", mLcdStatusDaemonMock);
        Whitebox.invokeMethod(
                mInfotainmentStateService, "subscribeToLcdStatusUpdate", lcdStatusListenerMock);
        verify(mLcdStatusDaemonMock).subscribeLcdStatusListener(lcdStatusListenerMock);
    }
}
