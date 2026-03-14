/**
 * @file      TrackInfoTest.java
 * @brief     This file contains the Junit test cases for TrackInfo class.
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
 * @brief Class contains the JUnit test cases for TrackInfo class.
 * All the test cases for methods in the TrackInfo is included in this class.
 */
@RunWith(MockitoJUnitRunner.class)
public class TrackInfoTest {

    private TrackInfo mTrackInfo;

    @Mock
    private MediaMetaData mMediaMetaData;

    @Mock
    private Parcel mParcel;

    @Before
    public void setup() {
        mTrackInfo = new TrackInfo(mMediaMetaData,2,10);
    }

    /**
     * @brief Method for testing writing to mParcel.
     */
    @Test
    public void test_writeToParcel(){
        mTrackInfo.writeToParcel(mParcel,1);
        Mockito.verify( mParcel,Mockito.atLeastOnce()).writeParcelable(mMediaMetaData,1);
    }

    /**
     * @brief Method for testing writing to mParcel.
     */
    @Test
    public void test_writeToParcel_nullDest() {
        mTrackInfo.writeToParcel(null, 1);
        //No implementation
    }

    /**
     * @brief Method for testing reading from mParcel.
     */
    @Test
    public void test_readFromParcel() {
        TrackInfo trackInfo = new TrackInfo(mParcel);
        trackInfo.readFromParcel(mParcel);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).readParcelable(MediaMetaData.class.getClassLoader());
    }

    /**
     * @brief Method for testing reading from mParcel.
     */
    @Test
    public void test_readFromParcel_nullParcel() {
        TrackInfo trackInfo = new TrackInfo(null);
        trackInfo.readFromParcel(null);
        //No implementation
    }

    /**
     * @brief Method for testing describe contents.
     */
    @Test
    public void test_describeContents(){
        assertEquals(0, mTrackInfo.describeContents());
    }

    /**
     * @brief Method for testing set metadata
     */
    @Test
    public void test_setMediaMetaData() {
        mTrackInfo.setMediaMetaData(mMediaMetaData);
        assertEquals(mMediaMetaData, mTrackInfo.getMediaMetaData());
    }

    /**
     * @brief Method for testing set metadata
     */
    @Test
    public void test_getMediaMetaData() {
        mTrackInfo.setMediaMetaData(mMediaMetaData);
        MediaMetaData metaData = mTrackInfo.getMediaMetaData();
        assertEquals(mMediaMetaData, metaData);
    }

    /**
     * @brief Method for testing set current track number.
     */
    @Test
    public void test_setCurrentTrack() {
        mTrackInfo.setCurrentTrack(1);
        assertEquals(1, mTrackInfo.getCurrentTrack());
    }

    /**
     * @brief Method for testing get current track number.
     */
    @Test
    public void test_getCurrentTrack(){
        assertEquals(2, mTrackInfo.getCurrentTrack());
    }

    /**
     * @brief Method for testing get current total track count.
     */
    @Test
    public void test_setTotalTrack() {
        mTrackInfo.setTotalTrack(10);
        assertEquals(10, mTrackInfo.getTotalTrack());
    }

    /**
     * @brief Method for testing get current total track count.
     */
    @Test
    public void test_getTotalTrack() {
        mTrackInfo.setTotalTrack(10);
        assertEquals(10, mTrackInfo.getTotalTrack());
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mTrackInfo = null;
    }
}