/**
 * @file      MtpServiceClientTest.java
 * @brief     This file contains the Junit test cases for MtpServiceClient class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Resmi T M
 */

package com.mitsubishielectric.ahu.appservice.mtpservice.mtpbrowserclient;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.HandlerThread;
import android.os.Message;
import android.support.v4.media.MediaBrowserCompat;
import android.support.v4.media.MediaDescriptionCompat;
import android.support.v4.media.MediaMetadataCompat;
import android.support.v4.media.session.MediaControllerCompat;
import android.support.v4.media.session.MediaSessionCompat;
import android.support.v4.media.session.PlaybackStateCompat;

import com.mitsubishielectric.ahu.appservice.mtpservice.IMtpServiceNotification;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import junit.framework.Assert;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;

import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.ALL_RESPONSE_RECEIVED;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.CHAR_SEARCH_KEY;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.DEFUALT_ENTRY_FIRST_SUBSCRIPTION;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.DEFUALT_ENTRY_FOR_SUBSCRIPTN;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.PARENT_ID_ARTISTS;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.PARENT_ID_SONGS;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.SEARCH_QUERY_ARTISTS;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.SUBSCRIBE_PARENT_ID_KEY;
import static junit.framework.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.when;


/**
 * @brief Class contains the JUnit test cases for MtpServiceClient class.
 *        All the test cases for methods in the MtpServiceClient is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, PlaybackStateCompat.class, MediaBrowserCompat.class,
        MediaSessionCompat.Token.class,
        MediaControllerCompat.class, MediaMetadataCompat.class, MediaDescriptionCompat.class})

public class MtpServiceClientTest {

    /**
     * Member variable for keeping the instance of MtpServiceClient
     */
    private MtpServiceClient mMtpServiceClient;

    /**
     * Member variable for keeping the mock object of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Member variable for keeping the mock object of Context.
     */
    @Mock
    private MediaControllerCompat mMediaControllerCompat;

    /**
     * Member variable for keeping the mock object of IMtpServiceNotification.
     */
    @Mock
    IMtpServiceNotification mIMtpServiceNotification;

    /**
     * Member variable for keeping the mock object of SeekInfo.
     */
    @Mock
    private SeekInfo mSeekInfo;
    /**
     * Member variable for keeping the mock object of SeekInfo.
     */
//    @Mock
//    private MediaBrowserCompat mMediaBrowserCompatkInfo;

    /**
     * Member variable for keeping the instance of MtpMediaControllerCallback.
     */
    @Mock
    private MtpMediaControllerCallback mMediaControllerCompatCallback;

    /**
     * Member variable for keeping the instance of ConnectionCallback.
     */
    MediaBrowserCompat.ConnectionCallback mConnectionCallbacks;

    /**
     * Variable to keep MediaControllerCompat.TransportControls object
     */
    @Mock
    private MediaControllerCompat.TransportControls mMediaTransportControls;

    /**
     * Member variable for keeping the instance of MediaMetadataCompat.
     */
    private MediaMetadataCompat mMediaMetadata;

    /**
     * Member variable for keeping the instance of MtpServiceNotification
     */
    @Mock
    private IMtpServiceNotification mMtpServiceNotification;

    /**
     * Member variable for keeping  MediaMetadataCompat media item list.
     */
    private List<MediaBrowserCompat.MediaItem> mMediaItemList;

    /**
     * Member variable for keeping the status of mtp indexing status.
     */
    private boolean mMtpIndexingCompletedNotified;

    /**
     * Member variable for keeping  MediaMetadataCompat media item list.
     */
    List<MediaBrowserCompat.MediaItem> mtpSongList;

    /**
     * Member variable for keeping  MediaMetadataCompat media item list.
     */
    List<MediaBrowserCompat.MediaItem> mCurrentPlayList;

    /**
     * List for keeping current browse list
     */
    private List<MediaBrowserCompat.MediaItem> mCurrentBrowseList;

    /**
     * Member variable for storing size of current browse category list
     */
    private int mBrowseCategoryListSize;

    /**
     * Number of responses expected from stack before list size notified.
     */
    private int mNumberOfRespExpected;

    /**
     * Number of responses received from stack before list size notified.
     */
    private int mNumberOfRespReceived;

    /**
     * Variable to store MTP media item id
     */
    private String mBrowseParentId;

    /**
     * Hashtable to keep expected response data from stack.
     */
    private Hashtable<String, Integer> mExpectedRespTable;

    /**
     * Variable store mock object of mBrowseContext
     */
    @Mock
    BrowseFilter mBrowseFilter;


    /**
     * Member variable for keeping the instance of BrowseContext.
     */
    @Mock
    private BrowseContext mBrowseContext;

    /**
     * Member variable for keeping the mock instance of MediaBrowserCompat.
     */
    @Mock
    private MediaBrowserCompat mMediaBrowserCompat;

    @Mock
    private HandlerThread mSearchHandlerThread;

    /**
     * Member variable for keeping the instance of Handler Thread for sending Custom command.
     */
    @Mock
    private HandlerThread mItemsQueryHandlerThread;

    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(MediaSessionCompat.Token.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mMtpServiceClient = MtpServiceClient.getInstance();
        Whitebox.setInternalState(mMtpServiceClient, "mMediaControllerCompatCallback",
                mMediaControllerCompatCallback);
        Whitebox.setInternalState(mMtpServiceClient, "mContext", mContext);
        MediaControllerCompat.TransportControls mMediaTransportControls
                = mock(MediaControllerCompat.TransportControls.class);
        setPrivateField(mMediaTransportControls, "mMediaTransportControls");
        Whitebox.setInternalState(mMtpServiceClient,"mMediaControllerCompat", mMediaControllerCompat);
        Whitebox.setInternalState(mMtpServiceClient,"mMediaBrowserCompat", mMediaBrowserCompat);
        Whitebox.setInternalState(mMtpServiceClient,"mMediaTransportControls", mMediaTransportControls);
        List<PortDeviceDetailsOfMtp> mPortDeviceDetails = new ArrayList<>();
        PortDeviceDetailsOfMtp portDeviceDetailsOfMtp = mock(PortDeviceDetailsOfMtp.class);
        when(portDeviceDetailsOfMtp.getSourceType()).thenReturn(1);
        when(portDeviceDetailsOfMtp.getDeviceId()).thenReturn("AA:FF:CC:11");
        when(portDeviceDetailsOfMtp.getPortNumber()).thenReturn("1");
        when(portDeviceDetailsOfMtp.isScanCompleted()).thenReturn(true);
        mPortDeviceDetails.add(portDeviceDetailsOfMtp);
        setPrivateField(mPortDeviceDetails, "mPortDeviceDetails");
        setPrivateField(1, "mMtpSourceType");
        mtpSongList = new ArrayList<>();
        MediaBrowserCompat.MediaItem mediaItem = mock(MediaBrowserCompat.MediaItem.class);
        mtpSongList.add(mediaItem);
        MediaDescriptionCompat mediaDescriptionCompat = mock(MediaDescriptionCompat.class);
        when(mediaItem.getDescription()).thenReturn(mediaDescriptionCompat);
        when(mediaDescriptionCompat.getTitle()).thenReturn("sss");
        setReflectPrivateField("mMtpSongList").set(mMtpServiceClient, mtpSongList);
        setReflectPrivateMethod("startMtpPlaybackFromSongList").invoke(mMtpServiceClient);
        when(mediaItem.isPlayable()).thenReturn(true);
        setPrivateField(mtpSongList, "mCurrentPlayList");
        PlaybackStateCompat playbackStateCompat = mock(PlaybackStateCompat.class);
        when(mMediaControllerCompat.getPlaybackState()).thenReturn(playbackStateCompat);
        when(playbackStateCompat.getState()).thenReturn(3);
        when(mContext.getFilesDir())
                .thenReturn(new File("tet"));
        mConnectionCallbacks = Whitebox.getInternalState(mMtpServiceClient, "mConnectionCallbacks");
        mExpectedRespTable = Whitebox.getInternalState(mMtpServiceClient, "mExpectedRespTable");
        mBrowseCategoryListSize = Whitebox.getInternalState(mMtpServiceClient, "mBrowseCategoryListSize");
        mNumberOfRespExpected = Whitebox.getInternalState(mMtpServiceClient, "mNumberOfRespExpected");
        mNumberOfRespReceived = Whitebox.getInternalState(mMtpServiceClient, "mNumberOfRespReceived");
    }

    /**
     * @brief Method which initialize mocks
     */
    @Test
    public void test_connectToMtpMediaBrowserService() {
        mMtpServiceClient.connectToMtpMediaBrowserService(mContext);
        Whitebox.setInternalState(mMtpServiceClient, "mMediaBrowserCompat", (Object) null);
        mMtpServiceClient.connectToMtpMediaBrowserService(mContext);
    }

    /**
     * @brief Method to test getInstance.
     */
    @Test
    public void test_getInstance() {
        MtpServiceClient.getInstance();
    }

    /**
     * @brief Method to test initMtpServiceNotification.
     */
    @Test
    public void test_initMtpServiceNotification() {
        mMtpServiceClient.initMtpServiceNotification(mIMtpServiceNotification);
    }

    /**
     * @brief Method to test getMediaBrowserServiceConnectionCallbacks.
     */
    @Test
    public void test_getMediaBrowserServiceConnectionCallbacks() {
        mMtpServiceClient.getMediaBrowserServiceConnectionCallbacks();
    }

    /**
     * @brief Method to test unRegisterMediaService.
     */
    @Test
    public void test_unRegisterMediaService() {
        mMtpServiceClient.unRegisterMediaService();
    }

    /**
     * @brief Method to test setupMediaController.
     */
    @Test(expected = NullPointerException.class)
    public void test_setupMediaController() throws Exception {
        setPrivateField(mMediaBrowserCompat,"mMediaBrowserCompat");
        when(mMediaBrowserCompat.getSessionToken())
                .thenReturn(mock(MediaSessionCompat.Token.class));
        mMtpServiceClient.setupMediaController();
    }

    /**
     * @brief Method to test play.
     */
    @Test
    public void test_play() {
        Whitebox.setInternalState(mMtpServiceClient,"mResumePlaybackCommandSent", true);
        when(mMediaControllerCompat.getPlaybackState().getState()).thenReturn(4);
        mMtpServiceClient.play();
    }

    /**
     * @brief Method to test playUsingContext.
     */
    @Test
    public void test_playUsingContext() {
        mMtpServiceClient.playUsingContext(mBrowseContext);
        when(mBrowseContext.getItemId()).thenReturn("1");
        mMtpServiceClient.playUsingContext(mBrowseContext);
        Whitebox.setInternalState(mMtpServiceClient,"mBrowseParentId", (Object[]) null);
        mMtpServiceClient.playUsingContext(mBrowseContext);

    }

    /**
     * @brief Method to test playFromMediaId.
     */
    @Test
    public void test_playFromMediaId() {
        mMtpServiceClient.playFromMediaId("1", true);
    }

    /**
     * @brief Method to test pause.
     */
    @Test
    public void test_pause() {
        mMtpServiceClient.pause(false);
        mMtpServiceClient.pause(true);
    }

    /**
     * @brief Method to test skip.
     */
    @Test
    public void test_skip() {
        mMtpServiceClient.skip(Constants.SkipDirection.NEXT);
        mMtpServiceClient.skip(Constants.SkipDirection.PREV);
        mMtpServiceClient.skip(Constants.SkipDirection.FORWARD);
    }

    /**
     * @brief Method to test seek.
     */
    @Test
    public void test_seek() {
        mMtpServiceClient.seek(mSeekInfo);
        mMtpServiceClient.seek(null);
        when(mSeekInfo.getSeekStatus()).thenReturn(1);
        when(mSeekInfo.getSeekDirection()).thenReturn(4);
        mMtpServiceClient.seek(mSeekInfo);
        mMtpServiceClient.seek(null);
        when(mSeekInfo.getSeekStatus()).thenReturn(1);
        when(mSeekInfo.getSeekDirection()).thenReturn(3);
        mMtpServiceClient.seek(mSeekInfo);
        when(mSeekInfo.getSeekStatus()).thenReturn(3);
        mMtpServiceClient.seek(mSeekInfo);
    }

    /**
     * @brief Method to test setShuffleStatus.
     */
    @Test
    public void test_setShuffleStatus() {
        Whitebox.setInternalState(mMtpServiceClient,"mMtpIndexingCompletedNotified",true);
        mMtpServiceClient.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_ON);
    }

    /**
     * @brief Method to test setRepeatStatus.
     */
    @Test
    public void test_setRepeatStatus() {
        Whitebox.setInternalState(mMtpServiceClient,"mMtpIndexingCompletedNotified", true);
        mMtpServiceClient.setRepeatStatus(Constants.RepeatStatus.REPEAT_ALL);
    }

    /**
     * @brief Method to test getShuffleStatus.
     */
    @Test
    public void test_getShuffleStatus() {
        mMtpServiceClient.getShuffleStatus();
    }

    /**
     * @brief Method to test getRepeatStatus.
     */
    @Test
    public void test_getRepeatStatus() {
        mMtpServiceClient.getRepeatStatus();
    }

    /**
     * @brief Method to test getPlayStatus.
     */
    @Test
    public void test_getPlayStatus() {
        mMtpServiceClient.getPlayStatus();
    }

    /**
     * @brief Method to test jumpToPosition.
     */
    @Test
    public void test_jumpToPosition() {
        mMtpServiceClient.jumpToPosition(100);
    }

    /**
     * @brief Method to test getCategoryListItems.
     */
    @Test
    public void test_getCategoryListItems() {
        Whitebox.setInternalState(mMtpServiceClient, "mBrowseParentId", "PARENT_ID_ARTISTS");
        Whitebox.setInternalState(mMtpServiceClient, "mSearchQuery", SEARCH_QUERY_ARTISTS);
        when(mBrowseFilter.getBrowseContext()).thenReturn(mBrowseContext);
        when(mBrowseContext.getListType()).thenReturn(1);
        mMtpServiceClient.getCategoryListItems(mBrowseFilter);
        when(mBrowseContext.getListType()).thenReturn(2);
        mMtpServiceClient.getCategoryListItems(mBrowseFilter);
    }

    /**
     * @brief Method to test readAlbumArt.
     */
    @Test
    public void test_readAlbumArt() {
        mMtpServiceClient.readAlbumArt();
    }

    /**
     * @brief Method to test setMtpDeviceId.
     */
    @Test
    public void test_setMtpDeviceId() {
        mMtpServiceClient.setMtpDeviceId("1234");
    }

    /**
     * @brief Method to test startPlayBackSequence.
     */
    @Test
    public void test_startPlayBackSequence() {
        mMtpServiceClient.startPlayBackSequence();
        Whitebox.setInternalState(mMtpServiceClient,"mMediaBrowserCompat", (Object[]) null);
        mMtpServiceClient.startPlayBackSequence();
    }

    /**
     * @brief Method to test subscribeForSongsToStartMtpPlayBack.
     */
    @Test
    public void test_subscribeForSongsToStartMtpPlayBack() {
        mMtpServiceClient.subscribeForSongsToStartMtpPlayBack();
    }

    /**
     * @brief Method to test isSubscribedSongsToStartPlayback.
     */
    @Test
    public void test_isSubscribedSongsToStartPlayback() {
        mMtpServiceClient.isSubscribedSongsToStartPlayback();
    }

    /**
     * @brief Method to test setSubscribedSongsToStartPlayback.
     */
    @Test
    public void test_setSubscribedSongsToStartPlayback() {
        mMtpServiceClient.setSubscribedSongsToStartPlayback(true);
    }

    /**
     * @brief Method to test initMtpServiceNotification.
     */
    @Test
    public void test_startPlayBackUsingMediaId() {
        mMtpServiceClient.startPlayBackUsingMediaId("T1");
    }

    /**
     * @brief Method to test getMediaMetadata.
     */
    @Test
    public void test_getMediaMetadata() {
        mMtpServiceClient.getMediaMetadata();
    }

    /**
     * @brief Method to test setMediaMetadata.
     */
    @Test
    public void test_setMediaMetadata() {
        mMtpServiceClient.setMediaMetadata(mMediaMetadata);
    }

    /**
     * @brief Method to test getCurrentTrackData.
     */
    @Test
    public void test_getCurrentTrackData() {
        when(mMediaControllerCompatCallback.createMetadata(mMediaMetadata)).thenReturn(mock(MediaMetaData.class));
        mMtpServiceClient.getCurrentTrackData();

    }

    /**
     * @brief Method to test setMtpSongList.
     */
    @Test
    public void test_setMtpSongList() throws NoSuchFieldException, IllegalAccessException {
        List<MediaBrowserCompat.MediaItem> mtpSongListAssigned = new ArrayList<>();
        setReflectPrivateField("mMtpSongList").set(mMtpServiceClient, mtpSongListAssigned);
        mMtpServiceClient.setMtpSongList(mtpSongListAssigned);
        Whitebox.setInternalState(mMtpServiceClient,"mMtpSongList", (Object[]) null);
        mMtpServiceClient.setMtpSongList(mtpSongListAssigned);
        mtpSongListAssigned=null;
        mMtpServiceClient.setMtpSongList(mtpSongListAssigned);
        Whitebox.setInternalState(mMtpServiceClient,"mMtpServiceNotification", mock(IMtpServiceNotification.class) );
        mMtpServiceClient.setMtpSongList(mtpSongListAssigned);
        Whitebox.setInternalState(mMtpServiceClient,"mMtpServiceNotification", (Object[]) null);
        mMtpServiceClient.setMtpSongList(mtpSongListAssigned);
    }

    /**
     * @brief Method to test setMtpSongListSize.
     */
    @Test
    public void test_setMtpSongListSize() throws NoSuchFieldException, IllegalAccessException {
        mMtpServiceClient.setMtpSongListSize(10);
        mMtpServiceClient.setMtpSongListSize(1);
        Whitebox.setInternalState(mMtpServiceClient,"mMtpSongList", (Object[]) null);
        mMtpServiceClient.setMtpSongListSize(1);
    }

    /**
     * @brief Method for init MediaConnectionManager.
     */
    public void initMediaCmsConnectionManager() {
        mMtpServiceClient.initMediaCmsConnectionManager();
    }

    /**
     * @brief Method to test isScanningOfActiveSourceCompleted.
     */
    @Test
    public void test_isScanningOfActiveSourceCompleted() throws NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        PortDeviceDetailsOfMtp portDeviceDetailsOfMtp = new PortDeviceDetailsOfMtp();
        portDeviceDetailsOfMtp.setPortNumber("1");
        portDeviceDetailsOfMtp.setSourceType(1);
        portDeviceDetailsOfMtp.setScanCompleted(true);
        List<PortDeviceDetailsOfMtp> portDeviceDetails = new ArrayList<>();
        portDeviceDetails.add(portDeviceDetailsOfMtp);
        setReflectPrivateField("mPortDeviceDetails").set(mMtpServiceClient, portDeviceDetails);
        setReflectPrivateField("mMtpSourceType").set(mMtpServiceClient, 1);
        setReflectPrivateField("mMtpPortId").set(mMtpServiceClient, "1");
        Object requiredObj;
        String methodName = "isScanningOfActiveSourceCompleted";
        requiredObj = setReflectPrivateMethod(methodName).invoke(mMtpServiceClient);
        boolean retValue = (boolean) requiredObj;
        assertEquals(true, retValue);
    }

    @Test
    public void test_startMtpPlaybackFromSongList() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        List<MediaBrowserCompat.MediaItem> mtpSongList = new ArrayList<>();
        setReflectPrivateField("mMtpSongList").set(mMtpServiceClient, mtpSongList);
        setReflectPrivateMethod("startMtpPlaybackFromSongList").invoke(mMtpServiceClient);
    }

    /**
     * @brief Method to test setUsbPortList.
     */
    @Test
    public void test_setUsbPortList() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        List<String> usbPortList = new ArrayList<>();
        usbPortList.add("usb1");
        mMtpServiceClient.setUsbPortList(usbPortList, 2);
        mMtpServiceClient.setUsbPortList(usbPortList, 0);
        mMtpServiceClient.setUsbPortList(null, 0);
        mMtpServiceClient.setUsbPortList(usbPortList, 3);
    }

    /**
     * @brief Method to test sendCustomActionToGetShuffledPlayList.
     */
    @Test
    public void test_sendCustomActionToGetShuffledPlayList() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        mMtpServiceClient.sendCustomActionToGetShuffledPlayList();
    }

    /**
     * @brief Method to test skipToNextTrackOnFileReadingErrorTimeout.
     */
    @Test
    public void test_skipToNextTrackOnFileReadingErrorTimeout() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        mMtpServiceClient.skipToNextTrackOnFileReadingErrorTimeout();
    }

    /**
     * @brief Method to test startFileReadingErrorTimer.
     */
    @Test
    public void test_startFileReadingErrorTimer() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        mMtpServiceClient.startFileReadingErrorTimer();
    }

    /**
     * @brief Method to test getMtpDeviceStatus.
     */
    @Test
    public void test_getMtpDeviceStatus() throws Exception {
        List<PortDeviceDetailsOfMtp> mPortDeviceDetails = new ArrayList<>();
        PortDeviceDetailsOfMtp portDeviceDetailsOfMtp = mock(PortDeviceDetailsOfMtp.class);
        mPortDeviceDetails.add(portDeviceDetailsOfMtp);
        setPrivateField(mPortDeviceDetails, "mPortDeviceDetails");
        mMtpServiceClient.getMtpDeviceStatus(2 , "");
    }

    /**
     * @brief Method to test isCurrentPlayingList.
     */
    @Test
    public void test_isCurrentPlayingList() throws Exception {
        mMtpServiceClient.isCurrentPlayingList(mBrowseContext);
    }

    /**
     * @brief Method to test setMtpErrorStatus.
     */
    @Test
    public void test_setMtpErrorStatus()  {
        mMtpServiceClient.setMtpErrorStatus(1);
    }

    /**
     * @brief Method to test getFileNameWithoutExtension.
     */
    @Test
    public void test_getFileNameWithoutExtension() throws Exception {
        mMtpServiceClient.getFileNameWithoutExtension("sss.txt");
        mMtpServiceClient.getFileNameWithoutExtension(null);

    }

    /**
     * @brief Method to test setMtpDeviceIdForResumePlayback.
     */
    @Test
    public void test_setMtpDeviceIdForResumePlayback() throws Exception {
        mMtpServiceClient.setMtpDeviceIdForResumePlayback("AA:FF:CC:11", "2");
    }

    /**
     * @brief Method to test isResumePlaybackCommandSent.
     */
    @Test
    public void test_isResumePlaybackCommandSent() {
        mMtpServiceClient.isResumePlaybackCommandSent();
    }

    /**
     * @brief Method to test setResumePlaybackCommandSent.
     */
    @Test
    public void test_setResumePlaybackCommandSent() {
        mMtpServiceClient.setResumePlaybackCommandSent(true);
    }

    /**
     * @brief Method to test setResumePlaybackStatus.
     */
    @Test
    public void test_sendCustomActionForResumePlayBack() throws Exception {
        mMtpServiceClient.sendCustomActionForResumePlayBack();
    }

    /**
     * @brief Method to test setResumePlaybackStatus.
     */
    @Test
    public void test_setResumePlaybackStatus() throws Exception {
        mMtpServiceClient.setResumePlaybackStatus("1");
    }

    /**
     * @brief Method to test setPlayableItemFoundStatus.
     */
    @Test
    public void test_setPlayableItemFoundStatus() throws Exception {
        mMtpServiceClient.setPlayableItemFoundStatus("1");
    }

    /**
     * @brief Method to test Runnable FileReadingErrorTimeoutAction.
     */
    @Test
    public void test_mInitSourcesAction_run() {
        Runnable runnable = Whitebox.getInternalState(mMtpServiceClient,"mFileReadingErrorTimeoutAction");
        runnable.run();
    }

    /**
     * @brief Method to test notifyCurrentTrackList.
     */
    @Test
    public void test_notifyCurrentTrackList() throws Exception {
        List<MediaBrowserCompat.MediaItem> mtpSongList = new ArrayList<>();
        MediaBrowserCompat.MediaItem mediaItem = mock(MediaBrowserCompat.MediaItem.class);
        mtpSongList.add(mediaItem);
        MediaDescriptionCompat mediaDescriptionCompat = mock(MediaDescriptionCompat.class);
        when(mediaItem.getDescription()).thenReturn(mediaDescriptionCompat);
        when(mediaDescriptionCompat.getTitle()).thenReturn("sss");
        setReflectPrivateField("mMtpSongList").set(mMtpServiceClient, mtpSongList);
        setReflectPrivateMethod("startMtpPlaybackFromSongList").invoke(mMtpServiceClient);
        mMtpServiceClient.notifyCurrentTrackList("111", mtpSongList);
    }

    /**
     * @brief Method to test setSearchCandidates.
     */
    @Test
    public void test_setSearchCandidates() {
        mMtpServiceClient.setSearchCandidates("a");
        Whitebox.setInternalState(mMtpServiceClient,"mMtpServiceNotification", (Object[]) null);
        mMtpServiceClient.setSearchCandidates("");
    }

    /**
     * @brief Method to test getSearchCharacterCandidates.
     */
    @Test
    public void test_getSearchCharacterCandidates() {
        mMtpServiceClient.getSearchCharacterCandidates();
    }

    /**
     * @brief Method to test getCurrentTrackListItems.
     */
    @Test
    public void test_getCurrentTrackListItems() throws Exception {
        mMtpServiceClient.getCurrentTrackListItems(0, 1);
    }

    /**
     * @brief Method to test getCurrentTrackListSize.
     */
    @Test
    public void test_getCurrentTrackListSize() throws Exception {
        mMtpServiceClient.getCurrentTrackListSize();
    }

    /**
     * @brief Method to test isSearchIsOngoing.
     */
    @Test
    public void test_isSearchIsOngoing() {
        mMtpServiceClient.isSearchIsOngoing();
    }

    /**
     * @brief Method to test getActiveBrowseContext.
     */
    @Test
    public void test_getActiveBrowseContext() {
        mMtpServiceClient.getActiveBrowseContext();
    }

    /**
     * @brief Method to test updateRepeatShuffleStatus.
     */
    @Test
    public void test_updateRepeatShuffleStatus() throws Exception {
        Whitebox.setInternalState(mMtpServiceClient,"mMtpServiceNotification",mMtpServiceNotification);
        mMtpServiceClient.updateRepeatShuffleStatus();
    }

    /**
     * @brief Method to test parseSearchListItems.
     */
    @Test
    public void test_parseSearchListItems() throws Exception {
        setPrivateField(true, "mIsFolderBrowse");
        mMtpServiceClient.parseSearchListItems("artist", mtpSongList);
        mMtpServiceClient.parseSearchListItems("album", mtpSongList);
        mMtpServiceClient.parseSearchListItems("genre", mtpSongList);
        mMtpServiceClient.parseSearchListItems("playlist", mtpSongList);
        mMtpServiceClient.parseSearchListItems("song", mtpSongList);
    }

    /**
     * @brief Method to test setAbcSelectionIndex.
     */
    @Test
    public void test_setAbcSelectionIndex() {
        List<AbcSectionIndex> abcSelectionIndex = new ArrayList<>();
       mMtpServiceClient.setAbcSelectionIndex(abcSelectionIndex);
    }

    /**
     * @brief Method to test setCurrentSearchList.
     */
    @Test
    public void test_setCurrentSearchList() throws Exception {
        setPrivateField(true, "mIsFolderBrowse");
        mMtpServiceClient.setCurrentSearchList(mtpSongList, true);
        mMtpServiceClient.setCurrentSearchList(mtpSongList, false);
    }

    /**
     * @brief Method to test setSearchQuery.
     */
    @Test
    public void test_setSearchQuery() throws Exception {
        mMtpServiceClient.setSearchQuery("a");
    }

    /**
     * @brief Method to test usbSourceChanged.
     */
    @Test
    public void test_usbSourceChanged() throws Exception {
        setPrivateField(true, "mIsFolderBrowse");
        mMtpServiceClient.usbSourceChanged(1 , "");
        mMtpServiceClient.usbSourceChanged(0 , "");
    }

    /**
     * @brief Method to test parseBrowseListItems.
     */
    @Test
    public void test_parseBrowseListItems() throws Exception {
        mMtpServiceClient.parseBrowseListItems("__ARTIST__",mtpSongList);
        mMtpServiceClient.parseBrowseListItems("__ALBUMS__",mtpSongList);
        mMtpServiceClient.parseBrowseListItems("__GENRES__",mtpSongList);
        mMtpServiceClient.parseBrowseListItems("__PLAYLIST__",mtpSongList);
        mMtpServiceClient.parseBrowseListItems("__FOLDER__",mtpSongList);
        mMtpServiceClient.parseBrowseListItems("__SONGS__",mtpSongList);
        mMtpServiceClient.parseBrowseListItems("",mtpSongList);
        mMtpServiceClient.parseBrowseListItems("ART_ALB",mtpSongList);
        mMtpServiceClient.parseBrowseListItems("FL",mtpSongList);
    }

    /**
     * @brief Method to test getMediaTransportControls.
     */
    @Test
    public void test_getMediaControllerCompat() throws Exception {
        mMtpServiceClient.getMediaControllerCompat();
    }

    /**
     * @brief Method to test getMediaTransportControls.
     */
    @Test
    public void test_getMediaTransportControls() throws Exception {
        mMtpServiceClient.getMediaTransportControls();
    }

    /**
     * @brief Method to test getCurrentBrowseList.
     */
    @Test
    public void test_getCurrentBrowseList() throws Exception {
        mMtpServiceClient.getCurrentBrowseList();
    }

    /**
     * @brief Method to test setCurrentBrowseList.
     */
    @Test
    public void test_setCurrentBrowseList() throws Exception {
        List<MediaBrowserCompat.MediaItem> currentBrowseList = new ArrayList<>();
        mExpectedRespTable.put(PARENT_ID_ARTISTS, DEFUALT_ENTRY_FOR_SUBSCRIPTN);
        mBrowseParentId = Whitebox.getInternalState(mMtpServiceClient, "mBrowseParentId");
        mBrowseParentId = PARENT_ID_ARTISTS;
        Whitebox.setInternalState(mMtpServiceClient, "mExpectedRespTable",mExpectedRespTable);
        Whitebox.setInternalState(mMtpServiceClient, "mBrowseParentId",mBrowseParentId);
        MediaBrowserCompat.MediaItem mediaItem = mock(MediaBrowserCompat.MediaItem.class);
        mCurrentBrowseList = Whitebox.getInternalState(mMtpServiceClient,"mCurrentBrowseList");
        Whitebox.setInternalState(mMtpServiceClient,"mCurrentBrowseList", (Object) null);
        mMtpServiceClient.setCurrentBrowseList(currentBrowseList);
        mCurrentBrowseList = new ArrayList<>();
        mCurrentBrowseList.clear();
        mCurrentBrowseList.add(mediaItem);
        Whitebox.setInternalState(mMtpServiceClient,"mCurrentBrowseList", mCurrentBrowseList);
        mMtpServiceClient.setCurrentBrowseList(currentBrowseList);
        mExpectedRespTable.put(PARENT_ID_ARTISTS, DEFUALT_ENTRY_FIRST_SUBSCRIPTION);
        mBrowseCategoryListSize = 0;
        Whitebox.setInternalState(mMtpServiceClient,"mBrowseCategoryListSize", mBrowseCategoryListSize);
        mBrowseCategoryListSize = 1;
        Whitebox.setInternalState(mMtpServiceClient,"mBrowseCategoryListSize", mBrowseCategoryListSize);
        mMtpServiceClient.setCurrentBrowseList(currentBrowseList);
        Whitebox.setInternalState(mMtpServiceClient,"mNumberOfRespExpected", ALL_RESPONSE_RECEIVED);
        mMtpServiceClient.setCurrentBrowseList(currentBrowseList);
        mNumberOfRespExpected  = 2;
        mNumberOfRespReceived = 1;
        Whitebox.setInternalState(mMtpServiceClient,"mNumberOfRespExpected", mNumberOfRespExpected);
        Whitebox.setInternalState(mMtpServiceClient,"mNumberOfRespReceived", mNumberOfRespReceived);
        mMtpServiceClient.setCurrentBrowseList(currentBrowseList);

    }

    /**
     * @brief Method to test setCategorySize.
     */
    @Test
    public void test_setCategorySize() throws Exception {
        mBrowseParentId = PARENT_ID_ARTISTS;
        Whitebox.setInternalState(mMtpServiceClient, "mBrowseParentId",mBrowseParentId);
        mExpectedRespTable.put(PARENT_ID_ARTISTS, DEFUALT_ENTRY_FOR_SUBSCRIPTN);
        Whitebox.setInternalState(mMtpServiceClient, "mExpectedRespTable",mExpectedRespTable);
        mMtpServiceClient.setCategorySize(0);
        mMtpServiceClient.setCategorySize(1);
        mMtpServiceClient.setCategorySize(1001);
        mExpectedRespTable.clear();
        mMtpServiceClient.setCategorySize(0);

        Whitebox.setInternalState(mMtpServiceClient, "mExpectedRespTable", (Object[]) null);
        mMtpServiceClient.setCategorySize(0);
        Whitebox.setInternalState(mMtpServiceClient, "mExpectedRespTable", mExpectedRespTable);


    }

    /**
     * @brief Method to test getSearchItemSize.
     */
    @Test
    public void test_getSearchItemSize() throws Exception {
        setPrivateField(true, "mIsFolderBrowse");
        mMtpServiceClient.getSearchItemSize("song", 14);
        mMtpServiceClient.getSearchItemSize("song", 0);
    }

    /**
     * @brief Method to test subscribeForId.
     */
    @Test
    public void test_subscribeForId() throws Exception {
        mMtpServiceClient.subscribeForId("__ROOT__");
    }

    /**
     * @brief Method to test getCategoryListSize.
     */
    @Test
    public void test_getCategoryListSize() throws Exception {
        setPrivateField(true, "mIsFolderBrowse");
        mMtpServiceClient.getCategoryListSize(mBrowseContext);
    }

    /**
     * @brief Method to test initiateCategorySubscriptionFor.
     */
    @Test
    public void test_initiateCategorySubscriptionFor() throws Exception {
        mExpectedRespTable.put("test", 1);
        mExpectedRespTable.put("test1", 2);
        mMtpServiceClient.initiateCategorySubscriptionFor("1");
        mExpectedRespTable.clear();
        Whitebox.setInternalState(mMtpServiceClient, "mExpectedRespTable", (Object[]) null);
        mMtpServiceClient.initiateCategorySubscriptionFor("1");
    }

    /**
     * @brief Method to test getAlbumArtPath.
     */
    @Test(expected = NullPointerException.class)
    public void test_getAlbumArtPath() throws Exception {
        mMtpServiceClient.getAlbumArtPath(null);
        setPrivateField(true, "mIsFolderBrowse");
        Bitmap bitmap = mock(Bitmap.class);
        mMtpServiceClient.getAlbumArtPath(bitmap);
    }

    /**
     * @brief Method to test setMtpPlaybackStopped.
     */
    @Test
    public void test_setMtpPlaybackStopped() throws Exception {
        mMtpServiceClient.setMtpPlaybackStopped(true);
        Assert.assertEquals(true,mMtpServiceClient.isMtpPlaybackStopped());
    }

    /**
     * @brief Method to test setSubscribedFromClientSide.
     */
    @Test
    public void test_setSubscribedFromClientSide() throws Exception {
        mMtpServiceClient.setSubscribedFromClientSide(true);
        Assert.assertEquals(true,mMtpServiceClient.isSubscribedFromClientSide());
    }

    /**
     * @brief Method to test isMtpPlaybackSequenceStarted.
     */
    @Test
    public void test_isMtpPlaybackSequenceStarted() throws Exception {
        mMtpServiceClient.setMtpPlaybackSequenceStarted(true);
        Assert.assertEquals(true,mMtpServiceClient.isMtpPlaybackSequenceStarted());
    }

    /**
     * @brief Method to test isMtpPlaybackSequenceStarted.
     */
    @Test
    public void test_updateTotalTrackNumber() throws Exception {
        mMtpServiceClient.updateTotalTrackNumber(1,1);
    }

    /**
     * @brief Method to test getCurrentPlayList.
     */
    @Test
    public void test_getCurrentPlayList() throws Exception {
        Assert.assertNotNull(mMtpServiceClient.getCurrentPlayList());
    }

    /**
     * @brief Method to test setCurrentPlayList.
     */
    @Test
    public void test_setCurrentPlayList() throws Exception {
        List<MediaBrowserCompat.MediaItem> currentPlayList = new ArrayList<>();
        mMtpServiceClient.setCurrentPlayList(currentPlayList);
    }

    /**
     * @brief Method to test setCurrentPlayList.
     */
    @Test
    public void test_gsetCurrentPlayList() throws Exception {
        List<MediaBrowserCompat.MediaItem> mCurrentPlayList = new ArrayList<>();
        MtpServiceClient mtpServiceClient = Mockito.spy(mMtpServiceClient);
        when(mtpServiceClient.getCurrentPlayList()).thenReturn(mCurrentPlayList);
        Assert.assertEquals(mCurrentPlayList,mtpServiceClient.getCurrentPlayList());
    }

    /**
     * @brief Method to test setSubscribedRootToSendPlayDeviceCustomAction.
     */
    @Test
    public void test_setSubscribedRootToSendPlayDeviceCustomAction() throws Exception {
        mMtpServiceClient.setSubscribedRootToSendPlayDeviceCustomAction(true);
        Assert.assertEquals(true,mMtpServiceClient.isSubscribedRootToSendPlayDeviceCustomAction());
    }

    /**
     * @brief Method to test setMtpCoverArtPath.
     */
    @Test
    public void test_setMtpCoverArtPath() {
        mMtpServiceClient.setMtpCoverArtPath("aa");
    }

    /**
     * @brief Method to test setCurrentTrackId.
     */
    @Test
    public void test_setCurrentTrackId() {
        mMtpServiceClient.setCurrentTrackId(1);
    }

    /**
     * @brief Method to test setMtpIndexingCompletedNotified.
     */
    @Test
    public void test_setMtpIndexingCompletedNotified() throws Exception {
        mMtpServiceClient.setMtpIndexingCompletedNotified(true);
        Assert.assertEquals(true,mMtpServiceClient.isMtpIndexingCompletedNotified());
    }

    /**
     * @brief Method to test isMtpPlaybackStopped.
     */
    @Test
    public void test_isMtpPlaybackStopped() throws Exception {
        setPrivateField(true, "mMtpPlaybackStopped");
        Assert.assertEquals(true,mMtpServiceClient.isMtpPlaybackStopped());
    }

    /**
     * @brief Method to test findParentIdFromBrowseFilter.
     */
    @Test
    public void test_findParentIdFromBrowseFilter() throws Exception {
        Method method = mMtpServiceClient.getClass().getDeclaredMethod("findParentIdFromBrowseFilter", int.class);
        method.setAccessible(true);
        for (int i = 0; i < 10; i++) {
            method.invoke(mMtpServiceClient, i);
        }
    }

    /**
     * @brief Method to test getFolderItems.
     */
    @Test
    public void test_getFolderItems() throws Exception {
        setPrivateField(mtpSongList,"mCurrentBrowseList");
        setPrivateField(PARENT_ID_SONGS,"mBrowseParentId");
        BrowseContext browseContext = mock(BrowseContext.class);
        BrowseFilter browseFilter = new BrowseFilter(browseContext, 0,10);
        mMtpServiceClient.getFolderItems(browseFilter);
        when(browseFilter.getBrowseContext().getListType()).thenReturn(2);
        mMtpServiceClient.getFolderItems(browseFilter);
        setPrivateField(mtpSongList,"mCurrentSearchList");
        mMtpServiceClient.getFolderItems(browseFilter);

    }

    /**
     * @brief Method to test getFolderListSize.
     */
    @Test
    public void test_getFolderListSize() throws Exception {
        mMtpServiceClient.getFolderListSize(mBrowseContext);
    }

    /**
     * @brief Method to test sentSizeNotification.
     */
    @Test
    public void test_sentSizeNotification() throws Exception {
        mMtpServiceClient.sentSizeNotification(5);
    }

    /**
     * @brief Method to test sentSizeNotification.
     */
    @Test
    public void test_sentSizeNotification_Invalid() throws Exception {
        mMtpServiceClient.sentSizeNotification(-2);
    }

    /**
     * @brief Method to test mtpDeviceConnectionStatus.
     */
    @Test
    public void test_mtpDeviceConnectionStatus() throws Exception {
        mMtpServiceClient.mtpDeviceConnectionStatus(true);
    }

    /**
     * @brief Method to test mtpDeviceConnectionStatus.
     */
    @Test
    public void test_mtpDeviceConnectionStatus2() throws Exception {
        mMtpServiceClient.mtpDeviceConnectionStatus(false);
    }

    /**
     * @brief Method to test getErrorStatus.
     */
    @Test
    public void test_getErrorStatus() throws Exception {
        mMtpServiceClient.getErrorStatus();
    }

    /**
     * @brief Method to test startPlaybackOnResumePlaybackFails.
     */
    @Test
    public void test_startPlaybackOnResumePlaybackFails()  {
        mMtpServiceClient.startPlaybackOnResumePlaybackFails("1");
    }

    /**
     * @brief Method to test updateScanCompletedStatus.
     */
    @Test
    public void test_updateScanCompletedStatus()  {
        mMtpServiceClient.updateScanCompletedStatus("1",true);
    }

    /**
     * @brief Method to test getMtpSourceType.
     */
    @Test
    public void test_getMtpSourceType()  {
        mMtpServiceClient.getMtpSourceType();
    }

    /**
     * @brief Method to test getMtpSourceType.
     */
    @Test
    public void test_getMtpPortId()  {
        mMtpServiceClient.getMtpPortId();
    }

    /**
     * @brief Method to test getPortDeviceDetils.
     */
    @Test
    public void test_getPortDeviceDetils() throws Exception {
        mMtpServiceClient.getPortDeviceDetils();
    }

    /**
     * @brief Method to test setPortDeviceIdTable.
     */
    @Test
    public void test_setPortDeviceIdTable() throws Exception {
        mMtpServiceClient.setPortDeviceIdTable("MTP-1","125372",true);
    }

    /**
     * @brief Method to test setPortDeviceIdTable.
     */
    @Test
    public void test_setPortDeviceIdTable2() throws Exception {
        mMtpServiceClient.setPortDeviceIdTable("MTP-1","125372",false);
    }

    /**
     * @brief Method to test updatePlayBackStartedInfo.
     */
    @Test
    public void test_updatePlayBackStartedInfo() throws Exception {
        mMtpServiceClient.updatePlayBackStartedInfo(true,true,"125372");
    }

    /**
     * @brief Method to test updatePlayBackStartedInfo.
     */
    @Test
    public void test_updatePlayBackStartedInfo2() throws Exception {
        mMtpServiceClient.updatePlayBackStartedInfo(false,true,"125372");
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mMtpServiceClient.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief Method for reflection of private method.
     * @return object of the reflection field
     * @throws NoSuchMethodException: Handles unhandled NoSuchMethodException
     */
    public Method setReflectPrivateMethod(String name) throws NoSuchMethodException {
        Method method = mMtpServiceClient.getClass().getDeclaredMethod(name);
        method.setAccessible(true);
        return method;
    }

    public void setPrivateField(Object obj,String name) throws Exception {
        Field field = mMtpServiceClient.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(mMtpServiceClient,obj);
    }

    public Method setPrivateMethod(Object obj,String name) throws NoSuchMethodException {
        Method method = obj.getClass().getDeclaredMethod(name);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method to test onConnected().
     */
    @Test
    public void test_onConnected() throws Exception {
        try {
            Field field = mMtpServiceClient.getClass().getDeclaredField("mConnectionCallbacks");
            field.setAccessible(true);
            Object obj=field.get(mMtpServiceClient);
            Method method=setPrivateMethod(obj,"onConnected");
            method.invoke(obj);
        } catch (IllegalAccessException | InvocationTargetException e) {
            TraceLog.exceptionLog("Exception",e);
        }
    }

    /**
     * @brief Method to test onConnectionSuspended().
     */
    @Test
    public void test_onConnectionSuspended() throws Exception {
        Field field = mMtpServiceClient.getClass().getDeclaredField("mConnectionCallbacks");
        field.setAccessible(true);
        Object obj=field.get(mMtpServiceClient);
        Method method=setPrivateMethod(obj,"onConnectionSuspended");
        method.invoke(obj);
         method=setPrivateMethod(obj,"onConnectionFailed");
        method.invoke(obj);
    }

    /**
     * @brief Method to test initializeHandlers().
     */
    @Test
    public void test_initializeHandlers() throws Exception {
        try {
            Method myMethod = MtpServiceClient.class.getClass().getDeclaredMethod("initializeHandlers");
            try {
                myMethod.invoke(null,0);
            } catch (IllegalAccessException | InvocationTargetException e) {
                TraceLog.exceptionLog("Exception",e);
            }
        } catch (NoSuchMethodException e) {
            TraceLog.exceptionLog("Exception",e);
        }
        Field field = mMtpServiceClient.getClass().getDeclaredField("mSearchItemSizeHandler");
        field.setAccessible(true);
        Object obj=field.get(mMtpServiceClient);
        Bundle msgBundle=mock(Bundle.class);
        Message message        =mock(Message.class);

            when(message.getData()) .thenReturn(msgBundle) ;
        Method method=obj.getClass().getDeclaredMethod("handleMessage",Message.class);
        method.setAccessible(true);
       when(msgBundle.containsKey(CHAR_SEARCH_KEY)).thenReturn(true) ;
       when(msgBundle.getString(CHAR_SEARCH_KEY)).thenReturn("sss");
       message.arg1=14;
       message.what=102;
        method.invoke(obj,message);
    }

    /**
     * @brief Method to test initializeHandlers().
     */
    @Test
    public void test_initializeHandlers_ItemsQueryHandler() throws Exception {
        try {
            Method myMethod = MtpServiceClient.class.getClass().getDeclaredMethod("initializeHandlers");
            try {
                myMethod.invoke(null,0);
            } catch (IllegalAccessException | InvocationTargetException e) {
                TraceLog.exceptionLog("Exception",e);
            }
        } catch (NoSuchMethodException e) {
            TraceLog.exceptionLog("Exception",e);
        }
        Field field = mMtpServiceClient.getClass().getDeclaredField("mItemsQueryHandler");
        field.setAccessible(true);
        Object obj=field.get(mMtpServiceClient);
        Bundle msgBundle=mock(Bundle.class);
        Message message        =mock(Message.class);

        when(message.getData()) .thenReturn(msgBundle) ;
        Method method=obj.getClass().getDeclaredMethod("handleMessage",Message.class);
        method.setAccessible(true);
        when(msgBundle.containsKey(SUBSCRIBE_PARENT_ID_KEY)).thenReturn(true) ;
        when(msgBundle.getString(SUBSCRIBE_PARENT_ID_KEY)).thenReturn("sss");
        message.arg1=14;
        for(int i=101;i<110;i++) {
            try{
                message.what = i;
                method.invoke(obj, message);
            }
            catch(Exception ex) {
            }
        }
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mMtpServiceClient = null;
    }
}