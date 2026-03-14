/**
 * @file       MediaScreenManager.java
 * @brief      This file contains implementation of MediaScreenManager class
 *             Which is used to get the foreground activity for status bar update
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Radhika B S
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.app.ActivityManager;
import android.app.IActivityManager;
import android.app.IProcessObserver;
import android.app.TaskStackListener;
import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

public class MediaScreenManager  {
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
    private static MediaScreenManager sInstance;
    /**
     * Variable for keeping thread name
     */
    private static final String TOP_ACTIVITY_THREAD_NAME = "TopActivityThread";

    /**
     * Variable for keeping thread name
     */
    private static final String HMI_ALIVE_THREAD_NAME = "HMIAliveThread";

    /**
     * Variable for getting Top Activity.
     */
    private int mTopActivity;
    /**
     * Variable for getting Top Activity Name.
     */
    private String mTopActivityName;

    /**
     * Variable for IActivityManager object.
     */
    private IActivityManager mIActivityManager;
    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;
    /**
     * Variable holding topActivity handler thread instance
     */
    private HandlerThread mTopActivityHandlerThread = new HandlerThread(TOP_ACTIVITY_THREAD_NAME);
    /**
     * Variable holding topActivity handler instance
     */
    private Handler mTopActivityHandler;
    /**
     * Variable holding topActivity handler thread instance
     */
    private HandlerThread mHmiAliveHandlerThread = new HandlerThread(TOP_ACTIVITY_THREAD_NAME);
    /**
     * Variable holding topActivity handler instance
     */
    private Handler mHmiAliveHandler;
    /**
     * Runnable to send broadcast To Hmi
     */
    private Runnable mHmiAliveTimeoutAction = new Runnable() {
        @Override
        public void run() {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MS_MGR_SEND_BROADCAST_TO_HMI, "Broadcast Timer SEND");
            MediaServiceManager.getMediaServiceManager().sendBroadcastToHmi(null);
            stopMediaHmiLiveTimer();
        }
    };
    /**
     * Runnable to post every 5 seconds to check if MediaHmi alive
     */
    private Runnable mHmiTimerAction = () -> postHmiAliveTimeoutAction();

    /**
     * The TaskStackListener object definition.
     */
    private TaskStackListener mTaskStackListener = new TaskStackListener() {
        @Override
        public void onTaskStackChanged() throws RemoteException {
            TraceLog.entryLog();
            String packageName = getTopActivityName();
            if (!TextUtils.isEmpty(packageName)) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SCRN_MGR_ACTIVITY_STACK_CHANGED,
                        packageName);
                TraceLog.log(TAG, "onTaskStackChanged topActivityName = " + packageName);
                updateForegroundActivity(packageName);
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaScreenManager : onTaskStackChanged package name null");
            }
            TraceLog.exitLog();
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
            TraceLog.entryLog();
            String packageName = getTopActivityName();
            if (!TextUtils.isEmpty(packageName)) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SCRN_MGR_FOREGROUND_ACTIVITIES_CHANGED,
                        packageName);
                TraceLog.log(TAG, "topActivityName = " + packageName);
                updateForegroundActivity(packageName);
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaScreenManager : onForegroundActivitiesChanged package name null");
            }
            TraceLog.exitLog();
        }

        @Override
        public void onProcessDied(int pid, int uid) throws RemoteException {
            TraceLog.log(TAG, "onProcessDied");
        }

        @Override
        public void onForegroundServicesChanged(int pid, int uid, int serviceTypes) {
            TraceLog.log(TAG, "onForegroundServicesChanged");
        }
    };

    /**
     * @brief Constructor of MediaScreenManager.
     */
    private MediaScreenManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * @brief Get instance of screen manager
     * @return MediaScreenManager: Instance of MediaScreenManager
     */
    public static MediaScreenManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new MediaScreenManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Initialization of screen manager
     * @param context : context
     */
    public void init(Context context) {
        TraceLog.entryLog();
        startHandlerThread();
        mIActivityManager = ActivityManager.getService();
        // Register mTaskStackListener to IActivityManager.
        try {
            mIActivityManager.registerTaskStackListener(mTaskStackListener);
            mIActivityManager.registerProcessObserver(mProcessObserver);
        } catch (RemoteException exception) {
            TraceLog.log(Log.WARN, TAG, "Failed to call registerTaskStackListener" + exception);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the top activityName.
     */
    public String getTopActivityName() {
        TraceLog.entryLog();
        String activityName = "";
        if (mIActivityManager != null) {
            try {
                List<ActivityManager.StackInfo> allStackInfo = mIActivityManager.getAllStackInfos();
                if (allStackInfo != null && allStackInfo.size() > 0 && allStackInfo.get(0).topActivity != null) {
                    activityName = allStackInfo.get(0).topActivity.getPackageName();
                    TraceLog.log(TAG, "getTopActivityName topActivityName = " + activityName);
                }
            } catch (RemoteException ex) {
                TraceLog.exceptionLog("getTopActivityName RemoteException", ex);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "IActivityManager instance is null!");
        }
        TraceLog.exitLog();
        return activityName;
    }

    /**
     * @brief Method to get the top activity.
     */
    public int getTopActivity() {
        TraceLog.entryLog();
        String activity =  getTopActivityName();
        if (activity != null && !activity.isEmpty()) {
            updateForegroundActivity(activity);
        }
        TraceLog.exitLog();
        return mTopActivity;
    }

    /**
     * @brief Method to get the package name by process Id
     * @param topActivity : top activity
     */
    private void updateForegroundActivity(String topActivity) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "topActivity = " + topActivity);
        int topScreen;
        switch (topActivity) {
            case Constants.PROJECTION_ACTIVITY_NAME:
                topScreen = Constants.ScreenName.PROJECTION;
                break;
            case Constants.MEDIA_ACTIVITY_NAME:
                topScreen = Constants.ScreenName.MEDIA;
                break;
            case Constants.LAUNCHER_ACTIVITY_NAME:
                topScreen = Constants.ScreenName.HOME;
                break;
            case Constants.PHONE_ACTIVITY_NAME:
                topScreen = Constants.ScreenName.PHONE;
                break;
            default:
                topScreen = Constants.ScreenName.OTHERS;
                break;
        }
        mTopActivityName = topActivity;
        TraceLog.log(TAG, "mTopActivity = " + mTopActivity);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SCRN_MGR_TOP_ACTIVITY, topScreen);
        if (topScreen != mTopActivity) {
            if (mTopActivity == Constants.ScreenName.PROJECTION
                    && topScreen != Constants.ScreenName.PROJECTION) {
                mTopActivity = topScreen;
                TraceLog.log(TAG, "With delay");
                updateTopActivityWithDelay();
            } else {
                mTopActivity = topScreen;
                TraceLog.log(TAG, "Without delay");
                if (mTopActivityHandler != null) {
                    mTopActivityHandler.removeCallbacksAndMessages(null);
                }
                updateTopActivityToHmi();
            }
            postHmiAliveTimeoutAction();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set MediaHmi ready
     */
    public void setMediaHmiReady() {
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MEDIA_SCN_SET_HMI_READY, "Ready");
        startHmiAliveHandlerThread();
    }

    /**
     * @brief Method to set Media hmi live status
     */
    public void setMediaHmiAlive() {
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MEDIA_SCN_SET_HMI_ALIVE);
        if (mTopActivityHandler != null) {
            mTopActivityHandler.removeCallbacks(mHmiAliveTimeoutAction);
        }
        postTimerAction();
    }

    /**
     * @brief Method to set Media hmi live status
     */
    public void stop() {
        stopMediaHmiLiveTimer();
    }

    /**
     * @brief Method to send top activity to hmi
     */
    private void updateTopActivityToHmi() {
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SCRN_MGR_SEND_BROADCAST_TO_HMI, "AIDL : " + mTopActivityName);
        MediaServiceManager.getMediaServiceManager().updateTopActivity(mTopActivityName);
    }

    /**
     * @brief Method to start handler thread
     */
    private void startHandlerThread() {
        if (mTopActivityHandlerThread == null) {
            mTopActivityHandlerThread = new HandlerThread(TOP_ACTIVITY_THREAD_NAME);
            mTopActivityHandlerThread.start();
            mTopActivityHandler = new Handler(mTopActivityHandlerThread.getLooper());
            TraceLog.log(Log.INFO, TAG, "Creating Thread!");
        } else if (mTopActivityHandlerThread.getState() == Thread.State.NEW) {
            mTopActivityHandlerThread.start();
            mTopActivityHandler = new Handler(mTopActivityHandlerThread.getLooper());
            TraceLog.log(Log.INFO, TAG, "Thread State = NEW");
        } else if (mTopActivityHandlerThread.getState() == Thread.State.WAITING) {
            TraceLog.log(Log.INFO, TAG, "Thread State = WAITING");
            mTopActivityHandler = new Handler(mTopActivityHandlerThread.getLooper());
        } else if (mTopActivityHandlerThread.getState() == Thread.State.TERMINATED) {
            mTopActivityHandlerThread = null;
            mTopActivityHandlerThread = new HandlerThread(TOP_ACTIVITY_THREAD_NAME);
            mTopActivityHandlerThread.start();
            mTopActivityHandler = new Handler(mTopActivityHandlerThread.getLooper());
            TraceLog.log(Log.INFO, TAG, "Thread State = TERMINATED");
        } else {
            TraceLog.log(Log.INFO, TAG, "Invalid Thread State");
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SCRN_MGR_START_TOP_ACTIVITY_HANDLER_THREAD);
    }


    /**
     * @brief Method to start HMI alive handler thread
     */
    private void startHmiAliveHandlerThread() {
        if (mHmiAliveHandlerThread == null) {
            mHmiAliveHandlerThread = new HandlerThread(HMI_ALIVE_THREAD_NAME);
            mHmiAliveHandlerThread.start();
            mHmiAliveHandler = new Handler(mHmiAliveHandlerThread.getLooper());
            TraceLog.log(Log.INFO, TAG, "Creating Thread!");
        } else if (mHmiAliveHandlerThread.getState() == Thread.State.NEW) {
            mHmiAliveHandlerThread.start();
            mHmiAliveHandler = new Handler(mHmiAliveHandlerThread.getLooper());
            TraceLog.log(Log.INFO, TAG, "Thread State = NEW");
        } else if (mHmiAliveHandlerThread.getState() == Thread.State.WAITING) {
            TraceLog.log(Log.INFO, TAG, "Thread State = WAITING");
            mHmiAliveHandler = new Handler(mHmiAliveHandlerThread.getLooper());
        } else if (mHmiAliveHandlerThread.getState() == Thread.State.TERMINATED) {
            mHmiAliveHandlerThread = null;
            mHmiAliveHandlerThread = new HandlerThread(HMI_ALIVE_THREAD_NAME);
            mHmiAliveHandlerThread.start();
            mHmiAliveHandler = new Handler(mHmiAliveHandlerThread.getLooper());
            TraceLog.log(Log.INFO, TAG, "Thread State = TERMINATED");
        } else {
            TraceLog.log(Log.INFO, TAG, "Invalid Thread State");
        }
        postTimerAction();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SCRN_MGR_START_TOP_ACTIVITY_HANDLER_THREAD, "HMI Alive Thread");
    }

    /**
     * @brief Method to post timer Action for MediaHmi live status
     */
    private void postTimerAction() {
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MS_MGR_SEND_BROADCAST_TO_HMI, "postTimerAction");
        if (mHmiAliveHandler != null) {
            mHmiAliveHandler.removeCallbacksAndMessages(null);
            mHmiAliveHandler.postDelayed(mHmiTimerAction, TIMER_TIMEOUT);
        }
    }

    /**
     * @brief Method to update top activity with delay
     */
    private void updateTopActivityWithDelay() {
        if (mTopActivityHandler != null) {
            mTopActivityHandler.postDelayed(this::updateTopActivityToHmi, Constants.TOP_ACTIVITY_UPDATE_DELAY);
        }
    }

    /**
     * @brief Method to update top activity with delay
     */
    private void postHmiAliveTimeoutAction() {
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MS_MGR_SEND_BROADCAST_TO_HMI, "postHmiAliveTimeoutAction");
        if (mTopActivityHandler != null) {
            mTopActivityHandler.removeCallbacks(mHmiAliveTimeoutAction);
            mTopActivityHandler.postDelayed(mHmiAliveTimeoutAction, LIVE_BROADCAST_TIMEOUT);
            MediaServiceManager.getMediaServiceManager().isMediaHmiAlive();
        }
    }

    /**
     * @brief Method to stop handler thread
     */
    private void stopHandlerThread() {
        if (mTopActivityHandler != null) {
            mTopActivityHandler.removeCallbacks(null);
            mTopActivityHandler = null;
        }
        if (mTopActivityHandlerThread != null) {
            mTopActivityHandlerThread.quit();
            mTopActivityHandlerThread.interrupt();
            mTopActivityHandlerThread = null;
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SCRN_MGR_STOP_TOP_ACTIVITY_HANDLER_THREAD);
    }

    /**
     * @brief Method to stop media live timer task
     */
    private void stopMediaHmiLiveTimer() {
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MEDIA_SCN_TIMER_STOP);
        if (mHmiAliveHandler != null) {
            mHmiAliveHandler.removeCallbacks(null);
            mHmiAliveHandler = null;
        }
        if (mHmiAliveHandlerThread != null) {
            mHmiAliveHandlerThread.quit();
            mHmiAliveHandlerThread.interrupt();
            mHmiAliveHandlerThread = null;
        }
    }
}
