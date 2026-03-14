/**
 * @file      FeatureNotSupportDndPopupHandler.java
 * @brief     Popup Handler class for FeatureNotSupportDnd Popup
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu Mannath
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
import android.view.View;
import android.widget.RemoteViews;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupHandlerListener;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupObject;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IProfileDetailsView;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Popup Handler class for FeatureNotSupportDnd Popup.
 */
public class DndFeatureNotSupportPopupHandler extends PopupBaseHandler implements ExtPopupNotificationListener,
        PopupHandlerListener, IProfileDetailsView {

    /**
     * String constant to hold button action OK.
     */
    private static final String ACTION_OK = "com.mitsubishielectric.ahu.app.phone.ok";

    /**
     * String constant to hold button action close.
     */
    private static final String ACTION_CLOSE = "com.mitsubishielectric.ahu.app.phone.close";

    /**
     * Popup ReceiptNumber
     */
    private static int sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * LogUtility Instance
     */
    private  static LogUtility sLogUtility
            = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;


    /**
     * Instance of device data
     */
    private DeviceData mDeviceData;

    /**
     * Variable for checking whether popup is open
     */
    private boolean mIsPopupOpen;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = 0;

    /**
     *  Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * @brief Constructor of FeatureNotSupportDndPopupHandler.
     * @param context : Instance of Context.
     */
    public DndFeatureNotSupportPopupHandler(Context context, @NonNull DeviceData deviceData) {
        super(context);
        TraceLog.entryLog();
        this.mContext = context;
        mScreenSize = PhoneUtilities.getScreenSize(mContext);
        mDeviceData = deviceData;
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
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
        if (mContext != null) {
            RemoteViews views;
            int[] buttonIds;
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screensize is 10.1P");
                views = new RemoteViews(mContext.getPackageName(), R.layout.one_button_popup_with_three_message);
                views.setViewVisibility(R.id.image_view_icon_back, View.INVISIBLE);
                views.setViewVisibility(R.id.text_view_title, View.INVISIBLE);
                views.setViewVisibility(R.id.text_view_message3, View.GONE);
                setRemoteViewButton(
                        PhoneHmiConstants.DndPopupKey.OK_TEXT, R.id.button_one, ACTION_OK, views);
                setRemoteViewButton(
                        PhoneHmiConstants.DndPopupKey.CLOSE_TEXT, R.id.image_view_icon_close, ACTION_CLOSE,
                        views);
                buttonIds = new int[]{R.id.button_one, R.id.image_view_icon_close};
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screensize is not 10.1P");
                views = new RemoteViews(mContext.getPackageName(), R.layout.popup_one_button_full_screen);
                setRemoteViewButton(
                        PhoneHmiConstants.DndPopupKey.OK_TEXT, R.id.btn_ok, ACTION_OK, views);
                setRemoteViewButton(
                        PhoneHmiConstants.DndPopupKey.CLOSE_TEXT, R.id.relative_layout_close, ACTION_CLOSE,
                        views);
                buttonIds = new int[]{R.id.btn_ok, R.id.relative_layout_close};
            }

            setRemoteViewText(views);
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PhoneHmiConstants.DndPopup.PRIORITY)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(PhoneHmiConstants.DndPopup.DISPLAY_TIME)
                    .setContent(views).setUserOperation(true).setCanceledOnTouchOutside(true);


            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            sReceiptNumber = mPopupPresenter.showPopup(new PopupObject(reqInfo,
                    this, this,
                    PhoneHmiConstants.PhonePopupIds.DND_FEATURE_NOT_SUPPORT_POPUP));
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
            sLogUtility.info(PhoneHmiLogIds.DND_POPUP_RECEIPT_NO, sReceiptNumber,
                    "sReceiptNumber = " + sReceiptNumber);
            mDeviceDetailsPresenter.addProfileDeviceView(this);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mContext is null");
            sLogUtility.warn(PhoneHmiLogIds.DFNSPH_SP_MCONTEXT_NULL);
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
        String message;
        List<DeviceData> mDeviceList = mDeviceDetailsPresenter.getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE);
        if (mDeviceList != null && mDeviceList.size() > PhoneHmiConstants.CONST_CONNECTED_DEVICES_ONE
                && mDeviceData != null) {
            if (mDeviceData.getDeviceName() != null) {
                message = String.format(PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                        .DndPopup.MESSAGE_MULTIDEVICE), mDeviceData.getDeviceName());
            } else {
                message = PhoneHmiConstants.STRING_EMPTY;
            }
        } else {
            message = PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.DndPopup.MESSAGE);
        }
        if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            remoteViews.setTextViewText(R.id.text_view_message, message);
            remoteViews.setTextViewText(R.id.text_view_message2, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.DndPopup.SUB_MESSAGE));
            remoteViews.setTextViewText(R.id.button_one, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.DndPopup.OK));
        } else {
            remoteViews.setTextViewText(R.id.txt_message, message);
            remoteViews.setTextViewText(R.id.tv_message, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.DndPopup.SUB_MESSAGE));
            remoteViews.setTextViewText(R.id.btn_ok, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.DndPopup.OK));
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
        onClickIntent.setClass(mContext.getApplicationContext(), DndFeatureNotSupportPopupReceiver.class);
        onClickIntent.setAction(action);
        onClickIntent.putExtra(name, resId);
        final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext, mPendingIntentReqId,
                onClickIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        mPendingIntentReqId++;
        remoteViews.setOnClickPendingIntent(resId, onClickPendingIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief Override method of ExtPopupNotificationListener for get view of list
     * @param position : represents position
     * @param receiptNumber : represents receiptNumber
     * @param resourceId : represents receipt id
     * @return PopupListItemViewInfo : instance of PopupListItemViewInfo
     */
    @Override
    public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int resourceId) {
        return null;
    }

    /**
     * @brief Override method of ExtPopupNotificationListener
     * @param i : represents position i
     * @param i1 : represents position i1
     * @param i2 : represents position i2
     */
    @Override
    public void onSeekBarProgressChanged(int i, int i1, int i2) {
        //Do Nothing
    }

    /**
     * @brief Override method of ExtPopupNotificationListener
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
        sLogUtility.info(PhoneHmiLogIds.DND_POPUP_STATE_CHANGE_PARAM,
                new Integer[]{displayStatus, extInfo, receiptNumber},
                "displayStatus = [" + displayStatus + "], extInfo = ["
                        + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        ConcurrentHashMap<Integer, String> receiptCancelMap =
                mPopupPresenter.getReceiptCancelMapList();
        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
            sReceiptNumber = receiptNumber;
            ConcurrentHashMap<Integer, Integer> popupList = PhoneFragmentPresenter.getInstance().getPopupList();
            popupList.put(PhoneHmiConstants.PhonePopupIds.DND_FEATURE_NOT_SUPPORT_POPUP, sReceiptNumber);
            PhoneFragmentPresenter.getInstance().setPopupList(popupList);
            mIsPopupOpen = true;
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            PhoneFragmentPresenter.getInstance().clearPopupId(
                    PhoneHmiConstants.PhonePopupIds.DND_FEATURE_NOT_SUPPORT_POPUP, sReceiptNumber);
            sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;
            mDeviceDetailsPresenter.removeProfileDeviceView(this);
            sReceiptCancelMap.remove(receiptNumber);
            if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
                receiptCancelMap.remove(receiptNumber);
                mPopupPresenter.setReceiptCancelMapList(receiptCancelMap);
            }

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus : " + displayStatus);
            sLogUtility.info(PhoneHmiLogIds.DND_POPUP_DISPLAY_STATUS, displayStatus,
                    "displayStatus : " + displayStatus);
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
        if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
            try {

                boolean cancelReturn = PopupManager.getInstance().cancel(sReceiptNumber, true);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancelling popup = ["
                        + sReceiptNumber + "]" + "cancel() return value = [" + cancelReturn + "]");
                sLogUtility.info(PhoneHmiLogIds.DND_POPUP_CANCEL_RETURN, cancelReturn,
                        "cancel() return value = [" + cancelReturn + "]");
                if (!cancelReturn) {
                    sReceiptCancelMap.put(sReceiptNumber, PhoneHmiConstants.CANCEL_POPUP);
                }
            } catch (RemoteException exception) {
                TraceLog.exceptionLog("cancel exception", exception);
                sLogUtility.warn(PhoneHmiLogIds.DND_POPUP_EXCEPTION, exception.getMessage(),
                        "cancel exception");
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
            sLogUtility.info(PhoneHmiLogIds.DND_POPUP_CANCEL_POPUP, sReceiptNumber,
                    "sReceiptNumber = " + sReceiptNumber);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Invoked when popup show method is invoked to popup service
     * @param receipt : Receipt number of popup
     */
    @Override
    public void onPopupShowComplete(int receipt) {
        //Do nothing
    }

    /**
     * @brief This method will be invoked when HFP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param hfpStatus : HFP status.
     */
    @Override
    public void onHfpStatusChanged(String deviceId, int hfpStatus) {
        TraceLog.entryLog();
        if (mDeviceData != null) {
            String deviceDataDeviceId =  mDeviceData.getDeviceId();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsPopupOpen : " + mIsPopupOpen
                    + "hfpStatus : " + hfpStatus + "mDeviceData.getDeviceId() : " + deviceDataDeviceId
                    + "deviceId : " + deviceId);
            sLogUtility.info(PhoneHmiLogIds.DND_POPUP_HFP_STATUS, hfpStatus, "hfpStatus : " + hfpStatus);
            sLogUtility.info(PhoneHmiLogIds.DND_POPUP_HFP_STATUS_ID, deviceDataDeviceId,
                    "mDeviceData.getDeviceId() : " + deviceDataDeviceId);

            if (mIsPopupOpen && deviceDataDeviceId != null && deviceDataDeviceId.equals(deviceId)
                    && hfpStatus == PhoneHmiConstants.FUNCTION_STATE_DISCONNECT) {
                try {
                    boolean cancelReturn = PopupManager.getInstance().cancel(sReceiptNumber, true);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancelling popup = ["
                            + sReceiptNumber + "]" + "cancel() return value = [" + cancelReturn + "]");

                    sLogUtility.info(PhoneHmiLogIds.DND_POPUP_CANCEL_POPUP_RETURN, cancelReturn,
                            "cancelling popup = ["
                                    + sReceiptNumber + "]" + "cancel() return value = [" + cancelReturn + "]");
                } catch (RemoteException exception) {
                    TraceLog.exceptionLog("cancel exception", exception);
                    sLogUtility.warn(PhoneHmiLogIds.DND_POPUP_CANCEL_EXCEPTION, exception.getMessage());
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "invalid value");
                sLogUtility.info(PhoneHmiLogIds.DND_POPUP_INVALID_VALUE, "invalid value");
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceData is null");
            sLogUtility.warn(PhoneHmiLogIds.DFNSPH_OHSC_MDVC_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when A2DP connection status change is received.
     * @param status : A2dp status.
     * @param deviceId : Paired device details.
     */
    @Override
    public void onA2dpStatusChanged(String deviceId, int status) {
      //Do nothing
    }

    /**
     * @brief This method will be invoked when AVRCP connection status change is received.
     * @param status : AVRCP status.
     * @param deviceId : Paired device details.
     */
    @Override
    public void onAvrcpStatusChanged(String deviceId, int status) {
        //Do nothing
    }

    /**
     * @brief This method will be invoked when Projection connection status change is received.
     * @param status :  Projection status.
     * @param deviceId :  Paired device details.
     * @param projectionType : Type of Projection.
     */
    @Override
    public void onProjectionStatusChanged(String deviceId, int status, int projectionType) {
        //Do nothing
    }

    /**
     * @brief BroadcastReceiver class for FeatureNotSupport for Popup Dnd settings.
     */
    public static class DndFeatureNotSupportPopupReceiver extends BroadcastReceiver {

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
                sLogUtility.info(PhoneHmiLogIds.DND_POPUP_ON_RECEIVE, intent.getAction(),
                        "intent.action = " + intent.getAction());
                String action = intent.getAction();
                if (action.equals(ACTION_OK) || action.equals(ACTION_CLOSE)) {
                    cancelPopup();
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid action");
                    sLogUtility.info(PhoneHmiLogIds.DND_POPUP_ON_RECEIVE_INVALID, action,
                            "Invalid action");
                }

            }
            TraceLog.exitLog();
        }
    }
}
