/**
 * @file        TbmFotaOngoingUpdatePopup.java
 * @brief       TbmFotaOngoingUpdatePopup is used to show the ongoing update of TBM popup,
 *              SID:Software_Update_TBM__PU0501.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Sreejith S
 */

package com.mitsubishielectric.ahu.app.tbmfotahmi.presentation.view;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Point;
import android.util.Log;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.tbmfotahmi.R;
import com.mitsubishielectric.ahu.app.tbmfotahmi.common.StatusBarManager;
import com.mitsubishielectric.ahu.app.tbmfotahmi.common.TbmFotaHmiConstants;
import com.mitsubishielectric.ahu.app.tbmfotahmi.common.TbmFotaHmiLogIds;
import com.mitsubishielectric.ahu.app.tbmfotahmi.common.TbmFotaHmiStringConstants;
import com.mitsubishielectric.ahu.app.tbmfotahmi.common.TbmFotaHmiUtilities;
import com.mitsubishielectric.ahu.app.tbmfotahmi.common.UserInteractionManager;
import com.mitsubishielectric.ahu.app.tbmfotahmi.domain.model.TbmFotaUpdateBasePopupHandler;
import com.mitsubishielectric.ahu.app.tbmfotahmi.domain.model.TbmFotaUpdateData;
import com.mitsubishielectric.ahu.app.tbmfotahmi.presentation.presenter.TbmFotaUpdatePopupPresenter;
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
 * @brief TbmFotaOngoingUpdatePopup is used to show ongoing update of TBM.
 */
public class TbmFotaOngoingUpdatePopup extends TbmFotaUpdateBasePopupHandler {


    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_HMI_FUNCTION_ID);

    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 0;

    /**
     * Constant to denote ongoing update popup close button action
     */
    private static final String ACTION_ONGOING_UPDATE_CLOSE = "com.tbmupdate.action.ONGOING_UPDATE_CLOSE";

    /**
     * Constant to denote ongoing update popup close ok action
     */
    private static final String ACTION_ONGOING_UPDATE_OK = "com.tbmupdate.action.ONGOING_UPDATE_OK";

    /**
     * Static member variable for creating singleton object of TbmFotaOngoingUpdatePopup.
     */
    private static TbmFotaOngoingUpdatePopup sTbmFotaOngoingUpdatePopup = null;

    /**
     * Member variable for ok button.
     */
    private Intent mOkButtonIntent;

    /**
     * Member variable for close button.
     */
    private Intent mCloseButtonIntent;

    /**
     * Variable to store the value of screen off/on.
     */
    private boolean mIsUserOnOff = true;

    /**
     * Variable to store the current status of tbm when it is in complete/fail.
     */
    private int mCurentTbmStatus = TbmFotaHmiConstants.CURRENT_TBM_STATUS_IN_ONGOING_DISMISSAL;

    /**
     * Instance of device screen size
     */
    private int mScreenSize;

    /**
     * Integer value to denote pending intent value.
     */
    private int mEcallValue = 0;

    /**
     * Instance of TbmOngoingUpdatePopupListener.
     */
    private TbmFotaOngoingUpdatePopup.TbmOngoingUpdatePopupListener mTbmOngoingUpdatePopupListener =
            new TbmFotaOngoingUpdatePopup.TbmOngoingUpdatePopupListener();

    /**
     * Instance of TbmOngoingUpdatePopupReceiver.
     */
    private TbmOngoingUpdatePopupReceiver mTbmOngoingUpdatePopupReceiver;

    /**
     * Instance of UserInteractionManager
     */
    private UserInteractionManager mUserInteractionManager;

    /**
     * @brief Constructor for TbmOngoingUpdate.
     * @param context : Instance of Context.
     */
    private TbmFotaOngoingUpdatePopup(Context context) {
        super(context);
        TraceLog.entryLog();
        mTbmOngoingUpdatePopupReceiver = new TbmFotaOngoingUpdatePopup.TbmOngoingUpdatePopupReceiver();
        mScreenSize = TbmFotaHmiUtilities.getScreenSize(mContext);
        mUserInteractionManager = UserInteractionManager.getInstance(context);
        TraceLog.exitLog();
    }

    /**
     * @brief Create singleton object of TbmOngoingUpdate.
     * @param context : Instance of Context.
     * @return : singleton object of TbmFotaOngoingUpdatePopup
     */
    public static TbmFotaOngoingUpdatePopup getInstance(Context context) {
        if (sTbmFotaOngoingUpdatePopup == null) {
            sTbmFotaOngoingUpdatePopup = new TbmFotaOngoingUpdatePopup(context);
        }
        return sTbmFotaOngoingUpdatePopup;
    }

    /**
     * @brief Method used to register .
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_ONGOING_UPDATE_CLOSE);
        intentFilter.addAction(ACTION_ONGOING_UPDATE_OK);
        if (mContext != null) {
            mContext.registerReceiver(mTbmOngoingUpdatePopupReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mTbmOngoingUpdatePopupReceiver);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set the status of screen off/on.
     */
    public void setIsUserOnOff(boolean isScreenOff) {
        mIsUserOnOff = isScreenOff;
    }

    /**
     * @brief Method to get UserOnOff status of currently showing popup
     * @return boolean : isUserOnOff
     */
    public boolean getUserOnOff() {
        return mIsUserOnOff;
    }

    /**
     * @brief Method used to set Ecall button value.
     */
    public void setECallValue(int value) {
        mEcallValue = value;
    }

    /**
     * @brief Method used to set current tbm status when it is in complete/fail.
     */
    public void setCurrentTbmUpdateStat(int tbmUpdateStat) {
        mCurentTbmStatus = tbmUpdateStat;
    }

    /**
     * @brief TbmOngoingUpdatePopupListener is used to handle ExtPopupNotificationListener.
     */
    public class TbmOngoingUpdatePopupListener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            sLogUtility.info(TbmFotaHmiLogIds.TBM_FOTA_HMI_ONGOING_ONSTATECHANGED,
                    " onStateChanged: " + displayStatus + " mCurentTbmStatus: "
                            + mCurentTbmStatus + " extInfo: " + extInfo + " receiptNumber: " + receiptNumber);
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE
                    && mCurentTbmStatus == TbmFotaHmiConstants.CURRENT_TBM_STATUS_IN_ONGOING_DISMISSAL) {
                StatusBarManager.getInstance(mContext).addTbmUpdateStatus();
                mUserInteractionManager.stopTimer();
                unRegisterReceiver();
                // Do code to show Updating status in StatusBar
            }
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
                List<Intent> intentList = new ArrayList<>();
                intentList.add(mOkButtonIntent);
                intentList.add(mCloseButtonIntent);
                mPopupServicePresenter.registerIntent(intentList, receiptNumber);
                StatusBarManager.getInstance(mContext).hideTbmUpdateStatus();
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used to show popup with data object
     */
    @Override
    public void show(Object data) {
        TraceLog.entryLog();
        mPopupServicePresenter.dismissAllPopup();
        // Code to hide Updating status in StatusBar
        StatusBarManager.getInstance(mContext).hideTbmUpdateStatus();
        registerReceiver();
        showPopup(data);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to show popup
     */
    @Override
    public void showPopup(Object data) {
        TraceLog.entryLog();
        if (data != null && mContext != null && data instanceof TbmFotaUpdateData) {

            String mSetTitle = TbmFotaHmiUtilities.getResourceString(mContext,
                    TbmFotaHmiStringConstants.TbmUpdate.POPUP_TBM_UPDATE_TITLE_TEXT);

            String mTextUpdateMessage1 = TbmFotaHmiUtilities
                    .getResourceString(mContext,
                            TbmFotaHmiStringConstants.TbmUpdate.POPUP_TBM_ONGOING_UPDATE_AVAILABLE_MESSAGE1_TEXT);

            String mTextUpdateMessage2 = TbmFotaHmiUtilities
                    .getResourceString(mContext,
                            TbmFotaHmiStringConstants.TbmUpdate.POPUP_TBM_ONGOING_UPDATE_AVAILABLE_MESSAGE2_TEXT);

            String mTextUpdateMessage3;

            if (mEcallValue == 0) {
                mTextUpdateMessage3 = TbmFotaHmiUtilities
                        .getResourceString(mContext,
                                TbmFotaHmiStringConstants.TbmUpdate.POPUP_TBM_ONGOING_UPDATE_AVAILABLE_MESSAGE3_TEXT);
            } else {
                mTextUpdateMessage3 = TbmFotaHmiUtilities
                        .getResourceString(mContext,
                                TbmFotaHmiStringConstants.TbmUpdate.POPUP_TBM_UPDATE_MESSAGE3_HELP_TEXT);
            }

            String mTextOkButton = TbmFotaHmiUtilities
                    .getResourceString(mContext,
                            TbmFotaHmiStringConstants.TbmUpdate.POPUP_TBM_ONGOING_OK_BUTTON_TEXT);

            // Click event for OK button.
            mOkButtonIntent = PopupManager.getInstance().createIntent();
            mOkButtonIntent.setClass(mContext, TbmFotaOngoingUpdatePopup.TbmOngoingUpdatePopupReceiver.class);
            mOkButtonIntent.setAction(ACTION_ONGOING_UPDATE_OK);
            final PendingIntent okButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    TbmFotaHmiConstants.POPUP_REQUEST_CODE, mOkButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            // Click event for Close button.
            mCloseButtonIntent = PopupManager.getInstance().createIntent();
            mCloseButtonIntent.setClass(mContext, TbmFotaOngoingUpdatePopup.TbmOngoingUpdatePopupReceiver.class);
            mCloseButtonIntent.setAction(ACTION_ONGOING_UPDATE_CLOSE);
            final PendingIntent closeButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    TbmFotaHmiConstants.POPUP_REQUEST_CODE, mCloseButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            RemoteViews views;
            int[] buttonIds;

            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                if (mIsUserOnOff) {
                    views = new RemoteViews(mContext.getPackageName(), R.layout
                            .one_button_popup_with_three_message);
                } else {
                    views = new RemoteViews(mContext.getPackageName(), R.layout
                            .one_button_popup_full_screen_software_update);
                }
                views.setTextViewText(R.id.text_view_title, mSetTitle);
                views.setTextViewText(R.id.text_view_message, mTextUpdateMessage1);
                views.setTextViewText(R.id.text_view_message2, mTextUpdateMessage2);
                views.setTextViewText(R.id.text_view_message3, mTextUpdateMessage3);
                views.setTextViewText(R.id.button_one, mTextOkButton);
                views.setOnClickPendingIntent(R.id.button_one, okButtonPendingIntent);
                views.setOnClickPendingIntent(R.id.image_view_icon_close, closeButtonPendingIntent);
                buttonIds = new int[]{R.id.button_one, R.id.image_view_icon_close};
            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                            .tbm_ongoing_update_popup);
                if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    if (!mIsUserOnOff) {
                        views = new RemoteViews(mContext.getPackageName(), R.layout
                                .tbm_ongoing_update_popup_full_screen);
                    }
                }
                views.setTextViewText(R.id.text_tbm_name_ongoing_update_header, mSetTitle);
                views.setTextViewText(R.id.text_tbm_ongoing_update_popup_first_description, mTextUpdateMessage1);
                views.setTextViewText(R.id.text_tbm_ongoing_update_popup_second_description, mTextUpdateMessage2);
                views.setTextViewText(R.id.text_tbm_ongoing_update_popup_third_description, mTextUpdateMessage3);
                views.setTextViewText(R.id.button_ongoing_ok, mTextOkButton);
                views.setOnClickPendingIntent(R.id.button_ongoing_ok, closeButtonPendingIntent);
                views.setOnClickPendingIntent(R.id.image_view_close, closeButtonPendingIntent);
                buttonIds = new int[]{R.id.button_ongoing_ok, R.id.image_view_close};
            }

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT)
                    .setContent(views)
                    .setUserOperation(true)
                    .setCanceledOnTouchOutside(true);

            if (!mIsUserOnOff) {
                reqInfo.setDisplayPosition(setDisplayPosition(), true);
            } else {
                // Do Nothing
            }

            reqInfo.setOperationEnabledParts(buttonIds);
            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(TbmFotaHmiConstants.POPUP_TBM_UPDATE_START,
                            reqInfo, mTbmOngoingUpdatePopupListener);
            TraceLog.log(Log.WARN, TbmFotaHmiConstants.TAG, " Ongoing Popup ReceiptNumber: "
                    + mPopupReceiptNumber);
            sLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_SHOW_ONGOING_POPUP_RECEIPT_NUMBER,
                    " Ongoing Popup ReceiptNumber: " + mPopupReceiptNumber);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to dismiss popup
     */
    @Override
    public void dismissPopup() {
        TraceLog.entryLog();
        if (mPopupServicePresenter != null) {
            mPopupServicePresenter.dismissPopup(TbmFotaHmiConstants.POPUP_TBM_UPDATE_START);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set popup display position.
     * @return Point : Position of popup display.
     */
    public Point setDisplayPosition() {
        TraceLog.entryLog();
        int x = TbmFotaHmiConstants.X_POSITION;
        int y = TbmFotaHmiConstants.Y_POSITION;
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
            x = mContext.getResources().getInteger(R.integer.popup_xpos);
            y = mContext.getResources().getInteger(R.integer.popup_ypos);
        } else {
            x = TbmFotaHmiConstants.POPUP_WIDTH;
            y = TbmFotaHmiConstants.POPUP_HEIGHT;
        }
        TraceLog.exitLog();
        return new Point(x, y);
    }


    /**
     * @brief TbmOngoingUpdatePopupReceiver is used to handle button events.
     */
    public static class TbmOngoingUpdatePopupReceiver extends BroadcastReceiver {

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
                sLogUtility.info(TbmFotaHmiLogIds.TBM_ONGOING_UPDATE_POPUP_RECEIPT_NUMBER,
                        "receiptNumber: " + receiptNumber + " action: " + intent.getAction());
                if (intent.getAction().equals(ACTION_ONGOING_UPDATE_OK)
                        || intent.getAction().equals(ACTION_ONGOING_UPDATE_CLOSE)) {
                    sendBroadcast(context);
                }
            }
            TbmFotaUpdatePopupPresenter.getInstance().dismissAllPopup();
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used to handle receiving events to TbmFotaService.
     * @param context : Instance of Context.
     */
    public static void sendBroadcast(Context context) {
        Intent newIntent = new Intent();
        newIntent.addCategory(TbmFotaHmiConstants.CATEGORY_TBM_UPDATE_RESULT);
        newIntent.setPackage(TbmFotaHmiConstants.TBM_FOTA_SERVICE_PACKAGE_NAME);
        newIntent.setAction(TbmFotaHmiConstants.ACTION_TBM_UPDATE_ONGOING);
        context.sendBroadcast(newIntent);
    }
}
