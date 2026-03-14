/**
 * @file        SiriusxmDriverFallbackPopup.java
 * @brief       This file contains the implementation of siriusxm driver fallback popup.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anisha Suresh
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.util.Log;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmBasePopupHandler;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmPopupPresenterImpl;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

public class SiriusxmDriverFallbackPopup extends SiriusxmBasePopupHandler {

    /**
     * Constant to denote popup height.
     */
    private static final int POPUP_HEIGHT = 250;

    /**
     * Constant to denote popup height for 8.4".
     */
    private static final int POPUP_HEIGHT_EIGHT_POINT_FOUR = 92;

    /**
     * Integer variable to denote popup height.
     */
    private int mPopupHeight = POPUP_HEIGHT;


    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Integer variable to denote loading popup receipt number.
     */
    private int mPopupReceiptNumber = MediaConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Variable to store SiriusxmDriverFallbackPopupHandlingReceiver.
     */
    private SiriusxmDriverFallbackPopup.SiriusxmDriverFallbackPopupHandlingReceiver
            mSiriusxmDriverFallbackPopupHandlingReceiver;

    /**
     * Variable to store SiriusxmDriverFallbackScheduledListener object.
     */
    private SiriusxmDriverFallbackPopup.SiriusxmDriverFallbackScheduledListener
            mSiriusxmDriverFallbackScheduledListener = new
            SiriusxmDriverFallbackPopup.SiriusxmDriverFallbackScheduledListener();

    /**
     * @brief Constructor for SiriusxmDriverFallbackPopup.
     * @param context : Instance of Context.
     */
    public SiriusxmDriverFallbackPopup(Context context) {
        super(context);
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mContext = context;
        mSiriusxmDriverFallbackPopupHandlingReceiver = new
                SiriusxmDriverFallbackPopup.SiriusxmDriverFallbackPopupHandlingReceiver();
        registerReceiver();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show popup .
     * @param data : Instance of Object.
     */
    @Override
    public void showPopup(Object data) {
        TraceLog.entryLog();
        if (mContext != null && !mPopupServicePresenter.getDistractionPopupVisibleStatus()) {
            RemoteViews sxmRemoteView = new RemoteViews(mContext.getPackageName(), R.layout
                    .popup_sxm_full_screen_one_button);
            sxmRemoteView.setTextViewText(R.id.text_view_popup_title, mContext.getResources()
                    .getText(hmi.common.resources.R.string.media_siriusxm_driver_fallback_title));
            sxmRemoteView.setTextViewText(R.id.button_popup_primary, mContext.getResources()
                    .getText(hmi.common.resources.R.string.media_siriusxm_no_game_scheduled_ok_button));
            sxmRemoteView.setTextViewText(R.id.text_view_popup_text, mContext.getResources()
                    .getText(hmi.common.resources.R.string.media_siriusxm_driver_fallback_text));

            // Setting Click event for close button.
            final Intent closeIntent = PopupManager.getInstance().createIntent();
            closeIntent.setClass(mContext,
                    SiriusxmDriverFallbackPopup.SiriusxmDriverFallbackPopupHandlingReceiver.class);
            closeIntent.setAction(SiriusXmConstants.ACTION_POPUP_CLOSE);
            closeIntent.putExtra(SiriusXmConstants.BUNDLE_RECEIPT_NUMBER, mPopupReceiptNumber);
            final PendingIntent avatarPendingIntent = PendingIntent.getBroadcast(mContext,
                    MediaConstants.POPUP_REQUEST_CODE, closeIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            sxmRemoteView.setOnClickPendingIntent(R.id.relative_layout_back_button, avatarPendingIntent);
            // Setting click event for OK button
            sxmRemoteView.setOnClickPendingIntent(R.id.button_popup_primary, avatarPendingIntent);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            int[] buttonIds = {R.id.relative_layout_back_button, R.id.button_popup_primary};
            reqInfo.setShowPriority(PopupConstants.SHOW_PRIORITY_MIN).setRemovalType(
                    PopupConstants.REMOVAL_TYPE_REMAIN).setContent(sxmRemoteView)
                    .setUserOperation(true)
                    .setCanceledOnTouchOutside(true)
                    .setOperationEnabledParts(buttonIds);
            try {
                mPopupReceiptNumber = mPopupServicePresenter.showPopup(SiriusXmConstants
                                .POPUP_TYPE_SONG_ARTIST_NOTIFICATION, reqInfo,
                        mSiriusxmDriverFallbackScheduledListener);
                TraceLog.log(MediaConstants.TAG, "on receive artist notification "
                        + mPopupReceiptNumber);
                List<Intent> intentList = new ArrayList<>();
                intentList.add(closeIntent);
                SiriusxmPopupPresenterImpl.getInstance(mContext).registerIntent(intentList,
                        mPopupReceiptNumber);
                SiriusxmPopupPresenterImpl.getInstance(mContext).setDistractionPopupVisibleStatus(true);
            } catch (IllegalArgumentException exception) {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "IllegalArgumentException "
                        + exception);
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to dismiss the current showing popup.
     */
    @Override
    public void dismissPopup() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "DISMISS_POPUP");
        if (mPopupReceiptNumber > MediaConstants.INVALID_RECEIPT_NUMBER) {
            mPopupServicePresenter.dismissPopup(mPopupReceiptNumber, true, false);
        }
        mPopupReceiptNumber = MediaConstants.INVALID_RECEIPT_NUMBER;
        TraceLog.log(Log.INFO, MediaConstants.TAG, "POPUP_DISMISS_POPUP_RECEIPT_NUMBER"
                + mPopupReceiptNumber);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to register mPopupHandlingReceiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "POPUP_REGISTER_RECEIVER");
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(SiriusXmConstants.ACTION_POPUP_CLOSE);
        if (mContext != null) {
            mContext.registerReceiver(mSiriusxmDriverFallbackPopupHandlingReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }


    /**
     *  @brief SiriusxmDriverFallbackPopupHandlingReceiver is used to handle button events.
     */
    public static class SiriusxmDriverFallbackPopupHandlingReceiver extends BroadcastReceiver {

        /**
         * @brief Method used to handle receiving events.
         * @param context : Instance of Context.
         * @param intent : Instance of Intent.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
            TraceLog.log(Log.INFO, MediaConstants.TAG, "POPUP_ON_RECEIVE");
            if (intent.getAction().equals(SiriusXmConstants.ACTION_POPUP_CLOSE)) {
                SiriusxmPopupPresenterImpl.getInstance(context.getApplicationContext())
                        .dismissPopup(receiptNumber, false, true);
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Clicked close button");
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief SiriusxmDriverFallbackScheduledListener is used to handle ExtPopupNotificationListener.
     */
    public class SiriusxmDriverFallbackScheduledListener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to get the list view details.
         * @param position : Position of the list.
         * @param receiptNumber : Integer value denoting the receipt number.
         * @param resourceId : Resource id denoting the list item.
         * @return PopupListItemViewInfo : Instance of PopupListItemViewInfo.
         */
        @Override
        public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int
                resourceId) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, MediaConstants.TAG, "ON_LIST_VIEW_GET_VIEW");
            TraceLog.exitLog();
            return null;
        }

        /**
         * @brief Method used to notify when onSeekBarProgressChanged.
         * @param displayStatus : Show status.
         * @param extInfo : ExtInfo value.
         * @param receiptNumber : Receipt number.
         */
        @Override
        public void onSeekBarProgressChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, MediaConstants.TAG, "ON_SEEK_BAR_PROGRESS_CHANGED");
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, MediaConstants.TAG, "ON_STATE_CHANGED_DISPLAY_STATUS "
                    + displayStatus);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_DRIVER_FALLBACK_STATE_CHANGED_DISPLAY_STATUS,
                    "onStateChanged :" + displayStatus);

            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                SiriusxmPopupPresenterImpl.getInstance(mContext).setDistractionPopupVisibleStatus(false);
                unRegisterReceiver();
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_DRIVER_FALLBACK_STATE_CHANGED_DISPLAY_STATUS,
                        "popup not disposed");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to unregister receiver.
         */
        private void unRegisterReceiver() {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, MediaConstants.TAG, "POPUP_UNREGISTER_RECEIVER");
            if (mContext != null) {
                mContext.unregisterReceiver(mSiriusxmDriverFallbackPopupHandlingReceiver);
            }
            TraceLog.exitLog();
        }
    }
}
