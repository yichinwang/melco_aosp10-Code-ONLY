/**
 * @file WifiSoftwareUpdateInstallDonePopup.java
 * @brief WifiSoftwareUpdateInstallDonePopup is used to show usb software update installation done message popup,
 * SID:Software_Update_PU0303.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Roney Joseph
 */

package com.mitsubishielectric.ahu.app.fotahmi.presentation.view;

import static com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants.TAG;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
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
 * @brief WifiSoftwareUpdateInstallDonePopup is used to show software update via usb installation done message popup.
 */
public class WifiSoftwareUpdateInstallDonePopup extends SoftwareUpdateBasePopupHandler
        implements IDriverDistractionView {
    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 0;

    /**
     * Constant to denote update popup what's new button action
     */
    private static final String ACTION_UPDATE_WHATS_NEW = "com.softwareupdate.action.UPDATE_WHATS_NEW";

    /**
     * Constant to denote update popup Close button action
     */
    private static final String ACTION_CLOSE = "com.softwareupdate.action.ACTION_CLOSE";

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);

    /**
     * Instance of SoftwareUpdateData.
     */
    private static SoftwareUpdateData sSoftwareUpdateData;

    /**
     * Boolean value to denote intent status.
     */
    private static boolean sButtonActionStatus = false;

    /**
     * Constant to denote popup display status.
     */
    private int mDisplayStatus = -1;

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentCode = 0;

    /**
     * Instance of UsbSoftwareUpdateInstallDonePopupListener.
     */
    private SoftwareUpdateInstallDonePopupListener mSoftwareUpdateInstallDonePopupListener = new
            SoftwareUpdateInstallDonePopupListener();

    /**
     * Instance of WifiSoftwareUpdateInstallDonePopupReceiver.
     */
    private WifiSoftwareUpdateInstallDonePopupReceiver mWifiSoftwareUpdateInstallDonePopupReceiver;

    /**
     * @brief Constructor for WifiSoftwareUpdateInstallDonePopup.
     * @param context : Instance of context.
     */
    public WifiSoftwareUpdateInstallDonePopup(Context context) {
        super(context);
        mWifiSoftwareUpdateInstallDonePopupReceiver = new WifiSoftwareUpdateInstallDonePopupReceiver();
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
        intentFilter.addAction(ACTION_UPDATE_WHATS_NEW);
        intentFilter.addAction(ACTION_CLOSE);
        if (mContext != null) {
            mContext.registerReceiver(mWifiSoftwareUpdateInstallDonePopupReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mWifiSoftwareUpdateInstallDonePopupReceiver);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "SoftwareUpdateInstallDonePopUp unRegisterReceiver mContext is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check vehicle is in motion or not
     */
    @Override
    public void show(Object data) {
        TraceLog.entryLog();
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
        if (data != null && mContext != null && data instanceof SoftwareUpdateData) {
            SoftwareUpdateData softwareUpdateData = (SoftwareUpdateData) data;
            sSoftwareUpdateData = softwareUpdateData;
            String setTitle = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_TITLE);
            String setInstallDoneText = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateUsb.POPUP_SOFTWARE_UPDATE_COMPLETION_MESSAGE_TEXT);
            String textOkButton = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_OK_BUTTON_TEXT);
            String textWhatsNewButton = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_WHATSNEW_BUTTON_TEXT);
            // Click event for Ok button.
            final Intent okButtonIntent = PopupManager.getInstance().createIntent();
            okButtonIntent.setClass(mContext, WifiSoftwareUpdateInstallDonePopupReceiver.class);
            okButtonIntent.setAction(ACTION_CLOSE);
            final PendingIntent okButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode++, okButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            // Click event for whatsNew button.
            final Intent whatsNewIntent = PopupManager.getInstance().createIntent();
            whatsNewIntent.setClass(mContext, WifiSoftwareUpdateInstallDonePopupReceiver.class);
            whatsNewIntent.setAction(ACTION_UPDATE_WHATS_NEW);
            final PendingIntent whatsNewIntentPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode++, whatsNewIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            // Click event for Close button.
            final Intent closeButtonIntent = PopupManager.getInstance().createIntent();
            closeButtonIntent.setClass(mContext, WifiSoftwareUpdateInstallDonePopupReceiver.class);
            closeButtonIntent.setAction(ACTION_CLOSE);
            final PendingIntent closeButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode++, closeButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            int[] buttonIds;
            RemoteViews views;
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                views = new RemoteViews(mContext.getPackageName(), R.layout.two_button_popup_with_one_message);
                views.setTextViewText(R.id.text_view_title, setTitle);
                views.setTextViewText(R.id.text_view_message1, setInstallDoneText);
                views.setTextViewText(R.id.button_one, textOkButton);
                views.setTextViewText(R.id.button_two, textWhatsNewButton);
                views.setOnClickPendingIntent(R.id.button_one, okButtonPendingIntent);
                views.setOnClickPendingIntent(R.id.button_two, whatsNewIntentPendingIntent);
                views.setViewVisibility(R.id.image_view_icon_close, View.INVISIBLE);
                buttonIds = new int[]{R.id.button_one, R.id.button_two};
            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .wifi_installdone_popup);
                views.setTextViewText(R.id.text_software_update, setTitle);
                views.setTextViewText(R.id.text_view_software_update_install_done_details, setInstallDoneText);
                views.setTextViewText(R.id.button_software_update_installdone_ok, textOkButton);
                views.setTextViewText(R.id.button_software_update_installdone_whats_new, textWhatsNewButton);
                views.setOnClickPendingIntent(R.id.button_software_update_installdone_ok, okButtonPendingIntent);
                views.setOnClickPendingIntent(R.id.button_software_update_installdone_whats_new,
                        whatsNewIntentPendingIntent);
                views.setOnClickPendingIntent(R.id.linear_layout_image_close,
                        closeButtonPendingIntent);
                buttonIds = new int[] {
                    R.id.button_software_update_installdone_whats_new,
                    R.id.button_software_update_installdone_ok,
                    R.id.linear_layout_image_close};
            }
            int driverDistractionStatus = sDriverDistractionPresenter.getDriverDistractionStatus();
            if (driverDistractionStatus == FotaStringConstants.JudgmentState.RESTRICTED) {
                Drawable drawable = mContext.getResources()
                        .getDrawable(hmi.common.resources.R.drawable.popup_generic_left_bt_bg_disabled);
                if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                    views.setInt(R.id.button_two, "setBackgroundResource",
                            hmi.common.resources.R.drawable.popup_generic_right_bt_bg_disabled);
                    views.setTextColor(R.id.button_two, mContext.getResources()
                            .getColor(hmi.common.resources.R.color
                                    .color_popup_generic_right_bt_disabled_fg_text_color_1));
                } else {
                    views.setInt(R.id.button_software_update_installdone_whats_new, "setBackgroundResource",
                            hmi.common.resources.R.drawable.popup_generic_right_bt_bg_disabled);
                    views.setTextColor(R.id.button_software_update_installdone_whats_new, mContext.getResources()
                            .getColor(hmi.common.resources.R.color
                                    .color_popup_generic_right_bt_disabled_fg_text_color_1));
                }
            }

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_CANCELED)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT).setContent(views).setUserOperation(true)
                    .setCanceledOnTouchOutside(true);

            reqInfo.setOperationEnabledParts(buttonIds);
            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_INSTALL_DONE,
                            reqInfo, mSoftwareUpdateInstallDonePopupListener);
            sLogUtility.info(FotaHmiLogIds.WIFISWINSTALLDONEPOPUP_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
                    "mPopupReceiptNumber = " + mPopupReceiptNumber);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(whatsNewIntent);
            intentList.add(okButtonIntent);
            intentList.add(closeButtonIntent);
            mPopupServicePresenter.registerIntent(intentList, mPopupReceiptNumber);
            sButtonActionStatus = false;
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
            mPopupServicePresenter.dismissPopup(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_INSTALL_DONE);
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
        ExtPopupUpdateInfo updateInfo = new ExtPopupUpdateInfo();
        updateInfo.setOperationEnabled(true);
        Bundle bundleImage = new Bundle();
        Bundle bundleText = new Bundle();
        if (mContext != null) {
            int mBtnwidth = mContext.getResources().getInteger(R.integer.popup_btn_width);
            int mBtnheight = mContext.getResources().getInteger(R.integer.popup_btn_height);
            if (state == ERestrictionState.RESTRICTED && (mDisplayStatus == PopupConstants.DISPLAY_STATUS_REMAIN
                    || mDisplayStatus == PopupConstants.DISPLAY_STATUS_SHOW)) {
                sLogUtility.info(FotaHmiLogIds.WIFISWINSTALLDONEPOPUP_VEHICLEMOTIONSTATECHANGED,
                        " Driver distraction is enabled",
                        FotaHmiConstants.TAG + " Driver distraction is enabled");
                Drawable drawable = mContext.getResources()
                        .getDrawable(hmi.common.resources.R.drawable.popup_generic_right_bt_bg_disabled);
                Bitmap bitmapDisable = convertToBitmap(drawable, mBtnwidth, mBtnheight);
                if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                    bundleText.putInt(String.valueOf(R.id.button_two), mContext.getResources()
                            .getColor(hmi.common.resources.R.color
                                    .color_popup_generic_right_bt_disabled_fg_text_color_1));
                    bundleImage.putParcelable(String.valueOf(R.id.button_two), bitmapDisable);
                } else {
                    bundleText.putInt(String.valueOf(R.id.button_software_update_installdone_whats_new),
                            mContext.getResources()
                                    .getColor(hmi.common.resources.R.color
                                            .color_popup_generic_right_bt_disabled_fg_text_color_1));
                    bundleImage.putParcelable(String.valueOf(R.id.button_software_update_installdone_whats_new),
                            bitmapDisable);
                }

                updateInfo.setTextColor(bundleText);
                updateInfo.setDisplayBackgroundImages(bundleImage);
            } else {
                Drawable drawable = mContext.getResources()
                        .getDrawable(hmi.common.resources.R.drawable.popup_generic_right_bt_bg_active);
                Bitmap bitmapEnable = convertToBitmap(drawable, mBtnwidth, mBtnheight);

                if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                    bundleText.putInt(String.valueOf(R.id.button_two), mContext.getResources()
                            .getColor(hmi.common.resources.R.color
                                    .color_popup_generic_right_bt_active_fg_text_color_1));
                    bundleImage.putParcelable(String.valueOf(R.id.button_two), bitmapEnable);
                } else {
                    bundleText.putInt(String.valueOf(R.id.button_software_update_installdone_whats_new),
                            mContext.getResources()
                                    .getColor(hmi.common.resources.R.color
                                            .color_popup_generic_right_bt_active_fg_text_color_1));
                    bundleImage.putParcelable(String.valueOf(R.id.button_software_update_installdone_whats_new),
                            bitmapEnable);
                }
                updateInfo.setTextColor(bundleText);
                updateInfo.setDisplayBackgroundImages(bundleImage);
            }
            int receiptNumber = mPopupServicePresenter
                    .getReceiptNumber(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_INSTALL_DONE);
            boolean ret = mPopupServicePresenter.updatePopup(receiptNumber, updateInfo);
            sLogUtility.info(FotaHmiLogIds.POPUP_VEHICLEMOTIONSTATECHANGED_RECEIPTNUM,
                    FotaHmiConstants.TAG + " state: " + state
                            + " mPopupReceiptNumber: " + mPopupReceiptNumber + "updatePopup status ret: " + ret);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "SoftwareUpdateInstallDonePopUp onVehicleMotionStateChanged mContext is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief WifiSoftwareUpdateInstallDonePopupReceiver is used to handle button events.
     */
    public static class WifiSoftwareUpdateInstallDonePopupReceiver extends BroadcastReceiver {
        /**
         * @brief Method used to handle receiving events.
         * @param context : Instance of Context.
         * @param intent : Instance of Intent.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null) {
                sButtonActionStatus = true;
                int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
                sLogUtility.info(FotaHmiLogIds.WIFISWINSTALLDONEPOPUP_RECEIPT_NUMBER,
                        receiptNumber,
                        FotaHmiConstants.TAG + " Received receipt number " + receiptNumber);
                sLogUtility.info(FotaHmiLogIds.WIFISWINSTALLDONEPOPUP_INTENT_RECEIVED,
                        intent.getAction(),
                        FotaHmiConstants.TAG + " Intent Received " + intent.getAction());
                if (receiptNumber != FotaHmiConstants.INVALID_RECEIPT_NUMBER) {
                    if (intent.getAction().equals(ACTION_UPDATE_WHATS_NEW)) {
                        int driverDistractionStatus = sDriverDistractionPresenter.getDriverDistractionStatus();
                        if (driverDistractionStatus == FotaStringConstants.JudgmentState.RESTRICTED) {
                            FotaAudioModeManager.getInstance().playErrorTone();
                            if (!SoftwareUpdatePopupPresenter.getInstance()
                                    .isShowing(FotaHmiConstants.POPUP_SOFTWARE_UPDATE_WHATS_NEW)) {
                                SoftwareUpdateDriverDistractionPopup softwareUpdateDriverDistractionPopup
                                        = new SoftwareUpdateDriverDistractionPopup(context.getApplicationContext());
                                softwareUpdateDriverDistractionPopup.showPopup(new SoftwareUpdateData());
                            }
                        } else {
                            FotaAudioModeManager.getInstance().playDefaultConfirmationTone();
                            SoftwareUpdateWhatsNewPopup softwareUpdateWhatsNewPopup = new
                                    SoftwareUpdateWhatsNewPopup(context.getApplicationContext());
                            softwareUpdateWhatsNewPopup.show(sSoftwareUpdateData);
                        }
                    } else if (intent.getAction().equals(ACTION_CLOSE)) {
                        Intent responseIntent = new Intent();
                        responseIntent.setAction(Const.ACTION_OTA_UPDATE_COMPLETE_RESPONSE);
                        responseIntent.addCategory(sSoftwareUpdateData.getCategory());
                        context.sendBroadcast(responseIntent, FotaHmiConstants.FOTA_BROADCAST_PERMISSION);
                        sLogUtility.info(FotaHmiLogIds.SWINSTALLDONEPOPUP_COMPLETE_CATEGORY,
                                sSoftwareUpdateData.getCategory(),
                                FotaHmiConstants.TAG + " category " + sSoftwareUpdateData.getCategory());
                    }
                    SoftwareUpdatePopupPresenter.getInstance()
                            .dismissPopup(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_INSTALL_DONE);
                }
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief SoftwareUpdateInstallDonePopupListener is used to handle ExtPopupNotificationListener.
     */
    public class SoftwareUpdateInstallDonePopupListener implements ExtPopupNotificationListener {
        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            int val = (sButtonActionStatus) ? 1 : 0;
            sLogUtility.info(FotaHmiLogIds.WIFISWINSTALLDONEPOPUP_STATE_CHANGE_PARAM,
                    new Integer[]{displayStatus, extInfo, receiptNumber, val},
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "], "
                            + "val = [" + val + "]");
            mDisplayStatus = displayStatus;
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                if (!sButtonActionStatus) {
                    Intent responseIntent = new Intent();
                    responseIntent.setAction(Const.ACTION_OTA_UPDATE_COMPLETE_RESPONSE);
                    responseIntent.addCategory(sSoftwareUpdateData.getCategory());
                    mContext.sendBroadcast(responseIntent, FotaHmiConstants.FOTA_BROADCAST_PERMISSION);
                    sLogUtility.info(FotaHmiLogIds.SWINSTALLDONEPOPUP_COMPLETE_CATEGORY,
                            sSoftwareUpdateData.getCategory(),
                            FotaHmiConstants.TAG + " category " + sSoftwareUpdateData.getCategory());
                } else {
                    sLogUtility.info(
                            FotaHmiLogIds.SWINSTALLDONEPOPUP_STATE_CHANGE_PARAM_BUTTON_IS_PRESSED_NOT_SENDING_RESPONSE,
                            new Integer[]{val}, "val = [" + val + "]");
                }
                unRegisterReceiver();
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Drawable convert to bitmap
     */
    Bitmap convertToBitmap(Drawable drawable, int widthPixels, int heightPixels) {

        Bitmap mutableBitmap = Bitmap.createBitmap(widthPixels, heightPixels, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(mutableBitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        Bitmap emptyBitmap = Bitmap.createBitmap(mutableBitmap.getWidth(),
                mutableBitmap.getHeight(), mutableBitmap.getConfig());
        if (mutableBitmap.sameAs(emptyBitmap)) {
            // myBitmap is empty/blank
            TraceLog.log(Log.WARN, TAG, "convertToBitmap = empty "
                    + emptyBitmap);
        } else {
            TraceLog.log(Log.WARN, TAG, "convertToBitmap = not empty ");
        }
        return mutableBitmap;
    }
}