/**
 * @file        MtpManagerTest.java
 * @brief       This file contains the Junit test cases for MtpManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen P G
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.mtp;

import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.TAG_MTP_SERVICE_CLASS_NAME;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.TAG_MTP_SERVICE_PACKAGE_NAME;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.IServiceConnection;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.ISourceNotifications;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaAudioManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConfigManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaIpcSrvManager;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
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
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.IMtpServiceCallBacks;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.IMtpServiceInterface;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.IMtpServiceListener;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.MtpDeviceStatus;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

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

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Class contains the JUnit test cases for MtpManager class.
 *        All the test cases for methods in the MtpManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MediaAudioManager.class, MediaIpcSrvManager.class, LogUtility.class,
        IMtpServiceCallBacks.Stub.class, MediaConfigManager.class, ESystemState.class})
public class MtpManagerTest {

    /**
     * Variable store mock object of  MtpManager
     */

    private MtpManager mMtpManager;

    /**
     * Instance of mMediaIpcSrvManager class
     */
    MediaIpcSrvManager mMediaIpcSrvManager;

    /**
     * Member variable for keeping instance of MediaConfigManager class
     */
    MediaConfigManager mMediaConfigManager;

    /**
     * Variable store mock object of  MtpInterface
     */
    @Mock
    private MtpInterface mMtpInterface;

    /**
     * Variable store mock object of  Context
     */
    @Mock
    private Context mContext;

    /**
     * Variable store mock object of  ISourceNotifications
     */
    @Mock
    private ISourceNotifications mSourceNotifications;

    /**
     * Variable store mock object of  IMtpServiceInterface
     */
    @Mock
    private IMtpServiceInterface mIMtpServiceInterface;

    /**
     * Variable store mock object of  IMtpServiceListener
     */
    @Mock
    private IMtpServiceListener mIMtpServiceListener;

    /**
     * Variable store mock object of  MtpListener
     */
    @Mock
    private MtpListener mMtpListener;

    /**
     * Variable store mock object of  IMtpServiceCallBacks
     */
    @Mock
    private IMtpServiceCallBacks mIMtpServiceCallBacks;

    /**
     * Variable store mock object of  IServiceConnection.
     */
    @Mock
    private IServiceConnection mIServiceNotifications;

    /**
     * Variable store mock object of  ServiceConnection.
     */
    @Mock
    private ServiceConnection mMtpServiceConnection;

    /**
     * Variable store mock object of  mBrowseContext
     */
    @Mock
    private BrowseContext mBrowseContext;

    /**
     * Variable store mock object of BrowseFilter
     */
    @Mock
    private BrowseFilter mBrowseFilter;

    /**
     * Variable store mock object of SeekInfo
     */
    @Mock
    private SeekInfo mSeekInfo;

    /**
     * Variable store mock object of TrackInfo
     */
    @Mock
    private TrackInfo mTrackInfo;

    /**
     * Variable store mock object of MediaIndexingStatus
     */
    @Mock
    private MediaIndexingStatus mMediaIndexingStatus;

    /**
     * Variable store mock object of MtpDeviceStatus
     */
    @Mock
    private MtpDeviceStatus mMtpDeviceStatus;

    /**
     * Mock of list of SourceStateInfo class.
     */
    @Mock
    private SourceStateInfo mSourceStateInfo;

    /**
     * Mock of ESystemState.
     */
    @Mock
    ESystemState mESystemState;

    /**
     * Variable to keep ServiceConnection
     */
    ServiceConnection mServiceConnection;

    /**
     * @brief Method to initialize mock
     */
    @Before
    public void setup() {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(MediaAudioManager.class);
        MediaAudioManager mediaAudioManager = mock(MediaAudioManager.class);
        when(MediaAudioManager.getInstance()).thenReturn(mediaAudioManager);
        mMediaConfigManager = PowerMockito.mock(MediaConfigManager.class);
        PowerMockito.mockStatic(MediaConfigManager.class);
        when(MediaConfigManager.getInstance()).thenReturn(mMediaConfigManager);
        mMediaIpcSrvManager = mock(MediaIpcSrvManager.class);
        PowerMockito.mockStatic(MediaIpcSrvManager.class);
        when(MediaIpcSrvManager.getInstance()).thenReturn(mMediaIpcSrvManager);
        mMtpManager = new MtpManager(Constants.SourceType.USB1, Constants.ServiceType.USB_MTP1, "1");
    }

    /**
     * @brief Method to test initMtp
     */
    @Test
    public void test_init() {
        Intent intent = new Intent(TAG_MTP_SERVICE_PACKAGE_NAME);
        intent.setClassName(TAG_MTP_SERVICE_PACKAGE_NAME, TAG_MTP_SERVICE_CLASS_NAME);
        mMtpManager.init(mContext, mIServiceNotifications);
        Whitebox.setInternalState(mMtpManager, "mIMtpServiceInterface", mIMtpServiceInterface);
        mMtpManager.init(mContext, mIServiceNotifications);
    }

    /**
     * @brief Method to test start.
     */
    @Test
    public void test_start() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        mMtpManager.start(mSourceNotifications);
        setReflectPrivateField("mSourceStateInfo").set(mMtpManager, mSourceStateInfo);
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, mSourceNotifications);
        mMtpManager.start(mSourceNotifications);
        Whitebox.setInternalState(mMtpManager, "mIMtpServiceInterface", mIMtpServiceInterface);
        mMtpManager.start(mSourceNotifications);
    }

    /**
     * @brief Method to test stop
     */
    @Test
    public void test_stop() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, mSourceNotifications);
        mMtpManager.stop();
        Whitebox.setInternalState(mMtpManager, "mMtpInterface", (Object[]) null);
        mMtpManager.stop();
    }

    /**
     * @brief Method to test forceStopService
     */
    @Test
    public void test_forceStopService() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, mSourceNotifications);
        mMtpManager.forceStopService();
    }

    /**
     * @brief Method to test getAvailabilityStatus
     */
    @Test
    public void test_getAvailabilityStatus() {
        int availabilityStatus = mMtpManager.getAvailabilityStatus();
        assertEquals(Constants.AvailabilityStatus.AVAILABLE, availabilityStatus);
    }

    /**
     * @brief Method to test getConnectionStatus
     * @throws NoSuchFieldException : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException.
     */
    @Test
    public void test_getConnectionStatus() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mConnectionStatus").set(mMtpManager,
                Constants.ConnectionStatus.CONNECTED);
        assertEquals(mMtpManager.getConnectionStatus(mContext),
                Constants.ConnectionStatus.CONNECTED);
        mMtpManager.getConnectionStatus(mContext);
        Whitebox.setInternalState(mMtpManager, "mMtpInterface", (Object[]) null);
        mMtpManager.getConnectionStatus(mContext);
    }

    /**
     * @brief Method to test getCurrentAlbumArt
     */
    @Test
    public void test_getCurrentAlbumArt() throws Exception {
        setReflectPrivateField("mMtpInterface").set(mMtpManager,
                mMtpInterface);
        Mockito.when(mMtpInterface.getCurrentAlbumArt()).thenReturn("Album art");
        assertEquals(mMtpManager.getCurrentAlbumArt(), "Album art");
        mMtpManager.getCurrentAlbumArt();
        Whitebox.setInternalState(mMtpManager, "mMtpInterface", (Object[]) null);
        mMtpManager.getCurrentAlbumArt();
    }

    /**
     * @brief Method to test getCategoryListSize
     */
    @Test
    public void test_getCategoryListSize() {
        int listSize = 0;
        listSize = mMtpManager.getCategoryListSize(mBrowseContext);
        mMtpManager.getCategoryListSize(mBrowseContext);
        Whitebox.setInternalState(mMtpManager, "mMtpInterface", (Object[]) null);
        mMtpManager.getCategoryListSize(mBrowseContext);
    }

    /**
     * @brief Method to test getCategoryListItems
     */
    @Test
    public void test_getCategoryListItems() {
        mMtpManager.getCategoryListItems(mBrowseFilter);
        Whitebox.setInternalState(mMtpManager, "mMtpInterface", (Object[]) null);
        mMtpManager.getCategoryListItems(mBrowseFilter);
    }

    /**
     * @brief Method to test playUsingContext
     */
    @Test
    public void test_playUsingContext() {
        mMtpManager.playUsingContext(mBrowseContext);
        Whitebox.setInternalState(mMtpManager, "mMtpInterface", (Object[]) null);
        mMtpManager.playUsingContext(mBrowseContext);
    }

    /**
     * @brief Method to test deviceAttached
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException.
     */
    @Test
    public void test_deviceAttached() throws NoSuchFieldException, IllegalAccessException {
        String serialNumber = "serial number";
        setReflectPrivateField("mSourceStateInfo").set(mMtpManager, mSourceStateInfo);
        setReflectPrivateField("mMtpInterface").set(mMtpManager, mMtpInterface);
        setReflectPrivateField("mConnectionWaitTimerStarted").set(mMtpManager, true);
        mMtpManager.deviceAttached(serialNumber);
        Whitebox.setInternalState(mMtpManager, "mConnectionWaitTimerStarted", false);
        mMtpManager.deviceAttached(serialNumber);
    }

    /**
     * @brief Method to test deviceDetached
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException.
     */
    @Test
    public void test_deviceDetached() throws NoSuchFieldException, IllegalAccessException {
        String serialNumber = "serial number";
        setReflectPrivateField("mMtpInterface").set(mMtpManager, mMtpInterface);
        setReflectPrivateField("mSourceStateInfo").set(mMtpManager, mSourceStateInfo);
        setReflectPrivateField("mMediaIndexingStatus").set(mMtpManager, mMediaIndexingStatus);
        mMtpManager.deviceDetached(serialNumber);
        Whitebox.setInternalState(mMtpManager, "mSourceNotifications", mSourceNotifications);
        mMtpManager.deviceDetached(serialNumber);
    }

    /**
     * @brief Method to test play
     */
    @Test
    public void test_play() throws Exception {
        mMtpManager.play();
        setReflectPrivateField("mSourceStateInfo").set(mMtpManager, mSourceStateInfo);
        when(mSourceStateInfo.getSourceStatus()).thenReturn(5);
        mMtpManager.play();
    }

    /**
     * @brief Method to test isCurrentPlayingList
     */
    @Test
    public void test_isCurrentPlayingList() throws Exception {
        mMtpManager.isCurrentPlayingList(mBrowseContext);
        setReflectPrivateField("mMtpInterface").set(mMtpManager, mMtpInterface);
        when(mMtpInterface.isCurrentPlayingList(mBrowseContext)).thenReturn(true);
        assertEquals(mMtpManager.isCurrentPlayingList(mBrowseContext), true);
        Whitebox.setInternalState(mMtpManager, "mMtpInterface", (Object[]) null);
        mMtpManager.isCurrentPlayingList(mBrowseContext);
    }

    /**
     * @brief Method to test getSearchCharacterCandidates
     */
    @Test
    public void test_getSearchCharacterCandidates() throws Exception {
        setReflectPrivateField("mMtpInterface").set(mMtpManager, mMtpInterface);
        when(mMtpInterface.getSearchCharacterCandidates()).thenReturn("serchtext");
        assertEquals(mMtpManager.getSearchCharacterCandidates(), "serchtext");
        setReflectPrivateField("mMtpInterface").set(mMtpManager, null);
        mMtpManager.getSearchCharacterCandidates();
    }

    /**
     * @brief Method to test getAbcIndexTable
     */
    @Test
    public void test_getAbcIndexTable() throws Exception {
        List<AbcSectionIndex> abcSectionIndices = new ArrayList<>();
        AbcSectionIndex abcSectionIndex = mock(AbcSectionIndex.class);
        abcSectionIndices.add(abcSectionIndex);
        setReflectPrivateField("mMtpInterface").set(mMtpManager, mMtpInterface);
        when(mMtpInterface.getAbcIndexTable()).thenReturn(abcSectionIndices);
        assertEquals(mMtpManager.getAbcIndexTable(), abcSectionIndices);
        setReflectPrivateField("mMtpInterface").set(mMtpManager, null);
        mMtpManager.getAbcIndexTable();
    }

    /**
     * @brief Method to test pause
     */
    @Test
    public void test_pause() {
        mMtpManager.pause();
        Whitebox.setInternalState(mMtpManager, "mMtpInterface", (Object[]) null);
        mMtpManager.pause();
    }

    /**
     * @brief Method to test skip
     */
    @Test
    public void test_skip() {
        int skipDirection = 0;
        mMtpManager.skip(skipDirection, Constants.DEFAULT_INT_VALUE_ZERO);
        Whitebox.setInternalState(mMtpManager, "mMtpInterface", (Object[]) null);
        mMtpManager.skip(skipDirection, Constants.DEFAULT_INT_VALUE_ZERO);
    }

    /**
     * @brief Method to test jumpToPosition
     */
    @Test
    public void test_jumpToPosition() {
        int timePosition = 0;
        mMtpManager.jumpToPosition(timePosition);
        Whitebox.setInternalState(mMtpManager, "mMtpInterface", (Object[]) null);
        mMtpManager.jumpToPosition(timePosition);
    }

    /**
     * @brief Method to test getPlayStatus
     */
    @Test
    public void test_getPlayStatus() throws Exception {
        setReflectPrivateField("mMtpInterface").set(mMtpManager, mMtpInterface);
        when(mMtpInterface.getPlayStatus()).thenReturn(true);
        assertEquals(true, mMtpManager.getPlayStatus());
        mMtpManager.getPlayStatus();
        Whitebox.setInternalState(mMtpManager, "mMtpInterface", (Object[]) null);
        mMtpManager.getPlayStatus();
    }

    /**
     * @brief Method to test getCurrentSource
     */
    @Test
    public void test_getCurrentSource() {
        assertEquals(mMtpManager.getCurrentSource(), Constants.SourceType.USB1);
    }

    /**
     * @brief Method to test destroy
     */
    @Test
    public void test_destroy() {
        mMtpManager.destroy();
    }

    /**
     * @brief Method to test getShuffleStatus
     */
    @Test
    public void test_getShuffleStatus() throws Exception {
        setReflectPrivateField("mMtpInterface").set(mMtpManager, mMtpInterface);
        Mockito.when(mMtpInterface.getShuffleStatus()).
                thenReturn(Constants.ShuffleStatus.SHUFFLE_ON);
        assertEquals(Constants.ShuffleStatus.SHUFFLE_ON, mMtpManager.getShuffleStatus());
        mMtpManager.getShuffleStatus();
        Whitebox.setInternalState(mMtpManager, "mMtpInterface", (Object[]) null);
        mMtpManager.getShuffleStatus();
    }

    /**
     * @brief Method to test setShuffleStatus
     */
    @Test
    public void test_setShuffleStatus() {
        mMtpManager.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_ON);
        Whitebox.setInternalState(mMtpManager, "mMtpInterface", (Object[]) null);
        mMtpManager.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_ON);
    }

    /**
     * @brief Method to test getRepeatStatus
     */
    @Test
    public void test_getRepeatStatus() {
        int repeatStatus = Constants.RepeatStatus.REPEAT_OFF;
        repeatStatus = mMtpManager.getRepeatStatus();
        mMtpManager.getRepeatStatus();
        Whitebox.setInternalState(mMtpManager, "mMtpInterface", (Object[]) null);
        mMtpManager.getRepeatStatus();
    }

    /**
     * @brief Method to test setRepeatStatus
     */
    @Test
    public void test_setRepeatStatus() {
        int repeatStatus = Constants.RepeatStatus.REPEAT_OFF;
        mMtpManager.setRepeatStatus(repeatStatus);
        Whitebox.setInternalState(mMtpManager, "mMtpInterface", (Object[]) null);
        mMtpManager.setRepeatStatus(repeatStatus);
    }

    /**
     * @brief Method to test seek
     */
    @Test
    public void test_seek() {
        mMtpManager.seek(mSeekInfo);
    }

    /**
     * @brief Method to test getIndexingStatus
     * @exception NoSuchFieldException : Handles NoSuchFieldException
     * @exception IllegalAccessException : Handles IllegalAccessException
     */
    @Test
    public void test_getIndexingStatus() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mMediaIndexingStatus").set(mMtpManager, mMediaIndexingStatus);
        assertEquals(mMtpManager.getIndexingStatus(), mMediaIndexingStatus);
    }

    /**
     * @brief Method to test audioFocusGain
     */
    @Test
    public void test_audioFocusGain() {
        mMtpManager.audioFocusGain();
    }

    /**
     * @brief Method to test audioFocusLoss
     */
    @Test
    public void test_audioFocusLoss() {
        mMtpManager.audioFocusLoss();
    }

    /**
     * @brief Method to test notifyLastSeekProgress
     */
    @Test
    public void test_notifyLastSeekProgress() {
        mMtpManager.notifyLastSeekProgress();
        Whitebox.setInternalState(mMtpManager, "mSourceNotifications", mSourceNotifications);
        mMtpManager.notifyLastSeekProgress();
    }


    /**
     * @brief Method to test getCurrentTrackInfo
     */
    @Test
    public void test_getCurrentTrackInfo() throws Exception {
        setReflectPrivateField("mMtpInterface").set(mMtpManager, mMtpInterface);
        Mockito.when(mMtpInterface.getCurrentTrackInfo()).thenReturn(mTrackInfo);
        assertEquals(mMtpManager.getCurrentTrackInfo(), mTrackInfo);
        mMtpManager.getCurrentTrackInfo();
        Whitebox.setInternalState(mMtpManager, "mMtpInterface", (Object[]) null);
        mMtpManager.getCurrentTrackInfo();
    }

    /**
     * @brief Method to test getSourceStateInfo
     */
    @Test
    public void test_getSourceStateInfo() {
        SourceStateInfo sourceStateInfo = mMtpManager.getSourceStateInfo();
        assertNotNull(sourceStateInfo);
    }

    /**
     * @brief Method to test getErrorStatus
     */
    @Test
    public void test_getErrorStatus() {
        Mockito.when(mMtpInterface.getErrorStatus()).thenReturn(Constants.ErrorStatus.NO_ERROR);
        assertEquals(mMtpManager.getErrorStatus(), Constants.ErrorStatus.NO_ERROR);
        mMtpManager.getErrorStatus();
        Whitebox.setInternalState(mMtpManager, "mMtpInterface", (Object[]) null);
        mMtpManager.getErrorStatus();
    }

    /**
     * @brief Method to test getAudioFocus
     */
    @Test
    public void test_getAudioFocus() {
        mMtpManager.getAudioFocus();
    }

    /**
     * @brief Method to test notifyCurrentPlayListChanged
     */
    @Test
    public void test_notifyCurrentPlayListChanged() {
        mMtpManager.notifyCurrentPlayListChanged();
        Whitebox.setInternalState(mMtpManager, "mSourceNotifications", mSourceNotifications);
        mMtpManager.notifyCurrentPlayListChanged();
    }

    /**
     * @brief Method to test resume
     */
    @Test
    public void test_resume() {
        mMtpManager.resume();
    }

    /**
     * @brief Method to test deviceLanguageChanged
     */
    @Test
    public void test_deviceLanguageChanged() {
        mMtpManager.deviceLanguageChanged();
        Whitebox.setInternalState(mMtpManager, "mSourceNotifications", mSourceNotifications);
        mMtpManager.deviceLanguageChanged();
    }

    /**
     * @brief Method to test getSourceBrowse
     */
    @Test
    public void test_getSourceBrowse() {
        mMtpManager.getSourceBrowse();
    }

    /**
     * @brief Method to test updateElapsedTimeToDb
     */
    @Test
    public void test_updateElapsedTimeToDb() {
        mMtpManager.updateElapsedTimeToDb();
    }

    /**
     * @brief Method to test exitList
     */
    @Test
    public void test_exitList() {
        mMtpManager.exitList();
    }

    /**
     * @brief Method to test deviceType
     */
    @Test
    public void test_getDeviceType() {
        mMtpManager.getDeviceType();
    }

    /**
     * @brief Method to test onSystemStateChange
     */
    @Test
    public void test_onSystemStateChange() {
        mMtpManager.onSystemStateChange(mESystemState);
    }

    /**
     * @brief Method to test updateMtpSourceConnectionStatus
     */
    @Test
    public void test_updateMtpSourceConnectionStatus() {
        mMtpManager.updateMtpSourceConnectionStatus();
        Whitebox.setInternalState(mMtpManager, "mMtpInterface", (Object[]) null);
        mMtpManager.updateMtpSourceConnectionStatus();
    }

    /**
     * @brief Method to test getLastBrowseContext
     */
    @Test
    public void test_getLastBrowseContext() {
        mMtpManager.getLastBrowseContext();
    }

    /**
     * @brief Method to test getMtpInitStatus
     */
    @Test
    public void test_getMtpInitStatus() throws Exception {
        setReflectPrivateField("mMtpInterface").set(mMtpManager, mMtpInterface);
        Mockito.when(mMtpInterface.getMtpDeviceStatus(0, "1")).thenReturn(mMtpDeviceStatus);
    }

    /**
     * @brief Method to test searchMedia
     */
    @Test
    public void test_searchMedia() {
        int searchListSize = 0;
        String searchString = "";
        searchListSize = mMtpManager.searchMedia(searchString);
        mMtpManager.searchMedia("");
        Whitebox.setInternalState(mMtpManager, "mMtpInterface", (Object[]) null);
        mMtpManager.searchMedia("");
    }

    /**
     * @brief Method to test notifyIndexingStatus
     */
    @Test
    public void test_notifyIndexingStatus() {
        Whitebox.setInternalState(mMtpManager, "mSourceNotifications", mSourceNotifications);
        Whitebox.setInternalState(mMtpManager, "mMtpInterface", mMtpInterface);
        Whitebox.setInternalState(mMtpManager, "mUsbPortId", "1");
        when(mMediaIndexingStatus.getIndexingProgress()).thenReturn(1);
        when(mMediaIndexingStatus.getPort()).thenReturn(1);
        when(mMtpInterface.getCurrentTrackInfo()).thenReturn(null);
        mMtpManager.notifyIndexingStatus(mMediaIndexingStatus);
        when(mMtpInterface.getCurrentTrackInfo()).thenReturn(mTrackInfo);
        for (int i = 0; i < 5; i++) {
            when(mMediaIndexingStatus.getIndexingProgress()).thenReturn(i);
            mMtpManager.notifyIndexingStatus(mMediaIndexingStatus);
        }
    }

    /**
     * @brief Method to test notifyPlayStatus
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException.
     */
    @Test
    public void test_notifyPlayStatus() throws NoSuchFieldException, IllegalAccessException {
        int playStatus = Constants.PlayStatus.STOP;
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, mSourceNotifications);
        mMtpManager.notifyPlayStatus(playStatus);
        Mockito.verify(mSourceNotifications, atLeastOnce()).notifyPlayStatus(playStatus);
        Whitebox.setInternalState(mMtpManager, "mSourceNotifications", (Object[]) null);
        mMtpManager.notifyPlayStatus(playStatus);
    }

    /**
     * @brief Method to test notifyTrackChange
     */
    @Test
    public void test_notifyTrackChange() throws Exception {
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(0);
        mMtpManager.notifyTrackChange(mTrackInfo);
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, mSourceNotifications);
        setReflectPrivateField("mSourceStateInfo").set(mMtpManager, mSourceStateInfo);
        mMtpManager.notifyTrackChange(mTrackInfo);
    }

    /**
     * @brief Method to test getSearchItemSize
     */
    @Test
    public void test_getSearchItemSize() throws Exception {
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(0);
        setReflectPrivateField("mMtpInterface").set(mMtpManager, null);
        mMtpManager.getSearchItemSize("searchString", 1);
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, mSourceNotifications);
        setReflectPrivateField("mMtpInterface").set(mMtpManager, mMtpInterface);
        when(mMtpInterface.getSearchItemSize("searchString", 1)).thenReturn(1);
        assertEquals(mMtpManager.getSearchItemSize("searchString", 1), 1);
    }

    /**
     * @brief Method to test getCurrentTrackListSize
     */
    @Test
    public void test_getCurrentTrackListSize() throws Exception {
        setReflectPrivateField("mMtpInterface").set(mMtpManager, null);
        mMtpManager.getCurrentTrackListSize();
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, mSourceNotifications);
        setReflectPrivateField("mMtpInterface").set(mMtpManager, mMtpInterface);
        when(mMtpInterface.getCurrentTrackListSize()).thenReturn(1);
        assertEquals(mMtpManager.getCurrentTrackListSize(), 1);
    }

    /**
     * @brief Method to test getFolderListSize
     */
    @Test
    public void test_getFolderListSize() throws Exception {
        setReflectPrivateField("mMtpInterface").set(mMtpManager, null);
        mMtpManager.getFolderListSize(mBrowseContext);
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, mSourceNotifications);
        setReflectPrivateField("mMtpInterface").set(mMtpManager, mMtpInterface);
        when(mMtpInterface.getFolderListSize(mBrowseContext)).thenReturn(1);
        assertEquals(mMtpManager.getFolderListSize(mBrowseContext), 1);
    }

    /**
     * @brief Method to test onEisStateChange
     */
    @Test
    public void test_onEisStateChange() throws Exception {
        EISState state = EISState.Abnormal;
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, mSourceNotifications);
        mMtpManager.onEisStateChange(state);
    }

    /**
     * @brief Method to test getFolderItems
     */
    @Test
    public void test_getFolderItems() throws Exception {
        BrowseFilter browseFilter = mock(BrowseFilter.class);
        setReflectPrivateField("mMtpInterface").set(mMtpManager, null);
        mMtpManager.getCurrentTrackListSize();
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, mSourceNotifications);
        setReflectPrivateField("mMtpInterface").set(mMtpManager, mMtpInterface);
        mMtpManager.getFolderItems(browseFilter);
        Whitebox.setInternalState(mMtpManager, "mMtpInterface", (Object[]) null);
        mMtpManager.getFolderItems(browseFilter);
    }

    /**
     * @brief Method to test getCurrentTrackListItems
     */
    @Test
    public void test_getCurrentTrackListItems() throws Exception {
        BrowseFilter browseFilter = mock(BrowseFilter.class);
        setReflectPrivateField("mMtpInterface").set(mMtpManager, null);
        mMtpManager.getCurrentTrackListItems(1, 2);
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, mSourceNotifications);
        setReflectPrivateField("mMtpInterface").set(mMtpManager, mMtpInterface);
        mMtpManager.getCurrentTrackListItems(1, 2);
    }

    /**
     * @brief Method to test notifyShuffleStatus
     */
    @Test
    public void test_notifyShuffleStatus() throws Exception {
        int shuffleStatus = Constants.ShuffleStatus.SHUFFLE_OFF;
        mMtpManager.notifyShuffleStatus(shuffleStatus);
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, null);
        mMtpManager.notifyShuffleStatus(shuffleStatus);
        Whitebox.setInternalState(mMtpManager, "mSourceNotifications", mSourceNotifications);
        mMtpManager.notifyShuffleStatus(shuffleStatus);
    }

    /**
     * @brief Method to test notifyRepeatStatus
     */
    @Test
    public void test_notifyRepeatStatus() throws Exception {
        mMtpManager.notifyRepeatStatus(1);
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, null);
        mMtpManager.notifyRepeatStatus(1);
        Whitebox.setInternalState(mMtpManager, "mSourceNotifications", mSourceNotifications);
        mMtpManager.notifyRepeatStatus(1);
    }

    /**
     * @brief Method to test getCategoryListItems
     */
    @Test
    public void test_notifyCategoryListItems() throws Exception {
        BrowseList browseItemList = null;
        mMtpManager.notifyCategoryListItems(browseItemList);
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, null);
        mMtpManager.notifyCategoryListItems(browseItemList);
        Whitebox.setInternalState(mMtpManager, "mSourceNotifications", mSourceNotifications);
        mMtpManager.notifyCategoryListItems(browseItemList);
    }

    /**
     * @brief Method to test notifyFolderListItems
     */
    @Test
    public void test_notifyFolderListItems() throws Exception {
        BrowseList browseItemList = mock(BrowseList.class);
        mMtpManager.notifyFolderListItems(browseItemList);
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, null);
        mMtpManager.notifyFolderListItems(browseItemList);
        Whitebox.setInternalState(mMtpManager, "mSourceNotifications", mSourceNotifications);
        mMtpManager.notifyFolderListItems(browseItemList);
    }

    /**
     * @brief Method to test notifyConnectionStatus  with Connection status default
     */
    @Test
    public void test_notifyConnectionStatus() throws NoSuchFieldException, IllegalAccessException {
        DeviceConnectionInfo deviceConnectionInfo = mock(DeviceConnectionInfo.class);
        setReflectPrivateField("mSourceStateInfo").set(mMtpManager, mSourceStateInfo);
        mMtpManager.notifyConnectionStatus(deviceConnectionInfo);
        when(deviceConnectionInfo.getConnectionStatus()).thenReturn(2);
        when(deviceConnectionInfo.getSourceType()).thenReturn(2);
        mMtpManager.notifyConnectionStatus(deviceConnectionInfo);
        Whitebox.setInternalState(mMtpManager, "mSourceNotifications", mSourceNotifications);
        mMtpManager.notifyConnectionStatus(deviceConnectionInfo);
    }

    /**
     * @brief Method to test notifyConnectionStatus  with Connection status Connected
     */
    @Test
    public void test_notifyConnectionStatus_Satus_One() throws NoSuchFieldException, IllegalAccessException {
        DeviceConnectionInfo deviceConnectionInfo = mock(DeviceConnectionInfo.class);
        setReflectPrivateField("mSourceStateInfo").set(mMtpManager, mSourceStateInfo);
        when(deviceConnectionInfo.getConnectionStatus()).thenReturn(1);
        when(deviceConnectionInfo.getSourceType()).thenReturn(2);
        mMtpManager.notifyConnectionStatus(deviceConnectionInfo);
    }

    /**
     * @brief Method to test notifyConnectionStatus  with Connection status Connected
     */
    @Test
    public void test_notifyConnectionStatus_Satus_Zero() throws NoSuchFieldException, IllegalAccessException {
        DeviceConnectionInfo deviceConnectionInfo = mock(DeviceConnectionInfo.class);
        setReflectPrivateField("mSourceStateInfo").set(mMtpManager, mSourceStateInfo);
        when(deviceConnectionInfo.getConnectionStatus()).thenReturn(0);
        when(deviceConnectionInfo.getSourceType()).thenReturn(2);
        mMtpManager.notifyConnectionStatus(deviceConnectionInfo);
    }

    /**
     * @brief Method to test notifySeekChange
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException.
     */
    @Test
    public void test_notifySeekChange() throws NoSuchFieldException, IllegalAccessException {
        int elapsedTime = 0;
        int totalDuration = 0;
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, mSourceNotifications);
        mMtpManager.notifySeekChange(elapsedTime, totalDuration);
        Whitebox.setInternalState(mMtpManager, "mSourceNotifications", (Object[]) null);
        mMtpManager.notifySeekChange(elapsedTime, totalDuration);
    }


    /**
     * @brief Method to test notifyError
     */
    @Test
    public void test_notifyError() throws NoSuchFieldException, IllegalAccessException {
        mMtpManager.notifyError(1);
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, null);
        mMtpManager.notifyError(1);
        Whitebox.setInternalState(mMtpManager, "mSourceNotifications", mSourceNotifications);
        mMtpManager.notifyError(1);
    }


    /**
     * @brief Method to test notifyBrowseCategoryListSize
     */
    @Test
    public void test_notifyBrowseCategoryListSize() throws NoSuchFieldException, IllegalAccessException {
        mMtpManager.notifyBrowseCategoryListSize(1);
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, null);
        mMtpManager.notifyBrowseCategoryListSize(1);
        Whitebox.setInternalState(mMtpManager, "mSourceNotifications", mSourceNotifications);
        mMtpManager.notifyBrowseCategoryListSize(1);
    }

    /**
     * @brief Method to test notifyCurrentTrackListItems
     */
    @Test
    public void test_notifyCurrentTrackListItems() throws NoSuchFieldException, IllegalAccessException {
        BrowseList browseList = mock(BrowseList.class);
        mMtpManager.notifyCurrentTrackListItems(browseList);
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, null);
        mMtpManager.notifyCurrentTrackListItems(browseList);
        Whitebox.setInternalState(mMtpManager, "mSourceNotifications", mSourceNotifications);
        mMtpManager.notifyCurrentTrackListItems(browseList);
    }

    /**
     * @brief Method to test notifyAvailSearchCandicates
     */
    @Test
    public void test_notifyAvailSearchCandicates() throws NoSuchFieldException, IllegalAccessException {
        BrowseList browseList = mock(BrowseList.class);
        mMtpManager.notifyAvailSearchCandicates("search");
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, null);
        mMtpManager.notifyAvailSearchCandicates("search");
        Whitebox.setInternalState(mMtpManager, "mSourceNotifications", mSourceNotifications);
        mMtpManager.notifyAvailSearchCandicates("search");
    }

    /**
     * @brief Test case for onServiceConnected method
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        Field mMtpServiceConnection = mMtpManager.getClass().getDeclaredField("mMtpServiceConnection");
        mMtpServiceConnection.setAccessible(true);
        Object obj = mMtpServiceConnection.get(mMtpManager);
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        IBinder iBinder = mock(IBinder.class);
        onServiceConnected.setAccessible(true);
        IMtpServiceCallBacks mIMtpServiceCallBacks = mock(IMtpServiceCallBacks.class);
        when(IMtpServiceCallBacks.Stub.asInterface(iBinder)).thenReturn(mIMtpServiceCallBacks);
        try {
            onServiceConnected.invoke(obj, null, iBinder);
        } catch (IllegalAccessException | InvocationTargetException e) {
            TraceLog.exceptionLog("Exception", e);
        }
    }

    /**
     * @brief Test case for onServiceDisConnected method
     */
    @Test
    public void test_onServiceDisConnected() throws Exception {
        Field mMtpServiceConnection = mMtpManager.getClass().getDeclaredField("mMtpServiceConnection");
        mMtpServiceConnection.setAccessible(true);
        Object obj = mMtpServiceConnection.get(mMtpManager);
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        IBinder iBinder = mock(IBinder.class);
        onServiceConnected.setAccessible(true);
        IMtpServiceCallBacks mIMtpServiceCallBacks = mock(IMtpServiceCallBacks.class);
        setReflectPrivateField("mIMtpServiceCallBacks").set(mMtpManager, mIMtpServiceCallBacks);
        ComponentName componentName = mock(ComponentName.class);
        onServiceConnected.invoke(obj, componentName);
    }

    /**
     * @brief Method to test notify DB Error
     * @throws NoSuchFieldException : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException.
     */
    @Test
    public void test_notifyDbError() throws NoSuchFieldException, IllegalAccessException {
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, mSourceNotifications);
        mMtpManager.notifyDbError();
        Whitebox.setInternalState(mMtpManager, "mSourceNotifications", (Object[]) null);
        mMtpManager.notifyDbError();
    }

    /**
     * @brief Method to test show ipc on start
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Start() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, mSourceNotifications);
        setReflectPrivateField("mSourceType").set(mMtpManager, Constants.SourceType.USB1);
        setReflectPrivateField("mSourceStateInfo").set(mMtpManager, mSourceStateInfo);
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.READY);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        TrackInfo trackInfo = new TrackInfo(mediaMetaData, 0, 0);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mMtpManager, Constants.IpcNotificationType.IPC_DEFAULT, trackInfo);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce())
                .notifyAudioStatus(IpcManagerConstants.MediaInfoCode.USB1);
    }

    /**
     * @brief Method to test show ipc for no device
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Device_Disconnected() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, mSourceNotifications);
        setReflectPrivateField("mSourceType").set(mMtpManager, Constants.SourceType.USB1);
        setReflectPrivateField("mSourceStateInfo").set(mMtpManager, mSourceStateInfo);
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.DEVICE_DISCONNECTED);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(false);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        TrackInfo trackInfo = new TrackInfo(mediaMetaData, 0, 0);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mMtpManager, Constants.IpcNotificationType.IPC_DEFAULT, trackInfo);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce()).notifyAudioStatus(IpcManagerConstants.MediaInfoCode.USB1);
    }

    /**
     * @brief Method to test show ipc for device disconnected for model wl mx
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Device_Disconnected_WLMX() throws Exception {
        ISourceNotifications sourceNotifications = mock(ISourceNotifications.class);
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, mSourceNotifications);
        setReflectPrivateField("mSourceType").set(mMtpManager, Constants.SourceType.USB1);
        setReflectPrivateField("mSourceStateInfo").set(mMtpManager, mSourceStateInfo);
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.DEVICE_DISCONNECTED);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(true);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        TrackInfo trackInfo = new TrackInfo(mediaMetaData, 0, 0);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mMtpManager, Constants.IpcNotificationType.IPC_DEFAULT, trackInfo);
    }

    /**
     * @brief Method to test show ipc for track change for model wl mx
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Track_Change() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, mSourceNotifications);
        setReflectPrivateField("mSourceType").set(mMtpManager, Constants.SourceType.USB1);
        setReflectPrivateField("mSourceStateInfo").set(mMtpManager, mSourceStateInfo);
        String trackName = "dancing";
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.READY);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(false);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels())).thenReturn(false);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        mediaMetaData.setAlbumSongName(trackName);
        TrackInfo trackInfo = new TrackInfo(mediaMetaData, 0, 0);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mMtpManager, Constants.IpcNotificationType.IPC_TRACK, trackInfo);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce()).notifyAudioStatus(IpcManagerConstants.MediaInfoCode.USB1, trackName);
    }

    /**
     * @brief Method to test show ipc for track change for model wl mx
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Track_Change_Wl_MX() throws Exception {
        String artistName = "AbaAba";
        ISourceNotifications sourceNotifications = mock(ISourceNotifications.class);
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, mSourceNotifications);
        setReflectPrivateField("mSourceType").set(mMtpManager, Constants.SourceType.USB1);
        setReflectPrivateField("mSourceStateInfo").set(mMtpManager, mSourceStateInfo);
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
                .invoke(mMtpManager, Constants.IpcNotificationType.IPC_TRACK, trackInfo);
    }

    /**
     * @brief Method to test show ipc for track change for model bev ducato
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Track_Change_Bev_Ducato() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, mSourceNotifications);
        setReflectPrivateField("mSourceType").set(mMtpManager, Constants.SourceType.USB1);
        setReflectPrivateField("mSourceStateInfo").set(mMtpManager, mSourceStateInfo);
        setReflectPrivateField("mMediaConfigManager").set(mMtpManager, mMediaConfigManager);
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
                .invoke(mMtpManager, Constants.IpcNotificationType.IPC_TRACK, trackInfo);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce())
                .notifyAudioStatus(IpcManagerConstants.MediaInfoCode.USB1, artistName, albumName, trackName);
    }

    /**
     * @brief Method to test show ipc for track change for Mca Renegade
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Track_Change_Mca_Renagade() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, mSourceNotifications);
        setReflectPrivateField("mSourceType").set(mMtpManager, Constants.SourceType.USB1);
        setReflectPrivateField("mSourceStateInfo").set(mMtpManager, mSourceStateInfo);
        setReflectPrivateField("mMediaConfigManager").set(mMtpManager, mMediaConfigManager);
        String trackName = "dancing";
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.READY);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(false);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels())).thenReturn(false);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        mediaMetaData.setAlbumSongName(trackName);
        TrackInfo trackInfo = new TrackInfo(mediaMetaData, 0, 0);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mMtpManager, Constants.IpcNotificationType.IPC_TRACK, trackInfo);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce())
                .notifyAudioStatus(IpcManagerConstants.MediaInfoCode.USB1, trackName);
    }

    /**
     * @brief Method to test show ipc for Mca Renegade track is null
     * @throws Exception : Handles exception
     */
    @Test
    public void test_showIpc_Track_Change_Mca_Renagade_null_track() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, mSourceNotifications);
        setReflectPrivateField("mSourceType").set(mMtpManager, Constants.SourceType.USB1);
        setReflectPrivateField("mSourceStateInfo").set(mMtpManager, mSourceStateInfo);
        setReflectPrivateField("mMediaConfigManager").set(mMtpManager, mMediaConfigManager);
        Mockito.when(mSourceStateInfo.getSourceStatus()).thenReturn(Constants.SourceState.READY);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getMcaBaseModels())).thenReturn(true);
        String methodName = "showIpcInfo";
        MediaMetaData mediaMetaData = new MediaMetaData();
        mediaMetaData.setAlbumSongName(null);
        setReflectPrivateMethod(methodName, int.class, TrackInfo.class)
                .invoke(mMtpManager, Constants.IpcNotificationType.IPC_TRACK, null);
        Mockito.verify(mMediaIpcSrvManager, atLeastOnce())
                .notifyAudioStatus(IpcManagerConstants.MediaInfoCode.USB1, null);
    }

    /**
     * @brief Method to test show ipc for device disconnected for model wl mx
     * @throws Exception : Handles exception
     */
    @Test
    public void test_clearIpc_audio_on_error() throws Exception {
        setReflectPrivateField("mSourceNotifications").set(mMtpManager, mSourceNotifications);
        setReflectPrivateField("mESystemState").set(mMtpManager, mESystemState);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getMcaBaseModels())).thenReturn(true);
        String methodName = "clearIpcAudioOnError";
        setReflectPrivateMethod(methodName).invoke(mMtpManager);
        Mockito.verify(mMediaConfigManager, atLeastOnce()).validateVehicleModel(Constants.getMcaBaseModels());
    }

    /**
     * @brief Method to test get serial number.
     */
    @Test
    public void test_getSerialNumber() {
        assertEquals("", mMtpManager.getSerialNumber());
    }

    /**`
     * @brief Method for reflection of private method with parameter
     * @param name : Name of method to be used reflection
     * @param parameterTypes : Types of parameter in the method
     * @return Method : reflection of the method
     * @throws Exception : Handles unhandled exception
     */
    public Method setReflectPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mMtpManager.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**`
     * @brief Method for reflection of private method with parameter
     * @param name : Name of method to be used reflection
     * @return Method : reflection of the method
     * @throws Exception : Handles unhandled exception
     */
    public Method setReflectPrivateMethod(String name) throws Exception {
        Method method = mMtpManager.getClass().getDeclaredMethod(name);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable : name of the declared variable
     * @return Field : object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mMtpManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief Method to test exitBrowse
     */
    @Test
    public void test_exitBrowse() {
        mMtpManager.exitBrowse();
    }

    /**
     * @brief Method to test getRootFolderListSize
     */
    @Test
    public void test_getRootFolderListSize() {
        mMtpManager.getRootFolderListSize();
    }

    /**
     * @brief Method to test selectRootFolderItem
     */
    @Test
    public void test_selectRootFolderItem() {
        mMtpManager.selectRootFolderItem(1);
    }

    /**
     * Method to test onAudioModeChange.
     */
    @Test
    public void test_onAudioModeChange() {
        Whitebox.setInternalState(mMtpManager, "mMediaConfigManager",
                mMediaConfigManager);
        mMtpManager.onAudioModeChange(EAudioMode.Off);
        mMtpManager.onAudioModeChange(null);
        mMtpManager.onAudioModeChange(EAudioMode.Off);
        mMtpManager.onAudioModeChange(EAudioMode.On);
        mMtpManager.onAudioModeChange(EAudioMode.OnExEnt);
        when(mMediaConfigManager.validateVehicleModel(any()))
                .thenReturn(true);
        mMtpManager.onAudioModeChange(EAudioMode.Off);
    }

    /**
     * @brief Method to test_getDeviceName.
     */
    @Test
    public void test_getDeviceName() {
        mMtpManager.getDeviceName();
    }

    /**
     * @brief Method to test_handleIpcSongTitleNotAvailable
     * @throws Exception : handles exception
     */
    @Test
    public void test_handleIpcSongTitleNotAvailable1() throws Exception {
        Whitebox.invokeMethod(mMtpManager, "handleIpcSongTitleNotAvailable", "test");
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getMcaBaseModels())).thenReturn(true);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())).thenReturn(false);
        Mockito.when(mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels())).thenReturn(false);
    }

    /**
     * @brief Method for test_startConnectionWaitTimer.
     */
    @Test
    public void test_startConnectionWaitTimer() throws Exception {
        Whitebox.invokeMethod(mMtpManager, "startConnectionWaitTimer");
        Whitebox.setInternalState(mMtpManager, "mConnectionStatus", Constants.ConnectionStatus.CONNECTED);
        Whitebox.invokeMethod(mMtpManager, "startConnectionWaitTimer");
    }

    /**
     * @brief Method to test switchSource
     */
    @Test
    public void test_switchSource() {
        mMtpManager.switchSource(1);
    }

    /**
     * @brief Method to test _getUsbPortId
     */
    @Test
    public void test_getUsbPortId() {
        mMtpManager.getUsbPortId();
    }
}