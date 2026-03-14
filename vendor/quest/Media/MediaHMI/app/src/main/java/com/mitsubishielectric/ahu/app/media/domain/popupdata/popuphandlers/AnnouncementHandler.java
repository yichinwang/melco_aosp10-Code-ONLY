/**
 * @file        AnnouncementHandler.java
 * @brief       This class is used for traffic announcement.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Arjun M R
 */

package com.mitsubishielectric.ahu.app.media.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.popupdata.AnnouncementStatusBarManager;
import com.mitsubishielectric.ahu.app.media.domain.popupdata.PopupHandlerListener;
import com.mitsubishielectric.ahu.app.media.domain.popupdata.PopupObject;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.PopupServicePresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class is used for incoming call notification.
 */
public class AnnouncementHandler implements ExtPopupNotificationListener, PopupHandlerListener {

    /**
     * LogUtility Instance
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);

    /**
     * Popup display time
     */
    private static final int ANNOUNCEMENT_POPUP_PRIORITY = 3;

    /**
     * Popup display time
     */
    private static final int POPUP_DISPLAY_TIME = 0;

    /**
     * String constant to hold button action cancel.
     */
    private static final String ACTION_CANCEL = "com.mitsubishielectric.ahu.app.radio.cancel";

    /**
     * String constant to hold button action disable.
     */
    private static final String ACTION_DISABLE = "com.mitsubishielectric.ahu.app.radio.disable";

    /**
     * String constant to hold button action close.
     */
    private static final String ACTION_CLOSE = "com.mitsubishielectric.ahu.app.radio.close";

    /**
     * String constant to hold button id disable.
     */
    private static final String NAME_DISABLE = "button_disable";

    /**
     * String constant to hold button id cancel.
     */
    private static final String NAME_CANCEL = "button_cancel";

    /**
     * String constant to hold button id cancel for one button popup.
     */
    private static final String NAME_CANCEL_ONE_BUTTON = "button_cancel_one_button";

    /**
     * String constant to hold button id close.
     */
    private static final String NAME_CLOSE = "linear_layout_close";

    /**
     * String constant to  store close popup
     */
    private static final String CLOSE_POPUP = "closePopup";

    /**
     * Instance of IPopupServiceModel
     */
    private static AnnouncementHandler sTrafficAnnouncementHandler;

    /**
     * String constant for Security Exception
     */
    private String mSecurityException = "SecurityException ";

    /**
     * Instance of RemoteView.
     */
    private RemoteViews mViews;

    /**
     * Intent corresponding to popup click event YES
     */
    private Intent mIntentDisable;

    /**
     * Intent corresponding to popup click event CANCEL
     */
    private Intent mIntentCancel;

    /**
     * Intent corresponding to popup click event CANCEL in one button popup
     */
    private Intent mIntentCancelOneButton;

    /**
     * Intent corresponding to popup click event CLOSE
     */
    private Intent mIntentClose;

    /**
     * Popup ReceiptNumber
     */
    private int mReceiptNumber = MediaConstants.INVALID_POSITION;

    /**
     * Instance of AnnouncementPopupReceiver.
     */
    private AnnouncementPopupReceiver mAnnouncementPopupReceiver;

    /**
     * Instance of AnnouncementInfo
     */
    private AnnouncementInfo mPlayingAnnouncementInfo;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * @brief Constructor for AnnouncementHandler.
     */
    private AnnouncementHandler() {
        TraceLog.entryLog();
        mAnnouncementPopupReceiver = new AnnouncementPopupReceiver();
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get instance of AnnouncementHandler
     * @return AnnouncementHandler : Instance of AnnouncementHandler.
     */
    public static AnnouncementHandler getInstance() {
        TraceLog.entryLog();
        if (sTrafficAnnouncementHandler == null) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "sTrafficAnnouncementHandler is null");
            sTrafficAnnouncementHandler = new AnnouncementHandler();
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "sTrafficAnnouncementHandler is null");
        } else {
            sLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "sTrafficAnnouncementHandler is not null");
        }
        TraceLog.exitLog();
        return sTrafficAnnouncementHandler;
    }

    /**
     * @brief  Method used to show the popup.
     * @param  announcementInfo : announcement info.
     * @param  context : Application context.
     * @return int : receipt number.
     */
    public int showPopup(AnnouncementInfo announcementInfo, Context context) {
        TraceLog.entryLog();
        mPlayingAnnouncementInfo = announcementInfo;
        sLogUtility.info(DabHmiLogIds.DAB_SHOW_ANNOUNCEMENT_POPUP, "showPopup");
        TraceLog.log(Log.INFO, MediaConstants.TAG, "showPopup" + mPlayingAnnouncementInfo);
        if (mPlayingAnnouncementInfo != null && context != null) {
            // Clear the playing announcement from status bar
            AnnouncementStatusBarManager.getInstance().clearPlayingAnnouncement(context.getApplicationContext());
            // Cancel popup if already showing.
            mAnnouncementPopupReceiver.handlePopupClose(mReceiptNumber);
            sLogUtility.info(MediaHmiLogIds.ANNOUNCEMENT_HANDLER_ANNOUNCEMENT_INFO_TYPE,
                    mPlayingAnnouncementInfo.getType());
            sLogUtility.info(MediaHmiLogIds.ANNOUNCEMENT_HANDLER_ANNOUNCEMENT_INFO_FREQ,
                    mPlayingAnnouncementInfo.getStationInfo().getFrequency());
            mViews = new RemoteViews(context.getApplicationContext().getPackageName(),
                    R.layout.popup_traffic_announcement);
            mViews.setViewVisibility(R.id.button_cancel, View.VISIBLE);
            mViews.setViewVisibility(R.id.button_space, View.VISIBLE);
            mViews.setViewVisibility(R.id.button_disable, View.VISIBLE);
            mViews.setViewVisibility(R.id.button_cancel_one_button, View.GONE);
            switch (mPlayingAnnouncementInfo.getType()) {
                case RadioConstants.AnnouncementType.TYPE_RDS_PTY_ALARM:
                    mViews.setTextViewText(R.id.text_view_title,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_alarm_title));
                    mViews.setTextViewText(R.id.text_view_message,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_alarm_message));
                    mViews.setInt(R.id.button_cancel_one_button, "setBackgroundResource",
                            hmi.common.resources.R.drawable.popup_generic_single_bt_bg);
                    mViews.setTextColor(R.id.button_cancel_one_button, MediaUtils.getColorResource(context,
                            hmi.common.resources.R.color.color_popup_generic_single_bt_fg_text_color_1));
                    mViews.setTextViewText(R.id.button_cancel_one_button, MediaUtils.getStringFromResource(context,
                            hmi.common.resources.R.string.media_dab_cancel));
                    mViews.setViewVisibility(R.id.button_cancel_one_button, View.VISIBLE);
                    mViews.setViewVisibility(R.id.button_cancel, View.GONE);
                    mViews.setViewVisibility(R.id.button_space, View.GONE);
                    mViews.setViewVisibility(R.id.button_disable, View.GONE);
                    createPopup(context);
                    break;

                case RadioConstants.AnnouncementType.TYPE_RDS_TRAFFIC:
                    mViews.setTextViewText(R.id.text_view_title,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_ta_title));
                    mViews.setTextViewText(R.id.text_view_message,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_dab_playing_traffic_announcement));
                    createPopup(context);
                    break;

                case RadioConstants.AnnouncementType.TYPE_DAB_ALARM:
                    mViews.setTextViewText(R.id.text_view_title,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_alarm_title));
                    mViews.setTextViewText(R.id.text_view_message,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_alarm_message));
                    mViews.setInt(R.id.button_cancel_one_button, "setBackgroundResource",
                            hmi.common.resources.R.drawable.popup_generic_single_bt_bg);
                    mViews.setTextColor(R.id.button_cancel_one_button, MediaUtils.getColorResource(context,
                            hmi.common.resources.R.color.color_popup_generic_single_bt_fg_text_color_1));
                    mViews.setTextViewText(R.id.button_cancel_one_button, MediaUtils.getStringFromResource(context,
                            hmi.common.resources.R.string.media_dab_cancel));
                    mViews.setViewVisibility(R.id.button_cancel_one_button, View.VISIBLE);
                    mViews.setViewVisibility(R.id.button_cancel, View.GONE);
                    mViews.setViewVisibility(R.id.button_space, View.GONE);
                    mViews.setViewVisibility(R.id.button_disable, View.GONE);
                    createPopup(context);
                    break;

                case RadioConstants.AnnouncementType.TYPE_DAB_ROAD_TRAFFIC_FLASH:
                    mViews.setTextViewText(R.id.text_view_title,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_dab_title));
                    mViews.setTextViewText(R.id.text_view_message,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_dab_playing_traffic_announcement));
                    createPopup(context);
                    break;

                case RadioConstants.AnnouncementType.TYPE_DAB_TRANSPORT_FLASH:
                    mViews.setTextViewText(R.id.text_view_title,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_dab_title));
                    mViews.setTextViewText(R.id.text_view_message,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_transportation_message));
                    createPopup(context);
                    break;

                case RadioConstants.AnnouncementType.TYPE_DAB_WARNING_AND_SERVICE:
                    mViews.setTextViewText(R.id.text_view_title,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_dab_title));
                    mViews.setTextViewText(R.id.text_view_message,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_warning_message));

                    createPopup(context);
                    break;

                case RadioConstants.AnnouncementType.TYPE_DAB_NEWS_FLASH:
                    mViews.setTextViewText(R.id.text_view_title,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_dab_title));
                    mViews.setTextViewText(R.id.text_view_message,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_news_message));
                    createPopup(context);
                    break;

                case RadioConstants.AnnouncementType.TYPE_DAB_AREA_WEATHER_FLASH:
                    mViews.setTextViewText(R.id.text_view_title,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_dab_title));
                    mViews.setTextViewText(R.id.text_view_message,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_weather_message));
                    createPopup(context);
                    break;

                case RadioConstants.AnnouncementType.TYPE_DAB_EVENT_ANNOUNCEMENTS:
                    mViews.setTextViewText(R.id.text_view_title,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_dab_title));
                    mViews.setTextViewText(R.id.text_view_message,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_event_message));
                    createPopup(context);
                    break;

                case RadioConstants.AnnouncementType.TYPE_DAB_SPECIAL_EVENT:
                    mViews.setTextViewText(R.id.text_view_title,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_dab_title));
                    mViews.setTextViewText(R.id.text_view_message,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_special_event_message));
                    createPopup(context);
                    break;

                case RadioConstants.AnnouncementType.TYPE_DAB_PROGRAM_INFORMATION:
                    mViews.setTextViewText(R.id.text_view_title,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_dab_title));
                    mViews.setTextViewText(R.id.text_view_message,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_program_message));
                    createPopup(context);
                    break;

                case RadioConstants.AnnouncementType.TYPE_DAB_SPORT_REPORT:
                    mViews.setTextViewText(R.id.text_view_title,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_dab_title));

                    mViews.setTextViewText(R.id.text_view_message,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_sports_message));
                    createPopup(context);
                    break;

                case RadioConstants.AnnouncementType.TYPE_DAB_FIANANCIAL_REPORT:
                    mViews.setTextViewText(R.id.text_view_title,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_dab_title));
                    mViews.setTextViewText(R.id.text_view_message,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_financial_message));
                    createPopup(context);
                    break;

                default:
                    sLogUtility.info(MediaHmiLogIds.ANNOUNCEMENT_HANDLER_ANNOUNCEMENT_INFO_DEFAULT, "unhandled type");
                    TraceLog.log(Log.INFO, MediaConstants.TAG,
                            "showPopup:default" + mPlayingAnnouncementInfo.getType());
                    break;
            }
        }
        TraceLog.exitLog();
        return mReceiptNumber;
    }

    /**
     * @brief Method used to close the popup.
     */
    public void onAnnouncementComplete() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, CLOSE_POPUP);
        sLogUtility.info(MediaHmiLogIds.ANNOUNCEMENT_HANDLER_CLOSE_POPUP, CLOSE_POPUP);
        // Clear playing announcement
        mPlayingAnnouncementInfo = null;
        mAnnouncementPopupReceiver.handlePopupClose(mReceiptNumber);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to cancel the current popup.
     */
    public void cancelPopup() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "cancelPopup");
        sLogUtility.info(MediaHmiLogIds.ANNOUNCEMENT_HANDLER_CANCEL_POPUP, "cancelPopup");
        mAnnouncementPopupReceiver.cancelCurrentAnnouncement(mReceiptNumber);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used to get the playing announcement
     * @return AnnouncementInfo : Playing announcement info.
     */
    public AnnouncementInfo getPlayingAnnouncement() {
        return mPlayingAnnouncementInfo;
    }

    /**
     * @breif Method to set remote view button
     * @param name : Button name.
     * @param resId : Button resource id.
     * @param action : Action to be performed.
     * @param remoteViews : Instance of RemoteViews.
     * @param context : Application context.
     */
    private Intent setRemoteViewButton(String name, int resId, String action,
                                       RemoteViews remoteViews, Context context) {
        TraceLog.entryLog();
        Intent primaryButtonIntent = null;
        try {
            primaryButtonIntent = PopupManager.getInstance().createIntent();
            primaryButtonIntent.setClass(context.getApplicationContext(),
                    AnnouncementHandler.AnnouncementPopupReceiver.class);
            primaryButtonIntent.setAction(action);
            primaryButtonIntent.putExtra(name, resId);
            final PendingIntent primaryButtonPendingIntent = PendingIntent
                    .getBroadcast(context.getApplicationContext(), MediaConstants
                            .POPUP_REQUEST_CODE, primaryButtonIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            remoteViews.setOnClickPendingIntent(resId, primaryButtonPendingIntent);
        } catch (SecurityException exception) {
            sLogUtility.info(MediaHmiLogIds.ANNOUNCEMENT_HANDLER_REMOTE_VIEW_SECURITY_EXCEPTION,
                    exception.getMessage());
            sLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "securityException");
        }
        TraceLog.exitLog();
        return primaryButtonIntent;
    }


    /**
     * @brief Override method of ExtPopupNotificationListener
     * @param position : position
     * @param receiptNumber : receipt number
     * @param resourceId : resource id
     * @return PopupListItemViewInfo : return PopupListItemViewInfo
     */
    @Override
    public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int resourceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "position = [" + position + "], mReceiptNumber = ["
                + receiptNumber + "], resourceId = [" + resourceId + "]");
        sLogUtility.info(MediaHmiLogIds.ANNOUNCEMENT_HANDLER_LISTVIEW_GETVIEW,
                new Integer[]{position, receiptNumber, resourceId});
        TraceLog.exitLog();
        return null;
    }

    /**
     * @brief Override method of ExtPopupNotificationListener
     * @param i : position of seekbar
     * @param i1 : seekbar first position
     * @param i2 : seekbar second position
     */
    @Override
    public void onSeekBarProgressChanged(int i, int i1, int i2) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "i = [" + i + "], i1 = [" + i1 + "], i2 = [" + i2 + "]");
        sLogUtility.info(MediaHmiLogIds.ANNOUNCEMENT_HANDLER_SEEKBAR_CHANGES, new Integer[]{i, i1, i2},
                "i = [" + i + "], i1 = [" + i1 + "], i2 = [" + i2 + "]");
        TraceLog.exitLog();
    }

    /**
     * @brief Override method of ExtPopupNotificationListener for handling mReceiptNumber
     * @param displayStatus : display status
     * @param extInfo : information
     * @param receiptNumber : receipt Number
     */
    @Override
    public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "displayStatus = [" + displayStatus + "], extInfo = ["
                + extInfo + "], " + "mReceiptNumber = [" + receiptNumber + "]");
        sLogUtility.info(MediaHmiLogIds.ANNOUNCEMENT_HANDLER_STATE_CHANGE_PARAM,
                new Integer[]{displayStatus, extInfo, receiptNumber},
                "displayStatus = [" + displayStatus + "], extInfo = ["
                        + extInfo + "], " + "mReceiptNumber = [" + receiptNumber + "]");

        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
            mReceiptNumber = receiptNumber;
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE
                && mContext != null && mPlayingAnnouncementInfo != null) {
            AnnouncementStatusBarManager.getInstance().showPendingAnnouncement(
                    getInstance().mPlayingAnnouncementInfo, mContext.getApplicationContext());
            mReceiptNumber = MediaConstants.INVALID_POSITION;
        } else {
            sLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Unhandled");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Invoked when popup is shown
     * @param receipt : receipt
     */
    @Override
    public void onPopupShowComplete(int receipt) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "AnnouncementPopupReceiver onPopupShowComplete receipt" + receipt);
        sLogUtility.info(MediaHmiLogIds.ANNOUNCEMENT_HANDLER_POPUP_RECEIPT, receipt, "receipt = [" + receipt + "]");
        if (receipt != MediaConstants.RADIO_ANNOUNCEMENT_INVALID_RECEIPT) {
            setReceiptNumber(receipt, this);
        }
        mReceiptNumber = receipt;
        TraceLog.exitLog();
    }

    /**
     * @brief Sets receipt to popup instances
     * @param receipt : receipt number
     * @param popupHandler : Instance of {@link AnnouncementHandler}
     */
    private void setReceiptNumber(int receipt, AnnouncementHandler popupHandler) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "receiptNumber = [" + receipt + "], popupHandler = ["
                + popupHandler + "]");
        sLogUtility.info(MediaHmiLogIds.ANNOUNCEMENT_HANDLER_POPUP_RECEIPT_NO, receipt,
                "receipt = [" + receipt + "], popupHandler = [" + popupHandler + "]");
        PopupManager.getInstance().registerIntent(mIntentDisable, receipt);
        PopupManager.getInstance().registerIntent(mIntentClose, receipt);
        PopupManager.getInstance().registerIntent(mIntentCancel, receipt);
        PopupManager.getInstance().registerIntent(mIntentCancelOneButton, receipt);

        TraceLog.exitLog();
    }

    public static class AnnouncementPopupReceiver extends BroadcastReceiver {

        /**
         * @brief Overridden method invoked when new broadcast is received.
         * @param context : Context of the using class.
         * @param intent : Intent received from the broadcast.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, MediaConstants.TAG, "AnnouncementPopupReceiver onReceive");
            if (intent != null && getInstance().mPlayingAnnouncementInfo != null
                    && getInstance().mPlayingAnnouncementInfo.getStationInfo() != null) {
                sLogUtility.info(MediaHmiLogIds.ANNOUNCEMENT_HANDLER_ON_RECEIVE_RECEIPT);
                String actionReceived = intent.getAction();
                switch (actionReceived) {
                    case ACTION_CANCEL:
                        TraceLog.log(Log.INFO, MediaConstants.TAG, "AnnouncementPopupReceiver ACTION_CANCEL");
                        ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface().cancelAnnouncement(
                                getInstance().mPlayingAnnouncementInfo.getStationInfo().getId(), getInstance()
                                        .mPlayingAnnouncementInfo.getType());
                        break;

                    case ACTION_DISABLE:
                        TraceLog.log(Log.INFO, MediaConstants.TAG, "AnnouncementPopupReceiver ACTION_DISABLE");
                        ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface().disableAnnouncement(
                                getInstance().mPlayingAnnouncementInfo.getType());
                        break;

                    case ACTION_CLOSE:
                        TraceLog.log(Log.INFO, MediaConstants.TAG, "AnnouncementPopupReceiver ACTION_CLOSE");
                        closePopup(getInstance().mReceiptNumber);
                        break;

                    default:
                        TraceLog.log(Log.INFO, MediaConstants.TAG, "AnnouncementPopupReceiver Default");
                        sLogUtility.info(MediaHmiLogIds.ANNOUNCEMENT_HANDLER_ON_RECEIVE_INVALID);
                        break;
                }
            } else {
                sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Handles popup cancel.
         * @param receipt : receipt number of popup.
         */
        private void cancelCurrentAnnouncement(int receipt) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, MediaConstants.TAG, "handlePopupCancel");
            sLogUtility.warn(MediaHmiLogIds.ANNOUNCEMENT_HANDLER_CANCEL_RECEIPT, receipt);
            ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface().cancelCurrentAnnouncement();
            TraceLog.exitLog();
        }


        /**
         * @brief Handles popup cancel.
         * @param receipt : receipt number of popup.
         */
        private void handlePopupClose(int receipt) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, MediaConstants.TAG, "handlePopupClose");
            sLogUtility.info(MediaHmiLogIds.ANNOUNCEMENT_HANDLER_POPUP_CLOSE_RECEIPT, receipt);
            if (receipt != MediaConstants.RADIO_ANNOUNCEMENT_INVALID_RECEIPT) {
                closePopup(receipt);
            } else {
                sLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "receipt = " + receipt);

            }
            TraceLog.exitLog();
        }

        /**
         * @brief Cancels the popup sent from this class.
         * @param receipt : receipt number of popup.
         */
        private void closePopup(int receipt) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, MediaConstants.TAG, CLOSE_POPUP);
            boolean cancelReturn = PopupServicePresenter.getInstance().cancelPopup(receipt);
            sLogUtility.info(MediaHmiLogIds.ANNOUNCEMENT_HANDLER_CANCEL_RETURN_VALUE, cancelReturn);
            TraceLog.log(Log.INFO, MediaConstants.TAG, "cancel() return value = [" + cancelReturn + "]");
            TraceLog.exitLog();
        }
    }

    /**
     * @brief This method is using for createPopup.
     * @param context : Application context.
     */
    private void createPopup(Context context) {
        if (ServiceInterfaceManager.getInstance().getMediaHmiData().getAnnouncementWaitStatus()) {
            sLogUtility.info(MediaHmiLogIds.SHOW_ANNOUNCEMENT_DURING_ACTION_WAIT, "ANNOUNCEMENT_DURING_ACTION_WAIT");
            AnnouncementStatusBarManager.getInstance().showPendingAnnouncement(
                    getInstance().mPlayingAnnouncementInfo, context.getApplicationContext());
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "createPopup");
            sLogUtility.info(MediaHmiLogIds.ANNOUNCEMENT_HANDLER_CREATE_POPUP, "create popup");
            mIntentDisable = setRemoteViewButton(NAME_DISABLE, R.id.button_disable, ACTION_DISABLE, mViews, context);
            mIntentCancel = setRemoteViewButton(NAME_CANCEL, R.id.button_cancel, ACTION_CANCEL, mViews, context);
            mIntentCancelOneButton = setRemoteViewButton(NAME_CANCEL_ONE_BUTTON, R.id.button_cancel_one_button,
                    ACTION_CANCEL, mViews, context);
            mIntentClose = setRemoteViewButton(NAME_CLOSE, R.id.linear_layout_close, ACTION_CLOSE, mViews, context);
            int[] buttonIds = {R.id.button_disable,
                               R.id.button_cancel, R.id.linear_layout_close, R.id.button_cancel_one_button};
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(ANNOUNCEMENT_POPUP_PRIORITY)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(POPUP_DISPLAY_TIME)
                    .setContent(mViews)
                    .setUserOperation(true)
                    .setOperationEnabled(true)
                    .setOperationEnabledParts(buttonIds);
            mContext = context;
            mReceiptNumber = PopupServicePresenter.getInstance().showPopup(new PopupObject(reqInfo, this, this));
            TraceLog.log(Log.INFO, MediaConstants.TAG, "mReceiptNumber = " + mReceiptNumber);
            sLogUtility.info(MediaHmiLogIds.ANNOUNCEMENT_HANDLER_SHOW_POPUP_RECEIPT_NO, mReceiptNumber);
        }
    }
}
