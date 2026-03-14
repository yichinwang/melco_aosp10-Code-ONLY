/**
 * @file        PairingFailureHandlerPairingFailureHandler.java
 * @brief       Class used to handle Pairing failure screen, SID:PU0061.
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
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;

/**
 * @brief Class used to handle Pairing failure screen.
 */
public class PairingFailureHandler extends PopupBaseHandler implements
        ExtPopupNotificationListener, PopupHandlerListener, IDriverDistractionView {

    /**
     * Hashmap holding receipt number and bundle
     */
    private static HashMap<Integer, PairingFailureHandler> sReceiptInstanceMap = new HashMap<>();

    /**
     * Popup priority
     */
    private static final int POPUP_PRIORITY = PhoneHmiConstants.PAIRING_POPUP_PRIORITY;

    /**
     * Popup display time
     */
    private static final int POPUP_DISPLAY_TIME = PhoneHmiConstants.PAIRING_POPUP_DISPLAY_TIME;

    /**
     * String constant to hold button action ok.
     */
    private static final String ACTION_OK = "com.mitsubishielectric.ahu.app.phone.ok";

    /**
     * String constant to hold button action close.
     */
    private static final String ACTION_BACK = "com.mitsubishielectric.ahu.app.phone.back";

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * Names of action OK
     */
    private static final String NAME_OK = "button_ok";

    /**
     * Names of action CLOSE
     */
    private static final String NAME_BACK = "button_back";

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Intent corresponding to popup click event ok
     */
    private Intent mIntentOk;

    /**
     * Intent corresponding to popup click event Back
     */
    private Intent mIntentBack;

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
     * Presenter class of PhoneFragment
     */
    private IPhonePresenter mPhoneFragmentPresenter;

    /**
     * integer Instance to store judgementState
     */
    private int mDdJudgementState;

    /**
     * Constant to denote popup display status.
     */
    private int mDisplayStatus;

    /**
     * @brief Constructor of PopupBaseHandler.
     * @param context : Instance of Context.
     */
    public PairingFailureHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PFH_PAIRING_FAILURE_HANDLER);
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
        sLogUtility.info(PhoneHmiLogIds.PH_PFH_SHOW_POPUP);
        mPopupType = bundle.getInt(PhoneHmiConstants.KEY_POPUP_TYPE);

        int receipt = PhoneHmiConstants.INVALID_RECEIPT;

        if (mContext != null) {

            int[] buttonIds;
            RemoteViews views;
            if (PhoneUtilities.getScreenSize(mContext) == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {

                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screensize is 10.1P");
                views = new RemoteViews(mContext.getPackageName(), R.layout.one_button_popup_with_three_message);
                views.setViewVisibility(R.id.image_view_icon_layout_back, View.INVISIBLE);
                views.setViewVisibility(R.id.text_view_message3, View.INVISIBLE);

                mIntentOk = setRemoteViewButton(NAME_OK, R.id.button_one,
                        ACTION_OK, views);

                mIntentBack = setRemoteViewButton(NAME_BACK, R.id.image_view_icon_close,
                        ACTION_BACK, views);

                buttonIds = new int[] {R.id.button_one, R.id
                        .image_view_icon_close};

            } else {

                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screensize is not 10.1P");
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .fragment_pairing_failure);

                mIntentOk = setRemoteViewButton(NAME_OK, R.id.button_pairing_ok,
                        ACTION_OK, views);

                mIntentBack = setRemoteViewButton(NAME_BACK, R.id.relative_layout_back_button,
                        ACTION_BACK, views);

                buttonIds = new int[] {R.id.button_pairing_ok, R.id
                        .relative_layout_back_button};
            }

            setRemoteViewText(views);
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(POPUP_PRIORITY).setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN).setDisplayTime(POPUP_DISPLAY_TIME).setContent(views)
                    .setUserOperation(true)
                    .setCanceledOnTouchOutside(true);
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);

            mDriverDistractionPresenter.addDdStateChangeListener(this);
            mDdJudgementState = mDriverDistractionPresenter.getDdState();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDdJudgementState OnCreate"
                    + mDdJudgementState);
            sLogUtility.info(PhoneHmiLogIds.PH_PFH_DD_STATE, mDdJudgementState);

            if (mDdJudgementState != PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED) {
                receipt = mPopupPresenter.showPopup(new PopupObject(reqInfo, this, this, mPopupType,
                        true));
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "context null");
            sLogUtility.warn(PhoneHmiLogIds.SHOW_POPUP_CONTEXT_NULL,
                    "pairing sequence popup",
                    "context null");
        }
        TraceLog.exitLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PFH_SHOW_POPUP_RECEIPT, receipt);
        return receipt;
    }

    /**
     * @brief Method to stop pairing process on the basis of driver distraction status .
     * @param state : state of Driver Distraction is zero/one
     */
    private void stopPairingStatus(int state) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PAIRING_FAILURE_HANDLER_DD_POPUP_SHOW, state);
        if (state == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED
                && (mDisplayStatus == PopupConstants.DISPLAY_STATUS_REMAIN
                || mDisplayStatus == PopupConstants.DISPLAY_STATUS_SHOW)
                && mPhoneFragmentPresenter != null
                && mPhoneFragmentPresenter.getPhoneModuleActiveStatus()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState: " + state);
            checkIfPopupCurrentlyShowing();
            if (mDeviceDetailsPresenter != null) {
                mDeviceDetailsPresenter.changeScreen(
                        PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DriverDistractionLockPopupHandler showPopup");
            DriverDistractionLockPopupHandler handler = new DriverDistractionLockPopupHandler(mContext);
            handler.showPopup(null);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState: not showing" + state);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used to check if currently popup is showing or not.
     */
    private void checkIfPopupCurrentlyShowing() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PFH_CHECK_POPUP_CURRENTLY_SHOWING);
        if (mDisplayStatus == PopupConstants.DISPLAY_STATUS_REMAIN
                || mDisplayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
            mPopupPresenter.cancelAllPairingPopups();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "popup not showing");
            sLogUtility.info(PhoneHmiLogIds.PH_PFH_POPUP_NOT_SHOWING);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     */
    private void setRemoteViewText(@NonNull RemoteViews remoteViews) {
        TraceLog.entryLog();
        int vehicleModel = mDeviceDetailsPresenter.getVehicleVariant();
        sLogUtility.info(PhoneHmiLogIds.PFH_DEVICE_VEHICLE_MODEL, vehicleModel);
        String heading = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .PairingScreen.PAIRING_TITLE);
        String messagePart1 = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .PairingNotSuccessScreen.PAIRING_NOT_SUCCESSFUL);
        String messagePart2 = PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.PairingNotSuccessScreen.PLEASE_START_OVER);
        String messagePart3;
        if (vehicleModel == PhoneConstants.NAFTA) {
            messagePart3 = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                    .AddDeviceScreen.PAIRING_FAILURE_VISIT_UCONNECT);
        } else {
            messagePart3 = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                    .AddDeviceScreen.PAIRING_FAILURE_VISIT_VEHICLE_WEBSITE);
        }
        String ok = PhoneUtilities.getResourceString(
                mContext, PhoneStringConstants.PairingScreen.PAIRING_BUTTON_OK);

        if (PhoneUtilities.getScreenSize(mContext) == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {

            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SetText of 10.1P");
            remoteViews.setTextViewText(R.id.text_view_title, heading);
            remoteViews.setTextViewText(R.id.text_view_message, messagePart1 + "\n" + messagePart2);
            remoteViews.setTextViewText(R.id.text_view_message2, messagePart3);
            remoteViews.setTextViewText(R.id.button_one, ok);


        } else {

            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SetText of other variants");
            remoteViews.setTextViewText(R.id.text_view_no_phone_sub, heading);
            remoteViews.setTextViewText(R.id.text_view_status, messagePart1);
            remoteViews.setTextViewText(R.id.text_view_pairing_retry_message, messagePart2);
            remoteViews.setTextViewText(R.id.text_view_detail, messagePart3);
            remoteViews.setTextViewText(R.id.button_pairing_ok, ok);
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
        onClickIntent.setClass(mContext.getApplicationContext(), PairingFailureReceiver.class);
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
        sLogUtility.info(PhoneHmiLogIds.PH_PFH_ON_POPUP_SHOW_COMPLETE, receipt);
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
    public void setReceiptNumber(int receipt, PairingFailureHandler popupHandler) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "], popupHandler = ["
                + popupHandler + "]");
        sLogUtility.info(PhoneHmiLogIds.PH_PFH_SET_RECEIPT_NUMBER, receipt);
        sReceiptInstanceMap.put(receipt, popupHandler);
        PopupManager.getInstance().registerIntent(mIntentBack, receipt);
        PopupManager.getInstance().registerIntent(mIntentOk, receipt);
        TraceLog.exitLog();
    }

    /**
     * @brief Invoked to collect data for list view in popups
     * @param position : List item position
     * @param receiptNumber : Receipt number
     * @param resourceId : resource id
     * @return PopupListItemViewInfo
     */
    @Override
    public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int resourceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "position = [" + position + "], sReceiptNumber = ["
                + receiptNumber + "], resourceId = [" + resourceId + "]");
        sLogUtility.info(PhoneHmiLogIds.PH_PFH_ON_LIST_VIEW_GET_VIEW,
                new Integer[]{position, receiptNumber, resourceId});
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
        sLogUtility.info(PhoneHmiLogIds.PH_PFH_SEEK_BAR_PROGRESS_CHANGED,
                new Integer[]{i, i1, i2});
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
     * @param judgementType : judgementType Type of Driver Distraction is 4
     * @param state : State of Driver Distraction zero/one
     */
    @Override
    public void onDdStateChanged(int judgementType, int state) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "judgementType: " + judgementType);
        sLogUtility.info(PhoneHmiLogIds.PH_PFH_ON_DD_STATE_CHANGED,
                new Integer[]{judgementType, state});
        mDdJudgementState = state;
        stopPairingStatus(mDdJudgementState);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState: " + mDdJudgementState);
        TraceLog.exitLog();
    }

    /**
     * @brief BroadcastReceiver class for PairingFailure Popup.
     */
    public static class PairingFailureReceiver extends BroadcastReceiver {

        /**
         * @brief Overridden method invoked when new broadcast is received.
         * @param context : Context of the using class.
         * @param intent  : Intent received from the broadcast.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null && intent.getAction() != null) {
                String action = intent.getAction();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "intent.action = " + action);
                int receipt = PopupManager.getInstance().getReceiptNumber(intent);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt discovery = " + receipt);
                sLogUtility.info(PhoneHmiLogIds.PH_PFH_DECIDE_CONNECTION_RECEIVER_ON_RECEIVE_ACTION, action);
                sLogUtility.info(PhoneHmiLogIds.PH_PFH_DECIDE_CONNECTION_RECEIVER_ON_RECEIVE_RECEIPT, receipt);
                if (sReceiptInstanceMap.containsKey(receipt)) {
                    PairingFailureHandler popupHandler = sReceiptInstanceMap.get(receipt);
                    switch (action) {

                        case ACTION_BACK:
                        case ACTION_OK:
                            popupHandler.stopDiscoveryMode();
                            popupHandler.cancelPopup(receipt);
                            break;


                        default:
                            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Invalid action : "
                                    + action);
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sReceiptInstanceMap doesn't "
                            + "contain " + receipt);
                    sLogUtility.info(PhoneHmiLogIds.PH_PFH_DECIDE_CONNECTION_RECEIVER_ON_RECEIVE_NO_RECEIPT, receipt);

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
        sLogUtility.info(PhoneHmiLogIds.PH_PFH_CANCEL_POPUP, receipt);
        boolean cancelReturn = mPopupPresenter.cancelPopup(receipt);
        sLogUtility.info(PhoneHmiLogIds.PAIRING_FAILURE_CANCEL_RETURN, cancelReturn);
        if (!cancelReturn) {
            sReceiptCancelMap.put(receipt, PhoneHmiConstants.CANCEL_POPUP);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to stop discovery mode.
     */
    private void stopDiscoveryMode() {
        TraceLog.entryLog();
        if (mDeviceDetailsPresenter != null) {
            sLogUtility.info(PhoneHmiLogIds.PH_PFH_STOP_DISCOVERY_MODE);
            mDeviceDetailsPresenter.stopDiscoveryMode(true);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to start discovery mode.
     */
    private void startDiscoveryMode() {
        TraceLog.entryLog();
        if (mDeviceDetailsPresenter != null) {
            mDeviceDetailsPresenter.startDiscoveryMode();
        }
        TraceLog.exitLog();
    }
}


