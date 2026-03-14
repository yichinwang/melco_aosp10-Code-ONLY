/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

class MetaDataArtistEntity implements MetaDataEntity {
    private static final String FIRST_NAME = "the ";
    private final @NonNull String mArtistName;
    private final @NonNull String mArtistNameWithArticle;
    private final @Nullable String mArtistNamePinyinFull;
    private final @Nullable String mArtistNamePinyinInitial;
    private final @Nullable String mArtistNamePinyinInitialWithArticle;
    private final String mFirstArticle;
    private long mArtistId;
    private @Nullable String mHangulSearchString = null;

    /**
     * コンストラクタ(スキャンしたデータをDBへ登録する際用).
     *
     * @param artistName              Artist名("The "を含むArtist名を指定)
     * @param artistNamePinyinFull    Artist名(PINYIN表記)("The "を含むArtist名を指定)
     * @param artistNamePinyinInitial Artist名(PINYIN頭文字表記)("The "を含むArtist名を指定)
     */
    MetaDataArtistEntity(
        @NonNull String artistName,
        @Nullable String artistNamePinyinFull,
        @Nullable String artistNamePinyinInitial
    ) {
        // PINYIN変換後のデータがFIRST_NAMEと一致した場合に削られないように、アーティストで削除判定を行っている。
        // ※ PINYINがtheとなる文字はない。
        if (artistName.toLowerCase().startsWith(FIRST_NAME)) {
            mFirstArticle = artistName.substring(0, 4);
            mArtistName = artistName.substring(4);
            mArtistNamePinyinFull = cutDecoration(artistNamePinyinFull);
            mArtistNamePinyinInitial = cutDecoration(artistNamePinyinInitial);
        } else {
            mFirstArticle = "";
            mArtistName = artistName;
            mArtistNamePinyinFull = artistNamePinyinFull;
            mArtistNamePinyinInitial = artistNamePinyinInitial;
        }
        mArtistNameWithArticle = artistName;
        mArtistNamePinyinInitialWithArticle = artistNamePinyinInitial;
    }

    /**
     * コンストラクタ(DBからObject化する際用).
     *
     * @param artistId                ID
     * @param firstArticle            先頭文字
     * @param artistName              Artist名("The "を含まないArtist名を指定)
     * @param artistNamePinyinFull    Artist名(PINYIN表記)("The "を含まないArtist名を指定)
     * @param artistNamePinyinInitial Artist名(PINYIN頭文字表記)("The "を含まないArtist名を指定)
     */
    MetaDataArtistEntity(
        long artistId,
        @NonNull String firstArticle,
        @NonNull String artistName,
        @Nullable String artistNamePinyinFull,
        @Nullable String artistNamePinyinInitial
    ) {
        mArtistId = artistId;
        mFirstArticle = firstArticle;
        mArtistName = artistName;
        mArtistNamePinyinFull = artistNamePinyinFull;
        mArtistNamePinyinInitial = artistNamePinyinInitial;
        mArtistNameWithArticle = mFirstArticle + mArtistName;
        mArtistNamePinyinInitialWithArticle =
            (mArtistNamePinyinInitial == null) ? null : mFirstArticle + mArtistNamePinyinInitial;
    }

    private String cutDecoration(@Nullable String input) {
        if (input == null) {
            return null;
        }
        if (input.toLowerCase().startsWith(FIRST_NAME)) {
            return input.substring(4);
        }
        return input;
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

        MetaDataArtistEntity that = (MetaDataArtistEntity) o;

        // ArtistNameが等しいならPINYIN表記も等しいため、判定には含めない
        return mArtistId == that.mArtistId
            && mArtistName.equals(that.mArtistName)
            && mFirstArticle.equals(that.mFirstArticle);
    }

    /**
     * {@inheritDoc}
     */
    @Override public int hashCode() {
        int result = (int) (mArtistId ^ (mArtistId >>> 32));
        result = 31 * result + mArtistName.hashCode();
        return result;
    }

    long getArtistId() {
        return mArtistId;
    }

    /**
     * Artist名取得.
     *
     * @return ArtistName(" The " を含むArtist名を返却)
     */
    @NonNull String getArtistName() {
        return mArtistNameWithArticle;
    }

    /**
     * Artist名取得.
     *
     * @return ArtistName(" The " を含まないArtist名を返却)
     */
    @NonNull String getArtistNameWithoutArticle() {
        return mArtistName;
    }

    @Nullable String getArtistNamePinyinFullWithoutArticle() {
        return mArtistNamePinyinFull;
    }

    @Nullable String getArtistNamePinyinInitialWithoutArticle() {
        return mArtistNamePinyinInitial;
    }

    @NonNull String getFirstArticle() {
        return mFirstArticle;
    }

    /**
     * {@inheritDoc}
     */
    @Override public long getId() {
        return getArtistId();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @NonNull public String getName() {
        return mArtistNameWithArticle;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @NonNull
    public String getNameForSort() {
        return mArtistName;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nullable
    public String getPinyinInitialName() {
        return mArtistNamePinyinInitialWithArticle;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Nullable
    public String getPinyinInitialNameForSort() {
        return mArtistNamePinyinInitial;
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
        mHangulSearchString = HangulSearcher.constructSearchString(mArtistNameWithArticle);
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
