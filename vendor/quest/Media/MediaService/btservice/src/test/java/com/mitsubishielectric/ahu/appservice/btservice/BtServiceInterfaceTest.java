/**
 * @file        BtServiceInterfaceTest.java
 * @brief       This file contains the Junit test cases for BtServiceInterface class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */
package com.mitsubishielectric.ahu.appservice.btservice;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.btserviceinterface.BtDeviceStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.experimental.categories.Categories;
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

import static junit.framework.Assert.assertNull;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Class contains the JUnit test cases for BtServiceInterface class.
 * All the test cases for methods in the BtServiceInterface is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class BtServiceInterfaceTest {

    /**
     * Member variable for holding the instance of BtServiceInterface.
     */
    private BtServiceInterface mBtServiceInterface;

    /**
     * Member variable for holding instance of BtServiceManager.
     */
    private  BtServiceManager mBtServiceManager;

    /**
     * Member variable for holding instance of BrowseContext.
     */
    @Mock
    private BrowseContext mBrowseContext;

    /**
     * Member variable for holding instance of BrowseFilter.
     */
    @Mock
    private BrowseFilter mBrowseFilter;

    /**
     * Member variable for holding instance of SeekInfo.
     */
    @Mock
    private SeekInfo mSeekInfo;

    /**
     * Member variable for holding instance of TrackInfo.
     */
    @Mock
    private TrackInfo mTrackInfo;

    /**
     * Member variable for holding instance of MediaIndexingStatus.
     */
    @Mock
    private MediaIndexingStatus mMediaIndexingStatus;

    /**
     * Member variable for holding instance of BtDeviceStatus.
     */
    @Mock
    private BtDeviceStatus mBtDeviceStatus;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setup() {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mBtServiceInterface = new BtServiceInterface();
        mBtServiceManager = mock(BtServiceManager.class);
        Whitebox.setInternalState(mBtServiceInterface, "mBtServiceManager", mBtServiceManager);
    }

    /**
     * @brief Method for testing getCategoryListSize.
     */
    @Test
    public void test_getCategoryListSize() {
        Mockito.when(mBtServiceManager.getCategoryListSize(mBrowseContext)).thenReturn(1);
        assertEquals(1, mBtServiceInterface.getCategoryListSize(mBrowseContext));
    }

    /**
     * @brief Method for testing test_getCategoryListItems.
     */
    @Test
    public void test_getCategoryListItems() {
        mBtServiceInterface.getCategoryListItems(mBrowseFilter);
        Mockito.verify(mBtServiceManager, atLeastOnce()).getCategoryListItems(mBrowseFilter);
    }

    /**
     * @brief Method for testing test_playUsingContext.
     */
    @Test
    public void test_playUsingContext() {
        mBtServiceInterface.playUsingContext(mBrowseContext);
        Mockito.verify(mBtServiceManager, atLeastOnce()).playUsingContext(mBrowseContext);
    }

    /**
     * @brief Method for testing test_getBtDeviceStatus.
     */
    @Test
    public void test_getBtDeviceStatus() {
        Mockito.when(mBtServiceManager.getBtDeviceStatus()).thenReturn(mBtDeviceStatus);
        assertEquals(mBtDeviceStatus, mBtServiceInterface.getBtDeviceStatus());
    }

    /**
     * @brief Method for testing play.
     */
    @Test
    public void test_play() {
        mBtServiceInterface.play();
        Mockito.verify(mBtServiceManager, atLeastOnce()).play();
    }

    /**
     * @brief Method for testing pause.
     */
    @Test
    public void test_pause() {
        mBtServiceInterface.pause();
        Mockito.verify(mBtServiceManager, atLeastOnce()).pause();
    }

    /**
     * @brief Method for testing skip.
     */
    @Test
    public void test_skip() {
        mBtServiceInterface.skip(Constants.SkipDirection.NEXT);
        Mockito.verify(mBtServiceManager, atLeastOnce()).skip(Constants.SkipDirection.NEXT);
    }

    /**
     * @brief Method for testing seek.
     */
    @Test
    public void test_seek() {
        mBtServiceInterface.seek(mSeekInfo);
        Mockito.verify(mBtServiceManager, atLeastOnce()).seek(mSeekInfo);
    }

    /**
     * @brief Method for testing setShuffleStatus OFF.
     */
    @Test
    public void test_setShuffleStatus_off() {
        mBtServiceInterface.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
        Mockito.verify(mBtServiceManager, atLeastOnce()).setShuffleStatus(
                Constants.ShuffleStatus.SHUFFLE_OFF);
    }

    /**
     * @brief Method for testing setShuffleStatus ON.
     */
    @Test
    public void test_setShuffleStatus_on() {
        mBtServiceInterface.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_ON);
        Mockito.verify(mBtServiceManager, atLeastOnce()).setShuffleStatus(
                Constants.ShuffleStatus.SHUFFLE_ON);
    }

    /**
     * @brief Method for testing setShuffleStatus.
     */
    @Test
    public void test_setShuffleStatus() {
        mBtServiceInterface.setShuffleStatus(Constants.ShuffleStatus.NOT_SUPPORTED);
        Mockito.verify(mBtServiceManager, atLeastOnce()).setShuffleStatus(
                Constants.ShuffleStatus.NOT_SUPPORTED);
    }

    /**
     * @brief Method for testing getRepeatStatus.
     */
    @Test
    public void test_getRepeatStatus() {
        when(mBtServiceManager.getRepeatStatus()).thenReturn(0);
        assertEquals(0, mBtServiceInterface.getRepeatStatus());
    }

    /**
     * @brief Method for testing setRepeatStatus ALL.
     */
    @Test
    public void test_setRepeatStatus_all() {
        mBtServiceInterface.setRepeatStatus(Constants.RepeatStatus.REPEAT_ALL);
        Mockito.verify(mBtServiceManager, atLeastOnce()).setRepeatStatus(
                Constants.RepeatStatus.REPEAT_ALL);
    }

    /**
     * @brief Method for testing setRepeatStatus ALL.
     */
    @Test
    public void test_setRepeatStatus_off() {
        mBtServiceInterface.setRepeatStatus(Constants.RepeatStatus.REPEAT_OFF);
        Mockito.verify(mBtServiceManager, atLeastOnce()).setRepeatStatus(
                Constants.RepeatStatus.REPEAT_OFF);
    }

    /**
     * @brief Method for testing setRepeatStatus ALL.
     */
    @Test
    public void test_setRepeatStatus_one() {
        mBtServiceInterface.setRepeatStatus(Constants.RepeatStatus.REPEAT_ONE);
        Mockito.verify(mBtServiceManager, atLeastOnce()).setRepeatStatus(
                Constants.RepeatStatus.REPEAT_ONE);
    }

    /**
     * @brief Method for testing getShuffleStatus.
     */
    @Test
    public void test_getShuffleStatus() {
        when(mBtServiceManager.getShuffleStatus()).thenReturn(0);
        assertEquals(0, mBtServiceInterface.getShuffleStatus());
    }

    /**
     * @brief Method for testing jumpToPosition.
     */
    @Test
    public void test_jumpToPosition() {
        mBtServiceInterface.jumpToPosition(100);
        Mockito.verify(mBtServiceManager, atLeastOnce()).jumpToPosition(100);
    }

    /**
     * @brief Method for testing getCurrentTrackInfo.
     */
    @Test
    public void test_getCurrentTrackInfo() {
        Mockito.when(mBtServiceManager.getCurrentTrackData()).thenReturn(mTrackInfo);
        assertNotNull(mBtServiceInterface.getCurrentTrackInfo());
    }

    /**
     * @brief Method for testing getSearchItemSize.
     */
    @Test
    public void test_getSearchItemSize() throws RemoteException {
        int searchSize = mBtServiceInterface.getSearchItemSize("a", Constants.BrowseCategory.BROWSE_DEFAULT);
        Assert.assertEquals(searchSize, Constants.DEFAULT_INT_VALUE_ZERO);
    }

    /**
     * @brief Method for testing getConnectionStatus.
     * @throws RemoteException : Handles remote exception
     */
    @Test
    public void test_getConnectionStatus() throws RemoteException {
        Mockito.when(mBtServiceManager.getConnectionStatus()).thenReturn(Constants.INVALID_VALUE);
        assertEquals(Constants.ConnectionStatus.DISCONNECTED, mBtServiceInterface.getConnectionStatus());
        Mockito.when(mBtServiceManager.getConnectionStatus()).thenReturn(Constants.ConnectionStatus.CONNECTED);
        assertEquals(Constants.ConnectionStatus.CONNECTED, mBtServiceInterface.getConnectionStatus());
    }

    /**
     * @brief Method for testing getShuffleStatus.
     */
    @Test
    public void test_getCurrentAlbumArt() {
        assertNull(mBtServiceInterface.getCurrentAlbumArt());
    }

    /**
     * @brief Method for testing getIndexingStatus.
     */
    @Test
    public void test_getIndexingStatus() {
        Mockito.when(mBtServiceManager.getIndexingStatus()).thenReturn(mMediaIndexingStatus);
        assertEquals(mMediaIndexingStatus, mBtServiceInterface.getIndexingStatus());
    }

    /**
     * @brief Method for testing getPlayStatus.
     */
    @Test
    public void test_getPlayStatus() {
        Mockito.when(mBtServiceManager.getPlayStatus()).thenReturn(true);
        assertEquals(true, mBtServiceInterface.getPlayStatus());
    }

    /**
     * @brief Method for testing getErrorStatus.
     */
    @Test
    public void test_getErrorStatus() {
        mBtServiceInterface.getErrorStatus();
        Mockito.when(mBtServiceManager.getErrorStatus()).thenReturn(-1);
        assertEquals(-1, mBtServiceInterface.getErrorStatus());
    }

    /**
     * @brief Method for testing getCurrentTrackListItems.
     */
    @Test
    public void test_getCurrentTrackListItems() {
        mBtServiceInterface.getCurrentTrackListItems(Constants.DEFAULT_INT_VALUE_ZERO,
                Constants.DEFAULT_INT_VALUE_ZERO);
        Mockito.verify(mBtServiceManager, atLeastOnce()).getCurrentTrackListItems(Constants.DEFAULT_INT_VALUE_ZERO,
                Constants.DEFAULT_INT_VALUE_ZERO);
    }

    /**
     * @brief Method for testing exitList
     * @throws RemoteException : Handles RemoteException
     */
    @Test
    public void test_exitList() throws RemoteException {
        mBtServiceInterface.exitList();
        Mockito.verify(mBtServiceManager, atLeastOnce()).exitList();
    }

    /**
     * @brief Method for testing exitBrowse
     */
    @Test
    public void test_exitBrowse() {
        mBtServiceInterface.exitBrowse();
        Mockito.verify(mBtServiceManager, atLeastOnce()).exitBrowse();
    }

    /**
     * @brief Method for testing isBtServiceReady
     */
    @Test
    public void test_isBtServiceReady() {
        mBtServiceInterface.isBtServiceReady();
        Mockito.verify(mBtServiceManager, atLeastOnce()).isBtServiceReady();
    }

    /**
     * @brief Method for testing forceStopService
     */
    @Test
    public void test_forceStopService() {
        mBtServiceInterface.forceStopService();
        Mockito.verify(mBtServiceManager, atLeastOnce()).forceStopService();
    }

    /**
     * @brief Method to test showEmergencyCallActivePopup during emergency call.
     */
    @Test
    public void test_showEmergencyCallActivePopup() {
        mBtServiceInterface.showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
        Mockito.verify(mBtServiceManager, atLeastOnce())
                .showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
    }

    /**
     * @brief Method to test getBtBrowseListCompletionStatus
     */
    @Test
    public void test_getBtBrowseListCompletionStatus() {
        mBtServiceInterface.getBtBrowseListCompletionStatus();
        Mockito.verify(mBtServiceManager, atLeastOnce())
                .getBtBrowseListCompletionStatus();
    }

    /**
     * @brief Method to test getBtBrowseListCompletionStatus
     */
    @Test
    public void test_isBtPairedDeviceAvailable() {
        mBtServiceInterface.isBtPairedDeviceAvailable();
        Mockito.verify(mBtServiceManager, atLeastOnce())
                .isBtPairedDeviceAvailable();
    }

    /**
     * Method test getPlaybackStopStatus.
     */
    @Test
    public void test_getPlaybackStopStatus() {
        mBtServiceInterface.getPlaybackStopStatus();
    }

    /**
     * Method test initBtServiceCallBacks.
     */
    @Test
    public void test_initBtServiceCallBacks() {
        mBtServiceInterface.initBtServiceCallBacks();
    }

    /**
     * Method test launchDeviceManager.
     */
    @Test
    public void test_launchDeviceManager() throws RemoteException {
        mBtServiceInterface.launchDeviceManager("test");
    }


    /**
     * Method test getEmergencyCallStatus.
     */
    @Test
    public void test_getEmergencyCallStatus() throws RemoteException {
        mBtServiceInterface.getEmergencyCallStatus();
        Whitebox.setInternalState(mBtServiceInterface, "mBtServiceManager", (Object) null);
        mBtServiceInterface.getEmergencyCallStatus();
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mBtServiceInterface = null;
    }
}