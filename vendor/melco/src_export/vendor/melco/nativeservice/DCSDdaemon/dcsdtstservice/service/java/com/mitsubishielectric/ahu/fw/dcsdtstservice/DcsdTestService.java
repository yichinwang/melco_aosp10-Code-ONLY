package com.mitsubishielectric.ahu.fw.dcsdtstservice;

import android.annotation.NonNull;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.fw.common.Const;
import com.mitsubishielectric.ahu.fw.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.fw.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.fw.vehiclepwrmgr.VehiclePowerServiceManager;

public class DcsdTestService extends Service {
    private static final String RECEIVER_PERMISSION = Const.ACCESS_MELCO_SERVICES;
    private static final String LOG_TAG = DcsdTestService.class.getSimpleName();
    private static final HalCaller mHalCaller = new HalCaller();
    private static final int READ_DATA_DELAY_MS = 2000;

    private final BroadcastReceiver mEsmBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            Log.i(LOG_TAG, "onReceive()");
            registerToEsm(intent);
        }
    };

    public DcsdTestService(){}

    @Override
    public void onCreate() {
        super.onCreate();
        Log.i(LOG_TAG, "onCreate()");
        Log.i(LOG_TAG, "DcsdHalAdapter created..");
        mHalCaller.registerCallback();
        Log.i(LOG_TAG, "DcsdCallback registered..");
        IntentFilter intentFilter = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mEsmBroadcastReceiver, intentFilter,
                RECEIVER_PERMISSION, null);
        Log.i(LOG_TAG, "Launching thread for DcsdHal API check..");
        new Thread(() -> {
            while (true) {
                Log.i(LOG_TAG, "type=" + mHalCaller.getDcsdType()
                        + ", link_status=" + mHalCaller.getLinkStatus());
                try {
                    Thread.sleep(READ_DATA_DELAY_MS);
                } catch (InterruptedException e) {
                    Log.e(LOG_TAG, e.getMessage());
                    Thread.currentThread().interrupt();
                }
            }
        }).start();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.i(LOG_TAG, "onStartCommand()");
        registerToEsm(intent);
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        Log.i(LOG_TAG, "onDestroy()");
        mHalCaller.unregisterCallback();
        Log.i(LOG_TAG, "DcsdCallback destroyed..");
        stop();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void registerToEsm(Intent intent) {
        ServiceConnection connection = new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                Log.i(LOG_TAG, "onServiceConnected()");
                setupExternalServices(service);
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                // not used
            }
        };
        if (intent != null) {
            if (intent.getExtras() != null) {
                IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
                setupExternalServices(esmBinder);
            } else {
                intent = null;
            }
        } else {
            try {
                Intent serviceIntent = buildExplicitIntentForEsm();
                boolean result = bindService(serviceIntent, connection,
                        Context.BIND_AUTO_CREATE);
                Log.i(LOG_TAG, "Esm explicit bindService return=" + result);
            } catch (Exception e) {
                Log.i(LOG_TAG, "Esm bind failed");
            }
        }

    }

    private void setupExternalServices(IBinder binder) {
        Log.i(LOG_TAG, "setupExternalServices()");
        subscribeToVehiclePowerService();
    }

    private Intent buildExplicitIntentForEsm() {
        Log.i(LOG_TAG, "buildExplicitIntentForEsm()");
        final String ESM_PACKAGE = "com.mitsubishielectric.ahu.fw.extendedservicemanager";
        final String ESM_SERVICE = ".ExtSrvMngService";
        Intent intent = new Intent(ESM_PACKAGE + ESM_SERVICE);
        intent.setClassName(ESM_PACKAGE, ESM_PACKAGE + ESM_SERVICE);
        return intent;
    }

    private void subscribeToVehiclePowerService() {
        Log.i(LOG_TAG, "subscribeToVehiclePowerService()");
        IBinder binder = ExtSrvManager.getInstance().getService(Const.VEHICLE_POWER_SERVICE);
        VehiclePowerServiceManager.setBinder(binder);

        try {
            VehiclePowerServiceManager vpm = VehiclePowerServiceManager.getInstance();
            VehiclePowerManagerListener mVpsListener =
                    new VehiclePowerManagerListener(this, vpm);
            vpm.subscribeFWService(mVpsListener);
        } catch (RemoteException e) {
            Log.i(LOG_TAG, "ConnectionManagementService can't send 'start complete' to VPS");
        }
    }

    private class VehiclePowerManagerListener extends IVehiclePowerServiceListener.Stub {

        private final DcsdTestService mContext;
        private final VehiclePowerServiceManager mVpsManager;

        VehiclePowerManagerListener(@NonNull DcsdTestService context,
                VehiclePowerServiceManager vpsManager) {
            mContext = context;
            mVpsManager = vpsManager;
        }

        @Override
        public void onAppStart() {
            boolean isSuccess = mContext.start();
            if (isSuccess) {
                try {
                    mVpsManager.notifyStartComplete(DcsdTestService.class.getCanonicalName());
                } catch (RemoteException e) {
                    Log.i(LOG_TAG, "onAppStart: can't notify VehiclePowerManager");
                }
            }
            else {
                Log.i(LOG_TAG, "AppStart failed");
            }
        }

        @Override
        public void onAppRestart() {
            mContext.restart();
        }

        @Override
        public void onAppResume() {
            mContext.resume();
        }

        @Override
        public void onAppStop() {
            mContext.stop();
            if (mVpsManager != null) {
                try {
                    mVpsManager.stopProcessingComplete();
                } catch (RemoteException e) {
                    Log.i(LOG_TAG, "RemoteException during stopProcessingComplete()");
                }
            } else {
                Log.i(LOG_TAG, "VPSmanager is null, cannot call stopProcessingComplete()");
            }
        }

    }

    private void stop() {
        Log.i(LOG_TAG, "stop()");
    }

    private void resume() {
        Log.i(LOG_TAG, "resume()");
    }

    private void restart() {
        Log.i(LOG_TAG, "restart()");
    }

    private boolean start() {
        Log.i(LOG_TAG, "start()");
        return true;
    }
}
