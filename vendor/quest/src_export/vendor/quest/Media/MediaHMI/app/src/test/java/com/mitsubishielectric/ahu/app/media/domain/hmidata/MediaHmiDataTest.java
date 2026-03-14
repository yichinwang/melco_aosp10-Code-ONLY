/**
 * @file       MediaHmiDataTest.java
 * @brief      This file contains test implementation of MediaHmiDataTest class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sangeetha Sadanandan
 */
package com.mitsubishielectric.ahu.app.media.domain.hmidata;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertNull;
import static junit.framework.Assert.assertTrue;
import static junit.framework.TestCase.assertFalse;
import static junit.framework.TestCase.assertNotNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

/**
 * @brief Test for MediaHmiData class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(value = {ServiceInterfaceManager.class, LogUtility.class})


public class MediaHmiDataTest {

    /**
     * Variable to store object of negative boundary
     */
    private static final int NEGATIVE_BOUNDARY = -10;
    /**
     * Variable to store object of positive boundary
     */
    private static final int POSITIVE_BOUNDARY = 10;
    /**
     * Variable to store object of MediaHmiData
     */
    MediaHmiData mMediaHmiData;

    /**
     * Variable to store mock object of SourceStateInfo
     */
    SourceStateInfo mSourceStateInfo;

    /**
     * Variable to store mock object of ControllerList
     */
    @Mock
    ControllerList mControllerList;

    /**
     * Variable to store mock object of TrackInfo
     */
    TrackInfo mTrackInfo;

    /**
     * Variable to store mock object of EqualizerValues
     */
    @Mock
    EqualizerValues mEqualizerValues;

    /**
     * Variable stores the mock object of Balance/Fade data.
     */
    @Mock
    BalanceFadeValues mBalanceFadeValues;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = Mockito.mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        mMediaHmiData = new  MediaHmiData();
        Whitebox.setInternalState(mMediaHmiData, "mSourceStateInfo", mSourceStateInfo);
        Whitebox.setInternalState(mMediaHmiData, "mTrackInfo", mTrackInfo);
        Whitebox.setInternalState(mMediaHmiData, "mBalanceFadeValues", mBalanceFadeValues);
        Whitebox.setInternalState(mMediaHmiData, "mEqualizerValues", mEqualizerValues);
        ServiceInterfaceManager manager = mock(ServiceInterfaceManager.class);
        PowerMockito.when(ServiceInterfaceManager.getInstance())
                .thenReturn(manager);
        when(manager.getMediaHmiData()).
                thenReturn(mMediaHmiData);
        when(manager.getRadioHmiServiceInterface())
                .thenReturn(mock(RadioHmiServiceInterface.class));
    }

    /**
     * @brief Method to test getConnectionStatusData() for usb disconnected
     */
    @Test
    public void test_getConnectionStatusData_usb_disconnected() {
        DeviceConnectionInfo deviceConnectionInfo = new DeviceConnectionInfo(
                Constants.SourceType.USB1, Constants.ConnectionStatus.DISCONNECTED,
                Constants.DeviceType.NONE);
        mMediaHmiData.setConnectionStatusData(deviceConnectionInfo);
        assertEquals(Constants.ConnectionStatus.DISCONNECTED,
                mMediaHmiData.getConnectionStatusData(Constants.SourceType.USB1));
    }

    /**
     * @brief Method to test getConnectionStatusData() for usb connected
     */
    @Test
    public void test_getConnectionStatusData_usb_connected() {
        DeviceConnectionInfo deviceConnectionInfo = new DeviceConnectionInfo(
                Constants.SourceType.USB1, Constants.ConnectionStatus.CONNECTED,
                Constants.DeviceType.NONE);
        mMediaHmiData.setConnectionStatusData(deviceConnectionInfo);
        assertEquals(Constants.ConnectionStatus.CONNECTED,
                mMediaHmiData.getConnectionStatusData(Constants.SourceType.USB1));
    }

    /**
     * @brief Method to test getConnectionStatusData() for usb not supported
     */
    @Test
    public void test_getConnectionStatusData_usb_not_supported() {
        DeviceConnectionInfo deviceConnectionInfo = new DeviceConnectionInfo(
                Constants.SourceType.USB1, Constants.ConnectionStatus.NOT_SUPPORTED,
                Constants.DeviceType.NONE);
        mMediaHmiData.setConnectionStatusData(deviceConnectionInfo);
        assertEquals(Constants.ConnectionStatus.NOT_SUPPORTED,
                mMediaHmiData.getConnectionStatusData(Constants.SourceType.USB1));
    }

    /**
     * @brief Method to test getConnectionStatusData() for bt1 disconnected
     */
    @Test
    public void test_getConnectionStatusData_bt1_disconnected() {
        DeviceConnectionInfo deviceConnectionInfo = new DeviceConnectionInfo(
                Constants.SourceType.BTA, Constants.ConnectionStatus.DISCONNECTED,
                Constants.DeviceType.NONE);
        mMediaHmiData.setConnectionStatusData(deviceConnectionInfo);
        assertEquals(Constants.ConnectionStatus.DISCONNECTED,
                mMediaHmiData.getConnectionStatusData(Constants.SourceType.BTA));
    }

    /**
     * @brief Method to test getConnectionStatusData() for bt1 connected
     */
    @Test
    public void test_getConnectionStatusData_bt1_connected() {
        DeviceConnectionInfo deviceConnectionInfo = new DeviceConnectionInfo(
                Constants.SourceType.BTA, Constants.ConnectionStatus.CONNECTED,
                Constants.DeviceType.NONE);
        mMediaHmiData.setConnectionStatusData(deviceConnectionInfo);
        assertEquals(Constants.ConnectionStatus.CONNECTED,
                mMediaHmiData.getConnectionStatusData(Constants.SourceType.BTA));
    }

    /**
     * @brief Method to test getConnectionStatusData() for bt1 not supported
     */
    @Test
    public void test_getConnectionStatusData_bt1_not_supported() {
        DeviceConnectionInfo deviceConnectionInfo = new DeviceConnectionInfo(
                Constants.SourceType.BTA, Constants.ConnectionStatus.NOT_SUPPORTED,
                Constants.DeviceType.NONE);
        mMediaHmiData.setConnectionStatusData(deviceConnectionInfo);
        assertEquals(Constants.ConnectionStatus.NOT_SUPPORTED,
                mMediaHmiData.getConnectionStatusData(Constants.SourceType.BTA));
    }

    /**
     * @brief Method to test getConnectionStatusData() for invalid disconnected
     */
    @Test
    public void test_getConnectionStatusData_none_disconnected() {
        DeviceConnectionInfo deviceConnectionInfo = new DeviceConnectionInfo(
                Constants.SourceType.NONE, Constants.ConnectionStatus.DISCONNECTED,
                Constants.DeviceType.NONE);
        mMediaHmiData.setConnectionStatusData(deviceConnectionInfo);
        assertEquals(Constants.ConnectionStatus.DISCONNECTED,
                mMediaHmiData.getConnectionStatusData(Constants.SourceType.NONE));
    }

    /**
     * @brief Method to test getConnectionStatusData() for invalid connected
     */
    @Test
    public void test_getConnectionStatusData_none_connected() {
        DeviceConnectionInfo deviceConnectionInfo = new DeviceConnectionInfo(
                Constants.SourceType.NONE, Constants.ConnectionStatus.CONNECTED,
                Constants.DeviceType.NONE);
        mMediaHmiData.setConnectionStatusData(deviceConnectionInfo);
        assertEquals(Constants.ConnectionStatus.DISCONNECTED,
                mMediaHmiData.getConnectionStatusData(Constants.SourceType.NONE));
    }

    /**
     * @brief Method to test getConnectionStatusData() for invalid not supported
     */
    @Test
    public void test_getConnectionStatusData_none_not_supported() {
        DeviceConnectionInfo deviceConnectionInfo = new DeviceConnectionInfo(
                Constants.SourceType.NONE, Constants.ConnectionStatus.NOT_SUPPORTED,
                Constants.DeviceType.NONE);
        mMediaHmiData.setConnectionStatusData(deviceConnectionInfo);
        assertEquals(Constants.ConnectionStatus.DISCONNECTED,
                mMediaHmiData.getConnectionStatusData(Constants.SourceType.NONE));
    }

    /**
     * @brief Method to test getShuffleStatus() with Off
     */
    @Test
    public void test_getShuffleStatus_off() {
        mMediaHmiData.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
        assertEquals(Constants.ShuffleStatus.SHUFFLE_OFF, mMediaHmiData.getShuffleStatus());
    }

    /**
     * @brief Method to test getShuffleStatus() with On
     */
    @Test
    public void test_getShuffleStatus_on() {
        mMediaHmiData.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_ON);
        assertEquals(Constants.ShuffleStatus.SHUFFLE_ON, mMediaHmiData.getShuffleStatus());
    }

    /**
     * @brief Method to test getShuffleStatus() with notsupported
     */
    @Test
    public void test_getShuffleStatus_notsupported() {
        mMediaHmiData.setShuffleStatus(Constants.ShuffleStatus.NOT_SUPPORTED);
        assertEquals(Constants.ShuffleStatus.NOT_SUPPORTED, mMediaHmiData.getShuffleStatus());
    }

    /**
     * @brief Method to test getRepeatStatus() with Off
     */
    @Test
    public void test_getRepeatStatus_off() {
        mMediaHmiData.setRepeatStatus(Constants.RepeatStatus.REPEAT_OFF);
        assertEquals(Constants.RepeatStatus.REPEAT_OFF, mMediaHmiData.getRepeatStatus());
    }

    /**
     * @brief Method to test getRepeatStatus() with One
     */
    @Test
    public void test_getRepeatStatus_one() {
        mMediaHmiData.setRepeatStatus(Constants.RepeatStatus.REPEAT_ONE);
        assertEquals(Constants.RepeatStatus.REPEAT_ONE, mMediaHmiData.getRepeatStatus());
    }

    /**
     * @brief Method to test getRepeatStatus() with all
     */
    @Test
    public void test_getRepeatStatus_all() {
        mMediaHmiData.setRepeatStatus(Constants.RepeatStatus.REPEAT_ALL);
        assertEquals(Constants.RepeatStatus.REPEAT_ALL, mMediaHmiData.getRepeatStatus());
    }

    /**
     * @brief Method to test getRepeatStatus() with notsupported
     */
    @Test
    public void test_getRepeatStatus_not_supported() {
        mMediaHmiData.setRepeatStatus(Constants.RepeatStatus.NOT_SUPPORTED);
        assertEquals(Constants.RepeatStatus.NOT_SUPPORTED, mMediaHmiData.getRepeatStatus());
    }

    /**
     * @brief Method to test getIndexingStatus() with started
     */
    @Test
    public void test_getIndexingStatus_started() {
        MediaIndexingStatus indexingStatus =
                new MediaIndexingStatus(Constants.IndexingStatus.STARTED, MediaConstants.CONST_ZERO);
        mMediaHmiData.setIndexingStatus(indexingStatus);
        assertEquals(Constants.IndexingStatus.STARTED,
                mMediaHmiData.getIndexingStatus().getIndexingProgress());
    }

    /**
     * @brief Method to test getIndexingStatus() with inprogress
     */
    @Test
    public void test_getIndexingStatus_inProgress() {
        MediaIndexingStatus indexingStatus =
                new MediaIndexingStatus(Constants.IndexingStatus.IN_PROGRESS, MediaConstants.CONST_ZERO);
        mMediaHmiData.setIndexingStatus(indexingStatus);
        assertEquals(Constants.IndexingStatus.IN_PROGRESS,
                mMediaHmiData.getIndexingStatus().getIndexingProgress());
    }

    /**
     * @brief Method to test getIndexingStatus() with completed
     */
    @Test
    public void test_getIndexingStatus_completed() {
        MediaIndexingStatus indexingStatus =
                new MediaIndexingStatus(Constants.IndexingStatus.COMPLETED, MediaConstants.CONST_ZERO);
        mMediaHmiData.setIndexingStatus(indexingStatus);
        assertEquals(Constants.IndexingStatus.COMPLETED,
                mMediaHmiData.getIndexingStatus().getIndexingProgress());
    }

    /**
     * @brief Method to test getIndexingStatus() with notavailable
     */
    @Test
    public void test_getIndexingStatus_notAvailable() {
        MediaIndexingStatus indexingStatus = new MediaIndexingStatus(
                Constants.IndexingStatus.NOT_AVAILABLE, MediaConstants.CONST_ZERO);
        mMediaHmiData.setIndexingStatus(indexingStatus);
        assertEquals(Constants.IndexingStatus.NOT_AVAILABLE,
                mMediaHmiData.getIndexingStatus().getIndexingProgress());
    }

    /**
     * @brief Method to test setConnectionStatusData() with null
     */
    @Test
    public void test_setConnectionStatusData() {
        mMediaHmiData.setConnectionStatusData(null);
        mMediaHmiData.getConnectionStatusData(0);
    }

    /**
     * @brief Method to test setCurrentSourceStateData()
     */
    @Test
    public void test_setCurrentSourceStateData() {
        mMediaHmiData.setCurrentSourceStateData(mSourceStateInfo);
        mMediaHmiData.getCurrentSourceStateData();
    }

    /**
     * @brief Method to test setCurrentSourceStateData() with null
     */
    @Test
    public void test_setCurrentSourceStateData_null() {
        SourceStateInfo sourceStateInfo=mock(SourceStateInfo.class);
        mMediaHmiData.setCurrentSourceStateData(sourceStateInfo);
        assertEquals(sourceStateInfo, mMediaHmiData.getCurrentSourceStateData());
    }

    /**
     * @brief Method to test setCurrentTrackData()
     */
    @Test
    public void test_setCurrentTrackData() {
        mMediaHmiData.setCurrentTrackData(mTrackInfo);
        assertEquals(mTrackInfo, mMediaHmiData.getCurrentTrackData());
    }

    /**
     * @brief Method to test setCurrentTrackData() with null
     */
    @Test
    public void test_setCurrentTrackData_null() {
        mMediaHmiData.setCurrentTrackData(null);
        assertEquals(null, mMediaHmiData.getCurrentTrackData());
    }

    /**
     * @brief Method to test setAlbumArtData()
     */
    @Test
    public void test_setAlbumArtData() {
        String albumArtPAth = "AlbumArtPath";
        mMediaHmiData.setAlbumArtData(albumArtPAth);
        assertEquals(albumArtPAth, mMediaHmiData.getAlbumArtData());
    }

    /**
     * @brief Method to test setAlbumArtData() with empty string
     */
    @Test
    public void test_setAlbumArtData_empty() {
        mMediaHmiData.setAlbumArtData(MediaConstants.EMPTY_STRING);
        assertEquals(MediaConstants.EMPTY_STRING, mMediaHmiData.getAlbumArtData());
    }

    /**
     * @brief Method to test setMspLogoData
     */
    @Test
    public void test_setMspLogoData() {
        String mspLogoPath = "mspLogoPath";
        mMediaHmiData.setMspLogoData(mspLogoPath);
        assertEquals(mspLogoPath, mMediaHmiData.getMspLogoData());
    }

    /**
     * @brief Method to test getMspLogoData
     */
    @Test
    public void test_getMspLogoData() {
        String mspLogoPath = "mspLogoPath";
        mMediaHmiData.setMspLogoData(mspLogoPath);
        mMediaHmiData.getMspLogoData();
        assertEquals(mspLogoPath, mMediaHmiData.getMspLogoData());
    }

    /**
     * @brief Method to test setErrorData() with file error
     */
    @Test
    public void test_setErrorData_file_error() {
        mMediaHmiData.setErrorData(Constants.ErrorStatus.FILE_ERROR);
        assertEquals(Constants.ErrorStatus.FILE_ERROR, mMediaHmiData.getErrorData());
    }

    /**
     * @brief Method to test setErrorData() with no error
     */
    @Test
    public void test_setErrorData_no_error() {
        mMediaHmiData.setErrorData(Constants.ErrorStatus.NO_ERROR);
        assertEquals(Constants.ErrorStatus.NO_ERROR, mMediaHmiData.getErrorData());
    }

    /**
     * @brief Method to test setErrorData() with unknown error
     */
    @Test
    public void test_setErrorData_unknown_error() {
        mMediaHmiData.setErrorData(Constants.ErrorStatus.UNKNOWN);
        assertEquals(Constants.ErrorStatus.UNKNOWN, mMediaHmiData.getErrorData());
    }

    /**
     * @brief Method to test setPlayStatus() with Play
     */
    @Test
    public void test_setPlayStatus_play() {
        mMediaHmiData.setPlayStatus(Constants.PlayStatus.PLAY);
        assertEquals(Constants.PlayStatus.PLAY, mMediaHmiData.getPlayStatus());
    }

    /**
     * @brief Method to test setPlayStatus() with Pause
     */
    @Test
    public void test_setPlayStatus_pause() {
        mMediaHmiData.setPlayStatus(Constants.PlayStatus.PAUSE);
        assertEquals(Constants.PlayStatus.PAUSE, mMediaHmiData.getPlayStatus());
    }

    /**
     * @brief Method to test setShuffleStatus() with Off
     */
    @Test
    public void test_setShuffleStatus_off() {
        mMediaHmiData.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
        assertEquals(Constants.ShuffleStatus.SHUFFLE_OFF, mMediaHmiData.getShuffleStatus());
    }

    /**
     * @brief Method to test setShuffleStatus() with On
     */
    @Test
    public void test_setShuffleStatus_on() {
        mMediaHmiData.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_ON);
        assertEquals(Constants.ShuffleStatus.SHUFFLE_ON, mMediaHmiData.getShuffleStatus());
    }

    /**
     * @brief Method to test setShuffleStatus() with notsupported
     */
    @Test
    public void test_setShuffleStatus_notsupported() {
        mMediaHmiData.setShuffleStatus(Constants.ShuffleStatus.NOT_SUPPORTED);
        assertEquals(Constants.ShuffleStatus.NOT_SUPPORTED, mMediaHmiData.getShuffleStatus());
    }

    /**
     * @brief Method to test setRepeatStatus() with Off
     */
    @Test
    public void test_setRepeatStatus_off() {
        mMediaHmiData.setRepeatStatus(Constants.RepeatStatus.REPEAT_OFF);
        assertEquals(Constants.RepeatStatus.REPEAT_OFF, mMediaHmiData.getRepeatStatus());
    }

    /**
     * @brief Method to test setRepeatStatus() with One
     */
    @Test
    public void test_setRepeatStatus_one() {
        mMediaHmiData.setRepeatStatus(Constants.RepeatStatus.REPEAT_ONE);
        assertEquals(Constants.RepeatStatus.REPEAT_ONE, mMediaHmiData.getRepeatStatus());
    }

    /**
     * @brief Method to test setRepeatStatus() with all
     */
    @Test
    public void test_setRepeatStatus_all() {
        mMediaHmiData.setRepeatStatus(Constants.RepeatStatus.REPEAT_ALL);
        assertEquals(Constants.RepeatStatus.REPEAT_ALL, mMediaHmiData.getRepeatStatus());
    }

    /**
     * @brief Method to test setRepeatStatus() with not supported
     */
    @Test
    public void test_setRepeatStatus_not_supported() {
        mMediaHmiData.setRepeatStatus(Constants.RepeatStatus.NOT_SUPPORTED);
        assertEquals(Constants.RepeatStatus.NOT_SUPPORTED, mMediaHmiData.getRepeatStatus());
    }

    /**
     * @brief Method to test getControllerList()
     */
    @Test
    public void test_getControllerList() {
        mMediaHmiData.setControllerList(mControllerList);
        assertEquals(mControllerList, mMediaHmiData.getControllerList());
    }

    /**
     * @brief Method to test_getControllerList_null() with null
     */
    @Test
    public void test_getControllerList_null() {
        ControllerList controllerList = null;
        mMediaHmiData.setControllerList(controllerList);
        assertEquals(controllerList, mMediaHmiData.getControllerList());
    }

    /**
     * @brief Method to test getBalanceFadeSettings()
     */
    @Test
    public void test_getBalanceFadeSettings() {
        mMediaHmiData.setBalanceFadeSettings(mBalanceFadeValues);
        assertEquals(mBalanceFadeValues, mMediaHmiData.getBalanceFadeSettings());
    }

    /**
     * @brief Method to test getBalanceFadeSettings() with null
     */
    @Test
    public void test_getBalanceFadeSettings_null() {
        BalanceFadeValues balanceFadeValues = null;
        mMediaHmiData.setBalanceFadeSettings(balanceFadeValues);
        assertEquals(balanceFadeValues, mMediaHmiData.getBalanceFadeSettings());
    }

    /**
     * @brief Method to test setBalanceFadeSettings()
     */
    @Test
    public void test_setBalanceFadeSettings() {
        mMediaHmiData.setBalanceFadeSettings(mBalanceFadeValues);
        assertEquals(mBalanceFadeValues, mMediaHmiData.getBalanceFadeSettings());
    }

    /**
     * @brief Method to test setBalanceFadeSettings() with null
     */
    @Test
    public void test_setBalanceFadeSettings_null() {
        BalanceFadeValues balanceFadeValues = null;
        mMediaHmiData.setBalanceFadeSettings(balanceFadeValues);
        assertEquals(balanceFadeValues, mMediaHmiData.getBalanceFadeSettings());
    }

    /**
     * @brief Method to test setSurroundSoundSettings() with not Available
     */
    @Test
    public void test_setSurroundSoundSettings_notAvailable() {
        mMediaHmiData.setSurroundSoundSettings(Constants.SurroundStatus.NOT_AVAILABLE);
        assertEquals(Constants.SurroundStatus.NOT_AVAILABLE, mMediaHmiData
                .getSurroundSoundSettings());
    }

    /**
     * @brief Method to test setSurroundSoundSettings() with available
     */
    @Test
    public void test_setSurroundSoundSettings_available() {
        mMediaHmiData.setSurroundSoundSettings(Constants.SurroundStatus.AVAILABLE);
        assertEquals(Constants.SurroundStatus.AVAILABLE, mMediaHmiData.getSurroundSoundSettings());
    }

    /**
     * @brief Method to test setSurroundSoundSettings() with negative boundary
     */
    @Test
    public void test_setSurroundSoundSettings_negativeBoundary() {
        mMediaHmiData.setSurroundSoundSettings(NEGATIVE_BOUNDARY);
        assertEquals(NEGATIVE_BOUNDARY, mMediaHmiData.getSurroundSoundSettings());
    }

    /**
     * @brief Method to test setSurroundSoundSettings() with positive boundary
     */
    @Test
    public void test_setSurroundSoundSettings_positiveBoundary() {
        mMediaHmiData.setSurroundSoundSettings(POSITIVE_BOUNDARY);
        assertEquals(POSITIVE_BOUNDARY, mMediaHmiData.getSurroundSoundSettings());
    }

    /**
     * @brief Method to test setSpeedAdjustedVolSetting() with vol off
     */
    @Test
    public void test_setSpeedAdjustedVolSetting_volOff() {
        mMediaHmiData.setSpeedAdjustedVolSetting(Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF);
        assertEquals(Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_OFF,
                mMediaHmiData.getSpeedAdjustedVolSetting());
    }

    /**
     * @brief Method to test setSpeedAdjustedVolSetting() with vol one
     */
    @Test
    public void test_setSpeedAdjustedVolSetting_volOne() {
        mMediaHmiData.setSpeedAdjustedVolSetting(Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_ONE);
        assertEquals(Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_ONE,
                mMediaHmiData.getSpeedAdjustedVolSetting());
    }

    /**
     * @brief Method to test setSpeedAdjustedVolSetting() with vol two
     */
    @Test
    public void test_setSpeedAdjustedVolSetting_volTwo() {
        mMediaHmiData.setSpeedAdjustedVolSetting(Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_TWO);
        assertEquals(Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_TWO,
                mMediaHmiData.getSpeedAdjustedVolSetting());
    }

    /**
     * @brief Method to test setSpeedAdjustedVolSetting() with vol three
     */
    @Test
    public void test_setSpeedAdjustedVolSetting_volThree() {
        mMediaHmiData.setSpeedAdjustedVolSetting(Constants.SpeedAdjustedVol
                .SPEED_ADJUSTED_VOL_THREE);
        assertEquals(Constants.SpeedAdjustedVol.SPEED_ADJUSTED_VOL_THREE,
                mMediaHmiData.getSpeedAdjustedVolSetting());
    }

    /**
     * @brief Method to test setSpeedAdjustedVolSetting() with negative boundary
     */
    @Test
    public void test_setSpeedAdjustedVolSetting_negativeBoundary() {
        mMediaHmiData.setSpeedAdjustedVolSetting(NEGATIVE_BOUNDARY);
        assertEquals(NEGATIVE_BOUNDARY, mMediaHmiData.getSpeedAdjustedVolSetting());
    }

    /**
     * @brief Method to test setSpeedAdjustedVolSetting() with positive boundary
     */
    @Test
    public void test_setSpeedAdjustedVolSetting_positiveBoundary() {
        mMediaHmiData.setSpeedAdjustedVolSetting(POSITIVE_BOUNDARY);
        assertEquals(POSITIVE_BOUNDARY, mMediaHmiData.getSpeedAdjustedVolSetting());
    }
    /*
     * @brief Method to test getAuxVolumeOffset() with 0
     */
    @Test
    public void test_getAuxVolumeOffset() {
        mMediaHmiData.setAuxVolumeOffset(MediaConstants.CONST_ZERO);
        assertEquals(MediaConstants.CONST_ZERO, mMediaHmiData.getAuxVolumeOffset());
    }

    /**
     * @brief Method to test getAuxVolumeOffset() invalid positive boundary
     */
    @Test
    public void test_getAuxVolumeOffset_positive_boundary() {
        mMediaHmiData.setAuxVolumeOffset(POSITIVE_BOUNDARY);
        assertEquals(MediaConstants.DIGIT_THREE, mMediaHmiData.getAuxVolumeOffset());
    }

    /**
     * @brief Method to test getAuxVolumeOffset() invalid negative boundary
     */
    @Test
    public void test_getAuxVolumeOffset_negative_boundary() {
        mMediaHmiData.setAuxVolumeOffset(NEGATIVE_BOUNDARY);
        assertEquals(MediaConstants.AUX_MINVAL, mMediaHmiData.getAuxVolumeOffset());
    }

    /**
     * @brief Method to test getEqualizerValues with null
     */
    @Test
    public void test_getEqualizerValues_null() {
        EqualizerValues equalizerValues=mock(EqualizerValues.class);
        mMediaHmiData.setEqualizerValues(equalizerValues);
        mMediaHmiData.getEqualizerValues();
    }

    /**
     * @brief Method to test getEqualizerValues()with valid data
     */
    @Test
    public void test_getEqualizerValues() {
        mMediaHmiData.setEqualizerValues(mEqualizerValues);
        mMediaHmiData.getEqualizerValues();
    }

    /**
     * @brief Method to test setEqualizerValues() with null
     */
    @Test
    public void test_setEqualizerValues_null() {
        EqualizerValues equalizerValues = null;
        mMediaHmiData.setEqualizerValues(equalizerValues);
        assertNotNull(mMediaHmiData.getEqualizerValues());
    }

    /**
     * @brief Method to test setEqualizerValues() with valid data
     */
    @Test
    public void test_setEqualizerValues() {
        mMediaHmiData.setEqualizerValues(mEqualizerValues);
        assertNotNull(mMediaHmiData.getEqualizerValues());
    }

    /**
     * @brief Method to test setRadioOffWithDoorSettings() with positive boundary
     */
    @Test
    public void test_setRadioOffWithDoorSettings_positive_boundary(){
        mMediaHmiData.setRadioOffWithDoorSettings(POSITIVE_BOUNDARY);
        assertEquals(POSITIVE_BOUNDARY, mMediaHmiData.getRadioOffWithDoorSettings());
    }

    /**
     * @brief Method to test setAutoRadioSettings() with positive boundary
     */
    @Test
    public void test_setAutoRadioSettings_positive_boundary(){
        mMediaHmiData.setRadioOffWithDoorSettings(POSITIVE_BOUNDARY);
        assertEquals(POSITIVE_BOUNDARY, mMediaHmiData.getRadioOffWithDoorSettings());
    }

    /**
     * @brief Method to test setAutoPlaySettings() with positive boundary
     */
    @Test
    public void test_setAutoPlaySettings_positive_boundary(){
        mMediaHmiData.setRadioOffWithDoorSettings(POSITIVE_BOUNDARY);
        assertEquals(POSITIVE_BOUNDARY, mMediaHmiData.getRadioOffWithDoorSettings());
    }

    /**
     * @brief Method to test getAutoRadioSettings() status Setting
     */
    @Test
    public void test_getAutoRadioSettings() {
        mMediaHmiData.setRadioOffWithDoorSettings(NEGATIVE_BOUNDARY);
        assertEquals(NEGATIVE_BOUNDARY, mMediaHmiData.getRadioOffWithDoorSettings());
    }

    /**
     * @brief Method to test setRadioOffWithDoorSettings() with OFF
     */
    @Test
    public void test_setRadioOffWithDoorSettings_off(){
        mMediaHmiData.setRadioOffWithDoorSettings(Constants
                .RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_OFF);
        assertEquals(Constants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_OFF,
                mMediaHmiData.getRadioOffWithDoorSettings());
    }

    /**
     * @brief Method to test setRadioOffWithDoorSettings() with ON
     */
    @Test
    public void test_setRadioOffWithDoorSettings_on(){
        mMediaHmiData.setRadioOffWithDoorSettings(Constants
                .RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_ON);
        assertEquals(Constants.RadioOffWithDoorStatus.RADIO_OFF_WITH_DOOR_ON,
                mMediaHmiData.getRadioOffWithDoorSettings());
    }

    /**
     * @brief Method to test setLoudnessSettings() with OFF
     */
    @Test
    public void test_setLoudnessSettings_off(){
        mMediaHmiData.setLoudnessSettings(Constants
                .LoudnessStatus.LOUDNESS_SETTING_OFF);
        assertEquals(Constants.LoudnessStatus.LOUDNESS_SETTING_OFF,
                mMediaHmiData.getLoudnessSettings());
    }

    /**
     * @brief Method to test setLoudnessSettings() with ON
     */
    @Test
    public void test_setLoudnessSettings_on(){
        mMediaHmiData.setLoudnessSettings(Constants
                .LoudnessStatus.LOUDNESS_SETTING_ON);
        assertEquals(Constants.LoudnessStatus.LOUDNESS_SETTING_ON,
                mMediaHmiData.getLoudnessSettings());
    }

    /**
     * @brief Method to test getLoudnessSettings() with Off
     */
    @Test
    public void test_getLoudnessSettings_off() {
        mMediaHmiData.setLoudnessSettings(Constants.LoudnessStatus.LOUDNESS_SETTING_OFF);
        assertEquals(Constants.LoudnessStatus.LOUDNESS_SETTING_OFF, mMediaHmiData.getLoudnessSettings());
    }


    /**
     * @brief Method to test getLoudnessSettings() with On
     */
    @Test
    public void test_getLoudnessSettings_on() {
        mMediaHmiData.setLoudnessSettings(Constants.LoudnessStatus.LOUDNESS_SETTING_ON);
        assertEquals(Constants.LoudnessStatus.LOUDNESS_SETTING_ON, mMediaHmiData.getLoudnessSettings());
    }

    /**
     * @brief Method to test setAutoRadioSettings() with ON
     */
    @Test
    public void test_setAutoRadioSettings_on() {
        mMediaHmiData.setAutoRadioSettings(Constants.AutoRadioStatus.AUTO_RADIO_ON);
        assertEquals(Constants.AutoRadioStatus.AUTO_RADIO_ON, mMediaHmiData
                .getAutoRadioSettings());
    }

    /**
     * @brief Method to test setAutoRadioSettings() with OFF
     */
    @Test
    public void test_setAutoRadioSettings_off() {
        mMediaHmiData.setAutoRadioSettings(Constants.AutoRadioStatus.AUTO_RADIO_OFF);
        assertEquals(Constants.AutoRadioStatus.AUTO_RADIO_OFF,
                mMediaHmiData.getAutoRadioSettings());
    }

    /**
     * @brief Method to test setAutoRadioSettings() with Recall
     */
    @Test
    public void test_setAutoRadioSettings_recall() {
        mMediaHmiData.setAutoRadioSettings(Constants.AutoRadioStatus.AUTO_RADIO_RECALL_LAST);
        assertEquals(Constants.AutoRadioStatus.AUTO_RADIO_RECALL_LAST, mMediaHmiData
                .getAutoRadioSettings());
    }

    /**
     * @brief Method to test getRadioOffWithDoorSettings() status Setting
     */
    @Test
    public void test_getRadioOffWithDoorSettings() {
        mMediaHmiData.setAutoRadioSettings(Constants.AutoRadioStatus.AUTO_RADIO_ON);
        assertEquals(Constants.AutoRadioStatus.AUTO_RADIO_ON, mMediaHmiData
                .getAutoRadioSettings());
    }

    /**
     * @brief Method to test setAutoPlaySettings() with ON
     */
    @Test
    public void test_setAutoPlaySettings_on() {
        mMediaHmiData.setAutoPlaySettings(Constants.AutoPlayStatus.AUTO_PLAY_ON);
        assertEquals(Constants.AutoPlayStatus.AUTO_PLAY_ON, mMediaHmiData.getAutoPlaySettings());
    }

    /**
     * @brief Method to test setAutoPlaySettings() with OFF
     */
    @Test
    public void test_setAutoPlaySettings_off() {
        mMediaHmiData.setAutoPlaySettings(Constants.AutoPlayStatus.AUTO_PLAY_OFF);
        assertEquals(Constants.AutoPlayStatus.AUTO_PLAY_OFF, mMediaHmiData.getAutoPlaySettings());
    }

    /**
     * @brief Method to test getAutoPlaySettings() status Setting
     */
    @Test
    public void test_getAutoPlaySettings() {
        mMediaHmiData.setAutoPlaySettings(Constants.AutoPlayStatus.AUTO_PLAY_ON);
        assertEquals(Constants.AutoPlayStatus.AUTO_PLAY_ON, mMediaHmiData.getAutoPlaySettings());
    }

    /**
     * @brief Method to test setAppActiveStatus() with Active
     */
    @Test
    public void test_setAppActiveStatus_active() {
        mMediaHmiData.setAppActiveStatus(MediaConstants.ActiveTag.ACTIVE);
        assertEquals(MediaConstants.ActiveTag.ACTIVE, mMediaHmiData
                .getAppActiveStatus());
    }

    /**
     * @brief Method to test setAppActiveStatus() with Inactive
     */
    @Test
    public void test_setAppActiveStatus_inactive() {
        mMediaHmiData.setAppActiveStatus(MediaConstants.ActiveTag.INACTIVE);
        assertEquals(MediaConstants.ActiveTag.INACTIVE, mMediaHmiData
                .getAppActiveStatus());
    }

    /**
     * @brief Method to test getAppActiveStatus() status Setting
     */
    @Test
    public void test_getAppActiveStatus() {
        mMediaHmiData.setAppActiveStatus(MediaConstants.ActiveTag.INACTIVE);
        assertEquals(MediaConstants.ActiveTag.INACTIVE, mMediaHmiData.getAppActiveStatus());
    }

    /**
     * @brief Method to test getEmergencyCallStatus
     */
    @Test
    public void getEmergencyCallStatus() {
        mMediaHmiData.setEmergencyCallStatus(Constants.EPhoneCallStatus.STARTED);
        assertEquals(Constants.EPhoneCallStatus.STARTED, mMediaHmiData.getEmergencyCallStatus());
    }

    /**
     * @brief Method to test setEmergencyCallStatus
     */
    @Test
    public void setEmergencyCallStatus() {
        mMediaHmiData.setEmergencyCallStatus(Constants.EPhoneCallStatus.STARTED);
        assertEquals(Constants.EPhoneCallStatus.STARTED, mMediaHmiData.getEmergencyCallStatus());
    }

    /**
     * @brief Method to test setRecentSourceList
     */
    @Test
    public void test_setRecentSourceList() {
        int[] sourceList = {Constants.SourceType.RADIO_FM , Constants.SourceType.BTA,
                Constants.SourceType.CP_PROJECTION, Constants.SourceType.SIRIUS_XM,
                Constants.SourceType.DAB
        };
        mMediaHmiData.setRecentSourceList(sourceList);
        assertEquals(sourceList[0], mMediaHmiData.getRecentSourceList()[0]);
        assertEquals(sourceList[sourceList.length -1],
                mMediaHmiData.getRecentSourceList()[mMediaHmiData.getRecentSourceList().length -1]);
    }

    /**
     * @brief Method to test getRecentSourceList()
     */
    @Test
    public void test_getRecentSourceList() {
        int[] sourceList = {Constants.SourceType.RADIO_FM , Constants.SourceType.BTA,
                Constants.SourceType.CP_PROJECTION, Constants.SourceType.SIRIUS_XM,
                Constants.SourceType.DAB
        };
        mMediaHmiData.setRecentSourceList(sourceList);
        assertEquals(sourceList[0], mMediaHmiData.getRecentSourceList()[0]);
        assertEquals(sourceList[sourceList.length -1],
                mMediaHmiData.getRecentSourceList()[mMediaHmiData.getRecentSourceList().length -1]);

    }


    /**
     * @brief Method to test AA device type.
     */
    @Test
    public void testDeviceType() {
        int sourceType = Constants.SourceType.AA_PROJECTION;
        int deviceType = Constants.DeviceType.PROJECTION_WIRED_AA;
        mMediaHmiData.setConnectionStatusData(new DeviceConnectionInfo(sourceType,
                Constants.ConnectionStatus.CONNECTED, deviceType));
        int connectedDeviceType = mMediaHmiData.getConnectedDeviceType(sourceType);
        assertEquals(connectedDeviceType, deviceType);
    }

    /**
     * @brief Method to test CL device type.
     */
    @Test
    public void testDeviceTypeCL() {
        int sourceType = Constants.SourceType.CL_PROJECTION;
        int deviceType = Constants.DeviceType.PROJECTION_WIRED_CL;
        mMediaHmiData.setConnectionStatusData(new DeviceConnectionInfo(sourceType,
                Constants.ConnectionStatus.CONNECTED, deviceType));
        int connectedDeviceType = mMediaHmiData.getConnectedDeviceType(sourceType);
        assertEquals(connectedDeviceType, deviceType);
    }

    /**
     * @brief Method to test CP device type.
     */
    @Test
    public void testDeviceTypeCP() {
        int sourceType = Constants.SourceType.CP_PROJECTION;
        int deviceType = Constants.DeviceType.PROJECTION_WIRED_CP;
        mMediaHmiData.setConnectionStatusData(new DeviceConnectionInfo(sourceType,
                Constants.ConnectionStatus.CONNECTED, deviceType));
        int connectedDeviceType = mMediaHmiData.getConnectedDeviceType(sourceType);
        assertEquals(connectedDeviceType, deviceType);
    }

    /**
     * @brief Method to test USB1 device type.
     */
    @Test
    public void testDeviceTypeUsb1() {
        int sourceType = Constants.SourceType.USB1;
        int deviceType = Constants.DeviceType.MSC;
        mMediaHmiData.setConnectionStatusData(new DeviceConnectionInfo(sourceType,
                Constants.ConnectionStatus.CONNECTED, deviceType));
        int connectedDeviceType = mMediaHmiData.getConnectedDeviceType(sourceType);
        assertEquals(connectedDeviceType, deviceType);
    }

    /**
     * @brief Method to test USB2 device type.
     */
    @Test
    public void testDeviceTypeUsb2() {
        int sourceType = Constants.SourceType.USB2;
        int deviceType = Constants.DeviceType.IPOD;
        mMediaHmiData.setConnectionStatusData(new DeviceConnectionInfo(sourceType,
                Constants.ConnectionStatus.CONNECTED, deviceType));
        int connectedDeviceType = mMediaHmiData.getConnectedDeviceType(sourceType);
        assertEquals(connectedDeviceType, deviceType);
    }

    /**
     * @breif Method to test CP ProjectionType in MediaHmi data for Android auto.
     */
    @Test
    public void test_getProjectionTypeCP() {
        int sourceType = Constants.SourceType.CP_PROJECTION;
        int deviceType = Constants.DeviceType.PROJECTION_WIRED_CP;
        int projectionType = Constants.ProjectionType.APPLE_CARPLAY;
        int connectionStatus = Constants.ConnectionStatus.CONNECTED;
        DeviceConnectionInfo connectionInfo = new DeviceConnectionInfo(sourceType,
                connectionStatus,  deviceType);
        mMediaHmiData.setConnectionStatusData(connectionInfo);
        assertEquals(mMediaHmiData.getProjectionType(Constants.SourceType.CP_PROJECTION),
                projectionType);
    }

    /**
     * @breif Method to test AA ProjectionType in MediaHmi data.
     */
    @Test
    public void test_getProjectionTypeAA() {
        int sourceType = Constants.SourceType.AA_PROJECTION;
        int deviceType = Constants.DeviceType.PROJECTION_WIRED_AA;
        int projectionType = Constants.ProjectionType.ANDROID_AUTO;
        int connectionStatus = Constants.ConnectionStatus.CONNECTED;
        DeviceConnectionInfo connectionInfo = new DeviceConnectionInfo(sourceType,
                connectionStatus,  deviceType);
        mMediaHmiData.setConnectionStatusData(connectionInfo);
        assertEquals(mMediaHmiData.getProjectionType(Constants.SourceType.AA_PROJECTION),
                projectionType);
        mMediaHmiData.getProjectionType(Constants.SourceType.CL_PROJECTION);
    }

    /**
     * @breif Method to test  CL ProjectionType in MediaHmi data.
     */
    @Test
    public void test_getProjectionTypeCL() {
        int sourceType = Constants.SourceType.CL_PROJECTION;
        int deviceType = Constants.DeviceType.PROJECTION_WIRED_CL;
        int projectionType = Constants.ProjectionType.BAIDU_CARLIFE;
        int connectionStatus = Constants.ConnectionStatus.CONNECTED;
        DeviceConnectionInfo connectionInfo = new DeviceConnectionInfo(sourceType,
                connectionStatus, deviceType);
        mMediaHmiData.setConnectionStatusData(connectionInfo);
        assertEquals(mMediaHmiData.getProjectionType(Constants.SourceType.CL_PROJECTION),
                projectionType);
    }

    /**
     * @brief Method to test empty projection type.
     */
    @Test
    public void test_getDisconnectedProjectionType() {
        int projectionType = Constants.ProjectionType.APPLE_CARPLAY;
        assertEquals(mMediaHmiData.getProjectionType(Constants.SourceType.CP_PROJECTION),
                projectionType);
        projectionType = Constants.ProjectionType.ANDROID_AUTO;
        assertEquals(mMediaHmiData.getProjectionType(Constants.SourceType.AA_PROJECTION),
                projectionType);
        projectionType = Constants.ProjectionType.BAIDU_CARLIFE;
        assertEquals(mMediaHmiData.getProjectionType(Constants.SourceType.CL_PROJECTION),
                projectionType);
    }

    /**
     * @brief Method to test projection source information.
     * @throws NoSuchFieldException
     */
    @Test
    public void test_isProjectionSource() throws NoSuchFieldException {
        //Usb1 projection source test
        Whitebox.setInternalState(mMediaHmiData, "mUsb1ProjectionType",
                Constants.ProjectionType.ANDROID_AUTO);
        assertTrue(mMediaHmiData.isProjection(Constants.SourceType.USB1));

        //Usb2 projection source test
        Whitebox.setInternalState(mMediaHmiData, "mUsb2ProjectionType",
                Constants.ProjectionType.ANDROID_AUTO);
        assertTrue(mMediaHmiData.isProjection(Constants.SourceType.USB2));

        //CP_PROJECTION connection status check.
        mMediaHmiData.setConnectionStatusData(new DeviceConnectionInfo(Constants.SourceType.CP_PROJECTION,
                Constants.ConnectionStatus.CONNECTED, Constants.DeviceType.PROJECTION_WIRED_CP));
        assertTrue(mMediaHmiData.isProjection(Constants.SourceType.CP_PROJECTION));

        //AA_PROJECTION connection status check.
        mMediaHmiData.setConnectionStatusData(new DeviceConnectionInfo(Constants.SourceType.AA_PROJECTION,
                Constants.ConnectionStatus.CONNECTED, Constants.DeviceType.PROJECTION_WIRED_AA));
        assertTrue(mMediaHmiData.isProjection(Constants.SourceType.AA_PROJECTION));

        //CL_PROJECTION connection status check.
        mMediaHmiData.setConnectionStatusData(new DeviceConnectionInfo(Constants.SourceType.CL_PROJECTION,
                Constants.ConnectionStatus.CONNECTED, Constants.DeviceType.PROJECTION_WIRED_CL));
        assertTrue(mMediaHmiData.isProjection(Constants.SourceType.CL_PROJECTION));
    }

    /**
     * @brief Method to test active projection type.
     */
    @Test
    public void test_getActiveProjectionType() {
        assertEquals(Constants.ProjectionType.NONE, mMediaHmiData.getActiveProjectionType());
    }

    @Test
    public void test_setPhoneCallActive() {
        mMediaHmiData.setPhoneCallActive(true);
        assertEquals(true, mMediaHmiData.getPhoneCallActive());
    }

    @Test
    public void test_setAnnouncementWaitStatus() {
        mMediaHmiData.setAnnouncementWaitStatus(true);
        assertEquals(true, mMediaHmiData.getAnnouncementWaitStatus());
    }

    @Test
    public void test_getActivePopupReceiptNumber() {
        mMediaHmiData.setActivePopupReceiptNumber(1);
        assertEquals(1, mMediaHmiData.getActivePopupReceiptNumber());
    }

    @Test
    public void test_getSxmChannelNumber() {
        mMediaHmiData.setSxmChannelNumber(1);
        assertEquals(1, mMediaHmiData.getSxmChannelNumber());
    }

    @Test
    public void test_getTopActivity() {
        mMediaHmiData.setTopActivity(1);
        assertEquals(1, mMediaHmiData.getTopActivity());
    }

    @Test
    public void test_getJudgementType() {
        MediaHmiData mediaHmiData = mock(MediaHmiData.class);
        mediaHmiData.setJudgementState(0, Constants.JudgmentType.TYPE_1);
        when(mediaHmiData.getJudgementType()).thenReturn(0);
        assertEquals(0, mMediaHmiData.getJudgementType());
    }

    @Test
    public void test_getFavoriteBarVisibility() {
        mMediaHmiData.setFavoriteBarVisibility(true);
        assertEquals(true, mMediaHmiData.getFavoriteBarVisibility());
    }

    @Test
    public void test_setTabIndex() {
        mMediaHmiData.setTabIndex(0);
        assertEquals(0, mMediaHmiData.getTabIndex());
    }

    @Test
    public void test_initializeSourceData() {
        mMediaHmiData.initializeSourceData();
    }

    /**
     * @brief Method to test setIpodA2dpConnectionStatus() for usb 1 with Active
     */
    @Test
    public void test_setIpodA2dpConnectionStatus_usb1_active() {
        mMediaHmiData.setIpodA2dpConnectionStatus(Constants.SourceType.USB1, MediaConstants.ActiveTag.ACTIVE);
        assertEquals(MediaConstants.ActiveTag.ACTIVE, mMediaHmiData
                .getIpodA2dpConnectionStatus(Constants.SourceType.USB1));
    }
    /**
     * @brief Method to test setIpodA2dpConnectionStatus() for usb 2 with Active
     */
    @Test
    public void test_setIpodA2dpConnectionStatus_usb2_active() {
        mMediaHmiData.setIpodA2dpConnectionStatus(Constants.SourceType.USB2, MediaConstants.ActiveTag.ACTIVE);
        assertEquals(MediaConstants.ActiveTag.ACTIVE, mMediaHmiData
                .getIpodA2dpConnectionStatus(Constants.SourceType.USB2));
    }
    /**
     * @brief Method to test setIpodA2dpConnectionStatus() for usb 1 with Inactive
     */
    @Test
    public void test_setIpodA2dpConnectionStatus_usb1_inactive() {
        mMediaHmiData.setIpodA2dpConnectionStatus(Constants.SourceType.USB1, MediaConstants.ActiveTag.INACTIVE);
        assertEquals(MediaConstants.ActiveTag.INACTIVE, mMediaHmiData
                .getIpodA2dpConnectionStatus(Constants.SourceType.USB1));
    }

    /**
     * @brief Method to test setIpodA2dpConnectionStatus() for usb 2 with Inactive
     */
    @Test
    public void test_setIpodA2dpConnectionStatus_usb2_inactive() {
        mMediaHmiData.setIpodA2dpConnectionStatus(Constants.SourceType.USB2, MediaConstants.ActiveTag.INACTIVE);
        assertEquals(MediaConstants.ActiveTag.INACTIVE, mMediaHmiData
                .getIpodA2dpConnectionStatus(Constants.SourceType.USB2));
    }
    /**
     * @brief Method to test getIpodA2dpConnectionStatus() status
     */
    @Test
    public void test_getIpodA2dpConnectionStatus() {
        mMediaHmiData.setIpodA2dpConnectionStatus(Constants.SourceType.USB1, MediaConstants.ActiveTag.INACTIVE);
        assertEquals(MediaConstants.ActiveTag.INACTIVE,
                mMediaHmiData.getIpodA2dpConnectionStatus(Constants.SourceType.USB2));
    }

    /**
     * @brief Method to test getIpodA2dpConnectionStatus() status
     */
    @Test
    public void test_isProjectionSupportedSource() {
        mMediaHmiData.isProjectionSupportedSource(Constants.SourceType.CP_PROJECTION);
        assertEquals(true,
                mMediaHmiData.isProjectionSupportedSource(Constants.SourceType.CP_PROJECTION));
    }


    /**
     * @brief Method to test getDabPresence
     */
    @Test
    public void testGetDabPresence() {
        mMediaHmiData.getDabPresence();
        Assert.assertNotNull(mMediaHmiData.getDabPresence());
    }

    /**
     * @brief Method to test setDabPresence
     */
    @Test
    public void testSetDabPresence() {
        MediaHmiData mediaHmiData = Mockito.spy(mMediaHmiData);
        mediaHmiData.setDabPresence(true);
        Mockito.verify(mediaHmiData, times(1)).setDabPresence(true);
    }

    /**
     * @brief Method to test getIsRadioSetupSupported
     */
    @Test
    public void testGetIsRadioSetupSupported() {
        MediaHmiData mediaHmiData = Mockito.spy(mMediaHmiData);
        mediaHmiData.getIsRadioSetupSupported();
        Mockito.verify(mediaHmiData, times(1)).getIsRadioSetupSupported();
    }

    /**
     * @brief Method to test getPreviousSourceStateData
     */
    @Test
    public void test_getPreviousSourceStateData() {
        Whitebox.setInternalState(mMediaHmiData, "mPreviousSourceInfo", mSourceStateInfo);
        mMediaHmiData.getPreviousSourceStateData();
        assertEquals(mMediaHmiData.getPreviousSourceStateData(), mSourceStateInfo);
    }

    /**
     * @brief Method to test setDabPresence
     */
    @Test
    public void test_setPreviousSourceStateData() {
        MediaHmiData mediaHmiData = Mockito.spy(mMediaHmiData);
        mediaHmiData.setDabPresence(true);
        Mockito.verify(mediaHmiData, times(1)).setDabPresence(true);
    }


    /**
     * @brief Method to test getDeviceName for USB.
     */
    @Test
    public void testGetDeviceName() throws NoSuchFieldException {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        when(vehicleConfig.getMarketArea())
                .thenReturn(Constants.MarketArea.APAC);
        when(vehicleConfig.getUsbPresence())
                .thenReturn(Constants.UsbPresence.USB_1);
        Whitebox.setInternalState(mMediaHmiData, "mVehicleConfig",
                vehicleConfig);
        Whitebox.setInternalState(mMediaHmiData, "mUsb1DeviceType",
                Constants.DeviceType.MSC);
        String result = mMediaHmiData.getDeviceName(Constants.SourceType.USB1);
        assertNull(result);
    }

    /**
     * @brief Method to test getDeviceName for iPod.
     */
    @Test
    public void testDeviceNameForIPod() throws NoSuchFieldException {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        when(vehicleConfig.getMarketArea())
                .thenReturn(Constants.MarketArea.APAC);
        Whitebox.setInternalState(mMediaHmiData, "mUsb1DeviceType",
                Constants.DeviceType.IPOD);
        String iPod = "iPod";
        Whitebox.setInternalState(mMediaHmiData, "mUsb1DeviceName",
                "iPod");
        String result = mMediaHmiData.getDeviceName(Constants.SourceType.USB1);
        assertEquals(iPod, result);
    }

    /**
     * @brief Method to test getDeviceName for USB presence enabled state.
     */
    @Test
    public void testDeviceNameForUSBPresence() throws NoSuchFieldException {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        when(vehicleConfig.getMarketArea())
                .thenReturn(Constants.MarketArea.APAC);
        when(vehicleConfig.getUsbPresence())
                .thenReturn(Constants.UsbPresence.USB_2);
        Whitebox.setInternalState(mMediaHmiData, "mVehicleConfig",
                vehicleConfig);
        Whitebox.setInternalState(mMediaHmiData, "mUsb1DeviceType",
                Constants.DeviceType.MSC);
        Whitebox.setInternalState(mMediaHmiData, "mUsb1DeviceName",
                "USB_Test_data");
        String result = mMediaHmiData.getDeviceName(Constants.SourceType.USB1);
        assertNull(result);
    }

    /**
     * @brief Method to test getDeviceName for USB presence enabled state.
     */
    @Test
    public void testDeviceNameForNAFTHA() throws NoSuchFieldException {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        when(vehicleConfig.getMarketArea())
                .thenReturn(Constants.MarketArea.NAFTA);
        when(vehicleConfig.getUsbPresence())
                .thenReturn(Constants.UsbPresence.USB_2);
        Whitebox.setInternalState(mMediaHmiData, "mVehicleConfig",
                vehicleConfig);
        Whitebox.setInternalState(mMediaHmiData, "mUsb1DeviceType",
                Constants.DeviceType.MSC);
        Whitebox.setInternalState(mMediaHmiData, "mUsb1DeviceName",
                "USB_Test_data");
        String result = mMediaHmiData.getDeviceName(Constants.SourceType.USB1);
        assertEquals(result, "USB_Test_data");
    }

    /**
     * @brief Method to test getDeviceName for USB presence.
     */
    @Test
    public void testDeviceNameForUsb2() throws NoSuchFieldException {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        when(vehicleConfig.getMarketArea())
                .thenReturn(Constants.MarketArea.APAC);
        when(vehicleConfig.getUsbPresence())
                .thenReturn(Constants.UsbPresence.USB_2);
        Whitebox.setInternalState(mMediaHmiData, "mVehicleConfig",
                vehicleConfig);
        Whitebox.setInternalState(mMediaHmiData, "mUsb2DeviceType",
                Constants.DeviceType.MSC);
        Whitebox.setInternalState(mMediaHmiData, "mUsb2DeviceName",
                "USB_Test_data");
        String result = mMediaHmiData.getDeviceName(Constants.SourceType.USB2);
        assertNull(result);
    }

    /**
     * @brief Method to test connection status for empty device name.
     */
    @Test
    public void testSetConnectionStatusForEmptyDeviceName() {
        DeviceConnectionInfo deviceConnectInfo = new DeviceConnectionInfo(Constants.SourceType.USB1,
                Constants.ConnectionStatus.CONNECTED, Constants.DeviceType.IPOD);
        deviceConnectInfo.setDeviceName(null);
        mMediaHmiData.setConnectionStatusData(deviceConnectInfo);
        assertNull(mMediaHmiData.getDeviceName(Constants.SourceType.USB1));
    }

    /**
     * @brief Method to test setControllerList
     */
    @Test
    public void test_setControllerList() {
        mMediaHmiData.setControllerList(mControllerList);
        mMediaHmiData.getControllerList();
    }

    /**
     * @breif Method to test isAlexaLinked in MediaHmi data.
     */
    @Test
    public void test_isAlexaLinked() {
        mMediaHmiData.setAlexaAuthState(true);
        assertTrue(mMediaHmiData.isAlexaLinked());
    }

    /**
     * @breif Method to test_setAlexaAuthState in MediaHmi data.
     */
    @Test
    public void test_setAlexaAuthState() {
        mMediaHmiData.setAlexaAuthState(true);
        assertTrue(mMediaHmiData.isAlexaLinked());
    }

    /**
     * @breif Method to test_setThumbUpState in MediaHmi data.
     */
    @Test
    public void test_setThumbUpState_true() {
        mMediaHmiData.setThumbUpState(MediaConstants.CONST_TRUE);
        assertTrue(mMediaHmiData.getThumbUpState());
    }

    /**
     * @breif Method to test_setThumbUpState in MediaHmi data.
     */
    @Test
    public void test_setThumbUpState_false() {
        mMediaHmiData.setThumbUpState(MediaConstants.CONST_FALSE);
        assertFalse(mMediaHmiData.getThumbUpState());
    }

    /**
     * @breif Method to test_setThumbDownState in MediaHmi data.
     */
    @Test
    public void test_setThumbDownState_true() {
        mMediaHmiData.setThumbDownState(MediaConstants.CONST_TRUE);
        assertTrue(mMediaHmiData.getThumbDownState());
    }

    /**
     * @breif Method to test_setThumbDownState in MediaHmi data.
     */
    @Test
    public void test_setThumbDownState_false() {
        mMediaHmiData.setThumbDownState(MediaConstants.CONST_FALSE);
        assertFalse(mMediaHmiData.getThumbDownState());
    }

    /**
     * @breif Method to test getThumbUpState in MediaHmi data.
     */
    @Test
    public void test_getThumbUpState_true() throws Exception {
        Whitebox.setInternalState(mMediaHmiData, "mThumbUpState", true);
        boolean result = mMediaHmiData.getThumbUpState();
        Assert.assertEquals(MediaConstants.CONST_TRUE, result);
    }

    /**
     * @breif Method to test getThumbUpState in MediaHmi data.
     */
    @Test
    public void test_getThumbUpState_false() throws Exception {
        Whitebox.setInternalState(mMediaHmiData, "mThumbUpState", false);
        boolean result = mMediaHmiData.getThumbUpState();
        Assert.assertEquals(MediaConstants.CONST_FALSE, result);
    }

    /**
     * @breif Method to test getThumbDownState in MediaHmi data.
     */
    @Test
    public void test_getThumbDownState_true() throws Exception {
        mMediaHmiData.setThumbDownState(MediaConstants.CONST_TRUE);
        boolean result = mMediaHmiData.getThumbDownState();
        Assert.assertEquals(MediaConstants.CONST_TRUE, result);
    }

    /**
     * @breif Method to test getThumbDownState in MediaHmi data.
     */
    @Test
    public void test_getThumbDownState_false() throws Exception {
        mMediaHmiData.setThumbDownState(MediaConstants.CONST_FALSE);
        boolean result = mMediaHmiData.getThumbDownState();
        Assert.assertEquals(MediaConstants.CONST_FALSE, result);
    }

    /**
     * @brief Method to test_setPlayControlStatus_shuffleOn()
     */
    @Test
    public void test_setPlayControlStatus_shuffleOn() {
        ArrayList<ControllerItem> controllerItems = new ArrayList<>();
        ControllerItem controllerItem = mock(ControllerItem.class);
        controllerItems.add(controllerItem);
        when(controllerItem.getControlType()).thenReturn(Constants.ControllerItemType.SHUFFLE);
        when(controllerItem.getIsEnabled()).thenReturn(true);
        when(controllerItem.getIsSelected()).thenReturn(true);
        when(mControllerList.getControllerItemList()).thenReturn(controllerItems);
        mMediaHmiData.setAlexaPlayControlStatus(mControllerList);
        assertEquals(mMediaHmiData.getShuffleStatus(),
                Constants.ShuffleStatus.SHUFFLE_ON);
    }

    /**
     * @brief Method to test_setPlayControlStatus_shuffleOff()
     */
    @Test
    public void test_setPlayControlStatus_shuffleOff() {
        ArrayList<ControllerItem> controllerItems = new ArrayList<>();
        ControllerItem controllerItem = mock(ControllerItem.class);
        controllerItems.add(controllerItem);
        when(controllerItem.getControlType()).thenReturn(Constants.ControllerItemType.SHUFFLE);
        when(controllerItem.getIsEnabled()).thenReturn(false);
        when(controllerItem.getIsSelected()).thenReturn(false);
        when(mControllerList.getControllerItemList()).thenReturn(controllerItems);
        mMediaHmiData.setAlexaPlayControlStatus(mControllerList);
        assertEquals(mMediaHmiData.getShuffleStatus(),
                Constants.ShuffleStatus.SHUFFLE_OFF);
    }

    /**
     * @brief Method to test_setPlayControlStatus_repeatOne()
     */
    @Test
    public void test_setPlayControlStatus_repeatOne() {
        ArrayList<ControllerItem> controllerItems = new ArrayList<>();
        ControllerItem controllerItem = mock(ControllerItem.class);
        controllerItems.add(controllerItem);
        when(controllerItem.getControlType()).thenReturn(Constants.ControllerItemType.LOOP);
        when(controllerItem.getIsEnabled()).thenReturn(true);
        when(controllerItem.getIsSelected()).thenReturn(true);
        when(mControllerList.getControllerItemList()).thenReturn(controllerItems);
        mMediaHmiData.setAlexaPlayControlStatus(mControllerList);
        assertEquals(mMediaHmiData.getRepeatStatus(),
                Constants.RepeatStatus.REPEAT_ONE);
    }

    /**
     * @brief Method to test_setPlayControlStatus_repeatOff()
     */
    @Test
    public void test_setPlayControlStatus_repeatOff() {
        ArrayList<ControllerItem> controllerItems = new ArrayList<>();
        ControllerItem controllerItem = mock(ControllerItem.class);
        controllerItems.add(controllerItem);
        when(controllerItem.getControlType()).thenReturn(Constants.ControllerItemType.LOOP);
        when(controllerItem.getIsEnabled()).thenReturn(false);
        when(controllerItem.getIsSelected()).thenReturn(false);
        when(mControllerList.getControllerItemList()).thenReturn(controllerItems);
        mMediaHmiData.setAlexaPlayControlStatus(mControllerList);
        assertEquals(mMediaHmiData.getRepeatStatus(),
                Constants.RepeatStatus.REPEAT_OFF);
    }

    /**
     * @brief Method to test_setPlayControlStatus_ThumbsUp_true
     */
    @Test
    public void test_setPlayControlStatus_ThumbsUp_true() {
        ArrayList<ControllerItem> controllerItems = new ArrayList<>();
        ControllerItem controllerItem = mock(ControllerItem.class);
        controllerItems.add(controllerItem);
        when(controllerItem.getControlType()).thenReturn(Constants.ControllerItemType.THUMBS_UP);
        when(controllerItem.getIsEnabled()).thenReturn(true);
        when(controllerItem.getIsSelected()).thenReturn(true);
        when(mControllerList.getControllerItemList()).thenReturn(controllerItems);
        mMediaHmiData.setAlexaPlayControlStatus(mControllerList);
        assertTrue(mMediaHmiData.getThumbUpState());
    }

    /**
     * @brief Method to test_setPlayControlStatus_ThumbsUp_false
     */
    @Test
    public void test_setPlayControlStatus_ThumbsUp_false() {
        ArrayList<ControllerItem> controllerItems = new ArrayList<>();
        ControllerItem controllerItem = mock(ControllerItem.class);
        controllerItems.add(controllerItem);
        when(controllerItem.getControlType()).thenReturn(Constants.ControllerItemType.THUMBS_UP);
        when(controllerItem.getIsEnabled()).thenReturn(false);
        when(controllerItem.getIsSelected()).thenReturn(false);
        when(mControllerList.getControllerItemList()).thenReturn(controllerItems);
        mMediaHmiData.setAlexaPlayControlStatus(mControllerList);
        assertFalse(mMediaHmiData.getThumbUpState());
    }

    /**
     * @brief Method to test_setPlayControlStatus_ThumbsUp_true
     */
    @Test
    public void test_setPlayControlStatus_ThumbsDown_true() {
        ArrayList<ControllerItem> controllerItems = new ArrayList<>();
        ControllerItem controllerItem = mock(ControllerItem.class);
        controllerItems.add(controllerItem);
        when(controllerItem.getControlType()).thenReturn(Constants.ControllerItemType.THUMBS_DOWN);
        when(controllerItem.getIsEnabled()).thenReturn(true);
        when(controllerItem.getIsSelected()).thenReturn(true);
        when(mControllerList.getControllerItemList()).thenReturn(controllerItems);
        mMediaHmiData.setAlexaPlayControlStatus(mControllerList);
        assertTrue(mMediaHmiData.getThumbDownState());
    }

    /**
     * @brief Method to test_setPlayControlStatus_ThumbsUp_false
     */
    @Test
    public void test_setPlayControlStatus_ThumbsDown_false() {
        ArrayList<ControllerItem> controllerItems = new ArrayList<>();
        ControllerItem controllerItem = mock(ControllerItem.class);
        controllerItems.add(controllerItem);
        when(controllerItem.getControlType()).thenReturn(Constants.ControllerItemType.THUMBS_DOWN);
        when(controllerItem.getIsEnabled()).thenReturn(false);
        when(controllerItem.getIsSelected()).thenReturn(false);
        when(mControllerList.getControllerItemList()).thenReturn(controllerItems);
        mMediaHmiData.setAlexaPlayControlStatus(mControllerList);
        assertFalse(mMediaHmiData.getThumbDownState());
    }

}