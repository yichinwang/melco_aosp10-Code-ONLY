/**
 * @file        UsbSoftwareUpdateAvailablePopup.java
 * @brief       UsbSoftwareUpdateAvailablePopup is used to show usb software update available popup,
 *              SID:Software_Update_PU0154.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Roney Joseph
 */

package com.mitsubishielectric.ahu.app.fotahmi.presentation.view;

import static com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants.TAG;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.AUDIO_MODE_MANAGER;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.IBinder;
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
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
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




/**
 * @brief UsbSoftwareUpdateAvailablePopup is used to show software update available popup.
 */
public class UsbSoftwareUpdateAvailablePopup extends SoftwareUpdateBasePopupHandler implements IDriverDistractionView {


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
    private static final String ACTION_UPDATE_NOW = "com.softwareupdate.action.UPDATE_NOW";

    /**
     * Constant to denote update popup decline button action
     */
    private static final String ACTION_DECLINE = "com.softwareupdate.action.DECLINE";

    /**
     * Constant to denote update popup close button action
     */
    private static final String ACTION_CLOSE = "com.softwareupdate.action.ACTION_CLOSE";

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
     * Instance of UsbSoftwareUpdateAvailablePopupListener.
     */
    private UsbSoftwareUpdateAvailablePopupListener mUsbSoftwareUpdateAvailablePopupListener = new
            UsbSoftwareUpdateAvailablePopupListener();

    /**
     * Instance of SoftwareUpdateUsbAvailablePopupReceiver.
     */
    private UsbSoftwareUpdateAvailablePopupReceiver mUsbSoftwareUpdateAvailablePopupReceiver;

    /**
     * @brief Constructor for UsbSoftwareUpdateAvailablePopup.
     * @param context : Instance of context.
     */
    public UsbSoftwareUpdateAvailablePopup(Context context) {
        super(context);
        mUsbSoftwareUpdateAvailablePopupReceiver = new UsbSoftwareUpdateAvailablePopupReceiver();
        sDriverDistractionPresenter.addView(this);
        mScreenSize = FotaUtilities.getScreenSize(mContext);
        registerReceiver();
    }

    /**
     * @brief Method used to register mSoftwareUpdateUsbAvailablePopupReceiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_UPDATE_NOW);
        intentFilter.addAction(ACTION_DECLINE);
        intentFilter.addAction(ACTION_CLOSE);
        if (mContext != null) {
            mContext.registerReceiver(mUsbSoftwareUpdateAvailablePopupReceiver, intentFilter);
            sLogUtility.info(FotaHmiLogIds.USB_SW_UPDATE_AVAILABLE_POPUP_REGISTER_RECEIVER);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mUsbSoftwareUpdateAvailablePopupReceiver);
            sLogUtility.info(FotaHmiLogIds.USB_SW_UPDATE_AVAILABLE_POPUP_UNREGISTER_RECEIVER);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "UsbSoftwareUpdateAvailablePopUp unRegisterReceiver mContext is null");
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
            String setTitle = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_TITLE);

            String mTextUpdateMessage1 = FotaUtilities
                    .getResourceString(mContext, FotaStringConstants
                            .SoftwareUpdateUsb.SOFTWARE_UPDATE_AVAILABLE_DETAIL);

            String mTextUpdateMessage2;
            if (SoftwareUpdateData.getEcallValue() == FotaHmiConstants.ECALL_BUTTON_VALUE_ZERO) {
                mTextUpdateMessage2 = FotaUtilities.getResourceString(mContext,
                        FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_PREREQUISITES);
            } else {
                mTextUpdateMessage2 = FotaUtilities.getResourceString(mContext,
                        FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_PREREQUISITES_EMEA);
            }

            String mTextUpdateNowbutton = FotaUtilities
                    .getResourceString(mContext, FotaStringConstants
                            .SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_UPDATE_NOW);

            String mTextDeclineButton = FotaUtilities
                    .getResourceString(mContext, FotaStringConstants
                            .SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_DECLINE);

            // Click event for updateNow button.
            final Intent updateNowIntent = PopupManager.getInstance().createIntent();
            updateNowIntent.setClass(mContext, UsbSoftwareUpdateAvailablePopupReceiver.class);
            updateNowIntent.setAction(ACTION_UPDATE_NOW);
            final PendingIntent updateNowPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode++, updateNowIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);


            // Click event for Decline button.
            final Intent declineIntent = PopupManager.getInstance().createIntent();
            declineIntent.setClass(mContext, UsbSoftwareUpdateAvailablePopupReceiver.class);
            declineIntent.setAction(ACTION_DECLINE);
            final PendingIntent declineIntentPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode++, declineIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            // Click event for Close button.
            final Intent closeButtonIntent = PopupManager.getInstance().createIntent();
            closeButtonIntent.setClass(mContext, UsbSoftwareUpdateAvailablePopupReceiver.class);
            closeButtonIntent.setAction(ACTION_CLOSE);
            final PendingIntent closeButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode++, closeButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            int[] buttonIds;
            RemoteViews views;
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .two_button_popup);
                views.setTextViewText(R.id.text_view_title, setTitle);
                views.setTextViewText(R.id.text_view_message1, mTextUpdateMessage1);
                views.setTextViewText(R.id.text_view_message2, mTextUpdateMessage2);
                views.setTextViewText(R.id.button_one, mTextUpdateNowbutton);
                views.setTextViewText(R.id.button_two, mTextDeclineButton);
                buttonIds = new int[]{R.id.button_one, R.id.button_two, R.id.image_view_icon_close};
                views.setOnClickPendingIntent(R.id.button_one, updateNowPendingIntent);
                views.setOnClickPendingIntent(R.id.button_two, declineIntentPendingIntent);
                views.setOnClickPendingIntent(R.id.image_view_icon_close, closeButtonPendingIntent);
            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .usb_softwareupdate_available_popup);
                views.setTextViewText(R.id.text_software_update, setTitle);
                views.setTextViewText(R.id.text_view_software_update_available_details, mTextUpdateMessage1);
                views.setTextViewText(R.id.text_update_message2, mTextUpdateMessage2);
                views.setTextViewText(R.id.button_update_now, mTextUpdateNowbutton);
                views.setTextViewText(R.id.button_decline_update, mTextDeclineButton);
                buttonIds = new int[]{R.id.button_update_now, R.id.button_decline_update,
                    R.id.linear_layout_image_close};
                views.setOnClickPendingIntent(R.id.button_update_now, updateNowPendingIntent);
                views.setOnClickPendingIntent(R.id.button_decline_update, declineIntentPendingIntent);
                views.setOnClickPendingIntent(R.id.linear_layout_image_close, closeButtonPendingIntent);
            }

            int driverDistractionStatus = sDriverDistractionPresenter.getDriverDistractionStatus();
            if (driverDistractionStatus == FotaStringConstants.JudgmentState.RESTRICTED) {
                Drawable drawable = mContext.getResources()
                        .getDrawable(hmi.common.resources.R.drawable.popup_generic_left_bt_bg_disabled);
                if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                    views.setInt(R.id.button_one, "setBackgroundResource",
                            hmi.common.resources.R.drawable.popup_generic_left_bt_bg_disabled);
                    views.setTextColor(R.id.button_one, mContext.getResources()
                            .getColor(hmi.common.resources.R.color
                                    .color_popup_generic_left_bt_disabled_fg_text_color_1));
                } else {
                    views.setInt(R.id.button_update_now, "setBackgroundResource",
                            hmi.common.resources.R.drawable.popup_generic_left_bt_bg_disabled);
                    views.setTextColor(R.id.button_update_now, mContext.getResources()
                            .getColor(hmi.common.resources.R.color
                                    .color_popup_generic_left_bt_disabled_fg_text_color_1));
                }
            }

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT).setContent(views).setUserOperation(true)
                    .setCanceledOnTouchOutside(true);

            reqInfo.setOperationEnabledParts(buttonIds);

            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_AVAILABLE,
                    reqInfo, mUsbSoftwareUpdateAvailablePopupListener);
            sLogUtility.info(FotaHmiLogIds.USBSWAVAILABLEPOPUP_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
                    "mPopupReceiptNumber = " + mPopupReceiptNumber);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(updateNowIntent);
            intentList.add(declineIntent);
            intentList.add(closeButtonIntent);
            mPopupServicePresenter.registerIntent(intentList, mPopupReceiptNumber);
            sButtonActionStatus = false;

            sLogUtility.info(FotaHmiLogIds.USB_SW_UPDATE_AVAILABLE_POPUP_SHOWN);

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
            mPopupServicePresenter.dismissPopup(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_AVAILABLE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief UsbSoftwareUpdateAvailablePopupReceiver is used to handle button events.
     */
    public static class UsbSoftwareUpdateAvailablePopupReceiver extends BroadcastReceiver {

        /**
         * @brief Method used to handle receiving events.
         * @param context : Instance of Context.
         * @param intent : Instance of Intent.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            sButtonActionStatus = true;
            if (intent != null) {
                int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
                sLogUtility.info(FotaHmiLogIds.USBSWAVAILABLEPOPUP_RECEIPT_NUMBER,
                        receiptNumber,
                        FotaHmiConstants.TAG + " Received receipt number " + receiptNumber);
                sLogUtility.info(FotaHmiLogIds.USBSWAVAILABLEPOPUP_INTENT_RECEIVED,
                        intent.getAction(),
                        FotaHmiConstants.TAG + " Intent Received " + intent.getAction());
                if (receiptNumber != FotaHmiConstants.INVALID_RECEIPT_NUMBER) {
                    if (intent.getAction().equals(ACTION_UPDATE_NOW)) {
                        int driverDistractionStatus = sDriverDistractionPresenter.getDriverDistractionStatus();
                        if (driverDistractionStatus == FotaStringConstants.JudgmentState.RESTRICTED) {
                            sLogUtility.info(FotaHmiLogIds.USBSWAVAILABLEPOPUP_DRIVER_DISTRACTION_ENABLED);
                            FotaAudioModeManager.getInstance().playErrorTone();
                            SoftwareUpdateIgnitionOffPopup softwareUpdateIgnitionOffPopup = new
                                    SoftwareUpdateIgnitionOffPopup(context.getApplicationContext());
                            softwareUpdateIgnitionOffPopup.show(new SoftwareUpdateData());
                        } else {
                            Intent newIntent = new Intent();
                            newIntent.setAction(Const.ACTION_OTA_UPDATE_NOW_ACCEPTED);
                            newIntent.addCategory(Const.CATEGORY_USB_UPDATE);
                            sLogUtility.info(FotaHmiLogIds.USBSWAVAILABLEPOPUP_ACTION_USER_ACCEPTED_SENDING);
                            context.sendBroadcast(newIntent, FotaHmiConstants.FOTA_BROADCAST_PERMISSION);
                            FotaAudioModeManager.getInstance().playDefaultConfirmationTone();
                            UsbSoftwareUpdateDisclaimerPopup usbSoftwareUpdateDisclaimerPopup = new
                                    UsbSoftwareUpdateDisclaimerPopup(context.getApplicationContext());
                            usbSoftwareUpdateDisclaimerPopup.show(new SoftwareUpdateData());
                        }
                    } else if (intent.getAction().equals(ACTION_DECLINE)
                            || intent.getAction().equals(ACTION_CLOSE)) {
                        Intent newIntent = new Intent();
                        newIntent.setAction(Const.ACTION_OTA_UPDATE_RESPONSE);
                        newIntent.putExtra(Const.EXTRA_OTA_UPDATE_RESPONSE, Const.CANCELED_BY_USER);
                        newIntent.addCategory(Const.CATEGORY_USB_UPDATE);
                        sLogUtility.info(FotaHmiLogIds.USBSWAVAILABLEPOPUP_ACTION_USER_CANCELLED_SENDING);
                        context.sendBroadcast(newIntent, FotaHmiConstants.FOTA_BROADCAST_PERMISSION);
                    } else {
                        sLogUtility.info(FotaHmiLogIds.USBSWAVAILABLEPOPUP_ACTION_ELSE_CASE_CALLED);
                    }
                    SoftwareUpdatePopupPresenter.getInstance()
                            .dismissPopup(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_AVAILABLE);
                }
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief UsbSoftwareUpdateAvailablePopupListener is used to handle ExtPopupNotificationListener.
     */
    public class UsbSoftwareUpdateAvailablePopupListener implements ExtPopupNotificationListener {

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
            sLogUtility.info(FotaHmiLogIds.USBSWAVAILABLEPOPUP_STATE_CHANGE_PARAM,
                    new Integer[]{displayStatus, extInfo, receiptNumber, val},
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "], "
                            + "val = [" + val + "]");
            mDisplayStatus = displayStatus;
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                if (!sButtonActionStatus) {
                    sLogUtility.info(
                            FotaHmiLogIds.USBSWAVAILABLEPOPUP_STATE_CHANGE_PARAM_BUTTON_NOT_PRESSED_SENDING_CANCEL,
                            new Integer[]{val}, "val = [" + val + "]");
                    Intent newIntent = new Intent();
                    newIntent.setAction(Const.ACTION_OTA_UPDATE_RESPONSE);
                    newIntent.putExtra(Const.EXTRA_OTA_UPDATE_RESPONSE, Const.CANCELED_BY_USER);
                    newIntent.addCategory(Const.CATEGORY_USB_UPDATE);
                    mContext.sendBroadcast(newIntent, FotaHmiConstants.FOTA_BROADCAST_PERMISSION);
                } else {
                    sLogUtility.info(
                            FotaHmiLogIds.USBSWAVAILABLEPOPUP_STATE_CHANGE_PARAM_BUTTON_IS_PRESSED_NOT_SENDING_CANCEL,
                            new Integer[]{val}, "val = [" + val + "]");
                }
                unRegisterReceiver();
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
        sLogUtility.info(FotaHmiLogIds.USB_SW_UPDATE_AVAILABLE_POPUP_ONVEHICLEMOTIONSTATE_CHANGED);
        ExtPopupUpdateInfo updateInfo = new ExtPopupUpdateInfo();
        updateInfo.setOperationEnabled(true);
        Bundle bundleImage = new Bundle();
        Bundle bundleText = new Bundle();
        if (mContext != null) {
            int mBtnwidth = mContext.getResources().getInteger(R.integer.popup_btn_width);
            int mBtnheight = mContext.getResources().getInteger(R.integer.popup_btn_height);
            if (state == ERestrictionState.RESTRICTED && (mDisplayStatus == PopupConstants.DISPLAY_STATUS_REMAIN
                    || mDisplayStatus == PopupConstants.DISPLAY_STATUS_SHOW)) {
                sLogUtility.info(FotaHmiLogIds.USBSWAVAILABLEPOPUP_VEHICLEMOTIONSTATECHANGED,
                        " Driver distraction is enabled",
                        FotaHmiConstants.TAG + " Driver distraction is enabled");
                Drawable drawable = mContext.getResources()
                        .getDrawable(hmi.common.resources.R.drawable.popup_generic_left_bt_bg_disabled);
                Bitmap bitmapDisable = convertToBitmap(drawable, mBtnwidth, mBtnheight);

                if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                    bundleText.putInt(String.valueOf(R.id.button_one), mContext.getResources()
                            .getColor(hmi.common.resources.R.color
                                    .color_popup_generic_left_bt_disabled_fg_text_color_1));
                    bundleImage.putParcelable(String.valueOf(R.id.button_one), bitmapDisable);
                } else {
                    bundleText.putInt(String.valueOf(R.id.button_update_now), mContext.getResources()
                            .getColor(hmi.common.resources.R.color
                                    .color_popup_generic_left_bt_disabled_fg_text_color_1));
                    bundleImage.putParcelable(String.valueOf(R.id.button_update_now), bitmapDisable);
                }
                updateInfo.setTextColor(bundleText);
                updateInfo.setDisplayBackgroundImages(bundleImage);
                sLogUtility.info(FotaHmiLogIds.USBSWAVAILABLEPOPUP_UPDATEBUTTON_GREYEDOUT);
            } else {
                sLogUtility.info(FotaHmiLogIds.USB_SW_UPDATE_AVAILABLE_POPUP_ONVEHICLEMOTIONSTATE_NOTRESTRICTED);
                Drawable drawable = mContext.getResources()
                        .getDrawable(hmi.common.resources.R.drawable.popup_generic_left_bt_bg_active);
                Bitmap bitmapEnable = convertToBitmap(drawable, mBtnwidth, mBtnheight);

                if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                    bundleText.putInt(String.valueOf(R.id.button_one), mContext.getResources()
                            .getColor(hmi.common.resources.R.color
                                    .color_popup_generic_left_bt_active_fg_text_color_1));
                    bundleImage.putParcelable(String.valueOf(R.id.button_one), bitmapEnable);
                } else {
                    bundleText.putInt(String.valueOf(R.id.button_update_now), mContext.getResources()
                            .getColor(hmi.common.resources.R.color
                                    .color_popup_generic_left_bt_active_fg_text_color_1));
                    bundleImage.putParcelable(String.valueOf(R.id.button_update_now), bitmapEnable);
                }

                updateInfo.setTextColor(bundleText);
                updateInfo.setDisplayBackgroundImages(bundleImage);
                sLogUtility.info(FotaHmiLogIds.USBSWAVAILABLEPOPUP_UPDATEBUTTON_ENABLED);
            }

            int receiptNumber = mPopupServicePresenter
                    .getReceiptNumber(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_AVAILABLE);
            boolean ret = mPopupServicePresenter.updatePopup(receiptNumber, updateInfo);

            sLogUtility.info(FotaHmiLogIds.POPUP_VEHICLEMOTIONSTATECHANGED_RECEIPTNUM,
                    "state and receiptNumber" + state + " & " + receiptNumber,
                    FotaHmiConstants.TAG + " state: " + state
                            + " ret: " + ret);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "UsbSoftwareUpdateAvailablePopUp onVehicle motion mContext is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Connect to AudioModeBinder
     */
    private void connectToAudioModeBinder() {
        TraceLog.entryLog();
        IBinder audioModBinder = ExtSrvManager.getInstance().getService(AUDIO_MODE_MANAGER);
        if (audioModBinder != null) {
            AudioModeManager.setBinder(audioModBinder);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to convert drawable to bitmap
     */
    Bitmap convertToBitmap(Drawable drawable, int widthPixels, int heightPixels) {

        sLogUtility.info(FotaHmiLogIds.USB_SW_UPDATE_AVAILABLE_POPUP_CONVERTE_TO_BITMAP);
        Bitmap mutableBitmap = Bitmap.createBitmap(widthPixels, heightPixels, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(mutableBitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        Bitmap emptyBitmap = Bitmap.createBitmap(mutableBitmap.getWidth(),
                mutableBitmap.getHeight(), mutableBitmap.getConfig());
        if (mutableBitmap.sameAs(emptyBitmap)) {
            // myBitmap is empty/blank
            sLogUtility.warn(FotaHmiLogIds.WIFI_SW_CNVRT_TO_BITMAP_NULL, TAG,
                    "convertToBitmap = empty "
                            + emptyBitmap);
        } else {
            sLogUtility.warn(FotaHmiLogIds.WIFI_SW_CNVRT_TO_BITMAP_NOT_NULL, TAG,
                    "convertToBitmap = not empty");
        }
        return mutableBitmap;
    }
}


