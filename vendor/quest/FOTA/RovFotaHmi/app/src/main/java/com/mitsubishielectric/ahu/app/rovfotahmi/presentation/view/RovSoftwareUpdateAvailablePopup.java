/**
 * @file RovSoftwareUpdateAvailablePopup.java
 * @brief RovSoftwareUpdateAvailablePopup is used to show wifi software update
 * available popup, SID:Software_Update_PU0304.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Krishnendhu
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
import android.os.IBinder;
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
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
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
 * @brief RovSoftwareUpdateAvailablePopup is used to show software update available popup.
 */
public class RovSoftwareUpdateAvailablePopup extends SoftwareUpdateBasePopupHandler implements IDriverDistractionView {

    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 0;

    /**
     * Constant to denote update popup update now button action
     */
    private static final String ACTION_UPDATE_NOW = "com.softwareupdate.action.UPDATE_NOW";

    /**
     * Constant to denote update popup schedule update button action
     */
    private static final String ACTION_SCHEDULE_UPDATE = "com.softwareupdate.action.SCHEDULE_UPDATE";

    /**
     * Instance of LogUtility
     */
    private static final LogUtility LOGUTILITY = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID);

    /**
     * Boolean value to denote intent status.
     */
    private static boolean sButtonActionStatus = false;

    /**
     * Instance of device screen size
     */
    private final int mScreenSize;

    /**
     * Constant to denote popup display status.
     */
    private int mDisplayStatus = -1;

    /**
     * Instance of RovSoftwareUpdateUpdateAvailablePopupListener.
     */
    private RovSoftwareUpdateUpdateAvailablePopupListener mRovSoftwareUpdateUpdateAvailablePopupListener = new
            RovSoftwareUpdateUpdateAvailablePopupListener();

    /**
     * Instance of RovSoftwareUpdateAvailablePopupReceiver.
     */
    private RovSoftwareUpdateAvailablePopupReceiver mRovSoftwareUpdateAvailablePopupReceiver;

    /**
     * @param context : Instance of context.
     * @brief Constructor for RovSoftwareUpdateAvailablePopup.
     */
    public RovSoftwareUpdateAvailablePopup(Context context) {
        super(context);
        mRovSoftwareUpdateAvailablePopupReceiver = new RovSoftwareUpdateAvailablePopupReceiver();
        mScreenSize = RovFotaUtilities.getScreenSize(mContext);
        registerReceiver();
    }

    /**
     * @brief Method used to register mSoftwareUpdateAvailablePopupReceiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_UPDATE_NOW);
        intentFilter.addAction(ACTION_SCHEDULE_UPDATE);
        connectToAudioModeBinder();
        if (mContext != null) {
            mContext.registerReceiver(mRovSoftwareUpdateAvailablePopupReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mRovSoftwareUpdateAvailablePopupReceiver);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check vehicle is in motion or not
     */
    @Override
    public void show(Object data) {
        TraceLog.entryLog();
        sDriverDistractionPresenter.addView(this);
        int driverDistractionStatus = sDriverDistractionPresenter.getDriverDistractionStatus();
        LOGUTILITY.info(RovFotaHmiLogIds.ROVSWAVAILABLEPOPUP_DDSTATUS,
                driverDistractionStatus,
                RovFotaHmiConstants.TAG + " DriverDistractionStatus : " + driverDistractionStatus);
        if (SoftwareUpdatePopupPresenter.getInstance().isShowing(
                RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_AVAILABLE)) {
            updatePopup(data);
        } else {
            mPopupServicePresenter.dismissAllPopup();
            showPopup(data);
        }
        TraceLog.exitLog();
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
            LOGUTILITY.info(RovFotaHmiLogIds.ROV_SW_UPDATE_AVAILABLE_POPUP_EST_TIME,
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
                    .getReceiptNumber(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_AVAILABLE);
            boolean updateStatus = mPopupServicePresenter.updatePopup(receiptNumber, updateInfo);

            TraceLog.log(Log.INFO, RovFotaHmiConstants.TAG, " updateStatus " + updateStatus);
            LOGUTILITY.info(RovFotaHmiLogIds.ROV_SW_UPDATE_AVAILABLE_POPUP_UPDATE_STATUS,
                    " updateStatus " + updateStatus);

        } else {
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG,
                    " RovSoftwareUpdateAvailablePopup updatePopup data null");
            LOGUTILITY.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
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
     * @brief Method used to show popup
     */
    @Override
    public void showPopup(Object data) {
        TraceLog.entryLog();
        if (data != null && mContext != null && data instanceof SoftwareUpdateData) {
            SoftwareUpdateData softwareUpdateData = (SoftwareUpdateData) data;
            @SuppressLint("RemoteViewLayout") RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout
                    .rov_softwareupdate_update_available_popup);
            int brandValue = SoftwareUpdateData.getBrandValue();
            String brandText = RovFotaUtilities.getBrandText(mContext, brandValue);
            LOGUTILITY.info(RovFotaHmiLogIds.ROVSWAVAILABLEPOPUP_BRAND_TEXT,
                    "brandText " + brandText,
                    " mbrandText " + brandText);
            Pair<String, String> timePair = getEstTimeInHrMin(softwareUpdateData);
            String mSetTitle = RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_SOFTWARE_UPDATE_TEXT);
            String mTextUpdateMessage1 = String.format(RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_NEW_SOFTWARE_AND_FEATURE_AVAILABLE_TEXT),
                    brandText);
            String mTextUpdateMessage2 = RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_FOTA_DURING_THE_UPDATE_PROCESS_TEXT);
            String mTextUpdateMessage3 = String.format(RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_UPDATE_AVAILABLE_ESTIMATED_TIME_TEXT),
                    timePair.first, timePair.second);
            String mTextUpdateNowButton = RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_BUTTON_UPDATE_NOW_TEX);
            String mTextScheduleNowButton = RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_BUTTON_SCEDULE_UPDATE_TEX);

            views.setTextViewText(R.id.text_view_title, mSetTitle);
            views.setTextViewText(R.id.text_view_message1, mTextUpdateMessage1);
            views.setTextViewText(R.id.text_view_message2, mTextUpdateMessage2);
            views.setTextViewText(R.id.text_view_message3, mTextUpdateMessage3);
            views.setTextViewText(R.id.button_one, mTextUpdateNowButton);
            views.setTextViewText(R.id.button_two, mTextScheduleNowButton);

            // Click event for updateNow button.
            final Intent updateNowIntent = PopupManager.getInstance().createIntent();
            updateNowIntent.setClass(mContext, RovSoftwareUpdateAvailablePopupReceiver.class);
            updateNowIntent.setAction(ACTION_UPDATE_NOW);
            final PendingIntent updateNowPendingIntent = PendingIntent.getBroadcast(mContext,
                    RovFotaHmiConstants.POPUP_REQUEST_CODE, updateNowIntent, PendingIntent.FLAG_UPDATE_CURRENT);


            // Click event for Schedule Update button.
            final Intent scheduleUpdateIntent = PopupManager.getInstance().createIntent();
            scheduleUpdateIntent.setClass(mContext, RovSoftwareUpdateAvailablePopupReceiver.class);
            scheduleUpdateIntent.setAction(ACTION_SCHEDULE_UPDATE);
            final PendingIntent scheduleUpdatePendingIntent = PendingIntent.getBroadcast(mContext,
                    RovFotaHmiConstants.POPUP_REQUEST_CODE, scheduleUpdateIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            views.setOnClickPendingIntent(R.id.button_one, updateNowPendingIntent);
            views.setOnClickPendingIntent(R.id.button_two, scheduleUpdatePendingIntent);
            int[] buttonIds = new int[]{R.id.button_one, R.id.button_two};

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT)
                    .setContent(views)
                    .setUserOperation(true)
                    .setCanceledOnTouchOutside(true);

            reqInfo.setOperationEnabledParts(buttonIds);
            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_AVAILABLE,
                            reqInfo, mRovSoftwareUpdateUpdateAvailablePopupListener);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(updateNowIntent);
            intentList.add(scheduleUpdateIntent);
            mPopupServicePresenter.registerIntent(intentList, mPopupReceiptNumber);
            sButtonActionStatus = false;
            AudioModeManager audioModeManager = AudioModeManager.getInstance();
            if (audioModeManager != null) {
                TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG + "ROVTIME audioModeManager", "not null");
                audioModeManager.playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_5);
            } else {
                TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG + "ROVTIME audioModeManager", "null");

            }
            LOGUTILITY.info(RovFotaHmiLogIds.ROVSWAVAILABLEPOPUP_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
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
            mPopupServicePresenter.dismissPopup(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_AVAILABLE);
        }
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

            LOGUTILITY.info(RovFotaHmiLogIds.ROVSWAVAILABLEPOPUP_VEHICLEMOTIONSTATECHANGED,
                    " Driver distraction is enabled",
                    RovFotaHmiConstants.TAG + " Driver distraction is enabled");
            //Do nothing
        } else {
            //Do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Connect to AudioModeBinder
     */

    private void connectToAudioModeBinder() {
        TraceLog.entryLog();
        IBinder audioModBinder = ExtSrvManager.getInstance().getService(Const.AUDIO_MODE_SERVICE);
        if (audioModBinder != null) {
            AudioModeManager.setBinder(audioModBinder);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief SoftwareUpdateAvailablePopupReceiver is used to handle button events.
     */
    public static class RovSoftwareUpdateAvailablePopupReceiver extends BroadcastReceiver {

        /**
         * @param context : Instance of Context.
         * @param intent  : Instance of Intent.
         * @brief Method used to handle receiving events.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null) {
                sButtonActionStatus = true;
                int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
                LOGUTILITY.info(RovFotaHmiLogIds.ROVSWAVAILABLEPOPUP_RECEIPT_NUMBER,
                        receiptNumber,
                        RovFotaHmiConstants.TAG + " Received receipt number " + receiptNumber);
                LOGUTILITY.info(RovFotaHmiLogIds.ROVSWAVAILABLEPOPUP_INTENT_RECEIVED,
                        intent.getAction(),
                        RovFotaHmiConstants.TAG + " Intent Received " + intent.getAction());
                if (intent.getAction().equals(ACTION_UPDATE_NOW)) {
                    RovSoftwareUpdateAvailableSecondPopup rovSoftwareUpdateAvailableSecondPopup = new
                            RovSoftwareUpdateAvailableSecondPopup(context.getApplicationContext());
                    rovSoftwareUpdateAvailableSecondPopup.show(new SoftwareUpdateData());
                } else if (intent.getAction().equals(ACTION_SCHEDULE_UPDATE)) {
                    RovSoftwareUpdateAvailableSecondPopup rovSoftwareUpdateAvailableSecondPopup = new
                            RovSoftwareUpdateAvailableSecondPopup(context.getApplicationContext());
                    rovSoftwareUpdateAvailableSecondPopup.show(new SoftwareUpdateData());

                } else {
                    // Do Nothing
                }
            }
            SoftwareUpdatePopupPresenter.getInstance()
                    .dismissPopup(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_AVAILABLE);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief RovSoftwareUpdateUpdateAvailablePopupListener is used to handle ExtPopupNotificationListener.
     */
    public class RovSoftwareUpdateUpdateAvailablePopupListener implements ExtPopupNotificationListener {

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
            LOGUTILITY.info(RovFotaHmiLogIds.ROVSWAVAILABLEPOPUP_STATE_CHANGE_PARAM,
                    new Integer[]{displayStatus, extInfo, receiptNumber, val},
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "], "
                            + "val = [" + val + "]");
            mDisplayStatus = displayStatus;
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                // Stop 60 sec timer for user interaction.
                SoftwareUpdatePopupPresenter.getInstance().cancelUserInteractionThread();
                if (!sButtonActionStatus) {
                    Intent newIntent = new Intent();
                    newIntent.addCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION);
                    newIntent.setPackage(RovFotaHmiConstants.ROV_FOTA_SERVICE_PACKAGE_NAME);
                    newIntent.setAction(RovFotaHmiConstants.ACTION_OTA_UPDATE_RESPONSE);
                    newIntent.putExtra(RovFotaHmiConstants.EXTRA_ROV_UPDATE_RESPONSE,
                            RovFotaHmiConstants.UPDATE_CANCELED_BY_USER);
                    mContext.sendBroadcast(newIntent);
                    LOGUTILITY.info(RovFotaHmiLogIds.ROVSWAVAILABLEPOPUP_ACTION_SEND_TO_SERVICE,
                            "actiontoservice: " + newIntent.getAction() + " extravalue: "
                                    + newIntent.getExtras().getInt(
                                    RovFotaHmiConstants.EXTRA_ROV_UPDATE_RESPONSE),
                            RovFotaHmiConstants.TAG + "actiontoservice: "
                                    + newIntent.getAction() + " extravalue: " + newIntent.getExtras().getInt(
                                    RovFotaHmiConstants.EXTRA_ROV_UPDATE_RESPONSE));
                } else {
                    //Do nothing
                }
                SoftwareUpdatePopupPresenter.getInstance().removePopupFromMap(
                        RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_AVAILABLE);
                unRegisterReceiver();
            } else if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
                TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "Popup Display changed to SHOW");
                LOGUTILITY.info(RovFotaHmiLogIds.ROVFOTA_HMI_AVAILABLE_POPUP_STATUS_CHANGED_TO_SHOW);
                // Start 60 sec timer for user interaction.
                SoftwareUpdatePopupPresenter.getInstance().startUserInteractionThread();
            } else {
                TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG,
                        "RovSoftwareUpdateAvailablePopup state change not desired");
            }
            TraceLog.exitLog();
        }
    }
}


