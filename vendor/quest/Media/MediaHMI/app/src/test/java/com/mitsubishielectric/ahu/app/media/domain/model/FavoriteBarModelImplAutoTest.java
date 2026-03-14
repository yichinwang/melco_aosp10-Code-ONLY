/**
 * @file        FavoriteBarModelImplAutoTest.java
 * @brief       This file contains test implementation of FavoriteBarModelImpl class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Jinu J
 */
package com.mitsubishielectric.ahu.app.media.domain.model;

import android.os.Bundle;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.Subject;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IFavoriteBarPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.IpodA2DpConnectionStatus;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_SEEK_COMPLETE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_COMPLETE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_TUNE_SCAN_COMPLETE;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Test for FavoriteBarModelImpl class
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, MediaKeySenseManager.class})
public class FavoriteBarModelImplAutoTest {
    /**
     * Variable to store mock object of IFavoriteBarPresenter
     */
    @Mock
    IFavoriteBarPresenter mFavoriteBarPresenter;
    /**
     * Variable to store mock object of IMediaBasePresenter
     */
    @Mock
    IMediaBasePresenter mMediaBasePresenter;
    /**
     * Variable to store mock object of ArrayList<Integer>
     */
    @Mock
    ArrayList<Integer> mEventList;
    /**
     * Variable to store mock object of FavoriteBarModelImpl
     */
    FavoriteBarModelImpl favoriteBarModelImpl;
    /**
     * Variable to store mock object of ServiceInterfaceManager
     */
    @Mock
    ServiceInterfaceManager mServiceInterfaceManager;
    /**
     * Variable to store mock object of MediaHmiServiceInterface
     */
    @Mock
    MediaHmiServiceInterface mediaHmiServiceInterface;
    /**
     * Variable to store mock object of RadioHmiData
     */
    @Mock
    RadioHmiData mRadioHmiData;
    /**
     * Variable to store mock object of RadioHmiServiceInterface
     */
    @Mock
    RadioHmiServiceInterface mRadioHmiServiceInterface;
    /**
     * Variable to store mock object of MediaHmiData
     */
    @Mock
    MediaHmiData mMediaHmiData;
    /**
    * Variable to store mock object of ServiceEventManager
    */
    @Mock
    ServiceEventManager mServiceEventManager;
    /**
    * Variable to store mock object of MediaHmiSettingsServiceInterface
    */
    @Mock
    MediaHmiSettingsServiceInterface mMediaHmiSettingsServiceInterface;

    @Before
    public void setUp() throws Exception {

        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(MediaKeySenseManager.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.whenNew(LogUtility.class).withAnyArguments().thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        FieldSetter.setField(mServiceInterfaceManager,
                ServiceInterfaceManager.class.getDeclaredField("sServiceInterfaceManager"),
                mServiceInterfaceManager);
        when(mServiceInterfaceManager.getMediaHmiServiceInterface())
                .thenReturn(mediaHmiServiceInterface);
        when(mServiceInterfaceManager.getRadioHmiData())
                .thenReturn(mRadioHmiData);
        when(mServiceInterfaceManager.getRadioHmiServiceInterface())
                .thenReturn(mRadioHmiServiceInterface);
        when(mServiceInterfaceManager.getMediaHmiData())
                .thenReturn(mMediaHmiData);
        when(mServiceInterfaceManager.getServiceEventManager())
                .thenReturn(mServiceEventManager);
        when(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface())
                .thenReturn(mMediaHmiSettingsServiceInterface);
        favoriteBarModelImpl = new FavoriteBarModelImpl(mFavoriteBarPresenter);
        MediaBaseModelImpl model = favoriteBarModelImpl;
        Whitebox.setInternalState(model, "mLogUtility", mock(LogUtility.class));
    }


    /**
    * @breif Method to test notifyEvent.
    */
    @Test
    public void testNotifyEvent() throws Exception {
        favoriteBarModelImpl.notifyEvent(0, "data");
    }

    /**
    * @breif Method to test switchSource.
    */
    @Test
    public void testSwitchSource() throws Exception {
        MediaKeySenseManager keySenseManager = mock(MediaKeySenseManager.class);
        when(MediaKeySenseManager.getInstance()).thenReturn(keySenseManager);
        when(keySenseManager.getKeySenseEntertainmentMuteStatus())
                .thenReturn(MediaConstants.KeySenseMuteStatus.MUTE_OFF);
        favoriteBarModelImpl.switchSource(0);
    }

    /**
    * @breif Method to test getFastSeekScrollStatus.
    */
    @Test
    public void testGetFastSeekScrollStatus() throws Exception {
        when(mRadioHmiServiceInterface.getFastSeekProgressStatus()).thenReturn(true);
        boolean result = favoriteBarModelImpl.getFastSeekScrollStatus();
        Assert.assertTrue( result);
    }

    /**
    * @breif Method to test setFastSeekScrollStatus.
    */
    @Test
    public void testSetFastSeekScrollStatus() throws Exception {
        favoriteBarModelImpl.setFastSeekScrollStatus(true);
    }

    /**
    * @breif Method to test stopSeek.
    */
    @Test
    public void testStopSeek() throws Exception {
        int result = favoriteBarModelImpl.stopSeek();
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test getSeekProgress.
    */
    @Test
    public void testGetSeekProgress() throws Exception {
        when(mRadioHmiServiceInterface.getSeekProgressStatus())
                .thenReturn(true);
        boolean result = favoriteBarModelImpl.getSeekProgress();
        Assert.assertTrue( result);
    }

    /**
    * @breif Method to test setSeekProgress.
    */
    @Test
    public void testSetSeekProgress() throws Exception {
        favoriteBarModelImpl.setSeekProgress(true);
    }

    /**
    * @breif Method to test stopTuneScan.
    */
    @Test
    public void testStopTuneScan() throws Exception {
        favoriteBarModelImpl.stopTuneScan();
    }

    /**
    * @breif Method to test cancelSeek.
    */
    @Test
    public void testCancelSeek() throws Exception {
        int result = favoriteBarModelImpl.cancelSeek();
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test setLowestIndexPreset.
    */
    @Test
    public void testSetLowestIndexPreset() throws Exception {
        favoriteBarModelImpl.setLowestIndexPreset(true);
    }

    /**
     * @breif Method to test setTouchedPresetItemPosition.
     */
    @Test
    public void test_setTouchedPresetItemPosition() throws Exception {
        favoriteBarModelImpl.setTouchedPresetItemPosition(0);
    }

    /**
    * @breif Method to test getSelectedSource.
    */
    @Test
    public void testGetSelectedSource() throws Exception {
        int result = favoriteBarModelImpl.getSelectedSource();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getSelectedSource.
     */
    @Test
    public void test_showProjection() throws Exception {
        favoriteBarModelImpl.showProjection();
    }

    /**
     * @breif Method to test getA2dpConnectionStatus.
     */
    @Test
    public void test_getA2dpConnectionStatus_disconnected() throws Exception {
        int result = favoriteBarModelImpl.getA2dpConnectionStatus(Constants.SourceType.BTA);
        Assert.assertEquals(result, IpodA2DpConnectionStatus.DISCONNECTED);
    }



    /**
    * @breif Method to test setSelectedSource.
    */
    @Test
    public void testSetSelectedSource() throws Exception {
        favoriteBarModelImpl.setSelectedSource(0);
    }

    /**
    * @breif Method to test cancelTuneScan.
    */
    @Test
    public void testCancelTuneScan() throws Exception {
        favoriteBarModelImpl.cancelTuneScan();
    }

    /**
    * @breif Method to test start.
    */
    @Test
    public void testStart() throws Exception {
        favoriteBarModelImpl.start();
    }

    /**
    * @breif Method to test stop.
    */
    @Test
    public void testStop() throws Exception {
        favoriteBarModelImpl.stop();
    }

    /**
    * @breif Method to test getEventData.
    */
    @Test
    public void testGetEventData() throws Exception {
        when(mServiceEventManager.getEventData(0))
                .thenReturn("test");
        Object result = favoriteBarModelImpl.getEventData(0);
        Assert.assertEquals("test", result);
    }

    /**
    * @breif Method to test setEventData.
    */
    @Test
    public void testSetEventData() throws Exception {
        favoriteBarModelImpl.setEventData(0, "data");
    }

    /**
    * @breif Method to test getEventObservable.
    */
    @Test
    public void testGetEventObservable() throws Exception {
        Subject subject = new Subject(0);
        when(mServiceEventManager.getObservable(0))
                .thenReturn(subject);
        Subject result = favoriteBarModelImpl.getEventObservable(0);
        Assert.assertEquals(subject, result);
    }

    /**
    * @breif Method to test getServiceInterfaceManager.
    */
    @Test
    public void testGetServiceInterfaceManager() throws Exception {
        ServiceInterfaceManager result = favoriteBarModelImpl.getServiceInterfaceManager();
        Assert.assertEquals(mServiceInterfaceManager, result);
    }

    /**
    * @breif Method to test getServiceEventManager.
    */
    @Test
    public void testGetServiceEventManager() throws Exception {
        ServiceEventManager result = favoriteBarModelImpl.getServiceEventManager();
        Assert.assertEquals(mServiceEventManager, result);
    }

    /**
    * @breif Method to test getMediaHmiServiceInterface.
    */
    @Test
    public void testGetMediaHmiServiceInterface() throws Exception {
        MediaHmiServiceInterface result = favoriteBarModelImpl.getMediaHmiServiceInterface();
        Assert.assertEquals(mediaHmiServiceInterface, result);
    }

    /**
    * @breif Method to test getMediaHmiSettingsServiceInterface.
    */
    @Test
    public void testGetMediaHmiSettingsServiceInterface() throws Exception {
        MediaHmiSettingsServiceInterface result = favoriteBarModelImpl.getMediaHmiSettingsServiceInterface();
        Assert.assertEquals(mMediaHmiSettingsServiceInterface, result);
    }

    /**
    * @breif Method to test getMediaHmiData.
    */
    @Test
    public void testGetMediaHmiData() throws Exception {
        MediaHmiData result = favoriteBarModelImpl.getMediaHmiData();
        Assert.assertEquals(mMediaHmiData, result);
    }

    /**
    * @breif Method to test getRadioHmiData.
    */
    @Test
    public void testGetRadioHmiData() throws Exception {
        RadioHmiData result = favoriteBarModelImpl.getRadioHmiData();
        Assert.assertEquals(mRadioHmiData, result);
    }

    /**
    * @breif Method to test initBaseModel.
    */
    @Test
    public void testInitBaseModel() throws Exception {
        favoriteBarModelImpl.initBaseModel(null);
    }

    /**
    * @breif Method to test observeEvent.
    */
    @Test
    public void testObserveEvent() throws Exception {
        favoriteBarModelImpl.observeEvent(0);
    }

    /**
    * @breif Method to test getCurrentSourceState.
    */
    @Test
    public void testGetCurrentSourceState() throws Exception {
        SourceStateInfo expected = new SourceStateInfo(0);
        when(mMediaHmiData.getCurrentSourceStateData())
                .thenReturn(expected);
        SourceStateInfo result = favoriteBarModelImpl.getCurrentSourceState();
        Assert.assertEquals(expected, result);
    }

    /**
    * @breif Method to test getConnectionStatus.
    */
    @Test
    public void testGetConnectionStatus() throws Exception {
        int result = favoriteBarModelImpl.getConnectionStatus(0);
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test getRadioHmiServiceInterface.
    */
    @Test
    public void testGetRadioHmiServiceInterface() throws Exception {
        RadioHmiServiceInterface result = favoriteBarModelImpl.getRadioHmiServiceInterface();
        Assert.assertEquals(mRadioHmiServiceInterface, result);
    }

    /**
    * @breif Method to test getCurrentFragment.
    */
    @Test
    public void testGetCurrentFragment() throws Exception {
        int result = favoriteBarModelImpl.getCurrentFragment();
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test setCurrentFragment.
    */
    @Test
    public void testSetCurrentFragment() throws Exception {
        favoriteBarModelImpl.setCurrentFragment(0);
    }

    /**
    * @breif Method to test getAppActiveStatus.
    */
    @Test
    public void testGetAppActiveStatus() throws Exception {
        int result = favoriteBarModelImpl.getAppActiveStatus();
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test setAppActiveStatus.
    */
    @Test
    public void testSetAppActiveStatus() throws Exception {
        favoriteBarModelImpl.setAppActiveStatus(0);
    }

    /**
    * @breif Method to test getConnectedDeviceType.
    */
    @Test
    public void testGetConnectedDeviceType() throws Exception {
        int result = favoriteBarModelImpl.getConnectedDeviceType(0);
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test getJudgementState.
    */
    @Test
    public void testGetJudgementState() throws Exception {
        int result = favoriteBarModelImpl.getJudgementState(0);
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test getCurrentSourceState2.
    */
    @Test
    public void testGetCurrentSourceState2() throws Exception {
        SourceStateInfo expected = new SourceStateInfo(0);
        when(mMediaHmiData.getCurrentSourceStateData())
            .thenReturn(expected);
        SourceStateInfo result = favoriteBarModelImpl.getCurrentSourceState();
        Assert.assertEquals(expected, result);
    }

    /**
    * @breif Method to test getConnectionStatus2.
    */
    @Test
    public void testGetConnectionStatus2() throws Exception {
        int result = favoriteBarModelImpl.getConnectionStatus(0);
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test getCurrentPlayStatus.
    */
    @Test
    public void testGetCurrentPlayStatus() throws Exception {
        int result = favoriteBarModelImpl.getCurrentPlayStatus();
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test getShuffleStatus.
    */
    @Test
    public void testGetShuffleStatus() throws Exception {
        int result = favoriteBarModelImpl.getShuffleStatus();
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test getRepeatStatus.
    */
    @Test
    public void testGetRepeatStatus() throws Exception {
        int result = favoriteBarModelImpl.getRepeatStatus();
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test play.
    */
    @Test
    public void testPlay() throws Exception {
        favoriteBarModelImpl.play();
    }

    /**
    * @breif Method to test pause.
    */
    @Test
    public void testPause() throws Exception {
        favoriteBarModelImpl.pause();
    }

    /**
    * @breif Method to test skip.
    */
    @Test
    public void testSkip() throws Exception {
        favoriteBarModelImpl.skip(0,0);
    }

    /**
    * @breif Method to test jumpToPosition.
    */
    @Test
    public void testJumpToPosition() throws Exception {
        favoriteBarModelImpl.jumpToPosition(0);
    }

    /**
    * @breif Method to test setShuffleStatus.
    */
    @Test
    public void testSetShuffleStatus() throws Exception {
        favoriteBarModelImpl.setShuffleStatus(0);
    }

    /**
    * @breif Method to test setRepeatStatus.
    */
    @Test
    public void testSetRepeatStatus() throws Exception {
        favoriteBarModelImpl.setRepeatStatus(0);
    }

    /**
    * @breif Method to test getCurrentAlbumArtPath.
    */
    @Test
    public void testGetCurrentAlbumArtPath() throws Exception {
        String test = "replaceMeWithExpectedResult";
        when(mediaHmiServiceInterface.getCurrentAlbumArt())
            .thenReturn(test);
        String result = favoriteBarModelImpl.getCurrentAlbumArtPath();
        Assert.assertEquals(test, result);
    }

    /**
    * @breif Method to test getCurrentTrackInfo.
    */
    @Test
    public void testGetCurrentTrackInfo() throws Exception {
        TrackInfo expected = new TrackInfo(new MediaMetaData("id", "albumName", 0, "albumSongName", "songUrl", "albumSongDuration", "artist", "year", "composer", "genre"), 0, 0);
        when(mediaHmiServiceInterface.getCurrentTrackInfo())
                .thenReturn(expected);
        TrackInfo result = favoriteBarModelImpl.getCurrentTrackInfo();
        Assert.assertEquals(expected, result);
    }

    /**
    * @breif Method to test getErrorStatus.
    */
    @Test
    public void testGetErrorStatus() throws Exception {
        int result = favoriteBarModelImpl.getErrorStatus();
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test getSourceOrder.
    */
    @Test
    public void testGetSourceOrder() throws Exception {
        int[] expected = {0};
        when(mediaHmiServiceInterface.getSourceItems())
            .thenReturn(expected);
        int[] result = favoriteBarModelImpl.getSourceOrder();
        Assert.assertArrayEquals(expected, result);
    }

    /**
    * @breif Method to test updateSourceOrder.
    */
    @Test
    public void testUpdateSourceOrder() throws Exception {
        favoriteBarModelImpl.updateSourceOrder(new int[]{0});
    }

    /**
    * @breif Method to test getFavoriteBarContent.
    */
    @Test
    public void testGetFavoriteBarContent() throws Exception {
        int[] expected = {0};
        when(mediaHmiServiceInterface.getFavoriteSources())
            .thenReturn(expected);
        int[] result = favoriteBarModelImpl.getFavoriteBarContent();
        Assert.assertArrayEquals(expected, result);
    }

    /**
    * @breif Method to test updateFavoriteBarSources.
    */
    @Test
    public void testUpdateFavoriteBarSources() throws Exception {
        favoriteBarModelImpl.updateFavoriteBarSources(new int[]{0});
    }

    /**
    * @breif Method to test seekMedia.
    */
    @Test
    public void testSeekMedia() throws Exception {
        favoriteBarModelImpl.seekMedia(null);
    }

    /**
    * @breif Method to test changeWaveBand.
    */
    @Test
    public void testChangeWaveBand() {
        favoriteBarModelImpl.notifyEvent(AIDL_NOTIFY_CHANGE_WAVE_BAND, null);
    }

    /**
    * @breif Method to test deviceConnect.
    */
    @Test
    public void testDeviceConnect() {
        favoriteBarModelImpl.notifyEvent(AIDL_NOTIFY_DEVICE_CONNECT, null);
    }

    /**
    * @breif Method to test radioSeekComplete.
    */
    @Test
    public void testRadioSeekComplete() {
        favoriteBarModelImpl.notifyEvent(AIDL_NOTIFY_RADIO_SEEK_COMPLETE, new Bundle());
    }

    /**
    * @breif Method to test tuneComplete.
    */
    @Test
    public void testTuneComplete() {
        favoriteBarModelImpl.notifyEvent(AIDL_NOTIFY_TUNE_COMPLETE, null);
    }

    /**
    * @breif Method to test tuneScanComplete.
    */
    @Test
    public void testTuneScanComplete() {
        favoriteBarModelImpl.notifyEvent(AIDL_NOTIFY_TUNE_SCAN_COMPLETE, new Bundle());
    }

    /**
    * @breif Method to test source.
    */
    @Test
    public void testSource() {
        MediaKeySenseManager keySenseManager = mock(MediaKeySenseManager.class);
        when(MediaKeySenseManager.getInstance()).thenReturn(keySenseManager);
        when(keySenseManager.getKeySenseEntertainmentMuteStatus())
                .thenReturn(MediaConstants.KeySenseMuteStatus.MUTE_OFF);
        favoriteBarModelImpl.switchSource(Constants.SourceType.SIRIUS_XM);
    }

    /**
    * @breif Method to test notifySourceStateChange.
    */
    @Test
    public void testNotifySourceStateChange(){
        favoriteBarModelImpl.notifyEvent(AIDL_NOTIFY_SOURCE_STATE_CHANGE,
                new SourceStateInfo(0));
    }
}