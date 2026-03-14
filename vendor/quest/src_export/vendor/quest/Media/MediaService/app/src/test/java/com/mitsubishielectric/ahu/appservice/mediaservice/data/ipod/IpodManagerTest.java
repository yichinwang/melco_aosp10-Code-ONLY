/**
 * @file        IpodManagerTest.java
 * @brief       This file contains the Junit test cases for IpodManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.ipod;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ScanInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.StorageVolumeInfo;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.IServiceConnection;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.ISourceNotifications;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaAudioManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaCommonData;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConfigManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConnectionManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaIpcSrvManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.SourceNotifications;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodServiceCallBacks;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodServiceInterface;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodServiceListener;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.MediaIpodDevice;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import static com.mitsubishielectric.ahu.lib.ipodserviceinterface.constants.IpodServiceConstants.TAG_IPOD_SERVICE_CLASS_NAME;
import static com.mitsubishielectric.ahu.lib.ipodserviceinterface.constants.IpodServiceConstants.TAG_IPOD_SERVICE_PACKAGE_NAME;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.BrowseCategory.BROWSE_TRACKS;
import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MediaAudioManager.class, IipodServiceCallBacks.Stub.class, LogUtility.class,
        MediaIpcSrvManager.class, MediaConfigManager.class, ESystemState.class, AsyncTask.class})
public class IpodManagerTest {

    /**
     * Variable to keep IpodManager
     */
    private IpodManager mIpodManager;

    /**
     * Variable store mock object of BrowseList
     */
    @Mock
    private MediaIndexingStatus mMediaIndexingStatus;

    /**
     * Variable to keep Context
     */
    @Mock
    private Context mContext;

    /**
     * Mock of ScanInfo class.
     */
    @Mock
    private ScanInfo mScanInfo;

    /**
     * Variable store mock object of BrowseFilter
     */
    @Mock
    private BrowseFilter mBrowseFilter;

    /**
     * Member variable for keeping the instance of BrowseContext
     */
    @Mock
    private BrowseContext mBrowseContext;

    /**
     * Variable to keep mock object of SourceNotifications
     */
    @Mock
    private SourceNotifications mSourceNotifications;

    /**
     * Variable to keep album art path.
     */
    private String mAlbumArtPath = "album_art_path";

    /**
     * Mock of StorageVolumeInfo.Id class.
     */
    @Mock
    private StorageVolumeInfo.Id mStorageVolueInfoId;

    /**
     * Variable store mock object of Intent
     */
    private List<AbcSectionIndex> mAbcSectionIndexList;

    /**
     * Variable to keep mock object of TrackInfo
     */
    @Mock
    private TrackInfo mTrackInfo;

    /**
     * Variable to keep mock object of SourceStateInfo
     */
    @Mock
    private SourceStateInfo mSourceStateInfo;

    /**
     * Variable to keep mock object of SeekInfo
     */
    @Mock
    private SeekInfo mSeekInfo;

    /**
     * Variable store mock object of BrowseList
     */
    @Mock
    private BrowseList mBrowseList;

    /**
     * Variable store mock object of ServiceConnection
     */
    @Mock
    private ServiceConnection mIpodServiceConnection;

    /**
     * Variable to keep mock object of MediaIpodInterface
     */
    @Mock
    private MediaIpodInterface mMediaIpodInterface;

    /**
     * Variable to keep mock object of MediaIpodDevice
     */
    @Mock
    private MediaIpodDevice mMediaIpodDevice;

    /**
     * Variable to keep mock object of Intent
     */
    @Mock
    private Intent mIntent;

    /**
     * Variable to keep seriel number
     */
    private String mSerielNumber = "serial number";

    /**
     * Variable store mock object of IServiceConnection
     */
    @Mock
    private IServiceConnection mIServiceConnection;

    /**
     * Variable store mock object of IipodServiceInterface
     */
    @Mock
    private IipodServiceInterface mIpodServiceInterface;

    /**
     * Instance of IipodServiceCallBacks
     */
    @Mock
    IipodServiceCallBacks mIpodServiceCallBacks;

    /**
     * Member variable for keeping ESystemState.
     */
    @Mock
    private ESystemState mESystemState;

    /**
     * Instance of mMediaIpcSrvManager class
     */
    MediaIpcSrvManager mMediaIpcSrvManager;

    /**
     * Member variable for keeping instance of MediaConfigManager class
     */
    MediaConfigManager mMediaConfigManager;

    /**
     * @brief Method to initialise all object
     */
    @Before
    public void setup() {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(AsyncTask.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mMediaConfigManager = PowerMockito.mock(MediaConfigManager.class);
        PowerMockito.mockStatic(MediaConfigManager.class);
        when(MediaConfigManager.getInstance()).thenReturn(mMediaConfigManager);
        mMediaIpcSrvManager = mock(MediaIpcSrvManager.class);
        PowerMockito.mockStatic(MediaIpcSrvManager.class);
        when(MediaIpcSrvManager.getInstance()).thenReturn(mMediaIpcSrvManager);
        mIpodManager = new IpodManager(Constants.SourceType.USB1, Constants.ServiceType.IPOD1, "1");
        PowerMockito.mockStatic(IipodServiceCallBacks.Stub.class);
        PowerMockito.mockStatic(MediaAudioManager.class);
        MediaAudioManager mediaAudioManager = mock(MediaAudioManager.class);
        when(MediaAudioManager.getInstance()).thenReturn(mediaAudioManager);
    }

    /**
     * @brief Method to test start method.
     * @exception IllegalAccessException: Handles unhandled IllegalAccessException
     * @exception NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    @Test
    public void test_start() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mSourceStateInfo").set(mIpodManager, mSourceStateInfo);
        setReflectPrivateField("mConnectionStatus").set(mIpodManager, 0);
        mIpodManager.start(mSourceNotifications);
        setReflectPrivateField("mConnectionStatus").set(mIpodManager, 2);
        mIpodManager.start(mSourceNotifications);
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.EIS_STATE_ABNORMAL);
        mIpodManager.start(mSourceNotifications);
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.DEVICE_ERROR);
        mIpodManager.start(mSourceNotifications);
    }

    /**
     * @brief Method to test deviceAttached method.
     */
    @Test
    public void test_deviceAttached() throws Exception {
        setReflectPrivateField("mMediaServiceConnection").set(mIpodManager, mIServiceConnection);
        setReflectPrivateField("mConnectionWaitTimerStarted").set(mIpodManager, true);
        mIpodManager.deviceAttached(mSerielNumber);
    }

    /**
     * @brief Method to test deviceDetached method.
     */
    @Test
    public void test_deviceDetached() throws Exception {
        setReflectPrivateField("mMediaServiceConnection").set(mIpodManager, mIServiceConnection);
        setReflectPrivateField("mConnectionWaitTimerStarted").set(mIpodManager, true);
        Whitebox.setInternalState(mIpodManager, "mSourceNotifications", mSourceNotifications);
        mIpodManager.deviceDetached(mSerielNumber);
    }

    /**
     * @brief Method to test getAvailabilityStatus method.
     */
    @Test
    public void test_getAvailabilityStatus() {
        Assert.assertEquals(mIpodManager.getAvailabilityStatus(),
                Constants.AvailabilityStatus.AVAILABLE);
    }

    /**
     * @brief Method to test getConnectionStatus method.
     */
    @Test
    public void test_getConnectionStatus() {
        mIpodManager.getConnectionStatus(mContext);
    }

    /**
     * @brief Method to test notifyConnectionStatus method.
     */
    @Test
    public void test_notifyConnectionStatus() {
        Whitebox.setInternalState(mIpodManager, "mSourceNotifications", mSourceNotifications);
        when(mMediaIpodDevice.getIpodPort()).thenReturn(1);
        mIpodManager.notifyConnectionStatus(mMediaIpodDevice);
        when(mMediaIpodDevice.getConnectionStatus()).thenReturn(1);
        mIpodManager.notifyConnectionStatus(mMediaIpodDevice);
        mIpodManager.notifyConnectionStatus(null);
    }

    /**
     * @brief Method to test destroy function.
     */
    @Test
    public void test_destroy() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateFinalField("mContext").set(mIpodManager, mContext);
        mIpodManager.destroy();
    }

    /**
     * @brief Method to test destroy function with MediaIpodInterface.
     */
    @Test
    public void test_destroy_null_mediaIpodInterface() {
        mMediaIpodInterface = null;
        mIpodManager.destroy();
    }

    /**
     * @brief Method to test init function.
     */
    @Test
    public void test_init() throws NoSuchFieldException, IllegalAccessException {
        mIpodManager.init(mContext, mIServiceConnection);
        Whitebox.setInternalState(mIpodManager, "mIpodServiceInterface", mIpodServiceInterface);
        mIpodManager.init(mContext, mIServiceConnection);
    }

    /**
     * @brief Method to test stop function.
     */
    @Test
    public void test_stop() {
        Whitebox.setInternalState(mIpodManager, "mSourceNotifications", mSourceNotifications);
        mIpodManager.stop();
    }

    /**
     * @brief Method to test play function.
     */
    @Test
    public void test_play() {
        mIpodManager.play();
        mIpodManager.play(1);

    }

    /**
     * @brief Method to test pause function.
     */
    @Test
    public void test_pause() {
        mIpodManager.pause();
        mIpodManager.pause(1);
    }

    /**
     * @brief Method to test getCurrentSource function.
     */
    @Test
    public void test_getCurrentSource() {
        Assert.assertEquals(Constants.SourceType.USB1, mIpodManager.getCurrentSource());
    }

    /**
     * @brief Method to test getCurrentAlbumArt function.
     */
    @Test
    public void test_getCurrentAlbumArt() throws Exception {
        setReflectPrivateField("mCoverArtPath").set(mIpodManager, mAlbumArtPath);
        when(mMediaIpodInterface.getCurrentAlbumArt()).thenReturn(mAlbumArtPath);
        Assert.assertEquals(mIpodManager.getCurrentAlbumArt(), mAlbumArtPath);
    }

    /**
     * @brief Method to test getCurrentTrackInfo function.
     */
    @Test
    public void test_getCurrentTrackInfo() throws Exception {
        setReflectPrivateField("mMediaIpodInterface").set(mIpodManager, mMediaIpodInterface);
        when(mMediaIpodInterface.getCurrentTrackInfo()).thenReturn(mTrackInfo);
        Assert.assertEquals(mIpodManager.getCurrentTrackInfo(), mTrackInfo);
    }

    /**
     * @brief Method to test skip function.
     */
    @Test
    public void test_skip() {
        mIpodManager.skip(Constants.SkipDirection.NEXT, Constants.DEFAULT_INT_VALUE_ZERO);
        PowerMockito.verifyStatic(AsyncTask.class);
        ArgumentCaptor<Runnable> runnable = ArgumentCaptor.forClass(Runnable.class);
        AsyncTask.execute(runnable.capture());
        runnable.getValue().run();
    }

    /**
     * @brief Method to test jumpToPosition function.
     */
    @Test
    public void test_jumpToPosition() {
        mIpodManager.jumpToPosition(10);
    }

    /**
     * @brief Method to test getPlayStatus function.
     */
    @Test
    public void test_getPlayStatus() throws Exception {
        setReflectPrivateField("mPlayStatus").set(mIpodManager, true);
        Assert.assertEquals(mIpodManager.getPlayStatus(), true);
    }

    /**
     * @brief Method to test getShuffleStatus function.
     */
    @Test
    public void test_getShuffleStatus() throws Exception {
        setReflectPrivateField("mShuffleStatus").set(mIpodManager, Constants.ShuffleStatus.SHUFFLE_ON);

        Assert.assertEquals(mIpodManager.getShuffleStatus(), Constants.ShuffleStatus.SHUFFLE_ON);
    }

    /**
     * @brief Method to test setShuffleStatus function.
     */
    @Test
    public void test_setShuffleStatus() {
        mIpodManager.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_ON);
        mIpodManager.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_ON, 1);
    }

    /**
     * @brief Method to test getRepeatStatus function.
     */
    @Test
    public void test_getRepeatStatus() throws Exception {
        setReflectPrivateField("mRepeatStatus").set(mIpodManager, Constants.RepeatStatus.REPEAT_ONE);

        Assert.assertEquals(mIpodManager.getRepeatStatus(), Constants.RepeatStatus.REPEAT_ONE);
    }

    /**
     * @brief Method to test getSourceStateInfo function.
     */
    @Test
    public void test_getSourceStateInfo() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateFinalField("mSourceStateInfo").set(mIpodManager, mSourceStateInfo);
        Assert.assertEquals(mIpodManager.getSourceStateInfo(), mSourceStateInfo);
    }

    /**
     * @brief Method to test getErrorStatus function.
     */
    @Test
    public void test_getErrorStatus() {
        when(mMediaIpodInterface.getErrorStatus()).thenReturn(Constants.ErrorStatus.NO_ERROR);
        Assert.assertEquals(mIpodManager.getErrorStatus(), Constants.ErrorStatus.NO_ERROR);
    }

    /**
     * @brief Method to test setRepeatStatus function.
     */
    @Test
    public void test_setRepeatStatus() {
        mIpodManager.setRepeatStatus(Constants.RepeatStatus.REPEAT_ONE);
        mIpodManager.setRepeatStatus(Constants.RepeatStatus.REPEAT_ONE, 1);
    }

    /**
     * @brief Method to test seek function.
     */
    @Test
    public void test_seek() {
        when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(true);
        mIpodManager.seek(mSeekInfo);
        when(mSeekInfo.getSeekStatus()).thenReturn(Constants.SeekStatus.SEEK_STOP);
        Whitebox.setInternalState(mIpodManager, "mTrackInfo", mTrackInfo);
        mIpodManager.seek(mSeekInfo);
        when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(false);
        mIpodManager.seek(mSeekInfo);
        mIpodManager.seek(null);
    }

    /**
     * @brief Method to test forwardRewindSkip function.
     */
    @Test
    public void test_forwardRewindSkip() {
        mIpodManager.forwardRewindSkip(3);
    }

    /**
     * @brief Method to test getIndexingStatus function.
     */
    @Test
    public void test_getIndexingStatus() {
        int mediaFileCount = 1000;
        MediaIndexingStatus status = new MediaIndexingStatus(Constants.IndexingStatus.COMPLETED, mediaFileCount);
        IpodManager ipodManager = Mockito.spy(mIpodManager);
        when(ipodManager.getIndexingStatus()).thenReturn(status);
        Assert.assertEquals(ipodManager.getIndexingStatus(), status);
    }

    /**
     * @brief Method to test getCategoryListSize
     */
    @Test
    public void test_getCategoryListSize() throws Exception {
        setReflectPrivateField("mMediaIpodInterface").set(mIpodManager, mMediaIpodInterface);
        when(mMediaIpodInterface.getCategoryListSize(mBrowseContext)).thenReturn(20);
        Assert.assertEquals(mIpodManager.getCategoryListSize(mBrowseContext), 20);
    }

    /**
     * @brief Method to test getCategoryListItems
     */
    @Test
    public void test_getCategoryListItems() {
        mIpodManager.getCategoryListItems(mBrowseFilter);
    }

    /**
     * @brief Method to test playUsingContext
     */
    @Test
    public void test_playUsingContext() {
        mIpodManager.playUsingContext(mBrowseContext);
    }

    /**
     * @brief Method to test getSearchItemSize
     */
    @Test
    public void test_getSearchItemSize() {
        mIpodManager.getSearchItemSize("", BROWSE_TRACKS);
    }

    /**
     * @brief Method to test getAbcIndexTable
     */
    @Test
    public void test_getAbcIndexTable() {
        when(mMediaIpodInterface.getAbcIndexTable()).thenReturn(mAbcSectionIndexList);
        Assert.assertEquals(mIpodManager.getAbcIndexTable(), mAbcSectionIndexList);
    }

    /**
     * @brief Method to test exitBrowse
     */
    @Test
    public void test_exitBrowse() throws Exception {
        setReflectPrivateField("mMediaIpodInterface").set(mIpodManager, mMediaIpodInterface);
        mIpodManager.exitBrowse();
    }

    /**
     * @brief Method to test executeStopPlaySequence
     */
    @Test
    public void test_executeStopPlaySequence() {
        mIpodManager.executeStopPlaySequence();
    }

    /**
     * @brief Method to test executeStartPlaySequence
     */
    @Test
    public void test_executeStartPlaySequence() {
        mIpodManager.executeStartPlaySequence(1);
    }

    /**
     * @brief Method to test notifyPlayStatus
     */
    @Test
    public void test_notifyPlayStatus() {
        mIpodManager.notifyPlayStatus(Constants.PlayStatus.PLAY, Constants.DEFAULT_INT_VALUE_ZERO);
    }

    /**
     * @brief Method to test notifyPlayStatus
     */
    @Test
    public void test_notifyRepeatStatus() {
        Whitebox.setInternalState(mIpodManager, "mSourceNotifications", mSourceNotifications);
        mIpodManager.notifyRepeatStatus(Constants.RepeatStatus.REPEAT_ALL);
    }

    /**
     * @brief Method to test notifySeekChange
     */
    @Test
    public void test_notifySeekChange() {
        Whitebox.setInternalState(mIpodManager, "mSourceNotifications", mSourceNotifications);
        mIpodManager.notifySeekChange(30, 100);
    }

    /**
     * @brief Method to test notifyShuffleStatus
     */
    @Test
    public void test_notifyShuffleStatus() {
        Whitebox.setInternalState(mIpodManager, "mSourceNotifications", mSourceNotifications);
        mIpodManager.notifyShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
    }

    /**
     * @brief Method to test notifyOnGettingListSuccess
     */
    @Test
    public void test_notifyOnGettingListSuccess() {
        Whitebox.setInternalState(mIpodManager, "mSourceNotifications", mSourceNotifications);
        mIpodManager.notifyOnGettingListSuccess(mBrowseList);
    }

    /**
     * @brief Method to test notifyError
     */
    @Test
    public void test_notifyError() throws Exception {
        setReflectPrivateFinalField("mSourceNotifications").set(mIpodManager, mSourceNotifications);
        for (int i = -1; i <= 2; i++) {
            mIpodManager.notifyError(i);
        }
    }

    /**
     * @brief Method to test notifyTrackChange
     */
    @Test
    public void test_notifyTrackChange() throws Exception {
        setReflectPrivateFinalField("mSourceNotifications").set(mIpodManager, mSourceNotifications);
        when(mSourceStateInfo.getSourceStatus()).thenReturn(2);
        when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(true);
        mIpodManager.notifyTrackChange(mTrackInfo);
    }

    /**
     * @brief Method to test notifyIndexingStatus
     */
    @Test
    public void test_notifyIndexingStatus() throws Exception {
        int mediaFileCount = 1000;
        MediaIndexingStatus status = new MediaIndexingStatus(Constants.IndexingStatus.COMPLETED, mediaFileCount);
        setReflectPrivateFinalField("mSourceNotifications").set(mIpodManager, mSourceNotifications);
        mIpodManager.notifyIndexingStatus(status);
        mIpodManager.notifyIndexingStatus(null);
    }

    /**
     * @brief Method to test notifyA2dpConnectionStatusChange
     */
    @Test
    public void test_notifyA2dpConnectionStatusChange() {
        mIpodManager.notifyA2dpConnectionStatusChange(1, 1);
    }

    /**
     * @brief Method to test notifyCurrentTrackListItems
     */
    @Test
    public void test_notifyCurrentTrackListItems() throws Exception {
        setReflectPrivateFinalField("mSourceNotifications").set(mIpodManager, mSourceNotifications);
        mIpodManager.notifyCurrentTrackListItems(mBrowseList);
    }

    /**
     * @brief Method to test notifyArtWorkChange
     */
    @Test
    public void test_notifyArtWorkChange() {
        mIpodManager.notifyArtWorkChange("");
    }

    /**
     * @brief Method to test getCurrentTrackListSize
     */
    @Test
    public void test_getCurrentTrackListSize() {
        mIpodManager.getCurrentTrackListSize();
    }

    /**
     * @brief Method to test getSearchCharacterCandidates
     */
    @Test
    public void test_getSearchCharacterCandidates() {
        mIpodManager.getSearchCharacterCandidates();
    }

    /**
     * @brief Method to test getCurrentTrackListItems
     */
    @Test
    public void test_getCurrentTrackListItems() {
        mIpodManager.getCurrentTrackListItems(1, 1);
    }

    /**
     * @brief Method to test onIpodInitSuccess
     */
    @Test
    public void test_onIpodInitSuccess() {
        mIpodManager.onIpodInitSuccess();
    }

    /**
     * @brief Method to test getDeviceTYpe
     */
    @Test
    public void test_getDeviceType() {
        mIpodManager.getDeviceType();
    }

    /**
     * @brief Method to test getSourceBrowse
     */
    @Test
    public void test_getSourceBrowse() {
        mIpodManager.getSourceBrowse();
    }

    /**
     * @brief Method to test updateElapsedTimeToDb
     */
    @Test
    public void test_updateElapsedTimeToDb() {
        mIpodManager.updateElapsedTimeToDb();
    }

    /**
     * @brief Method to test exitList
     */
    @Test
    public void test_exitList() {
        mIpodManager.exitList();
    }

    /**
     * @brief Method to test getRootFolderListSize
     */
    @Test
    public void test_getRootFolderListSize() {
        mIpodManager.getRootFolderListSize();
    }

    /**
     * @brief Method to test deviceLanguageChanged
     */
    @Test
    public void test_deviceLanguageChanged() {
        Whitebox.setInternalState(mIpodManager, "mSourceNotifications", mSourceNotifications);
        mIpodManager.deviceLanguageChanged();
        Whitebox.setInternalState(mIpodManager, "mSourceNotifications", (Object[]) null);
        mIpodManager.deviceLanguageChanged();
    }

    /**
     * @brief Method to test isSiriActivatedForSource
     */
    @Test
    public void test_isSiriActivatedForSource() {
        boolean result = mIpodManager.isSiriActivatedForSource();
        assertEquals(result, false);
    }

    /**
     * @brief Method to test notifyCurrentPlayListChanged
     */
    @Test
    public void test_notifyCurrentPlayListChanged() {
        Whitebox.setInternalState(mIpodManager, "mSourceNotifications", mSourceNotifications);
        mIpodManager.notifyCurrentPlayListChanged();
        Whitebox.setInternalState(mIpodManager, "mSourceNotifications", (Object[]) null);
        mIpodManager.notifyCurrentPlayListChanged();
    }

    /**
     * @brief Method to test resume
     */
    @Test
    public void test_resume() {
        mIpodManager.resume();
    }

    /**
     * @brief Method to test forceStopService
     */
    @Test
    public void test_forceStopService() {
        mIpodManager.forceStopService();
    }

    /**
     * @brief Test case for onServiceConnected method
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        Field mIpodServiceConnection = mIpodManager.getClass().getDeclaredField("mIpodServiceConnection");
        mIpodServiceConnection.setAccessible(true);
        Object obj = mIpodServiceConnection.get(mIpodManager);
        MediaIpodListener mediaIpodListener = mock(MediaIpodListener.class);
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        FieldSetter.setField(mIpodManager, IpodManager.class.getDeclaredField("mIpodListener"), mediaIpodListener);
        IBinder iBinder = mock(IBinder.class);
        onServiceConnected.setAccessible(true);
        List<MediaIpodDevice> mIpodList = new ArrayList<>();
        MediaIpodDevice ipodDevice = mock(MediaIpodDevice.class);
        mIpodList.add(ipodDevice);
        when(mMediaIpodInterface.getIpodDeviceList()).thenReturn(mIpodList);
        setReflectPrivateFinalField("mMediaIpodInterface").set(mIpodManager, mMediaIpodInterface);
        when(ipodDevice.getIpodPort()).thenReturn(0);
        when(IipodServiceCallBacks.Stub.asInterface(iBinder)).thenReturn(mIpodServiceCallBacks);
        onServiceConnected.invoke(obj, null, iBinder);
    }

    /**
     * @brief Test case for onServiceDisConnected method
     */
    @Test
    public void test_onServiceDisConnected() throws Exception {
        Field mIpodServiceConnection = mIpodManager.getClass().getDeclaredField("mIpodServiceConnection");
        mIpodServiceConnection.setAccessible(true);
        Object obj = mIpodServiceConnection.get(mIpodManager);
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        IBinder iBinder = mock(IBinder.class);
        onServiceConnected.setAccessible(true);
        setReflectPrivateFinalField("mIpodServiceCallBacks").set(mIpodManager, mIpodServiceCallBacks);
        ComponentName componentName = mock(ComponentName.class);
        onServiceConnected.invoke(obj, componentName);
    }

    /**
     * @brief Test case for Run method in StartupDelayAction object
     */
    @Test
    public void test_StartupDelayAction_Run() throws Exception {
        Field mStartupDelayAction = mIpodManager.getClass().getDeclaredField("mStartupDelayAction");
        mStartupDelayAction.setAccessible(true);
        Object obj = mStartupDelayAction.get(mIpodManager);
        Method run = obj.getClass().getDeclaredMethod("run");
        run.setAccessible(true);
        setReflectPrivateFinalField("mSourceNotifications").set(mIpodManager, mSourceNotifications);
        run.invoke(obj);
    }

    /**
     * @brief Test case for Run method in ConnectionWaitTimeoutAction object
     */
    @Test
    public void test_ConnectionWaitTimeoutAction_Run() throws Exception {
        Field mConnectionWaitTimeoutAction = mIpodManager.getClass().getDeclaredField("mConnectionWaitTimeoutAction");
        mConnectionWaitTimeoutAction.setAccessible(true);
        Object obj = mConnectionWaitTimeoutAction.get(mIpodManager);
        Method run = obj.getClass().getDeclaredMethod("run");
        run.setAccessible(true);
        setReflectPrivateFinalField("mMediaServiceConnection").set(mIpodManager, mIServiceConnection);
        run.invoke(obj);
    }

    /**
     * @brief Method to test show ipc on start
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Start() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mIpodManager, mSourceNotifications);
        setReflectPrivateField("mSourceType").set(mIpodManager, Constants.SourceType.USB1);
        setReflectPrivateField("mSourceStateInfo").set(mIpodManager, mSourceStateInfo);
        setReflectPrivateField("mMediaConfigManager").set(mIpodManager, mMediaConfigManager);
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.READY);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        TrackInfo trackInfo = new TrackInfo(mediaMetaData, 0, 0);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mIpodManager, Constants.IpcNotificationType.IPC_DEFAULT, trackInfo);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce())
                .notifyAudioStatus(IpcManagerConstants.MediaInfoCode.IPOD);
    }

    /**
     * @brief Method to test show ipc for no device
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Device_Disconnected() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mIpodManager, mSourceNotifications);
        setReflectPrivateField("mSourceType").set(mIpodManager, Constants.SourceType.USB1);
        setReflectPrivateField("mSourceStateInfo").set(mIpodManager, mSourceStateInfo);
        setReflectPrivateField("mMediaConfigManager").set(mIpodManager, mMediaConfigManager);
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.DEVICE_DISCONNECTED);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(false);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        TrackInfo trackInfo = new TrackInfo(mediaMetaData, 0, 0);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mIpodManager, Constants.IpcNotificationType.IPC_DEFAULT, trackInfo);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce()).notifyAudioStatus(IpcManagerConstants.MediaInfoCode.IPOD);
    }

    /**
     * @brief Method to test show ipc for device disconnected for model wl mx
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Device_Disconnected_WLMX() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mIpodManager, mSourceNotifications);
        setReflectPrivateField("mSourceType").set(mIpodManager, Constants.SourceType.USB1);
        setReflectPrivateField("mSourceStateInfo").set(mIpodManager, mSourceStateInfo);
        setReflectPrivateField("mMediaConfigManager").set(mIpodManager, mMediaConfigManager);
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.DEVICE_DISCONNECTED);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(true);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        TrackInfo trackInfo = new TrackInfo(mediaMetaData, 0, 0);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mIpodManager, Constants.IpcNotificationType.IPC_DEFAULT, trackInfo);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce()).notifyAudioStatus(IpcManagerConstants.MediaInfoCode.USB1,
                "");
    }

    /**
     * @brief Method to test show ipc for track change for model wl mx
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Track_Change() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mIpodManager, mSourceNotifications);
        setReflectPrivateField("mSourceType").set(mIpodManager, Constants.SourceType.USB1);
        setReflectPrivateField("mSourceStateInfo").set(mIpodManager, mSourceStateInfo);
        setReflectPrivateField("mMediaConfigManager").set(mIpodManager, mMediaConfigManager);
        String trackName = "dancing";
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.READY);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(false);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels())).thenReturn(false);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        mediaMetaData.setAlbumSongName(trackName);
        TrackInfo trackInfo = new TrackInfo(mediaMetaData, 0, 0);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mIpodManager, Constants.IpcNotificationType.IPC_TRACK, trackInfo);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce()).notifyAudioStatus(IpcManagerConstants.MediaInfoCode.IPOD, trackName);
    }

    /**
     * @brief Method to test show ipc for track change for model wl mx
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Track_Change_Wl_MX() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mIpodManager, mSourceNotifications);
        setReflectPrivateField("mSourceStateInfo").set(mIpodManager, mSourceStateInfo);
        setReflectPrivateField("mMediaConfigManager").set(mIpodManager, mMediaConfigManager);
        String artistName = "AbbaAba";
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
                .invoke(mIpodManager, Constants.IpcNotificationType.IPC_TRACK, trackInfo);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce())
                .notifyAudioStatus(IpcManagerConstants.MediaInfoCode.USB1, "", artistName, trackName);
    }

    /**
     * @brief Method to test show ipc for track change for model bev ducato
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Track_Change_Bev_Ducato() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mIpodManager, mSourceNotifications);
        setReflectPrivateField("mSourceStateInfo").set(mIpodManager, mSourceStateInfo);
        setReflectPrivateField("mMediaConfigManager").set(mIpodManager, mMediaConfigManager);
        String trackName = "dancing";
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.READY);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(false);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels())).thenReturn(true);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        mediaMetaData.setAlbumSongName(trackName);
        TrackInfo trackInfo = new TrackInfo(mediaMetaData, 0, 0);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mIpodManager, Constants.IpcNotificationType.IPC_TRACK, trackInfo);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce())
                .notifyAudioStatus(IpcManagerConstants.MediaInfoCode.IPOD, trackName);
    }

    /**
     * @brief Method to test show ipc for track change for Mca Renegade
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Track_Change_Mca_Renagade() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mIpodManager, mSourceNotifications);
        setReflectPrivateField("mSourceType").set(mIpodManager, Constants.SourceType.USB1);
        setReflectPrivateField("mSourceStateInfo").set(mIpodManager, mSourceStateInfo);
        setReflectPrivateField("mMediaConfigManager").set(mIpodManager, mMediaConfigManager);
        String trackName = "dancing";
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.READY);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(false);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels())).thenReturn(false);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        mediaMetaData.setAlbumSongName(trackName);
        TrackInfo trackInfo = new TrackInfo(mediaMetaData, 0, 0);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mIpodManager, Constants.IpcNotificationType.IPC_TRACK, trackInfo);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce())
                .notifyAudioStatus(IpcManagerConstants.MediaInfoCode.IPOD, trackName);
    }

    /**
     * @brief Method to test show ipc for Mca Renegade track is null
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Track_Change_Mca_Renagade_null_track() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mIpodManager, mSourceNotifications);
        setReflectPrivateField("mSourceType").set(mIpodManager, Constants.SourceType.USB1);
        setReflectPrivateField("mSourceStateInfo").set(mIpodManager, mSourceStateInfo);
        setReflectPrivateField("mMediaConfigManager").set(mIpodManager, mMediaConfigManager);
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.READY);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getMcaBaseModels())).thenReturn(true);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        mediaMetaData.setAlbumSongName(null);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mIpodManager, Constants.IpcNotificationType.IPC_TRACK, null);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce())
                .notifyAudioStatus(IpcManagerConstants.MediaInfoCode.IPOD, null);
    }

    /**
     * @brief Method to test show ipc for device disconnected for model wl mx
     * @throws Exception : Handles exception
     */
    @Test
    public void test_clearIpc_audio_on_error() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mIpodManager, mSourceNotifications);
        setReflectPrivateField("mESystemState").set(mIpodManager, mESystemState);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getMcaBaseModels())).thenReturn(true);
        String methodName = "clearIpcAudioOnError";
        setReflectPrivateMethod(methodName).invoke(mIpodManager);
        Mockito.verify(mMediaConfigManager, atLeastOnce()).validateVehicleModel(Constants.getMcaBaseModels());
    }

    /**`
     * @brief Method for reflection of private method with parameter
     * @param name : Name of method to be used reflection
     * @param parameterTypes : Types of parameter in the method
     * @return Method : reflection of the method
     * @throws Exception : Handles unhandled exception
     */
    public Method setReflectPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mIpodManager.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method to test get serial number.
     */
    @Test
    public void test_getSerialNumber() {
        assertEquals("", mIpodManager.getSerialNumber());
    }

    /**
     * @brief Method called when releasing object
     */
    @After
    public void releaseObj() {
        mIpodManager = null;
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mIpodManager.getClass().getDeclaredField(declarable);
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
        Field field = mIpodManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.set(field, field.getModifiers() & ~Modifier.FINAL);
        return field;
    }

    /**
     * Method to test onEisStateChange.
     */
    @Test
    public void test_onEisStateChange() {
        mIpodManager.onEisStateChange(EISState.Abnormal);
        Whitebox.setInternalState(mIpodManager, "mSourceNotifications",
                (Object) null);
        mIpodManager.onEisStateChange(EISState.Abnormal);
        mIpodManager.onEisStateChange(EISState.ScreenOff);
        Whitebox.setInternalState(mIpodManager, "mSourceNotifications", mSourceNotifications);
        mIpodManager.onEisStateChange(EISState.Abnormal);
    }

    /**
     * Method to test onAudioModeChange.
     */
    @Test
    public void test_onAudioModeChange() {
        Whitebox.setInternalState(mIpodManager, "mMediaConfigManager",
                mMediaConfigManager);
        mIpodManager.onAudioModeChange(EAudioMode.Off);
        Whitebox.setInternalState(mIpodManager, "mTrackInfo", mTrackInfo);
        mIpodManager.onAudioModeChange(EAudioMode.On);
        mIpodManager.onAudioModeChange(null);
        mIpodManager.onAudioModeChange(EAudioMode.Off);
        mIpodManager.onAudioModeChange(EAudioMode.OnExEnt);
        when(mMediaConfigManager.validateVehicleModel(any()))
                .thenReturn(true);
        mIpodManager.onAudioModeChange(EAudioMode.Off);
    }

    /**
     * Method to test onSystemStateChange.
     */
    @Test
    public void test_onSystemStateChange() {
        Whitebox.setInternalState(mIpodManager, "mMediaConfigManager",
                mMediaConfigManager);
        Whitebox.setInternalState(mIpodManager, "mSourceNotifications",
                mSourceNotifications);
        mIpodManager.onSystemStateChange(ESystemState.IDLE);
        mIpodManager.onSystemStateChange(ESystemState.FULL);
        mIpodManager.onSystemStateChange(ESystemState.BENCH);
        Whitebox.setInternalState(mIpodManager, "mMediaConfigManager",
                (Object) null);
        mIpodManager.onSystemStateChange(ESystemState.IDLE);
        Whitebox.setInternalState(mIpodManager, "mSourceNotifications",
                (Object) null);
        mIpodManager.onSystemStateChange(ESystemState.IDLE);
    }

    /**
     * @brief Method to test_getDeviceName.
     */
    @Test
    public void test_getDeviceName() {
        mIpodManager.getDeviceName();
    }

    /**
     * @brief Method to test_getFolderListSize
     */
    @Test
    public void test_getFolderListSize() {
        mIpodManager.getFolderListSize(mBrowseContext);
    }

    /**
     * @brief Method to test_getFolderItems
     */
    @Test
    public void getFolderItems() {
        mIpodManager.getFolderItems(mBrowseFilter);
    }

    /**
     * @brief Method to test_notifyOnGettingSearchListSuccess
     */
    @Test
    public void test_notifyOnGettingSearchListSuccess() {
        Whitebox.setInternalState(mIpodManager, "mSourceNotifications", mSourceNotifications);
        mIpodManager.notifyOnGettingSearchListSuccess(mBrowseList);
    }

    /**
     * @brief Method to test_handleIpcSongTitleNotAvailable
     * @throws Exception : handles exception
     */
    @Test
    public void test_handleIpcSongTitleNotAvailable2() throws Exception {
        Whitebox.invokeMethod(mIpodManager, "handleIpcSongTitleNotAvailable", "test");
    }

    /**
     * @brief Method to test changeMspLogoOnTheme method.
     */
    @Test
    public void test_getAlbumArtUriPath() throws Exception {
        Whitebox.invokeMethod(mIpodManager, "getAlbumArtUriPath", mContext, Uri.EMPTY);
    }

    /**
     * @brief Method to test_saveImage method.
     */
    @Test
    public void test_saveImage() throws Exception {
        try {
            setReflectPrivateFinalField("mSourceNotifications").set(mIpodManager, mSourceNotifications);
            Method privateMethod = mIpodManager.getClass().getDeclaredMethod("saveImage", Bitmap.class);
            privateMethod.setAccessible(true);
            Bitmap bitmap = PowerMockito.mock(Bitmap.class);
            privateMethod.invoke(mIpodManager, bitmap);
        } catch (IllegalAccessException | InvocationTargetException e) {
            TraceLog.exceptionLog("Exception", e);
        }
    }

    /**
     * @brief Method to test isCurrentPlayingList
     */
    @Test
    public void test_isCurrentPlayingList() throws Exception {
        mIpodManager.isCurrentPlayingList(mBrowseContext);
    }

    /**
     * @brief Method to test getUsbPortId
     */
    @Test
    public void test_getUsbPortId() {
        mIpodManager.getUsbPortId();
    }

    /**
     * @brief Method to test_selectRootFolderItem
     */
    @Test
    public void test_selectRootFolderItem() throws Exception {
        mIpodManager.selectRootFolderItem(1);
    }
}