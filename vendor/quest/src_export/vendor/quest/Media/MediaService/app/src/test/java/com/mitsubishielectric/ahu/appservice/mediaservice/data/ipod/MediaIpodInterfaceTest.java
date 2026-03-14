/**
 * @file        MediaIpodInterfaceTest.java
 * @brief       This file contains the Junit test cases for MediaIpodInterface class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi T M
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.ipod;

import android.content.Context;
import android.content.Intent;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.IServiceConnection;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodServiceInterface;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.MediaIpodDevice;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


import org.junit.After;
import org.junit.Assert;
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

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertNotNull;
import static junit.framework.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** 
 * @brief Class contains the JUnit test cases for MediaIpodInterface class.
 * All the test cases for methods in the MediaIpodInterface is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class MediaIpodInterfaceTest {

    /**
     * Variable store mock object of  MediaIpodInterface
     */
    private MediaIpodInterface mMediaIpodInterface;

    /**
     * Member variable for keeping the instance of IipodServiceInterface.
     */
    @Mock
    private IipodServiceInterface mIipodServiceInterface;

    /**
     * Member variable for keeping the instance of context.
     */
    @Mock
    private Context mContext;

    /**
     * Member variable for keeping instance of Intent
     */
    @Mock
    private Intent mIntent;

    /**
     * Member variable for keeping instance of TrackInfo
     */
    @Mock
    private TrackInfo mTrackInfo;

    /**
     * Member variable for keeping instance of MediaIndexingStatus
     */
    @Mock
    private MediaIndexingStatus mMediaIndexingStatus;

    /**
     * Variable to keep object of IServiceConnection
     */
    @Mock
    private IServiceConnection mIServiceConnection;

    /**
     * Variable to keep jump Position
     */
    private int mJumpPosition = 10;

    /**
     * Variable to keep Album Art Path
     */
    private String mAlbumArtPath = "album_art_path";

    /**
     * Variable to keep object of SeekInfo
     */
    @Mock
    private SeekInfo mSeekMedia;

    /**
     * Variable to keep object of BrowseContext
     */
    @Mock
    private BrowseContext mBrowseContext;

    /**
     * Variable store mock object of BrowseFilter
     */
    @Mock
    private BrowseFilter mBrowseFilter;

    /**
     * Variable store mock object of BrowseList
     */
    @Mock
    private BrowseList mBrowseList;

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in MediaIpodInterface class
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mMediaIpodInterface.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mMediaIpodInterface, value);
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
        mMediaIpodInterface = new MediaIpodInterface();
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
    }

    /**
     * @brief Method to test onServiceConnected method.
     */
    @Test
    public void test_initializeIpodInterface() {
        mMediaIpodInterface.initializeIpodInterface(mIipodServiceInterface);
    }

    /**
     * @brief Method to test play method.
     */
    @Test
    public void test_play() throws Exception {
        mMediaIpodInterface.play();
        mMediaIpodInterface.play(1);
        Mockito.verify(mIipodServiceInterface, atLeastOnce()).play();
        setPrivateField("mIipodServiceInterface", null);
        mMediaIpodInterface.play();
        mMediaIpodInterface.play(1);
    }

    /**
     * @brief Method to test pause method.
     */
    @Test
    public void test_pause() throws Exception {
        mMediaIpodInterface.pause();
        mMediaIpodInterface.pause(1);
        Mockito.verify(mIipodServiceInterface, atLeastOnce()).pause();
        setPrivateField("mIipodServiceInterface", null);
        mMediaIpodInterface.pause();
        mMediaIpodInterface.pause(1);
    }

    /**
     * @brief Method to test pauseayCatch
     */
    @Test
    public void test_pauseCatch() throws Exception {
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).pause();
        mMediaIpodInterface.pause();
        doThrow(RemoteException.class).when(mIipodServiceInterface).pauseAction(1);
        mMediaIpodInterface.pause(1);
    }

    /**
     * @brief Method to test skip method with Next.
     */
    @Test
    public void test_skip_next() throws RemoteException {
        int skipDirection = Constants.SkipDirection.NEXT;
        mMediaIpodInterface.skip(skipDirection);
        Mockito.verify(mIipodServiceInterface, atLeastOnce()).skip(skipDirection);
    }

    /**
     * @brief Method to test skip method with PREV.
     */
    @Test
    public void test_skip_prev() throws Exception {
        int skipDirection = Constants.SkipDirection.PREV;
        mMediaIpodInterface.skip(skipDirection);
        Mockito.verify(mIipodServiceInterface, atLeastOnce()).skip(Constants.SkipDirection.PREV);
        setPrivateField("mIipodServiceInterface", null);
        mMediaIpodInterface.skip(skipDirection);
    }

    /**
     * @brief Method to test skipCatch
     */
    @Test
    public void test_skipCatch() throws Exception {
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).skip(1);
        mMediaIpodInterface.skip(1);
    }

    /**
     * @brief Method to test forwardRewindSkip method with forward.
     */
    @Test
    public void test_forwardRewindSkip_fwd() throws RemoteException {
        int skipDirection = Constants.SkipDirection.FORWARD;
        mMediaIpodInterface.forwardRewindSkip(skipDirection);
        Mockito.verify(mIipodServiceInterface, atLeastOnce()).forwardRewindSkip(skipDirection);
    }

    /**
     * @brief Method to test forwardRewindSkip method with rewind.
     */
    @Test
    public void test_forwardRewindSkip_rew() throws Exception {
        int skipDirection = Constants.SkipDirection.REWIND;
        mMediaIpodInterface.forwardRewindSkip(skipDirection);
        Mockito.verify(mIipodServiceInterface, atLeastOnce()).forwardRewindSkip(Constants.SkipDirection.REWIND);
        setPrivateField("mIipodServiceInterface", null);
        mMediaIpodInterface.forwardRewindSkip(skipDirection);
    }

    /**
     * @brief Method to test jumpToPosition method with value.
     */
    @Test
    public void test_jumpToPosition() throws Exception {
        mMediaIpodInterface.jumpToPosition(mJumpPosition);
        Mockito.verify(mIipodServiceInterface, atLeastOnce()).jumpToPosition(mJumpPosition);
        setPrivateField("mIipodServiceInterface", null);
        mMediaIpodInterface.jumpToPosition(mJumpPosition);
    }

    /**
     * @brief Method to test jumpPositionCatch
     */
    @Test
    public void test_jumpPositionCatch() throws Exception {
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).jumpToPosition(1);
        mMediaIpodInterface.jumpToPosition(1);
    }

    /**
     * @brief Method to test getShuffleStatus.
     */
    @Test
    public void test_getShuffleStatus() throws Exception {
        when(mIipodServiceInterface.getShuffleStatus()).thenReturn(Constants.ShuffleStatus.SHUFFLE_ON);
        Assert.assertEquals(Constants.ShuffleStatus.SHUFFLE_ON, mMediaIpodInterface.getShuffleStatus());
        setPrivateField("mIipodServiceInterface", null);
        Assert.assertEquals(Constants.ShuffleStatus.NOT_SUPPORTED, mMediaIpodInterface.getShuffleStatus());
    }

    /**
     * @brief Method to test getShuffleStatusCatch
     */
    @Test
    public void test_getShuffleStatusCatch() throws Exception {
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).getShuffleStatus();
        mMediaIpodInterface.getShuffleStatus();
    }

    /**
     * @brief Method to test selectIpodSource.
     */
    @Test
    public void test_selectIpodSource() throws RemoteException {
        when(mIipodServiceInterface.selectIpodSource(1)).thenReturn(true);
        Assert.assertEquals(true, mMediaIpodInterface.selectIpodSource(1));
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", (Object[]) null);
        mMediaIpodInterface.selectIpodSource(1);
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).selectIpodSource(1);
        mMediaIpodInterface.selectIpodSource(1);
    }

    /**
     * @brief Method to test getPlayStatus true.
     */
    @Test
    public void test_getPlayStatus_true() throws RemoteException {
        when(mIipodServiceInterface.getPlayStatus()).thenReturn(true);
        Assert.assertEquals(true, mMediaIpodInterface.getPlayStatus());
    }

    /**
     * @brief Method to test getPlayStatus false.
     */
    @Test
    public void test_getPlayStatus_false() throws Exception {
        when(mIipodServiceInterface.getPlayStatus()).thenReturn(false);
        Assert.assertEquals(false, mMediaIpodInterface.getPlayStatus());
        setPrivateField("mIipodServiceInterface", null);
        Assert.assertEquals(false, mMediaIpodInterface.getPlayStatus());
    }

    /**
     * @brief Method to test getPlayStatusCatch
     */
    @Test
    public void test_getPlayStatusCatch() throws Exception {
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).getPlayStatus();
        mMediaIpodInterface.getPlayStatus();
    }

    /**
     * @brief Method to test setShuffleStatus method- SHUFFLE_ON.
     */
    @Test
    public void test_setShuffleStatus_ON() throws Exception {
        mMediaIpodInterface.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_ON);
        mMediaIpodInterface.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_ON, 1);
        Mockito.verify(mIipodServiceInterface, atLeastOnce()).setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_ON);
        setPrivateField("mIipodServiceInterface", null);
        mMediaIpodInterface.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_ON);
        mMediaIpodInterface.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_ON, 1);
    }

    /**
     * @brief Method to test setShuffleStatus method- SHUFFLE_OFF.
     */
    @Test
    public void test_setShuffleStatus_OFF() throws Exception {
        mMediaIpodInterface.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
        Mockito.verify(mIipodServiceInterface, atLeastOnce()).setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
        setPrivateField("mIipodServiceInterface", null);
        mMediaIpodInterface.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
    }

    /**
     * @brief Method to test setShuffleStatusCatch
     */
    @Test
    public void test_setShuffleStatusCatch() throws Exception {
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).setShuffleStatus(1);
        mMediaIpodInterface.setShuffleStatus(1);
        doThrow(RemoteException.class).when(mIipodServiceInterface).shuffleAction(1, 1);
        mMediaIpodInterface.setShuffleStatus(1, 1);
    }

    /**
     * @brief Method to test getRepeatStatus method.
     */
    @Test
    public void test_getRepeatStatus() throws Exception {
        setPrivateField("mIipodServiceInterface", null);
        mMediaIpodInterface.getRepeatStatus();
        setPrivateField("mIipodServiceInterface", mIipodServiceInterface);
        Mockito.when(mIipodServiceInterface.getRepeatStatus()).
                thenReturn(Constants.RepeatStatus.REPEAT_OFF);
        assertEquals(Constants.RepeatStatus.REPEAT_OFF, mMediaIpodInterface.getRepeatStatus());
    }

    /**
     * @brief Method to test getRepeatStatusCatch
     */
    @Test
    public void test_getRepeatStatusCatch() throws Exception {
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).getRepeatStatus();
        mMediaIpodInterface.getRepeatStatus();
    }

    /**
     * @brief Method to test getCurrentTrackInfo method.
     */
    @Test
    public void test_getCurrentTrackInfo() throws Exception {
        Mockito.when(mIipodServiceInterface.getCurrentTrackInfo()).
                thenReturn(mTrackInfo);
        assertEquals(mTrackInfo, mMediaIpodInterface.getCurrentTrackInfo());
        setPrivateField("mIipodServiceInterface", null);
        mMediaIpodInterface.getCurrentTrackInfo();
    }

    /**
     * @brief Method to test getCurrentTrackInfoCatch
     */
    @Test
    public void test_getCurrentTrackInfoCatch() throws Exception {
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).getCurrentTrackInfo();
        mMediaIpodInterface.getCurrentTrackInfo();
    }

    /**
     * @brief Method to test setRepeatStatus method.
     */
    @Test
    public void test_setRepeatStatus() throws Exception {
        mMediaIpodInterface.setRepeatStatus(Constants.RepeatStatus.REPEAT_ONE);
        mMediaIpodInterface.setRepeatStatus(Constants.RepeatStatus.REPEAT_ONE, 1);
        Mockito.verify(mIipodServiceInterface, atLeastOnce()).setRepeatStatus(Constants.RepeatStatus.REPEAT_ONE);
        setPrivateField("mIipodServiceInterface", null);
        mMediaIpodInterface.setRepeatStatus(Constants.RepeatStatus.REPEAT_ONE);
        mMediaIpodInterface.setRepeatStatus(Constants.RepeatStatus.REPEAT_ONE, 1);
    }

    /**
     * @brief Method to test setRepeatStatusCatch
     */
    @Test
    public void test_setRepeatStatusCatch() throws Exception {
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).setRepeatStatus(1);
        mMediaIpodInterface.setRepeatStatus(1);
        doThrow(RemoteException.class).when(mIipodServiceInterface).repeatAction(1, 1);
        mMediaIpodInterface.setRepeatStatus(1, 1);
    }

    /**
     * @brief Method to test getIndexingStatus method.
     */
    @Test
    public void test_getIndexingStatus() throws Exception {
        Mockito.when(mIipodServiceInterface.getIndexingStatus()).
                thenReturn(mMediaIndexingStatus);
        Assert.assertEquals(mMediaIndexingStatus, mMediaIpodInterface.getIndexingStatus());
        setPrivateField("mIipodServiceInterface", null);
        Assert.assertNotNull(mMediaIpodInterface.getIndexingStatus());
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).getIndexingStatus();
        mMediaIpodInterface.getIndexingStatus();
    }

    /**
     * @brief Method to test getIndexingStatus method- null.
     */
    @Test
    public void test_getIndexingStatus_null() throws Exception {
        MediaIndexingStatus mediaIndexingStatus = mock(MediaIndexingStatus.class);
        Mockito.when(mIipodServiceInterface.getIndexingStatus()).
                thenReturn(mediaIndexingStatus);
        Assert.assertEquals(mMediaIpodInterface.getIndexingStatus(), mediaIndexingStatus);
        setPrivateField("mIipodServiceInterface", null);
        Assert.assertNotNull(mMediaIpodInterface.getIndexingStatus());
    }


    /**
     * @brief Method to test getMediaCount method.
     */
    @Test
    public void test_getMediaCount() throws Exception {
        Mockito.when(mIipodServiceInterface.getMediaCount()).
                thenReturn(10);
        Assert.assertEquals(mMediaIpodInterface.getMediaCount(), 10);
        setPrivateField("mIipodServiceInterface", null);
        Assert.assertEquals(mMediaIpodInterface.getMediaCount(), 0);
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).getMediaCount();
        mMediaIpodInterface.getMediaCount();
    }

    /**
     * @brief Method to test getCurrentAlbumArt method.
     */
    @Test
    public void test_getCurrentAlbumArt() throws Exception {
        Mockito.when(mIipodServiceInterface.getCurrentAlbumArt()).
                thenReturn(mAlbumArtPath);
        assertEquals(mAlbumArtPath, mMediaIpodInterface.getCurrentAlbumArt());
        setPrivateField("mIipodServiceInterface", null);
        assertEquals(null, mMediaIpodInterface.getCurrentAlbumArt());
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).getCurrentAlbumArt();
        mMediaIpodInterface.getCurrentAlbumArt();
    }

    /**
     * @brief Method to test getCurrentAlbumArt method - null.
     */
    @Test
    public void test_getCurrentAlbumArt_null() throws Exception {
        Mockito.when(mIipodServiceInterface.getCurrentAlbumArt()).
                thenReturn("albumArt");
        assertEquals("albumArt", mMediaIpodInterface.getCurrentAlbumArt());
        setPrivateField("mIipodServiceInterface", null);
        assertNull(mMediaIpodInterface.getCurrentAlbumArt());
    }

    /**
     * @brief Method to test seekMedia method.
     */
    @Test
    public void test_seekMedia() throws Exception {
        mMediaIpodInterface.seekMedia(mSeekMedia);
        Mockito.verify(mIipodServiceInterface, atLeastOnce()).seekMedia(mSeekMedia);
        setPrivateField("mIipodServiceInterface", null);
        mMediaIpodInterface.seekMedia(mSeekMedia);
    }

    /**
     * @brief Method to test executeStartPlaySequence method.
     */
    @Test
    public void test_executeStartPlaySequence() throws Exception {
        mMediaIpodInterface.executeStartPlaySequence(1);
        Mockito.verify(mIipodServiceInterface, atLeastOnce()).executeStartPlaySequence(1);
        setPrivateField("mIipodServiceInterface", null);
        mMediaIpodInterface.executeStartPlaySequence(1);
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).executeStartPlaySequence(1);
        mMediaIpodInterface.executeStartPlaySequence(1);
    }

    /**
     * @brief Method to test playCurrentSelection method.
     */
    @Test
    public void test_playCurrentSelection() throws Exception {
        mMediaIpodInterface.playCurrentSelection(mBrowseContext);
        Mockito.verify(mIipodServiceInterface, atLeastOnce()).playCurrentSelection(mBrowseContext);
        setPrivateField("mIipodServiceInterface", null);
        mMediaIpodInterface.playCurrentSelection(mBrowseContext);
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).playCurrentSelection(mBrowseContext);
        mMediaIpodInterface.playCurrentSelection(mBrowseContext);
    }

    /**
     * @brief Method to test executeStopPlaySequence method.
     */
    @Test
    public void test_executeStopPlaySequence() throws Exception {
        mMediaIpodInterface.executeStopPlaySequence();
        setPrivateField("mIipodServiceInterface", null);
        mMediaIpodInterface.executeStopPlaySequence();
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).executeStopPlaySequence();
        mMediaIpodInterface.executeStopPlaySequence();
    }

    /**
     * @brief Method to test getCategoryList method.
     */
    @Test
    public void test_getCategoryList() throws Exception {
        mMediaIpodInterface.getCategoryList(mBrowseFilter);
        setPrivateField("mIipodServiceInterface", null);
        mMediaIpodInterface.getCategoryList(mBrowseFilter);
    }

    /**
     * @brief Method to test getCategoryListSize.
     */
    @Test
    public void test_getCategoryListSize() throws Exception {
        Mockito.when(mIipodServiceInterface.getCategoryListSize(mBrowseContext)).thenReturn(10);
        assertEquals(mMediaIpodInterface.getCategoryListSize(mBrowseContext), 10);
        setPrivateField("mIipodServiceInterface", null);
        assertEquals(mMediaIpodInterface.getCategoryListSize(mBrowseContext), 0);
    }

    /**
     * @brief Method to test getCategoryListSizeCatch
     */
    @Test
    public void test_getCategoryListSizeCatch() throws Exception {
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).getCategoryListSize(mBrowseContext);
        mMediaIpodInterface.getCategoryListSize(mBrowseContext);
    }

    /**
     * @brief Method to test searchDbRecord method.
     */
    @Test
    public void test_searchDbRecord() throws Exception {
        Mockito.when(mIipodServiceInterface.searchDbRecord
                (" ", Constants.BrowseCategory.BROWSE_ALBUM)).thenReturn(10);
        assertEquals(mMediaIpodInterface.searchDbRecord(" ", Constants.BrowseCategory.BROWSE_ALBUM), 10);
        setPrivateField("mIipodServiceInterface", null);
        assertEquals(mMediaIpodInterface.searchDbRecord(" ", Constants.BrowseCategory.BROWSE_ALBUM), 0);
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).searchDbRecord("", 1);
        mMediaIpodInterface.searchDbRecord("", 1);
    }

    /**
     * @brief Method to test getSearchCharacterCandidates method.
     */
    @Test
    public void test_getSearchCharacterCandidates() throws Exception {
        Mockito.when(mIipodServiceInterface.getSearchCharacterCandidates
                ()).thenReturn("searchText");
        assertEquals(mMediaIpodInterface.getSearchCharacterCandidates(), "searchText");
        setPrivateField("mIipodServiceInterface", null);
        assertEquals(mMediaIpodInterface.getSearchCharacterCandidates(), null);
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).getSearchCharacterCandidates();
        mMediaIpodInterface.getSearchCharacterCandidates();
    }

    /**
     * @brief Method to test getCurrentTrackListSize method.
     */
    @Test
    public void test_getCurrentTrackListSize() throws Exception {
        Mockito.when(mIipodServiceInterface.getCurrentTrackListSize
                ()).thenReturn(2);
        assertEquals(mMediaIpodInterface.getCurrentTrackListSize(), 2);
        setPrivateField("mIipodServiceInterface", null);

        assertEquals(mMediaIpodInterface.getCurrentTrackListSize(), 0);
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).getCurrentTrackListSize();
        mMediaIpodInterface.getCurrentTrackListSize();
    }

    /**
     * @brief Method to test exitBrowse method.
     */
    @Test
    public void test_exitBrowse() throws RemoteException {
        mMediaIpodInterface.exitBrowse();
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).exitBrowse();
        mMediaIpodInterface.exitBrowse();
    }

    /**
     * @brief Method to test getCurrentTrackListItems method.
     */
    @Test
    public void test_getCurrentTrackListItems() throws Exception {
        mMediaIpodInterface.getCurrentTrackListItems(1, 2);
        setPrivateField("mIipodServiceInterface", null);
        mMediaIpodInterface.getCurrentTrackListItems(1, 2);
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).getCurrentTrackListItems(1, 1);
        mMediaIpodInterface.getCurrentTrackListItems(1, 1);
    }

    /**
     * @brief Method to test getCurrentTrackListItems method.
     */
    @Test
    public void test_getErrorStatus() throws Exception {
        when(mIipodServiceInterface.getErrorStatus()).thenReturn(1);
        assertEquals(1, mMediaIpodInterface.getErrorStatus());
        setPrivateField("mIipodServiceInterface", null);
        mMediaIpodInterface.getErrorStatus();
    }

    /**
     * @brief Method to test getErrorStatusCatch
     */
    @Test
    public void test_getErrorStatusCatch() throws Exception {
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).getErrorStatus();
        mMediaIpodInterface.getErrorStatus();
    }

    /**
     * @brief Method to test getAbcIndexTable method.
     */
    @Test
    public void test_getAbcIndexTable() throws Exception {
        List<AbcSectionIndex> abcIndexList = new ArrayList<>();
        AbcSectionIndex abcSectionIndex = mock(AbcSectionIndex.class);
        abcIndexList.add(abcSectionIndex);
        when(mIipodServiceInterface.getAbcIndexTable()).thenReturn(abcIndexList);
        assertEquals(mMediaIpodInterface.getAbcIndexTable(), abcIndexList);
        setPrivateField("mIipodServiceInterface", null);
        assertEquals(mMediaIpodInterface.getAbcIndexTable(), null);
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).getAbcIndexTable();
        mMediaIpodInterface.getAbcIndexTable();
    }

    /**
     * @brief Method to test getIpodDeviceList method.
     */
    @Test
    public void test_getIpodDeviceList() throws Exception {
        List<MediaIpodDevice> ipodDeviceList = new ArrayList<>();
        MediaIpodDevice mediaIpodDevice = mock(MediaIpodDevice.class);
        ipodDeviceList.add(mediaIpodDevice);
        when(mIipodServiceInterface.getIpodDeviceList()).thenReturn(ipodDeviceList);
        assertEquals(mMediaIpodInterface.getIpodDeviceList(), ipodDeviceList);
        setPrivateField("mIipodServiceInterface", null);
        assertEquals(mMediaIpodInterface.getIpodDeviceList().size(), 0);
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).getIpodDeviceList();
        mMediaIpodInterface.getIpodDeviceList();
    }

    /**
     * @brief Method to test seekMediaCatch
     */
    @Test
    public void test_seekMediaCatch() throws Exception {
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).seekMedia(any());
        mMediaIpodInterface.seekMedia(mSeekMedia);
    }

    /**
     * @brief Method to test forwardRewindSkipCatch
     */
    @Test
    public void test_forwardRewindSkipCatch() throws Exception {
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).forwardRewindSkip(anyInt());
        mMediaIpodInterface.forwardRewindSkip(1);
    }

    /**
     * @brief Method to test getCategoryListCatch
     */
    @Test
    public void test_getCategoryListCatch() throws Exception {
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).getCategoryList(any());
        mMediaIpodInterface.getCategoryList(mBrowseFilter);
    }

    /**
     * @brief Method to test playCatch
     */
    @Test
    public void test_playCatch() throws Exception {
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).play();
        mMediaIpodInterface.play();
    }

    /**
     * @brief Method to test play2Catch
     */
    @Test
    public void test_play2Catch() throws Exception {
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).playAction(1);
        mMediaIpodInterface.play(1);
    }

    /**
     * @brief Method to test requestIndexingStatus method.
     */
    @Test
    public void test_requestIndexingStatus() throws Exception {
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", (Object[]) null);
        mMediaIpodInterface.requestIndexingStatus("", 1);
        Whitebox.setInternalState(mMediaIpodInterface, "mIipodServiceInterface", mIipodServiceInterface);
        doThrow(RemoteException.class).when(mIipodServiceInterface).requestIndexingStatus("", 1);
        mMediaIpodInterface.requestIndexingStatus("", 1);
    }
}