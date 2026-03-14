/**
 * @file WifiSoftwareUpdateScheduleConfirmationPopup.java
 * @brief WifiSoftwareUpdateScheduleConfirmationPopup is used to show confirmation popup,
 * SID:Software_Update_Vehicle_Motion_PUXXXX.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Nidheesh Kumar S.V
 */

package com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view;

import android.annotation.SuppressLint;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Point;
import android.util.Log;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.rovfotahmi.R;
import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants;
import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiLogIds;
import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaStringConstants;
import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaUtilities;
import com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.SoftwareUpdateBasePopupHandler;
import com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.SoftwareUpdateData;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter.SoftwareUpdatePopupPresenter;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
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
public class RovSoftwareUpdateScheduleConfirmationPopup extends SoftwareUpdateBasePopupHandler
        implements IDriverDistractionView {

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
     * Instance of LogUtility.
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID);

    /**
     * Boolean value to denote intent status.
     */
    private static boolean sButtonActionStatus = false;

    /**
     * Instance for Picker type
     */
    private static int sPickerType = 0;

    /**
     * Instance for selected time
     */
    private static String sTimeSelected = null;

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
    private static int sConstantDefault = -1;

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
     * @param context : Instance of context.
     * @brief Constructor for SoftwareUpdateIgnitionOffPopup.
     */
    public RovSoftwareUpdateScheduleConfirmationPopup(Context context) {
        super(context);
        mWifiSoftwareUpdateConfirmationPopupReceiver = new WifiSoftwareUpdateConfirmationPopupReceiver();
        mScreenSize = RovFotaUtilities.getScreenSize(mContext);
        registerReceiver();
    }

    /**
     * @param context : Instance of Context.
     * @brief Method used to handle receiving events to ROVFotaService.
     */
    public static void sendBroadcast(Context context) {
        Intent newIntent = new Intent();
        newIntent.addCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION);
        newIntent.setPackage(RovFotaHmiConstants.ROV_FOTA_SERVICE_PACKAGE_NAME);
        newIntent.setAction(RovFotaHmiConstants.ACTION_OTA_UPDATE_RESPONSE);
        newIntent.putExtra(RovFotaHmiConstants.EXTRA_ROV_UPDATE_RESPONSE,
                RovFotaHmiConstants.UPDATE_CANCELED_BY_USER);
        context.sendBroadcast(newIntent);
        sLogUtility.info(RovFotaHmiLogIds.ROV_SW_CONFIRMATION_ACTION_SEND_TO_SERVICE,
                "actiontoservice: " + newIntent.getAction() + " extravalue: " + newIntent.getExtras().getInt(
                        RovFotaHmiConstants.EXTRA_ROV_UPDATE_RESPONSE),
                RovFotaHmiConstants.TAG + "actiontoservice: " + newIntent.getAction() + " extravalue: "
                        + newIntent.getExtras().getInt(RovFotaHmiConstants.EXTRA_ROV_UPDATE_RESPONSE));
    }

    /**
     * @brief Method used for showing Pop-up after dismissing other Pop-up.
     */
    @Override
    public void show(Object data) {
        sDriverDistractionPresenter.addView(this);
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
        if (data != null && mContext != null && data instanceof SoftwareUpdateData) {
            SoftwareUpdateData softwareUpdateData = (SoftwareUpdateData) data;
            @SuppressLint("RemoteViewLayout") RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout
                    .rov_software_update_confirmation_popup);
            String mTextTitle = RovFotaUtilities
                    .getResourceString(mContext, RovFotaStringConstants
                            .SoftwareUpdateRov.POPUP_SOFTWARE_UPDATE_WIFI_SCHEDULE_TITLE);

            // First description text setting in first text view.
            String setFirstDescriptionText = RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov
                            .POPUP_SOFTWARE_UPDATE_WIFI_CONFIRMATION_FIRST_DESCRIPTION_TEXT);
            if (setFirstDescriptionText != null) {
                sTimeSelected = softwareUpdateData.getUpdateDetails();
                if (sTimeSelected != null) {
                    setFirstDescriptionText = String.format(setFirstDescriptionText, sTimeSelected);
                } else {
                    sLogUtility.warn(RovFotaHmiLogIds.ROV_SW_TIME_SELECTED_IS_NULL, "",
                            RovFotaHmiConstants.TAG + " Time from picker is null");
                }
                sPickerType = softwareUpdateData.getmPickerType();
            }
            int mEstimatedTime = softwareUpdateData.getEstimatedTimeValue();
            // Second description text setting in second text view.
            String setSecondDescriptionText = RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov
                            .POPUP_SOFTWARE_UPDATE_WIFI_CONFIRMATION_SECOND_DESCRIPTION_TEXT);
            setSecondDescriptionText = String.format(setSecondDescriptionText, mEstimatedTime);

            String textOkButton = RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov.POPUP_SOFTWARE_UPDATE_WIFI_OK_BUTTON_TEXT);

            views.setTextViewText(R.id.text_software_update, mTextTitle);
            views.setTextViewText(R.id.text_first_description, setFirstDescriptionText);
            views.setTextViewText(R.id.text_second_description, setSecondDescriptionText);
            views.setTextViewText(R.id.button_ok, textOkButton);

            // Click event for schedule update button.
            final Intent okButtonIntent = PopupManager.getInstance().createIntent();
            okButtonIntent.setClass(mContext, WifiSoftwareUpdateConfirmationPopupReceiver.class);
            okButtonIntent.setAction(ACTION_CONFIRMATION_OK);
            mPendingIntentCode++;
            final PendingIntent okButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode, okButtonIntent, PendingIntent.FLAG_UPDATE_CURRENT);

            // Click event for Close button.
            final Intent closeButtonIntent = PopupManager.getInstance().createIntent();
            closeButtonIntent.setClass(mContext, WifiSoftwareUpdateConfirmationPopupReceiver.class);
            closeButtonIntent.setAction(ACTION_CLOSE_BUTTON);
            mPendingIntentCode++;
            final PendingIntent closeButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode, closeButtonIntent, PendingIntent.FLAG_UPDATE_CURRENT);

            views.setOnClickPendingIntent(R.id.linear_layout_image_close, closeButtonPendingIntent);
            views.setOnClickPendingIntent(R.id.button_ok, okButtonPendingIntent);
            int[] buttonIds = new int[]{R.id.button_ok, R.id.linear_layout_image_close};


            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT)
                    .setContent(views)
                    .setUserOperation(true)
                    .setCanceledOnTouchOutside(true);

            reqInfo.setOperationEnabledParts(buttonIds);
            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_SCHEDULE_CONFIRMATION,
                            reqInfo, mWifiSoftwareUpdateConfirmationPopupListener);

            sLogUtility.info(RovFotaHmiLogIds.ROV_SW_CONFIRMATION_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
                    "mPopupReceiptNumber = " + mPopupReceiptNumber);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(okButtonIntent);
            mPopupServicePresenter.registerIntent(intentList, mPopupReceiptNumber);
            sButtonActionStatus = false;
        }

        TraceLog.exitLog();
    }

    /**
     * @return Point : Position of popup display.
     * @brief Method used to set popup display position.
     */
    public Point setDisplayPosition() {
        TraceLog.entryLog();
        int x;
        int y;
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
            x = mContext.getResources().getInteger(R.integer.popup_xpos);
            y = mContext.getResources().getInteger(R.integer.popup_ypos);
        } else {
            x = RovFotaHmiConstants.POPUP_WIDTH;
            y = RovFotaHmiConstants.POPUP_HEIGHT;
        }
        TraceLog.exitLog();
        return new Point(x, y);
    }

    /**
     * @brief Method used to dismiss currently showing popup.
     */
    @Override
    public void dismissPopup() {
        TraceLog.entryLog();
        if (mPopupServicePresenter
                != null) {
            mPopupServicePresenter.dismissPopup(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_SCHEDULE_CONFIRMATION);
        }
        mPopupReceiptNumber = RovFotaHmiConstants.INVALID_RECEIPT_NUMBER;
        TraceLog.exitLog();
    }

    /**
     * @param state : state of DriverDistraction RESTRICTED/NOT_RESTRICTED
     * @brief Method to notify HMI when vehicle starts moving.
     */
    @Override
    public void onVehicleMotionStateChanged(ERestrictionState state) {
        TraceLog.entryLog();
        if (state == ERestrictionState.RESTRICTED && (mDisplayStatus == PopupConstants.DISPLAY_STATUS_REMAIN
                || mDisplayStatus == PopupConstants.DISPLAY_STATUS_SHOW)) {

            sLogUtility.info(RovFotaHmiLogIds.ROVSWSCHEDULE_CONFIRMATION_VEHICLEMOTIONSTATECHANGED,
                    " Driver distraction is enabled",
                    RovFotaHmiConstants.TAG + " Driver distraction is enabled");

            //Do nothing
        } else {
            //Do nothing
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
            sButtonActionStatus = true;
            if (intent != null && intent.getAction() != null) {
                int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
                sLogUtility.info(RovFotaHmiLogIds.ROV_SW_CONFIRMATION_POPUP_RECEIPT_NUMBER,
                        receiptNumber,
                        RovFotaHmiConstants.TAG + " Received receipt number " + receiptNumber);
                sLogUtility.info(RovFotaHmiLogIds.ROV_SW_CONFIRMATION_POPUP_INTENT_RECEIVED,
                        intent.getAction(),
                        RovFotaHmiConstants.TAG + " Intent Received " + intent.getAction());
            } else {
                sLogUtility.info(RovFotaHmiLogIds.ROV_SW_CONFIRMATION_INTENT_IS_NULL,
                        RovFotaHmiConstants.TAG + " Intent Received is null");
            }
            SoftwareUpdatePopupPresenter.getInstance()
                    .dismissPopup(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_SCHEDULE_CONFIRMATION);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief WifiSoftwareUpdateConfirmationPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class WifiSoftwareUpdateConfirmationPopupListener implements ExtPopupNotificationListener {

        /**
         * @param displayStatus : Popup showing status.
         * @param extInfo       : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         * @brief Method used to notify when the state of popup changed.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            int val = (sButtonActionStatus) ? 1 : 0;
            mDisplayStatus = displayStatus;
            sLogUtility.info(RovFotaHmiLogIds.ROV_SW_CONFIRMATION_STATE_CHANGE_PARAM,
                    new Integer[]{displayStatus, extInfo, receiptNumber, val},
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "], "
                            + "val = [" + val + "]");
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE
                    && mPopupReceiptNumber == receiptNumber) {
                // Stop 60 sec timer for user interaction.
                SoftwareUpdatePopupPresenter.getInstance().cancelUserInteractionThread();
                sendBroadCastToSystemService(mContext);

                SoftwareUpdatePopupPresenter.getInstance().removePopupFromMap(
                        RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_SCHEDULE_CONFIRMATION);
                unRegisterReceiver();
            } else if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
                TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "Popup Display changed to SHOW");
                sLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_CONFIRMATION_POPUP_STATUS_CHANGED_TO_SHOW);
                // Start 60 sec timer for user interaction.
                SoftwareUpdatePopupPresenter.getInstance().startUserInteractionThread();
            } else {
                TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG,
                        "RovSoftwareUpdateScheduleConfirmationPopup state change not desired");
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used to send selected date time to system service as a broadcast intent
     * @param context : Instance of Context.
     */
    public static void sendBroadCastToSystemService(Context context) {
        TraceLog.entryLog();
        SoftwareUpdateData.setRovFotaLockStatus(false);
        sLogUtility.info(RovFotaHmiLogIds.ROV_SW_TIME_PICKER_SCHEDULED_SET_ROV_LOCK_FALSE);

        // Sending broadcast to system service with current selected time from picker.
        int scheduledTime = scheduledTimeToMinutes();
        Intent dateTimeIntent = new Intent();
        dateTimeIntent.addCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION);
        dateTimeIntent.setPackage(RovFotaHmiConstants.ROV_FOTA_SERVICE_PACKAGE_NAME);
        dateTimeIntent.setAction(RovFotaHmiConstants.ACTION_OTA_UPDATE_RESPONSE);
        dateTimeIntent.putExtra(RovFotaHmiConstants.EXTRA_ROV_UPDATE_RESPONSE,
                RovFotaHmiConstants.UPDATE_CANCELED_BY_USER);
        dateTimeIntent.putExtra(RovFotaHmiConstants.EXTRA_ROV_UPDATE_SCHEDULE_DATE, scheduledTime);
        context.sendBroadcast(dateTimeIntent);
        sLogUtility.info(RovFotaHmiLogIds.ROV_SW_CONFIRMATION_ACTION_SEND_TO_SERVICE,
                "actiontoservice: " + dateTimeIntent.getAction() + " extravalue: "
                        + dateTimeIntent.getExtras().getInt(RovFotaHmiConstants.EXTRA_ROV_UPDATE_RESPONSE),
                RovFotaHmiConstants.TAG + "actiontoservice: " + dateTimeIntent.getAction() + " extravalue: "
                        + dateTimeIntent.getExtras().getInt(RovFotaHmiConstants.EXTRA_ROV_UPDATE_RESPONSE));
        sLogUtility.info(RovFotaHmiLogIds.ROV_SW_TIME_PICKER_SCHEDULED_TIME, "Scheduled date time "
                + scheduledTime);

        TraceLog.exitLog();
    }

    /**
     * This method is used for converting time selected from time picker to 24 format.
     *
     * @param mTimeToConvert -> Selected time in time picker.
     *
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
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "Time in 24 Format  " + mTime);
            sLogUtility.info(RovFotaHmiLogIds.ROV_SW_TIME_PICKER_TIME_CONVERTED_TO_24_FORMAT,
                    "convertTo24HourFormat " + mTime);
        } catch (ParseException e) {
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG,
                    "Exception occurred while parsing 12hour format date" + e.toString());
        }
        return mTime;
    }


    /**
     * This method will convert time selected from time picker to Calendar object.
     *
     * @return -> Converted to Calendar object.
     */
    private static Calendar convertScheduledTimeToCalender() {
        Date currentDate = new Date();
        TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "TimeSet in UI :  " + sTimeSelected);
        String scheduledDateString = convertTo24HourFormat(sTimeSelected);
        Calendar currentCalendar = Calendar.getInstance();
        currentCalendar.setTime(currentDate);
        TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "currentCalendar YEAR: " + currentCalendar.get(Calendar.YEAR)
                + " MONTH " + currentCalendar.get(Calendar.MONTH) + " DAY " + currentCalendar.get(Calendar.DAY_OF_MONTH)
                + " " + currentCalendar.get(Calendar.HOUR_OF_DAY) + " " + currentCalendar.get(Calendar.MINUTE));
        sLogUtility.info(RovFotaHmiLogIds.ROV_SW_TIME_PICKER_CURRENT_DATE_TIME, "Current date time "
                + currentCalendar.toString());
        sLogUtility.info(RovFotaHmiLogIds.ROV_SW_TIME_PICKER_SCHEDULED_DATE_TIME_ON_SET_BTN_PRESS,
                "Scheduled date time "
                + sTimeSelected);
        Date date;
        Calendar calendar = Calendar.getInstance();
        try {
            SimpleDateFormat format24 = new SimpleDateFormat("HH:mm");
            date = format24.parse(scheduledDateString);
            calendar.setTime(date);
        } catch (ParseException e) {
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG,
                    "Exception occurred while parsing 12hour format date" + e.toString());
        }

        Calendar scheduledCalendar = Calendar.getInstance();
        scheduledCalendar.setTime(currentDate);
        scheduledCalendar.set(Calendar.HOUR_OF_DAY, calendar.get(Calendar.HOUR_OF_DAY));
        scheduledCalendar.set(Calendar.MINUTE, calendar.get(Calendar.MINUTE));

        TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "scheduledCalendar YEAR: "
                + scheduledCalendar.get(Calendar.YEAR) + " MONTH " + scheduledCalendar.get(Calendar.MONTH)
                + " DAY " + scheduledCalendar.get(Calendar.DAY_OF_MONTH)
                + " " + scheduledCalendar.get(Calendar.HOUR_OF_DAY) + " " + scheduledCalendar.get(Calendar.MINUTE));

        if (scheduledCalendar.compareTo(currentCalendar) == sConstantOne) {
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG,
                    "scheduledCalendar is after current date, no need to schedule");
            sLogUtility.info(RovFotaHmiLogIds.ROV_SW_TIME_PICKER_SCHEDULED_TIME_AFTER_CURRENT_NO_NEED_TO_CHANGE,
                    "Scheduled date time " + scheduledCalendar.toString());
        } else if (scheduledCalendar.compareTo(currentCalendar) == sConstantDefault
                || scheduledCalendar.compareTo(currentCalendar) == sConstantZero) {
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG,
                    "scheduledCalendar is before current date, so schedule to next day ");
            scheduledCalendar.add(Calendar.DAY_OF_MONTH, sConstantOne);
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "scheduledCalendar "
                    + scheduledCalendar.getTime().toString());
            sLogUtility.info(RovFotaHmiLogIds.ROV_SW_TIME_PICKER_SCHEDULED_TIME_BEFORE_CURRENT_SO_NEED_TO_CHANGE,
                    "Scheduled date time " + scheduledCalendar.toString());
        } else {
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG,
                    "Scheduled Calendar is not of desired value");
        }
        sLogUtility.info(RovFotaHmiLogIds.ROV_SW_TIME_PICKER_SCHEDULED_DATE_TIME, "Scheduled date time "
                + scheduledCalendar.toString());
        return scheduledCalendar;
    }

    private static int scheduledTimeToMinutes() {
        Date currentDate = new Date();
        Calendar currentCalendar = Calendar.getInstance();
        currentCalendar.setTime(currentDate);

        TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "currentCalendar YEAR: " + currentCalendar.get(Calendar.YEAR)
                + " MONTH " + currentCalendar.get(Calendar.MONTH) + " DAY " + currentCalendar.get(Calendar.DAY_OF_MONTH)
                + " " + currentCalendar.get(Calendar.HOUR_OF_DAY) + " " + currentCalendar.get(Calendar.MINUTE));

        sLogUtility.info(RovFotaHmiLogIds.ROV_SW_TIME_PICKER_CURRENT_DATE_TIME, "Current date time "
                + currentCalendar.toString());
        // Get the represented date in milliseconds
        long millis1 = currentCalendar.getTimeInMillis();
        long millis2 = convertScheduledTimeToCalender().getTimeInMillis();

        sLogUtility.info(RovFotaHmiLogIds.ROV_SW_TIME_IN_MILLIS,
                " Cureent time: " + millis1
                        + " scheduled Time: " + millis2,
                RovFotaHmiConstants.TAG + " Cureent time: " + millis1
                        + " scheduled Time: " + millis2);
        // Calculate difference in milliseconds
        long diff = millis2 - millis1;
        // Calculate difference in minutes
        int mMinutes = (int) (diff / (60 * 1000));
        TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "scheduledmMinutes " + mMinutes);
        return mMinutes;

    }

}