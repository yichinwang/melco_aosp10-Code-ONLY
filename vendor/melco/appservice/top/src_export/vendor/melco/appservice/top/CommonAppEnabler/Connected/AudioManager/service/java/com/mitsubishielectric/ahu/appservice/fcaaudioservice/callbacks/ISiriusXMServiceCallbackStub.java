/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaaudioservice.callbacks;

import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.BrowseChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfoList;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryLogoResponse;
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
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmChannelContent;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsLogoResponse;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.UserMessageInfo;

import java.util.List;

/**
 * The main purpuse of this class is to get rid of unused notifications and provide
 * some default implementation of them.
 * Other components (i.e. Adapters) should override only needed notifications.
 */
public class ISiriusXMServiceCallbackStub extends ISiriusxmServiceCallback.Stub {

    @Override
    public void onNotifyPlayState(int playState) { }

    @Override
    public void onNotifyTimeShift(int timeShift) { }

    @Override
    public void onNotifyChannelList() { }

    @Override
    public void onNotifyChannelListChangeEvent() { }

    @Override
    public void onNotifyChannelListLogo(String channelLogoPath, int id) { }

    @Override
    public void onNotifyChannelChange(ChannelInfo channelInfo) { }

    @Override
    public void onNotifyMetaDataChange(MetadataInfo metaDatainfo) { }

    @Override
    public void notifyWaveBandChange(int band) { }

    @Override
    public void onNotifyServiceState(int state) { }

    @Override
    public void notifySuperCategoryList(CategoryInfoList superCategoryInfoList) { }

    @Override
    public void notifyCategoryList(CategoryInfoList categoryInfoList)  { }

    @Override
    public void notifyFilteredChannelList(BrowseChannelInfo filteredChannelInfoList) { }

    @Override
    public void notifyLiveSportsList(List<MetadataInfo> metadataInfoList) { }

    @Override
    public void notifyForYouList(List<ForYouInfo> forYouInfo) { }

    @Override
    public void onNotifyTuneRequestEvent(int status, boolean isNeriticTuning) { }

    @Override
    public void onNotifyAudioAvailable(int availability, boolean isAudioTimeOut) { }

    @Override
    public void onNotifyRelatedChannelList(List<ChannelInfo> channelInfoList) { }

    @Override
    public void onNotifyImageUpdateState(DownloadingImageStatus imageUpdateResponse) { }

    @Override
    public void onNotifyFamilySafeValue(boolean value) { }

    @Override
    public void onNotifyTuneStartValue(boolean value) { }

    @Override
    public void onNotifyContactPhoneNumber(String value) { }

    @Override
    public void onNotifyCurrentSportsTeamDetails(NowPlayingSportsTeamAlertInfo sportAlertInfo) { }

    @Override
    public void onNotifyFavouriteSportsTeamList(List<SportsTeamAlertInfo> list) { }

    @Override
    public void onNotifySportsTeamListForLeague(int leagueId, List<SportsTeamAlertInfo> list) { }

    @Override
    public void onNotifySportsLeagueList(List<LeagueInfo> list) { }

    @Override
    public void onNotifyUserMessageNotification(UserMessageInfo userMessageInfo) { }

    @Override
    public void onNotifyScreenNavigationEvent(String screenName, String param) { }

    @Override
    public void onNotifyAllNotificationStatus(boolean allNotificationStatus) { }

    @Override
    public void onNotifyAllArtistSongAlertStatus(boolean areArtistSongAlertsEnabled) { }

    @Override
    public void onNotifyAllSportsTeamAlertStatus(boolean sportAlertsEnabled) { }

    @Override
    public void onNotifySignalStateChangeEvent(boolean signalAvailability) { }

    @Override
    public void onPresetChanged(int index, SiriusxmPresetInfo presetInfo) { }

    @Override
    public void onPresetAccountSxmChanged(int index, SiriusxmPresetInfo presetInfo) { }

    @Override
    public void onNotifySiriusxmPresetList(List<SiriusxmPresetInfo> siriusxmPresetInfos) { }

    @Override
    public void onNotifyPresetGameEventInfo(SiriusxmPresetInfo siriusxmPresetInfos) { }

    @Override
    public void onNotifyPresetTuneFailed(int Error) { }

    @Override
    public void onNotifyChannelNotAvailable() { }

    @Override
    public void notifyAntennaStateChangeEvent(boolean isAntennaAvailable) { }

    @Override
    public void notifySupportWebAddress(String webAddress) { }

    @Override
    public void notifyCallStatusChanged(boolean callActive) { }

    @Override
    public void notifyProfileStatusChanged(boolean status) { }

    @Override
    public void onNotifyProfileCreateOrSwitch(int profileSwitchStatus, int apiResult) { }

    @Override
    public void onNotifyProfileDelete(int profileDeleteStatus) { }

    @Override
    public void onNotifySubscriptionStatusChange(int subscriptionStatus) { }

    @Override
    public void onNotifyLiveProgressChange(LiveProgress liveProgress) { }

    @Override
    public void onNotifyDirectTuneLiveMetaData(MetaData metaData) { }

    @Override
    public void notifyLiveSportsUpdate() { }

    @Override
    public void onNotifyLogoUpdateEvent(int logoItemType) { }

    @Override
    public void onNotifyUpdateLowestIndexPreset() { }

    @Override
    public void onNotifySportsTeamAlertStatus(int position, int alertStatus) { }

    @Override
    public void notifySportsBannerEvent(List<ChannelInfo> channelInfoArrayList) { }

    @Override
    public void notifyUserInboxMessageChangeEvent(List<String> removedInboxMessageList) { }

    @Override
    public void notifyAllInboxMessages(List<UserMessageInfo> userMessageInfoList) { }

    @Override
    public void notifyPlayHeadControl(PlayHeadControl playHeadControl) { }

    @Override
    public void onNotifyIvsmAudioPlayCompleteEvent() { }

    @Override
    public void notifyVehiclePowerServiceOnAppStop() { }

    @Override
    public void onNotifyRelatedListError() { }

    @Override
    public void onNotifyFaultEvent(int faultEventType) { }

    @Override
    public void onNotifySiriusKeySensePopupStatus(int keySenseStatus) { }

    @Override
    public void onNotifyTuneStartedEvent() { }

    @Override
    public void onNotifyStatusBar(int channelNumber) { }
}
