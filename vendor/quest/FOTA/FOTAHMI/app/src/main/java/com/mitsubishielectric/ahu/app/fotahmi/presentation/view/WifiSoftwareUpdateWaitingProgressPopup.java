/**
 * @file        WifiSoftwareUpdateWaitingProgressPopup.java
 * @brief       WifiSoftwareUpdateWaitingProgressPopup is used to show wifi software update
 *              progress popup, SID:Software_Update_PU0414.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Roney Joseph
 */

package com.mitsubishielectric.ahu.app.fotahmi.presentation.view;

import android.content.Context;
import android.content.res.ColorStateList;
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
import com.mitsubishielectric.ahu.app.fotahmi.presentation.presenter.SoftwareUpdatePopupPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * @brief WifiSoftwareUpdateWaitingProgressPopup is used to show software update progress popup.
 */
public class WifiSoftwareUpdateWaitingProgressPopup extends SoftwareUpdateBasePopupHandler {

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
     * Instance of WifiSoftwareUpdateWaitingProgressPopupListener.
     */
    private WifiSoftwareUpdateWaitingProgressPopupListener mWifiSoftwareUpdateWaitingProgressPopupListener = new
            WifiSoftwareUpdateWaitingProgressPopupListener();

    /**
     * @brief Constructor for WifiSoftwareUpdateWaitingProgressPopup.
     * @param context : Instance of context.
     */
    public WifiSoftwareUpdateWaitingProgressPopup(Context context) {
        super(context);
        mScreenSize = FotaUtilities.getScreenSize(mContext);
    }

    /**
     * @brief Method used to check vehicle is in motion or not
     */
    @Override
    public void show(Object data) {
        TraceLog.entryLog();
        if (mPopupServicePresenter != null) {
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

            String mSetTitle = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_INSTALLING_TEXT);

            String mTextUpdateMessage1;
            if (SoftwareUpdateData.getEcallValue() == FotaHmiConstants.ECALL_BUTTON_VALUE_ZERO) {
                mTextUpdateMessage1 = FotaUtilities.getResourceString(mContext,
                        FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_PREREQUISITES);
            } else {
                mTextUpdateMessage1 = FotaUtilities.getResourceString(mContext,
                        FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_PREREQUISITES_EMEA);
            }

            String textUpdateMessage3 = String.format(FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateWifi
                            .POPUP_SOFTWARE_UPDATE_WIFI_VEHICLE_MESSAGE_TEXT));

            RemoteViews views;
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .one_button_popup_with_progress_bar_software_update);
                views.setTextViewText(R.id.text_view_message, mSetTitle);
                views.setTextViewText(R.id.text_view_message2, mTextUpdateMessage1);
                views.setTextViewText(R.id.text_view_message3, textUpdateMessage3);
                views.setViewVisibility(R.id.image_view_icon_close, View.INVISIBLE);
                views.setViewVisibility(R.id.button_one, View.INVISIBLE);
            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .wifi_softwareupdate_installwaiting_popup);
                views.setTextViewText(R.id.text_software_update, mSetTitle);
                views.setTextViewText(R.id.text_update_message1, mTextUpdateMessage1);
                views.setTextViewText(R.id.text_update_message3, textUpdateMessage3);
            }

            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                    || mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
                Method setProgressBackground = FotaUtilities.getMethodForProgressBarColourChange(
                        FotaHmiConstants.PROGRESS_INDETERMINATE_TINT_LIST);
                if (setProgressBackground != null) {
                    try {
                        if (mContext != null) {
                            setProgressBackground.invoke(views, R.id.swupdateprogress,
                                    ColorStateList.valueOf(mContext.getResources()
                                            .getColor(hmi.common.resources
                                                    .R.color.color_popup_generic_right_bt_disabled_fg_icon_color)));
                        }
                    } catch (IllegalAccessException exception) {
                        sLogUtility.error(FotaHmiLogIds.USBSWWAITINGPROGRESSPOPUP_SHOWPOPUP_CHANGE_COLOUR_EXCEPTION,
                                exception.getMessage() + " " + exception);
                    } catch (InvocationTargetException exception) {
                        sLogUtility.error(FotaHmiLogIds.USBSWWAITINGPROGRESSPOPUP_SHOWPOPUP_CHANGE_COLOUR_EXCEPTION,
                                exception.getMessage() + " " + exception);
                    }
                }
            }

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT)
                    .setContent(views)
                    .setUserOperation(true)
                    .setCanceledOnTouchOutside(true);

            reqInfo.setDisplayPosition(setDisplayPosition(), true);

            if (mPopupServicePresenter != null) {
                mPopupReceiptNumber = mPopupServicePresenter
                        .showPopup(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_WAITING_PROGRESS,
                                reqInfo, mWifiSoftwareUpdateWaitingProgressPopupListener);
            }
        } else {
            sLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    " WifiSoftwareUpdateWaitingProgressPopup showPopup data null",
                    FotaHmiConstants.TAG + " WifiSoftwareUpdateWaitingProgressPopup showPopup data null");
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
            mPopupServicePresenter.dismissPopup(FotaHmiConstants
                    .POPUP_WIFI_SOFTWARE_UPDATE_WAITING_PROGRESS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief WifiSoftwareUpdateWaitingProgressPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class WifiSoftwareUpdateWaitingProgressPopupListener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            sLogUtility.info(FotaHmiLogIds.WIFISWWAITINGPROGRESSPOPUP_STATE_CHANGE_PARAM,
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
