/**
 * @file       MetadataModelImplTest.java
 * @brief      This file contains test implementation of MetadataModelImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author     Sangeetha Sadanandan
 */
package com.mitsubishielectric.ahu.app.media.domain.model.media;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaBaseTest;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IMetadataPresenter;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;

import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import static org.mockito.Mockito.when;

/**
 * @brief Test for MetadataModelImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MetadataModelImpl.class, ServiceInterfaceManager.class, LogUtility.class})

public class MetadataModelImplTest {

    /**
     * Variable to store object of MetadataModelImpl
     */
    MetadataModelImpl mMetadataModelImpl;

    /**
     * Variable to store mock object of MediaHmiData
     */
    @Mock
    MediaHmiData mMediaHmiData;

    /**
     * Variable to store mock object of IMetadataPresenter
     */
    @Mock
    IMetadataPresenter mMetadataPresenter;

    /**
     * Variable to store mock object of TrackInfo
     */
    @Mock
    TrackInfo mData;

    /**
     * Variable to store mock object of DeviceConnectionInfo
     */
    @Mock
    DeviceConnectionInfo mDeviceConnectionInfodata;

    /**
     * Variable to store mock object of IndexingStatus
     */
    @Mock
    MediaIndexingStatus mIndexingStatus;

    @Mock
    LogUtility logUtility;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        MockitoAnnotations.initMocks(this);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID)).thenReturn(logUtility);
        mMetadataModelImpl = new MetadataModelImpl(mMetadataPresenter);
        Whitebox.setInternalState(mMetadataModelImpl, "mLogUtility", logUtility);
        ServiceInterfaceManager serviceInterfaceManager= PowerMockito.mock(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
    }

    /**
     * @brief Method to test getCurrentMetadataInfo
     */
    @Test
    public void test_getCurrentMetadataInfo() {
        when(mMediaHmiData.getCurrentTrackData()).thenReturn(mData);
        assertEquals(mData, mMetadataModelImpl.getCurrentTrackInfo());
    }

    /**
     * @brief Method to test getCurrentMetadataInfo with null
     */
    @Test
    public void test_getCurrentMetadataInfo_null() {
        when(mMediaHmiData.getCurrentTrackData()).thenReturn(null);
        assertEquals(null, mMetadataModelImpl.getCurrentTrackInfo());
    }

    /**
     * @brief Method to test getCurrentMetadataInfo with null
     */
    @Test
    public void test_getCurrentAlbumArtPath() {
        mMetadataModelImpl.getCurrentAlbumArtPath();
    }

    /**
     * @brief Method to test getCurrentMspLogoPath
     */
    @Test
    public void test_getCurrentMspLogoPath() {
        mMetadataModelImpl.getCurrentMspLogoPath();
    }

    /**
     * @brief Method to test getCurrentMetadataInfo with null
     */
    @Test
    public void test_getErrorStatus_file_error() {
        mMetadataModelImpl.getMediaHmiData().setErrorData(Constants.ErrorStatus.FILE_ERROR);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE
     */
    @Test
    public void test_notifyEvent_track_change() {
        mMetadataModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE, mData);
        verify(mMetadataPresenter, times(1)).onNotifyTrackChange(mData);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT
     */
    @Test
    public void test_notifyEvent_device_connect() {
        mMetadataModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT,
                mDeviceConnectionInfodata);
        verify(mMetadataPresenter,
                times(1)).onNotifyDeviceConnection(mDeviceConnectionInfodata);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT
     */
    @Test
    public void test_notifyEvent_file_error() {
        mMetadataModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_FILE_ERROR,
                Constants.ErrorStatus.FILE_ERROR);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_BIND_STATUS
     */
    @Test
    public void test_notifyEvent_default() {
        mMetadataModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_BIND_STATUS,
                mDeviceConnectionInfodata);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS
     */
    @Test
    public void test_notifyEvent_indexing_status() {
        mMetadataModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS,
                mIndexingStatus);
        verify(mMetadataPresenter,
                times(1)).onNotifyIndexingStatus(mIndexingStatus);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS null data
     */
    @Test
    public void test_notifyEvent_indexing_status_null() {
        mMetadataModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS,
                null);
        verify(mMetadataPresenter,
                times(1)).onNotifyIndexingStatus(null);
    }


    /**
     * Method to test notifyEvent.
     **/
    @Test
    public void test_notifyEvent() throws Exception {
        mMetadataModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TOP_ACTIVITY_CHANGE, anyString());
        mMetadataModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_MSP_LOGO_PATH, anyString());
        mMetadataModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_COVER_ART_PATH, anyString());
    }

    /**
     * Method to test getDeviceName.
     **/
    @Test
    public void test_getDeviceName() throws Exception {
        mMetadataModelImpl.getDeviceName(1);
    }

    /**
     * Method to test getIndexingStatus.
     **/
    @Test
    public void test_getIndexingStatus() throws Exception {
        mMetadataModelImpl.getIndexingStatus();
    }

    /**
     * Method to test getCurrentMspLogoPath.
     **/
    @Test
    public void testgetCurrentMspLogoPath() throws Exception {
        mMetadataModelImpl.getCurrentMspLogoPath();
    }
}
