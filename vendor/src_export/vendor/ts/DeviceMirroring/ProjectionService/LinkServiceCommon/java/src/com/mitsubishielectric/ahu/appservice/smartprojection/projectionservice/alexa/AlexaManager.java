/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    AlexaManager.java
/// @brief    judge  AlexaApp.
/// @details  judge wheter AlexaApp Installed or not.
/// @version 1.0
/// @author  qiang.guo
/// @date    2022-05-19
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2022-05-19             qiang.guo         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.alexa;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import java.util.Vector;
import java.util.List;
import android.os.RemoteException;
import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceChangeNotify;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAdapterServiceInterface;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaAdapterScreenListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;

public class AlexaManager {
    /**
     * TAG.
     */
    private static final String TAG = "AlexaManager";
    private static final String ALEXA_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.appservice.alexaadapterservice";
    private static final String ALEXA_SERVICE_NAME
            = "com.mitsubishielectric.ahu.appservice.alexaadapterservice.AlexaAdapterService";
    private static final int ALEXAADAPTER_START = 1;
    private static final int VPS_BIND = 2;
    private static final long RETRY_TIME = 100L;

    /**
     * Singleton instance of AlexaManager.
     */
    private static AlexaManager sInstance;
    /**
     * Variable for keeping application context
     */
    private Context mContext;
    private VehiclePowerServiceManager mVehiclePowerServiceManager;
    private IAlexaAdapterServiceInterface mIAlexaAdapterServiceInterface;
    private List<ResourceChangeNotify> mResourceChangeNotifyList
            = new Vector<ResourceChangeNotify>();
    private byte[] mLock = new byte[0];
    /**
     * Member variable to store Alexa app installed status.
     */
    private boolean mIsAlexaAppInstalled = false;

    /**
     * @return AlexaManager : Instance of AlexaManager.
     * @brief Method to get static instance of AlexaManager.
     */
    public static synchronized AlexaManager getInstance() {
        if (sInstance == null) {
            sInstance = new AlexaManager();
        }
        return sInstance;
    }

    /**
     * @param context : Application context
     * @brief Method to initialize AlexaManager
     */
    public void init(Context context) {
        mContext = context;
        LogUtil.info(TAG, "AlexaManager init");
        mIsAlexaAppInstalled = isAlexaAppInstalled();
        AppRestoreManager.getInstance().init(mContext, mRestoreCallback);
        if (mIsAlexaAppInstalled) {
            checkAlexAdapter();
        }
    }

    /**
     * Method to deinit AlexaManager.
     */
    public void deinit() {
        LogUtil.info(TAG, "deinit");
        if (mIsAlexaAppInstalled) {
            unbindAlexaService();
            if (mVehiclePowerServiceManager != null) {
                try {
                    mVehiclePowerServiceManager.unsubscribe(
                            mIVehiclePowerServiceListener, ALEXA_SERVICE_NAME);
                } catch (RemoteException exception) {
                    LogUtil.error(TAG, "deinit exception: " + exception);
                }
            }
            mVehiclePowerServiceManager = null;
        }
    }

    /**
     * Variable to store the instance of IRestoreCallback.
     */
    private final AppRestoreManager.IRestoreCallback mRestoreCallback = status -> {
        LogUtil.info(TAG, "AlexaManager mRestoreCallback status: " + status);
            boolean installedStatus = isAlexaAppInstalled();
            mIsAlexaAppInstalled = installedStatus;
    };

    /**
     * @return true if alexa application is installed.
     * @brief Method to check if alexa application is installed.
     */
    private boolean isAlexaAppInstalled() {
        boolean isAlexaAppInstalled;
        isAlexaAppInstalled = isAppInstalled(Constants.ALEXA_APP_PACKAGE_NAME)
                || isAppInstalled(Constants.TEST_ALEXA_APP_PACKAGE_NAME);
        LogUtil.info(TAG, "AlexaManager isAlexaAppInstalled : " + isAlexaAppInstalled);
        return isAlexaAppInstalled;
    }

    /**
     * @param packageName : package name.
     * @return true if package name exists else false.
     * @brief Method to check application for the given package exists or not.
     */
    private boolean isAppInstalled(String packageName) {
        boolean isAppInstalled = false;
        try {
            if (mContext != null && packageName != null && !packageName.isEmpty()){
                PackageManager packageManager = mContext.getPackageManager();
                PackageInfo info = packageManager.getPackageInfo(packageName, 0);
                isAppInstalled = info != null;
                LogUtil.info(TAG, "AlexaManager isAppInstalled packageName : " + packageName + " info : " + info);
            }
        } catch (PackageManager.NameNotFoundException e) {
            isAppInstalled = false;
        }
        return isAppInstalled;
    }

    /**
     * Check the AlexaApp Installed  state.
     *
     * @return true installed, false not installed.
     */
    public boolean IsAlexaAppInstalled() {
        return mIsAlexaAppInstalled;
    }

    /**
     * Check whether AlexaAdapter has been awakened.
     */
    private void checkAlexAdapter() {
        IBinder binder = null;
        try {
            binder = ExtSrvManager.getInstance().getService(Const.VEHICLE_POWER_SERVICE);
        } catch (Exception exception) {
            LogUtil.info(TAG, "checkAlexAdapter getService exception:" + exception);
        }
        LogUtil.info(TAG, "checkAlexAdapter VPSBinder: " + binder);
        if (binder == null) {
            mHandler.sendEmptyMessageDelayed(VPS_BIND, RETRY_TIME);
        } else {
            VehiclePowerServiceManager.setBinder(binder);
            mVehiclePowerServiceManager = VehiclePowerServiceManager.getInstance();
            if (mVehiclePowerServiceManager != null) {
                try {
                    if (mVehiclePowerServiceManager.isServiceStarted(ALEXA_SERVICE_NAME)) {
                        if (mHandler != null) {
                            mHandler.sendEmptyMessage(ALEXAADAPTER_START);
                        }
                    } else {
                        LogUtil.info(TAG, "checkAlexAdapter subscribeApp");
                        mVehiclePowerServiceManager.subscribeApp(mIVehiclePowerServiceListener,
                                ALEXA_SERVICE_NAME);
                    }
                } catch (Exception exception) {
                    LogUtil.error(TAG, "checkAlexAdapter exception: " + exception);
                }
            }
        }
    }

    /**
     * Bind AlexaService.
     */
    private void bindAlexaService() {
        if (mContext == null) {
            return;
        }
        LogUtil.info(TAG, "bindAlexaService mAlexaAdapterServiceInterface is null: "
                + (mIAlexaAdapterServiceInterface == null));
        Intent intent = new Intent();
        intent.setClassName(ALEXA_PACKAGE_NAME, ALEXA_SERVICE_NAME);
        try {
            boolean ret = mContext.bindService(intent, mServiceConnection,
                    Context.BIND_AUTO_CREATE);
            if (!ret) {
                LogUtil.error(TAG, "bindAlexaService system cannot find service: "
                        + ALEXA_SERVICE_NAME);
                unbindAlexaService();
            }
        } catch (SecurityException exception) {
            LogUtil.error(TAG, "bindAlexaService exception: " + exception);
            unbindAlexaService();
        }
    }

    /**
     * Unbind AlexaService.
     */
    private void unbindAlexaService() {
        LogUtil.info(TAG, "unbindAlexaService");
        if (mContext != null) {
            mContext.unbindService(mServiceConnection);
        }
    }

    /**
     * Subscribe to Alexa monitoring.
     */
    private void subscribeAlexaAdapterScreenListener() {
        LogUtil.info(TAG, "subscribeAlexaAdapterScreenListener");
        try {
            mIAlexaAdapterServiceInterface.subscribeAlexaAdapterScreenListener(
                    mIAlexaAdapterScreenListener);
        } catch (RemoteException ex) {
            ex.printStackTrace();
        }
    }

    /**
     * Notify projection application that Alexa display card status has changed.
     * @param status display card status.
     */
    public void alexaDisplayCardStatusChangedTo(boolean status) {
        LogUtil.info(TAG, "alexaDisplayCardStatusChangedTo status = " + status);
        synchronized (mLock) {
            if (mResourceChangeNotifyList != null && mResourceChangeNotifyList.size() > 0) {
                for (int i = mResourceChangeNotifyList.size() - 1; i >= 0; i--) {
                    mResourceChangeNotifyList.get(i)
                            .alexaDisplayCardStatusChangedTo(status);
                }
            }
        }
    }

    /**
     * Register notification for projection application.
     *
     * @param notify
     *         notification sent to projection application.
     */
    public void registerResourceNotify(ResourceChangeNotify notify) {
        synchronized (mLock) {
            if (mResourceChangeNotifyList != null && notify != null) {
                mResourceChangeNotifyList.add(notify);
            }
        }
    }

    /**
     * Unregister notification for projection application.
     *
     * @param notify
     *         notification sent to projection application.
     */
    public void unregisterResourceNotify(ResourceChangeNotify notify) {
        synchronized (mLock) {
            if (mResourceChangeNotifyList != null && notify != null && mResourceChangeNotifyList
                    .contains(notify)) {
                mResourceChangeNotifyList.remove(notify);
            }
        }
    }

    private Handler mHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            LogUtil.info(TAG, "mHandler handleMessage: " + msg.what);
            switch (msg.what) {
                case ALEXAADAPTER_START:
                    bindAlexaService();
                    break;
                case VPS_BIND:
                    checkAlexAdapter();
                    break;
                default:
                    break;
            }
        }
    };

    private IAlexaAdapterScreenListener.Stub mIAlexaAdapterScreenListener =
        new IAlexaAdapterScreenListener.Stub() {
            @Override
            public void onDisplayCardStatusChanged(boolean status) throws RemoteException {
                alexaDisplayCardStatusChangedTo(status);
            }
        };

    private ServiceConnection mServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            mIAlexaAdapterServiceInterface = IAlexaAdapterServiceInterface
                    .Stub.asInterface(service);
            LogUtil.info(TAG, "onServiceConnected mAlexaAdapterServiceInterface is null: "
                    + (mIAlexaAdapterServiceInterface == null));
            if (mIAlexaAdapterServiceInterface != null) {
                subscribeAlexaAdapterScreenListener();
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            LogUtil.info(TAG, "onServiceDisconnected");
            mIAlexaAdapterServiceInterface = null;
        }
    };

    /**
     * request alexa music.
     *
     */
    public void changeAudioSource() {
        try {
            if (mIAlexaAdapterServiceInterface != null) {
                mIAlexaAdapterServiceInterface.changeAudioSource();
            }
        } catch (RemoteException ex) {
            ex.printStackTrace();
        }
    }

    private IVehiclePowerServiceListener.Stub mIVehiclePowerServiceListener =
        new IVehiclePowerServiceListener.Stub() {
            @Override
            public void onAppStart() throws RemoteException {
                LogUtil.info(TAG, "Handler --- onAlexaAdapterStart! ");
                if (mHandler != null) {
                    mHandler.sendEmptyMessage(ALEXAADAPTER_START);
                }
            }

            @Override
            public void onAppRestart() throws RemoteException {
                LogUtil.info(TAG, "Handler --- onAlexaAdapterRestart! ");
            }

            @Override
            public void onAppStop() throws RemoteException {
                LogUtil.info(TAG, "Handler --- onAlexaAdapterStop! ");
            }

            @Override
            public void onAppResume() throws RemoteException {
                LogUtil.info(TAG, "Handler --- onAlexaAdapterResume! ");
            }
        };
}
