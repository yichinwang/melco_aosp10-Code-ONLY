/**
 * @file        SoftwareUpdateWhatsNewPopup.java
 * @brief       SoftwareUpdateWhatsNewPopup is used to show software update what's new popup,
 *              SID:Software_Update_PU0410.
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
import android.view.View;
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
 * @brief SoftwareUpdateWhatsNewPopup is used to show what's new popup.
 */
public class SoftwareUpdateWhatsNewPopup extends SoftwareUpdateBasePopupHandler
        implements IDriverDistractionView {


    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);
    /**
     * Constant to denote popup yes button action
     */
    private static final String ACTION_UPDATE_DONE = "com.softwareupdate.action.UPDATE_DONE";

    /**
     * Constant to denote popup close button action
     */
    private static final String ACTION_UPDATE_CLOSE = "com.softwareupdate.action.UPDATE_CLOSE";

    /**
     * Constant to denote popup display timeout
     */

    private static final int POPUP_DISPLAY_TIMEOUT = 0;
    /**
     * Instance of SoftwareUpdateData.
     */
    private static SoftwareUpdateData sSoftwareUpdateData;

    /**
     * Boolean value to denote intent status.
     */
    private static boolean sButtonActionStatus = false;

    /**
     * Instance of SoftwareUpdateWhatsNewPopupListener.
     */
    private SoftwareUpdateWhatsNewPopupListener mSoftwareUpdateWhatsNewPopupListener = new
            SoftwareUpdateWhatsNewPopupListener();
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
     * Instance of SoftwareUpdateWhatsNewReceiver.
     */
    private SoftwareUpdateWhatsNewReceiver mSoftwareUpdateWhatsNewReceiver;

    /**
     * @brief Constructor for SoftwareUpdateWhatsNewPopup.
     * @param context : Instance of context.
     */
    public SoftwareUpdateWhatsNewPopup(Context context) {
        super(context);
        mSoftwareUpdateWhatsNewReceiver = new SoftwareUpdateWhatsNewReceiver();
        sDriverDistractionPresenter.addView(this);
        mScreenSize = FotaUtilities.getScreenSize(mContext);
        registerReceiver();
    }

    /**
     * @brief Method used to register mSoftwareUpdateWhatsNewReceiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_UPDATE_DONE);
        intentFilter.addAction(ACTION_UPDATE_CLOSE);
        if (mContext != null) {
            mContext.registerReceiver(mSoftwareUpdateWhatsNewReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mSoftwareUpdateWhatsNewReceiver);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "SoftwareUpdatewhatsNewPopUp unRegisterReceiver mContext is null");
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
        sLogUtility.info(FotaHmiLogIds.SWWHATSNEWPOPUP_DDSTATUS,
                "driverDistractionStatus : " + driverDistractionStatus,
                FotaHmiConstants.TAG + " driverDistractionStatus : " + driverDistractionStatus);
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
                    FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_WHATS_NEW_HEADER_TEXT);
            // Click event for Close button.
            final Intent closeButtonIntent = PopupManager.getInstance().createIntent();
            closeButtonIntent.setClass(mContext, SoftwareUpdateWhatsNewReceiver.class);
            closeButtonIntent.setAction(ACTION_UPDATE_CLOSE);
            final PendingIntent closeButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode++, closeButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            int[] buttonIds;
            RemoteViews views;
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                views = new RemoteViews(mContext.getPackageName(), R.layout.one_button_popup);
                views.setTextViewText(R.id.text_view_title, setTitle);
                views.setTextViewText(R.id.text_view_message, softwareUpdateData.getUpdateDetails());
                views.setOnClickPendingIntent(R.id.image_view_icon_close, closeButtonPendingIntent);
                buttonIds = new int[]{R.id.image_view_icon_close};
                views.setViewVisibility(R.id.button_one, View.INVISIBLE);

            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .softwareupdate_whatsnew_popup);
                views.setTextViewText(R.id.text_software_update, setTitle);
                views.setTextViewText(R.id.software_update_whats_new, softwareUpdateData.getUpdateDetails());
                views.setOnClickPendingIntent(R.id.linear_layout_image_close, closeButtonPendingIntent);

                buttonIds = new int[]{R.id.linear_layout_image_close};

            }

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT).setContent(views).setUserOperation(true)
                    .setCanceledOnTouchOutside(true);

            reqInfo.setOperationEnabledParts(buttonIds);
            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(FotaHmiConstants.POPUP_SOFTWARE_UPDATE_WHATS_NEW,
                    reqInfo, mSoftwareUpdateWhatsNewPopupListener);
            sLogUtility.info(FotaHmiLogIds.SWWHATSNEWPOPUP_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
                    "mPopupReceiptNumber = " + mPopupReceiptNumber);
            List<Intent> intentList = new ArrayList<>();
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
        if (mPopupServicePresenter
                != null) {
            mPopupServicePresenter.dismissPopup(FotaHmiConstants.POPUP_SOFTWARE_UPDATE_WHATS_NEW);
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
            sLogUtility.info(FotaHmiLogIds.SWWHATSNEWPOPUP_VEHICLEMOTIONSTATECHANGED,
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
     * @brief SoftwareUpdateWhatsNewReceiver is used to handle button events.
     */
    public static class SoftwareUpdateWhatsNewReceiver extends BroadcastReceiver {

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
                sLogUtility.info(FotaHmiLogIds.SWWHATSNEWPOPUP_RECEIPT_NUMBER,
                        receiptNumber,
                        FotaHmiConstants.TAG + " Received receipt number " + receiptNumber);
                sLogUtility.info(FotaHmiLogIds.SWWHATSNEWPOPUP_INTENT_RECEIVED,
                        intent.getAction(),
                        FotaHmiConstants.TAG + " Intent Received " + intent.getAction());
                if (receiptNumber != FotaHmiConstants.INVALID_RECEIPT_NUMBER) {
                    if (intent.getAction().equals(ACTION_UPDATE_CLOSE)) {
                        Intent responseIntent = new Intent();
                        responseIntent.setAction(Const.ACTION_OTA_UPDATE_COMPLETE_RESPONSE);
                        responseIntent.addCategory(sSoftwareUpdateData.getCategory());
                        context.sendBroadcast(responseIntent, FotaHmiConstants.FOTA_BROADCAST_PERMISSION);
                        sLogUtility.info(FotaHmiLogIds.SWWHATSNEWPOPUP_COMPLETE_CATEGORY,
                                sSoftwareUpdateData.getCategory(),
                                FotaHmiConstants.TAG + " category " + sSoftwareUpdateData.getCategory());
                    }
                    SoftwareUpdatePopupPresenter.getInstance()
                            .dismissPopup(FotaHmiConstants.POPUP_SOFTWARE_UPDATE_WHATS_NEW);
                }
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief SoftwareUpdateWhatsNewPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class SoftwareUpdateWhatsNewPopupListener implements ExtPopupNotificationListener {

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
            sLogUtility.info(FotaHmiLogIds.SWWHATSNEWPOPUP_STATE_CHANGE_PARAM,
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
                    sLogUtility.info(FotaHmiLogIds.SWWHATSNEWPOPUP_COMPLETE_CATEGORY,
                            sSoftwareUpdateData.getCategory(),
                            FotaHmiConstants.TAG + " category " + sSoftwareUpdateData.getCategory());
                } else {
                    sLogUtility.info(
                            FotaHmiLogIds.SWWHATSNEWPOPUP_STATE_CHANGE_PARAM_BUTTON_IS_PRESSED_NOT_SENDING_RESPONSE,
                            new Integer[]{val}, "val = [" + val + "]");
                }
                unRegisterReceiver();
            }
            TraceLog.exitLog();
        }
    }
}
