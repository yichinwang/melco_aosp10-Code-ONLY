/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

class MetaDataGenreEntity implements MetaDataEntity {
    private final @NonNull String mGenreName;
    private final @Nullable String mGenreNamePinyinFull;
    private final @Nullable String mGenreNamePinyinInitial;
    private @Nullable String mHangulSearchString = null;
    private long mGenreId;

    MetaDataGenreEntity(
        @NonNull String genreName,
        @Nullable String genreNamePinyinFull,
        @Nullable String genreNamePinyinInitial) {
        this.mGenreName = genreName;
        this.mGenreNamePinyinFull = genreNamePinyinFull;
        this.mGenreNamePinyinInitial = genreNamePinyinInitial;
    }

    /**
     * {@inheritDoc}
     */
    @Override public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        MetaDataGenreEntity that = (MetaDataGenreEntity) o;

        // GenreNameが等しいならPINYIN表記も等しいため、判定には含めない
        return mGenreId == that.mGenreId && mGenreName.equals(that.mGenreName);
    }

    /**
     * {@inheritDoc}
     */
    @Override public int hashCode() {
        int result = (int) (mGenreId ^ (mGenreId >>> 32));
        result = 31 * result + mGenreName.hashCode();
        return result;
    }

    long getGenreId() {
        return mGenreId;
    }

    void setGenreId(long genreId) {
        this.mGenreId = genreId;
    }

    @NonNull String getGenreName() {
        return mGenreName;
    }

    @Nullable String getGenreNamePinyinFull() {
        return mGenreNamePinyinFull;
    }

    @Nullable String getGenreNamePinyinInitial() {
        return mGenreNamePinyinInitial;
    }

    /**
     * {@inheritDoc}
     */
    @Override public long getId() {
        return getGenreId();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @NonNull public String getName() {
        return mGenreName;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @NonNull
    public String getNameForSort() {
        return mGenreName;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nullable
    public String getPinyinInitialName() {
        return mGenreNamePinyinInitial;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nullable
    public String getPinyinInitialNameForSort() {
        return mGenreNamePinyinInitial;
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
        mHangulSearchString = HangulSearcher.constructSearchString(mGenreName);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @NonNull public String getCoverArtPath() {
        return "";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public long getIndex() {
        return 0;
    }
}
