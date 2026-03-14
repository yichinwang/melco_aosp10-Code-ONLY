/**
 * @file        NormalRvcServiceManager.java
 * @brief       NormalRvcServiceManager provides all functionality related to Camera Service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Devaraju B S
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.normalrvc;

import static com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants.TAG;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ICameraSettingsNotificationAidl;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.NormalRvcServiceInterface;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

/**
 * @brief NormalRvcServiceManager provides all functionality related to Camera Service.
 */
public class NormalRvcServiceManager extends ICameraSettingsNotificationAidl.Stub implements
        NormalRvcServiceInterface.IServiceConnectionCallback {

    /**
     * Member variable to hold the static instance of NormalRvcServiceManager.
     */
    private static final NormalRvcServiceManager NORMAL_RVC_SERVICE_MANAGER = new NormalRvcServiceManager();

    /**
     * Member variable to hold the  instance of NormalRvcServiceInterface.
     */
    private NormalRvcServiceInterface mNormalRvcServiceInterface;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Default constructor
     */
    private NormalRvcServiceManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);

    }

    /**
     * @brief Method to get static instance of NormalRvcServiceManager.
     * @return NormalRvcServiceManager : Instance of NormalRvcServiceManager.
     */
    public static NormalRvcServiceManager getInstance() {
        entryLog();
        exitLog();
        return NORMAL_RVC_SERVICE_MANAGER;
    }

    /**
     * @brief Method to notify Delay Status
     * @param status : Boolean
     */
    @Override
    public void notifyDelayStatus(boolean status) throws RemoteException {
        TraceLog.log(Log.INFO, TAG, "notifyDelayStatus value" + status);
    }

    /**
     * @brief Method to notify Guideline Status.
     * @param status : Boolean status
     */
    @Override
    public void notifyGuidelineStatus(boolean status) throws RemoteException {
    }

    /**
     * @brief Method to notify SwingDoor Status.
     * @param status : Boolean status
     */
    @Override
    public void notifySwingDoorStatus(boolean status) throws RemoteException {
    }


    /**
     * @brief Method to get Camera DynamicGrid value .
     * @return int : DynamicGrid value.
     */
    public int getGuidelineStatus() {
        int value = VsmServiceInterfaceConstants.GuidelineStatus.OFF;
        try {
            if (mNormalRvcServiceInterface != null) {
                value = mNormalRvcServiceInterface.getSettingsInterface()
                        .getGuidelineStatus() ? VsmServiceInterfaceConstants.GuidelineStatus
                        .ON : VsmServiceInterfaceConstants.GuidelineStatus.OFF;
                mLoggerInstance.info(IpcServiceManagerConstants.NORMAL_RVC_GUID_LINES_VALUE, value);

            } else {
                mLoggerInstance.debug(IpcServiceManagerConstants.NULL_INTERFACE,
                        "getGuidelineStatus mNormalRvcServiceInterface is null");

            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getGuidelineStatus() RemoteException", e);
            mLoggerInstance.warn(IpcServiceManagerConstants.NORMAL_RVC_GUID_LINES_REMOTE_EXCEPTION, e.getMessage());
        }
        return value;
    }


    /**
     * @brief Bind method of Camera Service.
     * @param context : context of NormalRvcServiceManager
     */
    public void bindNormalRvcService(Context context) {
        mContext = context;
        mNormalRvcServiceInterface = new NormalRvcServiceInterface(context);
        mNormalRvcServiceInterface.setServiceConnectionCallback(this);
        mNormalRvcServiceInterface.bindRvcAppService();
        mLoggerInstance.info(IpcServiceManagerConstants.NORMAL_RVC_BIND_NORMAL_RVC);
    }

    /**
     * @brief On Service connected event of Camera Service.
     * @param name : component name
     * @param service : service of IBinder
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        mLoggerInstance.info(IpcServiceManagerConstants.NORMAL_RVC_ON_SERVICE_CONNECTED);
        if (mNormalRvcServiceInterface != null) {
            mNormalRvcServiceInterface.registerSettingsAsyncConnection(this);
        } else {
            mLoggerInstance.debug(IpcServiceManagerConstants.NULL_INTERFACE,
                    "onServiceConnected mNormalRvcServiceInterface is null");
        }
    }

    /**
     * @brief On Service disconnected event of  Camera Service.
     */
    @Override
    public void onServiceDisconnected(ComponentName name) {
        mLoggerInstance.info(IpcServiceManagerConstants.NORMAL_RVC_ON_SERVICE_DISCONNECTED);
        if (mNormalRvcServiceInterface != null) {
            mNormalRvcServiceInterface.unregisterSettingsAsyncConnection(this);
        }

        if (mContext != null) {
            bindNormalRvcService(mContext);
        }
    }
}
