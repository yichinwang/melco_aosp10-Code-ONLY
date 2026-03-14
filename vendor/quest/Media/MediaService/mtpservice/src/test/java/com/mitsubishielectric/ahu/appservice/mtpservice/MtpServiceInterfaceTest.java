/**
 * @file      MtpServiceInterfaceTest.java
 * @brief     This file contains the Junit test cases for MtpServiceInterface class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Resmi T M
 */

package com.mitsubishielectric.ahu.appservice.mtpservice;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.MtpDeviceStatus;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Class contains the JUnit test cases for MtpServiceInterface class.
 * All the test cases for methods in the MtpServiceInterface is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
public class MtpServiceInterfaceTest {

    /**
     * Member variable for keeping the instance of MtpServiceInterface.
     */
    private MtpServiceInterface mMtpServiceInterface;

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
     * Member variable for keeping the instance of MtpServiceManager.
     */
    private MtpServiceManager mMtpServiceManager;

    /**
     * Member variable for keeping the instance of MtpDeviceStatus.
     */
    @Mock
    MtpDeviceStatus mMtpDeviceStatus;

    /**
     * Member variable for keeping the instance of SeekInfo.
     */
    @Mock
    private SeekInfo mSeekInfo;

    /**
     * Member variable for keeping the instance of TrackInfo.
     */
    @Mock
    private TrackInfo mTrackInfo;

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
        mMtpServiceInterface = new MtpServiceInterface();
        mMtpServiceManager = mock(MtpServiceManager.class);
        setReflectPrivateFinalField("mMtpServiceManager").set(mMtpServiceInterface,mMtpServiceManager);
    }

    /**
     * @brief Method for testing getCategoryListSize.
     */
    @Test
    public void test_getCategoryListSize() {
        assertNotNull(mMtpServiceInterface.getCategoryListSize(mBrowseContext));
        Mockito.verify(mMtpServiceManager, Mockito.atLeastOnce()).getCategoryListSize(mBrowseContext);
    }

    /**
     * @brief Method for testing test_getCategoryListItems.
     */
    @Test
    public void test_getCategoryListItems() {
        mMtpServiceInterface.getCategoryListItems(mBrowseFilter);
        Mockito.verify(mMtpServiceManager, Mockito.atLeastOnce()).getCategoryListItems(mBrowseFilter);
    }

    /**
     * @brief Method for testing getFolderListSize.
     */
    @Test
    public void test_getFolderListSize() {
        mMtpServiceInterface.getFolderListSize(mBrowseContext);
        Mockito.verify(mMtpServiceManager, Mockito.atLeastOnce()).getFolderListSize(mBrowseContext);
    }

    /**
     * @brief Method for testing getFolderItems.
     */
    @Test
    public void test_getFolderItems() {
        mMtpServiceInterface.getFolderItems(mBrowseFilter);
        Mockito.verify(mMtpServiceManager, Mockito.atLeastOnce()).getFolderItems(mBrowseFilter);
    }


    /**
     * @brief Method for testing test_getCategoryListItems.
     */
    @Test
    public void test_mtpDeviceConnectionStatus() {
        mMtpServiceInterface.mtpDeviceConnectionStatus(true);
        Mockito.verify(mMtpServiceManager, Mockito.atLeastOnce()).mtpDeviceConnectionStatus(true);
    }

    /**
     * @brief Method for testing usbSourceChanged.
     */
    @Test
    public void test_usbSourceChanged() throws RemoteException {
        mMtpServiceInterface.usbSourceChanged(0,"12");
        Mockito.verify(mMtpServiceManager, Mockito.atLeastOnce()).usbSourceChanged(0,"12");
    }

    /**
     * @brief Method for testing setUsbPortList.
     */
    @Test
    public void test_setUsbPortList() throws RemoteException {
        List<String> usbPortList =new ArrayList<>();
        usbPortList.add("234");
        usbPortList.add("254");
        mMtpServiceInterface.setUsbPortList(usbPortList,0);
        Mockito.verify(mMtpServiceManager, Mockito.atLeastOnce()).setUsbPortList(usbPortList,0);
    }




    /**
     * @brief Method for testing playUsingContext.
     */
    @Test
    public void test_playUsingContext() {
        mMtpServiceInterface.playUsingContext(mBrowseContext);
        Mockito.verify(mMtpServiceManager, Mockito.atLeastOnce()).playUsingContext(mBrowseContext);
    }

    /**
     * @brief Method for testing play method.
     */
    @Test
    public void test_play() {
        mMtpServiceInterface.play();
        Mockito.verify(mMtpServiceManager, Mockito.atLeastOnce()).play();
    }

    /**
     * @brief Method for testing pause method.
     */
    @Test
    public void test_pause() {
        mMtpServiceInterface.pause(false);
        Mockito.verify(mMtpServiceManager, Mockito.atLeastOnce()).pause(false);
    }

    /**
     * @brief Method for testing skip method.
     */
    @Test
    public void test_skip() {
        mMtpServiceInterface.skip(Constants.SkipDirection.NEXT);
        Mockito.verify(mMtpServiceManager, Mockito.atLeastOnce()).skip(Constants.SkipDirection.NEXT);
    }

    /**
     * @brief Method for testing seek method.
     */
    @Test
    public void test_seek() {
        mMtpServiceInterface.seek(mSeekInfo);
        Mockito.verify(mMtpServiceManager, Mockito.atLeastOnce()).seek(mSeekInfo);
    }

    /**
     * @brief Method for testing setShuffleStatus method.
     */
    @Test
    public void test_setShuffleStatus() {
        mMtpServiceInterface.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
        Mockito.verify(mMtpServiceManager, Mockito.atLeastOnce()).setShuffleStatus(
                Constants.ShuffleStatus.SHUFFLE_OFF);
    }

    /**
     * @brief Method for testing getShuffleStatus method.
     */
    @Test
    public void test_getShuffleStatus() {
        Mockito.when(mMtpServiceManager.getShuffleStatus()).thenReturn(Constants.ShuffleStatus.SHUFFLE_ON);
        assertEquals(Constants.ShuffleStatus.SHUFFLE_ON, mMtpServiceInterface.getShuffleStatus());
    }

    /**
     * @brief Method for testing setRepeatStatus method.
     */
    @Test
    public void test_setRepeatStatus() {
        mMtpServiceInterface.setRepeatStatus(Constants.RepeatStatus.REPEAT_ALL);
        Mockito.verify(mMtpServiceManager, Mockito.atLeastOnce()).setRepeatStatus(
                Constants.RepeatStatus.REPEAT_ALL);
    }

    /**
     * @brief Method for testing getRepeatStatus method.
     */
    @Test
    public void test_getRepeatStatus() {
        Mockito.when(mMtpServiceManager.getRepeatStatus()).thenReturn(Constants.RepeatStatus.REPEAT_ALL);
        assertEquals(Constants.RepeatStatus.REPEAT_ALL, mMtpServiceInterface.getRepeatStatus());
    }

    /**
     * @brief Method for testing jumpToPosition method.
     */
    @Test
    public void test_jumpToPosition() {
        mMtpServiceInterface.jumpToPosition(100);
        Mockito.verify(mMtpServiceManager, Mockito.atLeastOnce()).jumpToPosition(100);
    }

    /**
     * @brief Method for testing jumpToPosition method.
     */
    @Test
    public void test_getCurrentTrackInfo() {
        Mockito.when(mMtpServiceManager.getCurrentTrackData()).thenReturn(mTrackInfo);
        assertEquals(mTrackInfo,mMtpServiceInterface.getCurrentTrackInfo());
    }

    /**
     * @brief Method for testing getMtpDeviceStatus method.
     */
    @Test
    public void test_getMtpDeviceStatus() {
        Mockito.when(mMtpServiceManager.getMtpDeviceStatus(Constants.SourceType.USB1, "")).thenReturn(mMtpDeviceStatus);
        assertEquals(mMtpDeviceStatus, mMtpServiceInterface.getMtpDeviceStatus(Constants.SourceType.USB1, ""));
    }

    /**
     * @brief Method for testing searchMedia method.
     */
    @Test
    public void test_searchMedia() {
        Mockito.when(mMtpServiceManager.searchMedia(" ")).thenReturn(1);
        assertEquals(1, mMtpServiceInterface.searchMedia(" "));
    }

    /**
     * @brief Method for testing getPlayStatus method.
     */
    @Test
    public void test_getPlayStatus() {
        Mockito.when(mMtpServiceManager.getPlayStatus()).thenReturn(true);
        assertEquals(true, mMtpServiceInterface.getPlayStatus());
    }

    /**
     * @brief Method for testing getConnectionStatus method.
     */
    @Test
    public void test_getConnectionStatus() {
        Mockito.when(mMtpServiceManager.getConnectionStatus()).thenReturn(
                Constants.ConnectionStatus.CONNECTED);
        assertEquals(Constants.ConnectionStatus.CONNECTED, mMtpServiceInterface.getConnectionStatus());
    }

    /**
     * @brief Method for testing getCurrentAlbumArt method.
     */
    @Test
    public void test_getCurrentAlbumArt() {
        Mockito.when(mMtpServiceManager.getCurrentAlbumArt()).thenReturn("Album art path");
        assertEquals("Album art path", mMtpServiceInterface.getCurrentAlbumArt());
    }

    /**
     * @brief Method for testing getErrorStatus method.
     */
    @Test
    public void test_getErrorStatus() {
        Mockito.when(mMtpServiceManager.getErrorStatus()).thenReturn(Constants.ErrorStatus.NO_ERROR);
        assertEquals(Constants.ErrorStatus.NO_ERROR, mMtpServiceInterface.getErrorStatus());
    }

    /**
     * @brief Method for testing getSearchItemSize method.
     */
    @Test
    public void test_getSearchItemSize() {
        Mockito.when(mMtpServiceManager.getSearchItemSize("searchString",1)).thenReturn(1);
        assertEquals(0, mMtpServiceInterface.getSearchItemSize("a",1));
    }

    /**
     * @brief Method for testing getCurrentTrackListSize method.
     */
    @Test
    public void test_getCurrentTrackListSize()  {
        Mockito.when(mMtpServiceManager.getCurrentTrackListSize()).thenReturn(0);
        try {
            assertEquals(0, mMtpServiceInterface.getCurrentTrackListSize());
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method for testing getSearchCharacterCandidates method.
     */
    @Test
    public void test_getSearchCharacterCandidates()  {
        Mockito.when(mMtpServiceManager.getSearchCharacterCandidates()).thenReturn("a");
        try {
            assertEquals("a", mMtpServiceInterface.getSearchCharacterCandidates());
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method for testing isCurrentPlayingList method.
     */
    @Test
    public void test_isCurrentPlayingList()  {
        Mockito.when(mMtpServiceManager.isCurrentPlayingList(mBrowseContext)).thenReturn(true);
        try {
            assertEquals(true, mMtpServiceInterface.isCurrentPlayingList(mBrowseContext));
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method for testing getAbcIndexTable() method.
     */
    @Test
    public void test_getAbcIndexTable() {
        List<AbcSectionIndex> usbPortList =new ArrayList<>();
        Mockito.when(mMtpServiceManager.getAbcIndexTable()).thenReturn(usbPortList);
        try {
            assertEquals(usbPortList, mMtpServiceInterface.getAbcIndexTable());
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method for testing getCurrentTrackListItems method.
     */
    @Test
    public void test_getCurrentTrackListItems()  {
        try {
            mMtpServiceInterface.getCurrentTrackListItems(0,5);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        Mockito.verify(mMtpServiceManager, Mockito.atLeastOnce()).getCurrentTrackListItems(0,5);
    }

    /**
     * @brief Method for reflection of private final variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateFinalField(String declarable)
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mMtpServiceInterface.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.set(field, field.getModifiers() & ~Modifier.FINAL);
        return field;
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mMtpServiceInterface = null;
    }
}