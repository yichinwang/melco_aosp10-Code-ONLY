/**
 * @file       SettingsModelImplAutoTest.java
 * @brief      This file contains test implementation of SettingsModelImplAutoTest class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jinu J
 */
package com.mitsubishielectric.ahu.app.media.domain.model;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.Subject;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.SettingsListItem;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.ISettingPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IAuxPlayingPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaSettingsInterface;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_BALANCE_FADE_CHANGE;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.method;

/**
 * @brief Test for SettingsModelImplAutoTest class
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, MediaBaseModelImpl.class, ServiceInterfaceManager.class})
public class SettingsModelImplAutoTest {
    /**
     * Variable to store mock object of mSettingPresenter
     */
    @Mock
    ISettingPresenter mSettingPresenter;
    /**
     * Variable to store mock object of mMediaBasePresenter
     */
    @Mock
    IMediaBasePresenter mMediaBasePresenter;
    /**
     * Variable to store mock object of mEventList
     */
    @Mock
    ArrayList<Integer> mEventList;
    /**
     * Variable to store mock object of settingsModelImpl
     */
    SettingsModelImpl settingsModelImpl;
    /**
     * Variable to store mock object of mServiceInterfaceManager
     */
    @Mock
    ServiceInterfaceManager mServiceInterfaceManager;
    /**
     * Variable to store mock object of mMediaHmiData
     */
    @Mock
    MediaHmiData mMediaHmiData;
    /**
     * Variable to store mock object of mMediaHmiSettingsServiceInterface
     */
    @Mock
    MediaHmiSettingsServiceInterface mMediaHmiSettingsServiceInterface;
    /**
     * Variable to store mock object of MediaHmiServiceInterface
     */
    @Mock
    MediaHmiServiceInterface mMediaHmiServiceInterface;
    /**
     * Variable to store mock object of RadioHmiServiceInterface
     */
    @Mock
    RadioHmiServiceInterface mRadioHmiServiceInterface;
    /**
     * Variable to store mock object of mServiceEventManager
     */
    @Mock
    ServiceEventManager mServiceEventManager;
    /**
     * Variable to store mock object of RadioHmiData
     */
    @Mock
    RadioHmiData mRadioHmiData;

    /**
     * Variable to store mock object of IMediaSettingsInterface
     */
    @Mock
    IMediaSettingsInterface mMediaSettingsInterface;

    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(MediaBaseModelImpl.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        PowerMockito.suppress(method(MediaBaseModelImpl.class, "initBaseModel",
                IAuxPlayingPresenter.class));
        MockitoAnnotations.initMocks(this);
        mServiceInterfaceManager = mock(ServiceInterfaceManager.class);
        PowerMockito.when(ServiceInterfaceManager.getInstance())
                .thenReturn(mServiceInterfaceManager);
        mRadioHmiServiceInterface = mock(RadioHmiServiceInterface.class);
        when(mServiceInterfaceManager.getRadioHmiServiceInterface())
                .thenReturn(mRadioHmiServiceInterface);
        mRadioHmiData = mock(RadioHmiData.class);
        when(mServiceInterfaceManager.getRadioHmiData())
                .thenReturn(mRadioHmiData);
        mMediaHmiData = mock(MediaHmiData.class);
        when(mServiceInterfaceManager.getMediaHmiData())
                .thenReturn(mMediaHmiData);
        mMediaHmiServiceInterface = mock(MediaHmiServiceInterface.class);
        when(mServiceInterfaceManager.getMediaHmiServiceInterface())
                .thenReturn(mMediaHmiServiceInterface);
        mServiceEventManager = mock(ServiceEventManager.class);
        when(mServiceInterfaceManager.getServiceEventManager())
                .thenReturn(mServiceEventManager);
        mMediaHmiSettingsServiceInterface = mock(MediaHmiSettingsServiceInterface.class);
        when(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface())
                .thenReturn(mMediaHmiSettingsServiceInterface);

        when(mMediaHmiData.getCurrentSourceStateData())
                .thenReturn(new SourceStateInfo(0));
        settingsModelImpl = new SettingsModelImpl(mSettingPresenter);
        MediaBaseModelImpl model = settingsModelImpl;
        Whitebox.setInternalState(model, "mLogUtility", logUtility);
    }

    /**
     * @breif Method to test setBalanceFadeSettings.
     */
    @Test
    public void testSetBalanceFadeSettings() throws Exception {
        settingsModelImpl.setBalanceFadeSettings(new BalanceFadeValues(0, 0, 0, 0f, 0f));
    }

    /**
     * @breif Method to test getBalanceFadeSettings.
     */
    @Test
    public void testGetBalanceFadeSettings() throws Exception {

        BalanceFadeValues balanceFadeValues=new BalanceFadeValues(0, 0, 0, 0f, 0f);
        when(mMediaHmiSettingsServiceInterface.getBalanceFadeSettings()).thenReturn(balanceFadeValues);
        BalanceFadeValues result = settingsModelImpl.getBalanceFadeSettings();
        Assert.assertEquals(balanceFadeValues, result);
    }

    /**
     * @breif Method to test stopSeek.
     */
    @Test
    public void testStopSeek() throws Exception {
        int result = settingsModelImpl.stopSeek();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getSeekProgress.
     */
    @Test
    public void testGetSeekProgress() throws Exception {
        when(mRadioHmiServiceInterface.getSeekProgressStatus()).thenReturn(true);
        boolean result = settingsModelImpl.getSeekProgress();
        Assert.assertEquals(true, result);
    }

    /**
     * @breif Method to test stopTuneScan.
     */
    @Test
    public void testStopTuneScan() throws Exception {
        settingsModelImpl.stopTuneScan();
    }

    /**
     * @breif Method to test getFastSeekProgress.
     */
    @Test
    public void testGetFastSeekProgress() throws Exception {
        when(mRadioHmiServiceInterface.getFastSeekProgressStatus()).thenReturn(true);
        boolean result = settingsModelImpl.getFastSeekProgress();
        Assert.assertEquals(true, result);
    }

    /**
     * @breif Method to test getSurroundSoundSettings.
     */
    @Test
    public void testGetSurroundSoundSettings() throws Exception {
        int result = settingsModelImpl.getSurroundSoundSettings();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getCurrentSourceState2.
     */
    @Test
    public void testSetSurroundSoundSettings() throws Exception {
        settingsModelImpl.setSurroundSoundSettings(0);
    }

    /**
     * @breif Method to test getConnectionStatus2.
     */
    @Test
    public void testGetSpeedAdjustedVolSetting() throws Exception {
        int result = settingsModelImpl.getSpeedAdjustedVolSetting();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getCurrentPlayStatus.
     */
    @Test
    public void testSetSpeedAdjustedVolSetting() throws Exception {
        settingsModelImpl.setSpeedAdjustedVolSetting(0);
    }

    /**
     * @breif Method to test getShuffleStatus.
     */
    @Test
    public void testNotifyEvent() throws Exception {
        settingsModelImpl.notifyEvent(0, "data");
    }

    /**
     * @breif Method to test getRepeatStatus.
     */
    @Test
    public void testGetEqualizerSettings() throws Exception {
        EqualizerValues equalizerValues=new EqualizerValues(0, 0, 0);
        when(mMediaHmiSettingsServiceInterface.getEqualizerSettings()).thenReturn(equalizerValues);
        EqualizerValues result = settingsModelImpl.getEqualizerSettings();
        Assert.assertEquals(equalizerValues, result);
    }

    /**
     * @breif Method to test switchSource.
     */
    @Test
    public void testGetAuxVolOffsetSettings() throws Exception {
        int result = settingsModelImpl.getAuxVolOffsetSettings();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test play.
     */
    @Test
    public void testSetAuxVolOffsetSettings() throws Exception {
        settingsModelImpl.setAuxVolOffsetSettings(null);
    }

    /**
     * @breif Method to test pause.
     */
    @Test
    public void testSetEqualizerTrebleSettings() throws Exception {
        settingsModelImpl.setEqualizerTrebleSettings(null);
    }

    /**
     * @breif Method to test skip.
     */
    @Test
    public void testSetEqualizerMiddleSettings() throws Exception {
        settingsModelImpl.setEqualizerMiddleSettings(null);
    }

    /**
     * @breif Method to test jumpToPosition.
     */
    @Test
    public void testSetEqualizerBassSettings() throws Exception {
        settingsModelImpl.setEqualizerBassSettings(null);
    }

    /**
     * @breif Method to test setShuffleStatus.
     */
    @Test
    public void testSetAutoRadioSettings() throws Exception {
        settingsModelImpl.setAutoRadioSettings(0);
    }

    /**
     * @breif Method to test setRepeatStatus.
     */
    @Test
    public void testGetAutoRadioSettings() throws Exception {
        int result = settingsModelImpl.getAutoRadioSettings();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getCurrentAlbumArtPath.
     */
    @Test
    public void testSetRadioOffWithDoorSettings() throws Exception {
        settingsModelImpl.setRadioOffWithDoorSettings(0);
    }

    /**
     * @breif Method to test getCurrentTrackInfo.
     */
    @Test
    public void testGetRadioOffWithDoorSettings() throws Exception {
        int result = settingsModelImpl.getRadioOffWithDoorSettings();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getErrorStatus.
     */
    @Test
    public void testSetAutoPlaySettings() throws Exception {
        settingsModelImpl.setAutoPlaySettings(0);
    }

    /**
     * @breif Method to test getSourceOrder.
     */
    @Test
    public void testGetAutoPlaySettings() throws Exception {
        int result = settingsModelImpl.getAutoPlaySettings();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test updateSourceOrder.
     */
    @Test
    public void testGetAvailableSettingsListCategory() throws Exception {
        VehicleConfig v = mock(VehicleConfig.class);
        Map settingPresenceList = new HashMap();
        settingPresenceList.put(Constants.SettingsId.BALANCE_AND_FADE,true);
        settingPresenceList.put(Constants.SettingsId.AUX_VOLUME_OFFSET,true);
        settingPresenceList.put(Constants.SettingsId.BALANCE,true);
        settingPresenceList.put(Constants.SettingsId.EQUALIZER,true);
        settingPresenceList.put(Constants.SettingsId.FADE,true);
        settingPresenceList.put(Constants.SettingsId.LOUDNESS,true);
        settingPresenceList.put(Constants.SettingsId.SPEED_ADJUSTED_VOL,true);
        settingPresenceList.put(Constants.SettingsId.SURROUND_SOUND,true);
        when(ServiceInterfaceManager.getInstance().getMediaHmiSettingsServiceInterface())
                .thenReturn(mMediaHmiSettingsServiceInterface);
        try {
            Field stepExprField = MediaHmiSettingsServiceInterface.class.getDeclaredField("mMediaSettingsInterface");
            Whitebox.setInternalState(mMediaHmiSettingsServiceInterface, stepExprField, mMediaSettingsInterface);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, e.getMessage());
        }
        List<SettingsListItem> settingsListItems = new ArrayList<>();
        settingsListItems.add(new SettingsListItem(1, 1));
        when(mMediaHmiServiceInterface.getVehicleConfiguration()).thenReturn(v);
        when(v.getSiriusxmPresence()).thenReturn(true);
        when(mMediaHmiSettingsServiceInterface.getSettingsPresence()).thenReturn(settingPresenceList);
        List<SettingsListItem> result = settingsModelImpl.getAvailableSettingsListCategory();
        Assert.assertNotNull(result);
    }

    /**
     * @breif Method to test getFavoriteBarContent.
     */
    @Test
    public void testStart() throws Exception {
        settingsModelImpl.start();
    }

    /**
     * @breif Method to test updateFavoriteBarSources.
     */
    @Test
    public void testStop() throws Exception {
        settingsModelImpl.stop();
    }

    /**
     * @breif Method to test seekMedia.
     */
    @Test
    public void testGetEventData() throws Exception {
        Object mData=new Object();
        when(mServiceEventManager.getEventData(0)).thenReturn(mData);
        Object result = settingsModelImpl.getEventData(0);
        Assert.assertEquals(mData, result);
    }

    /**
     * @breif Method to test serviceReady.
     */
    @Test
    public void testSetEventData() throws Exception {
        settingsModelImpl.setEventData(0, "data");
    }

    /**
     * @breif Method to test bindStatus.
     */
    @Test
    public void testGetEventObservable() throws Exception {
        Subject subject=new Subject(0);
        when(mServiceEventManager.getObservable(0)).thenReturn(subject);
        Subject result = settingsModelImpl.getEventObservable(0);
        Assert.assertEquals(subject, result);
    }

    /**
     * @breif Method to test sourceStateChange.
     */
    @Test
    public void testGetServiceInterfaceManager() throws Exception {
        ServiceInterfaceManager result = settingsModelImpl.getServiceInterfaceManager();
        Assert.assertEquals(mServiceInterfaceManager, result);
    }

    /**
     * @breif Method to test trackChange.
     */
    @Test
    public void testGetServiceEventManager() throws Exception {
        ServiceEventManager result = settingsModelImpl.getServiceEventManager();
        Assert.assertEquals(mServiceEventManager, result);
    }

    /**
     * @breif Method to test playStatus.
     */
    @Test
    public void testGetMediaHmiServiceInterface() throws Exception {
        MediaHmiServiceInterface result = settingsModelImpl.getMediaHmiServiceInterface();
        Assert.assertEquals(mMediaHmiServiceInterface, result);
    }

    /**
     * @breif Method to test deviceConnect.
     */
    @Test
    public void testGetMediaHmiSettingsServiceInterface() throws Exception {
        MediaHmiSettingsServiceInterface result = settingsModelImpl.getMediaHmiSettingsServiceInterface();
        Assert.assertEquals(mMediaHmiSettingsServiceInterface, result);
    }

    /**
     * @breif Method to test fileError.
     */
    @Test
    public void testGetMediaHmiData() throws Exception {
        MediaHmiData result = settingsModelImpl.getMediaHmiData();
        Assert.assertEquals(mMediaHmiData, result);
    }

    /**
     * @breif Method to test changeWaveBand.
     */
    @Test
    public void testGetRadioHmiData() throws Exception {
        RadioHmiData result = settingsModelImpl.getRadioHmiData();
        Assert.assertEquals(mRadioHmiData, result);
    }

    /**
     * @breif Method to test radioMetadata.
     */
    @Test
    public void testInitBaseModel() throws Exception {
        settingsModelImpl.initBaseModel(null);
    }

    /**
     * @breif Method to test siriusxmMetadata.
     */
    @Test
    public void testObserveEvent() throws Exception {
        settingsModelImpl.observeEvent(0);
    }

    /**
     * @breif Method to test channelChange.
     */
    @Test
    public void testGetCurrentSourceState() throws Exception {
        SourceStateInfo sourceStateInfo=new SourceStateInfo(1);
        when(mMediaHmiData.getCurrentSourceStateData()).thenReturn(sourceStateInfo);
        SourceStateInfo result = settingsModelImpl.getCurrentSourceState();
        Assert.assertEquals(sourceStateInfo, result);
    }

    /**
     * @breif Method to test favoriteChange.
     */
    @Test
    public void testGetConnectionStatus() throws Exception {
        int result = settingsModelImpl.getConnectionStatus(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test shuffleStatus.
     */
    @Test
    public void testGetRadioHmiServiceInterface() throws Exception {
        RadioHmiServiceInterface result = settingsModelImpl.getRadioHmiServiceInterface();
        Assert.assertEquals(mRadioHmiServiceInterface, result);
    }

    /**
     * @breif Method to test repeatStatus.
     */
    @Test
    public void testGetRadioStationInfo() throws Exception {
        StationInfo stationInfo=new StationInfo();
        when(mRadioHmiServiceInterface.getCurrentStationInfo()).thenReturn(stationInfo);
        StationInfo result = settingsModelImpl.getRadioStationInfo();
        Assert.assertEquals(stationInfo, result);
    }

    /**
     * @breif Method to test indexingStatus.
     */
    @Test
    public void testGetCurrentFragment() throws Exception {
        int result = settingsModelImpl.getCurrentFragment();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test balanceFadeChange.
     */
    @Test
    public void testSetCurrentFragment() throws Exception {
        settingsModelImpl.setCurrentFragment(0);
    }

    /**
     * @breif Method to test speedAdjustedVolumeChange.
     */
    @Test
    public void testGetAppActiveStatus() throws Exception {
        int result = settingsModelImpl.getAppActiveStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test surroundSoundSettings.
     */
    @Test
    public void testSetAppActiveStatus() throws Exception {
        settingsModelImpl.setAppActiveStatus(0);
    }

    /**
     * @breif Method to test autoPlayStatus.
     */
    @Test
    public void testGetConnectedDeviceType() throws Exception {
        int result = settingsModelImpl.getConnectedDeviceType(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test autoRadioStatus.
     */
    @Test
    public void testGetJudgementState() throws Exception {
        int result = settingsModelImpl.getJudgementState(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test radioOffWithDoorStatus.
     */
    @Test
    public void testGetCurrentSourceState2() throws Exception {
        SourceStateInfo sourceStateInfo=new SourceStateInfo(0);
        when(mMediaHmiData.getCurrentSourceStateData()).thenReturn(sourceStateInfo);
        SourceStateInfo result = settingsModelImpl.getCurrentSourceState();
        Assert.assertEquals(sourceStateInfo, result);
    }

    /**
     * @breif Method to test auxVolumeSettings.
     */
    @Test
    public void testGetConnectionStatus2() throws Exception {
        int result = settingsModelImpl.getConnectionStatus(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test equalizerSettings.
     */
    @Test
    public void testGetCurrentPlayStatus() throws Exception {
        int result = settingsModelImpl.getCurrentPlayStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test coverArtPath.
     */
    @Test
    public void testGetShuffleStatus() throws Exception {
        int result = settingsModelImpl.getShuffleStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test screenOnOff.
     */
    @Test
    public void testGetRepeatStatus() throws Exception {
        int result = settingsModelImpl.getRepeatStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test projectionSourceActiveStatus.
     */
    @Test
    public void testSwitchSource() throws Exception {
        settingsModelImpl.switchSource(0);
    }

    /**
     * @breif Method to test isRadioServiceBound.
     */
    @Test
    public void testPlay() throws Exception {
        settingsModelImpl.play();
    }

    /**
     * @breif Method to test initializeHmiData.
     */
    @Test
    public void testPause() throws Exception {
        settingsModelImpl.pause();
    }

    /**
     * @breif Method to test setScreenStatus.
     */
    @Test
    public void testSkip() throws Exception {
        settingsModelImpl.skip(0,0);
    }

    /**
     * if Method to test .
     */
    @Test
    public void testJumpToPosition() throws Exception {
        settingsModelImpl.jumpToPosition(0);
    }

    /**
     * if Method to test .
     */
    @Test
    public void testSetShuffleStatus() throws Exception {
        settingsModelImpl.setShuffleStatus(0);
    }

    /**
     * if Method to test .
     */
    @Test
    public void testSetRepeatStatus() throws Exception {
        settingsModelImpl.setRepeatStatus(0);
    }

    /**
     * if Method to test .
     */
    @Test
    public void testGetCurrentAlbumArtPath() throws Exception {
        when(mMediaHmiServiceInterface.getCurrentAlbumArt()).thenReturn("replaceMeWithExpectedResult");
        String result = settingsModelImpl.getCurrentAlbumArtPath();
        Assert.assertEquals("replaceMeWithExpectedResult", result);
    }

    /**
     * if Method to test .
     */
    @Test
    public void testGetCurrentTrackInfo() throws Exception {
        TrackInfo trackInfo=new TrackInfo(new MediaMetaData("id", "albumName", 0, "albumSongName", "songUrl", "albumSongDuration", "artist", "year", "composer", "genre"), 0, 0);
        when(mMediaHmiServiceInterface.getCurrentTrackInfo()).thenReturn(trackInfo);
        TrackInfo result = settingsModelImpl.getCurrentTrackInfo();
        Assert.assertEquals(trackInfo, result);
    }

    /**
     * if Method to test .
     */
    @Test
    public void testGetErrorStatus() throws Exception {
        int result = settingsModelImpl.getErrorStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * if Method to test .
     */
    @Test
    public void testGetSourceOrder() throws Exception {
        int[] sources=new int[]{2,3};
        when(mMediaHmiServiceInterface.getSourceItems()).thenReturn(sources);
        int[] result = settingsModelImpl.getSourceOrder();
        Assert.assertArrayEquals(sources, result);
    }

    /**
     * if Method to test .
     */
    @Test
    public void testUpdateSourceOrder() throws Exception {
        settingsModelImpl.updateSourceOrder(new int[]{0});
    }

    /**
     * if Method to test .
     */
    @Test
    public void testGetFavoriteBarContent() throws Exception {

        int[] sources=new int[]{2,3};
        when(mMediaHmiServiceInterface.getFavoriteSources()).thenReturn(sources);
        int[] result = settingsModelImpl.getFavoriteBarContent();
        Assert.assertArrayEquals(sources, result);
    }

    /**
     * if Method to test .
     */
    @Test
    public void testUpdateFavoriteBarSources() throws Exception {
        settingsModelImpl.updateFavoriteBarSources(new int[]{0});
    }

    /**
     * if Method to test .
     */
    @Test
    public void testSeekMedia() throws Exception {
        settingsModelImpl.seekMedia(new SeekInfo(0, 0));
    }

    /**
     * if Method to test .
     */
    @Test
    public void testNotifyBalanceFadeChange(){
        settingsModelImpl.notifyEvent(AIDL_NOTIFY_BALANCE_FADE_CHANGE,null);
    }
}