/**
 * @file        WifiSoftwareUpdateAvailablePopup.java
 * @brief       WifiSoftwareUpdateAvailablePopup is used to show wifi software update
 *              available popup, SID:Software_Update_PU0304.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Roney Joseph
 */

package com.mitsubishielectric.ahu.app.fotahmi.presentation.view;

import static com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants.POP_UP_SOURCE;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.fotahmi.R;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaAudioModeManager;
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
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief WifiSoftwareUpdateAvailablePopup is used to show software update available popup.
 */
public class WifiSoftwareUpdateAvailablePopup extends SoftwareUpdateBasePopupHandler implements IDriverDistractionView {

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);

    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 0;

    /**
     * Boolean value to denote intent status.
     */
    private static boolean sOutsideTouchIntentStatus = false;

    /**
     * Constant to denote update popup update now button action
     */
    private static final String ACTION_UPDATE_NOW = "com.softwareupdate.action.UPDATE_NOW";

    /**
     * Constant to denote update popup schedule update button action
     */
    private static final String ACTION_SCHEDULE_UPDATE = "com.softwareupdate.action.SCHEDULE_UPDATE";

    /**
     * Instance of device screen size
     */
    private int mScreenSize;

    /**
     * Constant to denote popup display status.
     */
    private int mDisplayStatus = -1;

    /**
     * Instance of SoftwareUpdateViaWifiUpdateAvailablePopupListener.
     */
    private SoftwareUpdateViaWifiUpdateAvailablePopupListener mSoftwareUpdateViaWifiUpdateAvailablePopupListener = new
            SoftwareUpdateViaWifiUpdateAvailablePopupListener();

    /**
     * Instance of WifiSoftwareUpdateAvailablePopupReceiver.
     */
    private WifiSoftwareUpdateAvailablePopupReceiver mWifiSoftwareUpdateAvailablePopupReceiver;

    /**
     * @brief Constructor for WifiSoftwareUpdateAvailablePopup.
     * @param context : Instance of context.
     */
    public WifiSoftwareUpdateAvailablePopup(Context context) {
        super(context);
        mWifiSoftwareUpdateAvailablePopupReceiver = new WifiSoftwareUpdateAvailablePopupReceiver();
        mScreenSize = FotaUtilities.getScreenSize(mContext);
        sDriverDistractionPresenter.addView(this);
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
            mContext.registerReceiver(mWifiSoftwareUpdateAvailablePopupReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mWifiSoftwareUpdateAvailablePopupReceiver);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check vehicle is in motion or not
     */
    @Override
    public void show(Object data) {
        TraceLog.entryLog();
        int driverDistractionStatus = sDriverDistractionPresenter.getDriverDistractionStatus();
        sLogUtility.info(FotaHmiLogIds.WIFISWAVAILABLEPOPUP_DDSTATUS,
                driverDistractionStatus,
                FotaHmiConstants.TAG + " DriverDistractionStatus : " + driverDistractionStatus);
        if (driverDistractionStatus == FotaStringConstants.JudgmentState.RESTRICTED) {
            SoftwareUpdateDriverDistractionPopup softwareUpdateDriverDistractionPopup
                    = new SoftwareUpdateDriverDistractionPopup(mContext);
            softwareUpdateDriverDistractionPopup.showPopup(data);
        } else {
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
        if (data != null && mContext != null && data instanceof SoftwareUpdateData) {
            SoftwareUpdateData softwareUpdateData = (SoftwareUpdateData) data;

            String mSetTitle = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_TEXT);

            String mTextUpdateMessage1 = FotaUtilities
                    .getResourceString(mContext,
                            FotaStringConstants.SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_AVAILABLE_MESSAGE1_TEXT);

            String mTextUpdateMessage2;
            if (SoftwareUpdateData.getEcallValue() == FotaHmiConstants.ECALL_BUTTON_VALUE_ZERO) {
                mTextUpdateMessage2 = FotaUtilities.getResourceString(mContext,
                        FotaStringConstants.SoftwareUpdateWifi. POPUP_SOFTWARE_UPDATE_WIFI_AVAILABLE_MESSAGE2_TEXT);
            } else {
                mTextUpdateMessage2 = FotaUtilities.getResourceString(mContext,
                        FotaStringConstants.SoftwareUpdateWifi. POPUP_SOFTWARE_UPDATE_WIFI_AVAILABLE_MESSAGE2_EMEA);
            }

            String mTextUpdateNowbutton = FotaUtilities
                    .getResourceString(mContext,
                            FotaStringConstants.SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_UPDATE_NOW_BUTTON_TEXT);

            String mTextScheduleNowButton = FotaUtilities
                    .getResourceString(mContext,
                            FotaStringConstants.SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_SCHEDULE_NOW_TEXT);

            // Click event for updateNow button.
            final Intent updateNowIntent = PopupManager.getInstance().createIntent();
            updateNowIntent.setClass(mContext, WifiSoftwareUpdateAvailablePopupReceiver.class);
            updateNowIntent.setAction(ACTION_UPDATE_NOW);
            final PendingIntent updateNowPendingIntent = PendingIntent.getBroadcast(mContext,
                    FotaHmiConstants.POPUP_REQUEST_CODE, updateNowIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);


            // Click event for Schedule Update button.
            final Intent scheduleUpdateIntent = PopupManager.getInstance().createIntent();
            scheduleUpdateIntent.setClass(mContext, WifiSoftwareUpdateAvailablePopupReceiver.class);
            scheduleUpdateIntent.setAction(ACTION_SCHEDULE_UPDATE);
            final PendingIntent scheduleUpdatePendingIntent = PendingIntent.getBroadcast(mContext,
                    FotaHmiConstants.POPUP_REQUEST_CODE, scheduleUpdateIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            int[] buttonIds;
            RemoteViews views;
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .two_button_popup_software_update);
                views.setTextViewText(R.id.text_view_title, mSetTitle);
                views.setTextViewText(R.id.text_view_message1, mTextUpdateMessage1);
                views.setTextViewText(R.id.text_view_message2, mTextUpdateMessage2);
                views.setTextViewText(R.id.button_one, mTextUpdateNowbutton);
                views.setTextViewText(R.id.button_two, mTextScheduleNowButton);
                views.setOnClickPendingIntent(R.id.button_one, updateNowPendingIntent);
                views.setOnClickPendingIntent(R.id.button_two, scheduleUpdatePendingIntent);
                views.setViewVisibility(R.id.image_view_icon_close, View.INVISIBLE);
                buttonIds = new int[] {R.id.button_one, R.id.button_two};

            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .wifi_softwareupdate_forced_update_available);
                views.setTextViewText(R.id.text_software_update, mSetTitle);
                views.setTextViewText(R.id.text_update_message1, mTextUpdateMessage1);
                views.setTextViewText(R.id.text_update_message2, mTextUpdateMessage2);
                views.setTextViewText(R.id.button_update_now, mTextUpdateNowbutton);
                views.setTextViewText(R.id.button_schedule_update, mTextScheduleNowButton);
                views.setOnClickPendingIntent(R.id.button_update_now, updateNowPendingIntent);
                views.setOnClickPendingIntent(R.id.button_schedule_update, scheduleUpdatePendingIntent);
                buttonIds = new int[] {R.id.button_update_now, R.id.button_schedule_update};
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
                    .showPopup(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_AVAILABLE,
                    reqInfo, mSoftwareUpdateViaWifiUpdateAvailablePopupListener);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(updateNowIntent);
            intentList.add(scheduleUpdateIntent);
            mPopupServicePresenter.registerIntent(intentList, mPopupReceiptNumber);

            ExtPopupUpdateInfo updateInfo = new ExtPopupUpdateInfo();
            updateInfo.setOperationEnabled(true);
            int driverDistractionStatus = sDriverDistractionPresenter.getDriverDistractionStatus();
            if (driverDistractionStatus == FotaStringConstants.JudgmentState.RESTRICTED) {
                Bundle bundleText = new Bundle();
                if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                    bundleText.putInt(String.valueOf(R.id.button_one), mContext.getResources()
                            .getColor(hmi.common.resources
                                    .R.color.color_popup_generic_left_bt_disabled_fg_text_color_1));
                } else {
                    bundleText.putInt(String.valueOf(R.id.button_update_now), mContext.getResources()
                            .getColor(hmi.common.resources
                                    .R.color.color_popup_generic_left_bt_disabled_fg_text_color_1));
                }

                updateInfo.setTextColor(bundleText);

                if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                        || mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
                    Bundle bundleImage = new Bundle();
                    Drawable drawable = mContext.getResources()
                            .getDrawable(hmi.common.resources.R.drawable.bg_pill_button_left_disabled);
                    Bitmap bitmapDisable = ((BitmapDrawable) drawable).getBitmap();
                    bundleImage.putParcelable(String.valueOf(R.id.button_update_now), bitmapDisable);
                    updateInfo.setDisplayBackgroundImages(bundleImage);
                }
            }
            mPopupServicePresenter.updatePopup(mPopupReceiptNumber, updateInfo);

            sLogUtility.info(FotaHmiLogIds.WIFISWAVAILABLEPOPUP_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
                    "mPopupReceiptNumber = " + mPopupReceiptNumber);
            sOutsideTouchIntentStatus = false;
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
            mPopupServicePresenter.dismissPopup(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_AVAILABLE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief SoftwareUpdateAvailablePopupReceiver is used to handle button events.
     */
    public static class WifiSoftwareUpdateAvailablePopupReceiver extends BroadcastReceiver {

        /**
         * @brief Method used to handle receiving events.
         * @param context : Instance of Context.
         * @param intent : Instance of Intent.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null) {
                sOutsideTouchIntentStatus = true;
                int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
                sLogUtility.info(FotaHmiLogIds.WIFISWAVAILABLEPOPUP_RECEIPT_NUMBER,
                        receiptNumber,
                        FotaHmiConstants.TAG + " Received receipt number " + receiptNumber);
                sLogUtility.info(FotaHmiLogIds.WIFISWAVAILABLEPOPUP_INTENT_RECEIVED,
                        intent.getAction(),
                        FotaHmiConstants.TAG + " Intent Received " + intent.getAction());
                if (intent.getAction().equals(ACTION_UPDATE_NOW)) {
                    int driverDistractionStatus = sDriverDistractionPresenter.getDriverDistractionStatus();
                    if (driverDistractionStatus == FotaStringConstants.JudgmentState.RESTRICTED) {
                        SoftwareUpdateDriverDistractionPopup softwareUpdateDriverDistractionPopup
                                = new SoftwareUpdateDriverDistractionPopup(context.getApplicationContext());
                        softwareUpdateDriverDistractionPopup.showPopup(new SoftwareUpdateData());
                    } else {
                        Intent newIntent = new Intent();
                        newIntent.setAction(Const.ACTION_OTA_UPDATE_RESPONSE);
                        newIntent.putExtra(Const.EXTRA_OTA_UPDATE_RESPONSE, Const.ACCEPTED_BY_USER);
                        newIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
                        context.sendBroadcast(newIntent);
                    }

                } else if (intent.getAction().equals(ACTION_SCHEDULE_UPDATE)) {
                    // Start Time picker activity to show Timer Picker Pop-Up
                    Intent newIntent = new Intent(context, TimePickerActivity.class);
                    newIntent.putExtra(POP_UP_SOURCE, FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_AVAILABLE);
                    newIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(newIntent);

                } else {
                    // Do Nothing
                }
            }
            SoftwareUpdatePopupPresenter.getInstance()
                    .dismissPopup(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_AVAILABLE);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief SoftwareUpdateViaWifiUpdateAvailablePopupListener is used to handle ExtPopupNotificationListener.
     */
    public class SoftwareUpdateViaWifiUpdateAvailablePopupListener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            sLogUtility.info(FotaHmiLogIds.WIFISWAVAILABLEPOPUP_STATE_CHANGE_PARAM,
                    new Integer[]{displayStatus, extInfo, receiptNumber},
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
            mDisplayStatus = displayStatus;
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                // Stop 60 sec timer for user interaction.
                SoftwareUpdatePopupPresenter.getInstance().cancelUserInteractionThread();

                unRegisterReceiver();
                if (!sOutsideTouchIntentStatus) {
                    Intent newIntent = new Intent();
                    newIntent.setAction(Const.ACTION_OTA_OPERATION_SUSPENDED);
                    newIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
                    mContext.sendBroadcast(newIntent);
                    sLogUtility.info(FotaHmiLogIds.WIFI_SW_SENDING_SUSPENDED_FROM_WIFI_AVAILABLE_POPUP,
                            "OPERATION_SUSPENDED Intent from Update Available Popup",
                            FotaHmiConstants.TAG + " OPERATION_SUSPENDED Intent from Update Available Popup");
                } else {
                    // Do Nothing
                }
            } else if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
                sLogUtility.info(FotaHmiLogIds.SW_UPDATE_POPUP_DISPLAY_STATUS_CHANGED_TO_SHOW);
                // Start 60 sec timer for user interaction.
                SoftwareUpdatePopupPresenter.getInstance().startUserInteractionThread();
            } else if (displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
                sLogUtility.info(FotaHmiLogIds.SW_UPDATE_POPUP_DISPLAY_STATUS_CHANGED_TO_REMAIN);
                // Start 60 sec timer for user interaction.
                SoftwareUpdatePopupPresenter.getInstance().startUserInteractionThread();
            }
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
                FotaAudioModeManager.getInstance().playNotificationTone();
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @param state : state of DriverDistraction RESTRICTED/NOT_RESTRICTED
     * @brief Method to notify HMI when vehicle starts moving.
     */
    @Override
    public void onVehicleMotionStateChanged(ERestrictionState state) {
        TraceLog.entryLog();
        ExtPopupUpdateInfo updateInfo = new ExtPopupUpdateInfo();
        updateInfo.setOperationEnabled(true);
        Bundle bundleImage = new Bundle();
        Bundle bundleText = new Bundle();
        if (state == ERestrictionState.RESTRICTED && (mDisplayStatus == PopupConstants.DISPLAY_STATUS_REMAIN
                || mDisplayStatus == PopupConstants.DISPLAY_STATUS_SHOW)) {
            sLogUtility.info(FotaHmiLogIds.WIFISWAVAILABLEPOPUP_VEHICLEMOTIONSTATECHANGED,
                    " Driver distraction is enabled",
                    FotaHmiConstants.TAG + " Driver distraction is enabled");
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                bundleText.putInt(String.valueOf(R.id.button_one), mContext.getResources()
                        .getColor(hmi.common.resources.R.color.color_master_foreground_disabled_contrast));
            } else {
                bundleText.putInt(String.valueOf(R.id.button_update_now), mContext.getResources()
                        .getColor(hmi.common.resources.R.color.color_master_foreground_disabled_contrast));
            }

            updateInfo.setTextColor(bundleText);
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                    || mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
                Drawable drawable = mContext.getResources()
                        .getDrawable(hmi.common.resources.R.drawable.bg_pill_button_left_disabled);
                Bitmap bitmapDisable = ((BitmapDrawable) drawable).getBitmap();
                bundleImage.putParcelable(String.valueOf(R.id.button_update_now), bitmapDisable);
                updateInfo.setDisplayBackgroundImages(bundleImage);
                sLogUtility.info(FotaHmiLogIds.WIFISWAVAILABLEPOPUP_UPDATEBUTTON_GREYEDOUT);
            }
        } else {

            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                bundleText.putInt(String.valueOf(R.id.button_one), mContext.getResources()
                        .getColor(hmi.common.resources.R.color.color_popup_generic_left_bt_fg_text_color_1));
            } else {
                bundleText.putInt(String.valueOf(R.id.button_update_now), mContext.getResources()
                        .getColor(hmi.common.resources.R.color.color_popup_generic_left_bt_fg_text_color_1));
            }
            updateInfo.setTextColor(bundleText);
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                    || mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
                Drawable drawable = mContext.getResources()
                        .getDrawable(hmi.common.resources.R.drawable.bg_pill_button_left_dark);
                Bitmap bitmapEnable = ((BitmapDrawable) drawable).getBitmap();
                bundleImage.putParcelable(String.valueOf(R.id.button_update_now), bitmapEnable);
                updateInfo.setDisplayBackgroundImages(bundleImage);
                sLogUtility.info(FotaHmiLogIds.WIFISWAVAILABLEPOPUP_UPDATEBUTTON_ENABLED);
            }
        }
        mPopupServicePresenter.updatePopup(mPopupReceiptNumber, updateInfo);
        TraceLog.exitLog();
    }
}


