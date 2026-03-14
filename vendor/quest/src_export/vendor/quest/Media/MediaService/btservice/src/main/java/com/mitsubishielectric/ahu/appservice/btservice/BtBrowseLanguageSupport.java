/**
 * @file        BtBrowseLanguageSupport.java
 * @brief       Support language for bluetooth browse
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Austin Renitez C
 */

package com.mitsubishielectric.ahu.appservice.btservice;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.content.Context;
import android.support.v4.media.MediaBrowserCompat.MediaItem;
import android.util.Log;
import android.util.Xml;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @brief BT Browse LanguageSupport class contains the language implementations for the BT device
 */
public class BtBrowseLanguageSupport {

    /**
     * Member variable to keep instance of BtBrowseLanguageSupport
     */
    private static final BtBrowseLanguageSupport BT_BROWSE_LANGUAGE_SUPPORT = new BtBrowseLanguageSupport();

    /**
     * Member variable to keep hash set for artist
     */
    private Set<String> mArtistSet = new HashSet<>();

    /**
     * Member variable to keep hash set for album
     */
    private Set<String> mAlbumSet = new HashSet<>();

    /**
     * Member variable to keep hash set for songs
     */
    private Set<String> mSongsSet = new HashSet<>();

    /**
     * Member variable to keep hash set for all songs
     */
    private Set<String> mAllSongsSet = new HashSet<>();

    /**
     * Member variable to keep hash set for tracks
     */
    private Set<String> mTracksSet = new HashSet<>();

    /**
     * Member variable to keep hash set for genere
     */
    private Set<String> mGenreSet = new HashSet<>();

    /**
     * Member variable to keep hash set for playlist
     */
    private Set<String> mPlaylistSet = new HashSet<>();

    /**
     * Member variable to keep hash set for radio
     */
    private Set<String> mRadioSet = new HashSet<>();

    /**
     * Member variable to keep hash set for podcast
     */
    private Set<String> mPodcastSet = new HashSet<>();

    /**
     * Member variable to keep hash set for podcast
     */
    private Set<String> mAudioBooksSet = new HashSet<>();

    /**
     * Member variable to keep hash set for google play music
     */
    private Set<String> mGoolePlayMusicSet = new HashSet<>();

    /**
     * Member variable to keep radio status
     */
    private boolean mIsRadioFound = false;

    /**
     * Member variable to keep playlist status
     */
    private boolean mIsPlaylistFound = false;

    /**
     * Member variable to keep audiobooks status
     */
    private boolean mIsAudioBooksFound = false;

    /**
     * Member variable to keep supported podcast status
     */
    private boolean mIsPodcastFound = false;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Default constructor
     */
    private BtBrowseLanguageSupport() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to return object for singleton class
     * @return Class object
     */
    public static BtBrowseLanguageSupport getBtBrowseLanguageSupport() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return BT_BROWSE_LANGUAGE_SUPPORT;
    }

    /**
     * @brief Method for initialization.
     * @param context : Application context.
     */
    public void init(Context context) {
        TraceLog.entryLog();
        try {
            InputStream inputStream = context.getResources().getAssets().open(Constants.LANGUAGE_XML_FILE);
            if (null != inputStream) {
                setUpPullParser(inputStream);
                inputStream.close();
            } else {
                TraceLog.log(Log.WARN, Constants.TAG, "inputStream xml is null");
            }
        } catch (IOException | XmlPullParserException exception) {
            TraceLog.exceptionLog("Exception", exception);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to search selected category
     * @param categoryName : Name of the selected category
     * @param itemName : Name of the browse item
     * @return boolean : Selected category status
     */
    public boolean searchSelectedCategory(String categoryName, String itemName) {
        TraceLog.entryLog();
        boolean isCategoryFound = false;
        switch (categoryName) {
            case Constants.BrowseCategoryName.BROWSE_ARTIST:
                if (mArtistSet.contains(itemName)) {
                    isCategoryFound = true;
                }
                break;
            case Constants.BrowseCategoryName.BROWSE_ALBUM:
                if (mAlbumSet.contains(itemName)) {
                    isCategoryFound = true;
                }
                break;
            case Constants.BrowseCategoryName.BROWSE_SONGS:
                if (mSongsSet.contains(itemName)) {
                    isCategoryFound = true;
                } else if (mAllSongsSet.contains(itemName)) {
                    isCategoryFound = true;
                } else if (mTracksSet.contains(itemName)) {
                    isCategoryFound = true;
                } else {
                    TraceLog.log(Log.INFO, TAG, "Category not found");
                }
                break;
            case Constants.BrowseCategoryName.BROWSE_GENRE:
                if (mGenreSet.contains(itemName)) {
                    isCategoryFound = true;
                }
                break;
            case Constants.BrowseCategoryName.BROWSE_PLAYLIST:
                if (mPlaylistSet.contains(itemName)) {
                    isCategoryFound = true;
                }
                break;
            default:
                TraceLog.log(Log.INFO, TAG, "default not handled");
                break;
        }
        mLogUtility.info(BtServiceLogIds.BT_BROWSE_LANG_ST_SEARCH_SELECTED_CATEGORY_FOUND, isCategoryFound);
        TraceLog.exitLog();
        return isCategoryFound;
    }

    /**
     * @brief Method to filter browse list
     * @param btBrowseList : browse item list
     * @param selectedCategoryName : selected category name
     * @return ArrayList list of start folder
     */
    public ArrayList<MediaItem> filterBrowseList(List<MediaItem> btBrowseList,
                                                                    @Nullable String selectedCategoryName) {
        TraceLog.entryLog();
        ArrayList<MediaItem> browseItems = new ArrayList<>();
        for (MediaItem mediaItem : btBrowseList) {
            if (mediaItem.getMediaId() != null && !mediaItem.getMediaId().startsWith(Constants.SEARCH_PREFIX)
                    && !mediaItem.getMediaId().startsWith(Constants.NOW_PLAYING_PREFIX)) {
                String title = String.valueOf(mediaItem.getDescription().getTitle());
                if (!mIsPlaylistFound && selectedCategoryName != null
                        && !selectedCategoryName.equals(Constants.BrowseCategoryName
                        .BROWSE_PLAYLIST) && mPlaylistSet.contains(title)) {
                    mIsPlaylistFound = true;
                } else if (!mIsRadioFound && mRadioSet.contains(title)) {
                    mIsRadioFound = true;
                } else if (!mIsPodcastFound && mPodcastSet.contains(title)) {
                    mIsPodcastFound = true;
                } else if (!mIsAudioBooksFound && mAudioBooksSet.contains(title)) {
                    mIsAudioBooksFound = true;
                } else {
                    browseItems.add(mediaItem);
                }
                if (browseItems.size() == Constants.MAX_BT_BROWSE_SEARCH_ITEM_SIZE) {
                    break;
                }
            }
        }
        mLogUtility.info(BtServiceLogIds.BT_BROWSE_LANG_ST_FILTER_BROWSE_LIST);
        TraceLog.exitLog();
        return browseItems;
    }

    /**
     * @brief Method to search default bt app
     * @param itemName : Name of the browse item
     * @return boolean : Default app status
     */
    public boolean searchDefaultBtApp(String itemName) {
        TraceLog.entryLog();
        boolean isDefaultFound = false;
        if (mGoolePlayMusicSet.contains(itemName)) {
            isDefaultFound = true;
        }
        mLogUtility.info(BtServiceLogIds.BT_BROWSE_LANG_ST_SEARCH_DEFAULT_BT_APP_FOUND, isDefaultFound);
        TraceLog.exitLog();
        return isDefaultFound;
    }

    /**
     * @brief Method to clear filter status
     */
    public void clearFilterStatus() {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_BROWSE_LANG_ST_CLEAR_FILTER_STATUS);
        mIsPlaylistFound = false;
        mIsPodcastFound = false;
        mIsRadioFound = false;
        mIsAudioBooksFound = false;
        TraceLog.exitLog();
    }

    /**
     * @brief Function to setup xml parser
     * @param inputStream : InputStream of bytes
     * @throws XmlPullParserException : handles XmlPullParserException
     * @throws IOException : handles IOException
     */
    private void setUpPullParser(InputStream inputStream) throws XmlPullParserException, IOException {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_BROWSE_LANG_ST_SET_PULL_PARSER);
        XmlPullParser parser = Xml.newPullParser();
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false);
        parser.setInput(inputStream, null);
        parser.nextTag();
        readLanguages(parser);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to read language from xml
     * @param parser : XmlPullParser
     * @throws XmlPullParserException : handles XmlPullParserException
     * @throws IOException : handles IOException
     */
    private void readLanguages(XmlPullParser parser) throws XmlPullParserException, IOException {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_BROWSE_LANG_ST_READ_LANGUAGE);
        parser.require(XmlPullParser.START_TAG, null, Constants.BtBrowseXmlTags.ENTRY);
        while (parser.next() != XmlPullParser.END_TAG) {
            if (parser.getEventType() != XmlPullParser.START_TAG) {
                continue;
            }
            String xmlTag = parser.getName();
            if (xmlTag.equals(Constants.BtBrowseXmlTags.LANGUAGE)) {
                readCategory(parser);
            } else {
                TraceLog.log(Log.WARN, Constants.TAG, "Language tag not found");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to read category from xml
     * @param parser : XmlPullParser
     * @throws XmlPullParserException : handles XmlPullParserException
     * @throws IOException : handles IOException
     */
    private void readCategory(XmlPullParser parser) throws XmlPullParserException, IOException {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_BROWSE_LANG_ST_READ_CATEGORY);
        parser.require(XmlPullParser.START_TAG, null, Constants.BtBrowseXmlTags.LANGUAGE);
        while (parser.next() != XmlPullParser.END_TAG) {
            if (parser.getEventType() != XmlPullParser.START_TAG) {
                continue;
            }
            String xmlTag = parser.getName().trim();
            switch (xmlTag) {
                case Constants.BtBrowseXmlTags.LANGUAGE_NAME :
                    parser.require(XmlPullParser.START_TAG, null, xmlTag);
                    if (parser.next() == XmlPullParser.TEXT) {
                        parser.nextTag();
                    }
                    parser.require(XmlPullParser.END_TAG, null, xmlTag);
                    break;
                case Constants.BtBrowseXmlTags.ARTISTS :
                    addToCategoryHashSet(xmlTag, parser, mArtistSet);
                    break;
                case Constants.BtBrowseXmlTags.ALBUMS :
                    addToCategoryHashSet(xmlTag, parser, mAlbumSet);
                    break;
                case Constants.BtBrowseXmlTags.SONGS :
                    addToCategoryHashSet(xmlTag, parser, mSongsSet);
                    break;
                case Constants.BtBrowseXmlTags.ALLSONGS :
                    addToCategoryHashSet(xmlTag, parser, mAllSongsSet);
                    break;
                case Constants.BtBrowseXmlTags.TRACKS :
                    addToCategoryHashSet(xmlTag, parser, mTracksSet);
                    break;
                case Constants.BtBrowseXmlTags.GENRES :
                    addToCategoryHashSet(xmlTag, parser, mGenreSet);
                    break;
                case Constants.BtBrowseXmlTags.PLAYLISTS :
                    addToCategoryHashSet(xmlTag, parser, mPlaylistSet);
                    break;
                case Constants.BtBrowseXmlTags.RADIO :
                    addToCategoryHashSet(xmlTag, parser, mRadioSet);
                    break;
                case Constants.BtBrowseXmlTags.PODCASTS :
                    addToCategoryHashSet(xmlTag, parser, mPodcastSet);
                    break;
                case Constants.BtBrowseXmlTags.AUDIO_BOOKS :
                    addToCategoryHashSet(xmlTag, parser, mAudioBooksSet);
                    break;
                case Constants.BtBrowseXmlTags.GOOGLE_PLAY_MUSIC :
                    addToCategoryHashSet(xmlTag, parser, mGoolePlayMusicSet);
                    break;
                default:
                    TraceLog.log(Log.INFO, TAG, "default not handled");
                    break;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to store categories parsed from xml
     * @param xmlTag : xml tag name
     * @param parser : XmlPullParser
     * @param categorySet : hash set to store parsed category
     * @throws XmlPullParserException : handles XmlPullParserException
     * @throws IOException : handles IOException
     */
    private void addToCategoryHashSet(String xmlTag, XmlPullParser parser, Set<String> categorySet)
            throws XmlPullParserException, IOException  {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_BROWSE_LANG_ST_ADD_TO_CATEGORY_SET_XML_TAG, xmlTag);
        parser.require(XmlPullParser.START_TAG, null, xmlTag);
        if (parser.next() == XmlPullParser.TEXT) {
            categorySet.add(parser.getText());
            parser.nextTag();
        }
        parser.require(XmlPullParser.END_TAG, null, xmlTag);
        TraceLog.exitLog();
    }
}
