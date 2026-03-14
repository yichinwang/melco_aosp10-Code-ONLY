/**
 * @file        SoftwareUpdateIgnitionOffPopup.java
 * @brief       SoftwareUpdateIgnitionOffPopup is used to show place vehicle and ignition off popup,
 *              SID:Software_Update_Vehicle_Motion_PUXXXX.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Roney Joseph
 */

package com.mitsubishielectric.ahu.app.fotahmi.presentation.view;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.fotahmi.R;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiLogIds;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaStringConstants;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaUtilities;
import com.mitsubishielectric.ahu.app.fotahmi.domain.model.SoftwareUpdateBasePopupHandler;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.presenter.SoftwareUpdatePopupPresenter;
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
 * @brief SoftwareUpdateIgnitionOffPopup is used to show place vehicle and ignition off popup
 */
public class SoftwareUpdateIgnitionOffPopup extends SoftwareUpdateBasePopupHandler
        implements IDriverDistractionView {


    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);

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
    private static final int POPUP_DISPLAY_TIMEOUT = 0;

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentCode = 0;

    /**
     * Instance of SoftwareUpdateIgnitionOffPopupListener.
     */
    private SoftwareUpdateIgnitionOffPopupListener mSoftwareUpdateIgnitionOffPopupListener = new
            SoftwareUpdateIgnitionOffPopupListener();

    /**
     * Instance of mSoftwareUpdateIgnitionOffPopupReceiver.
     */
    private SoftwareUpdateIgnitionOffPopupReceiver mSoftwareUpdateIgnitionOffPopupReceiver;


    /**
     * @brief Constructor for SoftwareUpdateIgnitionOffPopup.
     * @param context : Instance of context.
     */
    public SoftwareUpdateIgnitionOffPopup(Context context) {
        super(context);
        mSoftwareUpdateIgnitionOffPopupReceiver = new SoftwareUpdateIgnitionOffPopupReceiver();
        sDriverDistractionPresenter.addView(this);
        mScreenSize = FotaUtilities.getScreenSize(mContext);
        registerReceiver();
    }

    /**
     * @brief Method used to check vehicle is in motion or not
     */
    @Override
    public void show(Object data) {
        mPopupServicePresenter.dismissAllPopup();
        showPopup(data);
    }

    /**
     * @brief Method used to register mSoftwareUpdateIgnitionOffPopupReceiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION_UPDATE_DONE);
        intentFilter.addAction(ACTION_UPDATE_CLOSE);
        if (mContext != null) {
            mContext.registerReceiver(mSoftwareUpdateIgnitionOffPopupReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    private void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unregisterReceiver(mSoftwareUpdateIgnitionOffPopupReceiver);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "SoftwareUpdateIgnitionOffPopUp unRegisterReceiver mContext is null");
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
            String mTextTitle = FotaUtilities
                    .getResourceString(mContext, FotaStringConstants
                            .SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_TITLE);
            String setPlaceVehicleText = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_UPDATE_PLACE_VEHICLE_TEXT);
            String textOkButton = FotaUtilities.getResourceString(mContext,
                    FotaStringConstants.SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_INSTALL_OK);
            // Click event for Ok button.
            final Intent okButtonIntent = PopupManager.getInstance().createIntent();
            okButtonIntent.setClass(mContext, SoftwareUpdateIgnitionOffPopupReceiver.class);
            okButtonIntent.setAction(ACTION_UPDATE_DONE);
            final PendingIntent okButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode++, okButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            // Click event for Close button.
            final Intent closeButtonIntent = PopupManager.getInstance().createIntent();
            closeButtonIntent.setClass(mContext, SoftwareUpdateIgnitionOffPopupReceiver.class);
            closeButtonIntent.setAction(ACTION_UPDATE_CLOSE);
            final PendingIntent closeButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    mPendingIntentCode++, okButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);

            int[] buttonIds;
            RemoteViews views;
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                views = new RemoteViews(mContext.getPackageName(), R.layout.one_button_popup);

                views.setTextViewText(R.id.text_view_title, mTextTitle);
                views.setTextViewText(R.id.text_view_message, setPlaceVehicleText);
                views.setTextViewText(R.id.button_one, textOkButton);
                views.setOnClickPendingIntent(R.id.button_one, okButtonPendingIntent);
                views.setOnClickPendingIntent(R.id.image_view_icon_close, closeButtonPendingIntent);
                buttonIds = new int[] { R.id.button_one, R.id.image_view_icon_close};
            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .software_update_ignition_off_popup);

                views.setTextViewText(R.id.text_software_update, mTextTitle);
                views.setTextViewText(R.id.text_place_vehicle, setPlaceVehicleText);
                views.setTextViewText(R.id.button_ok, textOkButton);
                views.setOnClickPendingIntent(R.id.button_ok, okButtonPendingIntent);
                views.setOnClickPendingIntent(R.id.linear_layout_image_close, closeButtonPendingIntent);
                buttonIds = new int[] { R.id.button_ok, R.id.linear_layout_image_close};
            }

            final ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PopupConstants.DISPOSE_TOUCH_OUTSIDE)
                    .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIMEOUT).setContent(views).setUserOperation(true)
                    .setCanceledOnTouchOutside(true);

            reqInfo.setOperationEnabledParts(buttonIds);
            mPopupReceiptNumber = mPopupServicePresenter
                    .showPopup(FotaHmiConstants.POPUP_SOFTWARE_UPDATE_IGNITION_POPUP,
                    reqInfo, mSoftwareUpdateIgnitionOffPopupListener);
            sLogUtility.info(FotaHmiLogIds.SWIGNITIONPOPUP_SHOWPOPUP_RECEIPT_NO, mPopupReceiptNumber,
                    "mPopupReceiptNumber = " + mPopupReceiptNumber);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(okButtonIntent);
            intentList.add(closeButtonIntent);
            mPopupServicePresenter.registerIntent(intentList, mPopupReceiptNumber);
        } catch (IllegalArgumentException exception) {
            sLogUtility.error(FotaHmiLogIds.SWDRIVERDISTRACTIONPOPUP_SHOWPOPUP_EXCEPTION,
                    exception.getMessage(),
                    FotaHmiConstants.TAG + " IllegalArgumentException : " + exception.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to dismiss currently showing popup.
     */
    @Override
    public void dismissPopup() {
        TraceLog.entryLog();
        if (mPopupServicePresenter
                != null) {
            mPopupServicePresenter.dismissPopup(FotaHmiConstants.POPUP_SOFTWARE_UPDATE_IGNITION_POPUP);
        }
        mPopupReceiptNumber = FotaHmiConstants.INVALID_RECEIPT_NUMBER;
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
            dismissPopup();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief SoftwareUpdateIgnitionOffPopupReceiver is used to handle button events.
     */
    public static class SoftwareUpdateIgnitionOffPopupReceiver extends BroadcastReceiver {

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
                sLogUtility.info(FotaHmiLogIds.SWIGNITIONPOPUP_RECEIPT_NUMBER,
                        receiptNumber,
                        FotaHmiConstants.TAG + " Received receipt number " + receiptNumber);
                sLogUtility.info(FotaHmiLogIds.SWIGNITIONPOPUP_INTENT_RECEIVED,
                        intent.getAction(),
                        FotaHmiConstants.TAG + " Intent Received " + intent.getAction());
                if (receiptNumber != FotaHmiConstants.INVALID_RECEIPT_NUMBER) {
                    SoftwareUpdatePopupPresenter.getInstance()
                            .dismissPopup(FotaHmiConstants.POPUP_SOFTWARE_UPDATE_IGNITION_POPUP);
                }
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief SoftwareUpdateIgnitionOffPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class SoftwareUpdateIgnitionOffPopupListener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            sLogUtility.info(FotaHmiLogIds.SWIGNITIONPOPUP_STATE_CHANGE_PARAM,
                    new Integer[]{displayStatus, extInfo, receiptNumber},
                    "displayStatus = [" + displayStatus + "], extInfo = ["
                            + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                unRegisterReceiver();
            }
            TraceLog.exitLog();
        }
    }
}
