/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

class MetaDataAlbumEntity implements MetaDataEntity {
    private final @NonNull String mAlbumName;
    private final @Nullable String mAlbumNamePinyinFull;
    private final @Nullable String mAlbumNamePinyinInitial;
    private long mAlbumId;
    private String mCoverArtPath;
    private long mFolderFileId;
    private @Nullable String mHangulSearchString = null;

    MetaDataAlbumEntity(
        @NonNull String albumName,
        @Nullable String albumNamePinyinFull,
        @Nullable String albumNamePinyinInitial
    ) {
        this.mAlbumName = albumName;
        this.mAlbumNamePinyinFull = albumNamePinyinFull;
        this.mAlbumNamePinyinInitial = albumNamePinyinInitial;
        this.mAlbumId = 0;
        this.mCoverArtPath = "";
        this.mFolderFileId = 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        MetaDataAlbumEntity that = (MetaDataAlbumEntity) o;

        return mAlbumId == that.mAlbumId && mAlbumName.equals(that.mAlbumName);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        int result = (int) (mAlbumId ^ (mAlbumId >>> 32));
        result = 31 * result + mAlbumName.hashCode();
        return result;
    }

    long getAlbumId() {
        return mAlbumId;
    }

    void setAlbumId(long albumId) {
        this.mAlbumId = albumId;
    }

    @NonNull String getAlbumName() {
        return mAlbumName;
    }

    @Nullable String getAlbumNamePinyinFull() {
        return mAlbumNamePinyinFull;
    }

    @Nullable String getAlbumNamePinyinInitial() {
        return mAlbumNamePinyinInitial;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @NonNull public String getCoverArtPath() {
        return mCoverArtPath;
    }

    void setCoverArtPath(@NonNull String coverArtPath) {
        this.mCoverArtPath = coverArtPath;
    }

    long getFolderFileId() {
        return mFolderFileId;
    }

    void setFolderFileId(long folderFileId) {
        this.mFolderFileId = folderFileId;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long getId() {
        return getAlbumId();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @NonNull public String getName() {
        return mAlbumName;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @NonNull
    public String getNameForSort() {
        return mAlbumName;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nullable
    public String getPinyinInitialName() {
        return mAlbumNamePinyinInitial;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nullable
    public String getPinyinInitialNameForSort() {
        return mAlbumNamePinyinInitial;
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
        mHangulSearchString = HangulSearcher.constructSearchString(mAlbumName);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long getIndex() {
        return 0;
    }
}
