/**
 * @file       ScreenManager.java
 *      This file contains implementation of ScreenManager class
 *      Which is used to get the foreground activity for status bar update
 * @copyright  COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import android.app.ActivityManager;
import android.app.IActivityManager;
import android.app.IProcessObserver;
import android.app.TaskStackListener;
import android.content.Context;
import android.os.RemoteException;
import android.text.TextUtils;

import java.util.List;

public class ScreenManager {
    /**
     * Variable for the timeout for checking MediaHmi is live callback
     */
    public static final int LIVE_BROADCAST_TIMEOUT = 2000;
    /**
     * Variable for the timeout for checking MediaHmi is live callback
     */
    public static final int TIMER_TIMEOUT = 5000;
    /**
     * Instance of Media Screen Manager.
     */
    private static ScreenManager sInstance;

    /**
     * Variable for getting Top Activity.
     */
    private int mTopActivity;

    /**
     * Variable for IActivityManager object.
     */
    private IActivityManager mIActivityManager;
    /**
     * Instance of LogUtility
     */
    private AlexaAdapterLog mLogUtility;

    /**
     * The TaskStackListener object definition.
     */
    private TaskStackListener mTaskStackListener = new TaskStackListener() {
        @Override
        public void onTaskStackChanged() throws RemoteException {
            String packageName = getTopActivityName();
            if (!TextUtils.isEmpty(packageName)) {
                mLogUtility.info(AlexaAdapterServiceLogId.ASS_SCRN_MGR_ACTIVITY_STACK_CHANGED,
                        packageName);
                updateForegroundActivity(packageName);
            } else {
                mLogUtility.info(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                        "MediaScreenManager : onTaskStackChanged package name null");
            }
        }
    };

    /**
     * Implementation of new IProcessObserver.Stub() to listen task stack changes from
     * ActivityManagerService.
     *
     */
    private IProcessObserver mProcessObserver = new IProcessObserver.Stub() {
        @Override
        public void onForegroundActivitiesChanged(int pid, int uid, boolean foregroundActivities) {
            String packageName = getTopActivityName();
            if (!TextUtils.isEmpty(packageName)) {
                mLogUtility.info(AlexaAdapterServiceLogId.ASS_SCRN_MGR_FOREGROUND_ACTIVITIES_CHANGED,
                        packageName);
                updateForegroundActivity(packageName);
            } else {
                mLogUtility.info(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                        "MediaScreenManager : onForegroundActivitiesChanged package name null");
            }
        }

        @Override
        public void onProcessDied(int pid, int uid) throws RemoteException {
            AlexaAdapterLog.log(Constants.TAG, "onProcessDied");
        }

        @Override
        public void onForegroundServicesChanged(int pid, int uid, int serviceTypes) {
            AlexaAdapterLog.log(Constants.TAG, "onForegroundServicesChanged");
        }
    };

    /**
     * Constructor of MediaScreenManager.
     */
    private ScreenManager() {
        mLogUtility = AlexaAdapterLog.getLogInstance();
    }

    /**
     * Get instance of screen manager
     * @return ScreenManager: Instance of ScreenManager
     */
    public static ScreenManager getInstance() {
        if (sInstance == null) {
            sInstance = new ScreenManager();
        }
        return sInstance;
    }

    /**
     * Initialization of screen manager
     * @param context : context
     */
    public void init(Context context) {
        mLogUtility.warn(AlexaAdapterServiceLogId.ASS_SCRN_MGR_INIT);
        mIActivityManager = ActivityManager.getService();
        // Register mTaskStackListener to IActivityManager.
        try {
            mIActivityManager.registerTaskStackListener(mTaskStackListener);
            mIActivityManager.registerProcessObserver(mProcessObserver);
        } catch (RemoteException exception) {
            mLogUtility.warn(AlexaAdapterServiceLogId.ASS_SCRN_MGR_INIT,
                    "Failed to call registerTaskStackListener", exception);
        }
    }

    /**
     * Method to get the top activityName.
     */
    public String getTopActivityName() {
        String activityName = "";
        if (mIActivityManager != null) {
            try {
                List<ActivityManager.StackInfo> allStackInfo = mIActivityManager.getAllStackInfos();
                if (allStackInfo != null && allStackInfo.size() > 0 && allStackInfo.get(0).topActivity != null) {
                    activityName = allStackInfo.get(0).topActivity.getPackageName();
                }
            } catch (RemoteException ex) {
                mLogUtility.warn(AlexaAdapterServiceLogId.ASS_SCRN_MGR_GET_TOP_ACTIVITY,
                        "getTopActivityName RemoteException", ex);
            }
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "IActivityManager instance is null!");
        }
        mLogUtility.warn(AlexaAdapterServiceLogId.ASS_SCRN_MGR_GET_TOP_ACTIVITY, activityName);
        return activityName;
    }

    /**
     * Method to get the top activity.
     */
    public int getTopActivity() {
        String activity =  getTopActivityName();
        if (activity != null && !activity.isEmpty()) {
            updateForegroundActivity(activity);
        }
        return mTopActivity;
    }

    /**
     * Method to get the package name by process Id
     * @param topActivity : top activity
     */
    private void updateForegroundActivity(String topActivity) {
        int topScreen;
        switch (topActivity) {
            case Constants.PROJECTION_ACTIVITY_NAME:
                topScreen = Constants.ScreenName.PROJECTION;
                break;
            case Constants.MEDIA_ACTIVITY_NAME:
                topScreen = Constants.ScreenName.MEDIA;
                break;
            case Constants.TOM_TOM_NAV_APP:
                topScreen = Constants.ScreenName.NAV;
                break;
            case Constants.PHONE_ACTIVITY_NAME:
                topScreen = Constants.ScreenName.PHONE;
                break;
            default:
                topScreen = Constants.ScreenName.OTHERS;
                break;
        }
        mTopActivity = topScreen;
        mLogUtility.info(AlexaAdapterServiceLogId.ASS_SCRN_MGR_TOP_ACTIVITY, topScreen);
    }
}