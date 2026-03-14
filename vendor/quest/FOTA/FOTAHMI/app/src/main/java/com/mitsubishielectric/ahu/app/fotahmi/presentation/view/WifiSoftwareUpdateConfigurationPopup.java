/**
 * @file        WifiSoftwareUpdateConfigurationPopup.java
 * @brief       WifiSoftwareUpdateConfigurationPopup is used to show wifi software update
 *              configuration popup.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Roney Joseph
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
 * @brief WifiSoftwareUpdateConfigurationPopup is used to show software update via wifi configuration poopup.
 */
public class WifiSoftwareUpdateConfigurationPopup extends SoftwareUpdateBasePopupHandler
        implements IDriverDistractionView {

    /**
     * Boolean value to denote intent status.
     */
    private static boolean sOutsideTouchIntentStatus = false;

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);

    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 0;

    /**
     * Constant to denote popup yes button action
     */
    private static final String ACTION_YES = "com.softwareupdate.action.ACTION_YES";

    /**
     * Constant to denote popup no button action
     */
    private static final String ACTION_NO = "com.softwareupdate.action.ACTION_NO";

    /**
     * Constant to denote popup close button action
     */
    private static final String ACTION_CLOSE = "com.softwareupdate.action.ACTION_CLOSE";

    /**
     * Constant to denote popup do not show again button action
     */
    private static final String ACTION_DO_NOT_SHOW_AGAIN = "com.softwareupdate.action.ACTION_DO_NOT_SHOW_AGAIN";

    /**
     * Instance of SoftwareUpdateData.
     */
    private static SoftwareUpdateData sSoftwareUpdateData;

    /**
     * Constant to denote popup display status.
     */
    private int mDisplayStatus = -1;

    /**
     * Instance of device screen size
     */
    private int mScreenSize;

    /**
     * Instance of WifiSoftwareUpdateConfigurationPopupListener.
     */
    private WifiSoftwareUpdateConfigurationPopupListener mWifiSoftwareUpdateConfigurationPopupListener = new
            WifiSoftwareUpdateConfigurationPopupListener();

    /**
     * Instance of WifiSoftwareUpdateConfigurationPopupReceiver.
     */
    private WifiSoftwareUpdateConfigurationPopupReceiver mWifiSoftwareUpdateConfigurationPopupReceiver;

    /**
     * @brief Constructor for SoftwareUpdateWifiConfigurationPopupReceiver.
     * @param context : Instance of context.
     */
    public WifiSoftwareUpdateConfigurationPopup(Context context) {
        super(context);
        mWifiSoftwareUpdateConfigurationPopupReceiver = new WifiSoftwareUpdateConfigurationPopupReceiver();
        sDriverDistractionPresenter.addView(this);
        mScreenSize = FotaUtilities.getScreenSize(mContext);
        registerReceiver();
    }

    /**
     * @brief Method used to register mPopupHandlingReceiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_YES);
        intentFilter.addAction(ACTION_NO);
        intentFilter.addAction(ACTION_CLOSE);
        intentFilter.addAction(ACTION_DO_NOT_SHOW_AGAIN);
        if (mContext != null) {
            mContext.registerReceiver(mWifiSoftwareUpdateConfigurationPopupReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mWifiSoftwareUpdateConfigurationPopupReceiver);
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
        sLogUtility.info(FotaHmiLogIds.WIFISWCONFIGURATIONPOPUP_DDSTATUS,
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
            sSoftwareUpdateData = softwareUpdateData;

            String setTitle = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_OVER_WIFI_TEXT);

            String softwareUpdateConfigurationMessage = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_CONFIGURATION_TEXT);

            String softwareUpdateConfigurationPrompt = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_CONFIGURATION_PROMPT_TEXT);

            String textYesButton = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_YES_BUTTON_TEXT);

            String textNoButton = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_NO_BUTTON_TEXT);

            String textDoNotShowAgainButton = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_DO_NOT_SHOW_AGAIN_BUTTON_TEXT);

            //Setting Click event for Yes button.
            final Intent yesButtonIntent = PopupManager.getInstance().createIntent();
            yesButtonIntent.setClass(mContext, WifiSoftwareUpdateConfigurationPopupReceiver.class);
            yesButtonIntent.setAction(ACTION_YES);
            final PendingIntent yesButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    FotaHmiConstants.POPUP_REQUEST_CODE, yesButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            //Setting Click event for No button.
            final Intent noButtonIntent = PopupManager.getInstance().createIntent();
            noButtonIntent.setClass(mContext, WifiSoftwareUpdateConfigurationPopupReceiver.class);
            noButtonIntent.setAction(ACTION_NO);
            final PendingIntent noButtonIntentPendingIntent = PendingIntent.getBroadcast(mContext,
                    FotaHmiConstants.POPUP_REQUEST_CODE, noButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            //Setting Click event for Do Not Show Again button.
            final Intent doNotShowAgainButtonIntent = PopupManager.getInstance().createIntent();
            doNotShowAgainButtonIntent.setClass(mContext, WifiSoftwareUpdateConfigurationPopupReceiver.class);
            doNotShowAgainButtonIntent.setAction(ACTION_DO_NOT_SHOW_AGAIN);
            final PendingIntent doNotShowAgainButtonIntentPendingIntent = PendingIntent.getBroadcast(mContext,
                    FotaHmiConstants.POPUP_REQUEST_CODE, doNotShowAgainButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            //Setting Click event for Close button.
            final Intent closeButtonIntent = PopupManager.getInstance().createIntent();
            closeButtonIntent.setClass(mContext, WifiSoftwareUpdateConfigurationPopupReceiver.class);
            closeButtonIntent.setAction(ACTION_CLOSE);
            final PendingIntent closeButtonIntentPendingIntent = PendingIntent.getBroadcast(mContext,
                    FotaHmiConstants.POPUP_REQUEST_CODE, closeButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            int[] buttonIds;
            RemoteViews views;
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .three_button_popup_software_update);
                views.setTextViewText(R.id.text_view_title, setTitle);
                views.setTextViewText(R.id.text_view_message1, softwareUpdateConfigurationMessage);
                views.setTextViewText(R.id.text_view_message2, softwareUpdateConfigurationPrompt);
                views.setTextViewText(R.id.button_one, textYesButton);
                views.setTextViewText(R.id.button_two, textNoButton);
                views.setTextViewText(R.id.button_three, textDoNotShowAgainButton);
                views.setOnClickPendingIntent(R.id.button_one, yesButtonPendingIntent);
                views.setOnClickPendingIntent(R.id.button_two, noButtonIntentPendingIntent);
                views.setOnClickPendingIntent(R.id.button_three, doNotShowAgainButtonIntentPendingIntent);
                views.setOnClickPendingIntent(R.id.image_view_icon_close, closeButtonIntentPendingIntent);
                buttonIds = new int[]{ R.id.button_one, R.id.button_two, R.id.button_three, R.id
                        .image_view_icon_close };
            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .wifi_softwareupdate_configuration_popup);
                views.setTextViewText(R.id.text_software_update, setTitle);
                views.setTextViewText(R.id.software_update_configuration_message, softwareUpdateConfigurationMessage);
                views.setTextViewText(R.id.software_update_configuration_prompt, softwareUpdateConfigurationPrompt);
                views.setTextViewText(R.id.button_yes, textYesButton);
                views.setTextViewText(R.id.button_no, textNoButton);
                views.setTextViewText(R.id.button_do_not_show_again, textDoNotShowAgainButton);
                views.setOnClickPendingIntent(R.id.button_yes, yesButtonPendingIntent);
                views.setOnClickPendingIntent(R.id.button_no, noButtonIntentPendingIntent);
                views.setOnClickPendingIntent(R.id.button_do_not_show_again, doNotShowAgainButtonIntentPendingIntent);
                views.setOnClickPendingIntent(R.id.linear_layout_image_close, closeButtonIntentPendingIntent);
                buttonIds = new int[]{ R.id.button_yes, R.id.button_no, R.id.button_do_not_show_again, R.id
                        .linear_layout_image_close };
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
                    .showPopup(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_WIFI_CONFIGURATION,
                    reqInfo, mWifiSoftwareUpdateConfigurationPopupListener);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(noButtonIntent);
            intentList.add(yesButtonIntent);
            intentList.add(closeButtonIntent);
            intentList.add(doNotShowAgainButtonIntent);
            mPopupServicePresenter.registerIntent(intentList, mPopupReceiptNumber);
            sLogUtility.info(FotaHmiLogIds.WIFISWCONFIGURATION_POPUP_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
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
            mPopupServicePresenter.dismissPopup(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_WIFI_CONFIGURATION);
        }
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

            sLogUtility.info(FotaHmiLogIds.WIFISWCONFIGURATION_VEHICLEMOTIONSTATECHANGED,
                    " Driver distraction is enabled",
                    FotaHmiConstants.TAG + " Driver distraction is enabled");

            SoftwareUpdateDriverDistractionPopup softwareUpdateDriverDistractionPopup
                    = new SoftwareUpdateDriverDistractionPopup(mContext);
            softwareUpdateDriverDistractionPopup.show(new Object());
            dismissPopup();
        } else {
            //Do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief SoftwareUpdateWifiConfigurationPopupReceiver is used to handle button events.
     */
    public static class WifiSoftwareUpdateConfigurationPopupReceiver extends BroadcastReceiver {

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
                sLogUtility.info(FotaHmiLogIds.WIFISWCONFIGURATIONPOPUP_RECEIPT_NUMBER,
                        receiptNumber,
                        FotaHmiConstants.TAG + " Received receipt number " + receiptNumber);
                sLogUtility.info(FotaHmiLogIds.WIFISWCONFIGURATIONPOPUP_INTENT_RECEIVED,
                        intent.getAction(),
                        FotaHmiConstants.TAG + " Intent Received " + intent.getAction());
                if (intent.getAction().equals(ACTION_YES)) {
                    sLogUtility.info(FotaHmiLogIds.WIFI_SW_UPDATE_WIFI_CONFIG_YES_CLICK);
                    Intent wifiIntent = context.getPackageManager()
                            .getLaunchIntentForPackage(FotaHmiConstants.PACKAGE_WIFICLIENTSETTINGS);
                    if (wifiIntent != null) {
                        wifiIntent.putExtra("statusCode", "no_tbm");
                        wifiIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        context.startActivity(wifiIntent);
                    }
                } else if (intent.getAction().equals(ACTION_NO)) {
                    sLogUtility.info(FotaHmiLogIds.WIFI_SW_UPDATE_WIFI_CONFIG_NO_CLICK);
                    openWifiSettingsPopup(context);
                } else if (intent.getAction().equals(ACTION_DO_NOT_SHOW_AGAIN)) {
                    sLogUtility.info(FotaHmiLogIds.WIFI_SW_UPDATE_WIFI_CONFIG_DONOTSHOW_CLICK);
                    Intent newIntent = new Intent();
                    newIntent.setAction(Const.ACTION_OTA_UPDATE_DO_NOT_SHOW_AGAIN);
                    newIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
                    context.sendBroadcast(newIntent);
                    sLogUtility.info(FotaHmiLogIds.WIFI_SW_UPDATE_SENDING_DO_NOT_SHOW_AGAIN_FROM_CONFIG_POPUP,
                            "Sending DO_NOT_SHOW_AGAIN Intent",
                            FotaHmiConstants.TAG + " Sending DO_NOT_SHOW_AGAIN Intent");
                    openWifiSettingsPopup(context);
                } else if (intent.getAction().equals(ACTION_CLOSE)) {
                    sLogUtility.info(FotaHmiLogIds.WIFI_SW_UPDATE_WIFI_CONFIG_CLOSE_CLICK);
                    Intent newIntent = new Intent();
                    newIntent.setAction(Const.ACTION_OTA_UPDATE_CONFIG_CANCELED);
                    newIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
                    context.sendBroadcast(newIntent);
                    sLogUtility.info(FotaHmiLogIds.WIFI_SW_UPDATE_SENDING_CANCELED_ON_CLOSE_FROM_CONFIG_POPUP,
                            "Sending CANCELED Intent from Config Popup On Close click",
                            FotaHmiConstants.TAG + " Sending CANCELED Intent from Config Popup On Close click");
                } else {
                    // Do Nothing
                }
            }
            SoftwareUpdatePopupPresenter.getInstance()
                    .dismissPopup(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_WIFI_CONFIGURATION);
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to show wifi settings popup
         * @param context : Instance of context.
         */
        public void openWifiSettingsPopup(Context context) {
            WifiSoftwareUpdateSettingsPopup wifiSoftwareUpdateSettingsPopup = new
                    WifiSoftwareUpdateSettingsPopup(context.getApplicationContext());
            wifiSoftwareUpdateSettingsPopup.show(new SoftwareUpdateData());
        }
    }

    /**
     * @brief WifiSoftwareUpdateConfigurationPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class WifiSoftwareUpdateConfigurationPopupListener implements ExtPopupNotificationListener {
        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            sLogUtility.info(FotaHmiLogIds.WIFISWCONFIGURATION_STATE_CHANGE_PARAM,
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
                    newIntent.setAction(Const.ACTION_OTA_UPDATE_CONFIG_CANCELED);
                    newIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
                    mContext.sendBroadcast(newIntent);
                    sLogUtility.info(FotaHmiLogIds.WIFI_SW_UPDATE_SENDING_CANCELED_FROM_CONFIG_POPUP,
                            "Sending CANCELED Intent from Config Popup",
                            FotaHmiConstants.TAG + " Sending CANCELED Intent from Config Popup");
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
}
