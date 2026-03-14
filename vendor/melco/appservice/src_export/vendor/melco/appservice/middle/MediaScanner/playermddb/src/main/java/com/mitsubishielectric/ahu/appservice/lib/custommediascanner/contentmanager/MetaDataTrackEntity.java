/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

class MetaDataTrackEntity implements MetaDataEntity {
    private final @NonNull String mTrackName;
    private final @Nullable String mTrackNamePinyinFull;
    private final @Nullable String mTrackNamePinyinInitial;
    private final int mTrackNumber;
    private final @NonNull String mTrackArtistName;
    private final @NonNull String mAlbumArtistName;
    private final long mFolderFileId;
    private @Nullable String mHangulSearchString = null;
    private long mTrackId;
    private long mAlbumId;
    private long mArtistId;
    private long mGenreId;
    private long mIndex;

    /**
     * Constructor.
     */
    MetaDataTrackEntity(
        @NonNull String trackName,
        @Nullable String trackNamePinyinFull,
        @Nullable String trackNamePinyinInitial,
        @NonNull String trackArtistName,
        @NonNull String albumArtistName,
        int trackNumber,
        long folderFileId) {

        this.mTrackName = trackName;
        this.mTrackNamePinyinFull = trackNamePinyinFull;
        this.mTrackNamePinyinInitial = trackNamePinyinInitial;
        this.mTrackNumber = trackNumber;
        this.mTrackArtistName = trackArtistName;
        this.mAlbumArtistName = albumArtistName;
        this.mFolderFileId = folderFileId;
    }

    /**
     * Copy Constructor.
     */
    MetaDataTrackEntity(MetaDataTrackEntity obj) {
        this.mTrackId = obj.mTrackId;
        this.mTrackName = obj.mTrackName;
        this.mTrackNamePinyinFull = obj.mTrackNamePinyinFull;
        this.mTrackNamePinyinInitial = obj.mTrackNamePinyinInitial;
        this.mTrackNumber = obj.mTrackNumber;
        this.mAlbumId = obj.mAlbumId;
        this.mArtistId = obj.mArtistId;
        this.mTrackArtistName = obj.mTrackArtistName;
        this.mAlbumArtistName = obj.mAlbumArtistName;
        this.mGenreId = obj.mGenreId;
        this.mFolderFileId = obj.mFolderFileId;
        this.mIndex = obj.mIndex;
        this.mHangulSearchString = obj.mHangulSearchString;
    }

    long getTrackId() {
        return mTrackId;
    }

    void setTrackId(long trackId) {
        this.mTrackId = trackId;
    }

    @NonNull String getTrackName() {
        return mTrackName;
    }

    @Nullable String getTrackNamePinyinFull() {
        return mTrackNamePinyinFull;
    }

    @Nullable String getTrackNamePinyinInitial() {
        return mTrackNamePinyinInitial;
    }

    int getTrackNumber() {
        return mTrackNumber;
    }

    long getAlbumId() {
        return mAlbumId;
    }

    void setAlbumId(long albumId) {
        mAlbumId = albumId;
    }

    long getArtistId() {
        return mArtistId;
    }

    void setArtistId(long artistId) {
        mArtistId = artistId;
    }

    @NonNull String getTrackArtistName() {
        return mTrackArtistName;
    }

    @NonNull String getAlbumArtistName() {
        return mAlbumArtistName;
    }

    long getGenreId() {
        return mGenreId;
    }

    void setGenreId(long genreId) {
        mGenreId = genreId;
    }

    long getFolderFileId() {
        return mFolderFileId;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long getId() {
        return getTrackId();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @NonNull
    public String getName() {
        return mTrackName;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @NonNull
    public String getNameForSort() {
        return mTrackName;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nullable
    public String getPinyinInitialName() {
        return mTrackNamePinyinInitial;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nullable
    public String getPinyinInitialNameForSort() {
        return mTrackNamePinyinInitial;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nullable
    public String getHangulSearchString() {
        return mHangulSearchString;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void constructHangulSearchString() {
        mHangulSearchString = HangulSearcher.constructSearchString(mTrackName);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @NonNull
    public String getCoverArtPath() {
        return "";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long getIndex() {
        return mIndex;
    }

    void setIndex(long index) {
        this.mIndex = index;
    }
}
