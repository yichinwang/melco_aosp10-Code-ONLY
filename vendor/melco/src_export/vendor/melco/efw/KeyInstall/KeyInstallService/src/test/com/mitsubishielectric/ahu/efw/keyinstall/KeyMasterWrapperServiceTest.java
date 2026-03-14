/* COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.keyinstall;

import static com.mitsubishielectric.ahu.efw.keyinstall.KeyInstallLogMsg.KEY_MASTER_WRAPPER_SERVICE_FUNCTION_ID;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.when;

import android.app.ActivityManager;
import android.app.ActivityManager.RunningAppProcessInfo;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.IKeyMasterWrapperService;
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperAlgorithm;
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperPurpose;
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperReturnCode;
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperState;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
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
    NativeMelcoKeymaster.class,
    MLog.class,
    VehiclePowerServiceManager.class,
})
@SuppressStaticInitializationFor({
    "com.mitsubishielectric.ahu.efw.keyinstall.NativeKeyInstallHelper",
    "com.mitsubishielectric.ahu.efw.keyinstall.NativeMelcoKeymaster",
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
})
public class KeyMasterWrapperServiceTest {
    @Mock private NativeMelcoKeymaster.State mNativeState;
    @Mock private VehiclePowerServiceManager mVpsManagerMock;
    @Mock private ActivityManager mActivityManagerMock;
    @Mock private Intent mIntentMock;
    @Mock private Bundle mBundleMock;
    @Mock private IBinder mBinderMock;
    @Mock private ExtSrvManager mExtSrvManagerMock;
    @Mock private ContextWrapper mContextWrapperMock;
    @Mock private VehiclePowerServiceManager mVehiclePowerServiceManager;

    private final KeyMasterWrapperService mService = spy(new KeyMasterWrapperService());
    private IVehiclePowerServiceListener mIVehiclePowerServiceListener;
    private IKeyMasterWrapperService mServiceImpl;
    private BroadcastReceiver mEsmBroadcastReceiver;

    private final String PACKAGE_NAME =
            "com.mitsubishielectric.ahu.efw.keyinstall.KeyMasterWrapperService";
    private final long HANDLE = 3;
    private final long UPDATED_HANDLE = 4;
    private final byte[] DATA = "hell".getBytes();
    private final byte[] UPDATED_DATA = "hello".getBytes();

    @Before
    public void setUp() {
        mockStatic(
                NativeKeyInstallHelper.class,
                NativeMelcoKeymaster.class,
                MLog.class,
                VehiclePowerServiceManager.class,
                ExtSrvManager.class);

        mServiceImpl = Whitebox.getInternalState(mService, "mService");
        mIVehiclePowerServiceListener =
                Whitebox.getInternalState(mService, "mVehiclePowerServiceListener");
        mEsmBroadcastReceiver = Whitebox.getInternalState(mService, "mEsmBroadcastReceiver");

        when(VehiclePowerServiceManager.getInstance()).thenReturn(mVpsManagerMock);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManagerMock);
    }

    @Test
    public void beginOk() throws Exception {
        byte[] KEY_BLOB = "blob".getBytes();

        mNativeState.result = NativeMelcoKeymaster.ReturnCode.OK;
        when(NativeMelcoKeymaster.begin(
                        any(NativeMelcoKeymaster.Algorithm.class),
                        eq(KEY_BLOB),
                        any(NativeMelcoKeymaster.Purpose.class),
                        any()))
                .thenReturn(mNativeState);
        when(NativeKeyInstallHelper.getKeyBlob(anyString())).thenReturn(KEY_BLOB);

        KeyMasterWrapperState state =
                mServiceImpl.begin(
                        KeyMasterWrapperAlgorithm.AES, KeyMasterWrapperPurpose.SIGN, null);
        assertEquals(KeyMasterWrapperReturnCode.OK, state.getReturnCode());
    }

    @Test
    public void beginKeysInstallationError() throws RemoteException {
        long ERROR_STATUS = 1;

        when(NativeKeyInstallHelper.getKeyBlob(anyString())).thenReturn(null);
        when(NativeKeyInstallHelper.getInstalledKeysStatus()).thenReturn(ERROR_STATUS);

        KeyMasterWrapperState state =
                mServiceImpl.begin(
                        KeyMasterWrapperAlgorithm.AES, KeyMasterWrapperPurpose.SIGN, null);
        assertEquals(KeyMasterWrapperReturnCode.KEYS_INSTALLATION_ERROR, state.getReturnCode());
    }

    @Test
    public void beginInternalErrorNative() throws RemoteException {
        mNativeState.result = NativeMelcoKeymaster.ReturnCode.INTERNAL_KEYMASTER_ERROR;
        when(NativeMelcoKeymaster.begin(
                        any(NativeMelcoKeymaster.Algorithm.class),
                        any(),
                        any(NativeMelcoKeymaster.Purpose.class),
                        any()))
                .thenReturn(mNativeState);

        KeyMasterWrapperState state =
                mServiceImpl.begin(
                        KeyMasterWrapperAlgorithm.AES, KeyMasterWrapperPurpose.SIGN, null);
        assertEquals(KeyMasterWrapperReturnCode.INTERNAL_ERROR, state.getReturnCode());
    }

    @Test
    public void beginInternalError() throws Exception {
        long SUCCESS_STATUS = 0;

        when(NativeKeyInstallHelper.getKeyBlob(anyString())).thenReturn(null);
        when(NativeKeyInstallHelper.getInstalledKeysStatus()).thenReturn(SUCCESS_STATUS);

        KeyMasterWrapperState state =
                mServiceImpl.begin(
                        KeyMasterWrapperAlgorithm.AES, KeyMasterWrapperPurpose.SIGN, null);
        assertEquals(KeyMasterWrapperReturnCode.INTERNAL_ERROR, state.getReturnCode());
    }

    @Test
    public void update() throws RemoteException {
        mNativeState.handle = UPDATED_HANDLE;
        mNativeState.data = UPDATED_DATA;
        mNativeState.result = NativeMelcoKeymaster.ReturnCode.OK;
        when(NativeMelcoKeymaster.update(HANDLE, DATA)).thenReturn(mNativeState);

        KeyMasterWrapperState state = mServiceImpl.update(HANDLE, DATA);
        assertEquals(UPDATED_HANDLE, state.getHandle());
        assertArrayEquals(UPDATED_DATA, state.getData());
        assertEquals(KeyMasterWrapperReturnCode.OK, state.getReturnCode());
    }

    @Test
    public void finish() throws RemoteException {
        byte[] SIGNATURE = "signature".getBytes();

        mNativeState.handle = UPDATED_HANDLE;
        mNativeState.data = UPDATED_DATA;
        mNativeState.result = NativeMelcoKeymaster.ReturnCode.OK;
        when(NativeMelcoKeymaster.finish(HANDLE, SIGNATURE)).thenReturn(mNativeState);

        KeyMasterWrapperState state = mServiceImpl.finish(HANDLE, SIGNATURE);
        assertEquals(UPDATED_HANDLE, state.getHandle());
        assertArrayEquals(UPDATED_DATA, state.getData());
        assertEquals(KeyMasterWrapperReturnCode.OK, state.getReturnCode());
    }

    @Test
    public void abort() throws RemoteException {
        mNativeState.result = NativeMelcoKeymaster.ReturnCode.OK;
        when(NativeMelcoKeymaster.abort(HANDLE)).thenReturn(mNativeState);

        KeyMasterWrapperState state = mServiceImpl.abort(HANDLE);
        assertEquals(KeyMasterWrapperReturnCode.OK, state.getReturnCode());
    }

    @Test
    public void getAppName() throws Exception {
        int PID = 321;
        String PROCESS_NAME = "process-name";
        RunningAppProcessInfo singleProcessInfo = new RunningAppProcessInfo();
        singleProcessInfo.pid = PID;
        singleProcessInfo.processName = PROCESS_NAME;
        ArrayList<RunningAppProcessInfo> runningAppProcessInfos = new ArrayList<>();
        runningAppProcessInfos.add(singleProcessInfo);

        when(mService.getApplicationContext()).thenReturn(mContextWrapperMock);
        when(mContextWrapperMock.getSystemService(anyString())).thenReturn(mActivityManagerMock);
        when(mActivityManagerMock.getRunningAppProcesses()).thenReturn(runningAppProcessInfos);

        assertEquals(PROCESS_NAME, Whitebox.invokeMethod(mService, "getAppName", PID));
    }

    @Test
    public void registerToExtendedServiceManager() {
        when(mIntentMock.getExtras()).thenReturn(mBundleMock);
        when(mBundleMock.getBinder(eq(Const.ESM_SERVICE))).thenReturn(mBinderMock);

        mEsmBroadcastReceiver.onReceive(mContextWrapperMock, mIntentMock);
        verify(mExtSrvManagerMock).addService(eq(Const.KEYMASTERWRAPPER_SERVICE), any());
        ExtSrvManager.setBinder(mBinderMock);
    }

    @Test
    public void onBind() {
        assertNull(mService.onBind(new Intent()));
    }

    @Test
    public void onCreate() {
        mService.onCreate();

        verify(mService)
                .registerReceiver(
                        any(BroadcastReceiver.class),
                        any(IntentFilter.class),
                        eq(Const.ACCESS_MELCO_SERVICES),
                        isNull());
        MLog.initialize(eq(KEY_MASTER_WRAPPER_SERVICE_FUNCTION_ID), anyMap());
    }

    @Test
    public void onStartCommand() throws RemoteException {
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
    public void onServicedDisconnected() {
        initializeExtServiceConnection();
        ServiceConnection con = Whitebox.getInternalState(mService, "mExtServiceConnection");
        con.onServiceDisconnected(null);
    }

    @Test
    public void onDestroy() {
        mService.onDestroy();

        verify(mService).unregisterReceiver(any(BroadcastReceiver.class));
        MLog.terminate(eq(KEY_MASTER_WRAPPER_SERVICE_FUNCTION_ID));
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
        MLog.terminate(eq(KEY_MASTER_WRAPPER_SERVICE_FUNCTION_ID));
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
                .startComplete(any(String.class));
        mIVehiclePowerServiceListener.onAppRestart();
    }

    @Test
    public void vpsListener_onAppStop() throws RemoteException {
        mIVehiclePowerServiceListener.onAppStop();

        verify(VehiclePowerServiceManager.getInstance()).stopCompleteEfw(eq(PACKAGE_NAME));
    }

    @Test
    public void vpsListenerOnAppStopError() throws RemoteException {
        when(VehiclePowerServiceManager.getInstance()).thenReturn(mVehiclePowerServiceManager);
        doThrow(new RemoteException())
                .when(mVehiclePowerServiceManager)
                .startComplete(any(String.class));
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
                .startComplete(any(String.class));
        mIVehiclePowerServiceListener.onAppResume();
    }

    /*
     * Method verifies that mService.registerService was called
     */
    private void verifyRegisterService() throws RemoteException {
        /* single mock for 2 purposes: esmBinder, vpsBinder */
        when(mExtSrvManagerMock.getService(eq(Const.VEHICLE_POWER_SERVICE)))
                .thenReturn(mBinderMock);

        verify(mExtSrvManagerMock).addService(eq(Const.KEYMASTERWRAPPER_SERVICE), any());
        verify(mVpsManagerMock).subscribeFWService(any(), eq(PACKAGE_NAME));
        VehiclePowerServiceManager.setBinder(mBinderMock);
    }

    /*
     * Method initializes mService.mExtServiceConnection for the further purposes
     */
    private void initializeExtServiceConnection() {
        mService.onStartCommand(null, 0, 0);
    }
}
