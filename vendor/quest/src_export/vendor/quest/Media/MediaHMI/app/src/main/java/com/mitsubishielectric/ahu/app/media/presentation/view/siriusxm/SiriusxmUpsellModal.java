/**
 * @file       SiriusxmSubscriptionModalPopup.java
 * @brief      This file contains implementation of SiriusxmUpsellModal class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Rinson Chacko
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
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmBasePopupHandler;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmPopupPresenterImpl;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This class contains the implementation of SiriusxmUpsellModal for showing
 *        upsell modal.
 */
public class SiriusxmUpsellModal extends SiriusxmBasePopupHandler {

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Integer variable to denote loading popup receipt number.
     */
    private int mPopupReceiptNumber = MediaConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Variable to store SiriusxmUpsellPopupHandlingReceiver.
     */
    private SiriusxmUpsellPopupHandlingReceiver mSiriusxmUpsellPopupHandlingReceiver;

    /**
     * Variable to store SiriusxmUpsellListener object.
     */
    private SiriusxmUpsellListener mSiriusxmUpsellListener = new
            SiriusxmUpsellListener();

    /**
     * @brief Constructor for SiriusxmSubscriptionModalPopup.
     * @param context : Instance of Context.
     */
    public SiriusxmUpsellModal(Context context) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        mSiriusxmUpsellPopupHandlingReceiver = new SiriusxmUpsellPopupHandlingReceiver();
        registerReceiver();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to Show the popup.
     * @param data : Instance of Object.
     */
    @Override
    public void showPopup(Object data) {
        TraceLog.entryLog();
        if (mContext != null) {
            RemoteViews sxmRemoteView;
            sxmRemoteView = new RemoteViews(mContext.getPackageName(), R.layout
                        .popup_sxm_full_screen_upsell);
            sxmRemoteView.setTextViewText(R.id.text_view_popup_title,
                    MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.media_siriusxm_upgrade_your_plan));
            sxmRemoteView.setTextViewText(R.id.button_popup_primary,
                    MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.media_siriusxm_no_game_scheduled_ok_button));
            sxmRemoteView.setTextViewText(R.id.text_view_popup_text,
                    MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.media_siriusxm_upgrade_to_listen));
            String contactNumber = (String) data;
            String secondaryText = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_siriusxm_upgrade_to_listen_secondary_text)
                    + MediaConstants.EMPTY_SPACE_STRING + contactNumber + MediaConstants.CHAR_DOT;
            sxmRemoteView.setTextViewText(R.id.text_view_popup_subtext, secondaryText);

            //Setting Click event for close button.
            final Intent closeIntent = PopupManager.getInstance().createIntent();
            closeIntent.setClass(mContext, SiriusxmUpsellPopupHandlingReceiver.class);
            closeIntent.setAction(SiriusXmConstants.ACTION_POPUP_CLOSE);
            closeIntent.putExtra(SiriusXmConstants.BUNDLE_RECEIPT_NUMBER, mPopupReceiptNumber);
            final PendingIntent avatarPendingIntent = PendingIntent.getBroadcast(mContext,
                    MediaConstants.POPUP_REQUEST_CODE, closeIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            sxmRemoteView.setOnClickPendingIntent(R.id.relative_layout_back_button, avatarPendingIntent);
            //setting click event for cancel button
            sxmRemoteView.setOnClickPendingIntent(R.id.button_popup_primary, avatarPendingIntent);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            int[] buttonIds = {R.id.relative_layout_back_button, R.id.button_popup_primary};
            reqInfo.setShowPriority(PopupConstants.SHOW_PRIORITY_MIN).setRemovalType(
                    PopupConstants.REMOVAL_TYPE_REMAIN).setContent(sxmRemoteView)
                    .setDisplayTime(SiriusXmConstants.POPUP_DISPLAY_TIMEOUT_SXM_POPUP)
                    .setUserOperation(true)
                    .setCanceledOnTouchOutside(true)
                    .setOperationEnabledParts(buttonIds);
            try {
                mPopupReceiptNumber = mPopupServicePresenter.showPopup(SiriusXmConstants
                                .POPUP_TYPE_SONG_ARTIST_NOTIFICATION, reqInfo,
                        mSiriusxmUpsellListener);
                TraceLog.log(MediaConstants.TAG, "on receive artist notification "
                        + mPopupReceiptNumber);
                List<Intent> intentList = new ArrayList<>();
                intentList.add(closeIntent);
                SiriusxmPopupPresenterImpl.getInstance(mContext).registerIntent(intentList,
                        mPopupReceiptNumber);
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
            mPopupServicePresenter.dismissPopup(mPopupReceiptNumber);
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
            mContext.registerReceiver(mSiriusxmUpsellPopupHandlingReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     *  @brief SiriusxmUpsellPopupHandlingReceiver is used to handle button events.
     */
    public static class SiriusxmUpsellPopupHandlingReceiver extends BroadcastReceiver {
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
                        .dismissPopup(receiptNumber, false);
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Clicked close button");
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief SiriusxmUpsellListener is used to handle ExtPopupNotificationListener.
     */
    public class SiriusxmUpsellListener implements ExtPopupNotificationListener {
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
         * @param displayStatus : Show status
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
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
                mPopupServicePresenter.setUpsellPopupStatus(true);
            }
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                unRegisterReceiver();
                mPopupServicePresenter.setUpsellPopupStatus(false);
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "popup not disposed");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to unregister receiver.
         */
        private void unRegisterReceiver() {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, MediaConstants.TAG, "POPUP_UNREGISTER_RECEIVER");
            if (SiriusxmUpsellModal.this.mContext != null) {
                SiriusxmUpsellModal.this.mContext.unregisterReceiver(
                        SiriusxmUpsellModal.this.mSiriusxmUpsellPopupHandlingReceiver);
            }
            TraceLog.exitLog();
        }
    }
}
