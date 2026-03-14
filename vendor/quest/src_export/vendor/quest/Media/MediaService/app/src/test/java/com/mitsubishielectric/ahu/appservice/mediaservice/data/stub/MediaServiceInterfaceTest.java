/**
 * @file        MediaServiceInterfaceTest.java
 * @brief       This file contains the Junit test cases for MediaServiceInterface class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi T M
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.stub;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.mediaservice.data.aux.AuxManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.driverdistraction.DriverDistractionManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.factory.SourceFactory;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount.PersonalAccountListener;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount.UserSettings;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.ExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaInfotainmentStateManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaUtils;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.VehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.List;

import static junit.framework.Assert.assertNull;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methods;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Class contains the JUnit test cases for MediaServiceInterface class.
 * All the test cases for methods in the MediaServiceInterface is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, AuxManager.class, MediaServiceManager.class,
        MediaUtils.class, ICpuComServiceListener.Stub.class, SourceFactory.class, UserSettings.class,
        DriverDistractionManager.class, MediaInfotainmentStateManager.class, LogUtility.class,
        IVehiclePowerServiceListener.class, IVehiclePowerServiceListener.Stub.class,
        IExternalInputKeyServiceListener.Stub.class})
public class MediaServiceInterfaceTest {

    /**
     * Mock of MediaServiceManager class.
     */
    @Mock
    MediaServiceInterface mMediaServiceInterface;
    /**
     * Mock of MediaServiceManager class.
     */
    MediaServiceManager mMediaServiceManager;

    /**
     * Mock of MediaServiceInterface class.
     */
    MediaServiceInterface mOriginalMediaServiceInterface;

    /**
     * Mock of TrackInfo class.
     */
    @Mock
    private TrackInfo mTrackInfo;

    /**
     * Mock of SourceStateInfo class.
     */
    @Mock
    private SourceStateInfo mSourceStateInfo;

    /**
     * Mock of BrowseContext class.
     */
    @Mock
    private BrowseContext mBrowseContext;

    /**
     * Mock of list of SectionIndex items.
     */
    @Mock
    private List<AbcSectionIndex> mSectionIndex;

    /**
     * Mock of IndexingStatus class.
     */
    @Mock
    private MediaIndexingStatus mMediaIndexingStatus;

    /**
     * Mock of ControllerList class.
     */
    @Mock
    private ControllerList mControllerList;

    /**
     * @brief Method to initialise all object
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(UserSettings.class);
        PowerMockito.mockStatic(DriverDistractionManager.class);
        PowerMockito.mockStatic(MediaInfotainmentStateManager.class);
        PowerMockito.mockStatic(IVehiclePowerServiceListener.class);
        PowerMockito.mockStatic(IVehiclePowerServiceListener.Stub.class);
        PowerMockito.mockStatic(IPersonalAccountListener.Stub.class);
        PowerMockito.mockStatic(PersonalAccountListener.class);
        PowerMockito.mockStatic(VehiclePowerServiceListener.class);
        PowerMockito.mockStatic(ExternalInputKeyServiceListener.class);
        PowerMockito.mockStatic(IExternalInputKeyServiceListener.Stub.class);
        suppress(constructor(IVehiclePowerServiceListener.Stub.class));
        suppress(methodsDeclaredIn(UserSettings.class));
        suppress(constructor(VehiclePowerServiceListener.class));
        suppress(constructor(ExternalInputKeyServiceListener.class));
        suppress(constructor(IPersonalAccountListener.Stub.class));
        suppress(methodsDeclaredIn(IVehiclePowerServiceListener.Stub.class));
        suppress(methodsDeclaredIn(IPersonalAccountListener.Stub.class));
        LogUtility utility = mock(LogUtility.class);
        MockitoAnnotations.initMocks(this);
        mOriginalMediaServiceInterface = new MediaServiceInterface();
        mMediaServiceManager = mock(MediaServiceManager.class);
        FieldSetter.setField(mMediaServiceInterface,
                MediaServiceInterface.class.getDeclaredField("mLogUtility"),
                utility);
        FieldSetter.setField(mOriginalMediaServiceInterface,
                MediaServiceInterface.class.getDeclaredField("mLogUtility"),
                utility);
        FieldSetter.setField(mOriginalMediaServiceInterface,
                MediaServiceInterface.class.getDeclaredField("mMediaServiceManager"),
                mMediaServiceManager);
    }

    /**
     * @brief Method to test switch to source.
     */
    @Test
    public void test_switchSource() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.switchSource(Constants.SourceType.USB1);
    }

    /**
     * @brief Method to test switch to source.
     */
    @Test
    public void test_switchSource_InvalidArgument() throws Exception {
        mMediaServiceInterface.switchSource(10);
    }

    /**
     * @brief Method to test play song.
     */

    @Test
    public void test_play() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.play();
    }

    /**
     * @brief Method to test pause song.
     */
    @Test
    public void test_pause() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.pause();
    }

    /**
     * @brief Method to test get current source.
     */
    @Test
    public void test_getCurrentSource() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getCurrentSource();
    }

    /**
     * @brief Method to test get current play status.
     */
    @Test
    public void test_getCurrentPlayStatus() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getCurrentPlayStatus();
    }

    /**
     * @brief Method to test get connection status.
     */
    @Test
    public void test_getConnectionStatus() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getConnectionStatus(Constants.ConnectionStatus.NOT_SUPPORTED);
    }

    /**
     * @throws RemoteException : Handles unhandled RemoteException
     * @brief Method to test get availability status.
     */
    @Test
    public void test_getAvailabilityStatus() throws RemoteException {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getAvailabilityStatus(Constants.AvailabilityStatus.NOT_AVAILABLE);
    }

    /**
     * @brief Method to test get current tracking info.
     */
    @Test
    public void test_getCurrentTrackInfo() throws RemoteException {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getCurrentTrackInfo();
    }

    /**
     * @brief Method to test skip current song to next or previous.
     */
    @Test
    public void test_skip() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.skip(Constants.SkipDirection.PREV, Constants.DEFAULT_INT_VALUE_ZERO);
    }

    /**
     * @brief Method to test forwardRewindSkip method.
     */
    @Test
    public void test_forwardRewindSkip() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.forwardRewindSkip(Constants.SkipDirection.FORWARD);
    }

    /**
     * @brief Method to test jump to required position..
     */
    @Test
    public void test_jumpToPosition() throws RemoteException {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.jumpToPosition(1);
    }

    /**
     * @brief Method to test get album art
     */
    @Test
    public void test_getCurrentAlbumArt() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getCurrentAlbumArt();
    }

    /**
     * @brief Method to test getSourceStateInfo method.
     */
    @Test
    public void test_sourceStateInfo() throws RemoteException {
        Mockito.when(mMediaServiceInterface.getSourceStateInfo()).thenReturn(mSourceStateInfo);
        assertEquals(mSourceStateInfo, mMediaServiceInterface.getSourceStateInfo());
    }

    /**
     * @brief Method to test get Error status method.
     */
    @Test
    public void test_getErrorStatus() throws RemoteException {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getErrorStatus();
    }

    /**
     * @brief Method to test get FavoriteSources.
     */
    @Test
    public void test_getFavoriteSources() throws RemoteException {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getFavoriteSources();
    }

    /**
     * @brief Method to test set favorite sources
     */
    @Test
    public void test_setFavoriteSources() throws RemoteException {
        int[] array = {1, 2, 3};
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.setFavoriteSources(array);
    }

    /**
     * @brief Method to test get source items
     */
    @Test
    public void test_getSourceItems() throws RemoteException {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getSourceItems();
    }

    /**
     * @brief Method to test set source items
     */
    @Test
    public void test_setSourceItems() throws RemoteException {
        int[] array = {1, 2, 3};
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.setSourceItems(array);
    }

    /**
     * @brief Method to test get repeat status method.
     */
    @Test
    public void test_getRepeatStatus() throws RemoteException {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getRepeatStatus();
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test set repeat status repeat off.
     */
    @Test
    public void test_setRepeatStatus() throws RemoteException {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.setRepeatStatus(Constants.RepeatStatus.REPEAT_OFF);
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test get shuffle status.
     */
    @Test
    public void test_getShuffleStatus() throws RemoteException {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getShuffleStatus();
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test set shuffle status.
     */
    @Test
    public void test_setShuffleStatus() throws RemoteException {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
    }

    /**
     * @brief Method to test get ThumbDown state.
     */
    @Test
    public void test_getThumbDownState() throws RemoteException {
        MediaServiceManager mediaServiceManager = mock(MediaServiceManager.class);
        Whitebox.setInternalState(mOriginalMediaServiceInterface, "mMediaServiceManager", mediaServiceManager);
        when(mediaServiceManager.isMediaServiceReady()).thenReturn(true);
        when(mediaServiceManager.getThumbDownState()).thenReturn(true);
        assertTrue(mOriginalMediaServiceInterface.getThumbDownState());
    }

    /**
     * @brief Method to test set ThumbDown state.
     */
    @Test
    public void test_setThumbDownState() throws RemoteException {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.setThumbDownState(Constants.CONST_FALSE);
    }

    /**
     * @brief Method to test get ThumbUp state.
     */
    @Test
    public void test_getThumbUpState() throws RemoteException {
        MediaServiceManager mediaServiceManager = mock(MediaServiceManager.class);
        Whitebox.setInternalState(mOriginalMediaServiceInterface, "mMediaServiceManager", mediaServiceManager);
        when(mediaServiceManager.isMediaServiceReady()).thenReturn(true);
        when(mediaServiceManager.getThumbUpState()).thenReturn(true);
        assertTrue(mOriginalMediaServiceInterface.getThumbUpState());
    }

    /**
     * @brief Method to test set ThumbUp state.
     */
    @Test
    public void test_setThumbUpState() throws RemoteException {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.setThumbUpState(Constants.CONST_TRUE);
    }

    /**
     * @brief Method to test get controller list.
     */
    @Test
    public void test_getControllerList() throws RemoteException {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getControllerList();
    }

    /**
     * @throws RemoteException
     * @brief Method to test seek media
     */
    @Test
    public void test_seekMedia() throws RemoteException {
        SeekInfo seekInfo = new SeekInfo(1, 3);
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.seekMedia(seekInfo);
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test getIndexingStatus.
     */
    @Test
    public void test_getIndexingStatus() throws RemoteException {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getIndexingStatus();
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test getCategoryListSize.
     */
    @Test
    public void test_getCategoryListSize() throws RemoteException {
        BrowseContext browseContext = new BrowseContext(1, "2", 3);
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getCategoryListSize(browseContext);
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test getFolderListSize.
     */
    @Test
    public void test_getFolderListSize() throws RemoteException {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getFolderListSize(mBrowseContext);
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test getCategoryListItems.
     */
    @Test
    public void test_getCategoryListItems() throws RemoteException {
        BrowseFilter browseFilter = new BrowseFilter(mBrowseContext, 1, 5);
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getCategoryListItems(browseFilter);
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test getFolderItems.
     */
    @Test
    public void test_getFolderItems() throws RemoteException {
        BrowseFilter browseFilter = new BrowseFilter(mBrowseContext, 1, 5);
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getFolderItems(browseFilter);
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test playUsingContext.
     */
    @Test
    public void test_playUsingContext() throws RemoteException {
        mBrowseContext = new BrowseContext(1, "2", 3);
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.playUsingContext(mBrowseContext);
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test getSearchItemSize.
     */
    @Test
    public void test_getSearchItemSize() throws RemoteException {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getSearchItemSize("song", 1);
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test getAbcIndexTable.
     */
    @Test
    public void test_getAbcIndexTable() throws RemoteException {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getAbcIndexTable();
    }

    /**
     * @throws RemoteException: Handles unhandled RemoteException
     * @brief Method to test exitBrowse
     */
    @Test
    public void test_exitBrowse() throws RemoteException {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.exitBrowse();
    }

    /**
     * @brief Method to test getRecentSourceList method.
     */
    @Test
    public void test_getRecentSourceList() throws RemoteException {
        mOriginalMediaServiceInterface.getRecentSourceList(Constants.ScreenSize.EIGHT_POINT_FOUR);
    }

    /**
     * @throws RemoteException : Handles remote exception
     * @brief Method to test show function not available popup during emergency call.
     */
    @Test
    public void test_showEmergencyCallActivePopup() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.showEmergencyCallActivePopup(Constants.ECallModuleType.MEDIA);
    }

    /**
     * @throws RemoteException : Handles remote exception
     * @brief Method to test get getEmergencyCallStatus.
     */
    @Test
    public void test_getEmergencyCallStatus() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getEmergencyCallStatus();
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test get getBtBrowseListCompletionStatus.
     */
    @Test
    public void test_getBtBrowseListCompletionStatus() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getBtBrowseListCompletionStatus();
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test bt paired device available
     */
    @Test
    public void test_isBtPairedDeviceAvailable() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.isBtPairedDeviceAvailable();
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test getSourceStateInfo method.
     */
    @Test
    public void test_getSourceStateInfo() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getSourceStateInfo();
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test getMediaInitData method.
     */
    @Test
    public void test_getMediaInitData() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getMediaInitData();
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test getCurrentTrackListSize method.
     */
    @Test
    public void test_getCurrentTrackListSize() throws Exception {
        mOriginalMediaServiceInterface.getCurrentTrackListSize();
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test isCurrentPlayingList method.
     */
    @Test
    public void test_isCurrentPlayingList() throws Exception {
        mOriginalMediaServiceInterface.isCurrentPlayingList(mBrowseContext);
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test isProjectionSource method.
     */
    @Test
    public void test_isProjectionSource() throws Exception {
        mOriginalMediaServiceInterface.isProjectionSource(1);
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test isProjectionSourceActive.
     */
    @Test
    public void test_isProjectionSourceActive() throws Exception {
        mOriginalMediaServiceInterface.isProjectionSourceActive();
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test showProjection method.
     */
    @Test
    public void test_showProjection() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.showProjection();
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test getTopActivityName method.
     */
    @Test
    public void test_getTopActivityName() throws Exception {
        mOriginalMediaServiceInterface.getTopActivityName();
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test isPhoneCallActive method
     */
    @Test
    public void test_isPhoneCallActive() throws Exception {
        mOriginalMediaServiceInterface.isPhoneCallActive();
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test setMediaHmiAlive method.
     */
    @Test
    public void test_setMediaHmiAlive() throws Exception {
        mOriginalMediaServiceInterface.setMediaHmiAlive();
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test the current track list to HMI.
     */
    @Test
    public void test_getCurrentTrackListItems() throws Exception {
        mOriginalMediaServiceInterface.getCurrentTrackListItems(1, 5);
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test the start Or Stop Search.
     */
    @Test
    public void test_startOrStopSearch() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.startOrStopSearch(1, Constants.SearchStatus.SEARCH_STOP_DONE, "");
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test the Search Character Candidates.
     */
    @Test
    public void test_getSearchCharacterCandidates() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getSearchCharacterCandidates();
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test Function which informs service the list has exited.
     */
    @Test
    public void test_exitList() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.exitList();
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test playConfirmationTone method.
     */
    @Test
    public void test_playConfirmationTone() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.playConfirmationTone(1);
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test function to get msp logo path.
     */
    @Test
    public void test_getCurrentMspLogo() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getCurrentMspLogo();
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test getJudgementState method.
     */
    @Test
    public void test_getJudgementState() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getJudgementState(Constants.JudgmentState.NOT_RESTRICTED);
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test getVehicleConfiguration method.
     */
    @Test
    public void test_getVehicleConfiguration() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getVehicleConfiguration();
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test getShortcuts method.
     */
    @Test
    public void test_getShortcuts() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getShortcuts();
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test addShortcutId method.
     */
    @Test
    public void test_addShortcutId() throws Exception {
        mOriginalMediaServiceInterface.addShortcutId("", 1, "");
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test removeShortcut method.
     */
    @Test
    public void test_removeShortcut() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.removeShortcut("");
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test the function to select root folder item from multi partition.
     */
    @Test
    public void test_selectRootFolderItem() throws Exception {
        mOriginalMediaServiceInterface.selectRootFolderItem(1);
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test playPressAction method.
     */
    @Test
    public void test_playPressAction() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.playPressAction(1);
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test pausePressAction method.
     */
    @Test
    public void test_pausePressAction() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.pausePressAction(1);
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test nextPressAction method.
     */
    @Test
    public void test_nextPressAction() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.nextPressAction(1);
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test previousPressAction method.
     */
    @Test
    public void test_previousPressAction() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.previousPressAction(1);
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test shufflePressAction method.
     */
    @Test
    public void test_shufflePressAction() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.shufflePressAction(1, 1);
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test repeatPressAction method.
     */
    @Test
    public void test_repeatPressAction() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.repeatPressAction(1, 1);
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test getLastAttachedDeviceType method.
     */
    @Test
    public void test_getLastAttachedDeviceType() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getLastAttachedDeviceType(0);
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test changeAudioSource method.
     */
    @Test
    public void test_changeAudioSource() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.changeAudioSource(0);
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test setMediaHmiReady method.
     */
    @Test
    public void test_setMediaHmiReady() throws Exception {
        mOriginalMediaServiceInterface.setMediaHmiReady();
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test showKeysensePopup method.
     */
    @Test
    public void test_showKeysensePopup() throws Exception {
        mOriginalMediaServiceInterface.showKeysensePopup();
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test getKeySenseMuteStatus method.
     */
    @Test
    public void test_getKeySenseMuteStatus() throws Exception {
        mOriginalMediaServiceInterface.getKeySenseMuteStatus();
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test getStartedButtonActivated method.
     */
    @Test
    public void test_getStartedButtonActivated() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.getStartedButtonActivated();
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test isAlexaLinked method.
     */
    @Test
    public void test_isAlexaLinked() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.isAlexaLinked();
    }

    /**
     * @throws Exception : Handles remote exception
     * @brief Method to test alexaButtonActivated method.
     */
    @Test
    public void test_alexaButtonActivated() throws Exception {
        when(mMediaServiceManager.isMediaServiceReady()).thenReturn(true);
        mOriginalMediaServiceInterface.alexaButtonActivated();
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mMediaServiceInterface = null;
    }
}