/**
 * @file       AuxPlayingModelImplTest.java
 * @brief      This file contains test implementation of AuxPlayingModelImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jimmy venattu
 */
package com.mitsubishielectric.ahu.app.media.domain.model.media;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.Subject;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.SourceSelectionModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IAuxPlayingPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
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
import org.robolectric.annotation.Config;

import java.util.ArrayList;

import static org.mockito.Mockito.*;

/**
 * @brief Test for AuxPlayingModelImplTest class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({AuxPlayingModelImpl.class, LogUtility.class})

public class AuxPlayingModelImplTest {
    /**
     * Variable to store mock object of AuxPlayingModelImpl
     */
    AuxPlayingModelImpl mAuxPlayingModelImpl;

    @Mock
    IAuxPlayingPresenter mAuxPlayingPresenter;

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

    /**
     * Mock variable to store the object of TrackInfo
     **/
    @Mock
    private TrackInfo mTrackInfo;

    /**
     * Mock variable to store the object of DeviceConnectionInfo
     **/
    @Mock
    private DeviceConnectionInfo mDeviceConnectionInfo;

    /**
     * Mock variable to store the object of MediaIndexingStatus
     **/
    @Mock
    private MediaIndexingStatus mMediaIndexingStatus;

    @Mock
    LogUtility logUtility;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setUp() throws NoSuchFieldException {
        PowerMockito.mockStatic(LogUtility.class);
        MockitoAnnotations.initMocks(this);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID)).thenReturn(logUtility);
        mAuxPlayingModelImpl = new AuxPlayingModelImpl(mAuxPlayingPresenter);
        FieldSetter.setField(mServiceInterfaceManager,
                ServiceInterfaceManager.class.getDeclaredField("sServiceInterfaceManager"),
                mServiceInterfaceManager);
        when(mServiceInterfaceManager.getRadioHmiServiceInterface())
                .thenReturn(mRadioHmiServiceInterface);
        when(mServiceInterfaceManager.getRadioHmiData())
                .thenReturn(mRadioHmiData);
        when(mServiceInterfaceManager.getMediaHmiData())
                .thenReturn(mMediaHmiData);
        when(mServiceInterfaceManager.getMediaHmiServiceInterface())
                .thenReturn(mMediaHmiServiceInterface);
        when(mServiceInterfaceManager.getServiceEventManager())
                .thenReturn(mServiceEventManager);
        when(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface())
                .thenReturn(mMediaHmiSettingsServiceInterface);
    }

    /**
     * @brief Method to test notifyEvent default()
     */
    @Test
    public void testNotifyEvent_default() throws Exception {
        mAuxPlayingModelImpl.notifyEvent(MediaConstants.CONST_ZERO, "data");
    }

    /**
     * @brief Method to test notifyEvent trackChange()
     */
    @Test
    public void testNotifyEvent_trackChange() throws Exception {
        mAuxPlayingModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE, mTrackInfo);
    }

    /**
     * @brief Method to test notifyEvent deviceConnect()
     */
    @Test
    public void testNotifyEvent_deviceConnect() throws Exception {
        mAuxPlayingModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT, mDeviceConnectionInfo);
    }

    /**
     * @brief Method to test notifyEvent fileError()
     */
    @Test
    public void testNotifyEvent_fileError() throws Exception {
        mAuxPlayingModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_FILE_ERROR, MediaConstants.CONST_ONE);
    }

    /**
     * @brief Method to test notifyEvent indexingStatus()
     */
    @Test
    public void testNotifyEvent_indexingStatus() throws Exception {
        mAuxPlayingModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS, mMediaIndexingStatus);
    }

    /**
     * @brief Method to test notifyEvent coverArtPath()
     */
    @Test
    public void testNotifyEvent_coverArtPath() throws Exception {
        mAuxPlayingModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_COVER_ART_PATH, "CoverArtPath");
    }

    /**
     * @brief Method to test getCurrentTrackInfo()
     */
    @Test
    public void testGetCurrentTrackInfo() throws Exception {
        when(mAuxPlayingModelImpl.getCurrentTrackInfo())
                .thenReturn(mTrackInfo);
        TrackInfo result = mAuxPlayingModelImpl.getCurrentTrackInfo();
        Assert.assertEquals(mTrackInfo, result);
    }

    /**
     * @brief Method to test getDeviceName()
     */
    @Test
    public void testGetDeviceName() throws Exception {
        when(mAuxPlayingModelImpl.getDeviceName(MediaConstants.CONST_ONE))
                .thenReturn("DeviceName");
        String result = mAuxPlayingModelImpl.getDeviceName(MediaConstants.CONST_ONE);
        Assert.assertEquals("DeviceName", result);
    }

    /**
     * @brief Method to test getCurrentAlbumArtPath()
     */
    @Test
    public void testGetCurrentAlbumArtPath() throws Exception {
        when(mAuxPlayingModelImpl.getCurrentAlbumArtPath())
                .thenReturn("DeviceName");
        String result = mAuxPlayingModelImpl.getCurrentAlbumArtPath();
        Assert.assertEquals("DeviceName", result);
    }

    /**
     * @brief Method to test getErrorStatus()
     */
    @Test
    public void testGetErrorStatus() throws Exception {
        int result = mAuxPlayingModelImpl.getErrorStatus();
        Assert.assertEquals(MediaConstants.CONST_ZERO, result);
    }

    /**
     * @brief Method to test getIndexingStatus()
     */
    @Test
    public void testGetIndexingStatus() throws Exception {
        when(mAuxPlayingModelImpl.getIndexingStatus())
                .thenReturn(mMediaIndexingStatus);
        MediaIndexingStatus result = mAuxPlayingModelImpl.getIndexingStatus();
        Assert.assertEquals(mMediaIndexingStatus, result);
    }

    /**
     * @brief Method to test getEventData()
     */
    @Test
    public void testGetEventData() throws Exception {
        Object expected = new Object();
        when(mAuxPlayingModelImpl.getEventData(MediaConstants.CONST_ONE))
                .thenReturn(expected);
        Object result = mAuxPlayingModelImpl.getEventData(MediaConstants.CONST_ONE);
        Assert.assertEquals(expected, result);
    }

    /**
     * @brief Method to test setEventData()
     */
    @Test
    public void testSetEventData() throws Exception {
        mAuxPlayingModelImpl.setEventData(0, "data");
    }

    /**
     * @brief Method to test getEventObservable()
     */
    @Test
    public void testGetEventObservable() throws Exception {
        Subject expected = new Subject(MediaConstants.DIGIT_ONE);
        when(mAuxPlayingModelImpl.getEventObservable(MediaConstants.CONST_ONE))
                .thenReturn(expected);
        Subject result = mAuxPlayingModelImpl.getEventObservable(MediaConstants.CONST_ONE);
        Assert.assertEquals(expected, result);
    }

    /**
     * @brief Method to test getServiceEventManager()
     */
    @Test
    public void testGetServiceEventManager() throws Exception {
        when(mAuxPlayingModelImpl.getServiceEventManager())
                .thenReturn(mServiceEventManager);
        ServiceEventManager result = mAuxPlayingModelImpl.getServiceEventManager();
        Assert.assertEquals(mServiceEventManager, result);
    }

    /**
     * @brief Method to test getMediaHmiServiceInterface()
     */
    @Test
    public void testGetMediaHmiServiceInterface() throws Exception {
        when(mAuxPlayingModelImpl.getMediaHmiServiceInterface())
                .thenReturn(mMediaHmiServiceInterface);
        MediaHmiServiceInterface result = mAuxPlayingModelImpl.getMediaHmiServiceInterface();
        Assert.assertEquals(mMediaHmiServiceInterface, result);
    }

    /**
     * @brief Method to test initBaseModel()
     */
    @Test
    public void testInitBaseModel() throws Exception {
        mAuxPlayingModelImpl.initBaseModel(null);
    }

    /**
     * @brief Method to test observeEvent()
     */
    @Test
    public void testObserveEvent() throws Exception {
        mAuxPlayingModelImpl.observeEvent(0);
    }

    /**
     * @brief Method to test getConnectionStatus()
     */
    @Test
    public void testGetConnectionStatus() throws Exception {
        int result = mAuxPlayingModelImpl.getConnectionStatus(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getCurrentFragment()
     */
    @Test
    public void testGetCurrentFragment() throws Exception {
        int result = mAuxPlayingModelImpl.getCurrentFragment();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setCurrentFragment()
     */
    @Test
    public void testSetCurrentFragment() throws Exception {
        mAuxPlayingModelImpl.setCurrentFragment(0);
    }

    /**
     * @brief Method to test getAppActiveStatus()
     */
    @Test
    public void testGetAppActiveStatus() throws Exception {
        int result = mAuxPlayingModelImpl.getAppActiveStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setAppActiveStatus()
     */
    @Test
    public void testSetAppActiveStatus() throws Exception {
        mAuxPlayingModelImpl.setAppActiveStatus(0);
    }

    /**
     * @brief Method to test getConnectedDeviceType()
     */
    @Test
    public void testGetConnectedDeviceType() throws Exception {
        int result = mAuxPlayingModelImpl.getConnectedDeviceType(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getJudgementState()
     */
    @Test
    public void testGetJudgementState() throws Exception {
        int result = mAuxPlayingModelImpl.getJudgementState(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test playConfirmationTone()
     */
    @Test
    public void testPlayConfirmationTone() throws Exception {
        mAuxPlayingModelImpl.playConfirmationTone(0);
    }

    /**
     * @brief Method to test getProjectionType()
     */
    @Test
    public void testGetProjectionType() throws Exception {
        int result = mAuxPlayingModelImpl.getProjectionType(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test requestRadioMuteState()
     */
    @Test
    public void testRequestRadioMuteState() throws Exception {
        int result = mAuxPlayingModelImpl.requestRadioMuteState();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test changeRadioMute()
     */
    @Test
    public void testChangeRadioMute() throws Exception {
        mAuxPlayingModelImpl.changeRadioMute(0);
    }

    /**
     * @brief Method to test getFm2Presence()
     */
    @Test
    public void testGetFm2Presence() throws Exception {
        int result = mAuxPlayingModelImpl.getFm2Presence();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getPhoneCallActiveState()
     */
    @Test
    public void testGetPhoneCallActiveState() throws Exception {
        int result = mAuxPlayingModelImpl.getPhoneCallActiveState();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setSxmNotificationScreen()
     */
    @Test
    public void testSetSxmNotificationScreen() throws Exception {
        mAuxPlayingModelImpl.setSxmNotificationScreen("sxmNotificationScreen");
    }


    /**
     * @brief Method to test getConnectionStatus()
     */
    @Test
    public void testGetConnectionStatus2() throws Exception {
        int result = mAuxPlayingModelImpl.getConnectionStatus(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getCurrentPlayStatus()
     */
    @Test
    public void testGetCurrentPlayStatus() throws Exception {
        int result = mAuxPlayingModelImpl.getCurrentPlayStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getShuffleStatus()
     */
    @Test
    public void testGetShuffleStatus() throws Exception {
        int result = mAuxPlayingModelImpl.getShuffleStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getRepeatStatus()
     */
    @Test
    public void testGetRepeatStatus() throws Exception {
        int result = mAuxPlayingModelImpl.getRepeatStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test switchSource()
     */
    @Test
    public void testSwitchSource() throws Exception {
        mAuxPlayingModelImpl.switchSource(0);
    }

    /**
     * @brief Method to test play()
     */
    @Test
    public void testPlay() throws Exception {
        mAuxPlayingModelImpl.play();
    }

    /**
     * @brief Method to test pause()
     */
    @Test
    public void testPause() throws Exception {
        mAuxPlayingModelImpl.pause();
    }

    /**
     * @brief Method to test skip()
     */
    @Test
    public void testSkip() throws Exception {
        mAuxPlayingModelImpl.skip(0, 0);
    }

    /**
     * @brief Method to test jumpToPosition()
     */
    @Test
    public void testJumpToPosition() throws Exception {
        mAuxPlayingModelImpl.jumpToPosition(0);
    }

    /**
     * @brief Method to test setShuffleStatus()
     */
    @Test
    public void testSetShuffleStatus() throws Exception {
        mAuxPlayingModelImpl.setShuffleStatus(0);
    }

    /**
     * @brief Method to test setRepeatStatus()
     */
    @Test
    public void testSetRepeatStatus() throws Exception {
        mAuxPlayingModelImpl.setRepeatStatus(0);
    }


    /**
     * @brief Method to test updateSourceOrder()
     */
    @Test
    public void testUpdateSourceOrder() throws Exception {
        mAuxPlayingModelImpl.updateSourceOrder(new int[]{0});
    }

    /**
     * @brief Method to test updateFavoriteBarSources()
     */
    @Test
    public void testUpdateFavoriteBarSources() throws Exception {
        mAuxPlayingModelImpl.updateFavoriteBarSources(new int[]{0});
    }

    /**
     * @brief Method to test seekMedia()
     */
    @Test
    public void testSeekMedia() throws Exception {
        mAuxPlayingModelImpl.seekMedia(null);
    }

}