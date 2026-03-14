/**
 * @file        TbmServiceManager.java
 * @brief       TbmServiceManager provides all functionality related to TBM Service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Devaraju B S
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.tbm;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ITbmService;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief TbmServiceManager provides all functionality related to TBM Service.
 */
public class TbmServiceManager {

    /**
     * Member variable to hold the static instance of TbmServiceManager.
     */
    private static TbmServiceManager sTbmServiceManager;

    /**
     * Member variable to hold the static instance of Context.
     */
    private Context mContext;

    /**
     * Member variable to hold the static instance of ITbmService.
     */
    private ITbmService mITbmService;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * @brief Interface implementation for registerCallback,
     *        unRegisterCallback and registerSyncConnection.
     */
    private ServiceConnection mSyncConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            mITbmService = ITbmService.Stub.asInterface(iBinder);
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            mITbmService = null;
            if (mContext != null) {
                bindService(mContext);
            }
        }
    };

    /**
     * Default constructor
     */
    private TbmServiceManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to get static instance of TbmServiceManager.
     * @return TbmServiceManager : Instance of TbmServiceManager.
     */
    public static TbmServiceManager getInstance() {
        if (sTbmServiceManager == null) {
            sTbmServiceManager = new TbmServiceManager();
        }
        return sTbmServiceManager;
    }

    /**
     * @brief Method to Bind with vehicle service through intent.
     * @param context : Context type.
     */
    public void bindService(Context context) {

        mContext = context;
        if (mITbmService == null) {
            Intent serviceIntent = new Intent()
                    .setComponent(new ComponentName(
                            Const.TBM_PACKAGE,
                            Const.TBM_SERVICE));
            serviceIntent.putExtra(IpcServiceManagerConstants.BINDER_TYPE,
                    IpcServiceManagerConstants.DEFAULT_INT_VALUE);
            if (context.bindService(serviceIntent, mSyncConnection, Context
                    .BIND_AUTO_CREATE)) {
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_TBM_SERVICE_BIND_SUCCESS);
            } else {
                mLoggerInstance.warn(IpcServiceManagerConstants.IPC_MANAGER_TBM_SERVICE_BIND_FAILED);
            }
        }

    }

    /**
     * @brief Method to get wifi status.
     * @return  int : WIFI status.
     */
    public int getWiFiStatus() {
        int retValue = 0;
        if (mITbmService != null) {
            try {
                EWifiStatus eWifiStatus = mITbmService.getWiFiSts();
                if (eWifiStatus == EWifiStatus.WIFI_STS_ON) {
                    mLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_TBM_SERVICE_WIFI_STS_ON);
                    retValue = 1;
                } else {
                    mLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_TBM_SERVICE_WIFI_STS_OFF);
                    retValue = 0;
                }
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        } else {
            mLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_TBM_SERVICE_INSTANCE_NULL);
        }
        return retValue;
    }

}
