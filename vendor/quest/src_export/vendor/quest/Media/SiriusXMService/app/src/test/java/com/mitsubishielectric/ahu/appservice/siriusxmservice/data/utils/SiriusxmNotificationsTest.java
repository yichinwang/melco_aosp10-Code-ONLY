/*
 * @file      SiriusxmNotificationsTest.java
 * @brief     SiriusXM Notifications testing class file.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceHandler;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.BrowseChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfoList;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryLogoResponse;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.DownloadingImageStatus;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ForYouInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LeagueInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.NowPlayingSportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsLogoResponse;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.UserMessageInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.siriusxm.emma.generated.SportsAlertItem;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Junit Test class for SiriusxmNotifications.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({SiriusxmCommonInfo.class,
        LogUtility.class})
@PowerMockListener(AnnotationEnabler.class)
public class SiriusxmNotificationsTest {

    /**
     * Member variable for keeping the Handler instance
     */
    @Mock
    Handler mSiriusxmHandler;

    /**
     * Member variable for keeping the DownloadingImageStatus instance
     */
    @Mock
    DownloadingImageStatus mDownloadingImageStatus;

    /**
     * Member variable for keeping the SiriusxmNotifications instance
     */
    @InjectMocks
    SiriusxmNotifications msiriusxmNotifications;

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test notifyWaveBandChange.
     */
    @Test
    public void testNotifyWaveBandChange() throws Exception {
        msiriusxmNotifications.notifyWaveBandChange(0);
    }

    /**
     * @brief Method to test notifyCurrentChannelChange.
     */
    @Test
    public void testNotifyCurrentChannelChange() throws Exception {
        ChannelInfo actual = new ChannelInfo();
        msiriusxmNotifications.notifyCurrentChannelChange(actual);
    }

    /**
     * @brief Method to test notifyMetaDataChange.
     */
    @Test
    public void testNotifyMetaDataChange() throws Exception {
        MetadataInfo actual = new MetadataInfo();
        msiriusxmNotifications.notifyMetaDataChange(actual);
    }

    /**
     * @brief Method to test notifyChannelCompleteList.
     */
    @Test
    public void testNotifyChannelCompleteList() throws Exception {
        List<ChannelInfo> actual = new ArrayList<>();
        msiriusxmNotifications.notifyChannelCompleteList(actual);
    }

    /**
     * @brief Method to test notifyCurrentPlayingChannelIndex.
     */
    @Test
    public void testNotifyCurrentPlayingChannelIndex() throws Exception {
        msiriusxmNotifications.notifyCurrentPlayingChannelIndex(0);
    }

    /**
     * @brief Method to test notifyPlayState.
     */
    @Test
    public void testNotifyPlayState() throws Exception {
        msiriusxmNotifications.notifyPlayState(0);
    }

    /**
     * @brief Method to test notifyTimeShift.
     */
    @Test
    public void testNotifyTimeShift() throws Exception {
        msiriusxmNotifications.notifyTimeShift(0);
    }

    /**
     * @brief Method to test notifyChannelList.
     */
    @Test
    public void testNotifyChannelList() throws Exception {
        msiriusxmNotifications.notifyChannelList();
    }

    /**
     * @brief Method to test NotifyChannelListLogo.
     */
    @Test
    public void testNotifyChannelListLogo() throws Exception {
        msiriusxmNotifications.notifyChannelListLogo("absolutePath", 0);
    }

    /**
     * @brief Method to test notifyLiveSportsList.
     */
    @Test
    public void testOnNotifyLiveSportsList() throws Exception {
        msiriusxmNotifications.notifyLiveSportsList(null);
    }

    /**
     * @brief Method to test notifyServiceState.
     */
    @Test
    public void testNotifyServiceState() throws Exception {
        msiriusxmNotifications.notifyServiceState(1);
    }

    /**
     * @brief Method to test notifySuperCategoryList.
     */
    @Test
    public void testNotifySuperCategoryList() throws Exception {
        msiriusxmNotifications.notifySuperCategoryList(new CategoryInfoList());
    }

    /**
     * @brief Method to test notifyCategoryList.
     */
    @Test
    public void testNotifyCategoryList() throws Exception {
        msiriusxmNotifications.notifyCategoryList(new CategoryInfoList());
    }

    /**
     * @brief Method to test notifyFilteredChannelList.
     */
    @Test
    public void testNotifyFilteredChannelList() throws Exception {
        msiriusxmNotifications.notifyFilteredChannelList(new BrowseChannelInfo());
    }

    /**
     * @brief Method to test notifyForYouList.
     */
    @Test
    public void testNotifyForYouList() throws Exception {
        msiriusxmNotifications.notifyForYouList(new ArrayList<ForYouInfo>());
    }

    /**
     * @brief Method to test onNotifyTuneRequestEvent.
     */
    @Test
    public void testNotifyTuneRequestEvent() throws Exception {
        msiriusxmNotifications.onNotifyTuneRequestEvent(0,true);
    }

    /**
     * @brief Method to test onNotifyAudioAvailable.
     */
    @Test
    public void testNotifyAudioAvailable() throws Exception {
        msiriusxmNotifications.onNotifyAudioAvailable(0,false);
    }

    /**
     * @brief Method to test notifyRelatedChannelList.
     */
    @Test
    public void testNotifyRelatedChannelList() throws Exception {
        msiriusxmNotifications.notifyRelatedChannelList(new ArrayList<ChannelInfo>());
    }

    /**
     * @brief Method to test notifyImageUpdateState.
     */
    @Test
    public void testNotifyImageUpdateState() throws Exception {
        msiriusxmNotifications.notifyImageUpdateState(mDownloadingImageStatus);
    }

    /**
     * @brief Method to test onNotifyFamilySafeValue.
     */
    @Test
    public void test_onNotifyFamilySafeValue() throws Exception {
        msiriusxmNotifications.onNotifyFamilySafeValue(true);
    }

    /**
     * @brief Method to test onNotifyTuneStartValue.
     */
    @Test
    public void test_onNotifyTuneStartValue() throws Exception {
        msiriusxmNotifications.onNotifyTuneStartValue(true);
    }

    /**
     * @brief Method to test notifyContactPhoneNumber.
     */
    @Test
    public void test_notifyContactPhoneNumber() throws Exception {
        msiriusxmNotifications.notifyContactPhoneNumber("");
    }

    /**
     * @brief Method to test notifyChannelListChangeEvent.
     */
    @Test
    public void test_notifyChannelListChangeEvent() throws Exception {
        msiriusxmNotifications.notifyChannelListChangeEvent();
    }

    /**
     * @brief Method to test notifyCurrentSportsAlertInfo.
     */
    @Test
    public void test_notifyCurrentSportsAlertInfo() throws Exception {
        msiriusxmNotifications.notifyCurrentSportsAlertInfo(new NowPlayingSportsTeamAlertInfo());
    }

    /**
     * @brief Method to test notifySportsTeamAlertList.
     */
    @Test
    public void test_notifySportsTeamAlertList() throws Exception {
        msiriusxmNotifications.notifySportsTeamAlertList(new ArrayList<SportsTeamAlertInfo>());
    }

    /**
     * @brief Method to test notifySportsTeamListForLeague.
     */
    @Test
    public void test_notifySportsTeamListForLeague() throws Exception {
        ArrayList<SportsTeamAlertInfo> sportsTeamAlertInfos = new ArrayList<>();
        SportsTeamAlertInfo sportsTeamAlertInfo = new SportsTeamAlertInfo();
        sportsTeamAlertInfo.setNickName("nickName");
        sportsTeamAlertInfo.setAbbreviation("Abbreviation");
        sportsTeamAlertInfo.setIsFavourite(true);
        sportsTeamAlertInfo.setIsFlashEnabled(false);
        sportsTeamAlertInfo.setLeagueId(2);
        sportsTeamAlertInfo.setName("Name");
        sportsTeamAlertInfo.setLogoUriString("");
        sportsTeamAlertInfo.setTeamId(22);
        sportsTeamAlertInfos.add(sportsTeamAlertInfo);
        TestUtils.setFieldValue("mSiriusxmHandler",
                msiriusxmNotifications,
                mSiriusxmHandler
        );
        Message message = mock(Message.class);
        when(mSiriusxmHandler.obtainMessage(
                SiriusxmConstants.AIDL_NOTIFY_SPORTS_TEAM_LIST_FOR_LEAGUE,sportsTeamAlertInfos))
                .thenReturn(message);
        when(message.getData()).thenReturn(new Bundle());
        msiriusxmNotifications.notifySportsTeamListForLeague(1,
                sportsTeamAlertInfos);
    }

    /**
     * @brief Method to test notifySportsLeagueList.
     */
    @Test
    public void test_notifySportsLeagueList() throws Exception {
        msiriusxmNotifications.notifySportsLeagueList(new ArrayList<LeagueInfo>());
    }

    /**
     * @brief Method to test notifyUserMessageNotification.
     */
    @Test
    public void test_notifyUserMessageNotification() throws Exception {
        UserMessageInfo userMessageInfo = new UserMessageInfo();
        TestUtils.setFieldValue("userMessageInfo", msiriusxmNotifications,userMessageInfo);
        msiriusxmNotifications.notifyUserMessageNotification(userMessageInfo);
    }

    /**
     * @brief Method to test notifyScreenNavigationEvent.
     */
    @Test
    public void test_notifyScreenNavigationEvent() throws Exception {
        TestUtils.setFieldValue("mSiriusxmHandler",
                msiriusxmNotifications,
                mSiriusxmHandler
        );
        Message message = mock(Message.class);
        when(mSiriusxmHandler.obtainMessage(
                SiriusxmConstants.AIDL_NOTIFY_SCREEN_NAVIGATION_EVENT,"")).thenReturn(message);
        when(message.getData()).thenReturn(new Bundle());

        msiriusxmNotifications.notifyScreenNavigationEvent("","");
    }

    /**
     * @brief Method to test notifyAllNotificationStatus.
     */
    @Test
    public void test_notifyAllNotificationStatus() throws Exception {
        msiriusxmNotifications.notifyAllNotificationStatus(true);
    }

    /**
     * @brief Method to test notifyAllArtistSongAlertStatus.
     */
    @Test
    public void test_notifyAllArtistSongAlertStatus() throws Exception {
        msiriusxmNotifications.notifyAllArtistSongAlertStatus(true);
    }

    /**
     * @brief Method to test notifyAllSportsTeamAlertStatus.
     */
    @Test
    public void test_notifyAllSportsTeamAlertStatus() throws Exception {
        msiriusxmNotifications.notifyAllSportsTeamAlertStatus(true);
    }

    /**
     * @brief Method to test notifySignalStateChangeEvent.
     */
    @Test
    public void test_notifySignalStateChangeEvent() throws Exception {
        msiriusxmNotifications.notifySignalStateChangeEvent(true);
    }

    /**
     * @brief Method to test onPresetChanged.
     */
    @Test
    public void test_onPresetChanged() throws Exception {
        msiriusxmNotifications.onPresetChanged(1,new SiriusxmPresetInfo());
    }

    /**
     * @brief Method to test onPresetAccountSxmChanged.
     */
    @Test
    public void test_onPresetAccountSxmChanged() throws Exception {
        msiriusxmNotifications.onPresetAccountSxmChanged(1, new SiriusxmPresetInfo());
    }

    /**
     * @brief Method to test onNotifyChannelNotAvailable.
     */
    @Test
    public void test_onNotifyChannelNotAvailable() throws Exception {
        msiriusxmNotifications.onNotifyChannelNotAvailable();
    }

    /**
     * @brief Method to test notifyAntennaStateChangeEvent.
     */
    @Test
    public void test_notifyAntennaStateChangeEvent() throws Exception {
        msiriusxmNotifications.notifyAntennaStateChangeEvent(true);
    }

    /**
     * @brief Method to test notifyCallStatusChanged.
     */
    @Test
    public void test_notifyCallStatusChanged() throws Exception {
        msiriusxmNotifications.notifyCallStatusChanged(true);
    }

    /**
     * @brief Method to test notifyProfileStatusChanged.
     */
    @Test
    public void test_notifyProfileStatusChanged() throws Exception {
        msiriusxmNotifications.notifyProfileStatusChanged(true);
    }

    /**
     * @brief Method to test notifyProfileSwitchOrCreate.
     */
    @Test
    public void test_notifyProfileSwitchOrCreate() throws Exception {
        msiriusxmNotifications.notifyProfileSwitchOrCreate(1,1);
    }

    /**
     * @brief Method to test notifyProfileDelete.
     */
    @Test
    public void test_notifyProfileDelete() throws Exception {
        msiriusxmNotifications.notifyProfileDelete(1);
    }

    /**
     * @brief Method to test notifySiriusxmPresetList.
     */
    @Test
    public void test_notifySiriusxmPresetList() throws Exception {
        msiriusxmNotifications.notifySiriusxmPresetList(new ArrayList<SiriusxmPresetInfo>());
    }

    /**
     * @brief Method to test notifyPresetGameEventInfo.
     */
    @Test
    public void test_notifyPresetGameEventInfo() throws Exception {
        msiriusxmNotifications.notifyPresetGameEventInfo(new SiriusxmPresetInfo());
    }

    /**
     * @brief Method to test onNotifyPresetTuneFailed.
     */
    @Test
    public void test_onNotifyPresetTuneFailed() throws Exception {
        msiriusxmNotifications.onNotifyPresetTuneFailed(1);
    }

    /**
     * @brief Method to test notifySubscriptionStatus.
     */
    @Test
    public void test_onNotifySubscriptionStatus() throws Exception {
        msiriusxmNotifications.notifySubscriptionStatus(1);
    }

    /**
     * @brief Method to test notifyLiveProgressChange.
     */
    @Test
    public void test_notifyLiveProgressChange() throws Exception {
        msiriusxmNotifications.notifyLiveProgressChange(null);
    }

    /**
     * @brief Method to test notifySportsBannerEvent.
     */
    @Test
    public void test_notifySportsBannerEvent() throws Exception {
        msiriusxmNotifications.notifySportsBannerEvent(new ArrayList<ChannelInfo>());
    }

    /**
     * @brief Method to test notifyUserInboxMessageChangeEvent.
     */
    @Test
    public void test_notifyUserInboxMessageChangeEvent() throws Exception {
        msiriusxmNotifications.notifyUserInboxMessageChangeEvent(null);
    }

    /**
     * @brief Method to test notifyAllInboxMessages.
     */
    @Test
    public void test_notifyAllInboxMessages() throws Exception {
        List<UserMessageInfo> actual = new ArrayList<>();
        TestUtils.setFieldValue("mSiriusxmHandler",
                msiriusxmNotifications,
                mSiriusxmHandler
        );
        Message message = mock(Message.class);
        when(mSiriusxmHandler.obtainMessage(
                SiriusxmConstants.AIDL_NOTIFY_ALL_INBOX_MESSAGES,"")).thenReturn(message);
        when(message.getData()).thenReturn(new Bundle());
        msiriusxmNotifications.notifyAllInboxMessages(actual);
    }

    /**
     * @brief Method to test notifyPlayHeadControls.
     */
    @Test
    public void test_notifyPlayHeadControls() throws Exception {
        msiriusxmNotifications.notifyPlayHeadControls(null);
    }

    /**
     * @brief Method to test notifyVehiclePowerServiceOnAppStop.
     */
    @Test
    public void test_notifyVehiclePowerServiceOnAppStop() throws Exception {
        msiriusxmNotifications.notifyVehiclePowerServiceOnAppStop();
    }

    /**
     * @brief Method to test notifyRelatedListError.
     */
    @Test
    public void test_notifyRelatedListError() throws Exception {
        msiriusxmNotifications.notifyRelatedListError();
    }

    /**
     * @brief Method to test onNotifyFaultEvent.
     */
    @Test
    public void test_onNotifyFaultEvent() throws Exception {
        msiriusxmNotifications.onNotifyFaultEvent(1);
    }

    /**
     * @brief Method to test notifyKeySensePopupStatus.
     */
    @Test
    public void test_notifyKeySensePopupStatus() throws Exception {
        msiriusxmNotifications.notifyKeySensePopupStatus(1);
    }

    /**
     * @brief Method to test notifyTuneStartedEvent.
     */
    @Test
    public void test_notifyTuneStartedEvent() throws Exception {
        msiriusxmNotifications.notifyTuneStartedEvent();
    }

    /**
     * @brief Method to test notifyStatusBar.
     */
    @Test
    public void test_notifyStatusBar() throws Exception {
        msiriusxmNotifications.notifyStatusBar(123);
    }

    /**
     * @brief Method to test onNotifySportsTeamAlertStatus.
     */
    @Test
    public void test_onNotifySportsTeamAlertStatus() throws Exception {
        msiriusxmNotifications.onNotifySportsTeamAlertStatus(1,1);
    }

    /**
     * @brief Method to test onNotifyUpdateLowestIndexPreset.
     */
    @Test
    public void test_onNotifyUpdateLowestIndexPreset() throws Exception {
        msiriusxmNotifications.onNotifyUpdateLowestIndexPreset();
    }

    /**
     * @brief Method to test onNotifyLogoUpdateEvent.
     */
    @Test
    public void test_onNotifyLogoUpdateEvent() throws Exception {
        msiriusxmNotifications.onNotifyLogoUpdateEvent(1);
    }

    /**
     * @brief Method to test notifyLiveSportsUpdate.
     */
    @Test
    public void test_notifyLiveSportsUpdate() throws Exception {
        msiriusxmNotifications.notifyLiveSportsUpdate();
    }

    /**
     * @brief Method to test notifyDirectTuneLiveMetaData.
     */
    @Test
    public void test_notifyDirectTuneLiveMetaData() throws Exception {
        MetaData metaData = new MetaData();
        TestUtils.setFieldValue("metaData", msiriusxmNotifications,metaData);
        msiriusxmNotifications.notifyDirectTuneLiveMetaData(metaData);
    }

    /**
     * @brief Method to test notifySupportWebAddress.
     */
    @Test
    public void test_notifySupportWebAddress() throws Exception {
        msiriusxmNotifications.notifySupportWebAddress("");
    }

    /**
     * @brief Method to test onNotifyIvsmAudioPlayCompleteEvent.
     */
    @Test
    public void test_onNotifyIvsmAudioPlayCompleteEvent() throws Exception {
        msiriusxmNotifications.onNotifyIvsmAudioPlayCompleteEvent();
    }

    /**
     * @brief Method to test onNotifySignalStrength.
     */
    @Test
    public void test_onNotifySignalStrength() throws Exception {
        msiriusxmNotifications.onNotifySignalStrength(1);
    }
}

