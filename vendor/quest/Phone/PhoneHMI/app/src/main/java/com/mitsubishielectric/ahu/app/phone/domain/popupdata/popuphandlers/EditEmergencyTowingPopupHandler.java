/**
 * @file      EditEmergencyTowingPopupHandler.java
 * @brief     Popup Handler class for editing emergency and towing assistance numbers.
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
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IConnectionStatusListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IProfileDetailsView;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Popup Handler class for editing emergency and towing assistance numbers.
 */
public class EditEmergencyTowingPopupHandler extends PopupBaseHandler implements ExtPopupNotificationListener,
        PopupHandlerListener, IConnectionStatusListener, IProfileDetailsView {

    /**
     * String constant to hold button action edit.
     */
    private static final String ACTION_EDIT = "com.mitsubishielectric.ahu.app.phone.edit";

    /**
     * String constant to hold button action reset.
     */
    private static final String ACTION_RESET = "com.mitsubishielectric.ahu.app.phone.reset";

    /**
     * String constant to hold button action close.
     */
    private static final String ACTION_CLOSE = "com.mitsubishielectric.ahu.app.phone.close";

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * Instance of Context.
     */
    private static Context sContext;

    /**
     * Variable to store Device address.
     */
    private static String sDeviceId;

    /**
     * LogUtility Instance
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Variable to store call type.
     */
    private static int sCallType;

    /**
     * Instance of IPhoneBookPresenter.
     */
    private static IPhoneBookPresenter sIPhoneBookPresenter;

    /**
     * variable to store ReceiptNumber.
     */
    private static int sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = 0;

    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**@brief Constructor of EditEmergencyTowingPopupHandler.
     * @param context : Instance of Context.
     * @param callType : call type is emergency/towing.
     * @param deviceId : represents the device id.
     */
    public EditEmergencyTowingPopupHandler(Context context, int callType, String deviceId) {
        super(context);
        TraceLog.entryLog();
        this.sContext = context;
        sIPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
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
        if (sContext != null) {
            RemoteViews views = new RemoteViews(sContext.getPackageName(), R.layout.popup_edit_tow_emergency);
            setRemoteViewText(views);
            setRemoteView(PhoneHmiConstants.EditEmergencyTow.EDIT_TEXT, R.id.layout_edit_number, ACTION_EDIT, views);
            setRemoteView(PhoneHmiConstants.EditEmergencyTow.CLOSE_TEXT,
                    R.id.relative_layout_back, ACTION_CLOSE, views);
            setRemoteView(PhoneHmiConstants.EditEmergencyTow.RESET_TEXT, R.id.layout_reset, ACTION_RESET, views);
            setRemoteView(PhoneHmiConstants.EditEmergencyTow.EDIT_NEXT_TEXT,
                          R.id.relative_layout_ic_next_edit, ACTION_EDIT, views);
            setRemoteView(PhoneHmiConstants.EditEmergencyTow.RESET_NEXT_TEXT,
                          R.id.relative_layout_ic_next_reset, ACTION_RESET, views);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            Bundle bundleText = new Bundle();
            reqInfo.setShowPriority(PhoneHmiConstants.DisableComPopup.PRIORITY).setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(PhoneHmiConstants.DisableComPopup.LIST_SIZE_ZERO).setContent(views)
                    .setUserOperation(true).setCanceledOnTouchOutside(true);

            int[] layoutId = {R.id.layout_reset, R.id.relative_layout_ic_next_reset};
            reqInfo.setOperationEnabledParts(layoutId);

            String defaultNumber = null;
            String updatedNumber = null;
            if (sCallType == PhoneConstants.EMERGENCY_NUMBER_INDEX) {
                defaultNumber = sIPhoneBookPresenter.getDefaultEmergencyNumber();
                updatedNumber = sIPhoneBookPresenter.getUpdatedEmergencyNumber();
            } else {
                defaultNumber = sIPhoneBookPresenter.getDefaultTowingAssistanceNumber();
                updatedNumber = sIPhoneBookPresenter.getUpdatedTowingNumber();
            }


            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "numberType:" + sCallType
                    + ",defaultEmergencyNumber:" + defaultNumber
                    + ",updatedNumber:" + updatedNumber);
            sLogUtility.info(PhoneHmiLogIds.EEPH_SHOW_POPUP_DEFAULT_AND_UPDATED_EMERGENCY_NUMBER,
                    "numberType:" + sCallType  + ",defaultNumber: " + defaultNumber
                            + ",updatedNumber: " + updatedNumber);

            //Reset to default option is greyed out if the emergency is restored to it's standard value.
            if (defaultNumber != null && updatedNumber != null) {
                if (defaultNumber.trim().equals(updatedNumber.trim())) {
                    bundleText.putInt(String.valueOf(R.id.tv_reset), sContext.getResources()
                            .getColor(hmi.common.resources.R.color.color_list_item_disabled_fg_text_color_1));
                    reqInfo.setTextColor(bundleText);
                    views.setImageViewResource(R.id.ic_next_reset,
                            hmi.common.resources.R.drawable.ic_arrow_right_disabled_40);
                    reqInfo.setOperationEnabled(false);
                } else {
                    reqInfo.setOperationEnabled(true);
                }
            }

            if (mPopupPresenter != null) {
                sReceiptNumber = mPopupPresenter.showPopup(new PopupObject(reqInfo, this, this,
                        PhoneHmiConstants.PhonePopupIds.EDIT_EMERGENCY_TOWING_POPUP));
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mPopupPresenter is null");
                sLogUtility.warn(PhoneHmiLogIds.EETPH_SP_MPOPUP_PRSNTR_NULL);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
            sLogUtility.info(PhoneHmiLogIds.EMERGENCY_POPUP_RECEIPT_NO, sReceiptNumber,
                    "sReceiptNumber = " + sReceiptNumber);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mContext is null");
            sLogUtility.warn(PhoneHmiLogIds.EETPH_SP_MCONTEXT_NULL);
        }
        TraceLog.exitLog();
        return sReceiptNumber;
    }

    /**
     * @brief Method for set display position of popup
     */
    public Point setDisplayPosition() {
        Point p = new Point();
        int x = p.x + PhoneHmiConstants.TOWING_POPUP_XVALUE;
        int y = p.y + PhoneHmiConstants.TOWING_POPUP_YVALUE;
        return new Point(x, y);
    }

    /**
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     */
    private void setRemoteViewText(RemoteViews remoteViews) {
        TraceLog.entryLog();
        if (remoteViews != null) {
            //checking type emergency/ towing to set title
            if (sCallType == PhoneConstants.EMERGENCY_NUMBER_INDEX) {
                remoteViews.setTextViewText(R.id.tv_title, PhoneUtilities.getResourceString(sContext,
                        PhoneStringConstants.EditEmergencyTow.EMERGENCY_OPTIONS_TITLE));
            } else {
                remoteViews.setTextViewText(R.id.tv_title, PhoneUtilities.getResourceString(sContext,
                        PhoneStringConstants.EditEmergencyTow.TOWING_OPTIONS_TITLE));
            }
            remoteViews.setTextViewText(R.id.tv_edit_number, PhoneUtilities.getResourceString(sContext,
                    PhoneStringConstants.EditEmergencyTow.MESSAGE_EDIT));
            remoteViews.setTextViewText(R.id.tv_reset, PhoneUtilities.getResourceString(sContext,
                    PhoneStringConstants.EditEmergencyTow.MESSAGE_RESET));
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "remoteViews is null");
            sLogUtility.warn(PhoneHmiLogIds.EETPH_SRVT_REMOTE_VIEWS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to set remote view button
     * @param name : resource name.
     * @param resId : resource id.
     * @param action : Action to be performed.
     * @param remoteViews : Instance of RemoteViews.
     */
    private void setRemoteView(String name, int resId, String action, RemoteViews remoteViews) {
        TraceLog.entryLog();
        final Intent onClickIntent = PopupManager.getInstance().createIntent();
        onClickIntent.setClass(sContext.getApplicationContext(), EditEmergencyTowingPopupHandler
                .EditEmergencyTowingPopupReceiver.class);
        onClickIntent.setAction(action);
        onClickIntent.putExtra(name, resId);
        final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(sContext, mPendingIntentReqId,
                onClickIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        mPendingIntentReqId++;
        remoteViews.setOnClickPendingIntent(resId, onClickPendingIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief Override method of ExtPopupNotificationListener invoked to collect data for list view in popups
     * @param position : position
     * @param receiptNumber : receipt number
     * @param resourceId : resource id
     * @return PopupListItemViewInfo : return PopupListItemViewInfo
     */
    @Override
    public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int resourceId) {
        TraceLog.entryLog();
        //Do nothing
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
        TraceLog.entryLog();
        //Do nothing
        TraceLog.exitLog();
    }

    /**
     * @brief Override method of ExtPopupNotificationListener invoked when popup state changes.
     * @param displayStatus : display status
     * @param extInfo : information
     * @param receiptNumber : receipt Number
     */
    @Override
    public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus = [" + displayStatus + "], extInfo = ["
                + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        sLogUtility.info(PhoneHmiLogIds.EMERGENCY_POPUP_STATE_CHANGE_PARAM,
                new Integer[]{displayStatus, extInfo, receiptNumber},
                "displayStatus = [" + displayStatus + "], extInfo = ["
                        + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        ConcurrentHashMap<Integer, String> receiptCancelMap =
                mPopupPresenter.getReceiptCancelMapList();
        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
            sReceiptNumber = receiptNumber;
            sIPhoneBookPresenter.addConnectionListener(this);
            mDeviceDetailsPresenter.addProfileDeviceView(this);
            ConcurrentHashMap<Integer, Integer> popupList = PhoneFragmentPresenter.getInstance().getPopupList();
            popupList.put(PhoneHmiConstants.PhonePopupIds.EDIT_EMERGENCY_TOWING_POPUP, sReceiptNumber);
            PhoneFragmentPresenter.getInstance().setPopupList(popupList);
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            sIPhoneBookPresenter.removeConnectionListener(this);
            mDeviceDetailsPresenter.removeProfileDeviceView(this);
            sDeviceId = null;
            PhoneFragmentPresenter.getInstance().clearPopupId(
                    PhoneHmiConstants.PhonePopupIds.EDIT_EMERGENCY_TOWING_POPUP, sReceiptNumber);
            sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;
            sReceiptCancelMap.remove(receiptNumber);
            if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
                receiptCancelMap.remove(receiptNumber);
                mPopupPresenter.setReceiptCancelMapList(receiptCancelMap);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneConstants.TAG, "Invalid display status");
            sLogUtility.info(PhoneHmiLogIds.EMERGENCY_POPUP_DISPLAY_STATUS, "Invalid display status");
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
        //Do nothing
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
            sLogUtility.info(PhoneHmiLogIds.EDIT_EMGNCY_TOW_POPUP_CANCELLED_ON_DISCONNECTION);
            EditEmergencyTowingPopupReceiver.handlePopupCancel();
        } else {
            sLogUtility.warn(PhoneHmiLogIds.EDIT_EMGNCY_TOW_POPUP_DEVICE_ID_NULL);
        }
    }


    /**
     * @brief Cancels the popup sent from this class
     */
    private static void cancelPopup() {
        TraceLog.entryLog();
        try {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancelling popup = [" + sReceiptNumber + "]");
            sLogUtility.info(PhoneHmiLogIds.EMERGENCY_POPUP_CANCEL, sReceiptNumber,
                    "cancelling popup = [" + sReceiptNumber + "]");
            boolean cancelReturn = PopupManager.getInstance().cancel(sReceiptNumber, true);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancel() return value = [" + cancelReturn + "]");
            sLogUtility.info(PhoneHmiLogIds.EMERGENCY_POPUP_CANCEL_RETURN, cancelReturn,
                    "cancel() return value = [" + cancelReturn + "]");
            if (!cancelReturn) {
                sReceiptCancelMap.put(sReceiptNumber, PhoneHmiConstants.CANCEL_POPUP);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("cancelPopup RemoteException", exception);
            sLogUtility.warn(PhoneHmiLogIds.EMERGENCY_POPUP_EXCEPTION, exception.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when Hfp connection status change is received.
     * @param deviceId : Paired device details.
     * @param status   : Hfp status.
     */
    @Override
    public void onHfpStatusChanged(String deviceId, int status) {
        //Do nothing
    }

    /**
     * @brief This method will be invoked when A2DP connection status change is received.
     * @param deviceId : Paired device details.
     * @param status   : A2dp status.
     */
    @Override
    public void onA2dpStatusChanged(String deviceId, int status) {
        //Do nothing
    }

    /**
     * @brief This method will be invoked when AVRCP connection status change is received.
     * @param deviceId : Paired device details.
     * @param status   : Avrcp status.
     */
    @Override
    public void onAvrcpStatusChanged(String deviceId, int status) {
        //Do nothing
    }

    /**
     * @brief This method will be invoked when Projection connection status change is received.
     * @param deviceId       :  Paired device details.
     * @param status         :  Projection status.
     * @param projectionType : Type of Projection.
     */
    @Override
    public void onProjectionStatusChanged(String deviceId, int status, int projectionType) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.EDIT_EMERGENCY_PROJECTION_STATUS_CHANGED,
                new Integer[]{status, projectionType});
        //Checking projection status to dismiss the screen
        if (status == PhoneHmiConstants.ProjectionProfile.STATE_CONNECT) {
            EditEmergencyTowingPopupReceiver.handlePopupCancel();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief BroadcastReceiver class for Edit emergency and towing Popup.
     */
    public static class EditEmergencyTowingPopupReceiver extends BroadcastReceiver {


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
                sLogUtility.info(PhoneHmiLogIds.EMERGENCY_POPUP_ON_RECEIVE, intent.getAction(),
                        "intent.action = " + intent.getAction());
                String action = intent.getAction();
                switch (action) {
                    case ACTION_CLOSE:
                        handlePopupCancel();
                        break;
                    case ACTION_EDIT:
                        handleEdit();
                        break;
                    case ACTION_RESET:
                        handleReset();
                        break;
                    default:
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid action : " + action);
                        sLogUtility.info(PhoneHmiLogIds.EMERGENCY_POPUP_ON_RECEIVE_INVALID, action,
                                "Invalid action : " + action);
                        break;
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Invoked when popup is cancelled
         */
        private static void handlePopupCancel() {
            TraceLog.entryLog();
            if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
                cancelPopup();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
                sLogUtility.info(PhoneHmiLogIds.EMERGENCY_POPUP_CANCEL_POPUP, sReceiptNumber,
                        "sReceiptNumber = " + sReceiptNumber);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Invoked when popup is clicked reset to default
         */
        private void handleReset() {
            TraceLog.entryLog();
            if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
                if (sIPhoneBookPresenter != null) {
                    sIPhoneBookPresenter.showResetToDefaultPopup(sContext, sCallType, sDeviceId);
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
                sLogUtility.info(PhoneHmiLogIds.EMERGENCY_POPUP_RESET, sReceiptNumber,
                        "sReceiptNumber = " + sReceiptNumber);

            }
            cancelPopup();
            TraceLog.exitLog();
        }

        /**
         * @brief Invoked when popup is clicked edit number
         */
        private void handleEdit() {
            TraceLog.entryLog();
            if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
                if (sIPhoneBookPresenter != null) {
                    sIPhoneBookPresenter.showDialPadPopup(sContext, sCallType, sDeviceId);
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
                sLogUtility.info(PhoneHmiLogIds.EMERGENCY_POPUP_EDIT, sReceiptNumber,
                        "sReceiptNumber = " + sReceiptNumber);

            }
            cancelPopup();
            TraceLog.exitLog();
        }
    }
}
