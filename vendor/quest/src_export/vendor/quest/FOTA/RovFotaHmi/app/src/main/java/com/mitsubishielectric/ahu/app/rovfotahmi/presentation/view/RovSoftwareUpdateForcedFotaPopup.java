/**
 * @file WifiSoftwareUpdateForcedFotaPopup.java
 * @brief WifiSoftwareUpdateForcedFotaPopup is used to show schedule update popup,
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
import android.os.Bundle;
import android.util.Log;
import android.util.Pair;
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
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * @brief WifiSoftwareUpdateForcedFotaPopup is used to show software update schedule popup.
 */
public class RovSoftwareUpdateForcedFotaPopup extends SoftwareUpdateBasePopupHandler
        implements IDriverDistractionView {

    /**
     * Constant to denote schedule update button action.
     */
    private static final String ACTION_SCHEDULE_UPDATE = "com.softwareupdate.action.FORCED_SCHEDULE_UPDATE";
    /**
     * Constant to denote popup display timeout.
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 0;
    /**
     * Instance of LogUtility.
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID);
    /**
     * Boolean value to denote intent status.
     */
    private static boolean sButtonActionStatus = false;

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
     * Instance of RovSoftwareUpdateForcedFotaPopupListener.
     */

    private RovSoftwareUpdateForcedFotaPopupListener mRovSoftwareUpdateForcedFotaPopupListener = new
            RovSoftwareUpdateForcedFotaPopupListener();

    /**
     * Instance of mRovSoftwareUpdateForcedFotaPopupReceiver.
     */
    private RovSoftwareUpdateForcedFotaPopupReceiver mRovSoftwareUpdateForcedFotaPopupReceiver;

    /**
     * @param context : Instance of context.
     * @brief Constructor for WifiSoftwareUpdateForcedFotaPopup.
     */
    public RovSoftwareUpdateForcedFotaPopup(Context context) {
        super(context);
        mRovSoftwareUpdateForcedFotaPopupReceiver = new RovSoftwareUpdateForcedFotaPopupReceiver();
        mScreenSize = RovFotaUtilities.getScreenSize(mContext);
        registerReceiver();
    }

    /**
     * @param context : Instance of Context.
     * @brief Method used to handle receiving events to ROVFotaService.
     */
    public static void sendBroadcast(Context context) {
        TraceLog.entryLog();
        Intent newIntent = new Intent();
        newIntent.addCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION);
        newIntent.setPackage(RovFotaHmiConstants.ROV_FOTA_SERVICE_PACKAGE_NAME);
        newIntent.setAction(RovFotaHmiConstants.ACTION_OTA_UPDATE_RESPONSE);
        newIntent.putExtra(RovFotaHmiConstants.EXTRA_ROV_UPDATE_RESPONSE,
                RovFotaHmiConstants.UPDATE_CANCELED_BY_USER);

        sLogUtility.info(RovFotaHmiLogIds.ROV_SW_AVAILABLE_FORCED_POPUP_ACTION_SEND_TO_SERVICE,
                "action to service: " + newIntent.getAction() + " extra value: "
                        + newIntent.getExtras().getInt(RovFotaHmiConstants.EXTRA_ROV_UPDATE_RESPONSE),
                RovFotaHmiConstants.TAG + "action to service: "
                        + newIntent.getAction() + " extra value: " + newIntent.getExtras().getInt(
                        RovFotaHmiConstants.EXTRA_ROV_UPDATE_RESPONSE));

        context.sendBroadcast(newIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check vehicle is in motion or not
     */
    @Override
    public void show(Object data) {
        sDriverDistractionPresenter.addView(this);
        if (SoftwareUpdatePopupPresenter.getInstance().isShowing(
                RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_FORCED)) {
            updatePopup(data);
        } else {
            mPopupServicePresenter.dismissAllPopup();
            showPopup(data);
        }
    }

    /**
     * @brief Method used to update the popup data
     */
    private void updatePopup(Object data) {
        TraceLog.entryLog();
        if (data != null && mContext != null && data instanceof SoftwareUpdateData) {
            SoftwareUpdateData softwareUpdateData = (SoftwareUpdateData) data;

            TraceLog.log(Log.INFO, RovFotaHmiConstants.TAG,
                    " Est. time: " + softwareUpdateData.getEstimatedTimeValue());
            sLogUtility.info(RovFotaHmiLogIds.ROV_SW_UPDATE_FORCED_POPUP_EST_TIME,
                    softwareUpdateData.getEstimatedTimeValue(),
                    RovFotaHmiConstants.TAG + " Est. time: " + softwareUpdateData.getEstimatedTimeValue());
            Bundle strings = new Bundle();
            Pair<String, String> timePair = getEstTimeInHrMin(softwareUpdateData);
            String updateMessage = String.format(RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_UPDATE_AVAILABLE_ESTIMATED_TIME_TEXT),
                    timePair.first, timePair.second);

            strings.putString(String.valueOf(R.id.text_view_message3), updateMessage);

            ExtPopupUpdateInfo updateInfo = new ExtPopupUpdateInfo();
            updateInfo.setDisplayStrings(strings);

            int receiptNumber = mPopupServicePresenter
                    .getReceiptNumber(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_FORCED);
            boolean updateStatus = mPopupServicePresenter.updatePopup(receiptNumber, updateInfo);

            TraceLog.log(Log.INFO, RovFotaHmiConstants.TAG, " updateStatus " + updateStatus);
            sLogUtility.info(RovFotaHmiLogIds.ROV_SW_UPDATE_FORCED_POPUP_UPDATE_STATUS,
                    " updateStatus " + updateStatus);

        } else {
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG,
                    " RovSoftwareUpdateAvailablePopup updatePopup data null");
            sLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    " RovSoftwareUpdateAvailablePopup updatePopup data null",
                    RovFotaHmiConstants.TAG + " RovSoftwareUpdateAvailablePopup updatePopup data null");
        }
        TraceLog.exitLog();
    }

    /**
     * @param updateData : Software update data
     * @return Pair of string value.
     * @breif Method used to get estimated time in min and hour value
     */
    private Pair<String, String> getEstTimeInHrMin(SoftwareUpdateData updateData) {
        int mhr = updateData.getEstimatedTimeValue() / 60;
        int mMin = updateData.getEstimatedTimeValue() % 60;

        String mHour = String.format(Locale.getDefault(), "%02d", mhr);
        String mMinutes = String.format(Locale.getDefault(), "%02d", mMin);
        return new Pair<>(mHour, mMinutes);
    }

    /**
     * @brief Method used to register mSoftwareUpdateIgnitionOffPopupReceiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_SCHEDULE_UPDATE);
        if (mContext != null) {
            mContext.registerReceiver(mRovSoftwareUpdateForcedFotaPopupReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mRovSoftwareUpdateForcedFotaPopupReceiver);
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
                    .rov_softwareupdate_schedule_update_available_popup);
            int brandValue = SoftwareUpdateData.getBrandValue();
            String brandText = RovFotaUtilities.getBrandText(mContext, brandValue);

            Pair<String, String> timePair = getEstTimeInHrMin(softwareUpdateData);

            String mSetTitle = RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_SOFTWARE_UPDATE_TEXT);

            String mTextUpdateMessage1 = String.format(RovFotaUtilities
                    .getResourceString(mContext,
                            RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_SCHEDULE_UPDATE_MSG), brandText);

            String mTextUpdateMessage2 = RovFotaUtilities
                    .getResourceString(mContext,
                            RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_FOTA_DURING_THE_UPDATE_PROCESS_TEXT);
            String mTextUpdateMessage3 = String.format(RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_UPDATE_AVAILABLE_ESTIMATED_TIME_TEXT),
                    timePair.first, timePair.second);

            String mTextScheduleNowButton = RovFotaUtilities
                    .getResourceString(mContext,
                            RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_BUTTON_SCEDULE_UPDATE_TEX);

            views.setTextViewText(R.id.text_view_title, mSetTitle);
            views.setTextViewText(R.id.text_view_message1, mTextUpdateMessage1);
            views.setTextViewText(R.id.text_view_message2, mTextUpdateMessage2);
            views.setTextViewText(R.id.text_view_message3, mTextUpdateMessage3);
            views.setTextViewText(R.id.button_one, mTextScheduleNowButton);

            // Click event for schedule update button.
            final Intent scheduleUpdateButtonIntent = PopupManager.getInstance().createIntent();
            scheduleUpdateButtonIntent.setClass(mContext, RovSoftwareUpdateForcedFotaPopupReceiver.class);
            scheduleUpdateButtonIntent.setAction(ACTION_SCHEDULE_UPDATE);
            mPendingIntentCode++;
            final PendingIntent scheduleUpdatePendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode, scheduleUpdateButtonIntent, PendingIntent.FLAG_UPDATE_CURRENT);

            views.setOnClickPendingIntent(R.id.button_one, scheduleUpdatePendingIntent);

            int[] buttonIds = new int[]{R.id.button_one};
            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT)
                    .setContent(views)
                    .setUserOperation(true)
                    .setCanceledOnTouchOutside(true);


            reqInfo.setOperationEnabledParts(buttonIds);
            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_FORCED,
                            reqInfo, mRovSoftwareUpdateForcedFotaPopupListener);
            sLogUtility.info(RovFotaHmiLogIds.ROV_SW_SCHEDULE_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
                    "mPopupReceiptNumber = " + mPopupReceiptNumber);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(scheduleUpdateButtonIntent);
            mPopupServicePresenter.registerIntent(intentList, mPopupReceiptNumber);
            sButtonActionStatus = false;
            sLogUtility.info(RovFotaHmiLogIds.ROVSWFORCEDFOTAPOPUP_POPUP_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
                    "mPopupReceiptNumber = " + mPopupReceiptNumber);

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
        if (mPopupServicePresenter != null) {
            mPopupServicePresenter.dismissPopup(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_FORCED);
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

            sLogUtility.info(RovFotaHmiLogIds.ROVSWFORCEDFOTAPOPUP_VEHICLEMOTIONSTATECHANGED,
                    " Driver distraction is enabled",
                    RovFotaHmiConstants.TAG + " Driver distraction is enabled");
            //Do nothing
        } else {
            //Do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief RovSoftwareUpdateForcedFotaPopupReceiver is used to handle Schedule Update button event.
     */
    public static class RovSoftwareUpdateForcedFotaPopupReceiver extends BroadcastReceiver {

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
                sLogUtility.info(RovFotaHmiLogIds.ROV_SW_SCHEDULE_POPUP_RECEIPT_NUMBER,
                        receiptNumber,
                        RovFotaHmiConstants.TAG + " Received receipt number " + receiptNumber);
                sLogUtility.info(RovFotaHmiLogIds.ROV_SW_SCHEDULE_INTENT_RECEIVED,
                        intent.getAction(),
                        RovFotaHmiConstants.TAG + " Intent Received " + intent.getAction());
                if (intent.getAction().equals(ACTION_SCHEDULE_UPDATE)) {
                    // Start Time picker activity to show Timer Picker Pop-Up
                    TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG + "ROVTIME show Timer Picker Pop-Up",
                            intent.getAction());
                    Intent newIntent = new Intent(context, TimePickerActivity.class);
                    newIntent.putExtra(RovFotaHmiConstants.POP_UP_SOURCE,
                            RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_FORCED);
                    newIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(newIntent);
                }
            } else {
                sLogUtility.info(RovFotaHmiLogIds.ROV_SW_SCHEDULE_INTENT_IS_NULL,
                        RovFotaHmiConstants.TAG + " Intent Received is null");
            }
            SoftwareUpdatePopupPresenter.getInstance()
                    .dismissPopup(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_FORCED);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief RovSoftwareUpdateForcedFotaPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class RovSoftwareUpdateForcedFotaPopupListener implements ExtPopupNotificationListener {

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
            sLogUtility.info(RovFotaHmiLogIds.ROV_SW_SCHEDULE_STATE_CHANGE_PARAM,
                    new Integer[]{displayStatus, extInfo, receiptNumber, val},
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "], "
                            + "val = [" + val + "]");
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                // Stop 60 sec timer for user interaction.
                SoftwareUpdatePopupPresenter.getInstance().cancelUserInteractionThread();
                if (!sButtonActionStatus) {
                    sendBroadcast(mContext);
                }
                SoftwareUpdatePopupPresenter.getInstance().removePopupFromMap(
                        RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_FORCED);
                unRegisterReceiver();
            } else if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
                TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "Popup Display changed to SHOW");
                sLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_FORCED_POPUP_STATUS_CHANGED_TO_SHOW);
                // Start 60 sec timer for user interaction.
                SoftwareUpdatePopupPresenter.getInstance().startUserInteractionThread();
            } else {
                TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG,
                        "RovSoftwareUpdateForcedFotaPopup state change not desired");
            }
            TraceLog.exitLog();
        }
    }
}
