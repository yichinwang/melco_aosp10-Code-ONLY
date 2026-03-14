/**
 * @file        MtpInterfaceTest.java
 * @brief       This file contains the Junit test cases for MtpInterface class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen P G
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.mtp;

import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.RemoteException;


import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.IServiceConnection;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.IMtpServiceInterface;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.MtpDeviceStatus;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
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

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Class contains the JUnit test cases for MtpInterface class.
 *        All the test cases for methods in the MtpInterface is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class MtpInterfaceTest {

    /**
     * Variable store mock object of  MtpInterface
     */
    private MtpInterface mMtpInterface;

    /**
     * Variable store mock object of Intent
     */
    @Mock
    private Intent mIntent;

    /**
     * Variable store mock object of  IMtpServiceInterface
     */

    private IMtpServiceInterface mIMtpServiceInterface;

    /**
     * Variable store mock object of  IServiceConnection
     */
    @Mock
    private IServiceConnection mIServiceConnection;

    /**
     * Variable store mock object of  ServiceConnection
     */
    @Mock
    private ServiceConnection mMtpServiceConnection;

    /**
     * Variable store mock object of  Context
     */
    @Mock
    private Context mContext;

    /**
     * Variable store mock object of  BrowseContext
     */
    @Mock
    private BrowseContext mBrowseContext;

    /**
     * Variable store mock object of  BrowseFilter
     */
    @Mock
    private BrowseFilter mBrowseFilter;

    /**
     * Variable store mock object of  SeekInfo
     */
    @Mock
    private SeekInfo mSeekInfo;

    /**
     * Variable store mock object of  TrackInfo
     */
    @Mock
    private TrackInfo mTrackInfo;

    /**
     * Variable store mock object of MtpDeviceStatus
     */
    @Mock
    private MtpDeviceStatus mMtpDeviceStatus;

    /**
     * Variable store mock object of MediaIndexingStatus
     */
    @Mock
    private MediaIndexingStatus mMediaIndexingStatus;

    /**
     * @brief Private Method used to initialize the data members in MtpInterface class
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mMtpInterface.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mMtpInterface, value);
    }

    /**
     * @brief Method to initialize mock
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mMtpInterface = new MtpInterface();
    }

    /**
     * @brief Method to test initializeMtpInterface
     */
    @Test
    public void test_initializeMtpInterface() {
        mMtpInterface.initializeMtpInterface(mIMtpServiceInterface);
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        mMtpInterface.initializeMtpInterface(mIMtpServiceInterface);
    }

    /**
     * @brief Method to test startService
     */
    @Test
    public void test_startService() {
        mMtpInterface.startService(mContext, mIntent);
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        mMtpInterface.startService(mContext, mIntent);
        Mockito.verify(mContext, atLeastOnce()).startService(mIntent);
    }

    /**
     * @brief Method to test getCategoryListSize
     */
    @Test
    public void test_getCategoryListSize() throws Exception {
        mMtpInterface.getCategoryListSize(mBrowseContext);
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        setPrivateField("mIMtpServiceInterface", mIMtpServiceInterface);
        int listSize = 100;
        Mockito.when(mIMtpServiceInterface.getCategoryListSize(mBrowseContext)).thenReturn(listSize);
        assertEquals(mMtpInterface.getCategoryListSize(mBrowseContext), 100);
        Whitebox.setInternalState(mMtpInterface, "mIMtpServiceInterface", mIMtpServiceInterface);
        doThrow(RemoteException.class).when(mIMtpServiceInterface).getCategoryListSize(mBrowseContext);
        mMtpInterface.getCategoryListSize(mBrowseContext);
    }

    /**
     * @brief Method to test getCategoryListItems
     */
    @Test
    public void test_getCategoryListItems() throws Exception {
        mMtpInterface.getCategoryListItems(mBrowseFilter);
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        setPrivateField("mIMtpServiceInterface", mIMtpServiceInterface);
        mMtpInterface.getCategoryListItems(mBrowseFilter);
        Mockito.verify(mIMtpServiceInterface, atLeastOnce()).getCategoryListItems(mBrowseFilter);
        Whitebox.setInternalState(mMtpInterface, "mIMtpServiceInterface", mIMtpServiceInterface);
        doThrow(RemoteException.class).when(mIMtpServiceInterface).getCategoryListItems(mBrowseFilter);
        mMtpInterface.getCategoryListItems(mBrowseFilter);
    }

    /**
     * @brief Method to test getFolderItems
     */
    @Test
    public void test_getFolderItems() throws Exception {
        mMtpInterface.getFolderItems(mBrowseFilter);
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        setPrivateField("mIMtpServiceInterface", mIMtpServiceInterface);
        mMtpInterface.getFolderItems(mBrowseFilter);
        Whitebox.setInternalState(mMtpInterface, "mIMtpServiceInterface", mIMtpServiceInterface);
        doThrow(RemoteException.class).when(mIMtpServiceInterface).getFolderItems(mBrowseFilter);
        mMtpInterface.getFolderItems(mBrowseFilter);
    }

    /**
     * @brief Method to test mtpDeviceConnectionStatus
     */
    @Test
    public void test_mtpDeviceConnectionStatus() throws Exception {
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        setPrivateField("mIMtpServiceInterface", mIMtpServiceInterface);
        mMtpInterface.mtpDeviceConnectionStatus(true);
        Whitebox.setInternalState(mMtpInterface, "mIMtpServiceInterface", mIMtpServiceInterface);
        doThrow(RemoteException.class).when(mIMtpServiceInterface).mtpDeviceConnectionStatus(true);
        mMtpInterface.mtpDeviceConnectionStatus(true);

    }

    /**
     * @brief Method to test skip method
     */
    @Test
    public void test_skip() throws Exception {
        mMtpInterface.skip(1);
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        setPrivateField("mIMtpServiceInterface", mIMtpServiceInterface);
        mMtpInterface.skip(1);
        Whitebox.setInternalState(mMtpInterface, "mIMtpServiceInterface", mIMtpServiceInterface);
        doThrow(RemoteException.class).when(mIMtpServiceInterface).skip(1);
        mMtpInterface.skip(1);
    }

    /**
     * @brief Method to test skip method
     */
    @Test
    public void test_getSearchItemSize() throws Exception {
        mMtpInterface.getSearchItemSize("searchString", 1);
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        setPrivateField("mIMtpServiceInterface", mIMtpServiceInterface);
        when(mIMtpServiceInterface.getSearchItemSize("searchString", 1)).thenReturn(1);
        assertEquals(1, mMtpInterface.getSearchItemSize("searchString", 1));
        mMtpInterface.getSearchItemSize("searchString", 1);
        Whitebox.setInternalState(mMtpInterface, "mIMtpServiceInterface", mIMtpServiceInterface);
        doThrow(RemoteException.class).when(mIMtpServiceInterface).getSearchItemSize("searchString", 1);
        mMtpInterface.getSearchItemSize("searchString", 1);
    }

    /**
     * @brief Method to test playUsingContext
     */
    @Test
    public void test_playUsingContext() throws Exception {
        mMtpInterface.playUsingContext(mBrowseContext);
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        setPrivateField("mIMtpServiceInterface", mIMtpServiceInterface);
        mMtpInterface.playUsingContext(mBrowseContext);
        Mockito.verify(mIMtpServiceInterface, atLeastOnce()).playUsingContext(mBrowseContext);
        Whitebox.setInternalState(mMtpInterface, "mIMtpServiceInterface", mIMtpServiceInterface);
        doThrow(RemoteException.class).when(mIMtpServiceInterface).playUsingContext(mBrowseContext);
        mMtpInterface.playUsingContext(mBrowseContext);
    }

    /**
     * @brief Method to test play
     */
    @Test
    public void test_play() throws Exception {
        mMtpInterface.play();
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        setPrivateField("mIMtpServiceInterface", mIMtpServiceInterface);
        mMtpInterface.play();
        Mockito.verify(mIMtpServiceInterface, atLeastOnce()).play();
        Whitebox.setInternalState(mMtpInterface, "mIMtpServiceInterface", mIMtpServiceInterface);
        doThrow(RemoteException.class).when(mIMtpServiceInterface).play();
        mMtpInterface.play();
    }

    /**
     * @brief Method to test pause
     */
    @Test
    public void test_pause() throws Exception {
        mMtpInterface.pause(true);
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        setPrivateField("mIMtpServiceInterface", mIMtpServiceInterface);
        mMtpInterface.pause(true);
        Mockito.verify(mIMtpServiceInterface, atLeastOnce()).pause(true);
        Whitebox.setInternalState(mMtpInterface, "mIMtpServiceInterface", mIMtpServiceInterface);
        doThrow(RemoteException.class).when(mIMtpServiceInterface).pause(true);
        mMtpInterface.pause(true);
    }

    /**
     * @brief Method to test seek
     */
    @Test
    public void test_seek() throws Exception {
        mMtpInterface.seek(mSeekInfo);
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        setPrivateField("mIMtpServiceInterface", mIMtpServiceInterface);
        mMtpInterface.seek(mSeekInfo);
        Mockito.verify(mIMtpServiceInterface, atLeastOnce()).seek(mSeekInfo);
        Whitebox.setInternalState(mMtpInterface, "mIMtpServiceInterface", mIMtpServiceInterface);
        doThrow(RemoteException.class).when(mIMtpServiceInterface).seek(mSeekInfo);
        mMtpInterface.seek(mSeekInfo);
    }

    /**
     * @brief Method to test getRepeatStatus
     */
    @Test
    public void test_getRepeatStatus() throws Exception {
        mMtpInterface.getRepeatStatus();
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        setPrivateField("mIMtpServiceInterface", mIMtpServiceInterface);
        Mockito.when(mIMtpServiceInterface.getRepeatStatus()).thenReturn
                (Constants.RepeatStatus.REPEAT_ONE);
        assertEquals(mMtpInterface.getRepeatStatus(), Constants.RepeatStatus.REPEAT_ONE);
        Whitebox.setInternalState(mMtpInterface, "mIMtpServiceInterface", mIMtpServiceInterface);
        doThrow(RemoteException.class).when(mIMtpServiceInterface).getRepeatStatus();
        mMtpInterface.getRepeatStatus();
    }

    /**
     * @brief Method to test setRepeatStatus
     */
    @Test
    public void set_setRepeatStatus() throws Exception {
        mMtpInterface.setRepeatStatus(1);
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        setPrivateField("mIMtpServiceInterface", mIMtpServiceInterface);
        assertEquals(mMtpInterface.getRepeatStatus(), Constants.RepeatStatus.REPEAT_OFF);
        Whitebox.setInternalState(mMtpInterface, "mIMtpServiceInterface", mIMtpServiceInterface);
        doThrow(RemoteException.class).when(mIMtpServiceInterface).setRepeatStatus(1);
        mMtpInterface.setRepeatStatus(1);
    }

    /**
     * @brief Method to test getShuffleStatus
     */
    @Test
    public void test_getShuffleStatus() throws Exception {
        mMtpInterface.getShuffleStatus();
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        setPrivateField("mIMtpServiceInterface", mIMtpServiceInterface);
        Mockito.when(mIMtpServiceInterface.getShuffleStatus()).thenReturn
                (Constants.ShuffleStatus.SHUFFLE_ON);
        assertEquals(mMtpInterface.getShuffleStatus(), Constants.ShuffleStatus.SHUFFLE_ON);
        Whitebox.setInternalState(mMtpInterface, "mIMtpServiceInterface", mIMtpServiceInterface);
        doThrow(RemoteException.class).when(mIMtpServiceInterface).getShuffleStatus();
        mMtpInterface.getShuffleStatus();
    }

    /**
     * @brief Method to test setShuffleStatus
     */
    @Test
    public void test_setShuffleStatus() throws Exception {
        mMtpInterface.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_ON);
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        setPrivateField("mIMtpServiceInterface", mIMtpServiceInterface);
        mMtpInterface.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_ON);
        Mockito.verify(mIMtpServiceInterface, atLeastOnce()).setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_ON);
        Whitebox.setInternalState(mMtpInterface, "mIMtpServiceInterface", mIMtpServiceInterface);
        doThrow(RemoteException.class).when(mIMtpServiceInterface).setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_ON);
        mMtpInterface.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_ON);
    }

    /**
     * @brief Method to test jumpToPosition
     */
    @Test
    public void test_jumpToPosition() throws Exception {
        mMtpInterface.jumpToPosition(0);
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        setPrivateField("mIMtpServiceInterface", mIMtpServiceInterface);
        int timePosition = 0;
        mMtpInterface.jumpToPosition(timePosition);
        Mockito.verify(mIMtpServiceInterface, atLeastOnce()).jumpToPosition(timePosition);
        Whitebox.setInternalState(mMtpInterface, "mIMtpServiceInterface", mIMtpServiceInterface);
        doThrow(RemoteException.class).when(mIMtpServiceInterface).jumpToPosition(0);
        mMtpInterface.jumpToPosition(0);
    }

    /**
     * @brief Method to test getCurrentTrackInfo
     */
    @Test
    public void test_getCurrentTrackInfo() throws Exception {
        mMtpInterface.getCurrentTrackInfo();
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        setPrivateField("mIMtpServiceInterface", mIMtpServiceInterface);
        Mockito.when(mIMtpServiceInterface.getCurrentTrackInfo()).thenReturn(mTrackInfo);
        assertEquals(mMtpInterface.getCurrentTrackInfo(), mTrackInfo);
        Whitebox.setInternalState(mMtpInterface, "mIMtpServiceInterface", mIMtpServiceInterface);
        doThrow(RemoteException.class).when(mIMtpServiceInterface).getCurrentTrackInfo();
        mMtpInterface.getCurrentTrackInfo();
    }

    /**
     * @brief Method to test getMtpDeviceStatus
     */
    @Test
    public void test_getMtpDeviceStatus() throws Exception {
        mMtpInterface.getMtpDeviceStatus(0, "1");
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        setPrivateField("mIMtpServiceInterface", mIMtpServiceInterface);
        Mockito.when(mIMtpServiceInterface.getMtpDeviceStatus(0, "1")).thenReturn(mMtpDeviceStatus);
        assertEquals(mMtpInterface.getMtpDeviceStatus(0, "1"), mMtpDeviceStatus);
        Whitebox.setInternalState(mMtpInterface, "mIMtpServiceInterface", mIMtpServiceInterface);
        doThrow(RemoteException.class).when(mIMtpServiceInterface).getMtpDeviceStatus(0, "1");
        mMtpInterface.getMtpDeviceStatus(0, "1");
    }

    /**
     * @brief Method to test searchMedia
     */
    @Test
    public void test_searchMedia() throws Exception {
        mMtpInterface.searchMedia("");
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        setPrivateField("mIMtpServiceInterface", mIMtpServiceInterface);
        int searchListSize = 0;
        String searchString = "";
        searchListSize = mMtpInterface.searchMedia(searchString);
        Mockito.verify(mIMtpServiceInterface, atLeastOnce()).searchMedia(searchString);
        Whitebox.setInternalState(mMtpInterface, "mIMtpServiceInterface", mIMtpServiceInterface);
        doThrow(RemoteException.class).when(mIMtpServiceInterface).searchMedia("");
        mMtpInterface.searchMedia("");
    }

    /**
     * @brief Method to test getConnectionStatus
     */
    @Test
    public void test_getConnectionStatus() throws Exception {
        mMtpInterface.getConnectionStatus();
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        setPrivateField("mIMtpServiceInterface", mIMtpServiceInterface);
        Mockito.when(mIMtpServiceInterface.getConnectionStatus()).thenReturn
                (Constants.ConnectionStatus.CONNECTED);
        assertEquals(mMtpInterface.getConnectionStatus(), Constants.ConnectionStatus.CONNECTED);
        Whitebox.setInternalState(mMtpInterface, "mIMtpServiceInterface", mIMtpServiceInterface);
        doThrow(RemoteException.class).when(mIMtpServiceInterface).getConnectionStatus();
        mMtpInterface.getConnectionStatus();
    }

    /**
     * @brief Method to test getCurrentAlbumArt
     */
    @Test
    public void test_getCurrentAlbumArt() throws Exception {
        mMtpInterface.getCurrentAlbumArt();
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        setPrivateField("mIMtpServiceInterface", mIMtpServiceInterface);
        Mockito.when(mIMtpServiceInterface.getCurrentAlbumArt()).thenReturn("");
        assertEquals(mMtpInterface.getCurrentAlbumArt(), "");
        Whitebox.setInternalState(mMtpInterface, "mIMtpServiceInterface", mIMtpServiceInterface);
        doThrow(RemoteException.class).when(mIMtpServiceInterface).getCurrentAlbumArt();
        mMtpInterface.getCurrentAlbumArt();
    }

    /**
     * @brief Method to test getPlayStatus
     */
    @Test
    public void test_getPlayStatus() throws Exception {
        mMtpInterface.getPlayStatus();
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        setPrivateField("mIMtpServiceInterface", mIMtpServiceInterface);
        Mockito.when(mIMtpServiceInterface.getPlayStatus()).thenReturn(true);
        assertEquals(mMtpInterface.getPlayStatus(), true);
        Whitebox.setInternalState(mMtpInterface, "mIMtpServiceInterface", mIMtpServiceInterface);
        doThrow(RemoteException.class).when(mIMtpServiceInterface).getPlayStatus();
        mMtpInterface.getPlayStatus();
    }

    /**
     * @brief Method to test getErrorStatus
     */
    @Test
    public void test_getErrorStatus() throws Exception {
        mMtpInterface.getErrorStatus();
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        setPrivateField("mIMtpServiceInterface", mIMtpServiceInterface);
        Mockito.when(mIMtpServiceInterface.getErrorStatus()).thenReturn
                (Constants.ErrorStatus.NO_ERROR);
        assertEquals(mMtpInterface.getErrorStatus(), Constants.ErrorStatus.NO_ERROR);
        Whitebox.setInternalState(mMtpInterface, "mIMtpServiceInterface", mIMtpServiceInterface);
        doThrow(RemoteException.class).when(mIMtpServiceInterface).getErrorStatus();
        mMtpInterface.getErrorStatus();
    }

    /**
     * @brief Method to test getFolderListSize
     */
    @Test
    public void test_getFolderListSize() throws Exception {
        mMtpInterface.getFolderListSize(mBrowseContext);
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        setPrivateField("mIMtpServiceInterface", mIMtpServiceInterface);
        int listSize = 100;
        Mockito.when(mIMtpServiceInterface.getFolderListSize(mBrowseContext)).thenReturn(listSize);
        assertEquals(mMtpInterface.getFolderListSize(mBrowseContext), 100);
        Whitebox.setInternalState(mMtpInterface, "mIMtpServiceInterface", mIMtpServiceInterface);
        doThrow(RemoteException.class).when(mIMtpServiceInterface).getFolderListSize(mBrowseContext);
        mMtpInterface.getFolderListSize(mBrowseContext);
    }

    /**
     * @brief Method to test getAbcIndexTable
     */
    @Test
    public void test_getAbcIndexTable() throws Exception {
        mMtpInterface.getAbcIndexTable();
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        setPrivateField("mIMtpServiceInterface", mIMtpServiceInterface);
        List<AbcSectionIndex> abcIndexTable = new ArrayList<>();
        AbcSectionIndex abcSectionIndex = mock(AbcSectionIndex.class);
        abcIndexTable.add(abcSectionIndex);
        Mockito.when(mIMtpServiceInterface.getAbcIndexTable()).thenReturn(abcIndexTable);
        assertEquals(mMtpInterface.getAbcIndexTable(), abcIndexTable);
        Whitebox.setInternalState(mMtpInterface, "mIMtpServiceInterface", mIMtpServiceInterface);
        doThrow(RemoteException.class).when(mIMtpServiceInterface).getAbcIndexTable();
        mMtpInterface.getAbcIndexTable();
    }

    /**
     * @brief Method to test getCurrentTrackListSize
     */
    @Test
    public void test_getCurrentTrackListSize() throws Exception {
        mMtpInterface.getCurrentTrackListSize();
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        setPrivateField("mIMtpServiceInterface", mIMtpServiceInterface);
        Mockito.when(mIMtpServiceInterface.getCurrentTrackListSize()).thenReturn(1);
        assertEquals(mMtpInterface.getCurrentTrackListSize(), 1);
        Whitebox.setInternalState(mMtpInterface, "mIMtpServiceInterface", mIMtpServiceInterface);
        doThrow(RemoteException.class).when(mIMtpServiceInterface).getCurrentTrackListSize();
        mMtpInterface.getCurrentTrackListSize();
    }

    /**
     * @brief Method to test getCurrentTrackListItems
     */
    @Test
    public void test_getCurrentTrackListItems() throws Exception {
        mMtpInterface.getCurrentTrackListItems(1, 2);
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        setPrivateField("mIMtpServiceInterface", mIMtpServiceInterface);
        mMtpInterface.getCurrentTrackListItems(1, 2);
        Whitebox.setInternalState(mMtpInterface, "mIMtpServiceInterface", mIMtpServiceInterface);
        doThrow(RemoteException.class).when(mIMtpServiceInterface).getCurrentTrackListItems(1, 2);
        mMtpInterface.getCurrentTrackListItems(1, 2);
    }

    /**
     * @brief Method to test getSearchCharacterCandidates
     */
    @Test
    public void test_getSearchCharacterCandidates() throws Exception {
        mMtpInterface.getSearchCharacterCandidates();
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        setPrivateField("mIMtpServiceInterface", mIMtpServiceInterface);
        Mockito.when(mIMtpServiceInterface.getSearchCharacterCandidates()).thenReturn("SearchText");
        assertEquals(mMtpInterface.getSearchCharacterCandidates(), "SearchText");
        Whitebox.setInternalState(mMtpInterface, "mIMtpServiceInterface", mIMtpServiceInterface);
        doThrow(RemoteException.class).when(mIMtpServiceInterface).getSearchCharacterCandidates();
        mMtpInterface.getSearchCharacterCandidates();

    }

    /**
     * @brief Method to test isCurrentPlayingList
     */
    @Test
    public void test_isCurrentPlayingList() throws Exception {
        mMtpInterface.isCurrentPlayingList(mBrowseContext);
        mIMtpServiceInterface = mock(IMtpServiceInterface.class);
        setPrivateField("mIMtpServiceInterface", mIMtpServiceInterface);
        Mockito.when(mIMtpServiceInterface.isCurrentPlayingList(mBrowseContext)).thenReturn(true);
        assertEquals(mMtpInterface.isCurrentPlayingList(mBrowseContext), true);
        Whitebox.setInternalState(mMtpInterface, "mIMtpServiceInterface", mIMtpServiceInterface);
        doThrow(RemoteException.class).when(mIMtpServiceInterface).isCurrentPlayingList(mBrowseContext);
        mMtpInterface.isCurrentPlayingList(mBrowseContext);
    }
}