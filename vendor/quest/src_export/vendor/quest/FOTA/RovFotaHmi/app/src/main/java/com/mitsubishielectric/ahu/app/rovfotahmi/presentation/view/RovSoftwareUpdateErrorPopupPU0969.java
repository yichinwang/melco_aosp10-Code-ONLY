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
public class RovSoftwareUpdateErrorPopupPU0969 extends SoftwareUpdateBasePopupHandler
        implements IDriverDistractionView {


    /**
     * Constant to denote update popup done button action
     */
    private static final String ACTION_ASSIST_CALL = "com.softwareupdate.action.ASSIST_CALL";
    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 0;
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
     * Instance of RovSoftwareUpdateErrorPopupPU0969Listener.
     */
    private RovSoftwareUpdateErrorPopupPU0969Listener mRovSoftwareUpdateErrorPopupPU0969Listener = new
            RovSoftwareUpdateErrorPopupPU0969Listener();

    /**
     * Instance of mRovSoftwareUpdateErrorPopupPU0969Receiver.
     */
    private RovSoftwareUpdateErrorPopupPU0969Receiver mRovSoftwareUpdateErrorPopupPU0969Receiver;

    /**
     * @brief Constructor for RovSoftwareUpdateDriverDistractionPopup.
     * @param context : Instance of context.
     */
    public RovSoftwareUpdateErrorPopupPU0969(Context context) {
        super(context);
        mRovSoftwareUpdateErrorPopupPU0969Receiver = new RovSoftwareUpdateErrorPopupPU0969Receiver();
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
     * @brief Method used to register mRovSoftwareUpdateErrorPopupPU0969Receiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_ASSIST_CALL);
        if (mContext != null) {
            mContext.registerReceiver(mRovSoftwareUpdateErrorPopupPU0969Receiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mRovSoftwareUpdateErrorPopupPU0969Receiver);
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
                    .rov_softwareupdate_error_popup_pu0969);

            String mSetTitle = RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_SOFTWARE_UPDATE_TEXT);

            String mErrorMessage1 = RovFotaUtilities
                    .getResourceString(mContext,
                            RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_UPDATE_FAILED_TEXT);

            String mErrorMessage2 = RovFotaUtilities
                    .getResourceString(mContext,
                            RovFotaStringConstants.SoftwareUpdateRov.SOFTWARE_UPDATE_FAILED_CONTACT_DEALER);

            String textOkButton = RovFotaUtilities.getResourceString(mContext,
                    RovFotaStringConstants.SoftwareUpdateRov.ROV_FOTA_UPDATE_ASSIST_CALL_TEXT);

            views.setTextViewText(R.id.text_view_title, mSetTitle);
            views.setTextViewText(R.id.text_view_message1, mErrorMessage1);
            views.setTextViewText(R.id.text_view_message2, mErrorMessage2);
            views.setTextViewText(R.id.button_one, textOkButton);

            // Click event for Ok button.
            final Intent okButtonIntent = PopupManager.getInstance().createIntent();
            okButtonIntent.setClass(mContext, RovSoftwareUpdateErrorPopupPU0969Receiver.class);
            okButtonIntent.setAction(ACTION_ASSIST_CALL);
            mPendingIntentCode++;
            final PendingIntent okButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode, okButtonIntent, PendingIntent.FLAG_UPDATE_CURRENT);

            views.setOnClickPendingIntent(R.id.button_one, okButtonPendingIntent);

            int[] buttonIds = new int[]{R.id.button_one};


            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT).setContent(views).setUserOperation(true)
                    .setCanceledOnTouchOutside(true);

            reqInfo.setOperationEnabledParts(buttonIds);
            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(RovFotaHmiConstants.POPUP_SOFTWARE_UPDATE_ERROR_POPUP_PU0969,
                            reqInfo, mRovSoftwareUpdateErrorPopupPU0969Listener);
            sLogUtility.info(RovFotaHmiLogIds.ROVSWERRORPOPUP969_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
                    "mPopupReceiptNumber = " + mPopupReceiptNumber);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(okButtonIntent);
            mPopupServicePresenter.registerIntent(intentList, mPopupReceiptNumber);
        } catch (IllegalArgumentException exception) {
            sLogUtility.error(RovFotaHmiLogIds.ROVSWERRORPOPUP969_SHOWPOPUP_EXCEPTION,
                    exception.getMessage(),
                    RovFotaHmiConstants.TAG + " IllegalArgumentException : " + exception.getMessage());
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
        if (mPopupServicePresenter
                != null) {
            mPopupServicePresenter.dismissPopup(RovFotaHmiConstants.POPUP_SOFTWARE_UPDATE_ERROR_POPUP_PU0969);
        }
        mPopupReceiptNumber = RovFotaHmiConstants.INVALID_RECEIPT_NUMBER;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify HMI when vehicle starts moving.
     * @param state : state of DriverDistraction RESTRICTED/NOT_RESTRICTED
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
     * @brief RovSoftwareUpdateErrorPopupPU0969Receiver is used to handle button events.
     */
    public static class RovSoftwareUpdateErrorPopupPU0969Receiver extends BroadcastReceiver {

        /**
         * @brief Method used to handle receiving events.
         * @param context : Instance of Context.
         * @param intent : Instance of Intent.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null) {
                int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
                sLogUtility.info(RovFotaHmiLogIds.ROVSWERRORPOPUP969_RECEIPT_NUMBER,
                        receiptNumber,
                        RovFotaHmiConstants.TAG + " Received receipt number " + receiptNumber);
                sLogUtility.info(RovFotaHmiLogIds.ROVSWERRORPOPUP969_INTENT_RECEIVED,
                        intent.getAction(),
                        RovFotaHmiConstants.TAG + " Intent Received " + intent.getAction());
                if (receiptNumber != RovFotaHmiConstants.INVALID_RECEIPT_NUMBER) {
                    if (intent.getAction().equals(ACTION_ASSIST_CALL)) {
                        Intent assistCallIntent = context.getPackageManager()
                                .getLaunchIntentForPackage(RovFotaHmiConstants.PACKAGE_ROV_ASSIST_CALL);
                        assistCallIntent.putExtra(RovFotaHmiConstants.EXTRA_ROV_UPDATE_CALL_TYPE_ASSIST_CALL, 1);
                        context.startActivity(assistCallIntent);
                        sLogUtility.info(RovFotaHmiLogIds.ROVSWERRORPOPUP969_ACTION_SEND_TO_LAUNCH_ASSIST_CALL,
                                "actiontoservice" + RovFotaHmiConstants.PACKAGE_ROV_ASSIST_CALL,
                                RovFotaHmiConstants.TAG + "actiontoservice"
                                        + RovFotaHmiConstants.PACKAGE_ROV_ASSIST_CALL);
                    }
                    SoftwareUpdatePopupPresenter.getInstance()
                            .dismissPopup(RovFotaHmiConstants.POPUP_SOFTWARE_UPDATE_ERROR_POPUP_PU0969);
                }
            }


            TraceLog.exitLog();
        }
    }

    /**
     * @brief RovSoftwareUpdateErrorPopupPU0969Listener is used to handle ExtPopupNotificationListener.
     */
    public class RovSoftwareUpdateErrorPopupPU0969Listener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            sLogUtility.info(RovFotaHmiLogIds.ROVSWERRORPOPUP969_STATE_CHANGE_PARAM,
                    new Integer[]{displayStatus, extInfo, receiptNumber},
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                // Stop 60 sec timer for user interaction.
                SoftwareUpdatePopupPresenter.getInstance().cancelUserInteractionThread();
                SoftwareUpdatePopupPresenter.getInstance().removePopupFromMap(
                        RovFotaHmiConstants.POPUP_SOFTWARE_UPDATE_ERROR_POPUP_PU0969);
                unRegisterReceiver();
            } else if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
                TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "Popup Display changed to SHOW");
                sLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_ERROR_POPUP_PUO969_STATUS_CHANGED_TO_SHOW);
                // Start 60 sec timer for user interaction.
                SoftwareUpdatePopupPresenter.getInstance().startUserInteractionThread();
            } else {
                TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG,
                        "RovSoftwareUpdateErrorPopupPU0969 state change not desired");
            }
            TraceLog.exitLog();
        }
    }
}
