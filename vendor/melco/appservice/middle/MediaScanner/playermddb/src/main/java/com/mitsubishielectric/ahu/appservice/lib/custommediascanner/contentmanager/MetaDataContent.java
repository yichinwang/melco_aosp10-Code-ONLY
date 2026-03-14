/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RestrictTo;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.Destination;

/**
 * Provide information on MetaData to be registered in the database.
 *
 * <p class="japanese">DBに登録するMetaDataを提供する。
 *
 * <p><b>Do not call this from others than MDDBPlayer.</b>
 *
 * <p class="japanese">MDDBPlayer以外からの呼び出しを禁じる。
 */
public class MetaDataContent {
    @NonNull private FolderFileListItem.Id mFolderFileListItemId;
    @NonNull private String mTrackName;
    @Nullable private String mTrackNamePinyinFull = null;
    @Nullable private String mTrackNamePinyinInitial = null;
    private int mTrackNumber;
    @NonNull private String mAlbumName;
    @Nullable private String mAlbumNamePinyinFull = null;
    @Nullable private String mAlbumNamePinyinInitial = null;
    @NonNull private String mAlbumArtistName;
    @NonNull private String mArtistName;
    @Nullable private String mArtistNamePinyinFull = null;
    @Nullable private String mArtistNamePinyinInitial = null;
    @NonNull private String mGenreName;
    @Nullable private String mGenreNamePinyinFull = null;
    @Nullable private String mGenreNamePinyinInitial = null;
    private int mDiffScanStatus;

    /**
     * ビルダー用コンストラクタ.
     *
     * @param builder MetaDataContent用ビルダー
     */
    MetaDataContent(Builder builder) {
        this.mFolderFileListItemId = builder.mFolderFileListItemId;
        this.mTrackName = builder.mTrackName;
        this.mTrackNumber = builder.mTrackNumber;
        this.mAlbumName = builder.mAlbumName;
        this.mAlbumArtistName = builder.mAlbumArtistName;
        this.mArtistName = builder.mArtistName;
        this.mGenreName = builder.mGenreName;
        this.mDiffScanStatus = builder.mDiffScanStatus;
    }

    @NonNull
    public FolderFileListItem.Id getFolderFileListItemId() {
        return mFolderFileListItemId;
    }

    @RestrictTo(RestrictTo.Scope.TESTS)
    public void setFolderFileListItemId(FolderFileListItem.Id folderFileListItemId) {
        this.mFolderFileListItemId = folderFileListItemId;
    }

    @NonNull public String getTrackName() {
        return mTrackName;
    }

    @Nullable String getTrackNamePinyinFull() {
        return mTrackNamePinyinFull;
    }

    @Nullable String getTrackNamePinyinInitial() {
        return mTrackNamePinyinInitial;
    }

    public int getTrackNumber() {
        return mTrackNumber;
    }

    @NonNull public String getAlbumName() {
        return mAlbumName;
    }

    @Nullable String getAlbumNamePinyinFull() {
        return mAlbumNamePinyinFull;
    }

    @Nullable String getAlbumNamePinyinInitial() {
        return mAlbumNamePinyinInitial;
    }

    @NonNull public String getAlbumArtistName() {
        return mAlbumArtistName;
    }

    @NonNull public String getArtistName() {
        return mArtistName;
    }

    @Nullable String getArtistNamePinyinFull() {
        return mArtistNamePinyinFull;
    }

    @Nullable String getArtistNamePinyinInitial() {
        return mArtistNamePinyinInitial;
    }

    @NonNull public String getGenreName() {
        return mGenreName;
    }

    @Nullable String getGenreNamePinyinFull() {
        return mGenreNamePinyinFull;
    }

    @Nullable String getGenreNamePinyinInitial() {
        return mGenreNamePinyinInitial;
    }

    public int getDiffScanStatus() {
        return mDiffScanStatus;
    }

    /**
     * MetaDataContent Builder.
     *
     * <p><b>Do not call this from others than MDDBPlayer.</b>
     *
     * <p class="japanese">MDDBPlayer以外からの呼び出しを禁じる。
     */
    public static class Builder {
        private final StringSizeCutter mStringSizeCutter = new StringSizeCutter();
        private FolderFileListItem.Id mFolderFileListItemId;
        private String mTrackName;
        private int mTrackNumber;
        private String mAlbumName;
        private String mAlbumArtistName;
        private String mArtistName;
        private String mGenreName;
        private int mDiffScanStatus;

        public Builder folderFileListItemId(@NonNull FolderFileListItem.Id folderFileListItemId) {
            this.mFolderFileListItemId = folderFileListItemId;
            return this;
        }

        public Builder trackName(@NonNull String trackName) {
            this.mTrackName = trackName;
            return this;
        }

        public Builder trackNumber(int trackNumber) {
            this.mTrackNumber = trackNumber;
            return this;
        }

        public Builder albumName(@NonNull String albumName) {
            this.mAlbumName = albumName;
            return this;
        }

        public Builder albumArtistName(@NonNull String albumArtistName) {
            this.mAlbumArtistName = albumArtistName;
            return this;
        }

        public Builder artistName(@NonNull String artistName) {
            this.mArtistName = artistName;
            return this;
        }

        public Builder genreName(@NonNull String genreName) {
            this.mGenreName = genreName;
            return this;
        }


        public Builder diffScanStatus(int diffScanStatus) {
            this.mDiffScanStatus = diffScanStatus;
            return this;
        }

        /**
         * MetaDataContentビルダーの生成.
         *
         * @return MetaDataContentビルダー
         */
        public MetaDataContent build() {
            if (null == mFolderFileListItemId
                || null == mTrackName
                || null == mAlbumName
                || null == mArtistName
                || null == mAlbumArtistName
                || null == mGenreName) {
                throw new NullPointerException();
            }

            mTrackName = mStringSizeCutter.cut(mTrackName);
            mAlbumName = mStringSizeCutter.cut(mAlbumName);
            mArtistName = mStringSizeCutter.cut(mArtistName);
            mAlbumArtistName = mStringSizeCutter.cut(mAlbumArtistName);
            mGenreName = mStringSizeCutter.cut(mGenreName);

            MetaDataContent ret = new MetaDataContent(this);

            if (Destination.forChina()) {
                PinyinConverter.Pinyin pyTrack = PinyinConverter.convertToPinyin(mTrackName);
                ret.mTrackNamePinyinFull = pyTrack.mPinyinFull;
                ret.mTrackNamePinyinInitial = pyTrack.mPinyinInitial;
                PinyinConverter.Pinyin pyAlbum = PinyinConverter.convertToPinyin(mAlbumName);
                ret.mAlbumNamePinyinFull = pyAlbum.mPinyinFull;
                ret.mAlbumNamePinyinInitial = pyAlbum.mPinyinInitial;
                PinyinConverter.Pinyin pyGenre = PinyinConverter.convertToPinyin(mGenreName);
                ret.mGenreNamePinyinFull = pyGenre.mPinyinFull;
                ret.mGenreNamePinyinInitial = pyGenre.mPinyinInitial;

                // Artist名はAlbumArtistがあればAlbumArtistで、なければArtist名を採用している。
                // 無駄なPINYIN変換処理を軽減する
                PinyinConverter.Pinyin pyArtist;
                if (mAlbumArtistName.isEmpty()) {
                    pyArtist = PinyinConverter.convertToPinyin(mArtistName);
                } else {
                    pyArtist = PinyinConverter.convertToPinyin(mAlbumArtistName);
                }
                ret.mArtistNamePinyinFull = pyArtist.mPinyinFull;
                ret.mArtistNamePinyinInitial = pyArtist.mPinyinInitial;
            }
            return ret;
        }
    }
}
