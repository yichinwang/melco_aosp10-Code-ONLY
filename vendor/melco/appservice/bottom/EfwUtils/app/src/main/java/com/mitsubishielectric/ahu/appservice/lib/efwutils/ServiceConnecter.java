/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.efwutils;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceConnectionLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

import java.util.HashMap;
import java.util.Map;

import static com.mitsubishielectric.ahu.appservice.lib.efwutils.ServiceConnecterLog.FUNCTION_ID;

public abstract class ServiceConnecter {

    private final Context mContext;
    private final int mPid;
    private final String mClassName;
    private final String mClassNameShort;
    private final Map<String, IBinder> mIBinderMap = new HashMap<>();
    private Intent mExtendedFwRebootIntent;
    private static final int BIND_POLLING_TIME = 500;
    private static final int CLASSNAME_LENGTH = 20;
    private IVehiclePowerServiceListener mVehiclePowerServiceListener;
    private boolean mEsmDisconnect = true;
    private ServiceConnection mServiceConnection = null;
    private boolean mUsedBindServiceToEsm = false;
    private boolean mSubscribeToVps = false;

    // Log object.
    private final ServiceConnectionLog mServiceConnectionLog;

    /**
     * Constructor.
     *
     * @param context Context
     * @param name    Class Name of using this library.
     */
    public ServiceConnecter(Context context, String name) {
        this.mContext = context;
        this.mClassName = name;
        mClassNameShort = trimClassName(mClassName);
        this.mPid = android.os.Process.myPid();
        MLog.initialize(FUNCTION_ID, ServiceConnecterLog.logMessageFormats);
        String className = getClass().getName();
        this.mServiceConnectionLog = new ServiceConnectionLog(FUNCTION_ID, className);
    }

    /**
     * This API registers a Listener with Vehicle Power Service.
     *
     * @param serviceListener Vehicle Power Service Lister
     */
    public void setVpsListener(IVehiclePowerServiceListener serviceListener) {
        MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.SET_VPS_LISTENER, mPid, mClassNameShort);
        mVehiclePowerServiceListener = serviceListener;
        if (mVehiclePowerServiceListener == null) {
            MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.VPS_LISTENER_NULL, mPid, mClassNameShort);
        }
    }

    /**
     * Broadcast Receiver for ESM reboot.
     */
    private final BroadcastReceiver mEsmBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.BROADCAST_ONRECEIVE, mPid, mClassNameShort);
            if (intent == null) {
                MLog.w(FUNCTION_ID, ServiceConnecterLog.LogID.BROADCAST_ONRECEIVE_INTENT_NULL, mPid, mClassNameShort);
                return;
            }
            if (intent.hasExtra(Const.ESM_SERVICE)) {
                try {
                    MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.ESM_REBOOT, mPid, mClassNameShort);
                    ExtSrvManager.setBinder(intent.getExtras().getBinder(Const.ESM_SERVICE));
                } catch (NullPointerException e) {
                    MLog.w(FUNCTION_ID, ServiceConnecterLog.LogID.ONRECEIVE_SETBINDER_ERROR, mPid, mClassNameShort);
                }
            } else {
                mExtendedFwRebootIntent = intent;

                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        for (String key : mIBinderMap.keySet()) {
                            try {
                                IBinder iBinder = mExtendedFwRebootIntent.getExtras().getBinder(key);
                                MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.EFW_REBOOT, mPid, mClassNameShort, trimClassName(key));
                                if (iBinder != null) {
                                    mIBinderMap.put(key, iBinder);
                                    extendedFwConnected(key, iBinder);
                                } else {
                                    MLog.w(FUNCTION_ID, ServiceConnecterLog.LogID.BROADCAST_ONRECEIVE_IBINDER_NULL, mPid, mClassNameShort);
                                }
                            } catch (NullPointerException e) {
                                MLog.w(FUNCTION_ID, ServiceConnecterLog.LogID.ONRECEIVE_GETBINDER_ERROR, mPid, mClassNameShort);
                            }
                        }
                    }
                }).start();
            }
            MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.BROADCAST_ONRECEIVE_EXIT, mPid, mClassNameShort);
        }
    };

    /**
     * This API register ESM Broadcast Receiver for reboot.
     */
    public void registerEsmBroadcastReceiver() {
        MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.REG_ESM_BROADCASTRECEIVER_ENTER, mPid, mClassNameShort);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        intentFilter.addAction(Const.ESM_REBOOT_ACTION_INTENT);
        mContext.registerReceiver(mEsmBroadcastReceiver, intentFilter, Const.ACCESS_MELCO_SERVICES, null);
        MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.REG_ESM_BROADCASTRECEIVER_EXIT, mPid, mClassNameShort);
    }

    /**
     * This API disconnect Service.
     */
    public void disconnect() {
        MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.DISCONNECT_ENTER, mPid, mClassNameShort);
        if (mSubscribeToVps && (mVehiclePowerServiceListener != null)) {
            try {
                VehiclePowerServiceManager.getInstance().unsubscribe(mVehiclePowerServiceListener, mClassNameShort);
            } catch (RemoteException e) {
                MLog.w(FUNCTION_ID, ServiceConnecterLog.LogID.UNSUBSCRIBE_ERROR, mPid, mClassNameShort);
            }
            mSubscribeToVps = false;
        }
        mContext.unregisterReceiver(mEsmBroadcastReceiver);
        if (mUsedBindServiceToEsm && (mServiceConnection != null)) {
            mContext.unbindService(mServiceConnection);
            mUsedBindServiceToEsm = false;
        }
        mEsmDisconnect = true;
        MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.DISCONNECT_EXIT, mPid, mClassNameShort);
    }

    /**
     * This API provides wrapper function to connect to ESM in onStartCommand().
     *
     * @param intent set intent parameter as same as in onStartCommand()
     */
    public synchronized void connectToEsm(Intent intent) {
        MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.CONNECT_TO_ESM_ENTER, mPid, mClassNameShort);
        mServiceConnection = new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                if (mServiceConnectionLog != null) {
                    mServiceConnectionLog.logOnServiceConnected();
                }
                setEsmBinder(service);
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                if (mServiceConnectionLog != null) {
                    mServiceConnectionLog.logOnServiceDisconnected();
                }
            }
        };

        if (mEsmDisconnect) {
            if (intent == null) {
                MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.CONNECT_TO_ESM_INTENT_NULL, mPid, mClassNameShort);
                Intent esmIntent = new Intent();
                esmIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
                mContext.bindService(esmIntent, mServiceConnection, Context.BIND_AUTO_CREATE);
                mUsedBindServiceToEsm = true;
            } else {
                try {
                    MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.CONNECT_TO_ESM_SET_ESM_BIN, mPid, mClassNameShort);
                    setEsmBinder(intent.getExtras().getBinder(Const.ESM_SERVICE));
                } catch (NullPointerException e) {
                    MLog.w(FUNCTION_ID, ServiceConnecterLog.LogID.SET_ESM_BINDER_ERROR, mPid, mClassNameShort);
                }
            }
            mEsmDisconnect = false;
        }
        MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.CONNECT_TO_ESM_EXIT, mPid, mClassNameShort);
    }

    /**
     * This API notifies that ESM is connected.
     * So, application can request to obtain other Extended FW's IBinder by connectToExtendedFw().
     *
     * @param iBinder IBinder of Extended Service Manager.
     */
    private void setEsmBinder(IBinder iBinder) {
        ExtSrvManager.setBinder(iBinder);
        MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.SET_ESMBINDER_CALL_EXT_FW, mPid, mClassNameShort);
        connectToExtendedFw(Const.VEHICLE_POWER_SERVICE);

        MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.CALL_ON_ESM_CONNECTED, mPid, mClassNameShort);
        onEsmConnected();
    }

    /**
     * This API provides function to connect to Extended FW.
     *
     * @param serviceName Name of the service to be connected.
     */
    protected void connectToExtendedFw(final String serviceName) {
        MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.CONNECT_TO_EXTENDED_FW_ENTER, mPid, mClassNameShort, trimClassName(serviceName));
        //parameter check
        if (serviceName == null) {
            MLog.w(FUNCTION_ID, ServiceConnecterLog.LogID.CONNECT_TO_EXTENDED_FW_SERVICE_EXIT, mPid, mClassNameShort);
            return;
        }

        if (mIBinderMap.containsKey(serviceName)) {
            extendedFwConnected(serviceName, mIBinderMap.get(serviceName));
            MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.CONNECT_TO_EXTENDED_FW_BINDER_EXIT, mPid, mClassNameShort);
            return;
        } else {
            new ConnectThread(serviceName).start();
            MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.CONNECT_TO_EXTENDED_FW_THREAD_EXIT, mPid, mClassNameShort);
        }
    }

    /**
     * This class provides function to connect to Extended FW by thread.
     */
    class ConnectThread extends Thread {
        String mServiceName;

        /**
         * connect to Extended FW by thread.
         *
         * @param name Name of the service to be connected.
         */
        public ConnectThread(String name) {
            this.mServiceName = name;
        }

        public void run() {
            while (true) {
                IBinder iBinder = ExtSrvManager.getInstance().getService(mServiceName);
                if (iBinder != null) {
                    mIBinderMap.put(mServiceName, iBinder);
                    extendedFwConnected(mServiceName, iBinder);
                    break;
                }
                MLog.w(FUNCTION_ID, ServiceConnecterLog.LogID.CONNECT_THREAD_IBINDER_NULL, mPid, mClassNameShort);
                try {
                    Thread.sleep(BIND_POLLING_TIME);
                } catch (InterruptedException e) {
                    MLog.e(FUNCTION_ID, ServiceConnecterLog.LogID.THREAD_SLEEP_FATAL_ERROR, mPid, mClassNameShort);
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    /**
     * This API notifies that an Extended FW is connected with its IBinder.
     * So, application can access it after setting the IBinder by setBinder().
     *
     * @param serviceName Name of Extended FW which is connected.
     * @param iBinder     IBinder of Extended FW which is connected.
     */
    private void extendedFwConnected(String serviceName, IBinder iBinder) {

        switch (serviceName) {
            case Const.VEHICLE_POWER_SERVICE:
                VehiclePowerServiceManager.setBinder(iBinder);

                if (mVehiclePowerServiceListener != null) {
                    try {
                        VehiclePowerServiceManager.getInstance()
                                .subscribeApp(mVehiclePowerServiceListener, mClassName);
                        MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.VPS_SUBSCRIBED_APP, mPid, mClassNameShort);
                        mSubscribeToVps = true;
                    } catch (RemoteException e) {
                        MLog.w(FUNCTION_ID, ServiceConnecterLog.LogID.SUBSCRIBE_ERROR, mPid, mClassNameShort);
                    }
                } else {
                    MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.VPS_LISTENER_NULL, mPid, mClassNameShort);
                }
                break;
            default:
                MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.CALL_ON_EXTENDED_FW_CONNECTED, mPid, mClassNameShort, trimClassName(serviceName));
                onExtendedFwConnected(serviceName, iBinder);
                break;
        }
    }

    /**
     * This API notifies that ESM is connected.
     * So, application can request to obtain other Extended FW's IBinder by connectToExtendedFw().
     */
    public abstract void onEsmConnected();

    /**
     * This API notifies that an Extended FW is connected with its IBinder.
     * So, application can access it after setting the IBinder by setBinder().
     *
     * @param serviceName Name of Extended FW which is connected.
     * @param iBinder     IBinder of Extended FW which is connected.
     */
    public abstract void onExtendedFwConnected(String serviceName, IBinder iBinder);

    /**
     * Trim the ClassName
     * @param classname ClassName which needs to be trimmed
     * @return Trimmed ClassName
     */
    private String trimClassName(String classname) {
        if ((classname != null) && (classname.length() > CLASSNAME_LENGTH)) {
            return classname.substring(classname.length() - CLASSNAME_LENGTH);
        } else {
            return classname;
        }
    }

}
