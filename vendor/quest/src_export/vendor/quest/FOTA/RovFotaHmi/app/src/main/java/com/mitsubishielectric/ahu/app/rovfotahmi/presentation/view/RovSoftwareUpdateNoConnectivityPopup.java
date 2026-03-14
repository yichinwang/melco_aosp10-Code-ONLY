/**
 * @file RovSoftwareUpdateDriverDistractionPopup.java
 * @brief RovSoftwareUpdateDriverDistractionPopup is used to show driver distraction popup,
 * SID:Software_Update_Vehicle_Motion_PUXXXX.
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
import android.util.Log;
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
public class RovSoftwareUpdateNoConnectivityPopup extends SoftwareUpdateBasePopupHandler
        implements IDriverDistractionView {
    /**
     * Constant to denote update popup done button action
     */
    private static final String ACTION_OK = "com.softwareupdate.action.ACTION_OK";
    /**
     * Constant to denote update popup close button action
     */
    private static final String ACTION_CLOSE = "com.softwareupdate.action.ACTION_CLOSE";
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
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentCode = 0;

    /**
     * Instance of RovSoftwareUpdateNoConnectivityPopupListener.
     */
    private RovSoftwareUpdateNoConnectivityPopupListener mRovSoftwareUpdateNoConnectivityPopupListener = new
            RovSoftwareUpdateNoConnectivityPopupListener();

    /**
     * Instance of mRovSoftwareUpdateNoConnectivityPopupReceiver.
     */
    private RovSoftwareUpdateNoConnectivityPopupReceiver mRovSoftwareUpdateNoConnectivityPopupReceiver;


    /**
     * @param context : Instance of context.
     * @brief Constructor for RovSoftwareUpdateDriverDistractionPopup.
     */
    public RovSoftwareUpdateNoConnectivityPopup(Context context) {
        super(context);
        mRovSoftwareUpdateNoConnectivityPopupReceiver = new RovSoftwareUpdateNoConnectivityPopupReceiver();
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
     * @brief Method used to register mRovSoftwareUpdateNoConnectivityPopupReceiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_OK);
        intentFilter.addAction(ACTION_CLOSE);
        if (mContext != null) {
            mContext.registerReceiver(mRovSoftwareUpdateNoConnectivityPopupReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mRovSoftwareUpdateNoConnectivityPopupReceiver);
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
            @SuppressLint("RemoteViewLayout") RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout
                    .rov_softwareupdate_error_popup_pu0968);
            String mSetTitle = RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_SOFTWARE_UPDATE_TEXT);

            String mErrorMessage1 = RovFotaUtilities
                    .getResourceString(mContext,
                            RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_UPDATE_CONNECTION_ERROR_FIRST_TEXT);

            String mErrorMessage2 = RovFotaUtilities
                    .getResourceString(mContext,
                            RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_UPDATE_CONNECTION_ERROR_SECOND_TEXT);


            String textOkButton = RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_UPDATE_NOW_BUTTON_OK_TEXT);

            views.setTextViewText(R.id.text_view_title, mSetTitle);
            views.setTextViewText(R.id.text_view_message1, mErrorMessage1);
            views.setTextViewText(R.id.text_view_message2, mErrorMessage2);
            views.setTextViewText(R.id.button_one, textOkButton);

            // Click event for Ok button.
            final Intent okButtonIntent = PopupManager.getInstance().createIntent();
            okButtonIntent.setClass(mContext, RovSoftwareUpdateNoConnectivityPopupReceiver.class);
            okButtonIntent.setAction(ACTION_OK);
            mPendingIntentCode++;
            final PendingIntent okButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode, okButtonIntent, PendingIntent.FLAG_UPDATE_CURRENT);

            // Click event for Close button.
            final Intent closeButtonIntent = PopupManager.getInstance().createIntent();
            closeButtonIntent.setClass(mContext, RovSoftwareUpdateNoConnectivityPopupReceiver.class);
            closeButtonIntent.setAction(ACTION_CLOSE);
            mPendingIntentCode++;
            final PendingIntent closeButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode, okButtonIntent, PendingIntent.FLAG_UPDATE_CURRENT);

            views.setOnClickPendingIntent(R.id.button_one, okButtonPendingIntent);
            views.setOnClickPendingIntent(R.id.linear_layout_image_close, closeButtonPendingIntent);

            int[] buttonIds = new int[]{R.id.button_one, R.id.linear_layout_image_close};

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT).setContent(views).setUserOperation(true)
                    .setCanceledOnTouchOutside(true);

            reqInfo.setOperationEnabledParts(buttonIds);
            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(RovFotaHmiConstants.POPUP_SOFTWARE_UPDATE_ERROR_POPUP_PU0968,
                            reqInfo, mRovSoftwareUpdateNoConnectivityPopupListener);
            sLogUtility.info(RovFotaHmiLogIds.ROVNOCONNECTIVITYPOPUP_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
                    "mPopupReceiptNumber = " + mPopupReceiptNumber);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(okButtonIntent);
            intentList.add(closeButtonIntent);
            mPopupServicePresenter.registerIntent(intentList, mPopupReceiptNumber);
            sButtonActionStatus = false;
        } catch (IllegalArgumentException exception) {
            sLogUtility.error(RovFotaHmiLogIds.ROVNOCONNECTIVITYPOPUP_SHOWPOPUP_EXCEPTION,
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
        if (mPopupServicePresenter != null) {
            mPopupServicePresenter.dismissPopup(RovFotaHmiConstants.POPUP_SOFTWARE_UPDATE_ERROR_POPUP_PU0968);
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
            //Do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief RovSoftwareUpdateNoConnectivityPopupReceiver is used to handle button events.
     */
    public static class RovSoftwareUpdateNoConnectivityPopupReceiver extends BroadcastReceiver {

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
                sLogUtility.info(RovFotaHmiLogIds.ROVNOCONNECTIVITYPOPUP_RECEIPT_NUMBER,
                        receiptNumber,
                        RovFotaHmiConstants.TAG + " Received receipt number " + receiptNumber);
                sLogUtility.info(RovFotaHmiLogIds.ROVNOCONNECTIVITYPOPUP_INTENT_RECEIVED,
                        intent.getAction(),
                        RovFotaHmiConstants.TAG + " Intent Received " + intent.getAction());
                if (receiptNumber != RovFotaHmiConstants.INVALID_RECEIPT_NUMBER) {
                    SoftwareUpdatePopupPresenter.getInstance()
                            .dismissPopup(RovFotaHmiConstants.POPUP_SOFTWARE_UPDATE_ERROR_POPUP_PU0968);
                }
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief RovSoftwareUpdateNoConnectivityPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class RovSoftwareUpdateNoConnectivityPopupListener implements ExtPopupNotificationListener {

        /**
         * @param displayStatus : Popup showing status.
         * @param extInfo       : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         * @brief Method used to notify when the state of popup changed.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            int val = (sButtonActionStatus) ? 1 : 0;
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "onStateChanged " + displayStatus);
            sLogUtility.info(RovFotaHmiLogIds.ROVNOCONNECTIVITYPOPUP_STATE_CHANGE_PARAM,
                    new Integer[]{displayStatus, extInfo, receiptNumber, val},
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "], "
                            + "val = [" + val + "]");
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE
                    && mContext != null) {
                // Stop 60 sec timer for user interaction.
                SoftwareUpdatePopupPresenter.getInstance().cancelUserInteractionThread();
                Intent newIntent = new Intent();
                newIntent.addCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION);
                newIntent.setPackage(RovFotaHmiConstants.ROV_FOTA_SERVICE_PACKAGE_NAME);
                newIntent.setAction(RovFotaHmiConstants.ACTION_OTA_UPDATE_RESPONSE);
                newIntent.putExtra(RovFotaHmiConstants.EXTRA_ROV_UPDATE_RESPONSE,
                        RovFotaHmiConstants.UPDATE_ACCEPTED_BY_USER);
                mContext.sendBroadcast(newIntent);

                SoftwareUpdatePopupPresenter.getInstance().removePopupFromMap(
                        RovFotaHmiConstants.POPUP_SOFTWARE_UPDATE_ERROR_POPUP_PU0968);
                unRegisterReceiver();
            } else if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
                TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "Popup Display changed to SHOW");
                sLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_NO_CONNECTIVITY_POPUP_STATUS_CHANGED_TO_SHOW);
                // Start 60 sec timer for user interaction.
                SoftwareUpdatePopupPresenter.getInstance().startUserInteractionThread();
            } else {
                TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG,
                        "RovSoftwareUpdateNoConnectivityPopup state change not desired");
            }
            TraceLog.exitLog();
        }
    }

}
