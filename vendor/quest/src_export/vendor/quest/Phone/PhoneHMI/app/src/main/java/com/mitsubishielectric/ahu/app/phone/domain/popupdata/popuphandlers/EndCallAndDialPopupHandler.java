/**
 * @file        EndCallAndDialPopupHandler.java
 * @brief       Popup Handler class for End call and Dial up popup
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Aju P
 */

package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Point;
import android.os.Bundle;
import android.os.RemoteException;
import android.util.Log;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupHandlerListener;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupObject;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.ICallDetailsView;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;


/**
 * @brief Popup Handler class for end call and dial popup.
 */
public class EndCallAndDialPopupHandler extends PopupBaseHandler implements ExtPopupNotificationListener,
        PopupHandlerListener, ICallDetailsView {

    /**
     * String constant to hold button action Yes.
     */
    private static final String ACTION_YES = "com.mitsubishielectric.ahu.app.phone.yes";

    /**
     * String constant to hold button action No.
     */
    private static final String ACTION_NO = "com.mitsubishielectric.ahu.app.phone.no";

    /**
     * String constant to hold button action close.
     */
    private static final String ACTION_CLOSE = "com.mitsubishielectric.ahu.app.phone.close";

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * Static variable to store calldata.
     */
    private static CallData sEndCallData;

    /**
     * Variable for checking whether user clicked YES button
     */
    private static boolean sActionYesSelected = false;

    /**
     * Hashmap holding receipt number and bundle
     */
    private static HashMap<Integer, EndCallAndDialPopupHandler> sReceiptInstanceMap = new HashMap<>();

    /**
     * LogUtility Instance
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * variable to store ReceiptNumber
     */
    private static int sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;

    /**
     * Variable to store selected phone number
     */
    private static String sSelectedPhoneNumber;

    /**
     * Variable to store selected device id
     */
    private static String sSelectedDeviceId;

    /**
     * Presenter instance of ICallDetailsPresenter
     */
    private static ICallDetailsPresenter sCallDetailsPresenter;

    /**
     * Presenter instance of IDeviceDetailsPresenter
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = 0;

    /**
     * Variable to store screen size
     */
    private int mScreenSize;

    /**
     * @param context     : Instance of Context.
     * @param endCallData : Instance of call data
     * @param phoneNumber : phone number.
     * @param deviceId    : device id.
     * @brief Constructor of EndCallAndDialPopupHandler.
     */
    public EndCallAndDialPopupHandler(Context context, CallData endCallData, String phoneNumber,
                                      String deviceId) {
        super(context);
        TraceLog.entryLog();
        this.mContext = context;
        mScreenSize = PhoneUtilities.getScreenSize(mContext);
        sEndCallData = endCallData;
        sSelectedPhoneNumber = phoneNumber;
        sSelectedDeviceId = deviceId;
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        sCallDetailsPresenter = CallDetailsPresenter.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @param bundle : Instance of Bundle.
     * @return int : receipt number will be returned.
     * @brief Overridden method to show popup.
     */
    @Override
    public int showPopup(Bundle bundle) {
        TraceLog.entryLog();
        if (mContext != null) {
            RemoteViews views;
            int[] buttonIds;
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                views = new RemoteViews(mContext.getPackageName(), R.layout.two_button_popup_with_one_message);
                setRemoteViewButton(PhoneHmiConstants.EndCallAndDial.YES_TEXT,
                        R.id.button_one, ACTION_YES, views);
                setRemoteViewButton(PhoneHmiConstants.EndCallAndDial.NO_TEXT,
                        R.id.button_two, ACTION_NO, views);
                setRemoteViewButton(PhoneHmiConstants.EndCallAndDial.CLOSE_TEXT,
                        R.id.image_view_icon_close, ACTION_CLOSE, views);
                buttonIds = new int[]{R.id.button_one, R.id.button_two, R.id.image_view_icon_close};
            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout.popup_two_button);
                setRemoteViewButton(PhoneHmiConstants.EndCallAndDial.YES_TEXT,
                        R.id.btn_yes, ACTION_YES, views);
                setRemoteViewButton(PhoneHmiConstants.EndCallAndDial.NO_TEXT,
                        R.id.btn_cancel, ACTION_NO, views);
                setRemoteViewButton(PhoneHmiConstants.EndCallAndDial.CLOSE_TEXT,
                        R.id.relative_layout_close, ACTION_CLOSE, views);
                buttonIds = new int[]{R.id.btn_yes, R.id.btn_cancel, R.id.relative_layout_close};
            }
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PhoneHmiConstants.DisableComPopup.PRIORITY).setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(PhoneHmiConstants.DisableComPopup.LIST_SIZE_ZERO).setContent(views)
                    .setUserOperation(true).setCanceledOnTouchOutside(true);
            setRemoteViewText(views);

            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            if (mPopupPresenter != null) {
                sReceiptNumber = mPopupPresenter.showPopup(new PopupObject(reqInfo, this, this,
                        PhoneHmiConstants.PhonePopupIds.END_CALL_AND_DIAL_POPUP));
                // Set current call data details
                if (sEndCallData != null && sCallDetailsPresenter != null) {
                    sCallDetailsPresenter.addView(this);
                    sCallDetailsPresenter.setEndCallDialPopupCurrentCall(sEndCallData);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mPopupPresenter is null");
                sLogUtility.warn(PhoneHmiLogIds.ECADPH_SP_MPOPUP_PRSNTR_NULL);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
            sLogUtility.info(PhoneHmiLogIds.CALL_POPUP_RECEIPT_NO, sReceiptNumber,
                    "sReceiptNumber = " + sReceiptNumber);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mContext is null");
            sLogUtility.warn(PhoneHmiLogIds.ECADPH_SP_MCONTEXT_NULL);
        }
        TraceLog.exitLog();
        return sReceiptNumber;
    }

    /**
     * @brief Method used to set popup display position.
     * @return Point : represents the position.
     */
    private Point setDisplayPosition() {
        return new Point(PhoneHmiConstants.POPUP_WIDTH, PhoneHmiConstants.POPUP_HEIGHT);
    }

    /**
     * @param deviceId : device id.
     * @return String : returns device name.
     * @brief This method is used to get device name.
     */
    private String getPhoneName(String deviceId) {
        TraceLog.entryLog();
        String deviceName = PhoneHmiConstants.CONST_BLUETOOTH_DEFAULT_NAME;
        IDeviceDetailsPresenter deviceDetailsInstance = DeviceDetailsPresenter.getInstance();
        if (deviceDetailsInstance != null) {
            deviceName = deviceDetailsInstance.getPhoneName(deviceId);
        }
        TraceLog.exitLog();
        return deviceName;
    }

    /**
     * @param remoteViews : Instance of RemoteViews
     * @brief Method to set popup view text.
     */
    private void setRemoteViewText(RemoteViews remoteViews) {
        TraceLog.entryLog();
        if (remoteViews != null) {
            String currentPhoneName = PhoneHmiConstants.CONST_BLUETOOTH_DEFAULT_NAME;
            if (sEndCallData != null) {
                currentPhoneName = getPhoneName(sEndCallData.getDeviceId());
            }

            String selectedPhoneName = getPhoneName(sSelectedDeviceId);

            //CACDF-35074 - handled device name length to avoid message truncation
            String message;
            String currentPhoneNameConcat = (currentPhoneName != null
                    && currentPhoneName.length() > PhoneHmiConstants.DEVICE_NAME_MAX_LENGTH)
                    ? PhoneHmiConstants.STRING_CONCAT_SYMBOL
                    : PhoneHmiConstants.EMPTY_SPACE;
            String selectedPhoneNameConcat = (selectedPhoneName != null
                    && selectedPhoneName.length() > PhoneHmiConstants.DEVICE_NAME_MAX_LENGTH)
                    ? PhoneHmiConstants.STRING_CONCAT_SYMBOL
                    : PhoneHmiConstants.EMPTY_SPACE;

            message = String.format(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.EndCallAndDial.MESSAGE), currentPhoneName,
                    currentPhoneNameConcat, selectedPhoneName, selectedPhoneNameConcat);

            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                remoteViews.setTextViewText(R.id.text_view_message1, message);
                remoteViews.setTextViewText(R.id.button_one, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.EndCallAndDial.YES));
                remoteViews.setTextViewText(R.id.button_two, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.EndCallAndDial.NO));
            } else {
                remoteViews.setTextViewText(R.id.tv_message, message);
                remoteViews.setTextViewText(R.id.btn_yes, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.EndCallAndDial.YES));
                remoteViews.setTextViewText(R.id.btn_cancel, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.EndCallAndDial.NO));
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "remoteViews is null");
            sLogUtility.warn(PhoneHmiLogIds.ECADPH_SRVT_REMOTE_VIEWS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @param name        : Button name.
     * @param resId       : Button resource id.
     * @param action      : Action to be performed.
     * @param remoteViews : Instance of RemoteViews.
     * @breif Method to set remote view button
     */
    private void setRemoteViewButton(String name, int resId, String action, RemoteViews remoteViews) {
        TraceLog.entryLog();
        if (PopupManager.getInstance() != null) {
            final Intent onClickIntent = PopupManager.getInstance().createIntent();
            onClickIntent.setClass(mContext.getApplicationContext(),
                    EndCallAndDialPopupHandler.EndCallAndDialPopupReceiver.class);
            onClickIntent.setAction(action);
            onClickIntent.putExtra(name, resId);
            final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentReqId, onClickIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            mPendingIntentReqId++;
            remoteViews.setOnClickPendingIntent(resId, onClickPendingIntent);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PopupManager is null");
            sLogUtility.warn(PhoneHmiLogIds.ECADPH_SRVB_POPUP_MNGR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @param position      : position
     * @param receiptNumber : receipt number
     * @param resourceId    : resource id
     * @return PopupListItemViewInfo : return PopupListItemViewInfo
     * @brief Override method of ExtPopupNotificationListener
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
     * @param i  : position of seekbar
     * @param i1 : seekbar first position
     * @param i2 : seekbar second position
     * @brief Override method of ExtPopupNotificationListener invoked on interaction of  seek bar in popup.
     */
    @Override
    public void onSeekBarProgressChanged(int i, int i1, int i2) {
        TraceLog.entryLog();
        //Do nothing
        TraceLog.exitLog();
    }

    /**
     * @param displayStatus : display status
     * @param extInfo       : information
     * @param receiptNumber : receipt Number
     * @brief Override method of ExtPopupNotificationListener invoked when popup state changes.
     */
    @Override
    public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus = [" + displayStatus + "], extInfo = ["
                + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        sLogUtility.info(PhoneHmiLogIds.CALL_POPUP_STATE_CHANGE_PARAM,
                new Integer[]{displayStatus, extInfo, receiptNumber},
                "displayStatus = [" + displayStatus + "], extInfo = ["
                        + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        ConcurrentHashMap<Integer, String> receiptCancelMap =
                mPopupPresenter.getReceiptCancelMapList();
        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
            sReceiptNumber = receiptNumber;
            ConcurrentHashMap<Integer, Integer> popupList = PhoneFragmentPresenter.getInstance().getPopupList();
            popupList.put(PhoneHmiConstants.PhonePopupIds.END_CALL_AND_DIAL_POPUP, sReceiptNumber);
            PhoneFragmentPresenter.getInstance().setPopupList(popupList);
            sCallDetailsPresenter.setEndCallPopupIsShowing(true);

        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            sActionYesSelected = false;
            PhoneFragmentPresenter.getInstance().clearPopupId(
                    PhoneHmiConstants.PhonePopupIds.END_CALL_AND_DIAL_POPUP, sReceiptNumber);
            sReceiptNumber = PhoneHmiConstants.INVALID_POSITION;
            sReceiptCancelMap.remove(receiptNumber);
            if (sCallDetailsPresenter != null) {
                sCallDetailsPresenter.setEndCallDialPopupCurrentCall(null);
                sCallDetailsPresenter.removeView(this);
                sCallDetailsPresenter.setEndCallPopupIsShowing(false);
            }
            sReceiptInstanceMap.remove(receiptNumber);
            if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
                receiptCancelMap.remove(receiptNumber);
                mPopupPresenter.setReceiptCancelMapList(receiptCancelMap);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid receipt number");
            sLogUtility.info(PhoneHmiLogIds.CALL_POPUP_INVALID_RECEIPT, "Invalid receipt number");
        }
        if (sReceiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                cancelPopup();
            }
        }
        if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                sReceiptNumber = receiptNumber;
                cancelPopup();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param receipt : Receipt number of popup
     * @brief Invoked when popup show method is invoked to popup service
     */
    @Override
    public void onPopupShowComplete(int receipt) {
        TraceLog.entryLog();
        sReceiptInstanceMap.put(receipt, this);
        TraceLog.exitLog();
    }

    /**
     * @brief Cancels the popup sent from this class
     */
    private static void cancelPopup() {
        TraceLog.entryLog();
        if (PopupManager.getInstance() != null) {
            try {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancelling popup = [" + sReceiptNumber + "]");
                sLogUtility.info(PhoneHmiLogIds.CALL_POPUP_CANCEL, sReceiptNumber,
                        "cancelling popup = [" + sReceiptNumber + "]");
                boolean cancelReturn = PopupManager.getInstance().cancel(sReceiptNumber, true);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancel() return value = [" + cancelReturn + "]");
                sLogUtility.info(PhoneHmiLogIds.CALL_POPUP_CANCEL_RETURN, cancelReturn,
                        "cancel() return value = [" + cancelReturn + "]");
                sCallDetailsPresenter.setEndCallDialPopupCurrentCall(null);
                if (!cancelReturn) {
                    sReceiptCancelMap.put(sReceiptNumber, PhoneHmiConstants.CANCEL_POPUP);
                }
            } catch (RemoteException exception) {
                TraceLog.exceptionLog("cancelPopup:RemoteException", exception);
                sLogUtility.warn(PhoneHmiLogIds.CALL_POPUP_EXCEPTION, exception.getMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "PopupManager is null");
            sLogUtility.warn(PhoneHmiLogIds.ECADPH_CP_POPUP_MNGR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when call status is changed
     * @param callDataList : Contains call data list
     */
    @Override
    public void callStatusChanged(List<CallData> callDataList) {
        //Do nothing
    }

    /**
     * @brief Function used to update call duration.
     * @param callId  : Contains the active call Id
     * @param duration : Contains the call duration
     */
    @Override
    public void updateCallDuration(int callId, long duration) {
        //Do nothing
    }

    /**
     * @brief Function used to notify the call audio transfer changes.
     * @param deviceId : Contains the bluetooth device address
     * @param state : Contains the audio transfer status
     */
    @Override
    public void callAudioTransferStatusChanged(String deviceId, int state) {
       //Do nothing
    }

    /**
     * @brief Overridden function used to notify the call mute status changes.
     * @param micMuteStatus : mic mute status.
     */
    @Override
    public void callMuteStatusChanged(int micMuteStatus) {
        //Do nothing
    }

    @Override
    public void removeMultiCallScreen(List<CallData> callDataList) {
        //Do nothing
    }

    @Override
    public void closePU0047Popup() {
        //Do nothing
    }

    @Override
    public void closeEndCallAndDialPopup() {
        handleClickYes();
    }

    /**
     * @brief Close End and Dial popup
     */
    @Override
    public void dismissEndCallAndDialPopup() {
        if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
            cancelPopup();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
            sLogUtility.info(PhoneHmiLogIds.CALL_POPUP_CANCEL_POPUP, sReceiptNumber,
                    "sReceiptNumber = " + sReceiptNumber);
        }
    }


    /**
     * @brief Invoked when popup is clicked yes
     */
    public void handleClickYes() {
        TraceLog.entryLog();
        if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
            if (sActionYesSelected) {
                startNewCall();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sActionYesSelected is false");
                sLogUtility.info(PhoneHmiLogIds.END_CALL_AND_DIAL_POPUP_ACTION_YES_NOT_SELECTED);
            }
            cancelPopup();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
            sLogUtility.info(PhoneHmiLogIds.CALL_POPUP_CLICK_YES, sReceiptNumber,
                    "sReceiptNumber = " + sReceiptNumber);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method used to end current call and start a new call.
     */
    private void startNewCall() {
        TraceLog.entryLog();
        if (sCallDetailsPresenter != null) {
            sCallDetailsPresenter.terminateAllCalls(sEndCallData,
                    sSelectedPhoneNumber, sSelectedDeviceId);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief BroadcastReceiver class for End Call and Dial Popup.
     */
    public static class EndCallAndDialPopupReceiver extends BroadcastReceiver {

        /**
         * Instance of ICallDetailsPresenter
         */
        ICallDetailsPresenter mCallDetailsPresenter;

        /**
         * Instance of IDeviceDetailsPresenter
         */
        IDeviceDetailsPresenter mDeviceDetailsPresenter;

        /**
         * @param context : Context of the using class.
         * @param intent  : Intent received from the broadcast.
         * @brief Overridden method invoked when new broadcast is received.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            mCallDetailsPresenter = CallDetailsPresenter.getInstance();

            if (intent != null && intent.getAction() != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "intent.action = " + intent.getAction());
                sLogUtility.info(PhoneHmiLogIds.CALL_POPUP_ON_RECEIVE, intent.getAction(),
                        "intent.action = " + intent.getAction());
                EndCallAndDialPopupHandler handler = sReceiptInstanceMap.get(sReceiptNumber);
                String action = intent.getAction();
                switch (action) {
                    case ACTION_NO:
                    case ACTION_CLOSE:
                        handlePopupCancel();
                        break;
                    case ACTION_YES:
                        sActionYesSelected = true;
                        if (handler != null) {
                            handler.handleClickYes();
                        } else {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "handler is null");
                            sLogUtility.warn(PhoneHmiLogIds.END_CALL_AND_DIAL_POPUP_HANDLER_NULL);
                        }
                        break;
                    default:
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Invalid action : " + action);
                        sLogUtility.info(PhoneHmiLogIds.CALL_POPUP_ON_RECEIVE_INVALID, action,
                                "Invalid action : " + action);
                        break;
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "intent is null");
                sLogUtility.warn(PhoneHmiLogIds.ECADPH_OR_INTENT_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Invoked when popup is cancelled
         */
        private void handlePopupCancel() {
            TraceLog.entryLog();
            if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
                cancelPopup();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
                sLogUtility.info(PhoneHmiLogIds.CALL_POPUP_CANCEL_POPUP, sReceiptNumber,
                        "sReceiptNumber = " + sReceiptNumber);
            }
            TraceLog.exitLog();
        }
    }
}

