/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import androidx.annotation.NonNull;
import androidx.annotation.RestrictTo;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FolderFileListItem;

/**
 * 1FileのMetaDataを保持する.
 * LombokのBuilderパターン生成Libを利用している.
 * 各Field値はBuilderで設定し、最後にbuild()をコールすること.
 */
public class MetaData {
    @NonNull
    private FolderFileListItem.Id mFolderFileListItemId;
    @NonNull
    private String mTrackName;
    @NonNull
    private String mTrackNumber;
    @NonNull
    private String mAlbumName;
    @NonNull
    private String mAlbumArtistName;
    @NonNull
    private String mArtistName;
    @NonNull
    private String mGenreName;

    private String mCoverArtName;

    public static class Builder {
        private FolderFileListItem.Id mFolderFileListItemId;
        private String mTrackName;
        private String mTrackNumber;
        private String mAlbumName;
        private String mAlbumArtistName;
        private String mArtistName;
        private String mGenreName;
        private String mCoverArtName;

        public Builder folderFileListItemId(@NonNull FolderFileListItem.Id folderFileListItemId) {
            this.mFolderFileListItemId = folderFileListItemId;
            return this;
        }

        public Builder trackName(@NonNull String trackName) {
            this.mTrackName = trackName;
            return this;
        }

        public Builder trackNumber(@NonNull String trackNumber) {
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

        public Builder coverArtName(String coverArtName) {
            this.mCoverArtName = coverArtName;
            return this;
        }

        /**
         * MetaDataビルダーの生成.
         *
         * @return MetaDataビルダー
         */
        public MetaData build() {
            if (null == mFolderFileListItemId
                    || null == mTrackName
                    || null == mTrackNumber
                    || null == mAlbumName
                    || null == mArtistName
                    || null == mAlbumArtistName
                    || null == mGenreName
                    || null == mCoverArtName) {
                throw new NullPointerException();
            }
            return new MetaData(this);
        }
    }

    /**
     * ビルダー用コンストラクタ.
     *
     * @param builder MetaData用ビルダー
     */
    private MetaData(Builder builder) {
        this.mFolderFileListItemId = builder.mFolderFileListItemId;
        this.mTrackName = builder.mTrackName;
        this.mTrackNumber = builder.mTrackNumber;
        this.mAlbumName = builder.mAlbumName;
        this.mAlbumArtistName = builder.mAlbumArtistName;
        this.mArtistName = builder.mArtistName;
        this.mGenreName = builder.mGenreName;
        this.mCoverArtName = builder.mCoverArtName;
    }

    @NonNull
    public FolderFileListItem.Id getFolderFileListItemId() {
        return mFolderFileListItemId;
    }

    @NonNull
    public String getTrackName() {
        return mTrackName;
    }

    @NonNull
    public String getTrackNumber() {
        return mTrackNumber;
    }

    @NonNull
    public String getAlbumName() {
        return mAlbumName;
    }

    @NonNull
    public String getAlbumArtistName() {
        return mAlbumArtistName;
    }

    @NonNull
    public String getArtistName() {
        return mArtistName;
    }

    @NonNull
    public String getGenreName() {
        return mGenreName;
    }

    public String getCoverArtName() {
        return mCoverArtName;
    }

    @RestrictTo(RestrictTo.Scope.TESTS)
    public void setFolderFileListItemId(FolderFileListItem.Id folderFileListItemId) {
        this.mFolderFileListItemId = folderFileListItemId;
    }
}
