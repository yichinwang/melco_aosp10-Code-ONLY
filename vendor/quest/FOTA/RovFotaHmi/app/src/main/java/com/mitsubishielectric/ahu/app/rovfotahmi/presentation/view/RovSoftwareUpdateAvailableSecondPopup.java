/**
 * @file RovSoftwareUpdateAvailablePopup.java
 * @brief RovSoftwareUpdateAvailablePopup is used to show wifi software update
 * available popup, SID:Software_Update_PU0304.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Krishnendhu
 */

package com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view;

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

import java.util.ArrayList;
import java.util.List;

/**
 * @brief RovSoftwareUpdateAvailableSecondPopup is used to show software update available popup.
 */
public class RovSoftwareUpdateAvailableSecondPopup extends SoftwareUpdateBasePopupHandler
        implements IDriverDistractionView {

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
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID);

    /**
     * Boolean value to denote intent status.
     */
    private static boolean sButtonActionStatus = false;

    /**
     * Instance of device screen size
     */
    private int mScreenSize;

    /**
     * Constant to denote popup display status.
     */
    private int mDisplayStatus = -1;

    /**
     * Instance of RovSoftwareUpdateUpdateAvailabelSecondPopupListener.
     */
    private RovSoftwareUpdateUpdateAvailabelSecondPopupListener mRovSoftwareUpdateUpdateAvailabelSecondPopupListener =
            new RovSoftwareUpdateUpdateAvailabelSecondPopupListener();

    /**
     * Instance of RovSoftwareUpdateAvailableSecondPopupReceiver.
     */
    private RovSoftwareUpdateAvailableSecondPopupReceiver mRovSoftwareUpdateAvailableSecondPopupReceiver;


    /**
     * @param context : Instance of context.
     * @brief Constructor for RovSoftwareUpdateAvailableSecondPopup.
     */
    public RovSoftwareUpdateAvailableSecondPopup(Context context) {
        super(context);
        mRovSoftwareUpdateAvailableSecondPopupReceiver = new RovSoftwareUpdateAvailableSecondPopupReceiver();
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
        if (mContext != null) {
            mContext.registerReceiver(mRovSoftwareUpdateAvailableSecondPopupReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mRovSoftwareUpdateAvailableSecondPopupReceiver);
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
        sLogUtility.info(RovFotaHmiLogIds.ROVSWAVAILABLESECPOPUP_DDSTATUS,
                driverDistractionStatus,
                RovFotaHmiConstants.TAG + " DriverDistractionStatus : " + driverDistractionStatus);
        if (mPopupServicePresenter != null) {
            mPopupServicePresenter.dismissAllPopup();
            showPopup(data);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to show popup
     */
    @Override
    public void showPopup(Object data) {
        TraceLog.entryLog();
        if (mContext != null) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout
                    .rov_softwareupdate_update_available_second_popup);

            String mSetTitle = RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_SOFTWARE_UPDATE_TEXT);

            String mTextUpdateMessage1 = RovFotaUtilities
                    .getResourceString(mContext,
                            RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_FOTA_DURING_THE_UPDATE_PROCESS_TEXT);

            String mTextUpdateMessage2 = RovFotaUtilities
                    .getResourceString(mContext,
                            RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_UPDATE_AVAILABLE_SECOND_DESCRIPTION_TEXT);
            String mTextUpdateMessage3 = RovFotaUtilities
                    .getResourceString(mContext,
                            RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_UPDATE_AVAILABLE_THIRD_DESCRIPTION_TEXT);

            String mTextUpdateNowButton = RovFotaUtilities
                    .getResourceString(mContext,
                            RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_BUTTON_UPDATE_NOW_TEX);

            String mTextScheduleNowButton = RovFotaUtilities
                    .getResourceString(mContext,
                            RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_BUTTON_SCEDULE_UPDATE_TEX);

            views.setTextViewText(R.id.text_view_title, mSetTitle);
            views.setTextViewText(R.id.text_view_message1, mTextUpdateMessage1);
            views.setTextViewText(R.id.text_view_message2, mTextUpdateMessage2);
            views.setTextViewText(R.id.text_view_message3, mTextUpdateMessage3);
            views.setTextViewText(R.id.button_one, mTextUpdateNowButton);
            views.setTextViewText(R.id.button_two, mTextScheduleNowButton);

            // Click event for updateNow button.
            final Intent updateNowIntent = PopupManager.getInstance().createIntent();
            updateNowIntent.setClass(mContext, RovSoftwareUpdateAvailableSecondPopupReceiver.class);
            updateNowIntent.setAction(ACTION_UPDATE_NOW);
            final PendingIntent updateNowPendingIntent = PendingIntent.getBroadcast(mContext,
                    RovFotaHmiConstants.POPUP_REQUEST_CODE, updateNowIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);


            // Click event for Schedule Update button.
            final Intent scheduleUpdateIntent = PopupManager.getInstance().createIntent();
            scheduleUpdateIntent.setClass(mContext, RovSoftwareUpdateAvailableSecondPopupReceiver.class);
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
                    .showPopup(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_AVAILABLE_SECOND,
                            reqInfo, mRovSoftwareUpdateUpdateAvailabelSecondPopupListener);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(updateNowIntent);
            intentList.add(scheduleUpdateIntent);
            mPopupServicePresenter.registerIntent(intentList, mPopupReceiptNumber);
            sButtonActionStatus = false;
            sLogUtility.info(RovFotaHmiLogIds.ROVSWAVAILABLESECPOPUP_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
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
            mPopupServicePresenter.dismissPopup(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_AVAILABLE_SECOND);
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

            sLogUtility.info(RovFotaHmiLogIds.ROVSWAVAILABLESECPOPUP_VEHICLEMOTIONSTATECHANGED,
                    " Driver distraction is enabled",
                    RovFotaHmiConstants.TAG + " Driver distraction is enabled");
            //Do nothing
        } else {
            //Do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief SoftwareUpdateAvailablePopupReceiver is used to handle button events.
     */
    public static class RovSoftwareUpdateAvailableSecondPopupReceiver extends BroadcastReceiver {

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
                sLogUtility.info(RovFotaHmiLogIds.ROVSWAVAILABLESECPOPUP_RECEIPT_NUMBER,
                        receiptNumber,
                        RovFotaHmiConstants.TAG + " Received receipt number " + receiptNumber);
                sLogUtility.info(RovFotaHmiLogIds.ROVSWAVAILABLESECPOPUP_INTENT_RECEIVED,
                        intent.getAction(),
                        RovFotaHmiConstants.TAG + " Intent Received " + intent.getAction());
                if (intent.getAction().equals(ACTION_UPDATE_NOW)) {
                    if (!SoftwareUpdateData.isConnectivity()) {
                        sLogUtility.info(RovFotaHmiLogIds.ROVSWAVAILABLESECPOPUP_ACTION_SEND_HAVE_NO_CONNECTION);
                        RovSoftwareUpdateNoConnectivityPopup rovSoftwareUpdateNoConnectivityPopup = new
                                RovSoftwareUpdateNoConnectivityPopup(context.getApplicationContext());
                        rovSoftwareUpdateNoConnectivityPopup.show(new SoftwareUpdateData());
                    } else {
                        sLogUtility.info(RovFotaHmiLogIds.ROVSWAVAILABLESECPOPUP_ACTION_SEND_HAVE_CONNECTION);
                        TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG + "newSoftwareUpdateData()isConnectivity ",
                                "" + new SoftwareUpdateData().isConnectivity());
                        Intent newIntent = new Intent();
                        newIntent.addCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION);
                        newIntent.setPackage(RovFotaHmiConstants.ROV_FOTA_SERVICE_PACKAGE_NAME);
                        newIntent.setAction(RovFotaHmiConstants.ACTION_OTA_UPDATE_RESPONSE);
                        newIntent.putExtra(RovFotaHmiConstants.EXTRA_ROV_UPDATE_RESPONSE,
                                RovFotaHmiConstants.UPDATE_ACCEPTED_BY_USER);
                        context.sendBroadcast(newIntent);
                        sLogUtility.info(RovFotaHmiLogIds.ROVSWAVAILABLESECPOPUP_ACTION_SEND_TO_SERVICE,
                                "actiontoservice: " + newIntent.getAction() + " extravalue: "
                                        + newIntent.getExtras().getInt(
                                        RovFotaHmiConstants.EXTRA_ROV_UPDATE_RESPONSE),
                                RovFotaHmiConstants.TAG + "actiontoservice: "
                                        + newIntent.getAction() + " extravalue: " + newIntent.getExtras().getInt(
                                        RovFotaHmiConstants.EXTRA_ROV_UPDATE_RESPONSE));
                    }
                } else if (intent.getAction().equals(ACTION_SCHEDULE_UPDATE)) {
                    TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG + "ROVTIME Pu0965 show Timer Picker Pop-Up",
                            intent.getAction());
                    Intent newIntent = new Intent(context, TimePickerActivity.class);
                    newIntent.putExtra(RovFotaHmiConstants.POP_UP_SOURCE,
                            RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_AVAILABLE);
                    newIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(newIntent);
                } else {
                    // Do Nothing
                }
            }
            SoftwareUpdatePopupPresenter.getInstance()
                    .dismissPopup(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_AVAILABLE_SECOND);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief RovSoftwareUpdateUpdateAvailabelSecondPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class RovSoftwareUpdateUpdateAvailabelSecondPopupListener implements ExtPopupNotificationListener {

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
            sLogUtility.info(RovFotaHmiLogIds.ROVSWAVAILABLESECPOPUP_STATE_CHANGE_PARAM,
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
                    sLogUtility.info(RovFotaHmiLogIds.ROVSWAVAILABLESECPOPUP_ACTION_SEND_TO_SERVICE,
                            "actiontoservice: " + newIntent.getAction() + " extravalue: "
                                    + newIntent.getExtras().getInt(
                                    RovFotaHmiConstants.EXTRA_ROV_UPDATE_RESPONSE),
                            RovFotaHmiConstants.TAG + "actiontoservice: "
                                    + newIntent.getAction() + " extravalue: " + newIntent.getExtras().getInt(
                                    RovFotaHmiConstants.EXTRA_ROV_UPDATE_RESPONSE));
                } else {
                    //Donothing
                }
                SoftwareUpdatePopupPresenter.getInstance().removePopupFromMap(
                        RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_AVAILABLE_SECOND);
                unRegisterReceiver();
            } else if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
                TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "Popup Display changed to SHOW");
                sLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_AVAILABLE_POPUP2_STATUS_CHANGED_TO_SHOW);
                // Start 60 sec timer for user interaction.
                SoftwareUpdatePopupPresenter.getInstance().startUserInteractionThread();
            } else {
                TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG,
                        "RovSoftwareUpdateAvailableSecondPopup state change not desired");
            }
            TraceLog.exitLog();
        }
    }
}


