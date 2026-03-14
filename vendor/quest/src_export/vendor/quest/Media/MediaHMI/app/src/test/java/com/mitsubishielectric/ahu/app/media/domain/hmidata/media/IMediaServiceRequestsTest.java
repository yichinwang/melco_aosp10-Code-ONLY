/**
 * @file       IMediaServiceRequestsTest.java
 * @brief      This file contains implementation of IMediaServiceRequestsTest class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jinu J
 */
package com.mitsubishielectric.ahu.app.media.domain.hmidata.media;

import android.os.Handler;

import com.mitsubishielectric.ahu.app.media.common.utilities.Subject;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.hmi.support.apps.ApplicationSupport;
import com.mitsubishielectric.ahu.hmi.support.volume.VolumeManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IExternalInputKeyCallback;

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

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.refEq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


/**
 * @brief This class contains Test cases for IMediaServiceRequests class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({IMediaServiceRequests.class, ServiceInterfaceManager.class})

public class IMediaServiceRequestsTest {

    /**
     * Variable to store the object of IMediaServiceRequests.
     */
    private IMediaServiceRequests mIMediaServiceRequests;

    /**
     * Variable to store the object of ControllerList.
     */
    @Mock
    private ControllerList mControllerList;
    /**
     * Variable to store the object of MediaHmiData.
     **/

    private MediaHmiData mMediaHmiData;
    /**
     * Variable to store the object of MediaHmiServiceInterface.
     **/
    private MediaHmiServiceInterface mMediaHmiServiceInterface;
    /**
     * Variable to store the object of MediaHmiSettingsServiceInterface.
     **/
    private MediaHmiSettingsServiceInterface mMediaHmiSettingsServiceInterface;
    /**
     * Variable to store the object of ServiceEventManager.
     **/
    private ServiceEventManager mServiceEventManager;
    /**
     * Variable to store the object of ServiceInterfaceManager.
     **/
    private ServiceInterfaceManager mServiceInterfaceManager;
    /**
     * Variable to store the object of RadioHmiServiceInterface.
     **/
    private RadioHmiServiceInterface mRadioHmiServiceInterface;
    /**
     * Variable to store the object of RadioHmiData.
     **/
    private RadioHmiData mRadioHmiData;
    /**
     * Variable to store the object of ApplicationSupport.
     **/
    private ApplicationSupport mApplicationSupport;

    /**
     * Variable to store the object of IExternalInputKeyCallback.
     **/
    private IExternalInputKeyCallback mIExternalInputKeyCallback;

    /**
     * Variable to store the object of VolumeManager.
     **/
    protected VolumeManager mVolumeManager;

    /**
     * @breif Method executes before testcase
     * @throws Exception : Handles exception
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mIMediaServiceRequests = new IMediaServiceRequests(){};
        mServiceInterfaceManager = initServiceInterfaceManager();
    }
    /**
     * @breif Method to test testGetCurrentSourceState method in {@link IMediaServiceRequests}
     */
    @Test
    public void testGetCurrentSourceState() {
        SourceStateInfo expected = new SourceStateInfo(0);
        when(mServiceInterfaceManager.getMediaHmiServiceInterface().getCurrentSourceState())
                .thenReturn(expected);
        SourceStateInfo result = mIMediaServiceRequests.getCurrentSourceState();
        Assert.assertEquals(expected, result);
    }

    /**
     * @breif Method to test testGetConnectionStatus method in {@link IMediaServiceRequests}
     */
    @Test
    public void testGetConnectionStatus() {
        int result = mIMediaServiceRequests.getConnectionStatus(0);
        Assert.assertEquals(0, result);
    }

    @Test
    public void test_setShuffleStatusPressAction() {
        mIMediaServiceRequests.setShuffleStatusPressAction(
                Constants.ShuffleStatus.SHUFFLE_OFF, Constants.KEY_PRESS_DOWN);
        verify(mMediaHmiServiceInterface, atLeastOnce()).setShuffleStatusPressAction(
                Constants.ShuffleStatus.SHUFFLE_OFF, Constants.KEY_PRESS_DOWN);
    }

    /**
     * @breif Method to test testGetCurrentPlayStatus method in {@link IMediaServiceRequests}
     */
    @Test
    public void testGetCurrentPlayStatus() {
        int result = mIMediaServiceRequests.getCurrentPlayStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test testGetShuffleStatus method in {@link IMediaServiceRequests}
     */
    @Test
    public void testGetShuffleStatus() {
        int result = mIMediaServiceRequests.getShuffleStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test testGetRepeatStatus method in {@link IMediaServiceRequests}
     */
    @Test
    public void testGetRepeatStatus() {
        int result = mIMediaServiceRequests.getRepeatStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test test_getThumbUpState method in {@link IMediaServiceRequests}
     */
    @Test
    public void test_getThumbUpState_false() {
        when(mMediaHmiServiceInterface.getThumbUpState())
                .thenReturn(false);
        boolean result = mIMediaServiceRequests.getThumbUpState();
        Assert.assertEquals(false, result);
    }

    /**
     * @breif Method to test test_getThumbDownState method in {@link IMediaServiceRequests}
     */
    @Test
    public void test_getThumbDownState_false() {
        when(mMediaHmiServiceInterface.getThumbDownState())
                .thenReturn(false);
        boolean result = mIMediaServiceRequests.getThumbDownState();
        Assert.assertEquals(false, result);
    }

    /**
     * @breif Method to test test_getThumbUpState method in {@link IMediaServiceRequests}
     */
    @Test
    public void test_getThumbUpState_true() {
        when(mMediaHmiServiceInterface.getThumbUpState())
                .thenReturn(true);
        boolean result = mIMediaServiceRequests.getThumbUpState();
        Assert.assertEquals(true, result);
    }

    /**
     * @breif Method to test test_getThumbDownState method in {@link IMediaServiceRequests}
     */
    @Test
    public void test_getThumbDownState_true() {
        when(mMediaHmiServiceInterface.getThumbDownState())
                .thenReturn(true);
        boolean result = mIMediaServiceRequests.getThumbDownState();
        Assert.assertEquals(true, result);
    }

    /**
     * @breif Method to test testSwitchSource method in {@link IMediaServiceRequests}
     */
    @Test
    public void testSwitchSource() {
        mIMediaServiceRequests.switchSource(0);
        verify(mServiceInterfaceManager.getMediaHmiServiceInterface()).switchSource(0);
    }

    /**
     * @breif Method to test testPlay method in {@link IMediaServiceRequests}
     */
    @Test
    public void testPlay() {
        mIMediaServiceRequests.play();
        verify(mServiceInterfaceManager.getMediaHmiServiceInterface()).play();
    }

    /**
     * @brief Method to test playPressAction method with press state in {@link IMediaServiceRequests}
     */
    @Test
    public void testPlayPressActionWithPress() {
        mIMediaServiceRequests.playPressAction(Constants.KEY_PRESS_DOWN);
        verify(mServiceInterfaceManager.getMediaHmiServiceInterface()).playPressAction(Constants.KEY_PRESS_DOWN);
    }

    /**
     * @brief Method to test playPressAction method with release state in {@link IMediaServiceRequests}
     */
    @Test
    public void testPlayPressActionWithRelease() {
        mIMediaServiceRequests.playPressAction(Constants.KEY_PRESS_RELEASE);
        verify(mServiceInterfaceManager.getMediaHmiServiceInterface()).playPressAction(Constants.KEY_PRESS_RELEASE);
    }

    /**
     * @breif Method to test testPause method in {@link IMediaServiceRequests}
     */
    @Test
    public void testPause() {
        mIMediaServiceRequests.pause();
        verify(mServiceInterfaceManager.getMediaHmiServiceInterface()).pause();
    }

    /**
     * @breif Method to test alexaButtonActivated method in {@link IMediaServiceRequests}
     */
    @Test
    public void test_alexaButtonActivated() {
        mIMediaServiceRequests.alexaButtonActivated();
        verify(mServiceInterfaceManager.getMediaHmiServiceInterface()).alexaButtonActivated();
    }

    /**
     * @breif Method to test getStartedButtonActivated method in {@link IMediaServiceRequests}
     */
    @Test
    public void test_getStartedButtonActivated() {
        mIMediaServiceRequests.getStartedButtonActivated();
        verify(mServiceInterfaceManager.getMediaHmiServiceInterface()).getStartedButtonActivated();
    }

    /**
     * @brief Method to test pausePressAction method with press state in {@link IMediaServiceRequests}
     */
    @Test
    public void testPausePressActionWithPress() {
        mIMediaServiceRequests.pausePressAction(Constants.KEY_PRESS_DOWN);
        verify(mServiceInterfaceManager.getMediaHmiServiceInterface()).pausePressAction(Constants.KEY_PRESS_DOWN);
    }

    /**
     * @brief Method to test pausePressAction method with press state in {@link IMediaServiceRequests}
     */
    @Test
    public void testPausePressActionWithRelease() {
        mIMediaServiceRequests.pausePressAction(Constants.KEY_PRESS_RELEASE);
        verify(mServiceInterfaceManager.getMediaHmiServiceInterface()).pausePressAction(Constants.KEY_PRESS_RELEASE);
    }

    /**
     * @breif Method to test testSkip method in {@link IMediaServiceRequests}
     */
    @Test
    public void testSkip() {
        mIMediaServiceRequests.skip(0, 0);
        verify(mServiceInterfaceManager.getMediaHmiServiceInterface()).skip(0, 0);
    }

    /**
     * @breif Method to test forwardRewindSkip method in {@link IMediaServiceRequests}
     */
    @Test
    public void test_forwardRewindSkip() {
        mIMediaServiceRequests.forwardRewindSkip(3);
        verify(mServiceInterfaceManager.getMediaHmiServiceInterface()).forwardRewindSkip(3);
    }

    /**
     * @brief Method to test nextPressAction() with press state
     */
    @Test
    public void testNextPressActionPress() {
        mIMediaServiceRequests.nextPressAction(Constants.KEY_PRESS_DOWN);
        verify(mServiceInterfaceManager.getMediaHmiServiceInterface()).
                nextPressAction(Constants.KEY_PRESS_DOWN);
    }

    /**
     * @brief Method to test nextPressAction() with release state
     */
    @Test
    public void testNextPressActionRelease() {
        mIMediaServiceRequests.nextPressAction(Constants.KEY_PRESS_RELEASE);
        verify(mServiceInterfaceManager.getMediaHmiServiceInterface()).
                nextPressAction(Constants.KEY_PRESS_RELEASE);
    }

    /**
     * @brief Method to test previousPressAction() with press state
     */
    @Test
    public void testPreviousPressActionPress() {
        mIMediaServiceRequests.previousPressAction(Constants.KEY_PRESS_DOWN);
        verify(mServiceInterfaceManager.getMediaHmiServiceInterface()).
                previousPressAction(Constants.KEY_PRESS_DOWN);
    }

    /**
     * @brief Method to test previousPressAction() with release state
     */
    @Test
    public void testPreviousPressActionRelease() {
        mIMediaServiceRequests.previousPressAction(Constants.KEY_PRESS_RELEASE);
        verify(mServiceInterfaceManager.getMediaHmiServiceInterface()).
                previousPressAction(Constants.KEY_PRESS_RELEASE);
    }

    /**
     * @breif Method to test testJumpToPosition method in {@link IMediaServiceRequests}
     */
    @Test
    public void testJumpToPosition() {
        mIMediaServiceRequests.jumpToPosition(0);
        verify(mServiceInterfaceManager.getMediaHmiServiceInterface()).jumpToPosition(0);
    }

    /**
     * @breif Method to test testSetShuffleStatus method in {@link IMediaServiceRequests}
     */
    @Test
    public void testSetShuffleStatus() {
        mIMediaServiceRequests.setShuffleStatus(0);
        verify(mServiceInterfaceManager.getMediaHmiServiceInterface()).setShuffleStatus(0);
    }

    /**
     * @breif Method to test testSetRepeatStatus method in {@link IMediaServiceRequests}
     */
    @Test
    public void testSetRepeatStatus() {
        mIMediaServiceRequests.setRepeatStatus(0);
        verify(mServiceInterfaceManager.getMediaHmiServiceInterface()).setRepeatStatus(0);
    }

    /**
     * @breif Method to test test_setThumbDownState method in {@link IMediaServiceRequests}
     */
    @Test
    public void test_setThumbDownState_false() {
        mIMediaServiceRequests.setThumbDownState(false);
        verify(mServiceInterfaceManager.getMediaHmiServiceInterface()).setThumbDownState(false);
    }

    /**
     * @breif Method to test test_setThumbUpState method in {@link IMediaServiceRequests}
     */
    @Test
    public void test_setThumbUpState_false() {
        mIMediaServiceRequests.setThumbUpState(false);
        verify(mServiceInterfaceManager.getMediaHmiServiceInterface()).setThumbUpState(false);
    }

    /**
     * @breif Method to test test_setThumbDownState method in {@link IMediaServiceRequests}
     */
    @Test
    public void test_setThumbDownState_true() {
        mIMediaServiceRequests.setThumbDownState(true);
        verify(mServiceInterfaceManager.getMediaHmiServiceInterface()).setThumbDownState(true);
    }

    /**
     * @breif Method to test test_setThumbUpState method in {@link IMediaServiceRequests}
     */
    @Test
    public void test_setThumbUpState_true() {
        mIMediaServiceRequests.setThumbUpState(true);
        verify(mServiceInterfaceManager.getMediaHmiServiceInterface()).setThumbUpState(true);
    }

    /**
     * @breif Method to test getControllerList method in {@link IMediaServiceRequests}
     */
    @Test
    public void test_getControllerList() {
        ControllerList controllerList = mock(ControllerList.class);
        when(mMediaHmiServiceInterface.getControllerList())
                .thenReturn(controllerList);
        mIMediaServiceRequests.getControllerList();
        verify(mServiceInterfaceManager.getMediaHmiServiceInterface()).getControllerList();
    }

    /**
     * @breif Method to test testGetCurrentAlbumArtPath method in {@link IMediaServiceRequests}
     */
    @Test
    public void testGetCurrentAlbumArtPath() {
        String replaceMeWithExpectedResult = "replaceMeWithExpectedResult";
        when(mServiceInterfaceManager.getMediaHmiServiceInterface().getCurrentAlbumArt())
                .thenReturn(replaceMeWithExpectedResult);
        String result = mIMediaServiceRequests.getCurrentAlbumArtPath();
        Assert.assertEquals(replaceMeWithExpectedResult, result);
    }

    /**
     * @breif Method to test getCurrentMspLogoPath method in {@link IMediaServiceRequests}
     */
    @Test
    public void test_getCurrentMspLogoPath() {
        String replaceMeWithExpectedResult = "replaceMeWithExpectedResult";
        when(mServiceInterfaceManager.getMediaHmiServiceInterface().getCurrentMspLogo())
                .thenReturn(replaceMeWithExpectedResult);
        String result = mIMediaServiceRequests.getCurrentMspLogoPath();
        Assert.assertEquals(replaceMeWithExpectedResult, result);
    }

    /**
     * @breif Method to test testGetCurrentTrackInfo method in {@link IMediaServiceRequests}
     */
    @Test
    public void testGetCurrentTrackInfo() {
        TrackInfo mock = mock(TrackInfo.class);
        when(mServiceInterfaceManager.getMediaHmiServiceInterface().getCurrentTrackInfo())
                .thenReturn(mock);
        TrackInfo result = mIMediaServiceRequests.getCurrentTrackInfo();
        Assert.assertEquals(mock, result);
    }

    /**
     * @breif Method to test testGetErrorStatus method in {@link IMediaServiceRequests}
     */
    @Test
    public void testGetErrorStatus() {
        int result = mIMediaServiceRequests.getErrorStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test testGetSourceOrder method in {@link IMediaServiceRequests}
     */
    @Test
    public void testGetSourceOrder() {
        int[] expecteds = {0};
        when(mMediaHmiServiceInterface.getSourceItems()).thenReturn(expecteds);
        int[] result = mIMediaServiceRequests.getSourceOrder();
        Assert.assertArrayEquals(expecteds, result);
    }

    /**
     * @breif Method to test testUpdateSourceOrder method in {@link IMediaServiceRequests}
     */
    @Test
    public void testUpdateSourceOrder() {
        int[] sourceOrder = {0};
        mIMediaServiceRequests.updateSourceOrder(sourceOrder);
        verify(mServiceInterfaceManager.getMediaHmiServiceInterface()).setSourceItems(sourceOrder);
    }

    /**
     * @breif Method to test getPreviousSourceInfo method in {@link IMediaServiceRequests}
     */
    @Test
    public void test_getPreviousSourceInfo() {
        mIMediaServiceRequests.getPreviousSourceInfo();
        verify(mServiceInterfaceManager.getMediaHmiServiceInterface()).getLastSourceInfo();
    }

    /**
     * @breif Method to test getPreviousSourceInfo method in {@link IMediaServiceRequests}
     */
    @Test
    public void test_setRepeatStatusPressAction() {
        mIMediaServiceRequests.setRepeatStatusPressAction(1,0);
        verify(mServiceInterfaceManager.getMediaHmiServiceInterface()).setRepeatStatusPressAction(1,0);
    }

    /**
     * @breif Method to test testGetFavoriteBarContent method in {@link IMediaServiceRequests}
     */
    @Test
    public void testGetFavoriteBarContent() {
        int[] expecteds = {0};
        when(mServiceInterfaceManager.getMediaHmiServiceInterface().getFavoriteSources())
                .thenReturn(expecteds);
        int[] result = mIMediaServiceRequests.getFavoriteBarContent();
        Assert.assertArrayEquals(expecteds, result);
    }

    /**
     * @breif Method to test testUpdateFavoriteBarSources method in {@link IMediaServiceRequests}
     */
    @Test
    public void testUpdateFavoriteBarSources() {
        int[] favBarSources = {0};
        mIMediaServiceRequests.updateFavoriteBarSources(favBarSources);
        verify(mServiceInterfaceManager.getMediaHmiServiceInterface()).setFavouriteSources(favBarSources);
    }

    /**
     * @breif Method to test testSeekMedia method in {@link IMediaServiceRequests}
     */
    @Test
    public void testSeekMedia() {
        SeekInfo mock = mock(SeekInfo.class);
        mIMediaServiceRequests.seekMedia(mock);
        verify(mServiceInterfaceManager.getMediaHmiServiceInterface()).seekMedia(mock);
    }

    /**
     * @breif Method to test testGetIndexingStatus method in {@link IMediaServiceRequests}
     */
    @Test
    public void testGetIndexingStatus() {
        MediaIndexingStatus expected = mock(MediaIndexingStatus.class);
        when(mServiceInterfaceManager.getMediaHmiServiceInterface().getIndexingStatus())
                .thenReturn(expected);
        MediaIndexingStatus result = mIMediaServiceRequests.getIndexingStatus();
        Assert.assertEquals(expected, result);
    }

    /**
     * @breif Method to test testGetVehicleConfiguration method in {@link IMediaServiceRequests}
     */
    @Test
    public void testGetVehicleConfiguration() {
        VehicleConfig expected = mock(VehicleConfig.class);
        when(mServiceInterfaceManager.getMediaHmiServiceInterface().getVehicleConfiguration())
                .thenReturn(expected);
        VehicleConfig result = mIMediaServiceRequests.getVehicleConfiguration();
        Assert.assertEquals(expected, result);
    }

    /**
     * @breif Method to init ServiceInterfaceManager.
     */
    protected ServiceInterfaceManager initServiceInterfaceManager() throws NoSuchFieldException {
        if (mServiceInterfaceManager == null ){
            PowerMockito.mockStatic(ServiceInterfaceManager.class);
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
            when(mServiceEventManager.getObservable(anyInt())).thenReturn(mock(Subject.class));
            when(ServiceInterfaceManager.getInstance()).thenReturn(mServiceInterfaceManager);
            Whitebox.setInternalState(mMediaHmiServiceInterface,
                    "mAsyncTaskHandler", mock(Handler.class));
        }
        return mServiceInterfaceManager;
    }
}