/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.view.notificationlist;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Point;
import android.os.RemoteException;
import android.text.TextUtils;
import android.view.View;
import android.widget.RemoteViews;

import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;

import java.util.ArrayList;
import java.util.List;

import static com.android.systemui.service.statusbar.Constants.DISPLAY_TYPE_8_4_INCH;
import static com.android.systemui.service.statusbar.Constants.DISPLAY_TYPE_10_1_INCH_LAND;

import static com.android.systemui.service.statusbar.notification.NotificationPopupManager.ACTION_POPUP_CLOSE;

/**
 * Created by maksym.s.moroz@globallogic.com on 08.05.19.
 */
class UndoDeletionPopupHelper {
    private static final String TAG = UndoDeletionPopupHelper.class.getSimpleName();
    private static final int REQUEST_CODE = 14;
    private static final int POPUP_PRIORITY = 3;
    private static final int INVALID_RECEIPT_NUMBER = -1;

    private final Context mContext;
    private ExtPopupReqInfo mExtPopupReqInfo;
    private final List<Intent> mIntents = new ArrayList<>();
    private int mReceiptNumber;
    private final int mDisplayTime;

    UndoDeletionPopupHelper(Context context) {
        mContext = context;
        mDisplayTime = mContext.getResources().getInteger(R.integer.undo_deletion_popup_timeout_sec);
    }

    private ExtPopupReqInfo createPopupReqInfo(RemoteViews remoteViews, String intent) {
        int popupIndentHeight = mContext.getResources()
                .getDimensionPixelSize(R.dimen.notification_popup_margin_top);

        final Intent onClickIntentClose = new Intent(ACTION_POPUP_CLOSE);
        final PendingIntent onClickPendingIntentClose = PendingIntent.getBroadcast(mContext, REQUEST_CODE,
                onClickIntentClose, PendingIntent.FLAG_UPDATE_CURRENT);

        final Intent onClickIntentUndoDeletion = new Intent(intent);
        final PendingIntent onClickPendingIntentUndoDeletion = PendingIntent.getBroadcast(mContext, REQUEST_CODE,
                onClickIntentUndoDeletion, PendingIntent.FLAG_UPDATE_CURRENT);

        remoteViews.setOnClickPendingIntent(R.id.close_button_icon, onClickPendingIntentClose);
        remoteViews.setOnClickPendingIntent(R.id.action_undo, onClickPendingIntentUndoDeletion);

        final int[] ids = {R.id.close_button_icon, R.id.action_undo};
        mIntents.add(onClickIntentClose);
        mIntents.add(onClickIntentUndoDeletion);

        final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        reqInfo.setShowPriority(POPUP_PRIORITY)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(mDisplayTime)
                .setDisplayPosition(new Point(0, popupIndentHeight), true)
                .setContent(remoteViews)
                .setUserOperation(true)
                .setOperationEnabledParts(ids)
                .setCanceledOnTouchOutside(true);

        return reqInfo;
    }

    private final ExtPopupNotificationListener mListener = new ExtPopupNotificationListener() {
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            switch (displayStatus) {
                case PopupConstants.DISPLAY_STATUS_SHOW:
                    mReceiptNumber = receiptNumber;
                    break;
                case PopupConstants.DISPLAY_STATUS_DISPOSE:
                    mReceiptNumber = INVALID_RECEIPT_NUMBER;
                    break;
            }
        }
    };
    void showUndoDeletionPopUp(String title, String text, String intent) {
        if (mReceiptNumber != INVALID_RECEIPT_NUMBER) {
            closePopup(mReceiptNumber);
        }

        if (mExtPopupReqInfo == null) {
            final RemoteViews remoteViews;

            if (!TextUtils.isEmpty(text)) {
                remoteViews = new RemoteViews(mContext.getPackageName(), R.layout.undo_deletion_pop_up);
            } else {
                remoteViews = new RemoteViews(mContext.getPackageName(), R.layout.undo_deletion_pop_up_single_line);
            }

            String displayType = mContext.getResources().getString(R.string.display_type);

            if (!TextUtils.isEmpty(text)) {
                remoteViews.setTextViewText(R.id.notification_text, text);
                if (displayType.equals(DISPLAY_TYPE_8_4_INCH)) {
                    title = text;
                }
            }

            remoteViews.setTextViewText(R.id.notification_title, title);

            mExtPopupReqInfo = createPopupReqInfo(remoteViews, intent);
        }

        try {
            PopupManager popupManager = SysUiServiceProvider.getComponent(mContext, PopupManager.class);
            if (popupManager != null) {
                mReceiptNumber = popupManager.show(mExtPopupReqInfo, mListener);
                popupManager.registerIntent(mIntents, mReceiptNumber);
            } else {
                GLog.d(TAG, "popupManager == null");
            }
        } catch (IllegalArgumentException e) {
            GLog.w(TAG, "IllegalArgumentException", e);
        } catch (RemoteException e) {
            GLog.w(TAG, "Failed to show a popup");
        } finally {
            clearPopupReqInfo();
        }
    }


    void showUndoDeletionNotificationPopUp(String title, String intent) {
        if (mReceiptNumber != INVALID_RECEIPT_NUMBER) {
            closePopup(mReceiptNumber);
        }

        if (mExtPopupReqInfo == null) {
            final RemoteViews remoteViews;
            String displayType = mContext.getResources().getString(R.string.display_type);
            if (displayType.equals(DISPLAY_TYPE_8_4_INCH) || displayType.equals(DISPLAY_TYPE_10_1_INCH_LAND) ) {
                remoteViews = new RemoteViews(mContext.getPackageName(), R.layout.undo_deletion_notification_popup_single_line);
            } else {
                remoteViews = new RemoteViews(mContext.getPackageName(), R.layout.undo_deletion_pop_up_single_line);
            }
            remoteViews.setTextViewText(R.id.notification_title, title);
            mExtPopupReqInfo = createPopupReqInfo(remoteViews, intent);
        }

        try {
            PopupManager popupManager = SysUiServiceProvider.getComponent(mContext, PopupManager.class);
            if (popupManager != null) {
                mReceiptNumber = popupManager.show(mExtPopupReqInfo, mListener);
                popupManager.registerIntent(mIntents, mReceiptNumber);
            } else {
                GLog.d(TAG, "popupManager == null");
            }
        } catch (IllegalArgumentException e) {
            GLog.w(TAG, "IllegalArgumentException", e);
        } catch (RemoteException e) {
            GLog.w(TAG, "Failed to show a popup");
        } finally {
            clearPopupReqInfo();
        }
    }

    void closePopup(Intent intent) {
        PopupManager popupManager = SysUiServiceProvider.getComponent(mContext, PopupManager.class);
        if (popupManager != null) {
            final int receiptNumber = popupManager.getReceiptNumber(intent);
            closePopup(receiptNumber);
        } else {
            GLog.d(TAG, "popupManager != null");
        }
    }

    private void clearPopupReqInfo() {
        if (mExtPopupReqInfo != null) {
            mExtPopupReqInfo = null;
        }
    }

    private void closePopup(int receiptNumber) {
        if (receiptNumber == INVALID_RECEIPT_NUMBER) {
            GLog.w(TAG, "closePopup(receiptNumber):" +
                    " Attempt to hide popup notification with invalid receipt number");
            return;
        }
        try {
            PopupManager popupManager = SysUiServiceProvider.getComponent(mContext, PopupManager.class);
            if (popupManager != null) {
                popupManager.cancel(receiptNumber, true);
            } else {
                GLog.d(TAG, "popupManager == null");
            }
        } catch (RemoteException e) {
            GLog.w(TAG, "Failed to close a popup", e);
        }
    }
}
