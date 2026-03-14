/**
 * @file      IpodServiceInterfaceTest.java
 * @brief     This file contains the Junit test cases for IpodServiceInterface class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Kiran
 */

package com.mitsubishielectric.ahu.appservice.ipodservice;

import android.content.Context;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.ipodserviceinterface.MediaIpodDevice;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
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
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.powermock.api.mockito.PowerMockito.mock;

/**
 * @brief Class contains the JUnit test cases for IpodServiceInterface class.
 * All the test cases for methods in the IpodServiceInterface is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
public class IpodServiceInterfaceTest {

    /**
     * Member variable for keeping the instance of IpodServiceInterface.
     */
    private IpodServiceInterface mIpodServiceInterface;

    /**
     * Member variable for keeping the instance of BrowseContext.
     */
    @Mock
    private BrowseContext mBrowseContext;

    /**
     * Member variable for keeping the instance of BrowseFilter.
     */
    @Mock
    private BrowseFilter mBrowseFilter;

    /**
     * Member variable for keeping the instance of IpodServiceManager.
     */
    private IpodServiceManager mIpodServiceManager;

    /**
     * Member variable for keeping the instance of SeekInfo.
     */
    @Mock
    private SeekInfo mSeekInfo;

    /**
     * Member variable for keeping the instance of TrackInfo.
     */
    @Mock
    TrackInfo mTrackInfo;

    /**
     * Member variable for keeping the value of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Member variable for keeping list of ipodDevice.
     */
    @Mock
    List<MediaIpodDevice> mIpodDeviceList;

    /**
     * Member variable for keeping the value of mediaIndexingStatus.
     */
    @Mock
    MediaIndexingStatus mMediaIndexingStatus;

    /**
     * Member variable for keeping the value of AbcSectionIndices.
     */
    @Mock
    List<AbcSectionIndex> mAbcSectionIndices;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setup() throws Exception{
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mIpodServiceInterface = new IpodServiceInterface();
        mIpodServiceManager = mock(IpodServiceManager.class);
        setReflectPrivateFinalField("mIpodServiceManager").set(mIpodServiceInterface, mIpodServiceManager);
    }

    /**
     * @brief Method for testing registerIpodIapService.
     */
    @Test
    public void test_registerIpodIapService() {
        mIpodServiceInterface.registerIpodIapService(mContext);
        Mockito.verify(mIpodServiceManager, Mockito.atLeastOnce()).registerIpodIapService(mContext);
    }

    /**
     * @brief Method for testing unregisterIpodIapService.
     */
    @Test
    public void test_unregisterIpodIapService() {
        mIpodServiceInterface.unregisterIpodIapService();
        Mockito.verify(mIpodServiceManager, Mockito.atLeastOnce()).unregisterIpodIapService();
    }

    /**
     * @brief Method for testing playCurrentSelection.
     */
    @Test
    public void test_playCurrentSelection() {
        mIpodServiceInterface.playCurrentSelection(mBrowseContext);
        Mockito.verify(mIpodServiceManager, Mockito.atLeastOnce()).playCurrentSelection(mBrowseContext);
    }

    /**
     * @brief Method for testing play method.
     */
    @Test
    public void test_play() {
        mIpodServiceInterface.play();
        Mockito.verify(mIpodServiceManager, Mockito.atLeastOnce()).play();
    }

    /**
     * @brief Method for testing pause method.
     */
    @Test
    public void test_pause() {
        mIpodServiceInterface.pause();
        Mockito.verify(mIpodServiceManager, Mockito.atLeastOnce()).pause();
    }

    /**
     * @brief Method for testing skip method.
     */
    @Test
    public void test_skip() {
        mIpodServiceInterface.skip(Constants.SkipDirection.NEXT);
        Mockito.verify(mIpodServiceManager, Mockito.atLeastOnce()).skip(Constants.SkipDirection.NEXT);
    }

    /**
     * @brief Method for testing forwardRewindSkip method.
     */
    @Test
    public void test_forwardRewindSkip() {
        mIpodServiceInterface.forwardRewindSkip(Constants.SkipDirection.FORWARD);
        Mockito.verify(mIpodServiceManager, Mockito.atLeastOnce()).forwardRewindSkip(Constants.SkipDirection.FORWARD);
    }

    /**
     * @brief Method for testing seek method.
     */
    @Test
    public void test_seek() {
        mIpodServiceInterface.seekMedia(mSeekInfo);
        Mockito.verify(mIpodServiceManager, Mockito.atLeastOnce()).seekMedia(mSeekInfo);
    }

    /**
     * @brief Method for testing setShuffleStatus method.
     */
    @Test
    public void test_setShuffleStatus() {
        mIpodServiceInterface.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
        Mockito.verify(mIpodServiceManager, Mockito.atLeastOnce()).shuffle(Constants.ShuffleStatus.SHUFFLE_OFF);
    }

    /**
     * @brief Method for testing getShuffleStatus method.
     */
    @Test
    public void test_getShuffleStatus() {
        Mockito.when(mIpodServiceManager.getShuffleStatus()).thenReturn(Constants.ShuffleStatus.SHUFFLE_ON);
        assertEquals(Constants.ShuffleStatus.SHUFFLE_ON, mIpodServiceInterface.getShuffleStatus());
    }

    /**
     * @brief Method for testing setRepeatStatus method.
     */
    @Test
    public void test_setRepeatStatus() {
        mIpodServiceInterface.setRepeatStatus(Constants.RepeatStatus.REPEAT_ALL);
        Mockito.verify(mIpodServiceManager, Mockito.atLeastOnce()).setRepeatStatus(
                Constants.RepeatStatus.REPEAT_ALL);
    }

    /**
     * @brief Method for testing repeatAction method.
     */
    @Test
    public void test_repeatAction() throws RemoteException {
        mIpodServiceInterface.repeatAction(Constants.RepeatStatus.REPEAT_ALL,Constants.KEY_PRESS_DOWN);
    }

    /**
     * @brief Method for testing getRepeatStatus method.
     */
    @Test
    public void test_getRepeatStatus() {
        Mockito.when(mIpodServiceManager.getRepeatStatus()).thenReturn(Constants.RepeatStatus.REPEAT_ALL);
        assertEquals(Constants.RepeatStatus.REPEAT_ALL, mIpodServiceInterface.getRepeatStatus());
    }

    /**
     * @brief Method for testing jumpToPosition method.
     */
    @Test
    public void test_jumpToPosition() {
        mIpodServiceInterface.jumpToPosition(100);
        Mockito.verify(mIpodServiceManager, Mockito.atLeastOnce()).jumpToPosition(100);
    }

    /**
     * @brief Method for testing jumpToPosition method.
     */
    @Test
    public void test_getCurrentTrackData() {
        Mockito.when(mIpodServiceManager.getCurrentTrackInfo()).thenReturn(mTrackInfo);
        assertEquals(mTrackInfo, mIpodServiceInterface.getCurrentTrackInfo());
    }

    /**
     * @brief Method for testing getPlayStatus method.
     */
    @Test
    public void test_getPlayStatus() {
        Mockito.when(mIpodServiceManager.getPlayStatus()).thenReturn(true);
        assertEquals(true, mIpodServiceInterface.getPlayStatus());
    }

    /**
     * @brief Method for testing getConnectionStatus method.
     */
    @Test
    public void test_getConnectionStatus() {
        Mockito.when(mIpodServiceManager.getConnectionStatus()).thenReturn(
                Constants.ConnectionStatus.CONNECTED);
        assertEquals(Constants.ConnectionStatus.CONNECTED, mIpodServiceInterface.getConnectionStatus());
    }

    /**
     * @brief Method for testing getMediaCount.
     */
    @Test
    public void test_getMediaCount() {
        Mockito.when(mIpodServiceManager.getMediaCount()).thenReturn(10);
        assertEquals(10, mIpodServiceInterface.getMediaCount());
    }

    /**
     * @brief Method for testing getCurrentAlbumArt.
     */
    @Test
    public void test_getCurrentAlbumArt() {
        Mockito.when(mIpodServiceManager.getCurrentAlbumArt()).thenReturn("AlbumArt");
        assertEquals("AlbumArt", mIpodServiceInterface.getCurrentAlbumArt());
    }

    /**
     * @brief Method for testing getIpodDeviceList.
     */
    @Test
    public void test_getIpodDeviceList() {
        Mockito.when(mIpodServiceManager.getIpodDeviceList()).thenReturn(mIpodDeviceList);
        assertEquals(mIpodDeviceList, mIpodServiceInterface.getIpodDeviceList());
    }

    /**
     * @brief Method for testing getIndexingStatus.
     */
    @Test
    public void test_getIndexingStatus() {
        Mockito.when(mIpodServiceManager.getIndexingStatus()).thenReturn(mMediaIndexingStatus);
        assertEquals(mMediaIndexingStatus, mIpodServiceInterface.getIndexingStatus());

    }

    /**
     * @brief Method for testing getCategoryListSize.
     */
    @Test
    public void test_getCategoryListSize() {
        Mockito.when(mIpodServiceManager.getCategoryListSize(mBrowseContext)).thenReturn(Constants.INDEX_ZERO);
        assertEquals(Constants.INDEX_ZERO, mIpodServiceInterface.getCategoryListSize(mBrowseContext));
    }

    /**
     * @brief Method for testing getErrorStatus.
     */
    @Test
    public void test_getErrorStatus() {
        Mockito.when(mIpodServiceManager.getErrorStatus()).thenReturn(Constants.ErrorStatus.FILE_ERROR);
        assertEquals(Constants.ErrorStatus.FILE_ERROR, mIpodServiceInterface.getErrorStatus());
    }

    /**
     * @brief Method for testing getCategoryList.
     */
    @Test
    public void test_getCategoryList() {
        mIpodServiceInterface.getCategoryList(mBrowseFilter);
        Mockito.verify(mIpodServiceManager, Mockito.atLeastOnce()).getCategoryList(mBrowseFilter);
    }

    /**
     * @brief Method for testing searchDbRecord.
     */
    @Test
    public void test_searchDbRecord() {
        Mockito.when(mIpodServiceManager.searchDbRecord("artist", Constants.BrowseCategory.BROWSE_ARTIST))
                .thenReturn(Constants.ErrorStatus.FILE_ERROR);
        assertEquals(Constants.ErrorStatus.FILE_ERROR, mIpodServiceInterface
                .searchDbRecord("artist", Constants.BrowseCategory.BROWSE_ARTIST));
    }

    /**
     * @brief Method for testing executeStartPlaySequence.
     */
    @Test
    public void test_executeStartPlaySequence() {
        mIpodServiceInterface.executeStartPlaySequence(2);
        Mockito.verify(mIpodServiceManager, Mockito.atLeastOnce()).executeStartPlaySequence(2);
    }

    /**
     * @brief Method for testing executeStopPlaySequence.
     */
    @Test
    public void test_executeStopPlaySequence() {
        mIpodServiceInterface.executeStopPlaySequence();
        Mockito.verify(mIpodServiceManager, Mockito.atLeastOnce()).executeStopPlaySequence();
    }

    /**
     * @brief Method for testing selectIpodSource.
     */
    @Test
    public void test_selectIpodSource() {
        mIpodServiceInterface.selectIpodSource(2);
        Mockito.verify(mIpodServiceManager, Mockito.atLeastOnce()).selectIpodSource(2);
    }

    /**
     * @brief Method for testing exitBrowse.
     */
    @Test
    public void test_exitBrowse() {
        mIpodServiceInterface.exitBrowse();
        Mockito.verify(mIpodServiceManager, Mockito.atLeastOnce()).exitBrowse();
    }

    /**
     * @brief Method for testing getAbcIndexTable.
     */
    @Test
    public void test_getAbcIndexTable() {
        Mockito.when(mIpodServiceManager.getAbcIndexTable()).thenReturn(mAbcSectionIndices);
        assertEquals(mAbcSectionIndices, mIpodServiceInterface.getAbcIndexTable());
    }

    /**
     * @brief Method for testing getSearchCharacterCandidates.
     */
    @Test
    public void test_getSearchCharacterCandidates() {
        Mockito.when(mIpodServiceManager.getSearchCharacterCandidates()).thenReturn("search");
        assertEquals("search", mIpodServiceInterface.getSearchCharacterCandidates());
    }

    /**
     * @brief Method for testing getCurrentTrackListSize.
     */
    @Test
    public void test_getCurrentTrackListSize() {
        Mockito.when(mIpodServiceManager.getCurrentTrackListSize()).thenReturn(Constants.INDEX_ZERO);
        assertEquals(Constants.INDEX_ZERO, mIpodServiceInterface.getCurrentTrackListSize());
    }

    /**
     * @brief Method for testing getCurrentTrackListItems.
     */
    @Test
    public void test_getCurrentTrackListItems() {
        mIpodServiceInterface.getCurrentTrackListItems(1,1);
        Mockito.verify(mIpodServiceManager, Mockito.atLeastOnce()).getCurrentTrackListItems(1, 1);
    }

    /**
     * @brief Method for testing getCurrentMetadata.
     */
    @Test
    public void test_getCurrentMetadata() throws RemoteException {
        mIpodServiceInterface.getCurrentMetadata();
        Mockito.verify(mIpodServiceManager, Mockito.atLeastOnce()).getCurrentMetadata();
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mIpodServiceInterface = null;
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mIpodServiceInterface.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief Method for reflection of private final variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateFinalField(String declarable)
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mIpodServiceInterface.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.set(field, field.getModifiers() & ~Modifier.FINAL);
        return field;
    }
}