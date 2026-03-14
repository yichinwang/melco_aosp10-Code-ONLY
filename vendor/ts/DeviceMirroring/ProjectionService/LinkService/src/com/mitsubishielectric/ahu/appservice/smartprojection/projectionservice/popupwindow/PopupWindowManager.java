///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    PopupWindowManager.java
/// @brief   PopupWindowManager.java
/// @details PopupWindowManager of showing popup window
/// @version 1.0
/// @author  Dening-Feng
/// @date    2019-08-12
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2019-08-12                  Dening-Feng                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow;

import android.content.Context;
import android.content.ComponentName;
import android.content.Intent;
import android.content.BroadcastReceiver;
import android.content.IntentFilter;
import android.widget.RemoteViews;
import android.app.Notification;
import android.app.NotificationChannel;
import androidx.core.app.NotificationCompat;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.app.PendingIntent;
import android.text.TextUtils;

import com.mitsubishielectric.ahu.appservice.smartprojection.R;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.PopupWindowConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.PopupWindowConst.PopupWindowType;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.data.PopupWindowData;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.view.BaseFragment;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.VideoResourceManager;

import java.util.List;
import java.util.Vector;

/**
 * PopupWindowManager is used to show or cancel our define popup window.
 */
public class PopupWindowManager {
    private static final String TAG = PopupWindowManager.class.getSimpleName();

    private static final String POPUP_ACTIVITY_PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.smartprojection";
    private static final String POPUP_ACTIVITY_CLASS_NAME =
            "com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.view.PopupWindowsActivity";
    private static final String CANCEL_NOTIFICATION
            = "com.mitsubishielectric.ahu.appservice.showprojection.displayactivity.CANCEL_NOTIFICATION";
    private static final String NOTIFICATION_CHANNEL_ID
            = "SP_CL_NOTIFICATION_CHANNEL_ID";
    private static final String NOTIFICATION_CHANNEL_NAME
            = "SP_CL_NOTIFICATION_CHANNEL_NAME";
    private static final String HMI_ACTIVITY_NAME
            = "com.mitsubishielectric.ahu.appservice.showprojection.DisplayActivity";
    private static final String POPUP_ACTIVITY_NAME
            = "com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.view.PopupWindowsActivity";
    private static final String CAMERA_ACTIVITY_NAME
            = "com.mitsubishielectric.ahu.app.normalrvc.CameraMainActivity";
    public static final String CONST_NOTIFICATION_SUB_STRING = "sub";

    public static final String ACTION_NOTIFICATION_CLICK =
            "com.mitsubishielectric.ahu.appservice.smartprojection.action.NOTIFICATION_CLICK";

    private static final String CONST_CHANNEL_NAME_MISSED_CALLS = "Missed Calls";
    private static final String CONST_CHANNEL_DESCRIPTION = "Channel Description";
    private static final String CONST_MISSED_CALL_CHANNEL_ID = "missed_call_channel";
    private Context mContext = null;
    private BaseFragment mPopupWindowFragment;

    private DeviceMirrorDevice mLinkDevice;
    private List<PopupWindowCallback> mCallbackList;

    private PopupWindowData mPopupWindowData;
    private String mBtDeviceName;
    private int mBtPairCode;
    private PopupWindowType mCurrentPopupType = PopupWindowType.POPUP_DEFAULT;
    private android.app.NotificationManager mNotificationManager;
    private int missedCallsCount = 0;

    private static class PopupWindowManagerHolder {
        private static final PopupWindowManager INSTANCE = new PopupWindowManager();
    }

    public static final PopupWindowManager getInstance() {
        return PopupWindowManagerHolder.INSTANCE;
    }

    /**
     * Set link device.
     *
     * @param linkDevice  current link device.
     */
    public void setLinkDevice(DeviceMirrorDevice linkDevice) {
        LogUtil.debug(TAG, "setLinkDevice --- linkDevice: " + linkDevice);
        mLinkDevice = linkDevice;
    }

    /**
     * Set popup window data.
     *
     * @param data  data of BT device.
     */
    public void setPopupWindowData(PopupWindowData data) {
        mPopupWindowData = data;
        mBtDeviceName = data.getBtDeviceName();
        LogUtil.debug(TAG, "setPopupWindowData --- mBtDeviceName: " + mBtDeviceName);
        mBtPairCode = data.getBtPairCode();
        LogUtil.debug(TAG, "setPopupWindowData --- mBtPairCode: " + mBtPairCode);
    }

    /**
     * Get link device.
     */
    public DeviceMirrorDevice getLinkDevice() {
        LogUtil.debug(TAG, "getLinkDevice --- linkDevice: " + mLinkDevice);
        return mLinkDevice;
    }

    public void setFragment(BaseFragment fragment) {
        LogUtil.debug(TAG, "setFragment --- BaseFragment: " + fragment);
        mPopupWindowFragment = fragment;
    }

    /**
     * Initialization function.
     *
     * @param context Context object.
     */
    public void init(Context context) {
        LogUtil.info(TAG, "init WindowManager");
        mContext = context;
        mCallbackList = new Vector<>();
        IntentFilter onCancelNotificationIntentFilter = new IntentFilter(CANCEL_NOTIFICATION);
        mContext.registerReceiver(mNotificationBroadcastReceiver, onCancelNotificationIntentFilter);
        IntentFilter onMissedCallNotificationIntentFilter = new IntentFilter(ACTION_NOTIFICATION_CLICK);
        mContext.registerReceiver(mMissedCallNotificationReceiver, onMissedCallNotificationIntentFilter);
    }

    /**
     * Add PopupWindowCallback function.
     *
     * @param callback popup window allback.
     */
    public void addPopupWindowCallback(PopupWindowCallback callback) {
        if (callback != null) {
            synchronized (mCallbackList) {
                if (!mCallbackList.contains(callback)) {
                    mCallbackList.add(callback);
                }
            }
        }
    }

    /**
     * Remove PopupWindowCallback function.
     *
     * @param callback popup window allback.
     */
    public void removePopupWindowCallback(PopupWindowCallback callback) {
        if (callback != null) {
            synchronized (mCallbackList) {
                if (mCallbackList.contains(callback)) {
                    mCallbackList.remove(callback);
                }
            }
        }
    }

    /**
     * Show popup window.
     *
     * @param popupType type of popup window.
     */
    public void showPopupWindow(PopupWindowType popupType) {
        LogUtil.info(TAG, "showPopupWindow --- popupType: " + popupType
                        + " mCurrentPopupType " + mCurrentPopupType);
        if (popupType != mCurrentPopupType) {
            mCurrentPopupType = popupType;
            if (popupType == PopupWindowType.CL_UNPLUG) {
                if (!isNeedShowUnplug()) {
                    mCurrentPopupType = PopupWindowType.POPUP_DEFAULT;
                    return;
                }
            }
            if (isNeedShowNotification(mCurrentPopupType)) {
                String messageStr = "";
                if (popupType == PopupWindowType.CL_CONNECT_FAILED) {
                    if (mContext != null) {
                        messageStr = mContext.getString(
                                hmi.common.resources.R.string.smartprojection_textview_popup_cl_connection_failed);
                    }
                    showNotification(messageStr);
                } else if (popupType == PopupWindowType.CL_CONNECT_LOST) {
                    if (mContext != null) {
                        messageStr = mContext.getString(
                            hmi.common.resources.R.string
                                .smartprojection_textview_popup_cl_notification_connection_lost);
                    }
                    showNotification(messageStr);
                } else if (popupType == PopupWindowType.CL_CONNECT_HIGHER_SYSTEM) {
                    if (mContext != null) {
                        messageStr = mContext.getString(
                            hmi.common.resources.R.string
                                .smartprojection_textview_popup_cl_notification_incorrect_android_version);
                    }
                    showNotification(messageStr);
                }
                return;
            }
            ComponentName componentName = new ComponentName(
                POPUP_ACTIVITY_PACKAGE_NAME,
                POPUP_ACTIVITY_CLASS_NAME);
            Intent intent = new Intent();
            intent.setComponent(componentName);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.putExtra(PopupWindowConst.POPUP_TYPE_KEY, popupType);
            if (popupType == PopupWindowType.REQ_BT_PAIR) {
                intent.putExtra(PopupWindowConst.BT_NAME_KEY, mBtDeviceName);
                intent.putExtra(PopupWindowConst.BT_PIN_CODE_KEY, mBtPairCode);
            }
            mContext.startActivity(intent);
        } else {
            LogUtil.info(TAG, "showPopupWindow show same type return");
        }
    }

    /**
     * Cancel popup window.
     *
     * @param popupType type of popup window.
     */
    public void cancelPopupWindow(PopupWindowType popupType) {
        LogUtil.info(TAG, "cancelPopupWindow --- popupType: " + popupType
                        + " mCurrentPopupType " + mCurrentPopupType);
        if (mPopupWindowFragment != null && (mCurrentPopupType == popupType
            || mCurrentPopupType == PopupWindowConst.PopupWindowType.POPUP_DEFAULT
            || popupType == PopupWindowConst.PopupWindowType.POPUP_DEFAULT)) {
            if (mCurrentPopupType != PopupWindowType.CL_UNPLUG) {
                mPopupWindowFragment.cancelPopupWindow();
                mCurrentPopupType = PopupWindowConst.PopupWindowType.POPUP_DEFAULT;
            }
        }
        LogUtil.info(TAG, "cancelPopupWindow end");
    }

    private final BroadcastReceiver mMissedCallNotificationReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            android.app.NotificationManager notificationManager =
                 context.getSystemService(android.app.NotificationManager.class);
            if (intent != null) {
                String action = intent.getAction();
                LogUtil.info(TAG, "mMissedCallNotificationReceiver action:" + action);
                if (ACTION_NOTIFICATION_CLICK.equals(action)) {
                    LogUtil.info(TAG, "mMissedCallNotificationReceiver ACTION_NOTIFICATION_CLICK");
                    VideoResourceManager.getInstance().launchPhoneActivity();
                    cancelShowMissedCall();
                }
            }
        }
    };

    /**
     * notify to show Missed Call notification.
     */
    public void notifyMissedCall(String displayName) {
        NotificationChannel channel = new NotificationChannel(CONST_MISSED_CALL_CHANNEL_ID,
            CONST_CHANNEL_NAME_MISSED_CALLS, android.app.NotificationManager.IMPORTANCE_DEFAULT);
        channel.setDescription(CONST_CHANNEL_DESCRIPTION);
        channel.setShowBadge(true);
        String displayData = displayName;
        if (missedCallsCount > 0) {
            displayData = mContext.getResources().getString(
                hmi.common.resources.R.string.phone_notification_missed_calls,
                String.valueOf(missedCallsCount + 1));
        }

        Intent onClickIntent = new Intent(ACTION_NOTIFICATION_CLICK);
        PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(
            mContext, 0, onClickIntent, PendingIntent.FLAG_UPDATE_CURRENT);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(mContext,
            CONST_MISSED_CALL_CHANNEL_ID)
            .setSmallIcon(hmi.common.resources.R.drawable.ic_call_missed_56)
            .setContentTitle(displayData)
            .setContentText(CONST_NOTIFICATION_SUB_STRING)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(onClickPendingIntent)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE);
        android.app.NotificationManager notificationManager =
            mContext.getSystemService(android.app.NotificationManager.class);
        if (notificationManager != null) {
            notificationManager.createNotificationChannel(channel);
            builder.setChannelId(CONST_MISSED_CALL_CHANNEL_ID);
            notificationManager.notify(R.drawable.ic_apple_carplay, builder.build());
            ++missedCallsCount;
        }
    }

    /**
     * notify to cancel show Missed Call notification.
     */
    public void cancelShowMissedCall() {
        android.app.NotificationManager notificationManager =
            mContext.getSystemService(android.app.NotificationManager.class);
        if (notificationManager != null && missedCallsCount > 0) {
            notificationManager.cancel(R.drawable.ic_apple_carplay);
            missedCallsCount = 0;
        }
    }

    /**
     * Set connecting ProgressBar.
     *
     * @param progress  progress of CarLife connecting.
     */
    public void setProgressBar(int progress) {
        LogUtil.debug(TAG, "setProgressBar --- progress: " + progress);
        if (mPopupWindowFragment != null) {
            mPopupWindowFragment.setProgressBar(progress);
        }
    }

    /**
     * Reconnect the link device.
     */
    public void reconnect() {
        LogUtil.info(TAG, "reconnect");
        new Thread() {
            public void run() {
                LogUtil.info(TAG, "reconnect thread start");
                synchronized (mCallbackList) {
                    if (mCallbackList != null) {
                        for (PopupWindowCallback callback : mCallbackList) {
                            callback.reconnect();
                        }
                    }
                }
                LogUtil.info(TAG, "reconnect thread end");
            }
        }.start();
    }

    /**
     * Request the projection application of the phone go foreground.
     */
    public void reqGoToForeground() {
        LogUtil.info(TAG, "reqGoToForeground");
        new Thread() {
            public void run() {
                LogUtil.info(TAG, "reqGoToForeground thread start");
                synchronized (mCallbackList) {
                    if (mCallbackList != null) {
                        for (PopupWindowCallback callback : mCallbackList) {
                            callback.reqGoToForeground();
                        }
                    }
                }
                LogUtil.info(TAG, "reqGoToForeground thread end");
            }
        }.start();
    }

    /**
     * Call linkservice to show projection.
     */
    public void showProjection() {
        LogUtil.info(TAG, "showProjection");
        new Thread() {
            public void run() {
                LogUtil.info(TAG, "showProjection thread start");
                synchronized (mCallbackList) {
                    if (mCallbackList != null) {
                        for (PopupWindowCallback callback : mCallbackList) {
                            callback.showProjection();
                        }
                    }
                }
                LogUtil.info(TAG, "showProjection thread end");
            }
        }.start();
    }

    /**
     * Pair the BT phone.
     */
    public void pairBtPhone() {
        LogUtil.info(TAG, "pairBtPhone");
        new Thread() {
            public void run() {
                LogUtil.info(TAG, "pairBtPhone thread start");
                synchronized (mCallbackList) {
                    if (mCallbackList != null) {
                        for (PopupWindowCallback callback : mCallbackList) {
                            callback.pairBtPhone(mPopupWindowData);
                        }
                    }
                }
                LogUtil.info(TAG, "pairBtPhone thread end");
            }
        }.start();
    }

    /**
     * Get current popup type.
     *
     * @return mCurrentPopupType current popup type.
     */
    public PopupWindowType getCurrentPopupType() {
        LogUtil.info(TAG, "getCurrentPopupType mCurrentPopupType " + mCurrentPopupType);
        return mCurrentPopupType;
    }

    private final BroadcastReceiver mNotificationBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            android.app.NotificationManager notificationManager =
                 context.getSystemService(android.app.NotificationManager.class);
            if (CANCEL_NOTIFICATION.equals(intent.getAction())) {
                LogUtil.debug(TAG, "onReceive --- intent: " + intent);
                // cancel notification
                if (notificationManager != null) {
                    LogUtil.debug(TAG, "onReceive --- cancel notification ");
                    notificationManager.cancelAll();
                }
            }
        }
    };

    private void showNotification(String text) {
        NotificationChannel channel = new NotificationChannel(NOTIFICATION_CHANNEL_ID, NOTIFICATION_CHANNEL_NAME,
            android.app.NotificationManager.IMPORTANCE_HIGH);
        Intent remote = new Intent(CANCEL_NOTIFICATION);
        PendingIntent remoteIntent = PendingIntent.getBroadcast(mContext, 0, remote, PendingIntent.FLAG_UPDATE_CURRENT);
        Bitmap notificationIconBitmap = BitmapFactory.decodeResource(
            mContext.getResources(), R.drawable.ic_carlife_icon);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(mContext,
            "default")
            .setSmallIcon(R.drawable.ic_carlife_icon)
            .setLargeIcon(notificationIconBitmap)
            .setContentTitle(text)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH);

        RemoteViews contentView = new RemoteViews(mContext.getPackageName(), R.layout.cl_notification_layout);
        contentView.setOnClickPendingIntent(R.id.ic_close, remoteIntent);
        contentView.setTextViewText(R.id.notification, text);
        builder.setContent(contentView);
        android.app.NotificationManager notificationManager =
            mContext.getSystemService(android.app.NotificationManager.class);
        if (notificationManager != null) {
            notificationManager.createNotificationChannel(channel);
            builder.setChannelId(NOTIFICATION_CHANNEL_ID);
            notificationManager.notify(Long.hashCode(System.currentTimeMillis()), builder.build());
        }
    }

    private boolean isNeedShowNotification(PopupWindowType popupType) {
        boolean isNeedShow = false;
        if (popupType == PopupWindowType.CL_CONNECT_FAILED
            || popupType == PopupWindowType.CL_CONNECT_LOST
            || popupType == PopupWindowType.CL_CONNECT_HIGHER_SYSTEM) {
            String topActivity = VideoResourceManager.getInstance().getTopStackInfos();
            LogUtil.info(TAG, "isNeedShowNotification topactivityname: " + topActivity);
            if (!TextUtils.isEmpty(topActivity)) {
                if (topActivity.equals(HMI_ACTIVITY_NAME)
                    || topActivity.equals(POPUP_ACTIVITY_NAME)
                    || topActivity.equals(CAMERA_ACTIVITY_NAME)) {
                    isNeedShow = false;
                } else {
                    isNeedShow = true;
                }
            }
        } else {
            isNeedShow = false;
        }
        LogUtil.info(TAG, "isNeedShowNotification isNeedShow is " + isNeedShow);
        return isNeedShow;
    }

    private boolean isNeedShowUnplug() {
        boolean isNeedShow = false;
        String topActivity = VideoResourceManager.getInstance().getTopStackInfos();
        LogUtil.info(TAG, "isNeedShowUnplug topactivityname: " + topActivity);
        if (!TextUtils.isEmpty(topActivity)) {
            if (topActivity.equals(HMI_ACTIVITY_NAME)) {
                isNeedShow = true;
            } else {
                isNeedShow = false;
            }
        }
        LogUtil.info(TAG, "isNeedShowUnplug isNeedShow is " + isNeedShow);
        return isNeedShow;
    }
}
