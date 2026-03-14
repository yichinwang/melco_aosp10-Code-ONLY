/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.notification;

import android.app.Notification;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Point;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.os.SystemClock;
import android.text.TextUtils;
import android.widget.RemoteViews;

import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.android.systemui.service.statusbar.view.utils.AudioManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.android.systemui.service.statusbar.Constants.DISPLAY_TYPE_10_1_INCH_LAND;
import static com.android.systemui.service.statusbar.Constants.DISPLAY_TYPE_8_4_INCH;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
@SuppressWarnings("WeakerAccess")
public final class NotificationPopupManager {

    private static final String TAG = NotificationPopupManager.class.getSimpleName();
    private static final String HOME_NOTIFICATION_CHANNEL_ID = "HOME";
    private static final int PAGE_ADDED_NOTIFICATION_ID = 66666666;
    private static final int PENDING_POPUP_WAITING_TIME_MS = 500;
    private static final int PENDING_POPUP_MAX_TRIES = 6;
    private final int mNotificationPopupDefaultDurationSec;
    private final int mNotificationPopupMaxDurationSec;
    private final int mNotificationPopupMinDurationSec;
    private static final int POPUP_PRIORITY = 3;

    public static final String ACTION_POPUP_CLOSE = "com.android.systemui.service.statusbar.action.CLOSE_POPUP";
    static final String ACTION_POPUP_MAIN = "com.android.systemui.service.statusbar.action.MAIN_POPUP";
    static final String ACTION_POPUP_ACTION1 = "com.android.systemui.service.statusbar.action.ACTION1_POPUP";
    static final String ACTION_POPUP_ACTION2 = "com.android.systemui.service.statusbar.action.ACTION2_POPUP";
    static final int INVALID_RECEIPT_NUMBER = -1;

    private final Context mContext;
    private final Object mLock = new Object();
    private NotificationPopupDecorator mDecorator;
    private RemoteViews mRootViews;
    private PopupResultReceiver mPopupHandlingReceiver;
    private MeaaNotification mShownNotification;
    private final MeaaNotificationController mNotificationController;
    private MeaaNotification mAddPageLastShownNotification;
    private long mAddPageNotificationLastCall = -1;
    private Handler mUIHandler = new Handler(Looper.getMainLooper());

    NotificationPopupManager(Context context) {
        mContext = context;
        mNotificationController = SysUiServiceProvider.getComponent(context, MeaaNotificationController.class);
        recreateRootViews();
        mPopupHandlingReceiver = new PopupResultReceiver();

        mNotificationPopupMinDurationSec = mContext.getResources().getInteger(R.integer.notification_duration_min_sec);
        mNotificationPopupMaxDurationSec = mContext.getResources().getInteger(R.integer.notification_duration_max_sec);
        mNotificationPopupDefaultDurationSec = mContext.getResources().getInteger(R.integer.notification_duration_default_sec);
        registerReceiver();
    }

    private void registerReceiver() {
        GLog.d(TAG, "register popupHandlingReceiver");
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_POPUP_CLOSE);
        intentFilter.addAction(ACTION_POPUP_MAIN);
        intentFilter.addAction(ACTION_POPUP_ACTION1);
        intentFilter.addAction(ACTION_POPUP_ACTION2);
        if (mContext != null) {
            mContext.registerReceiver(mPopupHandlingReceiver, intentFilter);
        }
    }

    public void onConfigChanged() {
        recreateRootViews();
        GLog.d(TAG, "onConfigChanged(), mRootViews was re-created with resources of new theme");
    }

    private void recreateRootViews() {
        mRootViews = new RemoteViews(mContext.getPackageName(), R.layout.notification_popup);
        mDecorator = new NotificationPopupDecorator(mRootViews, mContext);
    }

    public final void showPopupNotification(final MeaaNotification meaaNotification) {
        mUIHandler.postAtTime(() -> showPopupNotification(meaaNotification, 0),
                SystemClock.uptimeMillis());
    }

    private void showPopupNotification(final MeaaNotification meaaNotification, final int tryNumber) {
        GLog.i(TAG, "showPopupNotification: notification = " + meaaNotification);
        if (isEmptyNotification(meaaNotification)) {
            return;
        }
        if (closePopup(mShownNotification)) {
            recreateRootViews();
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            List<Intent> intentList = mDecorator.attachNotificationToView(meaaNotification, reqInfo);
            showPopup(meaaNotification, intentList, reqInfo);
        } else {
            GLog.d(TAG, "showPopupNotification: failed to close notification, " +
                    "tryNumber = " + tryNumber);
            if (tryNumber < PENDING_POPUP_MAX_TRIES) {
                mUIHandler.postAtTime(() -> showPopupNotification(meaaNotification, tryNumber + 1),
                        SystemClock.uptimeMillis() + PENDING_POPUP_WAITING_TIME_MS);
            }
        }
    }

    public final void hidePopupNotification(MeaaNotification meaaNotification) {
        int receiptNumber = meaaNotification.getPopupServiceReceiptNumber();
        GLog.i(TAG, "hidePopupNotification =" + receiptNumber);
        closePopup(receiptNumber);
    }

    public final void hidePopupNotification(String packageName, int id) {
        synchronized (mLock) {
            if (mShownNotification == null) {
                return;
            }
            if (id == mShownNotification.getId() && packageName.equals(mShownNotification.getPackageName())) {
                hidePopupNotification(mShownNotification);
            }
        }
    }

    private boolean isEmptyNotification(MeaaNotification meaaNotification) {
        return TextUtils.isEmpty(meaaNotification.getTitle()) ||
                TextUtils.isEmpty(meaaNotification.getText());
    }

    private ExtPopupNotificationListener mListener = new ExtPopupNotificationListener() {
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            GLog.d(TAG, "onStateChanged " + displayStatus + " exp " + extInfo + " receiptNumber "  +receiptNumber);
            switch (displayStatus) {
                case PopupConstants.DISPLAY_STATUS_SHOW:
                    //no-op
                    break;
                case PopupConstants.DISPLAY_STATUS_DISPOSE:
                    onNotificationCanceled(receiptNumber);
                    break;
            }
        }

        @Override
        public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber,
                                                       int resourceId) {
            return null;
        }

        @Override
        public void onSeekBarProgressChanged(int a, int b, int c) {
        }
    };

    private void showPopup(final MeaaNotification meaaNotification, List<Intent> intentList,
                          ExtPopupReqInfo reqInfo) {
        GLog.i(TAG, "showPopup: MeaaNotification = " +meaaNotification);
        int popupIndentHeight = 0;
        String displayType = mContext.getResources().getString(R.string.display_type);
        if (TextUtils.equals(displayType, DISPLAY_TYPE_8_4_INCH)
                || TextUtils.equals(displayType, DISPLAY_TYPE_10_1_INCH_LAND)
                && !meaaNotification.hasBigStyle() && meaaNotification.getContentView() == null) {
            popupIndentHeight = mContext.getResources().getDimensionPixelSize(R.dimen.status_bar_height);
        }
        reqInfo.setShowPriority(POPUP_PRIORITY)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(retrieveDuration(meaaNotification))
                .setDisplayPosition(new Point(0, popupIndentHeight), true)
                .setContent(mRootViews)
                .setCanceledOnTouchOutside(meaaNotification.isCancelableByTouchOutside())
                .setUserOperation(true);

        try {
            PopupManager popupManager = SysUiServiceProvider.getComponent(mContext, PopupManager.class);
            if (popupManager != null) {
                int receiptNumber = popupManager.show(reqInfo, mListener);
                meaaNotification.setPopupServiceReceiptNumber(receiptNumber);
                popupManager.registerIntent(intentList, receiptNumber);
                mShownNotification = meaaNotification;
                if (meaaNotification.getChannelId().equals(HOME_NOTIFICATION_CHANNEL_ID)
                        && meaaNotification.getId() == PAGE_ADDED_NOTIFICATION_ID) {
                    mAddPageLastShownNotification = meaaNotification;
                    mAddPageNotificationLastCall = System.currentTimeMillis();
                }
            } else {
                GLog.w(TAG, "PopupManager disconnected");
            }
            GLog.d(TAG, "showPopup mReceiptNumber= " +
                    meaaNotification.getPopupServiceReceiptNumber());
        } catch (IllegalArgumentException e) {
            GLog.w(TAG, "IllegalArgumentException", e);
        } catch (RemoteException e) {
            GLog.w(TAG, "RemoteException");
        }
    }

    private int retrieveDuration(MeaaNotification meaaNotification) {
        int duration = meaaNotification.getDurationInSeconds();
        if (duration <= 0) {
            //not defined
            duration = mNotificationPopupDefaultDurationSec;
        } else if (duration < mNotificationPopupMinDurationSec) {
            duration = mNotificationPopupMinDurationSec;
        } else if (duration > mNotificationPopupMaxDurationSec) {
            duration = mNotificationPopupMaxDurationSec;
        }
        return duration;
    }

    private boolean closePopup(MeaaNotification meaaNotification) {
        synchronized (mLock) {
            return meaaNotification == null ||
                    closePopup(meaaNotification.getPopupServiceReceiptNumber());
        }
    }

    private boolean closePopup(int receiptNumber) {
        boolean isCancelSuccessful = false;
        try {
            PopupManager popupManager = SysUiServiceProvider.getComponent(mContext, PopupManager.class);
            if (popupManager != null) {
                isCancelSuccessful = popupManager.cancel(receiptNumber, true);
                GLog.d(TAG, "cancel for receipt: " + receiptNumber +
                        " isCancelSuccessful = " + isCancelSuccessful);
            } else {
                GLog.w(TAG, "PopupManager disconnected");
            }
        } catch (RemoteException e) {
            GLog.w(TAG, "failed to close a popup", e);
        }

        if (isCancelSuccessful) {
            onNotificationCanceled(receiptNumber);
        }
        return isCancelSuccessful;
    }

    private void onNotificationCanceled(int receiptNumber) {
        synchronized (mLock) {
            if (mShownNotification != null &&
                    mShownNotification.getPopupServiceReceiptNumber() == receiptNumber &&
                    mNotificationController != null) {
                if(mShownNotification.shouldAutoCancel()) {
                    GLog.w(TAG, "mNotificationController cancelNotification " + mNotificationController);
                    mNotificationController.removeNotification(mShownNotification
                            .getStatusBarNotification().getKey());
                }
                mShownNotification = null;
            }
        }
    }

    //keep it static
    public static final class PopupResultReceiver extends BroadcastReceiver {

        private Context mContext;
        @Override
        public void onReceive(Context context, Intent intent) {
            mContext = context;
            final String action = intent.getAction();
            GLog.d(TAG, "action= " + action);
            MeaaNotification meaaNotification;
            Notification.Action notificationAction;

            if (action == null) {
                return;
            }

            switch (action) {
                case ACTION_POPUP_MAIN:
                    meaaNotification = intent.getParcelableExtra(
                            NotificationPopupDecorator.EXTRA_NOTIFICATION);
                    if (meaaNotification != null) {
                        MeaaNotificationManager.getInstance().executeNotification(meaaNotification);
                    }
                    break;
                case ACTION_POPUP_ACTION1:
                case ACTION_POPUP_ACTION2:
                    meaaNotification = intent.getParcelableExtra(
                            NotificationPopupDecorator.EXTRA_NOTIFICATION);
                    notificationAction = intent.getParcelableExtra(
                            NotificationPopupDecorator.EXTRA_NOTIFICATION_ACTION);
                    if (meaaNotification != null && notificationAction != null) {
                        MeaaNotificationManager.getInstance()
                                .executeActionNotification(meaaNotification, notificationAction);
                    }
                    AudioManager.getInstance().playConfirmationTone();
                    closePopup(intent);
                    break;
                case ACTION_POPUP_CLOSE:
                    closePopup(intent);
                    break;
            }
        }

        private void closePopup(Intent intent) {
            PopupManager popupManager = SysUiServiceProvider.getComponent(mContext, PopupManager.class);
            if (popupManager != null) {
                int receiptNumber = popupManager.getReceiptNumber(intent);
                try {
                    boolean ret = popupManager.cancel(receiptNumber, true);
                    GLog.d(TAG, "cancel for receipt: " + receiptNumber + " ret = " + ret);
                } catch (RemoteException e) {
                    GLog.w(TAG, "failed to close a popup", e);
                }
            } else {
                GLog.d(TAG, "PopupManager disconnected");
            }
        }
    }

    /**
     * Updates last shown 'ADD PAGE' notification view whenever 'carInMotion' event triggers so that
     *  'REORDER PAGE' operation was disabled while the vehicle is in motion, enabled otherwise.
     * @param isCarInMotion indicates whether car is in motion or not.
     */
    public void updateVisibleNotification(boolean isCarInMotion) {
        GLog.i(TAG, "updateVisibleNotification: car in motion = " + isCarInMotion);
        if (mAddPageNotificationLastCall != -1 && mAddPageLastShownNotification != null && !isTimeoutExpired()) {
            updateLastShownNotification(isCarInMotion);
        }
    }

    private boolean isTimeoutExpired() {
        long displayingTimeRemains = System.currentTimeMillis() - mAddPageNotificationLastCall;
        GLog.i(TAG, "isTimeoutExpired: time remains = " + displayingTimeRemains);
        return displayingTimeRemains > mAddPageLastShownNotification.getDurationInSeconds() * 1000;
    }

    private void updateLastShownNotification(boolean isCarInMotion) {
        int receiptNumber = mAddPageLastShownNotification.getPopupServiceReceiptNumber();
        ExtPopupUpdateInfo updateInfo = mDecorator.updateNotificationPopupView(isCarInMotion);
        PopupManager popupManager = SysUiServiceProvider.getComponent(mContext, PopupManager.class);
        if (popupManager != null) {
            try {
                boolean updateResult = popupManager.update(receiptNumber, updateInfo);
                GLog.i(TAG, "updateLastShownNotification: result = " + updateResult);
            } catch (RemoteException e) {
                GLog.w(TAG, "updateLastShownNotification failed!", e);
            }
        }
    }
}
