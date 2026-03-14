/**
 * @file        PairingCompleteHandler.java
 * @brief       Class used to handle Pairing complete screen, SID:PU00353.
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
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDriverDistractionView;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;

/**
 * @brief Class used to handle Pairing complete screen.
 */
public class PairingCompleteHandler extends PopupBaseHandler implements
        ExtPopupNotificationListener, PopupHandlerListener, IDriverDistractionView {

    /**
     * Hashmap holding receipt number and bundle
     */
    private static HashMap<Integer, PairingCompleteHandler> sReceiptInstanceMap = new HashMap<>();

    /**
     * Popup priority
     */
    private static final int POPUP_PRIORITY = PhoneHmiConstants.PAIRING_POPUP_PRIORITY;

    /**
     * Popup display time
     */
    private static final int POPUP_DISPLAY_TIME = PhoneHmiConstants.PAIRING_POPUP_DISPLAY_TIME;

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * String constant to hold button action ok.
     */
    private static final String ACTION_OK = "com.mitsubishielectric.ahu.app.phone.ok";

    /**
     * String constant to hold button action back.
     */
    private static final String ACTION_BACK = "com.mitsubishielectric.ahu.app.phone.back";

    /**
     * Names of action ok
     */
    private static final String NAME_OK = "button_ok";

    /**
     * Names of action back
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
     * Intent corresponding to popup click event ok.
     */
    private Intent mIntentOk;

    /**
     * Intent corresponding to popup click event back.
     */
    private Intent mIntentBack;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = PhoneHmiConstants.DEVICE_CONST_ZERO;

    /**
     * Stores user interaction details.
     */
    private boolean mIsInteraction;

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
     * @brief Constructor of PopupBaseHandler.
     * @param context : Instance of Context.
     */
    public PairingCompleteHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
        setPopupAction();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set popup action.
     */
    private void setPopupAction() {
        TraceLog.entryLog();
        setPopupUserAction(false);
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

            RemoteViews views;
            int[] buttonIds;

            if (PhoneUtilities.getScreenSize(mContext) == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {

                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screensize is 10.1P");
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .one_button_popup_with_three_message);
                views.setViewVisibility(R.id.image_view_icon_layout_back, View.INVISIBLE);
                views.setViewVisibility(R.id.text_view_message3, View.INVISIBLE);

                mIntentOk = setRemoteViewButton(NAME_OK, R.id.button_one, ACTION_OK, views);

                mIntentBack = setRemoteViewButton(NAME_BACK, R.id.image_view_icon_close,
                        ACTION_BACK, views);

                buttonIds = new int[]{R.id.button_one, R.id.image_view_icon_close};
            } else {

                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screensize is not 10.1P");
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .fragment_device_connected);

                mIntentOk = setRemoteViewButton(NAME_OK, R.id.button_ok, ACTION_OK, views);

                mIntentBack = setRemoteViewButton(NAME_BACK, R.id.relative_layout_back_button,
                        ACTION_BACK, views);

                buttonIds = new int[]{R.id.button_ok, R.id.relative_layout_back_button};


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
            sLogUtility.info(PhoneHmiLogIds.PAIRING_COMPLETE_HANDLER_DD_JUDGE_STATE, mDdJudgementState);
            receipt = mPopupPresenter.showPopup(new PopupObject(reqInfo, this, this, mPopupType,
                    true));
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "context null");
            sLogUtility.warn(PhoneHmiLogIds.SHOW_POPUP_CONTEXT_NULL, "PairingCompleteHandler popup",
                    "context null");
        }
        sLogUtility.warn(PhoneHmiLogIds.PAIRING_COMPLETE_HANDLER_RECEIPT, receipt);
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
            if (mDeviceDetailsPresenter != null) {
                mDeviceDetailsPresenter.changeScreen(
                        PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DriverDistractionLockPopupHandler showPopup");
            sLogUtility.info(PhoneHmiLogIds.PAIRING_COMPLETE_HANDLER_DD_POPUP_SHOW, state);
            DriverDistractionLockPopupHandler handler = new DriverDistractionLockPopupHandler(mContext);
            handler.showPopup(null);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState: not showing" + state);
            sLogUtility.info(PhoneHmiLogIds.PAIRING_COMPLETE_HANDLER_DD_POPUP_SHOW, state);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used to check if currently popup is showing or not.
     */
    private void checkIfPopupCurrentlyShowing() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PAIRING_COMPLETE_HANDLER_CHECK_POPUP_SHOWING);
        if (mDisplayStatus == PopupConstants.DISPLAY_STATUS_REMAIN
                || mDisplayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
            mPopupPresenter.cancelAllPairingPopups();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "popup not showing");
            sLogUtility.warn(PhoneHmiLogIds.PAIRING_COMPLETE_HANDLER_CHECK_POP_NOT_SHOWING);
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
    private Intent setRemoteViewButton(String name, int resId, String action, @NonNull RemoteViews remoteViews) {
        TraceLog.entryLog();
        final Intent onClickIntent = PopupManager.getInstance().createIntent();
        sLogUtility.info(PhoneHmiLogIds.PAIRING_COMPLETE_HANDLER_SET_REMOTE_VIEW_BUTTON_ACTION, action);
        onClickIntent.setClass(mContext.getApplicationContext(), PairingCompleteReceiver.class);
        onClickIntent.setAction(action);
        onClickIntent.putExtra(name, resId);
        final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext, mPendingIntentReqId,
                onClickIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        mPendingIntentReqId++;
        remoteViews.setOnClickPendingIntent(resId, onClickPendingIntent);
        TraceLog.exitLog();
        return onClickIntent;
    }

    /**
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     */
    private void setRemoteViewText(@NonNull RemoteViews remoteViews) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PAIRING_COMPLETE_HANDLER_SET_REMOTE_VIEW_TEXT_TRIGGERED);
        String heading = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .PairingScreen.PAIRING_TITLE);
        String messagePart1 = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .PairingScreen.PAIRING_STATUS_SUCCESS);
        String deviceName = PhoneHmiConstants.STRING_EMPTY;
        if (mDeviceDetailsPresenter != null) {
            deviceName = PhoneUtilities.checkDeviceName(mContext,
                    mDeviceDetailsPresenter.getPairedDeviceName());
            sLogUtility.info(PhoneHmiLogIds.PAIRING_COMPLETE_POPUP_DEVICE_NAME, deviceName);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "iDeviceDetailsPresenter is null");
            sLogUtility.warn(PhoneHmiLogIds.PCH_SRVT_IDVC_DTLS_PRSNTR_NULL);
        }
        String messagePart3 = PhoneHmiConstants.STRING_EMPTY;
        if (mDeviceDetailsPresenter != null) {
            messagePart3 = setPhoneButtonText();
        }
        String ok = PhoneUtilities.getResourceString(
                mContext, PhoneStringConstants.PairingScreen.PAIRING_BUTTON_OK);

        if (PhoneUtilities.getScreenSize(mContext) == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SetText of 10.1P");
            remoteViews.setTextViewText(R.id.text_view_title, heading);
            remoteViews.setTextViewText(R.id.text_view_message, messagePart1 + "\n" + deviceName);
            remoteViews.setTextViewText(R.id.text_view_message2, messagePart3);
            remoteViews.setTextViewText(R.id.button_one, ok);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SetText of other variants");
            remoteViews.setTextViewText(R.id.text_view_title_text, heading);
            remoteViews.setTextViewText(R.id.text_view_status, messagePart1);
            remoteViews.setTextViewText(R.id.text_view_phone_name, deviceName);
            remoteViews.setTextViewText(R.id.text_view_supporting_profile, messagePart3);
            remoteViews.setTextViewText(R.id.button_ok, ok);
        }

        if (mDeviceDetailsPresenter != null) {
            DeviceData deviceData = mDeviceDetailsPresenter.getCurrentPairedDeviceData();
            if (deviceData != null) {
                mDeviceDetailsPresenter.userConnectedDevices(deviceData.getDeviceId(), true);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
                sLogUtility.warn(PhoneHmiLogIds.PCH_SRVT_DVC_DATA_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set phone support status.
     * @return String : Supporting status of phone.
     */
    private String setPhoneButtonText() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PAIRING_COMPLETE_HANDLER_SET_PHONE_BUTTON_TEXT_TRIGGERED);
        String phoneText = PhoneHmiConstants.STRING_EMPTY;
        if (mDeviceDetailsPresenter != null) {
            DeviceData deviceData = mDeviceDetailsPresenter.getCurrentPairedDeviceData();
            boolean hfpStatus = mDeviceDetailsPresenter.getProfileSupportingStatus(
                    deviceData, PhoneHmiConstants.KEY_HFP_PROFILE);
            boolean btsaStatus = mDeviceDetailsPresenter.getProfileSupportingStatus(
                    deviceData, PhoneHmiConstants.KEY_A2DP_PROFILE);
            int btsaDevicesCount = mDeviceDetailsPresenter.getDevicesCountExcludeDeviceData(
                    PhoneHmiConstants.KEY_A2DP_PROFILE, deviceData);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "hfpStatus : " + hfpStatus
                    + " btsaStatus : " + btsaStatus);

            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "btsaDevicesCount : "
                    + btsaDevicesCount);
            sLogUtility.info(PhoneHmiLogIds.PAIRING_COMPLETE_HANDLER_BTSA_DEV_COUNT, btsaDevicesCount);
            sLogUtility.info(PhoneHmiLogIds.PAIRING_COMPLETE_HANDLER_HFP_STATUS, hfpStatus);
            sLogUtility.info(PhoneHmiLogIds.PAIRING_COMPLETE_HANDLER_BTSA_STATUS, btsaStatus);

            if (hfpStatus && btsaStatus) {
                phoneText = PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.PairingScreen.SUPPORT_PHONE_AND_AUDIO);
            } else if (hfpStatus) {
                phoneText = PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.PairingScreen.SUPPORT_PHONE);
            } else if (btsaStatus) {
                phoneText = PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.PairingScreen.SUPPORT_AUDIO);
            } else {
                phoneText = PhoneUtilities.getResourceString(mContext,
                        PhoneHmiConstants.STRING_EMPTY);
            }
        }
        TraceLog.exitLog();
        return phoneText;
    }


    /**
     * @brief Invoked when popup show method is executed after binding to popup service
     * @param receipt : Receipt number of popup
     */
    @Override
    public void onPopupShowComplete(int receipt) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PAIRING_COMPLETE_HANDLER_RECEIPT, receipt);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "]");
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
    public void setReceiptNumber(int receipt, PairingCompleteHandler popupHandler) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PAIRING_COMPLETE_HANDLER_SET_RECEIPT, receipt);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "], popupHandler = ["
                + popupHandler + "]");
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
        sLogUtility.info(PhoneHmiLogIds.PAIRING_COMPLETE_HANDLER_ON_LIST_VIEW,
                new Integer[]{position, receiptNumber, resourceId},
                "position,receiptNumber,resourceId");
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
        sLogUtility.info(PhoneHmiLogIds.PAIRING_COMPLETE_HANDLER_ON_SEEK_PROGRESS_CHANGED,
                new Integer[]{i, i1, i2}, "i,i1,i2");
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
            if (!isUserInteracted()) {
                //CACAQ-16796 : stop AA after pairing complete
                stopProjectionOnPairingComplete();
                decideConnectionProgress(false);
            }
            sReceiptInstanceMap.remove(receiptNumber);
            mPopupPresenter.clearPairingPopupId(mPopupType, receiptNumber);
            sReceiptCancelMap.remove(receiptNumber);
            mDeviceDetailsPresenter.setLastViewedScreen(PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE);
            mDriverDistractionPresenter.removeDdStateChangeListener(this);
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
        sLogUtility.info(PhoneHmiLogIds.PAIRING_COMPLETE_DD_STATE_CHANGED,
                new Integer[]{judgementType, state}, "displayStatus,extInfo,sReceiptNumber");
        mDdJudgementState = state;
        stopPairingStatus(mDdJudgementState);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState: " + mDdJudgementState);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set the user interaction event.
     * @param status : Status of yes press.
     *
     */
    public void setPopupUserAction(boolean status) {
        TraceLog.entryLog();
        mIsInteraction = status;
        sLogUtility.info(PhoneHmiLogIds.PH_PAIRING_COMPLETE_HANDLER_SET_USER_ACTION, mIsInteraction);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsInteraction = " + mIsInteraction);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check if user interacted or not.
     * @return boolean : Status for user interaction.
     */
    private boolean isUserInteracted() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PAIRING_COMPLETE_HANDLER_IS_USER_INTRACTED,
                mIsInteraction);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsInteraction = " + mIsInteraction);
        TraceLog.exitLog();
        return mIsInteraction;
    }

    /**
     * @brief Method used to get siri status.
     * @return int : Status of siri eyes.
     */
    private int getSiriStatus() {
        String deviceId = null;
        int siriStatus = PhoneHmiConstants.SIRI_DEFAULT;
        DeviceData deviceData = mDeviceDetailsPresenter.getCurrentPairedDeviceData();
        if (deviceData != null) {
            deviceId = deviceData.getDeviceId();
        }
        DeviceData deviceDataGetSiriStatus = mDeviceDetailsPresenter.getDeviceDataFromDeviceId(deviceId);
        if (deviceDataGetSiriStatus != null) {
            siriStatus = deviceDataGetSiriStatus.isSiriAvailableOrNot();
        }
        return siriStatus;
    }

    /**
     * @brief BroadcastReceiver class for PairingComplete Popup.
     */
    public static class PairingCompleteReceiver extends BroadcastReceiver {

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
                sLogUtility.info(PhoneHmiLogIds.PAIRING_COMPLETE_HANDLER_ONRECEIVE_ACTION, intent.getAction());
                int receipt = PopupManager.getInstance().getReceiptNumber(intent);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt discovery = " + receipt);
                sLogUtility.info(PhoneHmiLogIds.PAIRING_COMPLETE_HANDLER_ONRECEIVE_RECEIPT, receipt);
                if (sReceiptInstanceMap.containsKey(receipt)) {
                    PairingCompleteHandler popupHandler = sReceiptInstanceMap.get(receipt);
                    popupHandler.stopProjectionOnPairingComplete();
                    String action = intent.getAction();
                    switch (action) {
                        case ACTION_BACK:
                        case ACTION_OK:
                            popupHandler.setPopupUserAction(true);
                            popupHandler.cancelPopup(receipt);
                            int siriStatus = popupHandler.getSiriStatus();
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Siri_eyes status" + siriStatus);
                            sLogUtility.info(PhoneHmiLogIds.PHONE_HMI_SIRI_STATUS, siriStatus);
                            //showing siri eyes free available popup in pairing sequence
                            if (siriStatus == PhoneHmiConstants.SIRI_AVAILABLE) {
                                Bundle bundle = new Bundle();
                                SiriRecognizePopupHandler siriRecognisePopUpHandler
                                        = new SiriRecognizePopupHandler(context);
                                bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, PhoneHmiConstants
                                        .PhonePopupIds.SIRI_RECOGNIZE_POPUP);
                                siriRecognisePopUpHandler.showPopup(bundle);
                            } else {
                                popupHandler.decideConnectionProgress(true);
                            }
                            break;

                        default:
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid action : " + action);
                            sLogUtility.warn(PhoneHmiLogIds.PCH_PCR_INVALID_ACTION);
                            break;
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sReceiptInstanceMap doesn't contain " + receipt);
                    sLogUtility.warn(PhoneHmiLogIds.PCH_PCR_INVALID_RECEIPT);
                }
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Stop active projection
     */
    private void stopProjectionOnPairingComplete() {
        if (mDeviceDetailsPresenter != null) {
            mDeviceDetailsPresenter.stopProjectionOnPairingComplete();
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PCH_STOP_PROJECTION_ON_PAIRING_COMPLETE_NULL_DDP);
        }
    }

    /**
     * @brief Method used to cancel current popup.
     * @param receipt : Receipt of popup.
     */
    private void cancelPopup(int receipt) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PAIRING_COMPLETE_HANDLER_CANCEL_POP_UP_TRIGGERED);
        boolean cancelReturn = mPopupPresenter.cancelPopup(receipt);
        sLogUtility.info(PhoneHmiLogIds.PAIRING_COMPLETE_CANCEL_RETURN, cancelReturn);
        if (!cancelReturn) {
            sReceiptCancelMap.put(receipt, PhoneHmiConstants.CANCEL_POPUP);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to decide connection progress.
     * @param isUserInteracted : Contains the user interacted details.
     */
    private void decideConnectionProgress(boolean isUserInteracted) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PAIRING_COMPLETE_HANDLER_DECIDE_CONNECTION_PROGRESS_TRIGGERED);
        if (mDeviceDetailsPresenter != null) {
            DeviceData deviceData = mDeviceDetailsPresenter.getCurrentPairedDeviceData();
            if (deviceData != null) {
                mDeviceDetailsPresenter.decideConnectionProcess(deviceData, true,
                        PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE, isUserInteracted);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
                sLogUtility.warn(PhoneHmiLogIds.PCH_DCP_DVC_DATA_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceDetailsPresenter is null");
            sLogUtility.warn(PhoneHmiLogIds.PCH_DCP_MDVC_DTLS_PRSNTR_NULL);
        }
        TraceLog.exitLog();
    }
}