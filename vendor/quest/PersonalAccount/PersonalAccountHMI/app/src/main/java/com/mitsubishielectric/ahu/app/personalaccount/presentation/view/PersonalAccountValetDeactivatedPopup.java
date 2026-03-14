/**
 * @file        PersonalAccountValetDeactivatedPopup.java
 * @brief       This class to show valet mode is deactivated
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
 * @brief This class to show valet mode is deactivated
 */
public class PersonalAccountValetDeactivatedPopup extends PersonalAccountBasePopupHandler {

    /**
     * Instance to store valet mode is deactivated popup receipt number
     */
    private int mPopupReceiptNumber = UiConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Instance to store context
     */
    private Context mContext;

    /**
     * Instance of the ScreenResolution class
     */
    private ScreenResolution mScreenResolution;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Instance of IPersonalAccountValetDeactivatedListener
     */
    private IPersonalAccountValetDeactivatedListener mIPersonalAccountValetDeactivatedListener;

    /**
     * Instance of PersonalAccountValetModePinConditionPopupListener
     */
    private PersonalAccountValetModeNotActivatedPopupListener mValetModeNotActivatedPopupListener
            = new PersonalAccountValetModeNotActivatedPopupListener();

    /**
     * Instance of ValetModeDeactivatedReceiver
     */
    private ValetModeDeactivatedReceiver mValetModeDeactivatedReceiver;

    /**
     * @brief Constructor for PersonalAccountValetDeactivatedPopup.
     * @param context : Instance of Context.
     */
    public PersonalAccountValetDeactivatedPopup(Context context) {
        super(context);
        mContext = context;
        mValetModeDeactivatedReceiver = new ValetModeDeactivatedReceiver();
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
                    R.layout.popup_valet_mode_not_activated);

            String text = mContext.getString(
                    hmi.common.resources.R.string.pa_valet_mode_deactivated_text);
            views.setTextViewText(R.id.text_valet_mode_not_activated, text);

            final Intent closeIntent = PopupManager.getInstance().createIntent();
            closeIntent.setClass(mContext, ValetModeDeactivatedReceiver.class);
            closeIntent.setAction(UiConstants.ACTION_POPUP_CLOSE);
            final PendingIntent closePendingIntent = PendingIntent.getBroadcast(mContext,
                    UiConstants.POPUP_REQUEST_CODE, closeIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.layout_button_valet_mode_not_activated_close, closePendingIntent);

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            int[] buttonId = {R.id.layout_button_valet_mode_not_activated_close};
            reqInfo.setShowPriority(UiConstants.POPUP_PRIORITY)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setContent(views)
                    .setUserOperation(true)
                    .setOperationEnabledParts(buttonId)
                    .setDisplayPosition(setDisplayPosition(), true)
                    .setDisplayTime(UiConstants.POPUP_DISPLAY_TIMEOUT)
                    .setCanceledOnTouchOutside(true)
                    .setDisplayPosition(setDisplayPosition(), true);

            mPopupReceiptNumber = getPopupPresenterInstance().showPopup(UiConstants
                    .POPUP_TYPE_VALET_MODE_DEACTIVATED, reqInfo, mValetModeNotActivatedPopupListener);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(closeIntent);
            PersonalAccountPopupPresenter.getInstance(mContext).registerIntent(intentList, mPopupReceiptNumber);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_VALET_DEACTVTD_SHOW_POPUP_ACTIVITY_NULL);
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
     * @brief Method to set listener to valet mode deactivated popup
     * @param iPersonalAccountValetDeactivatedListener : Instance of IPersonalAccountValetDeactivatedListener
     */
    public void setValetModeDeactivatedListener(
            IPersonalAccountValetDeactivatedListener iPersonalAccountValetDeactivatedListener) {
        mIPersonalAccountValetDeactivatedListener = iPersonalAccountValetDeactivatedListener;
    }

    /**
     * @brief Method used to register ValetModePinConditionReceiver.
     */
    private void registerReceiver() {
        mLogUtility.info(LogUtilityConstants.PA_VALET_DEACTVTD_POPUP_REGISTER_RECEIVER);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(UiConstants.ACTION_POPUP_CLOSE);
        if (mContext != null) {
            mContext.registerReceiver(mValetModeDeactivatedReceiver, intentFilter);
        }
    }

    /**
     * @brief Method used to set popup display position.
     * @return Point : position.
     */
    private Point setDisplayPosition() {
        int x = UiConstants.X_POSITION;
        int y = UiConstants.Y_POSITION;
        if (mScreenResolution != null) {
            int screenSize = mScreenResolution.getScreenSize();

            if (screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                x = mContext.getResources().getInteger(R.integer.popup_x_pos);
                y = mContext.getResources().getInteger(R.integer.popup_y_pos);
            } else {
                Point p = new Point();
                x = p.x;
                y = p.y;
            }
        }
        return new Point(x, y);
    }

    /**
     * @brief Class to handle valet mode is deactivated
     */
    public static class ValetModeDeactivatedReceiver extends BroadcastReceiver {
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
            mLogUtility.info(LogUtilityConstants.PA_VALET_DEACTVTD_ON_RECEIVE_RECEIPT_NMBR, receiptNumber);
            mLogUtility.info(LogUtilityConstants.PA_VALET_DEACTVTD_ON_RECEIVE_INTENT_ACTN, intent.getAction());
            if (intent.getAction().equalsIgnoreCase(UiConstants.ACTION_POPUP_CLOSE)) {
                PersonalAccountPopupPresenter.getInstance(context
                        .getApplicationContext()).dismissPopup(receiptNumber);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_VALET_DEACTVTD_ON_RECEIVE_NOT_CLICKED_CLOSE_BTN);
            }
        }
    }

    /**
     * @brief PersonalAccountValetModeNotActivatedPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class PersonalAccountValetModeNotActivatedPopupListener implements ExtPopupNotificationListener {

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
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                mIPersonalAccountValetDeactivatedListener.onValetModeDeactivatedPopupDismiss();
                unRegisterReceiver();
                mContext = null;
                mIPersonalAccountValetDeactivatedListener = null;
            } else {
                mLogUtility.info(LogUtilityConstants.PA_VALET_DEACTVTD_STATE_CHNGD_POPUP_NOT_DISPOSED);
            }
        }

        /**
         * @brief Method used to unregister receiver.
         */
        private void unRegisterReceiver() {
            mLogUtility.info(LogUtilityConstants.PA_VALET_DEACTVTD_POPUP_UNREGISTER_RECEIVER);
            if (mContext != null) {
                mContext.unregisterReceiver(mValetModeDeactivatedReceiver);
            }
        }
    }
}