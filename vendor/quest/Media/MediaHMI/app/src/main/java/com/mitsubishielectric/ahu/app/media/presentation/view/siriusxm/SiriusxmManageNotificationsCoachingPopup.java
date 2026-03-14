/**
 * @file       SiriusxmManageNotificationsCoachingPopup.java
 * @brief      This file contains implementation of SiriusxmManageNotificationsCoachingPopup class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Point;
import android.util.Log;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmBasePopupHandler;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmPopupPresenterImpl;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This class contains the implementation of SiriusxmManageNotificationsCoachingPopup for showing
 *        manage notifications coaching text popup.
 */
public class SiriusxmManageNotificationsCoachingPopup extends SiriusxmBasePopupHandler {

    /**
     * Constant to denote popup height
     */
    private static final int POPUP_HEIGHT = 0;

    /**
     * Constant to denote popup width
     */
    private static final int POPUP_WIDTH = 0;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Variable to denote the coaching popup display screen
     */
    private String mScreenName;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Integer variable to denote loading popup receipt number.
     */
    private int mPopupReceiptNumber = MediaConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Variable to store SiriusxmManageNotificationPopupHandlingReceiver.
     */
    private SiriusxmManageNotificationPopupHandlingReceiver mSiriusxmManageNotificationPopupHandlingReceiver;

    /**
     * Variable to store SiriusxManageNotificationListener object.
     */
    private SiriusxmManageNotificationsCoachingPopup.SiriusxManageNotificationListener
            mSiriusxManageNotificationListener = new SiriusxmManageNotificationsCoachingPopup
            .SiriusxManageNotificationListener();

    /**
     * @brief Constructor for SiriusxmManageNotificationsCoachingPopup.
     * @param context : Instance of Context.
     */
    public SiriusxmManageNotificationsCoachingPopup(Context context, String screenName) {
        super(context);
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mContext = context;
        mScreenName = screenName;
        mSiriusxmManageNotificationPopupHandlingReceiver = new SiriusxmManageNotificationPopupHandlingReceiver();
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
            String subText = null;
            if (mScreenName.equals(SiriusXmConstants.SPORTS_ARTIST)) {
                subText = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_siriusxm_coaching_popup_description);
            } else if (mScreenName.equals(SiriusXmConstants.SPORTS_LEAGUE)) {
                subText = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_siriusxm_sports_league_text);
            } else {
                subText = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_siriusxm_sports_add_team_text);
            }
            RemoteViews sxmRemoteView = new RemoteViews(mContext.getPackageName(), R.layout
                    .popup_sxm_manage_notification_toast);
            sxmRemoteView.setTextViewText(R.id.text_manage_notification_header, MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_siriusxm_coaching_popup_title));
            sxmRemoteView.setTextViewText(R.id.text_manage_notification_header, mContext.getResources()
                    .getText(hmi.common.resources.R.string.media_siriusxm_coaching_popup_title));
            sxmRemoteView.setTextViewText(R.id.image_manage_not_sub_text, subText);
            if (MediaUtils.isSeven(mContext)) {
                sxmRemoteView.setTextColor(R.id.image_manage_not_sub_text, MediaUtils.getColorResource(
                        mContext, hmi.common.resources.R.color.disabled));
            }

            // Setting Click event for close button.
            final Intent closeIntent = PopupManager.getInstance().createIntent();
            closeIntent.setClass(mContext, SiriusxmManageNotificationPopupHandlingReceiver.class);
            closeIntent.setAction(SiriusXmConstants.ACTION_POPUP_CLOSE);
            closeIntent.putExtra(SiriusXmConstants.BUNDLE_RECEIPT_NUMBER, mPopupReceiptNumber);
            final PendingIntent avatarPendingIntent = PendingIntent.getBroadcast(mContext,
                    MediaConstants.POPUP_REQUEST_CODE, closeIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            sxmRemoteView.setOnClickPendingIntent(R.id.image_manage_not_close_btn, avatarPendingIntent);
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            int[] buttonIds = {R.id.image_manage_not_close_btn};
            reqInfo.setShowPriority(PopupConstants.SHOW_PRIORITY_MIN).setRemovalType(
                    PopupConstants.REMOVAL_TYPE_REMAIN).setContent(sxmRemoteView)
                    .setDisplayTime(SiriusXmConstants.SIRIUSXM_COACHING_TEXT_TIMEOUT)
                    .setUserOperation(true)
                    .setOperationEnabledParts(buttonIds)
                    .setDisplayPosition(setDisplayPosition(), true)
                    .setCanceledOnTouchOutside(true);

            reqInfo.setShowPriority(PopupConstants.SHOW_PRIORITY_MIN)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(SiriusXmConstants.POPUP_DISPLAY_TIMEOUT_SXM_POPUP)
                    .setContent(sxmRemoteView)
                    .setUserOperation(true)
                    .setOperationEnabledParts(buttonIds)
                    .setCanceledOnTouchOutside(true)
                    .setDisplayPosition(setDisplayPosition(), true);

            try {
                mPopupReceiptNumber = mPopupServicePresenter.showPopup(SiriusXmConstants
                                .POPUP_TYPE_SONG_ARTIST_NOTIFICATION, reqInfo,
                        mSiriusxManageNotificationListener);
                TraceLog.log(MediaConstants.TAG, "on receive coaching popup "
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
     * @brief Method to get the screen size.
     * @return int : Screen size.
     */
    public int getScreenSize() {
        return ScreenResolution.getInstance(mContext).getScreenSize();
    }

    /**
     *  @brief SiriusxmManageNotificationPopupHandlingReceiver is used to handle button events.
     */
    public static class SiriusxmManageNotificationPopupHandlingReceiver extends BroadcastReceiver {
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
            if (intent != null) {
                if (intent.getAction().equals(SiriusXmConstants.ACTION_POPUP_CLOSE)) {
                    SiriusxmPopupPresenterImpl.getInstance(context.getApplicationContext())
                            .dismissPopup(receiptNumber, false);
                    SiriusxmPopupPresenterImpl.getInstance(context.getApplicationContext())
                            .setManageNotificationPopupStatus(false);
                    TraceLog.log(Log.INFO, MediaConstants.TAG, "Clicked close button");
                } else {
                    TraceLog.log(Log.INFO, MediaConstants.TAG, "Receiving events not handled");
                }
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Intent is null");
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief SiriusxManageNotificationListener is used to handle ExtPopupNotificationListener.
     */
    public class SiriusxManageNotificationListener implements ExtPopupNotificationListener {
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
                mPopupServicePresenter.setManageNotificationPopupStatus(true);
            }
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                mPopupServicePresenter.setManageNotificationPopupStatus(false);
                unRegisterReceiver();
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_FULL_SCREEN_POPUP_LISTENER_POPUP_NOT_DISPOSED, "onStateChanged");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to unregister receiver.
         */
        private void unRegisterReceiver() {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, MediaConstants.TAG, "POPUP_UNREGISTER_RECEIVER");
            if (SiriusxmManageNotificationsCoachingPopup.this.mContext != null) {
                SiriusxmManageNotificationsCoachingPopup.this.mContext.unregisterReceiver(
                        SiriusxmManageNotificationsCoachingPopup.this.mSiriusxmManageNotificationPopupHandlingReceiver);
            }
            TraceLog.exitLog();
        }

    }

    /**
     * @brief  Method used to set popup display position.
     * @return Point : Display position.
     */
    private Point setDisplayPosition() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_FULL_SCREEN_POPUP_LISTENER_POPUP_NOT_DISPOSED,
                "POPUP_DISPLAY_POSITION ");
        TraceLog.exitLog();
        return new Point(POPUP_WIDTH, POPUP_HEIGHT);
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
            mContext.registerReceiver(mSiriusxmManageNotificationPopupHandlingReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }
}