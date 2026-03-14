/* COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.firewall;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.FIREWALL_SERVICE;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.net.LocalSocket;
import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

/** Handles requests to pin / unip rulesets Clients have to ESM to get binder of this service */
public class FirewallService extends Service {
    private final FirewallServiceImpl mService =
            new FirewallServiceImpl(
                    this, new FirewallDaemonClient(new LocalSocket()), new RuleBuilder());

    private final BroadcastReceiver mEsmBroadcastReceiver =
            new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    registerToExtendedServiceManager(intent);
                }

                private void registerToExtendedServiceManager(Intent intent) {
                    IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
                    ExtSrvManager.setBinder(esmBinder);
                    ExtSrvManager.getInstance().addService(FIREWALL_SERVICE, mService);
                }
            };

    private final IVehiclePowerServiceListener mVehiclePowerServiceListener =
            new IVehiclePowerServiceListener.Stub() {
                @Override
                public void onAppStart() {
                    FirewallLogMsg.d("FIREWALL_SERVICE. onAppStart()");
                    try {
                        VehiclePowerServiceManager.getInstance()
                                .startComplete(FirewallService.class.getCanonicalName());
                    } catch (RemoteException e) {
                        FirewallLogMsg.w("FIREWALL_SERVICE. onAppStart() Error: %s", e.toString());
                    }
                }

                @Override
                public void onAppRestart() {
                    FirewallLogMsg.d("FIREWALL_SERVICE. onAppRestart()");
                    try {
                        VehiclePowerServiceManager.getInstance()
                                .restartCompleteEfw(FirewallService.class.getCanonicalName());
                    } catch (RemoteException e) {
                        FirewallLogMsg.w(
                                "FIREWALL_SERVICE. onAppRestart() Error: %s", e.toString());
                    }
                }

                @Override
                public void onAppStop() {
                    FirewallLogMsg.d("FIREWALL_SERVICE. onAppStop()");
                    try {
                        VehiclePowerServiceManager.getInstance()
                                .stopCompleteEfw(FirewallService.class.getCanonicalName());
                    } catch (RemoteException e) {
                        FirewallLogMsg.w("FIREWALL_SERVICE. onAppStop() Error: %s", e.toString());
                    }
                }

                @Override
                public void onAppResume() {
                    FirewallLogMsg.d("FIREWALL_SERVICE. onAppResume()");
                    try {
                        VehiclePowerServiceManager.getInstance()
                                .resumeCompleteEfw(FirewallService.class.getCanonicalName());
                    } catch (RemoteException e) {
                        FirewallLogMsg.w("FIREWALL_SERVICE. onAppResume() Error: %s", e.toString());
                    }
                }
            };

    /**
     * Always returns <code>null</code> to be sure no one can connect to this service.
     *
     * @see {@link Service#onBind(Intent)}
     */
    @Override
    public IBinder onBind(Intent intent) {
        FirewallLogMsg.i("FIREWALL_SERVICE. Service is not bindable");
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        FirewallLogMsg.init();
        FirewallLogMsg.d("FIREWALL_SERVICE. Start logging");
        IntentFilter intentFilter = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mEsmBroadcastReceiver, intentFilter, Const.ACCESS_MELCO_SERVICES, null);
        mService.initRulesets();
    }

    private void registerService(IBinder esmBinder) {
        try {
            ExtSrvManager.setBinder(esmBinder);
            ExtSrvManager.getInstance().addService(Const.FIREWALL_SERVICE, mService);

            IBinder vpsBinder = ExtSrvManager.getInstance().getService(Const.VEHICLE_POWER_SERVICE);
            VehiclePowerServiceManager.setBinder(vpsBinder);
            VehiclePowerServiceManager.getInstance()
                    .subscribeFWService(
                            mVehiclePowerServiceListener, FirewallService.class.getCanonicalName());
        } catch (RemoteException rex) {
            FirewallLogMsg.w("FIREWALL_SERVICE. registerService(), Remote exception");
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        FirewallLogMsg.i("FIREWALL_SERVICE. onStartCommand() entry point");
        if (intent != null && intent.getExtras() != null) {
            IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
            registerService(esmBinder);
        } else {
            ServiceConnection connection =
                    new ServiceConnection() {
                        @Override
                        public void onServiceConnected(ComponentName name, IBinder esmBinder) {
                            registerService(esmBinder);
                        }

                        @Override
                        public void onServiceDisconnected(ComponentName name) {
                            // Nothing to do
                        }
                    };
            Intent esmIntent = new Intent();
            esmIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
            bindService(esmIntent, connection, BIND_AUTO_CREATE);
        }
        super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        unregisterReceiver(mEsmBroadcastReceiver);
        mService.onDestroy();
        FirewallLogMsg.d("FIREWALL_SERVICE. Stop logging");
        FirewallLogMsg.terminate();
        super.onDestroy();
    }
}
