/*
 * @file      SourceNotifications.java
 * @brief     This is the intermediate class between Handler and other classes which notifies
 *            callback to the Media HMI
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Archana
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.SCREEN_NAVIGATION_PARAM;

import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.BrowseChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfoList;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.DownloadingImageStatus;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ForYouInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LeagueInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LiveProgress;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.NowPlayingSportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.PlayHeadControl;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.UserMessageInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation for SiriusxmNotifications class.
 *        This class passes the notifications from other classes to the Media Handler.
 */
public class SiriusxmNotifications implements ISxmNotifications {

    /**
     * Member variable for keeping the instances of Handler.
     */
    private final Handler mSiriusxmHandler;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief This is the default constructor for SiriusxmNotifications.
     * @param siriusxmHandler : Instance of SiriusxmServiceHandler.
     */
    public SiriusxmNotifications(Handler siriusxmHandler) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        mSiriusxmHandler = siriusxmHandler;
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for notifying the band changes to Media HMI.
     * @param band : Siriusxm band.
     */
    @Override
    public void notifyWaveBandChange(int band) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_NOTIFICATION_WAVE_BAND_CHANGE,
                band);
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_BAND_CHANGE, band));
        TraceLog.exitLog();

    }

    /**
     * @brief This method is called for notifying the channel changes to Media HMI.
     * @param channelInfo : Instance of ChannelInfo which contains the channel details.
     */
    @Override
    public void notifyCurrentChannelChange(ChannelInfo channelInfo) {
        TraceLog.entryLog();
        String message = "null";
        if (channelInfo != null) {
            message = "CNumb:" + channelInfo.getChannelNumber()
                    + ",CSNam:" + channelInfo.getShortName()
                    + ",CDSNam:" + channelInfo.getDisplayChannelName()
                    + ",CBan:" + channelInfo.getContextualBanner()
                    + ",sub:" + channelInfo.isSubscribed();
        }
        mLogUtility.info(SiriusServiceLogIds.SXM_NOTIFICATION_CHANNEL_CURRENT_CHANGE, message);
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_CHANNEL_CHANGE,
                        channelInfo));
        if (SiriusxmCommonInfo.getInstance().getIsCurrentSource()) {
            IpcSiriusxmServiceManager.getInstance().notifyChannelInfoStatus(channelInfo);
        } else {
            mLogUtility.info(SiriusServiceLogIds.IPC_SXM_SRV_NOT_SXM_SOURCE, "notifyCurrentChannelChange");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for notifying the meta data to Media HMI.
     * @param metaInfo : Instance of MetadataInfo which contains the channel metadata.
     */
    @Override
    public void notifyMetaDataChange(MetadataInfo metaInfo) {
        TraceLog.entryLog();
        String message = "null";
        if (metaInfo != null) {
            message = "Art:" + metaInfo.getArtistName() + " Track:" + metaInfo.getTrackName()
                    + " BSkip:" + metaInfo.isBackwardSkipAllowed() + " FSkip:" + metaInfo.isForwardSkipAllowed();
            if (metaInfo.getChannelType() == SiriusxmConstants.ChannelType.SPORTS) {
                message += "score v-h:" + metaInfo.getGameVisitorScore() + "-" + metaInfo.getGameHomeScore()
                        + " GTim:" + metaInfo.getGameTime()
                        + " GStat:" + metaInfo.getGameState()
                        + " Pos:" + metaInfo.getPossessionStatus()
                        + " AFeed:" + metaInfo.getAudioFeedStatus()
                        + " AFeedCh:" + metaInfo.getAwayAudioFeedChannel()
                        + " HFeedCh:" + metaInfo.getHomeAudioFeedChannel()
                        + " TopBot:" + metaInfo.getTopBottomStatus();
            }
        }
        mLogUtility.info(SiriusServiceLogIds.SXM_NOTIFICATION_META_DATA_CHANGE, message);
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_METADATA_CHANGE,
                        metaInfo));
        if (SiriusxmCommonInfo.getInstance().getIsCurrentSource()) {
            IpcSiriusxmServiceManager.getInstance().notifyMetadataInfoStatus(metaInfo);
        } else {
            mLogUtility.info(SiriusServiceLogIds.IPC_SXM_SRV_NOT_SXM_SOURCE, "notifyMetaDataChange");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for notifying the channel list to Media HMI
     * @param channelInfoList : List of channels.
     */
    @Override
    public void notifyChannelCompleteList(List<ChannelInfo> channelInfoList) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for notifying the channel index to Media HMI.
     * @param channelIndex : Current playing channel index.
     */
    @Override
    public void notifyCurrentPlayingChannelIndex(int channelIndex) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_NOTIFICATION_CURRENT_CHANNEL_INDEX,
                channelIndex);
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_CURRENT_CHANNEL_INDEX,
                        channelIndex));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for notifying the play state change.
     * @param playState : int value for play state.
     */
    @Override
    public void notifyPlayState(int playState) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_NOTIFICATION_PLAY_STATE, playState);
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_PLAY_STATE,
                        playState));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for notifying the time shift update.
     * @param timeShift : int value for time shift.
     */
    @Override
    public void notifyTimeShift(int timeShift) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_NOTIFICATION_TIME_SHIFT, timeShift);
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_TIME_SHIFT,
                        timeShift));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for notifying the channel list updated.
     */
    @Override
    public void notifyChannelList() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_NOTIFICATION_CHANEL_LIST);
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_CHANNEL_LIST));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for notifying the channel list logo is ready.
     * @param absolutePath : String path to the image logo.
     * @param index        : Given index is returned for reference.
     */
    @Override
    public void notifyChannelListLogo(String absolutePath, int index) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_NOTIFICATION_CHANNEL_LIST_LOGO,
                absolutePath);
        mLogUtility.info(SiriusServiceLogIds.SXM_NOTIFICATION_CHANNEL_LIST_LOGO,
                index);
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(
                        SiriusxmConstants.AIDL_NOTIFY_CHANNEL_LIST_LOGO_READY,
                        index, 0, absolutePath));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for notifying service state change event.
     * @param state : The state of the service.
     */
    @Override
    public void notifyServiceState(int state) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_NOTIFICATION_SERVICE_STATE,
                state);
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(
                        SiriusxmConstants.AIDL_NOTIFY_SERVICE_STATE,
                        state));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for notifying category logo uri string update.
     * @param superCategoryInfoList : The object containing category logo uri string.
     */
    @Override
    public void notifySuperCategoryList(CategoryInfoList superCategoryInfoList) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_NOTIFICATION_SUPER_CATEGORY_LIST);
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_SUPER_CATEGORY_LIST,
                        superCategoryInfoList));
        TraceLog.exitLog();
    }


    /**
     * @brief This method is called for notifying category logo uri string update.
     * @param categoryInfoList : The object containing category logo uri string.
     */
    @Override
    public void notifyCategoryList(CategoryInfoList categoryInfoList) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_NOTIFICATION_CATEGORY_LIST);
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_CATEGORY_LIST,
                        categoryInfoList));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for notifying category list.
     * @param filteredChannelInfoList : The object containing filtered channel list.
     */
    @Override
    public void notifyFilteredChannelList(BrowseChannelInfo filteredChannelInfoList) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_NOTIFICATION_CHANNEL_LIST);
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_FILTERED_CHANNEL_LIST,
                        filteredChannelInfoList));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for notifying the live sports channel list.
     * @param metadataInfoList : list containing live sports channel list.
     */
    @Override
    public void notifyLiveSportsList(List<MetadataInfo> metadataInfoList) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_NOTIFICATION_LIVE_SPORTS_LIST);
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(
                        SiriusxmConstants.AIDL_NOTIFY_LIVE_SPORTS_INFO_LIST,
                        metadataInfoList));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for notifying for you list.
     * @param forYouInfoList : The list contains ForYouInfo objects.
     */
    @Override
    public void notifyForYouList(List<ForYouInfo> forYouInfoList) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_NOTIFICATION_FOR_YOU_LIST);
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(
                        SiriusxmConstants.AIDL_NOTIFY_FOR_YOU_LIST,
                        forYouInfoList));
        TraceLog.exitLog();
    }

    /**
     * @brief  This method will notify the signal strength.
     * @param  state : The signal strength.
     */
    @Override
    public void onNotifySignalStrength(int state) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_NOTIFICATION_SIGNAL_STRENGTH,
                state);
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(
                        SiriusxmConstants.AIDL_NOTIFY_SIGNAL_STRENGTH,
                        state));
        TraceLog.exitLog();
    }

    /**
     * @brief This method will notify tune request event.
     * @param status : The status success or failure.
     * @param isNeriticTuning : Status of neritic link tuning or not.
     */
    @Override
    public void onNotifyTuneRequestEvent(int status, boolean isNeriticTuning) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_NOTIFICATION_TUNE_REQUEST_EVENT,
                status);
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(
                        SiriusxmConstants.AIDL_NOTIFY_TUNE_REQUEST,
                        status, SiriusxmConstants.ZERO_VALUE, isNeriticTuning));
        //Display Seeking text in cluster device(IPC) on fast forward/rewind.
        mLogUtility.info(SiriusServiceLogIds.IPC_SXM_SRV_MNGR_IPC_SEEK_TUNEREQ_ENTRY);
        if (SiriusxmCommonInfo.getInstance().getIsCurrentSource()) {
            IpcSiriusxmServiceManager.getInstance().notifySeekStatus();
        } else {
            mLogUtility.info(SiriusServiceLogIds.IPC_SXM_SRV_NOT_SXM_SOURCE, "onNotifyTuneRequestEvent");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to handle the ivsm audio play complete event.
     */
    @Override
    public void onNotifyIvsmAudioPlayCompleteEvent() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_NOTIFICATION_IVSM_AUDIO_PLAY_COMPLETE_EVENT);
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(
                        SiriusxmConstants.AIDL_NOTIFY_IVSM_AUDIO_PLAY_COMPLETE));
        TraceLog.exitLog();
    }

    /**
     * @brief This method will notify the audio is available or not.
     * @param availability : Audio is available or not.
     * @param isAudioTimeOut : Boolean to indicate the audio time out.
     */
    @Override
    public void onNotifyAudioAvailable(int availability, boolean isAudioTimeOut) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_NOTIFICATION_AUDIO_AVAILABLE,
                availability);
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(
                        SiriusxmConstants.AIDL_NOTIFY_AUDIO_AVAILABILITY,
                        availability, SiriusxmConstants.ZERO_VALUE, isAudioTimeOut));
        TraceLog.exitLog();
    }

    /**
     * @brief This method will notify related channel list.
     * @param list : ArrayList of related channel info objects.
     */
    @Override
    public void notifyRelatedChannelList(ArrayList<ChannelInfo> list) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                "notifyRelatedChannelList size "
                        + (list != null ? list.size() : "is null"));
        if (list != null) {
            mLogUtility.info(SiriusServiceLogIds.SXM_NOTIFICATION_RELATED_CHANNEL_LIST,
                    list.size());
        }
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(
                        SiriusxmConstants.AIDL_NOTIFY_RELATED_CHANNEL_LIST,
                        list));
        TraceLog.exitLog();
    }


    /**
     * @brief This method is called for notifying image mState update.
     * @param response : The object containing the image category and state.
     */
    @Override
    public void notifyImageUpdateState(DownloadingImageStatus response) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SXM_NOTIFICATION_IMAGE_UPDATE_STATE);
        SiriusxmServiceManager.getInstance().updateImageState(response);
        Message message = mSiriusxmHandler.obtainMessage(SiriusxmConstants
                .AIDL_NOTIFY_IMAGE_STATE, response);
        mSiriusxmHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for notifying image block explicit update.
     * @param value : The object containing the current block explicit value.
     */
    @Override
    public void onNotifyFamilySafeValue(boolean value) {
        TraceLog.entryLog();
        Message message = mSiriusxmHandler.obtainMessage(SiriusxmConstants
                .AIDL_NOTIFY_FAMILY_SAFE, value);
        mSiriusxmHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for notifying tune start update.
     * @param value : The object containing the current tune start value.
     */
    @Override
    public void onNotifyTuneStartValue(boolean value) {
        TraceLog.entryLog();
        Message message = mSiriusxmHandler.obtainMessage(SiriusxmConstants
                .AIDL_NOTIFY_TUNE_START, value);
        mSiriusxmHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to notify support web address.
     * @param webAddress : Customer care web address.
     */
    @Override
    public void notifySupportWebAddress(String webAddress) {
        TraceLog.entryLog();
        Message message = mSiriusxmHandler.obtainMessage(SiriusxmConstants
                .AIDL_NOTIFY_CONTACT_WEB_ADDRESS, webAddress);
        mSiriusxmHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to notify support contact number.
     */
    @Override
    public void notifyContactPhoneNumber(String contactPhoneNumber) {
        TraceLog.entryLog();
        Message message = mSiriusxmHandler.obtainMessage(SiriusxmConstants
                .AIDL_NOTIFY_CONTACT_PHONE_NUMBER, contactPhoneNumber);
        mSiriusxmHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for notifying channel list update.
     */
    @Override
    public void notifyChannelListChangeEvent() {
        TraceLog.entryLog();
        mSiriusxmHandler.removeMessages(SiriusxmConstants.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT);
        mSiriusxmHandler.sendMessageDelayed(
                mSiriusxmHandler.obtainMessage(
                        SiriusxmConstants.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT),
                SxmConstants.CHANNEL_LIST_CHANGE_DELAY_MILLIS);
        TraceLog.exitLog();
    }


    /**
     * @brief This method is called for notifying current sports alert info.
     * @param nowPlayingSportsTeamAlertInfo : The object containing current sports alert info.
     */
    @Override
    public void notifyCurrentSportsAlertInfo(NowPlayingSportsTeamAlertInfo nowPlayingSportsTeamAlertInfo) {
        TraceLog.entryLog();
        Message message = mSiriusxmHandler.obtainMessage(SiriusxmConstants
                .AIDL_NOTIFY_CURRENT_SPORTS_TEAM_ALERT, nowPlayingSportsTeamAlertInfo);
        mSiriusxmHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for notifying current user favourite sports team list.
     * @param list : The list containing favourite sports teams.
     */
    @Override
    public void notifySportsTeamAlertList(ArrayList<SportsTeamAlertInfo> list) {
        TraceLog.entryLog();
        Message message = mSiriusxmHandler.obtainMessage(SiriusxmConstants
                .AIDL_NOTIFY_FAVORITE_SPORTS_TEAM_LIST, list);
        mSiriusxmHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for notifying sports team under league.
     * @param list : The list containing sports teams.
     */
    @Override
    public void notifySportsTeamListForLeague(int leagueId, ArrayList<SportsTeamAlertInfo> list) {
        TraceLog.entryLog();
        Message message = mSiriusxmHandler.obtainMessage(SiriusxmConstants
                .AIDL_NOTIFY_SPORTS_TEAM_LIST_FOR_LEAGUE, list);
        message.arg1 = leagueId;
        mSiriusxmHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for notifying sports league list.
     * @param list : The list containing league.
     */
    @Override
    public void notifySportsLeagueList(ArrayList<LeagueInfo> list) {
        TraceLog.entryLog();
        Message message = mSiriusxmHandler.obtainMessage(SiriusxmConstants
                .AIDL_NOTIFY_SPORTS_LEAGUE_LIST, list);
        mSiriusxmHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to notify user message notification event.
     * @param userMessageInfo : The used notification pojo class.
     */
    @Override
    public void notifyUserMessageNotification(UserMessageInfo userMessageInfo) {
        TraceLog.entryLog();
        if (userMessageInfo != null
                && userMessageInfo.getLeftImageUri() != null
                && userMessageInfo.getRightImageUri() != null
                && userMessageInfo.getImageUri() != null) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Notifying queue id : " + userMessageInfo.getQueueId());
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, userMessageInfo.toString());
            mLogUtility.info(SiriusServiceLogIds.QUEUE_MANAGER, "Notifying "
                    + " Title:" + userMessageInfo.getTitleText()
                    + " Body:" + userMessageInfo.getBodyText()
                    + " Sub:" + userMessageInfo.getSubText()
                    + " OutOfApp:" + userMessageInfo.getOutOfAppText()
            );
            Message message = mSiriusxmHandler.obtainMessage(SiriusxmConstants
                    .AIDL_NOTIFY_USER_MESSAGE_NOTIFICATION, userMessageInfo);
            mSiriusxmHandler.sendMessage(message);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to notify screen navigation event.
     * @param screenName : The screen name to be navigated.
     * @param param : The param if any.
     */
    @Override
    public void notifyScreenNavigationEvent(String screenName, String param) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, screenName);
        Message message = mSiriusxmHandler.obtainMessage(SiriusxmConstants
                .AIDL_NOTIFY_SCREEN_NAVIGATION_EVENT, screenName);
        message.getData().putString(SCREEN_NAVIGATION_PARAM, param);
        mSiriusxmHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to notify allNotification status.
     * @param allNotificationEnabled : The notification are enabled or not.
     */
    @Override
    public void notifyAllNotificationStatus(boolean allNotificationEnabled) {
        TraceLog.entryLog();
        Message message = mSiriusxmHandler.obtainMessage(SiriusxmConstants
                .AIDL_NOTIFY_ALL_NOTIFICATION_STATUS, allNotificationEnabled);
        mSiriusxmHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to notify allNotification status.
     * @param areArtistSongAlertsEnabled : The notification are enabled or not.
     */
    @Override
    public void notifyAllArtistSongAlertStatus(boolean areArtistSongAlertsEnabled) {
        TraceLog.entryLog();
        Message message = mSiriusxmHandler.obtainMessage(SiriusxmConstants
                .AIDL_NOTIFY_ALL_ARTIST_SONG_ALERT_STATUS, areArtistSongAlertsEnabled);
        mSiriusxmHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to notify allNotification status.
     * @param sportAlertsEnabled : The notification are enabled or not.
     */
    @Override
    public void notifyAllSportsTeamAlertStatus(boolean sportAlertsEnabled) {
        TraceLog.entryLog();
        Message message = mSiriusxmHandler.obtainMessage(SiriusxmConstants
                .AIDL_NOTIFY_ALL_SPORT_TEAM_NOTIFICATION_STATUS, sportAlertsEnabled);
        mSiriusxmHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will notify signal state change.
     * @param signalAvailable : Signal available or not.
     */
    @Override
    public void notifySignalStateChangeEvent(boolean signalAvailable) {
        TraceLog.entryLog();
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(SiriusxmConstants
                        .AIDL_NOTIFY_SIGNAL_STATE_CHANGE_EVENT, signalAvailable));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is notified when preset information is updated.
     * @param index : updated Preset number.
     * @param presetInfo : Preset information.
     */
    @Override
    public void onPresetChanged(int index, SiriusxmPresetInfo presetInfo) {
        TraceLog.entryLog();
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_PRESET_STATUS,
                        1, index, presetInfo));
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when preset account information is updated.
     * @param index : updated Preset number.
     * @param presetInfo : Preset information.
     */
    @Override
    public void onPresetAccountSxmChanged(int index, SiriusxmPresetInfo presetInfo) {
        TraceLog.entryLog();
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_PRESET_ACCOUNT_SXM_STATUS,
                        1, index, presetInfo));
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when channel is not available.
     */
    @Override
    public void onNotifyChannelNotAvailable() {
        TraceLog.entryLog();
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_NOT_CHANNEL_AVAILABLE));
        TraceLog.exitLog();
    }

    /**
     * @brief This method will notify antenna state change.
     * @param isAntennaAvailable : Antenna available or not.
     */
    public void notifyAntennaStateChangeEvent(boolean isAntennaAvailable) {
        TraceLog.entryLog();
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(SiriusxmConstants
                        .AIDL_NOTIFY_ANTENNA_STATE_CHANGE_EVENT, isAntennaAvailable));
        TraceLog.exitLog();
    }


    /**
     * @brief call status notification
     * @param callActive : True if call is active.
     */
    @Override
    public void notifyCallStatusChanged(boolean callActive) {
        TraceLog.entryLog();
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_CALL_STATUS_CHANGE, callActive));
        TraceLog.exitLog();
    }

    /**
     * @brief Notify Profile status changed.
     * @param status : True if connected & false if disconnected.
     */
    @Override
    public void notifyProfileStatusChanged(boolean status) {
        TraceLog.entryLog();
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_BT_PROFILE_CHANGE, status));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to notify creation or switch of user profile.
     * @param profileSwitchStatus Flag indicating create/switch. 1-create, 2- switch.
     * @param apiResult           : Stores API call result.
     */
    @Override
    public void notifyProfileSwitchOrCreate(int profileSwitchStatus, int apiResult) {
        TraceLog.entryLog();
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_SXM_CREATE_OR_SWITCH_PROFILE_STATUS,
                        profileSwitchStatus, apiResult));
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when user profile is deleted.
     * @param profileDeleteStatus API status after profile deletion.
     */
    @Override
    public void notifyProfileDelete(int profileDeleteStatus) {
        TraceLog.entryLog();
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_SXM_DELETE_PROFILE_STATUS,
                        profileDeleteStatus));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to notify sirius xm preset list.
     * @param siriusxmPresetInfos : List of preset info.
     */
    @Override
    public void notifySiriusxmPresetList(ArrayList<SiriusxmPresetInfo> siriusxmPresetInfos) {
        TraceLog.entryLog();
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_SXM_PRESET_LIST,
                siriusxmPresetInfos));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to notify game event info.
     * @param siriusxmPresetInfo : The game event info.
     */
    @Override
    public void notifyPresetGameEventInfo(SiriusxmPresetInfo siriusxmPresetInfo) {
        TraceLog.entryLog();
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_SXM_PRESET_GAME_EVENT,
                        siriusxmPresetInfo));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to notify tune failed.
     * @param error : The error code.
     */
    @Override
    public void onNotifyPresetTuneFailed(int error) {
        TraceLog.entryLog();
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_SXM_PRESET_TUNE_FAILED,
                        error));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to notify subscription status.
     * @param status : Subscription status SubscriptionStatus[Error, Subscribed, NotSubscribed].
     */
    @Override
    public void notifySubscriptionStatus(int status) {
        TraceLog.entryLog();
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(SiriusxmConstants
                                .AIDL_NOTIFY_SXM_SUBSCRIPTION_CHANGE,
                        status));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to notify the live progress update for now playing screen.
     * @param liveProgress : object for live progress now playing update details.
     */
    @Override
    public void notifyLiveProgressChange(LiveProgress liveProgress) {
        TraceLog.entryLog();
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_LIVE_PROGRESS_CHANGE,
                        liveProgress));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to notify meta data change for direct tune.
     * @param metaData : Live meta data content for direct tune.
     */
    @Override
    public void notifyDirectTuneLiveMetaData(MetaData metaData) {
        TraceLog.entryLog();
        if (metaData != null) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, metaData.toString());
        }
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(
                        SiriusxmConstants.AIDL_NOTIFY_DIRECT_TUNE_LIVE_METADATA,
                        metaData));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to notify Live sports update.
     */
    @Override
    public void notifyLiveSportsUpdate() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "SportsLiveEventUpdate send notification");
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_LIVE_SPORTS_CHANGE));
        mLogUtility.info(SiriusServiceLogIds.SXM_NOTIFICATION_SEND_LIVE_SPORTS_UPDATE);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to notify Logo update event.
     * @param logoItemType : The type of logo currently updated.
     */
    @Override
    public void onNotifyLogoUpdateEvent(int logoItemType) {
        TraceLog.entryLog();
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(
                        SiriusxmConstants.AIDL_NOTIFY_LOGO_UPDATE_EVENT,
                        logoItemType));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to notify to set lowest preset index
     *         in widget after Tune scroll (Hardkey).
     */
    @Override
    public void onNotifyUpdateLowestIndexPreset() {
        TraceLog.entryLog();
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(
                        SiriusxmConstants.AIDL_NOTIFY_UPDATE_LOWEST_PRESET));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for notifying current user favourite sports team alert status.
     * @param listPosition : Selected team item position.
     * @param isEnabled    : Flag to check if alert status API is success or failure.
     */
    @Override
    public void onNotifySportsTeamAlertStatus(int listPosition, int isEnabled) {
        TraceLog.entryLog();
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(
                        SiriusxmConstants.AIDL_NOTIFY_SPORTS_TEAM_ALERT_STATUS,
                        listPosition, isEnabled));
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is to notify live sports event contextual banner list change.
     * @param  channelInfoArrayList : Channel list with updated contextual banner.
     */
    @Override
    public void notifySportsBannerEvent(ArrayList<ChannelInfo> channelInfoArrayList) {
        TraceLog.entryLog();
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(
                        SiriusxmConstants.AIDL_NOTIFY_SPORTS_BANNER_LIST, channelInfoArrayList));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to notify the user message change event.
     * @param removedInboxMessageList : Removed inbox message list.
     */
    @Override
    public void notifyUserInboxMessageChangeEvent(List<String> removedInboxMessageList) {
        TraceLog.entryLog();
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_USER_INBOX_MESSAGE_CHANGE_EVENT,
                        removedInboxMessageList));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to notify all inbox messages.
     * @param userMessageInfoList : User message list.
     */
    @Override
    public void notifyAllInboxMessages(List<UserMessageInfo> userMessageInfoList) {
        TraceLog.entryLog();
        if (userMessageInfoList != null) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "notifyAllInboxMessages "
                    + userMessageInfoList.size());
            Message message = mSiriusxmHandler.obtainMessage(SiriusxmConstants
                    .AIDL_NOTIFY_ALL_INBOX_MESSAGES, userMessageInfoList);
            mSiriusxmHandler.sendMessage(message);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify play head controls.
     * @param playHeadControl : Object containing play head control data.
     */
    @Override
    public void notifyPlayHeadControls(PlayHeadControl playHeadControl) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "notifyPlayHeadControls " + playHeadControl);
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(
                        SiriusxmConstants.AIDL_NOTIFY_PLAY_HEAD_CONTROL, playHeadControl));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to handle the vehicle power service on app stop.
     */
    @Override
    public void notifyVehiclePowerServiceOnAppStop() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "notifyVehiclePowerServiceOnAppStop ");
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(
                        SiriusxmConstants.AIDL_NOTIFY_VEHICLE_POWER_SERVICE_ON_APP_STOP));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to notify when getRelatedRecommendationAsync API is Error.
     */
    @Override
    public void notifyRelatedListError() {
        TraceLog.entryLog();
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(
                        SiriusxmConstants.AIDL_NOTIFY_RELATED_LIST_API_ERROR));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to notify Emma fault event.
     * @param faultEventType : Fault Event Type.
     */
    @Override
    public void onNotifyFaultEvent(int faultEventType) {
        mSiriusxmHandler.sendMessage(
                mSiriusxmHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_FAULT_EVENT, faultEventType));
    }

    /**
     * @brief This method is to show key sense popup in SiriusXm.
     * @param keySenseStatus : Key sense status.
     */
    @Override
    public void notifyKeySensePopupStatus(int keySenseStatus) {
        TraceLog.entryLog();
        Message message = mSiriusxmHandler.obtainMessage(SiriusxmConstants
                .AIDL_NOTIFY_SXM_KEY_SENSE_POPUP_STATUS, keySenseStatus);
        mSiriusxmHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify tune Started event.
     */
    @Override
    public void notifyTuneStartedEvent() {
        TraceLog.entryLog();
        Message message = mSiriusxmHandler.obtainMessage(SiriusxmConstants
                .AIDL_NOTIFY_TUNE_STARTED_EVENT);
        mSiriusxmHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the channel number in status bar.
     * @param channelNumber : Channel number to be notified.
     */
    @Override
    public void notifyStatusBar(long channelNumber) {
        TraceLog.entryLog();
        int channelNum = (int) channelNumber;
        Message message = mSiriusxmHandler.obtainMessage(SiriusxmConstants
                .AIDL_NOTIFY_STATUS_BAR, channelNum);
        mSiriusxmHandler.sendMessage(message);
        TraceLog.exitLog();
    }
}