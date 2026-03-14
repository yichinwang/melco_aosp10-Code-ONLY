/**
 * @file RovSoftwareUpdateInstallDonePopup.java
 * @brief RovSoftwareUpdateInstallDonePopup is used to show Rov software update installation done message popup,
 * SID:Software_Update_PU0303.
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

/**
 * @brief RovSoftwareUpdateInstallDonePopup is used to show software update via usb installation done message popup.
 */
public class RovSoftwareUpdateInstallDonePopup extends SoftwareUpdateBasePopupHandler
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
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID);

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
     * Instance of SoftwareUpdateInstallDonePopupReceiver.
     */
    private SoftwareUpdateInstallDonePopupReceiver mSoftwareUpdateInstallDonePopupReceiver;

    /**
     * @param context : Instance of context.
     * @brief Constructor for RovSoftwareUpdateInstallDonePopup.
     */
    public RovSoftwareUpdateInstallDonePopup(Context context) {
        super(context);
        mSoftwareUpdateInstallDonePopupReceiver = new SoftwareUpdateInstallDonePopupReceiver();
        mScreenSize = RovFotaUtilities.getScreenSize(mContext);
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
        connectToAudioModeBinder();
        if (mContext != null) {
            mContext.registerReceiver(mSoftwareUpdateInstallDonePopupReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mSoftwareUpdateInstallDonePopupReceiver);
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
        sDriverDistractionPresenter.addView(this);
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
            @SuppressLint("RemoteViewLayout") RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout
                    .softwareupdate_installdone_popup);

            String setTitle = RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_SOFTWARE_UPDATE_TEXT);
            String setInstallDoneText = RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov.POPUP_SOFTWARE_UPDATE_COMPLETION_MESSAGE_TEXT);
            String textOkButton = RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_UPDATE_NOW_BUTTON_OK_TEXT);
            String textWhatsNewButton = RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_BUTTON_WHATS_NEW_TEX);

            views.setTextViewText(R.id.text_software_update, setTitle);
            views.setTextViewText(R.id.text_view_software_update_install_done_details, setInstallDoneText);
            views.setTextViewText(R.id.button_installdone_ok, textOkButton);
            views.setTextViewText(R.id.button_whats_new, textWhatsNewButton);

            // Click event for Ok button.
            final Intent okButtonIntent = PopupManager.getInstance().createIntent();
            okButtonIntent.setClass(mContext, SoftwareUpdateInstallDonePopupReceiver.class);
            okButtonIntent.setAction(ACTION_CLOSE);
            mPendingIntentCode++;
            final PendingIntent okButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode, okButtonIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            // Click event for whatsNew button.
            final Intent whatsNewIntent = PopupManager.getInstance().createIntent();
            whatsNewIntent.setClass(mContext, SoftwareUpdateInstallDonePopupReceiver.class);
            whatsNewIntent.setAction(ACTION_UPDATE_WHATS_NEW);
            mPendingIntentCode++;
            final PendingIntent whatsNewIntentPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode, whatsNewIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            // Click event for Close button.
            final Intent closeButtonIntent = PopupManager.getInstance().createIntent();
            closeButtonIntent.setClass(mContext, SoftwareUpdateInstallDonePopupReceiver.class);
            closeButtonIntent.setAction(ACTION_CLOSE);

            views.setOnClickPendingIntent(R.id.button_installdone_ok, okButtonPendingIntent);
            views.setOnClickPendingIntent(R.id.button_whats_new,
                    whatsNewIntentPendingIntent);
            int[] buttonIds = new int[]{R.id.button_whats_new, R.id.button_installdone_ok};

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT).setContent(views).setUserOperation(true)
                    .setCanceledOnTouchOutside(true);

            reqInfo.setOperationEnabledParts(buttonIds);
            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_INSTALL_DONE,
                            reqInfo, mSoftwareUpdateInstallDonePopupListener);
            sLogUtility.info(RovFotaHmiLogIds.ROVSSWINSTALLDONEPOPUP_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
                    "mPopupReceiptNumber = " + mPopupReceiptNumber);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(whatsNewIntent);
            intentList.add(okButtonIntent);
            intentList.add(closeButtonIntent);
            mPopupServicePresenter.registerIntent(intentList, mPopupReceiptNumber);
            sButtonActionStatus = false;
            ExtPopupUpdateInfo updateInfo = new ExtPopupUpdateInfo();
            updateInfo.setOperationEnabled(true);
            int driverDistractionStatus = sDriverDistractionPresenter.getDriverDistractionStatus();
            if (driverDistractionStatus == RovFotaStringConstants.JudgmentState.RESTRICTED) {
                Bundle bundleText = new Bundle();
                bundleText.putInt(String.valueOf(R.id.button_whats_new),
                        mContext.getResources().getColor(hmi.common.resources.R.color.color_disabled));

                updateInfo.setTextColor(bundleText);
                mPopupServicePresenter.updatePopup(mPopupReceiptNumber, updateInfo);
            }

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
            mPopupServicePresenter.dismissPopup(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_INSTALL_DONE);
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
        ExtPopupUpdateInfo updateInfo = new ExtPopupUpdateInfo();
        updateInfo.setOperationEnabled(true);
        Bundle bundleText = new Bundle();
        if (state == ERestrictionState.RESTRICTED && (mDisplayStatus == PopupConstants.DISPLAY_STATUS_REMAIN
                || mDisplayStatus == PopupConstants.DISPLAY_STATUS_SHOW)) {
            sLogUtility.info(RovFotaHmiLogIds.ROVSWINSTALLDONEPOPUP_VEHICLEMOTIONSTATECHANGED,
                    " Driver distraction is enabled",
                    RovFotaHmiConstants.TAG + " Driver distraction is enabled");
            if (mContext != null) {

                bundleText.putInt(String.valueOf(R.id.button_whats_new),
                        mContext.getResources().getColor(hmi.common.resources.R.color.color_disabled));

                updateInfo.setTextColor(bundleText);
            }
        } else {
            if (mContext != null) {
                bundleText.putInt(String.valueOf(R.id.button_whats_new),
                        mContext.getResources().getColor(hmi.common.resources.R.color.color_base));

                updateInfo.setTextColor(bundleText);
            }
        }

        mPopupServicePresenter.updatePopup(mPopupReceiptNumber, updateInfo);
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
     * @brief SoftwareUpdateInstallDonePopupReceiver is used to handle button events.
     */
    public static class SoftwareUpdateInstallDonePopupReceiver extends BroadcastReceiver {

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
                sLogUtility.info(RovFotaHmiLogIds.ROVSWINSTALLDONEPOPUP_RECEIPT_NUMBER,
                        receiptNumber,
                        RovFotaHmiConstants.TAG + " Received receipt number " + receiptNumber);
                sLogUtility.info(RovFotaHmiLogIds.ROVSWINSTALLDONEPOPUP_INTENT_RECEIVED,
                        intent.getAction(),
                        RovFotaHmiConstants.TAG + " Intent Received " + intent.getAction());
                if (receiptNumber != RovFotaHmiConstants.INVALID_RECEIPT_NUMBER) {
                    if (intent.getAction().equals(ACTION_UPDATE_WHATS_NEW)) {
                        int driverDistractionStatus = sDriverDistractionPresenter.getDriverDistractionStatus();
                        AudioModeManager audioModeManager = AudioModeManager.getInstance();
                        if (driverDistractionStatus == RovFotaStringConstants.JudgmentState.RESTRICTED) {
                            audioModeManager.playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_2);
                            RovSoftwareUpdateDriverDistractionPopup rovSoftwareUpdateDriverDistractionPopup = new
                                    RovSoftwareUpdateDriverDistractionPopup(context.getApplicationContext());
                            rovSoftwareUpdateDriverDistractionPopup.show(new SoftwareUpdateData());
                        } else {
                            audioModeManager.playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_1);
                            RovSoftwareUpdateWhatsNewPopup softwareUpdateWhatsNewPopup = new
                                    RovSoftwareUpdateWhatsNewPopup(context.getApplicationContext());
                            softwareUpdateWhatsNewPopup.show(sSoftwareUpdateData);
                        }
                    } else if (intent.getAction().equals(ACTION_CLOSE)) {
                        Intent responseIntent = new Intent();
                        responseIntent.addCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION);
                        responseIntent.setPackage(RovFotaHmiConstants.ROV_FOTA_SERVICE_PACKAGE_NAME);
                        responseIntent.setAction(RovFotaHmiConstants.ACTION_UPDATE_COMPLETE_RESPONSE);
                        context.sendBroadcast(responseIntent);
                        SoftwareUpdatePopupPresenter.getInstance()
                                .dismissPopup(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_INSTALL_DONE);
                    } else {
                        TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG,
                                "RovSoftwareUpdateInstallDonePopup action received is not desired");
                    }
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
         * @param displayStatus : Popup showing status.
         * @param extInfo       : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         * @brief Method used to notify when the state of popup changed.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            int val = (sButtonActionStatus) ? 1 : 0;
            sLogUtility.info(RovFotaHmiLogIds.ROVSWINSTALLDONEPOPUP_STATE_CHANGE_PARAM,
                    new Integer[]{displayStatus, extInfo, receiptNumber, val},
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "], "
                            + "val = [" + val + "]");
            mDisplayStatus = displayStatus;
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                if (!sButtonActionStatus) {
                    Intent responseIntent = new Intent();
                    responseIntent.addCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION);
                    responseIntent.setPackage(RovFotaHmiConstants.ROV_FOTA_SERVICE_PACKAGE_NAME);
                    responseIntent.setAction(RovFotaHmiConstants.ACTION_UPDATE_COMPLETE_RESPONSE);
                    mContext.sendBroadcast(responseIntent);
                    sLogUtility.info(RovFotaHmiLogIds.ROVSWINSTALLDONEPOPUP_ACTION_SEND_TO_SERVICE,
                            "actiontoservice" + RovFotaHmiConstants.ACTION_UPDATE_COMPLETE_RESPONSE,
                            RovFotaHmiConstants.TAG + "actiontoservice"
                                    + RovFotaHmiConstants.ACTION_UPDATE_COMPLETE_RESPONSE);


                }
                SoftwareUpdatePopupPresenter.getInstance().removePopupFromMap(
                        RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_INSTALL_DONE);
                unRegisterReceiver();
            }
            TraceLog.exitLog();
        }
    }
}