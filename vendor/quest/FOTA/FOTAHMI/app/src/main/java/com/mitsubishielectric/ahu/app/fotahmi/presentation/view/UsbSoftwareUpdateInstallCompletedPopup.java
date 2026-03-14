/**
 * @file        UsbSoftwareUpdateInstallCompletedPopup.java
 * @brief       UsbSoftwareUpdateInstallCompletedPopup is used to show usb software update installation
 *              completed popup, SID:Software_Update_PU0156.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Roney Joseph
 */

package com.mitsubishielectric.ahu.app.fotahmi.presentation.view;

import android.content.Context;
import android.content.Intent;
import android.graphics.Point;
import android.view.View;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.fotahmi.R;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiLogIds;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaStringConstants;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaUtilities;
import com.mitsubishielectric.ahu.app.fotahmi.domain.model.SoftwareUpdateBasePopupHandler;
import com.mitsubishielectric.ahu.app.fotahmi.domain.model.SoftwareUpdateData;
import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief UsbSoftwareUpdateInstallCompletedPopup is used to show software update usb done message popup.
 */

public class UsbSoftwareUpdateInstallCompletedPopup extends SoftwareUpdateBasePopupHandler {

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);

    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 0;

    /**
     * Instance of SoftwareUpdateData.
     */
    private static SoftwareUpdateData sSoftwareUpdateData;

    /**
     * Constant to denote popup display status.
     */
    private int mDisplayStatus = -1;

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * Instance of UsbSoftwareUpdateInstallCompletedPopupListener.
     */
    private UsbSoftwareUpdateInstallCompletedPopupListener mUsbSoftwareUpdateInstallCompletedPopupListener = new
            UsbSoftwareUpdateInstallCompletedPopupListener();

    /**
     * @brief Constructor for UsbSoftwareUpdateInstallCompletedPopup.
     * @param context : Instance of context.
     */
    public UsbSoftwareUpdateInstallCompletedPopup(Context context) {
        super(context);
        mScreenSize = FotaUtilities.getScreenSize(mContext);
    }

    /**
     * @brief Method used to check vehicle is in motion or not.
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
            String softwareUpdateCompletionMessage = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_INSTALL_DONE_DETAILS);
            String textRestartMessage = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_INSTALL_USB_SYSTEM_WILL_RESTART);

            RemoteViews views;
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .horizontal_progress_bar_popup);
                views.setTextViewText(R.id.text_view_message,
                        softwareUpdateCompletionMessage);
                views.setTextViewText(R.id.text_view_message2, textRestartMessage);
                views.setViewVisibility(R.id.image_view_icon_close, View.INVISIBLE);
                views.setViewVisibility(R.id.button_one, View.INVISIBLE);
                views.setProgressBar(R.id.swupdateprogress, FotaHmiConstants.UPDATEPROGRESS_MAXVALUE,
                        FotaHmiConstants.UPDATEPROGRESS_MAXVALUE, false);
            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .usb_softwareupdate_installcompleted_popup);
                views.setTextViewText(R.id.textsoftwareupdateinstallcompleteddetails,
                        softwareUpdateCompletionMessage);
                views.setTextViewText(R.id.text_view_software_update_restart_message, textRestartMessage);

            }
            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.SHOW_PRIORITY_MAX)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT).setContent(views).setUserOperation(true);

            reqInfo.setDisplayPosition(setDisplayPosition(), true);

            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_INSTALL_COMPLETED,
                            reqInfo, mUsbSoftwareUpdateInstallCompletedPopupListener);
            sLogUtility.info(FotaHmiLogIds.USBSWINSTALLCOMPLETEDPOPUP_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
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
            mPopupServicePresenter.dismissPopup(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_INSTALL_COMPLETED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief UsbSoftwareUpdateInstallCompletedPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class UsbSoftwareUpdateInstallCompletedPopupListener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            sLogUtility.info(FotaHmiLogIds.USBSWINSTALLCOMPLETEDPOPUP_STATE_CHANGE_PARAM,
                    new Integer[]{displayStatus, extInfo, receiptNumber},
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
            mDisplayStatus = displayStatus;
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
                Intent intent = new Intent();
                intent.setAction(Const.ACTION_OTA_REBOOT_RESPONSE);
                intent.addCategory(Const.CATEGORY_USB_UPDATE);
                mContext.sendBroadcast(intent);
            }
            TraceLog.entryLog();
            TraceLog.exitLog();
        }
    }
}
