/**
 * @file      ISxmNotifications.java
 * @brief     This is the interface class which contains all the notifications which is
 *            passed to MediaHMI.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Archana
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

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
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.UserMessageInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation for ISourceNotification interface.
 *        Interfaces class for the notifications to Media HMI.
 */
public interface ISxmNotifications {

    /**
     * @brief This method is for notifying the band changes.
     * @param band : Siriusxm band is selected.
     */
    void notifyWaveBandChange(int band);

    /**
     * @brief This method is called for notifying the channel changes to Media HMI.
     * @param channelInfo : Instance of ChannelInfo which contains the channel details.
     */
    void notifyCurrentChannelChange(ChannelInfo channelInfo);

    /**
     * @brief This method is called for notifying the meta data to Media HMI.
     * @param metaInfo : Instance of MetadataInfo which contains the channel metadata.
     */
    void notifyMetaDataChange(MetadataInfo metaInfo);

    /**
     * @brief This method is called for notifying the channel list to Media HMI.
     * @param channelInfoList : List of channels.
     */
    void notifyChannelCompleteList(List<ChannelInfo> channelInfoList);

    /**
     * @brief This method is called for notifying the current playing channel index.
     * @param channelIndex : Channel index.
     */
    void notifyCurrentPlayingChannelIndex(int channelIndex);

    /**
     * @brief This method is called for notifying the play state change.
     * @param playState : int value for play state.
     */
    void notifyPlayState(int playState);

    /**
     * @brief This method is called for notifying the time shift update.
     * @param timeShift : int value for time shift.
     */
    void notifyTimeShift(int timeShift);

    /**
     * @brief This method is called for notifying the channel list is updated.
     */
    void notifyChannelList();

    /**
     * @brief This method is called for notifying the channel list item logo ready.
     * @param absolutePath : String path to the image logo.
     * @param index        : Given index is returned for reference.
     */
    void notifyChannelListLogo(String absolutePath, int index);

    /**
     * @brief This method is called for notifying the live sports list.
     * @param metadataInfoList : The list containg live sports details.
     */
    void notifyLiveSportsList(List<MetadataInfo> metadataInfoList);

    /**
     * @brief This method is called for notifying service state change event.
     * @param state : The state of the service.
     */
    void notifyServiceState(int state);

    /**
     * @brief This method is called for notifying super category list.
     * @param superCategoryInfoList : The object containing super category info..
     */
    void notifySuperCategoryList(CategoryInfoList superCategoryInfoList);

    /**
     * @brief This method is called for notifying category list.
     * @param categoryInfoList : The object containing category info.
     */
    void notifyCategoryList(CategoryInfoList categoryInfoList);

    /**
     * @brief This method is called for notifying category list.
     * @param filteredChannelInfoList : The object containing category info.
     */
    void notifyFilteredChannelList(BrowseChannelInfo filteredChannelInfoList);

    /**
     * @brief This method is called for notifying for you list.
     * @param forYouInfoList : The list contains ForYouInfo objects.
     */
    void notifyForYouList(List<ForYouInfo> forYouInfoList);

    /**
     * @brief  This method will notify the signal strength.
     * @param  state : The signal strength.
     */
    void onNotifySignalStrength(int state);

    /**
     * @brief This method will notify tune request event.
     * @param status : The status success or failure.
     * @param isNeriticTuning : Status of neritic link tuning or not.
     */
    void onNotifyTuneRequestEvent(int status, boolean isNeriticTuning);

    /**
     * @brief This method will notify the audio is available or not.
     * @param availability : Audio is available or not.
     * @param isAudioTimeOut : Boolean to indicate the audio time out.
     */
    void onNotifyAudioAvailable(int availability, boolean isAudioTimeOut);

    /**
     * @brief This method will notify related channel list.
     * @param list : ArrayList of related channel info objects.
     */
    void notifyRelatedChannelList(ArrayList<ChannelInfo> list);

    /**
     * @brief This method is called for notifying image mState update.
     * @param imageUpdateResponse : The object containing the image category and mState..
     */
    void notifyImageUpdateState(DownloadingImageStatus imageUpdateResponse);

    /**
     * @brief This method is called for notifying image block explicit update.
     * @param value : The object containing the current block explicit value.
     */
    void onNotifyFamilySafeValue(boolean value);

    /**
     * @brief This method is called for notifying tune start update.
     * @param value : The object containing the current tune start value.
     */
    void onNotifyTuneStartValue(boolean value);

    /**
     * @brief  This method is called to notify support contact number.
     */
    void notifyContactPhoneNumber(String contactPhoneNumber);

    /**
     * @brief This method is called for notifying channel list update.
     */
    void notifyChannelListChangeEvent();

    /**
     * @brief This method is called for notifying current sports alert info.
     * @param nowPlayingSportsTeamAlertInfo : The object containing current sports alert info.
     */
    void notifyCurrentSportsAlertInfo(NowPlayingSportsTeamAlertInfo nowPlayingSportsTeamAlertInfo);

    /**
     * @brief This method is called for notifying current user favourite sports team list.
     * @param list : The list containing favourite sports teams.
     */
    void notifySportsTeamAlertList(ArrayList<SportsTeamAlertInfo> list);

    /**
     * @brief This method is called for notifying sports league list.
     * @param list : The list containing league.
     */
    void notifySportsLeagueList(ArrayList<LeagueInfo> list);

    /**
     * @brief This method is called for notifying sports team under league.
     * @param list : The list containing sports teams.
     */
    void notifySportsTeamListForLeague(int leagueId, ArrayList<SportsTeamAlertInfo> list);

    /**
     * @brief This method is used to notify user message notification event.
     * @param userMessageInfo : The used notification pojo class.
     */
    void notifyUserMessageNotification(UserMessageInfo userMessageInfo);

    /**
     * @brief This method is used to notify screen navigation event.
     * @param screenName : The screen name to be navigated.
     * @param param : The param if any.
     */
    void notifyScreenNavigationEvent(String screenName, String param);

    /**
     * @brief This method is used to notify allNotification status.
     * @param allNotificationEnabled : The notification are enabled or not.
     */
    void notifyAllNotificationStatus(boolean allNotificationEnabled);

    /**
     * @brief This method is used to notify allNotification status.
     * @param areArtistSongAlertsEnabled : The notification are enabled or not.
     */
    void notifyAllArtistSongAlertStatus(boolean areArtistSongAlertsEnabled);

    /**
     * @brief This method is used to notify allNotification status.
     * @param sportAlertsEnabled : The notification are enabled or not.
     */
    void notifyAllSportsTeamAlertStatus(boolean sportAlertsEnabled);

    /**
     * @brief This method will notify signal state change.
     * @param signalAvailable : Signal available or not.
     */
    void notifySignalStateChangeEvent(boolean signalAvailable);

    /**
     * @brief This callback is notified when preset information is updated.
     * @param index : updated Preset number.
     * @param presetInfo : Preset information.
     */
    void onPresetChanged(int index, SiriusxmPresetInfo presetInfo);

    /**
     * @brief This callback is notified when preset account information is updated.
     * @param index : updated Preset number.
     * @param presetInfo : Preset information.
     */
    void onPresetAccountSxmChanged(int index, SiriusxmPresetInfo presetInfo);

    /**
     * @brief This method is used to notify sirius xm preset list.
     * @param siriusxmPresetInfos : List of preset info.
     */
    void notifySiriusxmPresetList(ArrayList<SiriusxmPresetInfo> siriusxmPresetInfos);

    /**
     * @brief This method is used to notify game event info.
     * @param siriusxmPresetInfo : The game event info.
     */
    void notifyPresetGameEventInfo(SiriusxmPresetInfo siriusxmPresetInfo);

    /**
     * @brief This method is used to notify tune failed.
     * @param error : The error code.
     */
    void onNotifyPresetTuneFailed(int error);


    /**
     * @brief This callback is notified when channel is not available.
     */
    void onNotifyChannelNotAvailable();

    /**
     * @brief This method will notify antenna state change.
     * @param isAntennaAvailable : Antenna available or not.
     */
    void notifyAntennaStateChangeEvent(boolean isAntennaAvailable);

    /**
     * @brief call status notification
     * @param callActive : True if call is active.
     */
    void notifyCallStatusChanged(boolean callActive);

    /**
     * @brief Notify Profile status changed.
     * @param status : true if connected & false if disconnected.
     */
    void notifyProfileStatusChanged(boolean status);

    /**
     * @brief This callback is notified when user profile is switched or created.
     * @param profileSwitchStatus Flag indicating create/switch. 0- create, 1- switch.
     * @param apiResult : Stores API call result.
     */
    void notifyProfileSwitchOrCreate(int profileSwitchStatus, int apiResult);

    /**
     * @brief This callback is notified when user profile is deleted.
     * @param profileDeleteStatus API status after profile deletion.
     */
    void notifyProfileDelete(int profileDeleteStatus);

    /**
     * @brief This method is called to notify support web address.
     * @param webAddress : Customer care web address.
     */
    void notifySupportWebAddress(String webAddress);

    /**
     * @brief This method is used to notify subscription status.
     * @param status : Subscription status SubscriptionStatus[Error, Subscribed, NotSubscribed].
     */
    void notifySubscriptionStatus(int status);

    /**
     * @brief This method is used to notify the live progress update for now playing screen.
     * @param liveProgress : object for live progress now playing update details.
     */
    void notifyLiveProgressChange(LiveProgress liveProgress);

    /**
     * @brief This method is called to notify meta data change for direct tune.
     * @param metaData : Live meta data content for direct tune.
     */
    void notifyDirectTuneLiveMetaData(MetaData metaData);

    /**
     * @brief This method is called to notify Live sports update.
     */
    void notifyLiveSportsUpdate();

    /**
     * @brief This method is called to notify Logo update event.
     * @param logoItemType : The type of logo currently updated.
     */
    void onNotifyLogoUpdateEvent(int logoItemType);

    /**
     * @brief This method is called to notify to set lowest preset index
     *         in widget after Tune scroll (Hardkey).
     */
    void onNotifyUpdateLowestIndexPreset();

    /**
     * @brief This method is called for notifying current user favourite sports team alert status.
     * @param listPosition : Selected team item position.
     * @param isEnabled    : Flag to check if alert status API is success or failure.
     */
    void onNotifySportsTeamAlertStatus(int listPosition, int isEnabled);

    /**
     * @brief  This method is to notify sports event contextual banner list change.
     * @param  channelInfoArrayList : Channel list with updated contextual banner.
     */
    void notifySportsBannerEvent(ArrayList<ChannelInfo> channelInfoArrayList);

    /**
     * @brief This method is used to notify the user message change event.
     * @param removedInboxMessageList : Removed inbox message list.
     */
    void notifyUserInboxMessageChangeEvent(List<String> removedInboxMessageList);

    /**
     * @brief This method is used to notify all inbox messages.
     * @param userMessageInfoList : User message list.
     */
    void notifyAllInboxMessages(List<UserMessageInfo> userMessageInfoList);

    /**
     * @brief Method used to notify play head controls.
     * @param playHeadControl : Object containing play head control data.
     */
    void notifyPlayHeadControls(PlayHeadControl playHeadControl);

    /**
     * @brief This method is called to handle the ivsm audio play complete event.
     */
    void onNotifyIvsmAudioPlayCompleteEvent();

    /**
     * @brief This method is called to handle the vehicle power service on app stop.
     */
    void notifyVehiclePowerServiceOnAppStop();

    /**
     * @brief This method is to notify when getRelatedRecommendationAsync API is Error.
     */
    void notifyRelatedListError();

    /**
     * @brief This method is to notify Emma fault event.
     * @param faultEventType : Fault Event Type.
     */
    void onNotifyFaultEvent(int faultEventType);

    /**
     * @brief This method is to show keysense popup in SiriusXm
     * @param keySenseStatus : Keysense status.
     */
    void notifyKeySensePopupStatus(int keySenseStatus);

    /**
     * @brief Method to notify tune Started event.
     */
    void notifyTuneStartedEvent();

    /**
     * @brief Method to update the channel number in status bar.
     * @param channelNumber : Channel number to be notified.
     */
    void notifyStatusBar(long channelNumber);
}
