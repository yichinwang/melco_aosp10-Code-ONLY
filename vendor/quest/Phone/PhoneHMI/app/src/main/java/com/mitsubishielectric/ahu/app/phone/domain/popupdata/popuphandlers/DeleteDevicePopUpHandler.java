/**
 * @file      DeleteDevicePopUpHandler.java
 * @brief     This class used to show pop up for successful deletion of device from HU, SID:Delete_Device_Successful.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Ajithkumar A.V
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

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupHandlerListener;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupObject;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief  This class used to show pop up for successful deletion of device from HU.
 */
public class DeleteDevicePopUpHandler extends PopupBaseHandler implements ExtPopupNotificationListener,
        PopupHandlerListener {

    /**
     * String constant to hold button action close.
     */
    private static final String ACTION_CLOSE = "com.mitsubishielectric.ahu.app.phone.close";

    /**
     * Repeating message used in tracelog
     */
    private static final String LOG_MSG_REMOTE_NULL = "remoteViews is null";

    /**
     * Constant to store X position
     */
    private static final int X_POSITION = 0;

    /**
     * Constant to store Y position
     */
    private static final int Y_POSITION = 0;

    /**
     * Represents the popup instance.
     */
    private static PopupManager sPopupInstance;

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
     * Instance of the ScreenResolution class
     */
    private ScreenResolution mScreenResolution;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = 0;

    /**
     * Boolean value to denote least used device.
     */
    private boolean mIsLeastUsedDevice = false;

    /**
     * String value to denote device name.
     */
    private String mDeviceName;

    /**
     *  Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * @brief Constructor of DeleteDevicePopUpHandler.
     * @param context : Instance of Context.
     */
    public DeleteDevicePopUpHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        mScreenSize = PhoneUtilities.getScreenSize(mContext);
        mScreenResolution = ScreenResolution.getInstance(context);
        sPopupInstance = PopupManager.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set the least used device status
     * @param isLeastUsedDevice : True if deleted device is least used device otherwise false
     * @param deviceName : Represents the device name of deleted device.
     */
    public void setLeastUsedDevice(boolean isLeastUsedDevice, String deviceName) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isLeastUsedDevice = ["
                + isLeastUsedDevice + "]" + " deviceName = [" + deviceName + "]");
        sLogUtility.info(PhoneHmiLogIds.PH_DDPH_SET_LEAST_USED_DEVICE_IS_LEASE_DEVICE,
                isLeastUsedDevice);
        if (deviceName != null) {
            sLogUtility.info(PhoneHmiLogIds.PH_DDPH_SET_LEAST_USED_DEVICE_DEVICE_NAME,
                    deviceName);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceName is null");
            sLogUtility.warn(PhoneHmiLogIds.DDPUH_SLUD_DVC_NAME_NULL);
        }
        mIsLeastUsedDevice = isLeastUsedDevice;
        mDeviceName = deviceName;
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
            RemoteViews views;
            int[] buttonIds;
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screensize is 10.1P");
                views = new RemoteViews(mContext.getPackageName(), R.layout.banner_type_1);
                setRemoteViewButton(PhoneHmiConstants.PU0047PopupKey.CLOSE_TEXT,
                        R.id.image_view_icon_close, ACTION_CLOSE,
                    views);
                buttonIds = new int[]{R.id.image_view_icon_close};
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screensize is not 10.1P");
                views = new RemoteViews(mContext.getPackageName(), R.layout.notification_popup);
                setRemoteViewButton(PhoneHmiConstants.PU0047PopupKey.CLOSE_TEXT,
                        R.id.relative_layout_close, ACTION_CLOSE,
                    views);
                buttonIds = new int[]{R.id.relative_layout_close};
            }

            setRemoteViewText(views);
            setRemoteImageBackground(views);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PhoneHmiConstants.DeletePhoneConstants.PRIORITY).setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(PhoneHmiConstants.DeletePhoneConstants.DISPLAY_TIME).setContent(views)
                    .setUserOperation(true)
                    .setMinimumDisplayTime(PhoneHmiConstants.DEFAULT_INDEX_ZERO)
                    .setCanceledOnTouchOutside(true);

            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            reqInfo.setDisplayPosition(setDisplayPosition(), true);
            if (mPopupPresenter != null) {
                sReceiptNumber = mPopupPresenter.showPopup(new PopupObject(reqInfo,
                        this, this, PhoneHmiConstants.PhonePopupIds.DELETE_DEVICE_POPUP));
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mPopupPresenter is null");
                sLogUtility.warn(PhoneHmiLogIds.DDPUH_SP_MPOPUP_PRESENTER_NULL);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mContext is null");
            sLogUtility.warn(PhoneHmiLogIds.DDPUH_SP_MCONTEXT_NULL);
        }
        TraceLog.exitLog();
        return sReceiptNumber;
    }

    /**
     * @brief Method for set display position of popup
     * @return Point : Points to set display positions will be returned.
     */
    public Point setDisplayPosition() {
        TraceLog.entryLog();
        int x = PhoneHmiConstants.X_POSITION;
        int y = PhoneHmiConstants.Y_POSITION;
        if (mScreenResolution != null) {
            int screenSize = mScreenResolution.getScreenSize();
            if (screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screensize : TEN_POINT_TWO_FIVE_INCH");
                x = mContext.getResources().getInteger(R.integer.popup_xpos);
                y = mContext.getResources().getInteger(R.integer.popup_ypos);
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.DELETE_DEVICE_POPUP_SCREEN_RESOLUTION_OBJECT_NULL);
        }
        TraceLog.exitLog();
        return new Point(x, y);
    }

    /**
     * @brief Override method of ExtPopupNotificationListener invoked to collect data for list view in popups
     * @param position : represents position
     * @param receiptNumber : represents receipt number
     * @param resourceId : represents resource id
     * @return PopupListItemViewInfo : instance of PopupListItemViewInfo is returned.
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
     * @brief Override method of ExtPopupNotificationListener invoked on interaction of  seek bar in popup.
     * @param i : position of seekbar
     * @param i1 : seekbar first position
     * @param i2 : seekbar second position
     */
    @Override
    public void onSeekBarProgressChanged(int i, int i1, int i2) {
        // Do nothing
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
        if (sPopupInstance != null) {
            if (remoteViews != null && mContext != null) {
                final Intent onClickIntent = sPopupInstance.createIntent();
                onClickIntent.setClass(mContext.getApplicationContext(),
                        DeleteDevicePopUpHandler.DeleteDevicePopUpReceiver.class);
                onClickIntent.setAction(action);
                onClickIntent.putExtra(name, resId);
                final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                        mPendingIntentReqId, onClickIntent, PendingIntent.FLAG_UPDATE_CURRENT);
                mPendingIntentReqId++;
                remoteViews.setOnClickPendingIntent(resId, onClickPendingIntent);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "remoteViews is null");
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "PopupManager is null");
        }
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
        ConcurrentHashMap<Integer, String> receiptCancelMap =
                mPopupPresenter.getReceiptCancelMapList();
        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
            sReceiptNumber = receiptNumber;
            ConcurrentHashMap<Integer, Integer> popupList = PhoneFragmentPresenter.getInstance().getPopupList();
            popupList.put(PhoneHmiConstants.PhonePopupIds.DELETE_DEVICE_POPUP, sReceiptNumber);
            PhoneFragmentPresenter.getInstance().setPopupList(popupList);
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            PhoneFragmentPresenter.getInstance().clearPopupId(
                    PhoneHmiConstants.PhonePopupIds.DELETE_DEVICE_POPUP, sReceiptNumber);
            sReceiptNumber = PhoneHmiConstants.INVALID_POSITION;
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
     * @brief Invoked when popup show method is invoked to popup service
     * @param receipt : Receipt number of popup
     */
    @Override
    public void onPopupShowComplete(int receipt) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "]");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     */
    private void setRemoteViewText(RemoteViews remoteViews) {
        TraceLog.entryLog();
        if (remoteViews != null) {
            String messagePart;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsLeastUsedDevice = ["
                    + mIsLeastUsedDevice + "]" + " mDeviceName = [" + mDeviceName + "]");
            sLogUtility.info(PhoneHmiLogIds.PH_DDPH_SET_REMOTE_VIEW_TEXT_IS_LEASET_DEVICE,
                    mIsLeastUsedDevice);
            if (mDeviceName == null || mDeviceName.isEmpty()) {
                mDeviceName = PhoneHmiConstants.CONST_BLUETOOTH_DEFAULT_NAME;
            }
            if (mDeviceName != null) {
                sLogUtility.info(PhoneHmiLogIds.PH_DDPH_SET_REMOTE_VIEW_TEXT_DEVICE_NAME,
                        mDeviceName);
            }
            if (!mIsLeastUsedDevice) {
                messagePart = PhoneUtilities.getResourceString(
                        mContext, PhoneStringConstants.DeletePhonePopUp.MESSAGE);
            } else {
                if (mDeviceName != null && mDeviceName.length() > PhoneHmiConstants.STRING_DELETE_DEVICE_MAX_LENGTH) {
                    mDeviceName = mDeviceName.substring(PhoneHmiConstants.START_POSITION,
                            PhoneHmiConstants.STRING_DELETE_DEVICE_MAX_LENGTH) + PhoneHmiConstants
                            .STRING_CONCAT_SYMBOL;
                }
                messagePart = String.format(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.DeletePhonePopUp.MESSAGE_MAX_REACHED), mDeviceName);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "messazgePart = "
                        + messagePart);
                sLogUtility.info(PhoneHmiLogIds.PH_DDPH_SET_REMOTE_VIEW_TEXT_MESSAGE,
                        messagePart);
            }
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SetText of 10.1P");
                remoteViews.setTextViewText(R.id.text_view_two, messagePart);
                remoteViews.setTextViewText(R.id.text_view_one, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.DeletePhonePopUp.TITLE));
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SetText of other variants");
                remoteViews.setTextViewText(R.id.tv_message, messagePart);
                remoteViews.setTextViewText(R.id.tv_header, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.DeletePhonePopUp.TITLE));
            }

        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_REMOTE_NULL);
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Method to set popup view images.
     * @param remoteViews : Instance of RemoteViews.
     */
    private void setRemoteImageBackground(RemoteViews remoteViews) {
        TraceLog.entryLog();
        Drawable phone = PhoneUtilities.getDrawableResource(mContext,
                PhoneDrawableConstants.Popup.IC_PHONE_GREY_80);
        if (remoteViews != null && phone != null) {
            //fix for CACDF-66234
            //Bitmap bitmapPhone = ((BitmapDrawable) phone).getBitmap();
            int phoneResId = mContext.getResources().getIdentifier(PhoneDrawableConstants.Popup.IC_PHONE_GREY_80,
                    "drawable",
                    "hmi.common.resources");
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SetImage of 10.1P");
                remoteViews.setImageViewResource(R.id.image_view_icon, phoneResId);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SetImage of other variants");
                remoteViews.setImageViewResource(R.id.ic_notification, phoneResId);
            }

        } else {
            sLogUtility.warn(PhoneHmiLogIds.DDPUH_SRIB_REMOTE_VIEW_OR_DRWBLE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Class implements the Runnable interface for dismissing popup.
     */
    public class PopupDuration implements Runnable {
        /**
         * @brief Override method to dismiss popup on time delay.
         */
        @Override
        public void run() {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Triggered after 5 seconds timeout");
            dismissPopup();
        }
    }


    /**
     * @brief BroadcastReceiver class for phone book download completes
     */
    public static class DeleteDevicePopUpReceiver extends BroadcastReceiver {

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
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "intent action = " + actionReceived);
                if (actionReceived.equals(ACTION_CLOSE)) {
                    dismissPopup();
                    sLogUtility.info(PhoneHmiLogIds.PHMI_DELETE_DEVICE_POPUP_HANDLER_ACTION_CLOSE);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "unhandled action");
                    sLogUtility.info(PhoneHmiLogIds.PHMI_DELETE_DEVICE_POPUP_HANDLER_UNHANDLED_ACTION);

                }
                TraceLog.exitLog();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "intent is null");
                sLogUtility.info(PhoneHmiLogIds.PHMI_DELETE_DEVICE_POPUP_HANDLER_INTENT_NULL);
            }
        }
    }

    /**
     * @brief  This method is to dismiss popup after popup is displayed on screen for 5 secs.
     */
    private static void dismissPopup() {
        TraceLog.entryLog();
        if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
            PopupManager popupManager = PopupManager.getInstance();
            if (popupManager != null) {
                try {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancelling popup = ["
                            + sReceiptNumber + "]");
                    boolean cancelReturn = popupManager.cancel(sReceiptNumber, true);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancel() return value = ["
                            + cancelReturn + "]");
                    sLogUtility.info(PhoneHmiLogIds.DELETE_DEVICE_POPUP_CANCEL_RETURN, cancelReturn);
                    if (!cancelReturn) {
                        sReceiptCancelMap.put(sReceiptNumber, PhoneHmiConstants.CANCEL_POPUP);
                    }
                } catch (RemoteException exception) {
                    TraceLog.exceptionLog(PhoneHmiConstants.TAG, exception);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PopupManager is null");
                sLogUtility.warn(PhoneHmiLogIds.DDPUH_DP_POPUP_MNGR_NULL);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Invalid receipt number");

        }
        TraceLog.exitLog();
    }
}
