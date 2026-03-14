/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.pppconservice;

import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.MESSAGES;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_CON_SRV_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_ON_CREATE;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_ON_DESTROY;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_ON_DESTROY_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_ON_SERVICE_CONNECTED;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_ON_SERVICE_DISCONNECTED;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_ON_START_COMMAND;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_REGISTER_PLUGIN;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_SETUP_ESM_CONNECTION;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_SUBSCRIBE_TO_VPS;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_SUBSCRIBE_TO_VPS_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppUtils.toStringOrNull;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.EServiceState;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.efw.pppconservice.pppplugin.PppPlugin;

public class PppConnectionService extends Service {

    private static final String RECEIVER_PERMISSION = Const.ACCESS_MELCO_SERVICES;
    private static final int INIT_DELAY_MS = 100;
    private final PppLogWrapper mLog = new PppLogWrapper();
    private VehiclePowerServiceManager mVpm;
    private VPSListener mVpsListener;
    private ExtNetworkManager mExtNetworkManager;

    private final BroadcastReceiver mEsmBroadcastReceiver =
            new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    setupEsmConnection(intent);
                }
            };

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        MLog.initialize(PPP_CON_SRV_FUNCTION_ID, MESSAGES);
        mLog.i(PPP_ON_CREATE);
        IntentFilter intentFilter = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mEsmBroadcastReceiver, intentFilter, RECEIVER_PERMISSION, null);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        mLog.i(PPP_ON_START_COMMAND);
        setupEsmConnection(intent);

        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        mLog.i(PPP_ON_DESTROY);
        MLog.terminate(PPP_CON_SRV_FUNCTION_ID);
        try {
            VehiclePowerServiceManager.getInstance()
                    .unsubscribe(mVpsListener, PppConnectionService.class.getCanonicalName());
        } catch (RemoteException e) {
            mLog.e(PPP_ON_DESTROY_EXCEPTION, e);
        }
        super.onDestroy();
    }

    private void setupEsmConnection(Intent intent) {
        mLog.i(PPP_SETUP_ESM_CONNECTION);
        ServiceConnection connection =
                new ServiceConnection() {
                    @Override
                    public void onServiceConnected(ComponentName name, IBinder service) {
                        mLog.i(PPP_ON_SERVICE_CONNECTED);
                        setupExternalServices(service);
                    }

                    @Override
                    public void onServiceDisconnected(ComponentName name) {
                        mLog.i(PPP_ON_SERVICE_DISCONNECTED);
                        // not used
                    }
                };
        if (intent != null) {
            IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
            setupExternalServices(esmBinder);
        } else {
            Intent serviceIntent = buildExplicitIntentForEsm();
            bindService(serviceIntent, connection, Context.BIND_AUTO_CREATE);
        }
    }

    private Intent buildExplicitIntentForEsm() {
        Intent intent = new Intent();
        intent.setComponent(new ComponentName(Const.ESM_PACKAGE, Const.ESM_SERVICE));
        return intent;
    }

    private void setupExternalServices(IBinder binder) {
        ExtSrvManager.setBinder(binder);
        subscribeToVehiclePowerService();
        waitForDependencies();
        setupEnsConnection();
        //        setupCmsConnection();
        registerPlugin();
    }

    private void waitForDependencies() {
        try {
            boolean waitFinished = false;
            while (!waitFinished) {
                EServiceState ensState = mVpm.getServiceState(Const.EXTNETWORK_SERVICE);
                //                EServiceState cmsState = mVpm.getServiceState(Const.CMS_SERVICE);
                EServiceState cmsState = EServiceState.STARTED;
                if (ensState == EServiceState.STARTED && cmsState == EServiceState.STARTED) {
                    waitFinished = true;
                } else {
                    mLog.d(
                            "waitForDependencies. Waiting"
                                    + INIT_DELAY_MS
                                    + ". CMS status: "
                                    + toStringOrNull(cmsState)
                                    + ", ENS status: "
                                    + toStringOrNull(ensState));
                    Thread.sleep(INIT_DELAY_MS);
                }
            }
        } catch (RemoteException e) {
            mLog.d("waitForDependencies. RemoteException: " + toStringOrNull(e));
        } catch (InterruptedException e) {
            mLog.d("waitForDependencies. InterruptedException: " + toStringOrNull(e));
            Thread.currentThread().interrupt();
        }
    }

    private void setupEnsConnection() {
        IBinder ensBinder = ExtSrvManager.getInstance().getService(Const.EXTNETWORK_SERVICE);

        while (ensBinder == null) {
            try {
                mLog.d("setupEnsConnection. Binder is null. Waiting " + INIT_DELAY_MS);
                Thread.sleep(INIT_DELAY_MS);
                ensBinder = ExtSrvManager.getInstance().getService(Const.EXTNETWORK_SERVICE);
            } catch (InterruptedException e) {
                mLog.d("setupEnsConnection. exception: " + toStringOrNull(e));
                Thread.currentThread().interrupt();
            }
        }
        mLog.d("setupEnsConnection. Binder: " + ensBinder);
        ExtNetworkManager.setBinder(ensBinder);
        mExtNetworkManager = ExtNetworkManager.getInstance();
    }

    //    private void setupCmsConnection() {
    //        IBinder cmsBinder = ExtSrvManager.getInstance().getService(Const.CMS_SERVICE);
    //
    //        while (cmsBinder == null) {
    //            try {
    //                mLog.d("setupCmsConnection. Binder is null. Waiting " + INIT_DELAY_MS);
    //                Thread.sleep(INIT_DELAY_MS);
    //                cmsBinder = ExtSrvManager.getInstance().getService(Const.CMS_SERVICE);
    //            } catch (InterruptedException e) {
    //                mLog.d("setupCmsConnection. exception: " + toStringOrNull(e));
    //                Thread.currentThread().interrupt();
    //            }
    //        }
    //        mLog.d("setupCmsConnection. Binder: " + cmsBinder);
    //        ConnectionManagementServiceManager.setBinder(cmsBinder);
    //    }

    private void subscribeToVehiclePowerService() {
        mLog.i(PPP_SUBSCRIBE_TO_VPS);
        IBinder binder = ExtSrvManager.getInstance().getService(Const.VEHICLE_POWER_SERVICE);
        VehiclePowerServiceManager.setBinder(binder);

        try {
            mVpm = VehiclePowerServiceManager.getInstance();
            mVpsListener = new VPSListener(mVpm);
            mVpm.subscribeFWService(mVpsListener, PppConnectionService.class.getCanonicalName());
        } catch (RemoteException e) {
            mLog.e(PPP_SUBSCRIBE_TO_VPS_EXCEPTION, e);
        }
    }

    private void registerPlugin() {
        mLog.i(PPP_REGISTER_PLUGIN);
        new Thread(() -> mExtNetworkManager.registerPlugin(new PppPlugin(this))).start();
    }
}
