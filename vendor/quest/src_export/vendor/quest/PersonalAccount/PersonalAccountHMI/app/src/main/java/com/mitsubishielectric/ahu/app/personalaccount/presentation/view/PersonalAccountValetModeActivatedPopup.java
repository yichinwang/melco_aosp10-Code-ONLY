/**
 * @file        PersonalAccountValetModeActivatedPopup.java
 * @brief       This class to show valet mode is activated
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Anila Baby
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Point;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountBasePopupHandler;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountPopupPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This class to show valet mode is activated
 */
public class PersonalAccountValetModeActivatedPopup extends PersonalAccountBasePopupHandler {

    /**
     * Instance to store valet mode activated popup receipt number
     */
    private int mPopupReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Instance to store context
     */
    private Context mContext;

    /**
     * Instance of Log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);


    /**
     * Boolean for receiver register.
     */
    private Boolean mIsReceiverRegister = false;


    /**
     * Instance of PersonalAccountValetModeActivatedPopupListener
     */
    private PersonalAccountValetModeActivatedPopupListener mValetModeActivatedPopupListener
            = new PersonalAccountValetModeActivatedPopupListener();

    /**
     * Instance of the ScreenResolution class
     */
    private ScreenResolution mScreenResolution;

    /**
     * Instance of ValetModeActivatedReceiver
     */
    private ValetModeActivatedReceiver mValetModeActivatedReceiver;

    /**
     * @brief Constructor for PersonalAccountValetModeActivatedPopup.
     * @param context : Instance of Context.
     */
    public PersonalAccountValetModeActivatedPopup(Context context) {
        super(context);
        mContext = context;
        mValetModeActivatedReceiver = new ValetModeActivatedReceiver();
        mScreenResolution = ScreenResolution.getInstance(context);
        registerReceiver();
    }

    /**
     * @brief Method to show valet mode is not activated popup
     * @param  data : Instance of Object.
     */
    @Override
    public void showPopup(Object data) {
        if (mContext != null) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(),
                    R.layout.popup_valet_mode_activated);
            String content = mContext.getString(
                    hmi.common.resources.R.string.pa_valet_mode_activated);
            views.setTextViewText(R.id.text_valet_mode_activated, content);
            final Intent closeIntent = PopupManager.getInstance().createIntent();
            closeIntent.setClass(mContext, ValetModeActivatedReceiver.class);
            closeIntent.setAction(UiConstants.ACTION_POPUP_CLOSE);
            final PendingIntent closePendingIntent = PendingIntent.getBroadcast(mContext,
                    UiConstants.POPUP_REQUEST_CODE, closeIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.layout_button_valet_mode_activated_close, closePendingIntent);

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            int[] buttonId = {R.id.layout_button_valet_mode_activated_close};
            reqInfo.setShowPriority(UiConstants.POPUP_PRIORITY)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setContent(views)
                    .setUserOperation(true)
                    .setOperationEnabledParts(buttonId)
                    .setDisplayPosition(setDisplayPosition(), true)
                    .setDisplayTime(UiConstants.POPUP_DISPLAY_TIMEOUT)
                    .setCanceledOnTouchOutside(true);

            mPopupReceiptNumber = getPopupPresenterInstance().showPopup(UiConstants
                    .POPUP_TYPE_VALET_MODE_ACTIVATED, reqInfo, mValetModeActivatedPopupListener);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(closeIntent);
            PersonalAccountPopupPresenter.getInstance(mContext).registerIntent(intentList, mPopupReceiptNumber);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_VALET_MODE_ACTIVATED_POPUP_ACTIVITY_NULL);

        }
    }

    /**
     * @brief Method to dismiss popup
     */
    @Override
    public void dismissPopup() {
        if (mPopupReceiptNumber > UiConstants.INVALID_RECEIPT_NUMBER
                && getPopupPresenterInstance() != null) {
            getPopupPresenterInstance().dismissPopup(mPopupReceiptNumber);
        }
        mPopupReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;
    }

    /**
     * @brief Method used to register ValetModePinConditionReceiver.
     */
    private void registerReceiver() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(UiConstants.ACTION_POPUP_CLOSE);
        if (mContext != null) {
            mIsReceiverRegister = true;
            mContext.registerReceiver(mValetModeActivatedReceiver, intentFilter);
        }
    }

    /**
     * @brief Method used to set popup display position.
     * @return Point : position.
     */
    public Point setDisplayPosition() {
        int x = UiConstants.X_POSITION;
        int y = UiConstants.Y_POSITION;
        if (mScreenResolution != null) {
            int screenSize = mScreenResolution.getScreenSize();
            if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
                Point p = new Point();
                x = p.x;
                y = p.y;
            } else if (screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                x = mContext.getResources().getInteger(R.integer.popup_x_pos);
                y = mContext.getResources().getInteger(R.integer.popup_y_pos);
            } else if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                x = mContext.getResources().getInteger(R.integer.popup_x_pos_loading_popup);
                y = mContext.getResources().getInteger(R.integer.popup_y_pos_loading_popup);
            } else {
                Point p = new Point();
                x = p.x;
                y = p.y;
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_VALET_MODE_ACTIVATED_POPUP_SCREEN_RESOLUTION_NULL);

        }
        return new Point(x, y);
    }

    /**
     * @brief Class to handle valet mode is activated
     */
    public static class ValetModeActivatedReceiver extends BroadcastReceiver {

        private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

        /**
         * @brief Method to handle receiving events
         * @param context : Instance of context
         * @param intent : Instance of intent
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
            mLogUtility.info(LogUtilityConstants.PA_VALET_MODE_ACTIVTD_POPUP_ONRECEIVE_RECEIPT_NMBR, receiptNumber);
            mLogUtility.info(LogUtilityConstants
                    .PA_VALET_MODE_ACTIVATED_POPUP_ONRECEIVE_INTENT_ACTN, intent.getAction());
            if (intent.getAction().equalsIgnoreCase(UiConstants.ACTION_POPUP_CLOSE)) {
                PersonalAccountPopupPresenter.getInstance(context
                        .getApplicationContext()).dismissPopup(receiptNumber);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_VALET_MODE_ACTIVATED_POPUP_ONRECEIVE_NOT_CLICKED_CLOSE_BTN);
            }
        }
    }

    /**
     * @brief PersonalAccountValetModeActivatedPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class PersonalAccountValetModeActivatedPopupListener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to get the list view details.
         * @param position : Position of the list.
         * @param receiptNumber : Integer value denoting the receipt number.
         * @param resourceId : resource id denoting the list item.
         * @return PopupListItemViewInfo : Instance of PopupListItemViewInfo.
         */
        @Override
        public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int
                resourceId) {
            // need future implementation.
            return null;
        }

        /**
         * @brief Method used to notify when onSeekBarProgressChanged.
         * @param displayStatus : show status
         * @param extInfo : extInfo value.
         * @param receiptNumber : receipt number.
         */
        @Override
        public void onSeekBarProgressChanged(int displayStatus, int extInfo, int receiptNumber) {
            // need future implementation.
        }

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            mLogUtility.info(LogUtilityConstants.PA_VALET_MODE_ACTIVTD_POPUP_ONSTAT_CHNGD_DIS_STATUS, displayStatus);
            mLogUtility.info(LogUtilityConstants.PA_VALET_MODE_ACTIVTD_POPUP_ONSTAT_CHNGD_EXTINFO, extInfo);
            mLogUtility.info(LogUtilityConstants.PA_VALET_MODE_ACTIVTD_POPUP_ONSTAT_CHNGD_RECEIPT_NMBR, receiptNumber);
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE
                    || displayStatus != PopupConstants.DISPLAY_STATUS_REMAIN
                    || extInfo == PopupConstants.REMOVAL_TYPE_REMAIN) {
                unRegisterReceiver();
                mContext = null;
            } else {
                mLogUtility.info(LogUtilityConstants
                        .PA_VALET_MODE_ACTIVATED_POPUP_ONSTATE_CHNGD_POPUP_NOT_DISPOSED);
            }
        }

        /**
         * @brief Method used to unregister receiver.
         */
        private void unRegisterReceiver() {
            if (mContext != null && mIsReceiverRegister) {
                try {
                    mContext.unregisterReceiver(mValetModeActivatedReceiver);
                    mIsReceiverRegister = false;
                } catch (IllegalArgumentException ex) {
                    mLogUtility.warn(LogUtilityConstants
                            .PA_VALET_MODE_ACTIVTD_POPUP_UNREGISTRD_RCEVR_ILLEGAL_ARGU_EXCPTN);
                }
            }
        }
    }
}