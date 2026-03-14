/**
 * @file        DeviceDiscoveryHandler.java
 * @brief       Class used to handle DeviceDiscovery screen, SID: Phone_PU0050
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
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDeviceDetailsView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDriverDistractionView;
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
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Class used to handle DeviceDiscovery screen.
 */
public class DeviceDiscoveryHandler extends PopupBaseHandler implements ExtPopupNotificationListener,
        PopupHandlerListener, IDriverDistractionView, IDeviceDetailsView {

    /**
     * Hashmap holding receipt number and bundle
     */
    private static ConcurrentHashMap<Integer, DeviceDiscoveryHandler> sReceiptInstanceMap
            = new ConcurrentHashMap<>();

    /**
     * Hashmap holding receipt number of cancel
     */
    private static ConcurrentHashMap<Integer, String> sReceiptCancelMap = new ConcurrentHashMap<>();

    /**
     * Popup priority
     */
    private static final int POPUP_PRIORITY = PhoneHmiConstants.PAIRING_POPUP_PRIORITY;

    /**
     * Popup display time
     */
    private static final int POPUP_DISPLAY_TIME = PhoneHmiConstants.PAIRING_POPUP_DISPLAY_TIME;

    /**
     * String constant to hold button action Search.
     */
    private static final String ACTION_SEARCH = "com.mitsubishielectric.ahu.app.phone.search";

    /**
     * String constant to hold button action Cancel.
     */
    private static final String ACTION_CANCEL = "com.mitsubishielectric.ahu.app.phone.cancel";

    /**
     * String constant to hold button action close.
     */
    private static final String ACTION_CLOSE = "com.mitsubishielectric.ahu.app.phone.close";

    /**
     * Names of action SEARCH
     */
    private static final String NAME_SEARCH = "button_search";

    /**
     * Names of action CANCEL
     */
    private static final String NAME_CANCEL = "button_cancel";

    /**
     * Names of action CLOSE
     */
    private static final String NAME_CLOSE = "button_close";

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Intent corresponding to popup click event SEARCH
     */
    private Intent mIntentSearch;

    /**
     * Intent corresponding to popup click event CANCEL
     */
    private Intent mIntentCancel;

    /**
     * Intent corresponding to popup click event CANCEL
     */
    private Intent mIntentCancelWithSearch;

    /**
     * Intent corresponding to popup click event CLOSE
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
     * Boolean to store if title type is no device found
     */
    private boolean mTitleTypeNoDeviceFound = false;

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
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * @brief Constructor of PopupBaseHandler.
     * @param context : Instance of Context.
     */
    public DeviceDiscoveryHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
        sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        if (mContext != null) {
            mScreenSize = PhoneUtilities.getScreenSize(mContext);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.DEVICE_DISCOVERY_HANDLER_CONTEXT_NULL);
        }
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
        sLogUtility.info(PhoneHmiLogIds.SHOW_DEVICE_DISCOVERY_POPUP, "Show popup");
        Set<Integer> receiptList = sReceiptInstanceMap.keySet();
        for (Integer receipts : receiptList) {
            cancelPopup(receipts);
        }
        mPopupType = bundle.getInt(PhoneHmiConstants.KEY_POPUP_TYPE);
        //This will verify the title is no devices found or not., But default it is false.
        mTitleTypeNoDeviceFound = bundle.getBoolean(PhoneHmiConstants.KEY_TITLE_TYPE_NO_DEVICES,
                false);

        int receipt = PhoneHmiConstants.INVALID_RECEIPT;
        if (mContext != null) {

            RemoteViews views;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screensize of all variants");
            views = new RemoteViews(mContext.getPackageName(), R.layout
                    .fragment_device_discovery);
            mIntentSearch = setRemoteViewButton(NAME_SEARCH, R.id.button_search, ACTION_SEARCH,
                    views);
            mIntentCancel = setRemoteViewButton(NAME_CANCEL, R.id.button_cancel, ACTION_CANCEL,
                    views);
            mIntentCancelWithSearch = setRemoteViewButton(NAME_CANCEL,
                    R.id.button_cancel_with_search, ACTION_CANCEL, views);
            mIntentClose = setRemoteViewButton(NAME_CLOSE, R.id.relative_layout_close_button,
                    ACTION_CLOSE, views);
            setRemoteViewText(views);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(POPUP_PRIORITY).setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN).setContent(views).setUserOperation(true)
                    .setCanceledOnTouchOutside(true);
            //CACDF-93526 : No timeout for No Devices Found(PU0725) screen
            if (mTitleTypeNoDeviceFound) {
                reqInfo.setDisplayTime(POPUP_DISPLAY_TIME);
            } else {
                //CACAQ-10634 : Maximum discovery time set to two minutes for PU0050 popup
                reqInfo.setDisplayTime((PhoneHmiConstants.DEVICE_DISCOVERY_TIMER));
            }
            int[] buttonIds = new int[]{R.id.button_search, R.id.button_cancel, R.id.button_cancel_with_search, R.id
                    .relative_layout_close_button};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);

            mDriverDistractionPresenter.addDdStateChangeListener(this);
            mDdJudgementState = mDriverDistractionPresenter.getDdState();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDdJudgementState OnCreate"
                    + mDdJudgementState);

            receipt = mPopupPresenter.showPopup(new PopupObject(reqInfo, this, this, mPopupType,
                    true));
            if (mDeviceDetailsPresenter != null) {
                mDeviceDetailsPresenter.setDisplayStatus(true);

            }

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
     * @brief Method to stop pairing process on the basis of driver distraction status .
     * @param state : state of Driver Distraction is zero/one
     */
    private void stopPairingStatus(int state) {
        TraceLog.entryLog();
        if (state == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED
                && (mDisplayStatus == PopupConstants.DISPLAY_STATUS_REMAIN
                || mDisplayStatus == PopupConstants.DISPLAY_STATUS_SHOW)
                && (mDeviceDetailsPresenter != null
                && mDeviceDetailsPresenter.getDisplayStatus())) {
            //getDisplayStatus to get pairing DD popup display status
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState: " + state);
            checkIfPopupCurrentlyShowing();
            stopDiscovery(true);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DriverDistractionLockPopupHandler showPopup");
            sLogUtility.info(PhoneHmiLogIds.DEVICE_DISCOVERY_HANDLER_DD_POPUP_SHOW, state);
            DriverDistractionLockPopupHandler handler = new DriverDistractionLockPopupHandler(mContext);
            handler.showPopup(null);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState: not showing " + state);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used to check if currently popup is showing or not.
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
        String heading = PhoneConstants.EMPTY_STRING;
        if (mContext != null) {
            if (mTitleTypeNoDeviceFound) {
                heading = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                        .AddDeviceScreen.DEVICE_DISCOVERY_NO_DEVICES_FOUND);
            } else {
                heading = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                        .FavoriteScreen.BLUETOOTH_PAIRING_TITLE);

            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.DDH_SET_REMOTE_VIEW_TEXT_CONTEXT_NULL);
        }
        String device = PhoneHmiConstants.STRING_EMPTY;
        if (mDeviceDetailsPresenter != null) {
            device = mDeviceDetailsPresenter.getHeadUnitDeviceName();
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DDH_HU_Name: " + device);
        sLogUtility.info(PhoneHmiLogIds.DDH_SET_HU_NAME, device);
        //CACDF-18478
        String messagePart1 = String.format(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants
                        .SspPairingScreen.SSP_PAIRING_VEHICLE_DEVICE_NAME_LABEL_TEXT), device);
        remoteViews.setTextViewText(R.id.tv_message_part1, messagePart1);
        String messagePart2 = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .AddDeviceScreen.DEVICE_DISCOVERY_START_PAIRING_TEXT);
        remoteViews.setTextViewText(R.id.tv_message_part2, messagePart2);
        String cancel = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .AddDeviceScreen.CANCEL);
        remoteViews.setTextViewText(R.id.button_cancel, cancel);
        remoteViews.setTextViewText(R.id.button_cancel_with_search, cancel);
        String search = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .AddDeviceScreen.SEARCH_FOR_DEVICES);
        remoteViews.setTextViewText(R.id.button_search, search);
        remoteViews.setTextViewText(R.id.text_view_no_phone_sub, heading);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SetText of All variants");

        if (isVariantSupportsDeviceInquiry()) {
            remoteViews.setViewVisibility(R.id.button_search, View.VISIBLE);
            remoteViews.setViewVisibility(R.id.button_cancel, View.GONE);
            remoteViews.setViewVisibility(R.id.button_cancel_with_search, View.VISIBLE);
        } else {
            remoteViews.setViewVisibility(R.id.button_search, View.GONE);
            remoteViews.setViewVisibility(R.id.button_cancel, View.VISIBLE);
            remoteViews.setViewVisibility(R.id.button_cancel_with_search, View.GONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to check whether variant supports device inquiry feature or not.
     * @return true if device inquiry feature is supported, else false.
     */
    private boolean isVariantSupportsDeviceInquiry() {
        TraceLog.entryLog();
        boolean isVariantSupportsDeviceInquiry = true;
        if (mDeviceDetailsPresenter != null) {
            int vehicleModel = mDeviceDetailsPresenter.getVehicleModel();
            sLogUtility.info(PhoneHmiLogIds.DDH_DEVICE_INQUIRY_VEHICLE_MODEL, vehicleModel);
            if (vehicleModel == PhoneHmiConstants.VehicleLineConfiguration.TORO
                    || vehicleModel == PhoneHmiConstants.VehicleLineConfiguration.STRADA) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "device inquiry is not supported for the vehicle model - " + vehicleModel);
                isVariantSupportsDeviceInquiry = false;
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "device inquiry is supported for the vehicle model - " + vehicleModel);
            }

        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDeviceDetailsPresenter is null");
        }
        TraceLog.exitLog();
        return isVariantSupportsDeviceInquiry;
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
        onClickIntent.setClass(mContext.getApplicationContext(), DeviceDiscoveryReceiver.class);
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
        if (mDeviceDetailsPresenter != null) {
            mDeviceDetailsPresenter.enableDiscoveryMode();
        }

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
    public void setReceiptNumber(int receipt, DeviceDiscoveryHandler popupHandler) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "], popupHandler = ["
                + popupHandler + "]");

        sReceiptInstanceMap.put(receipt, popupHandler);
        PopupManager.getInstance().registerIntent(mIntentClose, receipt);
        PopupManager.getInstance().registerIntent(mIntentCancel, receipt);
        PopupManager.getInstance().registerIntent(mIntentCancelWithSearch, receipt);
        PopupManager.getInstance().registerIntent(mIntentSearch, receipt);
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
        mDisplayStatus = displayStatus;
        mDeviceDetailsPresenter.setDiscoveryPopupDisplayStatus(mDisplayStatus);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus = [" + mDisplayStatus + "], extInfo = ["
                + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        sLogUtility.info(PhoneHmiLogIds.ONSTATE_CHANGED_DETAILS,
                new Integer[]{displayStatus, extInfo, receiptNumber}, "displayStatus,extInfo,sReceiptNumber");
        if (sReceiptCancelMap.containsKey(receiptNumber)) {
            if (mDisplayStatus == PopupConstants.DISPLAY_STATUS_SHOW || mDisplayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                cancelPopup(receiptNumber);
            }
        }
        if (mDisplayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            sReceiptInstanceMap.remove(receiptNumber);
            sReceiptCancelMap.remove(receiptNumber);
            mDriverDistractionPresenter.removeDdStateChangeListener(this);
            mPopupPresenter.clearPairingPopupId(mPopupType, receiptNumber);
            mDeviceDetailsPresenter.setLastViewedScreen(PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE);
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
     * @brief This is an overridden function called to update the screen.
     * @param screenId : screen ID
     */
    @Override
    public void onChangeScreen(int screenId) {
        //Do nothing
    }

    /**
     * @brief Method to notify device discovery finished.
     * @param deviceDataList : All found device data list
     */
    @Override
    public void onBluetoothDiscoveryFinished(List<DeviceData> deviceDataList) {
      //Do nothing
    }

    /**
     * @brief Method to notify device is found.
     * @param deviceDataList : found device data list
     */
    @Override
    public void onBluetoothDeviceFound(List<DeviceData> deviceDataList) {
        //Do nothing
    }

    /**
     * @brief Method invoked when device data status is changed.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        int hfpStatus = getHfpStatusFromDeviceData(deviceData);
        if (hfpStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT) {
            if (mDeviceDetailsPresenter != null) {
                mDeviceDetailsPresenter.decideConnectionProcess(deviceData, true,
                        PhoneHmiConstants.SCREEN_ID_DISCOVERY_PAGE, true);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDeviceDetailsPresenter is "
                        + "null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for handling the paired device list change event from service.
     * @param deviceDataList : Paired device list.
     */
    @Override
    public void onPairedDeviceListChanged(List<DeviceData> deviceDataList) {
        //Do nothing
    }

    /**
     * @brief Function used to notify the sorted device list changes.
     * @param sortedDeviceList : Hold the sorted device list.
     */
    @Override
    public void onSortedDeviceListChanged(List<String> sortedDeviceList) {
        //Do nothing
    }

    /**
     * @brief Override method to notify the connected device AudioGateWay State change
     * @param deviceData : instance of DeviceData
     */
    @Override
    public void onAudioGatewayStateChanged(DeviceData deviceData) {
        //Do nothing
    }

    /**
     * @brief Override method to notify the multi phone support status
     * @param status : status of multi phone support
     */
    @Override
    public void onMultiPhoneStatusChanged(boolean status) {
        //Do nothing
    }

    /**
     * @brief This method is used to trigger when user profile changes.
     * @param updateStatus : User profile changes status value.
     */
    @Override
    public void onPersonalAccountStatusChanged(int updateStatus) {
        //Do Nothing
    }

    /**
     * @brief Method to notify No Device Found To DiscoveryFragment
     * @param isDeviceFound : true if devices found, else false
     */
    @Override
    public void onDiscoveryFinished(boolean isDeviceFound) {
        //do nothing.
    }

    /**
     * @brief Method used to change "Add Device" button state
     * @param enableStatus : If button state is true then enable "Add device" button otherwise disable.
     */
    @Override
    public void onAddDeviceButtonStateChanged(boolean enableStatus) {
        //do nothing.
    }

    /**
     * @brief This method is used to close device manager screen
     */
    @Override
    public void switchToMultiPagerFragment() {
        //do nothing
    }

    /**
     * @brief Method used to get the HFP profile status from the deviceData details.
     * @param deviceData : Contains the device data details
     * @return int : Return HFP profile connection details
     *               0 - The profile is in disconnected state
     *               1 - The profile is in connecting state
     *               2 - The profile is in connected state
     *               3 - The profile is in disconnecting state
     */
    private int getHfpStatusFromDeviceData(DeviceData deviceData) {
        TraceLog.entryLog();
        Integer status = PhoneHmiConstants.INVALID_TYPE;
        if (deviceData != null) {
            HashMap<Integer, Integer> profileMap = deviceData.getProfileMap();
            status = profileMap.get(PhoneHmiConstants.KEY_HFP_PROFILE);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
        }
        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "status : " + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief BroadcastReceiver class for DeviceDiscovery Popup.
     */
    public static class DeviceDiscoveryReceiver extends BroadcastReceiver {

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
                    DeviceDiscoveryHandler popupHandler = sReceiptInstanceMap.get(receipt);
                    String action = intent.getAction();
                    switch (action) {
                        case ACTION_CLOSE:
                        case ACTION_CANCEL:
                            popupHandler.cancelPopup(receipt);
                            popupHandler.stopDiscovery(true);
                            break;

                        case ACTION_SEARCH:
                            //This will cancel the device discovery pop up and
                            // show the device enquiry screen as a dialog fragment.
                            //Request auto-connection is false,
                            // because no auto connection is expecting in this scenario.
                            popupHandler.cancelPopup(receipt);
                            popupHandler.stopDiscovery(false);
                            IDeviceDetailsPresenter mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
                            mDeviceDetailsPresenter.changeScreen(PhoneHmiConstants.SCREEN_ID_DEVICE_INQUIRY);
                            TraceLog.log(PhoneHmiConstants.TAG, "Showing device enquiry fragment");
                            break;

                        default:
                            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Invalid action : " + action);
                    }
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "sReceiptInstanceMap doesn't contain " + receipt);
                }
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used to cancel current popup.
     * @param receipt : Receipt of popup.
     * @return boolean : Return the cancel popup status.
     */
    private boolean cancelPopup(int receipt) {
        TraceLog.entryLog();
        boolean cancelReturn = mPopupPresenter.cancelPopup(receipt);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_DISCOVERY_CANCEL_RETURN, cancelReturn);
        if (!cancelReturn) {
            sReceiptCancelMap.put(receipt, PhoneHmiConstants.CANCEL_POPUP);
        }
        TraceLog.exitLog();
        return cancelReturn;
    }

    /**
     * @brief This function is stop the discovery of current device
     *        This method is triggered from onclick view if -
     *        - the user click back button or cancel button.
     * @param requestAutoConnection : Request AutoConnection
     */
    private void stopDiscovery(boolean requestAutoConnection) {
        if (mDeviceDetailsPresenter != null) {
            mDeviceDetailsPresenter.stopDiscoveryMode(requestAutoConnection);
        }
    }

    /**
     * @brief Method to get receipt map
     * @return Map : returns a map of receipts and DeviceDiscoveryHandler
     */
    public static HashMap<Integer, DeviceDiscoveryHandler> getReceiptInstanceMap() {
        return new HashMap<>(sReceiptInstanceMap);
    }

    /**
     * @brief Method to check if popup is showing
     * @return boolean : display status will be returned
     */
    public static boolean isPopupShowing() {
        boolean isPopupShowing = false;
        if (!DeviceDiscoveryHandler.getReceiptInstanceMap().isEmpty()) {
            HashMap<Integer, DeviceDiscoveryHandler> receiptInstanceMap
                    = DeviceDiscoveryHandler.getReceiptInstanceMap();
            Set<Integer> receiptList = receiptInstanceMap.keySet();
            for (Integer receipt : receiptList) {
                if (receipt != PhoneHmiConstants.INVALID_RECEIPT) {
                    isPopupShowing = true;
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Device discovery popup not showing");
                    sLogUtility.warn(PhoneHmiLogIds.DEVICE_DISCOVERY_POPUP_NOT_SHOWING);
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceDiscoveryHandler.sReceiptInstanceMap empty");
            sLogUtility.warn(PhoneHmiLogIds.DEVICE_DISCOVERY_POPUP_LOG, "instance map is empty");
        }
        sLogUtility.info(PhoneHmiLogIds.DEVICE_DISCOVERY_POPUP_IS_SHOWING, isPopupShowing);
        return isPopupShowing;
    }
}


