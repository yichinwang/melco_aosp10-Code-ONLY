/**
 * @file        WifiSoftwareUpdateScheduleConfirmationPopup.java
 * @brief       WifiSoftwareUpdateScheduleConfirmationPopup is used to show confirmation popup,
 *              SID:Software_Update_Schedule_Confirmation_Popup_PU0412.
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
import android.text.format.DateFormat;
import android.util.Log;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.fotahmi.R;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiLogIds;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaStringConstants;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaUtilities;
import com.mitsubishielectric.ahu.app.fotahmi.domain.model.SoftwareUpdateBasePopupHandler;
import com.mitsubishielectric.ahu.app.fotahmi.domain.model.SoftwareUpdateData;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.presenter.SoftwareUpdatePopupPresenter;
import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;


/**
 * @brief WifiSoftwareUpdateScheduleConfirmationPopup is used to show confirmation after scheduler is set.
 */
public class WifiSoftwareUpdateScheduleConfirmationPopup extends SoftwareUpdateBasePopupHandler
        implements IDriverDistractionView {

    /**
     * Instance of LogUtility.
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);

    /**
     * Instance of MenuBarSupport
     */
    private static MenuBarSupport sMenuBarSupport;

    /**
     * Constant to denote confirmation OK button action.
     */
    private static final String ACTION_CONFIRMATION_OK = "com.softwareupdate.action.CONFIRMATION_OK";

    /**
     * Constant to denote popup display timeout.
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 0;

    /**
     * Constant to denote update popup close button action
     */
    private static final String ACTION_CLOSE_BUTTON = "com.softwareupdate.action.CLOSE_BUTTON";

    /**
     * constant used for time settings
     */
    private static int sConstantOne = 1;

    /**
     * constant used for time settings
     */
    private static int sConstantZero = 0;

    /**
     * constant used for time settings
     */
    private static int sConstantDeafault = -1;

    /**
     * Instance for selected time
     */
    private static String sTimeSelected = null;

    /**
     * Instance for Picker type
     */
    private static int sPickerType = 0;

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
     * Instance of WifiSoftwareUpdateConfirmationPopupListener.
     */
    private WifiSoftwareUpdateConfirmationPopupListener mWifiSoftwareUpdateConfirmationPopupListener = new
            WifiSoftwareUpdateConfirmationPopupListener();

    /**
     * Instance of mWifiSoftwareUpdateSchedulePopupReceiver.
     */
    private WifiSoftwareUpdateConfirmationPopupReceiver mWifiSoftwareUpdateConfirmationPopupReceiver;


    /**
     * @brief Constructor for SoftwareUpdateIgnitionOffPopup.
     * @param context : Instance of context.
     */
    public WifiSoftwareUpdateScheduleConfirmationPopup(Context context) {
        super(context);
        mWifiSoftwareUpdateConfirmationPopupReceiver = new WifiSoftwareUpdateConfirmationPopupReceiver();
        sDriverDistractionPresenter.addView(this);
        mScreenSize = FotaUtilities.getScreenSize(mContext);
        registerReceiver();
    }

    /**
     * @brief Method used for showing Pop-up after dismissing other Pop-up.
     */
    @Override
    public void show(Object data) {
        mPopupServicePresenter.dismissAllPopup();
        showPopup(data);
    }

    /**
     * @brief Method used to register mSoftwareUpdateIgnitionOffPopupReceiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_CONFIRMATION_OK);
        intentFilter.addAction(ACTION_CLOSE_BUTTON);
        if (mContext != null) {
            mContext.registerReceiver(mWifiSoftwareUpdateConfirmationPopupReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mWifiSoftwareUpdateConfirmationPopupReceiver);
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
                    FotaStringConstants.SoftwareUpdateWifi
                            .POPUP_SOFTWARE_UPDATE_WIFI_CONFIRMATION_FIRST_DESCRIPTION_TEXT);
            if (data != null && setFirstDescriptionText != null) {
                SoftwareUpdateData softwareUpdateData = (SoftwareUpdateData) data;
                sTimeSelected = softwareUpdateData.getUpdateDetails();
                TraceLog.log(Log.INFO, FotaHmiConstants.TAG + " Time Selected in Popup: ", sTimeSelected);
                if (sTimeSelected != null) {
                    setFirstDescriptionText = String.format(setFirstDescriptionText, sTimeSelected);
                } else {
                    sLogUtility.warn(FotaHmiLogIds.WIFI_SW_TIME_SELECTED_IS_NULL, "",
                            FotaHmiConstants.TAG + " Time from picker is null");
                }
                TraceLog.log(Log.INFO, FotaHmiConstants.TAG + " Time Selected in Popup after formatting: ",
                        setFirstDescriptionText);
                sPickerType = softwareUpdateData.getmPickerType();
            }

            // Second description text setting in second text view.
            String setSecondDescriptionText = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateWifi
                            .POPUP_SOFTWARE_UPDATE_WIFI_CONFIRMATION_SECOND_DESCRIPTION_TEXT);


            String textOkButton = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_OK_BUTTON_TEXT);

            // Click event for schedule update button.
            final Intent okButtonIntent = PopupManager.getInstance().createIntent();
            okButtonIntent.setClass(mContext, WifiSoftwareUpdateConfirmationPopupReceiver.class);
            okButtonIntent.setAction(ACTION_CONFIRMATION_OK);
            final PendingIntent okButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode++, okButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            // Click event for Close button.
            final Intent closeButtonIntent = PopupManager.getInstance().createIntent();
            closeButtonIntent.setClass(mContext, WifiSoftwareUpdateConfirmationPopupReceiver.class);
            closeButtonIntent.setAction(ACTION_CLOSE_BUTTON);
            final PendingIntent closeButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode++, closeButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            int[] buttonIds;
            RemoteViews views;
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                views = new RemoteViews(mContext.getPackageName(), R.layout.one_button_popup_with_three_message);
                views.setTextViewText(R.id.text_view_title, mTextTitle);
                views.setTextViewText(R.id.text_view_message, setFirstDescriptionText);
                views.setTextViewText(R.id.text_view_message2, setSecondDescriptionText);
                views.setOnClickPendingIntent(R.id.image_view_icon_close, closeButtonPendingIntent);
                views.setTextViewText(R.id.button_one, textOkButton);
                views.setOnClickPendingIntent(R.id.button_one, okButtonPendingIntent);
                buttonIds = new int[]{ R.id.button_one, R.id.image_view_icon_close};

            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .wifi_software_update_confirmation_popup);
                views.setTextViewText(R.id.text_software_update, mTextTitle);
                views.setTextViewText(R.id.text_first_description, setFirstDescriptionText);
                views.setTextViewText(R.id.text_second_description, setSecondDescriptionText);
                views.setTextViewText(R.id.button_ok, textOkButton);
                views.setOnClickPendingIntent(R.id.linear_layout_image_close, closeButtonPendingIntent);
                views.setOnClickPendingIntent(R.id.button_ok, okButtonPendingIntent);
                buttonIds = new int[]{ R.id.button_ok, R.id.linear_layout_image_close};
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
                    .showPopup(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_SCHEDULE_CONFIRMATION,
                            reqInfo, mWifiSoftwareUpdateConfirmationPopupListener);

            sLogUtility.info(FotaHmiLogIds.WIFI_SW_CONFIRMATION_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
                    "mPopupReceiptNumber = " + mPopupReceiptNumber);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(okButtonIntent);
            intentList.add(closeButtonIntent);
            mPopupServicePresenter.registerIntent(intentList, mPopupReceiptNumber);
            sOutsideTouchIntentStatus = false;

        } catch (IllegalArgumentException exception) {
            sLogUtility.error(FotaHmiLogIds.WIFI_SW_CONFIRMATION_SHOWPOPUP_EXCEPTION,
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
            sOutsideTouchIntentStatus = true;
            mPopupServicePresenter.dismissPopup(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_SCHEDULE_CONFIRMATION);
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

            sLogUtility.info(FotaHmiLogIds.WIFISWSCHEDULE_CONFIRMATION_VEHICLEMOTIONSTATECHANGED,
                    " Driver distraction is enabled",
                    FotaHmiConstants.TAG + " Driver distraction is enabled");
            //Do nothing
        } else {
            dismissPopup();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief WifiSoftwareUpdateConfirmationPopupReceiver is used to handle OK button event.
     */
    public static class WifiSoftwareUpdateConfirmationPopupReceiver extends BroadcastReceiver {

        /**
         * @param context : Instance of Context.
         * @param intent  : Instance of Intent.
         * @brief Method used to handle receiving events.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null && intent.getAction() != null) {
                sOutsideTouchIntentStatus = true;
                int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
                sLogUtility.info(FotaHmiLogIds.WIFI_SW_CONFIRMATION_POPUP_RECEIPT_NUMBER,
                        receiptNumber,
                        FotaHmiConstants.TAG + " Received receipt number " + receiptNumber);
                sLogUtility.info(FotaHmiLogIds.WIFI_SW_CONFIRMATION_POPUP_INTENT_RECEIVED,
                        intent.getAction(),
                        FotaHmiConstants.TAG + " Intent Received " + intent.getAction());
                if (intent.getAction().equals(ACTION_CONFIRMATION_OK)) {
                    // Dismiss Confirmation Pop-up while pressing OK button
                    sLogUtility.info(FotaHmiLogIds.WIFI_SW_TIME_PICKER,
                            "sendBroadCastToSystemService ", FotaHmiConstants.TAG);
                    // Sending broadcast to system service with current selected time from picker.
                    sendBroadCastToSystemService(context);
                    SoftwareUpdateData.setFotaLockedState(false);
                } else if (intent.getAction().equals(ACTION_CLOSE_BUTTON)) {
                    // Start Time picker activity to show Timer Picker Pop-Up
                    Intent newIntent = new Intent(context, TimePickerActivity.class);
                    newIntent.putExtra(POP_UP_SOURCE, sPickerType);
                    newIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(newIntent);
                } else {
                    sLogUtility.info(FotaHmiLogIds.WIFI_SW_CONFIRMATION_INTENT_IS_NOT_EXPECTED,
                            FotaHmiConstants.TAG + " Intent Received is not for confirmation ok button event");
                }
            } else {
                sLogUtility.info(FotaHmiLogIds.WIFI_SW_CONFIRMATION_INTENT_IS_NULL,
                        FotaHmiConstants.TAG + " Intent Received is null");
            }
            SoftwareUpdatePopupPresenter.getInstance()
                    .dismissPopup(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_SCHEDULE_CONFIRMATION);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief WifiSoftwareUpdateConfirmationPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class WifiSoftwareUpdateConfirmationPopupListener implements ExtPopupNotificationListener {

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
            sLogUtility.info(FotaHmiLogIds.WIFI_SW_CONFIRMATION_STATE_CHANGE_PARAM,
                    new Integer[]{displayStatus, extInfo, receiptNumber},
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE
                    && mPopupReceiptNumber == receiptNumber) {
                unRegisterReceiver();
                // Stop 60 sec timer for user interaction.
                SoftwareUpdatePopupPresenter.getInstance().cancelUserInteractionThread();

                if (!sOutsideTouchIntentStatus) {
                    Intent newIntent = new Intent();
                    newIntent.setAction(Const.ACTION_OTA_OPERATION_SUSPENDED);
                    newIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
                    mContext.sendBroadcast(newIntent);
                    sLogUtility.info(FotaHmiLogIds.WIFI_SW_SENDING_SUSPENDED_FROM_CONFIRMATION_POPUP,
                            "OPERATION_SUSPENDED Intent from Confirmation Popup",
                            FotaHmiConstants.TAG + " OPERATION_SUSPENDED Intent from Confirmation Popup");
                } else {
                    // Do Nothing
                }
            } else if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
                sLogUtility.info(FotaHmiLogIds.SW_UPDATE_POPUP_DISPLAY_STATUS_CHANGED_TO_SHOW);
                // Start 60 sec timer for user interaction.
                SoftwareUpdatePopupPresenter.getInstance().startUserInteractionThread();
            }
            TraceLog.exitLog();
        }
    }



    /**
     * This method is used for converting time selected from time picker to 24 format.
     * @param mTimeToConvert -> Selected time in time picker.
     * @return -> Time converted to 24 format.
     */
    private static String convertTo24HourFormat(String mTimeToConvert) {
        SimpleDateFormat format24 = new SimpleDateFormat("HH:mm");
        SimpleDateFormat format12 = new SimpleDateFormat("hh:mm a");
        String mTime = null;
        Date date;
        try {
            date = format12.parse(mTimeToConvert);
            mTime = format24.format(date);
            sLogUtility.info(FotaHmiLogIds.WIFI_SW_TIME_PICKER_TIME_CONVERTED_TO_24_FORMAT,
                    "convertTo24HourFormat " + mTime);
        } catch (ParseException e) {
            TraceLog.log(Log.WARN, FotaHmiConstants.TAG,
                    "Exception occurred while parsing 12hour format date" + e.toString());
        }
        return mTime;
    }

    /**
     * This method will convert time selected from time picker to Calendar object.
     *
     * @return -> Converted to Calendar object.
     */
    private static Calendar convertScheduledTimeToCalender(Context context) {
        String mTimeSet = sTimeSelected;
        String scheduledDateString;
        Date currentDate = new Date();
        boolean mIs24HourFormat = DateFormat.is24HourFormat(context);
        if (!mIs24HourFormat) {
            scheduledDateString = convertTo24HourFormat(mTimeSet);
        } else {
            scheduledDateString = mTimeSet;
        }
        Calendar currentCalendar = Calendar.getInstance();
        currentCalendar.setTime(currentDate);
        sLogUtility.info(FotaHmiLogIds.WIFI_SW_TIME_PICKER_CURRENT_DATE_TIME, "Current date time "
                + currentCalendar.toString());
        sLogUtility.info(FotaHmiLogIds.WIFI_SW_TIME_PICKER_SCHEDULED_DATE_TIME_ON_SET_BTN_PRESS, "Scheduled date time "
                + mTimeSet);
        Date date = null;
        Calendar calendar = Calendar.getInstance();
        try {
            SimpleDateFormat format24 = new SimpleDateFormat("HH:mm");
            date = format24.parse(scheduledDateString);
            calendar.setTime(date);
        } catch (ParseException e) {
            TraceLog.log(Log.WARN, FotaHmiConstants.TAG,
                    "Exception occurred while parsing 12hour format date" + e.toString());
        }

        Calendar scheduledCalendar = Calendar.getInstance();
        scheduledCalendar.setTime(currentDate);
        scheduledCalendar.set(Calendar.HOUR_OF_DAY, calendar.get(Calendar.HOUR_OF_DAY));
        scheduledCalendar.set(Calendar.MINUTE, calendar.get(Calendar.MINUTE));

        TraceLog.log(Log.WARN, FotaHmiConstants.TAG, "scheduledCalendar YEAR: "
                + scheduledCalendar.get(Calendar.YEAR) + " MONTH " + scheduledCalendar.get(Calendar.MONTH)
                + " DAY " + scheduledCalendar.get(Calendar.DAY_OF_MONTH)
                + " " + scheduledCalendar.get(Calendar.HOUR_OF_DAY) + " " + scheduledCalendar.get(Calendar.MINUTE));

        if (scheduledCalendar.compareTo(currentCalendar) == sConstantOne) {
            sLogUtility.info(FotaHmiLogIds.WIFI_SW_TIME_PICKER_SCHEDULED_TIME_AFTER_CURRENT_NO_NEED_TO_CHANGE,
                    "Scheduled date time " + scheduledCalendar.toString());
        } else if (scheduledCalendar.compareTo(currentCalendar) == sConstantDeafault
                || scheduledCalendar.compareTo(currentCalendar) == sConstantZero) {
            scheduledCalendar.add(Calendar.DAY_OF_MONTH, sConstantOne);
            sLogUtility.info(FotaHmiLogIds.WIFI_SW_TIME_PICKER_SCHEDULED_TIME_BEFORE_CURRENT_SO_NEED_TO_CHANGE,
                    "Scheduled date time " + scheduledCalendar.toString());
        } else {
            TraceLog.log(Log.INFO, CommonControlConstants.TAG,
                    "convertScheduledTimeToCalender else case called");
        }
        sLogUtility.info(FotaHmiLogIds.WIFI_SW_TIME_PICKER_SCHEDULED_DATE_TIME, "Scheduled date time "
                + scheduledCalendar.toString());
        return scheduledCalendar;
    }

    /**
     * This method will send selected date time to system service as a broadcast intent
     * and also send broadcast for showing Confirmation Pop-up.
     */
    public static void sendBroadCastToSystemService(Context context) {
        TraceLog.entryLog();
        Calendar calendar = convertScheduledTimeToCalender(context);
        Intent dateTimeIntent = new Intent();
        dateTimeIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
        dateTimeIntent.setAction(Const.ACTION_OTA_UPDATE_RESPONSE);
        dateTimeIntent.putExtra(Const.EXTRA_OTA_UPDATE_RESPONSE, Const.RESCHEDULED_BY_USER);
        dateTimeIntent.putExtra(Const.EXTRA_OTA_UPDATE_SCHEDULED_DATE, calendar);
        context.sendBroadcast(dateTimeIntent);
        TraceLog.exitLog();
    }
}
