/**
 * @file      DabGenericPopup.java
 * @brief     This class contains the method  for show pop .
 * @copyright COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Harish Kumar K
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.util.Log;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.DabBasePopupHandler;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.CommonPopupPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.dab.DabPopupPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation for DabGenericPopup class.
 *        DabGenericPopup contains the implementations required Pop up.
 */
public class DabGenericPopup extends DabBasePopupHandler implements IMediaBaseView {



    /**
     * Static final string to store receipt of dismissing popup.
     */
    public static final String POPUP_DISMISS_POPUP_RECEIPT_NUMBER = "POPUP_DISMISS_POPUP_RECEIPT_NUMBER";

    /**
     * Static final string to store receipt of showing popup.
     */
    public static final String POPUP_SHOW_POPUP_RECEIPT_NUMBER = "POPUP_SHOW_POPUP_RECEIPT_NUMBER ";
    /**
     * Variable to hold shown status.
     */
    private static boolean sIsShowing = false;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * CommonPopupPresenter Instance
     */
    private CommonPopupPresenter mCommonPopupPresenter;

    /**
     * Integer variable to denote loading popup receipt number.
     */
    private int mDabPopupReceiptNumber = MediaConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Instance of DabPopupListener.
     */
    private DabGenericPopup.DabPopupListener mDabPopupListener =
            new DabGenericPopup.DabPopupListener();

    /**
     * Instance of DabFunctionNotAvailablePopupHandlingReceiver.
     */
    private DabGenericPopup.DabGenericPopupHandlingReceiver
            mDabFunctionNotAvailablePopupHandlingReceiver;

    /**
     * Variable to store the status of popup registration
     */
    private boolean mIsPopupRegistered;

    /**
     * Variable check the hardkey registered status.
     */
    private boolean mIsHardKeyButtonRegistered = false;

    /**
     * Variable to store mIsUnSubscribedOnScreenOff status.
     */
    private boolean mIsUnSubscribedOnScreenOff = false;

    /**
     * @param context : Instance of Context.
     * @brief Constructor for DabGenericPopup.
     */
    public DabGenericPopup(Context context) {
        super(context);
        mContext = context;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mDabFunctionNotAvailablePopupHandlingReceiver =
                new DabGenericPopup.DabGenericPopupHandlingReceiver();
        mCommonPopupPresenter = new CommonPopupPresenter(this);
        mCommonPopupPresenter.start();
        registerReceiver();
    }

    /**
     * @brief Method used to Show the popup.
     * @param popupType : Type of popup
     * @param data : Instance of Object.
     */
    @Override
    public void showPopup(int popupType, Object data) {
        TraceLog.entryLog();
        if (popupType == MediaConstants.MediaPopupType.BUTTONLESS) {
            showButtonlessPopup(data);
        } else if (popupType == MediaConstants.MediaPopupType.ONE_BUTTON) {
            showOneButtonPopup(data);
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Popup type not handled");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to dismiss the current showing popup.
     */
    @Override
    public void dismissPopup() {
        TraceLog.entryLog();
        if (getDabPopupPresenter() != null && mDabPopupReceiptNumber > MediaConstants.INVALID_RECEIPT_NUMBER) {
            getDabPopupPresenter().dismissPopup(mDabPopupReceiptNumber);
        }
        mDabPopupReceiptNumber = MediaConstants.INVALID_RECEIPT_NUMBER;
        TraceLog.log(Log.INFO, MediaConstants.TAG, POPUP_DISMISS_POPUP_RECEIPT_NUMBER + mDabPopupReceiptNumber);
        mLogUtility.info(DabHmiLogIds.DAB_FUNCTION_NOT_AVAILABLE_POP_UP_DISMISS_RECEIPT_NUMBER, mDabPopupReceiptNumber);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show buttonless popup.
     * @param data : Message to be shown in popup
     */
    public void showButtonlessPopup(Object data) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_SERVICE_NOT_AVAILABLE_POP_UP_SHOW_POPUP);
        if (mContext != null) {
            RemoteViews remoteViews = new RemoteViews(mContext.getPackageName(), R.layout
                    .pop_layout_service_not_available);
            if (data != null) {
                remoteViews.setTextViewText(R.id.text_view_function_not_available, data.toString());
            }
            remoteViews.setTextViewText(R.id.text_view_function_name, "");
            //Setting Click event for primary button.
            final Intent primaryButtonIntent = PopupManager.getInstance().createIntent();
            primaryButtonIntent.setClass(mContext,
                    DabGenericPopup.DabGenericPopupHandlingReceiver.class);
            primaryButtonIntent.setAction(MediaConstants.ACTION_DAB_POPUP_PRIMARY_BUTTON);
            final PendingIntent avatarPendingIntent = PendingIntent.getBroadcast(mContext,
                    MediaConstants.POPUP_REQUEST_CODE, primaryButtonIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            remoteViews.setOnClickPendingIntent(R.id.linear_back_press, avatarPendingIntent);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            int[] buttonIds = {R.id.linear_back_press};
            reqInfo.setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                    .setContent(remoteViews)
                    .setUserOperation(true)
                    .setCanceledOnTouchOutside(true)
                    .setOperationEnabledParts(buttonIds);
            try {
                mDabPopupReceiptNumber = getDabPopupPresenter().showPopup(MediaConstants
                        .POPUP_TYPE_SERVICE_NOT_AVAILABLE, reqInfo, mDabPopupListener);
                TraceLog.log(Log.INFO, MediaConstants.TAG,
                        POPUP_SHOW_POPUP_RECEIPT_NUMBER + mDabPopupReceiptNumber);
                List<Intent> intentList = new ArrayList<>();
                intentList.add(primaryButtonIntent);
                DabPopupPresenterImpl.getInstance(mContext).registerIntent(intentList,
                        mDabPopupReceiptNumber);
            } catch (IllegalArgumentException exception) {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "IllegalArgumentException " + exception);
            }
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "activity is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Inside showButtonlessPopup()"
                    + "Context is null");

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show one button popup.
     * @param data : Message to be shown in popup
     */
    public void showOneButtonPopup(Object data) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_FUNCTION_NOT_AVAILABLE_POP_UP_SHOW_POPUP);
        if (mContext != null) {
            RemoteViews remoteViews = new RemoteViews(mContext.getPackageName(), R.layout.one_button_popup);
            if (data != null) {
                remoteViews.setTextViewText(R.id.text_view_message, data.toString());
            }
            remoteViews.setTextViewText(R.id.button_one, mContext.getResources()
                    .getText(hmi.common.resources.R.string.media_text_popup_ok));
            //Setting Click event for primary button.
            final Intent primaryButtonIntent = PopupManager.getInstance().createIntent();
            primaryButtonIntent.setClass(mContext,
                    DabGenericPopup.DabGenericPopupHandlingReceiver.class);
            primaryButtonIntent.setAction(MediaConstants.ACTION_DAB_POPUP_PRIMARY_BUTTON);
            final PendingIntent avatarPendingIntent = PendingIntent.getBroadcast(mContext,
                    MediaConstants.POPUP_REQUEST_CODE, primaryButtonIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            remoteViews.setOnClickPendingIntent(R.id.image_view_icon_close, avatarPendingIntent);
            remoteViews.setOnClickPendingIntent(R.id.button_one, avatarPendingIntent);
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            int[] buttonIds = {R.id.image_view_icon_close, R.id.button_one};
            reqInfo.setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                    .setContent(remoteViews)
                    .setUserOperation(true)
                    .setCanceledOnTouchOutside(true)
                    .setOperationEnabledParts(buttonIds);
            try {
                mDabPopupReceiptNumber = getDabPopupPresenter().showPopup(MediaConstants
                        .POPUP_TYPE_FUNCTION_NOT_AVAILABLE, reqInfo, mDabPopupListener);
                TraceLog.log(Log.INFO, MediaConstants.TAG,
                        POPUP_SHOW_POPUP_RECEIPT_NUMBER + mDabPopupReceiptNumber);
                List<Intent> intentList = new ArrayList<>();
                intentList.add(primaryButtonIntent);
                DabPopupPresenterImpl.getInstance(mContext).registerIntent(intentList,
                        mDabPopupReceiptNumber);
            } catch (IllegalArgumentException exception) {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "IllegalArgumentException " + exception);
            }
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "activity is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Inside showOneButtonPopup()"
                    + "Context is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to register mPopupHandlingReceiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(SiriusXmConstants.ACTION_POPUP_CLOSE);
        intentFilter.addAction(MediaConstants.ACTION_DAB_POPUP_PRIMARY_BUTTON);
        if (mContext != null && !mIsPopupRegistered) {
            mContext.registerReceiver(mDabFunctionNotAvailablePopupHandlingReceiver, intentFilter);
            mIsPopupRegistered = true;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unregister receiver.
     */
    public void unRegisterReceiver() {
        TraceLog.entryLog();
        if (mContext != null && mIsPopupRegistered) {
            mContext.unregisterReceiver(mDabFunctionNotAvailablePopupHandlingReceiver);
            mIsPopupRegistered = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get popup status .
     * @return sIsShowing : popup status
     */
    public static boolean getIsShowing() {
        return sIsShowing;
    }

    /**
     * @param isShowing : showing status
     * @brief Method used to set popup status .
     */
    public static void setsIsShowing(boolean isShowing) {
        TraceLog.entryLog();
        sIsShowing = isShowing;
        TraceLog.log(Log.INFO, TAG, "setsIsShowing Value" + isShowing);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to be notified for HK Back Btn press.
     */
    @Override
    public void onBackButtonPressed() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "On PopUp back button click");
        setsIsShowing(false);
        mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "onBackButtonPressed Popup");
        DabPopupPresenterImpl.getInstance(mContext
                .getApplicationContext()).dismissPopup(mDabPopupReceiptNumber);
        TraceLog.log(Log.INFO, MediaConstants.TAG, "Clicked hard back button");
        TraceLog.exitLog();
    }

    /**
     * @brief DabFunctionNotAvailablePopupHandlingReceiver is used to handle button events.
     */
    public static class DabGenericPopupHandlingReceiver extends BroadcastReceiver {

        /**
         * @param context : Instance of Context.
         * @param intent  : Instance of Intent.
         * @brief Method used to handle receiving events.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
            if (intent.getAction().equals(MediaConstants.ACTION_DAB_POPUP_PRIMARY_BUTTON)) {
                setsIsShowing(false);
                DabPopupPresenterImpl.getInstance(context
                        .getApplicationContext()).dismissPopup(receiptNumber);
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Clicked close button");
            }
            TraceLog.exitLog();
        }
    }


    /**
     * @brief DabPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class DabPopupListener implements ExtPopupNotificationListener {

        /**
         * @param position      : Position of the list.
         * @param receiptNumber : Integer value denoting the receipt number.
         * @param resourceId    : resource id denoting the list item.
         * @return PopupListItemViewInfo : Instance of PopupListItemViewInfo.
         * @brief Method used to get the list view details.
         */
        @Override
        public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int
                resourceId) {
            TraceLog.entryLog();
            TraceLog.exitLog();
            return null;
        }

        /**
         * @param displayStatus : show status
         * @param extInfo       : extInfo value.
         * @param receiptNumber : receipt number.
         * @brief Method used to notify when onSeekBarProgressChanged.
         */
        @Override
        public void onSeekBarProgressChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        /**
         * @param displayStatus : Popup showing status.
         * @param extInfo       : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         * @brief Method used to notify when the state of popup changed.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, MediaConstants.TAG, "ON_STATE_CHANGED_DISPLAY_STATUS " + displayStatus);
            switch (displayStatus) {
                case PopupConstants.DISPLAY_STATUS_DISPOSE:
                    unRegisterReceiver();
                    mLogUtility.info(DabHmiLogIds.DAB_POP_UP_DISPLAY_STATUS, "DISPLAY_STATUS_DISPOSE");
                    manageHardKeyUnSubscription();
                    break;
                case PopupConstants.DISPLAY_STATUS_REMAIN:
                    mLogUtility.info(DabHmiLogIds.DAB_POP_UP_DISPLAY_STATUS, "DISPLAY_STATUS_REMAIN");
                    manageHardKeyUnSubscription();
                    break;
                case PopupConstants.DISPLAY_STATUS_SHOW:
                    mLogUtility.info(DabHmiLogIds.DAB_POP_UP_DISPLAY_STATUS, "DISPLAY_STATUS_SHOW");
                    manageHardKeySubscription();
                    break;
                default:
                    TraceLog.log(Log.INFO, MediaConstants.TAG, "popup not disposed");
                    break;
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to notify the screen off status
     * @param isScreenOn : screen on status
     */
    @Override
    public void notifyScreenOffStatus(boolean isScreenOn) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_SCREEN_OFF_ON_STATUS, isScreenOn);
        mLogUtility.info(DabHmiLogIds.DAB_HK_RECEIVER_UNSUBSCRIBED_ON_SCREEN_OFF, mIsUnSubscribedOnScreenOff);
        if (MediaUtils.isEightPointFour(mContext)) {
            if (isScreenOn) {
                if (mIsUnSubscribedOnScreenOff) {
                    manageHardKeySubscription();
                    mIsUnSubscribedOnScreenOff = Boolean.FALSE;
                } else {
                    TraceLog.log(Log.INFO, TAG, "Not unSubscribed on screen off");
                }
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "If Case Screenstatus :" + isScreenOn);
            } else {
                if (mIsHardKeyButtonRegistered) {
                    manageHardKeyUnSubscription();
                    mIsUnSubscribedOnScreenOff = Boolean.TRUE;
                } else {
                    TraceLog.log(Log.INFO, TAG, "mIsHKRegistered is  " + mIsHardKeyButtonRegistered);
                }
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Else Case Screenstatus :" + isScreenOn);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "notifyScreenOffStatus Screen variant is not 8.4");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to subscribe HK back button.
     */
    private void manageHardKeySubscription() {
        TraceLog.entryLog();
        if (MediaUtils.isEightPointFour(mContext)) {
            if (mCommonPopupPresenter != null) {
                mCommonPopupPresenter.start();
                mCommonPopupPresenter.subscribeHkBackBtn();
                mIsHardKeyButtonRegistered = true;
                mLogUtility.info(DabHmiLogIds.DAB_HARD_KEY_SUBSCRIBED, "subscribeHKBackBtn");
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Screen variant is not 8.4");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to unsubscribe HK back button.
     */
    private void manageHardKeyUnSubscription() {
        TraceLog.entryLog();
        if (MediaUtils.isEightPointFour(mContext)) {
            if (mCommonPopupPresenter != null) {
                mCommonPopupPresenter.unsubscribeHkBackBtn();
                mIsHardKeyButtonRegistered = false;
                mCommonPopupPresenter.stop();
                mLogUtility.info(DabHmiLogIds.DAB_HARD_KEY_UNSUBSCRIBED, "unsubscribeHKBackBtn");
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Screen variant is not 8.4");
        }
        TraceLog.exitLog();
    }


}

