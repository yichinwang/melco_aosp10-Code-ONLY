/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;

import java.util.Objects;

/**
 * This information uniquely identifies the folder file.
 *
 * <p class="japanese">フォルダファイルを一意に識別する情報である。
 */
class FolderFileToken {

    // StorageVolumeのID
    @NonNull
    private final StorageVolumeInfo.Id mStorageVolumeInfoId;

    // フォルダファイルID
    @NonNull
    private final FolderFileListItem.Id mFolderFileListItemId;

    /**
     * Constructor.
     *
     * @param storageVolumeInfoId StorageVolumeのID
     * @param folderFileListItemId フォルダファイルID
     */
    public FolderFileToken(
            @NonNull StorageVolumeInfo.Id storageVolumeInfoId,
            @NonNull FolderFileListItem.Id folderFileListItemId) {
        mStorageVolumeInfoId = storageVolumeInfoId;
        mFolderFileListItemId = folderFileListItemId;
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
        FolderFileToken folderFileToken = (FolderFileToken) o;
        return mStorageVolumeInfoId == folderFileToken.mStorageVolumeInfoId
                && mFolderFileListItemId == folderFileToken.mFolderFileListItemId;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        return Objects.hash(mStorageVolumeInfoId, mFolderFileListItemId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return "Token{"
                + "mStorageVolumeInfoId=" + mStorageVolumeInfoId
                + ", mCategoryListItemId=" + mFolderFileListItemId
                + '}';
    }
}
