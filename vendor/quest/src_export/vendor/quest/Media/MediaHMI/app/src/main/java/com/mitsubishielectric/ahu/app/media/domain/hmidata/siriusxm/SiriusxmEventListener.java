/**
 * @file      SiriusxmEventListener.java
 * @brief     This file contains the radio service event listener implementation for Siriusxm.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Jasla MP
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm;

import static com.mitsubishielectric.ahu.app.media.domain.hmidata.media.IMediaServiceRequests.TAG;

import android.os.Bundle;
import android.os.Message;
import android.os.Parcelable;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventHandler;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.BrowseChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfoList;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.DownloadingImageStatus;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ForYouInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceCallback;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LeagueInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LiveProgress;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.NowPlayingSportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.PlayHeadControl;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.UserMessageInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation for SiriusxmEventListener class.
 *        SiriusxmEventListener contains the implementations for listening the events
 *        from RadioService for Siriusxm.
 */
public class SiriusxmEventListener extends ISiriusxmServiceCallback.Stub {

    /**
     * Variable to store object of ServiceEventHandler.
     */
    private ServiceEventHandler mServiceEventHandler;

    /**
     * @brief SiriusxmEventListener constructor.
     * @param serviceEventHandler : object of ServiceEventHandler.
     */
    public SiriusxmEventListener(ServiceEventHandler serviceEventHandler) {
        mServiceEventHandler = serviceEventHandler;
    }

    /**
     * @brief     Service callback method to notify current channel change.
     * @param     channelInfo : Object of ChannelInfo.
     * @exception RemoteException : Remote exception.
     */
    @Override
    public void onNotifyChannelChange(ChannelInfo channelInfo) throws RemoteException {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE, channelInfo);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief     Service callback method to notify meta data change.
     * @param     metaDataInfo : Object of metaDataInfo.
     * @exception RemoteException : Remote exception.
     */
    @Override
    public void onNotifyMetaDataChange(MetadataInfo metaDataInfo) throws RemoteException {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_METADATA, metaDataInfo);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_METADATA);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief     Service callback method to notify wave band change.
     * @param     band : Wave band id.
     * @exception RemoteException : Remote exception.
     */
    @Override
    public void notifyWaveBandChange(int band) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "band : " + band);
        SourceStateInfo sourceStateInfo = new SourceStateInfo(band);
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND,
                sourceStateInfo
        );
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief  Service callback method to notify service state.
     * @param state : The state of the service.
     * @throws RemoteException  : Remote exception.
     */
    @Override
    public void onNotifyServiceState(int state) throws RemoteException {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_STATE_READY, state);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_STATE_READY);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief  Service callback method to notify super category list.
     * @param superCategoryInfoList : The object containing superCategoryInfoList.
     * @throws RemoteException : Remote exception.
     */
    @Override
    public void notifySuperCategoryList(CategoryInfoList superCategoryInfoList) throws RemoteException {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SUPER_CATEGORY_LIST, superCategoryInfoList);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_SUPER_CATEGORY_LIST);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief  Service callback method to notify category list.
     * @param categoryInfoList : The object containing categoryInfo List.
     * @throws RemoteException : Remote exception.
     */
    @Override
    public void notifyCategoryList(CategoryInfoList categoryInfoList) throws RemoteException {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_CATEGORY_LIST, categoryInfoList);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_CATEGORY_LIST);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief  Service callback method to notify channel list.
     * @param filteredChannelInfoList : The object containing filtered channel list.
     * @throws RemoteException : Remote exception.
     */
    @Override
    public void notifyFilteredChannelList(BrowseChannelInfo filteredChannelInfoList) throws RemoteException {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_FILTERED_CHANNEL_LIST, filteredChannelInfoList);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_FILTERED_CHANNEL_LIST);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief  Service callback method to notify live sports list.
     * @param metadataInfoList : The list containing the details of live sports.
     * @throws RemoteException : Remote exception.
     */
    @Override
    public void notifyLiveSportsList(List<MetadataInfo> metadataInfoList) throws RemoteException {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_LIVE_SPORTS_INFO_LIST, metadataInfoList);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_LIVE_SPORTS_INFO_LIST);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief  Service callback method to notify for you list.
     * @param forYouInfo : The list containing the details of for you list.
     * @throws RemoteException : Remote exception.
     */
    @Override
    public void notifyForYouList(List<ForYouInfo> forYouInfo) throws RemoteException {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_FOR_YOU_LIST, forYouInfo);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_FOR_YOU_LIST);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method will notify tune request event.
     * @param  status : The status success or failure.
     * @param  isNeriticTuning  : Status of neritic link tuning or not.
     * @throws RemoteException : Remote exception.
     */
    @Override
    public void onNotifyTuneRequestEvent(int status, boolean isNeriticTuning) throws RemoteException {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt(SiriusXmConstants.BUNDLE_SXM_TUNE_STATUS, status);
        bundle.putBoolean(SiriusXmConstants.BUNDLE_SXM_ISNERITIC_TUNING, isNeriticTuning);
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_REQUEST, bundle);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_REQUEST);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will notify the audio is available or not.
     * @param availability : Availability of audio.
     * @param isTimeOut : Audio unavailable due to a timeout.
     */
    @Override
    public void onNotifyAudioAvailable(int availability, boolean isTimeOut) throws RemoteException {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt(SiriusXmConstants.BUNDLE_AUDIO_AVAILABILITY, availability);
        bundle.putBoolean(SiriusXmConstants.BUNDLE_AUDIO_TIME_OUT, isTimeOut);
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_AUDIO_AVAILABILITY, bundle);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUDIO_AVAILABILITY);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will notify the related channel list.
     * @param channelInfoList : The list containing the details of related channels.
     */
    @Override
    public void onNotifyRelatedChannelList(List<ChannelInfo> channelInfoList) throws RemoteException {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_RELATED_CHANNEL_LIST, channelInfoList);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_RELATED_CHANNEL_LIST);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will notify the image state updation.
     * @param imageUpdateResponse : Response of image updation
     */
    @Override
    public void onNotifyImageUpdateState(DownloadingImageStatus imageUpdateResponse) throws RemoteException {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_IMAGE_UPDATE_STATE, imageUpdateResponse);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_IMAGE_UPDATE_STATE);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will notify when the block explicit status changes.
     * @param value : The object containing the current block explicit value.
     */
    @Override
    public void onNotifyFamilySafeValue(boolean value) throws RemoteException {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(MediaConstants.ServiceEvent
                .AIDL_NOTIFY_FAMILY_SAFE, value);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_FAMILY_SAFE);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will notify when the tune start value status.
     * @param value : The object containing the current tune start value.
     */
    @Override
    public void onNotifyTuneStartValue(boolean value) throws RemoteException {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(MediaConstants.ServiceEvent
                .AIDL_NOTIFY_TUNE_START, value);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_START);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will notify the signal is available or not.
     * @param availability : Boolean availability true or false.
     */
    @Override
    public void onNotifySignalStateChangeEvent(boolean availability) throws RemoteException {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE, availability);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when preset information is updated.
     * @param index : Updated Preset number.
     * @param presetInfo : Preset information.
     */
    @Override
    public void onPresetChanged(int index, SiriusxmPresetInfo presetInfo) throws RemoteException {
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_SXM_CHANGED, index);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_SXM_CHANGED);
        mServiceEventHandler.sendMessage(msg);
    }

    /**
     * @brief This callback is notified when preset account information is updated.
     * @param index : Updated Preset number.
     * @param presetInfo : Preset information.
     */
    @Override
    public void onPresetAccountSxmChanged(int index, SiriusxmPresetInfo presetInfo) throws RemoteException {
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_ACCOUNT_CHANGED, index);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_ACCOUNT_CHANGED);
        mServiceEventHandler.sendMessage(msg);
    }


    /**
     * @brief This method will notify antenna state change.
     * @param isAntennaAvailable : Antenna available or not.
     */
    @Override
    public void notifyAntennaStateChangeEvent(boolean isAntennaAvailable) throws RemoteException {
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_ANTENNA_STATE_CHANGE_EVENT, isAntennaAvailable);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_ANTENNA_STATE_CHANGE_EVENT);
        mServiceEventHandler.sendMessage(msg);
    }

    /**
     * @brief This callback is notified when channel is not available.
     */
    @Override
    public void onNotifyChannelNotAvailable() throws RemoteException {
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_NOT_AVAILABLE);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_NOT_AVAILABLE);
        mServiceEventHandler.sendMessage(msg);
    }

    /**
     * @brief Call status notification.
     * @param callActive : True if call is active.
     */
    @Override
    public void notifyCallStatusChanged(boolean callActive) throws RemoteException {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_CALL_STATUS_CHANGED, callActive);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_CALL_STATUS_CHANGED);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Notify bluetooth profile status changed.
     * @param callActive : True if connected and false if disconnected.
     */
    @Override
    public void notifyProfileStatusChanged(boolean callActive) throws RemoteException {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_BT_PROFILE_CHANGED, callActive);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_BT_PROFILE_CHANGED);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to notify support web address.
     * @param webAddress : Customer care web address.
     */
    @Override
    public void notifySupportWebAddress(String webAddress) throws RemoteException {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_CUSTOMER_SUPPORT_WEB_ADDRESS, webAddress);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_CUSTOMER_SUPPORT_WEB_ADDRESS);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method will notify get current sports team alert details.
     * @param  nowPlayingSportsTeamAlertInfo : Instance of NowPlayingSportTeamAlertInfo.
     * @throws RemoteException : Remote exception.
     */
    @Override
    public void onNotifyCurrentSportsTeamDetails(NowPlayingSportsTeamAlertInfo nowPlayingSportsTeamAlertInfo)
            throws RemoteException {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SPORTS_TEAM_DETAILS, nowPlayingSportsTeamAlertInfo);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_SPORTS_TEAM_DETAILS);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method will notify the screen navigation event.
     * @param  screenName : Variable tos to store the screen name.
     * @param  param : Variable to store the param.
     * @throws RemoteException : Remote exception.
     */
    @Override
    public void onNotifyScreenNavigationEvent(String screenName, String param) throws RemoteException {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putString(SiriusXmConstants.BUNDLE_SCREEN_NAME_SXM, screenName);
        bundle.putString(SiriusXmConstants.BUNDLE_PARAM_SXM, param);
        Message message = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT, bundle);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT);
        mServiceEventHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will notify the team list having sports alert.
     * @param list : list of team having sports alerts.
     */
    @Override
    public void onNotifyFavouriteSportsTeamList(List<SportsTeamAlertInfo> list) throws RemoteException {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SPORT_ALERT_LIST, list);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SPORT_ALERT_LIST);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();

    }

    /**
     * @brief  This method will notify the list of team for a particular league.
     * @param  leagueId :Id of sports league.
     * @param  list : League team list.
     * @throws RemoteException : Remote exception.
     */
    @Override
    public void onNotifySportsTeamListForLeague(int leagueId, List<SportsTeamAlertInfo> list)
            throws RemoteException {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt(SiriusXmConstants.LEAGUE_ID, leagueId);
        bundle.putParcelableArrayList(SiriusXmConstants.LEAGUE_LIST, (ArrayList<? extends Parcelable>) list);
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SPORT_TEAM_LIST, bundle);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SPORT_TEAM_LIST);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();

    }

    /**
     * @brief  This method will notify the list of leagues.
     * @param  list : Sports league list.
     * @throws RemoteException : Remote exception.
     */
    @Override
    public void onNotifySportsLeagueList(List<LeagueInfo> list) throws RemoteException {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SPORT_LEAGUE_LIST, list);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_SPORT_LEAGUE_LIST);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }


    /**
     * @brief     Service callback method to notify the playing state.
     * @param     playState : Playing state.
     * @exception RemoteException : Remote exception.
     */
    @Override
    public void onNotifyPlayState(int playState) throws RemoteException {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_PLAY_STATE, playState);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_PLAY_STATE);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief     Service callback method to notify the time shift.
     * @param     timeShift : Contains the time shift values.
     * @exception RemoteException : Remote exception.
     */
    @Override
    public void onNotifyTimeShift(int timeShift) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief     Event to notify channel list creation.
     * @exception RemoteException : Remote exception.
     */
    @Override
    public void onNotifyChannelList() throws RemoteException {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CHANNEL_LIST);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CHANNEL_LIST);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief     Event to notify channel list change.
     * @exception RemoteException : Remote exception.
     */
    @Override
    public void onNotifyChannelListChangeEvent() throws RemoteException {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief     Service callback method to notify the chane in logo of currently playing channel.
     * @param     channelLogoPath : Image path of live channel logo.
     * @param     index : Index of channel list.
     * @exception RemoteException : Remote exception.
     */
    @Override
    public void onNotifyChannelListLogo(String channelLogoPath, int index) throws RemoteException {
        TraceLog.log(Log.INFO, TAG, " onNotifyChannelListLogo ");
    }

    /**
     * @brief  Function to get the listener object.
     * @return ISiriusxmServiceCallback : Siriusxm service listener.
     */
    public ISiriusxmServiceCallback getSiriusxmServiceListener() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return this;
    }

    /**
     * @brief This method is called to notify support contact number.
     * @param value : String value returned from the service.
     */
    @Override
    public void onNotifyContactPhoneNumber(String value) {
        TraceLog.entryLog();
        Message message = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CONTACT_PHONE_NUMBER, value);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CONTACT_PHONE_NUMBER);
        mServiceEventHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method will notify receiving notification.
     * @param  userMessageInfo : Instance of UserMessageInfo.
     * @throws RemoteException : Remote exception.
     */
    @Override
    public void onNotifyUserMessageNotification(UserMessageInfo userMessageInfo) throws RemoteException {
        TraceLog.entryLog();
        Message message = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_NOTIFICATION, userMessageInfo);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_NOTIFICATION);
        mServiceEventHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method will receive all notification event.
     * @param  allNotificationStatus : The notification are enabled or not.
     * @throws RemoteException : Remote exception.
     */
    @Override
    public void onNotifyAllNotificationStatus(boolean allNotificationStatus) throws RemoteException {
        TraceLog.entryLog();
        Message message = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_ALL_NOTIFICATIONS, allNotificationStatus);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_ALL_NOTIFICATIONS);
        mServiceEventHandler.sendMessage(message);
        TraceLog.log(Log.INFO, TAG, "onNotifyAllNotificationStatus is :" + allNotificationStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method will receive all  artist and song notification event.
     * @param  areArtistSongAlertsEnabled : The notification are enabled or not.
     * @throws RemoteException : Remote exception.
     */
    @Override
    public void onNotifyAllArtistSongAlertStatus(boolean areArtistSongAlertsEnabled) throws RemoteException {
        TraceLog.entryLog();
        Message message = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_ARTIST_NOTIFICATION_STATUS, areArtistSongAlertsEnabled);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_ARTIST_NOTIFICATION_STATUS);
        mServiceEventHandler.sendMessage(message);
        TraceLog.log(Log.INFO, TAG, "onNotifyAllArtistSongAlertStatus is :" + areArtistSongAlertsEnabled);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method will receive all sports notification event.
     * @param  sportAlertsEnabled : The notification are enabled or not.
     * @throws RemoteException : Remote exception.
     */
    @Override
    public void onNotifyAllSportsTeamAlertStatus(boolean sportAlertsEnabled) throws RemoteException {
        TraceLog.entryLog();
        Message message = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SPORTS_NOTIFICATION_STATUS, sportAlertsEnabled);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_SPORTS_NOTIFICATION_STATUS);
        mServiceEventHandler.sendMessage(message);
        TraceLog.log(Log.INFO, TAG, "onNotifyAllSportsTeamAlertStatus is :" + sportAlertsEnabled);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method will receive all sports notification event.
     * @param  siriusxmPresetInfos : Siriusxm preset list.
     * @throws RemoteException : Remote exception.
     */
    @Override
    public void onNotifySiriusxmPresetList(List<SiriusxmPresetInfo> siriusxmPresetInfos) throws RemoteException {
        TraceLog.entryLog();
        Message message = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_PRESET_LIST, siriusxmPresetInfos);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_PRESET_LIST);
        mServiceEventHandler.sendMessage(message);
        TraceLog.log(Log.INFO, TAG, "onNotifySiriusxmPresetList" + siriusxmPresetInfos);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method will receive all sports notification event.
     * @param  siriusxmPresetInfos : Siriusxm preset.
     * @throws RemoteException : Remote exception.
     */
    @Override
    public void onNotifyPresetGameEventInfo(SiriusxmPresetInfo siriusxmPresetInfos) throws RemoteException {
        TraceLog.entryLog();
        Message message = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_GAME_EVENT_INFO, siriusxmPresetInfos);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_PRESET_GAME_EVENT_INFO);
        mServiceEventHandler.sendMessage(message);
        TraceLog.log(Log.INFO, TAG, "onNotifyPresetGameEventInfo :" + siriusxmPresetInfos);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method will receive all sports notification event.
     * @param  error : tune failed error.
     * @throws RemoteException : Remote exception.
     */
    @Override
    public void onNotifyPresetTuneFailed(int error) throws RemoteException {
        TraceLog.log(Log.INFO, TAG, " onNotifyPresetTuneFailed Error : " + error);
    }


    /**
     * @brief This method will notify profile create/ switch state change.
     * @param profileSwitchStatus : Flag indicating create/switch. 1-create, 2- switch.
     * @param apiResult : Stores API call result.
     */
    @Override
    public void onNotifyProfileCreateOrSwitch(int profileSwitchStatus, int apiResult) throws RemoteException {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler
                .obtainMessage(MediaConstants.ServiceEvent.AIDL_NOTIFY_PROFILE_SWITCH, profileSwitchStatus);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_PROFILE_SWITCH);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, TAG, " onNotifyProfileCreateOrSwitch ");
    }

    /**
     * @brief This method will notify profile delete state change.
     * @param profileDeleteStatus : Profile is deleted or not.
     */
    @Override
    public void onNotifyProfileDelete(int profileDeleteStatus) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, TAG, " onNotifyProfileDelete ");
    }

    /**
     * @brief This method will notify subscription status change.
     * @param subscriptionStatus : Subscription status change.
     *                             SubscriptionStatus[Error, Subscribed, NotSubscribed].
     */
    @Override
    public void onNotifySubscriptionStatusChange(int subscriptionStatus) throws RemoteException {
        TraceLog.entryLog();
        Message message = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SUBSCRIPTION_STATUS_CHANGE, subscriptionStatus);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_SUBSCRIPTION_STATUS_CHANGE);
        mServiceEventHandler.sendMessage(message);
        TraceLog.log(Log.INFO, TAG, "onNotifySubscriptionStatusChange value: " + subscriptionStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to notify the live progress update for now playing screen.
     * @param liveProgress : Object for live progress now playing update details.
     */
    @Override
    public void onNotifyLiveProgressChange(LiveProgress liveProgress) throws RemoteException {
        TraceLog.entryLog();
        Message message = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_LIVE_PROGRESS_CHANGE, liveProgress);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_LIVE_PROGRESS_CHANGE);
        mServiceEventHandler.sendMessage(message);
        TraceLog.log(Log.INFO, TAG, "onNotifyLiveProgressChange :" + liveProgress);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to notify direct tune when metadata of selected channel changes.
     * @param metaData : Metadata information.
     */
    @Override
    public void onNotifyDirectTuneLiveMetaData(MetaData metaData) throws RemoteException {
        TraceLog.entryLog();
        Message message = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_DIRECT_TUNE_LIVE_METADATA, metaData);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_DIRECT_TUNE_LIVE_METADATA);
        mServiceEventHandler.sendMessage(message);
        TraceLog.log(Log.INFO, TAG, "onNotifyDirectTuneLiveMetaData :" + metaData);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to notify Live sports channel changes.
     */
    @Override
    public void notifyLiveSportsUpdate() throws RemoteException {
        TraceLog.entryLog();
        Message message = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_LIVE_SPORTS_CHANGE);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_LIVE_SPORTS_CHANGE);
        mServiceEventHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to notify Logo update event.
     * @param logoItemType : The type of logo currently updated.
     */
    @Override
    public void onNotifyLogoUpdateEvent(int logoItemType) throws RemoteException {
        TraceLog.entryLog();
        Message message = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_LOGO_CHANGE, logoItemType);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_LOGO_CHANGE);
        mServiceEventHandler.sendMessage(message);
        TraceLog.log(Log.INFO, TAG, "onNotifyLogoUpdateEvent :" + logoItemType);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to notify to set lowest preset index
     *         in widget after Tune scroll (Hardkey).
     */
    @Override
    public void onNotifyUpdateLowestIndexPreset() {
        TraceLog.entryLog();
        Message message = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_UPDATE_LOWEST_PRESET);
        mServiceEventHandler.sendMessage(message);
        TraceLog.log(Log.INFO, TAG, "onNotifyUpdateLowestIndexPreset :");
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is to notify sports team alert status
     * @param  position          : Selected team list position.
     * @param  alertStatus       : Alert status whether enabled/disabled.
     * @throws RemoteException  : Remote Exception.
     */
    @Override
    public void onNotifySportsTeamAlertStatus(int position, int alertStatus) throws RemoteException {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt(SiriusXmConstants.BUNDLE_SXM_SPORTS_TEAM_POSITION, position);
        bundle.putInt(SiriusXmConstants.BUNDLE_SXM_SPORTS_TEAM_ALERT_STATUS, alertStatus);
        Message message = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_NOTIFY_SPORTS_TEAM_STATUS, bundle);
        mServiceEventHandler.sendMessage(message);
        TraceLog.log(Log.INFO, TAG, "Notify status position: " + position
                + "alertStatus: " + alertStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is to notify live sports event contextual banner list change.
     * @param  channelInfoArrayList : Live sports channel list with contextual banner.
     * @throws RemoteException      : Remote Exception.
     */
    @Override
    public void notifySportsBannerEvent(List<ChannelInfo> channelInfoArrayList) throws RemoteException {
        Message message = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SPORTS_BANNER_LIST, channelInfoArrayList);
        mServiceEventHandler.removeMessages(MediaConstants.ServiceEvent.AIDL_NOTIFY_SPORTS_BANNER_LIST);
        mServiceEventHandler.sendMessage(message);
        TraceLog.log(Log.INFO, TAG, "notifySportsBannerEvent :");
    }

    /**
     * @brief  This method is used to notify the user message change event.
     * @param  removedInboxMessageList : removed inbox message list.
     * @throws RemoteException         : Remote Exception.
     */
    @Override
    public void notifyUserInboxMessageChangeEvent(List<String> removedInboxMessageList) throws RemoteException {
        Message message = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_USER_INBOX_MESSAGE_CHANGE_EVENT, removedInboxMessageList);
        mServiceEventHandler.sendMessage(message);
        TraceLog.log(Log.INFO, TAG, "notifyUserInboxMessageChangeEvent :");
    }

    /**
     *  @brief  This method is used to notify all inbox messages.
     *  @param  userMessageInfoList : User message list.
     *  @throws RemoteException     : Remote Exception.
     */
    @Override
    public void notifyAllInboxMessages(List<UserMessageInfo> userMessageInfoList) throws RemoteException {
        Message message = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_ALL_INBOX_MESSAGES, userMessageInfoList);
        mServiceEventHandler.sendMessage(message);
        TraceLog.log(Log.INFO, TAG, "notifyAllInboxMessages :");
    }

    /**
     * @brief  Method used to notify play head controls.
     * @param  playHeadControl : Object containing play head control data.
     * @throws RemoteException : Remote Exception.
     */
    @Override
    public void notifyPlayHeadControl(PlayHeadControl playHeadControl) throws RemoteException {
        Message message = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_PLAY_HEAD_CONTROL, playHeadControl);
        mServiceEventHandler.sendMessage(message);
        TraceLog.log(Log.INFO, TAG, "notifyPlayHeadControl :");
    }

    /**
     * @brief This method is used to notify ivsm audio play complete event.
     */
    @Override
    public void onNotifyIvsmAudioPlayCompleteEvent() throws RemoteException {
        TraceLog.entryLog();
        Message message = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_IVSM_AUDIO_PLAY_COMPLETE);
        mServiceEventHandler.sendMessage(message);
        TraceLog.log(Log.INFO, TAG, "onNotifyIvsmAudioPlayCompleteEvent");
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to handle the vehicle power service on app stop.
     * @throws RemoteException : Remote Exception.
     */
    @Override
    public void notifyVehiclePowerServiceOnAppStop() throws RemoteException {
        TraceLog.entryLog();
        Message message = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_VEHICLE_POWER_SERVICE_ON_APP_STOP);
        mServiceEventHandler.sendMessage(message);
        TraceLog.log(Log.INFO, TAG, "notifyVehiclePowerServiceOnAppStop");
        TraceLog.exitLog();
    }

    /**
     * @brief This method will notify the related list API error.
     */
    @Override
    public void onNotifyRelatedListError() throws RemoteException {
        TraceLog.entryLog();
        Message message = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_RELATED_LIST_API_ERROR);
        mServiceEventHandler.sendMessage(message);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to notify Emma fault event.
     * @param faultEventType : Fault Event Type.
     */
    @Override
    public void onNotifyFaultEvent(int faultEventType) throws RemoteException {
        Message message = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_FAULT_EVENT, faultEventType);
        TraceLog.log(Log.INFO, TAG, "onNotifyFaultEvent: " + faultEventType);
        mServiceEventHandler.sendMessage(message);
    }

    /**
     * @brief This method is to show keysense popup in radio
     * @param keySenseStatus : Keysense status.
     */
    @Override
    public void onNotifySiriusKeySensePopupStatus(int keySenseStatus) throws RemoteException {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_KEY_SENSE_POPUP_STATUS, keySenseStatus);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.log(Log.INFO, TAG, "onNotifySiriusKeySensePopupStatus");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify tune Started event.
     */
    @Override
    public void onNotifyTuneStartedEvent() {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_STARTED_EVENT);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.log(Log.INFO, TAG, "onNotifyTuneStartedEvent");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the channel number in status bar.
     * @param channelNumber : Channel number to be notified.
     */
    @Override
    public void onNotifyStatusBar(int channelNumber) throws RemoteException {
        TraceLog.entryLog();
        Message msg = mServiceEventHandler.obtainMessage(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_STATUS_BAR_UPDATE, channelNumber);
        mServiceEventHandler.sendMessage(msg);
        TraceLog.log(Log.INFO, TAG, "onNotifyStatusBar");
        TraceLog.exitLog();
    }
}

