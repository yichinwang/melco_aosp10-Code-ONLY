/**
 * @file        WifiSoftwareUpdateForcedFotaPopup.java
 * @brief       WifiSoftwareUpdateForcedFotaPopup is used to show schedule update popup,
 *              SID:Software_Update_Forced_Update_Popup_PU0413.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Nidheesh Kumar S.V
 */

package com.mitsubishielectric.ahu.app.fotahmi.presentation.view;

import static com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants.POP_UP_SOURCE;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.view.View;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.fotahmi.R;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiLogIds;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaStringConstants;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaUtilities;
import com.mitsubishielectric.ahu.app.fotahmi.domain.model.SoftwareUpdateBasePopupHandler;
import com.mitsubishielectric.ahu.app.fotahmi.domain.model.SoftwareUpdateData;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.presenter.SoftwareUpdatePopupPresenter;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief WifiSoftwareUpdateForcedFotaPopup is used to show software update schedule popup.
 */
public class WifiSoftwareUpdateForcedFotaPopup extends SoftwareUpdateBasePopupHandler
        implements IDriverDistractionView {

    /**
     * Instance of LogUtility.
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);

    /**
     * Constant to denote schedule update button action.
     */
    private static final String ACTION_SCHEDULE_UPDATE = "com.softwareupdate.action.FORCED_SCHEDULE_UPDATE";


    /**
     * Constant to denote popup display timeout.
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 0;

    /**
     * Boolean value to denote intent status.
     */
    private static boolean sOutsideTouchIntentStatus = false;

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentCode = 0;

    /**
     * Constant to denote popup display status.
     */
    private int mDisplayStatus = -1;

    /**
     * Instance of WifiSoftwareUpdateForcedFotaPopupListener.
     */

    private WifiSoftwareUpdateForcedFotaPopupListener mWifiSoftwareUpdateForcedFotaPopupListener = new
            WifiSoftwareUpdateForcedFotaPopupListener();

    /**
     * Instance of mWifiSoftwareUpdateForcedFotaPopupReceiver.
     */
    private WifiSoftwareUpdateForcedFotaPopupReceiver mWifiSoftwareUpdateForcedFotaPopupReceiver;

    /**
     * @brief Constructor for WifiSoftwareUpdateForcedFotaPopup.
     * @param context : Instance of context.
     */
    public WifiSoftwareUpdateForcedFotaPopup(Context context) {
        super(context);
        mWifiSoftwareUpdateForcedFotaPopupReceiver = new WifiSoftwareUpdateForcedFotaPopupReceiver();
        sDriverDistractionPresenter.addView(this);
        mScreenSize = FotaUtilities.getScreenSize(mContext);
        registerReceiver();
    }

    /**
     * @brief Method used to check vehicle is in motion or not
     */
    @Override
    public void show(Object data) {
        TraceLog.entryLog();
        mPopupServicePresenter.dismissAllPopup();
        if (!SoftwareUpdateData.isFotaLockedState()) {
            SoftwareUpdateData.setFotaLockedState(true);
        }
        showPopup(data);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to register mSoftwareUpdateIgnitionOffPopupReceiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_SCHEDULE_UPDATE);
        if (mContext != null) {
            mContext.registerReceiver(mWifiSoftwareUpdateForcedFotaPopupReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mWifiSoftwareUpdateForcedFotaPopupReceiver);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "SoftwareUpdateIgnitionOffPopUp unRegisterReceiver mContext is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to show popup
     */
    @Override
    public void showPopup(Object data) {
        TraceLog.entryLog();
        try {
            String mTextTitle = FotaUtilities
                    .getResourceString(mContext, FotaStringConstants
                            .SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_SCHEDULE_TITLE);

            // First description text setting in first text view.
            String setFirstDescriptionText = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_SCHEDULE_FIRST_DESCRIPTION);

            // Second description text setting in second text view.
            String setSecondDescriptionText;
            if (SoftwareUpdateData.getEcallValue() == FotaHmiConstants.ECALL_BUTTON_VALUE_ZERO) {
                setSecondDescriptionText = FotaUtilities.getResourceString(mContext,
                        FotaStringConstants.SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_SCHEDULE_SECOND_DESCRIPTION);
            } else {
                setSecondDescriptionText = FotaUtilities.getResourceString(mContext,
                        FotaStringConstants.SoftwareUpdateWifi
                                .POPUP_SOFTWARE_UPDATE_WIFI_SCHEDULE_SECOND_DESCRIPTION_EMEA);
            }

            String textScheduleUpdateButton = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_SCHEDULE_BUTTON_TEXT);

            // Click event for schedule update button.
            final Intent scheduleUpdateButtonIntent = PopupManager.getInstance().createIntent();
            scheduleUpdateButtonIntent.setClass(mContext, WifiSoftwareUpdateForcedFotaPopupReceiver.class);
            scheduleUpdateButtonIntent.setAction(ACTION_SCHEDULE_UPDATE);
            final PendingIntent okButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode++, scheduleUpdateButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            int[] buttonIds;
            RemoteViews views;
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                views = new RemoteViews(mContext.getPackageName(), R.layout.one_button_popup_with_three_message);
                views.setTextViewText(R.id.text_view_title, mTextTitle);
                views.setTextViewText(R.id.button_one, textScheduleUpdateButton);
                views.setTextViewText(R.id.text_view_message, setFirstDescriptionText);
                views.setTextViewText(R.id.text_view_message2, setSecondDescriptionText);
                views.setOnClickPendingIntent(R.id.button_one, okButtonPendingIntent);
                views.setViewVisibility(R.id.image_view_icon_close, View.INVISIBLE);
                buttonIds = new int[]{ R.id.button_one};
            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .wifi_software_update_schedule_popup);
                views.setTextViewText(R.id.button_schedule_update, textScheduleUpdateButton);
                views.setTextViewText(R.id.text_software_update, mTextTitle);
                views.setTextViewText(R.id.text_first_description, setFirstDescriptionText);
                views.setTextViewText(R.id.text_second_description, setSecondDescriptionText);
                views.setOnClickPendingIntent(R.id.button_schedule_update, okButtonPendingIntent);
                buttonIds = new int[]{ R.id.button_schedule_update};
            }

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT)
                    .setContent(views)
                    .setUserOperation(true)
                    .setCanceledOnTouchOutside(true);

            reqInfo.setOperationEnabledParts(buttonIds);
            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_SCHEDULE,
                            reqInfo, mWifiSoftwareUpdateForcedFotaPopupListener);
            sLogUtility.info(FotaHmiLogIds.WIFI_SW_SCHEDULE_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
                    "mPopupReceiptNumber = " + mPopupReceiptNumber);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(scheduleUpdateButtonIntent);
            mPopupServicePresenter.registerIntent(intentList, mPopupReceiptNumber);

            sLogUtility.info(FotaHmiLogIds.WIFISWFORCEDFOTAPOPUP_POPUP_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
                    "mPopupReceiptNumber = " + mPopupReceiptNumber);
        } catch (IllegalArgumentException exception) {
            sLogUtility.error(FotaHmiLogIds.WIFI_SW_SCHEDULE_SHOWPOPUP_EXCEPTION,
                    exception.getMessage(),
                    FotaHmiConstants.TAG + " IllegalArgumentException : " + exception.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to dismiss currently showing popup.
     */
    @Override
    public void dismissPopup() {
        TraceLog.entryLog();
        if (mPopupServicePresenter != null) {
            mPopupServicePresenter.dismissPopup(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_SCHEDULE);
        }
        mPopupReceiptNumber = FotaHmiConstants.INVALID_RECEIPT_NUMBER;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify HMI when vehicle starts moving.
     * @param state : state of DriverDistraction RESTRICTED/NOT_RESTRICTED
     */
    @Override
    public void onVehicleMotionStateChanged(ERestrictionState state) {
        TraceLog.entryLog();
        if (state == ERestrictionState.RESTRICTED && (mDisplayStatus == PopupConstants.DISPLAY_STATUS_REMAIN
                || mDisplayStatus == PopupConstants.DISPLAY_STATUS_SHOW)) {

            sLogUtility.info(FotaHmiLogIds.WIFISWFORCEDFOTAPOPUP_VEHICLEMOTIONSTATECHANGED,
                    " Driver distraction is enabled",
                    FotaHmiConstants.TAG + " Driver distraction is enabled");
            //Do nothing
        } else {
            dismissPopup();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief WifiSoftwareUpdateForcedFotaPopupReceiver is used to handle Schedule Update button event.
     */
    public static class WifiSoftwareUpdateForcedFotaPopupReceiver extends BroadcastReceiver {

        /**
         * @brief Method used to handle receiving events.
         * @param context : Instance of Context.
         * @param intent : Instance of Intent.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null && intent.getAction() != null) {
                int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
                sLogUtility.info(FotaHmiLogIds.WIFI_SW_SCHEDULE_POPUP_RECEIPT_NUMBER,
                        receiptNumber,
                        FotaHmiConstants.TAG + " Received receipt number " + receiptNumber);
                sLogUtility.info(FotaHmiLogIds.WIFI_SW_SCHEDULE_INTENT_RECEIVED,
                        intent.getAction(),
                        FotaHmiConstants.TAG + " Intent Received " + intent.getAction());
                if (intent.getAction().equals(ACTION_SCHEDULE_UPDATE)) {
                    // Start Time picker activity to show Timer Picker Pop-Up
                    Intent newIntent = new Intent(context, TimePickerActivity.class);
                    newIntent.putExtra(POP_UP_SOURCE, FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_SCHEDULE);
                    newIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(newIntent);
                } else {
                    sLogUtility.info(FotaHmiLogIds.WIFI_SW_SCHEDULE_INTENT_IS_NOT_EXPECTED,
                            FotaHmiConstants.TAG + " Intent Received is not for schedule update");
                }
            } else {
                sLogUtility.info(FotaHmiLogIds.WIFI_SW_SCHEDULE_INTENT_IS_NULL,
                        FotaHmiConstants.TAG + " Intent Received is null");
            }
            SoftwareUpdatePopupPresenter.getInstance()
                    .dismissPopup(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_SCHEDULE);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief WifiSoftwareUpdateForcedFotaPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class WifiSoftwareUpdateForcedFotaPopupListener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            mDisplayStatus = displayStatus;
            sLogUtility.info(FotaHmiLogIds.WIFI_SW_SCHEDULE_STATE_CHANGE_PARAM,
                    new Integer[]{displayStatus, extInfo, receiptNumber},
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE
                    && mPopupReceiptNumber == receiptNumber) {
                unRegisterReceiver();
                // Stop 60 sec timer for user interaction.
                SoftwareUpdatePopupPresenter.getInstance().cancelUserInteractionThread();
            } else if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
                sLogUtility.info(FotaHmiLogIds.SW_UPDATE_POPUP_DISPLAY_STATUS_CHANGED_TO_SHOW);
                // Start 60 sec timer for user interaction.
                SoftwareUpdatePopupPresenter.getInstance().startUserInteractionThread();
            }
            TraceLog.exitLog();
        }
    }
}
