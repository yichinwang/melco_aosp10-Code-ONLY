/**
 * @file      IpodServiceNotification.java
 * @brief     This file contains the Junit test cases for IpodServiceNotification class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Resmi
 */
package com.mitsubishielectric.ahu.appservice.ipodservice;

import android.os.Handler;

import com.mitsubishielectric.ahu.lib.ipodserviceinterface.MediaIpodDevice;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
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

import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.powermock.api.mockito.PowerMockito.mock;

/**
 * @brief Class contains the JUnit test cases for IpodServiceNotification class.
 * All the test cases for methods in the IpodServiceNotification is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
public class IpodServiceNotificationTest {

    /**
     * Member variable for keeping the instance of IpodServiceNotification.
     */
    private IpodServiceNotification mIpodServiceNotification;

    /**
     * Member variable for keeping the instance of IpodServiceNotification.
     */
    @Mock
    private Handler mHandler;

    /**
     * Member variable for keeping the value of DeviceConnectionInfo.
     */
    @Mock
    private DeviceConnectionInfo mDeviceConnectionInfo;

    /**
     * Member variable for keeping the value of BrowseList
     */
    @Mock
    private BrowseList mBrowseList;

    /**
     * Member variable for keeping the value of TrackInfo
     */
    @Mock
    private TrackInfo mTrackInfo;

    private MediaIpodDevice mIpodDevice;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mIpodServiceNotification = new IpodServiceNotification(mHandler);
    }

    /**
     * Method for testing notifyonGettingListSuccess.
     */
    @Test
    public void test_notifyonGettingListSuccess() {
        mIpodServiceNotification.notifyonGettingListSuccess(mBrowseList);
    }

    /**
     * Method for testing _notifyonGettingSearchListSuccess.
     */
    @Test
    public void test_notifyonGettingSearchListSuccess() {
        mIpodServiceNotification.notifyonGettingSearchListSuccess(mBrowseList);
    }

    /**
     * Method for testing notifyError.
     */
    @Test
    public void test_notifyError() {
        mIpodServiceNotification.notifyError(Constants.ErrorStatus.NO_ERROR);
    }


    /**
     * Method for testing notifyOnTrackMsOffsetChanged.
     */
    @Test
    public void test_notifyOnTrackMsOffsetChanged() {
        int elapsedTime = 0;
        int totalDuration = 0;
        mIpodServiceNotification.notifyOnTrackMsOffsetChanged(elapsedTime, totalDuration);
    }

    /**
     * Method for testing notifyPlayStatus.
     */
    @Test
    public void test_notifyConnectionStatus() {
        mIpodServiceNotification.notifyConnectionStatus(mIpodDevice);
    }

    /**
     * Method for testing notifyPlayStatus.
     */
    @Test
    public void test_notifyPlayStatus() {
        int playStatus = Constants.PlayStatus.PLAY;
        mIpodServiceNotification.notifyPlayStatus(playStatus, 1);
    }

    /**
     * Method for testing notifyShuffleStatus.
     */
    @Test
    public void test_notifyShuffleStatus() {
        int shuffleStatus = Constants.ShuffleStatus.SHUFFLE_OFF;
        mIpodServiceNotification.notifyShuffleStatus(shuffleStatus);
    }

    /**
     * Method for testing notifyRepeatStatus.
     */
    @Test
    public void test_notifyRepeatStatus() {
        int repeatStatus = Constants.RepeatStatus.REPEAT_OFF;
        mIpodServiceNotification.notifyRepeatStatus(repeatStatus);
    }

    /**
     * Method for testing notifyIndexingStatus.
     */
    @Test
    public void test_notifyIndexingStatus() {
        MediaIndexingStatus indexingStatus = new MediaIndexingStatus(Constants.IndexingStatus.COMPLETED, 100);
        mIpodServiceNotification.notifyIndexingStatus(indexingStatus);
    }

    /**
    * @brief Method for testing notifyArtWorkChange
     */
    @Test
    public void test_notifyArtWorkChange(){
        String coverArtPath = null;
        mIpodServiceNotification.notifyArtWorkChange(coverArtPath);
    }

    /**
     * Method for testing notifyTrackChange.
     */
    @Test
    public void test_notifyTrackChange() {
        mIpodServiceNotification.notifyTrackChange(mTrackInfo);
    }

    /**
     * @brief Method to test onIpodInitSuccess method
     */
    @Test
    public void test_onIpodInitSuccess() {
        mIpodServiceNotification.notifyIpodInitSuccess();
    }

    /**
     * @brief Method to test notifyCurrentPlayListChanged method
     */
    @Test
    public void test_notifyCurrentPlayListChanged() {
        mIpodServiceNotification.notifyCurrentPlayListChanged();
    }

    /**
     * @brief Method to test notifyCurrentTrackListItems method
     */
    @Test
    public void test_notifyCurrentTrackListItems() {
        mIpodServiceNotification.notifyCurrentTrackListItems(mBrowseList);
    }

}