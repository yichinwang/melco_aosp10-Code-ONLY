/**
 * @file        SourceSelectionModelImplAutoTest.java
 * @brief       This file contains test implementation of SourceSelectionModelImpl class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */
package com.mitsubishielectric.ahu.app.media.domain.model;

import com.mitsubishielectric.ahu.app.media.common.utilities.Subject;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.ISourceSelectionPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IAuxPlayingPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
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
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_ACTIVE_CHANGED;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.support.membermodification.MemberMatcher.method;

/**
 * @brief Test for SourceSelectionModelImpl class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, MediaBaseModelImpl.class, ServiceInterfaceManager.class})
public class SourceSelectionModelImplAutoTest {
    /**
     * Variable to store mock object of ISourceSelectionPresenter
     */
    @Mock
    ISourceSelectionPresenter mSourceSelectionPresenter;
    /**
     * Variable to store mock object of IMediaBasePresenter
     */
    @Mock
    IMediaBasePresenter mMediaBasePresenter;
    /**
     * Variable to store mock object of ArrayList
     */
    @Mock
    ArrayList<Integer> mEventList;
    /**
     * Variable to store mock object of SourceSelectionModelImpl
     */
    SourceSelectionModelImpl sourceSelectionModelImpl;
    /**
     * Variable to store mock object of ServiceInterfaceManager
     */
    @Mock
    ServiceInterfaceManager mServiceInterfaceManager;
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
     * Variable to store mock object of MediaHmiServiceInterface
     */
    @Mock
    MediaHmiServiceInterface mMediaHmiServiceInterface;
    /**
     * Variable to store mock object of MediaHmiData
     */
    @Mock
    MediaHmiData mMediaHmiData;
    /**
     * Variable to store mock object of mServiceEventManager
     */
    @Mock
    ServiceEventManager mServiceEventManager;
    /**
     * Variable to store mock object of MediaHmiSettingsServiceInterface
     */
    @Mock
    MediaHmiSettingsServiceInterface mMediaHmiSettingsServiceInterface;


    @Before
    public void setUp() throws NoSuchFieldException {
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
        sourceSelectionModelImpl = new SourceSelectionModelImpl(mSourceSelectionPresenter);
    }


    @Test
    public void testNotifyEvent() throws Exception {
        sourceSelectionModelImpl.notifyEvent(0, "data");
    }

    @Test
    public void testSwitchSource() throws Exception {
        sourceSelectionModelImpl.switchSource(Constants.SourceType.SIRIUS_XM);
    }

    @Test
    public void testPlayConfirmationTone() throws Exception {
        sourceSelectionModelImpl.playConfirmationTone(0);
    }

    @Test
    public void testGetSeekProgress() throws Exception {
        when(sourceSelectionModelImpl.getSeekProgress())
                .thenReturn(true);
        boolean result = sourceSelectionModelImpl.getSeekProgress();
        Assert.assertEquals(result, true);
    }

    @Test
    public void testSetSeekProgress() throws Exception {
        sourceSelectionModelImpl.setSeekProgress(true);
    }

    @Test
    public void testCancelSeek() throws Exception {
        int result = sourceSelectionModelImpl.cancelSeek();
        Assert.assertEquals(0, result);
    }

    @Test
    public void testGetFastSeekProgress() throws Exception {
        when(sourceSelectionModelImpl.getFastSeekProgress())
                .thenReturn(true);
        boolean result = sourceSelectionModelImpl.getFastSeekProgress();
        Assert.assertEquals(result, true);
    }

    @Test
    public void testSetFastSeekProgress() throws Exception {
        sourceSelectionModelImpl.setFastSeekProgress(true);
    }

    @Test
    public void testCancelTuneScan() throws Exception {
        sourceSelectionModelImpl.cancelTuneScan();
    }

    @Test
    public void testStart() throws Exception {
        sourceSelectionModelImpl.start();
    }

    @Test
    public void testStop() throws Exception {
        sourceSelectionModelImpl.stop();
    }

    @Test
    public void testGetEventData() throws Exception {
        String replaceMeWithExpectedResult = "replaceMeWithExpectedResult";
        when(mServiceEventManager.getEventData(0))
                .thenReturn(replaceMeWithExpectedResult);
        Object result = sourceSelectionModelImpl.getEventData(0);
        Assert.assertEquals(replaceMeWithExpectedResult, result);
    }

    @Test
    public void testSetEventData() throws Exception {
        sourceSelectionModelImpl.setEventData(0, "data");
    }

    @Test
    public void testGetEventObservable() throws Exception {
        Subject expected = new Subject(0);
        when(mServiceEventManager.getObservable(0))
                .thenReturn(expected);
        Subject result = sourceSelectionModelImpl.getEventObservable(0);
        Assert.assertEquals(expected, result);
    }

    @Test
    public void testGetServiceInterfaceManager() throws Exception {
        ServiceInterfaceManager result = sourceSelectionModelImpl.getServiceInterfaceManager();
        Assert.assertEquals(mServiceInterfaceManager, result);
    }

    @Test
    public void testGetServiceEventManager() throws Exception {
        ServiceEventManager result = sourceSelectionModelImpl.getServiceEventManager();
        Assert.assertEquals(mServiceEventManager, result);
    }

    @Test
    public void testGetMediaHmiServiceInterface() throws Exception {
        MediaHmiServiceInterface result = sourceSelectionModelImpl.getMediaHmiServiceInterface();
        Assert.assertEquals(mMediaHmiServiceInterface, result);
    }

    @Test
    public void testGetMediaHmiSettingsServiceInterface() throws Exception {
        MediaHmiSettingsServiceInterface result = sourceSelectionModelImpl.getMediaHmiSettingsServiceInterface();
        Assert.assertEquals(mMediaHmiSettingsServiceInterface, result);
    }

    @Test
    public void testGetMediaHmiData() throws Exception {
        MediaHmiData result = sourceSelectionModelImpl.getMediaHmiData();
        Assert.assertEquals(mMediaHmiData, result);
    }

    @Test
    public void testGetRadioHmiData() throws Exception {
        RadioHmiData result = sourceSelectionModelImpl.getRadioHmiData();
        Assert.assertEquals(mRadioHmiData, result);
    }

    @Test
    public void testInitBaseModel() throws Exception {
        sourceSelectionModelImpl.initBaseModel(null);
    }

    @Test
    public void testObserveEvent() throws Exception {
        sourceSelectionModelImpl.observeEvent(0);
    }

    @Test
    public void testGetCurrentSourceState() throws Exception {
        SourceStateInfo expected = new SourceStateInfo(0);
        when(mMediaHmiData.getCurrentSourceStateData())
                .thenReturn(expected);
        SourceStateInfo result = sourceSelectionModelImpl.getCurrentSourceState();
        Assert.assertEquals(expected, result);
    }

    @Test
    public void testGetConnectionStatus() throws Exception {
        int result = sourceSelectionModelImpl.getConnectionStatus(0);
        Assert.assertEquals(0, result);
    }

    @Test
    public void testGetRadioHmiServiceInterface() throws Exception {
        RadioHmiServiceInterface result = sourceSelectionModelImpl.getRadioHmiServiceInterface();
        Assert.assertEquals(mRadioHmiServiceInterface, result);
    }

    @Test
    public void testGetRadioStationInfo() throws Exception {
        StationInfo expected = new StationInfo();
        when(mRadioHmiServiceInterface.getCurrentStationInfo())
                .thenReturn(expected);
        StationInfo result = sourceSelectionModelImpl.getRadioStationInfo();
        Assert.assertEquals(expected, result);
    }

    @Test
    public void testGetCurrentFragment() throws Exception {
        int result = sourceSelectionModelImpl.getCurrentFragment();
        Assert.assertEquals(0, result);
    }

    @Test
    public void testSetCurrentFragment() throws Exception {
        sourceSelectionModelImpl.setCurrentFragment(0);
    }

    @Test
    public void testGetAppActiveStatus() throws Exception {
        int result = sourceSelectionModelImpl.getAppActiveStatus();
        Assert.assertEquals(0, result);
    }

    @Test
    public void testSetAppActiveStatus() throws Exception {
        sourceSelectionModelImpl.setAppActiveStatus(0);
    }

    @Test
    public void testGetConnectedDeviceType() throws Exception {
        int result = sourceSelectionModelImpl.getConnectedDeviceType(0);
        Assert.assertEquals(0, result);
    }

    @Test
    public void testGetJudgementState() throws Exception {
        int result = sourceSelectionModelImpl.getJudgementState(0);
        Assert.assertEquals(0, result);
    }

    @Test
    public void testGetCurrentSourceState2() throws Exception {
        SourceStateInfo expected = new SourceStateInfo(0);
        when(mMediaHmiData.getCurrentSourceStateData())
                .thenReturn(expected);
        SourceStateInfo result = sourceSelectionModelImpl.getCurrentSourceState();
        Assert.assertEquals(expected, result);
    }

    @Test
    public void testGetConnectionStatus2() throws Exception {
        int result = sourceSelectionModelImpl.getConnectionStatus(0);
        Assert.assertEquals(0, result);
    }

    @Test
    public void testGetCurrentPlayStatus() throws Exception {
        int result = sourceSelectionModelImpl.getCurrentPlayStatus();
        Assert.assertEquals(0, result);
    }

    @Test
    public void testGetShuffleStatus() throws Exception {
        int result = sourceSelectionModelImpl.getShuffleStatus();
        Assert.assertEquals(0, result);
    }

    @Test
    public void testGetRepeatStatus() throws Exception {
        int result = sourceSelectionModelImpl.getRepeatStatus();
        Assert.assertEquals(0, result);
    }

    @Test
    public void testPlay() throws Exception {
        sourceSelectionModelImpl.play();
    }

    @Test
    public void testPause() throws Exception {
        sourceSelectionModelImpl.pause();
    }
    @Test
    public void testJumpToPosition() throws Exception {
        sourceSelectionModelImpl.jumpToPosition(0);
    }

    @Test
    public void testSetShuffleStatus() throws Exception {
        sourceSelectionModelImpl.setShuffleStatus(0);
    }

    @Test
    public void testSetRepeatStatus() throws Exception {
        sourceSelectionModelImpl.setRepeatStatus(0);
    }

    @Test
    public void testGetCurrentAlbumArtPath() throws Exception {
        String replaceMeWithExpectedResult = "replaceMeWithExpectedResult";
        when(mMediaHmiServiceInterface.getCurrentAlbumArt())
                .thenReturn(replaceMeWithExpectedResult);
        String result = sourceSelectionModelImpl.getCurrentAlbumArtPath();
        Assert.assertEquals(replaceMeWithExpectedResult, result);
    }

    @Test
    public void testGetCurrentTrackInfo() throws Exception {
        TrackInfo expected = new TrackInfo(new MediaMetaData("id", "albumName", 0, "albumSongName", "songUrl", "albumSongDuration", "artist", "year", "composer", "genre"), 0, 0);
        when(mMediaHmiServiceInterface.getCurrentTrackInfo())
                .thenReturn(expected);
        TrackInfo result = sourceSelectionModelImpl.getCurrentTrackInfo();
        Assert.assertEquals(expected, result);
    }

    @Test
    public void testGetErrorStatus() throws Exception {
        int result = sourceSelectionModelImpl.getErrorStatus();
        Assert.assertEquals(0, result);
    }

    @Test
    public void testGetSourceOrder() throws Exception {
        int[] expecteds = {0};
        when(mMediaHmiServiceInterface.getSourceItems())
                .thenReturn(expecteds);
        int[] result = sourceSelectionModelImpl.getSourceOrder();
        Assert.assertArrayEquals(expecteds, result);
    }

    @Test
    public void testUpdateSourceOrder() throws Exception {
        sourceSelectionModelImpl.updateSourceOrder(new int[]{0});
    }

    @Test
    public void testGetFavoriteBarContent() throws Exception {
        int[] expecteds = {0};
        when(mMediaHmiServiceInterface.getFavoriteSources())
                .thenReturn(expecteds);
        int[] result = sourceSelectionModelImpl.getFavoriteBarContent();
        Assert.assertArrayEquals(expecteds, result);
    }

    @Test
    public void testUpdateFavoriteBarSources() throws Exception {
        sourceSelectionModelImpl.updateFavoriteBarSources(new int[]{0});
    }

    @Test
    public void testSeekMedia() throws Exception {
        sourceSelectionModelImpl.seekMedia(null);
    }

    @Test
    public void testNotifyRadioActiveChanged(){
        sourceSelectionModelImpl.notifyEvent(AIDL_NOTIFY_RADIO_ACTIVE_CHANGED,null);
    }

    @Test
    public void testStopTuneScan() throws Exception {
        sourceSelectionModelImpl.stopTuneScan();
    }

    @Test
    public void testStopSeek() throws Exception {
        int result = sourceSelectionModelImpl.stopSeek();
        Assert.assertEquals(0, result);
    }
}