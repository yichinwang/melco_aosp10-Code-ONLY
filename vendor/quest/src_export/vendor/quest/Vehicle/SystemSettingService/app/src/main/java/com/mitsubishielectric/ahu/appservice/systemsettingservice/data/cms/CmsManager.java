/**
 * @file CmsManager.java
 * @brief CmsManager provides all functionality related to ConnectionManagementService.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author ViveK V T
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cms;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceLogId;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief CmsManager provides all functionality related to ConnectionManagementService.
 */
public class CmsManager implements ICmsManager {

    /**
     * Member variable to hold the static instance of CmsManager.
     */
    private static final CmsManager CMS_MANAGER = new CmsManager();

    /**
     * Member variable to hold the instance of application context.
     */
    Context mContext;

    /**
     * Method to get Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Default constructor
     */
    private CmsManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to get static instance of CmsManager.
     * @return CmsManager : Instance of CmsManager.
     */
    public static CmsManager getInstance() {
        entryLog();
        exitLog();
        return CMS_MANAGER;
    }

    /**
     * @brief Method to set application context.
     * @param context : instance of Context
     */
    @Override
    public void setContext(Context context) {
        this.mContext = context;
    }

    /**
     * @brief Method to set binder of Cms.
     * @param service : Binder instance of Cms.
     */
    @Override
    public void setCmsBinder(IBinder service) {
        TraceLog.entryLog();
        if (service != null) {
            ConnectionManagementServiceManager.setBinder(service);
        } else {
            mLogUtility.warn(SystemSettingServiceLogId.CMS_MANAGER_BINDER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reset WifiPasswordProjection.
     * @param iConnectionManagementServiceCallback : instance of IConnectionManagementServiceCallback.
     */
    @Override
    public void resetWifiPasswordForProjection(
            IConnectionManagementServiceCallback iConnectionManagementServiceCallback) {

        TraceLog.entryLog();
        if (iConnectionManagementServiceCallback != null) {
            if (ConnectionManagementServiceManager.getInstance() != null) {
                ConnectionManagementServiceManager.getInstance()
                        .resetWifiPasswordForProjection(iConnectionManagementServiceCallback);
            } else {
                TraceLog.log(SystemSettingServiceConstant.TAG,
                        "ConnectionManagementServiceManager.getInstance is null");
                mLogUtility.warn(SystemSettingServiceLogId.CMS_MANAGER_CONNECTION_MANAGER_INSTANCE_NULL);

            }
        } else {
            TraceLog.log(SystemSettingServiceConstant.TAG,
                    "IConnectionManagementServiceCallback is null ");
            mLogUtility.warn(SystemSettingServiceLogId.CMS_MANAGER_CONNECTION_MANAGER_CALLBACK_NULL);

        }
        TraceLog.exitLog();
    }

}
