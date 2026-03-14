/**
 * @file        MediaBtListenerTest.java
 * @brief       This file contains the Junit test cases for MediaBtListener class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.bluetooth;


import android.os.RemoteException;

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
import org.mockito.runners.MockitoJUnitRunner;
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
 * @brief Class contains the JUnit test cases for MediaBtListener class.
 * All the test cases for methods in the MediaBtListener is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class MediaBtListenerTest {

    /**
     * Member variable is used for instance of MediaBtListener class.
     */
    private MediaBtListener mMediaBtListener;

    /**
     * Member variable for storing the instance of BtManager.
     */
    @Mock
    private BtManager mBtManager;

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
     * Member variable for storing the instance of DeviceConnectionInfo.
     */
    @Mock
    private DeviceConnectionInfo mDeviceConnectionInfo;

    /**
     * Member variable for storing the instance of BrowseList.
     */
    @Mock
    private BrowseList mBrowseList;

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
        mMediaBtListener = new MediaBtListener(mBtManager);
    }

    /**
     * @brief Method for testing notifySeekChange
     */
    @Test
    public void test_notifySeekChange() {
        mMediaBtListener.notifySeekChange(10, 100);
        verify(mBtManager, atLeastOnce()).notifySeekChange(10, 100);
    }

    /**
     * @brief Method for testing notifyPlayStatus.
     */
    @Test
    public void test_notifyPlayStatus() {
        mMediaBtListener.notifyPlayStatus(Constants.PlayStatus.PLAY);
        verify(mBtManager, atLeastOnce()).notifyPlayStatus(1);
    }

    /**
     * @brief Method for testing notifyError.
     */
    @Test
    public void tset_notifyError() {
        mMediaBtListener.notifyError(Constants.ErrorStatus.NO_ERROR);
        verify(mBtManager, atLeastOnce()).notifyError(
                Constants.ErrorStatus.NO_ERROR);
    }

    /**
     * @brief Method for testing notifyDbError.
     */
    @Test
    public void tset_notifyDbError() {
        mMediaBtListener.notifyDbError();
        verify(mBtManager, atLeastOnce()).notifyDbError();
    }

    /**
     * @brief Method for testing notifyDbError.
     */
    @Test
    public void test_notifyShuffleStatus() {
        mMediaBtListener.notifyShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
        verify(mBtManager, atLeastOnce()).notifyShuffleStatus(
                Constants.ShuffleStatus.SHUFFLE_OFF);
    }

    /**
     * @brief Method for testing notifyDbError.
     */
    @Test
    public void test_notifyRepeatStatus() {
        mMediaBtListener.notifyRepeatStatus(Constants.RepeatStatus.REPEAT_OFF);
        verify(mBtManager, atLeastOnce()).notifyRepeatStatus(
                Constants.RepeatStatus.REPEAT_OFF);
    }

    /**
     * @brief Method for testing notifyIndexingStatus.
     */
    @Test
    public void test_notifyIndexingStatus() {
        mMediaBtListener.notifyIndexingStatus(mIndexingStatus);
        verify(mBtManager, atLeastOnce()).notifyIndexingStatus(mIndexingStatus);
    }

    /**
     * @brief Method for testing notifyTrackChange.
     */
    @Test
    public void test_notifyTrackChange() {
        mMediaBtListener.notifyTrackChange(mTrackInfo);
        verify(mBtManager, atLeastOnce()).notifyTrackChange(mTrackInfo);
    }

    /**
     * @brief Method for testing notifyCategoryListItems.
     */
    @Test
    public void test_notifyCategoryListItems() {
        mMediaBtListener.notifyCategoryListItems(mBrowseList);
        verify(mBtManager, atLeastOnce()).notifyCategoryListItems(mBrowseList);
    }

    /**
     * @brief Method for testing notifyFolderListItems.
     */
    @Test
    public void test_notifyFolderListItems() {
        mMediaBtListener.notifyFolderListItems(mBrowseItems);
        verify(mBtManager, atLeastOnce()).notifyFolderListItems(mBrowseItems);
    }

    /**
     * @brief Method for testing notifyBtDeviceConnection.
     */
    @Test
    public void test_notifyConnectionStatus() {
        mMediaBtListener.notifyBtDeviceConnection(mDeviceConnectionInfo);
        verify(mBtManager, atLeastOnce()).notifyConnectionStatus(mDeviceConnectionInfo);
    }

    /**
     * @brief Method for testing notifyCurrentTrackListItems.
     */
    @Test
    public void test_notifyCurrentTrackListItems() {
        mMediaBtListener.notifyCurrentTrackListItems(mBrowseList);
        Mockito.verify(mBtManager, atLeastOnce()).notifyCurrentTrackListItems(mBrowseList);
    }

    /**
     * @brief Method for testing notifyBtNowPlayingChange.
     */
    @Test
    public void test_notifyBtNowPlayingChange() {
        mMediaBtListener.notifyBtNowPlayingChange();
        Mockito.verify(mBtManager, atLeastOnce()).notifyBtNowPlayingChange();
    }

    /**
     * @brief Method for testing notifyBtServiceReady.
     */
    @Test
    public void test_notifyBtServiceReady() {
        mMediaBtListener.notifyBtServiceReady();
        Mockito.verify(mBtManager, atLeastOnce()).notifyBtServiceReady();
    }

    /**
     * @brief Method for testing notifyEmergencyCallStatus.
     * @exception RemoteException : handles remote exception.
     */
    @Test
    public void test_notifyEmergencyCallStatus() throws RemoteException {
        mMediaBtListener.notifyEmergencyCallStatus(Constants.EPhoneCallStatus.STARTED);
        Mockito.verify(mBtManager, atLeastOnce()).notifyEmergencyCallStatus(Constants.EPhoneCallStatus.STARTED);
    }

    /**
     * @brief Method for testing notifyLoadInitialBrowseScreen.
     * @throws RemoteException : handles remote exception.
     */
    @Test
    public void test_notifyLoadInitialBrowseScreen() throws RemoteException {
        mMediaBtListener.notifyLoadInitialBrowseScreen();
        Mockito.verify(mBtManager, atLeastOnce()).notifyLoadInitialBrowseScreen();
    }

    /**
     * @brief Method for testing notifyActiveDeviceChange.
     * @throws RemoteException : handles remote exception.
     */
    @Test
    public void test_notifyActiveDeviceChange() throws RemoteException {
        mMediaBtListener.notifyActiveDeviceChange("test");
        Mockito.verify(mBtManager, atLeastOnce()).notifyActiveDeviceChange("test");
    }
}