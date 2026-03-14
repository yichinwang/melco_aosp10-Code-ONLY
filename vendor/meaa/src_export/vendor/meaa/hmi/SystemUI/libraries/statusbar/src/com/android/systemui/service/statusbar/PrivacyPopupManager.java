/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Point;
import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import androidx.annotation.NonNull;
import android.view.View;
import android.widget.RemoteViews;

import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.service.statusbar.privacy.PrivacyPopupTypeFactory;
import com.android.systemui.service.statusbar.privacy.PrivacyPopupTypeParams;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupObserver;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupStatus;

import com.mitsubishielectric.ahu.hmi.support.systemui.IPrivacyCallback;
import com.mitsubishielectric.ahu.hmi.support.systemui.privacy.EPrivacyPopupType;

import java.util.Locale;

import static com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants.DISPLAY_STATUS_DISPOSE;
import static com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants.DISPLAY_STATUS_REMAIN;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com> on 25/03/20.
 */

public final class PrivacyPopupManager {
    private static final String TAG = PrivacyPopupManager.class.getSimpleName();
    private static final int PRIVACY_POPUP_DURATION_SEC = 5;
    private static final int REQUEST_CODE = 11;
    private static final int POPUP_PRIORITY = 7;
    private static final int INVALID_RECEIPT_NUMBER = -1;
    private static final int INVALID_DISPLAY_STATUS = -1;
    private static final int INVALID_EXT_INFO = -1;
    private static final String ACTION_POPUP_CLOSE =
            "com.android.systemui.service.statusbar.privacy.action.CLOSE_POPUP";
    private static final boolean IS_USER_OPERATION = true;
    /*
    In case of layout size (width and height)
    and actual rect of show popup
    are slightly different (1px)
    that's why use this delta
     */
    private static final int DELTA_IN_PX = 5;
    private static PrivacyPopupManager sInstance;
    private final RemoteCallbackList<IPrivacyCallback> mPrivacyCallbacks =
            new RemoteCallbackList<IPrivacyCallback>();

    private Context mContext;
    private BroadcastReceiver mResultReceiver;
    private ExtPopupReqInfo mExtPopupReqInfo;
    private ExtPopupReqInfo mExtRegularPopupReqInfo;
    private ExtPopupReqInfo mExtFullScreenPopupReqInfo;
    private int mReceiptNumber;
    private boolean mIsPopupFullscreen;
    private int mTitleResourceId;
    private int mDescriptionFirstResourceId;
    private int mDescriptionSecondResourceId;
    private int mDescriptionHelpResourceId;
    private int mDescriptionManualResourceId;
    private int mDisplayStatus = INVALID_DISPLAY_STATUS;
    private int mExtInfo = INVALID_EXT_INFO;
    private RemoteViews mRemoteViews;
    private PlatformServicesManager mPlatformServicesManager;
    private IInfotainmentStateManagerService mIsmService;
    private int mWidth;
    private int mHeight;
    private PrivacyPopupManagerListener mPrivacyPopupManagerListener;

    public static PrivacyPopupManager getInstance() {
        if (sInstance == null) {
            sInstance = new PrivacyPopupManager();
        }
        return sInstance;
    }

    private PrivacyPopupManager() {
        mReceiptNumber = INVALID_RECEIPT_NUMBER;
    }

    public void init(@NonNull Context context) {
        mContext = context;
        mResultReceiver = new PopupResultReceiver();
        registerResultReceiver();
        initPlatformServicesManager();
    }

    private void initPlatformServicesManager() {
        GLog.i(TAG, "initPlatformServicesManager()");
        mPlatformServicesManager = SysUiServiceProvider.getComponent(mContext, PlatformServicesManager.class);
        GLog.i(TAG, "subscribeISMService()");
        mPlatformServicesManager.subscribeISMService(mStateChangedCallback);
    }

    public void onDestroy() {
        if (mResultReceiver != null) {
            mContext.unregisterReceiver(mResultReceiver);
            mResultReceiver = null;
        }
        mPrivacyCallbacks.kill();
        if (mPlatformServicesManager != null) {
            mPlatformServicesManager.unsubscribe(mStateChangedCallback);
        }
        mPlatformServicesManager = null;
        mIsmService = null;
        mPrivacyPopupManagerListener = null;
    }

    public void showPrivacyPopup(EPrivacyPopupType popupType, boolean mode) {
        String log = String.format(Locale.US,
                "showPrivacyPopup(): popupType (%s), geolocation mode (%b), popup size fullscreen (%b)",
                popupType.name(), mode, mIsPopupFullscreen);
        GLog.d(TAG, log);

        mExtPopupReqInfo = mIsPopupFullscreen ? getFullScreenExtPopupReqInfo() : getRegularExtPopupReqInfo();
        mRemoteViews = setRemoteViews(popupType, mode);

        mExtPopupReqInfo.setContent(mRemoteViews);

        closePopup();

        try {
            PopupManager popupManager = SysUiServiceProvider.getComponent(mContext, PopupManager.class);
            if (popupManager != null) {
                GLog.d(TAG, "showPrivacyPopup extPopupReqInfo=" + mExtPopupReqInfo);
                popupManager.addObserver(mPopupObserver);
                mReceiptNumber = popupManager.show(mExtPopupReqInfo, mListener);
                popupManager.registerIntent(getCloseIntent(), mReceiptNumber);
            } else {
                GLog.w(TAG, "showPopup popupManager == null");
            }
        } catch (RemoteException | IllegalArgumentException e) {
            GLog.w(TAG, "IllegalArgumentException | RemoteException" );
        }
    }

    private ExtPopupReqInfo getRegularExtPopupReqInfo() {
        if (mExtRegularPopupReqInfo == null) {
            mExtRegularPopupReqInfo = createPrivacyPopupReqInfo();
        }
        return mExtRegularPopupReqInfo;
    }

    private ExtPopupReqInfo getFullScreenExtPopupReqInfo() {
        if (mExtFullScreenPopupReqInfo == null) {
            mExtFullScreenPopupReqInfo = createPrivacyPopupReqInfo();
            mExtFullScreenPopupReqInfo.setDisplayPosition(new Point(), true);
        }
        return mExtFullScreenPopupReqInfo;
    }

    private ExtPopupReqInfo createPrivacyPopupReqInfo() {
        final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();

        reqInfo.setShowPriority(POPUP_PRIORITY)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(PRIVACY_POPUP_DURATION_SEC)
                .setUserOperation(IS_USER_OPERATION)
                .setOperationEnabledParts(getIds());

        return reqInfo;
    }

    private RemoteViews setRemoteViews(EPrivacyPopupType popupType, boolean mode) {
        defineResources(popupType, mode);
        PendingIntent onClickPendingIntentClose = getPendingIntent();

        mRemoteViews = new RemoteViews(mContext.getPackageName(), R.layout.privacy_popup);

        if (mIsPopupFullscreen) {
            mRemoteViews.setViewVisibility(R.id.privacy_popup_fullscreen_background, View.VISIBLE);
            mWidth = mContext.getResources().getDimensionPixelOffset(R.dimen.privacy_popup_fullscreen_width);
            mHeight = mContext.getResources().getDimensionPixelOffset(R.dimen.privacy_popup_fullscreen_height);
        } else {
            mWidth = mContext.getResources().getDimensionPixelOffset(R.dimen.privacy_popup_width);
            mHeight = mContext.getResources().getDimensionPixelOffset(R.dimen.privacy_popup_height);
            mRemoteViews.setViewVisibility(R.id.privacy_popup_fullscreen_background, View.GONE);
        }
        GLog.d(TAG, "showPrivacyPopup: width: "+ mWidth + "; height:" + mHeight);
        mRemoteViews.setViewVisibility(R.id.privacy_popup_description_manual,
                popupType != EPrivacyPopupType.SOS_FOR_332 ? View.VISIBLE : View.GONE);
        mRemoteViews.setViewVisibility(R.id.privacy_popup_description_help,
                popupType == EPrivacyPopupType.SOS_WITH_HELP ? View.VISIBLE : View.GONE);

        mRemoteViews.setTextViewText(R.id.privacy_popup_title, mContext.getText(mTitleResourceId));
        mRemoteViews.setTextViewText(R.id.privacy_popup_description_first,
                mContext.getText(mDescriptionFirstResourceId));
        mRemoteViews.setTextViewText(R.id.privacy_popup_description_second,
                mContext.getText(mDescriptionSecondResourceId));

        if (popupType != EPrivacyPopupType.SOS_FOR_332) {
            mRemoteViews.setTextViewText(R.id.privacy_popup_description_manual,
                    mContext.getText(mDescriptionManualResourceId));
        }

        if (popupType == EPrivacyPopupType.SOS_WITH_HELP) {
            mRemoteViews.setTextViewText(R.id.privacy_popup_description_help,
                    mContext.getText(mDescriptionHelpResourceId));
        }

        mRemoteViews.setOnClickPendingIntent(R.id.privacy_popup_close, onClickPendingIntentClose);
        mRemoteViews.setOnClickPendingIntent(R.id.privacy_popup_ok_button, onClickPendingIntentClose);

        return mRemoteViews;
    }

    private void defineResources(EPrivacyPopupType popupType, boolean mode) {

        PrivacyPopupTypeParams privacyPopupTypeParams = PrivacyPopupTypeFactory.create(popupType);

        mTitleResourceId = mode ?
                privacyPopupTypeParams.getTitleOnResId() :
                privacyPopupTypeParams.getTitleOffResId();

        mDescriptionFirstResourceId = mode ?
                privacyPopupTypeParams.getBodyFirstOnResId() :
                privacyPopupTypeParams.getBodyFirstOffResId();

        mDescriptionSecondResourceId = mode ?
                privacyPopupTypeParams.getBodySecondOnResId() :
                privacyPopupTypeParams.getBodySecondOffResId();

        mDescriptionManualResourceId = privacyPopupTypeParams.getBodyManualResId();
        mDescriptionHelpResourceId = privacyPopupTypeParams.getBodyHelpResId();
    }

    private PendingIntent getPendingIntent() {
        return PendingIntent.getBroadcast(mContext, REQUEST_CODE,
                getCloseIntent(), PendingIntent.FLAG_UPDATE_CURRENT);
    }

    @NonNull
    private Intent getCloseIntent() {
        PopupManager popupManager = SysUiServiceProvider.getComponent(mContext, PopupManager.class);
        if (popupManager != null) {
            return popupManager.createIntent().setAction(ACTION_POPUP_CLOSE);
        } else {
            GLog.d(TAG, "unable to create proper intent due to PopupManager == null");
            return new Intent();
        }
    }

    private int[] getIds() {
        return new int[]{R.id.privacy_popup_ok_button, R.id.privacy_popup_close};
    }

    private final PlatformServicesManager.ServiceStateChangedCallback mStateChangedCallback =
            new PlatformServicesManager.ServiceStateChangedCallback() {
        @Override
        public void onServiceStateChanged(IBinder binder) {
            if (binder != null) {
                mIsmService = IInfotainmentStateManagerService.Stub.asInterface(binder);
                GLog.d(TAG, "ISM Service connected");
                try {
                    mIsmService.subscribeSystemState(mISystemStateListener);
                } catch (RemoteException e) {
                    GLog.w(TAG, "Request to ISM failed");
                }
            } else {
                mIsmService = null;
                GLog.d(TAG, "ISM Service disconnected");
            }
        }
    };

    private final ISystemStateListener mISystemStateListener = new ISystemStateListener.Stub() {
        @Override
        public void onSystemStateChange(ESystemState eSystemState) throws RemoteException {
            GLog.d(TAG, "System state = " + eSystemState.name());
            if (eSystemState == ESystemState.FULL || eSystemState == ESystemState.TIMED) {
                String log = String.format(Locale.US,
                        "System state (%s), popup REGULAR size",
                        eSystemState.name());
                GLog.d(TAG, log);
                mIsPopupFullscreen = false;
            } else if (eSystemState == ESystemState.IDLE) {
                String log = String.format(Locale.US,
                        "System state (%s), popup FULLSCREEN size",
                        eSystemState.name());
                GLog.d(TAG, log);
                mIsPopupFullscreen = true;
            }
        }
    };

    private IPopupObserver.Stub mPopupObserver = new IPopupObserver.Stub() {
        @Override
        public void onChange(PopupStatus popupStatus) throws RemoteException {
            GLog.d(TAG, "onChange: " + popupStatus);
            if (isThisPopUp(popupStatus)) {
                GLog.d(TAG, new StringBuilder("onChange: rect:").append(popupStatus.getRect())
                        .append("; is user operation: ").append(popupStatus.isUserOperation())
                        .append("; show priority: ").append(popupStatus.getShowPriority())
                        .toString());
                PopupManager popupManager = SysUiServiceProvider
                        .getComponent(mContext, PopupManager.class);
                if (popupManager != null) {
                    popupManager.removeObserver(this);
                }

                if (mReceiptNumber != INVALID_RECEIPT_NUMBER) {
                    if (mPrivacyPopupManagerListener != null) {
                        mPrivacyPopupManagerListener.onShowPopup();
                    }
                    notifyPrivacyCallbacks(mDisplayStatus, mExtInfo);
                }
            }
        }

        private boolean isThisPopUp(PopupStatus popupStatus) {
            boolean result = popupStatus != null && popupStatus.isUserOperation() == IS_USER_OPERATION
                    && popupStatus.getShowPriority() == POPUP_PRIORITY
                    //todo may be remove check about size
                    && (popupStatus.getRect().right - popupStatus.getRect().left - mWidth) < DELTA_IN_PX
                    && (popupStatus.getRect().bottom - popupStatus.getRect().top - mHeight) < DELTA_IN_PX;
            GLog.d(TAG, "isThisPopUp: result:" + result);
            return result;
        }
    };

    private final ExtPopupNotificationListener mListener = new ExtPopupNotificationListener() {
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            GLog.d(TAG, "OnStateChanged: " +
                    "display status " + displayStatus +
                    " extInfo=" + extInfo +
                    " receiptNumber=" + receiptNumber);

            mDisplayStatus = displayStatus;
            mExtInfo = extInfo;
            if (DISPLAY_STATUS_DISPOSE == displayStatus || DISPLAY_STATUS_REMAIN == displayStatus) {
                mReceiptNumber = INVALID_RECEIPT_NUMBER;
                notifyPrivacyCallbacks(displayStatus, extInfo);
                if (mPrivacyPopupManagerListener != null) {
                    mPrivacyPopupManagerListener.onClosePopup();
                }
            } else {
                mReceiptNumber = receiptNumber;
            }
        }
    };

    private void notifyPrivacyCallbacks(int displayStatus, int extInfo) {
        synchronized (mPrivacyCallbacks) {
            int count = mPrivacyCallbacks.beginBroadcast();
            while (count > 0) {
                count--;
                final IPrivacyCallback callback = mPrivacyCallbacks.getBroadcastItem(count);
                if (callback != null) {
                    try {
                        callback.onStateChanged(displayStatus, extInfo);
                    } catch (RemoteException ignored) {
                        GLog.w(TAG, "RemoteException");
                    }
                }
            }
            mPrivacyCallbacks.finishBroadcast();
        }
    }

    public void cancelPopup() {
        closePopup();
    }

    private void closePopup() {
        if (mReceiptNumber != INVALID_RECEIPT_NUMBER) {
            closePopup(mReceiptNumber);
            mReceiptNumber = INVALID_RECEIPT_NUMBER;
        }
    }

    private void closePopup(Intent intent) {
        PopupManager popupManager = SysUiServiceProvider.getComponent(mContext, PopupManager.class);
        if (popupManager != null) {
            GLog.d(TAG, "close popup with intent: " + mReceiptNumber);
            int receiptNumber = popupManager.getReceiptNumber(intent);
            GLog.d(TAG, "receipt number from intent : " + receiptNumber);
            closePopup(mReceiptNumber);
        } else {
            GLog.w(TAG, "closePopup popupManager == null");
        }
    }

    private void closePopup(int receiptNumber) {
        if (mPrivacyPopupManagerListener != null) {
            mPrivacyPopupManagerListener.onClosePopup();
        }
        try {
            PopupManager popupManager = SysUiServiceProvider.getComponent(mContext, PopupManager.class);
            if (popupManager != null) {
                final boolean ret = popupManager.cancel(receiptNumber, true);
                GLog.d(TAG, "cancel for receipt: " + receiptNumber + " ret = " + ret);
            } else {
                GLog.w(TAG, "closePopup popupManager == null");
            }
        } catch (RemoteException e) {
            GLog.w(TAG, "failed to close a popup");
        }
    }

    public void registerPrivacyCallback(IPrivacyCallback callback) {
        try {
            callback.onStateChanged(mDisplayStatus, mExtInfo);
        } catch (RemoteException ignored) {
            GLog.w(TAG, "RemoteException");
        }
        mPrivacyCallbacks.register(callback);
    }

    private void registerResultReceiver() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_POPUP_CLOSE);
        final Context context = mContext;
        if (context != null) {
            context.registerReceiver(mResultReceiver, intentFilter);
            GLog.d(TAG, "register PopupResultReceiver");
        }
    }

    public void setPrivacyPopupManagerListener(PrivacyPopupManagerListener privacyPopupManagerListener) {
        mPrivacyPopupManagerListener = privacyPopupManagerListener;
    }

    class PopupResultReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            GLog.d(TAG, "onReceive() called with: context = [" + context + "], intent = [" + intent + "]");
            closePopup(intent);
        }
    }

    interface PrivacyPopupManagerListener {
        void onShowPopup();
        void onClosePopup();
    }
}
