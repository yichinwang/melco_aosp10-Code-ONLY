/**
 * @file        SspPairingHandler.java
 * @brief       Class used to handle ssp Pairing screen.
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
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDriverDistractionView;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.Locale;

/**
 * @brief Class used to handle ssp Pairing screen.
 */
public class SspPairingHandler extends PopupBaseHandler implements ExtPopupNotificationListener,
        PopupHandlerListener, IDriverDistractionView {

    /**
     * Hashmap holding receipt number and bundle
     */
    private static HashMap<Integer, SspPairingHandler> sReceiptInstanceMap = new HashMap<>();

    /**
     * Used for SSP pair code format.
     */
    private static final String SSP_PAIR_FORMAT_STRING = "%1$";

    /**
     * Used for SSP pair code format - space.
     */
    private static final String SSP_PAIR_FORMAT_SPACE = "s";

    /**
     * Popup priority
     */
    private static final int POPUP_PRIORITY = PhoneHmiConstants.PAIRING_POPUP_PRIORITY;

    /**
     * Popup display time
     */
    private static final int POPUP_DISPLAY_TIME = PhoneHmiConstants.PAIRING_POPUP_DISPLAY_TIME;

    /**
     * String constant to hold button action NO.
     */
    private static final String ACTION_NO = "com.mitsubishielectric.ahu.app.phone.no";

    /**
     * String constant to hold button action YES.
     */
    private static final String ACTION_YES = "com.mitsubishielectric.ahu.app.phone.yes";

    /**
     * String constant to hold button action close.
     */
    private static final String ACTION_CLOSE = "com.mitsubishielectric.ahu.app.phone.close";

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * Names of action NO
     */
    private static final String NAME_NO = "button_no";

    /**
     * Names of action YES
     */
    private static final String NAME_YES = "button_yes";

    /**
     * Names of action CLOSE
     */
    private static final String NAME_CLOSE = "button_close";

    /**
     * LogUtility Instance
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Intent corresponding to popup click event No
     */
    private Intent mIntentNo;

    /**
     * Intent corresponding to popup click event Yes
     */
    private Intent mIntentYes;

    /**
     * Intent corresponding to popup click event Close
     */
    private Intent mIntentClose;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = PhoneHmiConstants.DEVICE_CONST_ZERO;

    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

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
    private int mDdJudgementState;

    /**
     * Constant to denote popup display status.
     */
    private int mDisplayStatus;

    /**
     * Variable to denote user interacted event.
     */
    private boolean mSspPopupUserAction;

    /**
     * @brief Constructor of PopupBaseHandler.
     * @param context : Instance of Context.
     */
    public SspPairingHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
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

        int receipt = PhoneHmiConstants.INVALID_RECEIPT;
        if (mContext != null) {

            // Note : CACDF-133130 - Using common control layout for all screen variants for fixing
            // pin number hidden issue

            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout
                    .two_button_popup_phone_pairing);
            mIntentNo = setRemoteViewButton(NAME_NO, R.id.button_two, ACTION_NO, views);
            mIntentYes = setRemoteViewButton(NAME_YES, R.id.button_one, ACTION_YES,
                    views);
            mIntentClose = setRemoteViewButton(NAME_CLOSE, R.id.image_view_icon_close,
                    ACTION_CLOSE, views);

            setRemoteViewText(views);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(POPUP_PRIORITY).setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN).setDisplayTime(POPUP_DISPLAY_TIME).setContent(views)
                    .setUserOperation(true)
                    .setCanceledOnTouchOutside(true);
            int[] buttonIds = new int[]{R.id.button_one, R.id.button_two, R.id.image_view_icon_close};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            reqInfo.setCanceledOnTouchOutside(true);
            mDriverDistractionPresenter.addDdStateChangeListener(this);
            mDdJudgementState = mDriverDistractionPresenter.getDdState();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDdJudgementState OnCreate"
                    + mDdJudgementState);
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
     * @brief Method to stop pairing process on the basis of driver distraction status .
     * @param state : state of Driver Distraction is zero/one
     */
    private void stopPairingStatus(int state) {
        TraceLog.entryLog();
        if (state == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED
                && (mDisplayStatus == PopupConstants.DISPLAY_STATUS_REMAIN
                || mDisplayStatus == PopupConstants.DISPLAY_STATUS_SHOW)) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState: " + state);
            checkIfPopupCurrentlyShowing();
            actionPairingReject();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DriverDistractionLockPopupHandler showPopup");
            sLogUtility.info(PhoneHmiLogIds.SSP_PAIRING_HANDLER_DD_POPUP_SHOW, state);
            DriverDistractionLockPopupHandler handler = new DriverDistractionLockPopupHandler(mContext);
            handler.showPopup(null);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState: " + state);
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
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     */
    private void setRemoteViewText(@NonNull RemoteViews remoteViews) {
        TraceLog.entryLog();
        String heading = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .SspPairingScreen.SSP_PAIRING_HEADER_TEXT);
        remoteViews.setTextViewText(R.id.text_view_title, heading);
        String device = PhoneHmiConstants.STRING_EMPTY;
        if (mDeviceDetailsPresenter != null) {
            device = mDeviceDetailsPresenter.getHeadUnitDeviceName();
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SSP_HU_Name: " + device);
        sLogUtility.info(PhoneHmiLogIds.SSP_SET_HU_NAME, device);
        //CACDF-18478
        String messagePart1 = String.format(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants
                        .SspPairingScreen.SSP_PAIRING_VEHICLE_DEVICE_NAME_LABEL_TEXT), device);

        String yes = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .SspPairingScreen.SSP_PAIRING_YES);

        String no = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .SspPairingScreen.SSP_PAIRING_NO);
        remoteViews.setTextViewText(R.id.text_view_message1, messagePart1);
        remoteViews.setTextViewText(R.id.button_one, yes);
        remoteViews.setTextViewText(R.id.button_two, no);

        String sspPairCode = PhoneHmiConstants.STRING_EMPTY;
        if (mDeviceDetailsPresenter != null) {
            sspPairCode = Integer.toString(mDeviceDetailsPresenter.getSspPairCode());
        }

        if (sspPairCode.length() < PhoneHmiConstants.SSP_PASS_CODE_LENGTH) {
            sspPairCode = formatSspPassCode(sspPairCode, PhoneHmiConstants.SSP_PASS_CODE_LENGTH);
        }

        String sspPairingText = String.format(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.SspPairingScreen.SSP_PAIRING_PIN_TEXT), sspPairCode);

        String messagePart5 = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .SspPairingScreen.SSP_PAIRING_MSG_TEXT);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ssp pin code " + sspPairCode);
        remoteViews.setTextViewText(R.id.text_view_message2, sspPairingText);
        remoteViews.setTextViewText(R.id.text_view_message3, messagePart5);

        // Note : CACDF-133130 - Using common control layout for all screen variants for fixing
        // pin number hidden issue

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SetText of ssp popup");
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to format the SSP pass code to 6 digits.
     * @param pairCode : SSP pair code received from service.
     * @param pairCodeLength : SSP pair code length.
     */
    private String formatSspPassCode(String pairCode, int pairCodeLength) {
        String sspFormat = SSP_PAIR_FORMAT_STRING + pairCodeLength + SSP_PAIR_FORMAT_SPACE;

        String sspPairCodeValue = String.format(Locale.US, sspFormat, pairCode);
        sspPairCodeValue = sspPairCodeValue.replace(PhoneHmiConstants.SINGLE_SPACE,
                PhoneHmiConstants.SSP_ZERO_VALUE);
        return sspPairCodeValue;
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
        onClickIntent.setClass(mContext.getApplicationContext(), SspPairingReceiver.class);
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
        if (receipt != PhoneHmiConstants.INVALID_RECEIPT) {
            setReceiptNumber(receipt, this);
            setSspPopupUserAction(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set the user interaction event.
     * @param status : Status of yes press.
     *
     */
    public void setSspPopupUserAction(boolean status) {
        TraceLog.entryLog();
        mSspPopupUserAction = status;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check if user interacted or not.
     * @return boolean : Status for user interaction.
     */
    private boolean isUserInteracted() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.SSP_PAIRING_IS_USER_ACTION, mSspPopupUserAction);
        TraceLog.exitLog();
        return mSspPopupUserAction;
    }

    /**
     * @brief Sets receipt to popup instances
     * @param receipt : receipt number
     * @param popupHandler : Instance of {@link StartProjectionPopupHandler}
     */
    public void setReceiptNumber(int receipt, SspPairingHandler popupHandler) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "], popupHandler = ["
                + popupHandler + "]");
        sReceiptInstanceMap.put(receipt, popupHandler);
        PopupManager.getInstance().registerIntent(mIntentClose, receipt);
        PopupManager.getInstance().registerIntent(mIntentYes, receipt);
        PopupManager.getInstance().registerIntent(mIntentNo, receipt);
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
        sLogUtility.info(PhoneHmiLogIds.SSP_ONSTATE_CHANGED_DETAILS,
                new Integer[]{displayStatus, extInfo, receiptNumber},
                "displayStatus,extInfo,sReceiptNumber");
        if (mDisplayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            if (!isUserInteracted()) {
                actionPairingReject();
            }
            sReceiptInstanceMap.remove(receiptNumber);
            mPopupPresenter.clearPairingPopupId(mPopupType, receiptNumber);
            sReceiptCancelMap.remove(receiptNumber);
            // CACAQ-9249(Platform sequence change) - Fix for Endless pairing
            // mDeviceDetailsPresenter.setLastViewedScreen(PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE);
            // CACAQ-9249 - End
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
     * @param judgementType : judgementType Type of Driver Distraction is 4
     * @param state : State of Driver Distraction zero/one
     */
    @Override
    public void onDdStateChanged(int judgementType, int state) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "judgementType: " + judgementType);
        mDdJudgementState = state;
        stopPairingStatus(mDdJudgementState);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState: " + mDdJudgementState);
        TraceLog.exitLog();
    }

    /**
     * @brief BroadcastReceiver class for SspPairing Popup.
     */
    public static class SspPairingReceiver extends BroadcastReceiver {

        /**
         * @brief Overridden method invoked when new broadcast is received.
         * @param context : Context of the using class.
         * @param intent  : Intent received from the broadcast.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null && intent.getAction() != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "intent.action = " + intent
                        .getAction());
                int receipt = PopupManager.getInstance().getReceiptNumber(intent);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt discovery = " + receipt);
                if (sReceiptInstanceMap.containsKey(receipt)) {
                    SspPairingHandler popupHandler = sReceiptInstanceMap.get(receipt);
                    String action = intent.getAction();
                    sLogUtility.info(PhoneHmiLogIds.SSP_PAIRING_ACTION, action);
                    switch (action) {
                        case ACTION_YES:
                            popupHandler.setSspPopupUserAction(true);
                            popupHandler.actionAcceptPairing();
                            popupHandler.cancelPopup(receipt);
                            break;

                        case ACTION_NO:
                        case ACTION_CLOSE:
                            popupHandler.setSspPopupUserAction(true);
                            popupHandler.actionPairingReject();
                            popupHandler.cancelPopup(receipt);
                            break;

                        default:
                            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Invalid action : "
                                    + action);
                    }
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "sReceiptInstanceMap doesn't "
                            + "contain " + receipt);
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
        boolean cancelReturn = mPopupPresenter.cancelPopup(receipt);
        sLogUtility.info(PhoneHmiLogIds.SSP_PAIRING_CANCEL_RETURN, cancelReturn);
        if (!cancelReturn) {
            sReceiptCancelMap.put(receipt, PhoneHmiConstants.CANCEL_POPUP);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to accept pairing.
     */
    private void actionAcceptPairing() {
        TraceLog.entryLog();
        if (mDeviceDetailsPresenter != null) {
            mDeviceDetailsPresenter.pairingSspAccept();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to reject paring request.
     *        This method is called from onclick method.
     */
    private void actionPairingReject() {
        TraceLog.entryLog();
        if (mDeviceDetailsPresenter != null) {
            mDeviceDetailsPresenter.setCurrentState(true);
            mDeviceDetailsPresenter.pairingSspReject();
        }
        TraceLog.exitLog();
    }
}


