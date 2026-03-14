/**
 * @file      DownloadDataPopupHandler.java
 * @brief     Popup Handler class for download data.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Reshma C R
 */

package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.bluetooth.BluetoothProfile;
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
import com.mitsubishielectric.ahu.app.phone.domain.model.ListData;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupHandlerListener;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupObject;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDeviceSettingsView;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Popup Handler class for download data popup.
 */
public class DownloadDataPopupHandler extends PopupBaseHandler implements ExtPopupNotificationListener,
        PopupHandlerListener, IDeviceSettingsView {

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
     * Popup ReceiptNumber
     */
    private static int sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;

    /**
     * LogUtility Instance
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Instance of Context.
     */
    private static Context sContext;

    /**
     * IPhoneBookPresenter instance
     */
    private static IDeviceSettingsPresenter sDeviceSettingsPresenter;

    /**
     * IPhoneBookPresenter instance
     */
    private static IPhoneBookPresenter sPhoneBookPresenter;

    /**
     * Represents the active device id.
     */
    private static String sActiveDeviceId;

    /**
     * Variable for checking whether popup is accepted by user
     */
    private static boolean sIsUserAccepted = false;

    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Instance of ExtPopupNotificationListener
     */
    private ExtPopupNotificationListener mExtPopupNotificationListener;

    /**
     * Variable for checking whether popup is open
     */
    private boolean mIsPopupOpen;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = 0;

    /**
     * @brief Constructor of DownloadDataPopupHandler.
     * @param context : Instance of Context.
     * @param extPopupNotificationListener : Instance of ExtPopupNotificationListener.
     * @param deviceId : Represents the device id.
     */
    public DownloadDataPopupHandler(Context context, ExtPopupNotificationListener extPopupNotificationListener,
                                    String deviceId) {
        super(context);
        TraceLog.entryLog();
        this.sContext = context;
        this.mExtPopupNotificationListener = extPopupNotificationListener;
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        sPhoneBookPresenter = PhoneBookPresenter.getInstance();
        sActiveDeviceId = deviceId;
        sDeviceSettingsPresenter = DeviceSettingsPresenter.getInstance(sContext);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to show popup.
     * @param bundle : Instance of Bundle.
     * @return int : receipt number will be returned.
     */
    @Override
    public int showPopup(Bundle bundle) {
        TraceLog.entryLog();
        if (sContext != null) {

            RemoteViews views = new RemoteViews(sContext.getPackageName(), R.layout.popup_two_button_with_title);
            setRemoteViewText(views);
            setRemoteViewButton(
                    PhoneHmiConstants.TwoButtonPopup.YES_TEXT, R.id.btn_yes, ACTION_YES, views);
            setRemoteViewButton(
                    PhoneHmiConstants.TwoButtonPopup.NO_TEXT, R.id.btn_cancel, ACTION_NO, views);
            setRemoteViewButton(
                    PhoneHmiConstants.TwoButtonPopup.CLOSE_TEXT, R.id.relative_layout_close, ACTION_CLOSE, views);
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PhoneHmiConstants.POPUP_CATEGORY_TWO_PRIORITY).setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(PhoneHmiConstants.DisableComPopup.LIST_SIZE_ZERO).setContent(views)
                    .setUserOperation(true).setCanceledOnTouchOutside(true);
            int[] buttonIds = {R.id.btn_yes, R.id.btn_cancel, R.id.relative_layout_close};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            if (mPopupPresenter != null) {
                sReceiptNumber = mPopupPresenter.showPopup(new PopupObject(reqInfo,
                        this, this,
                        PhoneHmiConstants.PhonePopupIds.DOWNLOAD_DATA_POPUP));
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mPopupPresenter is null");
                sLogUtility.warn(PhoneHmiLogIds.DWDPH_SP_MPOPUP_PRSNTR_NULL);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
            sLogUtility.info(PhoneHmiLogIds.DOWNLOAD_POPUP_RECEIPT_NO, sReceiptNumber,
                    "sReceiptNumber = " + sReceiptNumber);
            sDeviceSettingsPresenter.addView(this);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.DWDPH_SP_MCONTEXT_NULL);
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
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     */
    private void setRemoteViewText(RemoteViews remoteViews) {
        TraceLog.entryLog();
        if (remoteViews != null) {
            remoteViews.setTextViewText(R.id.tv_title, PhoneUtilities.getResourceString(sContext,
                    PhoneStringConstants.DownloadData.PHONEBOOK_TEXT));
            remoteViews.setTextViewText(R.id.tv_message, PhoneUtilities.getResourceString(sContext,
                    PhoneStringConstants.DownloadData.DOWNLOAD_DATA_MSG_TEXT));
            remoteViews.setTextViewText(R.id.btn_yes, PhoneUtilities.getResourceString(sContext,
                    PhoneStringConstants.TwoButtonPopup.YES));
            remoteViews.setTextViewText(R.id.btn_cancel, PhoneUtilities.getResourceString(sContext,
                    PhoneStringConstants.TwoButtonPopup.NO));
            remoteViews.setTextViewText(R.id.tv_title, PhoneUtilities.getResourceString(sContext,
                    PhoneStringConstants.Phonebook.TITLE));
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "remoteViews is null");
            sLogUtility.warn(PhoneHmiLogIds.DWDPH_SRVT_REMOTE_VIEWS_NULL);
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
    private void setRemoteViewButton(String name, int resId, String action, RemoteViews remoteViews) {
        TraceLog.entryLog();
        final Intent onClickIntent = PopupManager.getInstance().createIntent();
        onClickIntent.setClass(sContext.getApplicationContext(), DownloadDataPopupReceiver.class);
        onClickIntent.setAction(action);
        onClickIntent.putExtra(name, resId);
        final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(sContext, mPendingIntentReqId,
                onClickIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        mPendingIntentReqId++;
        remoteViews.setOnClickPendingIntent(resId, onClickPendingIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief Override method of ExtPopupNotificationListener
     * @param position : position
     * @param receiptNumber : receipt number
     * @param resourceId : resource id
     * @return PopupListItemViewInfo : return PopupListItemViewInfo
     */
    @Override
    public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int resourceId) {
        return null;
    }

    /**
     * @brief Override method of ExtPopupNotificationListener
     * @param i : position of seekbar
     * @param i1 : seekbar first position
     * @param i2 : seekbar second position
     */
    @Override
    public void onSeekBarProgressChanged(int i, int i1, int i2) {
        //do nothing
    }

    /**
     * @brief Override method of ExtPopupNotificationListener for handling sReceiptNumber
     * @param displayStatus : display status
     * @param extInfo : information
     * @param receiptNumber : receipt Number
     */
    @Override
    public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
        TraceLog.entryLog();
        mIsPopupOpen = false;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus = [" + displayStatus + "], extInfo = ["
                + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        sLogUtility.info(PhoneHmiLogIds.DOWNLOAD_POPUP_STATE_CHANGE_PARAM,
                new Integer[]{displayStatus, extInfo, receiptNumber},
                "displayStatus = [" + displayStatus + "], extInfo = ["
                        + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        ConcurrentHashMap<Integer, String> receiptCancelMap =
                mPopupPresenter.getReceiptCancelMapList();
        sLogUtility.info(PhoneHmiLogIds.DOWNLOAD_POPUP_IS_USER_INTERACTED, sIsUserAccepted);
        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
            // Set sIsUserAccepted as false if thr popup is showing
            sIsUserAccepted = false;
            sReceiptNumber = receiptNumber;
            ConcurrentHashMap<Integer, Integer> popupList = PhoneFragmentPresenter.getInstance().getPopupList();
            popupList.put(PhoneHmiConstants.PhonePopupIds.DOWNLOAD_DATA_POPUP, sReceiptNumber);
            PhoneFragmentPresenter.getInstance().setPopupList(popupList);
            mIsPopupOpen = true;
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            // If popup is closed without user tapping Yes.Then notify the popup is denied
            if (!sIsUserAccepted) {
                notifyContactAccessDenied();
            }
            sIsUserAccepted = false;
            PhoneFragmentPresenter.getInstance().clearPopupId(
                    PhoneHmiConstants.PhonePopupIds.DOWNLOAD_DATA_POPUP, sReceiptNumber);
            sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;
            sReceiptCancelMap.remove(receiptNumber);
            mDeviceDetailsPresenter.setLastViewedScreen(PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE);
            if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
                receiptCancelMap.remove(receiptNumber);
                mPopupPresenter.setReceiptCancelMapList(receiptCancelMap);
            }
            sDeviceSettingsPresenter.removeView(this);
        } else {
            TraceLog.qLog(Log.WARN, PhoneConstants.TAG, "Invalid display status");
            sLogUtility.info(PhoneHmiLogIds.DOWNLOAD_POPUP_DISPLAY_STATUS, "Invalid display status");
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
     * @brief Cancels the popup sent from this class
     */
    private static void cancelPopup() {
        TraceLog.entryLog();
        try {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancelling popup = [" + sReceiptNumber + "]");
            boolean cancelReturn = PopupManager.getInstance().cancel(sReceiptNumber, true);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancel() return value = [" + cancelReturn + "]");
            sLogUtility.info(PhoneHmiLogIds.DOWNLOAD_POPUP_CANCEL_POPUP, sReceiptNumber,
                    "sReceiptNumber = " + sReceiptNumber);
            sLogUtility.info(PhoneHmiLogIds.DOWNLOAD_POPUP_CANCEL_POPUP_RETURN, cancelReturn,
                    "cancel() return value = [" + cancelReturn + "]");
            if (!cancelReturn) {
                sReceiptCancelMap.put(sReceiptNumber, PhoneHmiConstants.CANCEL_POPUP);
            }
        } catch (RemoteException execption) {
            TraceLog.exceptionLog("cancelPopup:RemoteException", execption);
            sLogUtility.warn(PhoneHmiLogIds.DOWNLOAD_POPUP_EXCEPTION, execption.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Invoked when popup show method is invoked to popup service
     * @param receipt : Receipt number of popup
     */
    @Override
    public void onPopupShowComplete(int receipt) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "]");
        sLogUtility.info(PhoneHmiLogIds.DOWNLOAD_POPUP_COMPLETE, receipt,
                "receipt = [" + receipt + "]");
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used for screen changing.
     * @param screenId : Screen id of Device List screen
     */
    @Override
    public void onChangeScreen(int screenId) {
        //do nothing.
    }

    /**
     * @brief Method used for notifying device data status changes.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        if (deviceData != null) {
            ListData listData = sDeviceSettingsPresenter.getSelectedDevice();
            DeviceData selectedDeviceData = listData.getDeviceData();
            if (selectedDeviceData != null) {
                String currentDeviceId = selectedDeviceData.getDeviceId();
                String receivedDeviceId = deviceData.getDeviceId();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "currentDeviceId=>" + currentDeviceId
                        + "__receivedDeviceId=>" + receivedDeviceId);
                sLogUtility.info(PhoneHmiLogIds.DOWNLOAD_POPUP_DATA_CURRENT_ID, currentDeviceId,
                        "currentDeviceId=>" + currentDeviceId);
                sLogUtility.info(PhoneHmiLogIds.DOWNLOAD_POPUP_DATA_RECEIVED_ID, receivedDeviceId,
                        "__receivedDeviceId=>" + receivedDeviceId);
                if (currentDeviceId.equals(receivedDeviceId)) {
                    listData.setDeviceData(deviceData);
                    sDeviceSettingsPresenter.setSelectedDevice(listData);
                    int pbapConnectionStatus = deviceData.getProfileMap().get(PhoneHmiConstants
                            .KEY_PBAP_PROFILE);
                    int hfpConnectionStatus = deviceData.getProfileMap().get(PhoneHmiConstants
                            .KEY_HFP_PROFILE);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "pbapConnectionStatus=>"
                            + pbapConnectionStatus + "_hfpConnectionStatus=>"
                            + hfpConnectionStatus + "_mIsPopupOpen_" + mIsPopupOpen);
                    sLogUtility.info(PhoneHmiLogIds.DOWNLOAD_POPUP_HFP_STATUS, hfpConnectionStatus,
                            "_hfpConnectionStatus=>" + hfpConnectionStatus);
                    sLogUtility.info(PhoneHmiLogIds.DOWNLOAD_POPUP_PBAP_STATUS, pbapConnectionStatus,
                            "pbapConnectionStatus=> + pbapConnectionStatus");

                    if (hfpConnectionStatus == BluetoothProfile.STATE_DISCONNECTED && mIsPopupOpen) {
                        try {
                            boolean cancelReturn = PopupManager.getInstance().cancel(sReceiptNumber, true);
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancelling popup = ["
                                    + sReceiptNumber + "]" + "cancel() return value = [" + cancelReturn + "]");
                            sLogUtility.info(PhoneHmiLogIds.DOWNLOAD_POPUP_DEVICE_STATUS_RETURN, cancelReturn,
                                    "cancel() return value = [" + cancelReturn + "]");
                        } catch (RemoteException exception) {
                            TraceLog.exceptionLog("cancel exception", exception);
                            sLogUtility.warn(PhoneHmiLogIds.DOWNLOAD_POPUP_CANCEL_EXCEPTION, exception.getMessage(),
                                    "cancel exception");
                        }
                    }
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
            sLogUtility.warn(PhoneHmiLogIds.DWDPH_ODDSC_DVC_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the global DND status changes.
     * @param status : Hold the global DND status value.
     */
    @Override
    public void onGlobalDndStatusChange(boolean status) {
        //do nothing.
    }

    /**
     * @brief Function used to close dnd settings screen
     */
    @Override
    public void closeDndSettingsDialog() {
        //do nothing.
    }

    /**
     * @brief BroadcastReceiver class for download data Popup.
     */
    public static class DownloadDataPopupReceiver extends BroadcastReceiver {

        /**
         * @brief Overridden method invoked when new broadcast is received.
         * @param context : Context of the using class.
         * @param intent : Intent received from the broadcast.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null && intent.getAction() != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "intent.action = " + intent.getAction());
                sLogUtility.info(PhoneHmiLogIds.DOWNLOAD_POPUP_ON_RECEIVE, intent.getAction(),
                        "intent.action = " + intent.getAction());
                String action = intent.getAction();
                switch (action) {
                    case ACTION_CLOSE:
                    case ACTION_NO:
                        handlePopupCancel();
                        break;

                    case ACTION_YES:
                        //Set user interacted true only if user tapped yes.
                        //Popup closing other that this have to be notified as popup denial
                        sIsUserAccepted = true;
                        handleClickYes();
                        break;

                    default:
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid action : " + action);
                        sLogUtility.info(PhoneHmiLogIds.DOWNLOAD_POPUP_ON_RECEIVE_INVALID, action,
                                "Invalid action : " + action);
                        break;
                }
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
                sLogUtility.info(PhoneHmiLogIds.DOWNLOAD_POPUP_CANCEL, sReceiptNumber,
                        "sReceiptNumber = " + sReceiptNumber);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Invoked when popup is clicked yes
         */
        private void handleClickYes() {
            TraceLog.entryLog();
            if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
                cancelPopup();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sActiveDeviceId = " + sActiveDeviceId);
                sLogUtility.info(PhoneHmiLogIds.DOWNLOAD_POPUP_CLICK_YES, sActiveDeviceId,
                        "sActiveDeviceId = " + sActiveDeviceId);
                sPhoneBookPresenter.requestPbapConnectionChange(sActiveDeviceId);

            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
                sLogUtility.info(PhoneHmiLogIds.DOWNLOAD_POPUP_CLICK_YES_INVALID, sReceiptNumber,
                        "sReceiptNumber = " + sReceiptNumber);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Invoked when popup is clicked No/Close
     */
    private static void notifyContactAccessDenied() {
        TraceLog.entryLog();
        sPhoneBookPresenter.notifyContactAccessDenied(sActiveDeviceId);
        TraceLog.exitLog();
    }
}
