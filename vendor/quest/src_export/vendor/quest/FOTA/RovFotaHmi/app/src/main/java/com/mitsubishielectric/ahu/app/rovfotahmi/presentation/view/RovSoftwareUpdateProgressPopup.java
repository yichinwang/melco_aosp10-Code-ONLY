/**
 * @file RovSoftwareUpdateProgressPopup.java
 * @brief RovSoftwareUpdateProgressPopup is used to show wifi software update
 * progress popup, SID:Software_Update_PU0415.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Roney Joseph
 */

package com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view;

import android.content.Context;
import android.graphics.Point;
import android.os.Bundle;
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
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief RovSoftwareUpdateProgressPopup is used to show software update progress popup.
 */
public class RovSoftwareUpdateProgressPopup extends SoftwareUpdateBasePopupHandler {
    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 0;
    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID);
    /**
     * Instance of device screen size
     */
    private int mScreenSize;

    /**
     * Instance of RovSoftwareUpdateProgressPopupListener.
     */
    private RovSoftwareUpdateProgressPopupListener mRovSoftwareUpdateProgressPopupListener = new
            RovSoftwareUpdateProgressPopupListener();

    /**
     * @param context : Instance of context.
     * @brief Constructor for RovSoftwareUpdateProgressPopup.
     */
    public RovSoftwareUpdateProgressPopup(Context context) {
        super(context);
        mScreenSize = RovFotaUtilities.getScreenSize(mContext);
    }

    /**
     * @brief Method used to check vehicle is in motion or not
     */
    @Override
    public void show(Object data) {
        TraceLog.entryLog();
        if (SoftwareUpdatePopupPresenter.getInstance().isShowing(
                RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_PROGRESS)) {
            updatePopup(data);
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

            String mTextUpdateMessage1 = String.format(RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov
                            .POPUP_SOFTWARE_UPDATE_INSTALL_PROGRESSS_TEXT));
            String mTextUpdateMessage3 = String.format(RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov.POPUP_SOFTWARE_UPDATE_WIFI_INSTALL_PROGRESS),
                    softwareUpdateData.getProgress());
            String mTextUpdateMessage2 = String.format(RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov
                            .ROVFOTA_FOTA_DURING_THE_UPDATE_PROCESS_TEXT));

            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout
                    .rov_softwareupdate_installprogress_popup);
            views.setTextViewText(R.id.text_view_message1, mTextUpdateMessage1);
            views.setTextViewText(R.id.text_view_message3, mTextUpdateMessage3);
            views.setTextViewText(R.id.text_view_message2, mTextUpdateMessage2);
            views.setProgressBar(R.id.swupdateprogress, RovFotaHmiConstants.UPDATEPROGRESS_MAXVALUE,
                    softwareUpdateData.getProgress(), false);


            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT)
                    .setContent(views)
                    .setUserOperation(true)
                    .setCanceledOnTouchOutside(true);

            reqInfo.setDisplayPosition(setDisplayPosition(), true);

            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_PROGRESS,
                            reqInfo, mRovSoftwareUpdateProgressPopupListener);

            sLogUtility.info(RovFotaHmiLogIds.ROVSWUPDATEPOPUP_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
                    "mPopupReceiptNumber = " + mPopupReceiptNumber);

        } else {
            sLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    " RovSoftwareUpdateProgressPopup showPopup data null",
                    RovFotaHmiConstants.TAG + " RovSoftwareUpdateProgressPopup showPopup data null");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the popup data
     */
    public void updatePopup(Object data) {
        if (data != null && mContext != null && data instanceof SoftwareUpdateData) {
            SoftwareUpdateData softwareUpdateData = (SoftwareUpdateData) data;
            sLogUtility.info(RovFotaHmiLogIds.ROVSWUPDATEPOPUP_PROGRESS,
                    softwareUpdateData.getProgress(),
                    RovFotaHmiConstants.TAG + " Update progress " + softwareUpdateData.getProgress());
            Bundle strings = new Bundle();
            String textPercentageComplete = String.format(RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov.POPUP_SOFTWARE_UPDATE_WIFI_INSTALL_PROGRESS),
                    softwareUpdateData.getProgress());

            strings.putString(String.valueOf(R.id.text_view_message3),
                    textPercentageComplete);

            ExtPopupUpdateInfo updateInfo = new ExtPopupUpdateInfo();
            updateInfo.setDisplayStrings(strings);

            Bundle progress = new Bundle();
            progress.putInt(String.valueOf(R.id.swupdateprogress),
                    softwareUpdateData.getProgress());
            updateInfo.setProgress(progress);
            int receiptNumber = mPopupServicePresenter
                    .getReceiptNumber(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_PROGRESS);
            boolean updateStatus = mPopupServicePresenter.updatePopup(receiptNumber, updateInfo);

            sLogUtility.info(RovFotaHmiLogIds.ROVSWUPDATEPOPUP_UPDATE_STATUS,
                    updateStatus,
                    RovFotaHmiConstants.TAG + " updateStatus " + updateStatus);

        } else {
            sLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    " RovSoftwareUpdateProgressPopup updatePopup data null",
                    RovFotaHmiConstants.TAG + " RovSoftwareUpdateProgressPopup updatePopup data null");
        }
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
            mPopupServicePresenter.dismissPopup(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_PROGRESS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief RovSoftwareUpdateProgressPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class RovSoftwareUpdateProgressPopupListener implements ExtPopupNotificationListener {

        /**
         * @param displayStatus : Popup showing status.
         * @param extInfo       : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         * @brief Method used to notify when the state of popup changed.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            sLogUtility.info(RovFotaHmiLogIds.ROV_SW_PROGRESS_STATE_CHANGE_PARAM,
                    new Integer[]{displayStatus, extInfo, receiptNumber},
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");

            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                // Stop 60 sec timer for user interaction.
                SoftwareUpdatePopupPresenter.getInstance().cancelUserInteractionThread();

                SoftwareUpdatePopupPresenter.getInstance().removePopupFromMap(
                        RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_PROGRESS);
            } else if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
                TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "Popup Display changed to SHOW");
                sLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_UPDATE_PROGRESS_POPUP_STATUS_CHANGED_TO_SHOW);
                // Start 60 sec timer for user interaction.
                SoftwareUpdatePopupPresenter.getInstance().startUserInteractionThread();
            } else {
                TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG,
                        "RovSoftwareUpdateProgressPopup state change not desired");
            }
            TraceLog.exitLog();
        }
    }
}
