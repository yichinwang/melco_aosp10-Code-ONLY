/**
 * @file BtServiceNotificationTest.java
 * @brief This file contains the Junit test cases for BtServiceNotification class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.btservice;

import android.os.Handler;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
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

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * @brief Class contains the JUnit test cases for BtServiceNotification class.
 * All the test cases for methods in the BtServiceNotification is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class BtServiceNotificationTest {

    /**
     * Member variable for storing the instance of BtServiceNotification.
     */
    private BtServiceNotification mBtServiceNotification;

    /**
     * Member variable for storing the instance of BtServiceNotification Mock obj.
     */
    @Mock
    private BtServiceNotification mBtServiceNotificationMock;

    /**
     * Member variable for storing the instance of Handler.
     */
    @Mock
    private Handler mHandler;

    /**
     * Member variable for storing the instance of IndexingStatus.
     */
    @Mock
    private MediaIndexingStatus mIndexingStatus;

    /**
     * Member variable for storing the value of TrackInfo.
     */
    @Mock
    private TrackInfo mTrackInfo;

    /**
     * Member variable for storing browse item list.
     */
    private List<BrowseItem> mBrowseItems = new ArrayList<>();

    /**
     * Member variable for storing Browse list.
     */
    @Mock
    private BrowseList mBrowseList;

    /**
     * Member variable for storing the instance of DeviceConnectionInfo.
     */
    @Mock
    private DeviceConnectionInfo mDeviceConnectionInfo;

    /**
     * Member variable for storing the instance of MediaMetaData.
     */
    @Mock
    private MediaMetaData mMediaMetaData;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mBtServiceNotification = new BtServiceNotification();
        Whitebox.setInternalState(mBtServiceNotification, "mHandler", mHandler);
    }

    /**
     * @brief Method for testing notifySeekChange
     */
    @Test
    public void test_notifySeekChange() {
        mBtServiceNotification.notifySeekChange(10, 100);
        mBtServiceNotificationMock.notifySeekChange(10, 100);
        verify(mBtServiceNotificationMock, atLeastOnce()).notifySeekChange(
                10, 100);
    }

    /**
     * @brief Method for testing notifyPlayStatus.
     */
    @Test
    public void test_notifyPlayStatus() {
        mBtServiceNotification.notifyPlayStatus(Constants.PlayStatus.PLAY);
        mBtServiceNotificationMock.notifyPlayStatus(Constants.PlayStatus.PLAY);
        verify(mBtServiceNotificationMock, atLeastOnce()).notifyPlayStatus(1);
    }

    /**
     * @brief Method for testing notifyError.
     */
    @Test
    public void tset_notifyError() {
        mBtServiceNotification.notifyError(Constants.ErrorStatus.NO_ERROR);
        mBtServiceNotificationMock.notifyError(Constants.ErrorStatus.NO_ERROR);
        verify(mBtServiceNotificationMock, atLeastOnce()).notifyError(
                Constants.ErrorStatus.NO_ERROR);
    }

    /**
     * @brief Method for testing notifyDbError.
     */
    @Test
    public void tset_notifyDbError() {
        mBtServiceNotification.notifyDbError();
        mBtServiceNotificationMock.notifyDbError();
        verify(mBtServiceNotificationMock, atLeastOnce()).notifyDbError();
    }

    /**
     * @brief Method for testing notifyDbError.
     */
    @Test
    public void test_notifyShuffleStatus() {
        mBtServiceNotification.notifyShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
        mBtServiceNotificationMock.notifyShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
        verify(mBtServiceNotificationMock, atLeastOnce()).notifyShuffleStatus(
                Constants.ShuffleStatus.SHUFFLE_OFF);
    }

    /**
     * @brief Method for testing notifyDbError.
     */
    @Test
    public void test_notifyRepeatStatus() {
        mBtServiceNotification.notifyRepeatStatus(Constants.RepeatStatus.REPEAT_OFF);
        mBtServiceNotificationMock.notifyRepeatStatus(Constants.RepeatStatus.REPEAT_OFF);
        verify(mBtServiceNotificationMock, atLeastOnce()).notifyRepeatStatus(
                Constants.RepeatStatus.REPEAT_OFF);
    }

    /**
     * @brief Method for testing notifyIndexingStatus.
     */
    @Test
    public void test_notifyIndexingStatus() {
        mBtServiceNotification.notifyIndexingStatus(mIndexingStatus);
        mBtServiceNotificationMock.notifyIndexingStatus(mIndexingStatus);
        verify(mBtServiceNotificationMock, atLeastOnce()).notifyIndexingStatus(mIndexingStatus);
    }

    /**
     * @brief Method for testing notifyTrackChange.
     */
    @Test
    public void test_notifyTrackChange() {
        Mockito.when(mTrackInfo.getMediaMetaData()).thenReturn(mMediaMetaData);
        mBtServiceNotification.notifyTrackChange(mTrackInfo);
        mBtServiceNotificationMock.notifyTrackChange(mTrackInfo);
        verify(mBtServiceNotificationMock, atLeastOnce()).notifyTrackChange(mTrackInfo);
    }

    /**
     * @brief Method for testing notifyCategoryListItems.
     */
    @Test
    public void test_notifyCategoryListItems() {
        mBtServiceNotification.notifyCategoryListItems(mBrowseList);
        mBtServiceNotificationMock.notifyCategoryListItems(mBrowseList);
        verify(mBtServiceNotificationMock, atLeastOnce()).notifyCategoryListItems(mBrowseList);
    }

    /**
     * @brief Method for testing notifyFolderListItems.
     */
    @Test
    public void test_notifyFolderListItems() {
        mBtServiceNotification.notifyFolderListItems(mBrowseItems);
        mBtServiceNotificationMock.notifyFolderListItems(mBrowseItems);
        verify(mBtServiceNotificationMock, atLeastOnce()).notifyFolderListItems(mBrowseItems);
    }

    /**
     * @brief Method for testing notifyBtDeviceConnection.
     */
    @Test
    public void test_notifyBtDeviceConnection() {
        mBtServiceNotification.notifyBtDeviceConnection(mDeviceConnectionInfo);
        mBtServiceNotificationMock.notifyBtDeviceConnection(mDeviceConnectionInfo);
        verify(mBtServiceNotificationMock, atLeastOnce()).notifyBtDeviceConnection(
                mDeviceConnectionInfo);
    }

    /**
     * @brief Method for testing notifyCurrentTrackListItems.
     */
    @Test
    public void test_notifyCurrentTrackListItems() {
        mBtServiceNotification.notifyCurrentTrackListItems(mBrowseList);
        Mockito.verify(mHandler, atLeastOnce()).sendMessage(null);
    }

    /**
     * @brief Method for testing notifyBtNowPlayingChange.
     */
    @Test
    public void test_notifyBtNowPlayingChange() {
        mBtServiceNotification.notifyBtNowPlayingChange();
        Mockito.verify(mHandler, atLeastOnce()).sendMessage(null);
    }

    /**
     * @brief Method for testing notifyEmergencyCallStatus.
     */
    @Test
    public void test_notifyEmergencyCallStatus() {
        mBtServiceNotification.notifyEmergencyCallStatus(Constants.EPhoneCallStatus.STARTED);
        Mockito.verify(mHandler, atLeastOnce()).sendMessage(null);
    }

    /**
     * @brief Method for testing notifyLoadInitialBrowseScreen.
     */
    @Test
    public void test_notifyLoadInitialBrowseScreen() {
        mBtServiceNotification.notifyLoadInitialBrowseScreen();
        Mockito.verify(mHandler, atLeastOnce()).sendMessage(null);
    }

    /**
     * Method test notifyBtServiceReady.
     */
    @Test
    public void test_notifyBtServiceReady() {
        mBtServiceNotification.notifyBtServiceReady();
    }

    /**
     * Method test notifyActiveDeviceChange.
     */
    @Test
    public void test_notifyActiveDeviceChange() {
        mBtServiceNotification.notifyActiveDeviceChange("test");
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mBtServiceNotification = null;
    }
}