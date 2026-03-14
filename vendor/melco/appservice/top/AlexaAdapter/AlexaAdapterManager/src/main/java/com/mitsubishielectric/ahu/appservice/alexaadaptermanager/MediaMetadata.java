/**
 * @file        MediaMetadata.java
 * File used to store the media adapter metadata.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadaptermanager;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

/**
 * Class to store the media metadata information.
 */
public class MediaMetadata implements Parcelable {

    /**
     * Variable to store the parcelable object creation.
     */
    public static final Creator<MediaMetadata> CREATOR = new Creator<MediaMetadata>() {
        @Override
        public MediaMetadata createFromParcel(Parcel source) {
            return new MediaMetadata(source);
        }

        @Override
        public MediaMetadata[] newArray(int size) {
            return new MediaMetadata[size];
        }
    };

    /**
     * Variable to store the artist name.
     */
    private String mArtist;

    /**
     * Variable to store album name
     */
    private String mAlbum;

    /**
     * Variable to store the Song title.
     */
    private String mTitle;

    /**
     * Variable to store the song duration.
     */
    private long mDuration;

    protected MediaMetadata(Parcel in) {
        mArtist = in.readString();
        mAlbum = in.readString();
        mTitle = in.readString();
        mDuration = in.readLong();
    }

    /**
     * Constructor for initializing the metadata object.
     * @param artist : artist name.
     * @param album : album name.
     * @param title : title.
     * @param duration : duration.
     */
    public MediaMetadata(String artist, String album, String title, long duration) {
        mArtist = artist;
        mAlbum = album;
        mTitle = title;
        mDuration = duration;
    }

    /**
     * Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation.
     * @return int : A bitmask indicating the set of special object types marshaled
     *         by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * Method to flatten this object in to a Parcel.
     * @param dest : The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *              May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(mArtist);
        dest.writeString(mAlbum);
        dest.writeString(mTitle);
        dest.writeLong(mDuration);
    }

    /**
     * Method to read data from parcel.
     * @param source : parcel object.
     */
    public void readFromParcel(Parcel source) {
        mArtist = source.readString();
        mAlbum = source.readString();
        mTitle = source.readString();
        mDuration = source.readLong();
    }

    /**
     * Method to get album name.
     * @return  song duration.
     */
    public String getArtist() {
        return mArtist;
    }

    /**
     * Method to get album name.
     * @return  song duration.
     */
    public String getAlbum() {
        return mAlbum;
    }

    /**
     * Method to get title.
     * @return  song duration.
     */
    public String getTitle() {
        return mTitle;
    }

    /**
     * Method to get song duration.
     * @return  song duration.
     */
    public Long getDuration() {
        return mDuration;
    }

    /**
     * Method to return MediaMetaData valves as string
     * @return String : MediaMetaData values
     */
    @NonNull
    @Override
    public String toString() {
        return "MediaMetadata{ artist='" + mArtist
                + ", album='" + mAlbum
                + ", title='" + mTitle
                + ", duration=" + mDuration + "}";
    }
}
