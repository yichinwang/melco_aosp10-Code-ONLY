/**
 * @file RovSoftwareUpdateCompletionPopup.java
 * @brief RovSoftwareUpdateCompletionPopup is used to show wifi software update
 * completion popup, SID:Software_Update_PU0416.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Krishnendhu
 */

package com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view;

import android.content.Context;
import android.content.Intent;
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
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief RovSoftwareUpdateCompletionPopup is used to show update completion popup.
 */
public class RovSoftwareUpdateCompletionPopup extends SoftwareUpdateBasePopupHandler {

    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 10;
    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID);
    /**
     * Instance of device screen size
     */
    private int mScreenSize;

    /**
     * Instance of RovSoftwareUpdateAvailablePopupListener.
     */
    private RovSoftwareUpdateAvailablePopupListener mRovSoftwareUpdateAvailablePopupListener = new
            RovSoftwareUpdateAvailablePopupListener();

    /**
     * @brief Constructor for RovSoftwareUpdateCompletionPopup.
     * @param context : Instance of context.
     */
    public RovSoftwareUpdateCompletionPopup(Context context) {
        super(context);
        mScreenSize = RovFotaUtilities.getScreenSize(mContext);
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
            String textUpdateMessage1 = RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_UPDATE_COMPLETE_MESSAGE_TEXT);

            String systemRestartMessage = RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_UPDATE_SYSTEM_RESTART_TEXT);

            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout
                    .rov_softwareupdate_completion_popup);
            views.setTextViewText(R.id.text_update_completion_message, textUpdateMessage1);
            views.setTextViewText(R.id.system_restart_message, systemRestartMessage);

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT)
                    .setContent(views)
                    .setUserOperation(true)
                    .setCanceledOnTouchOutside(true);

            reqInfo.setDisplayPosition(setDisplayPosition(), true);
            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_COMPLETED,
                            reqInfo, mRovSoftwareUpdateAvailablePopupListener);

            sLogUtility.info(RovFotaHmiLogIds.ROVSWCOMPLETIONPOPUP_POPUP_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
                    "mPopupReceiptNumber = " + mPopupReceiptNumber);

        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set popup display position.
     * @return Point : Position of popup display.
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
        TraceLog.log(Log.INFO, RovFotaHmiConstants.TAG, "ROVSWCOMPLETIONPOPUP dismissPopup: ");
        if (mPopupServicePresenter != null) {
            mPopupServicePresenter.dismissPopup(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_COMPLETED);
        } else {
            TraceLog.log(Log.INFO, RovFotaHmiConstants.TAG, "ROVSWCOMPLETIONPOPUP dismissPopup:null");
            sLogUtility.warn(RovFotaHmiLogIds.ROVSWCOMPLETIONPOPUP_POPUPPRESENTER_NULL,
                    "mPopupServicePresenter is null",
                    RovFotaHmiConstants.TAG + "mPopupServicePresenter is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief RovSoftwareUpdateAvailablePopupListener is used to handle ExtPopupNotificationListener.
     */
    public class RovSoftwareUpdateAvailablePopupListener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            sLogUtility.info(RovFotaHmiLogIds.ROVSWCOMPLETIONPOPUP_STATE_CHANGE_PARAM,
                    new Integer[]{displayStatus, extInfo, receiptNumber},
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                Intent intent = new Intent();
                intent.addCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION);
                intent.setPackage(RovFotaHmiConstants.ROV_FOTA_SERVICE_PACKAGE_NAME);
                intent.setAction(RovFotaHmiConstants.ACTION_OTA_REBOOT_RESPONSE);
                mContext.sendBroadcast(intent);
                sLogUtility.info(RovFotaHmiLogIds.ROVSWCOMPLETIONPOPUP_ACTION_SEND_TO_SERVICE,
                        "actiontoservice" + RovFotaHmiConstants.ACTION_OTA_REBOOT_RESPONSE,
                        RovFotaHmiConstants.TAG + "actiontoservice"
                                + RovFotaHmiConstants.ACTION_OTA_REBOOT_RESPONSE);

                SoftwareUpdatePopupPresenter.getInstance().removePopupFromMap(
                        RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_COMPLETED);
            }


            TraceLog.exitLog();
        }
    }
}
