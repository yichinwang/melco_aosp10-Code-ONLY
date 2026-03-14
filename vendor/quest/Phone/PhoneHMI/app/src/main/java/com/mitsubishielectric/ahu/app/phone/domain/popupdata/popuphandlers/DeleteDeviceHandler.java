/**
 * @file        DeleteDeviceHandler.java
 * @brief       Class used to handle delete device screen.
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
import com.mitsubishielectric.ahu.app.phone.domain.model.ListData;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupHandlerListener;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupObject;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDeviceSettingsView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.ISettingDialogCloseListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Class used to handle delete device screen.
 */
public class DeleteDeviceHandler extends PopupBaseHandler implements
        ExtPopupNotificationListener, PopupHandlerListener, IDeviceSettingsView {

    /**
     * Hashmap holding receipt number and bundle
     */
    private static HashMap<Integer, DeleteDeviceHandler> sReceiptInstanceMap = new HashMap<>();

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * Popup display time
     */
    private static final int POPUP_DISPLAY_TIME = PhoneHmiConstants.PAIRING_POPUP_DISPLAY_TIME;

    /**
     * String constant to hold button action Yes.
     */
    private static final String ACTION_YES = "com.mitsubishielectric.ahu.app.phone.yes";

    /**
     * String constant to hold button action No.
     */
    private static final String ACTION_NO = "com.mitsubishielectric.ahu.app.phone.no";

    /**
     * String constant to hold button action Back.
     */
    private static final String ACTION_BACK = "com.mitsubishielectric.ahu.app.phone.back";

    /**
     * Names of action Yes
     */
    private static final String NAME_YES = "button_yes";

    /**
     * Names of action No
     */
    private static final String NAME_NO = "button_no";

    /**
     * Names of action BACK
     */
    private static final String NAME_BACK = "button_back";

    /**
     * Popup ReceiptNumber
     */
    private static int sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Intent corresponding to popup click event Yes
     */
    private Intent mIntentYes;

    /**
     * Intent corresponding to popup click event No
     */
    private Intent mIntentNo;

    /**
     * Intent corresponding to popup click event Back
     */
    private Intent mIntentBack;

    /**
     * Instance of DeviceData.
     */
    private DeviceData mDeviceData = null;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = PhoneHmiConstants.DEVICE_CONST_ZERO;

    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Instance of IDeviceSettingsPresenter
     */
    private IDeviceSettingsPresenter mDeviceSettingsPresenter;

    /**
     * Integer value to denote popup type.
     */
    private int mPopupType = PhoneHmiConstants.INVALID_TYPE;

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * instance of ISettingDialogClose
     */
    private ISettingDialogCloseListener mISettingDialogCloseListener;

    /**
     *  Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * @brief Constructor of PopupBaseHandler.
     * @param context : Instance of Context.
     */
    public DeleteDeviceHandler(Context context, ISettingDialogCloseListener settingDialogCloseListener) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mScreenSize = PhoneUtilities.getScreenSize(mContext);
        mDeviceSettingsPresenter = DeviceSettingsPresenter.getInstance(mContext);
        mISettingDialogCloseListener = settingDialogCloseListener;
        ListData listData = mDeviceSettingsPresenter.getSelectedDevice();
        if (listData != null) {
            mDeviceData = listData.getDeviceData();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "list data null");
            sLogUtility.warn(PhoneHmiLogIds.LIST_DATA_NULL,
                    "list data",
                    "listData is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to show popup.
     * @param bundle : Instance of Bundle.
     */
    @Override
    public int showPopup(@NonNull Bundle bundle) {
        TraceLog.entryLog();
        mPopupType = bundle.getInt(PhoneHmiConstants.KEY_POPUP_TYPE);
        int receipt = PhoneHmiConstants.INVALID_RECEIPT;
        if (mContext != null) {
            RemoteViews views;
            views = new RemoteViews(mContext.getPackageName(), R.layout
                    .two_button_popup);
            views.setViewVisibility(R.id.image_view_icon_back, View.INVISIBLE);
            mIntentYes = setRemoteViewButton(NAME_YES, R.id.button_one, ACTION_YES, views);
            mIntentNo = setRemoteViewButton(NAME_NO, R.id.button_two, ACTION_NO, views);
            mIntentBack = setRemoteViewButton(NAME_BACK, R.id.image_view_icon_close,
                    ACTION_BACK, views);
            setRemoteViewText(views);
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PhoneHmiConstants.POPUP_CATEGORY_TWO_PRIORITY).setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN).setDisplayTime(POPUP_DISPLAY_TIME).setContent(views)
                    .setUserOperation(true).setCanceledOnTouchOutside(true);

            int[] buttonIds = new int[]{R.id.button_two, R.id.button_one, R.id.image_view_icon_close};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);

            receipt = mPopupPresenter.showPopup(new PopupObject(reqInfo, this, this,
                    mPopupType));
            sReceiptNumber = receipt;

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "context null");
            sLogUtility.warn(PhoneHmiLogIds.SHOW_POPUP_CONTEXT_NULL,
                    "pairing sequence popup",
                    "context null");
        }
        TraceLog.exitLog();
        return receipt;
    }

    /**
     * @breif Method to check the current connected device profile type
     * @param deviceData  : represents the deviceId of  paired device
     * @param profileType : represents the connected profile type
     */
    public int getConnectionStatusForDeleteReq(DeviceData deviceData, int profileType) {
        TraceLog.entryLog();
        Integer status = PhoneHmiConstants.INVALID_TYPE;
        if (deviceData != null) {
            HashMap<Integer, Integer> profileMap = deviceData.getProfileMap();
            status = profileMap.get(profileType);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "getConnectionStatusForDeleteReq()_device_Data is null");
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "status : " + status);
        sLogUtility.info(PhoneHmiLogIds.PHONE_CONNECTED_DEVICE_STATUS, status);
        TraceLog.exitLog();
        return status;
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
        onClickIntent.setClass(mContext.getApplicationContext(), DeleteDeviceReceiver.class);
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
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     */
    private void setRemoteViewText(@NonNull RemoteViews remoteViews) {
        TraceLog.entryLog();
        String heading = PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.DeleteDevice.DELETE_DEVICE_HEADER_TEXT);
        String messagePart1 = PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.DeleteDevice.DELETE_DEVICE_MSG_TEXT);
        String messagePart3 = PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.DeleteDevice.DELETE_DEVICE_SUB_TEXT);

        if (mDeviceData != null) {
            String deviceName = mDeviceData.getDeviceName();
            String deleteDeviceName = mDeviceData.getDeviceName();
            if (deviceName == null || deviceName.isEmpty()) {
                deviceName = PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.DeviceList.DEFAULT_BLUETOOTH_DEVICE_NAME);
                sLogUtility.info(PhoneHmiLogIds.DELETE_DEVICE_POPUP_DEVICE_NAME, deviceName);
            }
            if (deviceName.length() > PhoneHmiConstants.STRING_MAX_LENGTH) {
                deviceName = deviceName.substring(PhoneHmiConstants.START_POSITION,
                        PhoneHmiConstants.STRING_MAX_LENGTH) + PhoneHmiConstants.STRING_CONCAT_SYMBOL;
            }
            //for popup PU0090
            String currentPhoneNameConcat = (deleteDeviceName != null
                    && deleteDeviceName.length() > PhoneHmiConstants.DEVICE_NAME_MAX_LENGTH)
                    ? PhoneHmiConstants.STRING_CONCAT_SYMBOL
                    : PhoneHmiConstants.EMPTY_SPACE;

            messagePart1 = String.format(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.DeleteDevice.DELETE_DEVICE_MSG_TEXT), deviceName);
            messagePart3 = String.format(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.DeleteDevice.DELETE_DEVICE_SUB_TEXT),
                    deleteDeviceName, currentPhoneNameConcat);
        }
        int hfpStatus = getConnectionStatusForDeleteReq(mDeviceData, DeviceConstants.PROFILE_HFP);
        int a2dpStatus = getConnectionStatusForDeleteReq(mDeviceData, DeviceConstants.PROFILE_A2DP);
        String messagePart2 = PhoneHmiConstants.STRING_EMPTY;
        String no = PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.NoPhoneConnectedScreen.NO_BTN_TEXT);
        String yes = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .NoPhoneConnectedScreen.YES_BTN_TEXT);
        //For showing popup PU0090
        if (hfpStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT
                && a2dpStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "HFP and A2dp status true");
            remoteViews.setTextViewText(R.id.text_view_title, heading);
            remoteViews.setTextViewText(R.id.text_view_message1, messagePart3);
            remoteViews.setTextViewText(R.id.text_view_message2, messagePart2);
            remoteViews.setTextViewText(R.id.button_two, no);
            remoteViews.setTextViewText(R.id.button_one, yes);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "HFP and A2dp status false");
            remoteViews.setTextViewText(R.id.text_view_title, heading);
            remoteViews.setTextViewText(R.id.text_view_message1, messagePart1);
            remoteViews.setTextViewText(R.id.text_view_message2, messagePart2);
            remoteViews.setTextViewText(R.id.button_two, no);
            remoteViews.setTextViewText(R.id.button_one, yes);
            TraceLog.exitLog();
        }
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
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Sets receipt to popup instances
     * @param receipt : receipt number
     * @param popupHandler : Instance of {@link StartProjectionPopupHandler}
     */
    public void setReceiptNumber(int receipt, DeleteDeviceHandler popupHandler) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "], popupHandler = ["
                + popupHandler + "]");
        sReceiptInstanceMap.put(receipt, popupHandler);
        PopupManager.getInstance().registerIntent(mIntentBack, receipt);
        PopupManager.getInstance().registerIntent(mIntentNo, receipt);
        PopupManager.getInstance().registerIntent(mIntentYes, receipt);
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
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus = [" + displayStatus + "], extInfo = ["
                + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        ConcurrentHashMap<Integer, String> receiptCancelMap =
                mPopupPresenter.getReceiptCancelMapList();
        sLogUtility.info(PhoneHmiLogIds.DDH_ONSTATE_CHANGED_DETAILS,
                new Integer[]{displayStatus, extInfo, receiptNumber},
                "displayStatus,extInfo,sReceiptNumber");
        if (sReceiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                cancelPopup(receiptNumber);
            }
        }
        if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;
            sReceiptInstanceMap.remove(receiptNumber);
            sReceiptCancelMap.remove(receiptNumber);
            PhoneFragmentPresenter.getInstance().clearPopupId(mPopupType, receiptNumber);
            if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
                receiptCancelMap.remove(receiptNumber);
                mPopupPresenter.setReceiptCancelMapList(receiptCancelMap);
            }
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
            sReceiptNumber = receiptNumber;
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DDH displayStatus : " + displayStatus);
        }

        if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                sReceiptNumber = receiptNumber;
                cancelPopup(receiptNumber);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for updating the screen.
     * @param screenId : Screen id of Device List screen
     */
    @Override
    public void onChangeScreen(int screenId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked when device data status is changed.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        if ((deviceData != null) && (mDeviceData != null)) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceData: " + deviceData.toString());
            String currentDeviceId = mDeviceData.getDeviceId();
            String receivedDeviceId = deviceData.getDeviceId();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "currentDeviceId=>" + currentDeviceId
                    + "__receivedDeviceId=>" + receivedDeviceId);
            if (currentDeviceId != null && receivedDeviceId != null && currentDeviceId.equals(
                    receivedDeviceId)) {
                ListData selectedListData = mDeviceSettingsPresenter.getSelectedDevice();
                selectedListData.setDeviceData(deviceData);
                mDeviceSettingsPresenter.setSelectedDevice(selectedListData);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Device id not match!");
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
            sLogUtility.warn(PhoneHmiLogIds.DEVICE_DATA_NULL,
                    "deviceData");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the global DND status changes.
     * @param status : Hold the global DND status value.
     */
    @Override
    public void onGlobalDndStatusChange(boolean status) {
        // Do Nothing
    }

    /**
     * @brief Function used to close dnd settings screen
     */
    @Override
    public void closeDndSettingsDialog() {
        //Do Nothing
    }

    /**
     * @brief BroadcastReceiver class for DeleteDevice Popup.
     */
    public static class DeleteDeviceReceiver extends BroadcastReceiver {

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
                    DeleteDeviceHandler popupHandler = sReceiptInstanceMap.get(receipt);
                    String action = intent.getAction();
                    switch (action) {
                        case ACTION_BACK:
                        case ACTION_NO:
                            popupHandler.cancelPopup(receipt);
                            break;

                        case ACTION_YES:
                            popupHandler.deleteDevice();
                            popupHandler.cancelPopup(receipt);
                            break;

                        default:
                            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Invalid action : " + action);
                            break;

                    }
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "sReceiptInstanceMap doesn't contain " + receipt);
                }
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used to handle last viewed screen.
     */
    private void checkForLastViewedScreen() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Delete Last: "
                + mDeviceDetailsPresenter.getPreviousViewedScreen());
        if (mDeviceDetailsPresenter.getPreviousViewedScreen() == PhoneHmiConstants
                .SCREEN_ID_DEVICE_SETTINGS_LIST) {
            mDeviceDetailsPresenter.changeScreen(PhoneHmiConstants
                    .SCREEN_ID_DEVICE_SETTINGS_LIST);
        } else {
            // if there is no previous viewed screen, then go to device details list.
            mDeviceDetailsPresenter.changeScreen(PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for deleting device.
     */
    private void deleteDevice() {
        TraceLog.entryLog();
        if (mDeviceSettingsPresenter != null) {
            ListData selectedListData = mDeviceSettingsPresenter.getSelectedDevice();
            DeviceData deviceData = selectedListData.getDeviceData();
            if (deviceData != null) {
                String deviceId = deviceData.getDeviceId();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId : " + deviceId);
                mDeviceSettingsPresenter.unPairDevice(deviceId);
                mDeviceDetailsPresenter.changeScreen(PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE);
                mISettingDialogCloseListener.closeSettingsDialog();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null!");
                sLogUtility.warn(PhoneHmiLogIds.DEVICE_DATA_NULL,
                        "deviceData",
                        "deviceData is null");
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceSettingsPresenter is null!");
            sLogUtility.warn(PhoneHmiLogIds.DEVICE_SETTINGS_PRESENTER_NULL,
                    "DeviceSettingsPresenter",
                    "DeviceSettingsPresenter is null : ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to cancel current popup.
     * @param receipt : Receipt of popup.
     * @return boolean : Return the cancel popup status.
     */
    private boolean cancelPopup(int receipt) {
        TraceLog.entryLog();
        boolean cancelReturn = mPopupPresenter.cancelPopup(receipt);
        sLogUtility.info(PhoneHmiLogIds.DELETE_DEVICE_CANCEL_RETURN, cancelReturn);
        if (!cancelReturn) {
            sReceiptCancelMap.put(receipt, PhoneHmiConstants.CANCEL_POPUP);
        }
        TraceLog.exitLog();
        return cancelReturn;
    }

    /**
     * @brief Checks if there is active instance of popup
     * @return boolean : true if there is active instance
     */
    public static boolean isShowing() {
        boolean isShowing = sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT;
        sLogUtility.info(PhoneHmiLogIds.DELETE_DEVICE_POPUP_IS_SHOWING, isShowing);
        return isShowing;
    }
}

