/**
 * @file      MtpServiceNotificationTest.java
 * @brief     This file contains the Junit test cases for MtpServiceNotification class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praveen P G
 */
package com.mitsubishielectric.ahu.appservice.mtpservice;


import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.powermock.api.mockito.PowerMockito.mock;

/** 
 * @brief Class contains the JUnit test cases for MtpServiceNotification class.
 * All the test cases for methods in the MtpServiceNotification is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class MtpServiceNotificationTest {

    /**
     * Variable store mock object of MtpServiceNotification
     */
    MtpServiceNotification mMtpServiceNotification;

    /**
     * Variable store mock object of Handler
     */
    @Mock
    Handler mHandler;

    /**
     * Variable store mock object of TrackInfo
     */
    @Mock
    TrackInfo mTrackInfo;

    /**
     * Variable store mock object of DeviceConnectionInfo
     */
    @Mock
    DeviceConnectionInfo mDeviceConnectionInfo;

    /**
     * Variable store mock object of DeviceConnectionInfo
     */
    @Mock
    MediaMetaData mMediaMetadata;

    /**
     * @brief Method to initialize mock
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        mMtpServiceNotification = new MtpServiceNotification(mHandler);
    }

    /**
     * Method for testing notifySeekChange.
     */
    @Test
    public void test_notifySeekChange() {
        int elapsedTime = 0;
        int totalDuration = 0;
        mMtpServiceNotification.notifySeekChange(elapsedTime, totalDuration);
    }

    /**
     * Method for testing notifyPlayStatus.
     */
    @Test
    public void test_notifyPlayStatus() {
        int playStatus = Constants.PlayStatus.STOP;
        mMtpServiceNotification.notifyPlayStatus(playStatus);
    }

    /**
     * Method for testing notifyError.
     */
    @Test
    public void test_notifyError() {
        int errorType = Constants.ErrorStatus.UNKNOWN;
        mMtpServiceNotification.notifyError(errorType);
    }

    /**
     * Method for testing notifyDbError.
     */
    @Test
    public void test_notifyDbError(){
        mMtpServiceNotification.notifyDbError();
    }

    /**
     * Method for testing notifyShuffleStatus.
     */
    @Test
    public void test_notifyShuffleStatus() {
        int shuffleStatus = Constants.ShuffleStatus.SHUFFLE_OFF;
        mMtpServiceNotification.notifyShuffleStatus(shuffleStatus);
    }

    /**
     * Method for testing notifyRepeatStatus.
     */
    @Test
    public void test_notifyRepeatStatus() {
        int repeatStatus = Constants.RepeatStatus.REPEAT_OFF;
        mMtpServiceNotification.notifyRepeatStatus(repeatStatus);
    }

    /**
     * Method for testing notifyIndexingStatus.
     */
    @Test
    public void test_notifyIndexingStatus() {
        MediaIndexingStatus indexingStatus = new MediaIndexingStatus(Constants.DEFAULT_INT_VALUE_ONE,
                Constants.DEFAULT_INT_VALUE_ONE);
        mMtpServiceNotification.notifyIndexingStatus(indexingStatus);
    }

    /**
     * Method for testing notifyTrackChange.
     */
    @Test
    public void test_notifyTrackChange() {
        Message message = mHandler.obtainMessage(MtpServiceConstants.MtpAidlTags.NOTIFY_TRACK_CHANGE, mTrackInfo);
        Mockito.when(mTrackInfo.getMediaMetaData()).thenReturn(mMediaMetadata);
        mMtpServiceNotification.notifyTrackChange(mTrackInfo);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(message);
        mMtpServiceNotification.notifyTrackChange(null);
    }

    /**
     * Method for testing notifyCategoryListItems.
     */
    @Test
    public void test_notifyCategoryListItems(){
        List<BrowseItem> browseItemList = new ArrayList<>();
        BrowseList browseItems = new BrowseList(Constants.BrowseListType.BROWSE_ORDER_SORTED,
                Constants.BrowseCategory.BROWSE_DEFAULT, browseItemList);
        Message message = mHandler.obtainMessage(
                MtpServiceConstants.MtpAidlTags.NOTIFY_CATEGORY_LIST_ITEMS, browseItems);
        mMtpServiceNotification.notifyCategoryListItems(browseItems);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(message);
    }

    /**
     * Method for testing notifyFolderListItems.
     */
    @Test
    public void test_notifyFolderListItems() {
        List<BrowseItem> browseItemList =new ArrayList<>();
        BrowseList browseItems = new BrowseList(Constants.BrowseListType.BROWSE_ORDER_SORTED,
                Constants.BrowseCategory.BROWSE_DEFAULT, browseItemList);
        Message message = mHandler.obtainMessage(
                MtpServiceConstants.MtpAidlTags.NOTIFY_FOLDER_LIST_ITEMS, browseItems);
        mMtpServiceNotification.notifyFolderListItems(browseItems);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(message);
    }

    /**
     * Method for testing notifyBrowseCategoryListSize.
     */
    @Test
    public void test_notifyBrowseCategoryListSize() {
        Message message = mHandler.obtainMessage(
                MtpServiceConstants.MtpAidlTags.NOTIFY_BROWSE_LIST_SIZE, 5);
        mMtpServiceNotification.notifyBrowseCategoryListSize(5);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(message);
    }

    /**
     * Method for testing notifyCharacterCandicates.
     */
    @Test
    public void test_notifyCharacterCandicates() {
        Message message = mHandler.obtainMessage(
                MtpServiceConstants.MtpAidlTags.NOTIFY_CHARACTER_CANDIDATES, "a");
        mMtpServiceNotification.notifyCharacterCandicates("a");
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(message);
    }

    /**
     * Method for testing notifyCurrentPlayListChanged().
     */
    @Test
    public void test_notifyCurrentPlayListChanged() {
        Message message = mHandler.obtainMessage(
                MtpServiceConstants.MtpAidlTags.AIDL_NOTIFY_CURRENT_PLAYLIST_CHANGED);
        mMtpServiceNotification.notifyCurrentPlayListChanged();
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(message);
    }

    /**
     * Method for testing notifyCurrentTrackListItems.
     */
    @Test
    public void test_notifyCurrentTrackListItems() {
        List<BrowseItem> browseItemList =new ArrayList<>();
        BrowseList browseItems = new BrowseList(Constants.BrowseListType.BROWSE_ORDER_SORTED,
                Constants.BrowseCategory.BROWSE_DEFAULT, browseItemList);
        Message message = mHandler.obtainMessage(
                MtpServiceConstants.MtpAidlTags.NOTIFY_CURRENT_PLAY_LIST, browseItemList);
        mMtpServiceNotification.notifyCurrentTrackListItems(browseItems);
        Mockito.verify(mHandler, Mockito.atLeastOnce()).sendMessage(message);
    }

    /**
     * Method for testing notifyMtpDeviceConnection.
     */
    @Test
    public void test_notifyMtpDeviceConnection() {
        mMtpServiceNotification.notifyMtpDeviceConnection(mDeviceConnectionInfo);
    }
}