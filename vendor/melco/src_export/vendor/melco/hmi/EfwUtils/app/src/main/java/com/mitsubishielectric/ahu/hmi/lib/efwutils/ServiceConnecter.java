/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.lib.efwutils;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceConnectionLog;
import java.util.HashMap;
import java.util.Map;

import static com.mitsubishielectric.ahu.hmi.lib.efwutils.ServiceConnecterLog.FUNCTION_ID;

public abstract class ServiceConnecter {

    private final Context mContext;
    private final int mPid;
    private final Map<String, IBinder> mIBinderMap = new HashMap<>();
    private Intent mExtendedFwRebootIntent;
    private static final int BIND_POLLING_TIME = 500;
    private static final int CLASSNAME_LENGTH = 20;
    private boolean mEsmDisconnect = true;
    private ServiceConnection mServiceConnection;

    // Log object.
    private final ServiceConnectionLog mServiceConnectionLog;

    /**
     * Constructor.
     *
     * @param context   Context
     */
    public ServiceConnecter(Context context) {
        this.mContext = context;
        this.mPid = android.os.Process.myPid();
        MLog.initialize(FUNCTION_ID, ServiceConnecterLog.logMessageFormats);
        String className = getClass().getName();
        this.mServiceConnectionLog = new ServiceConnectionLog(FUNCTION_ID, className);
    }

    /**
     * Broadcast Receiver for ESM reboot.
     */
    private final BroadcastReceiver mEsmBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.BROADCAST_ONRECEIVE, mPid);
            if (intent == null) {
                MLog.w(FUNCTION_ID, ServiceConnecterLog.LogID.BROADCAST_ONRECEIVE_INTENT_NULL, mPid);
                return;
            }
            if (intent.hasExtra(Const.ESM_SERVICE)) {
                try {
                    MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.ESM_REBOOT, mPid);
                    ExtSrvManager.setBinder(intent.getExtras().getBinder(Const.ESM_SERVICE));
                } catch (NullPointerException e) {
                     MLog.w(FUNCTION_ID, ServiceConnecterLog.LogID.ONRECEIVE_SETBINDER_ERROR, mPid);
                }
            } else {
                mExtendedFwRebootIntent = intent;

                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        for (String key : mIBinderMap.keySet()) {
                            try {
                                IBinder iBinder = mExtendedFwRebootIntent.getExtras().getBinder(key);
                                MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.EFW_REBOOT, mPid, trimClassName(key));
                                if (iBinder != null) {
                                    mIBinderMap.put(key, iBinder);
                                    extendedFwConnected(key, iBinder);
                                }
                                else{
                                    MLog.w(FUNCTION_ID, ServiceConnecterLog.LogID.BROADCAST_ONRECEIVE_IBINDER_NULL, mPid);
                                }
                            } catch (NullPointerException e) {
                                MLog.w(FUNCTION_ID, ServiceConnecterLog.LogID.ONRECEIVE_SETBINDER_ERROR, mPid);
                            }
                        }
                    }
                }).start();
            }
            MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.BROADCAST_ONRECEIVE_EXIT, mPid);
        }
    };

    /**
     * This API register ESM Broadcast Receiver for reboot.
     */
    public void registerEsmBroadcastReceiver() {
        MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.REG_ESM_BROADCASTRECEIVER_ENTER, mPid);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        intentFilter.addAction(Const.ESM_REBOOT_ACTION_INTENT);
        mContext.registerReceiver(mEsmBroadcastReceiver, intentFilter, Const.ACCESS_MELCO_SERVICES, null);
        MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.REG_ESM_BROADCASTRECEIVER_EXIT, mPid);
    }

    /**
     * This API disconnect Service.
     */
    public void disconnect() {
        MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.DISCONNECT_ENTER, mPid);
        mContext.unregisterReceiver(mEsmBroadcastReceiver);
        mContext.unbindService(mServiceConnection);
        mIBinderMap.clear();
        mEsmDisconnect = true;
        MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.DISCONNECT_EXIT, mPid);
    }

    /**
     * This API provides wrapper function to connect to ESM in onStartCommand().
     *
     */
    public synchronized void connectToEsm() {
        MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.CONNECT_TO_ESM_ENTER, mPid);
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
            Intent esmIntent = new Intent();
            esmIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
            mContext.bindService(esmIntent, mServiceConnection, Context.BIND_AUTO_CREATE);

            mEsmDisconnect = false;
        }
        MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.CONNECT_TO_ESM_EXIT, mPid);
    }

    /**
     * This API notifies that ESM is connected.
     * So, application can request to obtainEFW_REBOOT other Extended FW's IBinder by connectToExtendedFw().
     * @param iBinder IBinder of Extended Service Manager.
     */
    private void setEsmBinder(IBinder iBinder) {
        ExtSrvManager.setBinder(iBinder);

        MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.CALL_ON_ESM_CONNECTED, mPid);
        onEsmConnected();
    }

    /**
     * This API provides function to connect to Extended FW.
     *
     * @param serviceName Name of the service to be connected.
     */
    protected void connectToExtendedFw(final String serviceName) {
        MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.CONNECT_TO_EXTENDED_FW_ENTER, mPid, trimClassName(serviceName));
        //parameter check
        if (serviceName == null) {
            MLog.w(FUNCTION_ID, ServiceConnecterLog.LogID.CONNECT_TO_EXTENDED_FW_SERVICE_EXIT, mPid);
            return;
        }

        if (mIBinderMap.containsKey(serviceName)) {
            extendedFwConnected(serviceName, mIBinderMap.get(serviceName));
            MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.CONNECT_TO_EXTENDED_FW_BINDER_EXIT, mPid);
            return;
        } else {
            new ConnectThread(serviceName).start();
            MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.CONNECT_TO_EXTENDED_FW_THREAD_EXIT, mPid);
        }
    }

    /**
     * This class provides function to connect to Extended FW by thread.
     *
     */
    class ConnectThread extends Thread {
        final String mServiceName;

        /**
         * connect to Extended FW by thread.
         * @param name Name of the service to be connected.
         */
        public ConnectThread(String name) {
            this.mServiceName = name;
        }

        @Override
        public void run() {
            while (true) {
                IBinder iBinder = ExtSrvManager.getInstance().getService(mServiceName);
                if (iBinder != null) {
                    mIBinderMap.put(mServiceName, iBinder);
                    extendedFwConnected(mServiceName, iBinder);
                    break;
                }
                MLog.w(FUNCTION_ID, ServiceConnecterLog.LogID.CONNECT_THREAD_IBINDER_NULL, mPid);
                try {
                    Thread.sleep(BIND_POLLING_TIME);
                } catch (InterruptedException e) {
                    MLog.e(FUNCTION_ID, ServiceConnecterLog.LogID.THREAD_SLEEP_FATAL_ERROR, mPid);
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    /**
     * This API notifies that an Extended FW is connected with its IBinder.
     * So, application can access it after setting the IBinder by setBinder().
     * @param serviceName Name of Extended FW which is connected.
     * @param iBinder IBinder of Extended FW which is connected.
     */
    private void extendedFwConnected(String serviceName, IBinder iBinder) {
        MLog.i(FUNCTION_ID, ServiceConnecterLog.LogID.CALL_ON_EXTENDED_FW_CONNECTED, mPid, trimClassName(serviceName));
        onExtendedFwConnected(serviceName, iBinder);
    }

    /**
     * This API notifies that ESM is connected.
     * So, application can request to obtain other Extended FW's IBinder by connectToExtendedFw().
     */
    public abstract void onEsmConnected();

    /**
     * This API notifies that an Extended FW is connected with its IBinder.
     * So, application can access it after setting the IBinder by setBinder().
     * @param serviceName Name of Extended FW which is connected.
     * @param iBinder IBinder of Extended FW which is connected.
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
