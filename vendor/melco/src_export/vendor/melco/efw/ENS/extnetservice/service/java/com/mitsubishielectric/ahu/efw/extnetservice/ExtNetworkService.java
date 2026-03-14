/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice;

import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.ExtNetworkService.*;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.NetworkRequest;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Process;
import android.os.RemoteException;
import android.os.ServiceManager;
import com.mitsubishielectric.ahu.efw.extnetservice.entity.EntityManager;
import com.mitsubishielectric.ahu.efw.extnetservice.extnetdclient.ExtnetdClient;
import com.mitsubishielectric.ahu.efw.extnetservice.linkmonitor.LinkMonitor;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapper;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapperImpl;
import com.mitsubishielectric.ahu.efw.extnetservice.networkprovider.NetworkAgentProvider;
import com.mitsubishielectric.ahu.efw.extnetservice.plugins.PluginInitHelper;
import com.mitsubishielectric.ahu.efw.extnetservice.plugins.nativeif.NativeIFPlugin;
import com.mitsubishielectric.ahu.efw.extnetservice.plugins.vlan.VlanPlugin;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.PluginIntents;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.IExtnetdClient;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.IExtNetworkPlugin;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * ExtNetworkService is used to provide finer-grained control of network interfaces not supported
 * natively by AOSP.
 */
public final class ExtNetworkService extends Service {

    private static final LogWrapper mLogWrapper = LogWrapperImpl.getLogWrapper();
    private static final Logger mLogger = new Logger("ExtNetSrv", Constants.PumlTags.TAG_SERVICE);
    private static final String RECEIVER_PERMISSION = Const.ACCESS_MELCO_SERVICES;
    private LinkMonitor mLinkMonitor;
    private ExtNetworkServiceBinder mBinder;
    private IExtNetworkControllerBinder mControllerBinder;
    private VehiclePowerManagerListener mVpsListener;
    private ConnectivityManager.NetworkCallback mCallback;

    private static final int MIN_THREADS = 0;
    private static final long MAX_ALLOWED_IDLE = 60L;

    private final ThreadPoolExecutor mLinkMonitorExecutor =
            new ThreadPoolExecutor(
                    MIN_THREADS,
                    Integer.MAX_VALUE,
                    MAX_ALLOWED_IDLE,
                    TimeUnit.SECONDS,
                    new SynchronousQueue<>());

    private final BroadcastReceiver mEsmBroadcastReceiver =
            new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    mLogger.d("-> ExtNetworkService ESM onReceive()");
                    registerToEsm(intent);
                }
            };

    private final BroadcastReceiver mVpsRestartHandler =
            new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    if (intent != null) {
                        Bundle bundle = intent.getExtras();
                        if (bundle != null) {
                            for (String service : bundle.keySet()) {
                                if (Const.VEHICLE_POWER_SERVICE.equals(service)) {
                                    subscribeToVehiclePowerService();
                                }
                            }
                        }
                    }
                }
            };

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void subscribeToVehiclePowerService() {
        mLogger.d("subscribeToVehiclePowerService()");
        mLogWrapper.d(SUBSCRIBE_TO_VEHICLE_POWER_SERVICE).write();
        IBinder binder = ExtSrvManager.getInstance().getService(Const.VEHICLE_POWER_SERVICE);
        VehiclePowerServiceManager.setBinder(binder);

        try {
            VehiclePowerServiceManager vpm = VehiclePowerServiceManager.getInstance();
            mVpsListener = new VehiclePowerManagerListener(this, vpm);
            vpm.subscribeFWService(mVpsListener, ExtNetworkService.class.getCanonicalName());
        } catch (Exception e) {
            mLogger.e("Can't subscribe to VPS: " + e.toString());
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        NetworkAgentProvider networkAgentProvider;
        mLogger.d("-> ExtNetworkService onCreate");
        mLogWrapper.d(ON_CREATE).write();
        EntityManager entityManager = new EntityManager();
        mLinkMonitor = new LinkMonitor();
        IExtnetdClient extnetdClient = new ExtnetdClient();
        mBinder =
                new ExtNetworkServiceBinder(mLinkMonitor, entityManager, this, extnetdClient, this);
        networkAgentProvider = new NetworkAgentProvider(mBinder, this);
        EntityQuery entityQuery = new EntityQuery().eqType(Entity.EntityType.PATH);
        int result = mBinder.registerEntityEventListener(networkAgentProvider, entityQuery);
        Utils.logIfNotOk(result, mLogger::e, "registerEntityListener: ");
        ThreadPoolExecutor executor =
                new ThreadPoolExecutor(
                        MIN_THREADS,
                        Integer.MAX_VALUE,
                        MAX_ALLOWED_IDLE,
                        TimeUnit.SECONDS,
                        new SynchronousQueue<>());
        NetworkPolicyHelper networkPolicyHelper = new NetworkPolicyHelper(this);
        mControllerBinder =
                new ExtNetworkControllerBinder(
                        mBinder,
                        entityManager,
                        mLinkMonitor,
                        extnetdClient,
                        networkAgentProvider,
                        this,
                        executor,
                        networkPolicyHelper);

        IntentFilter intentFilter = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mEsmBroadcastReceiver, intentFilter, RECEIVER_PERMISSION, null);

        // This WA allows to provide Wi-Fi and TBM Network coexistence.
        // It is required because TBM Network is kept as default and there might be
        // no other network requests for Wi-Fi network in system.
        NetworkCapabilities wifiCaps = new NetworkCapabilities();
        wifiCaps.addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        mCallback = registerNetworkRequest(wifiCaps);

        IntentFilter efwRestartFilter = new IntentFilter(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        registerReceiver(mVpsRestartHandler, efwRestartFilter, RECEIVER_PERMISSION, null);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        super.onStartCommand(intent, flags, startId);
        mLogger.d("-> ExtNetworkService onStartCommand");
        mLogWrapper.d(ON_START_COMMAND).add(intent).add(flags).add(startId).write();
        if (!mLinkMonitor.onStart(mControllerBinder)) {
            mLogger.e("LinkMonitor onStart failed");
            mLogWrapper.e(ON_START_COMMAND, "LinkMonitor onStart failed").write();
        }
        registerToEsm(intent);
        createPlugins();
        TunnelEventListener listener = new TunnelEventListener();
        mLinkMonitor.registerLinkEventListener(listener, null);
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        mLogger.d("-> ExtNetworkService onDestroy");
        mLogWrapper.d(ON_DESTROY).write();
        stop();
        try {
            VehiclePowerServiceManager.getInstance()
                    .unsubscribe(mVpsListener, ExtNetworkService.class.getCanonicalName());
        } catch (RemoteException e) {
            String err = "can't unsubscribe from VPM: " + e.getMessage();
            mLogger.e(err);
            mLogWrapper.i(ON_DESTROY, err).write();
        }
        super.onDestroy();
    }

    @Override
    public Object getSystemService(String name) {
        mLogWrapper.d(GET_SYSTEM_SERVICE).add(name, true).write();
        Object result;
        switch (name) {
            case NETWORKMANAGEMENT_SERVICE:
            case NETWORK_POLICY_SERVICE:
                result = ServiceManager.getService(name);
                break;
            default:
                result = super.getSystemService(name);
                break;
        }

        return result;
    }

    private ConnectivityManager.NetworkCallback registerNetworkRequest(NetworkCapabilities caps) {
        ConnectivityManager cm =
                (ConnectivityManager) this.getSystemService(Context.CONNECTIVITY_SERVICE);
        ConnectivityManager.NetworkCallback netCallback = null;
        if (cm != null) {
            NetworkRequest request = new NetworkRequest.Builder().setCapabilities(caps).build();
            netCallback =
                    new ConnectivityManager.NetworkCallback() {
                        @Override
                        public void onAvailable(Network network) {
                            NetworkInfo info = cm.getNetworkInfo(network);
                            mLogger.d("NetworkRequest is satisfied for " + info.toString());
                        }
                    };
            cm.requestNetwork(request, netCallback);
        } else {
            mLogger.d("registerNetworkRequest() - failed to get ConnectivityService");
        }
        return netCallback;
    }

    private void registerToEsm(Intent intent) {
        ServiceConnection connection =
                new ServiceConnection() {
                    @Override
                    public void onServiceConnected(ComponentName name, IBinder service) {
                        mLogger.d("-> ExtNetworkService onServiceConnected()");
                        setupExternalServices(service);
                    }

                    @Override
                    public void onServiceDisconnected(ComponentName name) {
                        // not used
                    }
                };
        if (intent != null) {
            IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
            setupExternalServices(esmBinder);
        } else {
            try {
                Intent serviceIntent = buildExplicitIntentForEsm();
                boolean result = bindService(serviceIntent, connection, Context.BIND_AUTO_CREATE);
                mLogger.d("Esm explicit bindService return " + result);
            } catch (Exception e) {
                mLogger.e("Esm bind failed!", e);
                mLogWrapper.e(REGISTER_TO_ESM, "Esm bind failed").write();
            }
        }
    }

    private void createPlugins() {
        final int pluginCount = 2;
        mLogger.d("Register NativeIF & Vlan plugins");
        mLogWrapper.d(CREATE_PLUGINS).write();
        PluginInitHelper helper = new PluginInitHelper(pluginCount, mControllerBinder);
        helper.registerPlugin(() -> new NativeIFPlugin(this));
        helper.registerPlugin(() -> new VlanPlugin(this));
    }

    int registerPlugin(IExtNetworkPlugin plugin) {
        int result = ResultCode.RC_ERROR.getCode();
        try {
            if (plugin != null) {
                plugin.onRegister(mControllerBinder);
                result = ResultCode.RC_OK.getCode();
            }
        } catch (RemoteException e) {
            mLogger.e("Plugin has RemoteException at onRegister method");
            mLogWrapper.i(REGISTER_PLUGIN, "RemoteException at onRegister method").write();
        }
        return result;
    }

    private void setupExternalServices(IBinder binder) {
        mLogger.d("-> ExtNetworkService setupExternalServices()");
        mLogWrapper.d(SETUP_EXTERNAL_SERVICES).add(binder).write();

        ExtSrvManager.setBinder(binder);
        if (mBinder != ExtSrvManager.getInstance().getService(Const.EXTNETWORK_SERVICE)) {
            ExtSrvManager.getInstance().addService(Const.EXTNETWORK_SERVICE, mBinder);
            subscribeToVehiclePowerService();
        } else {
            mLogger.d("ENS binder is already registered. Skipping.");
            mLogWrapper
                    .d(SETUP_EXTERNAL_SERVICES, "ENS binder is already registered. Skipping.")
                    .write();
        }
        mLogger.d("-> ExtNetworkService setupExternalServices() end");
    }

    private Intent buildExplicitIntentForEsm() {
        mLogger.d(" call buildExplicitIntentForEsm");
        mLogWrapper.d(BUILD_EXPLICIT_INTENT_FOR_ESM).write();
        final String ESM_PACKAGE = "com.mitsubishielectric.ahu.efw.extendedservicemanager";
        final String ESM_SERVICE = ".ExtSrvMngService";
        Intent intent = new Intent(ESM_PACKAGE + ESM_SERVICE);
        intent.setClassName(ESM_PACKAGE, ESM_PACKAGE + ESM_SERVICE);
        return intent;
    }

    void start() {
        mLogger.d("Performing onStart sequence");
        mLogWrapper.d(START).write();
        sendVpmIntent(PluginIntents.INTENT_START);
    }

    void stop() {
        sendVpmIntent(PluginIntents.INTENT_STOP);
        mLogger.d("Performing onStop sequence");
        mLogWrapper.d(STOP).write();
        mLinkMonitorExecutor.execute(mLinkMonitor::onStop);
    }

    void resume() {
        sendVpmIntent(PluginIntents.INTENT_RESUME);
        mLogger.d("Performing onResume sequence");
        mLogWrapper.d(RESUME).write();
        mLinkMonitorExecutor.execute(mLinkMonitor::onResumeRestart);
    }

    void restart() {
        sendVpmIntent(PluginIntents.INTENT_RESTART);
        mLogger.d("Performing onRestart sequence");
        mLogWrapper.d(RESTART).write();
        mLinkMonitorExecutor.execute(mLinkMonitor::onResumeRestart);
    }

    /**
     * Passes VPM events to plugins
     *
     * @param action @see {@link Constants.PluginIntents}
     */
    private void sendVpmIntent(String action) {
        sendBroadcastAsUser(new Intent(action), Process.myUserHandle(), RECEIVER_PERMISSION);
    }
}
