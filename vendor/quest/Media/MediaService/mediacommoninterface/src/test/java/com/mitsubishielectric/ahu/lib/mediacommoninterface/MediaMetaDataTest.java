/**
 * @file      MediaMetaDataTest.java
 * @brief     This file contains the Junit test cases for MediaMetaData class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Resmi T M
 */

package com.mitsubishielectric.ahu.lib.mediacommoninterface;

import android.os.Parcel;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;

/** 
 * @brief Class contains the JUnit test cases for MediaMetaData class.
 * All the test cases for methods in the MediaMetaData is included in this class.
 */
@RunWith(MockitoJUnitRunner.class)
public class MediaMetaDataTest {

    private MediaMetaData mMediaMetaData;

    @Mock
    private Parcel mParcel;

    /**
     * @brief Method to initialize mock
     */
    @Before
    public void setup() {

        mMediaMetaData = new MediaMetaData("id", "albumName", 1,
                "albumSongName", "songURL", "albumSongDuration"
                , "artist", "year", "composer", "genre");
    }

    /**
     * @brief Method for testing writing to mParcel.
     */
    @Test
    public void test_writeToParcel() {
        mMediaMetaData.writeToParcel(mParcel, 1);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).writeString("id");
    }

    /**
     * @brief Method for testing reading from mParcel.
     */
    @Test
    public void test_readFromParcel() {
        MediaMetaData mediaMetaData = new MediaMetaData(mParcel);
        mMediaMetaData.readFromParcel(mParcel);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).readString();
    }

    /**
     * @brief Method for testing describe contents.
     */
    @Test
    public void test_describeContents(){
        assertEquals(0, mMediaMetaData.describeContents());
    }

    /**
     * @brief Method for testing get ID.
     */
    @Test
    public void test_getID(){
        assertEquals("id", mMediaMetaData.getId());
    }

    /**
     * @brief Method for testing set ID.
     */
    @Test
    public void test_setID(){
        mMediaMetaData.setId("1");
        assertEquals("1", mMediaMetaData.getId());
    }

    /**
     * @brief Method for testing set ID.
     */
    @Test
    public void test_setAlbumId() {
        mMediaMetaData.setAlbumId(12);
        assertEquals(12, mMediaMetaData.getAlbumId());
    }

    /**
     * @brief Method for testing get Album name.
     */
    @Test
    public void test_getAlbumName() {
        mMediaMetaData.getAlbumName();
        assertEquals("albumName", mMediaMetaData.getAlbumName());
    }

    /**
     * @brief Method for testing get Album Id.
     */
    @Test
    public void test_getAlbumID(){
        assertEquals(1, mMediaMetaData.getAlbumId());
    }

    /**
     * @brief Method for testing set media type.
     */
    @Test
    public void test_setMediaType(){
        mMediaMetaData.setMediatype(1);
        assertEquals(1, mMediaMetaData.getMediaType());
    }

    /**
     * @brief Method for testing get media type.
     */
    @Test
    public void test_getMediaType() {
        mMediaMetaData.setMediatype(2);
        assertEquals(2, mMediaMetaData.getMediaType());
    }

    /**
     * @brief Method for testing get Album song name.
     */
    @Test
    public void test_getAlbumSongName() {
        assertEquals("albumSongName", mMediaMetaData.getAlbumSongName());
    }

    /**
     * @brief Method for testing get song URL.
     */
    @Test
    public void test_getSongURL() {
        assertEquals("songURL", mMediaMetaData.getSongUrl());
    }

    /**
     * @brief Method for testing get Album Song duration.
     */
    @Test
    public void test_getAlbumSongDuration() {
        assertEquals("albumSongDuration", mMediaMetaData.getAlbumSongDuration());
    }

    /**
     * @brief Method for testing get Artist.
     */
    @Test
    public void test_getArtist() {
        assertEquals("artist", mMediaMetaData.getArtist());
    }

    /**
     * @brief Method for testing get Year.
     */
    @Test
    public void test_getYear() {
        assertEquals("year", mMediaMetaData.getYear());
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mMediaMetaData = null;
    }
}