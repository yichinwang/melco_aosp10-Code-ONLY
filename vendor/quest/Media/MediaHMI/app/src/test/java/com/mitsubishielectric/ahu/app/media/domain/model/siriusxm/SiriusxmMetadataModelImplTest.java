/**
 * @file       SiriusxmMetadataModelImplTest.java
 * @brief      This file contains test implementation of SiriusxmMetadataModelImpl class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Archana
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import android.graphics.Bitmap;
import android.os.Bundle;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm
        .ISiriusxmMetadataPresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LiveProgress;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for SiriusxmMetadataModelImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ServiceInterfaceManager.class})
public class SiriusxmMetadataModelImplTest {

    /**
     * variable to store object of SiriusxmMetadataModelImpl.
     */
    SiriusxmMetadataModelImpl mSiriusxmMetadataModelImpl;

    /**
     * variable to store mock object of ISiriusxmMetadataPresenter.
     */
    @Mock
    ISiriusxmMetadataPresenter mSiriusxmMetadataPresenter;

    /**
     * variable to store mock object of ChannelInfo.
     */
    @Mock
    ChannelInfo mChannelInfo;

    /**
     * variable to store mock object of MetadataInfo.
     */
    @Mock
    MetadataInfo mMetadataInfo;

    /**
     * Variable to store object of SiriusxmHmiData.
     */
    @InjectMocks
    SiriusxmHmiData siriusxmHmiData;

    /**
     * Variable to store mock object of SiriusxmHmiServiceInterface.
     */
    @Mock
    SiriusxmHmiServiceInterface siriusxmHmiServiceInterface;

    /**
     * Variable to store mock object of ServiceInterfaceManager.
     */
    @Mock
    ServiceInterfaceManager serviceInterfaceManager;

    /**
     * Variable to store LiveProgress object.
     */
    @Mock
    LiveProgress mLiveProgress;

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        mSiriusxmMetadataModelImpl = new SiriusxmMetadataModelImpl(mSiriusxmMetadataPresenter);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(ServiceInterfaceManager.getInstance().getSiriusxmHmiServiceInterface()).thenReturn
                (siriusxmHmiServiceInterface);
        when(ServiceInterfaceManager.getInstance().getSiriusHmiData()).thenReturn
                (siriusxmHmiData);
    }

    /**
     * @brief Method to test getCurrentMetadataInfo().
     */
    @Test
    public void test_getCurrentMetadataInfo() {
        SiriusxmMetadataModelImpl spyModel = Mockito.spy(new SiriusxmMetadataModelImpl(
                 mSiriusxmMetadataPresenter));
        SiriusxmHmiServiceInterface spyInterafce = Mockito.spy(new SiriusxmHmiServiceInterface(siriusxmHmiData));

        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyInterafce.getCurrentMetaData()).thenReturn(mMetadataInfo);
        assertEquals(mMetadataInfo, spyModel.getCurrentMetadata());
    }

    /**
     * @brief Method to test getCurrentMetadataInfo() with null.
     */
    @Test
    public void test_getCurrentMetadataInfo_null() {

        SiriusxmMetadataModelImpl spyModel = Mockito.spy(new SiriusxmMetadataModelImpl(
                 mSiriusxmMetadataPresenter));
        SiriusxmHmiServiceInterface spyInterafce = Mockito.spy(new SiriusxmHmiServiceInterface(siriusxmHmiData));

        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyInterafce.getCurrentMetaData()).thenReturn(null);
        assertEquals(null, spyModel.getCurrentMetadata());
    }

    /**
     * @brief Method to test getCurrentChannelInfo().
     */
    @Test
    public void test_getCurrentChannelInfo() {
        SiriusxmMetadataModelImpl spyModel = Mockito.spy(new SiriusxmMetadataModelImpl(
                 mSiriusxmMetadataPresenter));
        SiriusxmHmiData siriusxmHmiData = Mockito.spy(new SiriusxmHmiData());
        when(spyModel.getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        SiriusxmHmiServiceInterface spyInterafce = Mockito.spy(new SiriusxmHmiServiceInterface(siriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyInterafce.getCurrentChannelInfo()).thenReturn(mChannelInfo);
        assertEquals(mChannelInfo, spyModel.getCurrentChannelInfo());
    }

    /**
     * @brief Method to test getCurrentChannelInfo() with null.
     */
    @Test
    public void test_getCurrentChannelInfo_null() {

        SiriusxmMetadataModelImpl spyModel = Mockito.spy(new SiriusxmMetadataModelImpl(
                 mSiriusxmMetadataPresenter));
        SiriusxmHmiServiceInterface spyInterafce = Mockito.spy(new SiriusxmHmiServiceInterface(siriusxmHmiData));

        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterafce);
        when(spyInterafce.getCurrentChannelInfo()).thenReturn(null);
        assertEquals(null, spyModel.getCurrentChannelInfo());
    }


    /**
     * @brief Method to test notifyEvent() with NOTIFY_SIRIUSXM_METADATA.
     */
    @Test
    public void test_notifyEvent_meta_data() {
        mSiriusxmMetadataModelImpl.notifyEvent(MediaConstants.ServiceEvent
                .AIDL_NOTIFY_SIRIUSXM_METADATA, mMetadataInfo);
        verify(mSiriusxmMetadataPresenter, times(1))
                .onNotifyMetaDataChange(mMetadataInfo);
    }

    /**
     * @brief Method to test notifyEvent() with NOTIFY_CHANNEL_CHANGE.
     */
    @Test
    public void test_notifyEvent_channel_change() {
        SiriusxmDirectTuneModelImpl spyModel = Mockito
                .spy(new SiriusxmDirectTuneModelImpl());
        SiriusxmHmiData spyInterafce = Mockito.spy(new SiriusxmHmiData());
        when(spyModel.getSiriusxmHmiData()).thenReturn(spyInterafce);
        when(spyInterafce.getChannelList()).thenReturn(null);
        SiriusxmHmiData spyData = Mockito.spy(new SiriusxmHmiData());
        when(spyModel.getSiriusxmHmiData()).thenReturn(spyData);
        mSiriusxmMetadataModelImpl.notifyEvent(MediaConstants.ServiceEvent
                .AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE, mChannelInfo);
        verify(mSiriusxmMetadataPresenter,
                times(1)).onNotifyChannelChange(mChannelInfo);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_BIND_STATUS.
     */
    @Test
    public void test_notifyEvent_default() {
        mSiriusxmMetadataModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_BIND_STATUS,
                mChannelInfo);
    }

    /**
     * @brief Method to test getImageUriString() for null value.
     */
    @Test
    public void test_getImageUriString() throws Exception {
        SiriusxmMetadataModelImpl spyModel = Mockito
                .spy(new SiriusxmMetadataModelImpl(mSiriusxmMetadataPresenter));
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(siriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.getImageUriString(SiriusxmConstants.ImageType.CHANNEL_LOGO, 1))
                .thenReturn(null);
        mSiriusxmMetadataModelImpl.getImageUriString(SiriusxmConstants.ImageType.CHANNEL_LOGO, 1);
        assertEquals(null,
                spyInterface.getImageUriString(SiriusxmConstants.ImageType.CHANNEL_LOGO, 1));
    }

    /**
     * @brief Method to test  getImageUriString() for verify.
     */
    @Test
    public void test_getImageUriString_Verify() {
        mSiriusxmMetadataModelImpl.getImageUriString(SiriusxmConstants.ImageType.CHANNEL_LOGO, 1);
        verify(siriusxmHmiServiceInterface, atLeastOnce()).getImageUriString(SiriusxmConstants
                .ImageType.CHANNEL_LOGO, 1);
    }

    /**
     * @brief Method to test getCurrentArtistAndSongAlertDetails() for verify.
     */
    @Test
    public void test_getCurrentArtistAndSongAlertDetails_ForVerify() {
        mSiriusxmMetadataModelImpl.getCurrentArtistAndSongAlertDetails();
        verify(siriusxmHmiServiceInterface, atLeastOnce()).getCurrentArtistAndSongAlertDetails();
    }

    /**
     * @brief Method to test getCurrentArtistAndSongAlertDetails() for success.
     */
    @Test
    public void test_getCurrentArtistAndSongAlertDetails_ForSuccess() {
        ArtistSongAlertInfo artistSongAlertInfo = new ArtistSongAlertInfo();
        when(mSiriusxmMetadataModelImpl.getCurrentArtistAndSongAlertDetails()).thenReturn
                (artistSongAlertInfo);
        assertEquals(artistSongAlertInfo, mSiriusxmMetadataModelImpl
                .getCurrentArtistAndSongAlertDetails());
    }

    /**
     * @brief Method to test notifyEvent() with NOTIFY_SIRIUSXM_RELATED_CHANNEL_LIST.
     */
    @Test
    public void test_notifyEvent_related_channel_change() {
        List<ChannelInfo> channelInfoList = new ArrayList<>();
        channelInfoList.add(mChannelInfo);
        mSiriusxmMetadataModelImpl.notifyEvent(MediaConstants.ServiceEvent
                .AIDL_NOTIFY_SIRIUSXM_RELATED_CHANNEL_LIST, channelInfoList);

    }

    /**
     * @brief Method to test notifyEvent() with NOTIFY_TUNE_REQUEST.
     */
    @Test
    public void test_notifyEvent_tune_request() {
        Bundle bundle = new Bundle();
        bundle.getInt("BUNDLE_SXM_TUNE_STATUS", MediaConstants.DIGIT_THREE);
        SiriusxmDirectTuneModelImpl spyModel = Mockito
                .spy(new SiriusxmDirectTuneModelImpl());
        SiriusxmHmiData spyInterafce = Mockito.spy(new SiriusxmHmiData());
        when(spyModel.getSiriusxmHmiData()).thenReturn(spyInterafce);
        when(spyInterafce.getChannelList()).thenReturn(null);
        SiriusxmHmiData spyData = Mockito.spy(new SiriusxmHmiData());
        when(spyModel.getSiriusxmHmiData()).thenReturn(spyData);
        mSiriusxmMetadataModelImpl.notifyEvent(MediaConstants.ServiceEvent
                .AIDL_NOTIFY_TUNE_REQUEST, bundle);
        verify(mSiriusxmMetadataPresenter,
                times(1)).onNotifyTuneRequestEvent(0);
    }


    /**
     * @brief Method to test notifyEvent() with NOTIFY_AUDIO_AVAILABILITY.
     */
    @Test
    public void test_notifyEvent_audio_availability() {
        Bundle bundle = new Bundle();
        bundle.getInt(SiriusXmConstants.BUNDLE_AUDIO_AVAILABILITY);
        mSiriusxmMetadataModelImpl.notifyEvent(MediaConstants.ServiceEvent
                .AIDL_NOTIFY_AUDIO_AVAILABILITY, bundle);
        verify(mSiriusxmMetadataPresenter,
                times(1)).onNotifyAudioAvailable(false,false);
    }

    /**
     * @brief Method to test notifyEvent() with AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE.
     */
    @Test
    public void test_notifyEvent_signal_availability() {
        SiriusxmDirectTuneModelImpl spyModel = Mockito
                .spy(new SiriusxmDirectTuneModelImpl());
        SiriusxmHmiData spyInterafce = Mockito.spy(new SiriusxmHmiData());
        when(spyModel.getSiriusxmHmiData()).thenReturn(spyInterafce);
        when(spyInterafce.getChannelList()).thenReturn(null);
        SiriusxmHmiData spyData = Mockito.spy(new SiriusxmHmiData());
        when(spyModel.getSiriusxmHmiData()).thenReturn(spyData);
        mSiriusxmMetadataModelImpl.notifyEvent(MediaConstants.ServiceEvent
                .AIDL_NOTIFY_SIRIUSXM_SIGNAL_STATE_CHANGE, true);
        verify(mSiriusxmMetadataPresenter,
                times(1)).onNotifySignalStateChangeEvent(true);
    }

    /**
     * @brief Method to test tuneToTeamBroadcast() for verify.
     */
    @Test
    public void testTuneToTeamBroadcast() {
        int result = mSiriusxmMetadataModelImpl.tuneToTeamBroadcast(SiriusxmConstants.BroadCast.HOME);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test tuneToTeamBroadcast() for home team.
     */
    @Test
    public void test_tuneToTeamBroadcast_homeTeam() {
        SiriusxmMetadataModelImpl spyModel = Mockito
                .spy(new SiriusxmMetadataModelImpl(mSiriusxmMetadataPresenter));
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(siriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        spyModel.tuneToTeamBroadcast(SiriusxmConstants.BroadCast.HOME);
        verify(spyInterface, atLeastOnce()).tuneToTeamBroadcast(SiriusxmConstants.BroadCast.HOME);
    }

    /**
     * @brief Method to test tuneToTeamBroadcast() for visitor team.
     */
    @Test
    public void test_tuneToTeamBroadcast_visitorTeam() {
        SiriusxmMetadataModelImpl spyModel = Mockito
                .spy(new SiriusxmMetadataModelImpl(mSiriusxmMetadataPresenter));
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(siriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        spyModel.tuneToTeamBroadcast(SiriusxmConstants.BroadCast.AWAY);
        verify(spyInterface, atLeastOnce()).tuneToTeamBroadcast(SiriusxmConstants.BroadCast.AWAY);
    }

    /**
     * @brief Method to test tuneChannel() is called atleast once.
     */
    @Test
    public void test_tuneChannel() {
        SiriusxmMetadataModelImpl spyModel = Mockito
                .spy(new SiriusxmMetadataModelImpl(mSiriusxmMetadataPresenter));
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(siriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        spyModel.tuneChannel(20);
        verify(spyInterface, atLeastOnce()).tuneChannel(20);
    }

    /**
     * @brief Method to test tuneChannel() is returning default status.
     */
    @Test
    public void test_tuneChannel_ForEmpty() {
        SiriusxmMetadataModelImpl spyModel = Mockito
                .spy(new SiriusxmMetadataModelImpl(mSiriusxmMetadataPresenter));
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(siriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.tuneChannel(20)).thenReturn(0);
        assertEquals(0, spyModel.tuneChannel(20));
    }

    /**
     * @brief Method to test tuneChannel() tunes the desired Channel.
     */
    @Test
    public void test_tuneChannel_ForTuning() {
        SiriusxmMetadataModelImpl spyModel = Mockito
                .spy(new SiriusxmMetadataModelImpl(mSiriusxmMetadataPresenter));
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(siriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.tuneChannel(10)).thenReturn(10);
        assertEquals(10, spyModel.tuneChannel(10));
    }

    /**
     * @brief Method to test tuneChannel() with channel zero case.
     */
    @Test
    public void test_tuneChannel_forChannelZero() {
        SiriusxmMetadataModelImpl spyModel = Mockito
                .spy(new SiriusxmMetadataModelImpl(mSiriusxmMetadataPresenter));
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(siriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.tuneChannel(0)).thenReturn(0);
        assertEquals(0, spyModel.tuneChannel(0));
    }

    /**
     * @brief Method to test tuneChannel() with maximum channel value.
     */
    @Test
    public void test_tuneChannel_withMaxValue() {
        SiriusxmMetadataModelImpl spyModel = Mockito
                .spy(new SiriusxmMetadataModelImpl(mSiriusxmMetadataPresenter));
        SiriusxmHmiServiceInterface spyInterface = Mockito
                .spy(new SiriusxmHmiServiceInterface(siriusxmHmiData));
        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterface);
        when(spyInterface.tuneChannel(9999)).thenReturn(9999);
        assertEquals(9999, spyModel.tuneChannel(9999));
    }

    /**
     * @brief Method to test getSignalState.
     */
    @Test
    public void test_getSignalState() {
        mSiriusxmMetadataModelImpl.getSignalState();
    }

    /**
     * @brief Method to test getCurrentSportsAlertDetails.
     */
    @Test
    public void test_getCurrentSportsAlertDetails() {
        mSiriusxmMetadataModelImpl.getCurrentSportsAlertDetails();
    }

    /**
     * @brief Method to test getLoadingStateInfo.
     */
    @Test
    public void test_getLoadingStateInfo() {
        mSiriusxmMetadataModelImpl.getLoadingStateInfo();
    }

    /**
     * @brief Method to test getChannelAvailabilability.
     */
    @Test
    public void test_getChannelAvailabilability() {
        mSiriusxmMetadataModelImpl.getChannelAvailabilability(1);
    }

    /**
     * @brief Method to test setCurrentChannelAvailability.
     */
    @Test
    public void test_setCurrentChannelAvailability() {
        mSiriusxmMetadataModelImpl.setCurrentChannelAvailability(true);
    }

    /**
     * @brief Method to test getServiceState.
     */
    @Test
    public void test_getServiceState() {
        mSiriusxmMetadataModelImpl.getServiceState();
    }

    /**
     * @brief Method to test getSubscriptionStatus.
     */
    @Test
    public void test_getSubscriptionStatus() {
        mSiriusxmMetadataModelImpl.getSubscriptionStatus();
    }

    /**
     * @brief Method to test showSubscriptionModal.
     */
    @Test
    public void test_showSubscriptionModal() {
        mSiriusxmMetadataModelImpl.showSubscriptionModal();
    }

    /**
     * @brief Method to test setNowPlayUpdateReceiveFlag.
     */
    @Test
    public void test_setNowPlayUpdateReceiveFlag() {
        mSiriusxmMetadataModelImpl.setNowPlayUpdateReceiveFlag(true);
    }

    /**
     * @brief Method to test setHomeTeamChannel.
     */
    @Test
    public void test_setHomeTeamChannel() {
        mSiriusxmMetadataModelImpl.setHomeTeamChannel(1);
    }

    /**
     * @brief Method to test setAwayTeamChannel.
     */
    @Test
    public void test_setAwayTeamChannel() {
        mSiriusxmMetadataModelImpl.setAwayTeamChannel(1);
    }

    /**
     * @brief Method to test setPresetFallbackStatus.
     */
    @Test
    public void test_setPresetFallbackStatus() {
        mSiriusxmMetadataModelImpl.setPresetFallbackStatus(true);
    }

    /**
     * @brief Method to test getFallBackStatus.
     */
    @Test
    public void test_getFallBackStatus() {
        mSiriusxmMetadataModelImpl.getFallBackStatus();
    }

    /**
     * @brief Method to test tuneToNextOrPreviousChannel.
     */
    @Test
    public void test_tuneToNextOrPreviousChannel() {
        mSiriusxmMetadataModelImpl.tuneToNextOrPreviousChannel(1);
    }

    /**
     * @brief Method to test getBlockExplicitStatus.
     */
    @Test
    public void test_getBlockExplicitStatus() {
        mSiriusxmMetadataModelImpl.getBlockExplicitStatus();
    }

    /**
     * @brief Method to test setCurrentChannelNumber.
     */
    @Test
    public void test_setCurrentChannelNumber() {
        mSiriusxmMetadataModelImpl.setCurrentChannelNumber(1);
    }

    /**
     * @brief Method to test setReplayToggleState.
     */
    @Test
    public void test_setReplayToggleState() {
        mSiriusxmMetadataModelImpl.setReplayToggleState(true);
    }

    /**
     * @brief Method to test getReplayToggleState.
     */
    @Test
    public void test_getReplayToggleState() {
        mSiriusxmMetadataModelImpl.getReplayToggleState();
    }

    /**
     * @brief Method to test getSoundState.
     */
    @Test
    public void test_getSoundState() {
        mSiriusxmMetadataModelImpl.getSoundState();
    }

    /**
     * @brief Method to test getStartUpStatus.
     */
    @Test
    public void test_getStartUpStatus() {
        mSiriusxmMetadataModelImpl.getStartUpStatus();
    }

    /**
     * @brief Method to test getChannelTunedStatus.
     */
    @Test
    public void test_getChannelTunedStatus() {
        mSiriusxmMetadataModelImpl.getChannelTunedStatus();
    }

    /**
     * @brief Method to test setSxmBackGround.
     */
    @Test
    public void test_setSxmBackGround() {
        Bitmap setSxmBackGround = mock(Bitmap.class);
        mSiriusxmMetadataModelImpl.setSxmBackGround(setSxmBackGround);
    }

    /**
     * @brief Method to test getSxmBackGround.
     */
    @Test
    public void test_getSxmBackGround() {
        mSiriusxmMetadataModelImpl.getSxmBackGround();
    }
}