/**
 * @file RovSoftwareUpdateDriverDistractionPopup.java
 * @brief RovSoftwareUpdateDriverDistractionPopup is used to show driver distraction popup,
 * SID:Software_Update_Vehicle_Motion_PUXXXX.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Krishnendhu
 */

package com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view;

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
 * @brief RovSoftwareUpdateDriverDistractionPopup is used to show driver distraction popup.
 */
public class RovSoftwareUpdateDriverDistractionPopup extends SoftwareUpdateBasePopupHandler
        implements IDriverDistractionView {
    /**
     * Constant to denote update popup done button action
     */
    private static final String ACTION_UPDATE_DONE = "com.softwareupdate.action.UPDATE_DONE";
    /**
     * Constant to denote update popup close button action
     */
    private static final String ACTION_UPDATE_CLOSE = "com.softwareupdate.action.UPDATE_CLOSE";
    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 3;
    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID);
    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentCode = 0;

    /**
     * Instance of SoftwareUpdateDriverDistractionPopupListener.
     */
    private SoftwareUpdateDriverDistractionPopupListener mSoftwareUpdateDriverDistractionPopupListener = new
            SoftwareUpdateDriverDistractionPopupListener();

    /**
     * Instance of mSoftwareUpdateVehicleDistractionReceiver.
     */
    private SoftwareUpdateVehicleDistractionReceiver mSoftwareUpdateVehicleDistractionReceiver;

    /**
     * @param context : Instance of context.
     * @brief Constructor for RovSoftwareUpdateDriverDistractionPopup.
     */
    public RovSoftwareUpdateDriverDistractionPopup(Context context) {
        super(context);
        mSoftwareUpdateVehicleDistractionReceiver = new SoftwareUpdateVehicleDistractionReceiver();
        mScreenSize = RovFotaUtilities.getScreenSize(mContext);
        registerReceiver();
    }

    /**
     * @brief Method used to check vehicle is in motion or not
     */
    @Override
    public void show(Object data) {
        sDriverDistractionPresenter.addView(this);
        mPopupServicePresenter.dismissAllPopup();
        showPopup(data);
    }

    /**
     * @brief Method used to register mSoftwareUpdateVehicleDistractionReceiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_UPDATE_DONE);
        intentFilter.addAction(ACTION_UPDATE_CLOSE);
        if (mContext != null) {
            mContext.registerReceiver(mSoftwareUpdateVehicleDistractionReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mSoftwareUpdateVehicleDistractionReceiver);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "SoftwareUpdateDriverDistractionPopUp unRegisterReceiver mContext is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to show popup
     */
    @Override
    public void showPopup(Object data) {
        TraceLog.entryLog();
        try {
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout
                    .software_update_driver_distraction_popup);
            String setFeatureText = RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_UPDATE_FUNCTION_NOT_AVAILABLE_TEXT);
            String textOkButton = RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_UPDATE_NOW_BUTTON_OK_TEXT);

            views.setTextViewText(R.id.text_feature_not_available, setFeatureText);
            views.setTextViewText(R.id.button_ok, textOkButton);

            // Click event for Ok button.
            final Intent okButtonIntent = PopupManager.getInstance().createIntent();
            okButtonIntent.setClass(mContext, SoftwareUpdateVehicleDistractionReceiver.class);
            okButtonIntent.setAction(ACTION_UPDATE_DONE);
            mPendingIntentCode++;
            final PendingIntent okButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode, okButtonIntent, PendingIntent.FLAG_UPDATE_CURRENT);

            // Click event for Close button.
            final Intent closeButtonIntent = PopupManager.getInstance().createIntent();
            closeButtonIntent.setClass(mContext, SoftwareUpdateVehicleDistractionReceiver.class);
            closeButtonIntent.setAction(ACTION_UPDATE_CLOSE);
            mPendingIntentCode++;
            final PendingIntent closeButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode, okButtonIntent, PendingIntent.FLAG_UPDATE_CURRENT);

            views.setOnClickPendingIntent(R.id.button_ok, okButtonPendingIntent);
            views.setOnClickPendingIntent(R.id.linear_layout_image_close, closeButtonPendingIntent);

            int[] buttonIds = new int[]{R.id.button_ok, R.id.linear_layout_image_close};

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT).setContent(views).setUserOperation(true)
                    .setCanceledOnTouchOutside(true);

            reqInfo.setOperationEnabledParts(buttonIds);
            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(RovFotaHmiConstants.POPUP_SOFTWARE_UPDATE_DRIVER_DISTRACTION,
                            reqInfo, mSoftwareUpdateDriverDistractionPopupListener);
            sLogUtility.info(RovFotaHmiLogIds.SWDRIVERDISTRACTIONPOPUP_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
                    "mPopupReceiptNumber = " + mPopupReceiptNumber);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(okButtonIntent);
            intentList.add(closeButtonIntent);
            mPopupServicePresenter.registerIntent(intentList, mPopupReceiptNumber);
        } catch (IllegalArgumentException exception) {
            sLogUtility.error(RovFotaHmiLogIds.SWDRIVERDISTRACTIONPOPUP_SHOWPOPUP_EXCEPTION,
                    exception.getMessage(),
                    RovFotaHmiConstants.TAG + " IllegalArgumentException : " + exception.getMessage());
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
            mPopupServicePresenter.dismissPopup(RovFotaHmiConstants.POPUP_SOFTWARE_UPDATE_DRIVER_DISTRACTION);
        }
        mPopupReceiptNumber = RovFotaHmiConstants.INVALID_RECEIPT_NUMBER;
        TraceLog.exitLog();
    }

    /**
     * @param state : state of DriverDistraction RESTRICTED/NOT_RESTRICTED
     * @brief Method to notify HMI when vehicle starts moving.
     */
    @Override
    public void onVehicleMotionStateChanged(ERestrictionState state) {
        TraceLog.entryLog();
        if (state == ERestrictionState.RESTRICTED) {
            //Do nothing

        } else {
            dismissPopup();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief SoftwareUpdateVehicleDistractionReceiver is used to handle button events.
     */
    public static class SoftwareUpdateVehicleDistractionReceiver extends BroadcastReceiver {

        /**
         * @param context : Instance of Context.
         * @param intent  : Instance of Intent.
         * @brief Method used to handle receiving events.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null) {
                int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
                sLogUtility.info(RovFotaHmiLogIds.SWDRIVERDISTRACTIONPOPUP_RECEIPT_NUMBER,
                        receiptNumber,
                        RovFotaHmiConstants.TAG + " Received receipt number " + receiptNumber);
                sLogUtility.info(RovFotaHmiLogIds.SWDRIVERDISTRACTIONPOPUP_INTENT_RECEIVED,
                        intent.getAction(),
                        RovFotaHmiConstants.TAG + " Intent Received " + intent.getAction());
                if (receiptNumber != RovFotaHmiConstants.INVALID_RECEIPT_NUMBER) {
                    SoftwareUpdatePopupPresenter.getInstance()
                            .dismissPopup(RovFotaHmiConstants.POPUP_SOFTWARE_UPDATE_DRIVER_DISTRACTION);
                }
            }


            TraceLog.exitLog();
        }
    }

    /**
     * @brief SoftwareUpdateDriverDistractionPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class SoftwareUpdateDriverDistractionPopupListener implements ExtPopupNotificationListener {

        /**
         * @param displayStatus : Popup showing status.
         * @param extInfo       : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         * @brief Method used to notify when the state of popup changed.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            sLogUtility.info(RovFotaHmiLogIds.SWDRIVERDISTRACTIONPOPUP_STATE_CHANGE_PARAM,
                    new Integer[]{displayStatus, extInfo, receiptNumber},
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                SoftwareUpdatePopupPresenter.getInstance().removePopupFromMap(
                        RovFotaHmiConstants.POPUP_SOFTWARE_UPDATE_DRIVER_DISTRACTION);
                unRegisterReceiver();
            }
            TraceLog.exitLog();
        }
    }
}
