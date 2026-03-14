/**
 * @file       SiriusxmBlockExplicitModalPopup.java
 * @brief      This file contains implementation of SiriusxmBlockExplicitModalPopup class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Abhijith
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.util.Log;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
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

/**
 * @brief This class contains the implementation of SiriusxmBlockExplicitModalPopup for channel
 *        locked modal.
 */
public class SiriusxmBlockExplicitModalPopup extends SiriusxmBasePopupHandler {

    /**
     * Variable to store mIsPopupFromWidget object.
     */
    private boolean mIsPopupFromWidget;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Integer variable to denote loading popup receipt number.
     */
    private int mPopupReceiptNumber = MediaConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Variable to store SiriusxmBlockExplicitPopupHandlingReceiver.
     */
    private SiriusxmBlockExplicitPopupHandlingReceiver mSiriusxmBlockExplicitPopupHandlingReceiver;

    /**
     * Variable to store SiriusxmSubscriptionListener object.
     */
    private SiriusxmBlockExplicitListener mSiriusxmBlockExplicitListener = new SiriusxmBlockExplicitListener();

    /**
     * @brief Constructor for SiriusxmBlockExplicitModalPopup.
     * @param context : Instance of Context.
     */
    public SiriusxmBlockExplicitModalPopup(Context context) {
        super(context);
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "SiriusxmBlockExplicitModalPopup() called with: context = [" + context + "]");
        mContext = context;
        mSiriusxmBlockExplicitPopupHandlingReceiver = new
                SiriusxmBlockExplicitPopupHandlingReceiver();
        registerReceiver();
        TraceLog.exitLog();
    }

    /**
     * @brief Constructor for SiriusxmBlockExplicitModalPopup.
     * @param context : Instance of Context.
     * @param isPopupFromWidget : Variable to for isPopupFromWidget.
     */
    public SiriusxmBlockExplicitModalPopup(Context context, boolean isPopupFromWidget) {
        super(context);
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG,  "SiriusxmBlockExplicitModalPopup() called with: context = ["
                + context + "], isPopupFromWidget = [" + isPopupFromWidget + "]");
        mContext = context;
        mIsPopupFromWidget = isPopupFromWidget;
        mSiriusxmBlockExplicitPopupHandlingReceiver = new SiriusxmBlockExplicitPopupHandlingReceiver();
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
            RemoteViews sxmRemoteView = new RemoteViews(mContext.getPackageName(), R.layout
                    .popup_sxm_channel_blocked);

            sxmRemoteView.setTextViewText(R.id.text_view_popup_title, MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_siriusxm_channel_blocked_title));

            sxmRemoteView.setTextViewText(R.id.text_view_popup_text,
                    MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.media_siriusxm_channel_blocked_desc));
            sxmRemoteView.setTextViewText(R.id.button_popup_primary,
                    MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.media_siriusxm_channel_blocked_ok));
            sxmRemoteView.setTextViewText(R.id.button_popup_secondary,
                    MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.media_siriusxm_channel_blocked_go_to_settings));

            //Setting Click event for close button.
            final Intent closeIntent = PopupManager.getInstance().createIntent();
            closeIntent.setClass(mContext, SiriusxmBlockExplicitPopupHandlingReceiver.class);
            closeIntent.setAction(SiriusXmConstants.ACTION_POPUP_CLOSE);
            closeIntent.putExtra(SiriusXmConstants.BUNDLE_RECEIPT_NUMBER, mPopupReceiptNumber);
            final PendingIntent avatarPendingIntent = PendingIntent.getBroadcast(mContext,
                    MediaConstants.POPUP_REQUEST_CODE, closeIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            sxmRemoteView.setOnClickPendingIntent(R.id.relative_button_popup_close, avatarPendingIntent);

            // Setting click event for primary button event.
            final Intent primaryButtonIntent = PopupManager.getInstance().createIntent();
            primaryButtonIntent.setClass(mContext, SiriusxmBlockExplicitPopupHandlingReceiver.class);
            primaryButtonIntent.setAction(SiriusXmConstants.ACTION_POPUP_PRIMARY_BUTTON);
            primaryButtonIntent.putExtra(SiriusXmConstants.BUNDLE_RECEIPT_NUMBER, mPopupReceiptNumber);
            primaryButtonIntent.putExtra(SiriusXmConstants.BUNDLE_POPUP_FROM_WIDGET, mIsPopupFromWidget);

            final PendingIntent primaryButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    MediaConstants.POPUP_REQUEST_CODE, primaryButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            sxmRemoteView.setOnClickPendingIntent(R.id.button_popup_secondary, primaryButtonPendingIntent);
            //setting click event for cancel button
            sxmRemoteView.setOnClickPendingIntent(R.id.button_popup_primary, avatarPendingIntent);
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            int[] buttonIds = {R.id.relative_button_popup_close, R.id.button_popup_secondary,
                R.id.button_popup_primary};
            reqInfo.setShowPriority(PopupConstants.SHOW_PRIORITY_MIN).setRemovalType(
                        PopupConstants.REMOVAL_TYPE_REMAIN).setContent(sxmRemoteView)
                        .setUserOperation(true)
                        .setOperationEnabledParts(buttonIds)
                        .setCanceledOnTouchOutside(true)
                        .setDisplayTime(SiriusXmConstants.POPUP_DISPLAY_TIMEOUT_SXM_POPUP);

            try {
                mPopupReceiptNumber = mPopupServicePresenter.showPopup(SiriusXmConstants
                                .POPUP_TYPE_SONG_ARTIST_NOTIFICATION, reqInfo,
                        mSiriusxmBlockExplicitListener);
                TraceLog.log(MediaConstants.TAG, "on receive artist notification "
                        + mPopupReceiptNumber);
                List<Intent> intentList = new ArrayList<>();
                intentList.add(closeIntent);
                intentList.add(primaryButtonIntent);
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
        TraceLog.log(Log.INFO, MediaConstants.TAG, "POPUP_RECEIPT_NUMBER"
                + mPopupReceiptNumber);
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
        intentFilter.addAction(SiriusXmConstants.ACTION_POPUP_PRIMARY_BUTTON);
        if (mContext != null) {
            mContext.registerReceiver(mSiriusxmBlockExplicitPopupHandlingReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     *  @brief SiriusxmBlockExplicitPopupHandlingReceiver is used to handle button events.
     */
    public static class SiriusxmBlockExplicitPopupHandlingReceiver extends BroadcastReceiver {

        /**
         * @brief Method used to handle receiving events.
         * @param context : Instance of Context.
         * @param intent : Instance of Intent.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            Context appContext = context.getApplicationContext();
            int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
            TraceLog.log(Log.INFO, MediaConstants.TAG, "POPUP_ON_RECEIVE");
            if (intent.getAction().equals(SiriusXmConstants.ACTION_POPUP_CLOSE)) {
                SiriusxmPopupPresenterImpl.getInstance(appContext)
                        .dismissPopup(receiptNumber);
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Clicked close button");
            } else if (intent.getAction().equals(SiriusXmConstants.ACTION_POPUP_PRIMARY_BUTTON)) {
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "POPUP_ON_RECEIVE");
                Bundle extras = intent.getExtras();
                boolean isPopupFromWidget = false;
                if (extras != null) {
                    isPopupFromWidget = extras.getBoolean(SiriusXmConstants.BUNDLE_POPUP_FROM_WIDGET, false);
                }
                int applicationType = ServiceInterfaceManager.getInstance().getMediaHmiData().getApplicationType();
                boolean isWidget = (applicationType == MediaConstants.ApplicationType.MEDIA_WIDGET);
                int frontActivity = ServiceInterfaceManager.getInstance()
                        .getMediaHmiServiceInterface().getTopActivityName();
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "ApplicationType: " + applicationType
                        + "TopActivity: " + frontActivity + " isWidget: " + isWidget);
                SiriusxmPopupPresenterImpl.getInstance(context.getApplicationContext())
                        .switchToSettingsFromPreset(receiptNumber, context.getApplicationContext(), isPopupFromWidget);
                SiriusxmPopupPresenterImpl.getInstance(context.getApplicationContext())
                        .dismissPopup(receiptNumber, false);
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "mIsPopupFromWidget: " + isPopupFromWidget);
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG,
                        "Popup action other than on receive and close button click");
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief SiriusxmBlockExplicitListener is used to handle ExtPopupNotificationListener.
     */
    public class SiriusxmBlockExplicitListener implements ExtPopupNotificationListener {
        /**
         * @brief  Method used to get the list view details.
         * @param  position : Position of the list.
         * @param  receiptNumber : Integer value denoting the receipt number.
         * @param  resourceId : resource id denoting the list item.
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
         * @param displayStatus : show status
         * @param extInfo : extInfo value.
         * @param receiptNumber : receipt number.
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
                mPopupServicePresenter.setBlockExplicitPopupStatus(true);
            } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                unRegisterReceiver();
                mPopupServicePresenter.setBlockExplicitPopupStatus(false);
                if (mPopupServicePresenter.getDismissListener() != null) {
                    mPopupServicePresenter.getDismissListener().onPopupDismiss();
                }
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SETTINGS_BLOCK_EXPLICIT_STATUS,
                        "onStateChanged :popup not disposed");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to unregister receiver.
         */
        private void unRegisterReceiver() {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, MediaConstants.TAG, "POPUP_UNREGISTER_RECEIVER");
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Dismiss Popup inside UNREGISTER_RECEIVER");
            dismissPopup();
            if (SiriusxmBlockExplicitModalPopup.this.mContext != null) {
                SiriusxmBlockExplicitModalPopup.this.mContext.unregisterReceiver(
                        mSiriusxmBlockExplicitPopupHandlingReceiver);
            }
            TraceLog.exitLog();
        }

    }
}