
/**
 * @file        HeadUnitTopActivityListener.java
 * @brief       Class used to get the current activity being shown.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.app.ActivityManager;
import android.app.IActivityManager;
import android.app.TaskStackListener;
import android.content.Context;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerServiceLogIds;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Class used to get the current activity being shown.
 */
public class HeadUnitTopActivityListener {

    /**
     * The projection activity name.
     */
    private static final String PROJECTION_ACTIVITY_NAME
            = "com.mitsubishielectric.ahu.appservice.showprojection";

    /**
     * The carlife connecting activity name.
     */
    private static final String CL_CONNECTING_ACTIVITY_NAME
            = "com.mitsubishielectric.ahu.appservice.smartprojection";

    /**
     * Phone activity name.
     */
    private static final String PHONE_ACTIVITY_NAME
            = "com.mitsubishielectric.ahu.app.phone";

    /**
     * Singleton instance of PhoneScreenManager
     */
    private static HeadUnitTopActivityListener sInstance;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);

    /**
     * Variable for IActivityManager object.
     */
    private IActivityManager mIActivityManager;

    /**
     * Variable to keep projection activity status
     */
    private boolean mIsProjectionActivity;

    /**
     * @brief Method used to check whether phone screen is showing or not.
     */
    private boolean mIsPhoneScreenShowing = false;

    /**
     * Instance of ITopActivityStatusListener
     */
    private ITopActivityStatusListener mTopActivityListener;

    /**
     * The TaskStackListener object definition.
     */
    private TaskStackListener mTaskStackListener = new TaskStackListener() {

        /**
         * @brief Method which will trigger when ever the task stack changes.
         * @throws RemoteException : Remote exception
         */
        @Override
        public void onTaskStackChanged() throws RemoteException {
            TraceLog.entryLog();
            List<ActivityManager.StackInfo> allStackInfo = mIActivityManager.getAllStackInfos();
            if (allStackInfo != null && allStackInfo.get(0) != null && allStackInfo.get(0).topActivity != null) {
                String packageName = allStackInfo.get(0).topActivity.getPackageName();
                TraceLog.log(DeviceServiceConstants.TAG, "Top Activity Package Name = " + packageName);
                mLogUtility.info(DeviceManagerServiceLogIds
                        .HUL_TOP_ACTIVITY_PACKAGE_NAME, "package: " + packageName);
                checkAndUpdateTopActivity(packageName);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to get the package name by process Id
         * @param topActivity : top activity
         */
        private void checkAndUpdateTopActivity(String topActivity) {
            TraceLog.entryLog();
            TraceLog.log(DeviceServiceConstants.TAG, "topActivity = " + topActivity);
            mLogUtility.info(DeviceManagerServiceLogIds.HUL_TOP_ACTIVITY, "TopActivity" + topActivity);
            mIsPhoneScreenShowing = PHONE_ACTIVITY_NAME.equals(topActivity);
            mIsProjectionActivity = PROJECTION_ACTIVITY_NAME.equals(topActivity);
            boolean isCarLifeConnectingActivity = CL_CONNECTING_ACTIVITY_NAME.equals(topActivity);
            if (mTopActivityListener != null) {
                mTopActivityListener.notifyProjectionScreenShowing(mIsProjectionActivity);
                mTopActivityListener.notifyCarLifeConnectingScreenShowing(isCarLifeConnectingActivity);
                mTopActivityListener.notifyPackageNameOnTopActivityChange(topActivity);
                mTopActivityListener.broadCastPackageNameOnTopActivityChange(topActivity);
            }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Private constructor
     */
    private HeadUnitTopActivityListener() {
        // Default constructor
    }

    /**
     * @brief Method used to get the instance of HeadUnitTopActivityListener
     * @return HeadUnitTopActivityListener : Instance of HeadUnitTopActivityListener.
     */
    public static HeadUnitTopActivityListener getsInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new HeadUnitTopActivityListener();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method used to check if projection screen currently showing or not.
     * @return boolean : Status for the same.
     */
    public boolean isProjectionScreenShowing() {
        mLogUtility.info(DeviceManagerServiceLogIds
                .HUL_IS_PROJECTION_SCREEN_SHOWING, mIsProjectionActivity);
        return mIsProjectionActivity;
    }

    /**
     * @brief Initialization of screen manager
     * @param context : context
     * @param listener : Instance of ITopActivityStatusListener.
     */
    public void init(Context context, ITopActivityStatusListener listener) {
        TraceLog.entryLog();
        mTopActivityListener = listener;
        mIActivityManager = ActivityManager.getService();
        // Register mTaskStackListener to IActivityManager.
        try {
            mIActivityManager.registerTaskStackListener(mTaskStackListener);
        } catch (RemoteException exception) {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "Failed to call registerTaskStackListener" + exception);
            mLogUtility.info(DeviceManagerServiceLogIds
                    .HUL_REGISTER_TASK_LISTENER_FAILED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check if phone screen showing or not.
     * @return boolean : status
     */
    public boolean isPhoneScreenCurrentlyShowing() {
        TraceLog.entryLog();
        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                "isPhoneScreenCurrentlyShowing : " + mIsPhoneScreenShowing);
        mLogUtility.info(DeviceManagerServiceLogIds
                .HUL_IS_PHONE_SCRN_SHWING, mIsPhoneScreenShowing);
        TraceLog.exitLog();
        return mIsPhoneScreenShowing;
    }

    /**
     * Interface to notify when the projection screen showing.
     */
    public interface ITopActivityStatusListener {

        /**
         * @brief Method used to notify when the projection screen showing.
         * @param isShowing : true if projection screen is in foreground
         */
        void notifyProjectionScreenShowing(boolean isShowing);

        /**
         * @brief Method used to notify when the carlife connecting screen showing.
         * @param isShowing : true if carlife connecting screen is in foreground
         */
        void notifyCarLifeConnectingScreenShowing(boolean isShowing);

        /**
         * @brief Method used to notify currently loaded package name
         * @param packageName : package name
         */
        void notifyPackageNameOnTopActivityChange(String packageName);

        /**
         * @brief Method used to notify currently loaded package name
         * @param topActivity : package name
         */
        void broadCastPackageNameOnTopActivityChange(String topActivity);
    }
}


