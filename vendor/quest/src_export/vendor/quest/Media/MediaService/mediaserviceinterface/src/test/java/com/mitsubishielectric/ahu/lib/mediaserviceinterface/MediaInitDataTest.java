/**
 * @file      MediaInitDataTest.java
 * @brief     This file contains the Junit test cases for MediaInitData class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Austin Renitez C
 */

package com.mitsubishielectric.ahu.lib.mediaserviceinterface;

import android.os.Parcel;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;

/** 
 * @brief Class contains the JUnit test cases for MediaInitData class.
 *        All the test cases for methods in the MediaInitData is included in this class.
 */
@RunWith(MockitoJUnitRunner.class)
public class MediaInitDataTest {

    /**
     * @brief Variable is used for instance of MediaInitData class
     */
    private MediaInitData mMediaInitData;

    /**
     * Variable to store album art path.
     */
    private String mAlbumArtPath = "sample_path";

    /**
     * Variable to store error status.
     */
    private int mErrorStatus = 1;

    /**
     * Variable to store usb connection status.
     */
    private int mUsbConnectionStatus = 1;

    /**
     * Variable to store BTA connection status.
     */
    private int mBt1ConnectionStatus = 1;

    /**
     * Variable to store aux connection status.
     */
    private int mAuxConnectionStatus = 1;

    /**
     * Variable to store play status.
     */
    private int mPlayStatus = 1;

    /**
     * Variable to store shuffle status.
     */
    private int mShuffleStatus = 1;

    /**
     * Variable to store repeat status.
     */
    private int mRepeatStatus = 1;

    /**
     * Variable to store positive boundary.
     */
    private int mPositiveBoundary = 10;

    /**
     * Variable to store negative boundary.
     */
    private int mNegativeBoundary = -10;

    /**
     * Mock of Parcel class.
     */
    @Mock
    Parcel mParcel;

    /**
     * Mock of SourceStateInfo class.
     */
    @Mock
    SourceStateInfo mSourceStateInfo;

    /**
     * Mock of TrackInfo class.
     */
    @Mock
    TrackInfo mTrackInfo;

    /**
     * Mock of MediaIndexingStatus class.
     */
    @Mock
    MediaIndexingStatus mMediaIndexingStatus;

    /**
     * @brief Method to initialize mock
     */
    @Before
    public void setup()throws NoSuchFieldException,
            IllegalAccessException {
        mMediaInitData = new MediaInitData(mParcel);
        setReflectPrivateField("mSourceStateInfo").set(mMediaInitData, mSourceStateInfo);
        setReflectPrivateField("mTrackInfo").set(mMediaInitData, mTrackInfo);
        setReflectPrivateField("mAlbumArtPath").set(mMediaInitData, mAlbumArtPath);
        setReflectPrivateField("mErrorStatus").set(mMediaInitData, mErrorStatus);
        setReflectPrivateField("mBt1ConnectionStatus").set(mMediaInitData, mBt1ConnectionStatus);
        setReflectPrivateField("mAuxConnectionStatus").set(mMediaInitData, mAuxConnectionStatus);
        setReflectPrivateField("mPlayStatus").set(mMediaInitData, mPlayStatus);
        setReflectPrivateField("mShuffleStatus").set(mMediaInitData, mShuffleStatus);
        setReflectPrivateField("mRepeatStatus").set(mMediaInitData, mRepeatStatus);
        setReflectPrivateField("mMediaIndexingStatus").set(mMediaInitData, mMediaIndexingStatus);
        mMediaInitData.writeToParcel(mParcel, 1);

    }

    /**
     * @brief Method for testing describeContents
     */
    @Test
    public void test_describeContents() {
        assertEquals(0, mMediaInitData.describeContents());
    }

    /**
     * @brief Method for testing writeToParcel
     */
    @Test
    public void test_writeToParcel() {
        verify(mParcel, atLeastOnce()).writeParcelable(mSourceStateInfo,1);
        verify(mParcel, atLeastOnce()).writeParcelable(mTrackInfo,1);
        verify(mParcel, atLeastOnce()).writeParcelable(mMediaIndexingStatus,1);
        verify(mParcel, atLeastOnce()).writeString(mAlbumArtPath);
        verify(mParcel, atLeastOnce()).writeInt(mErrorStatus);
        verify(mParcel, atLeastOnce()).writeInt(mUsbConnectionStatus);
        verify(mParcel, atLeastOnce()).writeInt(mBt1ConnectionStatus);
        verify(mParcel, atLeastOnce()).writeInt(mAuxConnectionStatus);
        verify(mParcel, atLeastOnce()).writeInt(mPlayStatus);
        verify(mParcel, atLeastOnce()).writeInt(mShuffleStatus);
        verify(mParcel, atLeastOnce()).writeInt(mRepeatStatus);
        verify(mParcel, atLeastOnce()).writeInt(Constants.DeviceType.MSC);
    }

    /**
     * @brief Method for testing getSourceStateInfo
     */
    @Test
    public void test_getSourceStateInfo() {
        mMediaInitData.setSourceStateInfo(mSourceStateInfo);
        assertEquals(mSourceStateInfo, mMediaInitData.getSourceStateInfo());
    }

    /**
     * @brief Method for testing setSourceStateInfo
     */
    @Test
    public void test_setSourceStateInfo() {
        mMediaInitData.setSourceStateInfo(mSourceStateInfo);
        assertEquals(mSourceStateInfo, mMediaInitData.getSourceStateInfo());
    }

    /**
     * @brief Method for testing getSourceStateInfo with null
     */
    @Test
    public void test_getSourceStateInfo_null() {
        mMediaInitData.setSourceStateInfo(null);
        assertEquals(null, mMediaInitData.getSourceStateInfo());
    }

    /**
     * @brief Method for testing setSourceStateInfo with null
     */
    @Test
    public void test_setSourceStateInfo_null() {
        mMediaInitData.setSourceStateInfo(null);
        assertEquals(null, mMediaInitData.getSourceStateInfo());
    }

    /**
     * @brief Method for testing getTrackInfo
     */
    @Test
    public void test_getTrackInfo() {
        mMediaInitData.setTrackInfo(mTrackInfo);
        assertEquals(mTrackInfo, mMediaInitData.getTrackInfo());
    }

    /**
     * @brief Method for testing setTrackInfo
     */
    @Test
    public void test_setTrackInfo() {
        mMediaInitData.setTrackInfo(mTrackInfo);
        assertEquals(mTrackInfo, mMediaInitData.getTrackInfo());
    }

    /**
     * @brief Method for testing getTrackInfo with null
     */
    @Test
    public void test_getTrackInfo_null() {
        mMediaInitData.setTrackInfo(null);
        assertEquals(null, mMediaInitData.getTrackInfo());
    }

    /**
     * @brief Method for testing setTrackInfo with null
     */
    @Test
    public void test_setTrackInfo_null() {
        mMediaInitData.setTrackInfo(null);
        assertEquals(null, mMediaInitData.getTrackInfo());
    }

    /**
     * @brief Method for testing getAlbumArtPath
     */
    @Test
    public void test_getAlbumArtPath() {
        mMediaInitData.setAlbumArtPath(mAlbumArtPath);
        assertEquals(mAlbumArtPath, mMediaInitData.getAlbumArtPath());
    }

    /**
     * @brief Method for testing setAlbumArtPath
     */
    @Test
    public void test_setAlbumArtPath() {
        mMediaInitData.setAlbumArtPath(mAlbumArtPath);
        assertEquals(mAlbumArtPath, mMediaInitData.getAlbumArtPath());
    }

    /**
     * @brief Method for testing getAlbumArtPath with null
     */
    @Test
    public void test_getAlbumArtPath_null() {
        mMediaInitData.setAlbumArtPath(null);
        assertEquals(null, mMediaInitData.getAlbumArtPath());
    }

    /**
     * @brief Method for testing setAlbumArtPath with null
     */
    @Test
    public void test_setAlbumArtPath_null() {
        mMediaInitData.setAlbumArtPath(null);
        assertEquals(null, mMediaInitData.getAlbumArtPath());
    }

    /**
     * @brief Method for testing getErrorStatus
     */
    @Test
    public void test_getErrorStatus() {
        mMediaInitData.setErrorStatus(mErrorStatus);
        assertEquals(mErrorStatus, mMediaInitData.getErrorStatus());
    }

    /**
     * @brief Method for testing setErrorStatus
     */
    @Test
    public void test_setErrorStatus() {
        mMediaInitData.setErrorStatus(mErrorStatus);
        assertEquals(mErrorStatus, mMediaInitData.getErrorStatus());
    }

    /**
     * @brief Method for testing getErrorStatus with positive boundary.
     */
    @Test
    public void test_getErrorStatus_positiveBoundary() {
        mMediaInitData.setErrorStatus(mPositiveBoundary);
        assertEquals(mPositiveBoundary, mMediaInitData.getErrorStatus());
    }

    /**
     * @brief Method for testing setErrorStatus with positive boundary.
     */
    @Test
    public void test_setErrorStatus_positiveBoundary() {
        mMediaInitData.setErrorStatus(mPositiveBoundary);
        assertEquals(mPositiveBoundary, mMediaInitData.getErrorStatus());
    }

    /**
     * @brief Method for testing getErrorStatus with negative boundary.
     */
    @Test
    public void test_getErrorStatus_negativeBoundary() {
        mMediaInitData.setErrorStatus(mNegativeBoundary);
        assertEquals(mNegativeBoundary, mMediaInitData.getErrorStatus());

    }

    /**
     * @brief Method for testing setErrorStatus with negative boundary.
     */
    @Test
    public void test_setErrorStatus_negativeBoundary() {
        mMediaInitData.setErrorStatus(mNegativeBoundary);
        assertEquals(mNegativeBoundary, mMediaInitData.getErrorStatus());
    }

    /**
     * @brief Method for testing getBt1ConnectionStatus
     */
    @Test
    public void test_getBt1ConnectionStatus() {
        mMediaInitData.setBt1ConnectionStatus(mBt1ConnectionStatus);
        assertEquals(mBt1ConnectionStatus, mMediaInitData.getBt1ConnectionStatus());
    }

    /**
     * @brief Method for testing setBt1ConnectionStatus
     */
    @Test
    public void test_setBt1ConnectionStatus() {
        mMediaInitData.setBt1ConnectionStatus(mBt1ConnectionStatus);
        assertEquals(mBt1ConnectionStatus, mMediaInitData.getBt1ConnectionStatus());
    }


    /**
     * @brief Method for testing getBt1ConnectionStatus with positive boundary.
     */
    @Test
    public void test_getBt1ConnectionStatus_positiveBoundary() {
        mMediaInitData.setBt1ConnectionStatus(mPositiveBoundary);
        assertEquals(mPositiveBoundary, mMediaInitData.getBt1ConnectionStatus());
    }

    /**
     * @brief Method for testing setBt1ConnectionStatus with positive boundary.
     */
    @Test
    public void test_setBt1ConnectionStatus_positiveBoundary() {
        mMediaInitData.setBt1ConnectionStatus(mPositiveBoundary);
        assertEquals(mPositiveBoundary, mMediaInitData.getBt1ConnectionStatus());
    }

    /**
     * @brief Method for testing getBt1ConnectionStatus with negative boundary.
     */
    @Test
    public void test_getBt1ConnectionStatus_negativeBoundary() {
        mMediaInitData.setBt1ConnectionStatus(mNegativeBoundary);
        assertEquals(mNegativeBoundary, mMediaInitData.getBt1ConnectionStatus());
    }

    /**
     * @brief Method for testing setBt1ConnectionStatus with negative boundary.
     */
    @Test
    public void test_setBt1ConnectionStatus_negativeBoundary() {
        mMediaInitData.setBt1ConnectionStatus(mNegativeBoundary);
        assertEquals(mNegativeBoundary, mMediaInitData.getBt1ConnectionStatus());
    }

    /**
     * @brief Method for testing getAuxConnectionStatus
     */
    @Test
    public void test_getAuxConnectionStatus() {
        assertEquals(mAuxConnectionStatus, mMediaInitData.getAuxConnectionStatus());
    }

    /**
     * @brief Method for testing setAuxConnectionStatus
     */
    @Test
    public void test_setAuxConnectionStatus() {
        mMediaInitData.setAuxConnectionStatus(mAuxConnectionStatus);
        assertEquals(mAuxConnectionStatus, mMediaInitData.getAuxConnectionStatus());
    }

    /**
     * @brief Method for testing getAuxConnectionStatus with positive boundary.
     */
    @Test
    public void test_getAuxConnectionStatus_positiveBoundary() {
        mMediaInitData.setAuxConnectionStatus(mPositiveBoundary);
        assertEquals(mPositiveBoundary, mMediaInitData.getAuxConnectionStatus());
    }

    /**
     * @brief Method for testing setAuxConnectionStatus with positive boundary.
     */
    @Test
    public void test_setAuxConnectionStatus_positiveBoundary() {
        mMediaInitData.setAuxConnectionStatus(mPositiveBoundary);
        assertEquals(mPositiveBoundary, mMediaInitData.getAuxConnectionStatus());
    }

    /**
     * @brief Method for testing getAuxConnectionStatus with negative boundary.
     */
    @Test
    public void test_getAuxConnectionStatus_negativeBoundary() {
        mMediaInitData.setAuxConnectionStatus(mNegativeBoundary);
        assertEquals(mNegativeBoundary, mMediaInitData.getAuxConnectionStatus());
    }

    /**
     * @brief Method for testing setAuxConnectionStatus with negative boundary.
     */
    @Test
    public void test_setAuxConnectionStatus_negativeBoundary() {
        mMediaInitData.setAuxConnectionStatus(mNegativeBoundary);
        assertEquals(mNegativeBoundary, mMediaInitData.getAuxConnectionStatus());
    }

    /**
     * @brief Method for testing getPlayStatus
     */
    @Test
    public void test_getPlayStatus() {
        assertEquals(mPlayStatus, mMediaInitData.getPlayStatus());
    }

    /**
     * @brief Method for testing setPlayStatus
     */
    @Test
    public void test_setPlayStatus() {
        mMediaInitData.setPlayStatus(mPlayStatus);
        assertEquals(mPlayStatus, mMediaInitData.getPlayStatus());
    }

    /**
     * @brief Method for testing getPlayStatus with positive boundary.
     */
    @Test
    public void test_getPlayStatus_positiveBoundary() {
        mMediaInitData.setPlayStatus(mPositiveBoundary);
        assertEquals(mPositiveBoundary, mMediaInitData.getPlayStatus());
    }

    /**
     * @brief Method for testing setPlayStatus with positive boundary.
     */
    @Test
    public void test_setPlayStatus_positiveBoundary() {
        mMediaInitData.setPlayStatus(mPositiveBoundary);
        assertEquals(mPositiveBoundary, mMediaInitData.getPlayStatus());
    }

    /**
     * @brief Method for testing getPlayStatus with negative boundary.
     */
    @Test
    public void test_getPlayStatus_negativeBoundary() {
        mMediaInitData.setPlayStatus(mNegativeBoundary);
        assertEquals(mNegativeBoundary, mMediaInitData.getPlayStatus());
    }

    /**
     * @brief Method for testing setPlayStatus with negative boundary.
     */
    @Test
    public void test_setPlayStatus_negativeBoundary() {
        mMediaInitData.setPlayStatus(mNegativeBoundary);
        assertEquals(mNegativeBoundary, mMediaInitData.getPlayStatus());
    }

    /**
     * @brief Method for testing getShuffleStatus
     */
    @Test
    public void test_getShuffleStatus() {
        assertEquals(mShuffleStatus, mMediaInitData.getShuffleStatus());
    }

    /**
     * @brief Method for testing setShuffleStatus
     */
    @Test
    public void test_setShuffleStatus() {
        mMediaInitData.setShuffleStatus(mShuffleStatus);
        assertEquals(mShuffleStatus, mMediaInitData.getShuffleStatus());
    }

    /**
     * @brief Method for testing getShuffleStatus with positive boundary.
     */
    @Test
    public void test_getShuffleStatus_positiveBoundary() {
        mMediaInitData.setShuffleStatus(mPositiveBoundary);
        assertEquals(mPositiveBoundary, mMediaInitData.getShuffleStatus());
    }

    /**
     * @brief Method for testing setShuffleStatus with positive boundary.
     */
    @Test
    public void test_setShuffleStatus_positiveBoundary() {
        mMediaInitData.setShuffleStatus(mPositiveBoundary);
        assertEquals(mPositiveBoundary, mMediaInitData.getShuffleStatus());
    }

    /**
     * @brief Method for testing getShuffleStatus with negative boundary.
     */
    @Test
    public void test_getShuffleStatus_negativeBoundary() {
        mMediaInitData.setShuffleStatus(mNegativeBoundary);
        assertEquals(mNegativeBoundary, mMediaInitData.getShuffleStatus());
    }

    /**
     * @brief Method for testing setShuffleStatus with negative boundary.
     */
    @Test
    public void test_setShuffleStatus_negativeBoundary() {
        mMediaInitData.setShuffleStatus(mNegativeBoundary);
        assertEquals(mNegativeBoundary, mMediaInitData.getShuffleStatus());
    }

    /**
     * @brief Method for testing getRepeatStatus
     */
    @Test
    public void test_getRepeatStatus() {
        assertEquals(mRepeatStatus, mMediaInitData.getRepeatStatus());
    }

    /**
     * @brief Method for testing setRepeatStatus
     */
    @Test
    public void test_setRepeatStatus() {
        mMediaInitData.setRepeatStatus(mRepeatStatus);
        assertEquals(mRepeatStatus, mMediaInitData.getRepeatStatus());
    }

    /**
     * @brief Method for testing getRepeatStatus with positive boundary.
     */
    @Test
    public void test_getRepeatStatus_positiveBoundary() {
        mMediaInitData.setRepeatStatus(mPositiveBoundary);
        assertEquals(mPositiveBoundary, mMediaInitData.getRepeatStatus());
    }

    /**
     * @brief Method for testing setRepeatStatus with positive boundary.
     */
    @Test
    public void test_setRepeatStatus_positiveBoundary() {
        mMediaInitData.setRepeatStatus(mPositiveBoundary);
        assertEquals(mPositiveBoundary, mMediaInitData.getRepeatStatus());
    }

    /**
     * @brief Method for testing getRepeatStatus with negative boundary.
     */
    @Test
    public void test_getRepeatStatus_negativeBoundary() {
        mMediaInitData.setRepeatStatus(mNegativeBoundary);
        assertEquals(mNegativeBoundary, mMediaInitData.getRepeatStatus());
    }

    /**
     * @brief Method for testing setRepeatStatus with negative boundary.
     */
    @Test
    public void test_setRepeatStatus_negativeBoundary() {
        mMediaInitData.setRepeatStatus(mNegativeBoundary);
        assertEquals(mNegativeBoundary, mMediaInitData.getRepeatStatus());
    }

    /**
     * @brief Method for testing getIndexingStatus
     */
    @Test
    public void test_getIndexingStatus() {
        assertEquals(mMediaIndexingStatus, mMediaInitData.getIndexingStatus());
    }

    /**
     * @brief Method for testing setIndexingStatus
     */
    @Test
    public void test_setIndexingStatus() {
        mMediaInitData.setIndexingStatus(mMediaIndexingStatus);
        assertEquals(mMediaIndexingStatus, mMediaInitData.getIndexingStatus());
    }

    /**
     * @brief Method for testing getIndexingStatus with null.
     */
    @Test
    public void test_getIndexingStatus_null() {
        mMediaInitData.setIndexingStatus(null);
        assertEquals(null, mMediaInitData.getIndexingStatus());
    }

    /**
     * @brief Method for testing setIndexingStatus with null.
     */
    @Test
    public void test_setIndexingStatus_null() {
        mMediaInitData.setIndexingStatus(null);
        assertEquals(null, mMediaInitData.getIndexingStatus());
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mMediaInitData.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief Method called when releasing an object.
     */
    @After
    public void releaseObj() {
        mMediaInitData = null;
    }
}