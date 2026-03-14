/**
 * @file        UsbSoftwareUpdateErrorPopupPU0301.java
 * @brief       UsbSoftwareUpdateErrorPopupPU0301 is used to show usb software
 *              update bricked device error popup, SID:Software_Update_PU0301.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Krishnendhu.T
 */

package com.mitsubishielectric.ahu.app.fotahmi.presentation.view;

import android.content.Context;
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
 * @brief UsbSoftwareUpdateErrorPopupPU0301 is used to show software update usb error message popup.
 */

public class UsbSoftwareUpdateErrorPopupPU0301 extends SoftwareUpdateBasePopupHandler {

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
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * Boolean value denotes to isCategory belongs to Wifi .
     */
    private boolean mIsCategoryWifi = false;

    /**
     * Instance of UsbSoftwareUpdateErrorPopupPU0301Listener.
     */
    private UsbSoftwareUpdateErrorPopupPU0301Listener mUsbSoftwareUpdateErrorPopupPU0301Listener = new
            UsbSoftwareUpdateErrorPopupPU0301Listener();

    /**
     * @param context : Instance of context.
     * @brief Constructor for UsbSoftwareUpdateErrorPopupPU0301.
     */
    public UsbSoftwareUpdateErrorPopupPU0301(Context context) {
        super(context);
        mScreenSize = FotaUtilities.getScreenSize(mContext);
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

            String mTextTitle = "";

            //check whether the category is wifi or not
            if (softwareUpdateData.getCategory().equals(Const.CATEGORY_WIFI_UPDATE)) {
                mIsCategoryWifi = true;
                mTextTitle = FotaUtilities
                        .getResourceString(mContext, FotaStringConstants
                                .SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_TITLE);
            }

            String mTextUpdateFailed = FotaUtilities
                    .getResourceString(mContext, FotaStringConstants
                            .SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_UPDATEFAILED_TEXT);
            String mTextErrorMsg = FotaUtilities
                    .getResourceString(mContext, FotaStringConstants
                            .SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_BRICKED_DEVICE_ERROR_MSG_TEXT);
            String errorMessage = softwareUpdateData.getErrorMessage();

            String mTextErrorCode = String.format(FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_POPUP_ERROR_CODE), errorMessage);

            RemoteViews views;
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .one_button_popup_with_three_message);
                if (mIsCategoryWifi) {
                    views.setTextViewText(R.id.text_view_title, mTextTitle);
                }
                views.setTextViewText(R.id.text_view_message, mTextUpdateFailed);
                views.setTextViewText(R.id.text_view_message2, mTextErrorMsg);
                views.setTextViewText(R.id.text_view_message3, mTextErrorCode);
                views.setViewVisibility(R.id.image_view_icon_close, View.INVISIBLE);
                views.setViewVisibility(R.id.button_one, View.INVISIBLE);

            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .usb_softwareupdate_error_popup_pu0301);
                if (mIsCategoryWifi) {
                    views.setTextViewText(R.id.text_view_software_update_title, mTextTitle);
                }
                views.setTextViewText(R.id.text_update_failed, mTextUpdateFailed);
                views.setTextViewText(R.id.text_view_software_update_error_msg, mTextErrorMsg);
                views.setTextViewText(R.id.text_view_software_update_error_code, mTextErrorCode);
            }

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT).setContent(views).setUserOperation(true);

            reqInfo.setDisplayPosition(setDisplayPosition(), true);

            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_ERROR_PU0301,
                            reqInfo, mUsbSoftwareUpdateErrorPopupPU0301Listener);
            sLogUtility.info(FotaHmiLogIds.USBSWERRORPOPUPPU0301_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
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
            mPopupServicePresenter.dismissPopup(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_ERROR_PU0301);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief UsbSoftwareUpdateErrorPopupPU0301Listener is used to handle ExtPopupNotificationListener.
     */
    public class UsbSoftwareUpdateErrorPopupPU0301Listener implements ExtPopupNotificationListener {

        /**
         * @param displayStatus : Popup showing status.
         * @param extInfo       : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         * @brief Method used to notify when the state of popup changed.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            sLogUtility.info(FotaHmiLogIds.USBSWERRORPOPUPPU0301_STATE_CHANGE_PARAM,
                    new Integer[]{displayStatus, extInfo, receiptNumber},
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
            TraceLog.exitLog();
        }
    }
}
