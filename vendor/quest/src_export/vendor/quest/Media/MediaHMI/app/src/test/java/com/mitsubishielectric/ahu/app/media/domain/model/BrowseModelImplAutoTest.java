/**
 * @file        BrowseModelImplAutoTest.java
 * @brief       This file contains test implementation of BrowseModelImpl class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Jinu J
 */
package com.mitsubishielectric.ahu.app.media.domain.model;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.Subject;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.IMediaServiceRequests;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IBrowsePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IAuxPlayingPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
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

import java.lang.reflect.Field;
import java.util.ArrayList;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.method;

/**
 * @brief Test for BrowseModelImpl class
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, ServiceInterfaceManager.class,
        IMediaServiceRequests.class, BrowseModelImpl.class, MediaBaseModelImpl.class})

public class BrowseModelImplAutoTest  {


    /**
     * Variable to store mock object of IBrowsePresenter
     */
    @Mock
    IBrowsePresenter mBrowsePresenter;
    /**
     * Variable to store mock object of IMediaBasePresenter
     */
    @Mock
    IMediaBasePresenter mMediaBasePresenter;
    /**
     * Variable to store mock object of ArrayList<Integer>
     */

    ArrayList<Integer> mEventList =new ArrayList<>();
    /**
     * Variable to store mock object of BrowseModelImpl
     */
    @InjectMocks
    BrowseModelImpl browseModelImpl;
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
     * Variable to store mock object of MediaHmiData
     */
    @Mock
    MediaHmiData mMediaHmiData;
    /**
     * Variable to store mock object of MediaHmiServiceInterface
     */
    @Mock
    MediaHmiServiceInterface mMediaHmiServiceInterface;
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
        MediaBaseModelImpl model = browseModelImpl;
        Whitebox.setInternalState(model, "mLogUtility", mock(LogUtility.class));

    }

    /**
     * @breif Method to test notifyEvent.
     */
    @Test
    public void testNotifyEvent() throws Exception {
        browseModelImpl.notifyEvent(0, "data");
    }

    /**
     * @breif Method to test getIndexingStatus.
     */
    @Test
    public void testGetIndexingStatus() throws Exception {
        MediaIndexingStatus expected = mock(MediaIndexingStatus.class);
        when(mMediaHmiData.getIndexingStatus())
                .thenReturn(expected);
        MediaIndexingStatus result = browseModelImpl.getIndexingStatus();

        Assert.assertEquals(expected, result);
    }

    /**
     * @breif Method to test playConfirmationTone.
     */
    @Test
    public void testPlayConfirmationTone() throws Exception {
        browseModelImpl.playConfirmationTone(0);
    }

    /**
     * @breif Method to test stopSeek.
     */
    @Test
    public void testStopSeek() throws Exception {
        int result = browseModelImpl.stopSeek();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getSeekProgress.
     */
    @Test
    public void testGetSeekProgress() throws Exception {
        when(mRadioHmiServiceInterface.getSeekProgressStatus()).thenReturn(true);
        boolean result = browseModelImpl.getSeekProgress();
        Assert.assertTrue( result);
    }

    /**
     * @breif Method to test getFastSeekProgress.
     */
    @Test
    public void testGetFastSeekProgress() throws Exception {
        when(mRadioHmiServiceInterface.getFastSeekProgressStatus())
                .thenReturn(true);
        boolean result = browseModelImpl.getFastSeekProgress();
        Assert.assertTrue( result);
    }

    /**
     * @breif Method to test stopTuneScan.
     */
    @Test
    public void testStopTuneScan() throws Exception {
        browseModelImpl.stopTuneScan();
    }

    /**
     * @brief Private Method to set private data member.
     */
    private  void setPrivateField(Object field,String fieldname) throws Exception {
        Field privateField=BrowseModelImpl.class.getSuperclass().getDeclaredField(fieldname);
        privateField.setAccessible(true);
        privateField.set(browseModelImpl,field);
    }

    /**
     * @breif Method to test getCurrentSourceState.
     */
    @Test
    public void testGetCurrentSourceState() throws Exception {
        SourceStateInfo expected = new SourceStateInfo(0);
        when(mMediaHmiData.getCurrentSourceStateData())
                .thenReturn(expected);
        SourceStateInfo result = browseModelImpl.getCurrentSourceState();
        Assert.assertEquals(expected, result);
    }

    /**
     * @breif Method to test getConnectionStatus.
     */
    @Test
    public void testGetConnectionStatus() throws Exception {
        int result = browseModelImpl.getConnectionStatus(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getRadioStationInfo.
     */
    @Test
    public void testGetRadioStationInfo() throws Exception {
        StationInfo station=new StationInfo();
        when(mRadioHmiServiceInterface.getCurrentStationInfo())
                .thenReturn(station);
        StationInfo result = browseModelImpl.getRadioStationInfo();
        Assert.assertEquals(station, result);
    }

    /**
     * @breif Method to test getJudgementState.
     */
    @Test
    public void testGetJudgementState() throws Exception {
        int result = browseModelImpl.getJudgementState(0);
        Assert.assertEquals(0, result);
    }

    @Test
    public void testGetCurrentSourceState2() throws Exception {
        SourceStateInfo stateInfo=mock(SourceStateInfo.class);
        when(mMediaHmiData.getCurrentSourceStateData())
                .thenReturn(stateInfo);
        SourceStateInfo result = browseModelImpl.getCurrentSourceState();
        Assert.assertEquals(stateInfo, result);
    }

    /**
     * @breif Method to test getConnectionStatus2.
     */
    @Test
    public void testGetConnectionStatus2() throws Exception {
        int result = browseModelImpl.getConnectionStatus(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getCurrentPlayStatus.
     */
    @Test
    public void testGetCurrentPlayStatus() throws Exception {
        int result = browseModelImpl.getCurrentPlayStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getCurrentAlbumArtPath.
     */
    @Test
    public void testGetCurrentAlbumArtPath() throws Exception {
        when(mMediaHmiServiceInterface.getCurrentAlbumArt())
                .thenReturn("Test");
        String result = browseModelImpl.getCurrentAlbumArtPath();
        Assert.assertEquals("Test", result);
    }

    /**
     * @breif Method to test getCurrentTrackInfo.
     */
    @Test
    public void testGetCurrentTrackInfo() throws Exception {
        TrackInfo trackInfo=new TrackInfo(new MediaMetaData("id",
                "albumName", 0,
                "albumSongName", "songUrl",
                "albumSongDuration", "artist",
                "year", "composer", "genre"),
                0, 0);
        when(mMediaHmiServiceInterface.getCurrentTrackInfo())
                .thenReturn(trackInfo);
        TrackInfo result = browseModelImpl.getCurrentTrackInfo();
        Assert.assertEquals(trackInfo, result);
    }

    /**
     * @breif Method to test getErrorStatus.
     */
    @Test
    public void testGetErrorStatus() throws Exception {
        int result = browseModelImpl.getErrorStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test sourceStateChange.
     */
    @Test
    public void testSourceStateChange() throws Exception {
        SourceStateInfo sourceStateInfo=mock(SourceStateInfo.class);
        Field privateField=browseModelImpl.getClass().getDeclaredField("mBrowsePresenter");
        privateField.setAccessible(true);
        privateField.set(browseModelImpl,mBrowsePresenter);
        browseModelImpl.notifyEvent(AIDL_NOTIFY_SOURCE_STATE_CHANGE, sourceStateInfo);

    }

    /**
     * @breif Method to test notify indexing status.
     */
    @Test
    public void test_notify_indexing_status() throws Exception {
        Field privateField=browseModelImpl.getClass().getDeclaredField("mBrowsePresenter");
        privateField.setAccessible(true);
        privateField.set(browseModelImpl,mBrowsePresenter);
        MediaIndexingStatus indexingStatus = new MediaIndexingStatus(
                Constants.IndexingStatus.STARTED, MediaConstants.CONST_ZERO);
        browseModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS,
                indexingStatus);
    }

    /**
     * @breif Method to test notifyLoadInitialBrowseScreen.
     */
    @Test
    public void test_notify_notifyLoadInitialBrowseScreen() throws Exception {
        Field privateField=browseModelImpl.getClass().getDeclaredField("mBrowsePresenter");
        privateField.setAccessible(true);
        privateField.set(browseModelImpl,mBrowsePresenter);
        browseModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_LOAD_INITIAL_BROWSE_SCREEN,
                null);
    }

    /**
     * @breif Method to test deviceConnect.
     */
    @Test
    public void testDeviceConnect() throws Exception{

        Field privateField=browseModelImpl.getClass().getDeclaredField("mBrowsePresenter");
        privateField.setAccessible(true);
        privateField.set(browseModelImpl,mBrowsePresenter);
        browseModelImpl.notifyEvent(AIDL_NOTIFY_DEVICE_CONNECT, null);

    }

    /**
     * @breif Method to test changeWaveBand.
     */
    @Test
    public void testChangeWaveBand() throws Exception {

        Field privateField=browseModelImpl.getClass().getDeclaredField("mBrowsePresenter");
        privateField.setAccessible(true);
        privateField.set(browseModelImpl,mBrowsePresenter);
        browseModelImpl.notifyEvent(AIDL_NOTIFY_CHANGE_WAVE_BAND, any());

    }
}