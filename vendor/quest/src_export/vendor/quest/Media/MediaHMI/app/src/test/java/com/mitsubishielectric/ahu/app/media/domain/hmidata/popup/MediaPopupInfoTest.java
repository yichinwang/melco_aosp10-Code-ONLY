/**
 * @file       MediaPopupInfoTest.java
 * @brief      This file contains implementation of MediaPopupInfoTest class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jinu J
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.popup;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static junit.framework.TestCase.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.mockito.Mockito.when;


/**
 * @brief This class contains implementation of for MediaPopupInfoTest class
 */
@RunWith(PowerMockRunner.class)

public class MediaPopupInfoTest {
    /**
     * Variable to store mock object of MediaHmiData
     */
    @InjectMocks
    MediaPopupInfo mMediaPopupInfo;

    @Mock
    MediaMetaData mMediaMetaData;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
    * @breif Method to test testGetCurrentSourceState in {@link MediaPopupInfo}
    */
    @Test
    public void test_getButtonText() throws Exception {
        String[] expected = new  String[]{"replaceMeWithExpectedResult"};
        mMediaPopupInfo.setButtonText(expected);
        String[] result = mMediaPopupInfo.getButtonText();
        Assert.assertArrayEquals(expected, result);
    }

    /**
    * @breif Method to test testGetConnectionStatus in {@link MediaPopupInfo}
    */
    @Test
    public void test_setButtonText() throws Exception {
        String[] mButtonText = {"mButtonText"};
        mMediaPopupInfo.setButtonText(mButtonText);
        assertNotEquals(mButtonText, mMediaPopupInfo.getButtonText());
    }

    /**
    * @breif Method to test testGetCurrentPlayStatus in {@link MediaPopupInfo}
    */
    @Test
    public void test_getPriority() throws Exception {
        mMediaPopupInfo.setPriority(MediaConstants.MediaPriority.CATEGORY_2);
        int result = mMediaPopupInfo.getPriority();
        Assert.assertEquals(MediaConstants.MediaPriority.CATEGORY_2, result);
    }

    /**
    * @breif Method to test testGetShuffleStatus in {@link MediaPopupInfo}
    */
    @Test
    public void test_setPriority() throws Exception {
        mMediaPopupInfo.setPriority(MediaConstants.MediaPriority.CATEGORY_2);
        assertEquals(MediaConstants.MediaPriority.CATEGORY_2, mMediaPopupInfo.getPriority());
    }

    /**
    * @breif Method to test testGetRepeatStatus in {@link MediaPopupInfo}
    */
    @Test
    public void test_getCloseableStatus() throws Exception {
        mMediaPopupInfo.setCloseableStatus(MediaConstants.MediaPopupCloseableStatus.CLOSEABLE);
        int result = mMediaPopupInfo.getCloseableStatus();
        Assert.assertEquals(MediaConstants.MediaPopupCloseableStatus.CLOSEABLE, result);
    }

    /**
    * @breif Method to test testSwitchSource in {@link MediaPopupInfo}
    */
    @Test
    public void test_setCloseableStatus() throws Exception {
        mMediaPopupInfo.setCloseableStatus(MediaConstants.MediaPopupCloseableStatus.CLOSEABLE);
        assertEquals(MediaConstants.MediaPopupCloseableStatus.CLOSEABLE, mMediaPopupInfo.getCloseableStatus());
    }

    /**
    * @breif Method to test testPlay in {@link MediaPopupInfo}
    */
    @Test
    public void test_getTimeout() throws Exception {
        mMediaPopupInfo.setTimeout(MediaConstants.MediaPopupTimeout.DEFAULT_TIMEOUT);
        int result = mMediaPopupInfo.getTimeout();
        Assert.assertEquals(MediaConstants.MediaPopupTimeout.DEFAULT_TIMEOUT, result);
    }

    /**
    * @breif Method to test testPause in {@link MediaPopupInfo}
    */
    @Test
    public void test_setTimeout() throws Exception {
        mMediaPopupInfo.setTimeout(MediaConstants.MediaPopupTimeout.DEFAULT_TIMEOUT);
        assertEquals(MediaConstants.MediaPopupTimeout.DEFAULT_TIMEOUT, mMediaPopupInfo.getTimeout());
    }

    /**
    * @breif Method to test testJumpToPosition in {@link MediaPopupInfo}
    */
    @Test
    public void test_setPopupId() {
        mMediaPopupInfo.setPopupId(2);
        assertEquals(2, mMediaPopupInfo.getPopupId());
    }

    @Test
    public void test_setPopupType() {
        mMediaPopupInfo.setPopupType(2);
        assertEquals(mMediaPopupInfo.getPopupType(), 2);
    }

    /**
    * @breif Method to test testGetCurrentAlbumArtPath in {@link MediaPopupInfo}
    */
    @Test
    public void test_setPopupTitle() {
        String title = "kdjsfksj";
        mMediaPopupInfo.setPopupTitle(title);
        assertEquals(title, mMediaPopupInfo.getPopupTitle());
    }

    /**
    * @breif Method to test testGetErrorStatus in {@link MediaPopupInfo}
    */
    @Test
    public void test_setPopupMessage() {
        String message = "kdjsfksj";
        mMediaPopupInfo.setPopupMessage(message);
        assertEquals(message, mMediaPopupInfo.getPopupMessage());
    }

    /**
    * @breif Method to test testGetSourceOrder in {@link MediaPopupInfo}
    */
    @Test
    public void test_constructor() {
        //MediaPopupInfo popupInfo = new MediaPopupInfo(1,1,"dfsd","dfds",1,1, new String[]{"dsjkf"},1);
    }

    @Test
    public void test_getMediaMetaData() {
       mMediaPopupInfo.setMediaMetaData(mMediaMetaData);
       assertEquals(mMediaMetaData,mMediaPopupInfo.getMediaMetaData());
    }

    @Test
    public void test_setMediaMetaData() {
        mMediaPopupInfo.setMediaMetaData(mMediaMetaData);
        assertEquals(mMediaMetaData,mMediaPopupInfo.getMediaMetaData());
    }

    @Test
    public void test_getRecentList() {
        int[] mSourceList = {1, 2, 3, 4, 5, 6};
        MediaPopupInfo mediaPopupInfo = Mockito.spy(MediaPopupInfo.class);
        mediaPopupInfo.setRecentSourceList(mSourceList);
        when(mediaPopupInfo.getRecentList()).thenReturn(mSourceList);
        assertEquals(mSourceList,mediaPopupInfo.getRecentList());
    }

   @Test
    public void test_setRecentSourceList() {
       int[] mSourceList = {1, 2, 3, 4, 5, 6};
       MediaPopupInfo mediaPopupInfo = Mockito.spy(MediaPopupInfo.class);
       mediaPopupInfo.setRecentSourceList(mSourceList);
       when(mediaPopupInfo.getRecentList()).thenReturn(mSourceList);
       assertEquals(mSourceList,mediaPopupInfo.getRecentList());
    }

    @Test
    public void test_getDeviceType() {
        mMediaPopupInfo.setDeviceType(Constants.DeviceType.IPOD);
        assertEquals(Constants.DeviceType.IPOD,mMediaPopupInfo.getDeviceType());
    }

   @Test
    public void test_setDeviceType() {
       mMediaPopupInfo.setDeviceType(Constants.DeviceType.IPOD);
       assertEquals(Constants.DeviceType.IPOD,mMediaPopupInfo.getDeviceType());
    }

    @Test
    public void getProjectionType() {
        mMediaPopupInfo.setProjectionType(Constants.ProjectionType.ANDROID_AUTO);
        assertEquals(Constants.ProjectionType.ANDROID_AUTO,mMediaPopupInfo.getProjectionType());
    }

    @Test
    public void setProjectionType() {
        mMediaPopupInfo.setProjectionType(Constants.ProjectionType.ANDROID_AUTO);
        assertEquals(Constants.ProjectionType.ANDROID_AUTO,mMediaPopupInfo.getProjectionType());
    }


}