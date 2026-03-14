/**
 * @file        SiriusxmEventListenerTest.java
 * @brief       This file contains test implementation of SiriusxmEventListener class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Abdul Azeez H
 */
package com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm;

import static org.powermock.api.mockito.PowerMockito.when;

import android.os.Bundle;
import android.os.Message;
import android.os.Parcelable;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.TestUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventHandler;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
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

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;

@RunWith(PowerMockRunner.class)
@PrepareForTest({SiriusxmEventListener.class})
public class SiriusxmEventListenerTest {

    /**
     * Variable to store object of SiriusxmHmiServiceInterface.
     */
    @InjectMocks
    SiriusxmEventListener mSiriusxmEventListener;

    /**
     * Variable to store object of ChannelInfo.
     */
    @Mock
    ChannelInfo channelInfo;

    /**
     * Variable to store object of ServiceEventHandler.
     */
    @Mock
    ServiceEventHandler mServiceHandler;

    /**
     * Variable to store object of MetadataInfo.
     */
    @Mock
    MetadataInfo metaDataInfo;

    /**
     * Variable to store object of CategoryInfoList.
     */
    @Mock
    CategoryInfoList superCategoryInfoList;

    /**
     * Variable to store object of BrowseChannelInfo.
     */
    @Mock
    BrowseChannelInfo filteredChannelInfoList;

    /**
     * Variable to store object of List<MetadataInfo>.
     */
    @Mock
    List<MetadataInfo> metadataInfoList;

    /**
     * Variable to store object of List<ForYouInfo>.
     */
    @Mock
    List<ForYouInfo> forYouInfo;

    /**
     * Variable to store object of List<ChannelInfo>.
     */
    @Mock
    List<ChannelInfo> channelInfoList;

    /**
     * Variable to store object of DownloadingImageStatus.
     */
    @Mock
    DownloadingImageStatus imageUpdateResponse;

    /**
     * Variable to store object of SiriusxmPresetInfo.
     */
    @Mock
    SiriusxmPresetInfo presetInfo;

    /**
     * Variable to store string object of webAddress.
     */
    @Mock
    String webAddress;

    /**
     * Variable to store object of NowPlayingSportsTeamAlertInfo.
     */
    @Mock
    NowPlayingSportsTeamAlertInfo nowPlayingSportsTeamAlertInfo;

    /**
     * Variable to store string object of screenName.
     */
    @Mock
    String screenName;

    /**
     * Variable to store string object of param.
     */
    @Mock
    String param;

    /**
     * Variable to store object of List<SportsTeamAlertInfo>.
     */
    @Mock
    List<SportsTeamAlertInfo> list;

    /**
     * Variable to store object of List<LeagueInfo>.
     */
    @Mock
    List<LeagueInfo> leagueInfoList;

    /**
     * Variable to store string object of channelLogoPath.
     */
    @Mock
    String channelLogoPath;

    /**
     * Variable to store string object of value.
     */
    @Mock
    String value;

    /**
     * Variable to store object of UserMessageInfo.
     */
    @Mock
    UserMessageInfo userMessageInfo;

    /**
     * Variable to store object of List<SiriusxmPresetInfo>.
     */
    @Mock
    List<SiriusxmPresetInfo> siriusxmPresetInfos;

    /**
     * Variable to store object of SiriusxmPresetInfo.
     */
    @Mock
    SiriusxmPresetInfo mSiriusxmPresetInfos;

    /**
     * Variable to store object of LiveProgress.
     */
    @Mock
    LiveProgress liveProgress;

    /**
     * Variable to store object of MetaData.
     */
    @Mock
    MetaData metaData;

    /**
     * Variable to store object of List<String>.
     */
    @Mock
    List<String> removedInboxMessageList;

    /**
     * Variable to store object of SiriusxmHmiServiceInterface.
     */
    @Mock
    List<UserMessageInfo> userMessageInfoList;

    /**
     * Variable to store object of PlayHeadControl.
     */
    @Mock
    PlayHeadControl playHeadControl;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        TestUtils.setFieldValue("mServiceEventHandler",mSiriusxmEventListener,mServiceHandler);
    }

    /**
     * @brief Method to test onNotifyChannelChange().
     */
    @Test
    public void test_onNotifyChannelChange() throws Exception{
        mSiriusxmEventListener.onNotifyChannelChange(channelInfo);
    }

    /**
     * @brief Method to test onNotifyMetaDataChange().
     */
    @Test
    public void test_onNotifyMetaDataChange() throws Exception{
        mSiriusxmEventListener.onNotifyMetaDataChange(metaDataInfo);
    }

    /**
     * @brief Method to test notifyWaveBandChange().
     */
    @Test
    public void test_notifyWaveBandChange() throws Exception{
        mSiriusxmEventListener.notifyWaveBandChange(1);
    }

    /**
     * @brief Method to test onNotifyServiceState().
     */
    @Test
    public void test_onNotifyServiceState() throws Exception{
        mSiriusxmEventListener.onNotifyServiceState(1);
    }

    /**
     * @brief Method to test notifySuperCategoryList().
     */
    @Test
    public void test_notifySuperCategoryList() throws Exception{
        mSiriusxmEventListener.notifySuperCategoryList(superCategoryInfoList);
    }

    /**
     * @brief Method to test notifyCategoryList().
     */
    @Test
    public void test_notifyCategoryList() throws Exception{
        mSiriusxmEventListener.notifyCategoryList(superCategoryInfoList);
    }

    /**
     * @brief Method to test notifyFilteredChannelList().
     */
    @Test
    public void test_notifyFilteredChannelList() throws Exception{
        mSiriusxmEventListener.notifyFilteredChannelList(filteredChannelInfoList);
    }

    /**
     * @brief Method to test notifyLiveSportsList().
     */
    @Test
    public void test_notifyLiveSportsList() throws Exception{
        mSiriusxmEventListener.notifyLiveSportsList(metadataInfoList);
    }

    /**
     * @brief Method to test notifyForYouList().
     */
    @Test
    public void test_notifyForYouList() throws Exception{
        mSiriusxmEventListener.notifyForYouList(forYouInfo);
    }

    /**
     * @brief Method to test onNotifyTuneRequestEvent().
     */
    @Test
    public void test_onNotifyTuneRequestEvent() throws Exception{
        mSiriusxmEventListener.onNotifyTuneRequestEvent(1,true);
    }

    /**
     * @brief Method to test onNotifyAudioAvailable().
     */
    @Test
    public void test_onNotifyAudioAvailable() throws Exception{
        mSiriusxmEventListener.onNotifyAudioAvailable(1,true);
    }

    /**
     * @brief Method to test onNotifyRelatedChannelList().
     */
    @Test
    public void test_onNotifyRelatedChannelList() throws Exception{
        mSiriusxmEventListener.onNotifyRelatedChannelList(channelInfoList);
    }

    /**
     * @brief Method to test onNotifyImageUpdateState().
     */
    @Test
    public void test_onNotifyImageUpdateState() throws Exception{
        mSiriusxmEventListener.onNotifyImageUpdateState(imageUpdateResponse);
    }

    /**
     * @brief Method to test onNotifyFamilySafeValue().
     */
    @Test
    public void test_onNotifyFamilySafeValue() throws Exception{
        mSiriusxmEventListener.onNotifyFamilySafeValue(true);
    }

    /**
     * @brief Method to test onNotifyTuneStartValue().
     */
    @Test
    public void test_onNotifyTuneStartValue() throws Exception{
        mSiriusxmEventListener.onNotifyTuneStartValue(true);
    }

    /**
     * @brief Method to test onNotifySignalStateChangeEvent().
     */
    @Test
    public void test_onNotifySignalStateChangeEvent() throws Exception{
        mSiriusxmEventListener.onNotifySignalStateChangeEvent(true);
    }

    /**
     * @brief Method to test onPresetChanged().
     */
    @Test
    public void test_onPresetChanged() throws Exception{
        mSiriusxmEventListener.onPresetChanged(1,presetInfo);
    }

    /**
     * @brief Method to test onPresetAccountSxmChanged().
     */
    @Test
    public void test_onPresetAccountSxmChanged() throws Exception{
        mSiriusxmEventListener.onPresetAccountSxmChanged(1,presetInfo);
    }

    /**
     * @brief Method to test notifyAntennaStateChangeEvent().
     */
    @Test
    public void test_notifyAntennaStateChangeEvent() throws Exception{
        mSiriusxmEventListener.notifyAntennaStateChangeEvent(true);
    }

    /**
     * @brief Method to test onNotifyChannelNotAvailable().
     */
    @Test
    public void test_onNotifyChannelNotAvailable() throws Exception{
        mSiriusxmEventListener.onNotifyChannelNotAvailable();
    }

    /**
     * @brief Method to test notifyCallStatusChanged().
     */
    @Test
    public void test_notifyCallStatusChanged() throws Exception{
        mSiriusxmEventListener.notifyCallStatusChanged(true);
    }

    /**
     * @brief Method to test notifyProfileStatusChanged().
     */
    @Test
    public void test_notifyProfileStatusChanged() throws Exception{
        mSiriusxmEventListener.notifyProfileStatusChanged(true);
    }

    /**
     * @brief Method to test notifySupportWebAddress().
     */
    @Test
    public void test_notifySupportWebAddress() throws Exception{
        mSiriusxmEventListener.notifySupportWebAddress(webAddress);
    }

    /**
     * @brief Method to test onNotifyCurrentSportsTeamDetails().
     */
    @Test
    public void test_onNotifyCurrentSportsTeamDetails() throws Exception{
        mSiriusxmEventListener.onNotifyCurrentSportsTeamDetails(nowPlayingSportsTeamAlertInfo);
    }

    /**
     * @brief Method to test onNotifyScreenNavigationEvent().
     */
    @Test
    public void test_onNotifyScreenNavigationEvent() throws Exception{
        mSiriusxmEventListener.onNotifyScreenNavigationEvent(screenName,param);
    }

    /**
     * @brief Method to test onNotifyFavouriteSportsTeamList().
     */
    @Test
    public void test_onNotifyFavouriteSportsTeamList() throws Exception{
        mSiriusxmEventListener.onNotifyFavouriteSportsTeamList(list);
    }

    /**
     * @brief Method to test onNotifySportsLeagueList().
     */
    @Test
    public void test_onNotifySportsLeagueList() throws Exception{
        mSiriusxmEventListener.onNotifySportsLeagueList(leagueInfoList);
    }

    /**
     * @brief Method to test onNotifyPlayState().
     */
    @Test
    public void test_onNotifyPlayState() throws Exception{
        mSiriusxmEventListener.onNotifyPlayState(1);
    }

    /**
     * @brief Method to test onNotifyTimeShift().
     */
    @Test
    public void test_onNotifyTimeShift() throws Exception{
        mSiriusxmEventListener.onNotifyTimeShift(1);
    }

    /**
     * @brief Method to test onNotifyChannelList().
     */
    @Test
    public void test_onNotifyChannelList() throws Exception{
        mSiriusxmEventListener.onNotifyChannelList();
    }

    /**
     * @brief Method to test onNotifyChannelListChangeEvent().
     */
    @Test
    public void test_onNotifyChannelListChangeEvent() throws Exception{
        mSiriusxmEventListener.onNotifyChannelListChangeEvent();
    }

    /**
     * @brief Method to test onNotifyChannelListLogo().
     */
    @Test
    public void test_onNotifyChannelListLogo() throws Exception{
        mSiriusxmEventListener.onNotifyChannelListLogo(channelLogoPath,1);
    }

    /**
     * @brief Method to test getSiriusxmServiceListener().
     */
    @Test
    public void test_getSiriusxmServiceListener() throws Exception{
        mSiriusxmEventListener.getSiriusxmServiceListener();
    }

    /**
     * @brief Method to test onNotifyContactPhoneNumber().
     */
    @Test
    public void test_onNotifyContactPhoneNumber() throws Exception{
        mSiriusxmEventListener.onNotifyContactPhoneNumber(value);
    }

    /**
     * @brief Method to test onNotifyUserMessageNotification().
     */
    @Test
    public void test_onNotifyUserMessageNotification() throws Exception{
        mSiriusxmEventListener.onNotifyUserMessageNotification(userMessageInfo);
    }

    /**
     * @brief Method to test onNotifyAllNotificationStatus().
     */
    @Test
    public void test_onNotifyAllNotificationStatus() throws Exception{
        mSiriusxmEventListener.onNotifyAllNotificationStatus(true);
    }

    /**
     * @brief Method to test onNotifyAllArtistSongAlertStatus().
     */
    @Test
    public void test_onNotifyAllArtistSongAlertStatus() throws Exception{
        mSiriusxmEventListener.onNotifyAllArtistSongAlertStatus(true);
    }

    /**
     * @brief Method to test onNotifyAllSportsTeamAlertStatus().
     */
    @Test
    public void test_onNotifyAllSportsTeamAlertStatus() throws Exception{
        mSiriusxmEventListener.onNotifyAllSportsTeamAlertStatus(true);
    }

    /**
     * @brief Method to test onNotifySiriusxmPresetList().
     */
    @Test
    public void test_onNotifySiriusxmPresetList() throws Exception{
        mSiriusxmEventListener.onNotifySiriusxmPresetList(siriusxmPresetInfos);
    }

    /**
     * @brief Method to test onNotifyPresetGameEventInfo().
     */
    @Test
    public void test_onNotifyPresetGameEventInfo() throws Exception{
        mSiriusxmEventListener.onNotifyPresetGameEventInfo(mSiriusxmPresetInfos);
    }

    /**
     * @brief Method to test onNotifyPresetTuneFailed().
     */
    @Test
    public void test_onNotifyPresetTuneFailed() throws Exception{
        mSiriusxmEventListener.onNotifyPresetTuneFailed(1);
    }

    /**
     * @brief Method to test onNotifyProfileCreateOrSwitch().
     */
    @Test
    public void test_onNotifyProfileCreateOrSwitch() throws Exception{
        mSiriusxmEventListener.onNotifyProfileCreateOrSwitch(1,1);
    }

    /**
     * @brief Method to test onNotifyProfileDelete().
     */
    @Test
    public void test_onNotifyProfileDelete() throws Exception{
        mSiriusxmEventListener.onNotifyProfileDelete(1);
    }

    /**
     * @brief Method to test onNotifySubscriptionStatusChange().
     */
    @Test
    public void test_onNotifySubscriptionStatusChange() throws Exception{
        mSiriusxmEventListener.onNotifySubscriptionStatusChange(1);
    }

    /**
     * @brief Method to test onNotifyLiveProgressChange().
     */
    @Test
    public void test_onNotifyLiveProgressChange() throws Exception{
        mSiriusxmEventListener.onNotifyLiveProgressChange(liveProgress);
    }

    /**
     * @brief Method to test onNotifyDirectTuneLiveMetaData().
     */
    @Test
    public void test_onNotifyDirectTuneLiveMetaData() throws Exception{
        mSiriusxmEventListener.onNotifyDirectTuneLiveMetaData(metaData);
    }

    /**
     * @brief Method to test notifyLiveSportsUpdate().
     */
    @Test
    public void test_notifyLiveSportsUpdate() throws Exception{
        mSiriusxmEventListener.notifyLiveSportsUpdate();
    }

    /**
     * @brief Method to test onNotifyLogoUpdateEvent().
     */
    @Test
    public void test_onNotifyLogoUpdateEvent() throws Exception{
        mSiriusxmEventListener.onNotifyLogoUpdateEvent(1);
    }

    /**
     * @brief Method to test onNotifyUpdateLowestIndexPreset().
     */
    @Test
    public void test_onNotifyUpdateLowestIndexPreset() throws Exception{
        mSiriusxmEventListener.onNotifyUpdateLowestIndexPreset();
    }

    /**
     * @brief Method to test onNotifySportsTeamAlertStatus().
     */
    @Test
    public void test_onNotifySportsTeamAlertStatus() throws Exception{
        mSiriusxmEventListener.onNotifySportsTeamAlertStatus(1,1);
    }

    /**
     * @brief Method to test notifySportsBannerEvent().
     */
    @Test
    public void test_notifySportsBannerEvent() throws Exception{
        mSiriusxmEventListener.notifySportsBannerEvent(channelInfoList);
    }

    /**
     * @brief Method to test notifyUserInboxMessageChangeEvent().
     */
    @Test
    public void test_notifyUserInboxMessageChangeEvent() throws Exception{
        mSiriusxmEventListener.notifyUserInboxMessageChangeEvent(removedInboxMessageList);
    }

    /**
     * @brief Method to test notifyAllInboxMessages().
     */
    @Test
    public void test_notifyAllInboxMessages() throws Exception{
        mSiriusxmEventListener.notifyAllInboxMessages(userMessageInfoList);
    }

    /**
     * @brief Method to test notifyPlayHeadControl().
     */
    @Test
    public void test_notifyPlayHeadControl() throws Exception{
        mSiriusxmEventListener.notifyPlayHeadControl(playHeadControl);
    }

    /**
     * @brief Method to test onNotifyIvsmAudioPlayCompleteEvent().
     */
    @Test
    public void test_onNotifyIvsmAudioPlayCompleteEvent() throws Exception{
        mSiriusxmEventListener.onNotifyIvsmAudioPlayCompleteEvent();
    }

    /**
     * @brief Method to test notifyVehiclePowerServiceOnAppStop().
     */
    @Test
    public void test_notifyVehiclePowerServiceOnAppStop() throws Exception{
        mSiriusxmEventListener.notifyVehiclePowerServiceOnAppStop();
    }

    /**
     * @brief Method to test onNotifyRelatedListError().
     */
    @Test
    public void test_onNotifyRelatedListError() throws Exception{
        mSiriusxmEventListener.onNotifyRelatedListError();
    }

    /**
     * @brief Method to test onNotifyFaultEvent().
     */
    @Test
    public void test_onNotifyFaultEvent() throws Exception{
        mSiriusxmEventListener.onNotifyFaultEvent(1);
    }

    /**
     * @brief Method to test onNotifySiriusKeySensePopupStatus().
     */
    @Test
    public void test_onNotifySiriusKeySensePopupStatus() throws Exception{
        mSiriusxmEventListener.onNotifySiriusKeySensePopupStatus(1);
    }

    /**
     * @brief Method to test onNotifyTuneStartedEvent().
     */
    @Test
    public void test_onNotifyTuneStartedEvent() throws Exception{
        mSiriusxmEventListener.onNotifyTuneStartedEvent();
    }

    /**
     * @brief Method to test onNotifyStatusBar().
     */
    @Test
    public void test_onNotifyStatusBar() throws Exception{
        mSiriusxmEventListener.onNotifyStatusBar(1);
    }

}
