/**
 * @file        WifiSoftwareUpdateNoTbmReminderPopup.java
 * @brief       WifiSoftwareUpdateNoTbmReminderPopup is used to show wifi software update Reminder popup in No TBM case.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Nidheesh
 */

package com.mitsubishielectric.ahu.app.fotahmi.presentation.view;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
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
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief WifiSoftwareUpdateNoTbmReminderPopup is used to wifi show software update available popup.
 */
public class WifiSoftwareUpdateNoTbmReminderPopup extends SoftwareUpdateBasePopupHandler
        implements IDriverDistractionView {

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);

    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 0;

    /**
     * Constant to denote update popup update now button action
     */
    private static final String ACTION_CHECK_NOW = "com.softwareupdate.action.CHECK_NOW";

    /**
     * Constant to denote update popup update later button action
     */
    private static final String ACTION_REMIND_ME_LATER = "com.softwareupdate.action.REMIND_ME_LATER";

    /**
     * Constant to denote popup update close button action
     */
    private static final String ACTION_CLOSE = "com.softwareupdate.action.ACTION_CLOSE";

    /**
     * Flag for outside touch.
     */
    private static boolean sIsButtonClicked = false;

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * Instance of WifiSoftwareUpdateNoTbmReminderPopupListener.
     */
    private WifiSoftwareUpdateNoTbmReminderPopupListener mWifiSoftwareUpdateNoTbmReminderPopupListener = new
            WifiSoftwareUpdateNoTbmReminderPopupListener();

    /**
     * Instance of WifiSoftwareUpdateNoTbmReminderPopupReceiver.
     */
    private WifiSoftwareUpdateNoTbmReminderPopupReceiver mWifiSoftwareUpdateNoTbmReminderPopupReceiver;


    /**
     * @brief Constructor for WifiSoftwareUpdateNoTbmReminderPopupPopup.
     *
     * @param context : Instance of context.
     */
    public WifiSoftwareUpdateNoTbmReminderPopup(Context context) {
        super(context);
        TraceLog.entryLog();
        mWifiSoftwareUpdateNoTbmReminderPopupReceiver = new WifiSoftwareUpdateNoTbmReminderPopupReceiver();
        sDriverDistractionPresenter.addView(this);
        mScreenSize = FotaUtilities.getScreenSize(mContext);
        registerReceiver();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to register mWifiSoftwareUpdateNoTbmReminderPopupReceiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_CHECK_NOW);
        intentFilter.addAction(ACTION_REMIND_ME_LATER);
        intentFilter.addAction(ACTION_CLOSE);
        if (mContext != null) {
            mContext.registerReceiver(mWifiSoftwareUpdateNoTbmReminderPopupReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mWifiSoftwareUpdateNoTbmReminderPopupReceiver);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to show HMI Pop-up
     */
    @Override
    public void show(Object data) {
        TraceLog.entryLog();
        sLogUtility.warn(FotaHmiLogIds.SW_WIFI_NO_TBM_REMINDER_POPUP_SHOW);
        mPopupServicePresenter.dismissAllPopup();
        showPopup(data);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to show popup
     */
    @Override
    public void showPopup(Object data) {
        TraceLog.entryLog();

        if (mContext != null && data instanceof SoftwareUpdateData) {


            String mSetTitle = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateWifi
                            .POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_REMINDER_TITLE);

            String mTextUpdateMessage1 = FotaUtilities
                    .getResourceString(mContext,
                            FotaStringConstants.SoftwareUpdateWifi
                                    .POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_REMINDER_DES);

            String mTextCheckNowButton = FotaUtilities
                    .getResourceString(mContext,
                            FotaStringConstants.SoftwareUpdateWifi
                                    .POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_REMINDER_CHECK_NOW_BTN);

            String mTextRemindMeLaterButton = FotaUtilities
                    .getResourceString(mContext,
                            FotaStringConstants.SoftwareUpdateWifi
                                    .POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_REMINDER_CHECK_LATER_BTN);

            // Click event for check now button.
            final Intent checkNowIntent = PopupManager.getInstance().createIntent();
            checkNowIntent.setClass(mContext, WifiSoftwareUpdateNoTbmReminderPopupReceiver.class);
            checkNowIntent.setAction(ACTION_CHECK_NOW);
            final PendingIntent checkNowPendingIntent = PendingIntent.getBroadcast(mContext,
                    FotaHmiConstants.POPUP_REQUEST_CODE, checkNowIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);


            // Click event for remind me later button.
            final Intent remindMeLaterIntent = PopupManager.getInstance().createIntent();
            remindMeLaterIntent.setClass(mContext, WifiSoftwareUpdateNoTbmReminderPopupReceiver.class);
            remindMeLaterIntent.setAction(ACTION_REMIND_ME_LATER);
            final PendingIntent remindMeLaterPendingIntent = PendingIntent.getBroadcast(mContext,
                    FotaHmiConstants.POPUP_REQUEST_CODE, remindMeLaterIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            // Click event for Close button.
            final Intent closeButtonIntent = PopupManager.getInstance().createIntent();
            closeButtonIntent.setClass(mContext, WifiSoftwareUpdateNoTbmReminderPopupReceiver.class);
            closeButtonIntent.setAction(ACTION_CLOSE);
            final PendingIntent closeButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    FotaHmiConstants.POPUP_REQUEST_CODE, closeButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);


            RemoteViews views;
            int[] buttonIds;

            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .two_button_popup_with_one_message);
                views.setTextViewText(R.id.text_view_title, mSetTitle);
                views.setTextViewText(R.id.text_view_message1, mTextUpdateMessage1);
                views.setTextViewText(R.id.button_one, mTextCheckNowButton);
                views.setTextViewText(R.id.button_two, mTextRemindMeLaterButton);
                views.setOnClickPendingIntent(R.id.button_one, checkNowPendingIntent);
                views.setOnClickPendingIntent(R.id.button_two, remindMeLaterPendingIntent);
                views.setOnClickPendingIntent(R.id.image_view_icon_close, closeButtonPendingIntent);
                buttonIds = new int[]{R.id.button_one, R.id.button_two, R.id.image_view_icon_close};
            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .wifi_softwareupdate_no_tbm_reminder_popup);
                views.setTextViewText(R.id.popup_software_update_no_tbm_reminder_title, mSetTitle);
                views.setTextViewText(R.id.popup_software_update_no_tbm_reminder_description, mTextUpdateMessage1);
                views.setTextViewText(R.id.check_now_btn, mTextCheckNowButton);
                views.setTextViewText(R.id.remind_me_later_btn, mTextRemindMeLaterButton);
                views.setOnClickPendingIntent(R.id.check_now_btn, checkNowPendingIntent);
                views.setOnClickPendingIntent(R.id.remind_me_later_btn, remindMeLaterPendingIntent);
                views.setOnClickPendingIntent(R.id.image_view_close, closeButtonPendingIntent);
                buttonIds = new int[]{R.id.check_now_btn, R.id.remind_me_later_btn, R.id.image_view_close};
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
                    .showPopup(FotaHmiConstants.POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_REMINDER_POPUP,
                    reqInfo, mWifiSoftwareUpdateNoTbmReminderPopupListener);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(checkNowIntent);
            intentList.add(remindMeLaterIntent);
            intentList.add(closeButtonIntent);
            mPopupServicePresenter.registerIntent(intentList, mPopupReceiptNumber);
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
            mPopupServicePresenter.dismissPopup(FotaHmiConstants.POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_REMINDER_POPUP);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief WifiSoftwareUpdateNoTbmReminderPopupReceiver is used to handle button events.
     */
    public static class WifiSoftwareUpdateNoTbmReminderPopupReceiver extends BroadcastReceiver {

        /**
         * @brief Method used to handle receiving events.
         * @param context : Instance of Context.
         * @param intent : Instance of Intent.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null && intent.getAction() != null) {
                sIsButtonClicked = true;
                int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
                sLogUtility.info(FotaHmiLogIds.SW_WIFI_NO_TBM_REMINDER_POPUP_RECEIPT_NUMBER,
                        receiptNumber,
                        FotaHmiConstants.TAG + " Received receipt number " + receiptNumber);
                sLogUtility.info(FotaHmiLogIds.SW_WIFI_NO_TBM_REMINDER_POPUP_BTN_INTENT_RECEIVED,
                        intent.getAction(),
                        FotaHmiConstants.TAG + " Intent Received " + intent.getAction());
                if (intent.getAction().equals(ACTION_CHECK_NOW)) {
                    WifiSoftwareUpdateConfigurationPopup wifiSoftwareUpdateConfigurationPopup = new
                            WifiSoftwareUpdateConfigurationPopup(context.getApplicationContext());
                    wifiSoftwareUpdateConfigurationPopup.show(new SoftwareUpdateData());
                } else if (intent.getAction().equals(ACTION_REMIND_ME_LATER)
                        || intent.getAction().equals(ACTION_CLOSE)) {
                    Intent newIntent = new Intent();
                    newIntent.setAction(Const.ACTION_OTA_UPDATE_REMINDER_CANCELLED);
                    newIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
                    context.sendBroadcast(newIntent);
                } else {
                    // Do Nothing
                }
            }
            SoftwareUpdatePopupPresenter.getInstance()
                    .dismissPopup(FotaHmiConstants.POPUP_SOFTWARE_UPDATE_WIFI_NO_TBM_REMINDER_POPUP);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief WifiSoftwareUpdateNoTbmReminderPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class WifiSoftwareUpdateNoTbmReminderPopupListener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                unRegisterReceiver();
                if (!sIsButtonClicked) {
                    Intent newIntent = new Intent();
                    newIntent.setAction(Const.ACTION_OTA_UPDATE_REMINDER_CANCELLED);
                    newIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
                    mContext.sendBroadcast(newIntent);
                }
                sIsButtonClicked = false;
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @param state : state of DriverDistraction RESTRICTED/NOT_RESTRICTED
     *
     * @brief Method to notify HMI when vehicle starts moving.
     */
    @Override
    public void onVehicleMotionStateChanged(ERestrictionState state) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }
}


