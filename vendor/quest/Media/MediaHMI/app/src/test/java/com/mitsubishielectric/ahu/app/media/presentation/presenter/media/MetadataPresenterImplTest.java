/**
 * @file       MetadataPresenterImplTest.java
 * @brief      This file contains test implementation of MetadataPresenterImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sangeetha Sadanandan
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.media;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaBaseTest;
import com.mitsubishielectric.ahu.app.media.domain.model.IMediaBaseModel;
import com.mitsubishielectric.ahu.app.media.domain.model.media.MetadataModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.IMetadataView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MetadataPresenterImpl.class, LogUtility.class})
/**
 * @brief Test for MetadataPresenterImpl class.
 */

public class MetadataPresenterImplTest {

    /**
     * Variable to store mock object of IMetadataView
     */
    @Mock
    IMetadataView mMetadataView;

    /**
     * Variable to store mock object of MetadataPresenterImpl
     */
    MetadataPresenterImpl mMetadataPresenterImpl;

    /**
     * Variable to store mock object of MetadataModelImpl
     */
    @Mock
    MetadataModelImpl mMetadataModelImpl;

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
     * Variable to store mock object of TrackInfo
     */
    @Mock
    TrackInfo mTrackInfo;

    /**
     * Variable to store value of currentAlbumArt
     */
    String mCurrentAlbumArt = "current_album_art";

    /**
     * Variable to store value of currentMspLogo
     */
    String mMspLogo = "current_msp_logo";

    /**
     * Variable to store value of empty currentAlbumArt
     */
    String mEmptyCurrentAlbumArt = " ";

    /**
     * Variable to store value of invalid value
     */
    int mInvalid = -1;

    /**
     * Variable to store mock object of IndexingStatus
     */
    @Mock
    MediaIndexingStatus mIndexingStatus;

    /**
     * Variable to store object of cover art path
     */
    String coverArtPath;

    /**
     * Variable to store object of msp logo path
     */
    String mspLogoPath;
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
        mMetadataPresenterImpl = new MetadataPresenterImpl(mMetadataView);
        Whitebox.setInternalState(mMetadataPresenterImpl, "mMetadataModel", mMetadataModelImpl);
    }

    /**
     * @brief Method to test getCurrentMetadataInfo
     */
    @Test
    public void test_getCurrentMetadataInfo() {
        when(mMetadataModelImpl.getCurrentTrackInfo()).thenReturn(mTrackInfo);
        assertEquals(mTrackInfo, mMetadataPresenterImpl.getCurrentTrackInfo());
    }

    /**
     * @brief Method to test onNotifyTrackChange
     */
    @Test
    public void test_onNotifyTrackChange() {
        mMetadataPresenterImpl.onNotifyTrackChange(mTrackInfo);
        verify(mMetadataView, times(1)).onNotifyTrackChange(mTrackInfo);
    }

    /**
     * @brief Method to test onNotifyTrackChange with null values
     */
    @Test
    public void test_onNotifyTrackChange_null() {
        TrackInfo info = null;
        mMetadataPresenterImpl.onNotifyTrackChange(info);
        verify(mMetadataView, times(1)).onNotifyTrackChange(info);
    }

    /**
     * @brief Method to test onNotifyDeviceConnection
     */
    @Test
    public void test_onNotifyDeviceConnection() {
        mMetadataPresenterImpl.onNotifyDeviceConnection(mDeviceConnectionInfo);
        verify(mMetadataView, times(1)).
                onNotifyDeviceConnection(mDeviceConnectionInfo);
    }

    /**
     * @brief Method to test onNotifyDeviceConnection with null values
     */
    @Test
    public void test_onNotifyDeviceConnection_null() {
        DeviceConnectionInfo emptyDeviceConnectionInfo = null;
        mMetadataPresenterImpl.onNotifyDeviceConnection(emptyDeviceConnectionInfo);
        verify(mMetadataView, times(1)).
                onNotifyDeviceConnection(emptyDeviceConnectionInfo);
    }

    /**
     * @brief Method to test getCurrentAlbumArt
     */
    @Test
    public void test_getCurrentAlbumArt() {
        when(mMetadataModelImpl.getCurrentAlbumArtPath()).thenReturn(mCurrentAlbumArt);
        assertEquals(mCurrentAlbumArt, mMetadataPresenterImpl.getCurrentAlbumArt());
    }

    /**
     * @brief Method to test getCurrentAlbumArt empty
     */
    @Test
    public void test_getCurrentAlbumArt_empty() {
        when(mMetadataModelImpl.getCurrentAlbumArtPath()).thenReturn(mEmptyCurrentAlbumArt);
        assertEquals(mEmptyCurrentAlbumArt, mMetadataPresenterImpl.getCurrentAlbumArt());
    }

    /**
     * @brief Method to test getCurrentTrackInfo
     */
    @Test
    public void test_getCurrentTrackInfo() {
        when(mMetadataModelImpl.getCurrentTrackInfo()).thenReturn(mTrackInfo);
        assertEquals(mTrackInfo, mMetadataPresenterImpl.getCurrentTrackInfo());
    }

    /**
     * @brief Method to test getCurrentTrackInfo with null
     */
    @Test
    public void test_getCurrentTrackInfo_null() {
        when(mMetadataModelImpl.getCurrentTrackInfo()).thenReturn(null);
        assertEquals(null, mMetadataPresenterImpl.getCurrentTrackInfo());
    }

    /**
     * @brief Method to test getErrorStatus for unknown error
     */
    @Test
    public void test_getErrorStatus_unknown() {
        when(mMetadataModelImpl.getErrorStatus()).thenReturn(Constants.ErrorStatus.UNKNOWN);
        assertEquals(Constants.ErrorStatus.UNKNOWN, mMetadataPresenterImpl.getErrorStatus());
    }

    /**
     * @brief Method to test getErrorStatus with no error
     */
    @Test
    public void test_getErrorStatus_no_error() {
        when(mMetadataModelImpl.getErrorStatus()).thenReturn(Constants.ErrorStatus.NO_ERROR);
        assertEquals(Constants.ErrorStatus.NO_ERROR, mMetadataPresenterImpl.getErrorStatus());
    }

    /**
     * @brief Method to test getErrorStatus with file error
     */
    @Test
    public void test_getErrorStatus_file_error() {
        when(mMetadataModelImpl.getErrorStatus()).thenReturn(Constants.ErrorStatus.FILE_ERROR);
        assertEquals(Constants.ErrorStatus.FILE_ERROR, mMetadataPresenterImpl.getErrorStatus());
    }

    /**
     * @brief Method to test getErrorStatus with invalid
     */
    @Test
    public void test_getErrorStatus_invalid() {
        when(mMetadataModelImpl.getErrorStatus()).thenReturn(mInvalid);
        assertEquals(mInvalid, mMetadataPresenterImpl.getErrorStatus());
    }

    /**
     * @brief Method to test onNotifyFileError with file error
     */
    @Test
    public void test_onNotifyFileError_file_error() {
        mMetadataPresenterImpl.onNotifyFileError(Constants.ErrorStatus.FILE_ERROR);
        verify(mMetadataView, times(1)).
                onNotifyFileError(Constants.ErrorStatus.FILE_ERROR);
    }

    /**
     * @brief Method to test onNotifyFileError with unknown error
     */
    @Test
    public void test_onNotifyFileError_unknown() {
        mMetadataPresenterImpl.onNotifyFileError(Constants.ErrorStatus.UNKNOWN);
        verify(mMetadataView, times(1)).
                onNotifyFileError(Constants.ErrorStatus.UNKNOWN);
    }

    /**
     * @brief Method to test onNotifyFileError with no error
     */
    @Test
    public void test_onNotifyFileError_no_error() {
        mMetadataPresenterImpl.onNotifyFileError(Constants.ErrorStatus.NO_ERROR);
        verify(mMetadataView, times(1)).
                onNotifyFileError(Constants.ErrorStatus.NO_ERROR);
    }

    /**
     * @brief Method to test onNotifyFileError with invalid error
     */
    @Test
    public void test_onNotifyFileError_invalid() {
        mMetadataPresenterImpl.onNotifyFileError(mInvalid);
        verify(mMetadataView, times(1)).onNotifyFileError(mInvalid);
    }

    /**
     * @brief Method to test onNotifyIndexingStatus
     */
    @Test
    public void test_onNotifyIndexingStatus() {
        mMetadataPresenterImpl.onNotifyIndexingStatus(mIndexingStatus);
        verify(mMetadataView, times(1)).onNotifyIndexingStatus(mIndexingStatus);
    }

    /**
     * @brief Method to test onNotifyIndexingStatus with null
     */
    @Test
    public void test_onNotifyIndexingStatus_null() {
        mMetadataPresenterImpl.onNotifyIndexingStatus(null);
        verify(mMetadataView, times(1)).onNotifyIndexingStatus(null);
    }


    /**
     * @brief Method to test onNotifyCoverArtPath
     */
    @Test
    public void test_onNotifyCoverArtPath() {
        mMetadataPresenterImpl.onNotifyCoverArtPath(coverArtPath);
        verify(mMetadataView, times(1)).onNotifyCoverArtPath(coverArtPath);

    }

    /**
     * @brief Method to test onNotifyMspLogoPath
     */
    @Test
    public void test_onNotifyMspLogoPath() {
        mMetadataPresenterImpl.onNotifyMspLogoPath(mspLogoPath);
        verify(mMetadataView, times(1)).onNotifyMspLogoPath(mspLogoPath);
    }

    /**
     * @brief Method to test getCurrentMspLogo
     */
    @Test
    public void test_getCurrentMspLogo() {
        when(mMetadataModelImpl.getCurrentMspLogoPath()).thenReturn(mMspLogo);
        assertEquals(mMspLogo, mMetadataPresenterImpl.getCurrentMspLogo());
    }

    /**
     * @brief Method to test getDeviceName
     */
    @Test
    public void test_getDeviceName() {
        when(mMetadataModelImpl.getDeviceName(Constants.SourceType.USB1)).thenReturn(Constants.DEFAULT_DEVICE_NAME);
        assertEquals(Constants.DEFAULT_DEVICE_NAME, mMetadataPresenterImpl.getDeviceName(Constants.SourceType.USB1));
    }
}
