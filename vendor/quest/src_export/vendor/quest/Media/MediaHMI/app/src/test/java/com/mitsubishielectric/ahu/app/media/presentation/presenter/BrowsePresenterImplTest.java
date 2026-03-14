/**
 * @file       BrowsePresenterImplTest.java
 * @brief      This file contains test implementation of BrowsePresenterImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Lincy Babu
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaBaseTest;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;

import com.mitsubishielectric.ahu.app.media.domain.model.IBrowseModel;
import com.mitsubishielectric.ahu.app.media.presentation.view.IBrowseView;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;


import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;

import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;

import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import static org.junit.Assert.assertEquals;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Test for BrowsePresenterImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class BrowsePresenterImplTest   {

    /**
     * Variable to store object of BrowsePresenterImpl
     */
    BrowsePresenterImpl mBrowsePresenterImpl;

    /**
     * Variable to store mock object of MediaHmiServiceInterface
     */
    @Mock
    MediaHmiServiceInterface mediaHmiServiceInterface;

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
     * Variable to store mock object of IBrowseView
     */
    @Mock
    IBrowseView mBrowseView;

    /**
     * Variable to store object of SourceStateInfo
     */
    SourceStateInfo sourceStateInfo;

    /**
     * Variable to store mock object of IBrowseModel
     */
    @Mock
    IBrowseModel mBrowseModel;

    /**
     * Variable to store object of ServiceInterfaceManager
     */
    ServiceInterfaceManager serviceInterfaceManager;

    /**
     * Variable to store mock object of MediaIndexingStatus
     */
    @Mock
    MediaIndexingStatus mIndexingStatus;

    /**
     * Variable to store mock object of SourceStateInfo
     */
    @Mock
    SourceStateInfo mSourceStateInfo;

    /**
     * Variable to store mock object of DeviceConnectionInfo
     */
    @Mock
    DeviceConnectionInfo mDeviceConnectionInfo;
    private LogUtility logUtility;

    /**
     * @brief Method to invoke constructor of BrowsePresenterImpl
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        logUtility = mock(LogUtility.class);
        Mockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mBrowsePresenterImpl = new BrowsePresenterImpl(mBrowseView);
        Whitebox.setInternalState(mBrowsePresenterImpl, "mBrowseModel", mBrowseModel);
    }

    /**
     * @brief Method to test getIndexingStatus with completed
     */
    @Test
    public void test_getIndexingStatus_completed() {
        MediaIndexingStatus indexingStatus =
                new MediaIndexingStatus(Constants.IndexingStatus.COMPLETED, MediaConstants.CONST_ZERO);
        when(mBrowsePresenterImpl.getIndexingStatus()).thenReturn(indexingStatus);
        assertEquals(Constants.IndexingStatus.COMPLETED,
                mBrowsePresenterImpl.getIndexingStatus().getIndexingProgress());
    }

    /**
     * @brief Method to test getIndexingStatus with in progress
     */
    @Test
    public void test_getIndexingStatus_in_progress() {
        MediaIndexingStatus indexingStatus =
                new MediaIndexingStatus(Constants.IndexingStatus.IN_PROGRESS, MediaConstants.CONST_ZERO);
        Mockito.when(mBrowsePresenterImpl.getIndexingStatus()).thenReturn(indexingStatus);
        assertEquals(Constants.IndexingStatus.IN_PROGRESS,
                mBrowsePresenterImpl.getIndexingStatus().getIndexingProgress());
    }

    /**
     * @brief Method to test getIndexingStatus with not available
     */
    @Test
    public void test_getIndexingStatus_not_available() {
        MediaIndexingStatus indexingStatus =
                new MediaIndexingStatus(Constants.IndexingStatus.NOT_AVAILABLE, MediaConstants.CONST_ZERO);
        Mockito.when(mBrowsePresenterImpl.getIndexingStatus()).thenReturn(indexingStatus);
        assertEquals(Constants.IndexingStatus.NOT_AVAILABLE,
                mBrowsePresenterImpl.getIndexingStatus().getIndexingProgress());
    }

    /**
     * @brief Method to test getIndexingStatus with started
     */
    @Test
    public void test_getIndexingStatus_started() {
        MediaIndexingStatus indexingStatus =
                new MediaIndexingStatus(Constants.IndexingStatus.STARTED, MediaConstants.CONST_ZERO);
        Mockito.when(mBrowsePresenterImpl.getIndexingStatus()).thenReturn(indexingStatus);
        assertEquals(Constants.IndexingStatus.STARTED,
                mBrowsePresenterImpl.getIndexingStatus().getIndexingProgress());

    }

    /**
     * @brief Method to test getIndexingStatus with invalid
     */
    @Test
    public void test_getIndexingStatus_invalid() {
        Mockito.when(mMediaHmiData.getIndexingStatus()).thenReturn(mIndexingStatus);
        mBrowsePresenterImpl.getIndexingStatus();
    }

    /**
     * @brief Method to test test_onWaveBandChanged
     */
    @Test
    public void test_onWaveBandChanged() {
        mBrowseView.onWaveBandChanged(sourceStateInfo);
    }

    /**
     * @brief Method to test playConfirmationTone with invalid value
     */
    @Test
    public void test_playConfirmationTone_invalid() {
        mBrowsePresenterImpl.playConfirmationTone(Constants.INVALID_VALUE);
        Mockito.verify(mBrowseModel,atLeastOnce()).playConfirmationTone(Constants.INVALID_VALUE);
    }

    /**
     * @brief Method to test playConfirmationTone
     */
    @Test
    public void test_playConfirmationTone() {
        mBrowsePresenterImpl.playConfirmationTone(
                Constants.ConfirmationToneTypes.CONFIRMATION_TONE_2);
    }

    /**
     * @brief Method to test stopSeek
     */
    @Test
    public void test_stopSeek() {
        Mockito.when(mBrowseModel.stopSeek()).thenReturn(Constants.DEFAULT_INT_VALUE_ONE);
        assertEquals(Constants.DEFAULT_INT_VALUE_ONE, mBrowsePresenterImpl.stopSeek());
    }

    /**
     * @brief Method to test getSeekProgress
     */
    @Test
    public void test_getSeekProgress() {
        Mockito.when(mBrowseModel.getSeekProgress()).thenReturn(true);
        assertEquals(true, mBrowsePresenterImpl.getSeekProgress());
    }

    /**
     * @brief Method to test getFastSeekProgress
     */
    @Test
    public void test_getFastSeekProgress() {
        Mockito.when(mBrowseModel.getFastSeekProgress()).thenReturn(false);
        assertEquals(false, mBrowsePresenterImpl.getFastSeekProgress());
    }

    /**
     * @brief Method to test stopTuneScan
     */
    @Test
    public void test_stopTuneScan() {
        mBrowsePresenterImpl.stopTuneScan();
        Mockito.verify(mBrowseModel, times(1)).stopTuneScan();
    }

    /**
     * @brief Method to test notify indexing status.
     */
    @Test
    public void test_onNotifyIndexingStatus() {
        MediaIndexingStatus mediaIndexingStatus =new
                MediaIndexingStatus(Constants.IndexingStatus.STARTED, MediaConstants.CONST_ZERO);
        mBrowsePresenterImpl.onNotifyIndexingStatus(mediaIndexingStatus);
        Mockito.verify(mBrowseView, times(1)).
                onNotifyIndexingStatus(mediaIndexingStatus);
    }

    /**
     * @brief Method to test onNotifySourceChange
     */
    @Test
    public void test_onNotifySourceChange() {
        mBrowsePresenterImpl.onNotifySourceStateChange(mSourceStateInfo);
        Mockito.verify(mBrowseView, times(1)).
                onNotifySourceStateChange(mSourceStateInfo);
    }

    /**
     * @brief Method to test onNotifyDeviceConnection
     */
    @Test
    public void test_onNotifyDeviceConnection() {
        mBrowsePresenterImpl.onNotifyDeviceConnection(mDeviceConnectionInfo);
        Mockito.verify(mBrowseView, times(1)).onNotifyDeviceConnection(mDeviceConnectionInfo);
    }

    /**
     * @brief Method to test onNotifyChangeWaveband
     */
    @Test
    public void test_onNotifyChangeWaveband() {
        mBrowsePresenterImpl.onWaveBandChanged(mSourceStateInfo);
        Mockito.verify(mBrowseView, times(1)).onWaveBandChanged(mSourceStateInfo);
    }

    /**
     * @brief Method to test notifyLoadInitialBrowseScreen
     */
    @Test
    public void test_notifyLoadInitialBrowseScreen() {
        mBrowsePresenterImpl.notifyLoadInitialBrowseScreen();
        Mockito.verify(mBrowseView, times(1)).notifyLoadInitialBrowseScreen();
    }
}