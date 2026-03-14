/**
 * @file      AnnouncementStatusBarManager.java
 * @brief     Class to handle TA alerts in StatusBar
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Aysha Thasneem G
 */

package com.mitsubishielectric.ahu.app.media.domain.popupdata;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.statusbar.MediaStatusBarManager;
import com.mitsubishielectric.ahu.app.media.domain.popupdata.popuphandlers.AnnouncementHandler;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class to handle TA alert on StatusBar.
 */
public class AnnouncementStatusBarManager {

    /**
     * Singleton instance of AnnouncementStatusBarManager.
     */
    private static AnnouncementStatusBarManager sAnnouncementStatusBarManager;

    /**
     * LogUtility Instance
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);

    /**
     * Instance of status bar remote view.
     */
    private RemoteViews mRemoteViewForStatusBar;

    /**
     * Instance of AnnouncementInfo.
     */
    private AnnouncementInfo mPendingAnnouncementInfo;

    /**
     * Instance of active status bar type.
     */
    private int mStatusBarType = MediaConstants.MediaStatusBarType.ANNOUNCEMENT;

    /**
     * Instance of AnnouncementInfo.
     */
    private AnnouncementInfo mQueAnnouncement;

    /**
     * @brief Method to get singleton instance.
     */
    public static synchronized AnnouncementStatusBarManager getInstance() {
        TraceLog.entryLog();
        if (sAnnouncementStatusBarManager == null) {
            synchronized (AnnouncementStatusBarManager.class) {
                if (sAnnouncementStatusBarManager == null) {
                    sAnnouncementStatusBarManager = new AnnouncementStatusBarManager();
                }
            }
        }
        TraceLog.exitLog();
        return sAnnouncementStatusBarManager;
    }

    /**
     * @brief Method to initiate remote view to update TA alerts on status bar
     * @param context : Application context.
     */
    public void remoteViewForTAstatusBar(Context context) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "remoteViewForTAstatusBar");
        sLogUtility.info(DabHmiLogIds.DAB_CREATE_ANNOUNCEMENT_STATUS_BAR, "remoteViewForTAstatusBar");
        if (context != null) {
            Intent intent = new Intent(context.getApplicationContext(),
                    AnnouncementStatusBarManager.StatusBarPopupReceiver.class);
            Bundle bundle = new Bundle();
            bundle.putParcelable(RadioConstants.BUNDLE_POPUP_TYPE, mPendingAnnouncementInfo);
            intent.putExtra(RadioConstants.BUNDLE_POPUP_TYPE, bundle);
            PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(context.getApplicationContext(),
                    RadioConstants.ONE_VALUE, intent, PendingIntent.FLAG_UPDATE_CURRENT);
            mRemoteViewForStatusBar.setOnClickPendingIntent(R.id.linear_layout_ta_parent, onClickPendingIntent);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add TA alerts on status bar.
     * @param announcementInfo : pending announcement info.
     * @param context : Application context.
     */
    public void addTaStatusBar(AnnouncementInfo announcementInfo, Context context) {
        TraceLog.entryLog();
        sLogUtility.info(DabHmiLogIds.DAB_ADD_ANNOUNCEMENT_STATUS_BAR, "addTaStatusBar");
        TraceLog.log(Log.INFO, MediaConstants.TAG, "addTaStatusBar");
        // Clear the announcements from status bar
        removeTaStatusBar();
        mPendingAnnouncementInfo = announcementInfo;
        if (mPendingAnnouncementInfo != null && context != null) {
            mRemoteViewForStatusBar = MediaStatusBarManager.getInstance().getRemoteView(mStatusBarType);
            remoteViewForTAstatusBar(context);
            sLogUtility.info(MediaHmiLogIds.ANNOUNCEMENT_STATUSBAR_MNGR_ANNOUNCEMENT_INFO_TYPE,
                    announcementInfo.getType());
            sLogUtility.info(MediaHmiLogIds.ANNOUNCEMENT_STATUSBAR_MNGR_ANNOUNCEMENT_INFO_FREQ,
                    announcementInfo.getStationInfo().getFrequency());
            switch (announcementInfo.getType()) {
                case RadioConstants.AnnouncementType.TYPE_RDS_PTY_ALARM:
                    mRemoteViewForStatusBar.setTextViewText(R.id.text_view_ta_status,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_alarm_status_bar));
                    break;

                case RadioConstants.AnnouncementType.TYPE_RDS_TRAFFIC:
                    mRemoteViewForStatusBar.setTextViewText(R.id.text_view_ta_status,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_ta_status_bar));
                    break;

                case RadioConstants.AnnouncementType.TYPE_DAB_ALARM:
                    mRemoteViewForStatusBar.setTextViewText(R.id.text_view_ta_status,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_alarm_status_bar));
                    break;

                case RadioConstants.AnnouncementType.TYPE_DAB_ROAD_TRAFFIC_FLASH:
                    mRemoteViewForStatusBar.setTextViewText(R.id.text_view_ta_status,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_ta_status_bar));
                    break;

                case RadioConstants.AnnouncementType.TYPE_DAB_TRANSPORT_FLASH:
                    mRemoteViewForStatusBar.setTextViewText(R.id.text_view_ta_status,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_transportation_status_bar));
                    break;

                case RadioConstants.AnnouncementType.TYPE_DAB_WARNING_AND_SERVICE:
                    mRemoteViewForStatusBar.setTextViewText(R.id.text_view_ta_status,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_warning_status_bar));
                    break;

                case RadioConstants.AnnouncementType.TYPE_DAB_NEWS_FLASH:
                    mRemoteViewForStatusBar.setTextViewText(R.id.text_view_ta_status,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_news_status_bar));
                    break;

                case RadioConstants.AnnouncementType.TYPE_DAB_AREA_WEATHER_FLASH:
                    mRemoteViewForStatusBar.setTextViewText(R.id.text_view_ta_status,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_weather_status_bar));
                    break;

                case RadioConstants.AnnouncementType.TYPE_DAB_EVENT_ANNOUNCEMENTS:
                    mRemoteViewForStatusBar.setTextViewText(R.id.text_view_ta_status,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_event_status_bar));
                    break;

                case RadioConstants.AnnouncementType.TYPE_DAB_SPECIAL_EVENT:
                    mRemoteViewForStatusBar.setTextViewText(R.id.text_view_ta_status,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_special_event_status_bar));
                    break;

                case RadioConstants.AnnouncementType.TYPE_DAB_PROGRAM_INFORMATION:
                    mRemoteViewForStatusBar.setTextViewText(R.id.text_view_ta_status,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_program_status_bar));
                    break;

                case RadioConstants.AnnouncementType.TYPE_DAB_SPORT_REPORT:
                    mRemoteViewForStatusBar.setTextViewText(R.id.text_view_ta_status,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_sports_status_bar));
                    break;

                case RadioConstants.AnnouncementType.TYPE_DAB_FIANANCIAL_REPORT:
                    mRemoteViewForStatusBar.setTextViewText(R.id.text_view_ta_status,
                            MediaUtils.getStringFromResource(context,
                                    hmi.common.resources.R.string.media_radio_financial_status_bar));
                    break;

                default:
                    sLogUtility.info(MediaHmiLogIds.ANNOUNCEMENT_STATUSBAR_MNGR_ANNOUNCEMENT_INFO_DEFAULT);
                    TraceLog.log(Log.INFO, MediaConstants.TAG, "addTaStatusBar :default");
                    break;
            }
            int mColorEnabled;
            if (ServiceInterfaceManager.getInstance().getMediaHmiData().getAnnouncementWaitStatus()) {
                mColorEnabled = MediaUtils.getColorResource(context,
                        hmi.common.resources.R.color.color_status_bar_alert_box_fg_text_color_2);
            } else {
                mColorEnabled = MediaUtils.getColorResource(context,
                        hmi.common.resources.R.color.color_status_bar_alert_box_fg_text_color_1);
            }
            mRemoteViewForStatusBar.setTextColor(R.id.text_view_ta_status, mColorEnabled);
            MediaStatusBarManager.getInstance().addStatusBarInfoView(mRemoteViewForStatusBar, mStatusBarType);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the status bar announcement color.
     * @param context : Application context.
     */
    public void updateAnnouncementColor(Context context) {
        addTaStatusBar(mPendingAnnouncementInfo, context);
    }

    /**
     * @brief Method to show pending announcement in status bar.
     * @param announcementInfo : pending announcement info.
     * @param context : Application context.
     */
    public void showPendingAnnouncement(AnnouncementInfo announcementInfo, Context context) {
        sLogUtility.info(DabHmiLogIds.DAB_SHOW_PENDING_ANNOUNCEMENT, "showPendingAnnouncement");
        TraceLog.log(Log.INFO, MediaConstants.TAG, "showPendingAnnouncement");
        // Checking playing and pending announcement are same or not
        if (isSameAnnouncement(mPendingAnnouncementInfo, AnnouncementHandler.getInstance().getPlayingAnnouncement())) {
            // Add new detected announcement into queue
            mQueAnnouncement = announcementInfo;
        }  else {
            // Checking playing and notified announcement are same or not
            if (isSameAnnouncement(announcementInfo, AnnouncementHandler.getInstance().getPlayingAnnouncement())) {
                // Add already in pending announcement into queue
                mQueAnnouncement = mPendingAnnouncementInfo;
            }
            // Create status bar
            addTaStatusBar(announcementInfo, context);
        }
    }

    /**
     * @brief Method to clear playing announcement from status bar.
     * @param context : Application context.
     */
    public void clearPlayingAnnouncement(Context context) {
        TraceLog.entryLog();
        // Close button pressed previously, So remove the playing and show the pending announcement if it is present.
        if (isSameAnnouncement(mPendingAnnouncementInfo, AnnouncementHandler.getInstance().getPlayingAnnouncement())) {
            sLogUtility.info(DabHmiLogIds.DAB_CLEAR_PLAYING_ANNOUNCEMENT, "clearPlayingAnnouncement");
            TraceLog.log(Log.INFO, MediaConstants.TAG, "clearPlayingAnnouncement");
            // Checking availability of pending announcement
            if (mQueAnnouncement != null) {
                // Show the pending announcement in status bar
                addTaStatusBar(mQueAnnouncement, context);
                // Removing the que announcement.
                mQueAnnouncement = null;
            } else {
                // Clear the announcements from status bar
                removeTaStatusBar();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove pending announcement.
     */
    public void endPendingAnnouncement() {
        TraceLog.entryLog();
        sLogUtility.info(DabHmiLogIds.DAB_REMOVE_PENDING_ANNOUNCEMENT, "endPendingAnnouncement");
        TraceLog.log(Log.INFO, MediaConstants.TAG, "endPendingAnnouncement");
        // Pending announcement ended so clear the que.
        if (mQueAnnouncement != null) {
            // Removing the que announcement.
            mQueAnnouncement = null;
            // Pending and playing announcement are ended so clear the que and status bar.
        } else {
            // Clear the announcements from status bar
            removeTaStatusBar();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove TA alerts on status bar.
     */
    public void removeTaStatusBar() {
        TraceLog.entryLog();
        sLogUtility.info(DabHmiLogIds.DAB_REMOVE_ANNOUNCEMENT_STATUS_BAR, "removeTaStatusBar");
        TraceLog.log(Log.INFO, MediaConstants.TAG, "removeTaStatusBar");
        // Clear pending announcement
        mPendingAnnouncementInfo = null;
        if (mRemoteViewForStatusBar != null) {
            MediaStatusBarManager.getInstance().removeStatusBarInfoView(mStatusBarType);
        }
        TraceLog.exitLog();
    }

    public static class StatusBarPopupReceiver extends BroadcastReceiver {

        /**
         * @brief Overridden method invoked when new broadcast is received.
         * @param context : Context of the using class.
         * @param intent  : Intent received from the broadcast.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, MediaConstants.TAG, "StatusBarPopupReceiver: onReceive");
            sLogUtility.info(MediaHmiLogIds.ANNOUNCEMENT_STATUSBAR_MNGR_STATUSBAR_CLICK, "onReceive");
            if (intent != null) {
                Bundle bundle = intent.getBundleExtra(RadioConstants.BUNDLE_POPUP_TYPE);
                AnnouncementInfo announcementInfo = bundle.getParcelable(RadioConstants.BUNDLE_POPUP_TYPE);
                StationInfo stationInfo = announcementInfo.getStationInfo();
                int type = announcementInfo.getType();
                // Click playing announcement from status bar during announcement action wait
                if (ServiceInterfaceManager.getInstance().getMediaHmiData().getAnnouncementWaitStatus()
                        && (getInstance().isSameAnnouncement(getInstance().mPendingAnnouncementInfo,
                        AnnouncementHandler.getInstance().getPlayingAnnouncement()))) {
                    sLogUtility.info(DabHmiLogIds.ANNOUNCEMENT_STATUS_BAR_DURING_CALL, "AnnouncementActionWait");
                    TraceLog.log(Log.INFO, MediaConstants.TAG, "AnnouncementActionWait");
                    // Click playing announcement from status bar and add the pending announcement
                } else if (getInstance().mQueAnnouncement != null) {
                    // Show the pending announcement in status bar
                    getInstance().addTaStatusBar(getInstance().mQueAnnouncement, context.getApplicationContext());
                    // Removing the que announcement.
                    getInstance().mQueAnnouncement = null;
                    // Show the playing announcement popup
                    AnnouncementHandler.getInstance().showPopup(announcementInfo, context.getApplicationContext());
                    // Remove announcement from status bar
                } else if (getInstance().isSameAnnouncement(getInstance().mPendingAnnouncementInfo,
                        AnnouncementHandler.getInstance().getPlayingAnnouncement())) {
                    // Clear the playing announcement from status bar
                    getInstance().removeTaStatusBar();
                    // Show the playing announcement popup
                    AnnouncementHandler.getInstance().showPopup(announcementInfo, context.getApplicationContext());
                    // Click pending announcement from status bar
                } else {
                    // Close the announcement popup
                    AnnouncementHandler.getInstance().onAnnouncementComplete();
                    // Play the pending announcement.
                    ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface()
                            .playAnnouncement(stationInfo, type);
                }
            } else {
                sLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "StatusBarPopupReceiver null intent");
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief  Method to identify the announcement station.
     * @param  oldAnnouncement : Previously notified announcement.
     * @param  newAnnouncement : New notified announcement.
     * @return boolean : status of same announcement.
     */
    private boolean isSameAnnouncement(AnnouncementInfo oldAnnouncement, AnnouncementInfo newAnnouncement) {
        boolean isSameAnnouncement = false;
        if (oldAnnouncement != null && newAnnouncement != null) {
            StationIdInfo oldStationIdInfo = oldAnnouncement.getStationInfo().getId();
            StationIdInfo newStationIdInfo = newAnnouncement.getStationInfo().getId();
            if (oldAnnouncement.getType() == newAnnouncement.getType()
                    && (oldStationIdInfo.getPhysicalid() == newStationIdInfo.getPhysicalid()
                    && oldStationIdInfo.getLogicalid() == newStationIdInfo.getLogicalid())) {
                isSameAnnouncement = true;
            }
        } else {
            sLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG,
                    "oldAnnouncement and newAnnouncement instances is null");
        }
        return isSameAnnouncement;
    }
}