/**
 * @file       AuxPlayingPresenterImplTest.java
 * @brief      This file contains test implementation of AuxPlayingPresenterImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jimmy venattu
 */
package com.mitsubishielectric.ahu.app.media.presentation.presenter.media;

import android.os.HandlerThread;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaProgress;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiChannelData;
import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.app.media.domain.model.media.IAuxPlayingModel;
import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.IAuxPlayingView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.ProjectionDeviceInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.FmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.logging.Handler;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

/**
 * @brief Test for AuxPlayingPresenterImplTest class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
public class AuxPlayingPresenterImplTest {
    /**
     * Variable to store mock object of IAuxPlayingModel
     */
    @Mock
    IAuxPlayingModel mAuxPlayingModel;
    /**
     * Variable to store mock object of IMediaBaseModel
     */
    @Mock
    IMediaBaseModel mMediaBaseModel;

    /**
     * Variable to store mock object of SourceStateInfo
     */
    @Mock
    SourceStateInfo mSourceStateInfo;

    /**
     * Variable to store mock object of IAuxPlayingView
     */
    @Mock
    private IAuxPlayingView mAuxPlayingView;

    /**
     * Variable to store mock object of AuxPlayingPresenterImpl
     */
    AuxPlayingPresenterImpl mAuxPlayingPresenterImpl;
    private LogUtility logUtility;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        logUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mAuxPlayingPresenterImpl = new AuxPlayingPresenterImpl(mAuxPlayingView);
    }

    /**
     * @brief Method to test Get DeviceName
     */
    @Test
    public void testGetDeviceName() throws Exception {
        when(mAuxPlayingModel.getDeviceName(anyInt())).thenReturn("getDeviceNameResponse");

        String result = mAuxPlayingPresenterImpl.getDeviceName(MediaConstants.CONST_ONE);
    }

    /**
     * @brief Method to test OnNotify TrackChange
     */
    @Test
    public void testOnNotifyTrackChange() throws Exception {
        mAuxPlayingPresenterImpl.onNotifyTrackChange(new TrackInfo(new MediaMetaData("id", "albumName", 0, "albumSongName", "songUrl", "albumSongDuration", "artist", "year", "composer", "genre"), 0, 0, true));
    }

    /**
     * @brief Method to test OnNotify IndexingStatus
     */
    @Test
    public void testOnNotifyIndexingStatus() throws Exception {
        mAuxPlayingPresenterImpl.onNotifyIndexingStatus(new MediaIndexingStatus(0, 0));
    }

    /**
     * @brief Method to test OnNotify DeviceConnection
     */
    @Test
    public void testOnNotifyDeviceConnection() throws Exception {
        mAuxPlayingPresenterImpl.onNotifyDeviceConnection(new DeviceConnectionInfo(0, 0, 0));
    }

    /**
     * @brief Method to test OnNotify FileError
     */
    @Test
    public void testOnNotifyFileError() throws Exception {
        mAuxPlayingPresenterImpl.onNotifyFileError(0);
    }

    /**
     * @brief Method to test OnNotify CoverArtPath
     */
    @Test
    public void testOnNotifyCoverArtPath() throws Exception {
        mAuxPlayingPresenterImpl.onNotifyCoverArtPath("coverArtPath");
    }

    /**
     * @brief Method to test InitBasePresenter
     */
    @Test
    public void testInitBasePresenter() throws Exception {
        mAuxPlayingPresenterImpl.initBasePresenter(mock(IMediaBaseView.class), null);
    }

    /**
     * @brief Method to test Start
     */
    @Test
    public void testStart() throws Exception {
        mAuxPlayingPresenterImpl.start();
    }

    /**
     * @brief Method to test Stop
     */
    @Test
    public void testStop() throws Exception {
        mAuxPlayingPresenterImpl.stop();
    }

    /**
     * @brief Method to test OnTuneKnob BrowseEnter
     */
    @Test
    public void testOnTuneKnobBrowseEnter() throws Exception {
        mAuxPlayingPresenterImpl.onTuneKnobBrowseEnter();
    }

    /**
     * @brief Method to test OnTuneKnob ScrolledRight
     */
    @Test
    public void testOnTuneKnobScrolledRight() throws Exception {
        mAuxPlayingPresenterImpl.onTuneKnobScrolledRight(0);
    }

    /**
     * @brief Method to test OnTuneKnob ScrolledLeft
     */
    @Test
    public void testOnTuneKnobScrolledLeft() throws Exception {
        mAuxPlayingPresenterImpl.onTuneKnobScrolledLeft(0);
    }

    /**
     * @brief Method to test OnPreset ButtonPressed
     */
    @Test
    public void testOnPresetButtonPressed() throws Exception {
        mAuxPlayingPresenterImpl.onPresetButtonPressed(0, new StationIdInfo(), 0, 0);
    }

    /**
     * @brief Method to test Set Current Fragment
     */
    @Test
    public void testSetCurrentFragment() throws Exception {
        mAuxPlayingPresenterImpl.setCurrentFragment(0);
    }

    /**
     * @brief Method to test Set App Active Status
     */
    @Test
    public void testSetAppActiveStatus() throws Exception {
        mAuxPlayingPresenterImpl.setAppActiveStatus(0);
    }

    /**
     * @brief Method to test Get Current SourceState
     */
    @Test
    public void testGetCurrentSourceState() throws Exception {
        Mockito.when(mMediaBaseModel.getCurrentSourceState()).thenReturn(mSourceStateInfo);
        mAuxPlayingPresenterImpl.getCurrentSourceState();
    }

    /**
     * @brief Method to test OnNotify DdStateChanged
     */
    @Test
    public void testOnNotifyDdStateChanged() throws Exception {
        mAuxPlayingPresenterImpl.onNotifyDdStateChanged(0, 0);
    }

    /**
     * @brief Method to test onNotify SourceStateChange
     */
    @Test
    public void testOnNotifySourceStateChange() throws Exception {
        mAuxPlayingPresenterImpl.onNotifySourceStateChange(new SourceStateInfo(0));
    }


    /**
     * @brief Method to test onNotify ProgressUpdate
     */
    @Test
    public void testOnNotifyProgressUpdate() throws Exception {
        mAuxPlayingPresenterImpl.onNotifyProgressUpdate(new MediaProgress(0, 0));
    }

    /**
     * @brief Method to test onNotify ShuffleStatus
     */
    @Test
    public void testOnNotifyShuffleStatus() throws Exception {
        mAuxPlayingPresenterImpl.onNotifyShuffleStatus(0);
    }

    /**
     * @brief Method to test onNotify RepeatStatus
     */
    @Test
    public void testOnNotifyRepeatStatus() throws Exception {
        mAuxPlayingPresenterImpl.onNotifyRepeatStatus(0);
    }

    /**
     * @brief Method to test onNotify FavoriteChange
     */
    @Test
    public void testOnNotifyFavoriteChange() throws Exception {
        mAuxPlayingPresenterImpl.onNotifyFavoriteChange(new int[]{0});
    }

    /**
     * @brief Method to test onNotify EqualizerStatus
     */
    @Test
    public void testOnNotifyEqualizerStatus() throws Exception {
        mAuxPlayingPresenterImpl.onNotifyEqualizerStatus(new EqualizerValues(0, 0, 0));
    }

    /**
     * @brief Method to test onNotify AuxVolumeOffsetStatus
     */
    @Test
    public void testOnNotifyAuxVolumeOffsetStatus() throws Exception {
        mAuxPlayingPresenterImpl.onNotifyAuxVolumeOffsetStatus(0);
    }

    /**
     * @brief Method to test onNotify BalanceFadeChange
     */
    @Test
    public void testOnNotifyBalanceFadeChange() throws Exception {
        mAuxPlayingPresenterImpl.onNotifyBalanceFadeChange(new BalanceFadeValues(0, 0, 0, 0f, 0f));
    }

    /**
     * @brief Method to test onNotify SpeedAdjustedVolumeChange
     */
    @Test
    public void testOnNotifySpeedAdjustedVolumeChange() throws Exception {
        mAuxPlayingPresenterImpl.onNotifySpeedAdjustedVolumeChange(0);
    }

    /**
     * @brief Method to test onNotify SurroundSoundChange
     */
    @Test
    public void testOnNotifySurroundSoundChange() throws Exception {
        mAuxPlayingPresenterImpl.onNotifySurroundSoundChange(0);
    }

    /**
     * @brief Method to test onNotify AutoRadioStatus
     */
    @Test
    public void testOnNotifyAutoRadioStatus() throws Exception {
        mAuxPlayingPresenterImpl.onNotifyAutoRadioStatus(0);
    }

    /**
     * @brief Method to test onNotify RadioOffWithDoorStatus
     */
    @Test
    public void testOnNotifyRadioOffWithDoorStatus() throws Exception {
        mAuxPlayingPresenterImpl.onNotifyRadioOffWithDoorStatus(0);
    }

    /**
     * @brief Method to test onNotify AutoPlayStatus
     */
    @Test
    public void testOnNotifyAutoPlayStatus() throws Exception {
        mAuxPlayingPresenterImpl.onNotifyAutoPlayStatus(0);
    }

    /**
     * @brief Method to test onNotify CategoryListItems
     */
    @Test
    public void testOnNotifyCategoryListItems() throws Exception {
        mAuxPlayingPresenterImpl.onNotifyCategoryListItems(new BrowseList(0, 0, Arrays.<BrowseItem>asList(new BrowseItem("id", "itemName", 0))));
    }

    /**
     * @brief Method to test onNotify CurrentTrackListItems
     */
    @Test
    public void testOnNotifyCurrentTrackListItems() throws Exception {
        mAuxPlayingPresenterImpl.onNotifyCurrentTrackListItems(new BrowseList(0, 0, Arrays.<BrowseItem>asList(new BrowseItem("id", "itemName", 0))));
    }

    /**
     * @brief Method to test onNotify BtNowPlayingChange
     */
    @Test
    public void testOnNotifyBtNowPlayingChange() throws Exception {
        mAuxPlayingPresenterImpl.onNotifyBtNowPlayingChange();
    }

    /**
     * @brief Method to test onNotify DdStateChanged2
     */
    @Test
    public void testOnNotifyDdStateChanged2() throws Exception {
        mAuxPlayingPresenterImpl.onNotifyDdStateChanged(0, 0);
    }

    /**
     * @brief Method to test onNotify PersonalAccountUpdated2
     */
    @Test
    public void testOnNotifyPersonalAccountUpdated2() throws Exception {
        mAuxPlayingPresenterImpl.onNotifyPersonalAccountUpdated(0);
    }

    /**
     * @brief Method to test onNotify DeviceConnectionChange
     */
    @Test
    public void testOnNotifyDeviceConnectionChange() throws Exception {
        mAuxPlayingPresenterImpl.onNotifyDeviceConnectionChange(new DeviceConnectionInfo(0, 0, 0));
    }

    /**
     * @brief Method to test onNotify ProjectionDevices
     */
    @Test
    public void testOnNotifyProjectionDevices() throws Exception {
        mAuxPlayingPresenterImpl.onNotifyProjectionDevices(new ProjectionDeviceInfo("deviceId", 0, 0, 0, 0));
    }

    /**
     * @brief Method to test onNotify ProjectionPlayStatus
     */
    @Test
    public void testOnNotifyProjectionPlayStatus() throws Exception {
        mAuxPlayingPresenterImpl.onNotifyProjectionPlayStatus(true);
    }

    /**
     * @brief Method to test onNotify MtpBrowseListSize
     */
    @Test
    public void testOnNotifyMtpBrowseListSize() throws Exception {
        mAuxPlayingPresenterImpl.onNotifyMtpBrowseListSize(0);
    }

    /**
     * @brief Method to test onNotify CameraStatus
     */
    @Test
    public void testOnNotifyCameraStatus() throws Exception {
        mAuxPlayingPresenterImpl.onNotifyCameraStatus(0);
    }

    /**
     * @brief Method to test onNotify ProjectionSourceActiveStatus\
     */
    @Test
    public void testNotifyProjectionSourceActiveStatus() throws Exception {
        mAuxPlayingPresenterImpl.notifyProjectionSourceActiveStatus(true);
    }

    /**
     * @brief Method to test onNotify MtpAvailableCharacterCandidates
     */
    @Test
    public void testOnNotifyMtpAvailableCharacterCandidates() throws Exception {
        mAuxPlayingPresenterImpl.onNotifyMtpAvailableCharacterCandidates("characterCandidates");
    }

    /**
     * @brief Method to test onSeekComplete
     */
    @Test
    public void testOnSeekComplete() throws Exception {
        mAuxPlayingPresenterImpl.onSeekComplete(0, new StationInfo());
    }

    /**
     * @brief Method to test onNotify LoudnessStatus
     */
    @Test
    public void testOnNotifyLoudnessStatus() throws Exception {
        mAuxPlayingPresenterImpl.onNotifyLoudnessStatus(0);
    }

    /**
     * @brief Method to test onNotify AllVolumeLevel
     */
    @Test
    public void testNotifyAllVolumeLevel() throws Exception {
        mAuxPlayingPresenterImpl.notifyAllVolumeLevel(new VolumeData(0, new int[]{0}, 0));
    }
}