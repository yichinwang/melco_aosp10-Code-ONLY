/**
 * @file       FavoriteBarPresenterImplTest.java
 * @brief      This file contains test implementation of FavoriteBarPresenterImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Kiran
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaBaseTest;
import com.mitsubishielectric.ahu.app.media.domain.model.FavoriteBarModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IFavoriteBarView;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for FavoriteBarPresenterImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class FavoriteBarPresenterImplTest extends MediaBaseTest {

    /**
     * Variable to store mock object of FavoriteBarPresenterImpl
     */
    FavoriteBarPresenterImpl mFavoriteBarPresenterImpl;

    /**
     * Variable to store mock object of FavoriteBarModelImpl
     */
    @Mock
    FavoriteBarModelImpl mFavoriteBarModelImpl;

    /**
     * Variable to store mock object of IFavoriteBarView
     */
    @Mock
    IFavoriteBarView mFavoriteBarView;

    /**
     * Variable to store object of StationInfo
     */
    StationInfo mStationInfo;

    /**
     * Variable to store mock object of SourceStateInfo
     */
    @Mock
    SourceStateInfo mSourceStateInfo;

    /**
     * Variable to store the favorite list details.
     */
    int[] mFavoritesList = {
            Constants.SourceType.RADIO_FM,
            Constants.SourceType.RADIO_AM,
            Constants.SourceType.USB1
    };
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
        mFavoriteBarPresenterImpl = new FavoriteBarPresenterImpl(mFavoriteBarView);
        Whitebox.setInternalState(mFavoriteBarPresenterImpl, "mFavoriteBarModel", mFavoriteBarModelImpl);
    }

    /**
     * @brief Method to test switchSource with usb
     */
    @Test
    public void test_switchSource_usb() {
        mFavoriteBarPresenterImpl.switchSource(Constants.SourceType.USB1);
        verify(mFavoriteBarModelImpl, times(1)).
                switchSource(Constants.SourceType.USB1);
    }

    /**
     * @brief Method to test switchSource with bt1
     */
    @Test
    public void test_switchSource_bt1() {
        mFavoriteBarPresenterImpl.switchSource(Constants.SourceType.BTA);
        verify(mFavoriteBarModelImpl, times(1)).
                switchSource(Constants.SourceType.BTA);
    }

    /**
     * @brief Method to test switchSource with RADIO_FM
     */
    @Test
    public void test_switchSource_fm() {
        mFavoriteBarPresenterImpl.switchSource(Constants.SourceType.RADIO_FM);
        verify(mFavoriteBarModelImpl, times(1)).
                switchSource(Constants.SourceType.RADIO_FM);
    }

    /**
     * @brief Method to test switchSource with RADIO_AM
     */
    @Test
    public void test_switchSource_am() {
        mFavoriteBarPresenterImpl.switchSource(Constants.SourceType.RADIO_AM);
        verify(mFavoriteBarModelImpl, times(1)).
                switchSource(Constants.SourceType.RADIO_AM);
    }

    /**
     * @brief Method to test switchSource with AUX
     */
    @Test
    public void test_switchSource_aux() {
        mFavoriteBarPresenterImpl.switchSource(Constants.SourceType.AUX);
        verify(mFavoriteBarModelImpl, times(1)).
                switchSource(Constants.SourceType.AUX);
    }

    /**
     * @brief Method to test switchSource with none
     */
    @Test
    public void test_switchSource_none() {
        mFavoriteBarPresenterImpl.switchSource(Constants.SourceType.NONE);
        verify(mFavoriteBarModelImpl, times(1)).
                switchSource(Constants.SourceType.NONE);
    }

    /**
     * @brief Method to test onNotifySourceStateChange
     */
    @Test
    public void test_onNotifySourceStateChange() {
        mFavoriteBarPresenterImpl.onNotifySourceStateChange(mSourceStateInfo);
        verify(mFavoriteBarView, times(1)).
                onNotifySourceStateChange(mSourceStateInfo);
    }

    /**
     * @brief Method to test onNotifySourceStateChange_invalid with null
     */
    @Test
    public void test_onNotifySourceStateChange_invalid() {
        mFavoriteBarPresenterImpl.onNotifySourceStateChange(null);
        verify(mFavoriteBarView, times(1)).
                onNotifySourceStateChange(null);
    }

    /**
     * @brief Method to test onWaveBandChanged
     */
    @Test
    public void test_onWaveBandChanged() {
        mFavoriteBarPresenterImpl.onWaveBandChanged(null);
        verify(mFavoriteBarView, times(1)).onWaveBandChanged(null);
    }

    /**
     * @brief Method to test onNotifyDeviceConnection
     */
    @Test
    public void test_onNotifyDeviceConnection() {
        mFavoriteBarPresenterImpl.onNotifyDeviceConnection(null);
        verify(mFavoriteBarView, times(1)).
                onNotifyDeviceConnection(null);
    }

    /**
     * @brief Method to test onSeekComplete
     */
    @Test
    public void test_onSeekComplete() {
        mFavoriteBarPresenterImpl.onSeekComplete(1, mStationInfo);
        verify(mFavoriteBarView, times(1)).
                onSeekComplete(1,mStationInfo);
    }

    /**
     * @brief Method to test setSeekProgress
     */
    @Test
    public void test_setSeekProgress() {
        mFavoriteBarPresenterImpl.setSeekProgress(true);
        verify(mFavoriteBarModelImpl, times(1)).setSeekProgress(true);
    }

    /**
     * @brief Method to test setFastSeekScrollStatus
     */
    @Test
    public void test_setFastSeekScrollStatus() {
        mFavoriteBarPresenterImpl.setFastSeekScrollStatus(true);
        verify(mFavoriteBarModelImpl, times(1)).setFastSeekScrollStatus(true);
    }

    /**
     * @brief Method to test onNotifyFavoriteChange
     */
    @Test
    public void test_onNotifyFavoriteChange() {
        mFavoriteBarPresenterImpl.onNotifyFavoriteChange(mFavoritesList);
        verify(mFavoriteBarView, times(1)).onNotifyFavoriteChange(mFavoritesList);
    }

    /**
     * @brief Method to test onNotifyFavoriteChange invalid
     */
    @Test
    public void test_onNotifyFavoriteChange_invalid() {
        mFavoriteBarPresenterImpl.onNotifyFavoriteChange(null);
        verify(mFavoriteBarView, times(1)).onNotifyFavoriteChange(null);
    }

    /**
     * @brief Method to test onTuneComplete
     */
    @Test
    public void test_onTuneComplete() {
        mFavoriteBarPresenterImpl.onTuneComplete(null);
        verify(mFavoriteBarView, times(1)).onTuneComplete(null);
    }

    /**
     * @brief Method to test stopTuneScan
     */
    @Test
    public void test_stopTuneScan() {
        mFavoriteBarPresenterImpl.stopTuneScan();
        verify(mFavoriteBarModelImpl, times(1)).stopTuneScan();
    }

    /**
     * @brief Method to test onWaveBandChanged invalid
     */
    @Test
    public void test_onWaveBandChanged_invalid() {
        mFavoriteBarPresenterImpl.onWaveBandChanged(null);
        verify(mFavoriteBarView, times(1)).onWaveBandChanged(null);
    }

    /**
     * @brief Method to test onNotifyDeviceConnection invalid
     */
    @Test
    public void test_onNotifyDeviceConnection_invalid() {
        mFavoriteBarPresenterImpl.onNotifyDeviceConnection(null);
        verify(mFavoriteBarView, times(1)).onNotifyDeviceConnection(null);
    }

    /**
     * @brief Method to test getFastSeekScrollStatus
     */
    @Test
    public void test_getFastSeekScrollStatus() {
        mFavoriteBarPresenterImpl.getFastSeekScrollStatus();
        verify(mFavoriteBarModelImpl, times(1)).getFastSeekScrollStatus();
    }

    /**
     * @brief Method to test stopSeek
     */
    @Test
    public void test_stopSeek() {
        Mockito.when(mFavoriteBarModelImpl.stopSeek()).thenReturn(Constants.SeekStatus.SEEK_STOP);
        assertEquals(Constants.SeekStatus.SEEK_STOP, mFavoriteBarPresenterImpl.stopSeek());
    }

    /**
     * @brief Method to test getSeekProgress
     */
    @Test
    public void test_getSeekProgress() {
        Mockito.when(mFavoriteBarModelImpl.getSeekProgress()).thenReturn(true);
        assertEquals(true, mFavoriteBarPresenterImpl.getSeekProgress());
    }

    /**
     * @brief Method to test onTuneScanComplete
     */
    @Test
    public void test_onTuneScanComplete() {
        StationInfo stationInfo = new StationInfo();
        mFavoriteBarPresenterImpl.onTuneScanComplete(Constants.DEFAULT_INT_VALUE_ONE, stationInfo);
        verify(mFavoriteBarView,
                times(1)).onTuneScanComplete(Constants.DEFAULT_INT_VALUE_ONE, stationInfo);
    }

    /**
     * @brief Method to test cancelSeek
     */
    @Test
    public void test_cancelSeek() {
        Mockito.when(mFavoriteBarModelImpl.cancelSeek()).thenReturn(Constants.DEFAULT_INT_VALUE_ONE);
        assertEquals(Constants.DEFAULT_INT_VALUE_ONE, mFavoriteBarPresenterImpl.cancelSeek());
    }

    /**
     * @brief Method to test setLowestIndexPreset
     */
    @Test
    public void test_setLowestIndexPreset() {
        mFavoriteBarPresenterImpl.setLowestIndexPreset(true);
        verify(mFavoriteBarModelImpl,
                times(1)).setLowestIndexPreset(true);
    }

    /**
     * @brief Method to test getSelectedSource
     */
    @Test
    public void test_getSelectedSource() {
        Mockito.when(mFavoriteBarModelImpl.getSelectedSource()).thenReturn(Constants.DEFAULT_INT_VALUE_ONE);
        assertEquals(Constants.DEFAULT_INT_VALUE_ONE, mFavoriteBarPresenterImpl.getSelectedSource());
    }

    /**
     * @brief Method to test setSelectedSource
     */
    @Test
    public void test_setSelectedSource() {
        mFavoriteBarPresenterImpl.setSelectedSource(Constants.SourceType.NONE);
        verify(mFavoriteBarModelImpl,
                times(1)).setSelectedSource(Constants.SourceType.NONE);
    }

    /**
     * @brief Method to test cancelTuneScan
     */
    @Test
    public void test_cancelTuneScan() {
        mFavoriteBarPresenterImpl.cancelTuneScan();
        verify(mFavoriteBarModelImpl,
                times(1)).cancelTuneScan();
    }

    /**
     * @brief Method to test getFavoriteBarContent
     */
    @Test
    public void test_getFavoriteBarContent() {
        Mockito.when(mFavoriteBarModelImpl.getFavoriteBarContent()).thenReturn(mFavoritesList);
        assertEquals(mFavoritesList, mFavoriteBarPresenterImpl.getFavoriteBarContent());
    }

    /**
     * @brief Method to test is bt paired device available
     */
    @Test
    public void test_isBtPairedDeviceAvailable() {
        mFavoriteBarPresenterImpl.isBtPairedDeviceAvailable();
    }

    /**
     * @brief Method to test is bt paired device available
     */
    @Test
    public void test_setTouchedPresetItemPosition() {
        mFavoriteBarPresenterImpl.setTouchedPresetItemPosition(1);
        verify(mFavoriteBarModelImpl, atLeastOnce()).setTouchedPresetItemPosition(1);
    }

    /**
     * @brief Method to test showProjection.
     */
    @Test
    public void test_showProjection() {
        mFavoriteBarPresenterImpl.showProjection();
        verify(mFavoriteBarModelImpl, atLeastOnce()).showProjection();
    }

    /**
     * @brief Method to test getPreviousSourceInfo.
     */
    @Test
    public void test_getPreviousSourceInfo() {
        mFavoriteBarPresenterImpl.getPreviousSourceInfo();
        verify(mFavoriteBarModelImpl, atLeastOnce()).getPreviousSourceInfo();
    }
}