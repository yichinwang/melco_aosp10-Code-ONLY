/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.vehicleconfigservice;

import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

/**
 * VehicleConfigServiceReader.
 *
 * <p>Android service which provides interface of reading VehicleConfig data function by AIDL for
 * Apps/Services.
 *
 * @version %I%, %G%
 */
public final class VehicleConfigServiceReader extends Service {

    static final class BroadcastReceiver extends android.content.BroadcastReceiver {

        private final IVehicleConfigServiceReaderImpl mIVehicleConfigServiceReaderImpl;

        public BroadcastReceiver(IVehicleConfigServiceReaderImpl vehicleConfigServiceReaderImpl) {
            mIVehicleConfigServiceReaderImpl = vehicleConfigServiceReaderImpl;
        }

        public void onReceive(Context context, Intent intent) {
            ExtSrvManager.setBinder(intent.getExtras().getBinder(Const.ESM_SERVICE));
            try {
                ExtSrvManager.getInstance()
                        .addService(
                                Const.VEHICLE_CONFIG_READER_SERVICE,
                                mIVehicleConfigServiceReaderImpl);
                MLog.d(
                        MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID,
                        VehicleConfigServiceReaderLog.LogID.BcrOnReceive,
                        "register service");
            } catch (IllegalArgumentException ex) {
                MLog.w(
                        MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID,
                        VehicleConfigServiceReaderLog.LogID.ExceptionOnReceive);
            }
        }
    }

    static final class VehiclePowerServiceListener extends IVehiclePowerServiceListener.Stub {
        @Override
        public void onAppStart() {
            MLog.d(
                    MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID,
                    VehicleConfigServiceReaderLog.LogID.OnAppStart);
            try {
                VehiclePowerServiceManager.getInstance()
                        .startComplete(VehicleConfigServiceReader.class.getCanonicalName());
            } catch (RemoteException ex) {
                MLog.w(
                        MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID,
                        VehicleConfigServiceReaderLog.LogID.RemoteExceptionStartComplete);
            }
        }

        @Override
        public void onAppRestart() {
            MLog.d(
                    MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID,
                    VehicleConfigServiceReaderLog.LogID.OnAppRestart);
            try {
                VehiclePowerServiceManager.getInstance()
                        .restartCompleteEfw(VehicleConfigServiceReader.class.getCanonicalName());
            } catch (RemoteException ex) {
                MLog.w(
                        MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID,
                        VehicleConfigServiceReaderLog.LogID.RemoteExceptionRestartComplete);
            }
        }

        @Override
        public void onAppStop() {
            MLog.d(
                    MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID,
                    VehicleConfigServiceReaderLog.LogID.OnAppStop);
            try {
                VehiclePowerServiceManager.getInstance()
                        .stopCompleteEfw(VehicleConfigServiceReader.class.getCanonicalName());
            } catch (RemoteException ex) {
                MLog.w(
                        MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID,
                        VehicleConfigServiceReaderLog.LogID.RemoteExceptionStopComplete);
            }
        }

        @Override
        public void onAppResume() {
            MLog.d(
                    MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID,
                    VehicleConfigServiceReaderLog.LogID.OnAppResume);
            try {
                VehiclePowerServiceManager.getInstance()
                        .resumeCompleteEfw(VehicleConfigServiceReader.class.getCanonicalName());
            } catch (RemoteException ex) {
                MLog.w(
                        MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID,
                        VehicleConfigServiceReaderLog.LogID.RemoteExceptionResumeComplete);
            }
        }
    }

    static final class ServiceConnection implements android.content.ServiceConnection {
        private boolean mRegistered = false;
        private final VehicleConfigServiceReader mVehicleConfigServiceReader;

        ServiceConnection(VehicleConfigServiceReader vehicleConfigServiceReader) {
            mVehicleConfigServiceReader = vehicleConfigServiceReader;
        }

        public void onServiceConnected(ComponentName name, IBinder esmBinder) {
            if (mRegistered) {
                MLog.w(
                        MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID,
                        VehicleConfigServiceReaderLog.LogID.ServiceConnection,
                        "onServiceConnected: already registered");
                return;
            }

            mVehicleConfigServiceReader.registerService(esmBinder);
            mRegistered = true;
            MLog.d(
                    MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID,
                    VehicleConfigServiceReaderLog.LogID.ServiceConnection,
                    "onServiceConnected: register service");
        }

        public void onServiceDisconnected(ComponentName name) {
            MLog.d(
                    MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID,
                    VehicleConfigServiceReaderLog.LogID.ServiceConnection,
                    "onServiceDisconnected()");
        }
    }

    private final IVehicleConfigServiceReaderImpl mIVehicleConfigServiceReaderImpl =
            new IVehicleConfigServiceReaderImpl();

    private final BroadcastReceiver mExtSrvMgnBroadcastReceiver =
            new BroadcastReceiver(mIVehicleConfigServiceReaderImpl);

    private final IVehiclePowerServiceListener mVehiclePowerServiceListener =
            new VehiclePowerServiceListener();

    public void onCreate() {
        MLog.initialize(
                MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID,
                VehicleConfigServiceReaderLog.logMessageFormats);
        MLog.d(
                MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID,
                VehicleConfigServiceReaderLog.LogID.Created);
        super.onCreate();
        IntentFilter intentFilter = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(
                mExtSrvMgnBroadcastReceiver, intentFilter, Const.ACCESS_MELCO_SERVICES, null);
        mIVehicleConfigServiceReaderImpl.initNativeResource();
    }

    public void onDestroy() {
        MLog.d(
                MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID,
                VehicleConfigServiceReaderLog.LogID.Destroyed);
        MLog.terminate(MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID);
        mIVehicleConfigServiceReaderImpl.terminateNativeResource();
        super.onDestroy();
    }

    public IBinder onBind(Intent intent) {
        MLog.d(
                MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID,
                VehicleConfigServiceReaderLog.LogID.NotBindableService);
        return null;
    }

    private void registerService(IBinder esmBinder) {
        try {
            ExtSrvManager.setBinder(esmBinder);
            ExtSrvManager.getInstance()
                    .addService(
                            Const.VEHICLE_CONFIG_READER_SERVICE, mIVehicleConfigServiceReaderImpl);

            IBinder vpsBinder = ExtSrvManager.getInstance().getService(Const.VEHICLE_POWER_SERVICE);
            VehiclePowerServiceManager.setBinder(vpsBinder);
            VehiclePowerServiceManager.getInstance()
                    .subscribeFWService(
                            mVehiclePowerServiceListener,
                            VehicleConfigServiceReader.class.getCanonicalName());
        } catch (RemoteException rex) {
            MLog.w(
                    MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID,
                    VehicleConfigServiceReaderLog.LogID.RemoteExceptionRegisterService);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        MLog.d(
                MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID,
                VehicleConfigServiceReaderLog.LogID.OnStartCommand);
        if (intent != null && intent.getExtras() != null) {
            IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
            registerService(esmBinder);
            MLog.d(
                    MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID,
                    VehicleConfigServiceReaderLog.LogID.OnStartCommandWithParameters,
                    "register service");
        } else {
            ServiceConnection connection = new ServiceConnection(this);
            Intent esmIntent = new Intent();
            esmIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
            bindService(esmIntent, connection, BIND_AUTO_CREATE);
        }
        super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }
}
