/**
 * @file        SwitchProjectionPopupHandler.java
 * @brief       Popup Handler class for Start Projection.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Joshua Gomez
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
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Popup Handler class for Start Projection.
 */
public class StartProjectionPopupHandler extends PopupBaseHandler implements ExtPopupNotificationListener,
        PopupHandlerListener, ProjectionSwitchConnectionPopupHandler.ProjectionSwitchInterface {

    /**
     * Hashmap holding receipt number and bundle
     */
    private static HashMap<Integer, StartProjectionPopupHandler> sReceiptInstanceMap = new
            HashMap<>();

    /**
     * Popup display time
     */
    private static final int POPUP_DISPLAY_TIME = PhoneHmiConstants.PAIRING_POPUP_DISPLAY_TIME;

    /**
     * String constant to hold button action Ok.
     */
    private static final String ACTION_OK = "com.mitsubishielectric.ahu.app.phone.ok";

    /**
     * String constant to hold button action Not now.
     */
    private static final String ACTION_NOT_NOW = "com.mitsubishielectric.ahu.app.phone.notnow";

    /**
     * String constant to hold button action back.
     */
    private static final String ACTION_BACK = "com.mitsubishielectric.ahu.app.phone.back";

    /**
     * String constant to hold button action close.
     */
    private static final String ACTION_CLOSE = "com.mitsubishielectric.ahu.app.phone.close";

    /**
     * Names of action OK
     */
    private static final String NAME_OK = "button_ok";
    /**
     * Names of action NOT NOW
     */
    private static final String NAME_NOT_NOW = "button_not_now";

    /**
     * Names of action BACK
     */
    private static final String NAME_BACK = "button_back";

    /**
     * Names of action close
     */
    private static final String NAME_CLOSE = "button_close";

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * LogUtility Instance
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Instance of Context.
     */
    private Context mContext;
    /**
     * Instance of this bundle
     */
    private Bundle mBundle;
    /**
     * Intent corresponding to popup click event OK
     */
    private Intent mIntentOk;
    /**
     * Intent corresponding to popup click event Not now
     */
    private Intent mIntentNotNow;
    /**
     * Intent corresponding to popup click event Back
     */
    private Intent mIntentBack;

    /**
     * Intent corresponding to popup click event close
     */
    private Intent mIntentClose;

    /**
     * Instance of IDeviceSettingsPresenter
     */
    private IDeviceSettingsPresenter mDeviceSettingsPresenter;

    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = PhoneHmiConstants.PENDING_INTENT_ID;

    /**
     * Singleton instance of IProjectionDetailsModel.
     */
    private IProjectionDetailsPresenter mProjectionDetailsPresenter;

    /**
     * @brief Constructor of StartProjectionPopupHandler.
     * @param context : Instance of Context.
     */
    public StartProjectionPopupHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mDeviceSettingsPresenter = DeviceSettingsPresenter.getInstance(mContext);
        mProjectionDetailsPresenter = ProjectionDetailsPresenter.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get receipt map
     * @return Map : returns a map of receipts and StartProjectionPopupHandler
     */
    public static HashMap<Integer, StartProjectionPopupHandler> getReceiptInstanceMap() {
        return new HashMap<>(sReceiptInstanceMap);
    }

    /**
     * @brief Returns bundle of this popup
     * @return Instance of {@link Bundle}
     */
    public Bundle getBundle() {
        return mBundle;
    }

    /**
     * @brief Sets receipt to popup instances
     * @param receipt : receipt number
     * @param popupHandler : Instance of {@link StartProjectionPopupHandler}
     */
    public void setReceiptNumber(int receipt, StartProjectionPopupHandler popupHandler) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "], popupHandler = ["
                + popupHandler + "]");
        sReceiptInstanceMap.put(receipt, popupHandler);
        PopupManager.getInstance().registerIntent(mIntentOk, receipt);
        PopupManager.getInstance().registerIntent(mIntentBack, receipt);
        PopupManager.getInstance().registerIntent(mIntentClose, receipt);
        PopupManager.getInstance().registerIntent(mIntentNotNow, receipt);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to show popup.
     */
    @Override
    public int showPopup(@NonNull Bundle bundle) {
        TraceLog.entryLog();
        mBundle = bundle;
        DeviceData deviceData = (DeviceData) mBundle.get(DeviceConstants.BUNDLE_DEVICE_DATA);
        int receipt = PhoneHmiConstants.INVALID_RECEIPT;
        if (mContext != null) {
            RemoteViews views;
            int[] buttonIds;
            if (PhoneUtilities.getScreenSize(mContext) == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screen size is TenPointOneP");
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .two_button_popup);
                mIntentOk = setRemoteViewButton(NAME_OK, R.id.button_one, ACTION_OK, views);
                mIntentNotNow = setRemoteViewButton(NAME_NOT_NOW, R.id.button_two,
                        ACTION_NOT_NOW, views);
                mIntentClose = setRemoteViewButton(NAME_CLOSE, R.id.image_view_icon_close, ACTION_CLOSE,
                        views);
                buttonIds = new int[]{R.id.button_one, R.id.button_two, R.id.image_view_icon_close};
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screen size is not TenPointOneP");
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .fragment_decide_connection_type);
                mIntentOk = setRemoteViewButton(NAME_OK, R.id.button_ok, ACTION_OK, views);
                mIntentNotNow = setRemoteViewButton(NAME_NOT_NOW, R.id.button_not_now,
                        ACTION_NOT_NOW, views);
                mIntentBack = setRemoteViewButton(NAME_BACK, R.id.relative_layout_back_button, ACTION_BACK,
                        views);
                mIntentClose = setRemoteViewButton(NAME_CLOSE, R.id.relative_layout_back, ACTION_CLOSE,
                        views);
                buttonIds = new int[]{R.id.button_ok, R.id.button_not_now, R.id.relative_layout_back_button};
            }

            setRemoteViewText(views);
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PhoneHmiConstants.POPUP_CATEGORY_TWO_PRIORITY).setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN).setDisplayTime(POPUP_DISPLAY_TIME).setContent(views)
                    .setUserOperation(true);
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            reqInfo.setCanceledOnTouchOutside(true);
            receipt = mPopupPresenter.showPopup(new PopupObject(reqInfo, this, this,
                    PhoneHmiConstants.PhonePopupIds.START_PROJECTION_POPUP));
            if (deviceData != null && deviceData.getDeviceId() != null) {
                sLogUtility.info(PhoneHmiLogIds.START_PROJECTION_POPUP_DEVICE_ID,
                        "Device Id" + deviceData.getDeviceId());
                mDeviceSettingsPresenter.setProjectionStartPopupShowStatus(deviceData.getDeviceId(),
                        true);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mContext is null");
            sLogUtility.warn(PhoneHmiLogIds.STPPH_SP_MCONTEXT_NULL);
        }
        TraceLog.exitLog();
        return receipt;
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
        if (mBundle != null) {
            String messagePart2;
            String heading = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                    .DecideConnectionType.PAIRING_TITLE);
            String ok = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                    .DecideConnectionType.BUTTON_OK);
            String notNow = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                    .DecideConnectionType.BUTTON_NOT_NOW);
            String message = mBundle.getString(DeviceConstants.BUNDLE_POPUP_MESSAGE);

            if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                messagePart2 = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                        .DecideConnectionType.SETTINGS_TEXT);
            } else {
                messagePart2 = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                        .DecideConnectionType.DM_SETTINGS_TEXT);
            }
            if (PhoneUtilities.getScreenSize(mContext) == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screen size is TenPointOneP");
                remoteViews.setTextViewText(R.id.text_view_title, heading);
                remoteViews.setTextViewText(R.id.text_view_message1, message);
                remoteViews.setTextViewText(R.id.text_view_message2, messagePart2);
                remoteViews.setTextViewText(R.id.button_two, notNow);
                remoteViews.setTextViewText(R.id.button_one, ok);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screen size is not TenPointOneP");
                remoteViews.setTextViewText(R.id.text_view_decide_connection_type, message);
                remoteViews.setTextViewText(R.id.button_ok, ok);
                remoteViews.setTextViewText(R.id.button_not_now, notNow);
                remoteViews.setTextViewText(R.id.text_view_title_text, heading);
                remoteViews.setTextViewText(R.id.text_view_setting_change_details, messagePart2);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "bundle is null");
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
    private Intent setRemoteViewButton(String name, int resId, String action, RemoteViews remoteViews) {
        TraceLog.entryLog();
        final Intent onClickIntent = PopupManager.getInstance().createIntent();
        onClickIntent.setClass(mContext.getApplicationContext(), StartPopupReceiver.class);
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
     * @param i i
     * @param i1 i1
     * @param i2 i2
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
        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
            ConcurrentHashMap<Integer, Integer> popupList = PhoneFragmentPresenter.getInstance().getPopupList();
            popupList.put(PhoneHmiConstants.PhonePopupIds.START_PROJECTION_POPUP, receiptNumber);
            PhoneFragmentPresenter.getInstance().setPopupList(popupList);
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            sReceiptInstanceMap.remove(receiptNumber);
            PhoneFragmentPresenter.getInstance().clearPopupId(
                    PhoneHmiConstants.PhonePopupIds.START_PROJECTION_POPUP, receiptNumber);
            sReceiptCancelMap.remove(receiptNumber);
            if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
                receiptCancelMap.remove(receiptNumber);
                mPopupPresenter.setReceiptCancelMapList(receiptCancelMap);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus : " + displayStatus);
        }
        if (sReceiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                cancelPopup(receiptNumber);
            }
        }
        if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                cancelPopup(receiptNumber);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handles popup cancel
     * @param receipt : receipt number of popup
     */
    private void handlePopupCancel(int receipt) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "]");
        startProjectionForUsbDevice(receipt);
        changeProjectionSettings(receipt, false);
        cancelPopup(receipt);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to handle sucess screen.
     */
    private void handleSuccess() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DCTH_HANDLE_SUCCESS);
        if (mDeviceDetailsPresenter != null) {
            mDeviceDetailsPresenter.handleSuccessScreen();
        } else {
            sLogUtility.warn(PhoneHmiLogIds.START_PROJECTION_POPUP_HANDLE_SUCCESS,
                    "StartProjectionPopupHandler handleSuccess mDeviceDetailsPresenter is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handles popup no click
     * @param receipt : receipt number of popup
     */
    private void handleClickNo(int receipt) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "]");
        startProjectionForUsbDevice(receipt);
        changeProjectionSettings(receipt, false);
        cancelPopup(receipt);
        TraceLog.exitLog();
    }

    /**
     * @brief Change projection enable settings
     * @param receipt : Receipt number
     * @param enableStatus : Enable status of projection
     */
    private void changeProjectionSettings(int receipt, boolean enableStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "], enableStatus = ["
                + enableStatus + "]");
        if (sReceiptInstanceMap != null && sReceiptInstanceMap.get(receipt) != null
                && sReceiptInstanceMap.get(receipt).getBundle() != null) {
            Bundle bundle = sReceiptInstanceMap.get(receipt).getBundle();
            int profile = bundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE);
            if (bundle.containsKey(DeviceConstants.BUNDLE_DEVICE_DATA)) {
                DeviceData deviceData = bundle.getParcelable(DeviceConstants.BUNDLE_DEVICE_DATA);
                if (deviceData != null) {
                    String address = deviceData.getDeviceId();
                    if (address != null && !address.isEmpty()) {
                        DeviceSettingsPresenter.getInstance(mContext).changeProfileEnableStatus(
                                address, profile, enableStatus, false);
                    } else {
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "address is null or empty");
                    }
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mBundle doesn't contain deviceData");
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "bundle or sReceiptInstanceMap is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Start projection for Usb
     * @param receipt : Receipt number
     */
    private void startProjectionForUsbDevice(int receipt) {
        if (sReceiptInstanceMap != null && sReceiptInstanceMap.get(receipt) != null
                && sReceiptInstanceMap.get(receipt).getBundle() != null) {
            Bundle bundle = sReceiptInstanceMap.get(receipt).getBundle();
            int deviceId = bundle.getInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID,
                    PhoneHmiConstants.INVALID_TYPE);
            if (deviceId != PhoneHmiConstants.INVALID_TYPE) {
                int profile = bundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE);
                if (profile == DeviceConstants.PROFILE_CAR_PLAY) {
                    ProjectionDetailsPresenter.getInstance()
                            .startProjectionWithId(deviceId, DeviceConstants.PROFILE_IPOD);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "Starting ipod projection for " + deviceId);
                } else if (profile == DeviceConstants.PROFILE_ANDROID_AUTO) {
                    ProjectionDetailsPresenter.getInstance().startProjectionWithId(
                            deviceId, DeviceConstants.PROFILE_MTP);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "starting MTP projection for " + deviceId);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "profile is not AA or CP ");
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId is " + deviceId);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "bundle or sReceiptInstanceMap is null");
            sLogUtility.warn(PhoneHmiLogIds.STPPH_SPFUD_BUNDLE_OR_SRECEIPT_INSTANCE_MAP_NULL);
        }
    }

    /**
     * @brief Handles popup yes click
     * @param receipt : receipt number of popup
     */
    private void handleClickYes(int receipt) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "]");
        if (sReceiptInstanceMap != null && sReceiptInstanceMap.get(receipt) != null
                && sReceiptInstanceMap.get(receipt).getBundle() != null) {
            Bundle bundle = sReceiptInstanceMap.get(receipt).getBundle();
            DeviceData deviceData = (DeviceData) bundle
                    .get(DeviceConstants.BUNDLE_DEVICE_DATA);
            if (deviceData != null) {
                int profile = bundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE);
                changeProjectionSettings(receipt, true);
                ProjectionDetailsPresenter.getInstance().startProjection(deviceData, profile);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Starting projection for "
                        + deviceData.toString());
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
            }
            cancelPopup(receipt);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "bundle or sReceiptInstanceMap is null");
            sLogUtility.warn(PhoneHmiLogIds.STPPH_HCY_BUNDLE_OR_SRECEIPT_INSTANCE_MAP_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Cancels the popup sent from this class
     */
    private void cancelPopup(int receipt) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "]");
        try {
            boolean cancelReturn = PopupManager.getInstance().cancel(receipt, true);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancel() = [" + cancelReturn + "]");
            sLogUtility.info(PhoneHmiLogIds.START_PROJECTION_CANCEL_RETURN, cancelReturn);
            if (!cancelReturn) {
                sReceiptCancelMap.put(receipt, PhoneHmiConstants.CANCEL_POPUP);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("remoteException when  cancelling receipt " + receipt, remoteException);
        }
        TraceLog.exitLog();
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
     * @brief BroadcastReceiver class for Start Projection Popup.
     */
    public static class StartPopupReceiver extends BroadcastReceiver {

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
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = " + receipt);
                if (sReceiptInstanceMap.containsKey(receipt)) {
                    StartProjectionPopupHandler popupHandler = sReceiptInstanceMap.get(receipt);
                    String action = intent.getAction();
                    switch (action) {
                        case ACTION_BACK:
                        case ACTION_CLOSE:
                            popupHandler.handlePopupCancel(receipt);
                            break;
                        case ACTION_OK:
                            popupHandler.checkActiveProjection(receipt);
                            break;
                        case ACTION_NOT_NOW:
                            popupHandler.handleClickNo(receipt);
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
     * @brief Method used to check active projection profile.
     * @param receipt : Receipt of popup.
     */
    private void checkActiveProjection(int receipt) {
        TraceLog.entryLog();
        // CACAQ-9090 : If active projection profile is CarLife show Switch connection pop up
        if (mProjectionDetailsPresenter.getActiveProjectionProfile() == DeviceConstants.PROFILE_CAR_LIFE) {
            ProjectionSwitchConnectionPopupHandler mProjectionSwitchConnectionHandler
                    = new ProjectionSwitchConnectionPopupHandler(mContext, this);
            mProjectionSwitchConnectionHandler.setOkEventStatus(
                    PhoneHmiConstants.ProjectionSwitchStatus.ENABLE_CAR_PLAY_CLICK);
            Bundle bundle = new Bundle();
            bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, PhoneHmiConstants.PhonePopupIds
                    .PROJECTION_SWITCH_CONNECTION_POPUP);
            String profile = mDeviceDetailsPresenter.checkActiveProjectionProfile(mContext);
            sLogUtility.info(PhoneHmiLogIds.START_PROJECTION_POPUP_ACTIVE_PROJECTION_PROFILE, profile);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "start projection popup checkActiveProjection Profile : " + profile);
            cancelPopup(receipt);
            mDeviceDetailsPresenter.setReceiptNumber(receipt);
            if (!profile.equalsIgnoreCase(PhoneHmiConstants.EMPTY_LIST_ITEM_NAME)
                    && !mDeviceDetailsPresenter.isProjectionSwitchPopupShowing()) {
                bundle.putString(PhoneHmiConstants.KEY_BUNDLE_PROJECTION_TYPE, profile);
                mProjectionSwitchConnectionHandler.showPopup(bundle);
            }
        } else {
            handleClickYes(receipt);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Invoked when popup show method is invoked to popup service
     * @param status : status where the popup event need to be handled.
     */
    @Override
    public void onProjectionPopupOkEventTriggered(int status) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.START_PROJECTION_POPUP_OK_EVENT_TRIGGERED, status);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "start projection popup onProjectionPopupOkEventTriggered " + status);
        if (status == PhoneHmiConstants.ProjectionSwitchStatus.ENABLE_CAR_PLAY_CLICK) {
            int receipt = mDeviceDetailsPresenter.getReceiptNumber();
            handleClickYes(receipt);
        }
        TraceLog.exitLog();
    }

    @Override
    public void onProjectionPopupNoEventTriggered(int status) {
            //Do nothing
    }

}
