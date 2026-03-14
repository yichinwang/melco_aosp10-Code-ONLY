///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    IpodIapService.java
/// @brief   The iPod iAp service
/// @details The iPod iAp service for IpodIapPlayer,IpodIapManager.
/// @version 1.0
/// @author  haifeng-zhang
/// @date    2018-06-21
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-21                    haifeng-zhang                          Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.ipod.service;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.Handler;
import android.os.Message;
import android.os.Process;
import android.content.ServiceConnection;
import android.content.ComponentName;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.IpodIapConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.CommonUtil;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;

/**
 * The Service for sdk bind and return binger.
 */
public class IpodIapService extends Service {

    private static final String TAG = IpodIapService.class.getSimpleName();
    private static final String ACTION_IPOD_IAP
        = "com.mitsubishielectric.ahu.appservice.smartprojection.action.IpodIap";
    private static final String ESM_SERVICE = Const.ESM_SERVICE;
    private static final String VEHICLE_POWER_SERVICE = Const.VEHICLE_POWER_SERVICE;
    private static final String RECEIVER_PERMISSION = "com.mitsubishielectric.ahu.fw"
            + ".ACCESS_MELCO_SERVICES";
    private static final String REBOOT_INTENT_ACTION = "com.mitsubishielectric.ahu.fw"
            + ".ExtSrvMngService.ExtSrvMngServiceReboot";
    private static final int NOTIFY_SERVICE_START_COMPLETE = 1;
    private static final int NOTIFY_ON_APP_START = 2;
    private static final int NOTIFY_ON_APP_STOP = 3;
    private static final int NOTIFY_ON_APP_RESTART = 4;
    private static final int NOTIFY_ON_APP_RESUME = 5;
    private IpodIapPlayer mIpodIapPlayer;
    private Context mContext;
    private boolean mIsServiceStartFlg = false;
    private static final int RETRY_TIME = 100;
    private boolean mIsIpodServiceIntialized = false;

    /**
     * VehiclePowerServiceManager is wrapper class of VehiclePowerService..
     */
    private VehiclePowerServiceManager mVehiclePowerServiceManager = null;

    private final BroadcastReceiver mExtSrvMgnBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            try {
                ExtSrvManager.setBinder(intent.getBundleExtra(ESM_SERVICE).getBinder(ESM_SERVICE));
                ExtSrvManager.getInstance()
                        .addService(IpodIapConst.IPOD_SERVICE_NAME, mIpodIapPlayer);
                LogUtil.info(TAG, "onReceive ExtSrvManager addService finish");
            } catch (RuntimeException ex) {
                LogUtil.error(TAG, "onReceive()", ex);
            }
        }
    };

    private Handler mHandler = new Handler() {

        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case NOTIFY_SERVICE_START_COMPLETE:
                    initVehiclePowerServiceManager();
                    break;
                case NOTIFY_ON_APP_START:
                    IpodIapService.this.onAppStart();
                    break;
                case NOTIFY_ON_APP_RESTART:
                    IpodIapService.this.onAppRestart();
                    break;
                case NOTIFY_ON_APP_RESUME:
                    IpodIapService.this.onAppResume();
                    break;
                case NOTIFY_ON_APP_STOP:
                    onAppStop();
                    break;
                default:
                    break;
            }
        }

    };

    /**
     * Receive APP_STOP notification. Release the resources of SmartProjection.
     */
    private void onAppStop() {
        LogUtil.info(TAG, "VehiclePowerServiceManager onAppStop ! ");
        try {
            //  todo for change VehiclePowerServiceManager func
            mVehiclePowerServiceManager.stopCompleteApp(DeviceMirrorConst.IPOD_SERVICE_NAME);
            LogUtil.info(TAG, "VehiclePowerServiceManager stopProcessingComplete : "
                    + DeviceMirrorConst.IPOD_SERVICE_NAME);
        } catch (Exception re) {
            LogUtil.error(TAG, "VehiclePowerServiceManager RemoteException : " + re);
        }
    }

    /**
     * Receive APP_START_COLDBOOT notification. Send a start notification to the
     * VehiclePowerServiceManager and initialize the launch of SmartProjection.
     */
    private void onAppStart() {
        LogUtil.info(TAG, "VehiclePowerServiceManager onAppStart ! ");
        try {
            //  todo for change VehiclePowerServiceManager func
            mVehiclePowerServiceManager
                    .startComplete(DeviceMirrorConst.IPOD_SERVICE_NAME);
            LogUtil.info(TAG, "VehiclePowerServiceManager startComplete : "
                    + DeviceMirrorConst.IPOD_SERVICE_NAME);
        } catch (Exception re) {
            LogUtil.error(TAG, "VehiclePowerServiceManager RemoteException : " + re);
        }
    }

    /**
     * Receive APP_RESTART notification. Send a start notification to the
     * VehiclePowerServiceManager and initialize the launch of SmartProjection.
     */
    private void onAppRestart() {
        LogUtil.info(TAG, "VehiclePowerServiceManager onAppRestart ! ");
        try {
            //  todo for change VehiclePowerServiceManager func
            mVehiclePowerServiceManager
                    .restartCompleteApp(DeviceMirrorConst.IPOD_SERVICE_NAME);
            LogUtil.info(TAG, "VehiclePowerServiceManager restartCompleteApp : "
                    + DeviceMirrorConst.IPOD_SERVICE_NAME);
        } catch (Exception re) {
            LogUtil.error(TAG, "VehiclePowerServiceManager RemoteException : " + re);
        }
    }

    /**
     * Receive APP_RESUME notification. Send a start notification to the
     * VehiclePowerServiceManager and initialize the launch of SmartProjection.
     */
    private void onAppResume() {
        LogUtil.info(TAG, "VehiclePowerServiceManager onAppResume ! ");
        try {
            //  todo for change VehiclePowerServiceManager func
            mVehiclePowerServiceManager
                    .resumeCompleteApp(DeviceMirrorConst.IPOD_SERVICE_NAME);
            LogUtil.info(TAG, "VehiclePowerServiceManager resumeCompleteApp : "
                    + DeviceMirrorConst.IPOD_SERVICE_NAME);
        } catch (Exception re) {
            LogUtil.error(TAG, "VehiclePowerServiceManager RemoteException : " + re);
        }
    }

    /**
     * The listener for the VehiclePowerServiceManager, because the methods are
     * oneway, you need to use Handle to send messages, not to block threads.
     */
    private IVehiclePowerServiceListener.Stub mIVehiclePowerServiceListener
            = new IVehiclePowerServiceListener.Stub() {

                @Override
                public void onAppStart() throws RemoteException {
                    mHandler.sendEmptyMessage(NOTIFY_ON_APP_START);
                }

                @Override
                public void onAppRestart() throws RemoteException {
                    mHandler.sendEmptyMessage(NOTIFY_ON_APP_RESTART);
                }

                @Override
                public void onAppStop() throws RemoteException {
                    mHandler.sendEmptyMessage(NOTIFY_ON_APP_STOP);
                }

                @Override
                public void onAppResume() throws RemoteException {
                    mHandler.sendEmptyMessage(NOTIFY_ON_APP_RESUME);
                }
            };

    private void initVehiclePowerServiceManager() {
        if (!mIsServiceStartFlg) {
            IBinder binder = ExtSrvManager.getInstance().getService(VEHICLE_POWER_SERVICE);
            LogUtil.info(TAG, "VehiclePowerServiceManager iBinder : " + binder);
            if (binder != null) {
                VehiclePowerServiceManager.setBinder(binder);
                mVehiclePowerServiceManager = VehiclePowerServiceManager.getInstance();
                try {
                    //  todo for change VehiclePowerServiceManager func
                    mVehiclePowerServiceManager.subscribeApp(
                        mIVehiclePowerServiceListener, DeviceMirrorConst.IPOD_SERVICE_NAME);
                } catch (Exception re) {
                    LogUtil.error(TAG, "VehiclePowerServiceManager RemoteException : " + re);
                }
                mIsServiceStartFlg = true;
            } else {
                mHandler.sendEmptyMessageDelayed(NOTIFY_SERVICE_START_COMPLETE, RETRY_TIME);
            }
        }
    }

    @Override
    public void onCreate() {
        LogUtil.info(TAG, "lifecycle---onCreate");
        mIsServiceStartFlg = false;
        mIsIpodServiceIntialized = false;
        mContext = getApplicationContext();
        mIpodIapPlayer = IpodIapPlayer.getInstance(mContext);
        initReceiver();
        super.onCreate();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        LogUtil.info(TAG, "onStartCommand() mIsIpodServiceIntialized:" + mIsIpodServiceIntialized);
        if (!mIsIpodServiceIntialized) {
            mIsIpodServiceIntialized = true;
            onServiceStart(intent);
        }
        int result = super.onStartCommand(intent, flags, startId);
        LogUtil.info(TAG, "onStartCommand flags : " + flags + " startId : " + startId
                + " result : " + result);
        return START_STICKY;
    }

    private void onServiceStart(Intent intent) {
        if (intent != null) {
            try {
                IBinder esmBinder = intent.getExtras().getBinder(ESM_SERVICE);
                setupExternalServices(esmBinder);
            } catch (RuntimeException ex) {
                LogUtil.error(TAG, "onStartCommand()", ex);
            }
        } else {
            ServiceConnection connection = new ServiceConnection() {
                @Override
                public void onServiceConnected(ComponentName name, IBinder service) {
                    setupExternalServices(service);
                    sendRestartIntent();
                }

                @Override
                public void onServiceDisconnected(ComponentName name) {

                }
            };
            try {
                intent = CommonUtil.buildExplicitIntentForEsm();
                boolean result = bindService(intent, connection, Context.BIND_AUTO_CREATE);
                LogUtil.info(TAG, "Esm explicit bindService return " + result);
            } catch (Exception ex) {
                LogUtil.error(TAG, "Esm bind failed!", ex);
            }
        }
    }

    private void setupExternalServices(IBinder esmBinder) {
        try {
            ExtSrvManager.setBinder(esmBinder);
            LogUtil.info(TAG, "ExtSrvManager.getInstance().addService(TAG, mLinkCommandBinder);");
        } catch (RuntimeException ex) {
            LogUtil.error(TAG, "onStartCommand()", ex);
        }
        initVehiclePowerServiceManager();
        // mHandler.sendEmptyMessage(NOTIFY_SERVICE_START_COMPLETE);
    }

    @Override
    public IBinder onBind(Intent intent) {
        LogUtil.info(TAG, "lifecycle---onBind---intent : " + intent.getAction()
            + " mIsIpodServiceIntialized:" + mIsIpodServiceIntialized);
        if (!mIsIpodServiceIntialized) {
            mIsIpodServiceIntialized = true;
            onServiceStart(null);
        }
        String action = intent.getAction();
        if (ACTION_IPOD_IAP.equals(action)) {
            return mIpodIapPlayer;
        }
        return null;
    }

    @Override
    public boolean onUnbind(Intent intent) {
        LogUtil.info(TAG, "lifecycle---onUnbind---intent : " + intent.getAction());
        return super.onUnbind(intent);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mIpodIapPlayer.quitThread();
        LogUtil.info(TAG, "lifecycle---onDestroy");
    }

    private void initReceiver() {
        LogUtil.info(TAG, "initReceiver");

        IntentFilter intentFilter = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mExtSrvMgnBroadcastReceiver, intentFilter,
                Const.ACCESS_MELCO_SERVICES, null);
    }

    private void sendRestartIntent() {
        LogUtil.info(TAG, "IpodIapService sendRestartIntent");
        Intent sendIntent = new Intent();
        sendIntent.setAction(DeviceMirrorConst.IPOD_SERVICE_RESTART_ACTION);
        sendBroadcastAsUser(sendIntent, Process.myUserHandle(), Const.ACCESS_MELCO_SERVICES);
    }
}
