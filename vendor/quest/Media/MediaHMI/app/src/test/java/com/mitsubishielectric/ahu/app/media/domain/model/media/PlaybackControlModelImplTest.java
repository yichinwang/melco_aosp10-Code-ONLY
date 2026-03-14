/**
 * @file       PlaybackControlModelImplTest.java
 * @brief      This file contains test implementation of PlaybackControlModelImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sangeetha Sadanandan
 */
package com.mitsubishielectric.ahu.app.media.domain.model.media;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaBaseTest;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaProgress;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IPlaybackControlPresenter;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import static org.junit.Assert.assertEquals;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import static org.mockito.Mockito.when;

/**
 * @brief Test for PlaybackControlModelImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PlaybackControlModelImpl.class, ServiceInterfaceManager.class, LogUtility.class})

public class PlaybackControlModelImplTest {

    /**
     * Variable to store mock object of PlaybackControlModelImpl
     */
    @InjectMocks
    PlaybackControlModelImpl mPlaybackControlModelImpl;

    /**
     * Variable to store mock object of DeviceConnectionInfo
     */
    @Mock
    DeviceConnectionInfo mDeviceConnectionInfo;

    /**
     * Variable to store mock object of ControllerList
     */
    @Mock
    ControllerList mControllerList;

    /**
     * Variable to store mock object of IPlaybackControlPresenter
     */
    @Mock
    IPlaybackControlPresenter mPlaybackControlPresenter;

    /**
     * Variable to store mock object of MediaProgress
     */
    @Mock
    MediaProgress mMediaProgress;

    /**
     * Variable to store the object of MediaHmiServiceInterface.
     **/
    @Mock
    private MediaHmiServiceInterface mMediaHmiServiceInterface;

    /**
     * Variable to store mock object of TrackInfo
     */
    @Mock
    TrackInfo mData;

    /**
     * Variable to store mock object of IndexingStatus
     */
    @Mock
    MediaIndexingStatus mIndexingStatus;

    /**
     * Variable to store mock object of MediaHmiData
     */
    @Mock
    MediaHmiData mMediaHmiData;

    @Mock
    LogUtility logUtility;


    /**
     * variable to store invalid value
     */
    int INAVLID_VALUE = -1;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    private  void setPrivateField(Object field,String fieldname) throws Exception {
        Field privateField=mPlaybackControlModelImpl.getClass().getDeclaredField(fieldname);
        privateField.setAccessible(true);
        privateField.set(mPlaybackControlModelImpl,field);
    }

    /**
     * @brief Method to be called before a test case
     * @throws Exception : Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID)).thenReturn(logUtility);

        mPlaybackControlModelImpl = new PlaybackControlModelImpl(mPlaybackControlPresenter);
        ServiceInterfaceManager serviceInterfaceManager= PowerMockito.mock(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(serviceInterfaceManager.getMediaHmiData()).thenReturn(mMediaHmiData);
        when(serviceInterfaceManager.getMediaHmiServiceInterface()).thenReturn(mMediaHmiServiceInterface);

    }

    /**
     * @brief Method to test getCurrentMediaProgress
     */
    @Test
    public void test_getCurrentMediaProgress() {
        Mockito.when(mMediaHmiData.getCurrentProgress())
                .thenReturn(mMediaProgress);
        assertEquals(mMediaProgress, mPlaybackControlModelImpl.getCurrentMediaProgress());
    }

    /**
     * @brief Method to test getShuffleStatus with OFF
     */
    @Test
    public void test_getShuffleStatus_off() {
        Mockito.when(mMediaHmiData.getShuffleStatus()).thenReturn(Constants.ShuffleStatus.SHUFFLE_OFF);
        mMediaHmiData.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
        assertEquals(Constants.ShuffleStatus.SHUFFLE_OFF,
                mPlaybackControlModelImpl.getShuffleStatus());
    }

    /**
     * @brief Method to test getShuffleStatus with ON
     */
    @Test
    public void test_getShuffleStatus_on() {
        Mockito.when(mMediaHmiData.getShuffleStatus()).thenReturn(Constants.ShuffleStatus.SHUFFLE_ON);
        assertEquals(Constants.ShuffleStatus.SHUFFLE_ON,
                mPlaybackControlModelImpl.getShuffleStatus());
    }

    /**
     * @brief Method to test getShuffleStatus with NOT SUPPORTED
     */
    @Test
    public void test_getShuffleStatus_not_supported() {
        Mockito.when(mMediaHmiData.getShuffleStatus()).thenReturn(Constants.ShuffleStatus.NOT_SUPPORTED);
        mMediaHmiData.setShuffleStatus(Constants.ShuffleStatus.NOT_SUPPORTED);
        assertEquals(Constants.ShuffleStatus.NOT_SUPPORTED,
                mPlaybackControlModelImpl.getShuffleStatus());
    }

    /**
     * @brief Method to test getRepeatStatus with OFF
     */
    @Test
    public void test_getRepeatStatus_off() {
        Mockito.when(mMediaHmiData.getRepeatStatus()).thenReturn(Constants.RepeatStatus.REPEAT_OFF);
        mMediaHmiData.setRepeatStatus(Constants.RepeatStatus.REPEAT_OFF);
        assertEquals(Constants.RepeatStatus.REPEAT_OFF,
                mPlaybackControlModelImpl.getRepeatStatus());
    }

    /**
     * @brief Method to test getRepeatStatus with ONE
     */
    @Test
    public void test_getRepeatStatus_one() {
        Mockito.when(mMediaHmiData.getRepeatStatus()).thenReturn(Constants.RepeatStatus.REPEAT_ONE);
        mMediaHmiData.setRepeatStatus(Constants.RepeatStatus.REPEAT_ONE);
        assertEquals(Constants.RepeatStatus.REPEAT_ONE,
                mPlaybackControlModelImpl.getRepeatStatus());
    }

    /**
     * @brief Method to test getRepeatStatus with NOTSUPPORTED
     */
    @Test
    public void test_getRepeatStatus_not_supported() {
        Mockito.when(mMediaHmiData.getRepeatStatus()).thenReturn(Constants.RepeatStatus.NOT_SUPPORTED);
        assertEquals(Constants.RepeatStatus.NOT_SUPPORTED,
                mPlaybackControlModelImpl.getRepeatStatus());
    }

    /**
     * @brief Method to test getRepeatStatus with ALL
     */
    @Test
    public void test_getRepeatStatus_all() {
        Mockito.when(mMediaHmiData.getRepeatStatus()).thenReturn(Constants.RepeatStatus.REPEAT_ALL);
        mMediaHmiData.setRepeatStatus(Constants.RepeatStatus.REPEAT_ALL);
        assertEquals(Constants.RepeatStatus.REPEAT_ALL,
                mPlaybackControlModelImpl.getRepeatStatus());
    }

    /**
     * @brief Method to test getErrorStatus for unknown error
     */
    @Test
    public void test_getErrorStatus_unknown() {
        mMediaHmiData.setErrorData(Constants.ErrorStatus.UNKNOWN);
        assertEquals(Constants.ErrorStatus.UNKNOWN,
                mPlaybackControlModelImpl.getErrorStatus());
    }

    /**
     * @brief Method to test getErrorStatus with no error
     */
    @Test
    public void test_getErrorStatus_no_error() {
        Mockito.when(mMediaHmiData.getErrorData()).thenReturn(Constants.ErrorStatus.NO_ERROR);
        mMediaHmiData.setErrorData(Constants.ErrorStatus.NO_ERROR);
        assertEquals(Constants.ErrorStatus.NO_ERROR,
                mPlaybackControlModelImpl.getErrorStatus());
    }

    /**
     * @brief Method to test getErrorStatus with file error
     */
    @Test
    public void test_getErrorStatus_file_error() {
        Mockito.when(mMediaHmiData.getErrorData()).thenReturn(Constants.ErrorStatus.FILE_ERROR);
        mMediaHmiData.setErrorData(Constants.ErrorStatus.NO_ERROR);
        assertEquals(Constants.ErrorStatus.FILE_ERROR,
                mPlaybackControlModelImpl.getErrorStatus());
    }

    /**
     * @brief Method to test getErrorStatus with invalid
     */
    @Test
    public void test_getErrorStatus_invalid() {
        Mockito.when(mMediaHmiData.getErrorData()).thenReturn(INAVLID_VALUE);
        mMediaHmiData.setErrorData(Constants.ErrorStatus.NO_ERROR);
        assertEquals(INAVLID_VALUE,
                mPlaybackControlModelImpl.getErrorStatus());
    }

    /**
     * @brief Method to test getErrorStatus with invalid
     */
    @Test
    public void test_getIndexingStatus_completed() {
        MediaIndexingStatus indexingStatus =
                new MediaIndexingStatus(Constants.IndexingStatus.COMPLETED, MediaConstants.CONST_ZERO);
        mMediaHmiData.setIndexingStatus(indexingStatus);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_PLAY_STATUS
     */
    @Test
    public void test_notifyEvent_play_status() throws Exception {
        setPrivateField(mPlaybackControlPresenter,"mPlaybackControlPresenter");
        mPlaybackControlModelImpl.notifyEvent(3,1);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_PLAY_STATUS invalid
     */
    @Test
    public void test_notifyEvent_play_status_invalid() throws Exception {
        setPrivateField(mPlaybackControlPresenter,"mPlaybackControlPresenter");
        mPlaybackControlModelImpl.notifyEvent(3,-1);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_SEEK_CHANGE
     */
    @Test
    public void test_notifyEvent_seek_change() {
        mPlaybackControlModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SEEK_CHANGE,
                mMediaProgress);
        verify(mPlaybackControlPresenter, times(1))
                .onNotifyProgressUpdate(mMediaProgress);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_SEEK_CHANGE with null
     */
    @Test
    public void test_notifyEvent_seek_change_null() {
        MediaProgress mMediaProgress = null;
        mPlaybackControlModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SEEK_CHANGE,
                mMediaProgress);
        verify(mPlaybackControlPresenter, times(1))
                .onNotifyProgressUpdate(mMediaProgress);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT
     */
    @Test
    public void test_notifyEvent_device_connect() {
        mPlaybackControlModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT,
                mDeviceConnectionInfo);
        verify(mPlaybackControlPresenter, times(1))
                .onNotifyDeviceConnection(mDeviceConnectionInfo);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_CONTROLLER_CHANGED
     */
    @Test
    public void test_onNotifyControllerChanged() {
        mPlaybackControlModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CONTROLLER_CHANGED,
                mControllerList);
        verify(mPlaybackControlPresenter, times(1))
                .onNotifyControllerChanged(mControllerList);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT with null
     */
    @Test
    public void test_notifyEvent_device_connect_null() {
        DeviceConnectionInfo deviceInfo = null;
        mPlaybackControlModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT,
                deviceInfo);
        verify(mPlaybackControlPresenter, times(1))
                .onNotifyDeviceConnection(deviceInfo);
    }

    /**
     * @brief Method to test notifyEvent with ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE
     */
    @Test
    public void test_notifyEvent_default() {
        mPlaybackControlModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE,
                null);
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_SHUFFLE_STATUS OFF
     */
    @Test
    public void test_notifyEvent_shuffle_status_off() {
        mPlaybackControlModelImpl.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SHUFFLE_STATUS,
                Constants.ShuffleStatus.SHUFFLE_OFF);
        verify(mPlaybackControlPresenter,
                times(1))
                .onNotifyShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_SHUFFLE_STATUS ON
     */
    @Test
    public void test_notifyEvent_shuffle_status_on() {
        mPlaybackControlModelImpl.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SHUFFLE_STATUS,
                Constants.ShuffleStatus.SHUFFLE_ON);
        verify(mPlaybackControlPresenter,
                times(1))
                .onNotifyShuffleStatus(Constants.ShuffleStatus.SHUFFLE_ON);
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_SHUFFLE_STATUS NOT SUPPORTED
     */
    @Test
    public void test_notifyEvent_shuffle_status_notsupported() {
        mPlaybackControlModelImpl.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_SHUFFLE_STATUS,
                Constants.ShuffleStatus.NOT_SUPPORTED);
        verify(mPlaybackControlPresenter,
                times(1))
                .onNotifyShuffleStatus(Constants.ShuffleStatus.NOT_SUPPORTED);
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_REPEAT_STATUS OFF
     */
    @Test
    public void test_notifyEvent_repeat_status_off() {
        mPlaybackControlModelImpl.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_REPEAT_STATUS,
                Constants.RepeatStatus.REPEAT_OFF);
        verify(mPlaybackControlPresenter,
                times(1))
                .onNotifyRepeatStatus(Constants.RepeatStatus.REPEAT_OFF);
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_REPEAT_STATUS ONE
     */
    @Test
    public void test_notifyEvent_repeat_status_one() {
        mPlaybackControlModelImpl.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_REPEAT_STATUS,
                Constants.RepeatStatus.REPEAT_ONE);
        verify(mPlaybackControlPresenter,
                times(1))
                .onNotifyRepeatStatus(Constants.RepeatStatus.REPEAT_ONE);
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_REPEAT_STATUS ALL
     */
    @Test
    public void test_notifyEvent_repeat_status_all() {
        mPlaybackControlModelImpl.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_REPEAT_STATUS,
                Constants.RepeatStatus.REPEAT_ALL);
        verify(mPlaybackControlPresenter,
                times(1))
                .onNotifyRepeatStatus(Constants.RepeatStatus.REPEAT_ALL);
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_REPEAT_STATUS NOTSUPPORTED
     */
    @Test
    public void test_notifyEvent_repeat_status_not_supported() {
        mPlaybackControlModelImpl.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_REPEAT_STATUS,
                Constants.RepeatStatus.NOT_SUPPORTED);
        verify(mPlaybackControlPresenter,
                times(1))
                .onNotifyRepeatStatus(Constants.RepeatStatus.NOT_SUPPORTED);
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_INDEXING_STATUS
     */
    @Test
    public void test_notifyEvent_indexing_status() {
        mPlaybackControlModelImpl.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS, mIndexingStatus);
        verify(mPlaybackControlPresenter,
                times(1)).onNotifyIndexingStatus(mIndexingStatus);
    }

    /**
     * @brief Method to test notifyEvent with AIDL_NOTIFY_INDEXING_STATUS with null
     */
    @Test
    public void test_notifyEvent_indexing_status_null() {
        mPlaybackControlModelImpl.notifyEvent(
                MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS, null);
        verify(mPlaybackControlPresenter,
                times(1)).onNotifyIndexingStatus(null);
    }


    /**
     * Method to test notifyEvent.
     **/
    @Test
    public void test_notifyEvent() throws Exception {
        mPlaybackControlModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_FILE_ERROR, 1);
        SourceStateInfo data = mock(SourceStateInfo.class);
        mPlaybackControlModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE,
                data);
        mPlaybackControlModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_THUMB_DOWN_STATE, false);
        mPlaybackControlModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_THUMB_UP_STATE, false);
    }

    /**
     * @brief Method to test notifyEvent with default case
     */
    @Test
    public void test_notifyEvent_default_case() {
        mPlaybackControlModelImpl.notifyEvent(255, null);
    }

    /**
     * @brief Method to test playConfirmationTone with invalid value
     */
    @Test
    public void test_playConfirmationTone_invalid() {
        mPlaybackControlModelImpl.playConfirmationTone(Constants.INVALID_VALUE);
    }

    /**
     * @brief Method to test playConfirmationTone
     */
    @Test
    public void test_playConfirmationTone() {
        mPlaybackControlModelImpl.playConfirmationTone(
                Constants.ConfirmationToneTypes.CONFIRMATION_TONE_2);
    }


    /**
     * Method to test getCurrentTrackInfo.
     **/
    @Test
    public void test_getCurrentTrackInfo() throws Exception {
        mPlaybackControlModelImpl.getCurrentTrackInfo();
    }

    /**
     * Method to test getIndexingStatus.
     **/
    @Test
    public void test_getIndexingStatus() throws Exception {
        mPlaybackControlModelImpl.getIndexingStatus();
    }

    /**
     * Method to test getThumbUpState.
     **/
    @Test
    public void test_getThumbUpState() throws Exception {
        mPlaybackControlModelImpl.getThumbUpState();
    }

    /**
     * Method to test getThumbDownState.
     **/
    @Test
    public void test_getThumbDownState() throws Exception {
        mPlaybackControlModelImpl.getThumbDownState();
    }

    /**
     * Method to test getControllerList.
     **/
    @Test
    public void test_getControllerList() throws Exception {
        mPlaybackControlModelImpl.getControllerList();
    }
}