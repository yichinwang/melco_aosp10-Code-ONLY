/**
 * @file      BrowseListTest.java
 * @brief     This file contains the Junit test cases for BrowseList class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Austin Renitez C
 */

package com.mitsubishielectric.ahu.lib.mediacommoninterface.browse;

import android.os.Parcel;


import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;

/** 
 * @brief Class contains the JUnit test cases for BrowseList class.
 *        All the test cases for methods in the BrowseList is included in this class.
 */
@RunWith(MockitoJUnitRunner.class)
public class BrowseListTest {

    /**
     * Variable is used for instance of BrowseList class.
     */
    private BrowseList mBrowseList;

    /**
     * Variable is used to store positive boundary
     */
    private int mPositiveBoundary = 10;

    /**
     * Variable is used to store negative boundary
     */
    private int mNegativeBoundary = -10;

    /**
     * Mock list of BrowseItem class.
     */
    @Mock
    private List<BrowseItem> mBrowseItemList;

    /**
     * Mock of Parcel class.
     */
    @Mock
    private Parcel mParcel;

    /**
     * @brief Method to initialize mock
     */
    @Before
    public void setup() {
        mBrowseItemList = new ArrayList<>();
        mBrowseList = new BrowseList(Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED,
                Constants.BrowseCategory.BROWSE_ALBUM, mBrowseItemList);
    }

    /**
     * @brief Method for testing describeContents.
     */
    @Test
    public void test_describeContents() {
        assertEquals(0, mBrowseList.describeContents());
    }

    /**
     * @brief Method for testing writeToParcel.
     */
    @Test
    public void test_writeToParcel() {
        mBrowseList.writeToParcel(mParcel, 1);
        verify(mParcel,atLeastOnce()).writeInt(Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED);
        verify(mParcel,atLeastOnce()).writeInt(Constants.BrowseCategory.BROWSE_ALBUM);
        verify(mParcel,atLeastOnce()).writeTypedList(mBrowseItemList);

    }

    /**
     * @brief Method for testing readFromParcel.
     */
    @Test
    public void test_readFromParcel() {
        mBrowseList.readFromParcel(mParcel);
        verify(mParcel,atLeastOnce()).readInt();
        verify(mParcel,atLeastOnce()).createTypedArrayList(BrowseItem.CREATOR);
    }

    /**
     * @brief Method for testing getListType with not sorted.
     */
    @Test
    public void test_getListType_notSorted() {
        mBrowseList.setListType(Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED);
        assertEquals(Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED, mBrowseList.getListType());
    }

    /**
     * @brief Method for testing setListType with not sorted.
     */
    @Test
    public void test_setListType_notSorted() {
        mBrowseList.setListType(Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED);
        assertEquals(Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED, mBrowseList.getListType());
    }

    /**
     * @brief Method for testing getListType with sorted.
     */
    @Test
    public void test_getListType_sorted() {
        mBrowseList.setListType(Constants.BrowseListType.BROWSE_ORDER_SORTED);
        assertEquals(Constants.BrowseListType.BROWSE_ORDER_SORTED, mBrowseList.getListType());
    }

    /**
     * @brief Method for testing setListType with sorted.
     */
    @Test
    public void test_setListType_sorted() {
        mBrowseList.setListType(Constants.BrowseListType.BROWSE_ORDER_SORTED);
        assertEquals(Constants.BrowseListType.BROWSE_ORDER_SORTED, mBrowseList.getListType());
    }

    /**
     * @brief Method for testing getListType with search.
     */
    @Test
    public void test_getListType_search() {
        mBrowseList.setListType(Constants.BrowseListType.BROWSE_SEARCH);
        assertEquals(Constants.BrowseListType.BROWSE_SEARCH, mBrowseList.getListType());
    }

    /**
     * @brief Method for testing setListType with search.
     */
    @Test
    public void test_setListType_search() {
        mBrowseList.setListType(Constants.BrowseListType.BROWSE_SEARCH);
        assertEquals(Constants.BrowseListType.BROWSE_SEARCH, mBrowseList.getListType());
    }

    /**
     * @brief Method for testing getListType with positive boundary.
     */
    @Test
    public void test_getListType_positiveBoundary() {
        mBrowseList.setListType(mPositiveBoundary);
        assertEquals(mPositiveBoundary, mBrowseList.getListType());
    }

    /**
     * @brief Method for testing setListType with positive boundary.
     */
    @Test
    public void test_setListType_positiveBoundary() {
        mBrowseList.setListType(mPositiveBoundary);
        assertEquals(mPositiveBoundary, mBrowseList.getListType());
    }

    /**
     * @brief Method for testing getListType with negative boundary.
     */
    @Test
    public void test_getListType_negativeBoundary() {
        mBrowseList.setListType(mNegativeBoundary);
        assertEquals(mNegativeBoundary, mBrowseList.getListType());
    }

    /**
     * @brief Method for testing setListType with negative boundary.
     */
    @Test
    public void test_setListType_negativeBoundary() {
        mBrowseList.setListType(mNegativeBoundary);
        assertEquals(mNegativeBoundary, mBrowseList.getListType());
    }

    /**
     * @brief Method for testing getCategoryType with tracks.
     */
    @Test
    public void test_getCategoryType_tracks() {
        mBrowseList.setCategoryType(Constants.BrowseCategory.BROWSE_TRACKS);
        assertEquals(Constants.BrowseCategory.BROWSE_TRACKS, mBrowseList.getCategoryType());
    }

    /**
     * @brief Method for testing setCategoryType with tracks.
     */
    @Test
    public void test_setCategoryType_tracks() {
        mBrowseList.setCategoryType(Constants.BrowseCategory.BROWSE_TRACKS);
        assertEquals(Constants.BrowseCategory.BROWSE_TRACKS, mBrowseList.getCategoryType());
    }

    /**
     * @brief Method for testing getCategoryType with songs.
     */
    @Test
    public void test_getCategoryType_songs() {
        mBrowseList.setCategoryType(Constants.BrowseCategory.BROWSE_SONGS);
        assertEquals(Constants.BrowseCategory.BROWSE_SONGS, mBrowseList.getCategoryType());
    }

    /**
     * @brief Method for testing setCategoryType with songs.
     */
    @Test
    public void test_setCategoryType_songs() {
        mBrowseList.setCategoryType(Constants.BrowseCategory.BROWSE_SONGS);
        assertEquals(Constants.BrowseCategory.BROWSE_SONGS, mBrowseList.getCategoryType());
    }

    /**
     * @brief Method for testing getCategoryType with artist.
     */
    @Test
    public void test_getCategoryType_artist() {
        mBrowseList.setCategoryType(Constants.BrowseCategory.BROWSE_ARTIST);
        assertEquals(Constants.BrowseCategory.BROWSE_ARTIST, mBrowseList.getCategoryType());
    }

    /**
     * @brief Method for testing setCategoryType with artist.
     */
    @Test
    public void test_setCategoryType_artist() {
        mBrowseList.setCategoryType(Constants.BrowseCategory.BROWSE_ARTIST);
        assertEquals(Constants.BrowseCategory.BROWSE_ARTIST, mBrowseList.getCategoryType());
    }

    /**
     * @brief Method for testing getCategoryType with album.
     */
    @Test
    public void test_getCategoryType_album() {
        mBrowseList.setCategoryType(Constants.BrowseCategory.BROWSE_ALBUM);
        assertEquals(Constants.BrowseCategory.BROWSE_ALBUM, mBrowseList.getCategoryType());
    }

    /**
     * @brief Method for testing setCategoryType with album.
     */
    @Test
    public void test_setCategoryType_album() {
        mBrowseList.setCategoryType(Constants.BrowseCategory.BROWSE_ALBUM);
        assertEquals(Constants.BrowseCategory.BROWSE_ALBUM, mBrowseList.getCategoryType());
    }

    /**
     * @brief Method for testing getCategoryType with genre.
     */
    @Test
    public void test_getCategoryType_genre() {
        mBrowseList.setCategoryType(Constants.BrowseCategory.BROWSE_GENRE);
        assertEquals(Constants.BrowseCategory.BROWSE_GENRE, mBrowseList.getCategoryType());
    }

    /**
     * @brief Method for testing setCategoryType with genre.
     */
    @Test
    public void test_setCategoryType_genre() {
        mBrowseList.setCategoryType(Constants.BrowseCategory.BROWSE_GENRE);
        assertEquals(Constants.BrowseCategory.BROWSE_GENRE, mBrowseList.getCategoryType());
    }

    /**
     * @brief Method for testing getCategoryType with folder.
     */
    @Test
    public void test_getCategoryType_folder() {
        mBrowseList.setCategoryType(Constants.BrowseCategory.BROWSE_FOLDER);
        assertEquals(Constants.BrowseCategory.BROWSE_FOLDER, mBrowseList.getCategoryType());
    }

    /**
     * @brief Method for testing setCategoryType with folder.
     */
    @Test
    public void test_setCategoryType_folder() {
        mBrowseList.setCategoryType(Constants.BrowseCategory.BROWSE_FOLDER);
        assertEquals(Constants.BrowseCategory.BROWSE_FOLDER, mBrowseList.getCategoryType());
    }

    /**
     * @brief Method for testing getCategoryType with playlist.
     */
    @Test
    public void test_getCategoryType_playlist() {
        mBrowseList.setCategoryType(Constants.BrowseCategory.BROWSE_PLAYLIST);
        assertEquals(Constants.BrowseCategory.BROWSE_PLAYLIST, mBrowseList.getCategoryType());
    }

    /**
     * @brief Method for testing setCategoryType with playlist.
     */
    @Test
    public void test_setCategoryType_playlist() {
        mBrowseList.setCategoryType(Constants.BrowseCategory.BROWSE_PLAYLIST);
        assertEquals(Constants.BrowseCategory.BROWSE_PLAYLIST, mBrowseList.getCategoryType());
    }

    /**
     * @brief Method for testing getCategoryType with podcast.
     */
    @Test
    public void test_getCategoryType_podcast() {
        mBrowseList.setCategoryType(Constants.BrowseCategory.BROWSE_PODCAST);
        assertEquals(Constants.BrowseCategory.BROWSE_PODCAST, mBrowseList.getCategoryType());
    }

    /**
     * @brief Method for testing setCategoryType with podcast.
     */
    @Test
    public void test_setCategoryType_podcast() {
        mBrowseList.setCategoryType(Constants.BrowseCategory.BROWSE_PODCAST);
        assertEquals(Constants.BrowseCategory.BROWSE_PODCAST, mBrowseList.getCategoryType());
    }

    /**
     * @brief Method for testing getCategoryType with audiobook.
     */
    @Test
    public void test_getCategoryType_audioBook() {
        mBrowseList.setCategoryType(Constants.BrowseCategory.BROWSE_AUDIOBOOK);
        assertEquals(Constants.BrowseCategory.BROWSE_AUDIOBOOK, mBrowseList.getCategoryType());
    }

    /**
     * @brief Method for testing setCategoryType with audiobook.
     */
    @Test
    public void test_setCategoryType_audioBook() {
        mBrowseList.setCategoryType(Constants.BrowseCategory.BROWSE_AUDIOBOOK);
        assertEquals(Constants.BrowseCategory.BROWSE_AUDIOBOOK, mBrowseList.getCategoryType());
    }

    /**
     * @brief Method for testing getCategoryType with positiveboundary.
     */
    @Test
    public void test_getCategoryType_positiveBoundary() {
        mBrowseList.setCategoryType(mPositiveBoundary);
        assertEquals(mPositiveBoundary, mBrowseList.getCategoryType());
    }

    /**
     * @brief Method for testing setCategoryType with positiveboundary.
     */
    @Test
    public void test_setCategoryType_positiveBoundary() {
        mBrowseList.setCategoryType(mPositiveBoundary);
        assertEquals(mPositiveBoundary, mBrowseList.getCategoryType());
    }

    /**
     * @brief Method for testing getCategoryType with negativeboundary.
     */
    @Test
    public void test_getCategoryType_negativeBoundary() {
        mBrowseList.setCategoryType(mNegativeBoundary);
        assertEquals(mNegativeBoundary, mBrowseList.getCategoryType());
    }

    /**
     * @brief Method for testing setCategoryType with negativeboundary.
     */
    @Test
    public void test_setCategoryType_negativeBoundary() {
        mBrowseList.setCategoryType(mNegativeBoundary);
        assertEquals(mNegativeBoundary, mBrowseList.getCategoryType());
    }

    /**
     * @brief Method for testing getBrowseItemList.
     */
    @Test
    public void test_getBrowseItemList() {
        mBrowseList.setBrowseItemList(mBrowseItemList);
        assertEquals(mBrowseItemList, mBrowseList.getBrowseItemList());
    }

    /**
     * @brief Method for testing setBrowseItemList.
     */
    @Test
    public void test_setBrowseItemList() {
        mBrowseList.setBrowseItemList(mBrowseItemList);
        assertEquals(mBrowseItemList, mBrowseList.getBrowseItemList());
    }

    /**
     * @brief Method for testing toString.
     */
    @Test
    public void test_toString() {
        assertNotNull(mBrowseList.toString());
    }
}