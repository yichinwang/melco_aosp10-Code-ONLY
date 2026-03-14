/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaaudioservice.callbacks;

import android.os.Binder;

import com.mitsubishielectric.ahu.appservice.fcaaudioservice.callbacks.ISiriusXMServiceCallbackStub;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.BrowseChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfoList;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.DownloadingImageStatus;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceCallback;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LiveProgress;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.NowPlayingSportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.PlayHeadControl;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.UserMessageInfo;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.junit.Before;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.List;

@PrepareForTest(Binder.class)
@RunWith(PowerMockRunner.class)
public class ISiriusXMServiceCallbackStubTest {

    private final CategoryInfoList mCategoryInfoList = new CategoryInfoList();
    private final SiriusxmPresetInfo mSiriusxmPresetInfo = new SiriusxmPresetInfo();

    @Before
    public void setup() {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));
    }

    @Test
    public void REF_13983_UT_001_ISiriusXMServiceCallbackStub_callAllNotOverridedMethods() {
        ISiriusXMServiceCallbackStub obj = new ISiriusXMServiceCallbackStub();
        obj.onNotifyPlayState(0);
        obj.onNotifyTimeShift(0);
        obj.onNotifyChannelList();
        obj.onNotifyChannelListChangeEvent();
        obj.onNotifyChannelListLogo("", 0);
        obj.onNotifyChannelChange(new ChannelInfo());
        obj.onNotifyMetaDataChange(new MetadataInfo());
        obj.notifyWaveBandChange(0);
        obj.onNotifyServiceState(0);
        obj.notifySuperCategoryList(mCategoryInfoList);
        obj.notifyCategoryList(mCategoryInfoList);
        obj.notifyFilteredChannelList(new BrowseChannelInfo());
        obj.notifyLiveSportsList(new ArrayList<>());
        obj.notifyForYouList(new ArrayList<>());
        obj.onNotifyTuneRequestEvent(0, true);
        obj.onNotifyAudioAvailable(0, true);
        obj.onNotifyRelatedChannelList(new ArrayList<>());
        obj.onNotifyImageUpdateState(new DownloadingImageStatus(0, 0));
        obj.onNotifyFamilySafeValue(true);
        obj.onNotifyTuneStartValue(true);
        obj.onNotifyContactPhoneNumber("");
        obj.onNotifyCurrentSportsTeamDetails(new NowPlayingSportsTeamAlertInfo());
        obj.onNotifyFavouriteSportsTeamList(new ArrayList<>());
        obj.onNotifySportsTeamListForLeague(0, new ArrayList<>());
        obj.onNotifySportsLeagueList(new ArrayList<>());
        obj.onNotifyUserMessageNotification(new UserMessageInfo());
        obj.onNotifyScreenNavigationEvent("", "");
        obj.onNotifyAllNotificationStatus(true);
        obj.onNotifyAllArtistSongAlertStatus(true);
        obj.onNotifyAllSportsTeamAlertStatus(true);
        obj.onNotifySignalStateChangeEvent(true);
        obj.onPresetChanged(0, mSiriusxmPresetInfo);
        obj.onPresetAccountSxmChanged(0, mSiriusxmPresetInfo);
        obj.onNotifySiriusxmPresetList(new ArrayList<>());
        obj.onNotifyPresetGameEventInfo(mSiriusxmPresetInfo);
        obj.onNotifyPresetTuneFailed(0);
        obj.onNotifyChannelNotAvailable();
        obj.notifyAntennaStateChangeEvent(true);
        obj.notifySupportWebAddress("");
        obj.notifyCallStatusChanged(true);
        obj.notifyProfileStatusChanged(true);
        obj.onNotifyProfileCreateOrSwitch(0, 0);
        obj.onNotifyProfileDelete(0);
        obj.onNotifySubscriptionStatusChange(0);
        obj.onNotifyLiveProgressChange(new LiveProgress());
        obj.onNotifyDirectTuneLiveMetaData(new MetaData());
        obj.notifyLiveSportsUpdate();
        obj.onNotifyLogoUpdateEvent(0);
        obj.onNotifyUpdateLowestIndexPreset();
        obj.onNotifySportsTeamAlertStatus(0, 0);
        obj.notifySportsBannerEvent(new ArrayList<>());
        obj.notifyUserInboxMessageChangeEvent(new ArrayList<>());
        obj.notifyAllInboxMessages(new ArrayList<>());
        obj.notifyPlayHeadControl(new PlayHeadControl());
        obj.onNotifyIvsmAudioPlayCompleteEvent();
        obj.notifyVehiclePowerServiceOnAppStop();
        obj.onNotifyRelatedListError();
        obj.onNotifyFaultEvent(0);
        obj.onNotifySiriusKeySensePopupStatus(0);
        obj.onNotifyTuneStartedEvent();
        obj.onNotifyStatusBar(0);
    }
}
