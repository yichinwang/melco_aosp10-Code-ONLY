/**
 * @file        MediaBtInterfaceTest.java
 * @brief       This file contains the Junit test cases for MediaBtInterface class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.bluetooth;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.btserviceinterface.BtDeviceStatus;
import com.mitsubishielectric.ahu.lib.btserviceinterface.IBtServiceInterface;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

/**
 * @brief Class contains the JUnit test cases for MediaBtInterface class.
 * All the test cases for methods in the MediaBtInterface is included in this class.
 */
@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor(value = {"com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic"})
public class MediaBtInterfaceTest {

    /**
     * Member variable is used for instance of MediaBtInterface class.
     */
    private MediaBtInterface mMediaBtInterface;

    /**
     * Member variable for keeping the instance of IBtServiceInterface.
     */
    @Mock
    private IBtServiceInterface mIBtServiceInterface;

    /**
     * Variable to keep object of BrowseContext
     */
    @Mock
    private BrowseContext mBrowseContext;

    /**
     * Variable to keep object of BrowseFilter
     */
    @Mock
    private BrowseFilter mBrowseFilter;

    /**
     * Variable to keep object of SeekInfo
     */
    @Mock
    private SeekInfo mSeekInfo;

    /**
     * Variable to keep object of TrackInfo.
     */
    @Mock
    private TrackInfo mTrackInfo;

    /**
     * Variable to keep object of BtDeviceStatus.
     */
    @Mock
    private BtDeviceStatus mBtDeviceStatus;

    /**
     * Variable to keep object of BtDeviceStatus.
     */
    @Mock
    private MediaIndexingStatus mMediaIndexingStatus;

    /**
     * @brief Private Method used to initialize the data members in MediaBtInterface class
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mMediaBtInterface.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mMediaBtInterface, value);
    }

    /**
     * @brief This method is similar to constructor used for initializations required.
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        MockitoAnnotations.initMocks(this);
        mMediaBtInterface = new MediaBtInterface();
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        Whitebox.setInternalState(mMediaBtInterface, "mLogUtility", logUtility);
    }

    /**
     * @brief Method to test initializeBtInterface method.
     */
    @Test
    public void test_initializeBtInterface() {
        mMediaBtInterface.initializeBtInterface(mIBtServiceInterface);
    }

    /**
     * @brief Method to test getCategoryListSize method.
     * @exception RemoteException: Handles unhandled exception.
     */
    @Test
    public void test_getCategoryListSize() throws Exception {
        mMediaBtInterface.getCategoryListSize(mBrowseContext);
        verify(mIBtServiceInterface, atLeastOnce()).getCategoryListSize(mBrowseContext);
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.getCategoryListSize(mBrowseContext);
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).getCategoryListSize(mBrowseContext);
        mMediaBtInterface.getCategoryListSize(mBrowseContext);
    }

    /**
     * @brief Method to test getCategoryListItems method.
     * @exception RemoteException: Handles unhandled exception.
     */
    @Test
    public void test_getCategoryListItems() throws Exception {
        mMediaBtInterface.getCategoryListItems(mBrowseFilter);
        verify(mIBtServiceInterface, atLeastOnce()).getCategoryListItems(mBrowseFilter);
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.getCategoryListItems(mBrowseFilter);
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).getCategoryListItems(mBrowseFilter);
        mMediaBtInterface.getCategoryListItems(mBrowseFilter);
    }

    /**
     * @brief Method to test playUsingContext method.
     * @exception RemoteException: Handles unhandled exception.
     */
    @Test
    public void test_playUsingContext() throws Exception {
        mMediaBtInterface.playUsingContext(mBrowseContext);
        verify(mIBtServiceInterface, atLeastOnce()).playUsingContext(mBrowseContext);
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.playUsingContext(mBrowseContext);
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).playUsingContext(mBrowseContext);
        mMediaBtInterface.playUsingContext(mBrowseContext);
    }

    /**
     * @brief Method to test play method.
     * @exception RemoteException: Handles unhandled exception.
     */
    @Test
    public void test_play() throws Exception {
        mMediaBtInterface.play();
        verify(mIBtServiceInterface, atLeastOnce()).play();
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.play();
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).play();
        mMediaBtInterface.play();
    }

    /**
     * @brief Method to test pause method.
     * @exception RemoteException: Handles unhandled exception.
     */
    @Test
    public void test_pause() throws Exception {
        mMediaBtInterface.pause();
        verify(mIBtServiceInterface, atLeastOnce()).pause();
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.pause();
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).pause();
        mMediaBtInterface.pause();
    }

    /**
     * @brief Method to test skip method.
     * @exception RemoteException: Handles unhandled exception.
     */
    @Test
    public void test_skip() throws Exception {
        mMediaBtInterface.skip(1);
        verify(mIBtServiceInterface, atLeastOnce()).skip(1);
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.skip(1);
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).skip(1);
        mMediaBtInterface.skip(1);
    }

    /**
     * @brief Method to test seek method.
     * @exception RemoteException: Handles unhandled exception.
     */
    @Test
    public void test_seek() throws Exception {
        mMediaBtInterface.seek(mSeekInfo);
        verify(mIBtServiceInterface, atLeastOnce()).seek(mSeekInfo);
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.seek(mSeekInfo);
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).seek(mSeekInfo);
        mMediaBtInterface.seek(mSeekInfo);
    }

    /**
     * @brief Method to test getRepeatStatus method.
     */
    @Test
    public void test_getRepeatStatus() throws Exception {
        when(mIBtServiceInterface.getRepeatStatus()).thenReturn(1);
        assertEquals(1, mMediaBtInterface.getRepeatStatus());
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.getRepeatStatus();
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(IllegalStateException.class).when(mIBtServiceInterface).getRepeatStatus();
        mMediaBtInterface.getRepeatStatus();
    }

    /**
     * @brief Method to test getRepeatStatus_catch method.
     */
    @Test
    public void test_getRepeatStatus_catch() throws Exception {
        mMediaBtInterface.getRepeatStatus();
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).getRepeatStatus();
        mMediaBtInterface.getRepeatStatus();
    }

    /**
     * @brief Method to test setRepeatStatus method.
     * @exception RemoteException: Handles unhandled exception.
     */
    @Test
    public void test_setRepeatStatus() throws Exception {
        mMediaBtInterface.setRepeatStatus(1);
        verify(mIBtServiceInterface, atLeastOnce()).setRepeatStatus(1);
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.setRepeatStatus(1);
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).setRepeatStatus(1);
        mMediaBtInterface.setRepeatStatus(1);
    }

    /**
     * @brief Method to test getShuffleStatus method.
     */
    @Test
    public void test_getShuffleStatus() throws Exception {
        when(mIBtServiceInterface.getShuffleStatus()).thenReturn(1);
        assertEquals(1, mMediaBtInterface.getShuffleStatus());
        setPrivateField("mIBtServiceInterface", null);
        Assert.assertEquals(Constants.ShuffleStatus.SHUFFLE_OFF, mMediaBtInterface.getShuffleStatus());
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(IllegalStateException.class).when(mIBtServiceInterface).getShuffleStatus();
        mMediaBtInterface.getShuffleStatus();
    }

    /**
     * @brief Method to test getShuffleStatus method.
     */
    @Test
    public void test_getShuffleStatus_catch() throws Exception {
        mMediaBtInterface.getShuffleStatus();
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).getShuffleStatus();
        mMediaBtInterface.getShuffleStatus();
    }

    /**
     * @brief Method to test setShuffleStatus method.
     * @exception RemoteException: Handles unhandled exception.
     */
    @Test
    public void test_setShuffleStatus() throws Exception {
        mMediaBtInterface.setShuffleStatus(1);
        verify(mIBtServiceInterface, atLeastOnce()).setShuffleStatus(1);
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.setShuffleStatus(1);
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).setShuffleStatus(1);
        mMediaBtInterface.setShuffleStatus(1);
    }

    /**
     * @brief Method to test jumpToPosition method.
     * @exception RemoteException: Handles unhandled exception.
     */
    @Test
    public void test_jumpToPosition() throws Exception {
        mMediaBtInterface.jumpToPosition(5);
        verify(mIBtServiceInterface, atLeastOnce()).jumpToPosition(5);
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.jumpToPosition(5);
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).jumpToPosition(1);
        mMediaBtInterface.jumpToPosition(1);
    }

    /**
     * @brief Method to test getCurrentTrackInfo method.
     */
    @Test
    public void test_getCurrentTrackInfo() throws Exception {
        when(mMediaBtInterface.getCurrentTrackInfo()).thenReturn(mTrackInfo);
        assertEquals(mTrackInfo, mMediaBtInterface.getCurrentTrackInfo());
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.getCurrentTrackInfo();
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).getCurrentTrackInfo();
        mMediaBtInterface.getCurrentTrackInfo();
    }

    /**
     * @brief Method to test getBtDeviceStatus method.
     */
    @Test
    public void test_getBtDeviceStatus() throws Exception {
        when(mMediaBtInterface.getBtDeviceStatus()).thenReturn(mBtDeviceStatus);
        assertEquals(mBtDeviceStatus, mMediaBtInterface.getBtDeviceStatus());
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.getBtDeviceStatus();
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).getBtDeviceStatus();
        mMediaBtInterface.getBtDeviceStatus();
    }

    /**
     * @brief Method to test getConnectionStatus method.
     */
    @Test
    public void test_getConnectionStatus() throws Exception {
        when(mMediaBtInterface.getConnectionStatus()).thenReturn(1);
        assertEquals(1, mMediaBtInterface.getConnectionStatus());
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.getConnectionStatus();
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).getConnectionStatus();
        mMediaBtInterface.getConnectionStatus();
    }

    /**
     * @brief Method to test getCurrentAlbumArt method.
     */
    @Test
    public void test_getCurrentAlbumArt() throws Exception {
        String albumArt = "art";
        when(mMediaBtInterface.getCurrentAlbumArt()).thenReturn(albumArt);
        assertEquals(albumArt, mMediaBtInterface.getCurrentAlbumArt());
        mMediaBtInterface.getCurrentAlbumArt();
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.getCurrentAlbumArt();
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).getCurrentAlbumArt();
        mMediaBtInterface.getCurrentAlbumArt();
    }

    /**
     * @brief Method to test getIndexingStatus method.
     */
    @Test
    public void test_getIndexingStatus() throws Exception {
        when(mMediaBtInterface.getIndexingStatus()).thenReturn(mMediaIndexingStatus);
        assertEquals(mMediaIndexingStatus, mMediaBtInterface.getIndexingStatus());
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.getIndexingStatus();
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).getIndexingStatus();
        mMediaBtInterface.getIndexingStatus();
    }

    /**
     * @brief Method to test getPlayStatus method.
     */
    @Test
    public void test_getPlayStatus() throws Exception {
        when(mMediaBtInterface.getPlayStatus()).thenReturn(true);
        assertEquals(true, mMediaBtInterface.getPlayStatus());
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.getPlayStatus();
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).getPlayStatus();
        mMediaBtInterface.getPlayStatus();
    }

    /**
     * @brief Method to test getPlayStatus method.
     */
    @Test
    public void test_getPlaybackStopStatus() throws Exception {
        when(mMediaBtInterface.getPlaybackStopStatus()).thenReturn(true);
        assertEquals(true, mMediaBtInterface.getPlaybackStopStatus());
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.getPlaybackStopStatus();
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).getPlaybackStopStatus();
        mMediaBtInterface.getPlaybackStopStatus();
    }

    /**
     * @brief Method to test getCurrentTrackListItems method.
     */
    @Test
    public void test_getCurrentTrackListItems() throws Exception {
        mMediaBtInterface.getCurrentTrackListItems(Constants.DEFAULT_INT_VALUE_ZERO,
                Constants.DEFAULT_INT_VALUE_ZERO);
        Mockito.verify(mIBtServiceInterface, atLeastOnce()).getCurrentTrackListItems(Constants.DEFAULT_INT_VALUE_ZERO,
                Constants.DEFAULT_INT_VALUE_ZERO);
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.getCurrentTrackListItems(Constants.DEFAULT_INT_VALUE_ZERO,
                Constants.DEFAULT_INT_VALUE_ZERO);
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).getCurrentTrackListItems(Constants.DEFAULT_INT_VALUE_ZERO,
                Constants.DEFAULT_INT_VALUE_ZERO);
        mMediaBtInterface.getCurrentTrackListItems(Constants.DEFAULT_INT_VALUE_ZERO,
                Constants.DEFAULT_INT_VALUE_ZERO);
    }

    /**
     * @brief Method to test showEmergencyCallActivePopup during emergency call.
     */
    @Test
    public void showEmergencyCallActivePopup() throws Exception {
        mMediaBtInterface.showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
        Mockito.verify(mIBtServiceInterface, atLeastOnce()).showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
        mMediaBtInterface.showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
    }

    /**
     * @brief Method to test getErrorStatus method.
     */
    @Test
    public void test_getErrorStatus() throws Exception {
        when(mMediaBtInterface.getErrorStatus()).thenReturn(1);
        assertEquals(1, mMediaBtInterface.getErrorStatus());
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.getErrorStatus();
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).getErrorStatus();
        mMediaBtInterface.getErrorStatus();
    }

    /**
     * @brief Method to test bt paired device available
     * @throws Exception : handles exception
     */
    @Test
    public void test_isBtPairedDeviceAvailable() throws Exception {
        mMediaBtInterface.isBtPairedDeviceAvailable();
        Mockito.verify(mIBtServiceInterface, atLeastOnce()).isBtPairedDeviceAvailable();
        mMediaBtInterface.isBtPairedDeviceAvailable();
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).isBtPairedDeviceAvailable();
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.isBtPairedDeviceAvailable();
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).isBtPairedDeviceAvailable();
        mMediaBtInterface.isBtPairedDeviceAvailable();
    }

    /**
     * @brief Method to test_launchDeviceManager
     * @throws Exception : handles exception
     */
    @Test
    public void test_launchDeviceManager() throws Exception {
        mMediaBtInterface.launchDeviceManager("test");
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.launchDeviceManager("test");
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(NullPointerException.class).when(mIBtServiceInterface).launchDeviceManager("");
        mMediaBtInterface.launchDeviceManager("");
    }

    /**
     * @brief Method to test_launchDeviceManager
     * @throws Exception : handles exception
     */
    @Test
    public void test_launchDeviceManager_catch() throws Exception {
        mMediaBtInterface.launchDeviceManager("");
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).launchDeviceManager("");
        mMediaBtInterface.launchDeviceManager("");
    }

    /**
     * @brief Method to test exitList method.
     */
    @Test
    public void test_exitList() throws Exception {
        mMediaBtInterface.exitList();
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.exitList();
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).exitList();
        mMediaBtInterface.exitList();
    }

    /**
     * @brief Method to test exitBrowse method.
     */
    @Test
    public void test_exitBrowse() throws Exception {
        mMediaBtInterface.exitBrowse();
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.exitBrowse();
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).exitBrowse();
        mMediaBtInterface.exitBrowse();
    }

    /**
     * @brief Method to test forceStopService method.
     */
    @Test
    public void test_forceStopService() throws Exception {
        mMediaBtInterface.forceStopService();
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.forceStopService();
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).forceStopService();
        mMediaBtInterface.forceStopService();
    }

    /**
     * @brief Method to test initBtServiceCallBacks method.
     */
    @Test
    public void test_initBtServiceCallBacks() throws Exception {
        mMediaBtInterface.initBtServiceCallBacks();
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.initBtServiceCallBacks();
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).initBtServiceCallBacks();
        mMediaBtInterface.initBtServiceCallBacks();
    }

    /**
     * @brief Method to test getSearchItemSize method.
     */
    @Test
    public void test_getSearchItemSize() throws Exception {
        when(mIBtServiceInterface.getSearchItemSize("SearchString", 1)).thenReturn(1);
        int result = mMediaBtInterface.getSearchItemSize("SearchString", 1);
        Assert.assertEquals(result, 1);
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.getSearchItemSize("SearchString", 1);
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).getSearchItemSize("", 1);
        mMediaBtInterface.getSearchItemSize("", 1);
    }

    /**
     * @brief Method to test_getBtBrowseListCompletionStatus.
     */
    @Test
    public void test_getBtBrowseListCompletionStatus() throws Exception {
        mMediaBtInterface.getBtBrowseListCompletionStatus();
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.getBtBrowseListCompletionStatus();
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).getBtBrowseListCompletionStatus();
        mMediaBtInterface.getBtBrowseListCompletionStatus();
    }

    /**
     * @brief Method to test_getEmergencyCallStatus.
     */
    @Test
    public void test_getEmergencyCallStatus() throws Exception {
        mMediaBtInterface.getEmergencyCallStatus();
        setPrivateField("mIBtServiceInterface", null);
        mMediaBtInterface.getEmergencyCallStatus();
        Whitebox.setInternalState(mMediaBtInterface, "mIBtServiceInterface", mIBtServiceInterface);
        doThrow(RemoteException.class).when(mIBtServiceInterface).getEmergencyCallStatus();
        mMediaBtInterface.getEmergencyCallStatus();

    }
}
