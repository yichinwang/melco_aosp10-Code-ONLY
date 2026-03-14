/**
 * @file       MediaHmiDataAutoTest.java
 * @brief      This file contains test implementation of MediaHmiData class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jinu J
 */
package com.mitsubishielectric.ahu.app.media.domain.hmidata;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaProgress;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.MediaInitData;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.MediaSettingsValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import junit.framework.Assert;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static junit.framework.TestCase.assertNotNull;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
/**
 * @brief Test for MediaHmiData class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class MediaHmiDataAutoTest {
    //Field mConnectionStatus of type int[] - was not mocked since Mockito doesn't mock arrays
    /**
    * Variable to store mock object of SourceStateInfo
    */
    @Mock
    SourceStateInfo mSourceStateInfo;
    /**
    * Variable to store mock object of TrackInfo
    */
    @Mock
    TrackInfo mTrackInfo;
    /**
    * Variable to store mock object of MediaProgress
    */
    @Mock
    MediaProgress mMediaProgress;
    /**
    * Variable to store mock object of MediaIndexingStatus
    */
    @Mock
    MediaIndexingStatus mIndexingStatus;
    /**
    * Variable to store mock object of BalanceFadeValues
    */
    @Mock
    BalanceFadeValues mBalanceFadeValues;
    /**
    * Variable to store mock object of EqualizerValues
    */
    @Mock
    EqualizerValues mEqualizerValues;
    /**
     * Mock variable to store the object of VehicleConfig
     **/
    @Mock
    private VehicleConfig mVehicleConfig;

    /**
    * Variable to store mock object of MediaHmiData
    */
    MediaHmiData mediaHmiData;
    private LogUtility logUtility;

    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        logUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mediaHmiData = new MediaHmiData();
    }

    /**
    * @breif Method to test InitializeMediaHmiData in MediaHmi data.
    */
    @Test
    public void testInitializeMediaHmiData() throws Exception {
        mediaHmiData.initializeMediaHmiData();
        assertNotNull(mediaHmiData.getCurrentSourceStateData());
        assertNotNull(mediaHmiData.getCurrentTrackData());
        assertNotNull(mediaHmiData.getCurrentProgress());
        assertNotNull(mediaHmiData.getIndexingStatus());
        assertEquals(mediaHmiData.getAlbumArtData(), MediaConstants.EMPTY_STRING);
        assertEquals(mediaHmiData.getErrorData(), Constants.ErrorStatus.NO_ERROR);
        assertEquals(mediaHmiData.getPlayStatus(), Constants.PlayStatus.PAUSE);
        assertEquals(mediaHmiData.getShuffleStatus(), Constants.ShuffleStatus.NOT_SUPPORTED);
        assertEquals(mediaHmiData.getRepeatStatus(), Constants.RepeatStatus.NOT_SUPPORTED);
        assertEquals(mediaHmiData.getMuteState(), Constants.MuteState.OFF);
    }

    /**
    * @breif Method to test ResetMediaProgressTime in MediaHmi data.
    */
    @Test
    public void testResetMediaProgressTime() throws Exception {
        mediaHmiData.resetMediaProgressTime();
        MediaProgress currentProgress = mediaHmiData.getCurrentProgress();
        assertEquals(currentProgress.getElapsedTime(), 0);
        assertEquals(currentProgress.getTotalTime(), 0);
    }

    /**
    * @breif Method to test GetConnectionStatusData in MediaHmi data.
    */
    @Test
    public void testGetConnectionStatusData() throws Exception {
        int result = mediaHmiData.getConnectionStatusData(0);
        assertEquals(-1, result);
    }

    /**
    * @breif Method to test GetConnectedDeviceType in MediaHmi data.
    */
    @Test
    public void testGetConnectedDeviceType() throws Exception {
        int result = mediaHmiData.getConnectedDeviceType(0);
        assertEquals(0, result);
    }

    /**
    * @breif Method to test SetConnectionStatusData in MediaHmi data.
    */
    @Test
    public void testSetConnectionStatusData() throws Exception {
        DeviceConnectionInfo deviceConnectInfo = mock(DeviceConnectionInfo.class);
        deviceConnectInfo.setSourceType(Constants.SourceType.BTA);
        deviceConnectInfo.setConnectionStatus(Constants.ConnectionStatus.CONNECTED);
        mediaHmiData.setConnectionStatusData(deviceConnectInfo);
        assertEquals(mediaHmiData.getConnectionStatusData(Constants.SourceType.BTA),
                deviceConnectInfo.getConnectionStatus());
    }

    /**
    * @breif Method to test SetCurrentSourceStateData in MediaHmi data.
    */
    @Test
    public void testSetCurrentSourceStateData() throws Exception {
        SourceStateInfo sourceStateInfo = mock(SourceStateInfo.class);
        sourceStateInfo.setSourceType(Constants.SourceType.BTA);
        mediaHmiData.setCurrentSourceStateData(sourceStateInfo);
        assertEquals(mediaHmiData.getCurrentSourceStateData(), sourceStateInfo);
    }

    /**
    * @breif Method to test GetCurrentSourceStateData in MediaHmi data.
    */
    @Test
    public void testGetCurrentSourceStateData() throws Exception {
        mediaHmiData.getCurrentSourceStateData();
    }

    /**
    * @breif Method to test SetCurrentTrackData in MediaHmi data.
    */
    @Test
    public void testSetCurrentTrackData() throws Exception {
        TrackInfo trackInfo = mock(TrackInfo.class);
        mediaHmiData.setCurrentTrackData(trackInfo);
        assertEquals(trackInfo, mediaHmiData.getCurrentTrackData());
    }

    /**
    * @breif Method to test GetCurrentTrackData in MediaHmi data.
    */
    @Test
    public void testGetCurrentTrackData() throws Exception {
        mediaHmiData.getCurrentTrackData();
    }

    /**
    * @breif Method to test SetAlbumArtData in MediaHmi data.
    */
    @Test
    public void testSetAlbumArtData() throws Exception {
        String albumArtPath = "albumArtPath";
        mediaHmiData.setAlbumArtData(albumArtPath);
        assertEquals(albumArtPath, mediaHmiData.getAlbumArtData());
    }


    /**
    * @breif Method to test SetErrorData in MediaHmi data.
    */
    @Test
    public void testSetErrorData() throws Exception {
        mediaHmiData.setErrorData(Constants.ErrorStatus.FILE_ERROR);
        assertEquals(mediaHmiData.getErrorData(), Constants.ErrorStatus.FILE_ERROR);
    }

    /**
    * @breif Method to test GetErrorData in MediaHmi data.
    */
    @Test
    public void testGetErrorData() throws Exception {
        int result = mediaHmiData.getErrorData();
        assertEquals(-1, result);
    }

    /**
    * @breif Method to test SetShuffleStatus in MediaHmi data.
    */
    @Test
    public void testSetShuffleStatus() throws Exception {
        mediaHmiData.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
        assertEquals(Constants.ShuffleStatus.SHUFFLE_OFF, mediaHmiData.getShuffleStatus());
    }

    /**
    * @breif Method to test GetShuffleStatus in MediaHmi data.
    */
    @Test
    public void testGetShuffleStatus() throws Exception {
        int result = mediaHmiData.getShuffleStatus();
        assertEquals(Constants.ShuffleStatus.NOT_SUPPORTED, result);
    }

    /**
    * @breif Method to test SetRepeatStatus in MediaHmi data.
    */
    @Test
    public void testSetRepeatStatus() throws Exception {
        mediaHmiData.setRepeatStatus(Constants.RepeatStatus.REPEAT_ALL);
        assertEquals(Constants.RepeatStatus.REPEAT_ALL, mediaHmiData.getRepeatStatus());
    }

    /**
    * @breif Method to test GetRepeatStatus in MediaHmi data.
    */
    @Test
    public void testGetRepeatStatus() throws Exception {
        int result = mediaHmiData.getRepeatStatus();
        assertEquals(Constants.RepeatStatus.NOT_SUPPORTED, result);
    }

    /**
    * @breif Method to test SetPlayStatus in MediaHmi data.
    */
    @Test
    public void testSetPlayStatus() throws Exception {
        mediaHmiData.setPlayStatus(Constants.PlayStatus.PLAY);
        assertEquals(mediaHmiData.getPlayStatus(), Constants.PlayStatus.PLAY);
    }

    /**
    * @breif Method to test GetPlayStatus in MediaHmi data.
    */
    @Test
    public void testGetPlayStatus() throws Exception {
        int result = mediaHmiData.getPlayStatus();
        assertEquals(0, result);
    }

    /**
    * @breif Method to test SetIndexingStatus in MediaHmi data.
    */
    @Test
    public void testSetIndexingStatus() throws Exception {
        when(mIndexingStatus.getIndexingProgress()).thenReturn(0);
        when(mIndexingStatus.getCount()).thenReturn(0);

        mediaHmiData.setIndexingStatus(mIndexingStatus);
        assertEquals(mIndexingStatus, mediaHmiData.getIndexingStatus());
    }

    /**
    * @breif Method to test GetIndexingStatus in MediaHmi data.
    */
    @Test
    public void testGetIndexingStatus() throws Exception {
        mediaHmiData.getIndexingStatus();
    }

    /**
    * @breif Method to test SetCurrentProgress in MediaHmi data.
    */
    @Test
    public void testSetCurrentProgress() throws Exception {
        mediaHmiData.setCurrentProgress(mMediaProgress);
        assertEquals(mediaHmiData.getCurrentProgress(), mMediaProgress);
    }

    /**
    * @breif Method to test GetCurrentProgress in MediaHmi data.
    */
    @Test
    public void testGetCurrentProgress() throws Exception {
        mediaHmiData.getCurrentProgress();
    }

    /**
    * @breif Method to test SetMediaInitData in MediaHmi data.
    */
    @Test
    public void testSetMediaInitData() throws Exception {
        MediaInitData initData = mock(MediaInitData.class);
        when(initData.getSourceStateInfo()).thenReturn(mSourceStateInfo);
        mediaHmiData.setMediaInitData(initData);

        assertEquals(initData.getSourceStateInfo(), mSourceStateInfo);
    }

    /**
    * @breif Method to test SetCurrentSettings in MediaHmi data.
    */
    @Test
    public void testSetCurrentSettings() throws Exception {
        when(mEqualizerValues.getBass()).thenReturn(0);
        when(mEqualizerValues.getMiddle()).thenReturn(0);
        when(mEqualizerValues.getTreble()).thenReturn(0);

        MediaSettingsValues settingsValues = mock(MediaSettingsValues.class);
        mediaHmiData.setCurrentSettings(settingsValues);

    }

    /**
    * @breif Method to test GetBalanceFadeSettings in MediaHmi data.
    */
    @Test
    public void testGetBalanceFadeSettings() throws Exception {
        mediaHmiData.getBalanceFadeSettings();
    }

    /**
    * @breif Method to test SetBalanceFadeSettings in MediaHmi data.
    */
    @Test
    public void testSetBalanceFadeSettings() throws Exception {
        mediaHmiData.setBalanceFadeSettings(new BalanceFadeValues(0, 0, 0, 0f, 0f));
    }

    /**
    * @breif Method to test SetSurroundSoundSettings in MediaHmi data.
    */
    @Test
    public void testSetSurroundSoundSettings() throws Exception {
        mediaHmiData.setSurroundSoundSettings(0);
    }

    /**
    * @breif Method to test GetSurroundSoundSettings in MediaHmi data.
    */
    @Test
    public void testGetSurroundSoundSettings() throws Exception {
        int result = mediaHmiData.getSurroundSoundSettings();
        assertEquals(0, result);
    }

    /**
    * @breif Method to test SetSpeedAdjustedVolSetting in MediaHmi data.
    */
    @Test
    public void testSetSpeedAdjustedVolSetting() throws Exception {
        mediaHmiData.setSpeedAdjustedVolSetting(0);
    }

    /**
    * @breif Method to test GetSpeedAdjustedVolSetting in MediaHmi data.
    */
    @Test
    public void testGetSpeedAdjustedVolSetting() throws Exception {
        int result = mediaHmiData.getSpeedAdjustedVolSetting();
        assertEquals(0, result);
    }

    /**
    * @breif Method to test GetEqualizerValues in MediaHmi data.
    */
    @Test
    public void testGetEqualizerValues() throws Exception {
        mediaHmiData.getEqualizerValues();
    }

    /**
    * @breif Method to test SetEqualizerValues in MediaHmi data.
    */
    @Test
    public void testSetEqualizerValues() throws Exception {
        when(mEqualizerValues.getBass()).thenReturn(0);
        when(mEqualizerValues.getMiddle()).thenReturn(0);
        when(mEqualizerValues.getTreble()).thenReturn(0);

        mediaHmiData.setEqualizerValues(new EqualizerValues(0, 0, 0));
    }

    /**
    * @breif Method to test GetAuxVolumeOffset in MediaHmi data.
    */
    @Test
    public void testGetAuxVolumeOffset() throws Exception {
        int result = mediaHmiData.getAuxVolumeOffset();
        assertEquals(0, result);
    }

    /**
    * @breif Method to test SetAuxVolumeOffset in MediaHmi data.
    */
    @Test
    public void testSetAuxVolumeOffset() throws Exception {
        mediaHmiData.setAuxVolumeOffset(0);
    }

    /**
    * @breif Method to test SetAutoRadioSettings in MediaHmi data.
    */
    @Test
    public void testSetAutoRadioSettings() throws Exception {
        mediaHmiData.setAutoRadioSettings(0);
    }

    /**
    * @breif Method to test GetAutoRadioSettings in MediaHmi data.
    */
    @Test
    public void testGetAutoRadioSettings() throws Exception {
        mediaHmiData.setAutoRadioSettings(0);
        int result = mediaHmiData.getAutoRadioSettings();
        assertEquals(0, result);
    }

    /**
    * @breif Method to test SetRadioOffWithDoorSettings in MediaHmi data.
    */
    @Test
    public void testSetRadioOffWithDoorSettings() throws Exception {
        mediaHmiData.setRadioOffWithDoorSettings(0);
    }

    /**
    * @breif Method to test GetRadioOffWithDoorSettings in MediaHmi data.
    */
    @Test
    public void testGetRadioOffWithDoorSettings() throws Exception {
        int result = mediaHmiData.getRadioOffWithDoorSettings();
        assertEquals(0, result);
    }

    /**
    * @breif Method to test SetAutoPlaySettings in MediaHmi data.
    */
    @Test
    public void testSetAutoPlaySettings() throws Exception {
        mediaHmiData.setAutoPlaySettings(0);
    }

    /**
    * @breif Method to test GetAutoPlaySettings in MediaHmi data.
    */
    @Test
    public void testGetAutoPlaySettings() throws Exception {
        int result = mediaHmiData.getAutoPlaySettings();
        assertEquals(0, result);
    }

    /**
    * @breif Method to test _getCurrentFragment in MediaHmi data.
    */
    @Test
    public void test_getCurrentFragment() {
        mediaHmiData.setCurrentFragment(0);
        int result = mediaHmiData.getCurrentFragment();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test _setCurrentFragment in MediaHmi data.
     */
    @Test
    public void test_setCurrentFragment() {
        mediaHmiData.setCurrentFragment(0);
        int result = mediaHmiData.getCurrentFragment();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getSettingsActiveCategoryId in MediaHmi data.
     */
    @Test
    public void test_getSettingsActiveCategoryId() {
        mediaHmiData.setSettingsActiveCategoryId(0);
        int result = mediaHmiData.getSettingsActiveCategoryId();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test setSxmNotificationScreen in MediaHmi data.
     */
    @Test
    public void test_setSxmNotificationScreen() {
        mediaHmiData.setSxmNotificationScreen("Notification");
        String result = mediaHmiData.getSxmNotificationScreen();
        Assert.assertEquals("Notification", result);
    }



    /**
    * @breif Method to test _getAppActiveStatus in MediaHmi data.
    */
    @Test
    public void test_getAppActiveStatus() {
        mediaHmiData.getAppActiveStatus();
    }

    /**
    * @breif Method to test _setAppActiveStatus in MediaHmi data.
    */
    @Test
    public void test_setAppActiveStatus() {
        mediaHmiData.setAppActiveStatus(0);
    }

    /**
    * @breif Method to test _getJudgementState in MediaHmi data.
    */
    @Test
    public void test_getJudgementState() {
        mediaHmiData.getJudgementState(1);
    }

    /**
    * @breif Method to test _setJudgementState in MediaHmi data.
    */
    @Test
    public void test_setJudgementState() {
        mediaHmiData.setJudgementState(0,1);
    }

    /**
    * @breif Method to test _getVehicleConfig in MediaHmi data.
    */
    @Test
    public void test_getVehicleConfig() {
        mediaHmiData.getVehicleConfig();
    }

    /**
    * @breif Method to test _setVehicleConfig in MediaHmi data.
    */
    @Test
    public void test_setVehicleConfig() {
        mediaHmiData.setVehicleConfig(mVehicleConfig);
    }

    /**
    * @breif Method to test _isServiceReady in MediaHmi data.
    */
    @Test
    public void test_isServiceReady() {
        mediaHmiData.isServiceReady();
    }

    /**
    * @breif Method to test _setServiceReady in MediaHmi data.
    */
    @Test
    public void test_setServiceReady() {
        mediaHmiData.setServiceReady(true);
    }

    /**
    * @breif Method to test _getMuteState in MediaHmi data.
    */
    @Test
    public void test_getMuteState() {
        mediaHmiData.getMuteState();
    }

    /**
    * @breif Method to test _setMuteState in MediaHmi data.
    */
    @Test
    public void test_setMuteState() {
        mediaHmiData.setMuteState(Constants.DEFAULT_INT_VALUE_ONE);
    }

    /**
    * @breif Method to test _getApplicationType in MediaHmi data.
    */
    @Test
    public void test_getApplicationType() {
        mediaHmiData.getApplicationType();
    }

    /**
    * @breif Method to test _setApplicationType in MediaHmi data.
    */
    @Test
    public void test_setApplicationType() {
        mediaHmiData.setApplicationType(Constants.DEFAULT_INT_VALUE_ONE);
    }

    /**
    * @breif Method to test _isProjection in MediaHmi data.
    */
    @Test
    public void test_isProjection() {
        mediaHmiData.isProjection(Constants.SourceType.NONE);
    }

    /**
    * @breif Method to test _getProjectionType in MediaHmi data.
    */
    @Test
    public void test_getProjectionType() {
        mediaHmiData.getProjectionType(Constants.SourceType.NONE);
        mediaHmiData.getProjectionType(Constants.SourceType.USB1);
        mediaHmiData.getProjectionType(Constants.SourceType.USB2);
        mediaHmiData.getProjectionType(Constants.SourceType.CP_PROJECTION);
    }

    /**
    * @breif Method to test _convertToProjectionType_ProjectionWiredAa in MediaHmi data.
    */
    @Test
    public void test_convertToProjectionType_ProjectionWiredAa() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = mediaHmiData.getClass()
                .getDeclaredMethod("convertToProjectionType", int.class);
        method.setAccessible(true);
        method.invoke(mediaHmiData, Constants.DeviceType.PROJECTION_WIRED_AA);
    }

    /**
    * @breif Method to test _convertToProjectionType_ProjectionWiredCp in MediaHmi data.
    */
    @Test
    public void test_convertToProjectionType_ProjectionWiredCp() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = mediaHmiData.getClass()
                .getDeclaredMethod("convertToProjectionType", int.class);
        method.setAccessible(true);
        method.invoke(mediaHmiData, Constants.DeviceType.PROJECTION_WIRED_CP);
    }

    /**
    * @breif Method to test _getDeviceName in MediaHmi data.
    */
    @Test
    public void test_getDeviceName() {
        mediaHmiData.getDeviceName(Constants.SourceType.NONE);
        mediaHmiData.getDeviceName(Constants.SourceType.USB1);
        mediaHmiData.getDeviceName(Constants.SourceType.USB2);
        mediaHmiData.getDeviceName(Constants.SourceType.BTA);
    }
}