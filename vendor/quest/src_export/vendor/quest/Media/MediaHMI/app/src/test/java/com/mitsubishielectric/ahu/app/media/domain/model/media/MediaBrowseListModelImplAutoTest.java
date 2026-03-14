/**
 * @file        MediaBrowseListModelImplAutoTest.java
 * @brief       This file contains test implementation of MediaBrowseListModelImpl class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Jinu J
 */
package com.mitsubishielectric.ahu.app.media.domain.model.media;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.Subject;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IAuxPlayingPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IMediaBrowseListPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.MediaBrowseListPresenterImpl;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;
import java.util.List;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ServiceEvent.AIDL_NOTIFY_MTP_BROWSE_LIST_SIZE;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.method;

/**
 * @brief Test for MediaBrowseListModelImpl class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, ServiceInterfaceManager.class, MediaBaseModelImpl.class})
public class MediaBrowseListModelImplAutoTest {

    /**
     * Variable to store mock object of IMediaBrowseListPresenter
     */
    @Mock
    IMediaBrowseListPresenter mMediaBrowseListPresenter;
    /**
     * Variable to store mock object of IMediaBasePresenter
     */
    @Mock
    IMediaBasePresenter mMediaBasePresenter;
    /**
     * Variable to store mock object of mEventList
     */
    @Mock
    ArrayList<Integer> mEventList;
    /**
     * Variable to store mock object of MediaBrowseListModelImpl
     */
    MediaBrowseListModelImpl mediaBrowseListModelImpl;
    /**
     * Variable to store mock object of ServiceInterfaceManager
     */
    @Mock
    ServiceInterfaceManager mServiceInterfaceManager;
    /**
     * Variable to store mock object of MediaHmiServiceInterface
     */
    @Mock
    MediaHmiServiceInterface mMediaHmiServiceInterface;
    /**
     * Variable to store mock object of MediaHmiData
     */
    @Mock
    MediaHmiData mMediaHmiData;
    /**
     * Variable to store mock object of ServiceEventManager
     */
    @Mock
    ServiceEventManager mServiceEventManager;
    /**
     * Variable to store mock object of RadioHmiData
     */
    @Mock
    RadioHmiData mRadioHmiData;
    /**
     * Variable to store mock object of RadioHmiServiceInterface
     */
    @Mock
    RadioHmiServiceInterface mRadioHmiServiceInterface;
    /**
     * Variable to store mock object of MediaHmiSettingsServiceInterface
     */
    @Mock
    MediaHmiSettingsServiceInterface mMediaHmiSettingsServiceInterface;
    /**
     * Variable to store mock object of BrowseContext
     */
    @Mock
    BrowseContext browseContext;

    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(MediaBaseModelImpl.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        PowerMockito.suppress(method(MediaBaseModelImpl.class, "initBaseModel",
                MediaBrowseListPresenterImpl.class));
        MockitoAnnotations.initMocks(this);
        mServiceInterfaceManager = mock(ServiceInterfaceManager.class);
        PowerMockito.when(ServiceInterfaceManager.getInstance())
                .thenReturn(mServiceInterfaceManager);
        mRadioHmiServiceInterface = mock(RadioHmiServiceInterface.class);
        when(mServiceInterfaceManager.getRadioHmiServiceInterface())
                .thenReturn(mRadioHmiServiceInterface);
        mRadioHmiData = mock(RadioHmiData.class);
        when(mServiceInterfaceManager.getRadioHmiData())
                .thenReturn(mRadioHmiData);
        mMediaHmiData = mock(MediaHmiData.class);
        when(mServiceInterfaceManager.getMediaHmiData())
                .thenReturn(mMediaHmiData);
        mMediaHmiServiceInterface = mock(MediaHmiServiceInterface.class);
        when(mServiceInterfaceManager.getMediaHmiServiceInterface())
                .thenReturn(mMediaHmiServiceInterface);
        mServiceEventManager = mock(ServiceEventManager.class);
        when(mServiceInterfaceManager.getServiceEventManager())
                .thenReturn(mServiceEventManager);
        mMediaHmiSettingsServiceInterface = mock(MediaHmiSettingsServiceInterface.class);
        when(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface())
                .thenReturn(mMediaHmiSettingsServiceInterface);
        mediaBrowseListModelImpl = new MediaBrowseListModelImpl(mMediaBrowseListPresenter);
        MediaBaseModelImpl model = mediaBrowseListModelImpl;
        Whitebox.setInternalState(model, "mLogUtility", logUtility);
    }

    /**
     * @breif Method to test getCategoryListSize
     */
    @Test
    public void testGetCategoryListSize() throws Exception {
        int result = mediaBrowseListModelImpl.getCategoryListSize(new BrowseContext(0, "songId", 0));
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getFolderListSize
     */
    @Test
    public void testGetFolderListSize() throws Exception {
        int result = mediaBrowseListModelImpl.getFolderListSize(new BrowseContext(0, "songId", 0));
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test playUsingContext
     */
    @Test
    public void testPlayUsingContext() throws Exception {
        mediaBrowseListModelImpl.playUsingContext(new BrowseContext(0, "songId", 0));
    }

    /**
     * @breif Method to test startOrStopSearch
     */
    @Test
    public void teststartOrStopSearch() throws Exception {
        mediaBrowseListModelImpl.startOrStopSearch(0, 0, "");
    }

    /**
     * @breif Method to test getCategoryListItems
     */
    @Test
    public void testGetCategoryListItems() throws Exception {
        mediaBrowseListModelImpl.getCategoryListItems(null);
    }

    /**
     * @breif Method to test getFolderItems
     */
    @Test
    public void testGetFolderItems() throws Exception {
        mediaBrowseListModelImpl.getFolderItems(null);
    }

    /**
     * @breif Method to test exitList
     */
    @Test
    public void testExitList() throws Exception {
        mediaBrowseListModelImpl.exitList();
    }

    /**
     * @breif Method to test getSearchItemSize
     */
    @Test
    public void testGetSearchItemSize() throws Exception {
        int result = mediaBrowseListModelImpl.getSearchItemSize("searchString", 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getAvailableAbcChars
     */
    @Test
    public void testGetAvailableAbcChars() throws Exception {
        when(mMediaHmiServiceInterface.getAvailableAbcChars()).thenReturn(new ArrayList<>());
        List<AbcSectionIndex> result = mediaBrowseListModelImpl.getAvailableAbcChars();
        Assert.assertEquals(new ArrayList<>(), result);
    }

    /**
     * @breif Method to test getCurrentTrackInfo
     */
    @Test
    public void testGetCurrentTrackInfo() throws Exception {
        TrackInfo trackInfo = new TrackInfo(new MediaMetaData("id",
                "albumName", 0,
                "albumSongName",
                "songUrl",
                "albumSongDuration",
                "artist", "year",
                "composer",
                "genre"), 0, 0);
        when(mMediaHmiData.getCurrentTrackData()).thenReturn(trackInfo);
        TrackInfo result = mediaBrowseListModelImpl.getCurrentTrackInfo();
        Assert.assertEquals(trackInfo, result);
    }

    /**
     * @breif Method to test notifyEvent
     */
    @Test
    public void testNotifyEvent() throws Exception {
        mediaBrowseListModelImpl.notifyEvent(0, "data");
    }

    /**
     * @breif Method to test playConfirmationTone
     */
    @Test
    public void testPlayConfirmationTone() throws Exception {
        mediaBrowseListModelImpl.playConfirmationTone(0);
    }

    /**
     * @breif Method to test getCurrentSourceState
     */
    @Test
    public void testGetCurrentSourceState() throws Exception {
        SourceStateInfo station = new SourceStateInfo(0);
        when(mMediaHmiData.getCurrentSourceStateData())
                .thenReturn(station);
        SourceStateInfo result = mediaBrowseListModelImpl.getCurrentSourceState();
        Assert.assertEquals(station, result);
    }

    /**
     * @breif Method to test getConnectionStatus
     */
    @Test
    public void testGetConnectionStatus() throws Exception {
        int result = mediaBrowseListModelImpl.getConnectionStatus(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getCurrentAlbumArtPath
     */
    @Test
    public void testGetCurrentAlbumArtPath() throws Exception {
        when(mMediaHmiServiceInterface.getCurrentAlbumArt())
                .thenReturn("test");
        String result = mediaBrowseListModelImpl.getCurrentAlbumArtPath();
        Assert.assertEquals("test", result);
    }

    /**
     * @breif Method to test getErrorStatus
     */
    @Test
    public void testGetErrorStatus() throws Exception {
        int result = mediaBrowseListModelImpl.getErrorStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @breif Method to test getSourceOrder
     */
    @Test
    public void testGetSourceOrder() throws Exception {
        when(mMediaHmiServiceInterface.getSourceItems())
                .thenReturn(new int[]{0});
        int[] result = mediaBrowseListModelImpl.getSourceOrder();
        Assert.assertArrayEquals(new int[]{0}, result);
    }

    /**
     * @breif Method to test updateSourceOrder
     */
    @Test
    public void testUpdateSourceOrder() throws Exception {
        mediaBrowseListModelImpl.updateSourceOrder(new int[]{0});
    }

    /**
     * @breif Method to test getFavoriteBarContent
     */
    @Test
    public void testGetFavoriteBarContent() throws Exception {
        when(mMediaHmiServiceInterface.getFavoriteSources())
                .thenReturn(new int[]{0});
        int[] result = mediaBrowseListModelImpl.getFavoriteBarContent();
        Assert.assertArrayEquals(new int[]{0}, result);
    }

    /**
     * @breif Method to test updateFavoriteBarSources
     */
    @Test
    public void testUpdateFavoriteBarSources() throws Exception {
        mediaBrowseListModelImpl.updateFavoriteBarSources(new int[]{0});
    }

    /**
     * @breif Method to test seekMedia
     */
    @Test
    public void testSeekMedia() throws Exception {
        mediaBrowseListModelImpl.seekMedia(null);
    }

    /**
     * @breif Method to test onEventCategoryListItems
     */
    @Test
    public void testOnEventCategoryListItems() {
        mediaBrowseListModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CATEGORY_LIST_ITEMS, null);
    }

    /**
     * @breif Method to test onEventTrackChange
     */
    @Test
    public void testOnEventTrackChange() {
        mediaBrowseListModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE, null);
    }

    /**
     * @breif Method to test onEventDeviceConnection
     */
    @Test
    public void testOnEventDeviceConnection() {
        mediaBrowseListModelImpl.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT, null);
    }

    /**
     * @breif Method to test notifyMtpBrowseListSize.
     */
    @Test
    public void testNotifyMtpBrowseListSize(){
        mediaBrowseListModelImpl.notifyEvent(AIDL_NOTIFY_MTP_BROWSE_LIST_SIZE,0);
    }

    /**
     * @breif Method to test getSearchCharacterCandidates
     */
    @Test
    public void test_getSearchCharacterCandidates(){
        mediaBrowseListModelImpl.getSearchCharacterCandidates();
    }

    /**
     * @breif Method to test getRootFolderListSize
     */
    @Test
    public void test_getRootFolderListSize(){
        mediaBrowseListModelImpl.getRootFolderListSize();
    }

    /**
     * @breif Method to test isCurrentPlayingList
     */
    @Test
    public void test_isCurrentPlayingList(){
        mediaBrowseListModelImpl.isCurrentPlayingList(browseContext);
    }
}