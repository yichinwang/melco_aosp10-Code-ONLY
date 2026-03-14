/**
 * @file        MediaMetadataTest.java
 * Test Class used for checking media metadata.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadaptermanager;

import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.os.Parcel;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * Class used to check media metadata object.
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore("jdk.internal.reflect.*")
@PrepareForTest({Parcel.class})
public class MediaMetadataTest {

    /**
     * Variable to store the instance of media metadata.
     */
    private MediaMetadata mMediaMetadata;

    /**
     * Variable to store the mock album.
     */
    private final String mAlbumName = "album";

    /**
     * Variable to store the mock of artist.
     */
    private final String mArtist = "artist";

    /**
     * Variable to store the mock of title.
     */
    private final String mTitle = "title";

    /**
     * Variable to store the mock of duration.
     */
    private final int mDuration = 100;

    /**
     * Variable to store the mock of parcel.
     */
    private Parcel mParcel;

    /**
     * Method to setup each unit tests.
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(Parcel.class);
        mParcel = PowerMockito.mock(Parcel.class);
        mMediaMetadata = new MediaMetadata(mArtist,
                mAlbumName, mTitle, mDuration);
    }

    /**
     * Method to test the parcel constructor.
     */
    @Test
    public void test_parcel_constructor() {
        mMediaMetadata = new MediaMetadata(mParcel);
        Mockito.verify(mParcel).readLong();
        Mockito.verify(mParcel, Mockito.atMost(3)).readString();
    }

    /**
     * Method to test describe_contents.
     */
    @Test
    public void test_describeContents() {
        int result = mMediaMetadata.describeContents();
        Assert.assertEquals(0, result);
    }

    /**
     * Method to test write_to_parcel.
     */
    @Test
    public void test_writeToParcel() {
        mMediaMetadata.writeToParcel(mParcel, 0);
        Mockito.verify(mParcel, Mockito.atMost(1)).writeString(mAlbumName);
        Mockito.verify(mParcel, Mockito.atMost(1)).writeString(mArtist);
        Mockito.verify(mParcel, Mockito.atMost(1)).writeString(mTitle);
        Mockito.verify(mParcel).writeLong(mDuration);
    }

    /**
     * Method to test read_from_parcel.
     */
    @Test
    public void test_readFromParcel() {
        mMediaMetadata.readFromParcel(mParcel);
        Mockito.verify(mParcel).readLong();
        Mockito.verify(mParcel, Mockito.atMost(3)).readString();
    }

    /**
     * Method to test get_duration.
     */
    @Test
    public void test_getDuration() {
        long result = mMediaMetadata.getDuration();
        assertEquals(mDuration, result);
    }



    /**
     * Method to test to_string.
     */
    @Test
    public void test_to_string() {
        String expected = "MediaMetadata{ artist='" + mArtist + ", album='" + mAlbumName
                + ", title='" + mTitle
                + ", duration=" + mDuration + "}";
        String result = mMediaMetadata.toString();
        Assert.assertEquals(expected, result);
    }

    /**
     * Method to test get artist.
     */
    @Test
    public void test_get_artist() {
        String result = mMediaMetadata.getArtist();
        assertEquals(result, mArtist);
    }

    /**
     * Method to test get album.
     */
    @Test
    public void test_get_album() {
        String result = mMediaMetadata.getAlbum();
        assertEquals(result, mAlbumName);
    }

    /**
     * Method to test get title.
     */
    @Test
    public void test_get_title() {
        String result = mMediaMetadata.getTitle();
        assertEquals(result, mTitle);
    }


    /**
     * Method to test createFromParcel.
     */
    @Test
    public void test_createFromParcel() {
        Parcel mock = mock(Parcel.class);
        when(mock.readString()).thenReturn("CONNECTED");
        MediaMetadata mediaMetadata = MediaMetadata.CREATOR.createFromParcel(mock);
        assertNotNull(mediaMetadata);
    }

    /**
     * Method to test newArray.
     */
    @Test
    public void test_newArray() {
        MediaMetadata[] metadata = MediaMetadata.CREATOR.newArray(1);
        assertNotNull(metadata);
    }
}