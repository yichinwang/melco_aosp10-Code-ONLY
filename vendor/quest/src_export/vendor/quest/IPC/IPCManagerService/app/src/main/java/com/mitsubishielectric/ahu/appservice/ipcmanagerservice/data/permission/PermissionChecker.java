/**
 * @file       PermissionChecker.java
 * @brief      PermissionChecker contains functionality to provide permission availability.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Akshay K B
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.permission;

import android.app.Application;
import android.content.Context;
import android.content.pm.PackageManager;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief Class to provide permission check functionality.
 */
public class PermissionChecker {

    /**
     * Instance variable which holds object of PermissionChecker.
     */
    private static PermissionChecker sPermissionChecker = null;

    /**
     * Variable to hold context value.
     */
    private Context mContext;

    /**
     * Variable to hold Application value.
     */
    private Application mApplication;

    /**
     * Variable to hold object of LogUtility.
     */
    private final LogUtility mLogUtility;

    /**
     * @brief Private constructor for making it singleton class
     */
    private PermissionChecker() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
    }

    /**
     * @brief Public method to get object of this singleton class.
     * @return PermissionChecker: Singleton object.
     */
    public static PermissionChecker getInstance() {
        if (sPermissionChecker == null) {
            sPermissionChecker = new PermissionChecker();
        }
        return sPermissionChecker;
    }



    /**
     * @brief To set Context to variable mContext for checking permission.
     * @param mContext Context of service.
     */
    public void setContext(Context mContext) {
        this.mContext = mContext;
    }

    /**
     * @brief To set application to variable mApplication for checking permission.
     * @param mApplication Application value from service.
     */
    public void setApplication(Application mApplication) {
        this.mApplication = mApplication;
    }

    /**
     * @brief To check if the Time and date permission is enabled.
     * @param callingUid Calling UID of application who calls api.
     * @return boolean True if permission is enabled.
     */
    public boolean getIsTimeAndDatePermissionAvailable(int callingUid) {
        return checkPermission(mApplication, getPackage(callingUid));

    }

    /**
     * @brief To get package name from calling UID.
     * @param callingUid UID of application who calls api.
     * @return String Package name of application who calls api.
     */
    private String getPackage(int callingUid) {
        String[] packages = mContext.getPackageManager().getPackagesForUid(callingUid);
        return packages[0];
    }

    /**
     * @brief Checks permission is available for given package.
     * @param context Context of service.
     * @param pkgName Package name of application who calls api
     * @return boolean true if permission is enabled.
     */
    private boolean checkPermission(Context context, String pkgName) {
        boolean result = false;
        PackageManager pm = context.getPackageManager();
        if (PackageManager.PERMISSION_GRANTED == pm.checkPermission(
                IpcServiceManagerConstants.TIME_DATE_PERMISSION, pkgName)) {
            result = true;
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.PERMISSION_DENIED_NOTIFY_FROM_UNKNOWN_APP,
                    "Package: " + pkgName);
        }
        return result;
    }
}
