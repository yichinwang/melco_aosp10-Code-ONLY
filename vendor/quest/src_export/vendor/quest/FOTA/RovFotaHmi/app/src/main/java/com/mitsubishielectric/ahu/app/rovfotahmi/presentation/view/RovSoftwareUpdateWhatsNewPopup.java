/**
 * @file RovSoftwareUpdateWhatsNewPopup.java
 * @brief RovSoftwareUpdateWhatsNewPopup is used to show software update what's new popup,
 * SID:Software_Update_PU0410.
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
 * @brief RovSoftwareUpdateWhatsNewPopup is used to show what's new popup.
 */
public class RovSoftwareUpdateWhatsNewPopup extends SoftwareUpdateBasePopupHandler implements IDriverDistractionView {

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
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID);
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
     * @param context : Instance of context.
     * @brief Constructor for RovSoftwareUpdateWhatsNewPopup.
     */
    public RovSoftwareUpdateWhatsNewPopup(Context context) {
        super(context);
        mSoftwareUpdateWhatsNewReceiver = new SoftwareUpdateWhatsNewReceiver();
        mScreenSize = RovFotaUtilities.getScreenSize(mContext);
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
        sDriverDistractionPresenter.addView(this);
        int driverDistractionStatus = sDriverDistractionPresenter.getDriverDistractionStatus();
        sLogUtility.info(RovFotaHmiLogIds.SWWHATSNEWPOPUP_DDSTATUS,
                "driverDistractionStatus : " + driverDistractionStatus,
                RovFotaHmiConstants.TAG + " driverDistractionStatus : " + driverDistractionStatus);
        if (driverDistractionStatus == RovFotaStringConstants.JudgmentState.RESTRICTED) {
            RovSoftwareUpdateDriverDistractionPopup softwareUpdateDriverDistractionPopup
                    = new RovSoftwareUpdateDriverDistractionPopup(mContext);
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
            @SuppressLint("RemoteViewLayout") RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout
                    .softwareupdate_whatsnew_popup);

            SoftwareUpdateData softwareUpdateData = (SoftwareUpdateData) data;

            String setTitle = RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov.ROV_UPDATE_WHATS_NEW_HEADER_TEXT);
            views.setTextViewText(R.id.text_software_update, setTitle);
            views.setTextViewText(R.id.software_update_whats_new, softwareUpdateData.getUpdateDetails());

            // Click event for Close button.
            final Intent closeButtonIntent = PopupManager.getInstance().createIntent();
            closeButtonIntent.setClass(mContext, SoftwareUpdateWhatsNewReceiver.class);
            closeButtonIntent.setAction(ACTION_UPDATE_CLOSE);
            mPendingIntentCode++;
            final PendingIntent closeButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode, closeButtonIntent, PendingIntent.FLAG_UPDATE_CURRENT);

            views.setOnClickPendingIntent(R.id.linear_layout_image_close, closeButtonPendingIntent);

            int[] buttonIds = new int[]{R.id.linear_layout_image_close};

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT).setContent(views).setUserOperation(true)
                    .setCanceledOnTouchOutside(true);

            reqInfo.setOperationEnabledParts(buttonIds);
            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(RovFotaHmiConstants.POPUP_SOFTWARE_UPDATE_WHATS_NEW,
                            reqInfo, mSoftwareUpdateWhatsNewPopupListener);
            sLogUtility.info(RovFotaHmiLogIds.SWWHATSNEWPOPUP_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
                    "mPopupReceiptNumber = " + mPopupReceiptNumber);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(closeButtonIntent);
            mPopupServicePresenter.registerIntent(intentList, mPopupReceiptNumber);
            sButtonActionStatus = false;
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
        if (mPopupServicePresenter
                != null) {
            mPopupServicePresenter.dismissPopup(RovFotaHmiConstants.POPUP_SOFTWARE_UPDATE_WHATS_NEW);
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
            sLogUtility.info(RovFotaHmiLogIds.SWWHATSNEWPOPUP_VEHICLEMOTIONSTATECHANGED,
                    " Driver distraction is enabled",
                    RovFotaHmiConstants.TAG + " Driver distraction is enabled");
            RovSoftwareUpdateDriverDistractionPopup softwareUpdateDriverDistractionPopup
                    = new RovSoftwareUpdateDriverDistractionPopup(mContext);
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
                sLogUtility.info(RovFotaHmiLogIds.SWWHATSNEWPOPUP_RECEIPT_NUMBER,
                        receiptNumber,
                        RovFotaHmiConstants.TAG + " Received receipt number " + receiptNumber);
                sLogUtility.info(RovFotaHmiLogIds.SWWHATSNEWPOPUP_INTENT_RECEIVED,
                        intent.getAction(),
                        RovFotaHmiConstants.TAG + " Intent Received " + intent.getAction());
                if (receiptNumber != RovFotaHmiConstants.INVALID_RECEIPT_NUMBER) {
                    if (intent.getAction().equals(ACTION_UPDATE_CLOSE)) {
                        Intent responseIntent = new Intent();
                        responseIntent.addCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION);
                        responseIntent.setPackage(RovFotaHmiConstants.ROV_FOTA_SERVICE_PACKAGE_NAME);
                        responseIntent.setAction(RovFotaHmiConstants.ACTION_UPDATE_COMPLETE_RESPONSE);
                        context.sendBroadcast(responseIntent);
                        sLogUtility.info(RovFotaHmiLogIds.SWWHATSNEWPOPUP_ACTION_SEND_TO_SERVICE,
                                "actiontoservice" + RovFotaHmiConstants.ACTION_UPDATE_COMPLETE_RESPONSE,
                                RovFotaHmiConstants.TAG + "actiontoservice"
                                        + RovFotaHmiConstants.ACTION_UPDATE_COMPLETE_RESPONSE);

                    }
                    SoftwareUpdatePopupPresenter.getInstance()
                            .dismissPopup(RovFotaHmiConstants.POPUP_SOFTWARE_UPDATE_WHATS_NEW);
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
         * @param displayStatus : Popup showing status.
         * @param extInfo       : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         * @brief Method used to notify when the state of popup changed.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            sLogUtility.info(RovFotaHmiLogIds.SWWHATSNEWPOPUP_STATE_CHANGE_PARAM,
                    new Integer[]{displayStatus, extInfo, receiptNumber},
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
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
                        RovFotaHmiConstants.POPUP_SOFTWARE_UPDATE_WHATS_NEW);
                unRegisterReceiver();
            }
            TraceLog.exitLog();
        }
    }
}
