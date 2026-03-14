/**
 * @file      ResetToDefaultEmergencyTowPopupHandler.java
 * @brief     Popup Handler class for resetting favorite number
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Aju P
 */

package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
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
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IConnectionStatusListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Popup Handler class for resetting favorite to default.
 */
public class ResetToDefaultEmergencyTowPopupHandler extends PopupBaseHandler implements ExtPopupNotificationListener,
        PopupHandlerListener, IConnectionStatusListener {

    /**
     * String constant to hold button action Yes.
     */
    private static final String ACTION_YES = "com.mitsubishielectric.ahu.app.phone.yes";

    /**
     * String constant to hold button action No.
     */
    private static final String ACTION_CANCEL = "com.mitsubishielectric.ahu.app.phone.cancel";

    /**
     * String constant to hold button action close.
     */
    private static final String ACTION_CLOSE = "com.mitsubishielectric.ahu.app.phone.close";

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * LogUtility Instance
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * variable to store ReceiptNumber.
     */
    private static int sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;

    /**
     * Variable to store call type.
     */
    private static int sCallType;

    /**
     * Variable to store Device address.
     */
    private static String sDeviceId;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Instance of ExtPopupNotificationListener
     */
    private ExtPopupNotificationListener mExtPopupNotificationListener;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = 0;

    /**
     * Instance of IPhoneBookPresenter.
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;


    /**
     * @brief Constructor of ResetToDefaultEmergencyTowPopupHandler.
     * @param context : Instance of Context.
     * @param callType : callType emergency/tow.
     */
    public ResetToDefaultEmergencyTowPopupHandler(Context context, int callType, String deviceId) {
        super(context);
        TraceLog.entryLog();
        this.mContext = context;
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mScreenSize = PhoneUtilities.getScreenSize(mContext);
        sCallType = callType;
        sDeviceId = deviceId;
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
                views = new RemoteViews(mContext.getPackageName(), R.layout.two_button_popup_with_one_message);
                setRemoteViewButton(PhoneHmiConstants.ResetToDefFavorite.YES_TEXT,
                        R.id.button_one, ACTION_YES, views);
                setRemoteViewButton(PhoneHmiConstants.ResetToDefFavorite.CANCEL_TEXT,
                        R.id.button_two, ACTION_CANCEL, views);
                setRemoteViewButton(PhoneHmiConstants.ResetToDefFavorite.CLOSE_TEXT,
                        R.id.image_view_icon_close, ACTION_CLOSE, views);
                buttonIds = new int[]{R.id.button_one, R.id.button_two, R.id.image_view_icon_close};
            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout.popup_two_button_with_title);
                setRemoteViewButton(
                        PhoneHmiConstants.ResetToDefFavorite.YES_TEXT, R.id.btn_yes, ACTION_YES, views);
                setRemoteViewButton(PhoneHmiConstants.ResetToDefFavorite.CANCEL_TEXT,
                        R.id.btn_cancel, ACTION_CANCEL, views);
                setRemoteViewButton(PhoneHmiConstants.ResetToDefFavorite.CLOSE_TEXT,
                        R.id.relative_layout_close, ACTION_CLOSE, views);
                buttonIds = new int[]{R.id.btn_yes, R.id.btn_cancel, R.id.relative_layout_close};
            }
            setRemoteViewText(views);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PhoneHmiConstants.DisableComPopup.PRIORITY).setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(PhoneHmiConstants.DisableComPopup.LIST_SIZE_ZERO).setContent(views)
                    .setUserOperation(true).setCanceledOnTouchOutside(true);

            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            if (mPopupPresenter != null) {
                sReceiptNumber = mPopupPresenter.showPopup(new PopupObject(reqInfo, this, this,
                        PhoneHmiConstants.PhonePopupIds.RESET_TO_DEFAULT_EMERGENCY_TOW_POPUP));
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mPopupPresenter is null");
                sLogUtility.warn(PhoneHmiLogIds.RTDETPH_SP_MPOPUP_PRSNTR_NULL);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
            sLogUtility.info(PhoneHmiLogIds.RESET_POPUP_RECEIPT_NO, sReceiptNumber,
                    "sReceiptNumber = " + sReceiptNumber);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mContext is null");
            sLogUtility.warn(PhoneHmiLogIds.RTDETPH_SP_MCONTEXT_NULL);
        }
        TraceLog.exitLog();
        return sReceiptNumber;
    }

    /**
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     */
    private void setRemoteViewText(RemoteViews remoteViews) {
        TraceLog.entryLog();
        if (remoteViews != null) {
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                remoteViews.setTextViewText(R.id.text_view_title, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.ResetToDefFavorite.TITLE));
                remoteViews.setTextViewText(R.id.text_view_message1, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.ResetToDefFavorite.MESSAGE));
                remoteViews.setTextViewText(R.id.button_one, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.ResetToDefFavorite.YES));
                remoteViews.setTextViewText(R.id.button_two, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.ResetToDefFavorite.CANCEL));
            } else {
                remoteViews.setTextViewText(R.id.tv_title, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.ResetToDefFavorite.TITLE));
                remoteViews.setTextViewText(R.id.tv_message, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.ResetToDefFavorite.MESSAGE));
                remoteViews.setTextViewText(R.id.btn_yes, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.ResetToDefFavorite.YES));
                remoteViews.setTextViewText(R.id.btn_cancel, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.ResetToDefFavorite.CANCEL));
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "remoteViews is null");
            sLogUtility.warn(PhoneHmiLogIds.RTDETPH_SRVT_REMOTE_VIEWS_NULL);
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
        onClickIntent.setClass(mContext.getApplicationContext(), ResetToDefaultEmergencyTowPopupHandler
                .ResetToDefaultEmergencyTowPopupReceiver.class);
        onClickIntent.setAction(action);
        onClickIntent.putExtra(name, resId);
        final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext, mPendingIntentReqId,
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
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "position = [" + position + "], sReceiptNumber = ["
                + receiptNumber + "], resourceId = [" + resourceId + "]");
        sLogUtility.info(PhoneHmiLogIds.RESET_POPUP_LISTVIEW_GETVIEW,
                new Integer[]{position, receiptNumber, resourceId},
                "position = [" + position + "], sReceiptNumber = ["
                        + receiptNumber + "], resourceId = [" + resourceId + "]");
        TraceLog.exitLog();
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
       // Do nothing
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
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus = [" + displayStatus + "], extInfo = ["
                + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        sLogUtility.info(PhoneHmiLogIds.RESET_POPUP_STATE_CHANGE_PARAM,
                new Integer[]{displayStatus, extInfo, receiptNumber},
                "displayStatus = [" + displayStatus + "], extInfo = ["
                        + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        ConcurrentHashMap<Integer, String> receiptCancelMap =
                mPopupPresenter.getReceiptCancelMapList();
        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
            sReceiptNumber = receiptNumber;
            mPhoneBookPresenter.addConnectionListener(this);
            ConcurrentHashMap<Integer, Integer> popupList = PhoneFragmentPresenter.getInstance().getPopupList();
            popupList.put(PhoneHmiConstants.PhonePopupIds.RESET_TO_DEFAULT_EMERGENCY_TOW_POPUP, sReceiptNumber);
            PhoneFragmentPresenter.getInstance().setPopupList(popupList);
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            mPhoneBookPresenter.removeConnectionListener(this);
            PhoneFragmentPresenter.getInstance().clearPopupId(
                    PhoneHmiConstants.PhonePopupIds.RESET_TO_DEFAULT_EMERGENCY_TOW_POPUP, sReceiptNumber);
            sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;
            sReceiptCancelMap.remove(receiptNumber);
            if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
                receiptCancelMap.remove(receiptNumber);
                mPopupPresenter.setReceiptCancelMapList(receiptCancelMap);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneConstants.TAG, "Invalid display status");
            sLogUtility.info(PhoneHmiLogIds.RESET_POPUP_INVALID_ID, displayStatus, "Invalid display status");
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
     * @brief Invoked when popup show method is invoked to popup service
     * @param receipt : Receipt number of popup
     */
    @Override
    public void onPopupShowComplete(int receipt) {
        TraceLog.entryLog();
        //Do Nothing
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when HFP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param hfpStatus : HFP status.
     */
    @Override
    public void onHfpConnectionStatusChanged(@NonNull String deviceId, @NonNull int hfpStatus) {
        if (sDeviceId != null
                && deviceId.equals(sDeviceId)
                && hfpStatus == BluetoothProfile.STATE_DISCONNECTED) {
            cancelPopup();
            sLogUtility.info(PhoneHmiLogIds.RESET_POPUP_CANCEL_ON_DISCONNECTION);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.RESET_TO_DEFAULT_POPUP_DEVICE_ID_NULL);
        }
    }

    /**
     * @brief Method to cancel popup.
     */
    private static void cancelPopup() {
        TraceLog.entryLog();
        if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
            if (PopupManager.getInstance() != null) {
                try {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancelling popup = [" + sReceiptNumber + "]");
                    sLogUtility.info(PhoneHmiLogIds.RESET_POPUP_CANCEL_POPUP, sReceiptNumber,
                            "cancelling popup = [" + sReceiptNumber + "]");
                    boolean cancelReturn = PopupManager.getInstance().cancel(sReceiptNumber, true);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancel() return value = [" + cancelReturn + "]");
                    sLogUtility.info(PhoneHmiLogIds.RESET_POPUP_CANCEL_RETURN, cancelReturn,
                            "cancel() return value = [" + cancelReturn + "]");
                    if (!cancelReturn) {
                        sReceiptCancelMap.put(sReceiptNumber, PhoneHmiConstants.CANCEL_POPUP);
                    }
                } catch (RemoteException exception) {
                    TraceLog.exceptionLog("cancelPopup:RemoteException", exception);
                    sLogUtility.warn(PhoneHmiLogIds.RESET_POPUP_EXCEPTION, exception.getMessage(),
                            " " + exception);
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "PopupManager is null");
                sLogUtility.warn(PhoneHmiLogIds.RTDETPH_CP_POPUP_MNGR_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
            sLogUtility.info(PhoneHmiLogIds.RESET_POPUP_INVALID_RECEIPT, sReceiptNumber,
                    "sReceiptNumber = " + sReceiptNumber);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief BroadcastReceiver class for Reset to default Popup.
     */
    public static class ResetToDefaultEmergencyTowPopupReceiver extends BroadcastReceiver {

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
                sLogUtility.info(PhoneHmiLogIds.RESET_POPUP_ON_RECEIVE, intent.getAction(),
                        "intent.action = " + intent.getAction());
                String action = intent.getAction();
                switch (action) {
                    case ACTION_CANCEL:
                    case ACTION_CLOSE:
                        cancelPopup();
                        break;
                    case ACTION_YES:
                        handleClickYes();
                        break;
                    default:
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid action : " + action);
                        sLogUtility.info(PhoneHmiLogIds.RESET_POPUP_ON_RECEIVE_INVALID, action,
                                "Invalid action : " + action);
                        break;
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Invoked when popup is clicked yes
         */
        private void handleClickYes() {
            TraceLog.entryLog();
            if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
                IPhoneBookPresenter phoneBookPresenter = PhoneBookPresenter.getInstance();
                phoneBookPresenter.resetEmergencyNumber(sCallType);
                cancelPopup();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
                sLogUtility.warn(PhoneHmiLogIds.RESET_POPUP_RECEIPT_INVALID, sReceiptNumber,
                        "sReceiptNumber = " + sReceiptNumber);
            }
            TraceLog.exitLog();
        }
    }
}