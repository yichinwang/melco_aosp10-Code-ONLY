/**
 * @file      MtpServiceManagerTest.java
 * @brief     This file contains the Junit test cases for MtpServiceManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Resmi T M
 */

package com.mitsubishielectric.ahu.appservice.mtpservice;

import android.content.Context;
import android.os.Handler;
import android.os.RemoteCallbackList;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.appservice.mtpservice.mtpbrowserclient.MtpServiceClient;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.IMtpServiceListener;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.MtpDeviceStatus;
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
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Class contains the JUnit test cases for MtpServiceManager class.
 * All the test cases for methods in the MtpServiceManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
public class MtpServiceManagerTest {

    /**
     * Member variable for holding instance of MtpServiceManager.
     */
    private MtpServiceManager mMtpServiceManager;

    /**
     * Member variable for keeping the instance of MtpPlayer
     */
    @Mock
    private MtpPlayer mMtpPlayer;

    /**
     * Member variable for keeping the instance of MtpBrowse
     */
    @Mock
    private MtpBrowse mMtpBrowse;
    @Mock
    Context mContext;

    @Mock
    private IMtpServiceNotification mMtpServiceNotification;

    @Mock
    private MtpServiceHandler mMtpServiceHandler;

    /**
     * Member variable for keeping the instance of MtpDeviceManager
     */
    @Mock
    private MtpDeviceManager mMtpDeviceManager;

    /**
     * Member variable for keeping the instance of MtpServiceClient.
     */
    private MtpServiceClient mMediaInterface;

    /**
     * Member variable for keeping the instance of TrackInfo.
     */
    @Mock
    TrackInfo mTrackInfo;

    /**
     * Member variable for keeping the instance of MtpDeviceStatus.
     */
    @Mock
    MtpDeviceStatus mMtpDeviceStatus;

    /**
     * Member variable for keeping settings callback listeners
     */
    @Mock
    private RemoteCallbackList<IMtpServiceListener> mMtpServiceCallback;

    /**
     * Member variable for keeping the instance of IMtpServiceListener.
     */
    @Mock
    private IMtpServiceListener mMtpServiceListener;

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
    private SeekInfo seekInfo;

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
        mMtpServiceManager = MtpServiceManager.getMtpServiceManager();
        mMediaInterface = mock(MtpServiceClient.class);
        Whitebox.setInternalState(mMtpServiceManager, "mMtpServiceClient", mMediaInterface);
        Whitebox.setInternalState(mMtpServiceManager, "mMtpServiceNotification",
                mMtpServiceNotification);
        Whitebox.setInternalState(mMtpServiceManager, "mMtpServiceHandler",
                mMtpServiceHandler);
        Whitebox.setInternalState(mMtpServiceManager, "mMtpPlayer",
                mMtpPlayer);
        Whitebox.setInternalState(mMtpServiceManager, "mMtpBrowse",
                mMtpBrowse);
        Whitebox.setInternalState(mMtpServiceManager, "mMtpDeviceManager",
                mMtpDeviceManager);
        setReflectPrivateFinalField("mMtpServiceCallback").set(mMtpServiceManager, mMtpServiceCallback);
    }

    /**
     * @brief Method for testing getMtpServiceManager.
     */
    @Test
    public void test_getMtpServiceManager() {
        assertNotNull(MtpServiceManager.getMtpServiceManager());
    }

    /**
     * @brief Method for testing init.
     */
    @Test
    public void test_init() {
        mMtpServiceManager.init(mContext);
    }

    /**
     * @brief Method for testing registerAsyncConnection method
     */
    @Test
    public void test_registerAsyncConnection() {
        mMtpServiceManager.registerAsyncConnection(mMtpServiceListener);
        Mockito.verify(mMtpServiceCallback, Mockito.atLeastOnce()).register(mMtpServiceListener);
    }

    /**
     * @brief Method for testing unRegisterAsyncConnection method
     */
    @Test
    public void test_unRegisterAsyncConnection() {
       mMtpServiceManager.unRegisterAsyncConnection(mMtpServiceListener);
        Mockito.verify(mMtpServiceCallback, Mockito.atLeastOnce()).unregister(mMtpServiceListener);
        mMtpServiceManager.unRegisterAsyncConnection(null);
    }

    /**
     * @brief Method for testing beginBroadcast
     */
    @Test
    public void test_beginBroadcast() {
        mMtpServiceManager.beginBroadcast();
    }

    /**
     * @brief Method for testing beginBroadcast
     */
    @Test
    public void test_finishBroadcast() {
        mMtpServiceManager.finishBroadcast();
    }

    /**
     * @brief Method for testing beginBroadcast
     */
    @Test
    public void test_getCallbackList() {
        assertNotNull(mMtpServiceManager.getCallbackList());
    }

    /**
     * @brief Method for testing getCategoryListSize.
     */
    @Test
    public void test_getCategoryListSize() {
        assertNotNull(mMtpServiceManager.getCategoryListSize(mBrowseContext));
        Mockito.verify(mMtpBrowse, Mockito.atLeastOnce()).getCategoryListSize(mBrowseContext);
    }

    /**
     * @brief Method for testing test_getCategoryListItems.
     */
    @Test
    public void test_getCategoryListItems() {
        mMtpServiceManager.getCategoryListItems(mBrowseFilter);
        Mockito.verify(mMtpBrowse, Mockito.atLeastOnce()).getCategoryListItems(mBrowseFilter);
    }

    /**
     * @brief Method for testing playUsingContext.
     */
    @Test
    public void test_playUsingContext() {
        mMtpServiceManager.playUsingContext(mBrowseContext);
        Mockito.verify(mMtpPlayer, Mockito.atLeastOnce()).playUsingContext(mBrowseContext);
    }

    /**
     * @brief Method for testing connected method.
     */
    @Test
    public void test_connected() {
        mMtpServiceManager.connected();
        Mockito.verify(mMtpPlayer, Mockito.atLeastOnce()).initPlayer();
    }

    /**
     * @brief Method for testing play method.
     */
    @Test
    public void test_play() {
        mMtpServiceManager.play();
        Mockito.verify(mMtpPlayer, Mockito.atLeastOnce()).play();
    }

    /**
     * @brief Method for testing pause method.
     */
    @Test
    public void test_pause() {
        mMtpServiceManager.pause(false);
        Mockito.verify(mMtpPlayer, Mockito.atLeastOnce()).pause(false);
    }

    /**
     * @brief Method for testing skip method.
     */
    @Test
    public void test_skip() {
        mMtpServiceManager.skip(Constants.SkipDirection.NEXT);
        Mockito.verify(mMtpPlayer, Mockito.atLeastOnce()).skip(Constants.SkipDirection.NEXT);
    }

    /**
     * @brief Method for testing seek method.
     */
    @Test
    public void test_seek() {
        mMtpServiceManager.seek(seekInfo);
        Mockito.verify(mMtpPlayer, Mockito.atLeastOnce()).seek(seekInfo);
    }

    /**
     * @brief Method for testing setShuffleStatus method.
     */
    @Test
    public void test_setShuffleStatus() {
        mMtpServiceManager.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
        Mockito.verify(mMtpPlayer, Mockito.atLeastOnce()).setShuffleStatus(
                Constants.ShuffleStatus.SHUFFLE_OFF);
    }

    /**
     * @brief Method for testing getShuffleStatus method.
     */
    @Test
    public void test_getShuffleStatus() {
        Mockito.when(mMtpPlayer.getShuffleStatus()).thenReturn(Constants.ShuffleStatus.SHUFFLE_ON);
        assertEquals(Constants.ShuffleStatus.SHUFFLE_ON, mMtpServiceManager.getShuffleStatus());
    }

    /**
     * @brief Method for testing setRepeatStatus method.
     */
    @Test
    public void test_setRepeatStatus() {
        mMtpServiceManager.setRepeatStatus(Constants.RepeatStatus.REPEAT_ALL);
        Mockito.verify(mMtpPlayer, Mockito.atLeastOnce()).setRepeatStatus(
                Constants.RepeatStatus.REPEAT_ALL);
    }

    /**
     * @brief Method for testing getRepeatStatus method.
     */
    @Test
    public void test_getRepeatStatus() {
        Mockito.when(mMtpPlayer.getRepeatStatus()).thenReturn(Constants.RepeatStatus.REPEAT_ALL);
        assertEquals(Constants.RepeatStatus.REPEAT_ALL, mMtpServiceManager.getRepeatStatus());
    }

    /**
     * @brief Method for testing jumpToPosition method.
     */
    @Test
    public void test_jumpToPosition() {
        mMtpServiceManager.jumpToPosition(100);
        Mockito.verify(mMtpPlayer, Mockito.atLeastOnce()).jumpToPosition(
               100);
    }

    /**
     * @brief Method for testing jumpToPosition method.
     */
    @Test
    public void test_getCurrentTrackData() {
        Mockito.when(mMtpPlayer.getCurrentTrackData()).thenReturn(mTrackInfo);
        assertEquals(mTrackInfo, mMtpServiceManager.getCurrentTrackData());
    }

    /**
     * @brief Method for testing getMtpDeviceStatus method.
     */
    @Test
    public void test_getMtpDeviceStatus() {
        Mockito.when(mMtpDeviceManager.getMtpDeviceStatus(Constants.SourceType.USB1 , "")).thenReturn(mMtpDeviceStatus);
        assertEquals(mMtpDeviceStatus, mMtpServiceManager.getMtpDeviceStatus(Constants.SourceType.USB1,""));
    }

    /**
     * @brief Method for testing searchMedia method.
     */
    @Test
    public void test_searchMedia() {
        Mockito.when(mMtpBrowse.searchMedia(" ")).thenReturn(1);
        assertEquals(1, mMtpServiceManager.searchMedia(" "));
    }

    /**
     * @brief Method for testing getPlayStatus method.
     */
    @Test
    public void test_getPlayStatus() {
        Mockito.when(mMtpPlayer.getPlayStatus()).thenReturn(true);
        assertEquals(true, mMtpServiceManager.getPlayStatus());
    }

    /**
     * @brief Method for testing getConnectionStatus method.
     */
    @Test
    public void test_getConnectionStatus() {
        Mockito.when(mMtpDeviceManager.getConnectionStatus()).thenReturn(
                Constants.ConnectionStatus.CONNECTED);
        assertEquals(Constants.ConnectionStatus.CONNECTED, mMtpServiceManager.getConnectionStatus());
    }

    /**
     * @brief Method for testing getCurrentAlbumArt method.
     */
    @Test
    public void test_getCurrentAlbumArt() {
        Mockito.when(mMtpPlayer.readAlbumArt()).thenReturn("Album art path");
        assertEquals("Album art path", mMtpServiceManager.getCurrentAlbumArt());
    }

    /**
     * @brief Method for testing getErrorStatus method.
     */
    @Test
    public void test_getErrorStatus() {
        Mockito.when(mMtpPlayer.getErrorStatus()).thenReturn(Constants.ErrorStatus.NO_ERROR);
        assertEquals(Constants.ErrorStatus.NO_ERROR, mMtpServiceManager.getErrorStatus());
    }

    /**
     * @brief Method for testing getSearchItemSize.
     */
    @Test
    public void test_getSearchItemSize() {
        Mockito.when(mMtpBrowse.getSearchItemSize("searchString", 1 )).thenReturn(1);
        assertEquals(1, mMtpServiceManager.getSearchItemSize("searchString", 1 ));
    }

    /**
     * @brief Method for testing mtpDeviceConnectionStatus method.
     */
    @Test
    public void test_mtpDeviceConnectionStatus() {
        MtpServiceManager mtpServiceManager = Mockito.spy(mMtpServiceManager);
        mtpServiceManager.mtpDeviceConnectionStatus(true);
        Mockito.verify(mtpServiceManager , Mockito.atLeastOnce()).mtpDeviceConnectionStatus(true);
    }

    /**
     * @brief Method for testing usbSourceChanged method.
     */
    @Test
    public void test_usbSourceChanged() {
        MtpServiceManager mtpServiceManager = Mockito.spy(mMtpServiceManager);
        mtpServiceManager.usbSourceChanged(0,"12");
        Mockito.verify(mtpServiceManager , Mockito.atLeastOnce()).usbSourceChanged(0,"12");
    }

    /**
     * @brief Method for testing getAbcIndexTable method.
     */
    @Test
    public void test_getAbcIndexTable() {
       Assert.assertNotNull(mMtpServiceManager.getAbcIndexTable());
    }

    /**
     * @brief Method for testing getCurrentTrackListSize method.
     */
    @Test
    public void test_getCurrentTrackListSize() {
        Assert.assertNotEquals(-1 , mMtpServiceManager.getCurrentTrackListSize());
    }

    /**
     * @brief Method for testing getCurrentTrackListSize method.
     */
    @Test
    public void test_getCurrentTrackListItems() {
        MtpServiceManager mtpServiceManager = Mockito.spy(mMtpServiceManager);
        mtpServiceManager.getCurrentTrackListItems(0,5);
        Mockito.verify(mtpServiceManager , Mockito.atLeastOnce()).getCurrentTrackListItems(0,5);
    }

    /**
     * @brief Method for testing getCurrentTrackListSize method.
     */
    @Test
    public void test_getSearchCharacterCandidates() {
        MtpServiceManager mtpServiceManager = Mockito.spy(mMtpServiceManager);
        mtpServiceManager.getSearchCharacterCandidates();
        Mockito.verify(mtpServiceManager , Mockito.atLeastOnce()).getSearchCharacterCandidates();
    }

    /**
     * @brief Method for testing isCurrentPlayingList method.
     */
    @Test
    public void test_isCurrentPlayingList() {
        Assert.assertNotEquals(-1 , mMtpServiceManager.isCurrentPlayingList(mBrowseContext));
    }

    /**
     * @brief Method to test setUsbPortList.
     */
    @Test
    public void test_setUsbPortList() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        List<String> usbPortList = new ArrayList<>();
        usbPortList.add("usb1");
        mMtpServiceManager.setUsbPortList(usbPortList, 2);
    }

    /**
     * @brief Method for testing getFolderListSize.
     */
    @Test
    public void test_getFolderListSize() {
        Assert.assertNotEquals(-1 , mMtpServiceManager.getFolderListSize(mBrowseContext));
    }

    /**
     * @brief Method for testing initMediaCmsConnectionManager.
     */
    @Test
    public void test_initMediaCmsConnectionManager() {
        mMtpServiceManager.initMediaCmsConnectionManager();
    }

    /**
     * @brief Method for testing getFolderItems.
     */
    @Test
    public void test_getFolderItems() {
        mMtpServiceManager.getFolderItems(mBrowseFilter);
    }

    /**
     * @brief Method for testing onDestroy method.
     */
    @Test
    public void test_onDestroy() {
        mMtpServiceManager.onDestroy();
        Mockito.verify(mMtpBrowse).deInitBrowserService();
        Mockito.verify(mMtpDeviceManager).deInitDeviceService();
        Mockito.verify(mMediaInterface).unRegisterMediaService();
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mMtpServiceManager = null;
    }

    /**
     * @brief Method for reflection of private final variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateFinalField(String declarable)
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mMtpServiceManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.set(field, field.getModifiers() & ~Modifier.FINAL);
        return field;
    }
}