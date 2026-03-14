/* COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.keyinstall;

import static com.mitsubishielectric.ahu.efw.keyinstall.KeyInstallLogMsg.ALREADY_CONNECTED;
import static com.mitsubishielectric.ahu.efw.keyinstall.KeyInstallLogMsg.EXEC_REGISTER_SERVICE;
import static com.mitsubishielectric.ahu.efw.keyinstall.KeyInstallLogMsg.GET_KEY_BLOB_ERROR;
import static com.mitsubishielectric.ahu.efw.keyinstall.KeyInstallLogMsg.KEY_MASTER_WRAPPER_SERVICE_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.keyinstall.KeyInstallLogMsg.MESSAGES;
import static com.mitsubishielectric.ahu.efw.keyinstall.KeyInstallLogMsg.ON_APP_RESTART;
import static com.mitsubishielectric.ahu.efw.keyinstall.KeyInstallLogMsg.ON_APP_RESTART_ERROR;
import static com.mitsubishielectric.ahu.efw.keyinstall.KeyInstallLogMsg.ON_APP_RESUME;
import static com.mitsubishielectric.ahu.efw.keyinstall.KeyInstallLogMsg.ON_APP_RESUME_ERROR;
import static com.mitsubishielectric.ahu.efw.keyinstall.KeyInstallLogMsg.ON_APP_START;
import static com.mitsubishielectric.ahu.efw.keyinstall.KeyInstallLogMsg.ON_APP_START_ERROR;
import static com.mitsubishielectric.ahu.efw.keyinstall.KeyInstallLogMsg.ON_APP_STOP;
import static com.mitsubishielectric.ahu.efw.keyinstall.KeyInstallLogMsg.ON_APP_STOP_ERROR;
import static com.mitsubishielectric.ahu.efw.keyinstall.KeyInstallLogMsg.ON_BIND;
import static com.mitsubishielectric.ahu.efw.keyinstall.KeyInstallLogMsg.ON_CREATE;
import static com.mitsubishielectric.ahu.efw.keyinstall.KeyInstallLogMsg.ON_DESTROY;
import static com.mitsubishielectric.ahu.efw.keyinstall.KeyInstallLogMsg.ON_START_COMMAND;
import static com.mitsubishielectric.ahu.efw.keyinstall.KeyInstallLogMsg.PACKAGE_NAME;

import android.app.ActivityManager;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Binder;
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
import java.util.List;

/*
 * KeyMasterWrapperService
 *
 * Handles requests: begin / update / finish / abort
 * Clients have to ESM to get binder of this service
 */
public class KeyMasterWrapperService extends Service {

    private final KeyMasterWrapperServiceImpl mService = new KeyMasterWrapperServiceImpl();
    private ServiceConnection mExtServiceConnection;

    private final BroadcastReceiver mEsmBroadcastReceiver =
            new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    registerToExtendedServiceManager(intent);
                }
            };

    private final IVehiclePowerServiceListener mVehiclePowerServiceListener =
            new IVehiclePowerServiceListener.Stub() {
                @Override
                public void onAppStart() {
                    MLog.i(KEY_MASTER_WRAPPER_SERVICE_FUNCTION_ID, ON_APP_START);
                    try {
                        VehiclePowerServiceManager.getInstance()
                                .startComplete(KeyMasterWrapperService.class.getCanonicalName());
                    } catch (RemoteException e) {
                        MLog.w(
                                KEY_MASTER_WRAPPER_SERVICE_FUNCTION_ID,
                                ON_APP_START_ERROR,
                                e.toString());
                    }
                }

                @Override
                public void onAppRestart() {
                    MLog.i(KEY_MASTER_WRAPPER_SERVICE_FUNCTION_ID, ON_APP_RESTART);
                    try {
                        VehiclePowerServiceManager.getInstance()
                                .restartCompleteEfw(
                                        KeyMasterWrapperService.class.getCanonicalName());
                    } catch (RemoteException e) {
                        MLog.w(
                                KEY_MASTER_WRAPPER_SERVICE_FUNCTION_ID,
                                ON_APP_RESTART_ERROR,
                                e.toString());
                    }
                }

                @Override
                public void onAppStop() {
                    MLog.i(KEY_MASTER_WRAPPER_SERVICE_FUNCTION_ID, ON_APP_STOP);
                    try {
                        VehiclePowerServiceManager.getInstance()
                                .stopCompleteEfw(KeyMasterWrapperService.class.getCanonicalName());
                    } catch (RemoteException e) {
                        MLog.w(
                                KEY_MASTER_WRAPPER_SERVICE_FUNCTION_ID,
                                ON_APP_STOP_ERROR,
                                e.toString());
                    }
                }

                @Override
                public void onAppResume() {
                    MLog.i(KEY_MASTER_WRAPPER_SERVICE_FUNCTION_ID, ON_APP_RESUME);
                    try {
                        VehiclePowerServiceManager.getInstance()
                                .resumeCompleteEfw(
                                        KeyMasterWrapperService.class.getCanonicalName());
                    } catch (RemoteException e) {
                        MLog.w(
                                KEY_MASTER_WRAPPER_SERVICE_FUNCTION_ID,
                                ON_APP_RESUME_ERROR,
                                e.toString());
                    }
                }
            };

    /*
     * Always returns <code>null</code> to be sure no one can connect to this service.
     *
     * @see {@link Service#onBind(Intent)}
     */
    @Override
    public IBinder onBind(Intent intent) {
        MLog.i(KEY_MASTER_WRAPPER_SERVICE_FUNCTION_ID, ON_BIND);
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        IntentFilter intentFilter = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mEsmBroadcastReceiver, intentFilter, Const.ACCESS_MELCO_SERVICES, null);
        MLog.initialize(KEY_MASTER_WRAPPER_SERVICE_FUNCTION_ID, MESSAGES);
        MLog.i(KEY_MASTER_WRAPPER_SERVICE_FUNCTION_ID, ON_CREATE);
    }

    private void registerService(IBinder esmBinder) {
        try {
            ExtSrvManager.setBinder(esmBinder);
            ExtSrvManager.getInstance().addService(Const.KEYMASTERWRAPPER_SERVICE, mService);

            IBinder vpsBinder = ExtSrvManager.getInstance().getService(Const.VEHICLE_POWER_SERVICE);
            VehiclePowerServiceManager.setBinder(vpsBinder);
            VehiclePowerServiceManager.getInstance()
                    .subscribeFWService(
                            mVehiclePowerServiceListener,
                            KeyMasterWrapperService.class.getCanonicalName());
        } catch (RemoteException rex) {
            MLog.w(KEY_MASTER_WRAPPER_SERVICE_FUNCTION_ID, EXEC_REGISTER_SERVICE);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        MLog.i(KEY_MASTER_WRAPPER_SERVICE_FUNCTION_ID, ON_START_COMMAND);
        if (intent != null && intent.getExtras() != null) {
            IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
            registerService(esmBinder);
        } else {
            mExtServiceConnection =
                    new ServiceConnection() {
                        private boolean mRegistered = false;

                        @Override
                        public void onServiceConnected(ComponentName name, IBinder esmBinder) {
                            if (mRegistered) {
                                MLog.w(KEY_MASTER_WRAPPER_SERVICE_FUNCTION_ID, ALREADY_CONNECTED);
                                return;
                            }
                            registerService(esmBinder);
                            mRegistered = true;
                        }

                        @Override
                        public void onServiceDisconnected(ComponentName name) {}
                    };
            Intent esmIntent = new Intent();
            esmIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
            bindService(esmIntent, mExtServiceConnection, BIND_AUTO_CREATE);
        }
        super.onStartCommand(intent, flags, startId);
        MLog.i(KEY_MASTER_WRAPPER_SERVICE_FUNCTION_ID, ON_START_COMMAND);
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        unregisterReceiver(mEsmBroadcastReceiver);
        if (mExtServiceConnection != null) {
            unbindService(mExtServiceConnection);
        }
        MLog.i(KEY_MASTER_WRAPPER_SERVICE_FUNCTION_ID, ON_DESTROY);
        MLog.terminate(KEY_MASTER_WRAPPER_SERVICE_FUNCTION_ID);
        super.onDestroy();
    }

    private void registerToExtendedServiceManager(Intent intent) {
        IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
        ExtSrvManager.setBinder(esmBinder);
        ExtSrvManager.getInstance().addService(Const.KEYMASTERWRAPPER_SERVICE, mService);
    }

    private KeyMasterWrapperReturnCode processNativeCode(NativeMelcoKeymaster.ReturnCode code) {
        KeyMasterWrapperReturnCode retCode = KeyMasterWrapperReturnCode.INTERNAL_ERROR;
        if (code == NativeMelcoKeymaster.ReturnCode.OK) {
            retCode = KeyMasterWrapperReturnCode.OK;
        }
        return retCode;
    }

    private KeyMasterWrapperState beginImpl(
            KeyMasterWrapperAlgorithm algorithm, KeyMasterWrapperPurpose purpose, byte[] nonce) {
        KeyMasterWrapperReturnCode returnCode = KeyMasterWrapperReturnCode.OK;
        NativeMelcoKeymaster.State state;
        byte[] data = new byte[0];
        byte[] keyBlob;
        boolean result = true;
        long handle = 0;

        String packageName = getAppName(Binder.getCallingPid());
        MLog.i(KEY_MASTER_WRAPPER_SERVICE_FUNCTION_ID, PACKAGE_NAME, packageName);

        keyBlob = NativeKeyInstallHelper.getKeyBlob(packageName);
        if (keyBlob == null) {
            MLog.w(KEY_MASTER_WRAPPER_SERVICE_FUNCTION_ID, GET_KEY_BLOB_ERROR);
            returnCode = KeyMasterWrapperReturnCode.INTERNAL_ERROR;
            result = false;

            long installStatus = NativeKeyInstallHelper.getInstalledKeysStatus();
            if (installStatus != 0) {
                returnCode = KeyMasterWrapperReturnCode.KEYS_INSTALLATION_ERROR;
            }
        }

        if (result) {
            state =
                    NativeMelcoKeymaster.begin(
                            NativeMelcoKeymaster.Algorithm.valueOf(algorithm.name()),
                            keyBlob,
                            NativeMelcoKeymaster.Purpose.valueOf(purpose.name()),
                            nonce);

            handle = state.handle;
            returnCode = processNativeCode(state.result);
            data = state.data;
        }

        return new KeyMasterWrapperState(handle, returnCode, data);
    }

    private KeyMasterWrapperState updateImpl(long handle, byte[] data) {
        NativeMelcoKeymaster.State state = NativeMelcoKeymaster.update(handle, data);
        return new KeyMasterWrapperState(state.handle, processNativeCode(state.result), state.data);
    }

    private KeyMasterWrapperState finishImpl(long handle, byte[] signature) {
        NativeMelcoKeymaster.State state;
        state = NativeMelcoKeymaster.finish(handle, signature);
        return new KeyMasterWrapperState(state.handle, processNativeCode(state.result), state.data);
    }

    private KeyMasterWrapperState abortImpl(long handle) {
        NativeMelcoKeymaster.State state = NativeMelcoKeymaster.abort(handle);
        return new KeyMasterWrapperState(state.handle, processNativeCode(state.result), state.data);
    }

    private long getInstalledKeysStatusImpl() {
        return NativeKeyInstallHelper.getInstalledKeysStatus();
    }

    private final class KeyMasterWrapperServiceImpl extends IKeyMasterWrapperService.Stub {

        @Override
        public KeyMasterWrapperState begin(
                KeyMasterWrapperAlgorithm algorithm,
                KeyMasterWrapperPurpose purpose,
                byte[] nonce) {
            return beginImpl(algorithm, purpose, nonce);
        }

        @Override
        public KeyMasterWrapperState update(long handle, byte[] data) {
            return updateImpl(handle, data);
        }

        @Override
        public KeyMasterWrapperState finish(long handle, byte[] signature) {
            return finishImpl(handle, signature);
        }

        @Override
        public KeyMasterWrapperState abort(long handle) {
            return abortImpl(handle);
        }

        @Override
        public long getInstalledKeysStatus() {
            return getInstalledKeysStatusImpl();
        }
    }

    private String getAppName(int pID) {

        String processName = "";
        Context context = getApplicationContext();
        if (context != null) {
            ActivityManager am = (ActivityManager) context.getSystemService(ACTIVITY_SERVICE);
            if (am != null) {
                List<ActivityManager.RunningAppProcessInfo> appProcessesList =
                        am.getRunningAppProcesses();
                for (ActivityManager.RunningAppProcessInfo info : appProcessesList) {
                    if (info.pid == pID) {
                        processName = info.processName;
                    }
                }
            }
        }
        return processName;
    }
}
