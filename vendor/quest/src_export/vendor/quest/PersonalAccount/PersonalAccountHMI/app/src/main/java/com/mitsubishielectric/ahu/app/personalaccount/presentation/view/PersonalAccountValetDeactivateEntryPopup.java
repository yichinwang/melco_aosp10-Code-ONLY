/**
 * @file PersonalAccountValetDeactivateEntryPopup.java
 * @brief This class to show valet mode deactivate entry popup
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Anila Baby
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
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountPopupModel;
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
 * @brief This class to show valet mode deactivate entry popup
 */
public class PersonalAccountValetDeactivateEntryPopup extends PersonalAccountBasePopupHandler {
    /**
     * Instance of IValetDeactivateConfirmListener
     */
    private static IValetDeactivateConfirmListener sValetDeactivateConfirmListener;
    /**
     * Instance to store valet mode is deactivated popup receipt number
     */
    private int mPopupReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;
    /**
     * Instance to store context
     */
    private Context mContext;
    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Instance of PersonalAccountValetDeactivateEntryPopupListener
     */
    private PersonalAccountValetDeactivateEntryPopupListener mPersonalAccountValetDeactivateEntryPopupListener
            = new PersonalAccountValetDeactivateEntryPopupListener();
    /**
     * Instance of ValetModeDeactivateEntryPopupReceiver
     */
    private ValetModeDeactivateEntryPopupReceiver mValetModeDeactivateEntryReceiver;

    /**
     * Instance of the ScreenResolution class
     */
    private ScreenResolution mScreenResolution;

    /**
     * Instance of IPopupDismissListener
     */
    private IPopupValetDismissListener mPopupValetDismissListener;

    /**
     * @brief Constructor for PersonalAccountBasePopupHandler.
     * @param context : Instance of Context.
     */
    public PersonalAccountValetDeactivateEntryPopup(Context context) {
        super(context);
        mContext = context;
        mValetModeDeactivateEntryReceiver = new ValetModeDeactivateEntryPopupReceiver();
        mScreenResolution = ScreenResolution.getInstance(context);
        registerReceiver();
    }

    /**
     * @brief Method to show popup
     * @param  data : Instance of Object.
     */
    @Override
    public void showPopup(Object data) {
        if (mContext != null) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(),
                    R.layout.popup_valet_deactivate_entry);
            final Intent closeIntent = PopupManager.getInstance().createIntent();
            closeIntent.setClass(mContext, ValetModeDeactivateEntryPopupReceiver.class);
            closeIntent.setAction(UiConstants.ACTION_POPUP_CLOSE);
            final PendingIntent closePendingIntent = PendingIntent.getBroadcast(mContext,
                    UiConstants.POPUP_REQUEST_CODE, closeIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.image_close_btn, closePendingIntent);
            views.setOnClickPendingIntent(R.id.button_deactivate_no, closePendingIntent);
            final Intent yesIntent = PopupManager.getInstance().createIntent();
            yesIntent.setClass(mContext, ValetModeDeactivateEntryPopupReceiver.class);
            yesIntent.setAction(UiConstants.ACTION_POPUP_DEACTIVATE_VALET);
            final PendingIntent yesPendingIntent = PendingIntent.getBroadcast(mContext,
                    UiConstants.POPUP_REQUEST_CODE, yesIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.button_deactivate_yes, yesPendingIntent);
            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            int[] buttonId = {R.id.button_deactivate_yes, R.id.button_deactivate_no, R.id.image_close_btn};
            reqInfo.setShowPriority(UiConstants.POPUP_PRIORITY)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_DISPOSE)
                    .setContent(views)
                    .setUserOperation(true)
                    .setOperationEnabledParts(buttonId)
                    .setDisplayTime(UiConstants.DEFAULT_SHOWING_STATUS)
                    .setCanceledOnTouchOutside(true);
            if (mPopupValetDismissListener != null) {
                mPopupValetDismissListener.onValetModeDeactivateEntryPopupShow(true);
            }
            mPopupReceiptNumber = getPopupPresenterInstance().showPopup(UiConstants
                            .POPUP_TYPE_VALET_MODE_DEACTIVATE_ENTRY, reqInfo,
                    mPersonalAccountValetDeactivateEntryPopupListener);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(closeIntent);
            intentList.add(yesIntent);
            PersonalAccountPopupPresenter.getInstance(mContext).registerIntent(intentList, mPopupReceiptNumber);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_SHOW_POPUP_ACTIVITY_NULL);
        }
    }

    /**
     * @brief Method for set display position of popup
     * @return Point : Points to set display positions will be returned.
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
                x = mContext.getResources().getInteger(R.integer.welcome_popup_position_small_x_value);
                y = mContext.getResources().getInteger(R.integer.welcome_popup_position_small_y_value);
            } else if (screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                x = mContext.getResources().getInteger(R.integer.welcome_popup_position_small_x_value);
                y = mContext.getResources().getInteger(R.integer.welcome_popup_position_small_y_value);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_VALET_DEACTV_ENTRY_POPUP_INVALID_SCREEN_SIZE);
            }

        } else {
            mLogUtility.info(LogUtilityConstants.PA_VALET_DEACTV_ENTRY_POPUP_NULL_SCREEN_RESOLUTION);
        }
        return new Point(x, y);
    }

    /**
     * @brief Method to dismiss popup
     */
    @Override
    public void dismissPopup() {
        if (mPopupReceiptNumber > UiConstants.INVALID_RECEIPT_NUMBER
                && getPopupPresenterInstance() != null && mPopupValetDismissListener != null) {
            mPopupValetDismissListener.onValetModeDeactivateEntryPopupShow(false);
            getPopupPresenterInstance().dismissPopup(mPopupReceiptNumber);
        }
        mPopupReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;
    }

    /**
     * @brief Method to set dismiss listener
     * @param popupValetDismissListener : Instance of IPopupValetDismissListener
     */
    public void setDismissListener(IPopupValetDismissListener popupValetDismissListener) {
        mPopupValetDismissListener = popupValetDismissListener;
    }

    /**
     * @brief Method to set listener
     */
    public void setListener(IValetDeactivateConfirmListener valetDeactivateConfirmListener) {
        sValetDeactivateConfirmListener = valetDeactivateConfirmListener;
    }

    /**
     * @brief Method used to register ValetModePinConditionReceiver.
     */
    private void registerReceiver() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(UiConstants.ACTION_POPUP_CLOSE);
        intentFilter.addAction(UiConstants.ACTION_POPUP_DEACTIVATE_VALET);
        if (mContext != null) {
            mContext.getApplicationContext().registerReceiver(mValetModeDeactivateEntryReceiver, intentFilter);
        }
    }

    /**
     * @brief Class to handle valet mode deactivate entry popup
     */
    public static class ValetModeDeactivateEntryPopupReceiver extends BroadcastReceiver {
        /**
         * Instance of LogUtility
         */
        private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

        /**
         * @brief Method to handle receiving events
         * @param context : Instance of context
         * @param intent : Instance of intent
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
            mLogUtility.info(LogUtilityConstants
                    .PA_VALET_DACTIVT_ENTRY_POPUP_ON_RECEIVE_RECEIPT_NUMBER, receiptNumber);
            mLogUtility.info(LogUtilityConstants
                    .PA_VALET_DACTIVT_ENTRY_POPUP_ON_RECEIVE_INTENT_ACTN, intent.getAction());
            if (intent.getAction().equalsIgnoreCase(UiConstants.ACTION_POPUP_CLOSE)) {
                PersonalAccountPopupPresenter.getInstance(context
                        .getApplicationContext()).dismissPopup(receiptNumber);
                sValetDeactivateConfirmListener = null;
            } else if (intent.getAction().equalsIgnoreCase(UiConstants.ACTION_POPUP_DEACTIVATE_VALET)) {
                PersonalAccountPopupPresenter.getInstance(context
                        .getApplicationContext()).dismissPopup(receiptNumber);
                if (sValetDeactivateConfirmListener != null) {
                    sValetDeactivateConfirmListener.onValetModeDeactivateConfirm();
                    sValetDeactivateConfirmListener = null;
                }
            } else {
                mLogUtility.info(LogUtilityConstants.PA_ON_RECEIVE_NOT_CLICKED_CLOSE_BTN);
            }
        }
    }

    /**
     * @brief PersonalAccountValetDeactivateEntryPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class PersonalAccountValetDeactivateEntryPopupListener implements ExtPopupNotificationListener {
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
            mLogUtility.info(LogUtilityConstants.PA_VALET_DACTIVT_ENTRY_POPUP_STAT_CHNGD_DISPLY_STATUS, displayStatus);
            mLogUtility.info(LogUtilityConstants.PA_VALET_DACTIVT_ENTRY_POPUP_STAT_CHNGD_EXTINFO, extInfo);
            mLogUtility.info(LogUtilityConstants.PA_VALET_DACTIVT_ENTRY_POPUP_STAT_CHNGD_RECPT_NMBR, receiptNumber);
            if ((displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE
                    || extInfo == PopupConstants.REMOVAL_TYPE_DISPOSE)
                    && mPopupValetDismissListener != null) {
                mPopupValetDismissListener.onValetModeDeactivateEntryPopupShow(false);
                PersonalAccountPopupModel.getInstance(mContext.getApplicationContext())
                        .removePopupStatus(UiConstants.POPUP_TYPE_VALET_MODE_DEACTIVATE_ENTRY);
                unRegisterReceiver();
            } else if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                    && mPopupValetDismissListener != null) {
                mPopupValetDismissListener.onValetModeDeactivateEntryPopupShow(true);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_STATE_CHANGED_POPUP_NOT_DISPOSED);

            }
        }

        /**
         * @brief Method used to unregister receiver.
         */
        private void unRegisterReceiver() {
            if (mContext != null) {
                mContext.getApplicationContext()
                        .unregisterReceiver(mValetModeDeactivateEntryReceiver);
            }
        }
    }
}