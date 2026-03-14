/**
 * @file       MetadataModelImplAutoTest.java
 * @brief      This file contains test implementation of MetadataModelImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jinu J
 */
package com.mitsubishielectric.ahu.app.media.domain.model.media;

import com.mitsubishielectric.ahu.app.media.common.utilities.Subject;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IAuxPlayingPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IMetadataPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.MetadataPresenterImpl;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_COVER_ART_PATH;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_FILE_ERROR;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.method;

/**
 * @brief Test for MetadataModelImplAuto class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, ServiceInterfaceManager.class, MediaBaseModelImpl.class})
public class MetadataModelImplAutoTest {
    /**
     * Variable to store mock object of IMetadataPresenter
     */
    @Mock
    IMetadataPresenter mMetadataPresenter;
    /**
     * Variable to store mock object of IMediaBasePresenter
     */
    @Mock
    IMediaBasePresenter mMediaBasePresenter;
    /**
     * Variable to store mock object of ArrayList<Integer>
     */
    @Mock
    ArrayList<Integer> mEventList;
    /**
     * Variable to store mock object of MetadataModelImpl
     */
    MetadataModelImpl metadataModelImpl;

    /**
     * Variable to store mock object of mServiceInterfaceManager
     */
    @Mock
    ServiceInterfaceManager mServiceInterfaceManager;
    /**
     * Variable to store mock object of mMediaHmiServiceInterface
     */
    @Mock
    MediaHmiServiceInterface mMediaHmiServiceInterface;
    /**
     * Variable to store mock object of mRadioHmiData
     */
    @Mock
    RadioHmiData mRadioHmiData;
    /**
     * Variable to store mock object of mServiceEventManager
     */
    @Mock
    ServiceEventManager mServiceEventManager;
    /**
     * Variable to store mock object of mMediaHmiData
     */
    @Mock
    MediaHmiData mMediaHmiData;
    /**
     * Variable to store mock object of RadioHmiServiceInterface
     */
    @Mock
    RadioHmiServiceInterface mRadioHmiServiceInterface;
    /**
     * Variable to store mock object of MediaHmiSettingsServiceInterface
     */
    @Mock
    MediaHmiSettingsServiceInterface mMediaHmiSettingsServiceInterface;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(MediaBaseModelImpl.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        PowerMockito.suppress(method(MediaBaseModelImpl.class, "initBaseModel",
                MetadataPresenterImpl.class));
        MockitoAnnotations.initMocks(this);
        mServiceInterfaceManager = mock(ServiceInterfaceManager.class);
        PowerMockito.when(ServiceInterfaceManager.getInstance())
                .thenReturn(mServiceInterfaceManager);
        mRadioHmiServiceInterface = mock(RadioHmiServiceInterface.class);
        when(mServiceInterfaceManager.getRadioHmiServiceInterface())
                .thenReturn(mRadioHmiServiceInterface);
        mRadioHmiData = mock(RadioHmiData.class);
        when(mServiceInterfaceManager.getRadioHmiData())
                .thenReturn(mRadioHmiData);
        mMediaHmiData = mock(MediaHmiData.class);
        when(mServiceInterfaceManager.getMediaHmiData())
                .thenReturn(mMediaHmiData);
        mMediaHmiServiceInterface = mock(MediaHmiServiceInterface.class);
        when(mServiceInterfaceManager.getMediaHmiServiceInterface())
                .thenReturn(mMediaHmiServiceInterface);
        mServiceEventManager = mock(ServiceEventManager.class);
        when(mServiceInterfaceManager.getServiceEventManager())
                .thenReturn(mServiceEventManager);
        mMediaHmiSettingsServiceInterface = mock(MediaHmiSettingsServiceInterface.class);
        when(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface())
                .thenReturn(mMediaHmiSettingsServiceInterface);
        metadataModelImpl  = new MetadataModelImpl(mMetadataPresenter);
        MediaBaseModelImpl model = metadataModelImpl;
        Whitebox.setInternalState(model, "mLogUtility", logUtility);
    }

    /**
     * @breif Method to test notifyEvent.
     */
    @Test
    public void testNotifyEvent() throws Exception {
        metadataModelImpl.notifyEvent(0, "data");
    }

    /**
     * @breif Method to test getCurrentTrackInfo.
     */
    @Test
    public void testGetCurrentTrackInfo() throws Exception {
        TrackInfo track=new TrackInfo(null, 0, 0);
        when(mMediaHmiData.getCurrentTrackData())
                .thenReturn(track);
        TrackInfo result = metadataModelImpl.getCurrentTrackInfo();
        Assert.assertEquals(track, result);
    }

    /**
     * @breif Method to test getCurrentAlbumArtPath.
     */
    @Test
    public void testGetCurrentAlbumArtPath() throws Exception {
        when(mMediaHmiData.getAlbumArtData())
                .thenReturn("test");
        String result = metadataModelImpl.getCurrentAlbumArtPath();
        Assert.assertEquals("test", result);
    }

    /**
     * @breif Method to test getCurrentMspLogoPath
     */
    @Test
    public void test_getCurrentMspLogoPath() throws Exception {
        when(mMediaHmiData.getMspLogoData())
                .thenReturn("test");
        String result = metadataModelImpl.getCurrentMspLogoPath();
        Assert.assertEquals("test", result);
    }

    /**
     * @breif Method to test getErrorStatus.
     */
    @Test
    public void testGetErrorStatus() throws Exception {
        int result = metadataModelImpl.getErrorStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getIndexingStatus.
     */
    @Test
    public void testGetIndexingStatus() throws Exception {
        MediaIndexingStatus indexingStatus=new MediaIndexingStatus(0, 0);
        when(mMediaHmiData.getIndexingStatus())
                .thenReturn(indexingStatus);
        MediaIndexingStatus result = metadataModelImpl.getIndexingStatus();
        Assert.assertEquals(indexingStatus, result);
    }


    /**
     * @breif Method to test notifyEventCoverArtPath.
     */
    @Test
    public void testNotifyEventCoverArtPath(){
        metadataModelImpl.notifyEvent(AIDL_NOTIFY_COVER_ART_PATH,null);
    }

    /**
     * @breif Method to test _getDeviceName.
     */
    @Test
    public void test_getDeviceName(){
        metadataModelImpl.getDeviceName(Constants.SourceType.BTA);
    }

    /**
     * @breif Method to test _AIDL_NOTIFY_TRACK_CHANGE.
     */
    @Test
    public void testNotifyTrackChange() {
        TrackInfo data = mock(TrackInfo.class);
        metadataModelImpl.notifyEvent(AIDL_NOTIFY_TRACK_CHANGE, data);
    }

    /**
     * @breif Method to test _AIDL_NOTIFY_DEVICE_CONNECT.
     */
    @Test
    public void testNotifyDeviceConnect() {
        DeviceConnectionInfo data = mock(DeviceConnectionInfo.class);
        metadataModelImpl.notifyEvent(AIDL_NOTIFY_DEVICE_CONNECT, data);
    }

    /**
     * @breif Method to test notifyFileError.
     */
    @Test
    public void testNotifyFileError() {
        metadataModelImpl.notifyEvent(AIDL_NOTIFY_FILE_ERROR, 0);
    }

    /**
     * @breif Method to test notifyIndexingStatus.
     */
    @Test
    public void testNotifyIndexingStatus() {
        MediaIndexingStatus data = mock(MediaIndexingStatus.class);
        metadataModelImpl.notifyEvent(AIDL_NOTIFY_INDEXING_STATUS, data);
    }
}