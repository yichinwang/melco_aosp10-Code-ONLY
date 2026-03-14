/**
 * @file       SiriusxmGameScheduledPopup.java
 * @brief      This file contains implementation of SiriusxmGameScheduledPopup class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Abhijith
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmBasePopupHandler;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmPopupPresenterImpl;

import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmChannelContent;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * @brief This class contains the implementation of SiriusxmGameScheduledPopup for showing
 *        preset game modal.
 */
public class SiriusxmGameScheduledPopup extends SiriusxmBasePopupHandler {

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Integer variable to denote loading popup receipt number.
     */
    private int mPopupReceiptNumber = MediaConstants.INVALID_RECEIPT_NUMBER;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store SiriusxmGameScheduledPopupHandlingReceiver.
     */
    private SiriusxmGameScheduledPopupHandlingReceiver mSiriusxmGameScheduledPopupHandlingReceiver;

    /**
     * Variable to store SiriusxmGameScheduledListener object.
     */
    private SiriusxmGameScheduledListener mSiriusxmGameScheduledListener = new
            SiriusxmGameScheduledListener();

    /**
     * @brief Constructor for SiriusxmGameScheduledPopup.
     * @param context : Instance of Context.
     */
    public SiriusxmGameScheduledPopup(Context context) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mSiriusxmGameScheduledPopupHandlingReceiver = new SiriusxmGameScheduledPopupHandlingReceiver();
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
            SiriusxmChannelContent channelContent = (SiriusxmChannelContent) data;
            RemoteViews sxmRemoteView = new RemoteViews(mContext.getPackageName(), R.layout
                    .popup_sxm_full_screen_game_scheduled);
            if (channelContent != null) {
                int gameState = channelContent.getGameState();
                TraceLog.log(MediaConstants.TAG, "SiriusxmChannelContent" + channelContent.toString());
                mLogUtility.info(SiriusxmHmiLogIds.SXM_GAME_MODAL,
                        "GameSchedulePopup: SiriusxmChannelContent" + channelContent.toString());
                if (gameState == MediaConstants.CONST_ZERO
                        || gameState == SiriusxmConstants.GameState.UNKNOWN) {
                    setTeamLogoUri(R.id.image_home_logo, channelContent, sxmRemoteView, gameState);
                    sxmRemoteView.setTextViewText(R.id.text_view_popup_title,
                            mContext.getResources().getText(hmi.common.resources.R.string
                                    .media_siriusxm_no_game_scheduled_title));
                    sxmRemoteView.setTextViewText(R.id.text_view_popup_text,
                            mContext.getResources().getText(hmi.common.resources.R.string
                                    .media_siriusxm_no_game_scheduled_desc));
                    sxmRemoteView.setTextViewText(R.id.button_popup_primary,
                            mContext.getResources().getText(hmi.common.resources.R.string
                                    .media_siriusxm_no_game_scheduled_ok_button));
                } else {
                    setTeamLogoUri(R.id.image_home_logo, channelContent, sxmRemoteView, gameState);
                    setTeamLogoUri(R.id.image_visitor_logo, channelContent, sxmRemoteView, gameState);
                    if (MediaUtils.isEightPointFour(mContext)
                            || MediaUtils.isTenPointOneL(mContext)) {
                        sxmRemoteView.setViewVisibility(R.id.relative_layout_home_logo, View.VISIBLE);
                    }
                    sxmRemoteView.setViewVisibility(R.id.image_visitor_logo, View.VISIBLE);
                    String gameArtist = channelContent.getArtist();
                    if (!TextUtils.isEmpty(gameArtist)) {
                        sxmRemoteView.setTextViewText(R.id.text_view_popup_title, String.format(
                                Locale.ENGLISH, "%s", gameArtist));
                    }
                    updateGameState(channelContent, sxmRemoteView);
                    sxmRemoteView.setTextViewText(R.id.button_popup_primary,
                            mContext.getResources().getText(hmi.common.resources.R.string
                            .media_siriusxm_no_game_scheduled_ok_button));
                }
            } else {
                TraceLog.log(MediaConstants.TAG, "SiriusxmChannelContent is null");
            }
            onButtonClick(sxmRemoteView);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle click event for close button and OK button.
     * @param remoteViews : Instance of RemoteViews.
     */
    private void onButtonClick(RemoteViews remoteViews) {
        TraceLog.entryLog();
        // Setting Click event for close button.
        final Intent closeIntent = PopupManager.getInstance().createIntent();
        closeIntent.setClass(mContext, SiriusxmGameScheduledPopupHandlingReceiver.class);
        closeIntent.setAction(SiriusXmConstants.ACTION_POPUP_CLOSE);
        closeIntent.putExtra(SiriusXmConstants.BUNDLE_RECEIPT_NUMBER, mPopupReceiptNumber);
        final PendingIntent avatarPendingIntent = PendingIntent.getBroadcast(mContext,
                MediaConstants.POPUP_REQUEST_CODE, closeIntent, PendingIntent
                        .FLAG_UPDATE_CURRENT);
        remoteViews.setOnClickPendingIntent(R.id.relative_layout_back_button, avatarPendingIntent);
        // Setting click event for OK button
        remoteViews.setOnClickPendingIntent(R.id.button_popup_primary, avatarPendingIntent);

        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        int[] buttonIds = {R.id.relative_layout_back_button, R.id.button_popup_primary};
        reqInfo.setShowPriority(PopupConstants.SHOW_PRIORITY_MIN)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setContent(remoteViews)
                .setUserOperation(true)
                .setDisplayTime(SiriusXmConstants.POPUP_DISPLAY_TIMEOUT_SXM)
                .setCanceledOnTouchOutside(true)
                .setOperationEnabledParts(buttonIds);
        try {
            mPopupReceiptNumber = mPopupServicePresenter.showPopup(SiriusXmConstants
                            .POPUP_TYPE_SONG_ARTIST_NOTIFICATION, reqInfo,
                    mSiriusxmGameScheduledListener);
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
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Team logo Uri.
     * @param viewId : Parameter to store view id.
     * @param siriusxmChannelContent : Instance of SiriusxmChannelContent.
     * @param remoteViews : Instance of RemoteViews.
     * @param gameState : Game state.
     */
    private void setTeamLogoUri(int viewId, SiriusxmChannelContent siriusxmChannelContent, RemoteViews remoteViews,
                                int gameState) {
        Uri logoUri = null;
        if (viewId == R.id.image_home_logo && siriusxmChannelContent.getHomeTeamLogo() != null
                && SiriusxmUtils.checkUriExists(mContext, Uri.parse(siriusxmChannelContent.getHomeTeamLogo()))) {
            logoUri = Uri.parse(siriusxmChannelContent.getHomeTeamLogo());
            remoteViews.setViewVisibility(R.id.txt_home_abrvn, View.GONE);
        } else if (viewId == R.id.image_visitor_logo && siriusxmChannelContent.getAwayTeamLogo() != null
                && SiriusxmUtils.checkUriExists(mContext, Uri.parse(siriusxmChannelContent.getAwayTeamLogo()))) {
            logoUri = Uri.parse(siriusxmChannelContent.getAwayTeamLogo());
            remoteViews.setViewVisibility(R.id.txt_away_abrvn, View.GONE);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_GAME_MODAL,
                    "GameSchedulePopup > setTeamLogoUri :Logo not found");
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Logo not found");
            String homeTeamAbvn = siriusxmChannelContent.getHomeTeamAbvn();
            if (gameState == MediaConstants.CONST_ZERO
                    || gameState == SiriusxmConstants.GameState.UNKNOWN) {
                if (homeTeamAbvn != null) {
                    remoteViews.setViewVisibility(R.id.txt_home_abrvn, View.VISIBLE);
                    remoteViews.setViewVisibility(R.id.image_home_logo, View.GONE);
                    remoteViews.setTextViewText(R.id.txt_home_abrvn, homeTeamAbvn);
                } else {
                    TraceLog.log(Log.INFO, MediaConstants.TAG, "homeTeamAbvn is null");
                }
            } else {
                if (homeTeamAbvn != null) {
                    remoteViews.setViewVisibility(R.id.txt_home_abrvn, View.VISIBLE);
                    remoteViews.setViewVisibility(R.id.image_home_logo, View.GONE);
                    remoteViews.setTextViewText(R.id.txt_home_abrvn, homeTeamAbvn);
                } else {
                    TraceLog.log(Log.INFO, MediaConstants.TAG, "homeTeamAbvn is null");
                }
                String awayTeamAbvn = siriusxmChannelContent.getAwayTeamAbvn();
                if (awayTeamAbvn != null) {
                    remoteViews.setViewVisibility(R.id.txt_away_abrvn, View.VISIBLE);
                    remoteViews.setViewVisibility(R.id.image_visitor_logo, View.GONE);
                    remoteViews.setTextViewText(R.id.txt_away_abrvn, awayTeamAbvn);
                } else {
                    TraceLog.log(Log.INFO, MediaConstants.TAG, "awayTeamAbvn is null");
                }
            }
        }
        if (logoUri != null) {
            remoteViews.setImageViewUri(viewId, logoUri);
        }
    }

    /**
     * @brief Method to update Game State text.
     * @param siriusxmChannelContent : Instance of SiriusxmChannelContent.
     * @param remoteViews : Instance of RemoteViews.
     */
    private void updateGameState(SiriusxmChannelContent siriusxmChannelContent, RemoteViews remoteViews) {
        TraceLog.entryLog();
        int gameState = siriusxmChannelContent.getGameState();
        if (gameState == SiriusxmConstants.GameState.SCHEDULED
                || gameState == SiriusxmConstants.GameState.RESCHEDULED
                || gameState == SiriusxmConstants.GameState.FINAL
                || gameState == SiriusxmConstants.GameState.PREGAME) {
            // The required text is not received from SXM.
            // So the text is directly mapped from translation for time being.
            remoteViews.setTextViewText(R.id.text_view_popup_text, MediaUtils
                    .getStringFromResource(mContext,
                            hmi.common.resources.R.string.media_sxm_scheduled_game_modal_text));
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Artist name as secondary text : "
                    + siriusxmChannelContent.getArtist());
        } else if (gameState == SiriusxmConstants.GameState.DELAYED
                || gameState == SiriusxmConstants.GameState.SUSPENDED
                || gameState == SiriusxmConstants.GameState.ABANDONED) {
            remoteViews.setTextViewText(R.id.text_view_popup_text, siriusxmChannelContent.getCurrentDivisionString());
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, " Game status not known");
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
            mContext.registerReceiver(mSiriusxmGameScheduledPopupHandlingReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     *  @brief SiriusxmGameScheduledPopupHandlingReceiver is used to handle button events.
     */
    public static class SiriusxmGameScheduledPopupHandlingReceiver extends BroadcastReceiver {
        /**
         * @brief Method used to handle receiving events.
         * @param context : Instance of Context.
         * @param intent : Instance of Intent.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
            logUtility.info(SiriusxmHmiLogIds.SXM_GAME_MODAL, "GameSchedulePopup > OnReceive");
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
     * @brief SiriusxmGameScheduledListener is used to handle ExtPopupNotificationListener.
     */
    public class SiriusxmGameScheduledListener implements ExtPopupNotificationListener {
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
            TraceLog.log(Log.INFO, MediaConstants.TAG, "ON_LIST_VIEW_GET_VIEW");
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
            TraceLog.log(Log.INFO, MediaConstants.TAG, "ON_SEEK_BAR_PROGRESS_CHANGED");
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
            mLogUtility.info(SiriusxmHmiLogIds.SXM_GAME_MODAL, "ON_STATE_CHANGED_DISPLAY_STATUS "
                    + displayStatus);
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                SiriusxmPopupPresenterImpl.getInstance(mContext)
                        .autoDismiss();
                unRegisterReceiver();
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
            if (mContext != null) {
                mContext.unregisterReceiver(SiriusxmGameScheduledPopup.this
                        .mSiriusxmGameScheduledPopupHandlingReceiver);
            }
            TraceLog.exitLog();
        }
    }
}