/**
 * @file BtBrowseLanguageSupportTest.java
 * @brief This file contains the test cases for BtBrowseLanguageSupport
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Austin Renitez C
 */

package com.mitsubishielectric.ahu.appservice.btservice;

import android.content.Context;
import android.content.res.AssetManager;
import android.content.res.Resources;
import android.support.v4.media.MediaBrowserCompat;
import android.support.v4.media.MediaDescriptionCompat;
import android.util.Xml;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.xmlpull.v1.XmlPullParser;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Class contains the JUnit test cases for BtBrowseLanguageSupport class.
 * All the test cases for methods in the BtBrowseLanguageSupport is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PowerMockRunnerDelegate(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@Config(manifest = Config.DEFAULT_MANIFEST_NAME)
@PrepareForTest({BtBrowseLanguageSupport.class, LogUtility.class, Xml.class,})
@PowerMockListener(AnnotationEnabler.class)
public class BtBrowseLanguageSupportTest {

    private static final int ERROR_OPERATION_CODE_PASS_THROUGH_COMMAND = 0x7c;
    private static final int ERROR_OPERATION_CODE_SET_PLAYER_SETTINGS = 0x00;
    private static final int ERROR_OPERATION_CODE_BROWSE_PLAYER = 0xFF;
    private static final int ERROR_EXTRA_ID_SET_PLAYER_SETTINGS = 0x14;
    private static final int ERROR_EXTRA_ID_PLAY_ITEM = 0x74;
    private static final int ERROR_EXTRA_ID_SEARCH = 0x80;
    private static final int ERROR_EXTRA_ID_CHANGE_PATH = 0x72;
    private static final int ERROR_EXTRA_ID_FOLDER_ITEM = 0x71;
    private static final int ERROR_STATUS_FILE_NOT_FOUND = 0x09;
    private static final int ERROR_STATUS_FILE_NOT_SUPPORTED = 0x0d;

    /**
     * variable to store mock PowerMockRule.
     */
    @Rule
    public PowerMockRule mPowerMockRule = new PowerMockRule();

    /**
     * Member variable for holding instance of BtBrowseLanguageSupport.
     */
    private BtBrowseLanguageSupport mBtBrowseLanguageSupport;

    /**
     * Member variable for holding instance of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Member variable for holding instance of Resources.
     */
    @Mock
    private Resources mResources;

    /**
     * Member variable for holding instance of AssetManager.
     */
    @Mock
    private AssetManager mAssetManager;

    /**
     * Member variable for holding instance of mediaItem.
     */
    @Mock
    private MediaBrowserCompat.MediaItem mMediaItem;

    /**
     * Member variable for holding instance of mediaDescription.
     */
    @Mock
    private MediaDescriptionCompat mMediaDescription;

    /**
     * Member variable for holding instance of inputStream.
     */
    @Mock
    InputStream mInputStream;

    /**
     * Member variable for holding instance of XmlPullParser.
     */
    @Mock
    XmlPullParser mParser;


    /**
     * Variable to store the object of mArtistSet.
     */
    private Set<String> mArtistSet;

    /**
     * Variable to store the object of mAlbumSet.
     */
    private Set<String> mAlbumSet;

    /**
     * Variable to store the object of mSongsSet.
     */
    private Set<String> mSongsSet;

    /**
     * Variable to store the object of mAllSongsSet.
     */
    private Set<String> mAllSongsSet;

    /**
     * Variable to store the object of mTracksSet.
     */
    private Set<String> mTracksSet;

    /**
     * Variable to store the object of mGenreSet.
     */
    private Set<String> mGenreSet;

    /**
     * Variable to store the object of mPlaylistSet.
     */
    private Set<String> mPlaylistSet;

    /**
     * Variable to store the object of mRadioSet.
     */
    private Set<String> mRadioSet;

    /**
     * Variable to store the object of mPodcastSet.
     */
    private Set<String> mPodcastSet;

    /**
     * Variable to store the object of mAudioBooksSet.
     */
    private Set<String> mAudioBooksSet;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(Xml.class);
        mBtBrowseLanguageSupport = BtBrowseLanguageSupport.getBtBrowseLanguageSupport();
        initHashSet();
    }

    /**
     * @brief Method for testing getBtBrowseLanguageSupport
     */
    @Test
    public void test_getBtBrowseLanguageSupport() {
        Assert.assertEquals(mBtBrowseLanguageSupport, BtBrowseLanguageSupport.getBtBrowseLanguageSupport());
    }

    /**
     * @brief Method for testing init
     */
    @Test
    public void test_init() throws IOException {
        Mockito.when(mContext.getResources()).thenReturn(mResources);
        Mockito.when(mResources.getAssets()).thenReturn(mAssetManager);
        mBtBrowseLanguageSupport.init(mContext);
        Mockito.verify(mAssetManager, Mockito.atLeastOnce()).open(Constants.LANGUAGE_XML_FILE);
    }

    /**
     * @brief Method for testing init with input stream
     * @throws Exception : Handles exception
     */
    @Test
    public void test_init_InputStream() throws Exception {
        PowerMockito.when(Xml.newPullParser()).thenReturn(mParser);
        PowerMockito.when(mParser.next()).thenReturn(XmlPullParser.END_TAG);
        Mockito.when(mContext.getResources()).thenReturn(mResources);
        Mockito.when(mResources.getAssets()).thenReturn(mAssetManager);
        Mockito.when(mAssetManager.open(Constants.LANGUAGE_XML_FILE)).thenReturn(mInputStream);
        mBtBrowseLanguageSupport.init(mContext);
        Mockito.verify(mParser, Mockito.atLeastOnce()).nextTag();
    }

    /**
     * @brief Method for testing searchSelectedCategory with Artists
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_searchSelectedCategory_Artists() throws NoSuchFieldException, IllegalAccessException {
        String browseItemName = "Artists";
        String fieldName = "mArtistSet";
        Set<String> categorySet = new HashSet<>();
        categorySet.add(browseItemName);
        setReflectPrivateField(fieldName).set(mBtBrowseLanguageSupport, categorySet);
        boolean isItemFound = mBtBrowseLanguageSupport.searchSelectedCategory(Constants.BrowseCategoryName.BROWSE_ARTIST, browseItemName);
        Assert.assertEquals(true, isItemFound);
    }

    /**
     * @brief Method for testing searchSelectedCategory with Albums
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_searchSelectedCategory_Albums() throws NoSuchFieldException, IllegalAccessException {
        String browseItemName = "Albums";
        String fieldName = "mAlbumSet";
        Set<String> categorySet = new HashSet<>();
        categorySet.add(browseItemName);
        setReflectPrivateField(fieldName).set(mBtBrowseLanguageSupport, categorySet);
        boolean isItemFound = mBtBrowseLanguageSupport.searchSelectedCategory(Constants.BrowseCategoryName.BROWSE_ALBUM, browseItemName);
        Assert.assertEquals(true, isItemFound);
    }

    /**
     * @brief Method for testing searchSelectedCategory with Songs
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_searchSelectedCategory_Songs() throws NoSuchFieldException, IllegalAccessException {
        String browseItemName = "Songs";
        String fieldName = "mSongsSet";
        Set<String> categorySet = new HashSet<>();
        categorySet.add(browseItemName);
        setReflectPrivateField(fieldName).set(mBtBrowseLanguageSupport, categorySet);
        boolean isItemFound = mBtBrowseLanguageSupport.searchSelectedCategory(Constants.BrowseCategoryName.BROWSE_SONGS, browseItemName);
        Assert.assertEquals(true, isItemFound);
    }

    /**
     * @brief Method for testing searchSelectedCategory with AllSongs
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_searchSelectedCategory_AllSongs() throws NoSuchFieldException, IllegalAccessException {
        String browseItemName = "AllSongs";
        String fieldName = "mSongsSet";
        String fieldNameAllsongs = "mAllSongsSet";
        Set<String> categorySet = new HashSet<>();
        setReflectPrivateField(fieldName).set(mBtBrowseLanguageSupport, categorySet);
        categorySet.add(browseItemName);
        setReflectPrivateField(fieldNameAllsongs).set(mBtBrowseLanguageSupport, categorySet);
        boolean isItemFound = mBtBrowseLanguageSupport.searchSelectedCategory(Constants.BrowseCategoryName.BROWSE_SONGS, browseItemName);
        Assert.assertEquals(true, isItemFound);
    }

    /**
     * @brief Method for testing searchSelectedCategory with Tracks
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_searchSelectedCategory_Tracks() throws NoSuchFieldException, IllegalAccessException {
        String browseItemName = "Tracks";
        String fieldName = "mSongsSet";
        String fieldNameTracks = "mTracksSet";
        Set<String> categorySet = new HashSet<>();
        setReflectPrivateField(fieldName).set(mBtBrowseLanguageSupport, categorySet);
        categorySet.add(browseItemName);
        setReflectPrivateField(fieldNameTracks).set(mBtBrowseLanguageSupport, categorySet);
        boolean isItemFound = mBtBrowseLanguageSupport.searchSelectedCategory(Constants.BrowseCategoryName.BROWSE_SONGS, browseItemName);
        Assert.assertEquals(true, isItemFound);
    }

    /**
     * @brief Method for testing searchSelectedCategory with Genres
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_searchSelectedCategory_Genres() throws NoSuchFieldException, IllegalAccessException {
        String browseItemName = "Genres";
        String fieldName = "mGenreSet";
        Set<String> categorySet = new HashSet<>();
        categorySet.add(browseItemName);
        setReflectPrivateField(fieldName).set(mBtBrowseLanguageSupport, categorySet);
        boolean isItemFound = mBtBrowseLanguageSupport.searchSelectedCategory(Constants.BrowseCategoryName.BROWSE_GENRE, browseItemName);
        Assert.assertEquals(true, isItemFound);
    }

    /**
     * @brief Method for testing searchSelectedCategory with Playlists
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_searchSelectedCategory_Playlists() throws NoSuchFieldException, IllegalAccessException {
        String browseItemName = "Playlists";
        String fieldName = "mPlaylistSet";
        Set<String> categorySet = new HashSet<>();
        categorySet.add(browseItemName);
        setReflectPrivateField(fieldName).set(mBtBrowseLanguageSupport, categorySet);
        boolean isItemFound = mBtBrowseLanguageSupport.searchSelectedCategory(Constants.BrowseCategoryName.BROWSE_PLAYLIST, browseItemName);
        Assert.assertEquals(true, isItemFound);
    }

    /**
     * @brief Method for testing filterBrowseList with Playlists
     * @throws NoSuchFieldException   : Handles unhandled
     * @throws IllegalAccessException : Handles unhandled
     */
    @Test
    public void test_filterBrowseList_Playlists() throws NoSuchFieldException, IllegalAccessException {
        String mediaId = "mediaId";
        String browseItemTitle = "Playlists";
        String fieldName = "mPlaylistSet";
        String fieldPlaylistName = "mIsPlaylistFound";
        Set<String> categorySet = new HashSet<>();
        categorySet.add(browseItemTitle);
        setReflectPrivateField(fieldName).set(mBtBrowseLanguageSupport, categorySet);
        Mockito.when(mMediaItem.getMediaId()).thenReturn(mediaId);
        Mockito.when(mMediaItem.getDescription()).thenReturn(mMediaDescription);
        Mockito.when(mMediaDescription.getTitle()).thenReturn(browseItemTitle);
        List<MediaBrowserCompat.MediaItem> btBrowseList = new ArrayList<MediaBrowserCompat.MediaItem>();
        btBrowseList.add(mMediaItem);
        mBtBrowseLanguageSupport.filterBrowseList(btBrowseList, Constants.BrowseCategoryName.BROWSE_ARTIST);
        boolean status = (boolean) setReflectPrivateField(fieldPlaylistName).get(mBtBrowseLanguageSupport);
        Assert.assertEquals(true, status);
    }

    /**
     * @brief Method for testing filterBrowseList with Radio
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_filterBrowseList_Radio() throws NoSuchFieldException, IllegalAccessException {
        String mediaId = "mediaId";
        String browseItemTitle = "Radio";
        String fieldName = "mRadioSet";
        String fieldPlaylistName = "mIsRadioFound";
        Set<String> categorySet = new HashSet<>();
        categorySet.add(browseItemTitle);
        setReflectPrivateField(fieldName).set(mBtBrowseLanguageSupport, categorySet);
        Mockito.when(mMediaItem.getMediaId()).thenReturn(mediaId);
        Mockito.when(mMediaItem.getDescription()).thenReturn(mMediaDescription);
        Mockito.when(mMediaDescription.getTitle()).thenReturn(browseItemTitle);
        List<MediaBrowserCompat.MediaItem> btBrowseList = new ArrayList<MediaBrowserCompat.MediaItem>();
        btBrowseList.add(mMediaItem);
        mBtBrowseLanguageSupport.filterBrowseList(btBrowseList, Constants.BrowseCategoryName.BROWSE_PLAYLIST);
        boolean status = (boolean) setReflectPrivateField(fieldPlaylistName).get(mBtBrowseLanguageSupport);
        Assert.assertEquals(true, status);
    }

    /**
     * @brief Method for testing filterBrowseList with Podcasts
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_filterBrowseList_Podcasts() throws NoSuchFieldException, IllegalAccessException {
        String mediaId = "mediaId";
        String browseItemTitle = "Podcasts";
        String fieldName = "mPodcastSet";
        String fieldPlaylistName = "mIsPodcastFound";
        Set<String> categorySet = new HashSet<>();
        categorySet.add(browseItemTitle);
        setReflectPrivateField(fieldName).set(mBtBrowseLanguageSupport, categorySet);
        Mockito.when(mMediaItem.getMediaId()).thenReturn(mediaId);
        Mockito.when(mMediaItem.getDescription()).thenReturn(mMediaDescription);
        Mockito.when(mMediaDescription.getTitle()).thenReturn(browseItemTitle);
        List<MediaBrowserCompat.MediaItem> btBrowseList = new ArrayList<MediaBrowserCompat.MediaItem>();
        btBrowseList.add(mMediaItem);
        mBtBrowseLanguageSupport.filterBrowseList(btBrowseList, Constants.BrowseCategoryName.BROWSE_PLAYLIST);
        boolean status = (boolean) setReflectPrivateField(fieldPlaylistName).get(mBtBrowseLanguageSupport);
        Assert.assertEquals(true, status);
    }

    /**
     * @brief Method for testing filterBrowseList with AudioBooks
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_filterBrowseList_AudioBooks() throws NoSuchFieldException, IllegalAccessException {
        String mediaId = "mediaId";
        String browseItemTitle = "AudioBooks";
        String fieldName = "mAudioBooksSet";
        String fieldPlaylistName = "mIsAudioBooksFound";
        Set<String> categorySet = new HashSet<>();
        categorySet.add(browseItemTitle);
        setReflectPrivateField(fieldName).set(mBtBrowseLanguageSupport, categorySet);
        Mockito.when(mMediaItem.getMediaId()).thenReturn(mediaId);
        Mockito.when(mMediaItem.getDescription()).thenReturn(mMediaDescription);
        Mockito.when(mMediaDescription.getTitle()).thenReturn(browseItemTitle);
        List<MediaBrowserCompat.MediaItem> btBrowseList = new ArrayList<MediaBrowserCompat.MediaItem>();
        btBrowseList.add(mMediaItem);
        mBtBrowseLanguageSupport.filterBrowseList(btBrowseList, Constants.BrowseCategoryName.BROWSE_PLAYLIST);
        boolean status = (boolean) setReflectPrivateField(fieldPlaylistName).get(mBtBrowseLanguageSupport);
        Assert.assertEquals(true, status);
    }

    /**
     * @brief Method for testing searchDefaultBtApp
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_searchDefaultBtApp() throws NoSuchFieldException, IllegalAccessException {
        String fieldName = "mGoolePlayMusicSet";
        String browseItemTitle = "Google Play Music";
        Set<String> categorySet = new HashSet<>();
        categorySet.add(browseItemTitle);
        setReflectPrivateField(fieldName).set(mBtBrowseLanguageSupport, categorySet);
        boolean isItemFound = mBtBrowseLanguageSupport.searchDefaultBtApp(browseItemTitle);
        assertTrue(isItemFound);
        categorySet.clear();
        setReflectPrivateField(fieldName).set(mBtBrowseLanguageSupport, categorySet);
        isItemFound = mBtBrowseLanguageSupport.searchDefaultBtApp(browseItemTitle);
        assertFalse(isItemFound);
    }

    /**
     * Method test init.
     */
    @Test
    public void test_init_exceptionCase() throws IOException {
        Resources resources = mock(Resources.class);
        when(mContext.getResources())
                .thenReturn(resources);
        AssetManager assetManager = mock(AssetManager.class);
        when(resources.getAssets()).thenReturn(assetManager);
        doThrow(new IOException()).when(assetManager).open(anyString());
        mBtBrowseLanguageSupport.init(mContext);
    }

    /**
     * Method test searchSelectedCategory.
     */
    @Test
    public void test_searchSelectedCategory() {
        initHashSet();
        mBtBrowseLanguageSupport.searchSelectedCategory(Constants.BrowseCategoryName.BROWSE_ARTIST, "");
        mBtBrowseLanguageSupport.searchSelectedCategory(Constants.BrowseCategoryName.BROWSE_ALBUM, "");
        mAllSongsSet.clear();
        mBtBrowseLanguageSupport.searchSelectedCategory(Constants.BrowseCategoryName.BROWSE_SONGS, "test");
        mTracksSet.clear();
        mBtBrowseLanguageSupport.searchSelectedCategory(Constants.BrowseCategoryName.BROWSE_SONGS, "test");
        mBtBrowseLanguageSupport.searchSelectedCategory(Constants.BrowseCategoryName.BROWSE_SONGS, "");
        mBtBrowseLanguageSupport.searchSelectedCategory(Constants.BrowseCategoryName.BROWSE_GENRE, "");
        mBtBrowseLanguageSupport.searchSelectedCategory(Constants.BrowseCategoryName.BROWSE_PLAYLIST, "");
        mBtBrowseLanguageSupport.searchSelectedCategory(Constants.BrowseCategoryName.BROWSE_ALL_SONGS, "");
    }

    /**
     * @brief Method for testing clearFilterStatus
     * @throws NoSuchFieldException   : Handles unhandled NoSuchFieldException
     * @throws IllegalAccessException : Handles unhandled IllegalAccessException
     */
    @Test
    public void test_clearFilterStatus() throws NoSuchFieldException, IllegalAccessException {
        String fieldName = "mIsAudioBooksFound";
        mBtBrowseLanguageSupport.clearFilterStatus();
        boolean status = (boolean) setReflectPrivateField(fieldName).get(mBtBrowseLanguageSupport);
        Assert.assertEquals(false, status);
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable : name of the declared variable
     * @return Field : object of the reflection field
     * @throws NoSuchFieldException : Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mBtBrowseLanguageSupport.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * Variable to store the variable.
     */
    private void initHashSet() {
        mArtistSet = Whitebox.getInternalState(mBtBrowseLanguageSupport, "mArtistSet");
        mArtistSet.add("test");
        mAlbumSet = Whitebox.getInternalState(mBtBrowseLanguageSupport, "mAlbumSet");
        mAlbumSet.add("test");
        mSongsSet = Whitebox.getInternalState(mBtBrowseLanguageSupport, "mSongsSet");
        mSongsSet.add("test");
        mAllSongsSet = Whitebox.getInternalState(mBtBrowseLanguageSupport, "mAllSongsSet");
        mAllSongsSet.add("test");
        mTracksSet = Whitebox.getInternalState(mBtBrowseLanguageSupport, "mTracksSet");
        mTracksSet.add("test");
        mGenreSet = Whitebox.getInternalState(mBtBrowseLanguageSupport, "mGenreSet");
        mGenreSet.add("test");
        mPlaylistSet = Whitebox.getInternalState(mBtBrowseLanguageSupport, "mPlaylistSet");
        mPlaylistSet.add("test");
        mRadioSet = Whitebox.getInternalState(mBtBrowseLanguageSupport, "mRadioSet");
        mRadioSet.add("test");
        mPodcastSet = Whitebox.getInternalState(mBtBrowseLanguageSupport, "mPodcastSet");
        mPodcastSet.add("test");
        mAudioBooksSet = Whitebox.getInternalState(mBtBrowseLanguageSupport, "mAudioBooksSet");
        mAudioBooksSet.add("test");
    }

    /**
     * Method test filterBrowseList.
     */
    @Test
    public void test_filterBrowseList() {
        initHashSet();
        ArrayList<MediaBrowserCompat.MediaItem> btBrowseList = new ArrayList<>();
        MediaBrowserCompat.MediaItem mediaItem = mock(MediaBrowserCompat.MediaItem.class);
        btBrowseList.add(mediaItem);
        when(mediaItem.getDescription()).thenReturn(mock(MediaDescriptionCompat.class));
        mBtBrowseLanguageSupport.filterBrowseList(btBrowseList, "abc");
        MediaBrowserCompat.MediaItem mediaItem1 = mock(MediaBrowserCompat.MediaItem.class);
        when(mediaItem1.getMediaId()).thenReturn("test");
        when(mediaItem1.getDescription()).thenReturn(mock(MediaDescriptionCompat.class));
        btBrowseList.add(mediaItem1);
        btBrowseList.add(mediaItem1);
        btBrowseList.add(mediaItem1);
        btBrowseList.add(mediaItem1);
        btBrowseList.add(mediaItem1);
        mBtBrowseLanguageSupport.filterBrowseList(btBrowseList, "abc");
        MediaBrowserCompat.MediaItem mediaItem2 = mock(MediaBrowserCompat.MediaItem.class);
        when(mediaItem2.getMediaId()).thenReturn("SEARCH");
        btBrowseList.add(mediaItem2);
        when(mediaItem2.getDescription()).thenReturn(mock(MediaDescriptionCompat.class));
        mBtBrowseLanguageSupport.filterBrowseList(btBrowseList, "abc");
        MediaBrowserCompat.MediaItem mediaItem3 = mock(MediaBrowserCompat.MediaItem.class);
        when(mediaItem3.getMediaId()).thenReturn("NOW_PLAYING");
        btBrowseList.add(mediaItem3);
        when(mediaItem3.getDescription()).thenReturn(mock(MediaDescriptionCompat.class));
        mBtBrowseLanguageSupport.filterBrowseList(btBrowseList, "abc");
        Whitebox.setInternalState(mBtBrowseLanguageSupport, "mIsPlaylistFound", false);
        mBtBrowseLanguageSupport.filterBrowseList(btBrowseList, "abc");
        Whitebox.setInternalState(mBtBrowseLanguageSupport, "mIsPlaylistFound", true);
        mBtBrowseLanguageSupport.filterBrowseList(btBrowseList, "abc");
        mBtBrowseLanguageSupport.filterBrowseList(btBrowseList, null);
        btBrowseList.add(mediaItem3);
        mBtBrowseLanguageSupport.filterBrowseList(btBrowseList, "abc");
    }

}