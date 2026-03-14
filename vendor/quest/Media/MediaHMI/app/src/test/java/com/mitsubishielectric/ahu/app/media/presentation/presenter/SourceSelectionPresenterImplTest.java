/**
 * @file       SourceSelectionPresenterImplTest.java
 * @brief      This file contains test implementation of SourceSelectionPresenterImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author     Sangeetha Sadanandan
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaBaseTest;
import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.app.media.domain.model.SourceSelectionModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.ISourceSelectionView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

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
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for SourceSelectionPresenterImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class SourceSelectionPresenterImplTest {

    /**
     * Variable to store mock object of ISourceSelectionView
     */
    @Mock
    ISourceSelectionView mSourceSelectionView;

    /**
     * Variable to store mock object of SourceSelectionPresenterImpl
     */
    @Mock
    SourceSelectionPresenterImpl mSourceSelectionPresenterImpl;

    /**
     * Variable to store mock object of SourceSelectionModelImpl
     */
    @Mock
    SourceSelectionModelImpl mSourceSelectionModelImpl;

    /**
     * Variable to store mock object of DeviceConnectionInfo
     */
    @Mock
    DeviceConnectionInfo mDeviceConnectionInfo;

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
     * Variable to store the Source list details.
     */
    int[] mSourceList = {1, 2, 3, 4, 5, 6};

    /**
     * Variable to store the favorite list details.
     */
    int[] mFavoritesList = {1, 2, 3};

    /**
     * Variable to store the judgement state details.
     */
    int mJudgementState = 1;
    private LogUtility logUtility;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        logUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mSourceSelectionPresenterImpl = new SourceSelectionPresenterImpl(mSourceSelectionView);
        Whitebox.setInternalState(mSourceSelectionPresenterImpl, "mSourceSelectionModel", mSourceSelectionModelImpl);
    }

    /**
     * @brief Method to test start()
     */
    @Test
    public void test_start() {
        mSourceSelectionPresenterImpl.start();
    }

    /**
     * @brief Method to test stop()
     */
    @Test
    public void test_stop() {
        mSourceSelectionPresenterImpl.stop();
    }

    /**
     * @brief Method to test switchSource() with usb
     */
    @Test
    public void test_switchSource_usb() {
        mSourceSelectionPresenterImpl.switchSource(Constants.SourceType.USB1);
    }

    /**
     * @brief Method to test switchSource() with bt1
     */
    @Test
    public void test_switchSource_bt1() {
        mSourceSelectionPresenterImpl.switchSource(Constants.SourceType.BTA);
    }

    /**
     * @brief Method to test switchSource() with none
     */
    @Test
    public void test_switchSource_none() {
        mSourceSelectionPresenterImpl.switchSource(Constants.SourceType.NONE);
    }

    /**
     * @brief Method to test getConnectionStatus()
     */
    @Test
    public void test_getConnectionStatus() {
        Mockito.when(mMediaBaseModel.getConnectionStatus(1)).thenReturn(1);
        mSourceSelectionPresenterImpl.getConnectionStatus(1);
    }

    /**
     * @brief Method to test onNotifySourceChange()
     */
    @Test
    public void test_onNotifySourceChange() {
        mSourceSelectionPresenterImpl.onNotifySourceStateChange(mSourceStateInfo);
        verify(mSourceSelectionView, times(1)).
                onNotifySourceStateChange(mSourceStateInfo);
    }

    /**
     * @brief Method to test onNotifySourceChange() with null
     */
    @Test
    public void test_onNotifySourceChange_invalid() {
        mSourceSelectionPresenterImpl.onNotifySourceStateChange(null);
        verify(mSourceSelectionView, times(1)).
                onNotifySourceStateChange(null);
    }

    /**
     * @brief Method to test onNotifyDeviceConnection()
     */
    @Test
    public void test_onNotifyDeviceConnection() {
        mSourceSelectionPresenterImpl.onNotifyDeviceConnection(mDeviceConnectionInfo);
        verify(mSourceSelectionView, times(1)).
                onNotifyDeviceConnection(mDeviceConnectionInfo);
    }

    /**
     * @brief Method to test onNotifyDeviceConnection() wit null values
     */
    @Test
    public void test_onNotifyDeviceConnection_null() {
        DeviceConnectionInfo emptyDeviceConnectionInfo = null;
        mSourceSelectionPresenterImpl.onNotifyDeviceConnection(emptyDeviceConnectionInfo);
        verify(mSourceSelectionView,
                times(1)).onNotifyDeviceConnection(emptyDeviceConnectionInfo);
    }

    /**
     * @brief Method to test getSourceOrder()
     */
    @Test
    public void test_getSourceOrder() {
        Mockito.when(mSourceSelectionModelImpl.getSourceOrder()).thenReturn(mSourceList);
        mSourceSelectionPresenterImpl.getSourceOrder();
    }

    /**
     * @brief Method to test updateSourceOrder()
     */
    @Test
    public void test_updateSourceOrder() {
        mSourceSelectionPresenterImpl.updateSourceOrder(mSourceList);
    }

    /**
     * @brief Method to test updateFavoriteBarSources()
     */
    @Test
    public void test_updateFavoriteBarSources() {
        mSourceSelectionPresenterImpl.updateFavoriteBarSources(mFavoritesList);
        verify(mSourceSelectionModelImpl,
                times(1)).updateFavoriteBarSources(mFavoritesList);
    }

    /**
     * @brief Method to test getFavoriteBarContent()
     */
    @Test
    public void test_getFavoriteBarContent() {
        Mockito.when(mSourceSelectionModelImpl.getFavoriteBarContent()).thenReturn(mFavoritesList);
        mSourceSelectionPresenterImpl.getFavoriteBarContent();
    }

    /**
     * @brief Method to test onNotifyChangeWaveband() with any data
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_onNotifyChangeWaveband_any_data() throws Exception {
        mSourceSelectionPresenterImpl.onWaveBandChanged(null);
        verify(mSourceSelectionView, times(1)).
                onWaveBandChanged(null);
    }

    /**
     * @brief Method to test getSeekProgress
     */
    @Test
    public void test_getSeekProgress() {
        Mockito.when(mSourceSelectionModelImpl.getSeekProgress()).thenReturn(true);
        assertEquals(true, mSourceSelectionPresenterImpl.getSeekProgress());
    }

    /**
     * @brief Method to test setSeekProgress
     */
    @Test
    public void test_setSeekProgress_true() {
        mSourceSelectionPresenterImpl.setSeekProgress(true);
    }

    /**
     * @brief Method to test setSeekProgress
     */
    @Test
    public void test_setSeekProgress_false() {
        mSourceSelectionPresenterImpl.setSeekProgress(false);
    }

    /**
     * @brief Method to test cancelSeek
     */
    @Test
    public void test_cancelSeek() {
        Mockito.when(mSourceSelectionModelImpl.cancelSeek()).thenReturn(Constants.DEFAULT_INT_VALUE_ONE);
        assertEquals(Constants.DEFAULT_INT_VALUE_ONE, mSourceSelectionPresenterImpl.cancelSeek());
    }

    /**
     * @brief Method to test getFastSeekProgress
     */
    @Test
    public void test_getFastSeekProgress() {
        Mockito.when(mSourceSelectionModelImpl.getFastSeekProgress()).thenReturn(true);
        assertEquals(true, mSourceSelectionPresenterImpl.getFastSeekProgress());
    }

    /**
     * @brief Method to test setFastSeekProgress
     */
    @Test
    public void test_setFastSeekProgress_true() {
        mSourceSelectionPresenterImpl.setFastSeekProgress(true);
    }

    /**
     * @brief Method to test setFastSeekProgress
     */
    @Test
    public void test_setFastSeekProgress_false() {
        mSourceSelectionPresenterImpl.setFastSeekProgress(false);
    }

    /**
     * @brief Method to test cancelTuneScan
     */
    @Test
    public void test_cancelTuneScan() {
        mSourceSelectionPresenterImpl.cancelTuneScan();
    }

    /**
     * @brief Method to test stopTuneScan
     */
    @Test
    public void test_stopTuneScan() {
        mSourceSelectionPresenterImpl.stopTuneScan();
        verify(mSourceSelectionModelImpl,
                times(1)).stopTuneScan();
    }

    /**
     * @brief Method to test stopSeek
     */
    @Test
    public void test_stopSeek() {
        Mockito.when(mSourceSelectionModelImpl.stopSeek()).thenReturn(Constants.DEFAULT_INT_VALUE_ONE);
        assertEquals(Constants.DEFAULT_INT_VALUE_ONE, mSourceSelectionPresenterImpl.stopSeek());
    }

    /**
     * @brief Method to test stopTuneScan
     */
    @Test
    public void test_skip() {
        mSourceSelectionPresenterImpl.skip(Constants.SkipDirection.NEXT, Constants.DEFAULT_INT_VALUE_ONE);
        verify(mSourceSelectionModelImpl,
                times(1)).skip(Constants.SkipDirection.NEXT, Constants.DEFAULT_INT_VALUE_ONE);
    }

    /**
     * @brief Method to test notifyProjectionSourceActiveStatus
     */
    @Test
    public void test_notifyProjectionSourceActiveStatus() {
        SourceSelectionPresenterImpl sourceSelectionPresenterImpl =
                Mockito.spy(mSourceSelectionPresenterImpl);
        sourceSelectionPresenterImpl.notifyProjectionSourceActiveStatus(true);
        verify(sourceSelectionPresenterImpl,atLeastOnce()).notifyProjectionSourceActiveStatus(true);
    }

    /**
     * @brief Method to test getA2dpConnectionStatus
     */
    @Test
    public void test_getA2dpConnectionStatus() {
        Mockito.when(mSourceSelectionModelImpl.getA2dpConnectionStatus(Constants.SourceType.USB2))
                .thenReturn(Constants.DEFAULT_INT_VALUE_ONE);
        assertEquals(Constants.DEFAULT_INT_VALUE_ONE,
                mSourceSelectionPresenterImpl.getA2dpConnectionStatus(Constants.SourceType.USB2));
    }

    /**
     * @brief Method to test showProjection
     */
    @Test
    public void showProjection() {
        SourceSelectionPresenterImpl sourceSelectionPresenterImpl =
                Mockito.spy(mSourceSelectionPresenterImpl);
        sourceSelectionPresenterImpl.showProjection();
        verify(sourceSelectionPresenterImpl, atLeastOnce()).showProjection();
    }

    /**
     * @brief Method to test getPreviousSourceInfo
     */
    @Test
    public void getPreviousSourceInfo() {
        SourceStateInfo sourceStateInfo = new SourceStateInfo(Constants.SourceType.NONE);
        Mockito.when(mSourceSelectionModelImpl.getPreviousSourceInfo()).thenReturn(sourceStateInfo);
        assertEquals(sourceStateInfo, mSourceSelectionPresenterImpl.getPreviousSourceInfo());
    }

    /**
     * @brief Method to test bt paired device available
     */
    @Test
    public void test_isBtPairedDeviceAvailable() {
        mSourceSelectionPresenterImpl.isBtPairedDeviceAvailable();
        mSourceSelectionModelImpl.isBtPairedDeviceAvailable();
        verify(mSourceSelectionModelImpl, atLeastOnce()).isBtPairedDeviceAvailable();
    }
}
