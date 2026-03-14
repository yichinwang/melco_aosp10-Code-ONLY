/**
 * @file        ReplaceConnectedDeviceHandler.java
 * @brief       Class used to handle ReplaceConnectedDevice screen.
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
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDeviceDetailsView;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Class used to handle ReplaceConnectedDevice screen.
 */
public class ReplaceConnectedDeviceHandler extends PopupBaseHandler implements
        ExtPopupNotificationListener, PopupHandlerListener, IDeviceDetailsView,
        IDriverDistractionView {

    /**
     * Hashmap holding receipt number and bundle
     */
    private static HashMap<Integer, ReplaceConnectedDeviceHandler> sReceiptInstanceMap = new HashMap<>();

    /**
     * Popup priority
     */
    private static final int POPUP_PRIORITY = PhoneHmiConstants.PAIRING_POPUP_PRIORITY;

    /**
     * Popup display time
     */
    private static final int POPUP_DISPLAY_TIME = PhoneHmiConstants.PAIRING_POPUP_DISPLAY_TIME;

    /**
     * String constant to hold button action Replace first device.
     */
    private static final String ACTION_REPLACE_FIRST = "com.mitsubishielectric.ahu.app.phone.replace_first";

    /**
     * String constant to hold button action cancel.
     */
    private static final String ACTION_CANCEL = "com.mitsubishielectric.ahu.app.phone.cancel";

    /**
     * String constant to hold button action replace second.
     */
    private static final String ACTION_REPLACE_SECOND = "com.mitsubishielectric.ahu.app.phone.replace_second";

    /**
     * String constant to hold button action Back.
     */
    private static final String ACTION_BACK = "com.mitsubishielectric.ahu.app.phone.back";

    /**
     * Names of action Replace first device.
     */
    private static final String NAME_REPLACE_FIRST = "button_replace_first";

    /**
     * Names of action Replace second or cancel.
     */
    private static final String NAME_CANCEL_OR_REPLACE_SECOND = "button_replace_second_or_cancel";

    /**
     * Names of action CLOSE
     */
    private static final String NAME_BACK = "button_back";

    /**
     * Stores deviceId of replace device one.
     */
    private static String sReplaceOneDeviceId;

    /**
     * Stores deviceId of replace device two.
     */
    private static String sReplaceTwoDeviceId;

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * Stores screen Id.
     */
    private int mScreenId = PhoneHmiConstants.INVALID_TYPE;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Intent corresponding to popup click event Replace first device.
     */
    private Intent mIntentReplaceFirst;

    /**
     * Intent corresponding to popup click event Replace second or cancel.
     */
    private Intent mIntentReplaceSecondOrCancel;

    /**
     * Intent corresponding to popup click event cancel.
     */
    private Intent mIntentCancel;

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
     * Presenter class of PhoneFragment
     */
    private IPhonePresenter mPhoneFragmentPresenter;

    /**
     * Integer value to denote popup type.
     */
    private int mPopupType =  PhoneHmiConstants.INVALID_TYPE;

    /**
     * Instance of DeviceData
     */
    private DeviceData mDeviceData;

    /**
     * Stores pairing status.
     */
    private boolean mIsPairing;

    /**
     * Stores the screenId where the request for connection is received.
     */
    private int mRequestedScreenId;

    /**
     * Constant to denote replace first device text.
     */
    private String mReplaceFirst;

    /**
     * Constant to denote replace second device text.
     */
    private  String mReplaceSecond;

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
     * Stores user interaction details.
     */
    private boolean mIsInteraction;

    /**
     * Integer value to denote Screen size.
     */
    private int mScreenSize;

    /**
     * Variable used to identify whether the popup
     * is showing during call or not.
     */
    private boolean mIsPopupDuringCall = false;

    /**
     * @brief Constructor of PopupBaseHandler.
     * @param context : Instance of Context.
     */
    public ReplaceConnectedDeviceHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        mScreenSize = PhoneUtilities.getScreenSize(mContext);
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
        mPhoneFragmentPresenter = PhoneFragmentPresenter.getInstance();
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

            RemoteViews views = null;
            int[] buttonIds = new int[PhoneHmiConstants.DEVICE_INDEX_ZERO];
            mDeviceData = mDeviceDetailsPresenter.getDeviceDataToConnect();
            mIsPairing = mDeviceDetailsPresenter.getPairingStatus();
            mRequestedScreenId = mDeviceDetailsPresenter.getConnectionRequestedScreenId();

            if (mScreenId == PhoneHmiConstants.SCREEN_ID_REPLACE_TWO_DEVICES) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screenId = [" + mScreenId + "]");
                if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                    views = new RemoteViews(mContext.getPackageName(), R.layout
                            .replace_two_devices_popup);
                    views.setViewVisibility(R.id.text_view_title, View.INVISIBLE);
                    mIntentReplaceSecondOrCancel = setRemoteViewButton(NAME_CANCEL_OR_REPLACE_SECOND,
                            R.id.button_replace_two, ACTION_REPLACE_SECOND, views);
                    mIntentBack = setRemoteViewButton(NAME_BACK, R.id.image_view_icon_close,
                            ACTION_BACK, views);
                    mIntentCancel = setRemoteViewButton(NAME_CANCEL_OR_REPLACE_SECOND, R.id
                            .button_one, ACTION_CANCEL, views);
                    buttonIds = new int[]{R.id.button_replace_first, R.id.button_replace_two, R.id
                            .image_view_icon_close, R.id.button_one};
                } else {
                    views = new RemoteViews(mContext.getPackageName(), R.layout
                            .fragment_replace_two_devices);
                    mIntentReplaceSecondOrCancel = setRemoteViewButton(NAME_CANCEL_OR_REPLACE_SECOND,
                            R.id.button_replace_second, ACTION_REPLACE_SECOND, views);
                    mIntentBack = setRemoteViewButton(NAME_BACK, R.id.relative_layout_close_button,
                            ACTION_BACK, views);
                    mIntentCancel = setRemoteViewButton(NAME_CANCEL_OR_REPLACE_SECOND, R.id
                            .button_replace_cancel, ACTION_CANCEL, views);

                    buttonIds = new int[]{R.id.button_replace_first, R.id.button_replace_second, R.id
                            .relative_layout_close_button, R.id.button_replace_cancel};
                }
                mIntentReplaceFirst = setRemoteViewButton(NAME_REPLACE_FIRST, R.id
                        .button_replace_first, ACTION_REPLACE_FIRST, views);
                setRemoteViewText(views, PhoneHmiConstants.SCREEN_ID_REPLACE_TWO_DEVICES);

            } else if (mScreenId == PhoneHmiConstants.SCREEN_ID_REPLACE_ONE_DEVICE_WHILE_PAIRING) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screenId = [" + mScreenId + "]");
                if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                    views = new RemoteViews(mContext.getPackageName(), R.layout
                            .replace_two_devices_popup);

                    mIntentReplaceSecondOrCancel = setRemoteViewButton(NAME_CANCEL_OR_REPLACE_SECOND,
                            R.id.button_replace_two, ACTION_REPLACE_SECOND, views);
                    mIntentBack = setRemoteViewButton(NAME_BACK, R.id.image_view_icon_close,
                            ACTION_BACK, views);
                    mIntentCancel = setRemoteViewButton(NAME_CANCEL_OR_REPLACE_SECOND, R.id
                            .button_one, ACTION_CANCEL, views);
                    buttonIds = new int[]{R.id.button_replace_first, R.id.button_replace_two, R.id
                            .image_view_icon_close, R.id.button_one};
                } else {
                    views = new RemoteViews(mContext.getPackageName(), R.layout
                            .fragment_replace_two_devices_while_pairing);

                    mIntentReplaceSecondOrCancel = setRemoteViewButton(NAME_CANCEL_OR_REPLACE_SECOND,
                            R.id.button_replace_second, ACTION_REPLACE_SECOND, views);
                    mIntentBack = setRemoteViewButton(NAME_BACK, R.id.relative_layout_close_button,
                            ACTION_BACK, views);
                    mIntentCancel = setRemoteViewButton(NAME_CANCEL_OR_REPLACE_SECOND, R.id
                            .button_replace_cancel, ACTION_CANCEL, views);
                    buttonIds = new int[]{R.id.button_replace_first, R.id.button_replace_second, R.id
                            .relative_layout_close_button, R.id.button_replace_cancel};
                }

                mIntentReplaceFirst = setRemoteViewButton(NAME_REPLACE_FIRST, R.id
                        .button_replace_first, ACTION_REPLACE_FIRST, views);
                setRemoteViewText(views, PhoneHmiConstants.SCREEN_ID_REPLACE_TWO_DEVICES);

            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "invalid screen");
            }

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
            sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECTED_HANDLER_DD_JUDGE_STATE, mDdJudgementState);
            List<DeviceData> deviceList = getConnectedDevicesFromSortedList();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsPairing : "
                    + mIsPairing);
            if (!deviceList.isEmpty()) {
                sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECTED_HANDLER_PAIRING_STATUS, mIsPairing);
                if (mIsPairing) {
                    // Replace screen displayed in pairing sequence
                    receipt = mPopupPresenter.showPopup(new PopupObject(reqInfo, this, this,
                            mPopupType, true));
                } else {
                    // Replace screen displayed in function icon click
                    receipt = mPopupPresenter.showPopup(new PopupObject(reqInfo, this, this,
                            mPopupType, false));
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceList empty");
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "context null");
            sLogUtility.warn(PhoneHmiLogIds.SHOW_POPUP_CONTEXT_NULL, "pairing sequence popup",
                    "context null");
        }
        sLogUtility.warn(PhoneHmiLogIds.REPLACE_CONNECTED_HANDLER_RECEIPT, receipt);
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
            sLogUtility.info(PhoneHmiLogIds.REPLACE_DEVICE_HANDLER_DD_POPUP_SHOW, state);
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
        sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECTED_HANDLER_CHECK_POPUP_SHOWING);
        if (mDisplayStatus == PopupConstants.DISPLAY_STATUS_REMAIN
                || mDisplayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
            mPopupPresenter.cancelAllPairingPopups();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "popup not showing");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get the connected devices details from sorted devices list.
     * @return List&lt;DeviceData&gt; : Returns the connected devices list.
     */
    @NonNull
    private List<DeviceData> getConnectedDevicesFromSortedList() {
        TraceLog.entryLog();
        List<DeviceData> connectedDevicesList = new ArrayList<>();
        List<String> sortedConnectedDeviceListIds =
                mDeviceDetailsPresenter.getSortedConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE);
        Map<String, DeviceData> pairedDeviceListMap =
                mDeviceDetailsPresenter.getPairedDevicesListMap();

        if (sortedConnectedDeviceListIds != null && pairedDeviceListMap != null
                && mDeviceData != null) {
            for (String deviceId : sortedConnectedDeviceListIds) {
                if (!deviceId.equals(mDeviceData.getDeviceId())) {
                    if (pairedDeviceListMap.containsKey(deviceId)) {
                        connectedDevicesList.add(pairedDeviceListMap.get(deviceId));
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device Id not available!");
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device Id of deviceData "
                            + "and mDeviceData is equal");
                }
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDeviceData and connected "
                    + "device is same");
        }

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectedDevicesList.size() :  "
                + connectedDevicesList.size());

        sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECTED_HANDLER_DEVICE_LIST,
                "connectedDevicesList :" + connectedDevicesList.toString());
        TraceLog.exitLog();
        return connectedDevicesList;
    }

    /**
     * @brief Method used to fetch the device Id from the devicesList.
     * @param deviceList : Contains the connected device details.
     */
    private void fetchDeviceIdFromDeviceList(@NonNull List<DeviceData> deviceList) {
        TraceLog.entryLog();
        String replaceDeviceName;
        sReplaceOneDeviceId = null;
        sReplaceTwoDeviceId = null;
        if (mDeviceData != null) {
            for (int i = PhoneHmiConstants.DEFAULT_INDEX_ZERO; i < deviceList.size(); i++) {
                DeviceData deviceData = deviceList.get(i);
                if (deviceData != null) {
                    if (mDeviceData.getDeviceId() != null
                            && !mDeviceData.getDeviceId().equals(deviceData.getDeviceId())) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "deviceData.getDeviceID() :" + deviceData.getDeviceId());
                        sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECTED_HANDLER_DEVICE_ID,
                                "connectedDevicesList :" + deviceData.getDeviceId());
                        String deviceName = PhoneUtilities.checkDeviceName(mContext,
                                deviceData.getDeviceName());
                        if (deviceName.length() > PhoneHmiConstants
                                .STRING_MAX_LENGTH) {
                            deviceName = deviceName.substring(PhoneHmiConstants.START_POSITION,
                                    PhoneHmiConstants.STRING_MAX_LENGTH) + PhoneHmiConstants
                                    .STRING_CONCAT_SYMBOL;
                        }
                        sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECTED_DEVICE_POPUP_DEVICE_NAME,
                                deviceName);
                        replaceDeviceName = String.format(PhoneUtilities.getResourceString(mContext,
                                PhoneStringConstants.ReplaceDeviceAndFavoriteScreen.REPLACE_TEXT),
                                deviceName);

                        if (sReplaceOneDeviceId == null) {
                            sReplaceOneDeviceId = deviceData.getDeviceId();
                            mReplaceFirst = replaceDeviceName;
                            sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECTED_HANDLER_REPLACE_FIRST,
                                    "replace first :" + mReplaceFirst);
                        } else {
                            sReplaceTwoDeviceId = deviceData.getDeviceId();
                            if (mScreenId == PhoneHmiConstants.SCREEN_ID_REPLACE_TWO_DEVICES || mScreenId
                                    == PhoneHmiConstants.SCREEN_ID_REPLACE_ONE_DEVICE_WHILE_PAIRING) {
                                mReplaceSecond = replaceDeviceName;
                                sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECTED_HANDLER_REPLACE_SECOND,
                                        "replace second :" + mReplaceSecond);
                            }
                            break;
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData and "
                                + "mDeviceData is equal");
                        sLogUtility.warn(PhoneHmiLogIds.DEVICE_DATA_NULL,
                                "PairingCompleteHandler popup",
                                "device data null");
                    }

                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
                    sLogUtility.warn(PhoneHmiLogIds.DEVICE_DATA_NULL,
                            "PairingCompleteHandler popup",
                            "device data null");
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceData is null");
            sLogUtility.warn(PhoneHmiLogIds.DEVICE_DATA_NULL,
                    "PairingCompleteHandler popup",
                    "device data null");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     */
    private void setRemoteViewText(@NonNull RemoteViews remoteViews, int screenId) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECTED_HANDLER_SCREEN_ID, "screenId"
                + screenId);
        String heading = PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.ReplaceDeviceAndFavoriteScreen.REPLACE_NEWLY_CONNECTED_REQUEST_TEXT);

        mReplaceFirst = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .ReplaceDeviceAndFavoriteScreen.REPLACE_FIRST);
        mReplaceSecond = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .ReplaceDeviceAndFavoriteScreen.REPLACE_SECOND);
        List<DeviceData> deviceList = getConnectedDevicesFromSortedList();
        if (!deviceList.isEmpty()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceList size:" + deviceList.size());
            sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECTED_HANDLER_DEVICE_LIST_SIZE, "list size"
                    + deviceList.size());
            fetchDeviceIdFromDeviceList(deviceList);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "deviceList size is empty");
        }
        String addAsSecond = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .ReplaceDeviceAndFavoriteScreen.REPLACE_CANCEL);

        if (screenId == PhoneHmiConstants.SCREEN_ID_REPLACE_TWO_DEVICES) {
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                remoteViews.setTextViewText(R.id.text_view_title, heading);
                remoteViews.setTextViewText(R.id.button_replace_first, mReplaceFirst);
                remoteViews.setTextViewText(R.id.button_replace_two, mReplaceSecond);
                if (mIsPairing) {
                    // Replace screen displayed in pairing sequence with no cancel button
                    remoteViews.setViewVisibility(R.id.button_one, View.GONE);
                } else {
                    // Replace screen displayed in function icon click with cancel button
                    remoteViews.setTextViewText(R.id.button_one, addAsSecond);
                    remoteViews.setViewVisibility(R.id.button_one, View.VISIBLE);
                }
            } else {
                remoteViews.setTextViewText(R.id.text_view_replace_device_name, heading);
                remoteViews.setTextViewText(R.id.button_replace_first, mReplaceFirst);
                remoteViews.setTextViewText(R.id.button_replace_cancel, addAsSecond);
                remoteViews.setTextViewText(R.id.button_replace_second, mReplaceSecond);
            }
        } else if (screenId == PhoneHmiConstants.SCREEN_ID_REPLACE_ONE_DEVICE) {
            remoteViews.setTextViewText(R.id.text_view_replace_device_name, heading);
            remoteViews.setTextViewText(R.id.button_replace_first, mReplaceFirst);
            remoteViews.setTextViewText(R.id.button_replace_cancel, addAsSecond);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "invalid screen");
            sLogUtility.warn(PhoneHmiLogIds.REPLACE_CONNECTED_HANDLER_INVALID_SCREEN);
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
        sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECTED_HANDLER_SET_REMOTE_VIEW_BUTTON_ACTION, action);
        final Intent onClickIntent = PopupManager.getInstance().createIntent();
        onClickIntent.setClass(mContext.getApplicationContext(), ReplaceConnectedDeviceReceiver
                .class);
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
     * @brief Method is used to get the screen Id of replace device.
     * @return int : Return the screen Id.
     *              Replace one device - PhoneHmiConstants.SCREEN_ID_REPLACE_ONE_DEVICE
     *              Replace two devices - PhoneHmiConstants.SCREEN_ID_REPLACE_TWO_DEVICES
     */
    public int getScreenId() {
        return mScreenId;
    }

    /**
     * @brief Method is used to set the screen Id of replace device.
     * @param screenId  : Contains the screen Id
     */
    public void setScreenId(int screenId) {
        mScreenId = screenId;
    }

    /**
     * @brief Invoked when popup show method is executed after binding to popup service
     * @param receipt : Receipt number of popup
     */
    @Override
    public void onPopupShowComplete(int receipt) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECTED_HANDLER_RECEIPT, receipt);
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
    public void setReceiptNumber(int receipt, ReplaceConnectedDeviceHandler popupHandler) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "], popupHandler = ["
                + popupHandler + "]");
        sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECTED_HANDLER_SET_RECEIPT, receipt);
        sReceiptInstanceMap.put(receipt, popupHandler);
        PopupManager.getInstance().registerIntent(mIntentBack, receipt);
        PopupManager.getInstance().registerIntent(mIntentReplaceFirst, receipt);
        PopupManager.getInstance().registerIntent(mIntentReplaceSecondOrCancel, receipt);
        PopupManager.getInstance().registerIntent(mIntentCancel, receipt);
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
        sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECTED_HANDLER_ON_LIST_VIEW,
                new Integer[]{position, receiptNumber, receiptNumber}, "position,receiptNumber,resourceId");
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
        sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECTED_HANDLER_ON_SEEK_PROGRESS_CHANGED,
                new  Integer[]{i, i1, i2}, "i,i1,i2");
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
        ConcurrentHashMap<Integer, String> receiptCancelMap =
                mPopupPresenter.getReceiptCancelMapList();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus = [" + mDisplayStatus + "], extInfo = ["
                + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        sLogUtility.info(PhoneHmiLogIds.ONSTATE_CHANGED_DETAILS,
                new  Integer[]{displayStatus, extInfo, receiptNumber}, "displayStatus,extInfo,sReceiptNumber");
        if (mDisplayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            if (!isUserInteracted()) {
                onClickDeviceConnectionCancel(false);
            }
            sReceiptInstanceMap.remove(receiptNumber);
            mPopupPresenter.clearPairingPopupId(mPopupType, receiptNumber);
            sReceiptCancelMap.remove(receiptNumber);
            mDeviceDetailsPresenter.setLastViewedScreen(PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE);
            // CACDF-20012 - Start
            if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
                receiptCancelMap.remove(receiptNumber);
                mPopupPresenter.setReceiptCancelMapList(receiptCancelMap);
            }
            // CACDF-20012 - End
        }
        if (sReceiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                cancelPopup(receiptNumber);
            }
        }
        // CACDF-20012 - Start
        if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                cancelPopup(receiptNumber);
            }
        }
        // CACDF-20012 - End
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used when new screen to displayed.
     * @param screenId : Screen id of new screen
     */
    @Override
    public void onChangeScreen(int screenId) {
        // Do nothing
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
        if (deviceData != null && mDeviceData != null && deviceData.getDeviceId() != null) {
            if (!deviceData.getDeviceId().equals(mDeviceData.getDeviceId())) {
                checkConnectionStatus();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device Id of deviceData and "
                        + "mDeviceData is equal");
                sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECTED_HANDLER_DEVICE_ID, deviceData
                            .getDeviceId());
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData.getDeviceID() : "
                        + deviceData.getDeviceId()
                        + "mDeviceData.getDeviceID() : " + mDeviceData.getDeviceId());
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData.getDeviceName() : "
                        + deviceData.getDeviceName()
                        + "mDeviceData.getDeviceName() : " + mDeviceData.getDeviceName());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceData or mDeviceData is null");
            sLogUtility.warn(PhoneHmiLogIds.DEVICE_DATA_NULL,
                    "pairing sequence popup",
                    "context null");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked when paired device list is changed.
     * @param deviceDataList : Paired device list.
     */
    @Override
    public void onPairedDeviceListChanged(List<DeviceData> deviceDataList) {
        TraceLog.entryLog();
        checkConnectionStatus();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the sorted device list changes.
     * @param sortedDeviceList : Hold the sorted device list.
     */
    @Override
    public void onSortedDeviceListChanged(List<String> sortedDeviceList) {
        // Do nothing
    }

    /**
     * @brief To handle the connected device details events.
     * @param deviceData : instance of DeviceData
     */
    @Override
    public void onAudioGatewayStateChanged(DeviceData deviceData) {
        // Do nothing
    }

    /**
     * @brief To handle the multiphone support status.
     * @param status : status of multi phone support status
     */
    @Override
    public void onMultiPhoneStatusChanged(boolean status) {
        // Do nothing
    }

    /**
     * @brief Method to notify No Device Found To DiscoveryFragment
     * @param isDeviceFound : true if devices found, else false
     */
    @Override
    public void onDiscoveryFinished(boolean isDeviceFound) {
        // do nothing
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
     * @brief Method used to check the current connected devices status.
     */
    private void checkConnectionStatus() {
        TraceLog.entryLog();
        List<DeviceData> deviceList = getConnectedDevicesFromSortedList();
        sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECTED_HANDLER_DEVICE_LIST_SIZE,
                "DeviceList size:" + deviceList.size());
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceList size:"
                + deviceList.size());
        boolean status = isScreenChangeRequire(deviceList);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "status : " + status);
        if (status) {
            mDeviceDetailsPresenter.decideConnectionProcess(mDeviceData, mIsPairing,
                    mRequestedScreenId, true);
            mDeviceDetailsPresenter.changeScreen(
                    mDeviceDetailsPresenter.getConnectionRequestedScreenId());
        } else {
            fetchDeviceIdFromDeviceList(deviceList);
        }
        TraceLog.exitLog();
    }

    /**
     *@breif Method used to check whether the screen change required or not.
     * @param deviceList : Contains the connected devices list.
     * @return boolean : Indicates whether the screen change required.
     *                  True - Screen change is required.
     *                  False - Screen change is not required.
     */
    private boolean isScreenChangeRequire(@NonNull List<DeviceData> deviceList) {
        boolean status;
        if ((deviceList.size() == PhoneHmiConstants.CONNECTED_DEVICE_COUNT_ONE
                && mScreenId == PhoneHmiConstants.SCREEN_ID_REPLACE_ONE_DEVICE)
                || (deviceList.size() >= PhoneHmiConstants.CONNECTED_DEVICE_COUNT_TWO
                && mScreenId == PhoneHmiConstants.SCREEN_ID_REPLACE_TWO_DEVICES)) {
            status = false;
        } else {
            status = true;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceList.size() :  "
                    + deviceList.size());
            sLogUtility.warn(PhoneHmiLogIds.REPLACE_CONNECTED_HANDLER_DEVICE_LIST_SIZE,
                    "isScreenChangeRequire deviceList.size() : " + deviceList.size());
        }
        sLogUtility.warn(PhoneHmiLogIds.REPLACE_CONNECTED_HANDLER_SCREEN_CHANGE_SIZE_STATUS,
                "isScreenChangeRequire status : " + status);
        return status;
    }

    /**
     * @brief Override method to change the driver distraction status .
     * @param judgementType : judgementType Type of Driver Distraction is 4
     * @param state : State of Driver Distraction zero/one
     */
    @Override
    public void onDdStateChanged(int judgementType, int state) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECTED_DD_STATE_CHANGED,
                new Integer[]{judgementType, state}, "displayStatus,extInfo,sReceiptNumber");
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "judgementType: " + judgementType);
        mDdJudgementState = state;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsPairing : " + mIsPairing);
        sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECTED_DD_STATE_CHANGED_PAIRING_STATUS, mIsPairing);
        //CACDF-120104:No need to show DD popup when user take replace popup from function icon press.
        if (mIsPairing) {
            stopPairingStatus(mDdJudgementState);
        }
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
        sLogUtility.info(PhoneHmiLogIds.PH_REPLACE_CONNECED_DEVICE_SET_USER_ACTION, mIsInteraction);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsInteraction = " + mIsInteraction);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check if user interacted or not.
     * @return boolean : Status for user interaction.
     */
    private boolean isUserInteracted() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_RCDH_IS_USER_INTRACTED, mIsInteraction);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsInteraction = " + mIsInteraction);
        TraceLog.exitLog();
        return mIsInteraction;
    }

    /**
     * @brief Method used to check whether this popup showing during call or not.
     * @param  isPopupDuringCall : true if popup showing during call.
     */
    public void setIsPopupDuringCall(boolean isPopupDuringCall) {
        mIsPopupDuringCall = isPopupDuringCall;
    }

    /**
     * @brief BroadcastReceiver class for ReplaceConnectedDevice Popup.
     */
    public static class ReplaceConnectedDeviceReceiver extends BroadcastReceiver {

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
                sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECTED_HANDLER_ONRECEIVE_ACTION, intent.getAction());
                int receipt = PopupManager.getInstance().getReceiptNumber(intent);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt discovery = " + receipt);
                sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECTED_HANDLER_ONRECEIVE_RECEIPT, receipt);
                if (sReceiptInstanceMap.containsKey(receipt)) {
                    ReplaceConnectedDeviceHandler popupHandler = sReceiptInstanceMap.get(receipt);
                    boolean isPairing = popupHandler.getPairingStatus();
                    String action = intent.getAction();
                    switch (action) {
                        case ACTION_REPLACE_FIRST:
                            popupHandler.setPopupUserAction(true);
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "replace1 id = " + sReplaceOneDeviceId);
                            popupHandler.replaceConnectedDevice(sReplaceOneDeviceId);
                            popupHandler.cancelPopup(receipt);
                            if (isPairing) {
                                popupHandler.showDownloadPopUp();
                            }
                            break;

                        case ACTION_REPLACE_SECOND:
                            popupHandler.setPopupUserAction(true);
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "replace2 id = " + sReplaceTwoDeviceId);
                            popupHandler.replaceConnectedDevice(sReplaceTwoDeviceId);
                            popupHandler.cancelPopup(receipt);
                            if (isPairing) {
                                popupHandler.showDownloadPopUp();
                            }
                            break;

                        case ACTION_BACK:
                        case ACTION_CANCEL:
                            popupHandler.setPopupUserAction(true);
                            popupHandler.onClickDeviceConnectionCancel(true);
                            popupHandler.cancelPopup(receipt);
                            break;

                        default:
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid action : " + action);
                            sLogUtility.warn(PhoneHmiLogIds.RCDH_OR_INVALID_ACTION);
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sReceiptInstanceMap doesn't contain " + receipt);
                    sLogUtility.warn(PhoneHmiLogIds.RCDH_OR_INVALID_RECEIPT);
                }
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used to replace the connected device.
     * @param deviceId : Variable to hold the deviceId.
     */
    private void replaceConnectedDevice(String deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECED_HANDLER_REPLACE_DEVICE, deviceId);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId id = " + deviceId
                + "device details : " + mDeviceDetailsPresenter + "deviceData" + mDeviceData);
        if (mDeviceDetailsPresenter != null && mDeviceData != null && deviceId != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId :  " + deviceId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceData.getDeviceID() :  "
                    + mDeviceData.getDeviceId());
            mDeviceDetailsPresenter.replaceConnectedDevice(deviceId, mDeviceData.getDeviceId(),
                    PhoneHmiConstants.KEY_HFP_PROFILE);
            mDeviceDetailsPresenter.userConnectedDevices(deviceId, true);
            mDeviceDetailsPresenter.changeScreen(
                    mDeviceDetailsPresenter.getConnectionRequestedScreenId());
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceDetailsPresenter or "
                    + "mDeviceData is null");
            sLogUtility.warn(PhoneHmiLogIds.DEVICE_DATA_NULL,
                    "PairingCompleteHandler popup",
                    "context null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to cancel current popup.
     * @param receipt : Receipt of popup.
     */
    private void cancelPopup(int receipt) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECED_HANDLER_CANCEL_POP_UP_TRIGGERED);
        boolean cancelReturn = mPopupPresenter.cancelPopup(receipt);
        sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECTED_DEVICE_CANCEL_RETURN, cancelReturn);
        if (!cancelReturn) {
            sReceiptCancelMap.put(receipt, PhoneHmiConstants.CANCEL_POPUP);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to handle the cancel option click.
     * @param isUserInteracted : Contains the user interaction status
     */
    private void onClickDeviceConnectionCancel(boolean isUserInteracted) {
        TraceLog.entryLog();
        if (mDeviceDetailsPresenter != null && mDeviceData != null) {
            if (mIsPairing) {
                mDeviceDetailsPresenter.deviceConnectionStatusChange(mDeviceData.getDeviceId(),
                        PhoneHmiConstants.FUNCTION_PHONE,
                        PhoneHmiConstants.FUNCTION_STATE_DISCONNECT, false);
                mDeviceDetailsPresenter.displayForceDisconnect(mDeviceData.getDeviceId());
            }
            mDeviceDetailsPresenter.changeScreen(
                    mDeviceDetailsPresenter.getConnectionRequestedScreenId());
            if (!isUserInteracted) {
                mDeviceDetailsPresenter.resetDisconnectRequestedId();
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceDetailsPresenter or "
                    + "mDeviceData is null");
            sLogUtility.warn(PhoneHmiLogIds.DEVICE_DATA_NULL,
                    "ReplaceConnectedDevice popup",
                    "context null");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to show download popup.
     */
    private void showDownloadPopUp() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.REPLACE_CONNECED_HANDLER_SHOW_DOWNLOAD_POP_UP,
                mIsPopupDuringCall);
        if (mDeviceDetailsPresenter != null
                && mDeviceDetailsPresenter.getMarketArea() == PhoneHmiConstants.MARKET_TYPE_EMEA
                && !mIsPopupDuringCall) {
            // CACDF-167978 : No need to show download popup during call

            //This showDownloadPopUp method only execute in pairing sequence
            DeviceData deviceData = mDeviceDetailsPresenter.getCurrentPairedDeviceData();
            mDeviceDetailsPresenter.showConfirmationPopup(mContext,
                    PhoneHmiConstants.SCREEN_ID_DOWNLOAD_DATA, deviceData);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get pairing status
     */
    private boolean getPairingStatus() {
        return mIsPairing;
    }
}


