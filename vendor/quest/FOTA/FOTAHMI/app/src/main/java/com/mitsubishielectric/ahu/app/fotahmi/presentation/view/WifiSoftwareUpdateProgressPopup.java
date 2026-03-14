/**
 * @file        WifiSoftwareUpdateProgressPopup.java
 * @brief       WifiSoftwareUpdateProgressPopup is used to show wifi software update
 *              progress popup, SID:Software_Update_PU0415.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Roney Joseph
 */

package com.mitsubishielectric.ahu.app.fotahmi.presentation.view;

import android.content.Context;
import android.graphics.Point;
import android.os.Bundle;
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
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief WifiSoftwareUpdateProgressPopup is used to show software update progress popup.
 */
public class WifiSoftwareUpdateProgressPopup extends SoftwareUpdateBasePopupHandler {

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);

    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 0;

    /**
     * Constant to denote attempt count
     */
    private static final int UPDATE_ATTEMPT_COUNT = 2;

    /**
     * Instance of device screen size
     */
    private int mScreenSize;

    /**
     * Instance of WifiSoftwareUpdateProgressPopupListener.
     */
    private WifiSoftwareUpdateProgressPopupListener mWifiSoftwareUpdateProgressPopupListener = new
            WifiSoftwareUpdateProgressPopupListener();

    /**
     * @brief Constructor for WifiSoftwareUpdateProgressPopup.
     * @param context : Instance of context.
     */
    public WifiSoftwareUpdateProgressPopup(Context context) {
        super(context);
        mScreenSize = FotaUtilities.getScreenSize(mContext);
    }

    /**
     * @brief Method used to check vehicle is in motion or not
     */
    @Override
    public void show(Object data) {
        TraceLog.entryLog();
        if (SoftwareUpdatePopupPresenter.getInstance().isShowing(
                FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_PROGRESS)) {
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

            String status = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_INSTALL_PROGRESS_TEXT);

            String mTextUpdateMessage1;
            if (SoftwareUpdateData.getEcallValue() == FotaHmiConstants.ECALL_BUTTON_VALUE_ZERO) {
                mTextUpdateMessage1 = FotaUtilities.getResourceString(mContext,
                        FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_PREREQUISITES);
            } else {
                mTextUpdateMessage1 = FotaUtilities.getResourceString(mContext,
                        FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_PREREQUISITES_EMEA);
            }


            long timeRemaining = softwareUpdateData.getProgressTimeRemaining();
            String remainingTime = String.format(FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateWifi
                            .POPUP_SOFTWARE_UPDATE_WIFI_MINUTES_REMAINING_TEXT), timeRemaining);

            String textPercentageComplete = String.format(FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_INSTALL_PROGRESS),
                    softwareUpdateData.getProgress());
            String textUpdateMessage5 = String.format(FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateWifi
                            .POPUP_SOFTWARE_UPDATE_WIFI_VEHICLE_MESSAGE_TEXT));

            RemoteViews views;
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .no_button_popup_with_horizontal_progressbar_sw);
                views.setTextViewText(R.id.text_view_message, status);
                views.setTextViewText(R.id.text_view_message2, mTextUpdateMessage1);
                views.setTextViewText(R.id.text_view_message3, textUpdateMessage5);
                views.setTextViewText(R.id.text_view_message4, textPercentageComplete);
                views.setViewVisibility(R.id.image_view_icon_close, View.INVISIBLE);
                views.setViewVisibility(R.id.button_one, View.INVISIBLE);
                views.setProgressBar(R.id.swupdateprogress, FotaHmiConstants.UPDATEPROGRESS_MAXVALUE,
                        softwareUpdateData.getProgress(), false);

            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .wifi_softwareupdate_installprogress_popup);
                views.setTextViewText(R.id.text_system_update_attempt, status);
                views.setTextViewText(R.id.text_update_message1, mTextUpdateMessage1);
                views.setTextViewText(R.id.software_update_percentage_progress,
                        textPercentageComplete);
                views.setTextViewText(R.id.text_view_message5, textUpdateMessage5);
                views.setProgressBar(R.id.swupdateprogress, FotaHmiConstants.UPDATEPROGRESS_MAXVALUE,
                        softwareUpdateData.getProgress(), false);
            }

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT)
                    .setContent(views)
                    .setUserOperation(true)
                    .setCanceledOnTouchOutside(true);

            reqInfo.setDisplayPosition(setDisplayPosition(), true);

            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_PROGRESS,
                    reqInfo, mWifiSoftwareUpdateProgressPopupListener);

            sLogUtility.info(FotaHmiLogIds.WIFISWUPDATEPOPUP_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
                    "mPopupReceiptNumber = " + mPopupReceiptNumber);

        } else {
            sLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    " WifiSoftwareUpdateProgressPopup showPopup data null",
                    FotaHmiConstants.TAG + " WifiSoftwareUpdateProgressPopup showPopup data null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the popup data
     */
    public void updatePopup(Object data) {
        if (data != null && mContext != null && data instanceof SoftwareUpdateData) {
            SoftwareUpdateData softwareUpdateData = (SoftwareUpdateData) data;
            sLogUtility.info(FotaHmiLogIds.WIFISWUPDATEPOPUP_PROGRESS,
                    softwareUpdateData.getProgress(),
                    FotaHmiConstants.TAG + " Update progress " + softwareUpdateData.getProgress());
            Bundle strings = new Bundle();
            String textPercentageComplete = String.format(FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_INSTALL_PROGRESS),
                    softwareUpdateData.getProgress());

            String status = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_INSTALL_PROGRESS_TEXT);

            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                strings.putString(String.valueOf(R.id.text_view_message4),
                        textPercentageComplete);
                strings.putString(String.valueOf(R.id.text_view_message), status);
            } else {
                strings.putString(String.valueOf(R.id.software_update_percentage_progress),
                        textPercentageComplete);
                strings.putString(String.valueOf(R.id.text_system_update_attempt), status);
            }

            ExtPopupUpdateInfo updateInfo = new ExtPopupUpdateInfo();
            updateInfo.setDisplayStrings(strings);

            Bundle progress = new Bundle();
            progress.putInt(String.valueOf(R.id.swupdateprogress),
                    softwareUpdateData.getProgress());
            updateInfo.setProgress(progress);
            int receiptNumber = mPopupServicePresenter
                    .getReceiptNumber(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_PROGRESS);
            boolean ret = mPopupServicePresenter.updatePopup(receiptNumber, updateInfo);
            if (ret == false) {
               // Do Nothing
            }
        } else {
            sLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    " WifiSoftwareUpdateProgressPopup updatePopup data null",
                    FotaHmiConstants.TAG + " WifiSoftwareUpdateProgressPopup updatePopup data null");
        }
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
            x = FotaHmiConstants.POPUP_WIDTH;
            y = FotaHmiConstants.POPUP_HEIGHT;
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
            mPopupServicePresenter.dismissPopup(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_PROGRESS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief WifiSoftwareUpdateProgressPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class WifiSoftwareUpdateProgressPopupListener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            sLogUtility.info(FotaHmiLogIds.WIFI_SW_PROGRESS_STATE_CHANGE_PARAM,
                    new Integer[]{displayStatus, extInfo, receiptNumber},
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");

            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                // Stop 60 sec timer for user interaction.
                SoftwareUpdatePopupPresenter.getInstance().cancelUserInteractionThread();
            } else if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
                sLogUtility.info(FotaHmiLogIds.SW_UPDATE_POPUP_DISPLAY_STATUS_CHANGED_TO_SHOW);
                // Start 60 sec timer for user interaction.
                SoftwareUpdatePopupPresenter.getInstance().startUserInteractionThread();
            }
            TraceLog.exitLog();
        }
    }
}
