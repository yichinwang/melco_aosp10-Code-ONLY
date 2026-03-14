/**
 * @file        UsbSoftwareUpdateProgressPopup.java
 * @brief       UsbSoftwareUpdateProgressPopup is used to show usb software update progress
 *              popup, SID:Software_Update_PU0155.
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
 * @brief UsbSoftwareUpdateProgressPopup is used to show software update progress popup.
 */
public class UsbSoftwareUpdateProgressPopup extends SoftwareUpdateBasePopupHandler {

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);

    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 0;

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * Instance of UsbSoftwareUpdateProgressPopupListener.
     */
    private UsbSoftwareUpdateProgressPopupListener mUsbSoftwareUpdateProgressPopupListener = new
            UsbSoftwareUpdateProgressPopupListener();

    /**
     * @brief Constructor for UsbSoftwareUpdateProgressPopup.
     * @param context : Instance of context.
     */
    public UsbSoftwareUpdateProgressPopup(Context context) {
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
                FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_PROGRESS)) {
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
            String updatemessage = String.format(FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_INSTALL_PROGRESS_DETAILS));
            long progresstimeRemaining = softwareUpdateData.getProgressTimeRemaining();
            String remainingTime = String.format(FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateUsb
                            .SOFTWARE_UPDATE_USB_INSTALL_TIME_REMAINING), progresstimeRemaining);
            String textSoftwareUpdateProgress = String.format(FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_INSTALL_PROGRESS),
                    softwareUpdateData.getProgress());
            RemoteViews views;
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .horizontal_progress_bar_popup);
                views.setTextViewText(R.id.text_view_message, updatemessage);
                views.setTextViewText(R.id.text_view_message2, remainingTime);
                views.setTextViewText(R.id.text_view_message3, textSoftwareUpdateProgress);
                views.setViewVisibility(R.id.image_view_icon_close, View.INVISIBLE);
                views.setViewVisibility(R.id.button_one, View.INVISIBLE);
            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .usb_softwareupdate_installprogress_popup);
                views.setTextViewText(R.id.text_view_software_update_install_progress_details, updatemessage);
                views.setTextViewText(R.id.text_view_software_update_time_remaining, remainingTime);
                views.setTextViewText(R.id.text_view_software_update_install_progress_percent,
                        textSoftwareUpdateProgress);
            }

            views.setProgressBar(R.id.swupdateprogress, FotaHmiConstants.UPDATEPROGRESS_MAXVALUE,
                    softwareUpdateData.getProgress(), false);

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT).setContent(views).setUserOperation(true);

            reqInfo.setDisplayPosition(setDisplayPosition(), true);
            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_PROGRESS,
                    reqInfo, mUsbSoftwareUpdateProgressPopupListener);
            sLogUtility.info(FotaHmiLogIds.USBSWPROGRESSPOPUP_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
                    "mPopupReceiptNumber = " + mPopupReceiptNumber);

        } else {
            sLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    " UsbSoftwareUpdateProgressPopup showPopup data null",
                    FotaHmiConstants.TAG + " UsbSoftwareUpdateProgressPopup showPopup data null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the popup data
     */
    public void updatePopup(Object data) {
        TraceLog.entryLog();
        if (data != null && mContext != null && data instanceof SoftwareUpdateData) {
            SoftwareUpdateData softwareUpdateData = (SoftwareUpdateData) data;
            sLogUtility.info(FotaHmiLogIds.USBSWPROGRESSPOPUP_PROGRESS,
                    softwareUpdateData.getProgress(),
                    FotaHmiConstants.TAG + " Update progress " + softwareUpdateData.getProgress());
            Bundle strings = new Bundle();
            String textSoftwareUpdateProgress = String.format(FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_INSTALL_PROGRESS),
                    softwareUpdateData.getProgress());
            long timeRemaining = softwareUpdateData.getProgressTimeRemaining();

            String remainingTime = String.format(FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_INSTALL_TIME_REMAINING), timeRemaining);
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                strings.putString(String.valueOf(R.id.text_view_message3),
                        textSoftwareUpdateProgress);
                strings.putString(String.valueOf(R.id.text_view_message2), remainingTime);
            } else {
                strings.putString(String.valueOf(R.id.text_view_software_update_install_progress_percent),
                        textSoftwareUpdateProgress);
                strings.putString(String.valueOf(R.id.text_view_software_update_time_remaining), remainingTime);
            }

            Bundle progress = new Bundle();
            progress.putInt(String.valueOf(R.id.swupdateprogress),
                    softwareUpdateData.getProgress());

            ExtPopupUpdateInfo updateInfo = new ExtPopupUpdateInfo();
            updateInfo.setDisplayStrings(strings);
            updateInfo.setProgress(progress);
            int receiptNumber = mPopupServicePresenter
                    .getReceiptNumber(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_PROGRESS);
            boolean ret = mPopupServicePresenter.updatePopup(receiptNumber, updateInfo);
            if (ret == false) {
               // Do Nothing
            }
        } else {
            sLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    " UsbSoftwareUpdateProgressPopup updatePopup data null",
                    FotaHmiConstants.TAG + " UsbSoftwareUpdateProgressPopup updatePopup data null");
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
            mPopupServicePresenter.dismissPopup(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_PROGRESS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief UsbSoftwareUpdateProgressPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class UsbSoftwareUpdateProgressPopupListener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            sLogUtility.info(FotaHmiLogIds.USBSWPROGRESSPOPUP_STATE_CHANGE_PARAM,
                    new Integer[]{displayStatus, extInfo, receiptNumber},
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                // Do Nothing
            }
            TraceLog.exitLog();
        }
    }

}
