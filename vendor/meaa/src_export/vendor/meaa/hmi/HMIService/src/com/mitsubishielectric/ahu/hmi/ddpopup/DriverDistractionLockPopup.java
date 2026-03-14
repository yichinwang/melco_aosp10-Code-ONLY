/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.ddpopup;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.RemoteException;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.hmi.R;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

import static com.mitsubishielectric.ahu.hmi.ddpopup.Constants.INVALID_POSITION;
import static com.mitsubishielectric.ahu.hmi.ddpopup.Constants.POPUP_PRIORITY;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com)
 */

public class DriverDistractionLockPopup extends PopupBaseHandler implements PopupHandlerListener,
        ExtPopupNotificationListener, IDriverDistractionView {

    private static final String TAG = DriverDistractionLockPopup.class.getSimpleName();
    private static int sReceiptNumber = Constants.INVALID_RECEIPT;
    private static int sValidReceiptNumber = Constants.INVALID_RECEIPT;
    private static PopupManager sPopupManager;
    private static String sSource;
    private static boolean sIsRestricted = true;
    private static boolean sDDPopupShowInProgress;
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
    private IDriverDistractionPresenter mDriverDistractionPresenter;
    private Context mContext;
    private int mPendingIntentReqId = 0;
    private static final Object mStateLock = new Object();

    /**
     * @param context : Instance of Context.
     * @param source  : called from
     * @brief Constructor of DriverDistractionLockPopupHandler.
     */
    public DriverDistractionLockPopup(Context context, String source) {
        super(context);
        mContext = context;
        sPopupManager = PopupManager.getInstance();
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance(context);
        sSource = source;
    }

    /**
     * @param context : Instance of Context.
     * @brief Constructor of DriverDistractionLockPopupHandler.
     */
    public DriverDistractionLockPopup(Context context) {
        super(context);
        mContext = context;
        sPopupManager = PopupManager.getInstance();
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance(context);
        sSource = null;
    }

    /**
     * @param bundle : Instance of Bundle.
     * @return int : receipt number will be returned.
     * @brief Overridden method to show popup.
     */
    @Override
    public int showPopup(Bundle bundle) {
        synchronized (mStateLock) {
            if (sDDPopupShowInProgress) {
                GLog.d(TAG, "skip showing dd popup, request was already send");
                return Constants.INVALID_RECEIPT;
            }
        }
        GLog.d(TAG, "show dd popup");
        RemoteViews views;
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        int[] buttonIds;
        if (sPopupManager != null) {
            Intent closeIntent = sPopupManager.createIntent();
            closeIntent.setClass(mContext, DdlPopupReceiver.class);
            closeIntent.setAction(Constants.ACTION_DDL_BUTTON_CLICK_CLOSE);
            Intent okIntent = sPopupManager.createIntent();
            okIntent.setClass(mContext, DdlPopupReceiver.class);
            okIntent.setAction(Constants.ACTION_DDL_BUTTON_CLICK_OK);
            final PendingIntent onClickPendingIntentClose = PendingIntent
                    .getBroadcast(mContext, mPendingIntentReqId,
                            closeIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            mPendingIntentReqId++;
            final PendingIntent onClickPendingIntentOk = PendingIntent
                    .getBroadcast(mContext, mPendingIntentReqId,
                            okIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            mPendingIntentReqId++;
            mDriverDistractionPresenter.addDdStateChangeListener(this);
            if (mContext != null) {
                views = new RemoteViews(mContext.getPackageName(), R.layout.one_button_popup);
                if (mPopupPresenter != null) {
                    views.setOnClickPendingIntent(R.id.button_one, onClickPendingIntentOk);
                    views.setOnClickPendingIntent(R.id.image_view_icon_close,
                            onClickPendingIntentClose);
                    buttonIds = new int[]{R.id.button_one, R.id.image_view_icon_close};
                    reqInfo.setOperationEnabled(true);
                    reqInfo.setOperationEnabledParts(buttonIds);
                } else {
                    GLog.d(TAG, "Null mPopupPresenter");
                }
                reqInfo.setShowPriority(POPUP_PRIORITY)
                        .setRemovalType(PopupConstants.REMOVAL_TYPE_DISPOSE)
                        .setContent(views)
                        .setUserOperation(true)
                        .setCanceledOnTouchOutside(false)
                        .setDisplayTime(Constants.POPUP_DISPLAY_TIME_DEFAULT);
                mDriverDistractionPresenter.setDdPopupDisplayStatus(true);
                synchronized (mStateLock) {
                    sReceiptNumber = mPopupPresenter.showPopup(new PopupDataWrapper(reqInfo,
                            this, this,
                            POPUP_PRIORITY));
                    sDDPopupShowInProgress = true;
                    sPopupManager.registerIntent(okIntent, sReceiptNumber);
                    sPopupManager.registerIntent(closeIntent, sReceiptNumber);
                }
            } else {
                GLog.d(TAG, "mContext is null");
            }
        } else {
            GLog.d(TAG, "sPopupManager is null");
        }
        GLog.d(TAG, "showPopup(), sReceiptNumber = " +sReceiptNumber);
        return sReceiptNumber;
    }

    /**
     * @param displayStatus :  Popup display status
     * @param textInfo      :  Text info of the popup
     * @param receiptNumber : receipt number of the popup
     * @brief Method will be triggered onStateChanged of popup
     */
    @Override
    public void onStateChanged(int displayStatus, int textInfo, int receiptNumber) {
        GLog.d(TAG, " displayStatus = [" + displayStatus + "], extInfo = ["
                + textInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        synchronized (mStateLock) {
            if (displayStatus == PopupConstants.DISPOSE_TOUCH_OUTSIDE ||
                    displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                sDDPopupShowInProgress = false;
            }
        }
        sValidReceiptNumber = receiptNumber;
        ConcurrentHashMap<Integer, String> receiptCancelMap =
                mPopupPresenter.getReceiptCancelMapList();
        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
            sReceiptNumber = receiptNumber;
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            sReceiptNumber = INVALID_POSITION;
            sReceiptCancelMap.remove(receiptNumber);
            mDriverDistractionPresenter.setDdPopupDisplayStatus(false);
            mDriverDistractionPresenter.removeDdStateChangeListener(this);
            if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
                receiptCancelMap.remove(receiptNumber);
                mPopupPresenter.setReceiptCancelMapList(receiptCancelMap);
            }
        } else {
            GLog.d(TAG, "invalid status");
        }
        if (sReceiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                actionCancel();
            }
        } else {
            GLog.d(TAG, "not contain in static map");
        }
        if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                actionCancel();
            }
        } else {
            GLog.d(TAG, "not contain in local map");
        }
    }

    /**
     * @param i  : position in the listview
     * @param i1 :  receipt number of the popup
     * @param i2 :  resource id
     * @return PopupListItemViewInfo: instance of PopupListItemViewInfo will be returned.
     * @brief Method for populating each item in the popup listview
     */
    @Override
    public PopupListItemViewInfo onListViewGetView(int i, int i1, int i2) {
        return null;
    }

    /**
     * @param i  : position of seekbar
     * @param i1 : seekbar first position
     * @param i2 : seekbar second position
     * @brief Override method of ExtPopupNotificationListener
     */
    @Override
    public void onSeekBarProgressChanged(int i, int i1, int i2) {
        //Do Nothing
    }

    /**
     * @param receipt : Receipt number of popup
     * @brief Invoked when popup show method is invoked to popup service
     */
    @Override
    public void onPopupShowComplete(int receipt) {
        //Do Nothing
        GLog.d(TAG, "onPopupShowComplete(), sReceiptNumber = " + receipt);
        if (receipt != Constants.INVALID_RECEIPT) {
            sReceiptNumber = receipt;
        }
    }

    /**
     * @brief Method to perform cancel button click action
     */
    private static void actionCancel() {
        if (sPopupManager != null) {
            if (sReceiptNumber != Constants.INVALID_RECEIPT) {
                try {
                    GLog.d(TAG,"actionCancel source: " + sSource);
                    // Cancel popup
                    boolean returnValue = sPopupManager.cancel(sReceiptNumber, true);
                    if (!returnValue) {
                        sReceiptCancelMap.put(sReceiptNumber, Constants.CANCEL_POPUP);
                    }
                    GLog.d(TAG, "return " + returnValue);
                } catch (RemoteException remoteException) {
                    // Error handling
                }
            } else {
                GLog.d(TAG, "sReceiptNumber = " + sReceiptNumber);
            }
        } else {
            GLog.d(TAG, "Null Popup Manager");
        }
    }

    /**
     * @param judgementType : judgementType Type of Driver Distraction is 3
     * @param state         : State of Driver Distraction zero/one
     * @brief Method to change the driver distraction status .
     */
    public void onDdStateChanged(int judgementType, int state) {
        GLog.d(TAG, "JudgementState: "
                + judgementType + "   JudgementState: " + state);
        if (state == Constants.DRIVER_DISTRACTION_STATE_RESTRICTED) {
            sIsRestricted = true;
        } else {
            sIsRestricted = false;
            actionCancel();
        }
    }

    /**
     * @brief Receiver class for actions from driver distraction popup
     */
    public static class DdlPopupReceiver extends BroadcastReceiver {

        private static final String TAG = DdlPopupReceiver.class.getSimpleName();

        /**
         * @brief Default constructor.
         */
        public DdlPopupReceiver() {
            //Do nothing
        }

        /**
         * @param context : Instance of Context.
         * @param intent  : Instance of Intent.
         * @brief Overridden method to for receiving broadcast.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null && intent.getAction() != null) {
                GLog.d(TAG, " onReceive: " + intent.getAction());
                GLog.d(TAG, " onReceive:sReceiptNumber-: " + sReceiptNumber);
                if (sReceiptNumber == Constants.INVALID_RECEIPT) {
                    sReceiptNumber = sValidReceiptNumber;
                }
                GLog.d(TAG, " onReceive:validReceiptNumber-: " + sReceiptNumber);
                String action = intent.getAction();
                if (Constants.ACTION_DDL_BUTTON_CLICK_OK.equals(action)
                        || Constants.ACTION_DDL_BUTTON_CLICK_CLOSE.equals(action)) {
                    actionCancel();
                } else {
                    GLog.d(TAG, "onReceive: invalid action");
                }
            } else {
                GLog.d(TAG, "Null intent or Action" + intent);
            }
        }

    }
}