/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;

public class MetaDataAlbumEntityStub {
    private long mAlbumId;
    @NonNull
    private String mAlbumName;
    @NonNull
    private String mCoverArtPath;
    private long mFolderFileId;

    public MetaDataAlbumEntityStub(@NonNull String albumName) {
        this.mAlbumName = albumName;
        this.mAlbumId = 0;
        this.mCoverArtPath = "";
        this.mFolderFileId = 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        MetaDataAlbumEntityStub that = (MetaDataAlbumEntityStub) o;

        return mAlbumId == that.mAlbumId && mAlbumName.equals(that.mAlbumName);
    }

    @Override
    public int hashCode() {
        int result = (int) (mAlbumId ^ (mAlbumId >>> 32));
        result = 31 * result + mAlbumName.hashCode();
        return result;
    }

    public long getAlbumId() {
        return mAlbumId;
    }

    public void setAlbumId(long albumId) {
        this.mAlbumId = albumId;
    }

    @NonNull
    public String getAlbumName() {
        return mAlbumName;
    }

    @NonNull
    public String getCoverArtPath() {
        return mCoverArtPath;
    }

    public void setCoverArtPath(@NonNull String coverArtPath) {
        this.mCoverArtPath = coverArtPath;
    }

    public long getFolderFileId() {
        return mFolderFileId;
    }

    public void setFolderFileId(long folderFileId) {
        this.mFolderFileId = folderFileId;
    }

}
