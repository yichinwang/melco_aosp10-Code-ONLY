/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.common.appsdisabler;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Point;
import android.os.RemoteException;
import android.widget.RemoteViews;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import static com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants.DISPLAY_STATUS_DISPOSE;

/**
 * Created by Yelyzaveta Arkhypska (yelyzaveta.arkhypska@globallogic.com)
 */
public class DisabledAppsPopupManager {
    private static final String TAG = DisabledAppsPopupManager.class.getSimpleName();
    private static final String ACTION_POPUP_CLOSE = "com.mitsubishielectric.ahu.appdrawer.action.CLOSE_POPUP";
    private static final int POPUP_PRIORITY = 9;
    private static final int REQUEST_CODE = 0;
    private static final int INVALID_RECEIPT_NUMBER = -1;
    private static final int POPUP_TIME_OUT = 3;

    private static DisabledAppsPopupManager sInstance;
    private Map<AppCode, Integer> mLayoutIdToAppCodeMap;
    private static int[] mCloseButtonsIds;
    private static int[] mTextViewBasePopupMessagesIds;
    private int mReceiptNumber;
    private BroadcastReceiver mResultReceiver;

    private PlatformServicesManager mPlatformServicesManager;

    private Queue<Integer> mReceiptNumberList;
    private OnDisablePopupListener mOnDisablePopupListener;

    public static DisabledAppsPopupManager getInstance() {
        if (sInstance == null) {
            sInstance = new DisabledAppsPopupManager();
        }
        return sInstance;
    }

    private PlatformServicesManager.ServiceStateChangedCallback mPopupServiceSubscriber =
            binder -> {
                GLog.d(TAG, "subscribePopupService binder = " + binder);
                if (binder != null) {
                    PopupManager.setBinder(binder);

                    if (mOnDisablePopupListener != null) {
                        GLog.d(TAG, "subscribePopupService: notify listener onReady" );
                        mOnDisablePopupListener.onReady();
                    }
                } else {
                    if (mOnDisablePopupListener != null) {
                        GLog.d(TAG, "subscribePopupService: notify listener onFail" );
                        mOnDisablePopupListener.onFail();
                    }
                }
            };

    private DisabledAppsPopupManager() {
    }

    public void init(@NonNull Context context,
                     Map<AppCode, Integer> layoutIdToAppCode,
                     int[] closeButtonsIds,
                     int[] textViewBasePopupMessagesIds) {
        GLog.d(TAG, "init: sInstance" + sInstance);
        mLayoutIdToAppCodeMap = layoutIdToAppCode;
        mCloseButtonsIds = closeButtonsIds;
        mTextViewBasePopupMessagesIds = textViewBasePopupMessagesIds;
        mReceiptNumberList = new LinkedList<>();

        mPlatformServicesManager = new PlatformServicesManager(context);
        mPlatformServicesManager.subscribePopupService(mPopupServiceSubscriber);

        mResultReceiver = new PopupResultReceiver();
        context.registerReceiver(mResultReceiver, new IntentFilter(ACTION_POPUP_CLOSE));
    }

    private final ExtPopupNotificationListener mListener = new ExtPopupNotificationListener() {
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            GLog.d(TAG, "OnStateChanged: " +
                    "display status " + displayStatus +
                    " extInfo=" + extInfo +
                    " receiptNumber=" + receiptNumber);

            if (displayStatus == DISPLAY_STATUS_DISPOSE) {
                mReceiptNumber = INVALID_RECEIPT_NUMBER;
                mReceiptNumberList.remove(receiptNumber);
            } else {
                mReceiptNumber = receiptNumber;
            }
            if (mOnDisablePopupListener != null && mReceiptNumber == INVALID_RECEIPT_NUMBER) {
                mOnDisablePopupListener.onClose();
            }
        }
    };

    public void showPopup(Context context, int code, @Nullable String appName) {
        if (mResultReceiver == null) {
            GLog.d(TAG, "Usage without initialization");
        }

        Set<AppCode> appCodes = new HashSet<>();
        for (AppCode appCode : AppCode.values()) {
            if (appCode.equals(AppCode.AVAILABLE)) {
                continue;
            }
            if ((code & appCode.mAppCode) == appCode.mAppCode) {
                GLog.d(TAG, "add code to show " + appCode);
                appCodes.add(appCode);
            }
        }

        for (AppCode codeNew : appCodes) {
            showPopupByAppCode(context, codeNew, appName);
        }
    }

    public int getPopupQueueSize() {
        return mReceiptNumberList.size();
    }

    private void showPopupByAppCode(Context context, AppCode code, @Nullable String appName) {
        if (code == null) {
            GLog.d(TAG, "showPopup: code is null");
            return;
        }

        ExtPopupReqInfo info = createExtPopupReqInfoFromAppCode(context, code, appName);
        if (info != null) {
            PopupManager popupManager = PopupManager.getInstance();
            try {
                mReceiptNumber = popupManager.show(info, mListener);
                mReceiptNumberList.add(mReceiptNumber);
                popupManager.registerIntent(getCloseIntent(), mReceiptNumber);
                GLog.d(TAG, "showPopup: mReceiptNumber " + mReceiptNumber);
            } catch (RemoteException e) {
                if (mOnDisablePopupListener != null) {
                    mOnDisablePopupListener.onFail();
                }
                GLog.d(TAG, "showPopup: RemoteException" + e.getMessage());
            }
        }
    }

    private ExtPopupReqInfo createExtPopupReqInfoFromAppCode(Context context, AppCode appCode,
                                                             @Nullable String appName) {
        Integer layoutId = mLayoutIdToAppCodeMap.get(appCode);
        if (layoutId == null) {
            GLog.d(TAG, "createExtPopupReqInfoFromAppCode: layoutId is null");
            return null;
        }

        RemoteViews views = new RemoteViews(context.getPackageName(), layoutId);
        if (appCode == AppCode.ECALL_ACTIVE || appCode == AppCode.ECALL_ERR) {
            CallTypePopupInfo typePopup = new CallTypePopupInfo(appCode);
            typePopup.fillInPopupMessages(context, views, appName);
        }

        for (int id : mCloseButtonsIds) {
            views.setOnClickPendingIntent(id, getClosePendingIntent(context));
        }

        ExtPopupReqInfo resultInfo = new ExtPopupReqInfo();
        resultInfo.setUserOperation(true)
                .setContent(views)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayPosition(new Point(0, 0))
                .setCanceledOnTouchOutside(false)
                .setOperationEnabledParts(mCloseButtonsIds)
                .setOperationEnabled(true)
                .setShowPriority(POPUP_PRIORITY);

        if (appCode != AppCode.GPS_ERR) {
            resultInfo.setDisplayTime(POPUP_TIME_OUT);
        }

        return resultInfo;
    }

    private void closePopup(int receiptNumber) {
        try {
            final boolean ret = PopupManager.getInstance().cancel(receiptNumber, true);
            GLog.d(TAG, "cancel for receipt: " + receiptNumber + " ret = " + ret);
        } catch (RemoteException e) {
            GLog.d(TAG, "failed to close a popup");
        }
    }

    private PendingIntent getClosePendingIntent(Context context) {
        return PendingIntent.getBroadcast(context, REQUEST_CODE,
                getCloseIntent(), PendingIntent.FLAG_UPDATE_CURRENT);
    }

    @NonNull
    private Intent getCloseIntent() {
        return PopupManager.getInstance().createIntent().setAction(ACTION_POPUP_CLOSE);
    }

    public void onDestroy(Context context) {
        unregisterPopupResultReceiver(context);
        unregisterPopupService();
    }

    private void unregisterPopupResultReceiver(Context context) {
        try {
            context.unregisterReceiver(mResultReceiver);
        } catch (Exception e) {
            GLog.d(TAG, "Trying to unregister receiver that was not registered");
        }
    }

    private void unregisterPopupService() {
        try {
            mPlatformServicesManager.unsubscribe(mPopupServiceSubscriber);
        } catch (Exception e) {
            GLog.d(TAG, "Trying to unsubscribe service that was not subscribed");
        }
    }

    public void setOnDisableAppPopupListener(OnDisablePopupListener onDisablePopupListener) {
        mOnDisablePopupListener = onDisablePopupListener;
    }

    static class CallTypePopupInfo {
        private final AppCode mAppCode;

        private CallTypePopupInfo(AppCode appCode) {
            mAppCode = appCode;
        }

        void fillInPopupMessages(Context context, @NonNull RemoteViews views,
                                 @Nullable String appName) {
            int firstMessageResId;
            int secondMessageResId;
            if (mAppCode == AppCode.ECALL_ACTIVE) {
                firstMessageResId = hmi.common.resources.R.string.phone_emergency_call_popup;
                secondMessageResId = hmi.common.resources.R.string.phone_emergency_call_popup_second_text;
                String secondMessage = String.format(
                        context.getResources().getString(secondMessageResId), appName);
                views.setCharSequence(mTextViewBasePopupMessagesIds[1], "setText",
                        secondMessage);
            } else {
                firstMessageResId = hmi.common.resources.R.string.tbm_emergency_call_popup;
            }
            String firstMessage =
                    String.format(context.getResources().getString(firstMessageResId), appName);
            views.setCharSequence(mTextViewBasePopupMessagesIds[0], "setText",
                    firstMessage);
        }
    }

    class PopupResultReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            GLog.d(TAG, "onReceive() called with: context = [" + context + "], intent = [" + intent + "]");
            Integer topPopupReceiptNumber = mReceiptNumberList.poll();
            if (topPopupReceiptNumber != null) {
                closePopup(topPopupReceiptNumber);
            }
        }
    }


    public enum AppCode {
        AVAILABLE(0x00000000),
        APKHASH_ERR(0x00000001),   // APK Hash Unmatch error
        SIGNATURE_ERR(0x00000002),   // FCA Signature error
        AOTA_UPDATE(0x00000004),
        INITIALIZING(0x00000008),   // Automatically restoring at bootup
        TBM_UPDATE(0x00000100),
        WIFI_ERR(0x00010000),
        SYSTEM_ERR(0x00020000),
        GPS_ERR(0x00040000),
        ECALL_ERR(0x00100000),
        ECALL_ACTIVE(0x00200000);

        public final int mAppCode;

        AppCode(int appCode) {
            mAppCode = appCode;
        }

        public static AppCode getValueByAppCode(int appCode) {
            for (AppCode e : values()) {
                if (e.mAppCode == appCode) {
                    return e;
                }
            }
            return null;
        }
    }

    public interface OnDisablePopupListener {
        void onReady();
        void onClose();
        void onFail();
    }
}
