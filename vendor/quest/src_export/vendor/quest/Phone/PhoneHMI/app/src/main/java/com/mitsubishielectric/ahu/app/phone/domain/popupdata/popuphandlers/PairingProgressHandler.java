/**
 * @file        PairingProgressHandler.java
 * @brief       Class used to handle pairing progress screen.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.RemoteViews;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupHandlerListener;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupObject;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDriverDistractionView;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;

/**
 * @brief Class used to handle pairing progress screen.
 */
public class PairingProgressHandler extends PopupBaseHandler implements
        ExtPopupNotificationListener, PopupHandlerListener, IDriverDistractionView {

    /**
     * Hashmap holding receipt number and bundle
     */
    private static HashMap<Integer, PairingProgressHandler> sReceiptInstanceMap = new HashMap<>();

    /**
     * Popup priority
     */
    private static final int POPUP_PRIORITY = PhoneHmiConstants.PAIRING_POPUP_PRIORITY;

    /**
     * Popup display time
     */
    private static final int POPUP_DISPLAY_TIME = PhoneHmiConstants.PAIRING_POPUP_DISPLAY_TIME;

    /**
     * String constant to hold button action No.
     */
    private static final String ACTION_CANCEL = "com.mitsubishielectric.ahu.app.phone.cancel";

    /**
     * String constant to hold button action back.
     */
    private static final String ACTION_BACK = "com.mitsubishielectric.ahu.app.phone.back";

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * Names of action CANCEL
     */
    private static final String NAME_CANCEL = "button_cancel";

    /**
     * Names of action Back
     */
    private static final String NAME_BACK = "button_back";

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility
            .PONE_HMI_FUNCTION_ID);


    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Intent corresponding to popup click event CANCEL
     */
    private Intent mIntentCancel;

    /**
     * Intent corresponding to popup click event CLOSE
     */
    private Intent mIntentClose;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = PhoneHmiConstants.DEVICE_CONST_ZERO;

    /**
     * Constant to denote popup display status.
     */
    private int mDisplayStatus;

    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Presenter class of PhoneFragment
     */
    private IPhonePresenter mPhoneFragmentPresenter;

    /**
     * Integer value to denote popup type.
     */
    private int mPopupType = PhoneHmiConstants.INVALID_TYPE;

    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDriverDistractionPresenter mDriverDistractionPresenter;

    /**
     * integer Instance to store judgementState
     */
    private int mJudgementState;

    /**
     * @brief Constructor of PopupBaseHandler.
     * @param context : Instance of Context.
     */
    public PairingProgressHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
        mPhoneFragmentPresenter = PhoneFragmentPresenter.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to show popup.
     * @param bundle : Instance of Bundle.
     * @return int : status of showing popup.
     */
    @Override
    public int showPopup(@NonNull Bundle bundle) {
        TraceLog.entryLog();
        mPopupType = bundle.getInt(PhoneHmiConstants.KEY_POPUP_TYPE);
        mDriverDistractionPresenter.addDdStateChangeListener(this);
        int receipt = PhoneHmiConstants.INVALID_RECEIPT;
        if (mContext != null) {

            RemoteViews views;
            int[] buttonIds;
            if (PhoneUtilities.getScreenSize(mContext) == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {

                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screensize is 10.1P");

                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .one_button_popup_with_progress_bar);
                views.setViewVisibility(R.id.image_view_icon_back, View.INVISIBLE);
                views.setViewVisibility(R.id.text_view_message3, View.INVISIBLE);
                mIntentCancel = setRemoteViewButton(NAME_CANCEL, R.id.button_one, ACTION_CANCEL,
                        views);
                mIntentClose = setRemoteViewButton(NAME_BACK, R.id.image_view_icon_close,
                        ACTION_BACK, views);

                buttonIds = new int[]{R.id.button_one, R.id.image_view_icon_close};


            } else {

                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screensize is not 10.1P");
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .fragment_pairing_progress);
                mIntentCancel = setRemoteViewButton(NAME_CANCEL, R.id.button_cancel, ACTION_CANCEL,
                        views);
                mIntentClose = setRemoteViewButton(NAME_BACK, R.id.relative_layout_back_button,
                        ACTION_BACK, views);

                buttonIds = new int[]{R.id.button_cancel, R.id.relative_layout_back_button};

            }

            setRemoteViewText(views);
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();

            reqInfo.setShowPriority(POPUP_PRIORITY).setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(PhoneHmiConstants.PAIRING_PROGRESS_DISPLAY_TIME).setContent(views)
                    .setUserOperation(true)
                    .setMinimumDisplayTime(PhoneHmiConstants.DEFAULT_INDEX_ZERO)
                    .setCanceledOnTouchOutside(true);
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);

            mJudgementState = mDriverDistractionPresenter.getDdState();
            sLogUtility.info(PhoneHmiLogIds.PHONE_PAIRING_PROGRESS_JUDGEMENT_STATE, mJudgementState);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDdJudgementState OnCreate"
                    + mJudgementState);
            receipt = mPopupPresenter.showPopup(new PopupObject(reqInfo, this, this, mPopupType,
                    true));

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "context null");
            sLogUtility.warn(PhoneHmiLogIds.SHOW_POPUP_CONTEXT_NULL, "pairing sequence popup",
                    "context null");
        }
        TraceLog.exitLog();
        return receipt;
    }

    /**
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     */
    private void setRemoteViewText(@NonNull RemoteViews remoteViews) {
        TraceLog.entryLog();
        String heading = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .AddDeviceScreen.DEVICE_DISCOVERY_ADD_NEW_DEVICE_TEXT);
        String messagePart1 = PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.NoPhoneConnectedScreen.PAIRING_PROGRESS_TEXT);
        String messagePart2 = PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.NoPhoneConnectedScreen.WAIT_TEXT);
        String cancel = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .AddDeviceScreen.CANCEL);
        if (PhoneUtilities.getScreenSize(mContext) == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {

            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SetText of 10.1P");
            remoteViews.setTextViewText(R.id.text_view_title, heading);
            remoteViews.setTextViewText(R.id.text_view_message, messagePart1);
            remoteViews.setTextViewText(R.id.text_view_message2, messagePart2);
            remoteViews.setTextViewText(R.id.button_one, cancel);

        } else {

            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SetText of other variants");
            remoteViews.setTextViewText(R.id.text_view_no_phone_sub, heading);
            remoteViews.setTextViewText(R.id.text_view_pairing_progress, messagePart1);
            remoteViews.setTextViewText(R.id.text_view_wait_label, messagePart2);
            remoteViews.setTextViewText(R.id.button_cancel, cancel);
        }

        TraceLog.exitLog();
    }

    /**
     * @breif Method to set remote view button
     * @param name : Button name.
     * @param resId : Button resource id.
     * @param action : Action to be performed.
     * @param remoteViews : Instance of RemoteViews.
     */
    private Intent setRemoteViewButton(String name, int resId, String action, @NonNull
            RemoteViews remoteViews) {
        TraceLog.entryLog();
        final Intent onClickIntent = PopupManager.getInstance().createIntent();
        onClickIntent.setClass(mContext.getApplicationContext(), PairProgressReceiver.class);
        onClickIntent.setAction(action);
        onClickIntent.putExtra(name, resId);
        final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                mPendingIntentReqId, onClickIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        mPendingIntentReqId++;
        remoteViews.setOnClickPendingIntent(resId, onClickPendingIntent);
        TraceLog.exitLog();
        return onClickIntent;
    }


    /**
     * @brief Invoked when popup show method is executed after binding to popup service
     * @param receipt : Receipt number of popup
     */
    @Override
    public void onPopupShowComplete(int receipt) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "]");
        sLogUtility.info(PhoneHmiLogIds.PHONE_PAIRING_PROGRESS_SHOW_COMPLETE_RECEIPT_ID, receipt);
        if (receipt != PhoneHmiConstants.INVALID_RECEIPT) {
            setReceiptNumber(receipt, this);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Sets receipt to popup instances
     * @param receipt : receipt number
     * @param popupHandler : Instance of {@link StartProjectionPopupHandler}
     */
    public void setReceiptNumber(int receipt, PairingProgressHandler popupHandler) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "], popupHandler = ["
                + popupHandler + "]");
        sLogUtility.info(PhoneHmiLogIds.PHONE_PAIRING_PROGRESS_SET_RECEIPT_ID, receipt);
        sReceiptInstanceMap.put(receipt, popupHandler);
        PopupManager.getInstance().registerIntent(mIntentClose, receipt);
        PopupManager.getInstance().registerIntent(mIntentCancel, receipt);
        TraceLog.exitLog();
    }

    /**
     * @brief Invoked to collect data for list view in popups
     * @param position : List item position
     * @param receiptNumber : Receipt number
     * @param resourceId : recource id
     * @return PopupListItemViewInfo
     */
    @Override
    public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int resourceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "position = [" + position + "], sReceiptNumber = ["
                + receiptNumber + "], resourceId = [" + resourceId + "]");
        TraceLog.exitLog();
        return null;
    }

    /**
     * @brief Invoked on interaction of  seek bar in popup
     * @param i i denotes initial state.
     * @param i1 i1 denotes first state.
     * @param i2 i2 denotes second state.
     */
    @Override
    public void onSeekBarProgressChanged(int i, int i1, int i2) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "i = [" + i + "], i1 = [" + i1 + "], i2 = [" + i2 + "]");
        TraceLog.exitLog();
    }

    /**
     * @brief Invoked when popup state changes
     * @param displayStatus : Display status of popup
     * @param extInfo : extInfo sent to popup
     * @param receiptNumber : receipt number of popup
     */
    @Override
    public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
        TraceLog.entryLog();
        mDisplayStatus = displayStatus;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus = [" + mDisplayStatus + "], extInfo = ["
                + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        sLogUtility.info(PhoneHmiLogIds.ONSTATE_CHANGED_DETAILS,
                new Integer[]{displayStatus, extInfo, receiptNumber},
                "displayStatus,extInfo,sReceiptNumber");
        if (mDisplayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            sReceiptInstanceMap.remove(receiptNumber);
            mDriverDistractionPresenter.removeDdStateChangeListener(this);
            mPopupPresenter.clearPairingPopupId(mPopupType, receiptNumber);
            sReceiptCancelMap.remove(receiptNumber);
            mDeviceDetailsPresenter.setLastViewedScreen(PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE);
        }
        if (sReceiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                cancelPopup(receiptNumber);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Override method to change the driver distraction status .
     * @param judgementType : judgementType Type of Driver Distraction is 3
     * @param state : State of Driver Distraction zero/one
     */
    @Override
    public void onDdStateChanged(int judgementType, int state) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "judgementType: " + judgementType);
        sLogUtility.info(PhoneHmiLogIds.PHONE_PAIRING_PROGRESS_DD_STATE_CHANGED, judgementType);
        mJudgementState = state;
        stopPairingStatus(mJudgementState);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState: " + mJudgementState);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to stop pairing process on the basis of driver distraction status .
     * @param state : state of Driver Distraction is zero/one
     */
    private void stopPairingStatus(int state) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PAIRING_PROGRESS_HANDLER_DD_POPUP_SHOW, state);
        if (state == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED
                && (mDisplayStatus == PopupConstants.DISPLAY_STATUS_REMAIN
                || mDisplayStatus == PopupConstants.DISPLAY_STATUS_SHOW)
                && mPhoneFragmentPresenter != null
                && mPhoneFragmentPresenter.getPhoneModuleActiveStatus()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState: " + state);
            checkIfPopupCurrentlyShowing();
            stopPairingAndCancelBonding();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DriverDistractionLockPopupHandler showPopup");
            DriverDistractionLockPopupHandler handler = new DriverDistractionLockPopupHandler(mContext);
            handler.showPopup(null);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState: not showing " + state);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check if currently popup is showing or not.
     */
    private void checkIfPopupCurrentlyShowing() {
        TraceLog.entryLog();
        if (mDisplayStatus == PopupConstants.DISPLAY_STATUS_REMAIN
                || mDisplayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
            mPopupPresenter.cancelAllPairingPopups();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "popup not showing");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief BroadcastReceiver class for PairProgress Popup.
     */
    public static class PairProgressReceiver extends BroadcastReceiver {

        /**
         * @brief Overridden method invoked when new broadcast is received.
         * @param context : Context of the using class.
         * @param intent  : Intent received from the broadcast.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null && intent.getAction() != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "intent.action = " + intent.getAction());
                int receipt = PopupManager.getInstance().getReceiptNumber(intent);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt discovery = " + receipt);
                if (sReceiptInstanceMap.containsKey(receipt)) {
                    PairingProgressHandler popupHandler = sReceiptInstanceMap.get(receipt);
                    String action = intent.getAction();
                    sLogUtility.info(PhoneHmiLogIds.PHONE_PAIRING_PROGRESS_ON_RECEIVE_ACTION, action);
                    switch (action) {
                        case ACTION_BACK:
                            popupHandler.stopDiscovery(true);
                            popupHandler.cancelPopup(receipt);
                            break;

                        case ACTION_CANCEL:
                            popupHandler.stopPairingAndCancelBonding();
                            popupHandler.cancelPopup(receipt);
                            break;

                        default:
                            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Invalid action : " + action);
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sReceiptInstanceMap doesn't contain " + receipt);
                    sLogUtility.warn(PhoneHmiLogIds.PHONE_PAIRING_PROGRESS_ON_RECEIVE,
                            "PairProgressReceiver >> OnReceive >>psReceiptInstanceMap doesn't contain " + receipt);
                }
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used to cancel current popup.
     * @param receipt : Receipt of popup.
     */
    private void cancelPopup(int receipt) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PHONE_PAIRING_PROGRESS_HANDLER_CANCEL_POPUP,
                " PairingProgressHandler >> cancelPopup  >> invoked ");
        if (mPopupPresenter != null) {
            boolean cancelReturn = mPopupPresenter.cancelPopup(receipt);
            sLogUtility.info(PhoneHmiLogIds.PAIRING_PROGRESS_CANCEL_RETURN, cancelReturn);
            if (!cancelReturn) {
                sReceiptCancelMap.put(receipt, PhoneHmiConstants.CANCEL_POPUP);
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PPH_CP_MPOPUP_PRSNTR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to stop pairing and cancel bonding.
     */
    private void stopPairingAndCancelBonding() {
        TraceLog.entryLog();
        if (mDeviceDetailsPresenter != null) {
            sLogUtility.info(PhoneHmiLogIds
                            .PHONE_PAIRING_PROGRESS_HANDLER_STOP_PAIRING_CANCEL_BONDING,
                    " PairingProgressHandler >> stopPairingAndCancelBonding  >> invoked ");
            mDeviceDetailsPresenter.stopPairing(true);
            mDeviceDetailsPresenter.cancelBonding();
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PPH_SPACB_MDVC_DTLS_PRSNTR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is stop the discovery of current device
     *        This method is triggered from onclick view if -
     *        - the user click back button or cancel button.
     * @param requestAutoConnection : Request AutoConnection
     */
    private void stopDiscovery(boolean requestAutoConnection) {
        TraceLog.entryLog();
        if (mDeviceDetailsPresenter != null) {
            sLogUtility.info(PhoneHmiLogIds.PHONE_PAIRING_PROGRESS_HANDLER_STOP_DISCOVERY,
                    " PairingProgressHandler >> stopDiscovery  >> invoked ");
            //CACDF-48795 - Fix for endless timer issue.
            mDeviceDetailsPresenter.cancelBonding();
            mDeviceDetailsPresenter.stopDiscoveryMode(requestAutoConnection);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PPH_SD_MDVC_DTLS_PRSNTR_NULL);
        }
        TraceLog.exitLog();
    }

}


