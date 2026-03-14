/**

 * @file      MediaStatuBarManager.java
 * @brief     Class to handle Media statusbar updates
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Resmi TM
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.statusbar;

import static androidx.constraintlayout.widget.Constraints.TAG;

import android.app.PendingIntent;
import android.content.Context;
import android.graphics.drawable.Icon;
import android.util.Log;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaLiveModelImpl;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class contains implementation of MediaStatusBarManager
 */
public class MediaStatusBarManager {

    /**
     * Member variable for keeping the instance of MediaStatusBarManager
     */
    private static MediaStatusBarManager sInstance;

    /**
     * Member variable for keeping the instance of Context
     */
    private Context mContext;

    /**
     * Instance of StatusBarSupport
     */
    private StatusBarSupport mStatusBarSupport;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Member variable to store statusbar song info
     */
    private StatusBarInfo mSongInfo;

    /**
     * Member variable to store statusbar projection info
     */
    private StatusBarInfo mProjectionInfo;

    /**
     * Member variable to store statusbar carlife info
     */
    private StatusBarInfo mCarLifeInfo;

    /**
     * Member varibale to store statusbar no device info.
     */
    private StatusBarInfo mNoDeviceInfo;
    /**
     * Member variable to store statusbar mute info
     */
    private StatusBarInfo mMuteInfo;

    /**
     * Member variable to store statusbar announcement info.
     */
    private  StatusBarInfo mAnnouncementInfo;

    /**
     * Variable to lock statusBar object to synchronise add and remove status bar.
     */
    private final Object mStatusBarUpdateLock = new Object();

    /**
     * Constructor for MediaStatusBarManager
     */
    private MediaStatusBarManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mSongInfo = new StatusBarInfo(MediaConstants.StatusBarPriority.SONG_INFO);
        mCarLifeInfo = new StatusBarInfo(MediaConstants.StatusBarPriority.CARLIFE);
        mNoDeviceInfo = new StatusBarInfo(MediaConstants.StatusBarPriority.NO_DEVICE);
        mMuteInfo = new StatusBarInfo(MediaConstants.StatusBarPriority.AUDIO_MUTED);
        mAnnouncementInfo = new StatusBarInfo(MediaConstants.StatusBarPriority.ANNOUNCEMENT);
        mProjectionInfo = new StatusBarInfo(MediaConstants.StatusBarPriority.PROJECTION);
    }

    /**
     * @brief  Method to get static instance of MediaStatusBarManager.
     * @return MediaStatusBarManager : Instance of MediaStatusBarManager.
     */
    public static synchronized MediaStatusBarManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new MediaStatusBarManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to init StatusBarSupport
     * @param context : Context
     */
    public void initStatusBar(Context context) {
        TraceLog.entryLog();
        mContext = context;
        synchronized (mStatusBarUpdateLock) {
            if (mContext != null && mStatusBarSupport == null) {
                if (MediaLiveModelImpl.getInstance().getBackgroundThreadHandler() != null) {
                    MediaLiveModelImpl.getInstance().getBackgroundThreadHandler()
                            .post(() -> {
                                StatusBarSupport.init(mContext);
                                StatusBarSupport.getInstance(statusBarSupport -> mStatusBarSupport = statusBarSupport);
                                mLogUtility.info(MediaHmiLogIds.MEDIA_STATUSBAR_MANAGER_INIT_STATUSBAR);
                            });
                }
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "mContext is null or StatusBarSupport is already initialized");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add remoteview to StatusbarSupport
     * @param remoteview : RemoteViews
     */
    public void addStatusBarInfoView(RemoteViews remoteview) {
        TraceLog.entryLog();
        synchronized (mStatusBarUpdateLock) {
            final RemoteViews remoteviews = remoteview;
            if (mStatusBarSupport != null && remoteviews != null) {
                mStatusBarSupport.addStatusBarInfoView(remoteview);
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "addStatusBarInfoView-StatusBarSupport object is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to add remoteView to StatusBarSupport
     * @param  statusBarType : Status bar Type
     * @return int : Notification id
     */
    public int addStatusBarInfoView(int statusBarType, String statusBarTitle, Icon statusBarIcon,
                                    PendingIntent pendingIntent) {
        TraceLog.entryLog();
        int notificationId;
        synchronized (mStatusBarUpdateLock) {
            notificationId = MediaConstants.DEFAULT_INT_VALUE_INVALID;
            if (mStatusBarSupport != null) {
                final RemoteViews remoteViews = getRemoteView(statusBarType);
                int priority = getStatusBarPriority(statusBarType);
                if (remoteViews != null && pendingIntent != null) {
                    remoteViews.setTextViewText(R.id.text_status_bar_info,
                            MediaUtils.unicodeWrap(statusBarTitle));
                    remoteViews.setImageViewIcon(R.id.image_source_icon, statusBarIcon);
                    remoteViews.setOnClickPendingIntent(R.id.linear_layout_media_status, pendingIntent);
                    notificationId = getNotificationId(statusBarType);
                }
                mLogUtility.info(MediaHmiLogIds.MEDIA_STATUSBAR_MANAGER_ADD_STATUSBAR, notificationId);
                mLogUtility.info(MediaHmiLogIds.MEDIA_STATUSBAR_MANAGER_ADD_STATUSBAR_PRIORITY, priority);
                if (notificationId != MediaConstants.DEFAULT_INT_VALUE_INVALID) {
                    mStatusBarSupport.addStatusBarInfoView(remoteViews, priority, notificationId);
                    updateStatusBar(statusBarType, Constants.CONST_TRUE);
                }

            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "addStatusBarInfoView-StatusBarSupport object is null");
            }
        }
        TraceLog.exitLog();

        return notificationId;
    }

    /**
     * @brief  Method to add remoteView to StatusBarSupport
     * @param  remoteView : RemoteViews
     * @param  statusBarType : Status bar type
     * @return int : Notification id
     */
    public int addStatusBarInfoView(RemoteViews remoteView, int statusBarType) {
        TraceLog.entryLog();
        int notificationId;
        synchronized (mStatusBarUpdateLock) {
            notificationId = MediaConstants.DEFAULT_INT_VALUE_INVALID;
            if (mStatusBarSupport != null && remoteView != null) {
                final RemoteViews remoteviews = remoteView;
                int priority = getStatusBarPriority(statusBarType);
                notificationId = getNotificationId(statusBarType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_STATUSBAR_MANAGER_ADD_STATUSBAR, notificationId);
                mLogUtility.info(MediaHmiLogIds.MEDIA_STATUSBAR_MANAGER_ADD_STATUSBAR_PRIORITY, priority);
                mStatusBarSupport.addStatusBarInfoView(remoteviews, priority, notificationId);
                updateStatusBar(statusBarType, Constants.CONST_TRUE);
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "addStatusBarInfoView-StatusBarSupport object is null");
            }
        }
        TraceLog.exitLog();
        return notificationId;
    }

    /**
     * @brief Method to manage the status bar is added or not.
     * @param statusBarType  Integer status bar type.
     * @param isAdded is added status.
     */
    private void updateStatusBar(int statusBarType, boolean isAdded) {
        TraceLog.entryLog();
        switch (statusBarType) {
            case MediaConstants.MediaStatusBarType.NO_DEVICE:
                mNoDeviceInfo.setIsAdded(isAdded);
                break;
            case MediaConstants.MediaStatusBarType.AUDIO_MUTED:
                mMuteInfo.setIsAdded(isAdded);
                break;
            case MediaConstants.MediaStatusBarType.ANNOUNCEMENT:
                mAnnouncementInfo.setIsAdded(isAdded);
                break;
            case MediaConstants.MediaStatusBarType.CARLIFE:
                mCarLifeInfo.setIsAdded(isAdded);
                break;
            case MediaConstants.MediaStatusBarType.SONG_INFO:
                mSongInfo.setIsAdded(isAdded);
                break;
            case MediaConstants.MediaStatusBarType.PROJECTION:
                mProjectionInfo.setIsAdded(isAdded);
                break;
            default:
                TraceLog.log(Log.INFO, TAG, "Invalid Statusbar type not handled");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the status bar is added or not.
     * @param statusBarType  Integer status bar type.
     * @return  return added status.
     */
    private boolean getStatusBarAdded(int statusBarType) {
        TraceLog.entryLog();
        boolean isAdded = Constants.CONST_FALSE;
        switch (statusBarType) {
            case MediaConstants.MediaStatusBarType.NO_DEVICE:
                isAdded = mNoDeviceInfo.isAdded();
                break;
            case MediaConstants.MediaStatusBarType.AUDIO_MUTED:
                isAdded = mMuteInfo.isAdded();
                break;
            case MediaConstants.MediaStatusBarType.ANNOUNCEMENT:
                isAdded = mAnnouncementInfo.isAdded();
                break;
            case MediaConstants.MediaStatusBarType.CARLIFE:
                isAdded = mCarLifeInfo.isAdded();
                break;
            case MediaConstants.MediaStatusBarType.SONG_INFO:
                isAdded = mSongInfo.isAdded();
                break;
            case MediaConstants.MediaStatusBarType.PROJECTION:
                isAdded = mProjectionInfo.isAdded();
                break;
            default:
                TraceLog.log(Log.INFO, TAG, "getStatusBarAdded Invalid Statusbar type not handled");
        }
        TraceLog.exitLog();
        return isAdded;
    }

    /**
     * @brief Method to remove remoteview
     * @param remoteview : RemoteViews
     */
    public void removeStatusBarInfoView(RemoteViews remoteview) {
        TraceLog.entryLog();
        synchronized (mStatusBarUpdateLock) {
            final RemoteViews remoteviews = remoteview;
            if (mStatusBarSupport != null && remoteviews != null) {
                mStatusBarSupport.removeStatusBarInfoView(remoteviews);
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "removeStatusBarInfoView-StatusBarSupport object is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove remoteView with checking is added status.
     * @param type : Status bar type
     */
    public void removeStatusBarInfoView(int type) {
        TraceLog.entryLog();
        synchronized (mStatusBarUpdateLock) {
            if (mStatusBarSupport != null) {
                if (getRemoteView(type) != null) {
                    if (getStatusBarAdded(type)) {
                        int notificationId = getNotificationId(type);
                        mStatusBarSupport.removeStatusBarInfoView(notificationId);
                        updateStatusBar(type, Constants.CONST_FALSE);
                        mLogUtility.info(MediaHmiLogIds.MEDIA_STATUSBAR_MANAGER_REMOVE_STATUSBAR, notificationId);
                        mLogUtility.info(MediaHmiLogIds.MEDIA_STATUSBAR_MANAGER_REMOVE_STATUSBAR_TYPE, type);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "getStatusBarAdded status bar is not added");
                    }
                }
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "removeStatusBarInfoView-StatusBarSupport object is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove remoteView without checking is added status.
     * @param type : Status bar type.
     */
    public void removeStatusBarInfoViewWithoutStatus(int type) {
        TraceLog.entryLog();
        synchronized (mStatusBarUpdateLock) {
            if (mStatusBarSupport != null) {
                if (getRemoteView(type) != null) {
                    int notificationId = getNotificationId(type);
                    mStatusBarSupport.removeStatusBarInfoView(notificationId);
                    updateStatusBar(type, Constants.CONST_FALSE);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_STATUSBAR_MANAGER_REMOVE_STATUSBAR, notificationId);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_STATUSBAR_MANAGER_REMOVE_STATUSBAR_TYPE, type);
                }
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "removeStatusBarInfoViewWithoutStatus-StatusBarSupport object is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set StatusBarstyle
     * @param statusBarStyle : StatusBar style
     */
    public void setStatusBarStyle(int statusBarStyle) {
        TraceLog.entryLog();
        synchronized (mStatusBarUpdateLock) {
            if (mStatusBarSupport != null) {
                mStatusBarSupport.setStatusBarStyle(statusBarStyle);
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "setStatusBarStyle-StatusBarSupport object is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get Statusbar priority
     * @param  type : StatusBar type
     * @return int : Statusbar priority
     */
    public int getStatusBarPriority(int type) {
        TraceLog.entryLog();
        int priority = MediaConstants.DEFAULT_INT_VALUE_INVALID;
        switch (type) {
            case MediaConstants.MediaStatusBarType.NO_DEVICE:
                if (mNoDeviceInfo != null) {
                    priority = mNoDeviceInfo.getPriority();
                }
                break;
            case MediaConstants.MediaStatusBarType.AUDIO_MUTED:
                if (mMuteInfo != null) {
                    priority = mMuteInfo.getPriority();
                }
                break;
            case MediaConstants.MediaStatusBarType.ANNOUNCEMENT:
                if (mAnnouncementInfo != null) {
                    priority = mAnnouncementInfo.getPriority();
                }
                break;
            case MediaConstants.MediaStatusBarType.CARLIFE:
                if (mCarLifeInfo != null) {
                    priority = mCarLifeInfo.getPriority();
                }
                break;
            case MediaConstants.MediaStatusBarType.SONG_INFO:
                if (mSongInfo != null) {
                    priority = mSongInfo.getPriority();
                }
                break;
            case MediaConstants.MediaStatusBarType.PROJECTION:
                if (mProjectionInfo != null) {
                    priority = mProjectionInfo.getPriority();
                }
                break;
            default:
                TraceLog.log(Log.INFO, TAG, "Invalid Statusbar priority not handled");
        }
        TraceLog.exitLog();
        return priority;
    }

    /**
     * @brief  Method to get Statusbar notification id
     * @param  type : StatusBar type
     * @return int : Statusbar notification id
     */
    public int getNotificationId(int type) {
        TraceLog.entryLog();
        int notificationId = MediaConstants.DEFAULT_INT_VALUE_INVALID;
        switch (type) {
            case MediaConstants.MediaStatusBarType.NO_DEVICE:
                notificationId = MediaConstants.MediaStatusBarIds.NO_DEVICE;
                break;
            case MediaConstants.MediaStatusBarType.AUDIO_MUTED:
                notificationId = MediaConstants.MediaStatusBarIds.AUDIO_MUTED;
                break;
            case MediaConstants.MediaStatusBarType.ANNOUNCEMENT:
                notificationId = MediaConstants.MediaStatusBarIds.ANNOUNCEMENT;
                break;
            case MediaConstants.MediaStatusBarType.CARLIFE:
                notificationId = MediaConstants.MediaStatusBarIds.CAR_LIFE;
                break;
            case MediaConstants.MediaStatusBarType.SONG_INFO:
                notificationId = MediaConstants.MediaStatusBarIds.SONG_INFO;
                break;
            case MediaConstants.MediaStatusBarType.PROJECTION:
                notificationId = MediaConstants.MediaStatusBarIds.PROJECTION;
                break;
            default:
                TraceLog.log(Log.INFO, TAG, "Invalid Statusbar notification id not handled");
        }
        TraceLog.exitLog();
        return notificationId;
    }

    /**
     * @brief  Method to get remoteview with respect to the statusbar type
     * @param  statusbarType : statusbar Type
     * @return RemoteViews : Remoteview
     */
    public RemoteViews getRemoteView(int statusbarType) {
        RemoteViews remoteViews = null;
        switch (statusbarType) {
            case MediaConstants.MediaStatusBarType.NO_DEVICE:
                if (mNoDeviceInfo != null) {
                    remoteViews = mNoDeviceInfo.getRemoteView();
                }
                break;
            case MediaConstants.MediaStatusBarType.AUDIO_MUTED:
                if (mMuteInfo != null) {
                    remoteViews = mMuteInfo.getRemoteView();
                }
                break;
            case MediaConstants.MediaStatusBarType.ANNOUNCEMENT:
                if (mAnnouncementInfo != null) {
                    remoteViews = mAnnouncementInfo.getRemoteView();
                }
                break;
            case MediaConstants.MediaStatusBarType.CARLIFE:
                if (mCarLifeInfo != null) {
                    remoteViews = mCarLifeInfo.getRemoteView();
                }
                break;
            case MediaConstants.MediaStatusBarType.SONG_INFO:
                if (mSongInfo != null) {
                    remoteViews = mSongInfo.getRemoteView();
                }
                break;
            case MediaConstants.MediaStatusBarType.PROJECTION:
                if (mProjectionInfo != null) {
                    remoteViews = mProjectionInfo.getRemoteView();
                }
                break;
            default:
                TraceLog.log(Log.INFO, TAG, "Invalid Statusbar priority not handled");
        }
        return remoteViews;
    }

    /**
     * @brief Class used to handle StatBar Info
     */
    private class StatusBarInfo {

        /**
         * Member variable to store remoteview
         */
        private RemoteViews mRemoteView;

        /**
         * Member variable to store statusbar priority
         */
        private int mPriority;

        /**
         * Member variable to store statusbar added status.
         */
        private boolean mIsAdded;

        /**
         * Constructor
         */
        private StatusBarInfo(int priority) {
            mPriority = priority;
            mIsAdded = false;
        }

        /**
         * @brief Method to get the added status of status bar.
         * @return boolean is added value.
         */
        public boolean isAdded() {
            return mIsAdded;
        }

        /**
         * @brief Method to set the status bar added status.
         * @param isAdded Boolean is added status.
         */
        public void setIsAdded(boolean isAdded) {
            this.mIsAdded = isAdded;
        }

        /**
         * @brief  Method to get StatusBarInfo remoteview
         * @return RemoteViews : RemoteView
         */
        public RemoteViews getRemoteView() {
            TraceLog.entryLog();
            if (mPriority == MediaConstants.StatusBarPriority.ANNOUNCEMENT) {
                mRemoteView = new RemoteViews(MediaConstants.MEDIA_PACKAGE_NAME,
                        R.layout.ta_statusbar_remoteview);
            } else {
                mRemoteView = new RemoteViews(MediaConstants.MEDIA_PACKAGE_NAME,
                        R.layout.status_bar_layout);
            }
            TraceLog.exitLog();
            return mRemoteView;
        }

        /**
         * @brief  Method to set StatusBarInfo remoteview priority
         * @return int : priority
         */
        public int getPriority() {
            TraceLog.entryLog();
            TraceLog.exitLog();
            return mPriority;
        }
    }
}