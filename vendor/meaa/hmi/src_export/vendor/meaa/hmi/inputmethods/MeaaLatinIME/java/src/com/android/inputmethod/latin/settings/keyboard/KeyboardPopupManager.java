/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.inputmethod.latin.settings.keyboard;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Point;
import android.os.RemoteException;
import androidx.annotation.NonNull;
import android.util.Log;
import android.widget.RemoteViews;

import com.android.inputmethod.latin.R;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;

import static com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants.DISPLAY_STATUS_DISPOSE;

/**
 * Created by sergii.muzychuk@globallogic.com on 14.07.21.
 */
class KeyboardPopupManager {

    private static final String TAG = KeyboardPopupManager.class.getSimpleName();
    private static final String ACTION_POPUP_CLOSE = "com.android.inputmethod.latin.action.CLOSE_POPUP";
    private static final int POPUP_PRIORITY = 3;
    private static final int REQUEST_CODE = 0;
    private final PopupResultReceiver mResultReceiver;
    private int INVALID_RECEIPT_NUMBER = -1;
    private ExtPopupNotificationListener mListener;
    private int mReceiptNumber;
    private PlatformServicesManager mPlatformServicesManager;
    private PlatformServicesManager.ServiceStateChangedCallback mPopupServiceSubscriber;

    KeyboardPopupManager(Context context) {
        initListener();
        initPopupService(context);
        mResultReceiver = new PopupResultReceiver();
        context.registerReceiver(mResultReceiver, new IntentFilter(ACTION_POPUP_CLOSE));
    }

    private void initListener() {
        mListener = new ExtPopupNotificationListener() {
            @Override
            public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
                Log.d(TAG, "OnStateChanged: " +
                        "display status " + displayStatus +
                        " extInfo=" + extInfo +
                        " receiptNumber=" + receiptNumber);

                mReceiptNumber = DISPLAY_STATUS_DISPOSE == displayStatus ?
                        INVALID_RECEIPT_NUMBER :
                        receiptNumber;
            }
        };
    }

    private void initPopupService(Context context) {
        mPopupServiceSubscriber = binder -> {
                    GLog.d(TAG, "subscribePopupService binder = " + binder);
                    if (binder != null) {
                        PopupManager.setBinder(binder);
                    }
                };

        mPlatformServicesManager = new PlatformServicesManager(context);
        mPlatformServicesManager.subscribePopupService(mPopupServiceSubscriber);
    }

    public void destroy(Context context) {
        Log.d(TAG, "destroy: " + context);
        closePopup();
        context.unregisterReceiver(mResultReceiver);
        mPlatformServicesManager.unsubscribe(mPopupServiceSubscriber);
    }

    public void showLimitPopup(Context context) {
        closePopup();
        ExtPopupReqInfo info = createExtPopupReqInfoFromAppCode(context);
        if (info != null) {
            PopupManager popupManager = PopupManager.getInstance();
            try {
                mReceiptNumber = popupManager.show(info, mListener);
                Log.d(TAG, "showPopup: mReceiptNumber " + mReceiptNumber);
            } catch (RemoteException e) {
                Log.d(TAG, "showPopup: RemoteException" + e.getMessage());
            }
        }
    }

    private ExtPopupReqInfo createExtPopupReqInfoFromAppCode(Context context) {

        RemoteViews views = new RemoteViews(context.getPackageName(),
                R.layout.favorite_language_popup_limit_exit);

        boolean isFullScreen = context.getResources().getBoolean(R.bool.favorite_language_popup_is_fullscreen);
        int pointX = context.getResources().getDimensionPixelSize(R.dimen.favorite_language_popup_margin_start);
        int id = R.id.close_button;
        views.setOnClickPendingIntent(id, getClosePendingIntent(context));
        int[] ints = {id};
        ExtPopupReqInfo resultInfo = new ExtPopupReqInfo()
                .setContent(views)
                .setUserOperation(true)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayPosition(new Point(pointX, 0), isFullScreen)
                .setOperationEnabledParts(ints)
                .setOperationEnabled(true)
                .setShowPriority(POPUP_PRIORITY);
        return resultInfo;
    }

    private PendingIntent getClosePendingIntent(Context context) {
        return PendingIntent.getBroadcast(context, REQUEST_CODE,
                getCloseIntent(), PendingIntent.FLAG_UPDATE_CURRENT);
    }

    private void closePopup(int receiptNumber) {
        if (receiptNumber == INVALID_RECEIPT_NUMBER) {
            return;
        }
        try {
            final boolean ret = PopupManager.getInstance().cancel(receiptNumber, true);
            Log.d(TAG, "cancel for receipt: " + receiptNumber + " ret = " + ret);
        } catch (RemoteException e) {
            Log.d(TAG, "failed to close a popup");
        }
    }

    @NonNull
    private Intent getCloseIntent() {
        return PopupManager.getInstance().createIntent().setAction(ACTION_POPUP_CLOSE);
    }

    public void closePopup() {
        closePopup(mReceiptNumber);
    }

    class PopupResultReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            Log.d(TAG, "onReceive() called with: context = [" + context + "], intent = [" + intent + "]");
            if (mReceiptNumber != INVALID_RECEIPT_NUMBER) {
                closePopup();
                mReceiptNumber = INVALID_RECEIPT_NUMBER;
            }
        }
    }

}
