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
 * VehicleConfigServiceWriter.
 *
 * <p>Android service which provides interface of writing VehicleConfig data function by AIDL for
 * Apps/Services.
 *
 * @version %I%, %G%
 */
public final class VehicleConfigServiceWriter extends Service {

    static final class BroadcastReceiver extends android.content.BroadcastReceiver {
        private final IVehicleConfigServiceWriterImpl mIVehicleConfigServiceWriterImpl;

        public BroadcastReceiver(IVehicleConfigServiceWriterImpl vehicleConfigServiceWriterImpl) {
            this.mIVehicleConfigServiceWriterImpl = vehicleConfigServiceWriterImpl;
        }

        public void onReceive(Context context, Intent intent) {
            ExtSrvManager.setBinder(intent.getExtras().getBinder(Const.ESM_SERVICE));
            try {
                ExtSrvManager.getInstance()
                        .addService(
                                Const.VEHICLE_CONFIG_WRITER_SERVICE,
                                mIVehicleConfigServiceWriterImpl);
                MLog.d(
                        MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                        VehicleConfigServiceWriterLog.LogID.BcrOnReceive,
                        "register service");

            } catch (IllegalArgumentException ex) {
                MLog.w(
                        MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                        VehicleConfigServiceWriterLog.LogID.ExceptionOnReceive);
            }
        }
    }

    static final class VehiclePowerServiceListener extends IVehiclePowerServiceListener.Stub {
        @Override
        public void onAppStart() {
            MLog.d(
                    MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                    VehicleConfigServiceWriterLog.LogID.OnAppStart);
            try {
                VehiclePowerServiceManager.getInstance()
                        .startComplete(VehicleConfigServiceWriter.class.getCanonicalName());
            } catch (RemoteException ex) {
                MLog.w(
                        MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                        VehicleConfigServiceWriterLog.LogID.RemoteExceptionStartComplete);
            }
        }

        @Override
        public void onAppRestart() {
            MLog.d(
                    MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                    VehicleConfigServiceWriterLog.LogID.OnAppRestart);
            try {
                VehiclePowerServiceManager.getInstance()
                        .restartCompleteEfw(VehicleConfigServiceWriter.class.getCanonicalName());
            } catch (RemoteException ex) {
                MLog.w(
                        MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                        VehicleConfigServiceWriterLog.LogID.RemoteExceptionRestartComplete);
            }
        }

        @Override
        public void onAppStop() {
            MLog.d(
                    MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                    VehicleConfigServiceWriterLog.LogID.OnAppStop);
            try {
                VehiclePowerServiceManager.getInstance()
                        .stopCompleteEfw(VehicleConfigServiceWriter.class.getCanonicalName());
            } catch (RemoteException ex) {
                MLog.w(
                        MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                        VehicleConfigServiceWriterLog.LogID.RemoteExceptionStopComplete);
            }
        }

        @Override
        public void onAppResume() {
            MLog.d(
                    MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                    VehicleConfigServiceWriterLog.LogID.OnAppResume);
            try {
                VehiclePowerServiceManager.getInstance()
                        .resumeCompleteEfw(VehicleConfigServiceWriter.class.getCanonicalName());
            } catch (RemoteException ex) {
                MLog.w(
                        MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                        VehicleConfigServiceWriterLog.LogID.RemoteExceptionResumeComplete);
            }
        }
    }

    static final class ServiceConnection implements android.content.ServiceConnection {
        private final VehicleConfigServiceWriter mVehicleConfigServiceWriter;
        private boolean mRegistered = false;

        ServiceConnection(VehicleConfigServiceWriter vehicleConfigServiceWriter) {
            mVehicleConfigServiceWriter = vehicleConfigServiceWriter;
        }

        public void onServiceConnected(ComponentName name, IBinder esmBinder) {
            if (mRegistered) {
                MLog.w(
                        MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                        VehicleConfigServiceWriterLog.LogID.ServiceConnection,
                        "onServiceConnected: already registered");
                return;
            }
            mVehicleConfigServiceWriter.registerService(esmBinder);
            mRegistered = true;
            MLog.d(
                    MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                    VehicleConfigServiceWriterLog.LogID.ServiceConnection,
                    "onServiceConnected: register service");
        }

        public void onServiceDisconnected(ComponentName name) {
            MLog.d(
                    MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                    VehicleConfigServiceWriterLog.LogID.ServiceConnection,
                    "onServiceDisconnected()");
        }
    }

    private final IVehicleConfigServiceWriterImpl mIVehicleConfigServiceWriterImpl =
            new IVehicleConfigServiceWriterImpl(this);
    private final BroadcastReceiver mExtSrvMgnBroadcastReceiver =
            new BroadcastReceiver(mIVehicleConfigServiceWriterImpl);
    private final IVehiclePowerServiceListener mVehiclePowerServiceListener =
            new VehiclePowerServiceListener();

    public void onCreate() {
        MLog.initialize(
                MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                VehicleConfigServiceWriterLog.logMessageFormats);
        MLog.d(
                MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                VehicleConfigServiceWriterLog.LogID.Created);
        super.onCreate();
        IntentFilter intentFilter = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(
                mExtSrvMgnBroadcastReceiver, intentFilter, Const.ACCESS_MELCO_SERVICES, null);
        mIVehicleConfigServiceWriterImpl.initNativeResource();
    }

    public void onDestroy() {
        MLog.d(
                MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                VehicleConfigServiceWriterLog.LogID.Destroyed);
        MLog.terminate(MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID);
        mIVehicleConfigServiceWriterImpl.terminateNativeResource();
        super.onDestroy();
    }

    public IBinder onBind(Intent intent) {
        MLog.d(
                MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                VehicleConfigServiceWriterLog.LogID.NotBindableService);
        return null;
    }

    private void registerService(IBinder esmBinder) {
        try {
            ExtSrvManager.setBinder(esmBinder);
            ExtSrvManager.getInstance()
                    .addService(
                            Const.VEHICLE_CONFIG_WRITER_SERVICE, mIVehicleConfigServiceWriterImpl);

            IBinder vpsBinder = ExtSrvManager.getInstance().getService(Const.VEHICLE_POWER_SERVICE);
            VehiclePowerServiceManager.setBinder(vpsBinder);
            VehiclePowerServiceManager.getInstance()
                    .subscribeFWService(
                            mVehiclePowerServiceListener,
                            VehicleConfigServiceWriter.class.getCanonicalName());
        } catch (RemoteException rex) {
            MLog.w(
                    MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                    VehicleConfigServiceWriterLog.LogID.RemoteExceptionRegisterService);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        MLog.d(
                MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                VehicleConfigServiceWriterLog.LogID.OnStartCommand);
        if (intent != null && intent.getExtras() != null) {
            IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
            registerService(esmBinder);
            MLog.d(
                    MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                    VehicleConfigServiceWriterLog.LogID.OnStartCommandWithParameters,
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
