/**
 * @file       PlayingPresenterImplTest.java
 * @brief      This file contains test implementation of PlayingPresenterImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sangeetha Sadanandan
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import android.os.Bundle;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaBaseTest;
import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.app.media.domain.model.IPlayingModel;
import com.mitsubishielectric.ahu.app.media.domain.model.PlayingModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmMetadataPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IPlayingView;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ZERO;
import static com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants.BUNDLE_SCREEN_NAME_SXM;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
@RunWith(PowerMockRunner.class)
@PrepareForTest({PlayingPresenterImpl.class})
/**
 * @brief Test for PlayingPresenterImpl class.
 */
public class PlayingPresenterImplTest extends MediaBaseTest {

    /**
     * Variable to store mock object of IPlayingView
     */
    @Mock
    IPlayingView mPlayingView;

    /**
     * Variable to store mock object of IMediaBaseModel
     */
    @Mock
    private IMediaBaseModel mMediaBaseModel;

    /**
     * Variable to store mock object of PlayingPresenterImpl
     */
    @InjectMocks
    PlayingPresenterImpl mPlayingPresenterImpl;

    /**
     * Variable to store mock object of DeviceConnectionInfo
     */
    @Mock
    DeviceConnectionInfo mDeviceConnectionInfo;


    /**
     * Variable to store mock object of SourceStateInfo
     */
    @Mock
    SourceStateInfo mSourceStateInfo;

    /**
     * variable to store mock object of SourceStateInfo
     */
    @Mock
    IPlayingModel mPlayingModel;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        mPlayingPresenterImpl = new PlayingPresenterImpl(mPlayingView);
        Whitebox.setInternalState(mPlayingPresenterImpl, "mPlayingModel", mPlayingModel);
    }

    /**
     * @brief Method to test onNotifyDeviceConnection
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_onNotifyDeviceConnection() throws Exception {
        mPlayingPresenterImpl.onNotifyDeviceConnection(mDeviceConnectionInfo);
        verify(mPlayingView, times(1)).
                onNotifyDeviceConnection(mDeviceConnectionInfo);
    }

    /**
     * @brief Method to test onNotifyDeviceConnection with null values
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_onNotifyDeviceConnection_null() throws Exception {
        DeviceConnectionInfo emptyDeviceConnectionInfo = null;
        mPlayingPresenterImpl.onNotifyDeviceConnection(emptyDeviceConnectionInfo);
        verify(mPlayingView, times(1)).
                onNotifyDeviceConnection(emptyDeviceConnectionInfo);
    }

    /**
     * @brief Method to test onNotifySourceChange
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_onNotifySourceChange() throws Exception {
        mPlayingPresenterImpl.onNotifySourceStateChange(mSourceStateInfo);
        verify(mPlayingView, times(1)).
                onNotifySourceStateChange(mSourceStateInfo);
    }

    /**
     * @brief Method to test onNotifyFileError
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_onNotifyFileError() throws Exception {
        mPlayingPresenterImpl.onNotifyFileError(0);
        verify(mPlayingView, times(1)).
                onNotifyFileError(0);
    }

    /**
     * @brief Method to test onNotifySourceChange with null
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_onNotifySourceChange_none() throws Exception {
        mPlayingPresenterImpl.onNotifySourceStateChange(null);
        verify(mPlayingView, times(1)).
                onNotifySourceStateChange(null);
    }

    /**
     * @brief Method to test onNotifyTrackChange with any data
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_onNotifyTrackChange_any_data() throws Exception {
        mPlayingPresenterImpl.onNotifyTrackChange(null);
        verify(mPlayingView, times(1)).
                onNotifyTrackChange(null);
    }

    /**
     * @brief Method to test onNotifyChangeWaveband with any data
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_onNotifyChangeWaveband_any_data() throws Exception {
        mPlayingPresenterImpl.onWaveBandChanged(null);
        verify(mPlayingView, times(1)).
                onWaveBandChanged(null);
    }

    /**
     * @brief Method to test onNotifyIndexingStatus with any data
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_onNotifyIndexingStatus_any_data() throws Exception {
        mPlayingPresenterImpl.onNotifyIndexingStatus(null);
        verify(mPlayingView, times(1)).
                onNotifyIndexingStatus(null);
    }

    /**
     * @brief Method to test getPresetButtonPressStatus with any data
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getPresetButtonPressStatus() throws Exception {
        mPlayingPresenterImpl.getPresetButtonPressStatus();
        verify(mPlayingModel, times(1)).
                getPresetButtonPressStatus();
    }

    /**
     * @brief Method to test setHighlightedIndex with any data
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_setHighlightedIndex() throws Exception {
        mPlayingPresenterImpl.setHighlightedIndex(CONST_ZERO);
        verify(mPlayingModel, times(1)).
                setHighlightedIndex(CONST_ZERO);
    }

    /**
     * @brief Method to test sxmScreenNavigationEvent
     */
    @Test
    public void test_sxmScreenNavigationEvent() {
        String name = BUNDLE_SCREEN_NAME_SXM;
        mPlayingPresenterImpl.sxmScreenNavigationEvent( name);
        verify(mPlayingView, times(1))
                .sxmScreenNavigationEvent(name);
    }

    /**
     * @brief Method to test notifyCurrentPlayListChanged
     */
    @Test
    public void test_notifyCurrentPlayListChanged() {
        mPlayingPresenterImpl.notifyCurrentPlayListChanged();
        verify(mPlayingView, times(1)).
                notifyCurrentPlayListChanged();
    }

    /**
     * @brief Method to test setPresetButtonPressStatus with any data
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_setPresetButtonPressStatus() throws Exception {
        mPlayingPresenterImpl.setPresetButtonPressStatus(true);
        verify(mPlayingModel, times(1)).
                setPresetButtonPressStatus(true);
    }

    /**
     * @brief Method to test showProjection with any data
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_showProjection() throws Exception {
        mPlayingPresenterImpl.showProjection();
        verify(mPlayingModel, times(1)).
                showProjection();
    }

    /**
     * @brief Method to test getErrorStatus
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getErrorStatus() throws Exception {
        when(mPlayingPresenterImpl.getErrorStatus()).thenReturn(CONST_ZERO);
        assertEquals(CONST_ZERO, mPlayingModel.getErrorStatus());
    }


    /**
     * @brief Method to test getRecentSources w
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getRecentSources() throws Exception {
        int[] arraySource = {2,3};
        when(mPlayingPresenterImpl.getRecentSources(CommonControlConstants.ScreenSize.SEVEN_INCH)).thenReturn(arraySource);
        assertEquals(arraySource, mPlayingModel.getRecentSource(CommonControlConstants.ScreenSize.SEVEN_INCH));
    }

    /**
     * @brief Method to test tunePreset with any data
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_tunePreset() throws Exception {
        StationIdInfo stationIdInfo = new StationIdInfo();
        mPlayingPresenterImpl.tunePreset(Constants.USB_DEVICE_INDEX_ONE, stationIdInfo);
        verify(mPlayingModel, times(1)).
                tunePreset(Constants.USB_DEVICE_INDEX_ONE, stationIdInfo);
    }
}
