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
import android.os.Bundle;
import android.os.RemoteException;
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
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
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
public class SwitchProjectionPopupHandler extends PopupBaseHandler implements ExtPopupNotificationListener,
        PopupHandlerListener {

    /**
     * Hashmap holding receipt number and bundle
     */
    private static HashMap<Integer, SwitchProjectionPopupHandler> sReceiptInstanceMap = new HashMap<>();

    /**
     * Popup priority
     */
    private static final int POPUP_PRIORITY = 3;
    /**
     * Popup display time
     */
    private static final int POPUP_DISPLAY_TIME = 0;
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
     * Names of action YES
     */
    private static final String NAME_YES = "button_yes";
    /**
     * Names of action CANCEL
     */
    private static final String NAME_CANCEL = "button_cancel";
    /**
     * Names of action CLOSE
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
     * Intent corresponding to popup click event YES
     */
    private Intent mIntentYes;
    /**
     * Intent corresponding to popup click event CANCEL
     */
    private Intent mIntentCancel;
    /**
     * Intent corresponding to popup click event NO
     */
    private Intent mIntentNo;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentId = 0;

    /**
     * Variable to denote user interacted event.
     */
    private boolean mPopupUserAction;

    /**
     * @brief Constructor of StartProjectionPopupHandler.
     * @param context : Instance of Context.
     */
    public SwitchProjectionPopupHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get receipt map
     * @return Map : returns a map of receipts and SwitchProjectionPopupHandler
     */
    public static HashMap<Integer, SwitchProjectionPopupHandler> getReceiptInstanceMap() {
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
     * @param popupHandler : Instance of {@link SwitchProjectionPopupHandler}
     */
    public void setReceiptNumber(int receipt, SwitchProjectionPopupHandler popupHandler) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "], popupHandler = ["
                + popupHandler + "]");
        sLogUtility.info(PhoneHmiLogIds.SWITCH_POPUP_RECEIPT_NO, receipt,
                "receipt = [" + receipt + "], popupHandler = [" + popupHandler + "]");
        sReceiptInstanceMap.put(receipt, popupHandler);
        PopupManager.getInstance().registerIntent(mIntentYes, receipt);
        PopupManager.getInstance().registerIntent(mIntentNo, receipt);
        PopupManager.getInstance().registerIntent(mIntentCancel, receipt);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to show popup.
     */
    @Override
    public int showPopup(@NonNull Bundle bundle) {
        TraceLog.entryLog();
        mBundle = bundle;
        int receipt = PhoneHmiConstants.INVALID_RECEIPT;
        if (mContext != null) {

            RemoteViews views;
            int[] buttonIds;
            if (PhoneUtilities.getScreenSize(mContext) == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screen size is TenPointOneP");
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .two_button_popup_with_three_message);
                mIntentYes = setRemoteViewButton(NAME_YES, R.id.button_one, ACTION_YES, views);
                mIntentCancel = setRemoteViewButton(NAME_CANCEL, R.id.button_two, ACTION_NO, views);
                mIntentNo = setRemoteViewButton(NAME_CLOSE, R.id.image_view_icon_close, ACTION_CLOSE, views);

                buttonIds = new int[]{R.id.button_one, R.id.button_two, R.id.image_view_icon_close};
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screen size is not TenPointOneP");
                buttonIds = new int[] {R.id.btn_yes, R.id.btn_cancel, R.id.relative_layout_close};
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .switch_projection_sub_popup_two_button);
                mIntentYes = setRemoteViewButton(NAME_YES, R.id.btn_yes, ACTION_YES, views);
                mIntentCancel = setRemoteViewButton(NAME_CANCEL, R.id.btn_cancel, ACTION_NO, views);
                mIntentNo = setRemoteViewButton(NAME_CLOSE, R.id.relative_layout_close, ACTION_CLOSE, views);
            }

            setRemoteViewText(views);
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(POPUP_PRIORITY).setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIME).setContent(views).setUserOperation(true)
                    .setCanceledOnTouchOutside(true);
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);

            receipt = mPopupPresenter.showPopup(new PopupObject(reqInfo, this, this,
                    PhoneHmiConstants.PhonePopupIds.SWITCH_PROJECTION_POPUP));
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mContext is null");
            sLogUtility.warn(PhoneHmiLogIds.SPPH_SP_MCONTEXT_NULL);
        }
        TraceLog.exitLog();
        return receipt;
    }

    /**
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     */
    private void setRemoteViewText(RemoteViews remoteViews) {
        TraceLog.entryLog();
        if (mBundle != null) {
            int profile = mBundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE);
            String message = PhoneHmiConstants.STRING_EMPTY;
            String subMessage = getMessageString();
            if (profile == DeviceConstants.PROFILE_ANDROID_AUTO) {
                message = PhoneUtilities.getResourceString(mContext, PhoneStringConstants.SwitchPopup.LAUNCH_AA_NEW);
            } else if (profile == DeviceConstants.PROFILE_CAR_PLAY) {
                message = PhoneUtilities.getResourceString(mContext, PhoneStringConstants.SwitchPopup.LAUNCH_CP_NEW);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid profile = " + profile);
                sLogUtility.info(PhoneHmiLogIds.SWITCH_POPUP_INVALID_PROFILE, profile,
                        "Invalid profile = " + profile);
            }
            String yes = PhoneUtilities.getResourceString(mContext, PhoneStringConstants.SwitchPopup.BUTTON_YES);
            String no = PhoneUtilities.getResourceString(mContext, PhoneStringConstants.SwitchPopup.BUTTON_NO);
            if (PhoneUtilities.getScreenSize(mContext) == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screen size is TenPointOneP");
                remoteViews.setTextViewText(R.id.text_view_message1, message);
                remoteViews.setTextViewText(R.id.text_view_message2, subMessage);
                remoteViews.setTextViewText(R.id.button_one, yes);
                remoteViews.setTextViewText(R.id.button_two, no);
                remoteViews.setViewVisibility(R.id.text_view_message3, View.GONE);
                remoteViews.setViewVisibility(R.id.text_view_message4, View.GONE);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screen size is not TenPointOneP");
                remoteViews.setTextViewText(R.id.tv_message, message);
                remoteViews.setTextViewText(R.id.tv_message_sub_text, subMessage);
                remoteViews.setTextViewText(R.id.btn_yes, yes);
                remoteViews.setTextViewText(R.id.btn_cancel, no);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "bundle is null");
            sLogUtility.warn(PhoneHmiLogIds.SPPH_SRVT_BUNDLE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set popup sub message text.
     * @return String : Message string will be returned
     */
    private String getMessageString() {
        TraceLog.entryLog();
        String activeProjectionText = PhoneHmiConstants.STRING_EMPTY;
        int activeProfile = ProjectionDetailsPresenter.getInstance().getActiveProjectionProfile();
        sLogUtility.info(PhoneHmiLogIds.SPPH_ACTIVE_PROFILE, "activeProfile -: " + activeProfile);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "activeProfile -: " + activeProfile);
        if (activeProfile == DeviceConstants.PROFILE_CAR_PLAY) {
            activeProjectionText = PhoneStringConstants.CP_TEXT;
        } else if (activeProfile == DeviceConstants.PROFILE_ANDROID_AUTO) {
            activeProjectionText = PhoneStringConstants.AA_TEXT;
        } else if (activeProfile == DeviceConstants.PROFILE_CAR_LIFE) {
            activeProjectionText = PhoneStringConstants.CL_TEXT;
        } else {
            //do nothing
        }
        String subMessage = String.format(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.SwitchPopup.MESSAGE_SUB_NEW), activeProjectionText);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "subMessage -: " + subMessage);
        sLogUtility.info(PhoneHmiLogIds.SPPH_SUB_MESSAGE, subMessage);
        TraceLog.exitLog();
        return subMessage;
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
        onClickIntent.setClass(mContext.getApplicationContext(), SwitchPopupReceiver.class);
        onClickIntent.setAction(action);
        onClickIntent.putExtra(name, resId);
        final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext, mPendingIntentId,
                onClickIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        mPendingIntentId++;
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
        sLogUtility.info(PhoneHmiLogIds.SWITCH_POPUP_LISTVIEW_GETVIEW,
                new Integer[]{position, receiptNumber, resourceId},
                "position = [" + position + "], sReceiptNumber = ["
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
        sLogUtility.info(PhoneHmiLogIds.SWITCH_POPUP_SEEKBAR_PROGRESS, new Integer[]{i, i1, i2},
                "i = [" + i + "], i1 = [" + i1 + "], i2 = [" + i2 + "]");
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
        sLogUtility.info(PhoneHmiLogIds.SWITCH_POPUP_STATE_CHANGE_PARAM,
                new Integer[]{displayStatus, extInfo, receiptNumber},
                "displayStatus = [" + displayStatus + "], extInfo = ["
                        + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        ConcurrentHashMap<Integer, String> receiptCancelMap =
                mPopupPresenter.getReceiptCancelMapList();
        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
            ConcurrentHashMap<Integer, Integer> popupList = PhoneFragmentPresenter.getInstance().getPopupList();
            popupList.put(PhoneHmiConstants.PhonePopupIds.SWITCH_PROJECTION_POPUP, receiptNumber);
            PhoneFragmentPresenter.getInstance().setPopupList(popupList);
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            if (!isUserInteracted()) {
                notifyClickAction(receiptNumber, DeviceConstants.SwitchPopupClickType.OTHER);
                handlePopupCancel(receiptNumber);
            }
            sReceiptInstanceMap.remove(receiptNumber);
            PhoneFragmentPresenter.getInstance().clearPopupId(
                    PhoneHmiConstants.PhonePopupIds.SWITCH_PROJECTION_POPUP, receiptNumber);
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
        sLogUtility.info(PhoneHmiLogIds.SWITCH_POPUP_RECEIPT, receipt,
                "receipt = [" + receipt + "]");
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
                        String bluetoothAddress = deviceData.getBluetoothAddress();
                        if (!enableStatus && bluetoothAddress != null && !bluetoothAddress.isEmpty()) {
                            DeviceSettingsPresenter.getInstance(mContext).changeProfileEnableStatus(
                                    address, profile, enableStatus, false);
                        } else {
                            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "bluetooth address is null or empty");
                        }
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
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "sReceiptInstanceMap, "
                    + "sReceiptInstanceMap.get(receipt) or "
                    + "sReceiptInstanceMap.get(receipt).getBundle() is null");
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
            int deviceId = bundle.getInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, PhoneHmiConstants.INVALID_TYPE);
            if (deviceId != PhoneHmiConstants.INVALID_TYPE) {
                int profile = bundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE);
                if (profile == DeviceConstants.PROFILE_CAR_PLAY) {
                    ProjectionDetailsPresenter.getInstance().startProjectionWithId(
                            deviceId, DeviceConstants.PROFILE_IPOD);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "starting ipod projection for " + deviceId);
                } else if (profile == DeviceConstants.PROFILE_ANDROID_AUTO) {
                    ProjectionDetailsPresenter.getInstance().startProjectionWithId(
                            deviceId, DeviceConstants.PROFILE_MTP);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "starting MTP projection for " + deviceId);
                } else {
                    //do nothing
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId is " + deviceId);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "sReceiptInstanceMap, "
                    + "sReceiptInstanceMap.get(receipt) or "
                    + "sReceiptInstanceMap.get(receipt).getBundle() is null");
        }
    }

    /**
     * @brief Handles popup yes click
     * @param receipt : receipt number of popup
     */
    private void handleClickYes(int receipt) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "]");
        sLogUtility.info(PhoneHmiLogIds.SWITCH_POPUP_CLICK_YES_RECEIPT, receipt,
                "receipt = [" + receipt + "]");
        if (sReceiptInstanceMap != null && sReceiptInstanceMap.get(receipt) != null
                && sReceiptInstanceMap.get(receipt).getBundle() != null) {
            changeProjectionSettings(receipt, true);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "sReceiptInstanceMap, "
                    + "sReceiptInstanceMap.get(receipt) or "
                    + "sReceiptInstanceMap.get(receipt).getBundle() is null");
        }
        cancelPopup(receipt);
        TraceLog.exitLog();
    }

    /**
     * @brief Notify click event to DM
     * @param receipt : Receipt of popup
     * @param clickType : Click type
     */
    private void notifyClickAction(int receipt, int clickType) {
        sLogUtility.info(PhoneHmiLogIds.CPM_SWITCH_POPUP_NOTIFY_CLICK_ACTION, new Integer[]{receipt, clickType});
        if (sReceiptInstanceMap != null && sReceiptInstanceMap.get(receipt) != null
                && sReceiptInstanceMap.get(receipt).getBundle() != null) {
            Bundle bundle = sReceiptInstanceMap.get(receipt).getBundle();
            int connectionManagerId = bundle.getInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID,
                    PhoneHmiConstants.INVALID_TYPE);
            int profile = bundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE);
            ProjectionDetailsPresenter.getInstance().onSwitchProjectionPopupClick(connectionManagerId, profile,
                    clickType);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sReceiptInstanceMap, "
                    + "sReceiptInstanceMap.get(receipt) or "
                    + "sReceiptInstanceMap.get(receipt).getBundle() is null");
            sLogUtility.warn(PhoneHmiLogIds.CPM_SWITCH_POPUP_NOTIFY_CLICK_ACTION_NULL_DATA);
        }
    }

    /**
     * @brief Cancels the popup sent from this class
     */
    private void cancelPopup(int receipt) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "]");
        sLogUtility.info(PhoneHmiLogIds.SWITCH_POPUP_CANCEL_RECEIPT, receipt,
                "receipt = [" + receipt + "]");
        try {
            boolean cancelReturn = PopupManager.getInstance().cancel(receipt, true);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancel() = [" + cancelReturn + "]");
            sLogUtility.info(PhoneHmiLogIds.SWITCH_POPUP_CANCEL_RETURN, cancelReturn,
                    "cancel() = [" + cancelReturn + "]");
            if (!cancelReturn) {
                sReceiptCancelMap.put(receipt, PhoneHmiConstants.CANCEL_POPUP);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("remoteException when  cancelling receipt " + receipt, remoteException);
            sLogUtility.warn(PhoneHmiLogIds.SWITCH_POPUP_EXCEPTION, remoteException.getMessage(),
                    "remoteException when  cancelling receipt " + receipt);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set the user interaction event.
     * @param status : Status of yes press.
     *
     */
    public void setPopupUserAction(boolean status) {
        TraceLog.entryLog();
        mPopupUserAction = status;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check if user interacted or not.
     * @return boolean : Status for user interaction.
     */
    private boolean isUserInteracted() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPopupUserAction;
    }

    /**
     * @brief Handles popup no click
     * @param receipt : receipt number of popup
     */
    private void handleClickNo(int receipt) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "]");
        sLogUtility.info(PhoneHmiLogIds.SWITCH_POPUP_CLICK_NO_RECEIPT, receipt,
                "receipt = [" + receipt + "]");
        startProjectionForUsbDevice(receipt);
        changeProjectionSettings(receipt, false);
        cancelPopup(receipt);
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
        sLogUtility.info(PhoneHmiLogIds.SWITCH_POPUP_SHOW_RECEIPT, receipt,
                "receipt = [" + receipt + "]");
        if (receipt != PhoneHmiConstants.INVALID_RECEIPT) {
            setReceiptNumber(receipt, this);
            setPopupUserAction(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief BroadcastReceiver class for Start Projection Popup.
     */
    public static class SwitchPopupReceiver extends BroadcastReceiver {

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
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "intent.dataString = " + intent.getDataString());
                sLogUtility.info(PhoneHmiLogIds.SWITCH_POPUP_ON_RECEIVE, intent.getAction(),
                        "intent.action = " + intent.getAction());
                sLogUtility.info(PhoneHmiLogIds.SWITCH_POPUP_ON_RECEIVE_DATA, intent.getDataString(),
                        "intent.dataString = " + intent.getDataString());

                int receipt = PopupManager.getInstance().getReceiptNumber(intent);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = " + receipt);
                sLogUtility.info(PhoneHmiLogIds.SWITCH_POPUP_ON_RECEIVE_RECEIPT, receipt,
                        "receipt = " + receipt);
                if (sReceiptInstanceMap.containsKey(receipt)) {
                    SwitchProjectionPopupHandler popupHandler = sReceiptInstanceMap.get(receipt);
                    String action = intent.getAction();
                    switch (action) {
                        case ACTION_CLOSE:
                            popupHandler.setPopupUserAction(true);
                            popupHandler.notifyClickAction(receipt, DeviceConstants.SwitchPopupClickType.CLOSE);
                            popupHandler.handleClickNo(receipt);
                            break;

                        case ACTION_NO:
                            popupHandler.setPopupUserAction(true);
                            popupHandler.notifyClickAction(receipt, DeviceConstants.SwitchPopupClickType.NO);
                            popupHandler.handleClickNo(receipt);
                            break;

                        case ACTION_YES:
                            popupHandler.setPopupUserAction(true);
                            popupHandler.notifyClickAction(receipt, DeviceConstants.SwitchPopupClickType.YES);
                            popupHandler.handleClickYes(receipt);
                            break;

                        default:
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid action : " + action);
                            sLogUtility.warn(PhoneHmiLogIds.SWITCH_POPUP_ON_RECEIVE_INVALID, action,
                                    "Invalid action : " + action);
                            break;
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sReceiptInstanceMap doesn't contain " + receipt);
                    sLogUtility.warn(PhoneHmiLogIds.SWITCH_POPUP_INVALID_RECEIPT, receipt,
                            "sReceiptInstanceMap doesn't contain " + receipt);
                }
            }
            TraceLog.exitLog();
        }
    }
}
