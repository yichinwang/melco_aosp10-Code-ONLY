/**
 * @file        TbmFotaUpdateAvailablePopup.java
 * @brief       TbmFotaUpdateAvailablePopup is used to show tbm update available popup,
 *              SID:Software_Update_TBM_PU0499.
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
import com.mitsubishielectric.ahu.app.tbmfotahmi.common.FotaAudioModeManager;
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
 * @brief TbmFotaUpdateAvailablePopup is used to show TBM update available
 */
public class TbmFotaUpdateAvailablePopup extends TbmFotaUpdateBasePopupHandler {

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_HMI_FUNCTION_ID);

    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 60;

    /**
     * Constant to denote popup update now button action
     */
    private static final String ACTION_UPDATE_NOW = "com.tbmupdate.action.UPDATE_NOW";

    /**
     * Constant to denote popup update later button action
     */
    private static final String ACTION_UPDATE_LATER = "com.tbmupdate.action.UPDATE_LATER";

    /**
     * Constant to denote popup update close button action
     */
    private static final String ACTION_CLOSE = "com.tbmupdate.action.ACTION_CLOSE";

    /**
     * Flag for outside touch.
     */
    private static boolean sIsButtonClicked = false;

    /**
     * Variable to store the value of screen off/on.
     */
    private static boolean sIsUserOnOff;

    /**
     * Instance of device screen size
     */
    private int mScreenSize;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentCode = 0;

    /**
     * Integer value to denote pending intent value.
     */
    private int mEcallValue = 0;

    /**
     * Instance of TbmUpdateAvailablePopupListener.
     */
    private TbmUpdateAvailablePopupListener mTbmUpdateAvailablePopupListener = new TbmUpdateAvailablePopupListener();

    /**
     * Instance of TbmUpdateAvailablePopupReceiver.
     */
    private TbmUpdateAvailablePopupReceiver mTbmUpdateAvailablePopupReceiver;

    /**
     * Instance of UserInteractionManager
     */
    private UserInteractionManager mUserInteractionManager;

    /**
     * @brief Constructor for TbmFotaUpdateAvailablePopup.
     * @param context : Instance of Context.
     */
    public TbmFotaUpdateAvailablePopup(Context context) {
        super(context);
        TraceLog.entryLog();
        mTbmUpdateAvailablePopupReceiver = new TbmUpdateAvailablePopupReceiver();
        mScreenSize = TbmFotaHmiUtilities.getScreenSize(mContext);
        mUserInteractionManager = UserInteractionManager.getInstance(context);
        registerReceiver();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to register .
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_UPDATE_NOW);
        intentFilter.addAction(ACTION_UPDATE_LATER);
        intentFilter.addAction(ACTION_CLOSE);
        if (mContext != null) {
            mContext.registerReceiver(mTbmUpdateAvailablePopupReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mTbmUpdateAvailablePopupReceiver);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set the status of screen off/on.
     */
    public void setIsUserOnOff(boolean isScreenOff) {
        sIsUserOnOff = isScreenOff;
    }

    /**
     * @brief Method used to set Ecall button value.
     */
    public void setECallValue(int value) {
        mEcallValue = value;
    }


    /**
     * @brief TbmUpdateAvailablePopupListener is used to handle ExtPopupNotificationListener.
     */
    public class TbmUpdateAvailablePopupListener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            sLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_ONSTATECHANGED_OF_UPDATE_AVAILABLE_POPUP,
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                sLogUtility.info(TbmFotaHmiLogIds.TBM_UPDATE_AVAILABLE_POPUP_DISPLAY_STATUS_DISPOSE);
                mUserInteractionManager.stopTimer();
                unRegisterReceiver();
                if (!sIsButtonClicked) {
                    sendBroadcast(mContext);
                }
                sIsButtonClicked = false;
            } else if (displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
                sLogUtility.info(TbmFotaHmiLogIds.TBM_UPDATE_AVAILABLE_POPUP_DISPLAY_STATUS_REMAIN);
                mUserInteractionManager.startTimer();

            } else if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
                sLogUtility.info(TbmFotaHmiLogIds.TBM_UPDATE_AVAILABLE_POPUP_DISPLAY_STATUS_SHOW);
                mUserInteractionManager.startTimer();
                FotaAudioModeManager.getInstance().playNotificationTone();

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
                            TbmFotaHmiStringConstants.TbmUpdate.POPUP_TBM_UPDATE_AVAILABLE_MESSAGE1_TEXT);

            String mTextUpdateMessage2 = TbmFotaHmiUtilities
                    .getResourceString(mContext,
                            TbmFotaHmiStringConstants.TbmUpdate.POPUP_TBM_UPDATE_AVAILABLE_MESSAGE2_TEXT);

            String mTextUpdateMessage3;

            if (mEcallValue == 0) {
                mTextUpdateMessage3 = TbmFotaHmiUtilities
                        .getResourceString(mContext,
                                TbmFotaHmiStringConstants.TbmUpdate.POPUP_TBM_UPDATE_AVAILABLE_MESSAGE3_TEXT);
            } else {
                mTextUpdateMessage3 = TbmFotaHmiUtilities
                        .getResourceString(mContext,
                                TbmFotaHmiStringConstants.TbmUpdate.POPUP_TBM_UPDATE_MESSAGE3_HELP_TEXT);
            }


            String mTextUpdateNowbutton = TbmFotaHmiUtilities
                    .getResourceString(mContext,
                            TbmFotaHmiStringConstants.TbmUpdate.POPUP_TBM_UPDATE_NOW_BUTTON_TEXT);

            String mTextUpdateLaterbutton = TbmFotaHmiUtilities
                    .getResourceString(mContext,
                            TbmFotaHmiStringConstants.TbmUpdate.POPUP_TBM_UPDATE_LATER_BUTTON_TEXT);

            // Click event for updateNow button.
            final Intent updateNowIntent = PopupManager.getInstance().createIntent();
            updateNowIntent.setClass(mContext, TbmUpdateAvailablePopupReceiver.class);
            updateNowIntent.setAction(ACTION_UPDATE_NOW);
            final PendingIntent updateNowPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode++, updateNowIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            // Click event for UpdateLater button.
            final Intent updateLaterIntent = PopupManager.getInstance().createIntent();
            updateLaterIntent.setClass(mContext, TbmUpdateAvailablePopupReceiver.class);
            updateLaterIntent.setAction(ACTION_UPDATE_LATER);
            final PendingIntent updateLaterPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode++, updateLaterIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            // Click event for Close button.
            final Intent closeButtonIntent = PopupManager.getInstance().createIntent();
            closeButtonIntent.setClass(mContext, TbmUpdateAvailablePopupReceiver.class);
            closeButtonIntent.setAction(ACTION_CLOSE);
            final PendingIntent closeButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode++, closeButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            RemoteViews views;
            int[] buttonIds;

            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                if (sIsUserOnOff) {
                    views = new RemoteViews(mContext.getPackageName(), R.layout
                            .two_button_popup_with_three_message);
                } else {
                    views = new RemoteViews(mContext.getPackageName(), R.layout
                            .two_button_popup_full_screen);
                }
                views.setTextViewText(R.id.text_view_title, mSetTitle);
                views.setTextViewText(R.id.text_view_message1, mTextUpdateMessage1);
                views.setTextViewText(R.id.text_view_message2, mTextUpdateMessage2);
                views.setTextViewText(R.id.text_view_message3, mTextUpdateMessage3);
                views.setTextViewText(R.id.button_one, mTextUpdateNowbutton);
                views.setTextViewText(R.id.button_two, mTextUpdateLaterbutton);
                views.setOnClickPendingIntent(R.id.button_one, updateNowPendingIntent);
                views.setOnClickPendingIntent(R.id.button_two, updateLaterPendingIntent);
                views.setOnClickPendingIntent(R.id.image_view_icon_close, closeButtonPendingIntent);
                buttonIds = new int[]{R.id.button_one, R.id.button_two, R.id.image_view_icon_close};
            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                            .tbm_update_available_popup);
                if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    if (!sIsUserOnOff) {
                        views = new RemoteViews(mContext.getPackageName(), R.layout
                                .tbm_update_available_popup_full_screen);
                    }
                }
                views.setTextViewText(R.id.text_tbm_fota_popup_title, mSetTitle);
                views.setTextViewText(R.id.text_tbm_fota_update_available_popup_first_description, mTextUpdateMessage1);
                views.setTextViewText(R.id.text_tbm_fota_update_available_popup_second_description,
                        mTextUpdateMessage2);
                views.setTextViewText(R.id.text_tbm_fota_update_available_popup_third_description, mTextUpdateMessage3);
                views.setTextViewText(R.id.button_update_now, mTextUpdateNowbutton);
                views.setTextViewText(R.id.button_update_later, mTextUpdateLaterbutton);
                views.setOnClickPendingIntent(R.id.button_update_now, updateNowPendingIntent);
                views.setOnClickPendingIntent(R.id.button_update_later, updateLaterPendingIntent);
                views.setOnClickPendingIntent(R.id.image_view_close, closeButtonPendingIntent);
                buttonIds = new int[]{R.id.button_update_now, R.id.button_update_later, R.id.image_view_close};
            }

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT)
                    .setContent(views)
                    .setUserOperation(true)
                    .setCanceledOnTouchOutside(true);

            if (!sIsUserOnOff) {
                reqInfo.setDisplayPosition(setDisplayPosition(), true);
            } else {
                // Do Nothing
            }
            reqInfo.setOperationEnabledParts(buttonIds);
            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(TbmFotaHmiConstants.POPUP_TBM_UPDATE_AVAILABLE, reqInfo,
                            mTbmUpdateAvailablePopupListener);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(updateNowIntent);
            intentList.add(updateLaterIntent);
            intentList.add(closeButtonIntent);
            mPopupServicePresenter.registerIntent(intentList, mPopupReceiptNumber);
            sLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_SHOW_UPDATE_AVAILABLE_POPUP_RECEIPT_NUMBER,
                    " Available Popup ReceiptNumber: " + mPopupReceiptNumber);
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
            mPopupServicePresenter.dismissPopup(TbmFotaHmiConstants.POPUP_TBM_UPDATE_AVAILABLE);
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
     * @brief TbmUpdateAvailablePopupReceiver is used to handle button events.
     */
    public static class TbmUpdateAvailablePopupReceiver extends BroadcastReceiver {

        /**
         * @brief Method used to handle receiving events.
         * @param context : Instance of Context.
         * @param intent : Instance of Intent.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            sLogUtility.info(TbmFotaHmiLogIds.TBM_UPDATE_AVAILABLE_POPUP_ON_RECEIVE);
            if (intent != null) {
                sIsButtonClicked = true;
                int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
                sLogUtility.info(TbmFotaHmiLogIds.TBM_UPDATE_AVAILABLE_POPUP_RECEIPT_NUMBER,
                        "receiptNumber: " + receiptNumber + " action: " + intent.getAction());
                if (intent.getAction().equals(ACTION_UPDATE_NOW)) {
                    Intent newIntent = new Intent();
                    newIntent.addCategory(TbmFotaHmiConstants.CATEGORY_TBM_UPDATE_RESULT);
                    newIntent.setPackage(TbmFotaHmiConstants.TBM_FOTA_SERVICE_PACKAGE_NAME);
                    newIntent.setAction(TbmFotaHmiConstants.ACTION_TBM_UPDATE_RESULT);
                    newIntent.putExtra(TbmFotaHmiConstants.EXTRA_TBM_UPDATE_ACTION,
                            TbmFotaHmiConstants.TBM_UPDATE_ACTION_NOW);
                    if (!sIsUserOnOff) {
                        newIntent.putExtra(TbmFotaHmiConstants.TBM_UPDATE_USER_ON_OFF_STATE, false);
                    }
                    context.sendBroadcast(newIntent);
                } else if (intent.getAction().equals(ACTION_UPDATE_LATER)
                        || intent.getAction().equals(ACTION_CLOSE)) {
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
        newIntent.setAction(TbmFotaHmiConstants.ACTION_TBM_UPDATE_RESULT);
        newIntent.putExtra(TbmFotaHmiConstants.EXTRA_TBM_UPDATE_ACTION,
                TbmFotaHmiConstants.TBM_UPDATE_ACTION_LATER);
        context.sendBroadcast(newIntent);
    }

}