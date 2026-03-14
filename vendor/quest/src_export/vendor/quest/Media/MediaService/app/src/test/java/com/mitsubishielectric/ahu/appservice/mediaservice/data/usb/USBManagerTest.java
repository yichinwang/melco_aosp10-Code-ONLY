/**
 * @file        USBManagerTest.java
 * @brief       This file contains the Junit test cases for UsbManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi T M
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.usb;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.media.browse.MediaBrowser;
import android.os.AsyncTask;
import android.os.HandlerThread;
import android.os.Message;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.database.MediaServiceDatabase;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.settings.MediaSettingsManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.IServiceConnection;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaAudioManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaCommonData;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConfigManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaIpcSrvManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerVehicleCallbacks;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.mediaplayer.UsbMusicPlayer;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.database.DatabaseManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.ISourceNotifications;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.usb.MediaListItem;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.CategoryListItem;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManager;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FolderFileListItem;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ScanInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.StorageVolumeInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.INVALID_VALUE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SeekDirection.FAST_REWIND;
import static junit.framework.Assert.assertNull;
import static junit.framework.TestCase.assertNotNull;
import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.whenNew;

/**
 * @brief Class contains the JUnit test cases for UsbManager class.
 * All the test cases for methods in the UsbManager is included in this class.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito", "org.robolectric.*"})
@PrepareForTest({MediaAudioManager.class, LogUtility.class, MediaSettingsManager.class,
        DatabaseManager.class, MediaConfigManager.class, UsbScannerListener.class, MediaIpcSrvManager.class,
        PersonalAccountManager.class, MediaCommonData.class, DisplayMetrics.class, Resources.class, AsyncTask.class})
public class USBManagerTest {

    /**
     * Instance of PowerMockRule.
     */
    @Rule
    public PowerMockRule rule = new PowerMockRule();
    /**
     * Mock of UsbManager class.
     */
    private UsbManager mUsbManager;

    /**
     * Variable store mock object of PersonalAccountManager
     */
    @Mock
    PersonalAccountManager mPersonalAccountManager;

    /**
     * Mock of Context class.
     */
    private Context mContext;

    /**
     * Mock of ISourceNotifications class.
     */
    @Mock
    private ISourceNotifications mSourceNotifications;

    /**
     * Mock of list of UsbDetails items.
     */
    private ArrayList<UsbDetails> mUsbList = new ArrayList<>();

    /**
     * Mock of DatabaseManager class.
     */
    @Mock
    private DatabaseManager mDatabaseManager;

    /**
     * Mock of UsbMusicPlayer class.
     */
    private UsbMusicPlayer mUsbMusicPlayer;

    /**
     * Mock of BrowseContext class.
     */
    @Mock
    private BrowseContext mBrowseContext;

    /**
     * Mock of list of BrowseItem items.
     */
    private List<BrowseItem> mList;

    /**
     * Mock of list of SectionIndex items.
     */
    private List<AbcSectionIndex> mSectionIndex;

    /**
     * Mock of BrowseFilter class.
     */
    @Mock
    private BrowseFilter mBrowseFilter;

    /**
     * Mock of UsbScannerInterface class.
     */
    @Mock
    private UsbScannerInterface mUsbScannerInterface;

    /**
     * Mock of StorageVolumeInfo.Id class.
     */
    @Mock
    private StorageVolumeInfo.Id mStorageVolueInfoId;

    /**
     * Mock of ContentInfo class.
     */
    @Mock
    private ContentInfo mContentInfo;

    /**
     * Mock of ScanInfo class.
     */
    @Mock
    private ScanInfo mScanInfo;

    /**
     * Mock of ScanInfo class.
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Mock of Resources class.
     */
    private Resources mResources;

    /**
     * Mock of DisplayMetrics class.
     */
    private DisplayMetrics mDisplayMatrics;

    /**
     * Mock of list of MediaListItem items.
     */

    private List<MediaListItem> mMediaListItems = new ArrayList<>();

    /**
     * Mock of list of MediaListItem items.
     */
    private List<MediaListItem> mMediaShuffleList;

    /**
     * Mock of list of MediaIndexingStatus class.
     */
    @Mock
    private MediaIndexingStatus mMediaIndexingStatus;

    /**
     * Mock of list of SourceStateInfo class.
     */
    @Mock
    private SourceStateInfo mSourceStateInfo;

    /**
     * Mock of list of ServiceConnection class.
     */
    @Mock
    private IServiceConnection mServiceConnection;

    /**
     * Mock of list of BrowseList class.
     */
    @Mock
    BrowseList mBrowseList;

    /**
     * Member variable for keeping instance of MediaConfigManager class
     */
    MediaConfigManager mMediaConfigManager;

    /**
     * Instance of MediaAudioManager class
     */
    MediaAudioManager mMediaAudioManager;

    /**
     * Instance of mMediaIpcSrvManager class
     */
    MediaIpcSrvManager mMediaIpcSrvManager;

    /**
     * Instance of MediaCommonData class
     */
    MediaCommonData mMediaCommondata;

    /**
     * Member variable for keeping the media list.
     */
    private List<MediaListItem> mMediaList = new ArrayList<>();

    /**
     * Member variable for keeping the MediaMetaData.
     */
    private MediaMetaData mMediaMetaData;

    /**
     * Member variable for keeping ESystemState.
     */
    @Mock
    private ESystemState mESystemState;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() throws Exception {
        mContext = mock(Context.class);
        mLogUtility = mock(LogUtility.class);
        mResources = mock(Resources.class);
        mDisplayMatrics = mock(DisplayMetrics.class);
        mPersonalAccountManager = mock(PersonalAccountManager.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(PersonalAccountManager.class);
        PowerMockito.mockStatic(DisplayMetrics.class);
        PowerMockito.mockStatic(Resources.class);
        PowerMockito.mockStatic(AsyncTask.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        when(PersonalAccountManager.getInstance()).thenReturn(mPersonalAccountManager);
        mSourceNotifications = mock(ISourceNotifications.class);
        mSourceStateInfo = mock(SourceStateInfo.class);
        mDatabaseManager = mock(DatabaseManager.class);

        PowerMockito.mockStatic(MediaAudioManager.class);
        mMediaAudioManager = mock(MediaAudioManager.class);

        when(MediaAudioManager.getInstance()).thenReturn(mMediaAudioManager);

        mMediaConfigManager = mock(MediaConfigManager.class);
        PowerMockito.mockStatic(MediaConfigManager.class);
        when(MediaConfigManager.getInstance()).thenReturn(mMediaConfigManager);

        mMediaIpcSrvManager = mock(MediaIpcSrvManager.class);
        PowerMockito.mockStatic(MediaIpcSrvManager.class);
        when(MediaIpcSrvManager.getInstance()).thenReturn(mMediaIpcSrvManager);

        mMediaCommondata = mock(MediaCommonData.class);
        PowerMockito.mockStatic(MediaCommonData.class);
        when(MediaCommonData.getMediaCommonData()).thenReturn(mMediaCommondata);

        mUsbManager = new UsbManager(Constants.SourceType.USB1, Constants.ServiceType.USB_MSC1, "1");

        setReflectPrivateFinalField("mDatabaseManager").set(mUsbManager, mDatabaseManager);
        mMediaIndexingStatus = mock(MediaIndexingStatus.class);
        setReflectPrivateField("mMediaIndexingStatus").set(mUsbManager, mMediaIndexingStatus);

        mServiceConnection = mock(IServiceConnection.class);
        mBrowseList = mock(BrowseList.class);
        mUsbScannerInterface = mock(UsbScannerInterface.class);

        setReflectPrivateField("mUsbScannerInterface").set(mUsbManager, mUsbScannerInterface);
        mUsbMusicPlayer = mock(UsbMusicPlayer.class);
        setReflectPrivateFinalField("mUsbMusicPlayer").set(mUsbManager, mUsbMusicPlayer);
        mMediaMetaData = mock(MediaMetaData.class);
        setReflectPrivateField("mMediaMetaData").set(mUsbManager, mMediaMetaData);

        mScanInfo = mock(ScanInfo.class);

        mStorageVolueInfoId = mock(StorageVolumeInfo.Id.class);

        mContentInfo = mock(ContentInfo.class);
        mBrowseContext = mock(BrowseContext.class);
    }

    /**
     * @brief Method to test start method.
     * @exception IllegalAccessException: Handles unhandled IllegalAccessException
     * @exception NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    @Test
    public void test_start() throws NoSuchFieldException, IllegalAccessException {

        setReflectPrivateFinalField("mSourceStateInfo").set(mUsbManager, mSourceStateInfo);
        setReflectPrivateFinalField("mDatabaseManager").set(mUsbManager, mDatabaseManager);

        setReflectPrivateFinalField("mConnectionStatus").set(mUsbManager, 1);
        mUsbManager.start(mSourceNotifications);

        setReflectPrivateFinalField("mConnectionStatus").set(mUsbManager, 1);
        MediaListItem mediaListItem = mock(MediaListItem.class);
        mMediaList.add(mediaListItem);

        setReflectPrivateFinalField("mMediaList").set(mUsbManager, mMediaList);

        when(mMediaIndexingStatus.getIndexingProgress()).thenReturn(1);
        when(mDatabaseManager.getShuffleStatus(anyInt())).thenReturn(1);
        mUsbManager.start(mSourceNotifications);

        setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        mUsbManager.start(mSourceNotifications);
    }

    /**
     * @brief Method to test get connection status.
     */
    @Test
    public void test_getConnectionStatus() throws Exception {
        assertNotNull(mUsbManager.getConnectionStatus(mContext));
    }

    /**
     * @brief Method to test initialisation logic.
     */
    @Test
    public void test_init() throws Exception {
        Mockito.when(mContext.getResources()).thenReturn(mResources);
        Mockito.when(mResources.getDisplayMetrics()).thenReturn(mDisplayMatrics);
        mUsbManager.init(mContext, mServiceConnection);
    }

    /**
     * @brief Method to test stop method.
     */
    @Test
    public void test_stop() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        setReflectPrivateFinalField("mDatabaseManager").set(mUsbManager, mDatabaseManager);
        setReflectPrivateFinalField("mConnectionStatus").set(mUsbManager, 1);
        mUsbManager.stop();
    }

    /**
     * @brief Method to test get availability status.
     */
    @Test
    public void test_getAvailabilityStatus() {
        int availabilityStatus = mUsbManager.getAvailabilityStatus();
        assertEquals(Constants.AvailabilityStatus.AVAILABLE, availabilityStatus);
    }

    /**
     * @brief Method to test get current tracking info.
     */
    @Test
    public void test_getCurrentTrackInfo() throws NoSuchFieldException, IllegalAccessException {

        MediaListItem mediaListItem = mock(MediaListItem.class);
        mMediaListItems.add(mediaListItem);
        mMediaMetaData = mock(MediaMetaData.class);
        setReflectPrivateField("mMediaList").set(mUsbManager, mMediaListItems);
        setReflectPrivateField("mMediaMetaData").set(mUsbManager, mMediaMetaData);
        TrackInfo trackInfo = mUsbManager.getCurrentTrackInfo();
        assertNotNull(trackInfo);
    }

    /**
     * @brief Method to test get current tracking info.
     */
    @Test
    public void test_getCurrentTrackInfoNullCase() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mMediaList").set(mUsbManager, mMediaListItems);

        TrackInfo trackInfo = mUsbManager.getCurrentTrackInfo();
        assertNull(trackInfo);
    }

    /**
     * @brief Method to test play song.
     */
    @Test
    public void test_playPausedState() throws Exception {
        MediaListItem mediaListItem = mock(MediaListItem.class);
        mMediaListItems.add(mediaListItem);
        setReflectPrivateField("mMediaList").set(mUsbManager, mMediaListItems);
        setReflectPrivateFinalField("mUsbMusicPlayer").set(mUsbManager, mUsbMusicPlayer);

        when(mUsbMusicPlayer.isSourceSet()).thenReturn(true);
        mUsbManager.play();
    }

    /**
     * @brief Method to test play song.
     */
    @Test
    public void test_playState() throws Exception {

        MediaListItem mediaListItem = mock(MediaListItem.class);
        mMediaListItems.add(mediaListItem);
        setReflectPrivateField("mMediaList").set(mUsbManager, mMediaListItems);
        setReflectPrivateFinalField("mUsbMusicPlayer").set(mUsbManager, mUsbMusicPlayer);

        when(mUsbMusicPlayer.isSourceSet()).thenReturn(false);
        setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        mUsbManager.play();
        setReflectPrivateField("mSourceNotifications").set(mUsbManager, null);
        mUsbManager.play();
    }

    /**
     * @brief Method to test  isCurrentPlayingList.
     */
    @Test
    public void test_isCurrentPlayingList() throws Exception {
        mUsbManager.isCurrentPlayingList(mBrowseContext);
    }

    /**
     * @brief Method to test pause song.
     */
    @Test
    public void test_pause() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        mUsbManager.pause();
    }

    /**
     * @brief Method to test skip to pevious song.
     */
    @Test
    public void test_skip_prev() throws Exception {
        mUsbManager.skip(Constants.SkipDirection.PREV, 1);

        setReflectPrivateField("mShuffleStatus").set(mUsbManager, 1);

        List<Integer> mMediaShuffleList = new ArrayList<>();
        mMediaShuffleList.add(1);
        setReflectPrivateField("mMediaShuffleList").set(mUsbManager, mMediaShuffleList);
        mUsbManager.skip(Constants.SkipDirection.NEXT, 1);
    }

    /**
     * @brief Method to test skip to next song.
     */
    @Test
    public void test_skip_next() throws Exception {
        mUsbManager.skip(Constants.SkipDirection.NEXT, Constants.DEFAULT_INT_VALUE_ZERO);
    }

    /**
     * @brief Method to test skip to next song.
     */
    @Test
    public void test_skip_invalidInput() throws Exception {
        int direction = 3;
        mUsbManager.skip(direction, Constants.DEFAULT_INT_VALUE_ZERO);
    }

    /**
     * @brief Method to test jump to required position.
     */
    @Test
    public void test_jumpToPosition() throws NoSuchFieldException, IllegalAccessException {
        when(mUsbMusicPlayer.isSourceSet()).thenReturn(true);
        mUsbManager.jumpToPosition(10);
        when(mUsbMusicPlayer.isSourceSet()).thenReturn(false);
        mUsbManager.jumpToPosition(10);
    }


    /**
     * @brief Method to test get play status.
     */
    @Test
    public void test_getPlayStatus() throws Exception {
        assertEquals(false, mUsbManager.getPlayStatus());
    }

    /**
     * @brief Method to test get USB1 RootPath.
     */
    @Test
    public void test_destroy() throws Exception {
        Whitebox.setInternalState(mUsbManager, "mServiceConnection", mServiceConnection);
        mUsbManager.destroy();
    }

    /**
     * @brief Method to test exitList
     */
    @Test
    public void test_exitList() {
        mUsbManager.exitList();
    }

    /**
     * @brief Method to test getRootFolderListSize
     */
    @Test
    public void test_getRootFolderListSize() {
        mUsbManager.getRootFolderListSize();
    }

    /**
     * @brief Method to test resume
     */
    @Test
    public void test_resume() {
        mUsbManager.resume();
    }

    /**
     * @brief Method to test notifyLastSeekProgress
     */
    @Test
    public void test_notifyLastSeekProgress() {
        Whitebox.setInternalState(mUsbManager, "mSourceNotifications", mSourceNotifications);
        mUsbManager.notifyLastSeekProgress();
        Whitebox.setInternalState(mUsbManager, "mSourceNotifications", (Object[]) null);
        mUsbManager.notifyLastSeekProgress();
    }

    /**
     * @brief Method to test  deviceLanguageChanged
     */
    @Test
    public void test_deviceLanguageChanged() {
        Whitebox.setInternalState(mUsbManager, "mSourceNotifications", mSourceNotifications);
        mUsbManager.deviceLanguageChanged();
        Whitebox.setInternalState(mUsbManager, "mSourceNotifications", (Object[]) null);
        mUsbManager.deviceLanguageChanged();
    }

    /**
     * @brief Method to test get current source.
     */
    @Test
    public void test_getCurrentSource() throws Exception {
        mUsbManager.getCurrentSource();
        assertEquals(Constants.SourceType.USB1, mUsbManager.getCurrentSource());
    }

    /**
     * @brief Method to test device attached call.
     */
    @Test
    public void test_deviceAttached() throws Exception {

        mUsbManager.deviceAttached("abc");

        HandlerThread mPlaybackHandlerThread = mock(HandlerThread.class);

        when(mPlaybackHandlerThread.getState()).thenReturn(Thread.State.NEW, Thread.State.TERMINATED);
        mUsbManager.deviceAttached("abc");
        mUsbManager.deviceAttached("abc");

        Field mPlaybackHandler = mUsbManager.getClass().getDeclaredField("mPlaybackHandler");
        mPlaybackHandler.setAccessible(true);
        Object obj = mPlaybackHandler.get(mUsbManager);
        Method method = obj.getClass().getDeclaredMethod("handleMessage", Message.class);
        method.setAccessible(true);
        MediaListItem mediaListItem = mock(MediaListItem.class);
        MediaListItem mediaListItem1 = mock(MediaListItem.class);
        MediaListItem mediaListItem2 = mock(MediaListItem.class);
        mMediaList.add(mediaListItem);
        mMediaList.add(mediaListItem);
        mMediaList.add(mediaListItem2);
        setReflectPrivateFinalField("mMediaList").set(mUsbManager, mMediaList);
        when(mediaListItem.getId()).thenReturn(1);
        when(mediaListItem.getFilePath()).thenReturn("C://filepath");
        setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        when(mUsbScannerInterface.validateFilePath("C://filepath")).thenReturn(true);
        Message message = new Message();
        message.what = Constants.SET_SONG_TO_PLAYER;
        method.invoke(obj, message);
        setReflectPrivateField("mMediaMetaData").set(mUsbManager, mMediaMetaData);
        when(mUsbMusicPlayer.setSourceToPlayer(null)).thenReturn(true);
        method.invoke(obj, message);
        setReflectPrivateField("mCurrentPlayStatus").set(mUsbManager, -1);
        message.what = Constants.SKIP_ON_COMPLETION;
        method.invoke(obj, message);
        when(mUsbScannerInterface.isResumePlaybackNeeded()).thenReturn(true);
        mUsbManager.deviceAttached("");

    }

    /**
     * @brief Method to test device detached call.
     */
    @Test
    public void test_deviceDetached() throws Exception {
        setReflectPrivateFinalField("mDatabaseManager").set(mUsbManager, mDatabaseManager);
        setReflectPrivateFinalField("mMediaIndexingStatus").set(mUsbManager, mMediaIndexingStatus);
        setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        when(mDatabaseManager.setShuffleStatus(3, Constants.ShuffleStatus.SHUFFLE_OFF))
                .thenReturn((long) 4);
        Mockito.when(mMediaCommondata.getCurrentActiveUsbPortId(2)).thenReturn(String.valueOf(1));
        mUsbManager.deviceDetached("abc");
        verify(mSourceNotifications, times(1))
                .notifyIndexingStatus(mMediaIndexingStatus);

    }

    /**
     * @brief Method to test device detached call.
     */
    @Test
    public void test_deviceDetached_NullArgument() throws Exception {
        try {
            setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
            setReflectPrivateFinalField("mDatabaseManager").set(mUsbManager, mDatabaseManager);
        } catch (IllegalAccessException e) {
            TraceLog.exceptionLog("Illegal Access Exception:", e);
        } catch (NoSuchFieldException e) {
            TraceLog.exceptionLog("No Such Field Exception:", e);
        }
        mUsbManager.deviceDetached(null);
    }

    /**
     * @brief Method to test when error is occurred.
     */
    @Test
    public void test_onError() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        setReflectPrivateField("mConnectionStatus").set(mUsbManager, 1);
        mUsbManager.onError(1);
    }

    /**
     * @brief Method to test when error is occurred.
     */
    @Test
    public void test_onError_InvalidArgument() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        mUsbManager.onError(-5);
    }

    /**
     * @brief Method to test onPrepared event.
     */
    @Test
    public void test_onPrepared() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        mUsbManager.onPrepared();

    }

    /**
     * @brief Method to test onCompleted event.
     */
    @Test
    public void test_onCompleted() throws Exception {

        mUsbManager.onCompleted();
        setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);

        mUsbManager.onCompleted();
        setReflectPrivateField("mConnectionStatus").set(mUsbManager, 1);
        mUsbManager.onCompleted();
    }

    /**
     * @brief Method to test notifying seek change.
     */
    @Test
    public void test_notifySeekChange() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        when(mMediaMetaData.getAlbumSongDuration()).thenReturn("0");
        mUsbManager.notifySeekChange(100);

    }

    /**
     * @brief Method to test notifying seek change.
     */
    @Test
    public void test_notifySeekChange_InvalidArgument() throws Exception {
        mUsbManager.notifySeekChange(-5);
    }

    /**
     * @brief Method to test  seek method.
     */
    @Test
    public void testSeek() throws Exception {
        SeekInfo seekInfo = mock(SeekInfo.class);

        MediaListItem mediaListItem = mock(MediaListItem.class);
        MediaListItem mediaListItem1 = mock(MediaListItem.class);
        MediaListItem mediaListItem2 = mock(MediaListItem.class);
        mMediaList.add(mediaListItem);
        mMediaList.add(mediaListItem1);
        mMediaList.add(mediaListItem2);
        setReflectPrivateFinalField("mMediaList").set(mUsbManager, mMediaList);

        setReflectPrivateField("mMediaMetaData").set(mUsbManager, mMediaMetaData);
        mUsbManager.seek(seekInfo);
        when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(true);
        when(seekInfo.getSeekDirection()).thenReturn(FAST_REWIND);
        when(mUsbMusicPlayer.getCurrentProgress()).thenReturn(1);
        mUsbManager.seek(seekInfo);
        mUsbManager.seek(null);
    }

    /**
     * @brief Method to test get album art
     */
    @Test
    public void test_getCurrentAlbumArt() throws Exception {
        mUsbManager.getCurrentAlbumArt();
    }

    /**
     * @brief Method to test getSourceStateInfo method.
     */
    @Test
    public void test_sourceStateInfo() throws RemoteException {
        Assert.assertNotNull(mUsbManager.getSourceStateInfo());
    }

    /**
     * @brief Method to test get Error status method.
     */
    @Test
    public void test_getErrorStatus() throws RemoteException {
        assertEquals(-1, mUsbManager.getErrorStatus());
    }

    /**
     * @brief Method to test get repeat status method.
     */
    @Test
    public void test_getRepeatStatus() {
        try {
            setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
            setReflectPrivateFinalField("mDatabaseManager").set(mUsbManager, mDatabaseManager);
        } catch (IllegalAccessException e) {
            TraceLog.exceptionLog("Illegal Access Exception:", e);
        } catch (NoSuchFieldException e) {
            TraceLog.exceptionLog("No Such Field Exception:", e);
        }
        when(mDatabaseManager.getRepeatStatus(3)).thenReturn(0);
        assertEquals(0, mUsbManager.getRepeatStatus());

    }

    /**
     * @brief Method to test getDeviceName.
     */
    @Test
    public void test_getDeviceName() {
        mUsbManager.getDeviceName();
    }

    /**
     * @brief Method to test set repeat status repeat off.
     */
    @Test
    public void test_setRepeatStatus_Off() {
        try {
            setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
            setReflectPrivateFinalField("mDatabaseManager").set(mUsbManager, mDatabaseManager);
        } catch (IllegalAccessException e) {
            TraceLog.exceptionLog("Illegal Access Exception:", e);
        } catch (NoSuchFieldException e) {
            TraceLog.exceptionLog("No Such Field Exception:", e);
        }
        mUsbManager.setRepeatStatus(Constants.RepeatStatus.REPEAT_OFF);
        Mockito.verify(mSourceNotifications, atLeastOnce()).notifyRepeatStatus(Constants.RepeatStatus.REPEAT_OFF);
    }

    /**
     * @brief Method to test set repeat status repeat one.
     */
    @Test
    public void test_setRepeatStatus_One() {
        try {
            setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
            setReflectPrivateFinalField("mDatabaseManager").set(mUsbManager, mDatabaseManager);
        } catch (IllegalAccessException e) {
            TraceLog.exceptionLog("Illegal Access Exception:", e);
        } catch (NoSuchFieldException e) {
            TraceLog.exceptionLog("No Such Field Exception:", e);
        }
        mUsbManager.setRepeatStatus(Constants.RepeatStatus.REPEAT_ONE);
        Mockito.verify(mSourceNotifications, atLeastOnce()).notifyRepeatStatus(Constants.RepeatStatus.REPEAT_ONE);

    }

    /**
     * @brief Method to test set repeat status not supported.
     */
    @Test
    public void test_setRepeatStatus_NotSupported() {
        try {
            setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
            setReflectPrivateFinalField("mDatabaseManager").set(mUsbManager, mDatabaseManager);
        } catch (IllegalAccessException e) {
            TraceLog.exceptionLog("Illegal Access Exception:", e);
        } catch (NoSuchFieldException e) {
            TraceLog.exceptionLog("No Such Field Exception:", e);
        }
        mUsbManager.setRepeatStatus(Constants.RepeatStatus.NOT_SUPPORTED);
        Mockito.verify(mSourceNotifications, atLeastOnce()).notifyRepeatStatus(Constants.RepeatStatus.NOT_SUPPORTED);
    }

    /**
     * @brief Method to test set repeat status repeat all.
     */
    @Test
    public void test_setRepeatStatus_All() {
        try {
            setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
            setReflectPrivateFinalField("mDatabaseManager").set(mUsbManager, mDatabaseManager);
        } catch (IllegalAccessException e) {
            TraceLog.exceptionLog("Illegal Access Exception:", e);
        } catch (NoSuchFieldException e) {
            TraceLog.exceptionLog("No Such Field Exception:", e);
        }
        mUsbManager.setRepeatStatus(Constants.RepeatStatus.REPEAT_ALL);
        Mockito.verify(mSourceNotifications, atLeastOnce()).notifyRepeatStatus(Constants.RepeatStatus.REPEAT_ALL);
    }

    /**
     * @brief Method to test get shuffle status.
     */
    @Test
    public void test_getShuffleStatus() {
        when(mDatabaseManager.getShuffleStatus(3)).thenReturn(0);
        assertEquals(0, mUsbManager.getShuffleStatus());
    }

    /**
     * @brief Method to test set shuffle status shuffle off.
     */
    @Test
    public void test_setShuffleStatus_Off() {
        try {
            setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
            setReflectPrivateFinalField("mDatabaseManager").set(mUsbManager, mDatabaseManager);
        } catch (IllegalAccessException e) {
            TraceLog.exceptionLog("Illegal Access Exception:", e);
        } catch (NoSuchFieldException e) {
            TraceLog.exceptionLog("No Such Field Exception:", e);
        }
        mUsbManager.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
        Mockito.verify(mSourceNotifications, atLeastOnce()).notifyShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
    }

    /**
     * @brief Method to test set shuffle status shuffle on.
     */
    @Test
    public void test_setShuffleStatus_On() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        setReflectPrivateFinalField("mDatabaseManager").set(mUsbManager, mDatabaseManager);
        mMediaShuffleList = new ArrayList<>();
        MediaListItem mediaListItem = mock(MediaListItem.class);
        mMediaShuffleList.add(mediaListItem);
        setReflectPrivateFinalField("mMediaShuffleList").set(mUsbManager, mMediaShuffleList);
        mUsbManager.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_ON);

    }

    /**
     * @brief Method to test set shuffle status not supported.
     */
    @Test
    public void test_setShuffleStatus_NotSupported() {
        try {
            setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
            setReflectPrivateFinalField("mDatabaseManager").set(mUsbManager, mDatabaseManager);
        } catch (IllegalAccessException e) {
            TraceLog.exceptionLog("Illegal Access Exception:", e);
        } catch (NoSuchFieldException e) {
            TraceLog.exceptionLog("No Such Field Exception:", e);
        }
        mUsbManager.setShuffleStatus(Constants.ShuffleStatus.NOT_SUPPORTED);
        Mockito.verify(mSourceNotifications, atLeastOnce()).notifyShuffleStatus(Constants.ShuffleStatus.NOT_SUPPORTED);
    }

    /**
     * @brief Method to test seek media
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test
    public void test_seek_fastForward() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateFinalField("mUsbMusicPlayer").set(mUsbManager, mUsbMusicPlayer);
        setReflectPrivateFinalField("mMediaMetaData").set(mUsbManager, mMediaMetaData);
        MediaListItem mediaListItem = mock(MediaListItem.class);
        MediaListItem mediaListItem1 = mock(MediaListItem.class);
        MediaListItem mediaListItem2 = mock(MediaListItem.class);
        mMediaList.add(mediaListItem);
        mMediaList.add(mediaListItem1);
        mMediaList.add(mediaListItem2);
        setReflectPrivateFinalField("mMediaList").set(mUsbManager, mMediaList);
        SeekInfo seekInfo = new SeekInfo(1, 3);
        mUsbManager.seek(seekInfo);
    }

    /**
     * @brief Method to test getIndexingStatus with completed status.
     * @exception NoSuchFieldError:  Handles unhandled NoSuchFieldException
     * @exception IllegalAccessException:  Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getIndexingStatus() throws NoSuchFieldException,
            IllegalAccessException {
        setReflectPrivateFinalField("mMediaIndexingStatus").set(mUsbManager, mMediaIndexingStatus);
        assertEquals(mMediaIndexingStatus, mUsbManager.getIndexingStatus());
    }

    /**
     * @brief Method to test startOrStopSearch.
     */
    @Test
    public void test_startOrStopSearch() {
        mUsbManager.startOrStopSearch(1, 1, "");
    }

    /**
     * @brief Method to test play using context method
     * @exception NoSuchFieldException: Handles unhandled NoSuchFieldException
     * @exception IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test
    public void test_playUsingContext() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {

        setReflectPrivateFinalField("mUsbScannerInterface").set(mUsbManager, mUsbScannerInterface);
        MediaListItem mediaListItem = mock(MediaListItem.class);
        MediaListItem mediaListItem1 = mock(MediaListItem.class);
        MediaListItem mediaListItem2 = mock(MediaListItem.class);
        mMediaList.add(mediaListItem);
        mMediaList.add(mediaListItem1);
        mMediaList.add(mediaListItem2);
        setReflectPrivateFinalField("mMediaList").set(mUsbManager, mMediaList);
        when(mUsbScannerInterface.getActiveBrowsingContext()).thenReturn(mBrowseContext);
        when(mBrowseContext.getItemId()).thenReturn("1");

        when(mUsbScannerInterface.getActivePlayingContext()).thenReturn(mBrowseContext);
        when(mBrowseContext.getIsTrackList()).thenReturn(true);
        mUsbManager.playUsingContext(mBrowseContext);
        when(mBrowseContext.getIsTrackList()).thenReturn(false);
        when(mUsbScannerInterface.getPlayListType(anyInt())).thenReturn(Constants.PlaylistType.CATEGORY);
        mUsbManager.playUsingContext(mBrowseContext);

    }

    /**
     * @brief Method to test play using context method
     * @exception NoSuchFieldException: Handles unhandled NoSuchFieldException
     * @exception IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test
    public void test_playUsingContext_nullCase() throws NoSuchFieldException,
            IllegalAccessException {
        setReflectPrivateFinalField("mUsbScannerInterface").set(mUsbManager, mUsbScannerInterface);
        mUsbManager.playUsingContext(null);
        verify(mUsbScannerInterface, times(0)).getActiveBrowsingContext();
    }

    /**
     * @brief Method to test play using context method
     */
    @Test
    public void test_playUsingContextNullCase() {
        mUsbManager.playUsingContext(null);
    }

    /**
     * @brief Method to test get search items size
     */
    @Test
    public void test_getSearchItemSize_nullCase() {
        assertEquals(0, mUsbManager.getSearchItemSize("song", 1));
    }

    /**
     * @brief Method to test get search items size
     * @exception NoSuchFieldException: Handles unhandled NoSuchFieldException
     * @exception IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getSearchItemSize() throws NoSuchFieldException, IllegalAccessException {
        mList = new ArrayList<>();
        mList.add(new BrowseItem("1", "songs", 3));
        setReflectPrivateFinalField("mUsbScannerInterface").set(mUsbManager, mUsbScannerInterface);
        when(mUsbScannerInterface.getSearchItemSize("song", 1)).thenReturn(1);
        when(mBrowseList.getBrowseItemList()).thenReturn(mList);
        assertEquals(1, mUsbManager.getSearchItemSize("song", 1));
    }

    /**
     * @brief Method to test get ABC index
     */
    @Test
    public void test_getAbcIndexTableNullCase() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateFinalField("mUsbScannerInterface").set(mUsbManager, mUsbScannerInterface);
        when(mUsbScannerInterface.getAbcIndexTable()).thenReturn(null);
        assertNull(mUsbManager.getAbcIndexTable());
    }

    /**
     * @brief Method to test get ABC index
     * @exception NoSuchFieldException: Handles unhandled NoSuchFieldException
     * @exception IllegalAccessException: Handles unhandled IllegalAccessException
     */
    @Test
    public void test_getAbcIndexTable() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateFinalField("mUsbScannerInterface").set(mUsbManager, mUsbScannerInterface);
        when(mUsbScannerInterface.getAbcIndexTable()).thenReturn(mSectionIndex);
        assertEquals(mSectionIndex, mUsbManager.getAbcIndexTable());
    }

    /**
     * @brief Method to test updateMountStatus

     */
    @Test
    public void test_updateMountStatus() throws NoSuchFieldException, IllegalAccessException {
        mUsbManager.updateMountStatus(mStorageVolueInfoId, 1);
    }

    public static final int REAL_VALUE = 1;

    /**
     * @brief Method to test on contend update method
     */
    @Test
    public void test_onContentUpdate() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateFinalField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        setReflectPrivateFinalField("mMediaIndexingStatus").set(mUsbManager, mMediaIndexingStatus);
        mUsbManager.onContentUpdate(mContentInfo);
        MediaListItem mediaListItem = mock(MediaListItem.class);
        MediaListItem mediaListItem1 = mock(MediaListItem.class);
        mMediaList.add(mediaListItem);
        mMediaList.add(mediaListItem1);
        setReflectPrivateFinalField("mMediaList").set(mUsbManager, mMediaList);
        when(mUsbScannerInterface.isResumePlaybackNeeded()).thenReturn(true);
        when(mUsbScannerInterface.getPlayListType(10)).thenReturn(0, 1);
        CategoryListItem.Id id = mock(CategoryListItem.Id.class);
        when(mUsbScannerInterface.getLastCategoryFileListId()).thenReturn(id);
        when(mUsbScannerInterface.getCategoryPlaylist(id, 10)).thenReturn(mMediaList);
        when(mUsbScannerInterface.getLastFileIndex()).thenReturn(1);
        when(mUsbScannerInterface.getActivePlayingContext()).thenReturn(mBrowseContext);
        when(mMediaIndexingStatus.getIndexingProgress()).thenReturn(1);
        setReflectPrivateFinalField("mConnectionWaitTimerStarted").set(mUsbManager, true);
        setReflectPrivateFinalField("mConnectionStatus").set(mUsbManager, 1);
        List<StorageVolumeInfo> storageVolumeInfoList = new ArrayList<>();
        StorageVolumeInfo storageVolumeInfo = mock(StorageVolumeInfo.class);
        StorageVolumeInfo storageVolumeInfo1 = mock(StorageVolumeInfo.class);
        storageVolumeInfoList.add(storageVolumeInfo);
        storageVolumeInfoList.add(storageVolumeInfo1);
        when(mUsbScannerInterface.findMountedVolumes()).thenReturn(storageVolumeInfoList);
        when(mUsbScannerInterface.getScanStatus(storageVolumeInfoList.get(0))).thenReturn(4);
        mUsbManager.onContentUpdate(mContentInfo);
        when(mUsbScannerInterface.getFolderPlaylist(
                ContentManager.FOLDERFILELIST_ROOT_ID,
                Constants.BrowseCategory.BROWSE_FOLDER_SONG)).thenReturn(mMediaList);
        when(mUsbScannerInterface.getPlayListType(10)).thenReturn(0, 1);
        setReflectPrivateFinalField("mUsbSourceReady").set(mUsbManager, true);
        mUsbManager.onContentUpdate(mContentInfo);
        when(mUsbScannerInterface.getPlayListType(10)).thenReturn(0, 0);
        FolderFileListItem.Id lastFolderBrowseItemId = mock(FolderFileListItem.Id.class);
        when(mUsbScannerInterface.getLastFolderFileListId()).thenReturn(lastFolderBrowseItemId);
        mUsbManager.onContentUpdate(mContentInfo);
        when(mUsbScannerInterface.getLastBrowseContext()).thenReturn(mBrowseContext);
        when(mUsbScannerInterface.isResumePlaybackNeeded()).thenReturn(false);
        when(mUsbScannerInterface.getFolderPlaylist(
                ContentManager.FOLDERFILELIST_ROOT_ID,
                Constants.BrowseCategory.BROWSE_FOLDER_SONG)).thenReturn(mMediaList);
        mUsbManager.onContentUpdate(mContentInfo);
    }

    /**
     * @brief Method to test onScanInfoUpdated method
     */
    @Test
    public void test_onScanInfoUpdated() throws Exception {
        for (int i = 1; i <= 4; i++) {
            when(mScanInfo.getScanStatus()).thenReturn(i);
            mUsbManager.onScanInfoUpdated(mScanInfo);
        }
    }

    /**
     * @brief Method to test get folder list size
     * @exception IllegalAccessException: Handles unhandled IllegalAccessException
     * @exception NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    @Test
    public void test_getFolderListSize() throws IllegalAccessException, NoSuchFieldException {
        setReflectPrivateFinalField("mUsbScannerInterface").set(mUsbManager, mUsbScannerInterface);
        mUsbManager.getFolderListSize(mBrowseContext);
        Mockito.verify(mUsbScannerInterface, atLeastOnce()).getFolderListSize(mBrowseContext);
    }

    /**
     * @brief Method to test get folder items
     * @exception IllegalAccessException: Handles unhandled IllegalAccessException
     * @exception NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    @Test
    public void test_getFolderItems() throws IllegalAccessException, NoSuchFieldException {
        setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        setReflectPrivateFinalField("mUsbScannerInterface").set(mUsbManager, mUsbScannerInterface);
        when(mUsbScannerInterface.getFolderListItems(mBrowseFilter)).thenReturn(mBrowseList);
        mUsbManager.getFolderItems(mBrowseFilter);
        PowerMockito.verifyStatic(AsyncTask.class);
        ArgumentCaptor<Runnable> runnable = ArgumentCaptor.forClass(Runnable.class);
        AsyncTask.execute(runnable.capture());
        runnable.getValue().run();

    }

    /**
     * @brief Method to test get category list size
     * @exception IllegalAccessException: Handles unhandled IllegalAccessException
     * @exception NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    @Test
    public void test_getCategoryListSize() throws IllegalAccessException, NoSuchFieldException {
        setReflectPrivateFinalField("mUsbScannerInterface").set(mUsbManager, mUsbScannerInterface);
        mUsbManager.getCategoryListSize(mBrowseContext);
        Mockito.verify(mUsbScannerInterface, atLeastOnce()).getCategoryListSize(mBrowseContext);
    }

    /**
     * @brief Method to test get category list items
     * @exception IllegalAccessException: Handles unhandled IllegalAccessException
     * @exception NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    @Test
    public void test_getCategoryListItems() throws IllegalAccessException, NoSuchFieldException {
        setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        setReflectPrivateFinalField("mUsbScannerInterface").set(mUsbManager, mUsbScannerInterface);
        when(mUsbScannerInterface.getCategoryListItems(mBrowseFilter)).thenReturn(mBrowseList);
        mUsbManager.getCategoryListItems(mBrowseFilter);
        PowerMockito.verifyStatic(AsyncTask.class);
        ArgumentCaptor<Runnable> runnable = ArgumentCaptor.forClass(Runnable.class);
        AsyncTask.execute(runnable.capture());
        runnable.getValue().run();
        setReflectPrivateField("mSourceNotifications").set(mUsbManager, null);
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mUsbManager.getClass().getDeclaredField(declarable);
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
        Field field = mUsbManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.set(field, field.getModifiers() & ~Modifier.FINAL);
        return field;
    }

    /**
     * @brief Method to test exitBrowse
     */
    @Test
    public void test_exitBrowse() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateFinalField("mUsbScannerInterface").set(mUsbManager, mUsbScannerInterface);
        mUsbManager.exitBrowse();
        verify(mUsbScannerInterface, times(1)).exitBrowse();
    }

    /**
     * @brief Method to test getCurrentTrackListItems
     */
    @Test
    public void test_getCurrentTrackListItems() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateFinalField("mUsbScannerInterface").set(mUsbManager, mUsbScannerInterface);
        when(mUsbScannerInterface.getCurrentTrackListItems()).thenReturn(mBrowseList);
        setReflectPrivateFinalField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        mUsbManager.getCurrentTrackListItems(1, 2);
        PowerMockito.verifyStatic(AsyncTask.class);
        ArgumentCaptor<Runnable> runnable = ArgumentCaptor.forClass(Runnable.class);
        AsyncTask.execute(runnable.capture());
        runnable.getValue().run();
    }

    /**
     * @brief Method to test updateIndexingStatus
     */
    @Test
    public void test_updateIndexingStatus() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateFinalField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        when(mScanInfo.getScanStatus()).thenReturn(4);
        mUsbManager.updateIndexingStatus(mStorageVolueInfoId, mScanInfo);
        when(mScanInfo.getScanStatus()).thenReturn(1);
        mUsbManager.updateIndexingStatus(mStorageVolueInfoId, mScanInfo);
    }


    /**
     * @brief Method to test saveImage
     */
    @Test
    public void test_saveImage() throws Exception {
        try {
            setReflectPrivateFinalField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
            when(mScanInfo.getScanStatus()).thenReturn(4);
            mUsbManager.updateIndexingStatus(mStorageVolueInfoId, mScanInfo);
            when(mScanInfo.getScanStatus()).thenReturn(1);
            Method privateMethod = mUsbManager.getClass().getDeclaredMethod("saveImage", Bitmap.class);
            privateMethod.setAccessible(true);
            Bitmap bitmap = mock(Bitmap.class);
            privateMethod.invoke(mUsbManager, bitmap);
        } catch (IllegalAccessException | InvocationTargetException e) {
            TraceLog.exceptionLog("Exception", e);
        }
    }

    /**
     * @brief Method to test play on status
     */
    @Test
    public void test_playOnStatus_case1() throws Exception {
        try {
            setReflectPrivateFinalField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
            setReflectPrivateFinalField("mIsFastPlaylistReady").set(mUsbManager, true);
            setReflectPrivateFinalField("mIsPlaybackStarted").set(mUsbManager, false);
            setReflectPrivateFinalField("mUsbSourceReady").set(mUsbManager, true);
            setReflectPrivateFinalField("mConnectionStatus").set(mUsbManager, 1);
            Method privateMethod = mUsbManager.getClass().getDeclaredMethod("playOnStatus");
            privateMethod.setAccessible(true);
            privateMethod.invoke(mUsbManager);
        } catch (IllegalAccessException | InvocationTargetException e) {
            TraceLog.exceptionLog("Exception", e);
        }
    }

    /**
     * @brief Method to test play on status
     */
    @Test
    public void test_playOnStatus_case2() throws Exception {
        try {
            setReflectPrivateFinalField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
            setReflectPrivateFinalField("mIsFastPlaylistReady").set(mUsbManager, true);
            setReflectPrivateFinalField("mIsPlaybackStarted").set(mUsbManager, true);
            setReflectPrivateFinalField("mCurrentSongIndex").set(mUsbManager, 0);
            setReflectPrivateFinalField("mResumeSongIndex").set(mUsbManager, 1);
            setReflectPrivateFinalField("mUsbSourceReady").set(mUsbManager, true);
            setReflectPrivateFinalField("mConnectionStatus").set(mUsbManager, 1);
            Method privateMethod = mUsbManager.getClass().getDeclaredMethod("playOnStatus");
            privateMethod.setAccessible(true);
            MediaListItem mediaListItem = mock(MediaListItem.class);
            mMediaListItems.add(mediaListItem);
            mMediaMetaData = mock(MediaMetaData.class);
            setReflectPrivateField("mMediaList").set(mUsbManager, mMediaListItems);
            setReflectPrivateField("mMediaMetaData").set(mUsbManager, mMediaMetaData);
            TrackInfo trackInfo = mUsbManager.getCurrentTrackInfo();
            privateMethod.invoke(mUsbManager);
        } catch (IllegalAccessException | InvocationTargetException e) {
            TraceLog.exceptionLog("Exception", e);
        }
    }

    /**
     * @brief Method to test updateScreenDimensions
     */
    public void test_updateScreenDimensions() throws Exception {
        try {
            setReflectPrivateFinalField("mContext").set(mUsbManager, mContext);
            Method privateMethod = mUsbManager.getClass().getDeclaredMethod("updateScreenDimensions");
            Mockito.when(mContext.getResources()).thenReturn(mResources);
            Mockito.when(mResources.getDisplayMetrics()).thenReturn(mDisplayMatrics);
            privateMethod.setAccessible(true);
            privateMethod.invoke(mUsbManager);
        } catch (IllegalAccessException | InvocationTargetException e) {
            TraceLog.exceptionLog("Exception", e);
        }
    }

    /**
     * @brief Method to test onAudioModeChange
     */
    @Test
    public void test_onAudioModeChange() throws Exception {
        setReflectPrivateFinalField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        EAudioMode eAudioMode = EAudioMode.On;
        mUsbManager.onAudioModeChange(eAudioMode);
        mUsbManager.onAudioModeChange(EAudioMode.Off);
        mUsbManager.onAudioModeChange(EAudioMode.Unknown);
        mUsbManager.onAudioModeChange(null);
    }

    /**
     * @brief Method to test onSystemStateChange
     */
    @Test
    public void test_onSystemStateChange() throws Exception {
        setReflectPrivateFinalField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        setReflectPrivateFinalField("mMediaConfigManager").set(mUsbManager, mMediaConfigManager);
        when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(true);
        mUsbManager.onSystemStateChange(ESystemState.IDLE);
        when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(false);
        mUsbManager.onSystemStateChange(ESystemState.IDLE);
        mUsbManager.onSystemStateChange(ESystemState.FULL);
        mUsbManager.onSystemStateChange(ESystemState.UNKNOWN);
    }

    /**
     * @brief Method to test onEisStateChange
     */
    @Test
    public void test_onEisStateChange() throws Exception {
        setReflectPrivateFinalField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        mUsbManager.onEisStateChange(EISState.Default);
        mUsbManager.onEisStateChange(EISState.Abnormal);
    }

    /**
     * @brief Method to test getSearchCharacterCandidates
     */
    @Test
    public void test_getSearchCharacterCandidates() throws Exception {
        mUsbManager.getSearchCharacterCandidates();
    }

    /**
     * @brief Method to test getSourceBrowse
     */
    @Test
    public void test_getSourceBrowse() throws Exception {
        assertNotNull(mUsbManager.getSourceBrowse());
    }

    /**
     * @brief Method to test updateMountStatus
     */
    @Test
    public void test_updateElapsedTimeToDb() throws Exception {
        mUsbManager.updateElapsedTimeToDb();
    }

    /**
     * @brief Method to test onScannerInitialized
     */
    @Test
    public void test_onScannerInitialized() throws Exception {
        mUsbManager.onScannerInitialized();
    }

    /**
     * @brief Method to test changeSong
     */
    @Test
    public void test_changeSong() throws Exception {

        Method privateMethod = mUsbManager.getClass().getDeclaredMethod("changeSong", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mUsbManager, 1, 1);
    }

    /**
     * @brief Method to test startConnectionWaitTimer
     */
    @Test
    public void test_startConnectionWaitTimer() throws Exception {
        Method privateMethod = mUsbManager.getClass().getDeclaredMethod("startConnectionWaitTimer");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mUsbManager);
    }

    /**
     * @brief Method to test notifyReady
     */
    @Test
    public void test_notifyReady() throws Exception {

        Method privateMethod = mUsbManager.getClass().getDeclaredMethod("notifyReady");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mUsbManager);
    }

    /**
     * @brief Method to test notifyReady
     */
    @Test
    public void testStartResumePlayBack() throws Exception {
        Method privateMethod = mUsbManager.getClass().getDeclaredMethod("startResumePlayBack");
        privateMethod.setAccessible(true);
        setReflectPrivateField("mConnectionStatus").set(mUsbManager, 1);
        MediaListItem mediaListItem = mock(MediaListItem.class);
        MediaListItem mediaListItem1 = mock(MediaListItem.class);
        MediaListItem mediaListItem2 = mock(MediaListItem.class);
        mMediaList.add(mediaListItem);
        mMediaList.add(mediaListItem1);
        mMediaList.add(mediaListItem2);
        setReflectPrivateFinalField("mMediaList").set(mUsbManager, mMediaList);
        privateMethod.invoke(mUsbManager);
    }

    /**
     * @brief Method to test IsPlaylistReady
     */
    @Test
    public void testIsPlaylistReady() throws Exception {
        Method privateMethod = mUsbManager.getClass().getDeclaredMethod("isPlaylistReady");
        privateMethod.setAccessible(true);
        when(mUsbScannerInterface.getLastBrowseContext()).thenReturn(mBrowseContext);
        setReflectPrivateField("mLastSongId").set(mUsbManager, 1);
        setReflectPrivateField("mConnectionStatus").set(mUsbManager, 1);
        when(mUsbScannerInterface.isResumePlaybackNeeded()).thenReturn(true);
        FolderFileListItem.Id itemID = mock(FolderFileListItem.Id.class);
        when(mUsbScannerInterface.getLastFolderFileListId()).thenReturn(itemID);
        try {
            privateMethod.invoke(mUsbManager);
        } catch (Exception ex) {

        }
        CategoryListItem.Id mItemID = mock(CategoryListItem.Id.class);
        when(mUsbScannerInterface.getPlayListType(0)).thenReturn(1);
        when(mUsbScannerInterface.getLastCategoryFileListId()).thenReturn(mItemID);
        try {
            privateMethod.invoke(mUsbManager);
        } catch (Exception ex) {
        }
        when(mUsbScannerInterface.isResumePlaybackNeeded()).thenReturn(false);
        MediaListItem mediaListItem = mock(MediaListItem.class);
        MediaListItem mediaListItem1 = mock(MediaListItem.class);
        MediaListItem mediaListItem2 = mock(MediaListItem.class);
        mMediaList.add(mediaListItem);
        mMediaList.add(mediaListItem1);
        mMediaList.add(mediaListItem2);
        setReflectPrivateFinalField("mMediaList").set(mUsbManager, mMediaList);

        when(mUsbScannerInterface.getFolderPlaylist(
                ContentManager.FOLDERFILELIST_ROOT_ID,
                Constants.BrowseCategory.BROWSE_FOLDER_SONG)).thenReturn(mMediaList);

        when(mUsbScannerInterface.getActivePlayingContext()).thenReturn(mBrowseContext);
        when(mUsbScannerInterface.getSongIndexFromId(anyInt())).thenReturn(4);
        assertEquals(privateMethod.invoke(mUsbManager), true);
    }

    /**
     * @brief Method to test getCurrentTrackListSize
     */
    @Test
    public void test_getCurrentTrackListSize() throws Exception {

        mUsbManager.getCurrentTrackListSize();
    }

    /**
     * @brief Method to test forceStopService
     */
    @Test
    public void test_forceStopService() throws Exception {

        mUsbManager.forceStopService();

    }

    /**
     * @brief Method to test selectRootFolderItem
     */
    @Test
    public void test_selectRootFolderItem() throws Exception {

        mUsbManager.selectRootFolderItem(1);

    }


    /**
     * @brief Method to test setSongToPlayer
     */
    @Test(expected = Exception.class)
    public void test_setSongToPlayer() throws Exception {
        setReflectPrivateFinalField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        Field mScannerHandler = mUsbManager.getClass().getDeclaredField("mScannerHandler");
        mScannerHandler.setAccessible(true);
        Object obj = mScannerHandler.get(mUsbManager);
        Method handlerMethod = obj.getClass().getDeclaredMethod("handleMessage", Message.class);
        handlerMethod.setAccessible(true);
        Message msg = new Message();
        msg.what = 26;
        msg.arg1 = 6;
        MediaListItem mediaListItem = mock(MediaListItem.class);
        MediaListItem mediaListItem1 = mock(MediaListItem.class);
        MediaListItem mediaListItem2 = mock(MediaListItem.class);
        mMediaList.add(mediaListItem);
        mMediaList.add(mediaListItem1);
        mMediaList.add(mediaListItem2);
        setReflectPrivateFinalField("mMediaList").set(mUsbManager, mMediaList);
        when(mediaListItem.getFilePath()).thenReturn("StringUrl");
        handlerMethod.invoke(obj, msg);
        handlerMethod.invoke(obj, msg);
        msg.arg1 = 5;
        handlerMethod.invoke(obj, msg);

    }

    /**
     * @brief Method to test show ipc on start
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Start() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        setReflectPrivateField("mSourceType").set(mUsbManager, Constants.SourceType.USB1);
        setReflectPrivateFinalField("mSourceStateInfo").set(mUsbManager, mSourceStateInfo);
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.READY);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        TrackInfo trackInfo = new TrackInfo(mediaMetaData, 0, 0);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mUsbManager, Constants.IpcNotificationType.IPC_DEFAULT, trackInfo);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce())
                .notifyAudioStatus(IpcManagerConstants.MediaInfoCode.USB1);
    }

    /**
     * @brief Method to test show ipc for no device
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Device_Disconnected() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        setReflectPrivateField("mSourceType").set(mUsbManager, Constants.SourceType.USB1);
        setReflectPrivateFinalField("mSourceStateInfo").set(mUsbManager, mSourceStateInfo);
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.DEVICE_DISCONNECTED);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(false);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        TrackInfo trackInfo = new TrackInfo(mediaMetaData, 0, 0);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mUsbManager, Constants.IpcNotificationType.IPC_DEFAULT, trackInfo);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce()).notifyAudioStatus(IpcManagerConstants.MediaInfoCode.USB1);
    }

    /**
     * @brief Method to test show ipc for device disconnected for model wl mx
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Device_Disconnected_WLMX() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        setReflectPrivateField("mSourceType").set(mUsbManager, Constants.SourceType.USB1);
        setReflectPrivateFinalField("mSourceStateInfo").set(mUsbManager, mSourceStateInfo);
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.DEVICE_DISCONNECTED);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(true);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        TrackInfo trackInfo = new TrackInfo(mediaMetaData, 0, 0);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mUsbManager, Constants.IpcNotificationType.IPC_DEFAULT, trackInfo);
    }

    /**
     * @brief Method to test show ipc for track change for model wl mx
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Track_Change() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        setReflectPrivateField("mSourceType").set(mUsbManager, Constants.SourceType.USB1);
        setReflectPrivateFinalField("mSourceStateInfo").set(mUsbManager, mSourceStateInfo);
        setReflectPrivateFinalField("mMediaConfigManager").set(mUsbManager, mMediaConfigManager);
        String trackName = "dancing";
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.READY);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(false);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels())).thenReturn(false);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        mediaMetaData.setAlbumSongName(trackName);
        TrackInfo trackInfo = new TrackInfo(mediaMetaData, 0, 0);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mUsbManager, Constants.IpcNotificationType.IPC_TRACK, trackInfo);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce()).notifyAudioStatus(IpcManagerConstants.MediaInfoCode.USB1, trackName);
    }

    /**
     * @brief Method to test show ipc for track change for model wl mx
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Track_Change_Wl_MX() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        setReflectPrivateField("mSourceType").set(mUsbManager, Constants.SourceType.USB1);
        setReflectPrivateFinalField("mSourceStateInfo").set(mUsbManager, mSourceStateInfo);
        setReflectPrivateFinalField("mMediaConfigManager").set(mUsbManager, mMediaConfigManager);
        String artistName = "AbaAba";
        String trackName = "dancing";
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.READY);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(true);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels())).thenReturn(false);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        mediaMetaData.setArtist(artistName);
        mediaMetaData.setAlbumSongName(trackName);
        TrackInfo trackInfo = new TrackInfo(mediaMetaData, 0, 0);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mUsbManager, Constants.IpcNotificationType.IPC_TRACK, trackInfo);
    }

    /**
     * @brief Method to test show ipc for track change for model bev ducato
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Track_Change_Bev_Ducato() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        setReflectPrivateField("mSourceType").set(mUsbManager, Constants.SourceType.USB1);
        setReflectPrivateFinalField("mSourceStateInfo").set(mUsbManager, mSourceStateInfo);
        setReflectPrivateFinalField("mMediaConfigManager").set(mUsbManager, mMediaConfigManager);
        String artistName = "AbaAba";
        String albumName = "new";
        String trackName = "dancing";
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.READY);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(false);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels())).thenReturn(true);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        mediaMetaData.setArtist(artistName);
        mediaMetaData.setAlbumName(albumName);
        mediaMetaData.setAlbumSongName(trackName);
        TrackInfo trackInfo = new TrackInfo(mediaMetaData, 0, 0);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mUsbManager, Constants.IpcNotificationType.IPC_TRACK, trackInfo);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce())
                .notifyAudioStatus(IpcManagerConstants.MediaInfoCode.USB1, artistName, albumName, trackName);
    }

    /**
     * @brief Method to test show ipc for track change for Mca Renegade
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Track_Change_Mca_Renagade() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        setReflectPrivateField("mSourceType").set(mUsbManager, Constants.SourceType.USB1);
        setReflectPrivateFinalField("mSourceStateInfo").set(mUsbManager, mSourceStateInfo);
        setReflectPrivateFinalField("mMediaConfigManager").set(mUsbManager, mMediaConfigManager);
        String trackName = "dancing";
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.READY);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(false);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels())).thenReturn(false);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        mediaMetaData.setAlbumSongName(trackName);
        TrackInfo trackInfo = new TrackInfo(mediaMetaData, 0, 0);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mUsbManager, Constants.IpcNotificationType.IPC_TRACK, trackInfo);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce())
                .notifyAudioStatus(IpcManagerConstants.MediaInfoCode.USB1, trackName);
    }

    /**
     * @brief Method to test show ipc for track change for Mca Renegade
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Track_Change_Mca_Renagade_null_track() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        setReflectPrivateField("mSourceType").set(mUsbManager, Constants.SourceType.USB1);
        setReflectPrivateFinalField("mSourceStateInfo").set(mUsbManager, mSourceStateInfo);
        setReflectPrivateFinalField("mMediaConfigManager").set(mUsbManager, mMediaConfigManager);
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.READY);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(false);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels())).thenReturn(false);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        mediaMetaData.setSongUrl("mysong/HelloSong.mp4");
        mediaMetaData.setAlbumSongName(null);
        TrackInfo trackInfo = new TrackInfo(mediaMetaData, 0, 0);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mUsbManager, Constants.IpcNotificationType.IPC_TRACK, trackInfo);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce())
                .notifyAudioStatus(IpcManagerConstants.MediaInfoCode.USB1, "HelloSong");
    }

    /**
     * @brief Method to test show ipc for device disconnected for model wl mx
     * @throws Exception : Handles exception
     */
    @Test
    public void test_clearIpc_audio_on_error() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        setReflectPrivateField("mESystemState").set(mUsbManager, mESystemState);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getMcaBaseModels())).thenReturn(true);
        String methodName = "clearIpcAudioOnError";
        setReflectPrivateMethod(methodName).invoke(mUsbManager);
        Mockito.verify(mMediaConfigManager, atLeastOnce()).validateVehicleModel(Constants.getMcaBaseModels());
    }

    /**
     * @brief Method to test get serial number.
     */
    @Test
    public void test_getSerialNumber() {
        assertEquals("", mUsbManager.getSerialNumber());
    }


    /**
     * @brief Method to test pause song.
     */
    @Test
    public void test_pause_lastSongStop() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        setReflectPrivateField("mShuffleStatus").set(mUsbManager, Constants.ShuffleStatus.SHUFFLE_OFF);
        setReflectPrivateField("mCurrentPlayStatus").set(mUsbManager, Constants.PlayStatus.STOP);
        mUsbManager.pause();
        verify(mSourceNotifications, never()).notifyPlayStatus(anyInt());
    }

    /**
     * @brief Method to test pause song.
     */
    @Test
    public void test_pause_lastSongPlay() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        setReflectPrivateField("mShuffleStatus").set(mUsbManager, Constants.ShuffleStatus.SHUFFLE_OFF);
        setReflectPrivateField("mCurrentPlayStatus").set(mUsbManager, Constants.PlayStatus.PLAY);
        mUsbManager.pause();
        verify(mSourceNotifications).notifyPlayStatus(anyInt());
    }

    /**
     * @brief Method to test pause song.
     */
    @Test
    public void test_pause_lastSong() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mUsbManager, mSourceNotifications);
        setReflectPrivateField("mShuffleStatus").set(mUsbManager, Constants.ShuffleStatus.SHUFFLE_OFF);
        setReflectPrivateField("mCurrentPlayStatus").set(mUsbManager, Constants.PlayStatus.STOP);
        for (int i = 0; i < 5; i++) {
            mMediaList.add(mock(MediaListItem.class));
        }
        setReflectPrivateField("mMediaList").set(mUsbManager, mMediaList);
        setReflectPrivateField("mCurrentSongIndex").set(mUsbManager, 2);
        mUsbManager.pause();
        verify(mSourceNotifications).notifyPlayStatus(anyInt());
    }

    /**`
     * @brief Method for reflection of private method with parameter
     * @param name : Name of method to be used reflection
     * @param parameterTypes : Types of parameter in the method
     * @return Method : reflection of the method
     * @throws Exception : Handles unhandled exception
     */
    public Method setReflectPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mUsbManager.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mUsbManager = null;

    }
}
