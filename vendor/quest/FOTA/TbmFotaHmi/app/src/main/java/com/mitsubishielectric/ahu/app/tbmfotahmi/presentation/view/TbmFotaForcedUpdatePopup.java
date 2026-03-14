/**
 * @file        TbmFotaForcedUpdatePopup.java
 * @brief       TbmFotaForcedUpdatePopup is used to show tbm forced update popup,
 *              SID:Software_Update_TBM_PU0500.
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
 * @brief TbmFotaForcedUpdatePopup is used to show popup of TBM Forced update.
 */
public class TbmFotaForcedUpdatePopup extends TbmFotaUpdateBasePopupHandler {


    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_HMI_FUNCTION_ID);

    /**
     * Constant to denote popup display timeout
     */
    private static final int POPUP_DISPLAY_TIMEOUT = 60;

    /**
     * Constant to denote update popup update now button action
     */
    private static final String ACTION_UPDATE_NOW = "com.tbmupdate.action.FORCED_UPDATE_NOW";

    /**
     * Constant to denote update popup update now button action
     */
    private static final String ACTION_CLOSE = "com.tbmupdate.action.FORCED_UPDATE_CLOSE";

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
    private int mEcallValue = 0;

    /**
     * Instance of TbmForcedUpdatePopupListener.
     */
    private TbmFotaForcedUpdatePopup.TbmForcedUpdatePopupListener mTbmForcedUpdatePopupListener =
            new TbmForcedUpdatePopupListener();

    /**
     * Instance of TbmUpdateAvailablePopupReceiver.
     */
    private TbmForcedUpdatePopupReceiver mTbmForcedUpdatePopupReceiver;

    /**
     * Instance of UserInteractionManager
     */
    private UserInteractionManager mUserInteractionManager;

    /**
     * @brief Constructor for TbmFotaForcedUpdatePopup.
     * @param context : Instance of Context.
     */
    public TbmFotaForcedUpdatePopup(Context context) {
        super(context);
        TraceLog.entryLog();
        mTbmForcedUpdatePopupReceiver = new TbmFotaForcedUpdatePopup.TbmForcedUpdatePopupReceiver();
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
        if (intentFilter != null) {
            intentFilter.addAction(ACTION_UPDATE_NOW);
            intentFilter.addAction(ACTION_CLOSE);
            if (mContext != null) {
                mContext.registerReceiver(mTbmForcedUpdatePopupReceiver, intentFilter);
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mTbmForcedUpdatePopupReceiver);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set the status of user on/off.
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
     * @brief TbmForcedUpdatePopupListener is used to handle ExtPopupNotificationListener.
     */
    public class TbmForcedUpdatePopupListener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            sLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_ONSTATECHANGED_OF_FORCED_UPDATE_POPUP,
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                sLogUtility.info(TbmFotaHmiLogIds.TBM_FORCED_UPDATE_AVAILABLE_POPUP_DISPLAY_STATUS_DISPOSE);
                mUserInteractionManager.stopTimer();
                unRegisterReceiver();
                if (!sIsButtonClicked) {
                    sendBroadcast(mContext, sIsUserOnOff);
                }
                sIsButtonClicked = false;
            } else if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
                sLogUtility.info(TbmFotaHmiLogIds.TBM_FORCED_UPDATE_AVAILABLE_POPUP_DISPLAY_STATUS_SHOW);
                mUserInteractionManager.startTimer();
            } else if (displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
                sLogUtility.info(TbmFotaHmiLogIds.TBM_FORCED_UPDATE_AVAILABLE_POPUP_DISPLAY_STATUS_REMAIN);
                mUserInteractionManager.startTimer();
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
                            TbmFotaHmiStringConstants.TbmUpdate.POPUP_TBM_FORCED_UPDATE_AVAILABLE_MESSAGE1_TEXT);

            String mTextUpdateMessage2 = TbmFotaHmiUtilities
                    .getResourceString(mContext,
                            TbmFotaHmiStringConstants.TbmUpdate.POPUP_TBM_FORCED_UPDATE_AVAILABLE_MESSAGE2_TEXT);

            String mTextUpdateMessage3;

            if (mEcallValue == 0) {
                mTextUpdateMessage3 = TbmFotaHmiUtilities
                        .getResourceString(mContext,
                                TbmFotaHmiStringConstants.TbmUpdate.POPUP_TBM_FORCED_UPDATE_AVAILABLE_MESSAGE3_TEXT);
            } else {
                mTextUpdateMessage3 = TbmFotaHmiUtilities
                        .getResourceString(mContext,
                                TbmFotaHmiStringConstants.TbmUpdate.POPUP_TBM_UPDATE_MESSAGE3_HELP_TEXT);
            }


            String mTextUpdateNowbutton = TbmFotaHmiUtilities
                    .getResourceString(mContext,
                            TbmFotaHmiStringConstants.TbmUpdate.POPUP_TBM_FORCED_UPDATE_NOW_BUTTON_TEXT);

            // Click event for updateNow button.
            final Intent updateNowIntent = PopupManager.getInstance().createIntent();
            updateNowIntent.setClass(mContext, TbmFotaForcedUpdatePopup.TbmForcedUpdatePopupReceiver.class);
            updateNowIntent.setAction(ACTION_UPDATE_NOW);
            final PendingIntent updateNowPendingIntent = PendingIntent.getBroadcast(mContext,
                    TbmFotaHmiConstants.POPUP_REQUEST_CODE, updateNowIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            // Click event for Close button.
            final Intent closeButtonIntent = PopupManager.getInstance().createIntent();
            closeButtonIntent.setClass(mContext, TbmFotaForcedUpdatePopup.TbmForcedUpdatePopupReceiver.class);
            closeButtonIntent.setAction(ACTION_CLOSE);
            final PendingIntent closeButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    TbmFotaHmiConstants.POPUP_REQUEST_CODE, closeButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            RemoteViews views;
            int[] buttonIds;

            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                if (sIsUserOnOff) {
                    views = new RemoteViews(mContext.getPackageName(), R.layout
                            .one_button_popup_with_three_message);
                } else {
                    views = new RemoteViews(mContext.getPackageName(), R.layout
                            .one_button_popup_full_screen);
                }
                views.setTextViewText(R.id.text_view_title, mSetTitle);
                views.setTextViewText(R.id.text_view_message, mTextUpdateMessage1);
                views.setTextViewText(R.id.text_view_message2, mTextUpdateMessage2);
                views.setTextViewText(R.id.text_view_message3, mTextUpdateMessage3);
                views.setTextViewText(R.id.button_one, mTextUpdateNowbutton);
                views.setOnClickPendingIntent(R.id.button_one, updateNowPendingIntent);
                views.setOnClickPendingIntent(R.id.image_view_icon_close, closeButtonPendingIntent);
                buttonIds = new int[]{R.id.button_one, R.id.image_view_icon_close};
            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                            .tbm_forced_update_popup);
                if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    if (!sIsUserOnOff) {
                        views = new RemoteViews(mContext.getPackageName(), R.layout
                                .tbm_forced_update_popup_full_screen);
                    }
                }
                views.setTextViewText(R.id.text_tbm_forced_update_header, mSetTitle);
                views.setTextViewText(R.id.text_tbm_forced_update_popup_first_description, mTextUpdateMessage1);
                views.setTextViewText(R.id.text_tbm_forced_update_popup_second_description, mTextUpdateMessage2);
                views.setTextViewText(R.id.text_tbm_forced_update_popup_third_description, mTextUpdateMessage3);
                views.setTextViewText(R.id.button_forced_update_now, mTextUpdateNowbutton);
                views.setOnClickPendingIntent(R.id.button_forced_update_now, updateNowPendingIntent);
                views.setOnClickPendingIntent(R.id.image_view_close, closeButtonPendingIntent);
                buttonIds = new int[]{R.id.button_forced_update_now, R.id.image_view_close};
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
                    .showPopup(TbmFotaHmiConstants.POPUP_TBM_UPDATE_FORCED_UPDATE,
                            reqInfo, mTbmForcedUpdatePopupListener);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(updateNowIntent);
            intentList.add(closeButtonIntent);
            mPopupServicePresenter.registerIntent(intentList, mPopupReceiptNumber);
            sLogUtility.info(TbmFotaHmiLogIds.TBMFOTAHMI_SHOW_FORCED_POPUP_RECEIPT_NUMBER,
                    " Forced Popup ReceiptNumber: " + mPopupReceiptNumber);
        }
        TraceLog.exitLog();
    }

    @Override
    public void dismissPopup() {
        TraceLog.entryLog();
        if (mPopupServicePresenter != null) {
            mPopupServicePresenter.dismissPopup(TbmFotaHmiConstants.POPUP_TBM_UPDATE_FORCED_UPDATE);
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
     * @brief TbmForcedUpdatePopupReceiver is used to handle button events.
     */
    public static class TbmForcedUpdatePopupReceiver extends BroadcastReceiver {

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
                sLogUtility.info(TbmFotaHmiLogIds.TBM_FORCED_UPDATE_POPUP_RECEIPT_NUMBER,
                        "receiptNumber: " + receiptNumber + " action: " + intent.getAction());
                if (intent.getAction().equals(ACTION_UPDATE_NOW)
                                || intent.getAction().equals(ACTION_CLOSE)) {
                    sendBroadcast(context, sIsUserOnOff);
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
    public static void sendBroadcast(Context context, boolean sIsUserOnOff) {
        Intent newIntent = new Intent();
        newIntent.addCategory(TbmFotaHmiConstants.CATEGORY_TBM_UPDATE_RESULT);
        newIntent.setPackage(TbmFotaHmiConstants.TBM_FOTA_SERVICE_PACKAGE_NAME);
        newIntent.setAction(TbmFotaHmiConstants.ACTION_TBM_UPDATE_RESULT);
        if (UserInteractionManager.getInstance(context).isPowerButtonPressed()) {
            newIntent.putExtra(TbmFotaHmiConstants.EXTRA_TBM_UPDATE_ACTION,
                    TbmFotaHmiConstants.TBM_UPDATE_ACTION_LATER);
        } else {
            newIntent.putExtra(TbmFotaHmiConstants.EXTRA_TBM_UPDATE_ACTION,
                    TbmFotaHmiConstants.TBM_UPDATE_ACTION_NOW);
        }
        sLogUtility.warn(TbmFotaHmiLogIds.TBM_FOTA_FORCED_UPDATE_POPUP_POWER_BUTTON_PRESSED,
                UserInteractionManager.getInstance(context).isPowerButtonPressed());
        if (!sIsUserOnOff) {
            newIntent.putExtra(TbmFotaHmiConstants.TBM_UPDATE_USER_ON_OFF_STATE, false);
        }
        context.sendBroadcast(newIntent);
    }
}
