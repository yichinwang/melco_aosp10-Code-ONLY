/**
 * @file WifiSoftwareUpdateWaitingProgressPopup.java
 * @brief WifiSoftwareUpdateWaitingProgressPopup is used to show wifi software update
 * progress popup, SID:Software_Update_PU0414.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Roney Joseph
 */

package com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view;

import android.content.Context;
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
 * @brief WifiSoftwareUpdateWaitingProgressPopup is used to show software update progress popup.
 */
public class RovSoftwareUpdateWaitingProgressPopup extends SoftwareUpdateBasePopupHandler {
    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 0;
    /**
     * Constant to denote attempt count
     */
    private static final int UPDATE_ATTEMPT_COUNT = 2;
    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID);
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
     * @param context : Instance of context.
     * @brief Constructor for WifiSoftwareUpdateWaitingProgressPopup.
     */
    public RovSoftwareUpdateWaitingProgressPopup(Context context) {
        super(context);
        mScreenSize = RovFotaUtilities.getScreenSize(mContext);
    }

    /**
     * @brief Method used to check vehicle is in motion or not
     */
    @Override
    public void show(Object data) {
        TraceLog.entryLog();
        if (mPopupServicePresenter != null && !SoftwareUpdatePopupPresenter.getInstance().isShowing(
                RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_WAITING_PROGRESS)) {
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
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout
                    .rov_softwareupdate_installwaiting_popup);
            String mSetTitle = RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov.SOFTWARE_UPDATE_USB_INSTALLING_TEXT);

            String textUpdateMessage1 = RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_FOTA_DURING_THE_UPDATE_PROCESS_TEXT);

            views.setTextViewText(R.id.text_software_update, mSetTitle);
            views.setTextViewText(R.id.text_update_message1, textUpdateMessage1);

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
                        .showPopup(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_WAITING_PROGRESS,
                                reqInfo, mWifiSoftwareUpdateWaitingProgressPopupListener);
            }

        } else {
            sLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    " WifiSoftwareUpdateWaitingProgressPopup showPopup data null",
                    RovFotaHmiConstants.TAG + " WifiSoftwareUpdateWaitingProgressPopup showPopup data null");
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
            mPopupServicePresenter.dismissPopup(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_WAITING_PROGRESS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief WifiSoftwareUpdateWaitingProgressPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class WifiSoftwareUpdateWaitingProgressPopupListener implements ExtPopupNotificationListener {

        /**
         * @param displayStatus : Popup showing status.
         * @param extInfo       : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         * @brief Method used to notify when the state of popup changed.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            sLogUtility.info(RovFotaHmiLogIds.ROVSWWAITINGPROGRESSPOPUP_STATE_CHANGE_PARAM,
                    new Integer[]{displayStatus, extInfo, receiptNumber},
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");

            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                // Stop 60 sec timer for user interaction.
                SoftwareUpdatePopupPresenter.getInstance().cancelUserInteractionThread();

                SoftwareUpdatePopupPresenter.getInstance().removePopupFromMap(
                        RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_WAITING_PROGRESS);
            } else if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
                TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "Popup Display changed to SHOW");
                sLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_CONFIRMATION_POPUP_STATUS_CHANGED_TO_SHOW);
                // Start 60 sec timer for user interaction.
                SoftwareUpdatePopupPresenter.getInstance().startUserInteractionThread();
            } else {
                TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG,
                        "RovSoftwareUpdateWaitingProgressPopup state change not desired");
            }
            TraceLog.exitLog();
        }
    }
}
