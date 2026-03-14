/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    MediaNotificationController.java
/// @brief    Media notification controller.
/// @details  Media notification controller. Used to show and hide media notification.
/// @version 1.0
/// @author  xufusheng
/// @date    2018-11-12
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-11-12            xufusheng         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification;

import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.TimeZone;
import java.text.SimpleDateFormat;
import android.os.SystemClock;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.os.Looper;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import android.app.PendingIntent;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.NotificationManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionMediaStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionMediaMetadata;

import static com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.NotificationHandler.MSG_MEDIA_STATE_STOPPED;
import static com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.NotificationHandler.MSG_MEDIA_STATE_PLAYING;
import static com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.NotificationHandler.MSG_MEDIA_STATE_PAUSED;
import static com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.NotificationHandler.MEDIA_NOTIFICATION_UPDATE;
import static com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.NotificationHandler.MSG_SHOW_MEDIA_NOTIFICATION;
import static com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.NotificationHandler.MSG_HIDE_MEDIA_NOTIFICATION;
import static com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.NotificationHandler.MSG_MEDIA_NOTIFICATION_UPDATE;

/**
 * The controller of Media Notification for Android Auto or CarPlay.
 */
public class MediaNotificationController extends AbsNotificationController {

    private static final String TAG = "MediaNotificationController";

    private String mManufacturerName = "";

    /**
     * Home PendingIntent object.
     */
    private PendingIntent mHomePendingIntent;

    public static final String ACTION_NOTICATION_ONCLICK_MEDIA
            = "com.mitsubishielectric.ahu.appservice.smartprojection.INTENT_NOTICATION_ONCLICK_MEDIA";

    public static final Intent INTENT_NOTICATION_ONCLICK_MEDIA
            = new Intent(ACTION_NOTICATION_ONCLICK_MEDIA);

    public static final String ACTION_NOTICATION_ONCLICK_DEFAULT
            = "com.mitsubishielectric.ahu.appservice.smartprojection.INTENT_NOTICATION_ONCLICK_DEFAULT";

    public static final Intent INTENT_NOTICATION_ONCLICK_DEFAULT
            = new Intent(ACTION_NOTICATION_ONCLICK_DEFAULT);

    public static final String ACTION_NOTICATION_ONCLICK_HOME
            = "com.mitsubishielectric.ahu.appservice.smartprojection.INTENT_NOTICATION_ONCLICK_HOME";

    public static final Intent INTENT_NOTICATION_ONCLICK_HOME
            = new Intent(ACTION_NOTICATION_ONCLICK_HOME);

    /**
     * MSG_MEDIA_STATE_STOPPED delay time.
     */
    private static final int UPDATE_DELAY = 2000;
    private Handler mHandler;

    /**
     * boolean init Failed.
     */
    private boolean initFailed;

    /**
     * Index of ImageView Id in Parameters.
     */
    public static final int INDEX_IMAGEVIEW_ID = 0;

    /**
     * Index of aap ImageView Resource in Parameters.
     */
    public static final int AAP_INDEX_IMAGEVIEW_RES = 1;

    /**
     * Index of cp ImageView Resource in Parameters.
     */
    public static final int CP_INDEX_IMAGEVIEW_RES = 2;

    /**
     * Index of TextView Id in Parameters.
     */
    public static final int INDEX_TEXTVIEW_ID = 3;

    /**
     * Index of Layout Id in Parameters.
     */
    public static final int INDEX_LAYOUT_ID = 4;

    /**
     * Index of Android Auto.
     */
    public static final int INDEX_AAP_MANUFACTURER_NAME = 5;

    /**
     * Index of CarPlay.
     */
    public static final int INDEX_CP_MANUFACTURER_NAME = 6;

    /**
     * Index of CarLife.
     */
    public static final int INDEX_CARLIFE_MANUFACTURER_NAME = 7;

    /**
     * Index of CarLife.
     */
    public static final int INDEX_CARLIFE_AUDIO = 8;

    /**
     * Index of CarLife ImageView Resource in Parameters.
     */
    public static final int CARLIFE_INDEX_IMAGEVIEW_RES = 9;

    /**
     * Index length.
     */
    public static final int INDEX_LENGTH = 10;

    /** No media is currently being played. */
    public static final int MEDIA_STATE_STOPPED = 1;

    /** Media is currently playing. */
    public static final int MEDIA_STATE_PLAYING = 2;

    /** Media is paused. */
    public static final int MEDIA_STATE_PAUSED = 3;

    /**
     * Context object.
     */
    private Context mContext;

    /**
     * RemoteViews RemoteViews.
     */
    private RemoteViews mRemoteViews;

    /**
     * NotificationManager object.
     */
    private NotificationManager mNotificationManager;

    /**
     * PendingIntent object.
     */
    private PendingIntent mPendingIntent;

    /**
     * PendingIntent object.
     */
    private PendingIntent mPendingIntentDefault;

    /**
     * The construct method.
     */
    private MediaNotificationController() {
    }

    /**
     * Audio.
     */
    private String mCarLifeAudio = null;

    /**
     * Media Song.
     */
    private String mMediaSong = null;

    /**
     * Image View Resource ID.
     */
    private int mImageViewResId;

    /**
     * Image View Resource.
     */
    private int mImageViewRes;

    /**
     * Text View Resource ID.
     */
    private int mTextViewResId;

    /**
     * int aa mLayout.
     */
    private int mAaLayoutId;

    /**
     * int cp mLayout.
     */
    private int mCpLayoutId;


    /**
     * int mLayout Onclick.
     */
    private int mLayoutIdOnclick;

    /**
     * boolean Media Focused.
     */
    private boolean mMediaFocused;

    /**
     * boolean Phone InCall.
     */
    private boolean mPhoneInCall;

    /**
     * int media State.
     */
    private int mMediaState;

    /**
     * The method of return MediaNotificationController object.
     *
     * @return The MediaNotificationController object.
     */
    public static MediaNotificationController getInstance() {
        return MediaNotificationControllerInner.sMediaNotificationController;
    }

    /**
     * The static class .
     */
    private static class MediaNotificationControllerInner {
        public static MediaNotificationController sMediaNotificationController
                = new MediaNotificationController();
    }

    /**
     * The method of init.
     */
    public void init(Context context, Handler handler, NotificationManager notificationManager) {
        LogUtil.info(TAG, "MediaNotificationController init");
        synchronized (mLock) {
            mContext = context;
        }
        mHandler = handler;
        mNotificationManager = notificationManager;
        mAaLayoutId = mNotificationManager.getLayoutByType(NotificationManager
                .NotificationType.NOTIFICATION_TYPE_AA);
        mCpLayoutId = mNotificationManager.getLayoutByType(NotificationManager
                .NotificationType.NOTIFICATION_TYPE_CP);
        List<Integer> parameters = mNotificationManager.getParametersByType(NotificationManager
                .NotificationType.NOTIFICATION_TYPE_MEDIA);
        if (null == parameters || -1 == mAaLayoutId
                || -1 == mCpLayoutId
                || parameters.size() != INDEX_LENGTH) {
            LogUtil.info(TAG, "MediaNotificationController init failed");
            initFailed = true;
            return;
        }
        synchronized (mLock) {
            mImageViewResId = parameters.get(INDEX_IMAGEVIEW_ID);
            mTextViewResId = parameters.get(INDEX_TEXTVIEW_ID);
            mLayoutIdOnclick = parameters.get(INDEX_LAYOUT_ID);
            INTENT_NOTICATION_ONCLICK_MEDIA.addFlags(Intent.FLAG_RECEIVER_INCLUDE_BACKGROUND);
            mPendingIntent = PendingIntent.getBroadcast(context, 0,
                    INTENT_NOTICATION_ONCLICK_MEDIA, PendingIntent.FLAG_UPDATE_CURRENT);
            INTENT_NOTICATION_ONCLICK_DEFAULT.addFlags(Intent.FLAG_RECEIVER_INCLUDE_BACKGROUND);
            mPendingIntentDefault = PendingIntent.getBroadcast(context, 0,
                    INTENT_NOTICATION_ONCLICK_DEFAULT, PendingIntent.FLAG_UPDATE_CURRENT);
            mHomePendingIntent = PendingIntent.getBroadcast(context, 0,
                                                            INTENT_NOTICATION_ONCLICK_HOME,
                                                            PendingIntent.FLAG_UPDATE_CURRENT);
            mCarLifeAudio = mContext.getResources().getString(parameters.get(INDEX_CARLIFE_AUDIO));
        }
    }

    /**
     * The method of update Manufacturer Info.
     */
    @Override
    protected void updateManufacturerInfo(int state) {
        List<Integer> parameters = mNotificationManager.getParametersByType(NotificationManager
            .NotificationType.NOTIFICATION_TYPE_MEDIA);
        if (null == parameters || -1 == mAaLayoutId
                || -1 == mCpLayoutId
                || parameters.size() != INDEX_LENGTH) {
            LogUtil.info(TAG, "MediaNotificationController init failed");
            initFailed = true;
            return;
        }
        synchronized (mLock) {
            mConnectionState = state;
            if (STATUS_CONNECTION_AAP == mConnectionState) {
                mManufacturerName = mContext.getResources().getString(
                        parameters.get(INDEX_AAP_MANUFACTURER_NAME));
                mImageViewRes = parameters.get(AAP_INDEX_IMAGEVIEW_RES);
            } else if (STATUS_CONNECTION_CP == mConnectionState) {
                mManufacturerName = mContext.getResources().getString(
                        parameters.get(INDEX_CP_MANUFACTURER_NAME));
                mImageViewRes = parameters.get(CP_INDEX_IMAGEVIEW_RES);
            } else if (STATUS_CONNECTION_CARLIFE == mConnectionState) {
                mManufacturerName = mContext.getResources().getString(
                        parameters.get(INDEX_CARLIFE_MANUFACTURER_NAME));
                mImageViewRes = parameters.get(CARLIFE_INDEX_IMAGEVIEW_RES);
            } else {
                mManufacturerName = null;
                mImageViewRes = 0;
                mMediaSong = null;
                mScreenFocused = false;
                mPhoneInCall = false;
            }
            LogUtil.info(TAG, "updateManufacturerInfo Manufacturer Name:" + mManufacturerName);
            updateNotificationLocked();
            LogUtil.info(TAG,"updateManufacturerInfo end");
        }
    }

    /**
     * The method of update Notification.
     */
    @Override
    protected void updateNotificationLocked() {
        if (mHandler != null) {
            mHandler.sendEmptyMessage(MSG_MEDIA_NOTIFICATION_UPDATE);
        }
    }

    /**
     * The method of update Media Status.
     *
     * @param mediaStatus ProjectionMediaStatus
     *
     */
    public void updateMediaStatus(ProjectionMediaStatus mediaStatus) {
        if (null == mediaStatus || null == mHandler) {
            LogUtil.info(TAG, "updateMediaStatus mediaStatus or mHandler is null");
            return;
        }
        int state = mediaStatus.getState();
        mHandler.removeMessages(MSG_MEDIA_STATE_STOPPED);
        Message msg = null;
        switch (state) {
            case MEDIA_STATE_STOPPED:
                msg = mHandler.obtainMessage(MSG_MEDIA_STATE_STOPPED, state, 0);
                mHandler.sendMessageDelayed(msg, UPDATE_DELAY);
                break;
            case MEDIA_STATE_PLAYING:
                msg = mHandler.obtainMessage(MSG_MEDIA_STATE_PLAYING, state, 0);
                mHandler.sendMessage(msg);
                break;
            case MEDIA_STATE_PAUSED:
                msg = mHandler.obtainMessage(MSG_MEDIA_STATE_PAUSED, state, 0);
                mHandler.sendMessage(msg);
                break;
            default:
                break;
        }
    }

    /**
     * The method of handle Message.
     *
     * @param msg Message
     *
     */
    public void handleMessage(Message msg) {
        synchronized (mLock) {
            switch (msg.what) {
                case MSG_SHOW_MEDIA_NOTIFICATION:
                    LogUtil.info(TAG,"Show handle media notification start");
                    mMediaFocused = true;
                    updateNotificationLocked();
                    LogUtil.info(TAG,"Show handle media notification end");
                    break;
                case MSG_HIDE_MEDIA_NOTIFICATION:
                    LogUtil.info(TAG,"Hide handle media notification start");
                    mMediaFocused = false;
                    updateNotificationLocked();
                    LogUtil.info(TAG,"Hide handle media notification end");
                    break;
                case MEDIA_NOTIFICATION_UPDATE:
                    mPhoneInCall = (msg.arg1 == PHONE_IN_CALL);
                    LogUtil.info(TAG,"Phone status changed, PhoneInCall: " + mPhoneInCall);
                    updateNotificationLocked();
                    LogUtil.info(TAG,"update Phone Status end");
                    break;
                case MSG_MEDIA_STATE_STOPPED:
                case MSG_MEDIA_STATE_PLAYING:
                case MSG_MEDIA_STATE_PAUSED:
                    if (msg.arg1 != mMediaState) {
                        mMediaState = msg.arg1;
                        LogUtil.info(TAG,"Media status changed, state: " + mMediaState);
                        updateNotificationLocked();
                        LogUtil.info(TAG,"update Media Status end");
                    }
                    break;
                case MSG_MEDIA_NOTIFICATION_UPDATE:
                    if (initFailed) {
                        LogUtil.info(TAG, "Can not update Notification due to init failed");
                        return;
                    }
                    if (mMediaFocused && (STATUS_CONNECTION_CP == mConnectionState
                                        || (STATUS_CONNECTION_AAP == mConnectionState && !mScreenFocused
                                        && MEDIA_STATE_PLAYING == mMediaState
                                        && null != mMediaSong)
                                        || (STATUS_CONNECTION_CARLIFE == mConnectionState
                                        && !mScreenFocused))) {
                        if (0 == mImageViewRes || null == mManufacturerName
                                    || (!mScreenFocused && mPhoneInCall)) {
                            LogUtil.info(TAG, "Can not show Media Notification");
                            if (null != mRemoteViews) {
                                // mNotificationManager.removeStatusBarInfoView(mRemoteViews);
                            }
                        } else {
                            if (null == mRemoteViews) {
                                if (STATUS_CONNECTION_CP == mConnectionState) {
                                    mRemoteViews = new RemoteViews(
                                        mContext.getPackageName(), mCpLayoutId);
                                } else if (STATUS_CONNECTION_AAP == mConnectionState) {
                                    mRemoteViews = new RemoteViews(
                                        mContext.getPackageName(), mAaLayoutId);
                                } else if (STATUS_CONNECTION_CARLIFE == mConnectionState) {
                                    mRemoteViews = new RemoteViews(
                                            mContext.getPackageName(), mAaLayoutId);
                                } else {
                                    mRemoteViews = new RemoteViews(
                                            mContext.getPackageName(), mAaLayoutId);
                                }
                            }
                            mRemoteViews.setImageViewResource(mImageViewResId, mImageViewRes);
                            if (MEDIA_STATE_PLAYING == mMediaState
                                    && null != mMediaSong && !mScreenFocused
                                    && STATUS_CONNECTION_AAP == mConnectionState) {
                                mRemoteViews.setTextViewText(mTextViewResId, mMediaSong);
                                mRemoteViews.setOnClickPendingIntent(mLayoutIdOnclick,
                                    mPendingIntent);
                            } else if (MEDIA_STATE_STOPPED != mMediaState
                                    && null != mMediaSong && !mScreenFocused
                                    && STATUS_CONNECTION_CP == mConnectionState) {
                                mRemoteViews.setTextViewText(mTextViewResId, mMediaSong);
                                mRemoteViews.setOnClickPendingIntent(mLayoutIdOnclick,
                                    mPendingIntent);
                            } else if (STATUS_CONNECTION_CARLIFE == mConnectionState) {
                                mRemoteViews.setTextViewText(mTextViewResId, mCarLifeAudio);
                                mRemoteViews.setOnClickPendingIntent(mLayoutIdOnclick,
                                    mPendingIntent);
                            } else if (!mScreenFocused) {
                                mRemoteViews.setTextViewText(mTextViewResId, mManufacturerName);
                                mRemoteViews.setOnClickPendingIntent(mLayoutIdOnclick,
                                    mPendingIntentDefault);
                            } else {
                                mRemoteViews.setTextViewText(mTextViewResId, mManufacturerName);
                                mRemoteViews.setOnClickPendingIntent(mLayoutIdOnclick,
                                    null);
                            }
                            // mNotificationManager.addStatusBarInfoView(mRemoteViews);
                            mNotificationShowing = true;
                        }
                    } else if (STATUS_CONNECTION_CARLIFE == mConnectionState && !mScreenFocused) {
                        if (0 == mImageViewRes || null == mManufacturerName
                                    || (!mScreenFocused && mPhoneInCall)) {
                            LogUtil.info(TAG, "Can not show Media Notification");
                            if (null != mRemoteViews) {
                                // mNotificationManager.removeStatusBarInfoView(mRemoteViews);
                            }
                        } else {
                            if (null == mRemoteViews) {
                                mRemoteViews = new RemoteViews(
                                    mContext.getPackageName(), mAaLayoutId);
                            }
                            mRemoteViews.setImageViewResource(mImageViewResId, mImageViewRes);
                            mRemoteViews.setTextViewText(mTextViewResId, mManufacturerName);
                            mRemoteViews.setOnClickPendingIntent(mLayoutIdOnclick,
                                                       mHomePendingIntent);
                            // mNotificationManager.addStatusBarInfoView(mRemoteViews);
                            mNotificationShowing = true;
                        }
                    } else if (mNotificationShowing) {
                        // mNotificationManager.removeStatusBarInfoView(mRemoteViews);
                        mNotificationShowing = false;
                        mRemoteViews = null;
                    }
                    break;
                default:
                    break;
            }
        }
    }

    /**
     * The method of update Media Metadata.
     *
     * @param mediaMetadata ProjectionMediaMetadata
     *
     */
    public void updateMediaMetadata(ProjectionMediaMetadata mediaMetadata) {
        if (null == mediaMetadata) {
            LogUtil.info(TAG, "updateMediaMetadata mediaMetadata is null");
            return;
        }
        String songName = mediaMetadata.getSong();
        synchronized (mLock) {
            if (STATUS_CONNECTION_CARLIFE == mConnectionState) {
                LogUtil.info(TAG, "updateMediaMetadata when mConnectionState is CARLIFE");
                return;
            }
            if (null != songName && !songName.equals(mMediaSong)) {
                mMediaSong = songName;
                LogUtil.info(TAG,"Media metadata changed, Song: " + songName);
                updateNotificationLocked();
                LogUtil.info(TAG,"update Media Metadata end");
            }
        }
    }

    /**
     * Show notification controller media focus.
     */
    public void showMediaNotification() {
        if (mHandler != null) {
            mHandler.sendEmptyMessage(MSG_SHOW_MEDIA_NOTIFICATION);
        }
    }

    /**
     * Hide notification controller media.
     */
    public void hideMediaNotification() {
        if (mHandler != null) {
            mHandler.sendEmptyMessage(MSG_HIDE_MEDIA_NOTIFICATION);
        }
    }

    /**
     *getMediaState.
     */
    public int getMediaState() {
        int mediaState = 0;
        synchronized (mLock) {
            mediaState = mMediaState;
        }
        return mediaState;
    }
}