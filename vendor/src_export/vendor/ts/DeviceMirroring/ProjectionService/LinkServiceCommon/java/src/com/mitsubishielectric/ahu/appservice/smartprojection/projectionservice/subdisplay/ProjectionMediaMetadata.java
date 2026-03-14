///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    ProjectionMediaMetadata.java
/// @brief   ProjectionMediaMetadata.
/// @details Media meta data of Aap or CarPlay.
/// @version 1.0
/// @author  zhangshuo
/// @date    2018-06-12
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-15                  zhangshuo                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay;

public class ProjectionMediaMetadata {
    private String mSong;
    private String mAlbum;
    private String mArtist;
    private byte[] mAlbumArt;
    private String mPlaylist;
    private int mDurationSeconds;
    private int mRatings;
    private String mArtworkPath;

    private String mComposer;
    private String mGenrel;
    private String mYear;
    private int mTrackNumber;
    private int mTotalTracks;

    private int mShuffleMode;
    private int mRepeatMode;

    private int mProgress;

    private static final int DURATION_BASE_TIME = 60;
    private static final int PERCENT_BASE_TIME = 100;

    /**
     * Get song.
     * @return mSong.
     */
    public String getSong() {
        return mSong;
    }

    /**
     * Set Song.
     * @param song.
     */
    public void setSong(String song) {
        this.mSong = song;
    }

    /**
     * Get album.
     * @return mAlbum.
     */
    public String getAlbum() {
        return mAlbum;
    }

    /**
     * Set album.
     * @param album.
     */
    public void setAlbum(String album) {
        this.mAlbum = album;
    }

    /**
     * Get artist.
     * @return mArtist.
     */
    public String getArtist() {
        return mArtist;
    }

    /**
     * Set artist.
     * @param artist.
     */
    public void setArtist(String artist) {
        this.mArtist = artist;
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
     * Get play list.
     * @return mPlaylist.
     */
    public String getPlaylist() {
        return mPlaylist;
    }

    /**
     * Set play list.
     * @param playlist.
     */
    public void setPlaylist(String playlist) {
        this.mPlaylist = playlist;
    }

    /**
     * Get Duration Second.
     * @return mDurationSeconds.
     */
    public int getDurationSeconds() {
        return mDurationSeconds;
    }

    /**
     * Set Duration Second.
     * @param durationSeconds.
     */
    public void setDurationSeconds(int durationSeconds) {
        this.mDurationSeconds = durationSeconds;
    }

    /**
     * Get Ratings.
     * @return mRatings.
     */
    public int getRatings() {
        return mRatings;
    }

    /**
     * Set Ratings.
     * @param ratings.
     */
    public void setRatings(int ratings) {
        this.mRatings = ratings;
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
     * Get ProgressBarPerc.
     * @return mProgressBarPerc.
     */
    public int getProgressBarPerc() {
        if (mDurationSeconds == 0) {
            return 0;
        } else {
            return mProgress * PERCENT_BASE_TIME / mDurationSeconds;
        }
    }

    /**
     * Set ProgressBarPerc.
     * @return progress.
     */
    public int getProgress() {
        return mProgress;
    }

    /**
     * Set ProgressBarPerc.
     * @param repeatMode.
     */
    public void setProgress(int progress) {
        mProgress = progress;
    }

    /**
     * Get TotalDurationMin.
     * @return TotalDurationMin.
     */
    public int getTotalDurationMin() {
        return mDurationSeconds / DURATION_BASE_TIME;
    }

    /**
     * Get TotalDurationSec.
     * @return TotalDurationSec.
     */
    public int getTotalDurationSec() {
        return mDurationSeconds % DURATION_BASE_TIME;
    }

    /**
     * Get CurrentTimeMin.
     * @return CurrentTimeMin.
     */
    public int getCurrentTimeMin() {
        return mProgress / DURATION_BASE_TIME;
    }

    /**
     * Get CurrentTimeSec.
     * @return CurrentTimeSec.
     */
    public int getCurrentTimeSec() {
        return mProgress % DURATION_BASE_TIME;
    }

    /**
     * meta data to string.
     */
    public String toString() {
        StringBuffer sb = new StringBuffer();
        sb.append("ProjectionMetaData song: ")
                .append(mSong).append(" Album: ")
                .append(mAlbum).append(" Artist: ")
                .append(mArtist).append(" process: ")
                .append(mProgress).append(" ");
        return sb.toString();
    }
}
