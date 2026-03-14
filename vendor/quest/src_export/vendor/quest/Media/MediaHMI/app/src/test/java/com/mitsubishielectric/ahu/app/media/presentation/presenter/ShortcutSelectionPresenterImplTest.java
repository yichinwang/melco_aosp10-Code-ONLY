/**
 * @file       ShortcutSelectionPresenterImplTest.java
 * @brief      This file contains test implementation of MediaBrowseListPresenterImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sreekanth
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaBaseTest;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaProgress;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.app.media.domain.model.IShortcutSelectionModel;

import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;

import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.ShortcutData;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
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
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * @brief This class contains test cases for ShortcutSelectionPresenterImpl class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class ShortcutSelectionPresenterImplTest extends MediaBaseTest{

    /**
    * Variable to store the object of IShortcutSelectionModel.
    */
    @Mock
    IShortcutSelectionModel mIShortcutSelectionModel;

    /**
    * Variable to store the object of IMediaBaseView.
    */
    @Mock
    IMediaBaseView mMediaBaseView;

    /**
    * Variable to store the object of IMediaBaseModel.
    */
    @Mock
    IMediaBaseModel mMediaBaseModel;

    /**
    * Variable to store the object of ShortcutSelectionPresenterImpl.
    */
    @Mock
    ShortcutSelectionPresenterImpl mShortcutSelectionPresenterImpl;
    private LogUtility logUtility;

    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        logUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        super.setUp();
        MockitoAnnotations.initMocks(this);
        mShortcutSelectionPresenterImpl = new ShortcutSelectionPresenterImpl(mMediaBaseView);
        Whitebox.setInternalState(mShortcutSelectionPresenterImpl, "mIShortcutSelectionModel", mIShortcutSelectionModel);
    }

    /**
    * @breif Method to test switchSource.
    */
    @Test
    public void testSwitchSource() throws Exception {
        mShortcutSelectionPresenterImpl.switchSource(Constants.SourceType.NONE);
        verify(mIShortcutSelectionModel, times(1)).switchSource(Constants.SourceType.NONE);
    }

    /**
    * @breif Method to test getSourceOrder.
    */
    @Test
    public void testGetSourceOrder() throws Exception {
        mShortcutSelectionPresenterImpl.switchSource(Constants.SourceType.NONE);
        verify(mIShortcutSelectionModel, times(1)).
                switchSource(Constants.SourceType.NONE);
    }

    /**
    * @breif Method to test addShortcut.
    */
    @Test
    public void testAddShortcut() throws Exception {
        mShortcutSelectionPresenterImpl.addShortcut("15", 0, MediaConstants.WIDGET_SIZE_H100_W50);
        verify(mIShortcutSelectionModel, times(1)).
                addShortcut("15", 0, MediaConstants.WIDGET_SIZE_H100_W50);
    }

    /**
    * @breif Method to test removeShortcut.
    */
    @Test
    public void testRemoveShortcut() throws Exception {
        mShortcutSelectionPresenterImpl.removeShortcut("15");
    }

    /**
    * @breif Method to test getShortcuts.
    */
    @Test
    public void testGetShortcuts() throws Exception {
        List<ShortcutData> mShortcutId = Arrays.<ShortcutData>asList(new ShortcutData(0,
                "15", MediaConstants.WIDGET_SIZE_H100_W50));
        when(mIShortcutSelectionModel.getShortcuts()).thenReturn(mShortcutId);

        List<ShortcutData> result = mShortcutSelectionPresenterImpl.getShortcuts();
        Assert.assertEquals(mShortcutId, result);
    }

    /**
    * @breif Method to test onTuneKnobBrowseEnter.
    */
    @Test
    public void testOnTuneKnobBrowseEnter() throws Exception {
        mShortcutSelectionPresenterImpl.onTuneKnobBrowseEnter();
    }

    /**
    * @breif Method to test onTuneKnobScrolledRight.
    */
    @Test
    public void testOnTuneKnobScrolledRight() throws Exception {
        mShortcutSelectionPresenterImpl.onTuneKnobScrolledRight(0);
    }

    /**
    * @breif Method to test onTuneKnobScrolledLeft.
    */
    @Test
    public void testOnTuneKnobScrolledLeft() throws Exception {
        mShortcutSelectionPresenterImpl.onTuneKnobScrolledLeft(0);
    }

    /**
    * @breif Method to test onPresetButtonPressed.
    */
    @Test
    public void testOnPresetButtonPressed() throws Exception {
        mShortcutSelectionPresenterImpl.onPresetButtonPressed(0, new StationIdInfo(),1,1);
    }

    /**
    * @breif Method to test getCurrentSourceState.
    */
    @Test
    public void testGetCurrentSourceState() throws Exception {
        SourceStateInfo expected = new SourceStateInfo(0);
        when(mIShortcutSelectionModel.getCurrentSourceState()).thenReturn(expected);
        when(mMediaBaseModel.getCurrentSourceState()).thenReturn(expected);
        mShortcutSelectionPresenterImpl.getCurrentSourceState();
    }

    /**
    * @breif Method to test getConnectionStatus.
    */
    @Test
    public void testGetConnectionStatus() throws Exception {
        when(mIShortcutSelectionModel.getConnectionStatus(anyInt())).thenReturn(0);
        when(mMediaBaseModel.getConnectionStatus(anyInt())).thenReturn(0);

        int result = mShortcutSelectionPresenterImpl.getConnectionStatus(0);
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test getConnectedDeviceType.
    */
    @Test
    public void testGetConnectedDeviceType() throws Exception {
        when(mIShortcutSelectionModel.getConnectedDeviceType(anyInt())).thenReturn(0);
        when(mMediaBaseModel.getConnectedDeviceType(anyInt())).thenReturn(0);

        int result = mShortcutSelectionPresenterImpl.getConnectedDeviceType(0);
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test getJudgementState.
    */
    @Test
    public void testGetJudgementState() throws Exception {
        when(mIShortcutSelectionModel.getJudgementState(anyInt())).thenReturn(0);
        when(mMediaBaseModel.getJudgementState(anyInt())).thenReturn(0);

        int result = mShortcutSelectionPresenterImpl.getJudgementState(0);
        Assert.assertEquals(0, result);
    }

    /**
    * @breif Method to test playConfirmationTone.
    */
    @Test
    public void testPlayConfirmationTone() throws Exception {
        mShortcutSelectionPresenterImpl.playConfirmationTone(0);
    }

    @Test
    public void testOnNotifyDdStateChanged() throws Exception {
        mShortcutSelectionPresenterImpl.onNotifyDdStateChanged(0, 0);
    }

    /**
    * @breif Method to test onNotifyPersonalAccountUpdated.
    */
    @Test
    public void testOnNotifyPersonalAccountUpdated() throws Exception {
        mShortcutSelectionPresenterImpl.onNotifyPersonalAccountUpdated(0);
    }

    /**
    * @breif Method to test onNotifySourceStateChange.
    */
    @Test
    public void testOnNotifySourceStateChange() throws Exception {
        mShortcutSelectionPresenterImpl.onNotifySourceStateChange(new SourceStateInfo(0));
    }

    /**
    * @breif Method to test onNotifyDeviceConnection.
    */
    @Test
    public void testOnNotifyDeviceConnection() throws Exception {
        mShortcutSelectionPresenterImpl.onNotifyDeviceConnection(new DeviceConnectionInfo(0, 0, 0));
    }

    /**
    * @breif Method to test notifyProjectionSourceActiveStatus.
    */
    @Test
    public void testNotifyProjectionSourceActiveStatus() throws Exception {
        mShortcutSelectionPresenterImpl.notifyProjectionSourceActiveStatus(true);
    }

    /**
    * @breif Method to test addShortcut.
    */
    @Test
    public void addShortcut() {
        mShortcutSelectionPresenterImpl.addShortcut("15", Constants.SourceType.SIRIUS_XM,
                MediaConstants.WIDGET_SIZE_H100_W50);
    }

    /**
    * @breif Method to test getSourceOrder.
    */
    @Test
    public void getSourceOrder() {
        mShortcutSelectionPresenterImpl.getSourceOrder();
    }

    /**
     * @breif Method to test InitBasePresenter
     */
    @Test
    public void testInitBasePresenter() throws Exception {
        mShortcutSelectionPresenterImpl.initBasePresenter(mock(IMediaBaseView.class), null);
    }

    /**
     * @breif Method to test Start
     */
    @Test
    public void testStart() throws Exception {
        mShortcutSelectionPresenterImpl.start();
    }

    /**
     * @breif Method to test Stop
     */
    @Test
    public void testStop() throws Exception {
        mShortcutSelectionPresenterImpl.stop();
    }

    /**
     * @breif Method to test GetCurrentPlayStatus
     */
    @Test
    public void testGetCurrentPlayStatus() throws Exception {
        when(mIShortcutSelectionModel.getCurrentPlayStatus()).thenReturn(0);
        when(mMediaBaseModel.getCurrentPlayStatus()).thenReturn(0);
        int result = mShortcutSelectionPresenterImpl.getCurrentPlayStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test GetRadioStationInfo
     */
    @Test
    public void testGetRadioStationInfo() throws Exception {
        StationInfo stationInfo =  new StationInfo();
        when(mIShortcutSelectionModel.getRadioStationInfo()).thenReturn(stationInfo);
        when(mMediaBaseModel.getRadioStationInfo()).thenReturn(stationInfo);
        mShortcutSelectionPresenterImpl.getRadioStationInfo();
    }

    /**
     * @breif Method to test GetCurrentFragment
     */
    @Test
    public void testGetCurrentFragment() throws Exception {
        when(mIShortcutSelectionModel.getCurrentFragment()).thenReturn(0);
        when(mMediaBaseModel.getCurrentFragment()).thenReturn(0);
        int result = mShortcutSelectionPresenterImpl.getCurrentFragment();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test SetCurrentFragment
     */
    @Test
    public void testSetCurrentFragment() throws Exception {
        mShortcutSelectionPresenterImpl.setCurrentFragment(0);
    }

    /**
     * @breif Method to test GetAppActiveStatus
     */
    @Test
    public void testGetAppActiveStatus() throws Exception {
        when(mIShortcutSelectionModel.getAppActiveStatus()).thenReturn(0);
        when(mMediaBaseModel.getAppActiveStatus()).thenReturn(0);
        int result = mShortcutSelectionPresenterImpl.getAppActiveStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test SetAppActiveStatus
     */
    @Test
    public void testSetAppActiveStatus() throws Exception {
        mShortcutSelectionPresenterImpl.setAppActiveStatus(0);
    }

    /**
     * @breif Method to test GetIndexingStatus
     */
    @Test
    public void testGetIndexingStatus() throws Exception {
        MediaIndexingStatus mediaIndexingStatus = new MediaIndexingStatus(0, 0);
        when(mIShortcutSelectionModel.getIndexingStatus()).thenReturn(mediaIndexingStatus);
        when(mMediaBaseModel.getIndexingStatus()).thenReturn(mediaIndexingStatus);
        mShortcutSelectionPresenterImpl.getIndexingStatus();
    }

    /**
     * @breif Method to test OnNotifyPlayStatus
     */
    @Test
    public void testOnNotifyPlayStatus() throws Exception {
        mShortcutSelectionPresenterImpl.onNotifyPlayStatus(0);
    }

    /**
     * @breif Method to test OnNotifyTrackChange
     */
    @Test
    public void testOnNotifyTrackChange() throws Exception {
        mShortcutSelectionPresenterImpl.onNotifyTrackChange(new TrackInfo(new MediaMetaData("id", "albumName", 0, "albumSongName", "songUrl", "albumSongDuration", "artist", "year", "composer", "genre"), 0, 0, true));
    }

    /**
     * @breif Method to test OnNotifyProgressUpdate
     */
    @Test
    public void testOnNotifyProgressUpdate() throws Exception {
        mShortcutSelectionPresenterImpl.onNotifyProgressUpdate(new MediaProgress(0, 0));
    }

    /**
     * @breif Method to test OnNotifyShuffleStatus
     */
    @Test
    public void testOnNotifyShuffleStatus() throws Exception {
        mShortcutSelectionPresenterImpl.onNotifyShuffleStatus(0);
    }

    /**
     * @breif Method to test OnNotifyRepeatStatus
     */
    @Test
    public void testOnNotifyRepeatStatus() throws Exception {
        mShortcutSelectionPresenterImpl.onNotifyRepeatStatus(0);
    }

    /**
     * @breif Method to test OnNotifyFileError
     */
    @Test
    public void testOnNotifyFileError() throws Exception {
        mShortcutSelectionPresenterImpl.onNotifyFileError(0);
    }

    /**
     * @breif Method to test OnNotifyFavoriteChange
     */
    @Test
    public void testOnNotifyFavoriteChange() throws Exception {
        mShortcutSelectionPresenterImpl.onNotifyFavoriteChange(new int[]{0});
    }

    /**
     * @breif Method to test OnNotifyIndexingStatus
     */
    @Test
    public void testOnNotifyIndexingStatus() throws Exception {
        mShortcutSelectionPresenterImpl.onNotifyIndexingStatus(new MediaIndexingStatus(0, 0));
    }

    /**
     * @breif Method to test OnNotifyEqualizerStatus
     */
    @Test
    public void testOnNotifyEqualizerStatus() throws Exception {
        mShortcutSelectionPresenterImpl.onNotifyEqualizerStatus(new EqualizerValues(0, 0, 0));
    }

    /**
     * @breif Method to test OnNotifyAuxVolumeOffsetStatus
     */
    @Test
    public void testOnNotifyAuxVolumeOffsetStatus() throws Exception {
        mShortcutSelectionPresenterImpl.onNotifyAuxVolumeOffsetStatus(0);
    }

    /**
     * @breif Method to test OnNotifyBalanceFadeChange
     */
    @Test
    public void testOnNotifyBalanceFadeChange() throws Exception {
        mShortcutSelectionPresenterImpl.onNotifyBalanceFadeChange(new BalanceFadeValues(0, 0, 0, 0f, 0f));
    }

    /**
     * @breif Method to test OnNotifySpeedAdjustedVolumeChange
     */
    @Test
    public void testOnNotifySpeedAdjustedVolumeChange() throws Exception {
        mShortcutSelectionPresenterImpl.onNotifySpeedAdjustedVolumeChange(0);
    }

    /**
     * @breif Method to test OnNotifySurroundSoundChange
     */
    @Test
    public void testOnNotifySurroundSoundChange() throws Exception {
        mShortcutSelectionPresenterImpl.onNotifySurroundSoundChange(0);
    }

    /**
     * @breif Method to test OnNotifyAutoRadioStatus
     */
    @Test
    public void testOnNotifyAutoRadioStatus() throws Exception {
        mShortcutSelectionPresenterImpl.onNotifyAutoRadioStatus(0);
    }

    /**
     * @breif Method to test OnNotifyRadioOffWithDoorStatus
     */
    @Test
    public void testOnNotifyRadioOffWithDoorStatus() throws Exception {
        mShortcutSelectionPresenterImpl.onNotifyRadioOffWithDoorStatus(0);
    }

    /**
     * @breif Method to test OnNotifyAutoPlayStatus
     */
    @Test
    public void testOnNotifyAutoPlayStatus() throws Exception {
        mShortcutSelectionPresenterImpl.onNotifyAutoPlayStatus(0);
    }

    /**
     * @breif Method to test OnNotifyCategoryListItems
     */
    @Test
    public void testOnNotifyCategoryListItems() throws Exception {
        mShortcutSelectionPresenterImpl.onNotifyCategoryListItems(new BrowseList(0, 0, Arrays.<BrowseItem>asList(new BrowseItem("id", "itemName", 0))));
    }

    /**
     * @breif Method to test OnNotifyCoverArtPath
     */
    @Test
    public void testOnNotifyCoverArtPath() throws Exception {
        mShortcutSelectionPresenterImpl.onNotifyCoverArtPath("coverArtPath");
    }

    /**
     * @breif Method to test OnNotifyCurrentTrackListItems
     */
    @Test
    public void testOnNotifyCurrentTrackListItems() throws Exception {
        mShortcutSelectionPresenterImpl.onNotifyCurrentTrackListItems(new BrowseList(0, 0, Arrays.<BrowseItem>asList(new BrowseItem("id", "itemName", 0))));
    }

    /**
     * @breif Method to test OnNotifyDdStateChanged2
     */
    @Test
    public void testOnNotifyDdStateChanged2() throws Exception {
        mShortcutSelectionPresenterImpl.onNotifyDdStateChanged(0, 0);
    }

    /**
     * @breif Method to test OnNotifyPersonalAccountUpdated2
     */
    @Test
    public void testOnNotifyPersonalAccountUpdated2() throws Exception {
        mShortcutSelectionPresenterImpl.onNotifyPersonalAccountUpdated(0);
    }

    /**
     * @breif Method to test OnNotifyMtpBrowseListSize
     */
    @Test
    public void testOnNotifyMtpBrowseListSize() throws Exception {
        mShortcutSelectionPresenterImpl.onNotifyMtpBrowseListSize(0);
    }

    /**
     * @breif Method to test OnNotifyCameraStatus
     */
    @Test
    public void testOnNotifyCameraStatus() throws Exception {
        mShortcutSelectionPresenterImpl.onNotifyCameraStatus(0);
    }
}