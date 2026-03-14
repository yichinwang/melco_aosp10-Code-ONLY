/**
 * @file      IpodServiceManagerTest.java
 * @brief     This file contains the Junit test cases for IpodServiceManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Kiran
 */

package com.mitsubishielectric.ahu.appservice.ipodservice;

import android.content.Context;
import android.os.RemoteCallbackList;

import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodServiceListener;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.MediaIpodDevice;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorManager;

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

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;

/**
 * @brief Class contains the JUnit test cases for IpodServiceManager class.
 * All the test cases for methods in the IpodServiceManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class,DeviceMirrorManager.class})
public class IpodServiceManagerTest {

    /**
     * Member variable for holding instance of IpodServiceManager.
     */
    private  IpodServiceManager mIpodServiceManager;

    /**
     * Member variable for keeping the instance of IpodPlayerManager
     */
    @Mock
    private IpodPlayerManager mIpodPlayer;

    /**
     * Member variable for keeping the instance of IpodBrowseManager
     */
    private IpodBrowseManager mIpodBrowseManager;

    /**
     * Member variable for keeping the instance of IpodDeviceManager
     */
    @Mock
    private IpodDeviceManager mIpodDeviceManager;

    /**
     * Member variable for keeping the instance of TrackInfo.
     */
    @Mock
    TrackInfo mTrackInfo;

    /**
     * Member variable for keeping settings callback listeners
     */
    @Mock
    private  RemoteCallbackList<IipodServiceListener> mIpodServiceCallback =
            new RemoteCallbackList<>();

    /**
     * Member variable for keeping the instance of IipodServiceListener.
     */
    @Mock
    private IipodServiceListener mIpodServiceListener;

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
     * Member variable for keeping the instance of SeekInfo.
     */
    @Mock
    private SeekInfo mSeekInfo;

    /**
     * Member variable for keeping the value of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Member variable for keeping the value of MediaIpodDevice.
     */
    @Mock
    List<MediaIpodDevice> mIpodDeviceList;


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
        PowerMockito.mockStatic(DeviceMirrorManager.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mIpodServiceManager = IpodServiceManager.getIpodServiceManager();
        mIpodPlayer = mock(IpodPlayerManager.class);
        mIpodBrowseManager = mock(IpodBrowseManager.class);
        setReflectPrivateFinalField("mIpodServiceCallback").set(mIpodServiceManager, mIpodServiceCallback);
        Whitebox.setInternalState(mIpodServiceManager, "mIpodDeviceManager", mIpodDeviceManager);
        Whitebox.setInternalState(mIpodServiceManager, "mIpodBrowseManager", mIpodBrowseManager);
        Whitebox.setInternalState(mIpodServiceManager, "mIpodPlayerManager", mIpodPlayer);
    }

    /**
     * @brief Method for testing getIpodServiceManager.
     */
    @Test
    public void test_getIpodServiceManager() {
        assertNotNull(IpodServiceManager.getIpodServiceManager());
    }

    /**
     * @brief Method for testing registerAsyncConnection method
     * @exception  NoSuchFieldException : Handles unhandled NoSuchFieldException
     * @exception  IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_registerAsyncConnection() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateFinalField("mIpodServiceCallback").set(mIpodServiceManager, mIpodServiceCallback);
        mIpodServiceManager.registerAsyncConnection(mIpodServiceListener);
        Mockito.verify(mIpodServiceCallback, Mockito.atLeastOnce()).register(mIpodServiceListener);
    }

    /**
     * @brief Method for testing unRegisterAsyncConnection method
     * @exception  NoSuchFieldException : Handles unhandled NoSuchFieldException
     * @exception  IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_unRegisterAsyncConnection() throws NoSuchFieldException, IllegalAccessException {
       setReflectPrivateFinalField("mIpodServiceCallback").set(mIpodServiceManager, mIpodServiceCallback);
       mIpodServiceManager.unregisterAsyncConnection(mIpodServiceListener);
       mIpodServiceManager.unregisterAsyncConnection(null);
       Mockito.verify(mIpodServiceCallback, Mockito.atLeastOnce()).unregister(mIpodServiceListener);

    }

    /**
     * @brief Method for testing beginBroadcast
     */
    @Test
    public void test_beginBroadcast() {
        mIpodServiceManager.beginBroadcast();
    }

    /**
     * @brief Method for testing finishBroadcast.
     * @throws NoSuchFieldException : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_finishBroadcast() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mIpodServiceCallback").set(mIpodServiceManager, mIpodServiceCallback);
        setReflectPrivateField("mBroadCastConnection").set(mIpodServiceManager, true);
        mIpodServiceManager.finishBroadcast();
        setReflectPrivateField("mBroadCastConnection").set(mIpodServiceManager, false);
        mIpodServiceManager.finishBroadcast();
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable : name of the declared variable
     * @return Field : object of the reflection field
     * @throws NoSuchFieldException : Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mIpodServiceManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief Method for testing beginBroadcast
     */
    @Test
    public void test_getCallbackList() {
        assertNotNull(mIpodServiceManager.getCallbackList());
    }

    /**
     * @brief Method for testing getCategoryListSize.
     */
    @Test
    public void test_getCategoryListSize() {
        mIpodServiceManager.getCategoryListSize(mBrowseContext);
        Mockito.when(mIpodBrowseManager.getCategoryListSize(mBrowseContext)).thenReturn(Constants.DEFAULT_INT_VALUE_ONE);
    }

    /**
     * @brief Method for testing test_getCategoryListItems.
     */
    @Test
    public void test_getCategoryListItems() {
        mIpodServiceManager.getCategoryList(mBrowseFilter);
        Mockito.verify(mIpodBrowseManager, Mockito.atLeastOnce()).getCategoryList(mBrowseFilter);
    }

    /**
     * @brief Method for testing playCurrentSelection.
     */
    @Test
    public void test_playCurrentSelection() {
        mIpodServiceManager.playCurrentSelection(mBrowseContext);
        Mockito.verify(mIpodBrowseManager, Mockito.atLeastOnce()).playCurrentSelection(mBrowseContext);
    }

    /**
     * @brief Method for testing play method.
     */
    @Test
    public void test_play() {
        mIpodServiceManager.play();
        Mockito.verify(mIpodPlayer, Mockito.atLeastOnce()).play();
    }

    /**
     * @brief Method for testing play method.
     */
    @Test
    public void test_play_pressState() {
        mIpodServiceManager.play(Constants.KEY_PRESS_RELEASE);
        Mockito.verify(mIpodPlayer,Mockito.atLeastOnce()).play(Constants.KEY_PRESS_RELEASE);
    }

    /**
     * @brief Method for testing pause method.
     */
    @Test
    public void test_pause() {
        mIpodServiceManager.pause();
        Mockito.verify(mIpodPlayer, Mockito.atLeastOnce()).pause();
    }

    /**
     * @brief Method for testing pause method.
     */
    @Test
    public void test_pause_pressState() {
        mIpodServiceManager.pause(Constants.KEY_PRESS_RELEASE);
        Mockito.verify(mIpodPlayer,Mockito.atLeastOnce()).pause(Constants.KEY_PRESS_RELEASE);
    }

    /**
     * @brief Method for testing getMediaCount method.
     */
    @Test
    public void test_getMediaCount() {
        mIpodServiceManager.getMediaCount();
    }

    /**
     * @brief Method for testing getCurrentAlbumArt method.
     */
    @Test
    public void test_getCurrentAlbumArt() {
        mIpodServiceManager.getCurrentAlbumArt();
    }

    /**
     * @brief Method for testing getErrorStatus method.
     */
    @Test
    public void test_getErrorStatus() {
        mIpodServiceManager.getErrorStatus();
    }

    /**
     * @brief Method for testing getIpodDeviceList method.
     */
    @Test
    public void test_getIpodDeviceList() {
        Mockito.when(mIpodServiceManager.getIpodDeviceList()).thenReturn(mIpodDeviceList);
        assertEquals(mIpodDeviceList, mIpodServiceManager.getIpodDeviceList());
    }

    /**
     * @brief Method for testing skip method.
     */
    @Test
    public void test_skip() {
        mIpodServiceManager.skip(Constants.SkipDirection.NEXT);
        Mockito.verify(mIpodPlayer, Mockito.atLeastOnce()).skip(Constants.SkipDirection.NEXT);
    }

    /**
     * @brief Method for testing forwardRewindSkip method.
     */
    @Test
    public void test_forwardRewindSkip() {
        mIpodServiceManager.forwardRewindSkip(Constants.SkipDirection.FORWARD);
        Mockito.verify(mIpodPlayer, Mockito.atLeastOnce()).forwardRewindSkip(Constants.SkipDirection.FORWARD);
    }

    /**
     * @brief Method for testing executeStartPlaySequence method.
     */
    @Test
    public void test_executeStartPlaySequence() {
        mIpodServiceManager.executeStartPlaySequence(2);
        Mockito.verify(mIpodPlayer, Mockito.atLeastOnce()).executeStartPlaySequence(2);
    }

    /**
     * @brief Method for testing executeStopPlaySequence method.
     */
    @Test
    public void test_executeStopPlaySequence() {
        mIpodServiceManager.executeStopPlaySequence();
        Mockito.verify(mIpodPlayer, Mockito.atLeastOnce()).executeStopPlaySequence();
    }

    /**
     * @brief Method for testing exitBrowse method.
     */
    @Test
    public void test_exitBrowse() {
        mIpodServiceManager.exitBrowse();
    }

    /**
     * @brief Method for testing getAbcIndexTable.
     */
    @Test
    public void test_getAbcIndexTable() {
        Mockito.when(mIpodServiceManager.getAbcIndexTable()).thenReturn(mAbcSectionIndices);
        assertEquals(mAbcSectionIndices, mIpodServiceManager.getAbcIndexTable());
    }

    /**
     * @brief Method for testing getSearchCharacterCandidates method.
     */
    @Test
    public void test_getSearchCharacterCandidates() {
        mIpodServiceManager.getSearchCharacterCandidates();
    }

    /**
     * @brief Method for testing getCurrentTrackListSize method.
     */
    @Test
    public void test_getCurrentTrackListSize() {
        mIpodServiceManager.getCurrentTrackListSize();
    }

    /**
     * @brief Method for testing getCurrentTrackListItems method.
     */
    @Test
    public void test_getCurrentTrackListItems() {
        IpodServiceManager ipodServiceManager = Mockito.spy(mIpodServiceManager);
        ipodServiceManager.getCurrentTrackListItems(0,5);
        Mockito.verify(ipodServiceManager, Mockito.atLeastOnce()).getCurrentTrackListItems(0,5);
    }

    /**
     * @brief Method for testing selectIpodSource method.
     */
    @Test
    public void test_selectIpodSource() {
        mIpodServiceManager.selectIpodSource(2);
    }

    /**
     * @brief Method for testing seek method.
     */
    @Test
    public void test_seek() {
        mIpodServiceManager.seekMedia(mSeekInfo);
        Mockito.verify(mIpodPlayer, Mockito.atLeastOnce()).seekMedia(mSeekInfo);
    }

    /**
     * @brief Method for testing setShuffleStatus method.
     */
    @Test
    public void test_setShuffleStatus() {
        mIpodServiceManager.shuffle(0);
        Mockito.verify(mIpodPlayer, Mockito.atLeastOnce()).shuffle(0);
    }

    /**
     * @brief Method for testing setShuffleStatus method.
     */
    @Test
    public void test_setShuffleStatus_pressState() {
        mIpodServiceManager.shuffle(0,Constants.KEY_PRESS_RELEASE);
        Mockito.verify(mIpodPlayer, Mockito.atLeastOnce()).shuffle(0,Constants.KEY_PRESS_RELEASE);
    }

    /**
     * @brief Method for testing getShuffleStatus method.
     */
    @Test
    public void test_getShuffleStatus() {
        Mockito.when(mIpodPlayer.getShuffleStatus()).thenReturn(Constants.ShuffleStatus.SHUFFLE_ON);
        assertEquals(Constants.ShuffleStatus.SHUFFLE_ON, mIpodServiceManager.getShuffleStatus());
    }

    /**
     * @brief Method for testing setRepeatStatus method.
     */
    @Test
    public void test_setRepeatStatus() {
        mIpodServiceManager.setRepeatStatus(Constants.RepeatStatus.REPEAT_ALL);
        Mockito.verify(mIpodPlayer, Mockito.atLeastOnce()).setRepeatStatus(
                Constants.RepeatStatus.REPEAT_ALL);
    }

    /**
     * @brief Method for testing setRepeatStatus method.
     */
    @Test
    public void test_setRepeatStatus_pressState() {
        mIpodServiceManager.setRepeatStatus(Constants.RepeatStatus.REPEAT_ALL,Constants.KEY_PRESS_DOWN);
        Mockito.verify(mIpodPlayer, Mockito.atLeastOnce()).setRepeatStatus(Constants.RepeatStatus.REPEAT_ALL,
                Constants.KEY_PRESS_DOWN);
    }

    /**
     * @brief Method for testing getIndexingStatus method.
     */
    @Test
    public void test_getIndexingStatus() {
       mIpodServiceManager.getIndexingStatus();
    }

    /**
     * @brief Method for testing getRepeatStatus method.
     */
    @Test
    public void test_getRepeatStatus() {
        Mockito.when(mIpodPlayer.getRepeatStatus()).thenReturn(Constants.RepeatStatus.REPEAT_ALL);
        assertEquals(Constants.RepeatStatus.REPEAT_ALL, mIpodServiceManager.getRepeatStatus());
    }

    /**
     * @brief Method for testing unregisterIpodIapService.
     */
    @Test
    public void test_unregisterIpodIapService() {
        mIpodServiceManager.unregisterIpodIapService();
        //Mockito.verify(mIpodServiceManager, Mockito.atLeastOnce()).unregisterIpodIapService();
    }

    /**
     * @brief Method for testing registerIpodIapService.
     */
    @Test
    public void test_registerIpodIapService() {
        mIpodServiceManager.registerIpodIapService(mContext);
    }

    /**
     * @brief Method for testing jumpToPosition method.
     */
    @Test
    public void test_jumpToPosition() {
        mIpodServiceManager.jumpToPosition(100);
        Mockito.verify(mIpodPlayer, Mockito.atLeastOnce()).jumpToPosition(
               100);
    }

    /**
     * @brief Method for testing jumpToPosition method.
     */
    @Test
    public void test_getCurrentTrackData() {
        Mockito.when(mIpodPlayer.getCurrentTrackInfo()).thenReturn(mTrackInfo);
        assertEquals(mTrackInfo, mIpodServiceManager.getCurrentTrackInfo());
    }

    /**
     * @brief Method for testing searchMedia method.
     */
    @Test
    public void test_searchMedia() {
        Mockito.when(mIpodBrowseManager.searchDbRecord("searchString", -1))
                .thenReturn(Constants.DEFAULT_INT_VALUE_ONE);
        assertEquals(Constants.DEFAULT_INT_VALUE_ONE, mIpodServiceManager
                .searchDbRecord("searchString", -1));
    }

    /**
     * @brief Method for testing getPlayStatus method.
     */
    @Test
    public void test_getPlayStatus() {
        Mockito.when(mIpodPlayer.getPlayStatus()).thenReturn(true);
        assertEquals(true, mIpodServiceManager.getPlayStatus());
    }

    /**
     * @brief Method for testing getConnectionStatus method.
     */
    @Test
    public void test_getConnectionStatus() {
        Mockito.when(mIpodDeviceManager.getConnectionStatus()).thenReturn(
                Constants.ConnectionStatus.CONNECTED);
        assertEquals(Constants.ConnectionStatus.CONNECTED, mIpodServiceManager.getConnectionStatus());
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mIpodServiceManager = null;
    }

    /**
     * @brief Method for reflection of private final variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateFinalField(String declarable)
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mIpodServiceManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.set(field, field.getModifiers() & ~Modifier.FINAL);
        return field;
    }
}