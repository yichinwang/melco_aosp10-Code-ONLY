/**
 * @file        DeviceManagerInfoPopupHandler.java
 * @brief       This Dialog class used to show pop up for device manager info. SID: PU532
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rijo Jose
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
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDeviceSettingsView;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Class used to show device manager info pop up.
 */

public class DeviceManagerInfoPopupHandler extends PopupBaseHandler implements ExtPopupNotificationListener,
        PopupHandlerListener, IDeviceSettingsView {

    /**
     * Bundle sent with the broadcast
     */
    private static Bundle sBundle;

    /**
     * LogUtility Instance
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Request code one
     */
    private static final int REQ_CODE_ONE = PhoneHmiConstants.REQ_CODE_ONE;

    /**
     * String constant to hold button action ok.
     */
    private static final String ACTION_OK = "com.mitsubishielectric.ahu.app.phone.ok";

    /**
     * String constant to hold button action close.
     */
    private static final String ACTION_CLOSE = "com.mitsubishielectric.ahu.app.phone.close";

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * Presenter instance of device settings details
     */
    private static IDeviceSettingsPresenter sDeviceSettingsPresenter;

    /**
     * variable to store ReceiptNumber.
     */
    private static int sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = 0;

    /**
     * @brief Constructor of DeviceManagerInfoPopupHandler.
     * @param context : Context of the DeviceListFragment.
     */
    public DeviceManagerInfoPopupHandler(Context context) {
        super(context);

        TraceLog.entryLog();
        mContext = context;
        sDeviceSettingsPresenter = DeviceSettingsPresenter.getInstance(mContext);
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
        if (mContext != null) {

            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.one_button_popup);
            setRemoteViewText(views);
            setRemoteViewButton(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.DeviceManagerInfoPopup.OK), R.id.button_one, ACTION_OK, views);
            setRemoteViewButton(PhoneHmiConstants.KEY_POPUP_BUTTON_CLOSE,
                    R.id.image_view_icon_close, ACTION_CLOSE, views);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PhoneHmiConstants.DeviceManagerInfoPopup.PRIORITY)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(PhoneHmiConstants.DeviceManagerInfoPopup.LIST_SIZE_ZERO)
                    .setContent(views)
                    .setUserOperation(true);

            int[] buttonIds = {R.id.button_one, R.id.image_view_icon_close};

            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            reqInfo.setCanceledOnTouchOutside(true);
            if (mPopupPresenter != null) {
                sReceiptNumber = mPopupPresenter.showPopup(new PopupObject(reqInfo, this, this,
                        PhoneHmiConstants.PhonePopupIds.DEVICE_MANAGER_INFO_POPUP));
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mPopupPresenter is null");
                sLogUtility.warn(PhoneHmiLogIds.DMIPH_SP_MPOPUP_PRSNTR_NULL);
            }
            sDeviceSettingsPresenter.addView(this);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
            sLogUtility.info(PhoneHmiLogIds.DEVICE_MANAGER_INFO_POPUP_RECEIPT_NO, sReceiptNumber,
                    "sReceiptNumber = " + sReceiptNumber);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mContext is null");
            sLogUtility.warn(PhoneHmiLogIds.DMIPH_SP_MCONTEXT_NULL);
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
     * @brief Invoked when popup show method is invoked to popup service
     * @param receipt : Receipt number of popup
     */
    @Override
    public void onPopupShowComplete(int receipt) {
        TraceLog.entryLog();
        //Do nothing
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     */
    private void setRemoteViewText(RemoteViews remoteViews) {
        TraceLog.entryLog();
        if (remoteViews != null) {
            remoteViews.setTextViewText(R.id.text_view_message, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.DeviceManagerInfoPopup.DEVICE_MANAGER_INFO));
            remoteViews.setTextViewText(R.id.button_one, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.DeviceManagerInfoPopup.OK));
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "remoteViews is null");
            sLogUtility.warn(PhoneHmiLogIds.DMIPH_SRVT_REMOTE_VIEWS_NULL);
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
        onClickIntent.setClass(mContext.getApplicationContext(), DeviceManagerInfoPopupHandler
                .DeviceManagerInfoPopupReceiver.class);
        onClickIntent.setAction(action);
        onClickIntent.putExtra(name, resId);
        final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext, mPendingIntentReqId,
                onClickIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        mPendingIntentReqId++;
        remoteViews.setOnClickPendingIntent(resId, onClickPendingIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief Method will be triggered onStateChanged of popup
     * @param displayStatus : display status
     * @param extInfo : information
     * @param receiptNumber : receipt Number
     */
    @Override
    public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus = [" + displayStatus + "], extInfo = ["
                + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        sLogUtility.info(PhoneHmiLogIds.DEVICE_MANAGER_INFO_POPUP_STATE_CHANGE_PARAM,
                new Integer[]{displayStatus, extInfo, receiptNumber},
                "displayStatus = [" + displayStatus + "], extInfo = ["
                        + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        ConcurrentHashMap<Integer, String> receiptCancelMap =
                mPopupPresenter.getReceiptCancelMapList();
        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
            sReceiptNumber = receiptNumber;
            ConcurrentHashMap<Integer, Integer> popupList = PhoneFragmentPresenter.getInstance().getPopupList();
            popupList.put(PhoneHmiConstants.PhonePopupIds.DEVICE_MANAGER_INFO_POPUP, sReceiptNumber);
            PhoneFragmentPresenter.getInstance().setPopupList(popupList);
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            PhoneFragmentPresenter.getInstance().clearPopupId(
                    PhoneHmiConstants.PhonePopupIds.DEVICE_MANAGER_INFO_POPUP, sReceiptNumber);
            sReceiptNumber = PhoneHmiConstants.INVALID_POSITION;
            sDeviceSettingsPresenter.removeView(this);
            sReceiptCancelMap.remove(receiptNumber);
            if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
                receiptCancelMap.remove(receiptNumber);
                mPopupPresenter.setReceiptCancelMapList(receiptCancelMap);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneConstants.TAG, "invalid status");
        }
        if (sReceiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                dismissPopup();
            }
        }
        if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                sReceiptNumber = receiptNumber;
                dismissPopup();
            }
        }
        TraceLog.exitLog();
    }


    /**
     * Method to dismiss popup
     */
    private static void dismissPopup() {
        TraceLog.entryLog();
        try {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancelling popup = [" + sReceiptNumber + "]");
            sLogUtility.info(PhoneHmiLogIds.DEVICE_MANAGER_INFO_POPUP_CANCEL_POPUP, sReceiptNumber,
                    "cancelling popup = [" + sReceiptNumber + "]");
            boolean cancelReturn = PopupManager.getInstance().cancel(sReceiptNumber, true);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancel() return value = [" + cancelReturn + "]");
            sLogUtility.info(PhoneHmiLogIds.DEVICE_MANAGER_INFO_POPUP_CANCEL_RETURN, cancelReturn,
                    "cancel() return value = [" + cancelReturn + "]");
            if (!cancelReturn) {
                sReceiptCancelMap.put(sReceiptNumber, PhoneHmiConstants.CANCEL_POPUP);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("dismissPopup:RemoteException", exception);
            sLogUtility.warn(PhoneHmiLogIds.DEVICE_MANAGER_INFO_POPUP_EXCEPTION, exception.getMessage(),
                    " " + exception);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used for screen changing.
     * @param screenId : Screen id of Device List screen
     */
    @Override
    public void onChangeScreen(int screenId) {
        //do nothing
    }

    /**
     * @brief Method used for notifying device data status change from DeviceSettingsPresenter to
     *        DeviceSettingsView.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        //do nothing
    }

    /**
     * @brief Function used to notify the global DND status changes.
     * @param status : Hold the global DND status value.
     */
    @Override
    public void onGlobalDndStatusChange(boolean status) {
        //do nothing
    }

    /**
     * @brief Function used to close dnd settings screen
     */
    @Override
    public void closeDndSettingsDialog() {
        //do nothing
    }

    /**
     * @brief Function used to close device info popup
     */
    @Override
    public void closeInfoPopup() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "popup dismiss called");
        dismissPopup();
        TraceLog.exitLog();
    }

    /**
     * @brief BroadcastReceiver class for Device Manager Info Limit Popup.
     */
    public static class DeviceManagerInfoPopupReceiver extends BroadcastReceiver {

        /**
         * @brief Overridden method invoked when new broadcast is received.
         * @param context : Context of the using class.
         * @param intent : Intent received from the broadcast.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            TraceLog.log(PhoneHmiConstants.TAG, "DeviceManagerInfoPopupReceiver");

            if (intent != null && intent.getAction() != null) {
                String actionReceived = intent.getAction();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "intent action = " + actionReceived);
                sLogUtility.info(PhoneHmiLogIds.DEVICE_MANAGER_INFO_POPUP_ON_RECEIVE, actionReceived,
                        "intent action = " + actionReceived);
                switch (actionReceived) {
                    case ACTION_CLOSE:
                    case ACTION_OK:
                        handleClick();
                        break;

                    default:
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "unhandled action");
                        sLogUtility.info(PhoneHmiLogIds.DEVICE_MANAGER_INFO_POPUP_ON_RECEIVE_INVALID,
                                "unhandled action");
                        break;
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.DMIPH_OR_INTENT_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Invoked when popup buttons clicked
         */
        private void handleClick() {
            TraceLog.entryLog();
            if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
                dismissPopup();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
                sLogUtility.info(PhoneHmiLogIds.DEVICE_MANAGER_INFO_POPUP_INVALID_ID, sReceiptNumber,
                        "sReceiptNumber = " + sReceiptNumber);
            }
            TraceLog.exitLog();
        }
    }
}