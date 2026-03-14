/* COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.sam;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.ACCESS_MELCO_SERVICES;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_REBOOT_ACTION_INTENT;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.SAM_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_POWER_SERVICE;
import static com.mitsubishielectric.ahu.efw.sam.SamLogMsg.ALREADY_CONNECTED;
import static com.mitsubishielectric.ahu.efw.sam.SamLogMsg.EXEC_REGISTER_SERVICE;
import static com.mitsubishielectric.ahu.efw.sam.SamLogMsg.MESSAGES;
import static com.mitsubishielectric.ahu.efw.sam.SamLogMsg.NOT_AVAILABLE_PACKAGE_NAME;
import static com.mitsubishielectric.ahu.efw.sam.SamLogMsg.ON_APP_RESTART;
import static com.mitsubishielectric.ahu.efw.sam.SamLogMsg.ON_APP_RESTART_ERROR;
import static com.mitsubishielectric.ahu.efw.sam.SamLogMsg.ON_APP_RESUME;
import static com.mitsubishielectric.ahu.efw.sam.SamLogMsg.ON_APP_RESUME_ERROR;
import static com.mitsubishielectric.ahu.efw.sam.SamLogMsg.ON_APP_START;
import static com.mitsubishielectric.ahu.efw.sam.SamLogMsg.ON_APP_START_ERROR;
import static com.mitsubishielectric.ahu.efw.sam.SamLogMsg.ON_APP_STOP;
import static com.mitsubishielectric.ahu.efw.sam.SamLogMsg.ON_APP_STOP_ERROR;
import static com.mitsubishielectric.ahu.efw.sam.SamLogMsg.ON_BIND;
import static com.mitsubishielectric.ahu.efw.sam.SamLogMsg.ON_CREATE;
import static com.mitsubishielectric.ahu.efw.sam.SamLogMsg.ON_DESTROY;
import static com.mitsubishielectric.ahu.efw.sam.SamLogMsg.ON_NOTIFY_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.sam.SamLogMsg.ON_START_COMMAND;
import static com.mitsubishielectric.ahu.efw.sam.SamLogMsg.PACKAGE_NAME_TO_MAP;
import static com.mitsubishielectric.ahu.efw.sam.SamLogMsg.RECEIVER_IS_NULL;
import static com.mitsubishielectric.ahu.efw.sam.SamLogMsg.SAM_SERVICE_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.sam.SamLogMsg.SEC_NOTIFICATION_RECEIVER_NULL;
import static com.mitsubishielectric.ahu.efw.sam.SamLogMsg.START;
import static com.mitsubishielectric.ahu.efw.sam.SamLogMsg.STOP;
import static com.mitsubishielectric.ahu.efw.sam.SamLogMsg.STOP_NOTIFICATION_FOR_CLIENT;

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
import com.mitsubishielectric.ahu.efw.lib.dauth.SecurityNotificationReceiver;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.sam.ISamService;
import com.mitsubishielectric.ahu.efw.lib.sam.ISecurityNotificationCallback;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * SamService
 *
 * Handles requests: start / stop
 * Clients have to ESM to get binder of this service
 */
public class SamService extends Service {

    private final SamServiceImpl mService = new SamServiceImpl();
    private ServiceConnection mExtServiceConnection;
    private final Map<String, ISecurityNotificationCallback> mReceivers = new HashMap<>();
    private boolean mSamStatus = false;
    private long mSeqId = -1;
    private SecurityNotificationReceiver mSecNotificationReceiver = null;
    private final com.mitsubishielectric.ahu.efw.lib.dauth.ISecurityNotificationCallback mNotifCb =
            new com.mitsubishielectric.ahu.efw.lib.dauth.ISecurityNotificationCallback() {
                @Override
                public void onNotify(boolean enabled, long seqId) {
                    mSamStatus = enabled;
                    mSeqId = seqId;
                    for (ISecurityNotificationCallback cb : mReceivers.values()) {
                        try {
                            cb.onNotify(mSamStatus, mSeqId);
                        } catch (RemoteException e) {
                            MLog.w(
                                    SAM_SERVICE_FUNCTION_ID,
                                    ON_NOTIFY_REMOTE_EXCEPTION,
                                    e.toString());
                        }
                    }
                }
            };
    private final List<String> availablePackages =
            Arrays.asList("com.android.car.developeroptions", "com.android.settings");

    private final BroadcastReceiver mEsmBroadcastReceiver =
            new BroadcastReceiver() {

                private void registerToExtendedServiceManager(Intent intent) {
                    IBinder esmBinder = intent.getExtras().getBinder(ESM_SERVICE);
                    ExtSrvManager.setBinder(esmBinder);
                    ExtSrvManager.getInstance().addService(SAM_SERVICE, mService);
                }

                @Override
                public void onReceive(Context context, Intent intent) {
                    registerToExtendedServiceManager(intent);
                }
            };

    private final IVehiclePowerServiceListener mVehiclePowerServiceListener =
            new IVehiclePowerServiceListener.Stub() {
                @Override
                public void onAppStart() {
                    MLog.i(SAM_SERVICE_FUNCTION_ID, ON_APP_START);
                    try {
                        VehiclePowerServiceManager.getInstance()
                                .startComplete(SamService.class.getCanonicalName());
                    } catch (RemoteException e) {
                        MLog.w(SAM_SERVICE_FUNCTION_ID, ON_APP_START_ERROR, e.toString());
                    }
                }

                @Override
                public void onAppRestart() {
                    MLog.i(SAM_SERVICE_FUNCTION_ID, ON_APP_RESTART);
                    try {
                        VehiclePowerServiceManager.getInstance()
                                .restartCompleteEfw(SamService.class.getCanonicalName());
                    } catch (RemoteException e) {
                        MLog.w(SAM_SERVICE_FUNCTION_ID, ON_APP_RESTART_ERROR, e.toString());
                    }
                }

                @Override
                public void onAppStop() {
                    MLog.i(SAM_SERVICE_FUNCTION_ID, ON_APP_STOP);
                    try {
                        VehiclePowerServiceManager.getInstance()
                                .stopCompleteEfw(SamService.class.getCanonicalName());
                    } catch (RemoteException e) {
                        MLog.w(SAM_SERVICE_FUNCTION_ID, ON_APP_STOP_ERROR, e.toString());
                    }
                }

                @Override
                public void onAppResume() {
                    MLog.i(SAM_SERVICE_FUNCTION_ID, ON_APP_RESUME);
                    try {
                        VehiclePowerServiceManager.getInstance()
                                .resumeCompleteEfw(SamService.class.getCanonicalName());
                    } catch (RemoteException e) {
                        MLog.w(SAM_SERVICE_FUNCTION_ID, ON_APP_RESUME_ERROR, e.toString());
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
        MLog.i(SAM_SERVICE_FUNCTION_ID, ON_BIND);
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        MLog.i(SAM_SERVICE_FUNCTION_ID, ON_CREATE);
        IntentFilter intentFilter = new IntentFilter(ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mEsmBroadcastReceiver, intentFilter, ACCESS_MELCO_SERVICES, null);
        mSecNotificationReceiver = new SecurityNotificationReceiver(mNotifCb);
        MLog.initialize(SAM_SERVICE_FUNCTION_ID, MESSAGES);
    }

    private void registerService(IBinder esmBinder) {
        try {
            ExtSrvManager.setBinder(esmBinder);
            ExtSrvManager.getInstance().addService(SAM_SERVICE, mService);

            IBinder vpsBinder = ExtSrvManager.getInstance().getService(VEHICLE_POWER_SERVICE);
            VehiclePowerServiceManager.setBinder(vpsBinder);
            VehiclePowerServiceManager.getInstance()
                    .subscribeFWService(
                            mVehiclePowerServiceListener, SamService.class.getCanonicalName());
        } catch (RemoteException rex) {
            MLog.w(SAM_SERVICE_FUNCTION_ID, EXEC_REGISTER_SERVICE, rex.toString());
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        MLog.i(SAM_SERVICE_FUNCTION_ID, ON_START_COMMAND);
        if (intent != null && intent.getExtras() != null) {
            IBinder esmBinder = intent.getExtras().getBinder(ESM_SERVICE);
            registerService(esmBinder);
        } else {
            mExtServiceConnection =
                    new ServiceConnection() {
                        private boolean mRegistered = false;

                        @Override
                        public void onServiceConnected(ComponentName name, IBinder esmBinder) {
                            if (mRegistered) {
                                MLog.w(SAM_SERVICE_FUNCTION_ID, ALREADY_CONNECTED);
                                return;
                            }
                            registerService(esmBinder);
                            mRegistered = true;
                        }

                        public void onServiceDisconnected(ComponentName name) {
                            // Stub only
                        }
                    };
            Intent esmIntent = new Intent();
            esmIntent.setClassName(ESM_PACKAGE, ESM_SERVICE);
            bindService(esmIntent, mExtServiceConnection, BIND_AUTO_CREATE);
        }
        if (mSecNotificationReceiver != null) {
            mSecNotificationReceiver.start();
        } else {
            MLog.w(SAM_SERVICE_FUNCTION_ID, SEC_NOTIFICATION_RECEIVER_NULL);
        }
        super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        MLog.i(SAM_SERVICE_FUNCTION_ID, ON_DESTROY);
        if (mSecNotificationReceiver != null) {
            mSecNotificationReceiver.stop();
        } else {
            MLog.w(SAM_SERVICE_FUNCTION_ID, SEC_NOTIFICATION_RECEIVER_NULL);
        }
        unregisterReceiver(mEsmBroadcastReceiver);
        if (mExtServiceConnection != null) {
            unbindService(mExtServiceConnection);
        }
        MLog.terminate(SAM_SERVICE_FUNCTION_ID);
        super.onDestroy();
    }

    public boolean startImpl(ISecurityNotificationCallback cb) {
        boolean res = false;
        String packageName = getAppName(Binder.getCallingPid());
        if (availablePackages.contains(packageName)) {
            stopImpl();
            mReceivers.put(packageName, cb);
            MLog.d(SAM_SERVICE_FUNCTION_ID, PACKAGE_NAME_TO_MAP, packageName);
            try {
                cb.onNotify(mSamStatus, mSeqId);
                res = true;
            } catch (RemoteException e) {
                MLog.w(SAM_SERVICE_FUNCTION_ID, ON_NOTIFY_REMOTE_EXCEPTION, e.toString());
            }
        } else {
            MLog.w(SAM_SERVICE_FUNCTION_ID, NOT_AVAILABLE_PACKAGE_NAME);
        }
        return res;
    }

    public boolean stopImpl() {
        boolean res = false;
        String packageName = getAppName(Binder.getCallingPid());
        if (mReceivers.remove(packageName) != null) {
            MLog.i(SAM_SERVICE_FUNCTION_ID, STOP_NOTIFICATION_FOR_CLIENT, packageName);
            res = true;
        } else {
            MLog.i(SAM_SERVICE_FUNCTION_ID, RECEIVER_IS_NULL);
        }
        return res;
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

    /*
     * ISamService implementation
     */
    private final class SamServiceImpl extends ISamService.Stub {

        @Override
        public boolean start(ISecurityNotificationCallback cb) {
            MLog.i(SAM_SERVICE_FUNCTION_ID, START);
            return startImpl(cb);
        }

        @Override
        public boolean stop() {
            MLog.i(SAM_SERVICE_FUNCTION_ID, STOP);
            return stopImpl();
        }
    }
}
