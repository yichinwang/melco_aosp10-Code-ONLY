/**
 * @file        TbmFotaUpdateErrorPopup.java
 * @brief       TbmFotaUpdateErrorPopup is used to show the update of TBM fails ,
 *              SID:Software_Update_TBM_PU0493.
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
 * @brief TbmFotaUpdateErrorPopup is used to show TBM update error
 */
public class TbmFotaUpdateErrorPopup extends TbmFotaUpdateBasePopupHandler {

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_HMI_FUNCTION_ID);

    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 0;

    /**
     * Constant to denote update error popup close button action
     */
    private static final String ACTION_UPDATE_ERROR_CLOSE = "com.tbmupdate.action.UPDATE_ERROR_CLOSE";

    /**
     * Constant to denote update error popup close button action
     */
    private static final String ACTION_UPDATE_ERROR_OK = "com.tbmupdate.action.UPDATE_ERROR_OK";

    /**
     * Static member variable for creating singleton object of TbmFotaUpdateErrorPopup.
     */
    private static TbmFotaUpdateErrorPopup sTbmFotaUpdateErrorPopup = null;

    /**
     * Flag for outside touch.
     */
    private static boolean sIsButtonClicked = false;

    /**
     * Variable to store the value of user on/off.
     */
    private boolean mIsUserOnOff = true;

    /**
     * Instance of device screen size
     */
    private int mScreenSize;

    /**
     * Instance of UserInteractionManager
     */
    private UserInteractionManager mUserInteractionManager;

    /**
     * Instance of TbmUpdateErrorPopupListener.
     */
    private TbmFotaUpdateErrorPopup.TbmUpdateErrorPopupListener mTbmUpdateErrorPopupListener =
            new TbmFotaUpdateErrorPopup.TbmUpdateErrorPopupListener();

    /**
     * Instance of TbmUpdateErrorPopupReceiver.
     */
    private TbmUpdateErrorPopupReceiver mTbmUpdateErrorPopupReceiver;

    /**
     * @brief Constructor for TbmFotaUpdateErrorPopup.
     * @param context : Instance of Context.
     */
    private TbmFotaUpdateErrorPopup(Context context) {
        super(context);
        TraceLog.entryLog();
        mTbmUpdateErrorPopupReceiver = new TbmUpdateErrorPopupReceiver();
        mScreenSize = TbmFotaHmiUtilities.getScreenSize(mContext);
        mUserInteractionManager = UserInteractionManager.getInstance(context);
        registerReceiver();
        TraceLog.exitLog();
    }

    /**
     * @brief Create singleton object of TbmOngoingUpdate.
     * @param context : Instance of Context.
     * @return : singleton object of TbmFotaOngoingUpdatePopup
     */
    public static TbmFotaUpdateErrorPopup getInstance(Context context) {
        if (sTbmFotaUpdateErrorPopup == null) {
            sTbmFotaUpdateErrorPopup = new TbmFotaUpdateErrorPopup(context);
        }
        return sTbmFotaUpdateErrorPopup;
    }

    /**
     * @brief Method used to register .
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_UPDATE_ERROR_CLOSE);
        intentFilter.addAction(ACTION_UPDATE_ERROR_OK);
        if (mContext != null) {
            mContext.registerReceiver(mTbmUpdateErrorPopupReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mTbmUpdateErrorPopupReceiver);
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
     * @brief TbmUpdateErrorPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class TbmUpdateErrorPopupListener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            sLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_ONSTATECHANGED_OF_ERROR_POPUP,
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                unRegisterReceiver();
                mUserInteractionManager.stopTimer();
                if (!sIsButtonClicked) {
                    sendBroadcast(mContext);
                }
                sIsButtonClicked = false;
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
                    TbmFotaHmiStringConstants.TbmUpdate.POPUP_TBM_UPDATE_ERROR_TITLE_TEXT);

            String mTextUpdateMessage1 = TbmFotaHmiUtilities
                    .getResourceString(mContext,
                            TbmFotaHmiStringConstants.TbmUpdate.POPUP_TBM_UPDATE_ERROR_MESSAGE1_TEXT);

            String mTextUpdateMessage2 = TbmFotaHmiUtilities
                    .getResourceString(mContext,
                            TbmFotaHmiStringConstants.TbmUpdate.POPUP_TBM_UPDATE_ERROR_MESSAGE2_TEXT);

            String mTextOkButton = TbmFotaHmiUtilities
                    .getResourceString(mContext,
                            TbmFotaHmiStringConstants.TbmUpdate.POPUP_TBM_UPDATE_ERROR_OK_BUTTON_TEXT);

            // Click event for OK button.
            final Intent okButtonIntent = PopupManager.getInstance().createIntent();
            okButtonIntent.setClass(mContext, TbmFotaUpdateErrorPopup.TbmUpdateErrorPopupReceiver.class);
            okButtonIntent.setAction(ACTION_UPDATE_ERROR_OK);
            final PendingIntent okButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    TbmFotaHmiConstants.POPUP_REQUEST_CODE, okButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            // Click event for Close button.
            final Intent closeButtonIntent = PopupManager.getInstance().createIntent();
            closeButtonIntent.setClass(mContext, TbmFotaUpdateErrorPopup.TbmUpdateErrorPopupReceiver.class);
            closeButtonIntent.setAction(ACTION_UPDATE_ERROR_CLOSE);
            final PendingIntent closeButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    TbmFotaHmiConstants.POPUP_REQUEST_CODE, closeButtonIntent, PendingIntent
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
                views.setTextViewText(R.id.button_one, mTextOkButton);
                views.setOnClickPendingIntent(R.id.button_one, okButtonPendingIntent);
                views.setOnClickPendingIntent(R.id.image_view_icon_close, closeButtonPendingIntent);
                buttonIds = new int[]{R.id.button_one, R.id.image_view_icon_close};

            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .tbm_update_error_popup);
                if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    if (!mIsUserOnOff) {
                        views = new RemoteViews(mContext.getPackageName(), R.layout
                                .tbm_update_error_popup_full_screen);
                    }
                }
                views.setTextViewText(R.id.text_tbm_update_error_header, mSetTitle);
                views.setTextViewText(R.id.text_tbm_fota_update_error_popup_first_description, mTextUpdateMessage1);
                views.setTextViewText(R.id.text_tbm_fota_update_error_popup_second_description, mTextUpdateMessage2);
                views.setTextViewText(R.id.button_tbm_fota_update_error_ok, mTextOkButton);
                views.setOnClickPendingIntent(R.id.button_tbm_fota_update_error_ok, okButtonPendingIntent);
                views.setOnClickPendingIntent(R.id.image_view_close, closeButtonPendingIntent);
                buttonIds = new int[]{R.id.button_tbm_fota_update_error_ok, R.id.image_view_close};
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
                    .showPopup(TbmFotaHmiConstants.POPUP_TBM_UPDATE_FAIL,
                            reqInfo, mTbmUpdateErrorPopupListener);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(okButtonIntent);
            intentList.add(closeButtonIntent);
            mPopupServicePresenter.registerIntent(intentList, mPopupReceiptNumber);
            sLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_SHOW_ERROR_POPUP_RECEIPT_NUMBER,
                    " Error Popup ReceiptNumber: " + mPopupReceiptNumber);
        }

        TraceLog.exitLog();

    }

    /**
     * @brief Method used to dismiss currently showing popup.
     */
    @Override
    public void dismissPopup() {
        TraceLog.entryLog();
        if (mPopupServicePresenter != null) {
            mPopupServicePresenter.dismissPopup(TbmFotaHmiConstants.POPUP_TBM_UPDATE_FAIL);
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
     * @brief TbmUpdateErrorPopupReceiver is used to handle button events.
     */
    public static class TbmUpdateErrorPopupReceiver extends BroadcastReceiver {

        /**
         * @brief Method used to handle receiving events.
         * @param context : Instance of Context.
         * @param intent : Instance of Intent.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null) {
                sIsButtonClicked = true;
                int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
                sLogUtility.info(TbmFotaHmiLogIds.TBM_UPDATE_ERROR_POPUP_RECEIPT_NUMBER,
                        " Receipt Number " + receiptNumber);
                if (intent.getAction().equals(ACTION_UPDATE_ERROR_CLOSE)
                        || intent.getAction().equals(ACTION_UPDATE_ERROR_OK)) {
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
        newIntent.setAction(TbmFotaHmiConstants.ACTION_TBM_UPDATE_NOT_AVAILABLE);
        context.sendBroadcast(newIntent);
    }

}
