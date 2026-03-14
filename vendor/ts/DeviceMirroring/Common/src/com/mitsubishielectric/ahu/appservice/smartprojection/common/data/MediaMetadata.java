///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    MediaMetadata.java
/// @brief   The Projection music MediaData.
/// @details The Projection music MediaData.
/// @version 1.0
/// @author  xiaoyu-wang
/// @date    2018-12-01
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-12-01                  xiaoyu-wang                         Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.common.data;

import android.os.Parcel;
import android.os.Parcelable;

public class MediaMetadata implements Parcelable {
    private String mSong;
    private String mAlbum;
    private String mArtist;
    private int mDurationSeconds;
    /**
     * The Album bitmap for Carplay.
     */
    private String mArtworkPath;
    /**
     * The Album bitmap for Android Auto.
     */
    private byte[] mAlbumArt;

    private String mComposer;
    private String mGenrel;
    private String mYear;

    private int mTrackNumber;
    private int mTotalTracks;

    private int mShuffleMode;
    private int mRepeatMode;

    public MediaMetadata() {

    }

    /**
     * Get song.
     *
     * @return mSong.
     */
    public String getSong() {
        return mSong;
    }

    /**
     * Set Song.
     *
     * @param song
     *            .
     */
    public void setSong(String song) {
        this.mSong = song;
    }

    /**
     * Get album.
     *
     * @return mAlbum.
     */
    public String getAlbum() {
        return mAlbum;
    }

    /**
     * Set album.
     *
     * @param album
     *            .
     */
    public void setAlbum(String album) {
        this.mAlbum = album;
    }

    /**
     * Get artist.
     *
     * @return mArtist.
     */
    public String getArtist() {
        return mArtist;
    }

    /**
     * Set artist.
     *
     * @param artist
     *            .
     */
    public void setArtist(String artist) {
        this.mArtist = artist;
    }

    /**
     * Get Duration Second.
     *
     * @return mDurationSeconds.
     */
    public int getDurationSeconds() {
        return mDurationSeconds;
    }

    /**
     * Set Duration Second.
     *
     * @param durationSeconds
     *            .
     */
    public void setDurationSeconds(int durationSeconds) {
        this.mDurationSeconds = durationSeconds;
    }

    /**
     * Get artwork path.
     * @return Artwork path.
     */
    public String getArtworkPath() {
        return mArtworkPath;
    }

    /**
     * Set artwork path.
     * @param artworkPath Artwork path.
     */
    public void setArtworkPath(String artworkPath) {
        this.mArtworkPath = artworkPath;
    }

    /**
     * Get album art.
     * @return mAlbumArt.
     */
    public byte[] getAlbumArt() {
        return mAlbumArt;
    }

    /**
     * Set album art.
     * @param albumArt.
     */
    public void setAlbumArt(byte[] albumArt) {
        this.mAlbumArt = albumArt;
    }

    /**
     * Get Composer.
     * @return mComposer.
     */
    public String getComposer() {
        return mComposer;
    }

    /**
     * Set Composer.
     * @param mComposer.
     */
    public void setComposer(String composer) {
        mComposer = composer;
    }

    /**
     * Get Genrel.
     * @return mGenrel.
     */
    public String getGenrel() {
        return mGenrel;
    }

    /**
     * Set genrel.
     * @param mGenrel.
     */
    public void setGenrel(String genrel) {
        mGenrel = genrel;
    }

    /**
     * Get Year.
     * @return mYear.
     */
    public String getYear() {
        return mYear;
    }

    /**
     * Set Year.
     * @param mYear.
     */
    public void setYear(String year) {
        mYear = year;
    }

    /**
     * Get TrackNumber.
     * @return mTrackNumber.
     */
    public int getTrackNumber() {
        return mTrackNumber;
    }

    /**
     * Set TrackNumber.
     * @param mTrackNumber.
     */
    public void setTrackNumber(int trackNumber) {
        mTrackNumber = trackNumber;
    }

    /**
     * Get TotalTracks.
     * @return mTotalTracks.
     */
    public int getTotalTracks() {
        return mTotalTracks;
    }

    /**
     * Set totalTracks.
     * @param mTotalTracks.
     */
    public void setTotalTracks(int totalTracks) {
        mTotalTracks = totalTracks;
    }

    /**
     * Get ShuffleMode.
     * @return mShuffleMode.
     */
    public int getShuffleMode() {
        return mShuffleMode;
    }

    /**
     * Set ShuffleMode.
     * @param shuffleMode.
     */
    public void setShuffleMode(int shuffleMode) {
        mShuffleMode = shuffleMode;
    }

    /**
     * Get RepeatMode.
     * @return mRepeatMode.
     */
    public int getRepeatMode() {
        return mRepeatMode;
    }

    /**
     * Set RepeatMode.
     * @param repeatMode.
     */
    public void setRepeatMode(int repeatMode) {
        mRepeatMode = repeatMode;
    }

    /**
     *IpodIdThreeInfo.
     */
    public MediaMetadata(Parcel in) {
        mSong =  in.readString();
        mAlbum = in.readString();
        mArtist = in.readString();
        mArtworkPath = in.readString();
        mDurationSeconds = in.readInt();
        int len = in.readInt();
        if (len <= 0) {
            mAlbumArt = null;
        } else {
            mAlbumArt = new byte[len];
            in.readByteArray(mAlbumArt);
        }
        mComposer = in.readString();
        mGenrel = in.readString();
        mYear = in.readString();
        mTrackNumber = in.readInt();
        mTotalTracks = in.readInt();
        mShuffleMode = in.readInt();
        mRepeatMode = in.readInt();
    }

    public static final Creator<MediaMetadata> CREATOR = new Creator<MediaMetadata>() {
        @Override
        public MediaMetadata createFromParcel(Parcel in) {
            return new MediaMetadata(in);
        }

        @Override
        public MediaMetadata[] newArray(int size) {
            return new MediaMetadata[size];
        }
    };

    @Override
    public String toString() {
        return mSong;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(mSong);
        parcel.writeString(mAlbum);
        parcel.writeString(mArtist);
        parcel.writeString(mArtworkPath);
        parcel.writeInt(mDurationSeconds);
        if (mAlbumArt != null && mAlbumArt.length > 0) {
            parcel.writeInt(mAlbumArt.length);
            parcel.writeByteArray(mAlbumArt);
        } else {
            parcel.writeInt(0);
        }
        parcel.writeString(mComposer);
        parcel.writeString(mGenrel);
        parcel.writeString(mYear);
        parcel.writeInt(mTrackNumber);
        parcel.writeInt(mTotalTracks);
        parcel.writeInt(mShuffleMode);
        parcel.writeInt(mRepeatMode);
    }
}