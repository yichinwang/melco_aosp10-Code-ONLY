/**
 * @file       ApplicationSupportManager.java
 * @brief      ApplicationSupportManager class provide drawer application status.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Abhilash
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.applicationsupport;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.constant.VehicleControlServiceConstants;
import com.mitsubishielectric.ahu.hmi.support.apps.ApplicationSupport;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif Instance for the drawer application updater*/

public class ApplicationSupportManager implements ApplicationSupport.OnInitializedListener,
        IApplicationSupportManager {

    /**
     * Singleton instance of ApplicationSupportManager.
     */
    private static ApplicationSupportManager sApplicationSupportManager;

    /**
     * Status notification details.
     */
    private ApplicationSupport mApplicationSupport;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * @breif Default constructor.
     */
    private ApplicationSupportManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to get singleton instance.
     */
    public static synchronized ApplicationSupportManager getInstance() {
        TraceLog.entryLog();
        if (sApplicationSupportManager == null) {
            synchronized (ApplicationSupportManager.class) {
                if (sApplicationSupportManager == null) {
                    sApplicationSupportManager = new ApplicationSupportManager();
                }
            }
        }
        TraceLog.exitLog();
        return sApplicationSupportManager;
    }

    /**
     * @brief Method to set activity instance.
     * @param context : context instance
     */
    @Override
    public void setContext(Context context) {
        TraceLog.entryLog();
        ApplicationSupport.init(context);
        ApplicationSupport.getInstance(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to enable application.
     * @param appName Application Name.
     */
    @Override
    public void enableApplicationsByName(String appName) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_ENABLE_APPLICATION, appName);
        if (mApplicationSupport != null) {
            mApplicationSupport.setApplicationEnabled(appName, true);
        } else {
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_ENABLE_APPLICATION_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to disable Application.
     * @param appName Application Name.
     */
    @Override
    public void disableApplicationByName(String appName) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_DISABLE_APPLICATION, appName);
        if (mApplicationSupport != null) {
            mApplicationSupport.setApplicationEnabled(appName, false);
        } else {
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_DISABLE_APPLICATION_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * Set Camera Favorite status to Apps
     * @param packageName application package
     * @param isFavorite favorite status
     */
    @Override
    public void setApplicationFavoriteStatus(String packageName, boolean isFavorite) {
        TraceLog.entryLog();
        if (mApplicationSupport != null) {
            TraceLog.log(Log.INFO, VehicleControlServiceConstants.TAG,
                    "setVehicleCameraFavoriteStatus packageName : " + packageName + ", favStatus : " + isFavorite);
            mApplicationSupport.setApplicationFavoriteStatus(packageName, isFavorite);
        } else {
            TraceLog.log(Log.WARN, VehicleControlServiceConstants.TAG,
                    "setApplicationFavoriteStatus mApplicationSupport is null");
        }
        TraceLog.exitLog();
    }

    /**
     * Gets application favorite status
     * @param packageName - application package
     * @return true if camera is favorite
     */
    @Override
    public boolean getApplicationFavoriteStatus(String packageName) {
        TraceLog.entryLog();
        boolean favStatus = false;
        if (mApplicationSupport != null) {
            favStatus = mApplicationSupport.getApplicationFavoriteStatus(packageName);
            TraceLog.log(Log.INFO, VehicleControlServiceConstants.TAG,
                    "getVehicleCameraFavoriteStatus packageName : " + packageName + ", favStatus : " + favStatus);
        } else {
            TraceLog.log(Log.WARN, VehicleControlServiceConstants.TAG,
                    "getApplicationFavoriteStatus mApplicationSupport is null");
        }
        TraceLog.exitLog();
        return favStatus;
    }

    /**
     * @breif Status bar initialization.
     * @param applicationSupport Instance object.
     */
    @Override
    public void onReady(ApplicationSupport applicationSupport) {
        mApplicationSupport = applicationSupport;
    }




}
