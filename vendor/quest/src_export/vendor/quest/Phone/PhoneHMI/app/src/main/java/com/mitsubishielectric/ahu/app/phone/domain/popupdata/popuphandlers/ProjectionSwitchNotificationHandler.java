
/**
 * @file        ProjectionSwitchNotificationHandler.java
 * @brief       Class used to show projection switch connection notification.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Point;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.RemoteException;
import android.util.Log;
import android.widget.RemoteViews;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupHandlerListener;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupObject;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Class used to show projection switch connection notification.
 */
public class ProjectionSwitchNotificationHandler extends PopupBaseHandler
        implements ExtPopupNotificationListener, PopupHandlerListener {

    /**
     * Hashmap holding receipt number and bundle
     */
    private static HashMap<Integer, ProjectionSwitchNotificationHandler> sReceiptInstanceMap = new HashMap<>();

    /**
     * String constant to hold button action Yes.
     */
    private static final String ACTION_YES = "com.mitsubishielectric.ahu.app.phone.yes";
    /**
     * String constant to hold button action No.
     */
    private static final String ACTION_NO = "com.mitsubishielectric.ahu.app.phone.no";
    /**
     * String constant to hold button action Close.
     */
    private static final String ACTION_CLOSE = "com.mitsubishielectric.ahu.app.phone.close";

    /**
     * Represents the popup instance.
     */
    private static PopupManager sPopupInstance;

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
     * Intent corresponding to popup click event YES
     */
    private Intent mIntentYes;

    /**
     * Intent corresponding to popup click event NO
     */
    private Intent mIntentNo;

    /**
     * Intent corresponding to popup click event Close
     */
    private Intent mIntentClose;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = 0;

    /**
     * Boolean to denote userInteraction.
     */
    private boolean mUserInteraction;

    /**
     * Constant to denote bundle.
     */
    private Bundle mBundle;

    /**
     * Instance of ScreenResolution
     */
    private ScreenResolution mScreenResolution;

    /**
     * @brief Constructor of PopupBaseHandler.
     * @param context : Instance of Context.
     */
    public ProjectionSwitchNotificationHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        mScreenResolution = ScreenResolution.getInstance(context);
        sPopupInstance = PopupManager.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to show popup.
     * @param bundle : Instance of Bundle.
     * @return int : receipt number will be returned.
     */
    @Override
    public int showPopup(@Nullable Bundle bundle) {
        TraceLog.entryLog();
        mBundle = bundle;
        int receipt = PhoneHmiConstants.INVALID_RECEIPT;
        sLogUtility.info(PhoneHmiLogIds.PH_PROJECTION_SWTCH_NOTIFICATION_SHOW_POPUP);
        Set<Integer> receiptList = sReceiptInstanceMap.keySet();
        for (Integer receipts : receiptList) {
            dismissPopup(receipts);
        }

        if (mContext != null) {
            RemoteViews views;
            views = new RemoteViews(mContext.getPackageName(), R.layout.projection_notification_popup);
            if (bundle != null) {
                setRemoteViewText(views, bundle);
            }
            setRemoteImageBackground(views);
            mIntentYes = setRemoteViewButton(PhoneHmiConstants.KEY_POPUP_BUTTON_YES, R.id.btn_yes, ACTION_YES, views);
            mIntentNo = setRemoteViewButton(PhoneHmiConstants.KEY_POPUP_BUTTON_NO, R.id.btn_no, ACTION_NO, views);
            mIntentClose = setRemoteViewButton(
                    PhoneHmiConstants.KEY_POPUP_BUTTON_CLOSE, R.id.ic_close, ACTION_CLOSE, views);
            int[] buttonIds = new int[]{R.id.btn_yes, R.id.btn_no, R.id.ic_close};
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PhoneHmiConstants.PROJECTION_SWITCH_NOTIFICATION_PRIORITY)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(PhoneHmiConstants.PopupTimeout.SWITCH_NOTIFICATION_POPUP)
                    .setContent(views)
                    .setUserOperation(true)
                    .setMinimumDisplayTime(PhoneHmiConstants.DEFAULT_INDEX_ZERO)
                    .setCanceledOnTouchOutside(true);

            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            reqInfo.setDisplayPosition(setDisplayPosition(), true);
            if (mPopupPresenter != null) {
                receipt = mPopupPresenter.showPopup(new PopupObject(reqInfo, this, this,
                        PhoneHmiConstants.PhonePopupIds.PROJECTION_SWITCH_NOTIFICATION_POPUP));
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mPopupPresenter is null");
                sLogUtility.warn(PhoneHmiLogIds.PROJECTION_SWITCH_NOTIFICATION_NULL,
                        "mPopupPresenter is null");
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ReceiptNumber = " + receipt);
            sLogUtility.info(PhoneHmiLogIds.PROJECTION_SWITCH_NOTIFICATION_RECEIPT, receipt,
                    "ReceiptNumber = " + receipt);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mContext is null");
            sLogUtility.warn(PhoneHmiLogIds.PROJECTION_SWITCH_NOTIFICATION_CONTEXT_NULL,
                    "mContext is null");
        }
        TraceLog.exitLog();
        return receipt;
    }

    /**
     * @brief Invoked when popup show method is invoked to popup service
     * @param receipt : Receipt number of popup
     */
    @Override
    public void onPopupShowComplete(int receipt) {
        TraceLog.entryLog();
        if (receipt != PhoneHmiConstants.INVALID_RECEIPT) {
            setReceiptNumber(receipt, this);
            setUserInteraction(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Sets receipt to popup instances
     * @param receipt : receipt number
     * @param popupHandler : Instance of {@link ProjectionSwitchNotificationHandler}
     */
    public void setReceiptNumber(int receipt, ProjectionSwitchNotificationHandler popupHandler) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "], popupHandler = ["
                + popupHandler + "]");

        sReceiptInstanceMap.put(receipt, popupHandler);
        PopupManager.getInstance().registerIntent(mIntentYes, receipt);
        PopupManager.getInstance().registerIntent(mIntentNo, receipt);
        PopupManager.getInstance().registerIntent(mIntentClose, receipt);
        TraceLog.exitLog();
    }


    /**
     * @brief Method for set display position of popup
     * @return  Point : Coordinate points of display positions will be returned
     */
    public Point setDisplayPosition() {
        TraceLog.entryLog();
        int x = PhoneHmiConstants.X_POSITION;
        int y = PhoneHmiConstants.Y_POSITION;
        if (mScreenResolution != null) {
            int screenSize = mScreenResolution.getScreenSize();
            if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screensize : SEVEN_INCH");
                Point p = new Point();
                x = p.x;
                y = p.y;
            } else if (screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screensize : TEN_POINT_TWO_FIVE_INCH");
                x = mContext.getResources().getInteger(R.integer.popup_xpos);
                y = mContext.getResources().getInteger(R.integer.popup_ypos);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screensize is not 7 or 10.25");
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_BOOK_DOWNLOAD_COMPLETE_SCREEN_RESOLUTION_NULL);
        }
        TraceLog.exitLog();
        return new Point(x, y);
    }

    /**
     * @brief Method to set popup view images.
     * @param remoteViews : Instance of RemoteViews.
     */
    private void setRemoteImageBackground(RemoteViews remoteViews) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PBDCH_SET_REMOTE_IMAGE_BG);
        Drawable phone = PhoneUtilities.getDrawableResource(mContext,
                PhoneDrawableConstants.Popup.IC_PHONE_GREY_80);
        if (remoteViews != null && phone != null) {
            //fix for CACDF-66234
            //Bitmap bitmapPhone = ((BitmapDrawable) phone).getBitmap();
            int phoneResId = mContext.getResources().getIdentifier(PhoneDrawableConstants.Popup
                            .IC_PHONE_GREY_80,
                    "drawable",
                    "hmi.common.resources");

            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SetImage of other variants");
            remoteViews.setImageViewResource(R.id.ic_notification, phoneResId);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PROJECTION_SWITCH_NOTIFICATION_REMOTE_VIEW_NULL,
                    " remoteView or drawable is null");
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
        onClickIntent.setClass(mContext
                .getApplicationContext(), ProjectionSwitchNotificationPopupReceiver.class);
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
    private void setRemoteViewText(RemoteViews remoteViews, @NonNull Bundle bundle) {
        TraceLog.entryLog();
        if (remoteViews != null) {
            int profile = bundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE);
            String profileName = PhoneHmiConstants.DEFAULT_PROFILE_NAME;
            if (profile == DeviceConstants.PROFILE_ANDROID_AUTO) {
                profileName = PhoneStringConstants.AA_TEXT;
            } else if (profile == DeviceConstants.PROFILE_CAR_PLAY) {
                profileName = PhoneStringConstants.CP_TEXT;
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "profile" + profile);
            }
            String deviceName = getDeviceName();
            String yes = PhoneUtilities.getResourceString(mContext, PhoneStringConstants.SwitchPopup.BUTTON_YES);
            String no = PhoneUtilities.getResourceString(mContext, PhoneStringConstants.SwitchPopup.BUTTON_NO);

            // String message = "%1$s detected. Do you want to switch devices and connect %2$s?";
            String text = PhoneUtilities.getResourceString(mContext, PhoneStringConstants.SwitchPopup.MESSAGE);
            String message = String.format(text, deviceName, profileName);

            remoteViews.setTextViewText(R.id.tv_message, message);
            remoteViews.setTextViewText(R.id.btn_yes, yes);
            remoteViews.setTextViewText(R.id.btn_no, no);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "remoteViews is null");
            sLogUtility.warn(PhoneHmiLogIds.PSNH_SRVT_REMOTE_VIEWS_NULL);
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Get deviceName from deviceData in bundle
     * @return String : name of device
     */
    private String getDeviceName() {
        String deviceName = PhoneHmiConstants.DEFAULT_DEVICE_NAME;
        if (mBundle != null && mBundle.containsKey(DeviceConstants.BUNDLE_DEVICE_DATA)) {
            DeviceData deviceData = mBundle.getParcelable(DeviceConstants.BUNDLE_DEVICE_DATA);
            if (deviceData != null) {
                deviceName = deviceData.getDeviceName();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData is null");
                sLogUtility.warn(PhoneHmiLogIds.PSNH_GET_DEVICE_NAME_NULL_DEVICE);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "bundle is null or does not have deviceData");
            sLogUtility.warn(PhoneHmiLogIds.PSNH_GET_DEVICE_NAME_NULL_BUNDLE);
        }
        return deviceName;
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
                + extInfo + "], " + "ReceiptNumber = [" + receiptNumber + "]");
        sLogUtility.info(PhoneHmiLogIds.PROJECTION_SWITCH_NOTIFICATION_ON_STATE_CHANGED,
                new Integer[]{displayStatus, extInfo, receiptNumber});
        ConcurrentHashMap<Integer, String> receiptCancelMap =
                mPopupPresenter.getReceiptCancelMapList();
        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
            ConcurrentHashMap<Integer, Integer> popupList = PhoneFragmentPresenter.getInstance().getPopupList();
            popupList.put(PhoneHmiConstants.PhonePopupIds.PROJECTION_SWITCH_NOTIFICATION_POPUP, receiptNumber);
            PhoneFragmentPresenter.getInstance().setPopupList(popupList);
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {

            // CACDF-101597: If projection is already active for the switching device, do not proceed as reject action
            if (!isUserInteracted() && !isProjectionActiveInThisDevice(receiptNumber)) {
                //If no user interaction then request for MTP/Ipod will be
                // triggered based on profile
                requestProjectionForMtpOrIpod(receiptNumber);
            }

            PhoneFragmentPresenter.getInstance().clearPopupId(
                    PhoneHmiConstants.PhonePopupIds.PROJECTION_SWITCH_NOTIFICATION_POPUP, receiptNumber);
            sReceiptInstanceMap.remove(receiptNumber);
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
                dismissPopup(receiptNumber);
            }
        }
        if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                dismissPopup(receiptNumber);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Checks if projection is active on the device for which this switch popup is shown
     * @param receipt : Receipt number for the popup
     * @return boolean : true if projection is active for the device
     */
    private boolean isProjectionActiveInThisDevice(int receipt) {
        boolean isProjectionActiveInThisDevice = false;
        if (sReceiptInstanceMap.containsKey(receipt) && sReceiptInstanceMap.get(receipt) != null && mBundle != null) {
            int deviceId = mBundle.getInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, PhoneHmiConstants.INVALID_TYPE);
            isProjectionActiveInThisDevice = DeviceDetailsPresenter.getInstance().isProjectionActiveForDevice(deviceId);
        }
        return isProjectionActiveInThisDevice;
    }

    /**
     * @brief Method used set user interaction.
     * @param status : Status for user interaction.
     */
    public void setUserInteraction(boolean status) {
        TraceLog.entryLog();
        mUserInteraction = status;
        TraceLog.entryLog();
    }

    /**
     * @brief Method used to check if user interacted or not.
     * @return boolean : Status for user interaction.
     */
    private boolean isUserInteracted() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        sLogUtility.info(PhoneHmiLogIds.PROJECTION_SWITCH_NOTIFICATION_USER_INTERACTION,
                mUserInteraction);
        return mUserInteraction;
    }

    /**
     * @brief Method used to get the bundle data.
     * @return Bundle : Object of bundle data.
     */
    public Bundle getBundle() {
        return mBundle;
    }

    /**
     * @brief BroadcastReceiver class for projection switch notification.
     */
    public static class ProjectionSwitchNotificationPopupReceiver extends BroadcastReceiver {

        /**
         * @brief Overridden method invoked when new broadcast is received.
         * @param context : Context of the using class.
         * @param intent : Intent received from the broadcast.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null && intent.getAction() != null) {
                String actionReceived = intent.getAction();
                int receipt = PopupManager.getInstance().getReceiptNumber(intent);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "intent action = " + actionReceived);
                sLogUtility.info(PhoneHmiLogIds.PROJECTION_SWITCH_NOTIFICATION_ACTION, actionReceived);
                if (sReceiptInstanceMap.containsKey(receipt)) {
                    ProjectionSwitchNotificationHandler popupHandler = sReceiptInstanceMap.get(receipt);
                    switch (actionReceived) {
                        case ACTION_NO:
                            popupHandler.notifyClickAction(receipt, DeviceConstants.SwitchPopupClickType.NO);
                            break;

                        case ACTION_YES:
                            popupHandler.notifyClickAction(receipt, DeviceConstants.SwitchPopupClickType.YES);
                            break;

                        case ACTION_CLOSE:
                            popupHandler.notifyClickAction(receipt, DeviceConstants.SwitchPopupClickType.CLOSE);
                            break;

                        default:
                            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "unhandled action");
                            break;
                    }
                    TraceLog.exitLog();
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "intent is null");
                }
            }
        }
    }

    /**
     * @brief Method used to request projection for Mtp or Ipod.
     * @param receiptNumber : Receipt number.
     */
    private void requestProjectionForMtpOrIpod(int receiptNumber) {
        TraceLog.entryLog();
        startProjectionForUsbDevice(receiptNumber);
        changeProjectionSettings(receiptNumber, false);
        TraceLog.exitLog();
    }

    /**
     * @brief Change projection enable settings
     * @param receipt : Receipt number
     * @param enableStatus : Enable status of projection
     */
    private void changeProjectionSettings(int receipt, boolean enableStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = ["
                + receipt + "], enableStatus = [" + enableStatus + "]");
        if (sReceiptInstanceMap != null && sReceiptInstanceMap.get(receipt) != null
                && mBundle != null) {
            int profile = mBundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE);
            if (mBundle.containsKey(DeviceConstants.BUNDLE_DEVICE_DATA)) {
                DeviceData deviceData = mBundle.getParcelable(DeviceConstants.BUNDLE_DEVICE_DATA);
                if (deviceData != null) {
                    String address = deviceData.getDeviceId();
                    if (address != null && !address.isEmpty()) {
                        String bluetoothAddress = deviceData.getBluetoothAddress();
                        if (!enableStatus && bluetoothAddress != null && !bluetoothAddress
                                .isEmpty()) {
                            DeviceSettingsPresenter.getInstance(mContext)
                                    .changeProfileEnableStatus(
                                    address, profile, enableStatus, false);
                        } else {
                            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                                    "bluetooth address is null or empty");
                        }
                    } else {
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                                "address is null or empty");
                    }
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "deviceData is null");
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "mBundle doesn't contain deviceData");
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
                && mBundle != null) {
            int deviceId = mBundle.getInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID,
                    PhoneHmiConstants.INVALID_TYPE);
            if (deviceId != PhoneHmiConstants.INVALID_TYPE) {
                int profile = mBundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE);
                if (profile == DeviceConstants.PROFILE_CAR_PLAY) {
                    ProjectionDetailsPresenter.getInstance().startProjectionWithId(
                            deviceId, DeviceConstants.PROFILE_IPOD);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "starting ipod projection for "
                            + deviceId);
                } else if (profile == DeviceConstants.PROFILE_ANDROID_AUTO) {
                    ProjectionDetailsPresenter.getInstance().startProjectionWithId(
                            deviceId, DeviceConstants.PROFILE_MTP);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "starting MTP projection for "
                            + deviceId);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "profile is not AA or CP");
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
     * @brief Notify click event to DM
     * @param receipt : Receipt of popup
     * @param clickType : Click type
     */
    private void notifyClickAction(int receipt, int clickType) {
        setUserInteraction(true);
        sLogUtility.info(PhoneHmiLogIds.CPM_SWITCH_POPUP_NOTIFY_CLICK_ACTION, new Integer[]{receipt, clickType});
        if (sReceiptInstanceMap != null && sReceiptInstanceMap.get(receipt) != null
                && sReceiptInstanceMap.get(receipt).getBundle() != null) {
            boolean enableStatus = false;
            if (clickType == DeviceConstants.SwitchPopupClickType.YES) {
                // If user clicked YES, projection profile should be enabled
                enableStatus = true;
            } else {
                // Start MTP/iPod projection for all other events
                requestProjectionForMtpOrIpod(receipt);
            }
            changeProjectionSettings(receipt, enableStatus);
            Bundle bundle = sReceiptInstanceMap.get(receipt).getBundle();
            dismissPopup(receipt);
            int connectionManagerId = bundle.getInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID,
                    PhoneHmiConstants.INVALID_TYPE);
            int profile = bundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE);
            ProjectionDetailsPresenter.getInstance().onSwitchProjectionPopupClick(connectionManagerId, profile,
                    clickType);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sReceiptInstanceMap, "
                    + "sReceiptInstanceMap.get(receipt) or "
                    + "sReceiptInstanceMap.get(receipt).getBundle() is null");
            sLogUtility.warn(PhoneHmiLogIds.CPM_SWITCH_POPUP_NOTIFY_CLICK_ACTION_NULL_DATA);
        }
    }

    /**
     * @brief Method to get receipt map
     * @return Map : returns a map of receipts and SwitchProjectionPopupHandler
     */
    public static HashMap<Integer, ProjectionSwitchNotificationHandler> getReceiptInstanceMap() {
        return new HashMap<>(sReceiptInstanceMap);
    }

    /**
     * @brief Method to dismiss popup
     * @param receipt : Receipt number.
     */
    private void dismissPopup(int receipt) {
        if (receipt != PhoneHmiConstants.INVALID_RECEIPT) {
            TraceLog.entryLog();
            try {
                sLogUtility.info(PhoneHmiLogIds.PROJECTION_SWITCH_NOTIFICATION_RECEIPT, receipt);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancelling popup = ["
                        + receipt + "]");
                if (sPopupInstance != null) {
                    boolean cancelReturn = sPopupInstance.cancel(receipt, true);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancel() return value = ["
                            + cancelReturn + "]");
                    if (!cancelReturn) {
                        sReceiptCancelMap.put(receipt, PhoneHmiConstants.CANCEL_POPUP);
                    }
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "PopupManager is null");
                }
            } catch (RemoteException exception) {
                TraceLog.exceptionLog("Exception in projection notification", exception);
                sLogUtility.warn(PhoneHmiLogIds.PROJECTION_SWITCH_NOTIFICATION_EXCEPTION,
                        exception.getMessage(), " " + exception);
            }
            TraceLog.exitLog();
        }
    }
}


