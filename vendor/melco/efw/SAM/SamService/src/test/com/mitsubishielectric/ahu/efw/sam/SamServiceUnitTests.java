/* COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.sam;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.app.ActivityManager;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.dauth.SecurityNotificationReceiver;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.sam.ISamService;
import com.mitsubishielectric.ahu.efw.lib.sam.ISecurityNotificationCallback;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.util.ArrayList;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    ExtSrvManager.class,
    MLog.class,
    VehiclePowerServiceManager.class,
    Binder.class,
})
@SuppressStaticInitializationFor({
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
    "com.mitsubishielectric.ahu.efw.sam.SamService",
    "com.mitsubishielectric.ahu.efw.lib.dauth.SecurityNotificationReceiver"
})
public class SamServiceUnitTests {
    @Mock private VehiclePowerServiceManager mVpsManagerMock;
    @Mock private ActivityManager mActivityManagerMock;
    @Mock private Intent mIntentMock;
    @Mock private Bundle mBundleMock;
    @Mock private IBinder mBinderMock;
    @Mock private ExtSrvManager mExtSrvManagerMock;
    @Mock private ContextWrapper mContextWrapperMock;
    @Mock private VehiclePowerServiceManager mVehiclePowerServiceManager;
    @Mock private ISecurityNotificationCallback mISecurityNotificationCallback;
    @Mock private SecurityNotificationReceiver mSecurityNotificationReceiver;

    private final SamService mService = spy(new SamService());
    private IVehiclePowerServiceListener mIVehiclePowerServiceListener;
    private ISamService mServiceImpl;
    private BroadcastReceiver mEsmBroadcastReceiver;

    private final String PACKAGE_NAME = "com.mitsubishielectric.ahu.efw.sam.SamService";
    public static final int SAM_SERVICE_FUNCTION_ID = 10100;

    @Before
    public void setUp() {
        mockStatic(MLog.class, VehiclePowerServiceManager.class, ExtSrvManager.class, Binder.class);

        mServiceImpl = Whitebox.getInternalState(mService, "mService");
        mIVehiclePowerServiceListener =
                Whitebox.getInternalState(mService, "mVehiclePowerServiceListener");
        mEsmBroadcastReceiver = Whitebox.getInternalState(mService, "mEsmBroadcastReceiver");

        when(VehiclePowerServiceManager.getInstance()).thenReturn(mVpsManagerMock);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManagerMock);
    }

    @Test
    public void registerToExtendedServiceManager() {
        when(mIntentMock.getExtras()).thenReturn(mBundleMock);
        when(mBundleMock.getBinder(eq(Const.ESM_SERVICE))).thenReturn(mBinderMock);

        mEsmBroadcastReceiver.onReceive(mContextWrapperMock, mIntentMock);
        verify(mExtSrvManagerMock).addService(eq(Const.SAM_SERVICE), any());
        ExtSrvManager.setBinder(mBinderMock);
    }

    @Test
    public void onBind() {
        assertNull(mService.onBind(new Intent()));
    }

    @Test
    public void onCreate() throws Exception {
        whenNew(SecurityNotificationReceiver.class)
                .withAnyArguments()
                .thenReturn(mSecurityNotificationReceiver);
        mService.onCreate();

        verify(mService)
                .registerReceiver(
                        any(BroadcastReceiver.class),
                        any(IntentFilter.class),
                        eq(Const.ACCESS_MELCO_SERVICES),
                        isNull());
        MLog.initialize(eq(SAM_SERVICE_FUNCTION_ID), anyMap());
    }

    @Test
    public void onStartCommandNF() throws RemoteException {
        when(mIntentMock.getExtras()).thenReturn(mBundleMock);
        when(mBundleMock.getBinder(eq(Const.ESM_SERVICE))).thenReturn(mBinderMock);

        Whitebox.setInternalState(
                mService, "mSecNotificationReceiver", mSecurityNotificationReceiver);
        assertEquals(Service.START_STICKY, mService.onStartCommand(mIntentMock, 0, 0));
        verifyRegisterService();
        verify(mSecurityNotificationReceiver).start();
    }

    @Test
    public void onStartCommandSecNotificationReceiverNull() throws RemoteException {
        when(mIntentMock.getExtras()).thenReturn(mBundleMock);
        when(mBundleMock.getBinder(eq(Const.ESM_SERVICE))).thenReturn(mBinderMock);

        assertEquals(Service.START_STICKY, mService.onStartCommand(mIntentMock, 0, 0));
        verifyRegisterService();
    }

    @Test
    public void onStartCommandReregister() throws RemoteException {
        when(mIntentMock.getExtras()).thenReturn(mBundleMock);
        when(mBundleMock.getBinder(eq(Const.ESM_SERVICE))).thenReturn(mBinderMock);

        assertEquals(Service.START_STICKY, mService.onStartCommand(mIntentMock, 0, 0));
        verifyRegisterService();
    }

    @Test
    public void onStartCommandIntentNull() {
        assertEquals(Service.START_STICKY, mService.onStartCommand(null, 0, 0));
    }

    @Test
    public void onStartCommandIntentExtrasNull() {
        when(mIntentMock.getExtras()).thenReturn(null);

        assertEquals(Service.START_STICKY, mService.onStartCommand(mIntentMock, 0, 0));
    }

    @Test
    public void onStartCommandError() throws RemoteException {
        when(mIntentMock.getExtras()).thenReturn(mBundleMock);
        doThrow(new RemoteException()).when(mVpsManagerMock).subscribeFWService(any(), anyString());

        assertEquals(Service.START_STICKY, mService.onStartCommand(mIntentMock, 0, 0));
    }

    @Test
    public void onServiceConnected() throws RemoteException {
        initializeExtServiceConnection();
        ServiceConnection con = Whitebox.getInternalState(mService, "mExtServiceConnection");
        con.onServiceConnected(null, mBinderMock);

        verifyRegisterService();
    }

    @Test
    public void onServiceConnectedReregister() throws RemoteException {
        initializeExtServiceConnection();
        ServiceConnection con = Whitebox.getInternalState(mService, "mExtServiceConnection");
        con.onServiceConnected(null, mBinderMock);
        con.onServiceConnected(null, mBinderMock);
        verifyRegisterService();
    }

    @Test
    public void onServicedDisconnected() {
        initializeExtServiceConnection();
        ServiceConnection con = Whitebox.getInternalState(mService, "mExtServiceConnection");
        con.onServiceDisconnected(null);
    }

    @Test
    public void onDestroyNF() {
        Whitebox.setInternalState(
                mService, "mSecNotificationReceiver", mSecurityNotificationReceiver);
        mService.onDestroy();

        verify(mSecurityNotificationReceiver).stop();
        verify(mService).unregisterReceiver(any(BroadcastReceiver.class));
        MLog.terminate(eq(SAM_SERVICE_FUNCTION_ID));
    }

    @Test
    public void onDestroySecNotificationReceiverNull() {
        mService.onDestroy();

        verify(mService).unregisterReceiver(any(BroadcastReceiver.class));
        MLog.terminate(eq(SAM_SERVICE_FUNCTION_ID));
    }

    @Test
    public void onDestroyUnbind() {
        ServiceConnection con =
                new ServiceConnection() {
                    @Override
                    public void onServiceConnected(ComponentName name, IBinder service) {}

                    @Override
                    public void onServiceDisconnected(ComponentName name) {}
                };
        Whitebox.setInternalState(mService, "mExtServiceConnection", con);
        mService.onDestroy();

        verify(mService).unregisterReceiver(any(BroadcastReceiver.class));
        verify(mService).unbindService(con);
        MLog.terminate(eq(SAM_SERVICE_FUNCTION_ID));
    }

    @Test
    public void vpsListenerOnAppStart() throws RemoteException {
        mIVehiclePowerServiceListener.onAppStart();

        verify(VehiclePowerServiceManager.getInstance()).startComplete(eq(PACKAGE_NAME));
    }

    @Test
    public void vpsListenerOnAppStartError() throws RemoteException {
        when(VehiclePowerServiceManager.getInstance()).thenReturn(mVehiclePowerServiceManager);
        doThrow(new RemoteException())
                .when(mVehiclePowerServiceManager)
                .startComplete(any(String.class));
        mIVehiclePowerServiceListener.onAppStart();
    }

    @Test
    public void vpsListenerOnAppRestart() throws RemoteException {
        mIVehiclePowerServiceListener.onAppRestart();

        verify(VehiclePowerServiceManager.getInstance()).restartCompleteEfw(eq(PACKAGE_NAME));
    }

    @Test
    public void vpsListenerOnAppRestartError() throws RemoteException {
        when(VehiclePowerServiceManager.getInstance()).thenReturn(mVehiclePowerServiceManager);
        doThrow(new RemoteException())
                .when(mVehiclePowerServiceManager)
                .restartCompleteEfw(any(String.class));
        mIVehiclePowerServiceListener.onAppRestart();
    }

    @Test
    public void vpsListenerOnAppStop() throws RemoteException {
        mIVehiclePowerServiceListener.onAppStop();

        verify(VehiclePowerServiceManager.getInstance()).stopCompleteEfw(eq(PACKAGE_NAME));
    }

    @Test
    public void vpsListenerOnAppStopError() throws RemoteException {
        when(VehiclePowerServiceManager.getInstance()).thenReturn(mVehiclePowerServiceManager);
        doThrow(new RemoteException())
                .when(mVehiclePowerServiceManager)
                .stopCompleteEfw(any(String.class));
        mIVehiclePowerServiceListener.onAppStop();
    }

    @Test
    public void vpsListenerOnAppResume() throws RemoteException {
        mIVehiclePowerServiceListener.onAppResume();

        verify(VehiclePowerServiceManager.getInstance()).resumeCompleteEfw(eq(PACKAGE_NAME));
    }

    @Test
    public void vpsListenerOnAppResumeError() throws RemoteException {
        when(VehiclePowerServiceManager.getInstance()).thenReturn(mVehiclePowerServiceManager);
        doThrow(new RemoteException())
                .when(mVehiclePowerServiceManager)
                .resumeCompleteEfw(any(String.class));
        mIVehiclePowerServiceListener.onAppResume();
    }

    @Test
    public void startImplNF() throws Exception {
        boolean STATUS = true;
        long SEQ_ID = 1;

        handleGetAppName();
        assertTrue(Whitebox.invokeMethod(mService, "startImpl", mISecurityNotificationCallback));
        verify(mISecurityNotificationCallback).onNotify(anyBoolean(), anyLong());

        com.mitsubishielectric.ahu.efw.lib.dauth.ISecurityNotificationCallback cb =
                Whitebox.getInternalState(mService, "mNotifCb");
        cb.onNotify(STATUS, SEQ_ID);
        verify(mISecurityNotificationCallback).onNotify(STATUS, SEQ_ID);
    }

    @Test
    public void startImplNotSupportedPackageNameEF() throws Exception {
        int PID = 321;
        String PROCESS_NAME = "some.process.name";
        ActivityManager.RunningAppProcessInfo singleProcessInfo =
                new ActivityManager.RunningAppProcessInfo();
        singleProcessInfo.pid = PID;
        singleProcessInfo.processName = PROCESS_NAME;
        ArrayList<ActivityManager.RunningAppProcessInfo> runningAppProcessInfos = new ArrayList<>();
        runningAppProcessInfos.add(singleProcessInfo);

        when(mService.getApplicationContext()).thenReturn(mContextWrapperMock);
        when(mContextWrapperMock.getSystemService(anyString())).thenReturn(mActivityManagerMock);
        when(mActivityManagerMock.getRunningAppProcesses()).thenReturn(runningAppProcessInfos);
        when(Binder.getCallingPid()).thenReturn(PID + 1);
        assertFalse(Whitebox.invokeMethod(mService, "startImpl", mISecurityNotificationCallback));
        verify(mISecurityNotificationCallback, never()).onNotify(anyBoolean(), anyLong());
    }

    @Test
    public void startImplOnNotifyRemoteExceptionEF() throws Exception {
        handleGetAppName();
        doThrow(RemoteException.class)
                .when(mISecurityNotificationCallback)
                .onNotify(anyBoolean(), anyLong());
        assertFalse(Whitebox.invokeMethod(mService, "startImpl", mISecurityNotificationCallback));
    }

    @Test
    public void onNotifyRemoteExceptionEF() throws Exception {
        boolean STATUS = true;
        long SEQ_ID = 1;

        handleGetAppName();
        assertTrue(Whitebox.invokeMethod(mService, "startImpl", mISecurityNotificationCallback));
        verify(mISecurityNotificationCallback).onNotify(anyBoolean(), anyLong());

        doThrow(RemoteException.class)
                .when(mISecurityNotificationCallback)
                .onNotify(STATUS, SEQ_ID);
        com.mitsubishielectric.ahu.efw.lib.dauth.ISecurityNotificationCallback cb =
                Whitebox.getInternalState(mService, "mNotifCb");
        cb.onNotify(STATUS, SEQ_ID);
    }

    @Test
    public void startImplActivityManagerNull() throws Exception {
        int PID = 321;
        when(Binder.getCallingPid()).thenReturn(PID);
        when(mService.getApplicationContext()).thenReturn(mContextWrapperMock);
        when(mContextWrapperMock.getSystemService(anyString())).thenReturn(null);

        assertFalse(Whitebox.invokeMethod(mService, "startImpl", mISecurityNotificationCallback));
    }

    @Test
    public void stopImplNF() throws Exception {
        handleGetAppName();
        assertTrue(Whitebox.invokeMethod(mService, "startImpl", mISecurityNotificationCallback));
        assertTrue(Whitebox.invokeMethod(mService, "stopImpl"));
    }

    @Test
    public void stopImplNoStartEF() throws Exception {
        handleGetAppName();
        assertFalse(Whitebox.invokeMethod(mService, "stopImpl"));
    }

    @Test
    public void startSamServiceImpl() throws Exception {
        mServiceImpl.start(mISecurityNotificationCallback);
    }

    @Test
    public void stopSamServiceImpl() throws Exception {
        mServiceImpl.stop();
    }

    /*
     * Method verifies that mService.registerService was called
     */
    private void verifyRegisterService() throws RemoteException {
        /* single mock for 2 purposes: esmBinder, vpsBinder */
        when(mExtSrvManagerMock.getService(eq(Const.VEHICLE_POWER_SERVICE)))
                .thenReturn(mBinderMock);

        verify(mExtSrvManagerMock).addService(eq(Const.SAM_SERVICE), any());
        verify(mVpsManagerMock).subscribeFWService(any(), eq(PACKAGE_NAME));
        VehiclePowerServiceManager.setBinder(mBinderMock);
    }

    /*
     * Method handles getAppName() call
     */
    private void handleGetAppName() {
        int PID = 321;
        String PROCESS_NAME = "com.android.car.developeroptions";
        ActivityManager.RunningAppProcessInfo singleProcessInfo =
                new ActivityManager.RunningAppProcessInfo();
        singleProcessInfo.pid = PID;
        singleProcessInfo.processName = PROCESS_NAME;
        ArrayList<ActivityManager.RunningAppProcessInfo> runningAppProcessInfos = new ArrayList<>();
        runningAppProcessInfos.add(singleProcessInfo);

        when(mService.getApplicationContext()).thenReturn(mContextWrapperMock);
        when(mContextWrapperMock.getSystemService(anyString())).thenReturn(mActivityManagerMock);
        when(mActivityManagerMock.getRunningAppProcesses()).thenReturn(runningAppProcessInfos);
        when(Binder.getCallingPid()).thenReturn(PID);
    }

    /*
     * Method initializes mService.mExtServiceConnection for the further purposes
     */
    private void initializeExtServiceConnection() {
        mService.onStartCommand(null, 0, 0);
    }
}
