/**
 * @file      MtpMediaControllerCallbackTest.java
 * @brief     This file contains the Junit test cases for MtpMediaControllerCallback class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Resmi T M
 */

package com.mitsubishielectric.ahu.appservice.mtpservice.mtpbrowserclient;

import android.os.Bundle;
import android.support.v4.media.MediaBrowserCompat;
import android.support.v4.media.MediaDescriptionCompat;
import android.support.v4.media.MediaMetadataCompat;
import android.support.v4.media.session.MediaControllerCompat;
import android.support.v4.media.session.MediaSessionCompat;
import android.support.v4.media.session.PlaybackStateCompat;
import android.text.TextUtils;

import com.mitsubishielectric.ahu.appservice.mtpservice.IMtpServiceNotification;
import com.mitsubishielectric.ahu.appservice.mtpservice.MtpServiceNotification;
import com.mitsubishielectric.ahu.appservice.mtpservice.utils.MediaConnectionManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.BUNDLE_DEFAULT_VALUE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.FILE_NOT_FOUND_NOTIFICATION;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.INTELLIGENT_SEARCH_REF_BUF_SIZE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.DEFAULT_INDEX;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.KEY_ABC_INDEX_TABLE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.KEY_ACTION;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.KEY_DEVICE_TYPE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.KEY_LIST_SIZE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.KEY_NOTIFICATION_TYPE;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.KEY_SMART_SEARCH;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;


/**
 * @brief Class contains the JUnit test cases for MtpMediaControllerCallback class.
 *        All the test cases for methods in the MtpMediaControllerCallback is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, PlaybackStateCompat.class, TextUtils.class,
        MediaControllerCompat.class, MediaMetadataCompat.class, MediaDescriptionCompat.class})
public class MtpMediaControllerCallbackTest {

    /**
     * Member variable for keeping the instance of mMtpMediaControllerCallbackTest
     */
    private MtpMediaControllerCallback mMtpMediaControllerCallback;

    /**
     * Member variable for keeping the mock object of IMtpServiceNotification.
     */
    @Mock
    private IMtpServiceNotification mIMtpServiceNotification;

    /**
     * Member variable for keeping the instance of PlaybackStateCompat.
     */
    @Mock
    private PlaybackStateCompat mPlaybackStateCompat;

    /**
     * Variable to keep mock MediaControllerCompat object
     */
    @Mock
    private MediaControllerCompat mMediaControllerCompat;

    /**
     * Member variable for keeping the instance of MediaMetadataCompat.
     */
    @Mock
    private MediaMetadataCompat mMetadata;

    /**
     * Member variable for accessing the details of songs in MediaMetaData class
     */
    @Mock
    private MediaMetaData mMediaMetaData;

    /**
     * Member variable for keeping the instance of PlaybackStateCompat.ShuffleMode.
     */
    private @PlaybackStateCompat.ShuffleMode int mShuffleMode;

    /**
     * Member variable for keeping the instance of PlaybackStateCompat.RepeatMode.
     */
    private @PlaybackStateCompat.RepeatMode int mRepeatMode;

    /**
     * Member variable for keeping the mock object of Bundle.
     */
    @Mock
    private Bundle mExtras;


    /**
     * Constant string to hold default integer value in a bundle
     */
    public static final int BUNDLE_DEFAULT_VALUE = -1;

    /**
     * Constant string to hold key to get default vale
     */
    public static final String KEY_LIST_SIZE = "list_size";

    /**
     * Member variable for keeping the mock object of collection of  MediaBrowserCompat.MediaItem.
     */
    List<MediaBrowserCompat.MediaItem> mtpSongList=null;
    /**
     * Member variable for keeping the mock object of MtpServiceNotification.
     */
    @Mock
    private MtpServiceNotification mtpServiceNotification;

    /**
     * Member variable for keeping the mock object of MtpServiceClient.
     */
    private MtpServiceClient mMtpServiceClient;

    /**
     * Member variable for keeping the mock object of MtpServiceClient.
     */
    private MtpMediaControllerCallback mtpMediaControllerCallback;

    @Mock
    private IMtpServiceNotification mMtpServiceNotification;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(TextUtils.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mMtpMediaControllerCallback = new MtpMediaControllerCallback();
        mMtpServiceClient= mock(MtpServiceClient.class);
        mtpMediaControllerCallback= mock(MtpMediaControllerCallback.class);
        Whitebox.setInternalState(mMtpMediaControllerCallback, "mMtpServiceNotification",
                mMtpServiceNotification);
        Whitebox.setInternalState(mMtpMediaControllerCallback, "mMediaMetaData",
                mock(MediaMetaData.class));
        Whitebox.setInternalState(mMtpMediaControllerCallback, "mLogUtility",
                logUtility);
        Whitebox.setInternalState(mMtpMediaControllerCallback, "mMtpServiceClient",
                mMtpServiceClient);
        Whitebox.setInternalState(mMtpMediaControllerCallback, "mMediaCmsConnectionManager",
                mock(MediaConnectionManager.class));
        mtpSongList = new ArrayList<>();
        MediaBrowserCompat.MediaItem mediaItem = mock(MediaBrowserCompat.MediaItem.class);
        mtpSongList.add(mediaItem);
        MediaDescriptionCompat mediaDescriptionCompat = mock(MediaDescriptionCompat.class);
        when(mediaItem.getDescription()).thenReturn(mediaDescriptionCompat);
        when(mediaDescriptionCompat.getTitle()).thenReturn("sss");


        List<PortDeviceDetailsOfMtp> mPortDeviceDetails = new ArrayList<>();
        PortDeviceDetailsOfMtp portDeviceDetailsOfMtp = mock(PortDeviceDetailsOfMtp.class);
        when(portDeviceDetailsOfMtp.getSourceType()).thenReturn(1);
        when(portDeviceDetailsOfMtp.getDeviceId()).thenReturn("AA:FF:CC:11");
        when(portDeviceDetailsOfMtp.getPortNumber()).thenReturn("1");
        when(portDeviceDetailsOfMtp.isScanCompleted()).thenReturn(true);
        mPortDeviceDetails.add(portDeviceDetailsOfMtp);

        when(mMtpServiceClient.getPortDeviceDetils()).thenReturn(mPortDeviceDetails);

        when(mMtpServiceClient.isSubscribedSongsToStartPlayback()).thenReturn(true);
        when(mMtpServiceClient.isBrowseForCategoriesStarted()).thenReturn(true);
        PowerMockito.when(TextUtils.isEmpty(anyString()))
                .thenAnswer(invocation -> {
                    String str = invocation.getArgument(0);
                    return str == null || str.length() == 0;
                });
        PowerMockito.when(TextUtils.isDigitsOnly(anyString()))
                .thenAnswer(invocation -> {
                    String str = invocation.getArgument(0);
                    final int len = str.length();
                    for (int cp, i = 0; i < len; i += Character.charCount(cp)) {
                        cp = Character.codePointAt(str, i);
                        if (!Character.isDigit(cp)) {
                            return false;
                        }
                    }
                    return true;
                });
    }

    /**
     * @brief Method to test initMtpServiceNotification.
     */
    @Test
    public void test_initMtpServiceNotification() {
        mMtpMediaControllerCallback.initMtpServiceNotification(mIMtpServiceNotification);
    }

    /**
     * @brief Method to test onPlaybackStateChanged.
     */
    @Test
    public void test_onPlaybackStateChanged() {
        when(mPlaybackStateCompat.getErrorCode()).thenReturn(26);
        mMtpMediaControllerCallback.onPlaybackStateChanged(mPlaybackStateCompat);
    }

    /**
     * @brief Method to test onMetadataChanged.
     */
    @Test
    public void test_onMetadataChanged() throws Exception{

        when(mMtpServiceClient.isMtpPlaybackStopped()).thenReturn(true);
        mMtpMediaControllerCallback.onMetadataChanged(mMetadata);

        MediaDescriptionCompat mediaDescriptionCompat=mock(MediaDescriptionCompat.class);

        when(mMetadata.getDescription()).thenReturn(mediaDescriptionCompat);
        when(mediaDescriptionCompat.getMediaId()).thenReturn("1");

        when(mMtpServiceClient.isMtpPlaybackStopped()).thenReturn(false);
        when(mMtpServiceClient.isMtpIndexingCompletedNotified()).thenReturn(true);
        mMtpMediaControllerCallback.onMetadataChanged(mMetadata);

        when(mMtpServiceClient.getMtpSourceType()).thenReturn(Constants.SourceType.USB1);
        when(mMtpServiceClient.getMtpPortId()).thenReturn("1");
        List<PortDeviceDetailsOfMtp> mPortDeviceDetails = new ArrayList<>();
        PortDeviceDetailsOfMtp portDeviceDetailsOfMtp = mock(PortDeviceDetailsOfMtp.class);
        when(portDeviceDetailsOfMtp.getSourceType()).thenReturn(Constants.SourceType.USB1);
        when(portDeviceDetailsOfMtp.getPortNumber()).thenReturn("1");
        when(portDeviceDetailsOfMtp.isScanCompleted()).thenReturn(true);
        mPortDeviceDetails.add(portDeviceDetailsOfMtp);
        when(mMtpServiceClient.getPortDeviceDetils()).thenReturn(mPortDeviceDetails);
        when(mMtpServiceClient.isMtpIndexingCompletedNotified()).thenReturn(false);
        mMtpMediaControllerCallback.onMetadataChanged(mMetadata);
    }

    /**
     * @brief Method to test onSessionDestroyed.
     */
    @Test
    public void test_onSessionDestroyed() {
        mMtpMediaControllerCallback.onSessionDestroyed();
    }

    /**
     * @brief Method to test onShuffleModeChanged.
     */
    @Test
    public void test_onShuffleModeChanged() {
        mMtpMediaControllerCallback.onShuffleModeChanged(mShuffleMode);
    }

    /**
     * @brief Method to test onRepeatModeChanged.
     */
    @Test
    public void test_onRepeatModeChanged() {
        mMtpMediaControllerCallback.onRepeatModeChanged(mRepeatMode);
    }

    /**
     * @brief Method to test onMetadataChanged.
     */
    @Test
    public void test_onExtrasChanged() {
        when(mExtras.getString(KEY_DEVICE_TYPE)).thenReturn("1");
        when(mExtras.getString(KEY_ACTION)).thenReturn("1");
        when(mExtras.getString(KEY_NOTIFICATION_TYPE)).thenReturn("0");
        mMtpMediaControllerCallback.onExtrasChanged(mExtras);

        when(mExtras.getString(KEY_NOTIFICATION_TYPE)).thenReturn("1");
        mMtpMediaControllerCallback.onExtrasChanged(mExtras);

        when(mExtras.getString(KEY_ACTION)).thenReturn("0");
        when(mExtras.getString(KEY_NOTIFICATION_TYPE)).thenReturn("2");
        mMtpMediaControllerCallback.onExtrasChanged(mExtras);

        when(mExtras.getString(KEY_NOTIFICATION_TYPE)).thenReturn("3");
        when(mMtpServiceClient.isMtpIndexingCompletedNotified()).thenReturn(false);
        when(mMtpServiceClient.isMtpPlaybackSequenceStarted()).thenReturn(true);
        mMtpMediaControllerCallback.onExtrasChanged(mExtras);

        when(mExtras.getString(KEY_NOTIFICATION_TYPE)).thenReturn("6");
        mMtpMediaControllerCallback.onExtrasChanged(mExtras);

        when(mExtras.getString(KEY_NOTIFICATION_TYPE)).thenReturn("14");
        mMtpMediaControllerCallback.onExtrasChanged(mExtras);
        when(mExtras.getString(KEY_NOTIFICATION_TYPE)).thenReturn("7");
        mMtpMediaControllerCallback.onExtrasChanged(mExtras);

        when(mExtras.getString(KEY_NOTIFICATION_TYPE)).thenReturn("18");
        mMtpMediaControllerCallback.onExtrasChanged(mExtras);

        when(mExtras.getString(KEY_NOTIFICATION_TYPE)).thenReturn("8");
        mMtpMediaControllerCallback.onExtrasChanged(mExtras);

        when(mExtras.getString(KEY_NOTIFICATION_TYPE)).thenReturn("12");
        mMtpMediaControllerCallback.onExtrasChanged(mExtras);

        ArrayList<String> abcIndexTable=new ArrayList<>();

        abcIndexTable.add("12345");
        abcIndexTable.add("12345");
        when(mExtras.getStringArrayList(KEY_ABC_INDEX_TABLE)).thenReturn(abcIndexTable);
        mMtpMediaControllerCallback.onExtrasChanged(mExtras);
        mMtpMediaControllerCallback.updateAbcIndexTable(abcIndexTable);

        byte [] values=new byte[5];
        values[0]=60;
        mMtpMediaControllerCallback.onExtrasChanged(mExtras);
        when(mExtras.getInt(KEY_LIST_SIZE, BUNDLE_DEFAULT_VALUE)).thenReturn(BUNDLE_DEFAULT_VALUE);
        mMtpMediaControllerCallback.onExtrasChanged(mExtras);
        when(mExtras.getStringArrayList(KEY_ABC_INDEX_TABLE)).thenReturn(new ArrayList<>());
        when(mExtras.getByteArray(KEY_SMART_SEARCH)).thenReturn(values);
        mMtpMediaControllerCallback.onExtrasChanged(mExtras);
    }

    /**
     * @brief Method to test handleResumePlaybackFailedNotification.
     */
    @Test
    public void test_handleResumePlaybackFailedNotification() {
        mMtpMediaControllerCallback.handleResumePlaybackFailedNotification();
    }

    /**
     * @brief Method to test notifyIndexingStatusCompleted valid port id.
     */
    @Test
    public void test_notifyIndexingStatusCompletedValid() throws Exception{
        Whitebox.invokeMethod(mMtpMediaControllerCallback, "notifyIndexingStatusCompleted", anyInt());
    }

    /**
     * @brief Method to test notifyIndexingStatusCompleted invalid port id.
     */
    @Test
    public void test_notifyIndexingStatusCompletedInValid() throws Exception{
        Whitebox.invokeMethod(mMtpMediaControllerCallback, "notifyIndexingStatusCompleted", DEFAULT_INDEX);
    }

    /**
     * @brief Method to test resetTrackCount.
     */
    @Test
    public void test_resetTrackCount() {
        mMtpMediaControllerCallback.resetTrackCount();
    }

    /**
     * @brief Method to test handleDeviceScanCompletedNotification.
     */
    @Test
    public void test_handleDeviceScanCompletedNotification() {
        mMtpMediaControllerCallback.handleDeviceScanCompletedNotification("ID");
    }

    /**
     * @brief Method to test updateCurrentTrackNumber.
     */
    @Test
    public void test_updateCurrentTrackNumber() {
        MediaBrowserCompat.MediaItem mediaItem = mock(MediaBrowserCompat.MediaItem.class);
        when(mediaItem.getMediaId()).thenReturn("0");
        List<MediaBrowserCompat.MediaItem> currentPlayList = new ArrayList<>();
        currentPlayList.add(mediaItem);
        when(mMtpServiceClient.getCurrentPlayList()).thenReturn(currentPlayList);
        Whitebox.setInternalState(mMtpMediaControllerCallback,"mMtpServiceClient",mMtpServiceClient);
        mMtpMediaControllerCallback.updateCurrentTrackNumber();
    }

    /**
     * @brief Method to test updateResumePlaybackFailedStatus.
     */
    @Test
    public void test_updateResumePlaybackFailedStatus() {
        mMtpMediaControllerCallback.updateResumePlaybackFailedStatus("ID");
    }

    /**
     * @brief Method to test onQueueChanged.
     */
    @Test
    public void test_onQueueChanged() {
        List<MediaSessionCompat.QueueItem> queue=new ArrayList<>();
        when(mMtpServiceClient.getMediaControllerCompat()).thenReturn(mMediaControllerCompat);
        when(mMediaControllerCompat.getPlaybackState()).thenReturn(mPlaybackStateCompat);
        when(mPlaybackStateCompat.getActiveQueueItemId()).thenReturn(10L);
        when(mMtpServiceClient.isMtpIndexingCompletedNotified()).thenReturn(true);
        mMtpMediaControllerCallback.onQueueChanged(queue);
        mMtpMediaControllerCallback.onQueueChanged(null);
    }


    /**
     * @brief Method to test updatePlaybackStateChanges.
     */
    @Test
    public void test_updatePlaybackStateChanges() {

        for(int i=0;i<10;i++) {
            try {
                when(mPlaybackStateCompat.getState()).thenReturn(i);
                mMtpMediaControllerCallback.updatePlaybackStateChanges(mPlaybackStateCompat);
            }
            catch (Exception ex){

            }
        }
        when(mPlaybackStateCompat.getState()).thenReturn(2);
        Whitebox.setInternalState(mMtpMediaControllerCallback,"mMediaMetaData", mMediaMetaData);
        mMtpMediaControllerCallback.updatePlaybackStateChanges(mPlaybackStateCompat);
        Whitebox.setInternalState(mMtpMediaControllerCallback,"mMediaMetaData", (Object[]) null);
        mMtpMediaControllerCallback.updatePlaybackStateChanges(mPlaybackStateCompat);

        when(mPlaybackStateCompat.getState()).thenReturn(3);
        mMtpMediaControllerCallback.updatePlaybackStateChanges(mPlaybackStateCompat);
        Whitebox.setInternalState(mMtpMediaControllerCallback,"mMediaMetaData", (Object[]) null);
        mMtpMediaControllerCallback.updatePlaybackStateChanges(mPlaybackStateCompat);
        Whitebox.setInternalState(mMtpMediaControllerCallback,"mMtpServiceNotification", (Object[]) null);
        mMtpMediaControllerCallback.updatePlaybackStateChanges(mPlaybackStateCompat);

    }

    /**
     * @brief Method to test getCurrentTrackInfo.
     */
    @Test
    public void test_getCurrentTrackInfo() {
        mMtpMediaControllerCallback.getCurrentTrackInfo();
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mMtpMediaControllerCallback = null;
    }

    /**
     * @brief Method to  test handleDeviceConnectionNotification
     */
    @Test
    public void test_handleDeviceConnectionNotification()  throws Exception{
        setReflectPrivateMethod("handleDeviceConnectionNotification").invoke(mMtpMediaControllerCallback);
    }

    /**
     * @brief Method to  test handleDeviceDisconnectionNotification
     */
    @Test
    public void test_handleDeviceDisconnectionNotification()  throws Exception{
        setReflectPrivateMethod("handleDeviceDisconnectionNotification").invoke(mMtpMediaControllerCallback);
    }

    /**
     * @brief Method to  test handleDeviceScanProgressNotification
     */
    @Test
    public void test_handleDeviceScanProgressNotification()  throws Exception{
//        getReflectPrivateMethod(MtpMediaControllerCallback.class, "handleDeviceScanProgressNotification").invoke(mMtpMediaControllerCallback);
        setPrivateField(FILE_NOT_FOUND_NOTIFICATION,"mDeviceData");
        Method method = mMtpMediaControllerCallback.getClass().getDeclaredMethod("handleDeviceScanProgressNotification");
        method.setAccessible(true);
        method.invoke(mMtpMediaControllerCallback);
    }

    /**
     * @brief Method to  test handleDeviceScanStartedNotification
     */
    @Test
    public void test_handleDeviceScanStartedNotification()  throws Exception{
        setReflectPrivateMethod("handleDeviceScanStartedNotification").invoke(mMtpMediaControllerCallback);
    }

    /**
     * @brief Method to  test handleAvailableCharChangedNotification
     */
    @Test
    public void test_handleAvailableCharChangedNotification()  throws Exception{
        byte[] b = new byte[INTELLIGENT_SEARCH_REF_BUF_SIZE];
        b[0] = 1;
        setReflectPrivateMethod_withParam("handleAvailableCharChangedNotification",
                byte[].class).invoke(mMtpMediaControllerCallback,b);
    }

    /**
     * @brief Method to  test handleShuffleModeChange
     */
    @Test
    public void test_handleShuffleModeChange()  throws Exception{
        setReflectPrivateMethod_withParam("handleShuffleModeChange",
                int.class).invoke(mMtpMediaControllerCallback, 1);
    }

    /**
     * @brief Method to  test handleRepeatModeChange
     */
    @Test
    public void test_handleRepeatModeChange()  throws Exception{
        setReflectPrivateMethod_withParam("handleRepeatModeChange",
                int.class).invoke(mMtpMediaControllerCallback, 1);
    }

    /**
     * @brief Method to  test handleAbcIndexTableNotification
     */
    @Test
    public void test_handleAbcIndexTableNotification()  throws Exception{
        setReflectPrivateMethod_withParam("handleAbcIndexTableNotification",
                List.class).invoke(mMtpMediaControllerCallback, new ArrayList<>());
    }

    /**
     * @brief Method to  test handleAbcIndexTableNotification
     */
    @Test
    public void test_handleScanFailedNotification()  throws Exception{
        setReflectPrivateMethod("handleScanFailedNotification").invoke(mMtpMediaControllerCallback);
    }

    /**
     * @brief Method to test setLastConnectionStatus.
     */
    @Test
    public void test_setLastConnectionStatus() {
        mMtpMediaControllerCallback.setLastConnectionStatus(1);
    }
    /**
     * @brief Method for reflection of private method.
     * @return object of the reflection field
     * @throws NoSuchMethodException: Handles unhandled NoSuchMethodException
     */
    public Method setReflectPrivateMethod(String name) throws NoSuchMethodException {
        Method method = mMtpMediaControllerCallback.getClass().getDeclaredMethod(name);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method for reflection of private methods.
     * @param classType class type variable
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Method getReflectPrivateMethod(Class classType, String declarable, Class<?>... parameterTypes)
            throws NoSuchMethodException {
        Method method = classType.getDeclaredMethod(declarable, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method for reflection of private method.
     * @return object of the reflection field
     * @throws NoSuchMethodException: Handles unhandled NoSuchMethodException
     */
    public Method setReflectPrivateMethod_withParam(String name, Class<?>... parameterTypes) throws NoSuchMethodException {
        Method method = mMtpMediaControllerCallback.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }
    /**
     * @brief Method for reflection of private field.
     * @return object of the reflection field
     * @throws NoSuchMethodException: Handles unhandled NoSuchMethodException
     */
    public void setPrivateField(Object obj,String name) throws Exception {
        Field field = mMtpMediaControllerCallback.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(mMtpMediaControllerCallback,obj);
    }
}